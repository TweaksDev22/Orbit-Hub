package app.orbit.hub.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.orbit.hub.HubApp
import app.orbit.hub.MainActivity
import app.orbit.hub.R
import app.orbit.hub.data.HubRepository
import app.orbit.hub.data.Prefs
import app.orbit.hub.model.AppStatus
import app.orbit.hub.model.HubState
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Periodic background check: downloads the catalog and posts one notification per app that has a newer
 * version than the installed one, once per version code. Scheduled by [schedule] when "check
 * automatically" is on.
 */
class UpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repo = HubApp.repository(applicationContext)
        val prefs = repo.prefs.current()
        val catalog = try {
            repo.fetchCatalog(force = true)
        } catch (e: IOException) {
            return if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
        repo.prefs.setLastChecked(System.currentTimeMillis())
        if (!prefs.notifyUpdates || !canNotify(applicationContext)) return Result.success()

        val installed = repo.installedApps(catalog)
        // Only the apps offered on this device are announced.
        val state = HubState(catalog = catalog, installed = installed, prefs = prefs, formFactor = HubRepository.formFactor(applicationContext))
        val notified = repo.prefs.notified()
        val lang = prefs.language ?: Locale.getDefault().language
        for (app in state.apps) {
            if (state.status(app) != AppStatus.UPDATE) continue
            val key = Prefs.notifiedKey(app.id, app.latest.versionCode)
            if (key in notified) continue
            notify(applicationContext, app.id, app.name.get(lang), app.latest.versionName)
            repo.prefs.markNotified(app.id, app.latest.versionCode)
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "updates"
        private const val WORK_NAME = "orbit-hub-update-check"

        /** Registers (or keeps) the 12-hourly check that needs a network connection. */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val request = PeriodicWorkRequestBuilder<UpdateWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        /** Creates the "updates" channel (no-op below API 26 and when it already exists). */
        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT < 26) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = android.app.NotificationChannel(CHANNEL_ID, context.getString(R.string.channel_updates), NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = context.getString(R.string.channel_updates_description)
            nm.createNotificationChannel(channel)
        }

        /** True when notifications may be posted (POST_NOTIFICATIONS granted on API 33+ and not disabled). */
        fun canNotify(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return false
            return NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        // The phone edition declares the permission; Orbit Hub TV never schedules this worker.
        @SuppressLint("MissingPermission", "NotificationPermission")
        private fun notify(context: Context, appId: String, appName: String, versionName: String) {
            if (!canNotify(context)) return
            val open = Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(MainActivity.EXTRA_APP_ID, appId)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val tap = PendingIntent.getActivity(context, appId.hashCode(), open, flags)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_mono)
                .setContentTitle(context.getString(R.string.notification_update_title, appName))
                .setContentText(context.getString(R.string.notification_update_text, versionName))
                .setContentIntent(tap)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(appId.hashCode(), notification)
            } catch (e: SecurityException) {
                // Permission revoked between the check and the post; nothing to show.
            }
        }
    }
}
