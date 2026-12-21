#!/usr/bin/env python3
"""Maintain the Orbit Hub catalog: hub.json + releases/ + releases/SHA256SUMS.txt.

Python 3.8+, standard library only; safe to run with ``python3 -I``.

Publish one app release (copies the APK(s) into releases/ under the canonical name, recomputes
SHA-256 / size, moves the previous latest into history, updates hub.json and SHA256SUMS.txt):

  publish.py --app files --apk path.apk --version 1.8.0 --code 11 --min-sdk 26 \
             --notes-en notes.en.md --notes-ar notes.ar.md \
             [--variant huawei --apk-hw path-hw.apk] [--created 2026-12-21T09:45:00Z] \
             [--signer orbit|debug] [--keep-old]

Other commands:

  publish.py --list      print the catalog as a table
  publish.py --verify    check every build url in hub.json against releases/ (exit 1 on error)

Canonical file names are Orbit-<Name>-<label>.apk (``-hw`` suffix for the huawei variant), where
<label> is the versionCode for Services and Companion (whose version names are long) and the
versionName for every other app. APKs are served as GitHub Release assets:
https://github.com/TweaksDev22/Orbit-Hub/releases/download/<id>-<versionName>/<fileName>
and the same files are committed under releases/ so the "Publish app release" workflow can upload them.
"""
from __future__ import annotations

import argparse
import datetime as _dt
import hashlib
import json
import os
import shutil
import sys
from pathlib import Path

REPO_URL = "https://github.com/TweaksDev22/Orbit-Hub"
ROOT = Path(__file__).resolve().parent.parent
HUB_JSON = ROOT / "hub.json"
RELEASES = ROOT / "releases"
SUMS = RELEASES / "SHA256SUMS.txt"

APP_NAMES = {"services": "Services", "companion": "Companion", "manager": "Manager", "files": "Files", "hub": "Hub"}
CODE_LABELLED = {"services", "companion"}  # file name carries the versionCode, not the versionName
VARIANT_SUFFIX = {"huawei": "-hw"}


# ----------------------------------------------------------------------------- helpers

