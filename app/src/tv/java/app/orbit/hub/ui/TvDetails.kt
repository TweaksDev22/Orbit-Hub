package app.orbit.hub.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HUB_TV_ID
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.HubState
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.components.Markdownish
import app.orbit.hub.ui.components.versionLine
import app.orbit.hub.ui.theme.OrbitColors
import kotlinx.coroutines.launch

/** One app: what can be done with it on the leading side, everything there is to read about it on the other. */
@Composable
fun TvDetails(app: HubApp, state: HubState, actions: TvActions, modifier: Modifier = Modifier) {
    val status = state.status(app)
    val task = state.tasks[app.id]
    val self = app.id == HUB_TV_ID
    val main = remember { FocusRequester() }
    var reading by remember { mutableStateOf(false) }
    // Buttons come and go with the state of the app; the remote must never be left on one that is gone. Asked while
    // composing, because the system hands the focus of a removed button to whatever comes first.
    val wasReading = remember(status) { reading }
    LaunchedEffect(status) { if (!wasReading) main.focusWhenReady() }

    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(36.dp)) {
        Column(Modifier.width(300.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppIcon(app.id, app, size = 96.dp)
            Text(app.name.text(), style = MaterialTheme.typography.headlineSmall)
            StatusPill(status)
            Text(versionLine(app, state.installed[app.id], status), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            when (task) {
                is TaskState.Downloading -> Text(stringResource(R.string.task_downloading, (task.progress * 100).toInt(), formatBytes(task.bytes), formatBytes(task.total)), style = MaterialTheme.typography.bodySmall)
                TaskState.Verifying -> Text(stringResource(R.string.task_verifying), style = MaterialTheme.typography.bodySmall)
                TaskState.Installing -> Text(stringResource(R.string.task_installing), style = MaterialTheme.typography.bodySmall)
                TaskState.Done -> Text(stringResource(R.string.task_done), style = MaterialTheme.typography.bodySmall, color = OrbitColors.Emerald)
                is TaskState.Failed -> Text(task.message.ifBlank { stringResource(R.string.task_failed) }, style = MaterialTheme.typography.bodySmall, color = OrbitColors.Coral)
                null -> Unit
            }
            task.fraction()?.let { TvProgressBar(it) }

            // One button through the whole install, so the focus stays where the user pressed.
            val wide = Modifier.fillMaxWidth()
            val (label, icon, act) = when {
                task is TaskState.Downloading || task == TaskState.Verifying -> Triple(R.string.action_cancel, Icons.Outlined.Close) { actions.cancel(app.id) }
                task == TaskState.Installing -> Triple(R.string.task_installing, Icons.Outlined.Download) { }
                task is TaskState.Failed -> Triple(R.string.action_retry, Icons.Outlined.Refresh) { actions.install(app.id) }
                status == AppStatus.NOT_INSTALLED -> Triple(R.string.action_install, Icons.Outlined.Download) { actions.install(app.id) }
                status == AppStatus.UPDATE -> Triple(R.string.action_update, Icons.Outlined.Download) { actions.install(app.id) }
                self -> Triple(R.string.about_check_update, Icons.Outlined.Refresh, actions.refresh)
                else -> Triple(R.string.action_open, Icons.Outlined.PlayArrow) { actions.open(app.id) }
            }
            TvButton(stringResource(label), act, wide.focusRequester(main), icon, primary = true)
            if (status == AppStatus.UPDATE && !task.running && !self) TvButton(stringResource(R.string.action_open), { actions.open(app.id) }, wide, Icons.Outlined.PlayArrow)
            if (status != AppStatus.NOT_INSTALLED && !task.running && !self) TvButton(stringResource(R.string.menu_uninstall), { actions.uninstall(app.id) }, wide, Icons.Outlined.DeleteOutline)
        }
        Reader(Modifier.weight(1f), onFocus = { reading = it }) { About(app, state) }
    }
}

/** Text taller than the screen: one stop for the remote, Up and Down scroll it, and at its ends they move on. */
@Composable
private fun Reader(modifier: Modifier, onFocus: (Boolean) -> Unit, content: @Composable () -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.fillMaxHeight().testTag("reader").clip(shape).background(Color.White.copy(alpha = if (focused) 0.12f else 0.07f))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color.White.copy(alpha = 0.10f), shape)
            .onFocusChanged { focused = it.isFocused; onFocus(it.isFocused) }
            .onKeyEvent { e ->
                val step = when (e.key) { Key.DirectionDown -> 0.6f; Key.DirectionUp -> -0.6f; else -> return@onKeyEvent false }
                if (if (step > 0) !scroll.canScrollForward else !scroll.canScrollBackward) return@onKeyEvent false
                if (e.type == KeyEventType.KeyDown) scope.launch { scroll.animateScrollBy(scroll.viewportSize * step, tween(220)) }
                true
            }
            .focusable()
            .drawWithContent {
                drawContent()
                if (scroll.maxValue <= 0) return@drawWithContent
                val w = 4.dp.toPx(); val track = size.height - 48.dp.toPx()
                val bar = track * scroll.viewportSize / (scroll.viewportSize + scroll.maxValue)
                val y = 24.dp.toPx() + (track - bar) * scroll.value / scroll.maxValue
                val x = if (layoutDirection == LayoutDirection.Rtl) 8.dp.toPx() else size.width - 8.dp.toPx() - w
                drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(x, y), Size(w, bar), CornerRadius(w / 2))
            }
            .verticalScroll(scroll).padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}

@Composable
private fun About(app: HubApp, state: HubState) {
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    @Composable fun title(text: String) = Text(text, Modifier.padding(top = 10.dp), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    Text(app.description.text(), style = MaterialTheme.typography.bodyLarge)
    title(stringResource(R.string.details_whats_new, app.latest.versionName))
    Markdownish(app.latest.notes.text())
    if (app.features.isNotEmpty()) {
        title(stringResource(R.string.details_features))
        for (f in app.features) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(f.icon, style = MaterialTheme.typography.titleMedium)
            Column {
                Text(f.title.text(), style = MaterialTheme.typography.titleSmall)
                Text(f.text.text(), style = MaterialTheme.typography.bodyMedium, color = dim)
            }
        }
    }
    title(stringResource(R.string.details_specs))
    val rows = buildList {
        add(stringResource(R.string.spec_developer) to Hub.DEVELOPER)
        add(stringResource(R.string.spec_size) to formatBytes(app.latest.build.size))
        add(stringResource(R.string.spec_min_android) to androidName(app.latest.minSdk))
        state.downloads[app.id]?.let { add(stringResource(R.string.spec_downloads) to "%,d".format(it)) }
        add(stringResource(R.string.spec_package) to app.packageName)
    }
    for ((label, value) in rows) Row {
        Text(label, Modifier.width(190.dp), style = MaterialTheme.typography.bodyMedium, color = dim)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
    if (app.permissions.isNotEmpty()) {
        title(stringResource(R.string.details_permissions))
        for (p in app.permissions) Column {
            Text(p.name.text(), style = MaterialTheme.typography.titleSmall)
            Text(p.why.text(), style = MaterialTheme.typography.bodyMedium, color = dim)
        }
    }
}
