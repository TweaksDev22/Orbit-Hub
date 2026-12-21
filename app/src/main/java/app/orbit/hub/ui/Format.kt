package app.orbit.hub.ui

import android.content.Context
import android.os.Build
import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.graphics.toColorInt
import app.orbit.hub.R
import app.orbit.hub.model.Localized
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.TimeZone

/** The catalog language to read: "ar" when the UI runs in Arabic, otherwise English. */
@Composable
fun currentLang(): String = if (LocalConfiguration.current.locales[0].language == "ar") "ar" else "en"

/** Reads a catalog string in the current UI language. */
@Composable
fun Localized.text(): String = get(currentLang())

/** Human name of an Android API level, e.g. 29 -> "Android 10". */
@Composable
fun androidName(sdk: Int): String {
    val name = when (sdk) {
        in Int.MIN_VALUE..20 -> "4.4"
        21 -> "5.0"; 22 -> "5.1"; 23 -> "6.0"; 24 -> "7.0"; 25 -> "7.1"
        26 -> "8.0"; 27 -> "8.1"; 28 -> "9"; 29 -> "10"; 30 -> "11"; 31 -> "12"
        32 -> "12L"; 33 -> "13"; 34 -> "14"; 35 -> "15"; 36 -> "16"
        else -> null
    }
    return if (name != null) stringResource(R.string.android_version, name) else stringResource(R.string.android_api, sdk)
}

/** Formats an ISO-8601 instant such as "2026-12-20T00:00:00Z" as a medium date in [locale]. */
fun formatDate(iso: String, locale: Locale): String = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val date = Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
        date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
    } else {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val date = parser.parse(iso.substringBefore('.').removeSuffix("Z") + "Z") ?: return iso
        DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(date)
    }
}.getOrDefault(iso)

/** Formats an epoch-millis timestamp as a short date and time in [locale]. */
fun formatDateTime(millis: Long, locale: Locale): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locale).format(millis)

@Composable
fun formatDate(iso: String): String = formatDate(iso, LocalConfiguration.current.locales[0])

/** "71 MB" style sizes, localized by the platform. */
fun formatBytes(context: Context, bytes: Long): String = Formatter.formatShortFileSize(context, bytes)

@Composable
fun formatBytes(bytes: Long): String = formatBytes(LocalContext.current, bytes)

/** Parses "#RRGGBB" / "#AARRGGBB"; anything else yields [fallback]. */
fun parseColor(hex: String?, fallback: Color): Color = runCatching {
    Color(hex!!.toColorInt())
}.getOrDefault(fallback)

/** Groups a fingerprint in pairs ("85:12:99:…") so it can be compared by eye. */
fun colonized(hex: String): String = hex.uppercase().chunked(2).joinToString(":")
