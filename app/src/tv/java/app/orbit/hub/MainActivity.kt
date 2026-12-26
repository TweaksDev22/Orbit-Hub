package app.orbit.hub

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.orbit.hub.ui.HubRoot
import app.orbit.hub.ui.HubViewModel

/** The only activity of Orbit Hub TV: hosts [HubRoot]. */
class MainActivity : AppCompatActivity() {
    private val viewModel: HubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent { HubRoot(viewModel) }
        if (savedInstanceState == null) handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.getStringExtra(EXTRA_APP_ID)?.let { viewModel.showDetails(it) }
    }

    companion object {
        /** Intent extra: catalog app id whose details should open. */
        const val EXTRA_APP_ID = "app.orbit.hub.extra.APP_ID"
    }
}
