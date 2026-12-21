#!/usr/bin/env python3
"""Render Android launcher icons (VectorDrawable XML) to PNG for the README.

Two things live here:

* ``to_svg(xml_path)`` converts an Android VectorDrawable to an SVG document. It understands
  <path> (pathData, fillColor, strokeColor, strokeWidth, strokeLineCap/Join, fillAlpha/strokeAlpha,
  fillType evenOdd), <group> (translate/scale/rotation/pivot), <clip-path>, and linear / radial /
  sweep gradients given through ``<aapt:attr name="android:fillColor|android:strokeColor">``.
* ``compose(...)`` renders an adaptive icon (background + foreground layers, each a 108 dp canvas
  of which the central 72 dp are visible) into a rounded-square PNG.

Rendering uses ``cairosvg`` when importable, else ImageMagick ``convert`` (which needs rsvg-convert).

Usage:
  vd2svg.py to-svg  in.xml out.svg
  vd2svg.py compose --bg bg.xml|'#RRGGBB' --fg fg.xml --out icon.png [--size 512] [--radius 110]
"""
from __future__ import annotations

import argparse
import math
import re
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

ANDROID = "{http://schemas.android.com/apk/res/android}"
AAPT = "{http://schemas.android.com/aapt}"


def _a(el: ET.Element, name: str, default: str | None = None) -> str | None:
    return el.get(ANDROID + name, default)


def _num(s: str | None, default: float = 0.0) -> float:
    if s is None or s == "":
        return default
    return float(re.sub(r"(dp|dip|px|sp)$", "", s.strip()))


def parse_color(value: str | None) -> tuple[str, float] | None:
    """'#AARRGGBB' | '#RRGGBB' | '#ARGB' | '#RGB' -> ('#rrggbb', alpha 0..1); None for none."""
    if not value:
        return None
    v = value.strip()
    if not v.startswith("#"):
        return None  # @color/... references are resolved by the caller when possible
    h = v[1:]
    if len(h) == 3:
        h = "".join(c * 2 for c in h)
    if len(h) == 4:
        h = "".join(c * 2 for c in h)
    if len(h) == 6:
        return "#" + h.lower(), 1.0
    if len(h) == 8:
        return "#" + h[2:].lower(), int(h[:2], 16) / 255.0
    raise ValueError(f"bad colour {value!r}")


class _Svg:
    def __init__(self) -> None:
        self.defs: list[str] = []
        self.body: list[str] = []
        self.n = 0

    def uid(self, prefix: str) -> str:
        self.n += 1
        return f"{prefix}{self.n}"


def _gradient(svg: _Svg, g: ET.Element) -> str:
    """Emit a gradient definition and return its id."""
    gid = svg.uid("g")
    gtype = _a(g, "type", "linear")
    stops: list[tuple[float, str, float]] = []
    for item in g.findall("item"):
        c = parse_color(_a(item, "color"))
        if c:
            stops.append((_num(_a(item, "offset")), c[0], c[1]))
    if not stops:  # startColor / centerColor / endColor form
        start, center, end = (parse_color(_a(g, k)) for k in ("startColor", "centerColor", "endColor"))
        if start:
            stops.append((0.0, start[0], start[1]))
        if center:
            stops.append((0.5, center[0], center[1]))
        if end:
            stops.append((1.0, end[0], end[1]))
    stop_xml = "".join(
        f'<stop offset="{o:g}" stop-color="{c}" stop-opacity="{al:.4g}"/>' for o, c, al in stops
    )
    tile = {"clamp": "pad", "repeat": "repeat", "mirror": "reflect"}.get(_a(g, "tileMode", "clamp") or "clamp", "pad")
    if gtype == "radial":
        svg.defs.append(
            f'<radialGradient id="{gid}" gradientUnits="userSpaceOnUse" cx="{_num(_a(g, "centerX")):g}" '
            f'cy="{_num(_a(g, "centerY")):g}" r="{_num(_a(g, "gradientRadius")):g}" spreadMethod="{tile}">{stop_xml}</radialGradient>'
        )
    elif gtype == "sweep":
        # SVG has no conic gradient; approximate with a radial one centred at the same point.
        svg.defs.append(
            f'<radialGradient id="{gid}" gradientUnits="userSpaceOnUse" cx="{_num(_a(g, "centerX")):g}" '
            f'cy="{_num(_a(g, "centerY")):g}" r="54">{stop_xml}</radialGradient>'
        )
    else:
        svg.defs.append(
            f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="{_num(_a(g, "startX")):g}" '
            f'y1="{_num(_a(g, "startY")):g}" x2="{_num(_a(g, "endX")):g}" y2="{_num(_a(g, "endY")):g}" '
            f'spreadMethod="{tile}">{stop_xml}</linearGradient>'
        )
    return gid


