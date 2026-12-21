package app.orbit.hub.ui.fx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Particle(val angle: Float, val speed: Float, val size: Float, val spin: Float, val delay: Float)

/**
 * A short burst of 12 sparkles rising from [origin] (fractions of the canvas) each time
 * [trigger] changes to a non-zero value. Draws nothing while idle.
 */
@Composable
fun SparkleBurst(trigger: Int, color: Color, modifier: Modifier = Modifier, origin: Offset = Offset(0.8f, 0.8f)) {
    val progress = remember { Animatable(1f) }
    val particles = remember(trigger) {
        val rnd = Random(trigger)
        List(12) {
            Particle(
                angle = (-100f - rnd.nextFloat() * 80f) * (PI / 180f).toFloat(),
                speed = 0.55f + rnd.nextFloat() * 0.6f,
                size = 2.5f + rnd.nextFloat() * 3f,
                spin = rnd.nextFloat() * 360f,
                delay = rnd.nextFloat() * 0.2f,
            )
        }
    }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900))
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val o = Offset(size.width * origin.x, size.height * origin.y)
        for (s in particles) {
            val t = ((p - s.delay) / (1f - s.delay)).coerceIn(0f, 1f)
            if (t <= 0f) continue
            val dist = s.speed * size.minDimension * 0.9f * (1f - (1f - t) * (1f - t))
            val pos = o + Offset(cos(s.angle) * dist, sin(s.angle) * dist + 40f * t * t * density)
            val alpha = (1f - t) * (if (t < 0.15f) t / 0.15f else 1f)
            drawSparkle(pos, s.size * density * (1f - 0.4f * t), color.copy(alpha = alpha), s.spin + t * 180f)
        }
    }
}

/** Four-point sparkle, rotated by [degrees]. */
fun DrawScope.drawSparkle(c: Offset, s: Float, color: Color, degrees: Float = 0f) {
    val a = degrees * (PI / 180f).toFloat()
    fun pt(dx: Float, dy: Float) = Offset(c.x + dx * cos(a) - dy * sin(a), c.y + dx * sin(a) + dy * cos(a))
    val path = Path().apply {
        val top = pt(0f, -s); val right = pt(s, 0f); val bottom = pt(0f, s); val left = pt(-s, 0f)
        moveTo(top.x, top.y)
        quadraticTo(c.x, c.y, right.x, right.y)
        quadraticTo(c.x, c.y, bottom.x, bottom.y)
        quadraticTo(c.x, c.y, left.x, left.y)
        quadraticTo(c.x, c.y, top.x, top.y)
        close()
    }
    drawPath(path, color)
}
