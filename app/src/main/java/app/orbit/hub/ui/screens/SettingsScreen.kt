package app.orbit.hub.ui.screens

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.HubState
import app.orbit.hub.model.Palette
import app.orbit.hub.model.ThemeMode
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.components.GlassCard
import app.orbit.hub.ui.components.HubTopBar
import app.orbit.hub.ui.components.SectionTitle
import app.orbit.hub.ui.fx.GlassCapsule
import app.orbit.hub.ui.fx.focusGlow
import app.orbit.hub.ui.fx.focusGlowCircle
import app.orbit.hub.ui.fx.glassPress
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.fx.pageWidth
import app.orbit.hub.ui.openUrl
import app.orbit.hub.ui.theme.LocalPalette
import app.orbit.hub.ui.theme.PaletteColors

/** Where new ideas for the Hub are collected. */
const val FEATURE_REQUEST_URL = "${Hub.REPO_URL}/issues/new?template=feature-request.yml"

/** Language, theme, palette, download and update preferences, plus the About entry. */
@Composable
fun SettingsScreen(state: HubState, vm: HubViewModel, onBack: () -> Unit, onAbout: () -> Unit) {
    val prefs = state.prefs
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        HubTopBar(stringResource(R.string.settings_title), onBack)
        Column(Modifier.fillMaxSize().pageWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(stringResource(R.string.settings_appearance))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Labeled(stringResource(R.string.settings_language)) { LanguageCapsules(prefs.language, vm::setLanguage) }
                    Labeled(stringResource(R.string.settings_theme)) {
                        Choice(
                            listOf(ThemeMode.SYSTEM to stringResource(R.string.theme_system), ThemeMode.DARK to stringResource(R.string.theme_dark), ThemeMode.LIGHT to stringResource(R.string.theme_light)),
                            prefs.themeMode, vm::setThemeMode,
                        )
                    }
                    Labeled(stringResource(R.string.settings_palette)) { PaletteDots(prefs.palette, vm::setPalette) }
                }
            }
            SectionTitle(stringResource(R.string.settings_downloads))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                Column {
                    ToggleRow(stringResource(R.string.settings_wifi_only), stringResource(R.string.settings_wifi_only_sub), prefs.wifiOnly, vm::setWifiOnly)
                    ToggleRow(stringResource(R.string.settings_auto_check), stringResource(R.string.settings_auto_check_sub), prefs.autoCheck, vm::setAutoCheck)
                    ToggleRow(stringResource(R.string.settings_notify), stringResource(R.string.settings_notify_sub), prefs.notifyUpdates, vm::setNotifyUpdates)
                    Spacer(Modifier.height(10.dp))
                    Labeled(stringResource(R.string.settings_huawei), stringResource(if (state.useHuaweiVariant) R.string.settings_huawei_on_sub else R.string.settings_huawei_off_sub)) {
                        Choice(
                            listOf(null to stringResource(R.string.huawei_auto), true to stringResource(R.string.huawei_on), false to stringResource(R.string.huawei_off)),
                            prefs.huaweiVariant, vm::setHuaweiVariant,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            SectionTitle(stringResource(R.string.settings_more))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                Column {
                    LinkRow(Icons.Outlined.Info, stringResource(R.string.about_title), onAbout)
                    LinkRow(Icons.Outlined.BugReport, stringResource(R.string.about_report_hub)) { vm.report("hub") }
                    LinkRow(Icons.Outlined.Lightbulb, stringResource(R.string.about_suggest)) { openUrl(context, FEATURE_REQUEST_URL) }
                }
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun Labeled(label: String, sub: String? = null, content: @Composable () -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

/** A row of glass capsules; the selected one is tinted with the accent. */
@Composable
fun <T> Choice(options: List<Pair<T, String>>, current: T, onSelect: (T) -> Unit) {
    val pal = LocalPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val selected = value == current
            val interaction = remember { MutableInteractionSource() }
            Box(
                Modifier.glassPress(interaction, 0.94f)
                    .focusGlow(GlassCapsule, scale = 1.06f)
                    .liquidGlass(GlassCapsule, tint = if (selected) pal.accent.copy(alpha = 0.28f) else null, strength = 1.2f, shadow = false)
                    .clickable(interaction, indication = null) { onSelect(value) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) { Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) pal.accent else MaterialTheme.colorScheme.onSurface) }
        }
    }
}

@Composable
private fun PaletteDots(current: Palette, onSelect: (Palette) -> Unit) {
    val names = mapOf(
        Palette.ORBIT to R.string.palette_orbit, Palette.NEBULA to R.string.palette_nebula, Palette.EMERALD to R.string.palette_emerald,
        Palette.SUNSET to R.string.palette_sunset, Palette.OCEAN to R.string.palette_ocean, Palette.MONO to R.string.palette_mono,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Palette.entries.forEach { p ->
            val c = PaletteColors.of(p)
            val selected = p == current
            Box(
                Modifier.size(if (selected) 36.dp else 30.dp).focusGlowCircle(scale = 1.15f).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(c.nebula, c.accent)))
                    .border(if (selected) 2.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                    .clickable { onSelect(p) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White))
            }
        }
        Spacer(Modifier.width(4.dp))
        Text(stringResource(names.getValue(current)), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A titled switch row. The whole row is the one focus stop and click target; the switch only displays the state. */
@Composable
fun ToggleRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().focusGlow(RoundedCornerShape(16.dp), scale = 1f).clickable { onChange(!checked) }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A tappable row with a leading icon and a trailing "open" chevron. */
@Composable
fun LinkRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().focusGlow(RoundedCornerShape(16.dp), scale = 1f).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
