package app.orbit.hub.ui.fx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Drives one ~700 ms signature per tap; [progress] is 1 when idle. */
class SignaturePlayer internal constructor(private val anim: Animatable<Float, *>, private val scope: CoroutineScope) {
    val progress: Float get() = anim.value
    val playing: Boolean get() = anim.value < 1f

    /** Plays the signature; [onReady] fires at ~380 ms so the zoom to details can follow mid-flight. */
    fun play(onReady: (() -> Unit)? = null) {
        scope.launch {
            anim.snapTo(0f)
            if (onReady != null) launch { delay(380); onReady() }
            anim.animateTo(1f, tween(700, easing = LinearEasing))
        }
    }
}

@Composable
fun rememberSignaturePlayer(): SignaturePlayer {
    val anim = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    return remember { SignaturePlayer(anim, scope) }
}

/**
 * The per-app flourish drawn over an icon: [progress] 0..1 plays the tap signature; when
 * [idle] is true a faint looping version plays instead (for the details header).
 * Each app has its own: signal rings (services), key and lock (companion), gears and a stitch
 * (manager), orbiting documents (files), a play triangle with orbiting film frames (stream), a TV
 * screen switching on with a play triangle (stream-tv), a parcel dropping into a store tray
 * (apkorbit), a lap of the four moons (hub, hub-tv), a ring pulse otherwise.
 */
@Composable
fun AppSignature(appId: String, progress: Float, color: Color, modifier: Modifier = Modifier, idle: Boolean = false) {
    val ambient = LocalAmbientMotion.current
    val loop by rememberInfiniteTransition(label = "sig-idle").animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (idle && ambient) 3600 else 1_000_000, easing = LinearEasing), RepeatMode.Restart), label = "loop",
    )
    Canvas(modifier) {
        val active = progress < 1f
        val t = if (active) progress else if (idle) loop else return@Canvas
        val alpha = if (active) 1f else 0.35f
        when (appId) {
            "services" -> signalRings(t, color, alpha)
            "companion" -> keyAndLock(t, color, alpha)
            "manager" -> gearsAndStitch(t, color, alpha)
            "files" -> orbitingDocs(t, color, alpha)
            "stream" -> playAndFrames(t, color, alpha)
            "stream-tv" -> screenOn(t, color, alpha)
            "apkorbit" -> storeDrop(t, color, alpha)
            "hub", "hub-tv" -> moonLap(t, color, alpha)
            else -> ringPulse(t, color, alpha)
        }
    }
}

private fun ease(t: Float) = 1f - (1f - t) * (1f - t)
private fun window(t: Float, from: Float, to: Float) = ((t - from) / (to - from)).coerceIn(0f, 1f)

private fun DrawScope.signalRings(t: Float, color: Color, a: Float) {
    val r0 = size.minDimension * 0.30f
    for (i in 0 until 3) {
        val w = window(t, i * 0.12f, 0.7f + i * 0.1f)
        if (w <= 0f) continue
        val r = r0 + (size.minDimension * 0.5f - r0) * ease(w)
        drawCircle(color.copy(alpha = (1f - w) * 0.8f * a), r, center, style = Stroke(width = (2.2f - 1.2f * w) * density))
    }
    val bell = window(t, 0.72f, 1f)
    if (bell > 0f) {
        val c = Offset(center.x + size.minDimension * 0.34f, center.y - size.minDimension * 0.34f)
        val s = size.minDimension * 0.07f * (if (bell < 0.5f) bell * 2f else 1f)
        val wob = sin(bell * PI * 3).toFloat() * 12f * (1f - bell)
        rotate(wob, c) {
            val path = Path().apply {
                moveTo(c.x - s, c.y + s * 0.6f)
                arcTo(androidx.compose.ui.geometry.Rect(c.x - s, c.y - s, c.x + s, c.y + s), 180f, 180f, false)
                lineTo(c.x + s * 1.2f, c.y + s * 0.9f)
                lineTo(c.x - s * 1.2f, c.y + s * 0.9f)
                close()
            }
            drawPath(path, Color.White.copy(alpha = (1f - bell * 0.6f) * a))
            drawCircle(color.copy(alpha = (1f - bell * 0.6f) * a), s * 0.3f, Offset(c.x, c.y + s * 1.25f))
        }
    }
}

