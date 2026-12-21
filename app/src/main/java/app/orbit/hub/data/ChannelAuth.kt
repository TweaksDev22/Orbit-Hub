package app.orbit.hub.data

import app.orbit.hub.BuildConfig
import app.orbit.hub.Hub
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Signs every request to the channel worker: `X-Orbit-Ts` (unix seconds) and
 * `X-Orbit-Sig` = hex(HMAC-SHA256(APP_KEY, "GET\n<path>\n<ts>")). Requests to any other host
 * (the pre-signed storage URLs the worker redirects to, GitHub, …) are left untouched, which is
 * why this is a network interceptor: it sees each hop of a redirect chain separately.
 */
class ChannelAuth : Interceptor {
    private val channelHost = Hub.CHANNEL_URL.toHttpUrlOrNull()?.host

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val key = BuildConfig.APP_KEY
        if (key.isEmpty() || channelHost == null || request.url.host != channelHost) return chain.proceed(request)
        val ts = (System.currentTimeMillis() / 1000).toString()
        val sig = hmacHex(key, "${request.method}\n${request.url.encodedPath}\n$ts")
        return chain.proceed(request.newBuilder().header("X-Orbit-Ts", ts).header("X-Orbit-Sig", sig).build())
    }

    private fun hmacHex(key: String, message: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        return mac.doFinal(message.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
}
