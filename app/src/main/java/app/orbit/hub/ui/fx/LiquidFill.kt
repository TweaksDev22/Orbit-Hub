package app.orbit.hub.ui.fx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

/** How the liquid behaves on top of its level. */
enum class LiquidMode { FILLING, SHIMMER, SETTLED, DRAINING }

/** The running wave phase shared by every liquid on a screen (one infinite transition). */
@Composable
fun rememberLiquidPhase(enabled: Boolean = LocalAmbientMotion.current): State<Float> =
    rememberInfiniteTransition(label = "liquid").animateFloat(
        0f, 1f, infiniteRepeatable(tween(if (enabled) 2400 else 1_000_000, easing = LinearEasing), RepeatMode.Restart), label = "phase",
    )

/**
 * Fills the content's background from the bottom with a translucent liquid of [color] up to
 * [level] (0..1), with a gentle sine wave on the surface. FILLING animates the level with a
 * spring; SHIMMER adds a travelling gloss; SETTLED flattens the wave and glows; DRAINING
 * (used for failures) turns the colour coral and sinks the level to zero.
 */
fun Modifier.liquidFill(level: Float, color: Color, mode: LiquidMode, phase: Float): Modifier = composed {
    val target = if (mode == LiquidMode.DRAINING) 0f else level.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        target,
        if (mode == LiquidMode.DRAINING) tween(650) else spring(dampingRatio = 0.9f, stiffness = 60f),
        label = "level",
    )
    val waveAmp by animateFloatAsState(if (mode == LiquidMode.SETTLED) 0.2f else 1f, tween(500), label = "amp")
    val glow by animateFloatAsState(if (mode == LiquidMode.SETTLED) 1f else 0f, tween(500), label = "glow")
    val liquid = if (mode == LiquidMode.DRAINING) Color(0xFFFB7185) else color
    drawBehind {
        if (animated <= 0.001f) return@drawBehind
        val surfaceY = size.height * (1f - animated)
        val amp = 3.5f * density * waveAmp
        val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(0f, surfaceY)
            var x = 0f
            val step = size.width / 24f
            while (x <= size.width + step) {
                val y = surfaceY + amp * sin(2 * PI * (x / size.width * 1.5f + phase)).toFloat() +
                    amp * 0.5f * sin(2 * PI * (x / size.width * 3f - phase * 1.7f)).toFloat()
                lineTo(x, y)
                x += step
            }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(path, Brush.verticalGradient(listOf(liquid.copy(alpha = 0.22f + 0.1f * glow), liquid.copy(alpha = 0.40f + 0.1f * glow)), startY = surfaceY, endY = size.height))
        // Bright meniscus line on the surface.
        drawPath(path, Color.White.copy(alpha = 0.18f + 0.12f * glow), style = Stroke(width = 1.2f * density))
        if (mode == LiquidMode.SHIMMER) {
            val x = size.width * ((phase * 2f) % 1f)
            drawRect(
                Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent), start = Offset(x - 80f, surfaceY), end = Offset(x + 80f, size.height)),
                topLeft = Offset(0f, surfaceY), size = Size(size.width, size.height - surfaceY),
            )
        }
    }
}
