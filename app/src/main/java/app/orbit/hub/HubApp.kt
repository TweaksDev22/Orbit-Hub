package app.orbit.hub

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import app.orbit.hub.data.HubRepository
import app.orbit.hub.work.UpdateWorker
import kotlinx.coroutines.runBlocking

/**
 * Application entry: owns the process-wide [HubRepository], creates the "updates" notification channel,
 * restores the saved app language and schedules the periodic update check (phone edition).
 */
class HubApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val repo = repository(this)
        // Tiny DataStore file; reading it synchronously here keeps the first Activity in the right locale.
        val prefs = runBlocking { repo.prefs.current() }
        applyLocale(prefs.language)
        // Televisions do not show notifications of installed apps: Orbit Hub TV looks for updates when it opens.
        if (BuildConfig.TV) return
        UpdateWorker.createChannel(this)
        if (prefs.autoCheck) UpdateWorker.schedule(this) else UpdateWorker.cancel(this)
    }

    companion object {
        // The repository only holds the Application context, so it cannot leak an Activity.
        @SuppressLint("StaticFieldLeak")
        @Volatile private var instance: HubRepository? = null

        /** The lazily created, process-wide repository. */
        fun repository(context: Context): HubRepository =
            instance ?: synchronized(this) { instance ?: HubRepository(context.applicationContext).also { instance = it } }

        /** Applies [tag] (BCP-47) as the per-app locale; null or blank follows the system. */
        fun applyLocale(tag: String?) {
            val wanted = if (tag.isNullOrBlank()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
            if (AppCompatDelegate.getApplicationLocales() != wanted) AppCompatDelegate.setApplicationLocales(wanted)
        }
    }
}
