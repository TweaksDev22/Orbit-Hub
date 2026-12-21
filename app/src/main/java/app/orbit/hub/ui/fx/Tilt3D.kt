package app.orbit.hub.ui.fx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Leans the content toward the finger while pressed and springs back on release, with a glossy
 * highlight that follows the touch. When [deviceTilt] is given the content also leans gently
 * with the phone. Clicks and scrolling keep working: the gesture is observed, not consumed.
 */
fun Modifier.tilt3D(
    enabled: Boolean = true,
    maxDegrees: Float = 4f,
    deviceTilt: Offset = Offset.Zero,
    deviceFactor: Float = 0.35f,
    glare: Boolean = true,
    pressScale: Float = 0.985f,
): Modifier = composed {
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }
    var pressed by remember { mutableStateOf(false) }
    var glarePos by remember { mutableStateOf(Offset(0.5f, 0.3f)) }
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(if (pressed) pressScale else 1f, spring(stiffness = Spring.StiffnessMedium), label = "scale")
    val glareStrength by animateFloatAsState(if (pressed) 1f else 0f, spring(stiffness = Spring.StiffnessLow), label = "glare")

    this
        .pointerInput(enabled, maxDegrees) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                pressed = true
                fun aim(pos: Offset) {
                    val nx = ((pos.x / size.width) - 0.5f) * 2f
                    val ny = ((pos.y / size.height) - 0.5f) * 2f
                    glarePos = Offset(pos.x / size.width, pos.y / size.height)
                    scope.launch { rotY.animateTo(nx * maxDegrees, spring(stiffness = Spring.StiffnessMedium)) }
                    scope.launch { rotX.animateTo(-ny * maxDegrees, spring(stiffness = Spring.StiffnessMedium)) }
                }
                aim(down.position)
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    aim(change.position)
                }
                pressed = false
                val back = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                scope.launch { rotX.animateTo(0f, back) }
                scope.launch { rotY.animateTo(0f, back) }
            }
        }
        .graphicsLayer {
            val dx = if (pressed) 0f else deviceTilt.x * maxDegrees * deviceFactor
            val dy = if (pressed) 0f else -deviceTilt.y * maxDegrees * deviceFactor
            rotationX = rotX.value + dy
            rotationY = rotY.value + dx
            scaleX = scale
            scaleY = scale
            cameraDistance = 14f * density
        }
        .drawWithContent {
            drawContent()
            if (glare && glareStrength > 0.01f) {
                val intensity = (abs(rotX.value) + abs(rotY.value)) / (2f * maxDegrees)
                val alpha = (0.05f + 0.12f * intensity) * glareStrength
                drawRect(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = alpha), Color.Transparent),
                        center = Offset(glarePos.x * size.width, glarePos.y * size.height),
                        radius = size.maxDimension * 0.9f,
                    ),
                )
            }
        }
}