private fun DrawScope.keyAndLock(t: Float, color: Color, a: Float) {
    val r = size.minDimension * 0.42f
    val sweep = 300f * ease(window(t, 0f, 0.6f))
    drawArc(color.copy(alpha = 0.85f * a * (1f - window(t, 0.85f, 1f))), -60f, sweep, false, Offset(center.x - r, center.y - r), Size(r * 2, r * 2), style = Stroke(2.5f * density, cap = StrokeCap.Round))
    // Key at the bottom-end corner, turning 90 degrees.
    val kc = Offset(center.x + size.minDimension * 0.30f, center.y + size.minDimension * 0.30f)
    val turn = 90f * ease(window(t, 0.15f, 0.7f))
    val ks = size.minDimension * 0.06f
    val fade = 1f - window(t, 0.8f, 1f)
    rotate(turn, kc) {
        drawCircle(Color.White.copy(alpha = 0.9f * a * fade), ks, kc, style = Stroke(2f * density))
        drawLine(Color.White.copy(alpha = 0.9f * a * fade), Offset(kc.x + ks, kc.y), Offset(kc.x + ks * 3.4f, kc.y), 2f * density, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.9f * a * fade), Offset(kc.x + ks * 2.6f, kc.y), Offset(kc.x + ks * 2.6f, kc.y + ks * 0.9f), 2f * density, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.9f * a * fade), Offset(kc.x + ks * 3.3f, kc.y), Offset(kc.x + ks * 3.3f, kc.y + ks * 0.7f), 2f * density, StrokeCap.Round)
    }
    val check = window(t, 0.68f, 0.92f)
    if (check > 0f) {
        val c = Offset(center.x - size.minDimension * 0.33f, center.y - size.minDimension * 0.33f)
        val s = size.minDimension * 0.07f
        val p = Path().apply {
            moveTo(c.x - s, c.y)
            lineTo(c.x - s * 0.3f, c.y + s * 0.7f)
            lineTo(c.x + s, c.y - s * 0.7f)
        }
        drawPath(p, color.copy(alpha = check * (1f - window(t, 0.9f, 1f)) * a), style = Stroke(2.4f * density, cap = StrokeCap.Round))
        drawSparkle(Offset(c.x + s * 1.3f, c.y - s * 1.1f), s * 0.6f * check, Color.White.copy(alpha = (1f - check) * a))
    }
}

private fun DrawScope.gear(c: Offset, r: Float, teeth: Int, rot: Float, color: Color) {
    val p = Path()
    for (i in 0 until teeth * 2) {
        val ang = (rot * PI / 180f + i * PI / teeth).toFloat()
        val rad = if (i % 2 == 0) r else r * 0.72f
        val pt = Offset(c.x + rad * cos(ang), c.y + rad * sin(ang))
        if (i == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
    }
    p.close()
    drawPath(p, color, style = Stroke(1.8f * density))
    drawCircle(color, r * 0.25f, c, style = Stroke(1.5f * density))
}

private fun DrawScope.gearsAndStitch(t: Float, color: Color, a: Float) {
    val fade = 1f - window(t, 0.82f, 1f)
    val rise = ease(window(t, 0f, 0.2f))
    val g1 = Offset(center.x - size.minDimension * 0.36f, center.y - size.minDimension * 0.30f)
    val g2 = Offset(center.x + size.minDimension * 0.36f, center.y + size.minDimension * 0.30f)
    gear(g1, size.minDimension * 0.10f * rise, 7, t * 160f, color.copy(alpha = 0.9f * a * fade))
    gear(g2, size.minDimension * 0.08f * rise, 6, -t * 190f, Color.White.copy(alpha = 0.9f * a * fade))
    // Stitch: a dashed line drawn from the top-start corner to the bottom-end one.
    val w = ease(window(t, 0.1f, 0.75f))
    val start = Offset(center.x - size.minDimension * 0.28f, center.y + size.minDimension * 0.2f)
    val end = Offset(center.x + size.minDimension * 0.28f, center.y - size.minDimension * 0.2f)
    val cur = Offset(start.x + (end.x - start.x) * w, start.y + (end.y - start.y) * w)
    drawLine(
        Color.White.copy(alpha = 0.95f * a * fade), start, cur, 2.2f * density, StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * density, 4f * density)),
    )
    if (w > 0f && w < 1f) drawCircle(color.copy(alpha = a), 2.5f * density, cur)
}

