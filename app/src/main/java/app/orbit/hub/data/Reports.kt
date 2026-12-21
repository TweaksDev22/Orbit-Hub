package app.orbit.hub.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import app.orbit.hub.Hub
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.InstalledInfo
import java.net.URLEncoder

/** Builds the "Report a problem" link: a GitHub issue form prefilled with app, version and device. */
object Reports {

    /**
     * `…/issues/new?template=app-report.yml&labels=report&title=[Name] &app=<id>&version=…&device=…`
     * (GitHub issue forms prefill fields by their ids).
     */
    fun reportUrl(app: HubApp, installed: InstalledInfo?, huawei: Boolean): String {
        val version = buildString {
            append(installed?.versionName?.takeIf { it.isNotBlank() } ?: app.latest.versionName)
            if (installed == null) append(" (not installed)")
            if (huawei) append(" huawei")
        }
        val device = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        return Hub.REPO_URL + "/issues/new" +
            "?template=app-report.yml" +
            "&labels=report" +
            "&title=" + enc("[${app.name.get("en")}] ") +
            "&app=" + enc(app.id) +
            "&version=" + enc(version) +
            "&device=" + enc(device)
    }

    /** Opens [url] in the browser; false when none is installed. */
    fun openReport(context: Context, url: String): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}
