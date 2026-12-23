package app.orbit.hub.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.orbit.hub.Hub
import app.orbit.hub.R
import app.orbit.hub.model.HubPrefs
import app.orbit.hub.ui.components.GlassButton
import app.orbit.hub.ui.fx.GlassCapsule
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.LocalTilt
import app.orbit.hub.ui.fx.OrbitLogo
import app.orbit.hub.ui.fx.drawSparkle
import app.orbit.hub.ui.fx.focusGlow
import app.orbit.hub.ui.fx.glassPress
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.theme.LocalPalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class Spark(val angle: Float, val dist: Float, val size: Float, val delay: Float)

/**
 * First launch: sparkles fly in and assemble into the Orbit planet, the ring draws itself, then
 * the title, pitch and a row of glass language capsules fade in.
 */
@Composable
fun IntroScreen(prefs: HubPrefs, onLanguage: (String?) -> Unit, onStart: () -> Unit) {
    val ambient = LocalAmbientMotion.current
    val tilt = LocalTilt.current.value
    val pal = LocalPalette.current
    val reveal = remember { Animatable(if (ambient) 0f else 1f) }
    val sparks = remember {
        val rnd = Random(7)
        List(26) { Spark(rnd.nextFloat() * 360f, 0.9f + rnd.nextFloat() * 0.8f, 2f + rnd.nextFloat() * 3f, rnd.nextFloat() * 0.25f) }
    }
    LaunchedEffect(Unit) { if (reveal.value < 1f) reveal.animateTo(1f, tween(2600, easing = FastOutSlowInEasing)) }
    val r = reveal.value
    val textA = ((r - 0.75f) / 0.25f).coerceIn(0f, 1f)

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            OrbitLogo(Modifier.size(200.dp), tilt = tilt, animated = ambient, reveal = r)
            Canvas(Modifier.fillMaxSize()) {
                if (r >= 0.5f) return@Canvas
                for (s in sparks) {
                    val t = ((r - s.delay) / (0.5f - s.delay)).coerceIn(0f, 1f)
                    val e = 1f - (1f - t) * (1f - t) * (1f - t)
                    val d = size.minDimension * 0.5f * s.dist * (1f - e) + size.minDimension * 0.12f * (1f - e)
                    val a = Math.toRadians(s.angle.toDouble() + t * 120.0)
                    val p = Offset(center.x + d * cos(a).toFloat(), center.y + d * sin(a).toFloat())
                    drawSparkle(p, s.size * density * (1f - e * 0.5f), Color.White.copy(alpha = (0.3f + 0.7f * t) * (1f - e * 0.9f)), s.angle + t * 180f)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Column(Modifier.graphicsLayer { alpha = textA; translationY = (1f - textA) * 24f * density }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.by_developer, Hub.DEVELOPER),
                style = MaterialTheme.typography.labelLarge, color = pal.accent,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.intro_pitch),
                style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            LanguageCapsules(prefs.language, onLanguage)
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.graphicsLayer { alpha = textA }) {
            GlassButton(stringResource(R.string.intro_start), onStart, Modifier.fillMaxWidth(), enabled = textA > 0.9f)
        }
        Spacer(Modifier.height(28.dp))
    }
}

/** System / English / العربية as a row of glass capsules; the chosen one is tinted. */
@Composable
fun LanguageCapsules(current: String?, onLanguage: (String?) -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val options = listOf(null to stringResource(R.string.language_system), "en" to "English", "ar" to "العربية")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { (tag, label) ->
            val selected = tag == current
            val interaction = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .glassPress(interaction, 0.94f)
                    .focusGlow(GlassCapsule, scale = 1.06f)
                    .liquidGlass(GlassCapsule, tint = if (selected) pal.accent.copy(alpha = 0.28f) else null, strength = 1.2f, shadow = selected)
                    .clickable(interaction, indication = null) { onLanguage(tag) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) pal.accent else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
