package app.orbit.hub

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import app.orbit.hub.data.CatalogParser
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HubState
import app.orbit.hub.model.InstalledInfo
import app.orbit.hub.model.Palette
import app.orbit.hub.model.TaskState
import app.orbit.hub.model.ThemeMode
import app.orbit.hub.ui.TvActions
import app.orbit.hub.ui.TvBackdrop
import app.orbit.hub.ui.TvScreens
import app.orbit.hub.ui.theme.OrbitTheme
import app.orbit.hub.ui.updateIds
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Orbit Hub TV with real remote keys, in Arabic (laid out right to left). */
@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rAE-w960dp-h540dp-land-television-xhdpi", application = Application::class)
class TvScreensTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    private val hostActivity = object : ExternalResource() {
        override fun before() {
            val app = RuntimeEnvironment.getApplication()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app.packageName, ComponentActivity::class.java.name))
            app.setTheme(R.style.Theme_OrbitHub_Main)
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(hostActivity).around(compose)

    private val said = ArrayList<String>()
    private val state = mutableStateOf(HubState(loading = false, catalog = CatalogParser.parse(TestCatalog.JSON), formFactor = FormFactor.TV, tvEdition = true))
    private val actions = TvActions(
        install = { said += "install $it" }, installAll = { said += "all $it" }, cancel = { said += "cancel $it" }, open = { said += "open $it" },
        uninstall = { said += "remove $it" }, refresh = { said += "refresh" }, setLanguage = { said += "language $it" }, setPalette = { said += "palette $it" },
    )

    private fun str(id: Int, vararg a: Any) = RuntimeEnvironment.getApplication().getString(id, *a)
    private fun tile(id: String) = compose.onNode(hasContentDescription("اسم $id") and hasClickAction())
    private fun button(id: Int, vararg a: Any) = compose.onNode(hasText(str(id, *a)) and hasClickAction())
    private fun press(keys: List<Key>) = keys.forEach { key -> compose.onRoot().performKeyInput { pressKey(key) }; compose.waitForIdle() }
    private fun back() { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; compose.waitForIdle() }
    private fun press(key: Key) = press(listOf(key))
    private fun installed(id: String, code: Long) = id to InstalledInfo("app.test.$id", code, "1.0.$code", "cd")

    private fun show() {
        lateinit var input: InputModeManager
        val shown = mutableStateOf(false)
        compose.setContent {
            input = LocalInputModeManager.current
            OrbitTheme(ThemeMode.DARK, Palette.ORBIT, tv = true) { TvBackdrop { if (shown.value) TvScreens(state.value, actions, canInstall = false) } }
        }
        // A television is never in touch mode, where nothing takes focus.
        compose.runOnIdle { input.requestInputMode(InputMode.Keyboard); shown.value = true }
        compose.waitForIdle()
    }

    @Test fun `the television app is first, and installing keeps the remote on one button`() {
        show()
        tile("movies-tv").assertIsFocused()
        press(Key.DirectionDown); tile("services").assertIsFocused().assertIsDisplayed()
        press(Key.DirectionLeft); tile("hub-tv").assertIsFocused()
        press(listOf(Key.DirectionUp, Key.DirectionCenter))
        button(R.string.action_install).assertIsFocused(); press(Key.DirectionCenter)
        state.value = state.value.copy(tasks = mapOf("movies-tv" to TaskState.Downloading(0.4f, 20_000_000, 50_000_000))); compose.waitForIdle()
        button(R.string.action_cancel).assertIsFocused()
        state.value = state.value.copy(tasks = mapOf("movies-tv" to TaskState.Failed("لا يوجد اتصال"))); compose.waitForIdle()
        button(R.string.action_retry).assertIsFocused(); press(Key.DirectionCenter)
        state.value = state.value.copy(tasks = emptyMap(), installed = mapOf(installed("movies-tv", 2))); compose.waitForIdle()
        button(R.string.action_open).assertIsFocused(); press(listOf(Key.DirectionCenter, Key.DirectionDown, Key.DirectionCenter))
        assertEquals(listOf("install movies-tv", "install movies-tv", "open movies-tv", "remove movies-tv"), said)
        // Uninstalled while the remote was on the button that disappears.
        state.value = state.value.copy(installed = emptyMap()); compose.waitForIdle(); button(R.string.action_install).assertIsFocused()
        back(); tile("movies-tv").assertIsFocused()
    }

    @Test fun `the text scrolls to its end and gives the remote back`() {
        show(); press(listOf(Key.DirectionCenter, Key.DirectionLeft))
        val reader = compose.onNode(hasTestTag("reader")).assertIsFocused()
        repeat(12) { press(Key.DirectionDown) }; reader.assertIsFocused()
        compose.onNode(hasText("app.test.movies-tv")).assertIsDisplayed()
        press(Key.DirectionRight); button(R.string.action_install).assertIsFocused()
    }

    @Test fun `updates are offered together with this app last, and settings answer the remote`() {
        state.value = state.value.copy(installed = mapOf(installed("hub-tv", 1), installed("movies-tv", 1), installed("services", 2), installed("hub", 1)))
        assertEquals(listOf("movies-tv", "hub-tv"), state.value.updateIds())
        show(); press(Key.DirectionUp)
        repeat(3) { if (runCatching { button(R.string.tv_update_all, 2).assertIsFocused() }.isFailure) press(Key.DirectionRight) }
        button(R.string.tv_update_all, 2).assertIsFocused(); press(listOf(Key.DirectionCenter, Key.DirectionLeft, Key.DirectionLeft))
        button(R.string.settings_title).assertIsFocused(); press(Key.DirectionCenter)
        button(R.string.language_system).assertIsFocused()
        press(listOf(Key.DirectionLeft, Key.DirectionCenter, Key.DirectionDown, Key.DirectionDown, Key.DirectionDown, Key.DirectionDown))
        button(R.string.menu_uninstall).assertIsFocused(); press(Key.DirectionCenter); back()
        tile("movies-tv").assertIsFocused()
        assertEquals(listOf("all [movies-tv, hub-tv]", "language ar", "remove hub"), said)
    }

    @Test fun `without a catalogue the remote is on Refresh`() {
        state.value = HubState(loading = false, error = "لا يوجد اتصال", formFactor = FormFactor.TV, tvEdition = true)
        show(); button(R.string.tv_check_updates).assertIsFocused(); press(Key.DirectionCenter)
        assertEquals(listOf("refresh"), said)
        state.value = state.value.copy(error = null, catalog = CatalogParser.parse(TestCatalog.JSON)); compose.waitForIdle()
        tile("movies-tv").assertIsFocused()
    }

}
