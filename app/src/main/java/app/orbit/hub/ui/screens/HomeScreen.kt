package app.orbit.hub.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.HubState
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.components.AppActions
import app.orbit.hub.ui.components.AppCard
import app.orbit.hub.ui.components.DownloadsStat
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.components.GlassStyle
import app.orbit.hub.ui.components.HubTopBar
import app.orbit.hub.ui.components.InstallAllBanner
import app.orbit.hub.ui.components.OfflineChip
import app.orbit.hub.ui.components.SectionTitle
import app.orbit.hub.ui.copyText
import app.orbit.hub.ui.formatDate
import app.orbit.hub.ui.fx.FlyIn
import app.orbit.hub.ui.fx.GlassSurface
import app.orbit.hub.ui.fx.LocalFormFactor
import app.orbit.hub.ui.fx.OrbitSystem
import app.orbit.hub.ui.fx.SkeletonCard
import app.orbit.hub.ui.fx.focusGlowCircle
import app.orbit.hub.ui.fx.pageWidth
import app.orbit.hub.ui.fx.rememberHubHaptics
import app.orbit.hub.ui.fx.rememberLiquidPhase
import app.orbit.hub.ui.shareText
import app.orbit.hub.ui.text
import app.orbit.hub.ui.theme.LocalPalette

/** Core apps in install order, used by the "Install everything" banner and the setup guide. */
val CORE_ORDER = listOf("services", "companion", "manager")

/**
 * Ids the "Install everything" banner would install: core apps that are missing or outdated, in
 * order, and offered on this device (see [HubState.isOffered]).
 */
fun HubState.installEverythingIds(): List<String> {
    val catalog = catalog ?: return emptyList()
    return CORE_ORDER.mapNotNull { id -> catalog.app(id) }.filter { isOffered(it) && status(it) != AppStatus.UP_TO_DATE }.map { it.id }
}

/** Builds the card callbacks for one app, wiring share/copy to the platform. */
@Composable
fun rememberAppActions(app: HubApp, vm: HubViewModel, onDetails: (String, Offset?) -> Unit): AppActions {
    val context = LocalContext.current
    val haptics = rememberHubHaptics()
    val shareTitle = stringResource(R.string.menu_share)
    val shareBody = stringResource(R.string.share_body, app.name.text(), app.latest.versionName, app.latest.build.url)
    val shaLabel = stringResource(R.string.menu_copy_sha)
    return AppActions(
        install = { haptics.installStart(); vm.install(app.id) },
        open = { vm.open(app.id) },
        cancel = { vm.cancel(app.id) },
        retry = { vm.retry(app.id) },
        dismiss = { vm.dismissTask(app.id) },
        details = { origin -> onDetails(app.id, origin) },
        uninstall = { vm.uninstall(app.id) },
        share = { shareText(context, shareBody, shareTitle) },
        copySha = { copyText(context, shaLabel, app.latest.build.sha256) },
        report = { vm.report(app.id) },
    )
}

