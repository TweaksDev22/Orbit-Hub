package app.orbit.hub.install

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import app.orbit.hub.data.HubRepository
import app.orbit.hub.model.InstalledInfo
import java.io.File
import java.io.IOException

/** The downloaded APK is not signed with the certificate the catalog names for this app. */
class ApkSignerMismatchException(val expected: String, val actual: String?) : SecurityException("APK signer mismatch")

/**
 * The app already installed on the device is signed with a different key than the catalog's build, so
 * Android would refuse the update; the user must uninstall it first.
 */
class SignatureMismatchException(val expected: String, val installed: String?) : SecurityException("Installed app signed by a different key")

/** Reads and checks APK signing certificates (SHA-256, lowercase hex). */
object ApkVerifier {

    /** SHA-256 fingerprint of the APK file's signing certificate, or null when it cannot be read. */
    @Suppress("DEPRECATION")
    fun apkSigner(context: Context, apk: File): String? {
        val pm = context.packageManager
        val flags = HubRepository.signatureFlags()
        val info: PackageInfo = (
            if (Build.VERSION.SDK_INT >= 33) pm.getPackageArchiveInfo(apk.path, PackageManager.PackageInfoFlags.of(flags.toLong()))
            else pm.getPackageArchiveInfo(apk.path, flags)
            ) ?: return null
        info.applicationInfo?.let { ai ->
            ai.sourceDir = apk.path
            ai.publicSourceDir = apk.path
        }
        return HubRepository.signerOf(info)
    }

    /** Package name declared by the APK, or null when it cannot be parsed. */
    @Suppress("DEPRECATION")
    fun apkPackage(context: Context, apk: File): String? {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= 33) pm.getPackageArchiveInfo(apk.path, PackageManager.PackageInfoFlags.of(0L)) else pm.getPackageArchiveInfo(apk.path, 0)
        return info?.packageName
    }

    /**
     * Throws [ApkSignerMismatchException] unless [apk] is signed with [expectedSha256]; [IOException] when the
     * file is not a readable APK.
     */
    @Throws(ApkSignerMismatchException::class, IOException::class)
    fun verifyApk(context: Context, apk: File, expectedSha256: String) {
        if (!apk.isFile) throw IOException("APK missing")
        val actual = apkSigner(context, apk) ?: throw IOException("Unreadable APK")
        if (!actual.equals(expectedSha256, ignoreCase = true)) throw ApkSignerMismatchException(expectedSha256, actual)
    }

    /** Throws [SignatureMismatchException] when [installed] exists and carries a different signer than [expectedSha256]. */
    @Throws(SignatureMismatchException::class)
    fun verifyInstalled(installed: InstalledInfo?, expectedSha256: String) {
        val current = installed?.signerSha256 ?: return
        if (!current.equals(expectedSha256, ignoreCase = true)) throw SignatureMismatchException(expectedSha256, current)
    }
}
