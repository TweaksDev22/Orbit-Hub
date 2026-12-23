package app.orbit.hub.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.InstalledInfo
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.fx.AppSignature
import app.orbit.hub.ui.fx.GlassCardShape
import app.orbit.hub.ui.fx.GlassSurface
import app.orbit.hub.ui.fx.focusGlow
import app.orbit.hub.ui.fx.LiquidMode
import app.orbit.hub.ui.fx.SparkleBurst
import app.orbit.hub.ui.fx.glassPress
import app.orbit.hub.ui.fx.liquidFill
import app.orbit.hub.ui.fx.rememberSignaturePlayer
import app.orbit.hub.ui.parseColor
import app.orbit.hub.ui.text
import app.orbit.hub.ui.theme.LocalPalette

/** Everything a card (or the details header) can ask the view model to do for one app. */
class AppActions(
    val install: () -> Unit,
    val open: () -> Unit,
    val cancel: () -> Unit,
    val retry: () -> Unit,
    val dismiss: () -> Unit,
    /** Opens details; the offset is the tapped element's centre in root coordinates, for the zoom. */
    val details: (Offset?) -> Unit,
    val uninstall: () -> Unit,
    val share: () -> Unit,
    val copySha: () -> Unit,
    val report: () -> Unit,
)

/** Liquid level and behaviour for a task state. */
fun TaskState?.liquid(): Pair<Float, LiquidMode> = when (this) {
    null -> 0f to LiquidMode.FILLING
    is TaskState.Downloading -> progress to LiquidMode.FILLING
    TaskState.Verifying -> 1f to LiquidMode.SHIMMER
    TaskState.Installing, TaskState.Done -> 1f to LiquidMode.SETTLED
    is TaskState.Failed -> 1f to LiquidMode.DRAINING
}

/**
 * One catalog app on the Home list. The glass squishes under the finger and the icon leans toward
 * the touch; an install fills the card with the app's colour as a rising liquid, success bursts
 * sparkles and morphs the button, failure drains the liquid in coral and shakes the card. With a
 * remote, the card and its buttons are focus stops with the glass focus ring; select opens details.
 */
@Composable
fun AppCard(
    app: HubApp,
    installed: InstalledInfo?,
    status: AppStatus,
    task: TaskState?,
    downloads: Long?,
    liquidPhase: Float,
    actions: AppActions,
    modifier: Modifier = Modifier,
) {
    val pal = LocalPalette.current
    val accent = parseColor(app.color, pal.nebula)
    val interaction = remember { MutableInteractionSource() }
    val signature = rememberSignaturePlayer()
    var center by remember { mutableStateOf<Offset?>(null) }
    var touch by remember { mutableStateOf<Offset?>(null) }
    var cardSize by remember { mutableStateOf(Offset.Zero) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    // Icon lean toward the finger.
    val leanX by animateFloatAsState(touch?.let { ((it.y / cardSize.y.coerceAtLeast(1f)) - 0.3f) * -14f } ?: 0f, spring(stiffness = Spring.StiffnessMedium), label = "leanX")
    val leanY by animateFloatAsState(touch?.let { ((it.x / cardSize.x.coerceAtLeast(1f)) - 0.15f) * 14f } ?: 0f, spring(stiffness = Spring.StiffnessMedium), label = "leanY")

    // Success sparkles and failure shake.
    var burst by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(task) {
        when (task) {
            TaskState.Done -> burst++
            is TaskState.Failed -> shake.animateTo(0f, keyframes { durationMillis = 420; 0f at 0; -3f at 60; 3f at 130; -2f at 200; 2f at 280; 0f at 420 })
            else -> Unit
        }
    }
    val (level, mode) = task.liquid()

    GlassSurface(
        modifier.fillMaxWidth()
            .onGloballyPositioned { c ->
                cardSize = Offset(c.size.width.toFloat(), c.size.height.toFloat())
                center = c.positionInRoot() + Offset(c.size.width / 2f, c.size.height / 2f)
            }
            .graphicsLayer { translationX = shake.value * density }
            .glassPress(interaction)
            .focusGlow(GlassCardShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touch = down.position
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        touch = change.position
                    }
                    touch = null
                }
            }
            .clickable(interaction, indication = null) { signature.play { actions.details(center) } },
    ) {
        Box(Modifier.matchParentSize().liquidFill(level, accent, mode, liquidPhase))
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    AppIcon(app.id, app, size = 56.dp, modifier = Modifier.graphicsLayer { rotationX = leanX; rotationY = leanY; cameraDistance = 10f * density })
                    AppSignature(app.id, signature.progress, accent, Modifier.size(88.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.name.text(), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        app.tagline.text(),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(versionLine(app, installed, status), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OverflowMenu(installed != null, actions, center)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip(status)
                if (downloads != null) DownloadsStat(downloads)
                Spacer(Modifier.weight(1f))
                PrimaryAction(app, status, task, actions.install, actions.open)
            }
            AnimatedVisibility(task != null) {
                if (task != null) TaskProgress(task, actions.cancel, actions.retry, actions.dismiss, Modifier.padding(top = 10.dp))
            }
        }
        SparkleBurst(burst, pal.accent, Modifier.matchParentSize(), origin = Offset(if (rtl) 0.15f else 0.85f, 0.7f))
    }
}