/**
 * The main screen: glass top bar, the Orbit System hero, the install banner and the app sections.
 * Only the apps offered on this device ([HubState.apps]) are listed: a TV-only app never shows on a
 * phone and phone apps never show on a television. On a TV there is no pull-to-refresh, so the top
 * bar gains a Refresh button, and the list is centred at a readable width.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HubState,
    vm: HubViewModel,
    onDetails: (String, Offset?) -> Unit,
    onSetup: () -> Unit,
    onSettings: () -> Unit,
) {
    val pull = rememberPullToRefreshState()
    val phase by rememberLiquidPhase()
    val catalog = state.catalog
    val apps = state.apps
    val tv = LocalFormFactor.current == FormFactor.TV
    Column(Modifier.fillMaxSize()) {
        HubTopBar(stringResource(R.string.app_name), onBack = null) {
            if (tv) IconButton(onClick = { vm.refresh(force = true) }, enabled = !state.refreshing, modifier = Modifier.focusGlowCircle(deep = true)) {
                Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.cd_refresh))
            }
            IconButton(onClick = onSetup, modifier = Modifier.focusGlowCircle(deep = true)) { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = stringResource(R.string.setup_title)) }
            IconButton(onClick = onSettings, modifier = Modifier.focusGlowCircle(deep = true)) { Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings_title)) }
        }
        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = { vm.refresh(force = true) },
            state = pull,
            indicator = {},
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(Modifier.fillMaxSize().pageWidth(), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item("hero") {
                    Hero(state, pull.distanceFraction, onDetails) { vm.refresh(force = true) }
                }
                if (catalog == null) {
                    if (state.loading || state.error == null) {
                        items(3) { SkeletonCard(Modifier.padding(horizontal = 16.dp)) }
                    } else {
                        item("error") { ErrorCard(state.error) { vm.refresh(force = true) } }
                    }
                } else {
                    val missing = state.installEverythingIds()
                    if (missing.isNotEmpty()) item("install-all") {
                        val busy = state.tasks.values.any { it !is TaskState.Failed && it !is TaskState.Done }
                        InstallAllBanner(
                            apps = CORE_ORDER.mapNotNull { catalog.app(it) }.filter { state.isOffered(it) },
                            progressOf = { id ->
                                when (val t = state.tasks[id]) {
                                    is TaskState.Downloading -> t.progress * 0.9f
                                    TaskState.Verifying, TaskState.Installing -> 0.95f
                                    TaskState.Done -> 1f
                                    else -> if (catalog.app(id)?.let { state.status(it) } == AppStatus.UP_TO_DATE) 1f else 0f
                                }
                            },
                            missing = missing.size, busy = busy,
                            onInstallAll = { vm.installAll(missing) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                    section(R.string.section_core, apps.filter { it.group == "core" }, state, vm, phase, onDetails)
                    section(R.string.section_tools, apps.filter { it.group == "tools" }, state, vm, phase, onDetails)
                    section(R.string.section_hub, apps.filter { it.group == "hub" }, state, vm, phase, onDetails)
                }
                item("footer") {
                    Text(
                        stringResource(R.string.made_by, Hub.DEVELOPER),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    )
                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    title: Int,
    apps: List<HubApp>,
    state: HubState,
    vm: HubViewModel,
    phase: Float,
    onDetails: (String, Offset?) -> Unit,
) {
    if (apps.isEmpty()) return
    item("title-$title") { SectionTitle(stringResource(title), Modifier.padding(horizontal = 4.dp)) }
    items(apps.sortedBy { it.order }, key = { it.id }) { app ->
        FlyIn(index = app.order) {
            AppCard(
                app = app,
                installed = state.installed[app.id],
                status = state.status(app),
                task = state.tasks[app.id],
                downloads = state.downloads[app.id],
                liquidPhase = phase,
                actions = rememberAppActions(app, vm, onDetails),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun Hero(state: HubState, pull: Float, onDetails: (String, Offset?) -> Unit, onRefresh: () -> Unit) {
    val pal = LocalPalette.current
    val catalog = state.catalog
    val apps = state.apps.filter { it.group != "hub" }
    val updates = apps.count { state.status(it) == AppStatus.UPDATE }
    val installedCount = apps.count { state.installed.containsKey(it.id) }
    val total = state.downloads.values.takeIf { it.isNotEmpty() }?.sum()
    val locale = LocalConfiguration.current.locales[0]
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OrbitSystem(
            apps = apps, status = { state.status(it) }, pull = pull, refreshing = state.refreshing,
            onApp = { app, origin -> onDetails(app.id, origin) }, onPlanet = onRefresh,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        GlassSurface(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp), shape = androidx.compose.foundation.shape.CircleShape, shadow = false) {
            Text(stringResource(R.string.hero_caption, Hub.DEVELOPER), style = MaterialTheme.typography.labelMedium, color = pal.accent)
        }
        Spacer(Modifier.height(10.dp))
        val checked = if (state.lastChecked > 0L) {
            DateUtils.getRelativeTimeSpanString(state.lastChecked, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE).toString()
        } else null
        val parts = buildList {
            add(pluralStringResource(R.plurals.hero_apps, apps.size, apps.size))
            add(pluralStringResource(R.plurals.hero_installed, installedCount, installedCount))
            add(pluralStringResource(R.plurals.hero_updates, updates, updates))
            if (checked != null) add(stringResource(R.string.hero_checked, checked))
            else if (catalog != null) add(stringResource(R.string.hero_catalog_date, formatDate(catalog.updatedAt, locale)))
        }
        Text(
            parts.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (total != null) DownloadsStat(total)
            if (state.error != null && catalog != null) OfflineChip()
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    GlassSurface(Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentPadding = PaddingValues(20.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.error_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            GlassButton(stringResource(R.string.action_retry), onRetry, style = GlassStyle.TONAL)
        }
    }
}
