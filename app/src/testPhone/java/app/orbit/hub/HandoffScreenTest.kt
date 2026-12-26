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
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import app.orbit.hub.data.CatalogParser
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HubState
import app.orbit.hub.model.Palette
import app.orbit.hub.model.TaskState
import app.orbit.hub.model.ThemeMode
import app.orbit.hub.ui.HubViewModel
import app.orbit.hub.ui.screens.HandoffScreen
import app.orbit.hub.ui.theme.OrbitTheme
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

/** What the phone edition shows on a television. */
@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rAE-w960dp-h540dp-land-television-xhdpi", application = Application::class)
class HandoffScreenTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    private val hostActivity = object : ExternalResource() {
        override fun before() {
            val app = RuntimeEnvironment.getApplication()
            shadowOf(app.packageManager).addActivityIfNotPresent(ComponentName(app.packageName, ComponentActivity::class.java.name))
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(hostActivity).around(compose)

    private fun button(id: Int) = compose.onNode(hasText(RuntimeEnvironment.getApplication().getString(id)) and hasClickAction())

    @Test fun `one button installs the television edition, and the download can be cancelled`() {
        val state = mutableStateOf(HubState(loading = false, catalog = CatalogParser.parse(TestCatalog.JSON), formFactor = FormFactor.TV, tvEdition = false))
        val vm = HubViewModel(RuntimeEnvironment.getApplication())
        compose.setContent {
            LocalInputModeManager.current.requestInputMode(InputMode.Keyboard)
            OrbitTheme(ThemeMode.DARK, Palette.entries.first(), tv = true) { HandoffScreen(state.value, vm) }
        }
        compose.waitForIdle()
        button(R.string.action_install).assertIsFocused().assertHeightIsEqualTo(48.dp)

        compose.runOnIdle { state.value = state.value.copy(tasks = mapOf("hub-tv" to TaskState.Downloading(0.4f, 960_000, 2_400_000))) }
        compose.waitForIdle()
        compose.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        compose.waitForIdle()
        button(R.string.action_cancel).assertIsFocused()
    }
}
