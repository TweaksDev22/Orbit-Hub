package app.orbit.hub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.HubApp
import app.orbit.hub.ui.fx.GlassSurface
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.theme.LocalPalette

/**
 * Invites the user to install the core set in one tap. The core apps appear as glass beads on
 * an orbit line that lights up to the next bead as each one lands on the device.
 */
@Composable
fun InstallAllBanner(
    apps: List<HubApp>,
    /** 0..1 completion per app id: 1 when installed, a download fraction while running, 0 otherwise. */
    progressOf: (String) -> Float,
    missing: Int,
    busy: Boolean,
    onInstallAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pal = LocalPalette.current
    GlassSurface(modifier.fillMaxWidth(), tint = pal.nebula.copy(alpha = 0.20f), contentPadding = PaddingValues(16.dp)) {
        Column {
            Text(stringResource(R.string.install_all_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                pluralStringResource(R.plurals.install_all_body, missing, missing),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Beads(apps, progressOf, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                GlassButton(stringResource(R.string.install_all_action), onInstallAll, enabled = !busy)
            }
        }
    }
}

@Composable
private fun Beads(apps: List<HubApp>, progressOf: (String) -> Float, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The line reaches bead i once every app before it is installed; the running download adds its fraction.
    val target = run {
        var reached = 0f
        for (i in apps.indices) {
            val p = progressOf(apps[i].id).coerceIn(0f, 1f)
            if (p >= 1f) reached = i.toFloat() + (if (i < apps.lastIndex) 1f else 0f) else { reached = i + p; break }
        }
        (reached / (apps.size - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    val fill by animateFloatAsState(target, tween(600), label = "orbit-line")
    Row(
        modifier.drawBehind {
            val y = size.height / 2
            val x0 = if (rtl) size.width else 0f
            val x1 = if (rtl) 0f else size.width
            drawLine(Color.White.copy(alpha = 0.18f), Offset(x0, y), Offset(x1, y), 2f * density, StrokeCap.Round)
            val xe = x0 + (x1 - x0) * fill
            if (fill > 0f) {
                drawLine(Brush.horizontalGradient(listOf(pal.nebula, pal.accent)), Offset(x0, y), Offset(xe, y), 3f * density, StrokeCap.Round)
                drawCircle(Brush.radialGradient(listOf(pal.accent.copy(alpha = 0.7f), Color.Transparent), center = Offset(xe, y), radius = 10f * density), 10f * density, Offset(xe, y))
            }
        },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.forEach { app ->
            val done = progressOf(app.id) >= 1f
            Box(
                Modifier.size(36.dp).liquidGlass(CircleShape, strength = if (done) 1.4f else 0.8f, shadow = false)
                    .drawBehind { if (done) drawCircle(pal.accent.copy(alpha = 0.8f), size.minDimension / 2, center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f * density)) },
                contentAlignment = Alignment.Center,
            ) { AppIcon(app.id, app, size = 24.dp) }
        }
    }
}
