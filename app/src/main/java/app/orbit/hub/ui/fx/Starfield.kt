package app.orbit.hub.ui.fx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import app.orbit.hub.ui.theme.LocalPalette
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val depth: Float, val size: Float, val phase: Float)

/**
 * The space backdrop behind the whole app: a gradient, two soft nebulae and three layers of
 * stars. Each layer shifts with the device tilt by a different amount, which reads as depth.
 */
@Composable
fun Starfield(
    tilt: Offset,
    dark: Boolean,
    modifier: Modifier = Modifier,
    /** Applied to the backdrop canvas only (the root marks it as the Haze blur source). */
    canvasModifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val field = remember {
        val rnd = Random(42)
        List(160) {
            Star(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                depth = 0.25f + rnd.nextFloat() * 0.75f,
                size = 0.6f + rnd.nextFloat() * 1.6f,
                phase = rnd.nextFloat(),
            )
        }
    }
    val pal = LocalPalette.current
    val twinkle by rememberInfiniteTransition(label = "twinkle").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    Box(modifier.fillMaxSize()) {
        Canvas(canvasModifier.fillMaxSize()) {
            val (top, bottom) = if (dark) pal.spaceTop to pal.spaceBottom else pal.dawnTop to pal.dawnBottom
            drawRect(Brush.verticalGradient(listOf(top, bottom)))
            val shift = 36.dp.toPx()
            drawNebula(
                center = Offset(size.width * 0.15f, size.height * 0.2f) + Offset(tilt.x, tilt.y) * shift * 0.6f,
                radius = size.width * 0.75f,
                color = pal.nebula.copy(alpha = if (dark) 0.22f else 0.10f),
            )
            drawNebula(
                center = Offset(size.width * 0.9f, size.height * 0.75f) + Offset(tilt.x, tilt.y) * shift * 0.9f,
                radius = size.width * 0.7f,
                color = pal.accent.copy(alpha = if (dark) 0.14f else 0.12f),
            )
            val starColor = if (dark) Color.White else pal.primaryLight
            for (s in field) {
                val a = 0.35f + 0.65f * ((sin(2 * PI * (twinkle + s.phase)).toFloat() + 1f) / 2f)
                val alpha = a * (if (dark) s.depth else s.depth * 0.35f)
                val p = Offset(s.x * size.width, s.y * size.height) + Offset(tilt.x, tilt.y) * shift * s.depth
                drawCircle(starColor.copy(alpha = alpha), radius = s.size.dp.toPx() * s.depth, center = p)
            }
        }
        content()
    }
}

private fun DrawScope.drawNebula(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = radius),
        radius = radius, center = center,
    )
}
