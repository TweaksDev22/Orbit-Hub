package app.orbit.hub.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.HubState
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.androidName
import app.orbit.hub.ui.colonized
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.components.DownloadsStat
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.components.GlassCard
import app.orbit.hub.ui.components.GlassStyle
import app.orbit.hub.ui.components.HubTopBar
import app.orbit.hub.ui.components.Markdownish
import app.orbit.hub.ui.components.PrimaryAction
import app.orbit.hub.ui.components.SectionTitle
import app.orbit.hub.ui.components.SpecRow
import app.orbit.hub.ui.components.SpecTable
import app.orbit.hub.ui.components.StatusChip
import app.orbit.hub.ui.components.TaskProgress
import app.orbit.hub.ui.components.compactCount
import app.orbit.hub.ui.formatBytes
import app.orbit.hub.ui.formatDate
import app.orbit.hub.model.FormFactor
import app.orbit.hub.ui.fx.AppSignature
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.focusGlow
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.fx.pageWidth
import app.orbit.hub.ui.fx.rememberSignaturePlayer
import app.orbit.hub.ui.parseColor
import app.orbit.hub.ui.text
import app.orbit.hub.ui.theme.LocalPalette

/** Everything about one app: header, description, features, specs, permissions, notes, history. */
@Composable
fun DetailsScreen(appId: String, state: HubState, vm: HubViewModel, onBack: () -> Unit) {
    val app = state.catalog?.app(appId)
    val list = rememberLazyListState()
    val collapse by remember { derivedStateOf { if (list.firstVisibleItemIndex > 0) 1f else (list.firstVisibleItemScrollOffset / 400f).coerceIn(0f, 1f) } }
    Column(Modifier.fillMaxSize()) {
        HubTopBar(
            title = app?.name?.text() ?: stringResource(R.string.details_title),
            onBack = onBack,
            leading = if (app != null) ({
                Box(Modifier.graphicsLayer { alpha = collapse; scaleX = 0.6f + 0.4f * collapse; scaleY = scaleX }) {
                    if (collapse > 0.05f) AppIcon(app.id, app, size = 32.dp)
                }
            }) else null,
        )
        if (app == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.details_missing), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return
        }
        val actions = rememberAppActions(app, vm) { _, _ -> }
        val installed = state.installed[app.id]
        val status = state.status(app)
        val task = state.tasks[app.id]
        val locale = LocalConfiguration.current.locales[0]
        val signerFp = state.catalog.signers[app.signer]
        val verified = signerFp != null && installed?.signerSha256?.equals(signerFp, ignoreCase = true) == true
        val downloads = state.downloads[app.id]

        LazyColumn(state = list, modifier = Modifier.fillMaxSize().pageWidth(), contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item("header") {
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - collapse * 0.6f; scaleX = 1f - collapse * 0.08f; scaleY = scaleX }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(8.dp))
                    FloatingIcon(app)
                    Spacer(Modifier.height(14.dp))
                    Text(app.name.text(), style = MaterialTheme.typography.headlineSmall)
                    Text(app.tagline.text(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusChip(status)
                        if (downloads != null) DownloadsStat(downloads)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        PrimaryAction(app, status, task, actions.install, actions.open)
                        GlassButton(stringResource(R.string.menu_report), actions.report, style = GlassStyle.OUTLINED, icon = Icons.Outlined.BugReport)
                    }
                    AnimatedVisibility(task != null) {
                        if (task != null) GlassCard(Modifier.fillMaxWidth().padding(top = 12.dp), contentPadding = PaddingValues(14.dp)) {
                            TaskProgress(task, actions.cancel, actions.retry, actions.dismiss)
                        }
                    }
                }
            }
            item("about") {
                SectionTitle(stringResource(R.string.details_what_it_does), Modifier.padding(horizontal = 0.dp))
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) { Markdownish(app.description.text()) }
            }
            if (app.features.isNotEmpty()) item("features") {
                SectionTitle(stringResource(R.string.details_features))
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        app.features.forEach { f ->
                            Row(Modifier.padding(vertical = 4.dp)) {
                                Text(f.icon, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(36.dp))
                                Column {
                                    Text(f.title.text(), style = MaterialTheme.typography.titleSmall)
                                    Text(f.text.text(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            item("specs") {
                SectionTitle(stringResource(R.string.details_specs))
                val rows = buildList {
                    add(SpecRow(stringResource(R.string.spec_package), app.packageName, mono = true))
                    add(SpecRow(stringResource(R.string.spec_version), stringResource(R.string.spec_version_value, app.latest.versionName, app.latest.versionCode)))
                    if (installed != null) add(SpecRow(stringResource(R.string.spec_installed), stringResource(R.string.spec_version_value, installed.versionName, installed.versionCode)))
                    add(SpecRow(stringResource(R.string.spec_size), formatBytes(app.latest.build.size)))
                    add(SpecRow(stringResource(R.string.spec_min_android), androidName(app.latest.minSdk)))
                    add(SpecRow(stringResource(R.string.spec_devices), platformNames(app.platforms)))
                    add(SpecRow(stringResource(R.string.spec_released), formatDate(app.latest.createdAt, locale)))
                    if (downloads != null) add(SpecRow(stringResource(R.string.spec_downloads), compactCount(downloads)))
                    add(SpecRow(stringResource(R.string.spec_developer), Hub.DEVELOPER))
                    if (signerFp != null) add(SpecRow(stringResource(R.string.spec_signer), colonized(signerFp), mono = true, verified = verified))
                    app.specs.forEach { (l, v) -> add(SpecRow(l.text(), v.text())) }
                }
                SpecTable(rows)
            }
            if (app.permissions.isNotEmpty()) item("permissions") {
                SectionTitle(stringResource(R.string.details_permissions))
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        app.permissions.forEach { p ->
                            Column {
                                Text(p.name.text(), style = MaterialTheme.typography.titleSmall)
                                Text(p.why.text(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item("notes") {
                SectionTitle(stringResource(R.string.details_whats_new, app.latest.versionName))
                GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) { Markdownish(app.latest.notes.text()) }
            }
            if (app.history.isNotEmpty()) item("history") { History(app) }
            item("bottom") { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
    }
}

/** "Phones · Tablets · Android TV" for a catalogue `platforms` set, in catalogue order. */
@Composable
fun platformNames(platforms: Set<String>): String {
    val names = listOf(
        FormFactor.PHONE to stringResource(R.string.platform_phone),
        FormFactor.TABLET to stringResource(R.string.platform_tablet),
        FormFactor.TV to stringResource(R.string.platform_tv),
    )
    return names.filter { (f, _) -> f.key in platforms }.joinToString(" · ") { it.second }
}

/** The big icon floating inside a glass tile tinted with the app's colour, with its idle signature. */
@Composable
private fun FloatingIcon(app: HubApp) {
    val pal = LocalPalette.current
    val accent = parseColor(app.color, pal.nebula)
    val ambient = LocalAmbientMotion.current
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(if (ambient) 3600 else 1_000_000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y",
    )
    val signature = rememberSignaturePlayer()
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier.size(132.dp).focusGlow(RoundedCornerShape(36.dp), scale = 1.04f).liquidGlass(RoundedCornerShape(36.dp), tint = accent.copy(alpha = 0.18f))
            .clickable(interaction, indication = null) { signature.play() },
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(app.id, app, size = 84.dp, modifier = Modifier.graphicsLayer { translationY = float * 3.5f * density })
        AppSignature(app.id, signature.progress, accent, Modifier.size(132.dp), idle = true)
    }
}

@Composable
private fun History(app: HubApp) {
    var open by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    SectionTitle(stringResource(R.string.details_history)) {
        Icon(Icons.Outlined.ExpandMore, contentDescription = null, Modifier.graphicsLayer { rotationZ = if (open) 180f else 0f })
    }
    GlassCard(Modifier.fillMaxWidth().focusGlow().clickable { open = !open }, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val shown = if (open) app.history else app.history.take(1)
            shown.forEach { h ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(h.versionName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(formatDate(h.createdAt, locale), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Markdownish(h.notes.text())
                }
            }
            if (!open && app.history.size > 1) {
                Text(pluralStringResource(R.plurals.details_history_more, app.history.size - 1, app.history.size - 1), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
