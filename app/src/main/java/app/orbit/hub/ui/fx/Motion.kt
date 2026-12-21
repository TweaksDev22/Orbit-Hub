package app.orbit.hub.ui.fx

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/** False when the system animator scale is 0: ambient motion (orbits, breathing, floats) then stands still. */
val LocalAmbientMotion = compositionLocalOf { true }

/** Reads the system "Animator duration scale"; 0 means the user asked for no animation. */
@Composable
fun rememberAmbientMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }
}

/** The three haptic moments the Hub uses, behind one small facade. */
class HubHaptics internal constructor(private val perform: (HapticFeedbackType) -> Unit) {
    /** An install was started. */
    fun installStart() = perform(HapticFeedbackType.LongPress)
    /** Another quarter of a download finished. */
    fun tick() = perform(HapticFeedbackType.TextHandleMove)
    /** An install finished. */
    fun success() = perform(HapticFeedbackType.Confirm)
}

@Composable
fun rememberHubHaptics(): HubHaptics {
    val haptics = LocalHapticFeedback.current
    return remember(haptics) { HubHaptics { type -> runCatching { haptics.performHapticFeedback(type) } } }
}