/** "1.8.0 installed · 1.9.0 available" style summary of the two versions. */
@Composable
fun versionLine(app: HubApp, installed: InstalledInfo?, status: AppStatus): String = when (status) {
    AppStatus.NOT_INSTALLED -> stringResource(R.string.version_latest, app.latest.versionName)
    AppStatus.UPDATE -> stringResource(R.string.version_update, installed?.versionName.orEmpty(), app.latest.versionName)
    AppStatus.UP_TO_DATE -> stringResource(R.string.version_installed, installed?.versionName ?: app.latest.versionName)
}

/** Install / Update / Open depending on [status], morphing between them; disabled while a task runs. */
@Composable
fun PrimaryAction(app: HubApp, status: AppStatus, task: TaskState?, onInstall: () -> Unit, onOpen: () -> Unit) {
    val busy = task != null && task !is TaskState.Failed && task !is TaskState.Done
    AnimatedContent(
        targetState = status,
        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)).togetherWith(fadeOut() + scaleOut(targetScale = 0.85f)) },
        label = "action",
    ) { s ->
        when (s) {
            AppStatus.NOT_INSTALLED -> GlassButton(stringResource(R.string.action_install), onInstall, enabled = !busy)
            AppStatus.UPDATE -> GlassButton(stringResource(R.string.action_update), onInstall, enabled = !busy)
            AppStatus.UP_TO_DATE -> if (app.group == "hub") {
                GlassButton(stringResource(R.string.status_up_to_date), {}, style = GlassStyle.OUTLINED, enabled = false)
            } else {
                GlassButton(stringResource(R.string.action_open), onOpen, style = GlassStyle.TONAL, enabled = !busy)
            }
        }
    }
}

@Composable
private fun OverflowMenu(installed: Boolean, actions: AppActions, center: Offset?) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, modifier = Modifier.focusGlow(CircleShape, scale = 1.08f, deep = true)) {
            Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_details)) }, leadingIcon = { Icon(Icons.Outlined.Info, null) },
                onClick = { open = false; actions.details(center) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_report)) }, leadingIcon = { Icon(Icons.Outlined.BugReport, null) },
                onClick = { open = false; actions.report() },
            )
            if (installed) DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_uninstall)) }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null) },
                onClick = { open = false; actions.uninstall() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_share)) }, leadingIcon = { Icon(Icons.Outlined.Share, null) },
                onClick = { open = false; actions.share() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_copy_sha)) }, leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                onClick = { open = false; actions.copySha() },
            )
        }
    }
}
