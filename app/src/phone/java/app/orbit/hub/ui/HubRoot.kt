package app.orbit.hub.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbit.hub.R
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.TaskState
import app.orbit.hub.ui.fx.LocalAmbientMotion
import app.orbit.hub.ui.fx.LocalFormFactor
import app.orbit.hub.ui.fx.LocalHazeState
import app.orbit.hub.ui.fx.LocalTilt
import app.orbit.hub.ui.fx.Starfield
import app.orbit.hub.ui.fx.TvOverscanHorizontal
import app.orbit.hub.ui.fx.TvOverscanVertical
import app.orbit.hub.ui.fx.liquidGlass
import app.orbit.hub.ui.fx.rememberAmbientMotionEnabled
import app.orbit.hub.ui.fx.rememberDeviceTilt
import app.orbit.hub.ui.fx.rememberHubHaptics
import app.orbit.hub.ui.screens.AboutScreen
import app.orbit.hub.ui.screens.DetailsScreen
import app.orbit.hub.ui.screens.HandoffScreen
import app.orbit.hub.ui.screens.HomeScreen
import app.orbit.hub.ui.screens.IntroScreen
import app.orbit.hub.ui.screens.SetupScreen
import app.orbit.hub.ui.screens.SettingsScreen
import app.orbit.hub.ui.theme.LocalDarkTheme
import app.orbit.hub.ui.theme.OrbitTheme
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * The whole UI: theme, starfield (the Haze blur source), navigation between the screens,
 * snackbars for failures and messages, the install-permission prompt and the haptic cues.
 *
 * On a television ([FormFactor.TV]) there is one screen left, [HandoffScreen]: it installs Orbit Hub TV
 * (src/tv), which carries the television apps. It is drawn larger, inset by the overscan margin, without blur or tilt.
 */
