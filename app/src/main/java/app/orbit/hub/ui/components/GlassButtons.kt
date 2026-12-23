package app.orbit.hub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import app.orbit.hub.ui.fx.GlassCapsule
import app.orbit.hub.ui.fx.GlossOverlay
import app.orbit.hub.ui.fx.LocalTilt
import app.orbit.hub.ui.fx.focusGlow
import app.orbit.hub.ui.fx.glassPress
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.fx.onPrimaryGlass
import app.orbit.hub.ui.fx.primaryGlassBrush
import app.orbit.hub.ui.theme.LocalDarkTheme

/** How a glass capsule button is filled. */
enum class GlassStyle { PRIMARY, TONAL, OUTLINED }

/**
 * A capsule button in Liquid Glass. PRIMARY is accent-tinted glass with a glossy highlight that
 * follows the device tilt; TONAL is clear glass; OUTLINED is only the specular border. D-pad or
 * keyboard focus draws the accent ring of [focusGlow] around the capsule.
 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassStyle.PRIMARY,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val dark = LocalDarkTheme.current
    val tilt = LocalTilt.current.value
    val primaryBrush = primaryGlassBrush()
    val onPrimary = onPrimaryGlass()
    val contentColor = when (style) {
        GlassStyle.PRIMARY -> onPrimary
        GlassStyle.TONAL, GlassStyle.OUTLINED -> MaterialTheme.colorScheme.primary
    }
    val base = modifier
        .glassPress(interaction, 0.96f)
        .focusGlow(GlassCapsule, scale = 1.04f)
        .defaultMinSize(minHeight = if (compact) 36.dp else 44.dp)
    val filled = when (style) {
        GlassStyle.PRIMARY -> base.clip(GlassCapsule).background(primaryBrush)
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.1f))), GlassCapsule)
            .drawWithContent {
                drawContent()
                drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent), center = Offset(size.width * (0.5f + tilt.x * 0.4f), size.height * 0.1f), radius = size.width * 0.7f))
            }
        GlassStyle.TONAL -> base.liquidGlass(GlassCapsule, strength = 1.3f, shadow = false)
        GlassStyle.OUTLINED -> base.clip(GlassCapsule)
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = if (dark) 0.5f else 0.9f), MaterialTheme.colorScheme.outlineVariant)), GlassCapsule)
    }
    Box(
        filled.clickable(interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 6.dp else 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (style == GlassStyle.PRIMARY) GlossOverlay(GlassCapsule)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, Modifier.size(18.dp), tint = contentColor.copy(alpha = if (enabled) 1f else 0.5f))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = if (enabled) 1f else 0.5f),
                maxLines = 1,
            )
        }
    }
}
