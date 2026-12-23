package app.orbit.hub.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.orbit.hub.BuildConfig
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HubState
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.colonized
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.components.GlassCard
import app.orbit.hub.ui.components.GlassStyle
import app.orbit.hub.ui.components.HubTopBar
import app.orbit.hub.ui.components.SectionTitle
import app.orbit.hub.ui.components.StatusChip
import app.orbit.hub.ui.components.TaskProgress
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.LocalTilt
import app.orbit.hub.ui.fx.OrbitLogo
import app.orbit.hub.ui.fx.pageWidth
import app.orbit.hub.ui.openUrl
import app.orbit.hub.ui.theme.LocalPalette

/** The developer's GitHub profile. */
const val DEVELOPER_URL = "https://github.com/${Hub.DEVELOPER}"

/** How many taps on the version line unlock the tester options. */
private const val TESTER_TAPS = 5

/**
 * Version, Hub update check, developer credit, fingerprint, links and the licence note. Tapping
 * the version line five times reveals the tester options: which device type this Hub detected and
 * the "Show apps for other devices" switch that lists TV apps on a phone (and the other way round).
 */
@Composable
fun AboutScreen(state: HubState, vm: HubViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val pal = LocalPalette.current
    val hub = state.catalog?.app("hub")
    val hubStatus = hub?.let { state.status(it) }
    val task = state.tasks["hub"]
    val fingerprint = state.installed["hub"]?.signerSha256 ?: hub?.let { state.catalog?.signers?.get(it.signer) }
    var taps by remember { mutableIntStateOf(0) }
    val tester = state.prefs.showAllPlatforms || taps >= TESTER_TAPS
    Column(Modifier.fillMaxSize()) {
        HubTopBar(stringResource(R.string.about_title), onBack)
        Column(
            Modifier.fillMaxSize().pageWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            OrbitLogo(Modifier.size(120.dp), tilt = LocalTilt.current.value, animated = LocalAmbientMotion.current)
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(remember { MutableInteractionSource() }, indication = null) { if (taps < TESTER_TAPS) taps++ },
            )
            Text(stringResource(R.string.by_developer, Hub.DEVELOPER), style = MaterialTheme.typography.labelLarge, color = pal.accent)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hubStatus != null) StatusChip(hubStatus)
                if (hubStatus == AppStatus.UPDATE) GlassButton(stringResource(R.string.action_update), { vm.install("hub") })
                else GlassButton(stringResource(R.string.about_check_update), { vm.refresh(force = true) }, style = GlassStyle.TONAL, enabled = !state.refreshing)
            }
            if (task != null) GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                TaskProgress(task, { vm.cancel("hub") }, { vm.retry("hub") }, { vm.dismissTask("hub") })
            }

            SectionTitle(stringResource(R.string.about_developer))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(Hub.DEVELOPER, style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.about_developer_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassButton(stringResource(R.string.about_github), { openUrl(context, DEVELOPER_URL) }, icon = Icons.Outlined.Person, compact = true)
                        GlassButton(stringResource(R.string.about_repo), { openUrl(context, Hub.REPO_URL) }, style = GlassStyle.TONAL, icon = Icons.Outlined.Code, compact = true)
                    }
                }
            }

            SectionTitle(stringResource(R.string.about_fingerprint))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column {
                    Text(stringResource(R.string.about_fingerprint_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(fingerprint?.let { colonized(it) } ?: stringResource(R.string.about_fingerprint_unknown), style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                }
            }

            SectionTitle(stringResource(R.string.about_feedback))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                Column {
                    LinkRow(Icons.Outlined.BugReport, stringResource(R.string.about_report_hub)) { vm.report("hub") }
                    LinkRow(Icons.Outlined.Lightbulb, stringResource(R.string.about_suggest)) { openUrl(context, FEATURE_REQUEST_URL) }
                }
            }

            if (tester) {
                SectionTitle(stringResource(R.string.about_tester))
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    Column {
                        val device = stringResource(
                            when (state.formFactor) {
                                FormFactor.PHONE -> R.string.platform_phone
                                FormFactor.TABLET -> R.string.platform_tablet
                                FormFactor.TV -> R.string.platform_tv
                            },
                        )
                        Text(stringResource(R.string.about_device_type, device), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp))
                        ToggleRow(stringResource(R.string.about_show_all_platforms), stringResource(R.string.about_show_all_platforms_sub), state.prefs.showAllPlatforms, vm::setShowAllPlatforms)
                    }
                }
            }

            Text(
                stringResource(R.string.about_licenses),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            )
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}
