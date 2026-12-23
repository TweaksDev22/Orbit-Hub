package app.orbit.hub.ui.fx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import app.orbit.hub.model.FormFactor
import app.orbit.hub.ui.theme.LocalPalette

/** The device type the Hub runs on; the root provides it so screens can adapt to the 10-foot UI. */
val LocalFormFactor = staticCompositionLocalOf { FormFactor.PHONE }

/**
 * D-pad focus highlight in the glass style: when the element is focused (remote, keyboard or
 * game controller) it grows to [scale], a specular white-to-accent ring is drawn along [shape] and
 * the fill picks up a faint accent tint. Place it BEFORE the `clickable` / `focusable` modifier it
 * decorates (modifiers observe the focus of the ones to their right). With [deep] the highlight
 * also lights up when a descendant has focus, for wrappers around Material buttons.
 */
fun Modifier.focusGlow(shape: Shape = GlassCardShape, scale: Float = 1.02f, deep: Boolean = false): Modifier = composed {
    val pal = LocalPalette.current
    var focused by remember { mutableStateOf(false) }
    val amount by animateFloatAsState(if (focused) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 500f), label = "focus")
    onFocusChanged { focused = if (deep) it.hasFocus else it.isFocused }
        .graphicsLayer {
            val s = 1f + (scale - 1f) * amount
            scaleX = s; scaleY = s
        }
        .drawWithContent {
            drawContent()
            if (amount > 0.01f) {
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(outline, pal.accent.copy(alpha = 0.12f * amount))
                drawOutline(
                    outline,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.95f * amount), pal.accent.copy(alpha = 0.95f * amount), Color.White.copy(alpha = 0.6f * amount)),
                        start = Offset.Zero, end = Offset(size.width, size.height),
                    ),
                    style = Stroke(2.dp.toPx()),
                )
                // Soft outer glow so the focused element reads from across the room.
                drawOutline(outline, pal.accent.copy(alpha = 0.35f * amount), style = Stroke(6.dp.toPx()))
            }
        }
}

/** [focusGlow] for round elements: moons, dots and icon buttons. */
fun Modifier.focusGlowCircle(scale: Float = 1.08f, deep: Boolean = false): Modifier = focusGlow(CircleShape, scale, deep)

/**
 * Keeps a scrolling page readable on wide screens: on tablets and televisions the content is
 * centred and capped at 880 dp instead of stretching edge to edge; phones are unchanged.
 */
fun Modifier.pageWidth(): Modifier = composed {
    if (LocalFormFactor.current == FormFactor.PHONE) this
    else wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = 880.dp)
}

/** Standard 5 % overscan margin of a television (48 dp sides, 27 dp top and bottom). */
val TvOverscanHorizontal = 48.dp
val TvOverscanVertical = 27.dp
