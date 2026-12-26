package app.orbit.hub.install

import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * Installs, uninstalls and opens apps. Installs go through a [PackageInstaller] session whose result is
 * reported by [InstallReceiver]; when a session cannot be created the APK is handed to the system
 * installer through the FileProvider instead.
 */
object Installer {
    internal const val ACTION_RESULT = "app.orbit.hub.INSTALL_RESULT"

    /** True when this app may install packages ("Install unknown apps" granted; always true below API 26). */
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()

    /** Opens the system page where the user allows this app to install packages. */
    fun requestInstallPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT < 26) return
        // Some televisions lack the first page or the first two.
        for (intent in listOf(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${activity.packageName}".toUri()),
            Intent(Settings.ACTION_SECURITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )) {
            try { activity.startActivity(intent); return } catch (e: ActivityNotFoundException) { continue }
        }
    }

    /**
     * Installs [apk] and suspends until the system reports the outcome. Cancelling the coroutine before
     * commit abandons the session; after commit the user's dialog decides.
     */
    suspend fun install(context: Context, apk: File): InstallResult = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val installer = app.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            if (Build.VERSION.SDK_INT >= 26) setInstallReason(PackageManager.INSTALL_REASON_USER)
            setInstallLocation(PackageInfo.INSTALL_LOCATION_AUTO)
            setSize(apk.length())
            if (Build.VERSION.SDK_INT >= 31) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            if (Build.VERSION.SDK_INT >= 33) setPackageSource(PackageInstaller.PACKAGE_SOURCE_STORE)
        }
        val sessionId = try {
            installer.createSession(params)
        } catch (e: IOException) {
            return@withContext installWithIntent(app, apk)
        } catch (e: SecurityException) {
            return@withContext installWithIntent(app, apk)
        } catch (e: IllegalStateException) {
            return@withContext installWithIntent(app, apk)
        }
        val session = installer.openSession(sessionId)
        var committed = false
        try {
            val size = apk.length()
            session.openWrite("base.apk", 0, size).use { out ->
                FileInputStream(apk).use { input ->
                    val buf = ByteArray(256 * 1024)
                    var done = 0L
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (size > 0) session.setStagingProgress((done.toFloat() / size).coerceIn(0f, 1f))
                    }
                }
                session.fsync(out)
            }
            val intent = Intent(app, InstallReceiver::class.java).setAction(ACTION_RESULT).setPackage(app.packageName)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            val pending = PendingIntent.getBroadcast(app, sessionId, intent, flags)
            coroutineScope {
                // Subscribe before commit so a fast result is never missed.
                val result = async(start = CoroutineStart.UNDISPATCHED) {
                    InstallEvents.events.first { it.sessionId == sessionId }.result
                }
                committed = true
                session.commit(pending.intentSender)
                session.close()
                result.await()
            }
        } catch (t: Throwable) {
            if (!committed) runCatching { session.abandon() }
            throw t
        } finally {
            runCatching { session.close() }
        }
    }

    /** Fallback: hands [apk] to the system installer activity through the FileProvider. */
    fun installWithIntent(context: Context, apk: File): InstallResult {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return try {
            context.startActivity(intent)
            InstallResult.Delegated
        } catch (e: ActivityNotFoundException) {
            InstallResult.Failure(PackageInstaller.STATUS_FAILURE, e.message)
        }
    }

    /** Asks the system to uninstall [pkg]; the user confirms in a system dialog. */
    fun uninstall(context: Context, pkg: String): Boolean {
        val intent = Intent(Intent.ACTION_DELETE, "package:$pkg".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent); true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }

    /** Launches [pkg] (a TV-only app has just a Leanback entry); false when it is not installed or has none. */
    fun open(context: Context, pkg: String): Boolean {
        val pm = context.packageManager
        val intent = (pm.getLaunchIntentForPackage(pkg) ?: pm.getLeanbackLaunchIntentForPackage(pkg))?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: return false
        return try {
            context.startActivity(intent); true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }
}
