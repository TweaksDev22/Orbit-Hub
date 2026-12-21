package app.orbit.hub.ui.fx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.min

/** Items rise out of the page and settle flat, staggered by their position. */
fun Modifier.flyIn(index: Int, enabled: Boolean = true, key: Any? = null): Modifier = composed {
    if (!enabled) return@composed this
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        if (progress.value < 1f) {
            delay(min(index, 12) * 16L)
            progress.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 14.dp.toPx()
        rotationX = (1f - p) * -6f
        scaleX = 0.98f + 0.02f * p
        scaleY = 0.98f + 0.02f * p
        cameraDistance = 12f * density
        transformOrigin = TransformOrigin(0.5f, 0f)
    }
}

/** Wraps [content] so it rises into place; a composable form of [flyIn] for list items. */
@androidx.compose.runtime.Composable
fun FlyIn(index: Int, content: @androidx.compose.runtime.Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(Modifier.flyIn(index)) { content() }
}
