package app.orbit.hub.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.ui.fx.GlassCapsule
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.theme.LocalPalette
import app.orbit.hub.ui.theme.OrbitColors
import java.util.Locale

/** A glass pill naming an app's install state; it breathes softly while an update is waiting. */
@Composable
fun StatusChip(status: AppStatus, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val (label, color) = when (status) {
        AppStatus.NOT_INSTALLED -> stringResource(R.string.status_not_installed) to MaterialTheme.colorScheme.onSurfaceVariant
        AppStatus.UPDATE -> stringResource(R.string.status_update) to OrbitColors.Amber
        AppStatus.UP_TO_DATE -> stringResource(R.string.status_up_to_date) to pal.accent
    }
    val breathing = status == AppStatus.UPDATE && LocalAmbientMotion.current
    val breathe by rememberInfiniteTransition(label = "chip").animateFloat(
        0.75f, 1f, infiniteRepeatable(tween(if (breathing) 2400 else 1_000_000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe",
    )
    GlassPill(label, color, modifier.graphicsLayer { alpha = if (breathing) breathe else 1f })
}

/** Shown in the hero when the catalog could not be refreshed and a cached copy is on screen. */
@Composable
fun OfflineChip(modifier: Modifier = Modifier) {
    GlassPill(stringResource(R.string.offline_cached), OrbitColors.Coral, modifier, icon = {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, Modifier.size(14.dp), tint = OrbitColors.Coral)
    })
}

/** "12.3K downloads" as a small glass stat; call only when the count is known. */
@Composable
fun DownloadsStat(count: Long, modifier: Modifier = Modifier) {
    GlassPill(stringResource(R.string.downloads_count, compactCount(count)), MaterialTheme.colorScheme.onSurfaceVariant, modifier, icon = {
        Icon(Icons.Outlined.Download, contentDescription = null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    })
}

/** 1234 -> "1.2K", 2_500_000 -> "2.5M" (localized suffixes), below 1000 the plain number. */
@Composable
fun compactCount(n: Long): String {
    val locale: Locale = LocalConfiguration.current.locales[0]
    fun one(v: Double) = String.format(locale, "%.1f", v).removeSuffix(".0").removeSuffix("٫0")
    return when {
        n >= 1_000_000 -> stringResource(R.string.count_millions, one(n / 1_000_000.0))
        n >= 1_000 -> stringResource(R.string.count_thousands, one(n / 1_000.0))
        else -> String.format(locale, "%d", n)
    }
}

/** A capsule of light glass with a coloured dot or icon and a label. */
@Composable
fun GlassPill(text: String, color: Color, modifier: Modifier = Modifier, icon: (@Composable () -> Unit)? = null) {
    Row(
        modifier
            .liquidGlass(GlassCapsule, tint = color.copy(alpha = 0.12f), shadow = false, blur = false)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) icon() else Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}
