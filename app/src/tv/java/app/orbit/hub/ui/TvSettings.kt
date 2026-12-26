package app.orbit.hub.ui

import android.text.format.DateUtils
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.orbit.hub.BuildConfig
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.HUB_ID
import app.orbit.hub.model.HubState
import app.orbit.hub.model.Palette

/** Language, colours, updates, the install permission and who made it. */
@Composable
fun TvSettings(state: HubState, actions: TvActions, canInstall: Boolean, modifier: Modifier = Modifier) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { first.focusWhenReady() }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)

        Setting(stringResource(R.string.settings_language)) {
            for ((tag, name) in listOf(null to stringResource(R.string.language_system), "ar" to "العربية", "en" to "English")) {
                val on = state.prefs.language == tag
                TvButton(name, { actions.setLanguage(tag) }, if (on) Modifier.focusRequester(first) else Modifier, selected = on)
            }
        }
        Setting(stringResource(R.string.settings_palette)) {
            for (p in Palette.entries) TvButton(stringResource(p.label()), { actions.setPalette(p) }, selected = state.prefs.palette == p)
        }
        Setting(stringResource(R.string.settings_downloads)) {
            TvButton(stringResource(if (state.refreshing) R.string.tv_refreshing else R.string.tv_check_updates), actions.refresh, icon = Icons.Outlined.Refresh)
            if (state.lastChecked > 0) Text(
                stringResource(R.string.hero_checked, DateUtils.getRelativeTimeSpanString(state.lastChecked, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()),
                Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyMedium, color = dim,
            )
        }
        Setting(stringResource(R.string.install_permission_title)) {
            if (canInstall) Text(stringResource(R.string.tv_permission_on), style = MaterialTheme.typography.bodyMedium, color = dim)
            else TvButton(stringResource(R.string.install_permission_allow), actions.allowInstalls)
        }
        // The phone edition was the only one before this app existed: on a television it has nothing left to do.
        if (state.installed.containsKey(HUB_ID)) Setting(stringResource(R.string.tv_old_hub)) {
            TvButton(stringResource(R.string.menu_uninstall), { actions.uninstall(HUB_ID) }, icon = Icons.Outlined.DeleteOutline)
        }
        Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE) + "  ·  " + stringResource(R.string.by_developer, Hub.DEVELOPER), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.about_licenses), Modifier.widthIn(max = 760.dp), style = MaterialTheme.typography.bodySmall, color = dim)
    }
}

@Composable
private fun Setting(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.focusGroup().padding(start = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

private fun Palette.label(): Int = when (this) {
    Palette.ORBIT -> R.string.palette_orbit
    Palette.NEBULA -> R.string.palette_nebula
    Palette.EMERALD -> R.string.palette_emerald
    Palette.SUNSET -> R.string.palette_sunset
    Palette.OCEAN -> R.string.palette_ocean
    Palette.MONO -> R.string.palette_mono
}