private fun DrawScope.orbitingDocs(t: Float, color: Color, a: Float) {
    val lap = ease(window(t, 0f, 0.85f))
    val tuck = window(t, 0.6f, 1f)
    val r = size.minDimension * 0.46f * (1f - tuck)
    val s = size.minDimension * 0.065f * (1f - tuck * 0.6f)
    for (i in 0 until 3) {
        val ang = (lap * 2 * PI + i * 2 * PI / 3 - PI / 2).toFloat()
        val c = Offset(center.x + r * cos(ang), center.y + r * sin(ang) * 0.75f)
        val p = Path().apply {
            moveTo(c.x - s * 0.7f, c.y - s)
            lineTo(c.x + s * 0.3f, c.y - s)
            lineTo(c.x + s * 0.7f, c.y - s * 0.6f)
            lineTo(c.x + s * 0.7f, c.y + s)
            lineTo(c.x - s * 0.7f, c.y + s)
            close()
        }
        val alpha = (1f - tuck) * a
        drawPath(p, Color.White.copy(alpha = 0.95f * alpha))
        drawPath(p, color.copy(alpha = alpha), style = Stroke(1.2f * density))
        drawLine(color.copy(alpha = 0.7f * alpha), Offset(c.x - s * 0.4f, c.y), Offset(c.x + s * 0.4f, c.y), 1.2f * density)
        drawLine(color.copy(alpha = 0.7f * alpha), Offset(c.x - s * 0.4f, c.y + s * 0.4f), Offset(c.x + s * 0.2f, c.y + s * 0.4f), 1.2f * density)
    }
    if (tuck > 0.6f) drawCircle(color.copy(alpha = (1f - tuck) * 0.6f * a), size.minDimension * 0.5f * tuck, center, style = Stroke(2f * density))
}

private fun DrawScope.playAndFrames(t: Float, color: Color, a: Float) {
    val fade = 1f - window(t, 0.85f, 1f)
    // Three small film frames take one lap around the icon and tuck in at the end.
    val lap = ease(window(t, 0f, 0.85f))
    val tuck = window(t, 0.65f, 1f)
    val rx = size.minDimension * 0.47f * (1f - tuck)
    val ry = size.minDimension * 0.30f * (1f - tuck)
    val s = size.minDimension * 0.055f * (1f - tuck * 0.5f)
    for (i in 0 until 3) {
        val ang = (lap * 2 * PI + i * 2 * PI / 3 + PI / 6).toFloat()
        val c = Offset(center.x + rx * cos(ang), center.y + ry * sin(ang))
        val alpha = (1f - tuck) * a
        drawRect(Color.White.copy(alpha = 0.95f * alpha), Offset(c.x - s, c.y - s * 0.75f), Size(s * 2, s * 1.5f))
        drawRect(color.copy(alpha = alpha), Offset(c.x - s, c.y - s * 0.75f), Size(s * 2, s * 1.5f), style = Stroke(1.2f * density))
        // Sprocket holes along the top and bottom edges.
        for (k in 0 until 3) {
            val x = c.x - s * 0.6f + k * s * 0.6f
            drawCircle(color.copy(alpha = 0.8f * alpha), s * 0.12f, Offset(x, c.y - s * 0.5f))
            drawCircle(color.copy(alpha = 0.8f * alpha), s * 0.12f, Offset(x, c.y + s * 0.5f))
        }
    }
    // Play triangle at the bottom-end corner: grows in, pulses once, fades.
    val grow = ease(window(t, 0.1f, 0.4f))
    val pulse = 1f + 0.15f * sin(window(t, 0.4f, 0.8f) * PI).toFloat()
    val pc = Offset(center.x + size.minDimension * 0.33f, center.y + size.minDimension * 0.33f)
    val ps = size.minDimension * 0.085f * grow * pulse
    if (ps > 0f) {
        drawCircle(color.copy(alpha = 0.35f * a * fade), ps * 1.5f, pc)
        val tri = Path().apply {
            moveTo(pc.x - ps * 0.6f, pc.y - ps)
            lineTo(pc.x + ps * 0.9f, pc.y)
            lineTo(pc.x - ps * 0.6f, pc.y + ps)
            close()
        }
        drawPath(tri, Color.White.copy(alpha = 0.95f * a * fade))
    }
    if (tuck > 0.6f) drawCircle(color.copy(alpha = (1f - tuck) * 0.6f * a), size.minDimension * 0.5f * tuck, center, style = Stroke(2f * density))
}

