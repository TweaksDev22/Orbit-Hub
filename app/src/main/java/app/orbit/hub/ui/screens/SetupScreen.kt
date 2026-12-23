package app.orbit.hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HubState
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.components.GlassCard
import app.orbit.hub.ui.components.GlassStyle
import app.orbit.hub.ui.components.HubTopBar
import app.orbit.hub.ui.components.Markdownish
import app.orbit.hub.ui.components.SectionTitle
import app.orbit.hub.ui.fx.FlyIn
import app.orbit.hub.ui.fx.pageWidth
import app.orbit.hub.ui.fx.primaryGlassBrush
import app.orbit.hub.ui.fx.onPrimaryGlass
import app.orbit.hub.ui.text

private class Step(val title: Int, val body: Int, val appId: String?)

/** Numbered steps to get Orbit running, plus the per-vendor notes that keep notifications alive. */
@Composable
fun SetupScreen(state: HubState, vm: HubViewModel, onBack: () -> Unit) {
    val steps = listOf(
        Step(R.string.setup_step1_title, R.string.setup_step1_body, null),
        Step(R.string.setup_step2_title, R.string.setup_step2_body, "services"),
        Step(R.string.setup_step3_title, R.string.setup_step3_body, "services"),
        Step(R.string.setup_step4_title, R.string.setup_step4_body, "manager"),
        Step(R.string.setup_step5_title, R.string.setup_step5_body, null),
    )
    val vendors = listOf(
        R.string.setup_vendor_huawei to R.string.setup_vendor_huawei_body,
        R.string.setup_vendor_xiaomi to R.string.setup_vendor_xiaomi_body,
        R.string.setup_vendor_samsung to R.string.setup_vendor_samsung_body,
        R.string.setup_vendor_recents to R.string.setup_vendor_recents_body,
    )
    Column(Modifier.fillMaxSize()) {
        HubTopBar(stringResource(R.string.setup_title), onBack)
        LazyColumn(Modifier.fillMaxSize().pageWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(stringResource(R.string.setup_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
            }
            steps.forEachIndexed { i, step ->
                item {
                    FlyIn(i) {
                        GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                            Row {
                                Box(
                                    Modifier.size(32.dp).clip(CircleShape).background(primaryGlassBrush()),
                                    contentAlignment = Alignment.Center,
                                ) { Text("${i + 1}", style = MaterialTheme.typography.titleSmall, color = onPrimaryGlass()) }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(step.title), style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Markdownish(stringResource(step.body))
                                    StepAction(i, step.appId, state, vm)
                                }
                            }
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.setup_notifications_title), Modifier.padding(top = 8.dp)) }
            vendors.forEachIndexed { i, (title, body) ->
                item {
                    FlyIn(steps.size + i) {
                        GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                            Column {
                                Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(4.dp))
                                Markdownish(stringResource(body))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
    }
}

@Composable
private fun StepAction(index: Int, appId: String?, state: HubState, vm: HubViewModel) {
    val catalog = state.catalog ?: return
    if (index == 0) {
        val missing = state.installEverythingIds()
        if (missing.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            GlassButton(stringResource(R.string.install_all_action), { vm.installAll(missing) })
        } else {
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.setup_core_ready), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        return
    }
    val app = appId?.let { catalog.app(it) }?.takeIf { state.isOffered(it) } ?: return
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppIcon(app.id, app, size = 28.dp)
        when (state.status(app)) {
            AppStatus.NOT_INSTALLED -> GlassButton(stringResource(R.string.setup_install_app, app.name.text()), { vm.install(app.id) }, compact = true)
            else -> GlassButton(stringResource(R.string.setup_open_app, app.name.text()), { vm.open(app.id) }, style = GlassStyle.TONAL, compact = true)
        }
    }
}
