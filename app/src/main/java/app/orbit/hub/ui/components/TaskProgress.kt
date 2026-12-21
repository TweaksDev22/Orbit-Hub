package app.orbit.hub.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.formatBytes
import app.orbit.hub.ui.fx.GlassCapsule
import app.orbit.hub.ui.fx.GlossOverlay
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.fx.shimmerSweep
import app.orbit.hub.ui.theme.LocalPalette
import app.orbit.hub.ui.theme.OrbitColors

/** A glass capsule whose accent "liquid" fills to [progress]; null shows a shimmering indeterminate bar. */
@Composable
fun GlassProgress(progress: Float?, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val animated by animateFloatAsState((progress ?: 1f).coerceIn(0f, 1f), tween(250), label = "progress")
    Box(
        modifier.fillMaxWidth().height(10.dp).liquidGlass(GlassCapsule, strength = 0.8f, shadow = false, blur = false)
            .shimmerSweep(progress == null && LocalAmbientMotion.current),
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(animated).clip(GlassCapsule)
                .background(Brush.horizontalGradient(listOf(pal.nebula, pal.accent))),
        ) { GlossOverlay(GlassCapsule) }
    }
}

/**
 * One running install task: percent and size while downloading, indeterminate bars while
 * verifying/installing, and the failure or success line afterwards.
 */
@Composable
fun TaskProgress(
    task: TaskState,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxWidth()) {
        when (task) {
            is TaskState.Downloading -> {
                val pct = (task.progress * 100).toInt().coerceIn(0, 100)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.task_downloading, pct, formatBytes(task.bytes), formatBytes(task.total)),
                        style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f),
                    )
                    GlassButton(stringResource(R.string.action_cancel), onCancel, style = GlassStyle.OUTLINED, compact = true)
                }
                Spacer(Modifier.height(8.dp))
                GlassProgress(task.progress)
            }
            TaskState.Verifying, TaskState.Installing -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(if (task == TaskState.Verifying) R.string.task_verifying else R.string.task_installing),
                        style = MaterialTheme.typography.bodySmall, color = muted, modifier = Modifier.weight(1f),
                    )
                    if (task == TaskState.Verifying) GlassButton(stringResource(R.string.action_cancel), onCancel, style = GlassStyle.OUTLINED, compact = true)
                }
                Spacer(Modifier.height(8.dp))
                GlassProgress(null)
            }
            is TaskState.Failed -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = OrbitColors.Coral)
                Text(
                    task.message.ifBlank { stringResource(R.string.task_failed) },
                    style = MaterialTheme.typography.bodySmall, color = OrbitColors.Coral, modifier = Modifier.weight(1f),
                )
                GlassButton(stringResource(R.string.action_retry), onRetry, style = GlassStyle.TONAL, compact = true)
                GlassButton(stringResource(R.string.action_dismiss), onDismiss, style = GlassStyle.OUTLINED, compact = true)
            }
            TaskState.Done -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = OrbitColors.Emerald)
                Text(
                    stringResource(R.string.task_done),
                    style = MaterialTheme.typography.bodySmall, color = OrbitColors.Emerald,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                )
                GlassButton(stringResource(R.string.action_dismiss), onDismiss, style = GlassStyle.OUTLINED, compact = true)
            }
        }
    }
}