private fun DrawScope.screenOn(t: Float, color: Color, a: Float) {
    val fade = 1f - window(t, 0.85f, 1f)
    val m = size.minDimension
    // A television frame at the bottom-end corner draws its outline, then the screen lights up.
    val fc = Offset(center.x + m * 0.30f, center.y + m * 0.32f)
    val fw = m * 0.15f
    val fh = m * 0.10f
    val draw = ease(window(t, 0f, 0.35f))
    val corner = androidx.compose.ui.geometry.CornerRadius(m * 0.02f)
    if (draw > 0f) {
        val w = fw * 2 * draw
        drawRoundRect(Color.White.copy(alpha = 0.95f * a * fade), Offset(fc.x - fw, fc.y - fh), Size(w, fh * 2), corner, style = Stroke(2f * density))
    }
    if (draw >= 1f) {
        // Stand and base.
        drawLine(Color.White.copy(alpha = 0.9f * a * fade), Offset(fc.x, fc.y + fh), Offset(fc.x, fc.y + fh * 1.5f), 2f * density, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.9f * a * fade), Offset(fc.x - fw * 0.5f, fc.y + fh * 1.55f), Offset(fc.x + fw * 0.5f, fc.y + fh * 1.55f), 2f * density, StrokeCap.Round)
    }
    // The screen switches on: a horizontal line of light that opens into the full picture.
    val on = ease(window(t, 0.3f, 0.6f))
    if (on > 0f) {
        val h = fh * 1.8f * on
        drawRect(color.copy(alpha = (0.35f + 0.4f * (1f - on)) * a * fade), Offset(fc.x - fw * 0.9f, fc.y - h / 2), Size(fw * 1.8f, h))
    }
    // Play triangle grows in the middle of the screen and pulses once.
    val grow = ease(window(t, 0.55f, 0.75f))
    val pulse = 1f + 0.15f * sin(window(t, 0.75f, 0.95f) * PI).toFloat()
    val ps = fh * 0.55f * grow * pulse
    if (ps > 0f) {
        val tri = Path().apply {
            moveTo(fc.x - ps * 0.6f, fc.y - ps)
            lineTo(fc.x + ps * 0.9f, fc.y)
            lineTo(fc.x - ps * 0.6f, fc.y + ps)
            close()
        }
        drawPath(tri, Color.White.copy(alpha = 0.95f * a * fade))
    }
    // Signal rings from the top-start corner, as a remote would send.
    for (i in 0 until 2) {
        val w = window(t, 0.1f + i * 0.15f, 0.7f + i * 0.1f)
        if (w <= 0f) continue
        val c = Offset(center.x - m * 0.34f, center.y - m * 0.34f)
        drawArc(color.copy(alpha = (1f - w) * 0.8f * a), 20f, 50f, false, Offset(c.x - m * 0.08f * (1 + w), c.y - m * 0.08f * (1 + w)), Size(m * 0.16f * (1 + w), m * 0.16f * (1 + w)), style = Stroke(1.6f * density, cap = StrokeCap.Round))
    }
}

