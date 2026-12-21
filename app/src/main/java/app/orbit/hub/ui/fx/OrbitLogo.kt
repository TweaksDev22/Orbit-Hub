package app.orbit.hub.ui.fx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import app.orbit.hub.ui.theme.LocalPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * The app mark, drawn exactly like the launcher icon: a pearl planet with a tilted orbit ring, a
 * small moon on the ring and sparkle stars, on the palette's gradient disc. The moon circles the
 * planet slowly and the glow breathes; it leans with the device like the rest of the UI.
 *
 * Geometry is the launcher artwork's 108-unit grid scaled to the composable, so the two can never
 * drift apart again.
 */
@Composable
fun OrbitLogo(
    modifier: Modifier = Modifier,
    tilt: Offset = Offset.Zero,
    animated: Boolean = true,
    glow: Boolean = true,
    /** Draw the palette-coloured disc behind the planet (the icon's background). */
    badge: Boolean = true,
    /** 0..1 assembly progress for the intro: the planet fades in first, then the ring sweeps round, then moon and stars. */
    reveal: Float = 1f,
    /** Extra rotation in degrees around the centre (the planet spins on refresh). */
    spin: Float = 0f,
) {
    val planetA = (reveal / 0.5f).coerceIn(0f, 1f)
    val ringF = ((reveal - 0.45f) / 0.4f).coerceIn(0f, 1f)
    val detailA = ((reveal - 0.8f) / 0.2f).coerceIn(0f, 1f)
    val palette = LocalPalette.current
    val transition = rememberInfiniteTransition(label = "logo")
    val orbit by transition.animateFloat(
        0f, 360f, infiniteRepeatable(tween(if (animated) 14_000 else 1_000_000, easing = LinearEasing)), label = "orbit",
    )
    val breathe by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "breathe",
    )
    Box(
        modifier.graphicsLayer {
            rotationX = -tilt.y * 10f
            rotationY = tilt.x * 10f
            rotationZ = spin
            cameraDistance = 12f * density
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val c = center
            // Disc radius leaves room for the glow; `k` maps the icon's 108 grid to pixels.
            val discR = size.minDimension * 0.41f
            val k = discR / 54f
            fun g(x: Float, y: Float) = Offset(c.x + (x - 54f) * k, c.y + (y - 54f) * k)

            if (glow) {
                val gr = size.minDimension * (0.47f + 0.03f * breathe)
                drawCircle(
                    Brush.radialGradient(listOf(palette.nebula.copy(alpha = (0.30f + 0.12f * breathe) * planetA), Color.Transparent), center = c, radius = gr),
                    radius = gr, center = c,
                )
            }
            if (badge && planetA > 0f) {
                drawCircle(
                    Brush.linearGradient(listOf(palette.nebula, palette.primaryContainerDark, palette.spaceTop), start = g(0f, 0f), end = g(108f, 108f)),
                    discR, c, alpha = planetA,
                )
                drawCircle(Brush.radialGradient(listOf(palette.accent.copy(alpha = 0.45f), Color.Transparent), center = g(84f, 24f), radius = 46f * k), 46f * k, g(84f, 24f), alpha = planetA)
                drawCircle(Brush.radialGradient(listOf(palette.nebula.copy(alpha = 0.35f), Color.Transparent), center = g(22f, 92f), radius = 40f * k), 40f * k, g(22f, 92f), alpha = planetA)
                drawCircle(Color.White.copy(alpha = 0.10f * planetA), discR, c, style = Stroke(width = 1.2f * k))
            }
            if (planetA <= 0f) return@Canvas

            val pc = g(54f, 55f)
            val pr = 23f * k
            // Soft shadow under the planet.
            drawCircle(Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent), center = g(55f, 58f), radius = 31f * k), 31f * k, g(55f, 58f), alpha = planetA)

            val ringRx = 32f * k
            val ringRy = 11f * k
            val ringStroke = 5f * k
            val ringBrush = Brush.linearGradient(
                listOf(Color(0xFFC9D0EE).copy(alpha = 0.6f), Color.White.copy(alpha = 0.85f), Color(0xFFC9D0EE).copy(alpha = 0.6f)),
                start = Offset(pc.x - ringRx, pc.y), end = Offset(pc.x + ringRx, pc.y),
            )
            // Moon position on the ring (in the ring's own, un-tilted frame).
            val theta = Math.toRadians((146.0 + orbit))
            val moonLocal = Offset(pc.x + ringRx * cos(theta).toFloat(), pc.y + ringRy * sin(theta).toFloat())
            val moonBehind = sin(theta) < 0
            val moon = rotatePoint(moonLocal, pc, -20f)
            val moonR = 4.2f * k * (if (moonBehind) 0.85f else 1f)
            val ringSweep = 360f * ringF

            // Back half of the ring, then the moon when it is behind the planet.
            if (ringF > 0f) rotate(-20f, pc) {
                clipRect(top = pc.y - ringRy * 3f, bottom = pc.y, left = pc.x - ringRx * 2f, right = pc.x + ringRx * 2f) {
                    drawArc(ringBrush, 180f, ringSweep, false, Offset(pc.x - ringRx, pc.y - ringRy), Size(ringRx * 2, ringRy * 2), style = Stroke(ringStroke))
                }
            }
            if (moonBehind && detailA > 0f) drawMoon(moon, moonR, 0.7f * detailA)

            // Pearl planet with its lit side and a shaded rim.
            drawCircle(
                Brush.radialGradient(
                    0f to Color.White, 0.42f to Color(0xFFF3F5FD), 0.78f to Color(0xFFC5CCE6), 1f to Color(0xFF7C86B4),
                    center = g(46f, 46f), radius = 37f * k,
                ),
                pr, pc, alpha = planetA,
            )
            drawCircle(
                Brush.radialGradient(0.72f to Color.Transparent, 1f to Color(0xFF1B2048).copy(alpha = 0.30f), center = g(47f, 47f), radius = 32f * k),
                pr, pc, alpha = planetA,
            )
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), Color.Transparent), center = g(45.5f, 45.5f), radius = 10f * k), 10f * k, g(45.5f, 45.5f), alpha = planetA)

            // Front half of the ring and the moon in front.
            if (ringF > 0f) rotate(-20f, pc) {
                clipRect(top = pc.y, bottom = pc.y + ringRy * 3f, left = pc.x - ringRx * 2f, right = pc.x + ringRx * 2f) {
                    drawArc(ringBrush, 0f, ringSweep, false, Offset(pc.x - ringRx, pc.y - ringRy), Size(ringRx * 2, ringRy * 2), style = Stroke(ringStroke))
                }
            }
            if (detailA <= 0f) return@Canvas
            if (!moonBehind) drawMoon(moon, moonR, detailA)

            // Sparkle stars.
            val twinkle = 0.7f + 0.3f * breathe
            drawStar(g(77f, 34.5f), 3.2f * k, Color.White.copy(alpha = twinkle * detailA))
            drawStar(g(33.5f, 36.5f), 2.3f * k, Color.White.copy(alpha = 0.85f * (1.3f - twinkle * 0.5f) * detailA))
            drawStar(g(81f, 72f), 2f * k, Color.White.copy(alpha = 0.8f * twinkle * detailA))
        }
    }
}

