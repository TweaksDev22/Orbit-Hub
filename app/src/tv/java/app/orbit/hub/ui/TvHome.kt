package app.orbit.hub.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HUB_TV_ID
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.HubState
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.components.versionLine
import app.orbit.hub.ui.fx.TvOverscanHorizontal
import app.orbit.hub.ui.fx.TvOverscanVertical
import app.orbit.hub.ui.theme.LocalPalette
import app.orbit.hub.ui.theme.OrbitColors

/** What "Update all" installs: every app with a newer version, this Hub last because updating it closes it. */
fun HubState.updateIds(): List<String> = apps.filter { status(it) == AppStatus.UPDATE }.map { it.id }.sortedBy { it == HUB_TV_ID }

/** The first screen: the app under the remote described large, the television apps below it, then the rest of Orbit. */
@Composable
fun TvHome(state: HubState, actions: TvActions, focusedApp: String?, onFocused: (String) -> Unit, onApp: (String) -> Unit, onSettings: () -> Unit) {
    val apps = state.apps
    val start = remember { FocusRequester() }
    val programs = apps.filter { it.group == "tools" }
    val orbit = apps.filter { it.group != "tools" }
    val current = apps.firstOrNull { it.id == focusedApp } ?: programs.firstOrNull() ?: orbit.firstOrNull()
    // Where the remote lands: the app it was on, else the first one, else Refresh while there is nothing to show.
    val landing = remember(apps.isEmpty()) { current?.id }
    LaunchedEffect(landing) { start.focusWhenReady() }

    Column(Modifier.fillMaxSize().padding(top = TvOverscanVertical)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = TvOverscanHorizontal), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_launcher_mono), contentDescription = null, Modifier.size(44.dp), tint = LocalPalette.current.accent)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.by_developer, Hub.DEVELOPER), style = MaterialTheme.typography.labelMedium, color = LocalPalette.current.accent)
            }
            val updates = state.updateIds()
            if (updates.isNotEmpty() && state.tasks.values.none { it.running }) {
                TvButton(stringResource(R.string.tv_update_all, updates.size), { actions.installAll(updates) }, icon = Icons.Outlined.SystemUpdateAlt, primary = true)
            }
            TvButton(
                stringResource(if (state.refreshing) R.string.tv_refreshing else R.string.tv_check_updates), actions.refresh,
                if (landing == null) Modifier.focusRequester(start) else Modifier, Icons.Outlined.Refresh,
            )
            TvButton(stringResource(R.string.settings_title), onSettings, icon = Icons.Outlined.Settings)
        }
        if (current == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    state.error ?: stringResource(if (state.loading || state.refreshing) R.string.tv_loading else R.string.tv_empty),
                    style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        Hero(current, state, Modifier.padding(horizontal = TvOverscanHorizontal))
        LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = TvOverscanVertical)) {
            for ((title, row) in listOf(R.string.tv_section_apps to programs, R.string.tv_section_orbit to orbit)) {
                if (row.isEmpty()) continue
                item(title) {
                    Column {
                        Text(stringResource(title), Modifier.padding(start = TvOverscanHorizontal, top = 6.dp), style = MaterialTheme.typography.titleMedium)
                        LazyRow(contentPadding = PaddingValues(horizontal = TvOverscanHorizontal, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            items(row, key = { it.id }) { app ->
                                Tile(
                                    app, state.status(app), state.tasks[app.id], if (app.id == landing) Modifier.focusRequester(start) else Modifier,
                                    onFocused = { onFocused(app.id) }, onClick = { onApp(app.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Hero(app: HubApp, state: HubState, modifier: Modifier) {
    val status = state.status(app)
    Row(modifier.fillMaxWidth().height(122.dp), horizontalArrangement = Arrangement.spacedBy(26.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(app.id, app, size = 100.dp)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(app.name.text(), style = MaterialTheme.typography.headlineMedium, maxLines = 1)
            Text(app.tagline.text(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(status)
                Text(versionLine(app, state.installed[app.id], status) + "  ·  " + formatBytes(app.latest.build.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (state.error != null) TvPill(stringResource(R.string.offline_cached), OrbitColors.Coral)
            }
        }
    }
}

@Composable
fun StatusPill(status: AppStatus) = when (status) {
    AppStatus.NOT_INSTALLED -> TvPill(stringResource(R.string.status_not_installed), MaterialTheme.colorScheme.onSurfaceVariant)
    AppStatus.UPDATE -> TvPill(stringResource(R.string.status_update), OrbitColors.Amber)
    AppStatus.UP_TO_DATE -> TvPill(stringResource(R.string.status_up_to_date), OrbitColors.Emerald)
}

private val TileShape = RoundedCornerShape(18.dp)
private val TileBase = Color(0xFF12183C)

/** One app: its colour, icon, name and state. A white frame and a larger size mark the one under the remote. */
@Composable
private fun Tile(app: HubApp, status: AppStatus, task: TaskState?, modifier: Modifier, onFocused: () -> Unit, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, tween(130), label = "tile")
    val tint = parseColor(app.color, LocalPalette.current.nebula)
    val name = app.name.text()
    Column(
        modifier
            .size(width = 212.dp, height = 98.dp)
            .onFocusChanged { if (it.isFocused && !focused) onFocused(); focused = it.isFocused }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(TileShape)
            .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.55f).compositeOver(TileBase), TileBase)))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color.White.copy(alpha = 0.14f), TileShape)
            .semantics { contentDescription = name }
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppIcon(app.id, app, size = 40.dp)
            when (status) {
                AppStatus.UPDATE -> Icon(Icons.Outlined.SystemUpdateAlt, contentDescription = stringResource(R.string.status_update), Modifier.size(24.dp), tint = OrbitColors.Amber)
                AppStatus.UP_TO_DATE -> Icon(Icons.Outlined.CheckCircle, contentDescription = stringResource(R.string.status_up_to_date), Modifier.size(24.dp), tint = OrbitColors.Emerald)
                AppStatus.NOT_INSTALLED -> Unit
            }
        }
        Spacer(Modifier.weight(1f))
        val fraction = task.fraction()
        if (fraction != null) TvProgressBar(fraction, Modifier.padding(bottom = 6.dp))
        Text(name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