@Composable
fun HubRoot(vm: HubViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val tv = state.formFactor == FormFactor.TV
    OrbitTheme(state.prefs.themeMode, state.prefs.palette, tv = tv) {
        val dark = LocalDarkTheme.current
        val ambient = rememberAmbientMotionEnabled()
        val tilt = rememberDeviceTilt(enabled = ambient && !tv)
        val haze = rememberHazeState()
        SystemBars(dark)
        CompositionLocalProvider(
            LocalTilt provides tilt, LocalAmbientMotion provides ambient,
            LocalHazeState provides if (tv) null else haze, LocalFormFactor provides state.formFactor,
        ) {
            Starfield(tilt.value, dark, canvasModifier = if (tv) Modifier else Modifier.hazeSource(haze)) {
                val inset = if (tv) Modifier.padding(horizontal = TvOverscanHorizontal, vertical = TvOverscanVertical) else Modifier
                Box(Modifier.fillMaxSize().then(inset)) {
                    if (!state.prefs.introSeen && !state.handsOver) {
                        IntroScreen(state.prefs, vm::setLanguage, vm::markIntroSeen)
                    } else {
                        Screens(state, vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun Screens(state: app.orbit.hub.model.HubState, vm: HubViewModel) {
    val nav = rememberNavigator()
    val snackbar = remember { SnackbarHostState() }
    val window = LocalWindowInfo.current.containerSize
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val activity = LocalActivity.current
    val resources = LocalResources.current
    val haptics = rememberHubHaptics()
    var askInstallPermission by remember { mutableStateOf(false) }

    BackHandler(nav.canPop) { nav.pop() }

    fun openDetails(appId: String, origin: Offset?) {
        val from = if (origin != null && window.width > 0 && window.height > 0) {
            TransformOrigin(origin.x / window.width, origin.y / window.height)
        } else TransformOrigin.Center
        nav.push(Screen.Details(appId), from)
    }

    // One-shot events from the view model.
    LaunchedEffect(vm) {
        vm.events.collect { e ->
            when (e) {
                HubEvent.InstallPermissionRequired -> askInstallPermission = true
                is HubEvent.Message -> snackbar.showSnackbar(e.text, duration = SnackbarDuration.Short)
                is HubEvent.ShowDetails -> openDetails(e.appId, null)
            }
        }
    }
    // Failures surface as a snackbar with Retry; download quarters and success tick the haptics.
    val retryLabel = stringResource(R.string.action_retry)
    val failedLabel = stringResource(R.string.task_failed)
    val quarters = remember { mutableMapOf<String, Int>() }
    LaunchedEffect(state.tasks) {
        for ((id, task) in state.tasks) {
            when (task) {
                is TaskState.Downloading -> {
                    val q = (task.progress * 4).toInt()
                    if (q > (quarters[id] ?: 0)) { quarters[id] = q; haptics.tick() }
                }
                TaskState.Done -> { quarters.remove(id); haptics.success() }
                is TaskState.Failed -> {
                    quarters.remove(id)
                    val name = state.catalog?.app(id)?.name?.get(if (rtl) "ar" else "en") ?: id
                    val result = snackbar.showSnackbar("$name: ${task.message.ifBlank { failedLabel }}", actionLabel = retryLabel, duration = SnackbarDuration.Long)
                    if (result == SnackbarResult.ActionPerformed) vm.retry(id)
                }
                else -> Unit
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = nav.current,
            transitionSpec = {
                val zoom = targetState is Screen.Details || initialState is Screen.Details
                if (zoom) {
                    if (nav.forward) {
                        (fadeIn(tween(320)) + scaleIn(tween(380, easing = FastOutSlowInEasing), initialScale = 0.6f, transformOrigin = nav.origin))
                            .togetherWith(fadeOut(tween(220)) + scaleOut(tween(380), targetScale = 1.04f))
                    } else {
                        (fadeIn(tween(260)) + scaleIn(tween(360), initialScale = 1.04f))
                            .togetherWith(fadeOut(tween(260)) + scaleOut(tween(360, easing = FastOutSlowInEasing), targetScale = 0.6f, transformOrigin = nav.origin))
                    }
                } else {
                    val dir = if (rtl) -1 else 1
                    if (nav.forward) {
                        (slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it / 5 * dir } + fadeIn(tween(300)) + scaleIn(tween(360), initialScale = 0.96f))
                            .togetherWith(slideOutHorizontally(tween(360)) { -it / 8 * dir } + fadeOut(tween(240)))
                    } else {
                        (slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { -it / 8 * dir } + fadeIn(tween(300)))
                            .togetherWith(slideOutHorizontally(tween(360)) { it / 5 * dir } + fadeOut(tween(240)) + scaleOut(tween(360), targetScale = 0.96f))
                    }
                }
            },
            label = "screens",
        ) { screen ->
            when (screen) {
                Screen.Intro, Screen.Home -> if (state.handsOver) HandoffScreen(state, vm) else HomeScreen(state, vm, ::openDetails, { nav.push(Screen.Setup) }, { nav.push(Screen.Settings) })
                is Screen.Details -> DetailsScreen(screen.appId, state, vm) { nav.pop() }
                Screen.Setup -> SetupScreen(state, vm) { nav.pop() }
                Screen.Settings -> SettingsScreen(state, vm, { nav.pop() }) { nav.push(Screen.About) }
                Screen.About -> AboutScreen(state, vm) { nav.pop() }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp)) { data ->
            Snackbar(
                data,
                modifier = Modifier.liquidGlass(MaterialTheme.shapes.large, strength = 1.4f),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                actionColor = MaterialTheme.colorScheme.primary,
            )
        }
    }

    if (askInstallPermission) {
        AlertDialog(
            onDismissRequest = { askInstallPermission = false },
            title = { Text(stringResource(R.string.install_permission_title)) },
            text = { Text(stringResource(R.string.install_permission_body, resources.getString(R.string.app_name))) },
            confirmButton = {
                TextButton(onClick = { askInstallPermission = false; activity?.let { vm.requestInstallPermission(it) } }) { Text(stringResource(R.string.install_permission_allow)) }
            },
            dismissButton = { TextButton(onClick = { askInstallPermission = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

/** Light or dark status/navigation bar icons to match the theme; edge-to-edge is set by the activity. */
@Composable
private fun SystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }
}
