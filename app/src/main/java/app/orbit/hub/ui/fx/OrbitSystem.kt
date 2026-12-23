package app.orbit.hub.ui.fx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HubApp
import app.orbit.hub.ui.components.AppIcon
import app.orbit.hub.ui.parseColor
import app.orbit.hub.ui.theme.LocalDarkTheme
import app.orbit.hub.ui.theme.LocalPalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private class RingSpec(val rx: Float, val ry: Float, val tiltDeg: Float, val parallax: Float)

/**
 * The Home hero: the pearl Orbit planet inside a large glass orb, the core apps as moons on an
 * inner tilted ring and the tools on an outer one, both turning slowly and leaning with the
 * device. A moon glows and pulses when an update is waiting, and is dimmed with a dashed halo
 * when the app is not installed. Tapping a moon plays the app's signature and reports its centre
 * (root coordinates) through [onApp]; tapping the planet spins it and calls [onPlanet]. Moons and
 * planet are D-pad focus stops (the glass focus ring), so the hero works from a remote too; the
 * root switches the backdrop blur off on televisions, which keeps the orbits cheap to draw there.
 */
@Composable
fun OrbitSystem(
    apps: List<HubApp>,
    status: (HubApp) -> AppStatus,
    /** 0..1 pull-to-refresh distance: the rings tighten while pulling. */
    pull: Float,
    refreshing: Boolean,
    onApp: (HubApp, Offset) -> Unit,
    onPlanet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ambient = LocalAmbientMotion.current
    val pal = LocalPalette.current
    val dark = LocalDarkTheme.current
    val tilt = LocalTilt.current.value
    val transition = rememberInfiniteTransition(label = "orbits")
    val inner by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(if (ambient) 40_000 else 1_000_000, easing = LinearEasing)), label = "inner")
    val outer by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(if (ambient) 60_000 else 1_000_000, easing = LinearEasing)), label = "outer")
    val breathe by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe")

    val spin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(refreshing) {
        if (refreshing) {
            while (true) spin.animateTo(spin.value + 360f, tween(1400, easing = LinearEasing))
        } else if (spin.value % 360f != 0f) {
            spin.animateTo((spin.value / 360f).roundToInt() * 360f + 360f, tween(700, easing = FastOutSlowInEasing))
            spin.snapTo(0f)
        }
    }
    val tighten by animateFloatAsState(1f - 0.07f * pull.coerceIn(0f, 1f), label = "tighten")
    val signature = rememberSignaturePlayer()
    var playingId by remember { mutableStateOf<String?>(null) }
    val centers = remember { mutableStateMapOf<String, Offset>() }

    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val orb = min(maxWidth, 340.dp)
        val density = LocalDensity.current
        val orbPx = with(density) { orb.toPx() }
        val parallaxPx = with(density) { 10.dp.toPx() }
        val rings = listOf(
            RingSpec(orbPx * 0.31f * tighten, orbPx * 0.31f * 0.40f * tighten, -18f, 0.6f),
            RingSpec(orbPx * 0.445f * tighten, orbPx * 0.445f * 0.36f * tighten, 14f, 1f),
        )
        val innerApps = apps.filter { it.group == "core" }.sortedBy { it.order }
        val outerApps = apps.filter { it.group == "tools" }.sortedBy { it.order }
        fun place(spec: RingSpec, angleDeg: Float): Pair<Offset, Boolean> {
            val th = angleDeg * PI.toFloat() / 180f
            val local = Offset(spec.rx * cos(th), spec.ry * sin(th))
            val rot = spec.tiltDeg * PI.toFloat() / 180f
            val p = Offset(local.x * cos(rot) - local.y * sin(rot), local.x * sin(rot) + local.y * cos(rot)) +
                Offset(tilt.x, tilt.y) * parallaxPx * spec.parallax
            return p to (sin(th) < 0f)
        }
        val moons = buildList {
            innerApps.forEachIndexed { i, a -> add(Triple(a, place(rings[0], inner + i * 180f), 0)) }
            val outerStep = 360f / maxOf(1, outerApps.size)
            outerApps.forEachIndexed { i, a -> add(Triple(a, place(rings[1], outer + 90f + i * outerStep), 1)) }
        }

        Box(Modifier.size(orb), contentAlignment = Alignment.Center) {
            // The glass orb, reflecting the palette.
            Box(
                Modifier.size(orb * 0.98f)
                    .liquidGlass(CircleShape, tint = Color.Transparent, strength = 0.6f)
                    .drawBehind {
                        drawCircle(Brush.radialGradient(listOf(pal.accent.copy(alpha = 0.22f), Color.Transparent), center = Offset(size.width * (0.25f + tilt.x * 0.1f), size.height * 0.2f), radius = size.width * 0.6f))
                        drawCircle(Brush.radialGradient(listOf(pal.nebula.copy(alpha = 0.28f), Color.Transparent), center = Offset(size.width * (0.8f + tilt.x * 0.1f), size.height * 0.85f), radius = size.width * 0.6f))
                        drawCircle(Color.White.copy(alpha = if (dark) 0.05f else 0.25f), radius = size.width * 0.5f, style = Stroke(1.5f * density.density))
                    },
            )
            // Rings.
            Canvas(Modifier.size(orb)) {
                for (r in rings) {
                    val shift = Offset(tilt.x, tilt.y) * parallaxPx * r.parallax
                    rotate(r.tiltDeg, center + shift) {
                        val tl = Offset(center.x + shift.x - r.rx, center.y + shift.y - r.ry)
                        val sz = Size(r.rx * 2, r.ry * 2)
                        drawOval(Color.White.copy(alpha = if (dark) 0.06f else 0.18f), tl, sz, style = Stroke(7f * density.density))
                        drawOval(
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = if (dark) 0.55f else 0.9f), pal.accent.copy(alpha = 0.35f)), start = tl, end = tl + Offset(sz.width, sz.height)),
                            tl, sz, style = Stroke(1.6f * density.density),
                        )
                    }
                }
            }
            moons.filter { it.second.second }.forEach { (app, pos, _) ->
                Moon(app, status(app), pos.first, behind = true, breathe, signature, playingId, centers) { playingId = app.id; signature.play { centers[app.id]?.let { onApp(app, it) } } }
            }
            // The planet.
            OrbitLogo(
                Modifier.size(orb * 0.40f)
                    .offset { IntOffset((-tilt.x * parallaxPx * 0.4f).roundToInt(), (-tilt.y * parallaxPx * 0.4f).roundToInt()) }
                    .focusGlowCircle(scale = 1.05f)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        scope.launch { spin.animateTo(spin.value + 360f, tween(900, easing = FastOutSlowInEasing)); spin.snapTo(0f) }
                        onPlanet()
                    },
                tilt = tilt, animated = ambient, spin = spin.value,
            )
            moons.filter { !it.second.second }.forEach { (app, pos, _) ->
                Moon(app, status(app), pos.first, behind = false, breathe, signature, playingId, centers) { playingId = app.id; signature.play { centers[app.id]?.let { onApp(app, it) } } }
            }
        }
    }
}

