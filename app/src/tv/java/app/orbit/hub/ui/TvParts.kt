package app.orbit.hub.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.theme.LocalPalette
import kotlin.random.Random

/*
 * The pieces of the television interface. Everything here is drawn once and then left alone: no looping
 * animation, no blur. A focus change only moves a graphics layer, so it stays smooth on slow boxes.
 */

/** The space backdrop, painted once. */
@Composable
fun TvBackdrop(content: @Composable BoxScope.() -> Unit) {
    val pal = LocalPalette.current
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val rnd = Random(42)
            val sky = Brush.verticalGradient(listOf(pal.spaceTop, pal.spaceBottom))
            val nebula = Brush.radialGradient(listOf(pal.nebula.copy(alpha = 0.26f), Color.Transparent), Offset(size.width * 0.2f, 0f), size.width * 0.6f)
            val aurora = Brush.radialGradient(listOf(pal.accent.copy(alpha = 0.12f), Color.Transparent), Offset(size.width * 0.95f, size.height), size.width * 0.5f)
            val stars = List(90) { Triple(Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height), (0.5f + rnd.nextFloat()) * density, 0.08f + rnd.nextFloat() * 0.28f) }
            onDrawBehind {
                drawRect(sky); drawRect(nebula); drawRect(aurora)
                for ((at, radius, alpha) in stars) drawCircle(Color.White, radius, at, alpha)
            }
        },
    ) { content() }
}

/** The one focus treatment: the element grows and is solid white, readable from across a room. */
@Composable
fun TvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    /** The main action of a screen is filled even without focus. */
    primary: Boolean = false,
    selected: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, tween(120), label = "focus")
    val scheme = MaterialTheme.colorScheme
    val ink = when { focused -> Color(0xFF0B1030); primary -> scheme.onPrimary; selected -> scheme.primary; else -> scheme.onSurface }
    Row(
        modifier
            .onFocusChanged { focused = it.isFocused }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(ButtonShape)
            .background(when { focused -> Color.White; primary -> scheme.primary; selected -> scheme.primary.copy(alpha = 0.24f); else -> Color.White.copy(alpha = 0.10f) })
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, Modifier.size(20.dp), tint = ink)
        Text(text, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private val ButtonShape = RoundedCornerShape(14.dp)

/** A small coloured label ("Update available"). */
@Composable
fun TvPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text, modifier.clip(CircleShape).background(color.copy(alpha = 0.20f)).padding(horizontal = 12.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1,
    )
}

/** Progress of a running task, or null when it has none to show. Checking and installing count as nearly there. */
fun TaskState?.fraction(): Float? = when (this) {
    is TaskState.Downloading -> progress * 0.94f
    TaskState.Verifying -> 0.96f
    TaskState.Installing -> 0.98f
    TaskState.Done -> 1f
    is TaskState.Failed, null -> null
}

/** True while a task cannot be started again. */
val TaskState?.running: Boolean get() = this != null && this !is TaskState.Failed && this !is TaskState.Done

@Composable
fun TvProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    val color = LocalPalette.current.accent
    Box(
        modifier.fillMaxWidth().height(6.dp).drawBehind {
            val r = CornerRadius(size.height / 2)
            drawRoundRect(Color.White.copy(alpha = 0.18f), cornerRadius = r)
            val w = size.width * fraction.coerceIn(0f, 1f)
            drawRoundRect(color, topLeft = Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f, 0f), size = Size(w, size.height), cornerRadius = r)
        },
    )
}

/** Focuses this element as soon as it is laid out; a screen without focus ignores the remote. */
suspend fun FocusRequester.focusWhenReady() {
    repeat(20) {
        withFrameNanos { }
        if (runCatching { requestFocus() }.getOrDefault(false)) return
    }
}