def _paint(svg: _Svg, el: ET.Element, attr: str, colors: dict[str, str]) -> tuple[str, float]:
    """Resolve android:fillColor / strokeColor (plain, @color ref or aapt gradient) -> (paint, opacity)."""
    for aapt_attr in el.findall(AAPT + "attr"):
        if aapt_attr.get("name") == "android:" + attr:
            grad = aapt_attr.find("gradient")
            if grad is not None:
                return f"url(#{_gradient(svg, grad)})", 1.0
    raw = _a(el, attr)
    if raw and raw.startswith("@color/"):
        raw = colors.get(raw[len("@color/"):])
    c = parse_color(raw)
    if c is None:
        return "none", 1.0
    return c


def _path(svg: _Svg, el: ET.Element, colors: dict[str, str]) -> str:
    d = _a(el, "pathData", "") or ""
    fill, fill_a = _paint(svg, el, "fillColor", colors)
    stroke, stroke_a = _paint(svg, el, "strokeColor", colors)
    fill_a *= _num(_a(el, "fillAlpha"), 1.0)
    stroke_a *= _num(_a(el, "strokeAlpha"), 1.0)
    parts = [f'd="{d}"', f'fill="{fill}"']
    if fill != "none" and fill_a < 1:
        parts.append(f'fill-opacity="{fill_a:.4g}"')
    if (_a(el, "fillType") or "").lower() == "evenodd":
        parts.append('fill-rule="evenodd"')
    if stroke != "none":
        parts.append(f'stroke="{stroke}"')
        parts.append(f'stroke-width="{_num(_a(el, "strokeWidth"), 0):g}"')
        if stroke_a < 1:
            parts.append(f'stroke-opacity="{stroke_a:.4g}"')
        cap = _a(el, "strokeLineCap")
        if cap:
            parts.append(f'stroke-linecap="{cap}"')
        join = _a(el, "strokeLineJoin")
        if join:
            parts.append(f'stroke-linejoin="{join}"')
        miter = _a(el, "strokeMiterLimit")
        if miter:
            parts.append(f'stroke-miterlimit="{miter}"')
    return "<path " + " ".join(parts) + "/>"


def _group_transform(el: ET.Element) -> str:
    px, py = _num(_a(el, "pivotX")), _num(_a(el, "pivotY"))
    tx, ty = _num(_a(el, "translateX")), _num(_a(el, "translateY"))
    sx, sy = _num(_a(el, "scaleX"), 1.0), _num(_a(el, "scaleY"), 1.0)
    rot = _num(_a(el, "rotation"))
    # Android: translate(-pivot) -> scale -> rotate -> translate(pivot + translate)
    ops = []
    if px or py or tx or ty:
        ops.append(f"translate({px + tx:g},{py + ty:g})")
    if rot:
        ops.append(f"rotate({rot:g})")
    if sx != 1 or sy != 1:
        ops.append(f"scale({sx:g},{sy:g})")
    if px or py:
        ops.append(f"translate({-px:g},{-py:g})")
    return " ".join(ops)


def _children(svg: _Svg, parent: ET.Element, colors: dict[str, str]) -> None:
    clip_id: str | None = None
    for child in parent:
        tag = child.tag.replace(ANDROID, "")
        if tag == "path":
            svg.body.append(_path(svg, child, colors))
        elif tag == "clip-path":
            clip_id = svg.uid("c")
            svg.defs.append(f'<clipPath id="{clip_id}"><path d="{_a(child, "pathData", "")}"/></clipPath>')
            svg.body.append(f'<g clip-path="url(#{clip_id})">')
        elif tag == "group":
            t = _group_transform(child)
            svg.body.append(f'<g transform="{t}">' if t else "<g>")
            _children(svg, child, colors)
            svg.body.append("</g>")
    if clip_id:
        svg.body.append("</g>")


