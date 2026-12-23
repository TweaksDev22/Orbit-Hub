package app.orbit.hub.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.orbit.hub.model.HubPrefs
import app.orbit.hub.model.Palette
import app.orbit.hub.model.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(name = "hub_prefs")

/**
 * DataStore-backed settings of the Hub. [flow] emits a complete [HubPrefs] on every change; each setter
 * persists one field. Also remembers which update notifications were already shown ([notified]).
 */
class Prefs(context: Context) {
    private val store = context.applicationContext.hubDataStore

    /** Current settings, re-emitted after every change. Read errors fall back to defaults. */
    val flow: Flow<HubPrefs> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toPrefs() }

    /** One-shot snapshot of the current settings. */
    suspend fun current(): HubPrefs = flow.first()

    suspend fun setLanguage(tag: String?) = store.edit { p -> if (tag.isNullOrBlank()) p.remove(LANGUAGE) else p[LANGUAGE] = tag }
    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[THEME] = mode.name }
    suspend fun setPalette(palette: Palette) = store.edit { it[PALETTE] = palette.name }
    suspend fun setWifiOnly(value: Boolean) = store.edit { it[WIFI_ONLY] = value }
    suspend fun setAutoCheck(value: Boolean) = store.edit { it[AUTO_CHECK] = value }
    suspend fun setNotifyUpdates(value: Boolean) = store.edit { it[NOTIFY_UPDATES] = value }
    suspend fun setIntroSeen(value: Boolean) = store.edit { it[INTRO_SEEN] = value }
    suspend fun setShowAllPlatforms(value: Boolean) = store.edit { it[SHOW_ALL_PLATFORMS] = value }

    /** Null = detect automatically. */
    suspend fun setHuaweiVariant(value: Boolean?) = store.edit { p ->
        if (value == null) p.remove(HUAWEI_VARIANT) else p[HUAWEI_VARIANT] = value
    }

    /** Epoch millis of the last successful catalog check (0 when never). */
    val lastChecked: Flow<Long> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[LAST_CHECKED] ?: 0L }

    suspend fun setLastChecked(millis: Long) = store.edit { it[LAST_CHECKED] = millis }

    /** "appId:versionCode" entries for which an update notification was already posted. */
    suspend fun notified(): Set<String> = store.data.first()[NOTIFIED] ?: emptySet()

    suspend fun markNotified(appId: String, versionCode: Long) = store.edit { p ->
        p[NOTIFIED] = (p[NOTIFIED] ?: emptySet()) + notifiedKey(appId, versionCode)
    }

    private fun Preferences.toPrefs() = HubPrefs(
        language = this[LANGUAGE]?.takeIf { it.isNotBlank() },
        themeMode = this[THEME]?.let { v -> ThemeMode.entries.firstOrNull { it.name == v } } ?: ThemeMode.SYSTEM,
        palette = this[PALETTE]?.let { v -> Palette.entries.firstOrNull { it.name == v } } ?: Palette.ORBIT,
        wifiOnly = this[WIFI_ONLY] ?: false,
        autoCheck = this[AUTO_CHECK] ?: true,
        notifyUpdates = this[NOTIFY_UPDATES] ?: true,
        huaweiVariant = this[HUAWEI_VARIANT],
        introSeen = this[INTRO_SEEN] ?: false,
        showAllPlatforms = this[SHOW_ALL_PLATFORMS] ?: false,
    )

    companion object {
        private val LANGUAGE = stringPreferencesKey("language")
        private val THEME = stringPreferencesKey("theme_mode")
        private val PALETTE = stringPreferencesKey("palette")
        private val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        private val AUTO_CHECK = booleanPreferencesKey("auto_check")
        private val NOTIFY_UPDATES = booleanPreferencesKey("notify_updates")
        private val HUAWEI_VARIANT = booleanPreferencesKey("huawei_variant")
        private val INTRO_SEEN = booleanPreferencesKey("intro_seen")
        private val SHOW_ALL_PLATFORMS = booleanPreferencesKey("show_all_platforms")
        private val LAST_CHECKED = longPreferencesKey("last_checked")
        private val NOTIFIED = stringSetPreferencesKey("notified")

        fun notifiedKey(appId: String, versionCode: Long) = "$appId:$versionCode"
    }
}