@Composable
private fun Moon(
    app: HubApp,
    status: AppStatus,
    pos: Offset,
    behind: Boolean,
    breathe: Float,
    signature: SignaturePlayer,
    playingId: String?,
    centers: MutableMap<String, Offset>,
    onTap: () -> Unit,
) {
    val pal = LocalPalette.current
    val accent = parseColor(app.color, pal.accent)
    val scale = if (behind) 0.82f else 1f
    val alpha = (if (behind) 0.75f else 1f) * (if (status == AppStatus.NOT_INSTALLED) 0.6f else 1f)
    val interaction = remember { MutableInteractionSource() }
    val bead = 44.dp
    Box(
        Modifier
            .offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
            .size(84.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(bead)
                .onGloballyPositioned { c -> centers[app.id] = c.positionInRoot() + Offset(c.size.width / 2f, c.size.height / 2f) }
                .drawBehind {
                    when (status) {
                        AppStatus.UPDATE -> {
                            val r = size.minDimension * (0.62f + 0.12f * breathe)
                            drawCircle(Brush.radialGradient(listOf(pal.accent.copy(alpha = 0.45f + 0.25f * breathe), Color.Transparent), center = center, radius = r), r, center)
                            drawCircle(pal.accent.copy(alpha = 0.7f + 0.3f * breathe), size.minDimension * 0.56f, center, style = Stroke(1.5f * density))
                        }
                        AppStatus.NOT_INSTALLED -> drawCircle(
                            Color.White.copy(alpha = 0.6f), size.minDimension * 0.6f, center,
                            style = Stroke(1.2f * density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * density, 4f * density))),
                        )
                        AppStatus.UP_TO_DATE -> Unit
                    }
                }
                .glassPress(interaction, 0.92f)
                .focusGlowCircle(scale = 1.12f)
                .liquidGlass(CircleShape, strength = 0.9f, shadow = !behind)
                .clickable(interaction, indication = null, onClick = onTap),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(app.id, app, size = 30.dp)
        }
        AppSignature(app.id, if (playingId == app.id) signature.progress else 1f, accent, Modifier.size(84.dp))
    }
}
