package app.orbit.hub.install

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Outcome of one [PackageInstaller] session. */
sealed class InstallResult {
    data class Success(val packageName: String?) : InstallResult()
    /** [status] is a `PackageInstaller.STATUS_FAILURE*` constant. */
    data class Failure(val status: Int, val message: String?) : InstallResult()
    /** The user dismissed the system confirmation. */
    data object Cancelled : InstallResult()
    /** The APK was handed to the system installer activity; the outcome arrives as a package broadcast. */
    data object Delegated : InstallResult()
}

/** One finished session, published on [InstallEvents.events]. */
data class InstallEvent(val sessionId: Int, val result: InstallResult)

/** Process-wide stream of install session results, fed by [InstallReceiver]. */
object InstallEvents {
    private val _events = MutableSharedFlow<InstallEvent>(replay = 8, extraBufferCapacity = 16)
    val events: SharedFlow<InstallEvent> = _events.asSharedFlow()

    fun publish(sessionId: Int, result: InstallResult) {
        _events.tryEmit(InstallEvent(sessionId, result))
    }
}

/**
 * Receives the status broadcasts of sessions committed by [Installer]: launches the system confirmation
 * when the user has to approve, and publishes the final result to [InstallEvents]. Manifest: `exported="false"`.
 */
class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Installer.ACTION_RESULT) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = confirmationIntent(intent)
                if (confirm == null) {
                    InstallEvents.publish(sessionId, InstallResult.Failure(PackageInstaller.STATUS_FAILURE, message))
                    return
                }
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(confirm)
                } catch (e: RuntimeException) {
                    InstallEvents.publish(sessionId, InstallResult.Failure(PackageInstaller.STATUS_FAILURE, e.message))
                }
            }
            PackageInstaller.STATUS_SUCCESS ->
                InstallEvents.publish(sessionId, InstallResult.Success(intent.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME)))
            PackageInstaller.STATUS_FAILURE_ABORTED -> InstallEvents.publish(sessionId, InstallResult.Cancelled)
            else -> InstallEvents.publish(sessionId, InstallResult.Failure(status, message))
        }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("UnsafeIntentLaunch")
    private fun confirmationIntent(intent: Intent): Intent? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        else intent.getParcelableExtra(Intent.EXTRA_INTENT)
}
