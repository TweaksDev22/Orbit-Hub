package app.orbit.hub.install

import android.content.Context
import android.net.ConnectivityManager
import app.orbit.hub.data.Prefs
import app.orbit.hub.model.Build
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.coroutineContext

/** Thrown when "Download over Wi-Fi only" is on and the active network is metered. */
class WifiRequiredException : IOException("Wi-Fi required")

/** Thrown when the downloaded file's SHA-256 differs from the catalog's; the file was deleted. */
class ChecksumMismatchException(val expected: String, val actual: String) : IOException("SHA-256 mismatch")

/**
 * Downloads catalog [Build]s into `cacheDir/downloads/<fileName>` (the FileProvider path).
 *
 * Partial downloads are kept as `<fileName>.part` and resumed with a `Range` header; a complete file
 * whose SHA-256 already matches is reused. Cancel by cancelling the calling coroutine. The digest is
 * computed while streaming, so a mismatch is detected without re-reading the file.
 */
class Downloader(context: Context, private val client: OkHttpClient, private val prefs: Prefs) {
    private val app = context.applicationContext
    private val dir = File(app.cacheDir, "downloads")

    /**
     * Returns the verified APK file for [build]. [onProgress] receives (bytesSoFar, totalBytes); the total
     * is [Build.size] when the server does not say. Throws [WifiRequiredException], [ChecksumMismatchException]
     * or [IOException].
     */
    suspend fun download(build: Build, onProgress: (bytes: Long, total: Long) -> Unit): File = withContext(Dispatchers.IO) {
        dir.mkdirs()
        val target = File(dir, safeName(build.fileName))
        val part = File(dir, target.name + ".part")

        if (target.isFile) {
            onProgress(target.length(), build.size.takeIf { it > 0 } ?: target.length())
            if (sha256Of(target) == build.sha256) return@withContext target
            target.delete()
        }
        if (prefs.current().wifiOnly && isMetered()) throw WifiRequiredException()

        val digest = MessageDigest.getInstance("SHA-256")
        var offset = 0L
        if (part.isFile) {
            if (build.size > 0 && part.length() >= build.size) part.delete() else offset = hashExisting(part, digest)
        }

        val request = Request.Builder().url(build.url).apply { if (offset > 0) header("Range", "bytes=$offset-") }.build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body ?: throw IOException("Empty response")
            val resumed = response.code == 206 && offset > 0
            if (!resumed) {
                // Server ignored the range (or we started fresh): hash from scratch.
                digest.reset()
                offset = 0L
                part.delete()
            }
            val total = when {
                resumed -> offset + body.contentLength().coerceAtLeast(0L)
                body.contentLength() > 0 -> body.contentLength()
                else -> build.size
            }.let { if (it <= 0) build.size else it }

            RandomAccessFile(part, "rw").use { raf ->
                raf.setLength(offset)
                raf.seek(offset)
                var written = offset
                var lastReport = 0L
                val buf = ByteArray(256 * 1024)
                body.byteStream().use { input ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        raf.write(buf, 0, n)
                        digest.update(buf, 0, n)
                        written += n
                        val now = System.currentTimeMillis()
                        if (now - lastReport >= 120 || written >= total) {
                            lastReport = now
                            onProgress(written, total)
                        }
                    }
                }
                onProgress(written, total)
            }
        }

        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (actual != build.sha256) {
            part.delete()
            throw ChecksumMismatchException(build.sha256, actual)
        }
        if (!part.renameTo(target)) {
            part.copyTo(target, overwrite = true)
            part.delete()
        }
        target
    }

    /** Removes the finished and partial files of [build]. */
    fun delete(build: Build) {
        File(dir, safeName(build.fileName)).delete()
        File(dir, safeName(build.fileName) + ".part").delete()
    }

    private fun isMetered(): Boolean {
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        return cm.isActiveNetworkMetered
    }

    private suspend fun hashExisting(file: File, digest: MessageDigest): Long {
        var count = 0L
        FileInputStream(file).use { input ->
            val buf = ByteArray(256 * 1024)
            while (true) {
                coroutineContext.ensureActive()
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
                count += n
            }
        }
        return count
    }

    private suspend fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        hashExisting(file, digest)
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun safeName(name: String): String = name.substringAfterLast('/').substringAfterLast('\\').ifBlank { "download.apk" }
}