def sha256_of(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def human_size(n: int) -> str:
    return f"{n / 1_000_000:.1f} MB" if n >= 1_000_000 else f"{n / 1000:.0f} KB"


def now_iso() -> str:
    return _dt.datetime.now(_dt.timezone.utc).replace(microsecond=0).strftime("%Y-%m-%dT%H:%M:%SZ")


def load_hub() -> dict:
    with HUB_JSON.open(encoding="utf-8") as f:
        return json.load(f)


def save_hub(hub: dict) -> None:
    tmp = HUB_JSON.with_suffix(".json.tmp")
    with tmp.open("w", encoding="utf-8") as f:
        json.dump(hub, f, ensure_ascii=False, indent=2)
        f.write("\n")
    tmp.replace(HUB_JSON)


def release_tag(app_id: str, version: str) -> str:
    return f"{app_id}-{version}"


def asset_url(tag: str, file_name: str) -> str:
    return f"{REPO_URL}/releases/download/{tag}/{file_name}"


def canonical_name(app_id: str, version: str, code: int, variant: str | None = None) -> str:
    label = str(code) if app_id in CODE_LABELLED else version
    return f"Orbit-{APP_NAMES[app_id]}-{label}{VARIANT_SUFFIX.get(variant or '', '')}.apk"


def build_entry(tag: str, file_name: str) -> dict:
    p = RELEASES / file_name
    return {"url": asset_url(tag, file_name), "sha256": sha256_of(p), "size": p.stat().st_size, "fileName": file_name}


def write_sums() -> None:
    lines = [f"{sha256_of(p)}  {p.name}\n" for p in sorted(RELEASES.glob("*.apk"))]
    SUMS.write_text("".join(lines), encoding="utf-8")


def find_app(hub: dict, app_id: str) -> dict:
    for app in hub["apps"]:
        if app["id"] == app_id:
            return app
    sys.exit(f"error: app '{app_id}' is not in hub.json (known: {', '.join(a['id'] for a in hub['apps'])})")


def set_spec(app: dict, label_en: str, value_en: str, value_ar: str) -> None:
    for row in app.get("specs", []):
        if row["label"]["en"] == label_en:
            row["value"] = {"en": value_en, "ar": value_ar}
            return


# ----------------------------------------------------------------------------- publish

def publish(args: argparse.Namespace) -> int:
    hub = load_hub()
    app = find_app(hub, args.app)
    apk = Path(args.apk)
    if not apk.is_file():
        sys.exit(f"error: {apk} does not exist")
    if args.variant and not args.apk_hw:
        sys.exit("error: --variant needs --apk-hw")
    if args.apk_hw and not args.variant:
        args.variant = "huawei"
    if args.variant and args.variant not in VARIANT_SUFFIX:
        sys.exit(f"error: unknown variant '{args.variant}' (known: {', '.join(VARIANT_SUFFIX)})")
    notes = {"en": Path(args.notes_en).read_text(encoding="utf-8").strip(),
             "ar": Path(args.notes_ar).read_text(encoding="utf-8").strip()}
    if not notes["en"] or not notes["ar"]:
        sys.exit("error: notes files must not be empty")

    RELEASES.mkdir(exist_ok=True)
    tag = release_tag(args.app, args.version)
    main_name = canonical_name(args.app, args.version, args.code)
    new_files = {main_name}
    shutil.copyfile(apk, RELEASES / main_name)
    variants: dict[str, dict] = {}
    if args.variant:
        hw_name = canonical_name(args.app, args.version, args.code, args.variant)
        shutil.copyfile(Path(args.apk_hw), RELEASES / hw_name)
        new_files.add(hw_name)
        variants[args.variant] = build_entry(tag, hw_name)
    build = build_entry(tag, main_name)

    prev = app.get("latest")
    old_files: set[str] = set()
    if prev:
        old_files.add(prev["build"]["fileName"])
        old_files.update(v["fileName"] for v in prev.get("variants", {}).values())
        if prev["versionName"] != args.version and prev["build"].get("sha256"):
            app.setdefault("history", []).insert(0, {
                "versionName": prev["versionName"], "createdAt": prev["createdAt"], "notes": prev["notes"]})
            # a version re-published under the same name only replaces the files

    app["latest"] = {
        "versionCode": args.code,
        "versionName": args.version,
        "tag": tag,
        "createdAt": args.created or now_iso(),
        "minSdk": args.min_sdk,
        "notes": notes,
        "build": build,
        "variants": variants,
    }
    if args.signer:
        if args.signer not in hub["signers"]:
            sys.exit(f"error: signer '{args.signer}' is not in hub.json signers")
        app["signer"] = args.signer
    set_spec(app, "Version", f"{args.version} ({args.code})", f"{args.version} ({args.code})")
    size_en = human_size(build["size"])
    size_ar = size_en
    if variants:
        size_en += " · Huawei " + human_size(variants[args.variant]["size"])
        size_ar += " · هواوي " + human_size(variants[args.variant]["size"])
    set_spec(app, "Size", size_en, size_ar)
    hub["updatedAt"] = now_iso()
    save_hub(hub)

    removed = []
    if not args.keep_old:
        for name in sorted(old_files - new_files):
            p = RELEASES / name
            if p.exists():
                p.unlink()
                removed.append(name)
    write_sums()

    print(f"published {app['name']['en']} {args.version} ({args.code}) as {tag}")
    for name in sorted(new_files):
        print(f"  releases/{name}  {human_size((RELEASES / name).stat().st_size)}")
    for name in removed:
        print(f"  removed superseded releases/{name}")
    print(f"  {SUMS.relative_to(ROOT)} rewritten; hub.json updatedAt {hub['updatedAt']}")
    return 0


# ----------------------------------------------------------------------------- list / verify

def list_catalog() -> int:
    hub = load_hub()
    rows = [("id", "name", "version", "code", "minSdk", "size", "signer", "tag", "sha256")]
    for app in hub["apps"]:
        la = app["latest"]
        size = human_size(la["build"]["size"]) if la["build"]["size"] else "pending"
        sha = la["build"]["sha256"][:12] or "pending"
        rows.append((app["id"], app["name"]["en"], la["versionName"], str(la["versionCode"]), str(la["minSdk"]),
                     size, app["signer"], la.get("tag", ""), sha))
        for vid, v in la.get("variants", {}).items():
            rows.append(("", f"  variant: {vid}", "", "", "", human_size(v["size"]), "", "", v["sha256"][:12]))
    widths = [max(len(r[i]) for r in rows) for i in range(len(rows[0]))]
    for i, r in enumerate(rows):
        print("  ".join(c.ljust(w) for c, w in zip(r, widths)).rstrip())
        if i == 0:
            print("  ".join("-" * w for w in widths))
    print(f"\nschema {hub['schema']} · updatedAt {hub['updatedAt']} · {len(hub['apps'])} apps")
    return 0


def verify() -> int:
    hub = load_hub()
    errors: list[str] = []
    ok = pending = 0
    seen: set[str] = set()
    sums = {}
    if SUMS.exists():
        for line in SUMS.read_text(encoding="utf-8").splitlines():
            if line.strip():
                digest, _, name = line.partition("  ")
                sums[name.strip()] = digest.strip()
    else:
        errors.append("releases/SHA256SUMS.txt is missing")

    def check(label: str, b: dict, tag: str) -> None:
        nonlocal ok, pending
        name = b.get("fileName", "")
        url_name = b["url"].rsplit("/", 1)[-1]
        expected_url = asset_url(tag, name)
        if b["url"] != expected_url:
            errors.append(f"{label}: url is {b['url']} (expected {expected_url})")
        if url_name != name:
            errors.append(f"{label}: url file name '{url_name}' != fileName '{name}'")
        seen.add(name)
        if not b.get("sha256"):
            print(f"  pending  {label}: {name} (no build yet)")
            pending += 1
            return
        p = RELEASES / name
        if not p.is_file():
            errors.append(f"{label}: releases/{name} is missing")
            return
        digest, size = sha256_of(p), p.stat().st_size
        if digest != b["sha256"]:
            errors.append(f"{label}: sha256 mismatch (hub.json {b['sha256'][:12]}…, file {digest[:12]}…)")
        if size != b["size"]:
            errors.append(f"{label}: size mismatch (hub.json {b['size']}, file {size})")
        if sums.get(name) != digest:
            errors.append(f"{label}: SHA256SUMS.txt entry for {name} is missing or stale")
        if digest == b["sha256"] and size == b["size"]:
            print(f"  ok       {label}: {name} {human_size(size)}")
            ok += 1

    for app in hub["apps"]:
        la = app["latest"]
        tag = la.get("tag", "")
        if tag != release_tag(app["id"], la["versionName"]):
            errors.append(f"{app['id']}: latest.tag is '{tag}' (expected '{release_tag(app['id'], la['versionName'])}')")
        if app["signer"] not in hub["signers"]:
            errors.append(f"{app['id']}: signer '{app['signer']}' is not in signers")
        for dep in app.get("installAfter", []):
            if dep not in {a["id"] for a in hub["apps"]}:
                errors.append(f"{app['id']}: installAfter references unknown app '{dep}'")
        check(app["id"], la["build"], tag)
        for vid, v in la.get("variants", {}).items():
            check(f"{app['id']}[{vid}]", v, tag)

    for p in sorted(RELEASES.glob("*.apk")):
        if p.name not in seen:
            print(f"  note     releases/{p.name} is not referenced by hub.json")
    for name in sums:
        if not (RELEASES / name).is_file():
            errors.append(f"SHA256SUMS.txt lists {name}, which is not in releases/")

    print(f"\n{ok} ok, {pending} pending, {len(errors)} error(s)")
    for e in errors:
        print(f"  ERROR  {e}")
    return 1 if errors else 0


# ----------------------------------------------------------------------------- cli

def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--list", action="store_true", help="print the catalog")
    ap.add_argument("--verify", action="store_true", help="check hub.json against releases/")
    ap.add_argument("--app", choices=sorted(APP_NAMES), help="app id to publish")
    ap.add_argument("--apk", help="APK to publish")
    ap.add_argument("--version", help="versionName, e.g. 1.8.0")
    ap.add_argument("--code", type=int, help="versionCode")
    ap.add_argument("--min-sdk", type=int, help="minSdk of the APK")
    ap.add_argument("--notes-en", help="Markdown file with the English release notes")
    ap.add_argument("--notes-ar", help="Markdown file with the Arabic release notes")
    ap.add_argument("--variant", help="variant id of --apk-hw (huawei)")
    ap.add_argument("--apk-hw", help="APK of the huawei variant")
    ap.add_argument("--created", help="createdAt ISO-8601 UTC (default: now)")
    ap.add_argument("--signer", help="signer id to record for the app (orbit | debug)")
    ap.add_argument("--keep-old", action="store_true", help="keep the previous release's APKs in releases/")
    args = ap.parse_args(argv)

    if args.list:
        return list_catalog()
    if args.verify:
        return verify()
    missing = [n for n in ("app", "apk", "version", "code", "min_sdk", "notes_en", "notes_ar") if getattr(args, n) is None]
    if missing:
        ap.error("publishing needs --" + ", --".join(m.replace("_", "-") for m in missing) + " (or use --list / --verify)")
    return publish(args)


if __name__ == "__main__":
    sys.exit(main())
