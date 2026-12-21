package app.orbit.hub.ui.fx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orbit.hub.ui.theme.LocalDarkTheme
import app.orbit.hub.ui.theme.LocalPalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

/** The backdrop every glass surface blurs; provided by the root once the starfield is a haze source. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

val GlassCardShape = RoundedCornerShape(28.dp)
val GlassCapsule = CircleShape

/**
 * Liquid Glass: a real backdrop blur (Haze; a tinted scrim on API < 31) under a translucent fill,
 * a specular 1dp border brightest at the top-start edge, a soft inner highlight band, a faint
 * accent-coloured shadow and a refractive highlight that drifts with the device tilt.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
fun Modifier.liquidGlass(
    shape: Shape = GlassCardShape,
    tint: Color? = null,
    /** 0..1: how much white (dark mode) or ink (light mode) sits in the fill. */
    strength: Float = 1f,
    blur: Boolean = true,
    shadow: Boolean = true,
): Modifier = composed {
    val dark = LocalDarkTheme.current
    val pal = LocalPalette.current
    val haze = LocalHazeState.current
    val tilt = LocalTilt.current.value
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fill = tint ?: if (dark) Color.White.copy(alpha = 0.10f * strength) else Color(0xFF1B1F3B).copy(alpha = 0.06f * strength)
    val containerColor = if (dark) Color(0xFF141838) else Color(0xFFF4F6FF)
    val edgeBright = if (dark) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.95f)
    val edgeDim = if (dark) Color.White.copy(alpha = 0.08f) else Color(0xFF1B1F3B).copy(alpha = 0.10f)
    val highlight = if (dark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.75f)

    val base = if (shadow) {
        shadow(elevation = 14.dp, shape = shape, clip = false, ambientColor = pal.nebula.copy(alpha = 0.25f), spotColor = pal.accent.copy(alpha = 0.25f))
    } else this
    val blurred = if (blur && haze != null) {
        base.clip(shape).hazeEffect(state = haze, style = HazeMaterials.ultraThin(containerColor)) { blurRadius = 22.dp }
    } else {
        base.clip(shape).background(containerColor.copy(alpha = if (dark) 0.55f else 0.70f))
    }
    blurred
        .background(fill)
        .drawWithContent {
            drawContent()
            val sx = if (rtl) size.width else 0f
            // Refractive highlight: a broad soft spot that drifts with the tilt.
            val hx = size.width * (0.5f + (if (rtl) -tilt.x else tilt.x) * 0.25f)
            val hy = size.height * (0.15f - tilt.y * 0.2f)
            drawRect(
                Brush.radialGradient(
                    listOf(highlight.copy(alpha = highlight.alpha * 0.9f), Color.Transparent),
                    center = Offset(hx, hy), radius = size.maxDimension * 0.75f,
                ),
            )
            // Inner highlight band along the top.
            drawRect(Brush.verticalGradient(listOf(highlight, Color.Transparent), endY = size.height * 0.28f))
            // Specular border.
            drawOutline(
                shape.createOutline(size, layoutDirection, this),
                Brush.linearGradient(
                    0f to edgeBright, 0.45f to edgeDim, 1f to edgeDim.copy(alpha = edgeDim.alpha * 1.5f),
                    start = Offset(sx, 0f), end = Offset(size.width - sx, size.height),
                ),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
}

/** A glass pane with content padding; the building block of every card in the Hub. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = GlassCardShape,
    tint: Color? = null,
    strength: Float = 1f,
    shadow: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.liquidGlass(shape, tint, strength, shadow = shadow).padding(contentPadding), content = content)
}

/**
 * Squishes a surface while [interaction] is pressed (scale 0.98) and intensifies its highlight;
 * springs back on release. Use with the same interaction source as the clickable.
 */
fun Modifier.glassPress(interaction: MutableInteractionSource, pressScale: Float = 0.98f): Modifier = composed {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) pressScale else 1f, spring(dampingRatio = 0.7f, stiffness = 600f), label = "squish")
    val glow by animateFloatAsState(if (pressed) 1f else 0f, spring(stiffness = 400f), label = "glow")
    graphicsLayer { scaleX = scale; scaleY = scale }
        .drawWithContent {
            drawContent()
            if (glow > 0.01f) drawRect(Color.White.copy(alpha = 0.06f * glow))
        }
}

/** Accent-tinted glossy glass fill for primary buttons: a gradient from the palette primary into the accent. */
@Composable
fun primaryGlassBrush(): Brush {
    val pal = LocalPalette.current
    val dark = LocalDarkTheme.current
    val tilt = LocalTilt.current.value
    return remember(pal, dark, tilt.x) {
        val a = if (dark) pal.primaryDark else pal.primaryLight
        val b = if (dark) pal.nebula else pal.primaryLight.copy(alpha = 0.85f)
        Brush.linearGradient(
            0f to a.copy(alpha = 0.95f), (0.5f + tilt.x * 0.2f).coerceIn(0.2f, 0.8f) to b, 1f to pal.accent.copy(alpha = 0.85f),
        )
    }
}

/** The theme's primary text colour over [primaryGlassBrush]. */
@Composable
fun onPrimaryGlass(): Color = if (LocalDarkTheme.current) LocalPalette.current.onPrimaryDark else Color.White

/** A full-size glossy overlay that makes any shape read as a liquid-glass capsule. */
@Composable
fun GlossOverlay(shape: Shape, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().clip(shape)
            .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.30f), 0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.06f))),
    )
}

/** Soft darkening behind text-heavy blocks so body copy keeps AA contrast over bright nebulae. */
@Composable
fun textScrim(): Color = if (LocalDarkTheme.current) Color.Black.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.35f)
