package app.orbit.hub

/** Identity of the project: who makes it and where it lives. */
object Hub {
    /** The developer behind every Orbit app. */
    const val DEVELOPER = "TweaksDev22"
    const val REPO_URL = "https://github.com/TweaksDev22/Orbit-Hub"
    /** Base URL of the channel worker (no trailing slash). */
    val CHANNEL_URL: String get() = BuildConfig.CHANNEL_URL.trimEnd('/')
    /** Catalogue endpoint of the channel worker. */
    val CATALOG_URL: String get() = "$CHANNEL_URL/hub.json"
    /** Download-statistics endpoint of the channel worker. */
    val STATS_URL: String get() = "$CHANNEL_URL/stats"
    /** Download endpoint for one release asset; the worker answers with a short-lived redirect. */
    fun downloadUrl(tag: String, fileName: String): String =
        "$CHANNEL_URL/dl/${java.net.URLEncoder.encode(tag, "UTF-8")}/${java.net.URLEncoder.encode(fileName, "UTF-8")}"
    const val RELEASES_URL = "$REPO_URL/releases"
}
