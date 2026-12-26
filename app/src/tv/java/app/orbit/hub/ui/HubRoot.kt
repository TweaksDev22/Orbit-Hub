package app.orbit.hub.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbit.hub.R
import app.orbit.hub.model.HubState
import app.orbit.hub.model.ThemeMode
import app.orbit.hub.ui.fx.TvOverscanHorizontal
import app.orbit.hub.ui.fx.TvOverscanVertical
import app.orbit.hub.ui.theme.OrbitTheme
import kotlinx.coroutines.delay

/** What the screens may ask for; [HubViewModel] does the work. */
class TvActions(
    val install: (String) -> Unit = {},
    val installAll: (List<String>) -> Unit = {},
    val cancel: (String) -> Unit = {},
    val open: (String) -> Unit = {},
    val uninstall: (String) -> Unit = {},
    val refresh: () -> Unit = {},
    val setLanguage: (String?) -> Unit = {},
    val setPalette: (app.orbit.hub.model.Palette) -> Unit = {},
    val allowInstalls: () -> Unit = {},
)

/** The whole of Orbit Hub TV: the same engine as the phone edition behind three remote-only screens. */
@Composable
fun HubRoot(vm: HubViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    /** The app that waits for the "install unknown apps" permission. */
    var waiting by remember { mutableStateOf<String?>(null) }
    var wanted by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var linked by remember { mutableStateOf<String?>(null) }
    var canInstall by remember { mutableStateOf(vm.canInstall()) }

    LaunchedEffect(vm) {
        vm.events.collect { e ->
            when (e) {
                HubEvent.InstallPermissionRequired -> waiting = wanted
                is HubEvent.Message -> message = e.text
                is HubEvent.ShowDetails -> linked = e.appId
            }
        }
    }
    LaunchedEffect(message) { if (message != null) { delay(5_000); message = null } }
    // A television app stays open for days: look again whenever it comes back (at most every 15 minutes).
    LifecycleStartEffect(vm) { vm.refresh(force = false); vm.refreshInstalled(); onStopOrDispose { } }
    LifecycleResumeEffect(vm) {
        canInstall = vm.canInstall()
        // Back from the settings page with the permission: carry on with what was asked for.
        waiting?.takeIf { canInstall }?.let { waiting = null; vm.install(it) }
        onPauseOrDispose { }
    }

    val actions = remember(vm, activity) {
        TvActions(
            install = { wanted = it; vm.install(it) }, installAll = { wanted = it.firstOrNull(); vm.installAll(it) },
            cancel = vm::cancel, open = vm::open, uninstall = vm::uninstall, refresh = { vm.refresh(force = true) },
            setLanguage = vm::setLanguage, setPalette = vm::setPalette, allowInstalls = { activity?.let(vm::requestInstallPermission) },
        )
    }
    OrbitTheme(ThemeMode.DARK, state.prefs.palette, tv = true) {
        TvBackdrop {
            TvScreens(state, actions, canInstall, linked) { linked = null }
            message?.let { TvMessage(it, Modifier.align(Alignment.BottomCenter)) }
        }
        if (waiting != null) PermissionDialog(onAllow = actions.allowInstalls) { waiting = null }
    }
}

/** Home, one app, or the settings. Back returns to the app the remote was on. */
@Composable
fun TvScreens(state: HubState, actions: TvActions, canInstall: Boolean, linked: String? = null, onLinked: () -> Unit = {}) {
    var app by remember { mutableStateOf<String?>(null) }
    var settings by remember { mutableStateOf(false) }
    var focusedApp by remember { mutableStateOf<String?>(null) }
    val shown by rememberUpdatedState(onLinked)
    LaunchedEffect(linked) { if (linked != null) { settings = false; app = linked; focusedApp = linked; shown() } }
    BackHandler(app != null || settings) { if (app != null) app = null else settings = false }
    Box(Modifier.fillMaxSize()) {
        val page = Modifier.padding(horizontal = TvOverscanHorizontal, vertical = TvOverscanVertical)
        val details = app?.let { id -> state.apps.firstOrNull { it.id == id } }
        when {
            details != null -> TvDetails(details, state, actions, page)
            settings -> TvSettings(state, actions, canInstall, page)
            else -> TvHome(state, actions, focusedApp, onFocused = { focusedApp = it }, onApp = { app = it }, onSettings = { settings = true })
        }
    }
}

@Composable
private fun TvMessage(text: String, modifier: Modifier) {
    Text(
        text, modifier.padding(bottom = TvOverscanVertical).clip(RoundedCornerShape(16.dp)).background(Color(0xFF232A55)).padding(horizontal = 22.dp, vertical = 14.dp),
        style = MaterialTheme.typography.bodyMedium, color = Color.White,
    )
}

@Composable
private fun PermissionDialog(onAllow: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.widthIn(max = 520.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF181D40)).padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val first = remember { FocusRequester() }
            Text(stringResource(R.string.install_permission_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.tv_permission_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                TvButton(stringResource(R.string.install_permission_allow), onAllow, Modifier.focusRequester(first), primary = true)
                TvButton(stringResource(R.string.action_cancel), onDismiss)
            }
            LaunchedEffect(Unit) { first.focusWhenReady() }
        }
    }
}