def to_svg(xml_path: Path, colors: dict[str, str] | None = None) -> str:
    """Convert a VectorDrawable file to an SVG string."""
    root = ET.parse(xml_path).getroot()
    if root.tag != "vector":
        raise ValueError(f"{xml_path}: not a <vector> drawable (root is <{root.tag}>)")
    vw, vh = _num(_a(root, "viewportWidth"), 24), _num(_a(root, "viewportHeight"), 24)
    svg = _Svg()
    _children(svg, root, colors or {})
    alpha = _num(_a(root, "alpha"), 1.0)
    body = "\n".join(svg.body)
    if alpha < 1:
        body = f'<g opacity="{alpha:g}">\n{body}\n</g>'
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {vw:g} {vh:g}" width="{vw:g}" height="{vh:g}">\n'
        f"<defs>\n" + "\n".join(svg.defs) + "\n</defs>\n" + body + "\n</svg>\n"
    )


# --------------------------------------------------------------------------- rendering

def render_svg(svg_text: str, out_png: Path, px: int) -> None:
    """Rasterise SVG text to a px×px PNG with transparent background."""
    try:
        import cairosvg  # type: ignore

        cairosvg.svg2png(bytestring=svg_text.encode(), write_to=str(out_png), output_width=px, output_height=px)
        return
    except ImportError:
        pass
    if shutil.which("rsvg-convert"):
        subprocess.run(["rsvg-convert", "-w", str(px), "-h", str(px), "-o", str(out_png)], input=svg_text.encode(), check=True)
        return
    with tempfile.NamedTemporaryFile("w", suffix=".svg", delete=False) as f:
        f.write(svg_text)
    subprocess.run(["convert", "-background", "none", "-density", "384", f.name, "-resize", f"{px}x{px}", str(out_png)], check=True)


def compose(bg: str, fg: Path, out: Path, size: int = 512, radius: int = 110, colors: dict[str, str] | None = None) -> None:
    """Compose an adaptive icon: ``bg`` is a drawable XML path or a '#RRGGBB' colour."""
    layer = math.ceil(size * 108 / 72)  # the visible 72 dp of a 108 dp layer == size
    off = (layer - size) // 2
    with tempfile.TemporaryDirectory() as td:
        t = Path(td)
        if bg.startswith("#"):
            subprocess.run(["convert", "-size", f"{layer}x{layer}", f"xc:{bg}", str(t / "bg.png")], check=True)
        else:
            render_svg(to_svg(Path(bg), colors), t / "bg.png", layer)
        render_svg(to_svg(fg, colors), t / "fg.png", layer)
        subprocess.run(
            ["convert", str(t / "bg.png"), str(t / "fg.png"), "-compose", "over", "-composite",
             "-crop", f"{size}x{size}+{off}+{off}", "+repage", str(t / "flat.png")], check=True)
        subprocess.run(
            ["convert", "-size", f"{size}x{size}", "xc:none", "-fill", "white",
             "-draw", f"roundrectangle 0,0,{size - 1},{size - 1},{radius},{radius}", str(t / "mask.png")], check=True)
        subprocess.run(
            ["convert", str(t / "flat.png"), str(t / "mask.png"), "-alpha", "off", "-compose", "CopyOpacity",
             "-composite", "-define", "png:color-type=6", str(out)], check=True)


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    s1 = sub.add_parser("to-svg", help="convert one VectorDrawable to SVG")
    s1.add_argument("xml", type=Path)
    s1.add_argument("svg", type=Path)
    s2 = sub.add_parser("compose", help="render an adaptive icon to a rounded PNG")
    s2.add_argument("--bg", required=True, help="background drawable XML or '#RRGGBB'")
    s2.add_argument("--fg", required=True, type=Path)
    s2.add_argument("--out", required=True, type=Path)
    s2.add_argument("--size", type=int, default=512)
    s2.add_argument("--radius", type=int, default=110)
    s2.add_argument("--color", action="append", default=[], metavar="NAME=#RRGGBB", help="resolve @color/NAME")
    args = ap.parse_args(argv)
    if args.cmd == "to-svg":
        args.svg.write_text(to_svg(args.xml))
    else:
        colors = dict(c.split("=", 1) for c in args.color)
        args.out.parent.mkdir(parents=True, exist_ok=True)
        compose(args.bg, args.fg, args.out, args.size, args.radius, colors)
    return 0


if __name__ == "__main__":
    sys.exit(main())
