package app.orbit.hub.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.TransformOrigin

/** Every destination the Hub can show. [Intro] is shown instead of the stack until it is dismissed. */
sealed interface Screen {
    data object Intro : Screen
    data object Home : Screen
    data class Details(val appId: String) : Screen
    data object Setup : Screen
    data object Settings : Screen
    data object About : Screen
}

/** A tiny back stack; [forward] tells the root which way the transition should slide. */
class Navigator(initial: Screen) {
    val stack = mutableStateListOf<Screen>(initial)
    var forward by mutableStateOf(true)
        private set

    /** Where the last pushed screen zooms in from, as fractions of the window. */
    var origin by mutableStateOf(TransformOrigin.Center)
        private set

    val current: Screen get() = stack.last()
    val canPop: Boolean get() = stack.size > 1

    fun push(screen: Screen, from: TransformOrigin = TransformOrigin.Center) {
        if (current == screen) return
        forward = true
        origin = from
        stack.add(screen)
    }

    fun pop(): Boolean {
        if (!canPop) return false
        forward = false
        stack.removeAt(stack.lastIndex)
        return true
    }
}

/** A [Navigator] rooted at [Screen.Home] that survives recomposition. */
@Composable
fun rememberNavigator(): Navigator = remember { Navigator(Screen.Home) }
