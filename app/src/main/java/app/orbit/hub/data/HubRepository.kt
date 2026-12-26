package app.orbit.hub.data

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import app.orbit.hub.Hub
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import app.orbit.hub.BuildConfig
import app.orbit.hub.model.Catalog
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.InstalledInfo
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject

/** The server answered, but `hub.json` is not a usable catalog. */
class CatalogFormatException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Loads the catalog (`hub.json`) from GitHub with ETag caching and reads the install state of the
 * catalog's apps from [PackageManager]. One instance per process: see `HubApp.repository(context)`.
 */
class HubRepository(context: Context) {
    private val app = context.applicationContext
    val prefs = Prefs(app)

    /** Shared HTTP client (15 s timeouts, follows redirects, `OrbitHub/<version>` user agent). */
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor { chain -> chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build()) }
        .addNetworkInterceptor(ChannelAuth())
        .build()

    private val cacheFile = File(app.filesDir, "hub.json")
    private val etagFile = File(app.filesDir, "hub.etag")

    @Volatile private var memory: Catalog? = null

    /** Epoch millis of the cached catalog file, 0 when there is none. */
    val cacheTime: Long get() = if (cacheFile.isFile) cacheFile.lastModified() else 0L

    /**
     * Returns the catalog. Without [force], a cache younger than [FRESH_MS] is returned as is;
     * otherwise `hub.json` is requested with `If-None-Match` and a 304 keeps the cache.
     * Throws [IOException] when the network fails and the response cannot be served, or when the
     * server's JSON is invalid; callers fall back to [cachedCatalog].
     */
    @Throws(IOException::class)
    suspend fun fetchCatalog(force: Boolean): Catalog = withContext(Dispatchers.IO) {
        val cached = cachedCatalog()
        if (!force && cached != null && System.currentTimeMillis() - cacheTime < FRESH_MS) return@withContext cached

        val builder = Request.Builder().url(Hub.CATALOG_URL)
        val etag = etagFile.takeIf { it.isFile && cached != null }?.readText()?.trim().orEmpty()
        if (etag.isNotEmpty()) builder.header("If-None-Match", etag)
        client.newCall(builder.build()).execute().use { response ->
            if (response.code == 304 && cached != null) {
                cacheFile.setLastModified(System.currentTimeMillis())
                return@withContext cached
            }
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty response")
            val catalog = try {
                CatalogParser.parse(body)
            } catch (e: JSONException) {
                throw CatalogFormatException("Invalid catalog: ${e.message}", e)
            }
            if (catalog.apps.isEmpty()) throw CatalogFormatException("Invalid catalog: no apps")
            cacheFile.writeText(body)
            response.header("ETag")?.let { etagFile.writeText(it) } ?: etagFile.delete()
            memory = catalog
            catalog
        }
    }

    /** The last successfully downloaded catalog, or null when nothing was cached yet. */
    fun cachedCatalog(): Catalog? {
        memory?.let { return it }
        if (!cacheFile.isFile) return null
        return try {
            CatalogParser.parse(cacheFile.readText()).also { memory = it }
        } catch (e: JSONException) {
            cacheFile.delete(); etagFile.delete(); null
        } catch (e: IOException) {
            null
        }
    }

    /** Catalog app id -> installed package info, for the apps of [catalog] present on this device. */
    fun installedApps(catalog: Catalog): Map<String, InstalledInfo> {
        val pm = app.packageManager
        val out = LinkedHashMap<String, InstalledInfo>()
        for (a in catalog.apps) {
            val info = packageInfo(pm, a.packageName) ?: continue
            out[a.id] = InstalledInfo(
                packageName = a.packageName,
                versionCode = versionCodeOf(info),
                versionName = info.versionName ?: "",
                signerSha256 = signerOf(info),
            )
        }
        return out
    }

    private val downloadsFile = File(app.filesDir, "downloads.json")

    /**
     * Total GitHub Release downloads per app id (the part of `tag_name` before the version, as the worker
     * splits it, so "stream-tv-0.1.0" counts under "stream-tv"), summing
     * `download_count` of every `.apk` asset. Cached for one hour in `downloads.json`; on any failure the
     * cached map (or an empty one) is returned, never an exception.
     */
    suspend fun fetchDownloads(): Map<String, Long> = withContext(Dispatchers.IO) {
        val cached = readDownloadsCache()
        if (cached != null && System.currentTimeMillis() - downloadsFile.lastModified() < DOWNLOADS_FRESH_MS) return@withContext cached
        try {
            val request = Request.Builder().url(Hub.STATS_URL).header("Accept", "application/json").build()
            val json = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                JSONObject(response.body?.string() ?: throw IOException("Empty response"))
            }
            val totals = LinkedHashMap<String, Long>()
            json.keys().forEach { id -> totals[id] = json.optLong(id, 0L) }
            downloadsFile.writeText(json.toString())
            totals
        } catch (e: IOException) {
            cached ?: emptyMap()
        } catch (e: JSONException) {
            cached ?: emptyMap()
        }
    }

    private fun readDownloadsCache(): Map<String, Long>? {
        if (!downloadsFile.isFile) return null
        return try {
            val o = JSONObject(downloadsFile.readText())
            val map = LinkedHashMap<String, Long>()
            for (key in o.keys()) map[key] = o.optLong(key, 0L)
            map
        } catch (e: JSONException) {
            null
        } catch (e: IOException) {
            null
        }
    }

    /** Installed info for one package, or null when it is not installed. */
    fun installedInfo(packageName: String): InstalledInfo? {
        val info = packageInfo(app.packageManager, packageName) ?: return null
        return InstalledInfo(packageName, versionCodeOf(info), info.versionName ?: "", signerOf(info))
    }

    companion object {
        /** The worker reads the phone edition's version from it; the television edition names itself differently on purpose. */
        val USER_AGENT = (if (BuildConfig.TV) "OrbitHubTV/" else "OrbitHub/") + BuildConfig.VERSION_NAME
        private const val FRESH_MS = 15 * 60 * 1000L
        private const val DOWNLOADS_FRESH_MS = 60 * 60 * 1000L

        @Suppress("DEPRECATION")
        private fun packageInfo(pm: PackageManager, pkg: String): PackageInfo? = try {
            if (Build.VERSION.SDK_INT >= 33) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(signatureFlags().toLong()))
            } else {
                pm.getPackageInfo(pkg, signatureFlags())
            }
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }

        @Suppress("DEPRECATION")
        fun signatureFlags(): Int =
            if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

        @Suppress("DEPRECATION")
        fun versionCodeOf(info: PackageInfo): Long =
            if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

        /** SHA-256 of the (first) current signing certificate, lowercase hex, or null when unavailable. */
        @Suppress("DEPRECATION")
        fun signerOf(info: PackageInfo): String? {
            val sigs: Array<Signature>? = if (Build.VERSION.SDK_INT >= 28) {
                info.signingInfo?.let { si -> if (si.hasMultipleSigners()) si.apkContentsSigners else si.signingCertificateHistory }
            } else {
                info.signatures
            }
            val sig = sigs?.firstOrNull() ?: return null
            return sha256Hex(sig.toByteArray())
        }

        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        /**
         * The device type this Hub runs on, as the catalogue's `platforms` name them: television when
         * the UI mode is [Configuration.UI_MODE_TYPE_TELEVISION] (or the device declares Leanback, or this is Orbit Hub TV),
         * tablet from a smallest width of 600 dp, phone otherwise.
         */
        fun formFactor(context: Context): FormFactor {
            val uiMode = context.getSystemService(UiModeManager::class.java)?.currentModeType
            val tv = BuildConfig.TV || uiMode == Configuration.UI_MODE_TYPE_TELEVISION ||
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
            return when {
                tv -> FormFactor.TV
                context.resources.configuration.smallestScreenWidthDp >= 600 -> FormFactor.TABLET
                else -> FormFactor.PHONE
            }
        }

        /**
         * True on Huawei/Honor hardware or inside the DroiTong (卓易通) Android container, where the
         * "huawei" variant of a build should be preferred.
         */
        fun isHuaweiDevice(context: Context): Boolean {
            val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
            if (manufacturer == "huawei" || manufacturer == "honor") return true
            val markers = listOf("droitong", "zhuoyitong")
            val ids = listOf(Build.BRAND, Build.PRODUCT, Build.MODEL, Build.DEVICE).map { it.orEmpty().lowercase() }
            if (ids.any { id -> markers.any { id.contains(it) } }) return true
            val pm = context.packageManager
            return listOf("com.huawei.droitong", "com.droi.tong").any { pkg ->
                try {
                    @Suppress("DEPRECATION")
                    if (Build.VERSION.SDK_INT >= 33) pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)) else pm.getPackageInfo(pkg, 0)
                    true
                } catch (e: PackageManager.NameNotFoundException) {
                    false
                }
            }
        }
    }
}
