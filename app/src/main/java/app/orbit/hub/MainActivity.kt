package app.orbit.hub

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.orbit.hub.ui.HubRoot
import app.orbit.hub.ui.HubViewModel

/**
 * The single Activity. AppCompat so per-app locales work below API 33; the whole UI is Compose
 * ([HubRoot]). Asks for POST_NOTIFICATIONS once on first launch (API 33+).
 */
class MainActivity : AppCompatActivity() {
    private val viewModel: HubViewModel by viewModels()
    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { HubRoot(viewModel) }
        if (savedInstanceState == null) {
            handleIntent(intent)
            requestNotificationsIfNeeded()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.getStringExtra(EXTRA_APP_ID)?.let { viewModel.showDetails(it) }
    }

    private fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT < 33) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!granted) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    companion object {
        /** Intent extra: catalog app id whose details should open (set by update notifications). */
        const val EXTRA_APP_ID = "app.orbit.hub.extra.APP_ID"
    }
}
