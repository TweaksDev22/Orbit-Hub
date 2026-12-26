package app.orbit.hub.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.HubApp
import app.orbit.hub.ui.fx.OrbitLogo
import app.orbit.hub.ui.parseColor

/** The bundled launcher artwork for a catalog app id, or null for ids this build does not know. */
@DrawableRes
fun appIconRes(appId: String): Int? = when (appId) {
    "services" -> R.drawable.ic_app_services
    "companion" -> R.drawable.ic_app_companion
    "manager" -> R.drawable.ic_app_manager
    "files" -> R.drawable.ic_app_files
    "stream" -> R.drawable.ic_app_stream
    "stream-tv" -> R.drawable.ic_app_stream_tv
    "apkorbit" -> R.drawable.ic_app_apkorbit
    "hub", "hub-tv" -> R.drawable.ic_app_hub
    else -> null
}

/** The launcher background colour each app ships with; used when the catalog gives no colour. */
private fun defaultTint(appId: String): Color = when (appId) {
    "services" -> Color(0xFF262A86)
    "companion" -> Color(0xFFC0CA33)
    "manager" -> Color(0xFF2A2A9E)
    "files" -> Color(0xFF2E3A8F)
    "stream" -> Color(0xFF1E3A8A)
    "stream-tv" -> Color(0xFF0F2A6B)
    "apkorbit" -> Color(0xFF151D57)
    "hub", "hub-tv" -> Color(0xFF312E81)
    else -> Color(0xFF2E3A8F)
}

/**
 * A rounded tile showing an app's adaptive-icon foreground over its brand colour, the way a
 * launcher would. Unknown ids get the generic Orbit planet.
 */
@Composable
fun AppIcon(appId: String, app: HubApp?, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val base = parseColor(app?.color, defaultTint(appId))
    val shape = RoundedCornerShape(size * 0.28f)
    val res = appIconRes(appId)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(base.lighten(0.18f), base, base.darken(0.35f))))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (res != null) {
            // Adaptive foregrounds keep their art inside the central 66 of 108 dp: zoom to match a launcher's crop.
            Image(
                painterResource(res),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.45f; scaleY = 1.45f },
            )
        } else {
            OrbitLogo(Modifier.fillMaxSize(), animated = false, glow = false, badge = false)
        }
    }
}

private fun Color.lighten(f: Float) = Color(
    red + (1f - red) * f, green + (1f - green) * f, blue + (1f - blue) * f, alpha,
)

private fun Color.darken(f: Float) = Color(red * (1f - f), green * (1f - f), blue * (1f - f), alpha)
