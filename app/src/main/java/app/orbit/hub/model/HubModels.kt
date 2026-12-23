package app.orbit.hub.model

/** A string in every language the catalog carries; [get] falls back to English. */
data class Localized(val values: Map<String, String>) {
    fun get(lang: String): String = values[lang] ?: values["en"] ?: values.values.firstOrNull() ?: ""
    companion object { val EMPTY = Localized(emptyMap()) }
}

data class Feature(val icon: String, val title: Localized, val text: Localized)

data class Permission(val name: Localized, val why: Localized)

/** One downloadable build of an app. */
data class Build(
    val url: String,
    val sha256: String,
    val size: Long,
    val fileName: String,
)

data class Release(
    val versionCode: Long,
    val versionName: String,
    val createdAt: String,
    val minSdk: Int,
    val notes: Localized,
    /** The standard APK. */
    val build: Build,
    /** Alternative APKs by variant id, e.g. "huawei". */
    val variants: Map<String, Build> = emptyMap(),
    /** GitHub Release tag that hosts this release's assets (e.g. "files-1.8.0"); null when hosted elsewhere. */
    val tag: String? = null,
)

data class HistoryEntry(val versionName: String, val createdAt: String, val notes: Localized)

data class HubApp(
    val id: String,
    val packageName: String,
    val order: Int,
    /** "core" (Services, Companion), "tools" (Manager, Files, Stream, APKOrbit), "hub". */
    val group: String,
    val required: Boolean,
    val name: Localized,
    val tagline: Localized,
    val description: Localized,
    val features: List<Feature>,
    val permissions: List<Permission>,
    /** Free-form spec rows shown in a table: label -> value, both localized. */
    val specs: List<Pair<Localized, Localized>>,
    /** Hex colour like "#5B5BFF" used for the app's accent. */
    val color: String,
    /** Key into Catalog.signers naming the certificate every build of this app must carry. */
    val signer: String,
    /** Ids of apps that should be installed before this one. */
    val installAfter: List<String>,
    val latest: Release,
    val history: List<HistoryEntry>,
    /** Repository or web page for the app, if any. */
    val website: String?,
)

data class Catalog(
    val schema: Int,
    val updatedAt: String,
    /** signer id -> SHA-256 certificate fingerprint, lowercase hex without colons. */
    val signers: Map<String, String>,
    val apps: List<HubApp>,
) {
    fun app(id: String): HubApp? = apps.firstOrNull { it.id == id }
}

data class InstalledInfo(val packageName: String, val versionCode: Long, val versionName: String, val signerSha256: String?)

sealed class TaskState {
    data class Downloading(val progress: Float, val bytes: Long, val total: Long) : TaskState()
    data object Verifying : TaskState()
    data object Installing : TaskState()
    data class Failed(val message: String) : TaskState()
    data object Done : TaskState()
}

enum class ThemeMode { SYSTEM, DARK, LIGHT }
enum class Palette { ORBIT, NEBULA, EMERALD, SUNSET, OCEAN, MONO }

data class HubPrefs(
    /** BCP-47 tag such as "ar" or "en"; null follows the system. */
    val language: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: Palette = Palette.ORBIT,
    val wifiOnly: Boolean = false,
    val autoCheck: Boolean = true,
    val notifyUpdates: Boolean = true,
    /** Prefer Huawei variants when a release offers them. Null = detect automatically. */
    val huaweiVariant: Boolean? = null,
    val introSeen: Boolean = false,
)

data class HubState(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val catalog: Catalog? = null,
    /** app id -> installed package info (absent when not installed). */
    val installed: Map<String, InstalledInfo> = emptyMap(),
    /** app id -> running install task. */
    val tasks: Map<String, TaskState> = emptyMap(),
    val prefs: HubPrefs = HubPrefs(),
    /** True when this device should get "huawei" variants (detected or chosen). */
    val useHuaweiVariant: Boolean = false,
    val lastChecked: Long = 0L,
    /** app id -> total downloads across all its GitHub Releases; absent while unknown. */
    val downloads: Map<String, Long> = emptyMap(),
) {
    fun status(app: HubApp): AppStatus {
        val inst = installed[app.id] ?: return AppStatus.NOT_INSTALLED
        return if (app.latest.versionCode > inst.versionCode) AppStatus.UPDATE else AppStatus.UP_TO_DATE
    }
}

enum class AppStatus { NOT_INSTALLED, UPDATE, UP_TO_DATE }