private fun DrawScope.drawMoon(p: Offset, r: Float, alpha: Float) {
    drawCircle(Color.Black.copy(alpha = 0.18f * alpha), r * 1.25f, p)
    drawCircle(
        Brush.radialGradient(listOf(Color.White, Color(0xFFCBD2EC), Color(0xFF8A94C2)), center = Offset(p.x - r * 0.35f, p.y - r * 0.35f), radius = r * 1.4f),
        r, p, alpha = alpha,
    )
}

/** A four-point sparkle, the same shape as the launcher icon's stars. */
private fun DrawScope.drawStar(c: Offset, s: Float, color: Color) {
    val path = Path().apply {
        moveTo(c.x, c.y - s)
        quadraticTo(c.x, c.y, c.x + s, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + s)
        quadraticTo(c.x, c.y, c.x - s, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - s)
        close()
    }
    drawPath(path, color)
}

private fun rotatePoint(p: Offset, pivot: Offset, degrees: Float): Offset {
    val a = Math.toRadians(degrees.toDouble())
    val dx = p.x - pivot.x
    val dy = p.y - pivot.y
    return Offset(
        pivot.x + (dx * cos(a) - dy * sin(a)).toFloat(),
        pivot.y + (dx * sin(a) + dy * cos(a)).toFloat(),
    )
}
