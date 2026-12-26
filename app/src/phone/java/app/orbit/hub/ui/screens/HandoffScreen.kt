package app.orbit.hub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HUB_TV_ID
import app.orbit.hub.model.HubState
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.components.TaskProgress

/** What the phone edition shows on a television: install or open Orbit Hub TV, and nothing else. */
@Composable
fun HandoffScreen(state: HubState, vm: HubViewModel) {
    val app = state.apps.firstOrNull { it.id == HUB_TV_ID }
    val task = state.tasks[HUB_TV_ID]
    val button = remember { FocusRequester() }
    val buttonSize = Modifier.size(280.dp, 48.dp) // the gloss of a glass button fills whatever it is given
    LaunchedEffect(app == null, task == null) {
        repeat(20) { withFrameNanos { }; if (runCatching { button.requestFocus() }.getOrDefault(false)) return@LaunchedEffect }
    }
    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(18.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        AppIcon(HUB_TV_ID, app, size = 112.dp)
        Text(stringResource(R.string.handoff_title), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(
            if (app == null && state.error != null) state.error else stringResource(R.string.handoff_body), Modifier.widthIn(max = 640.dp),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        when {
            app == null -> GlassButton(stringResource(R.string.cd_refresh), { vm.refresh(force = true) }, buttonSize.focusRequester(button))
            task != null -> TaskProgress(task, { vm.cancel(app.id) }, { vm.retry(app.id) }, { vm.dismissTask(app.id) }, Modifier.widthIn(max = 640.dp))
            state.status(app) == AppStatus.NOT_INSTALLED -> GlassButton(stringResource(R.string.action_install), { vm.install(app.id) }, buttonSize.focusRequester(button))
            else -> GlassButton(stringResource(R.string.action_open), { vm.open(app.id) }, buttonSize.focusRequester(button))
        }
    }
}