private fun DrawScope.storeDrop(t: Float, color: Color, a: Float) {
    val fade = 1f - window(t, 0.85f, 1f)
    val m = size.minDimension
    // A store tray at the bottom-end corner, drawn in from the start.
    val tc = Offset(center.x + m * 0.30f, center.y + m * 0.36f)
    val tw = m * 0.14f
    val th = m * 0.07f
    val draw = ease(window(t, 0f, 0.3f))
    val tray = Path().apply {
        moveTo(tc.x - tw, tc.y - th)
        lineTo(tc.x - tw + (tw * 0.25f) * draw, tc.y - th + th * 2 * draw)
        if (draw >= 1f) { lineTo(tc.x + tw * 0.75f, tc.y + th); lineTo(tc.x + tw, tc.y - th) }
    }
    drawPath(tray, Color.White.copy(alpha = 0.95f * a * fade), style = Stroke(2.2f * density, cap = StrokeCap.Round))
    if (draw >= 1f) drawLine(color.copy(alpha = 0.9f * a * fade), Offset(tc.x - tw * 1.15f, tc.y - th), Offset(tc.x + tw * 1.15f, tc.y - th), 2.2f * density, StrokeCap.Round)
    // A parcel (download arrow in a box) falls from the top into the tray and bounces once.
    val drop = window(t, 0.2f, 0.65f)
    val y0 = center.y - m * 0.42f
    val y1 = tc.y - th * 1.6f
    val bounce = if (drop >= 1f) sin(window(t, 0.65f, 0.85f) * PI).toFloat() * m * 0.05f else 0f
    val pc = Offset(tc.x, y0 + (y1 - y0) * ease(drop) - bounce)
    val ps = m * 0.06f
    val pa = (if (drop < 1f) 1f else 1f - window(t, 0.75f, 0.95f)) * a
    if (drop > 0f && pa > 0f) {
        drawRect(color.copy(alpha = pa), Offset(pc.x - ps, pc.y - ps), Size(ps * 2, ps * 2))
        drawRect(Color.White.copy(alpha = 0.9f * pa), Offset(pc.x - ps, pc.y - ps), Size(ps * 2, ps * 2), style = Stroke(1.2f * density))
        drawLine(Color.White.copy(alpha = pa), Offset(pc.x, pc.y - ps * 0.55f), Offset(pc.x, pc.y + ps * 0.5f), 1.8f * density, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = pa), Offset(pc.x - ps * 0.45f, pc.y + ps * 0.05f), Offset(pc.x, pc.y + ps * 0.5f), 1.8f * density, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = pa), Offset(pc.x + ps * 0.45f, pc.y + ps * 0.05f), Offset(pc.x, pc.y + ps * 0.5f), 1.8f * density, StrokeCap.Round)
    }
    // Sparkle on landing at the top-start corner, as the other signatures do.
    val spark = window(t, 0.62f, 0.9f)
    if (spark > 0f) drawSparkle(Offset(center.x - m * 0.34f, center.y - m * 0.34f), m * 0.06f * spark, Color.White.copy(alpha = (1f - spark) * a))
}

private fun DrawScope.moonLap(t: Float, color: Color, a: Float) {
    val rx = size.minDimension * 0.48f
    val ry = size.minDimension * 0.17f
    val lap = ease(t)
    val fade = 1f - window(t, 0.85f, 1f)
    rotate(-20f, center) {
        drawOval(Color.White.copy(alpha = 0.35f * a * fade), Offset(center.x - rx, center.y - ry), Size(rx * 2, ry * 2), style = Stroke(1.2f * density))
        for (i in 0 until 4) {
            val ang = (lap * 2 * PI + i * PI / 2).toFloat()
            val c = Offset(center.x + rx * cos(ang), center.y + ry * sin(ang))
            val front = sin(ang) > 0
            drawCircle((if (i % 2 == 0) Color.White else color).copy(alpha = (if (front) 1f else 0.5f) * a * fade), (if (front) 3.2f else 2.4f) * density, c)
            // Short trail behind each moon.
            for (k in 1..4) {
                val ang2 = ang - k * 0.09f
                val c2 = Offset(center.x + rx * cos(ang2), center.y + ry * sin(ang2))
                drawCircle(color.copy(alpha = (0.4f - k * 0.08f) * a * fade), 1.6f * density, c2)
            }
        }
    }
}

private fun DrawScope.ringPulse(t: Float, color: Color, a: Float) {
    val r = size.minDimension * (0.3f + 0.2f * ease(t))
    drawCircle(color.copy(alpha = (1f - t) * 0.8f * a), r, center, style = Stroke(2f * density))
}
