package app.orbit.hub.data

import app.orbit.hub.model.Build
import app.orbit.hub.model.Catalog
import app.orbit.hub.model.Feature
import app.orbit.hub.model.FormFactor
import app.orbit.hub.model.HistoryEntry
import app.orbit.hub.model.HubApp
import app.orbit.hub.model.Localized
import app.orbit.hub.model.Permission
import app.orbit.hub.model.Release
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Parses `hub.json` (schema 1) into a [Catalog] with `org.json`.
 *
 * Required: `apps[].id`, `package`, `latest.versionCode`, `latest.build.url` and `latest.build.sha256`;
 * a missing one throws [JSONException]. Everything else is optional and defaults to empty, and keys this
 * version does not know are ignored, so a newer catalogue never breaks an older Hub: `platforms` (device
 * types, default phone + tablet) and `pending` (no build yet, sha256 empty) were added for Hub 1.0.3 and
 * are skipped by 1.0.x, which only sees the placeholder `latest`.
 * A localized value may be an object such as `{"en": "...", "ar": "..."}` or a plain string (taken as English).
 */
object CatalogParser {

    @Throws(JSONException::class)
    fun parse(json: String): Catalog = parse(JSONObject(json))

    @Throws(JSONException::class)
    fun parse(root: JSONObject): Catalog {
        val signers = LinkedHashMap<String, String>()
        root.optJSONObject("signers")?.let { obj ->
            for (key in obj.keys()) signers[key] = normalizeFingerprint(obj.optString(key))
        }
        val apps = ArrayList<HubApp>()
        val arr = root.optJSONArray("apps") ?: JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            apps += parseApp(o)
        }
        return Catalog(
            schema = root.optInt("schema", 1),
            updatedAt = root.optString("updatedAt", ""),
            signers = signers,
            apps = apps.sortedBy { it.order },
        )
    }

    @Throws(JSONException::class)
    private fun parseApp(o: JSONObject): HubApp = HubApp(
        id = o.getString("id"),
        packageName = o.getString("package"),
        order = o.optInt("order", Int.MAX_VALUE),
        group = o.optString("group", "tools"),
        required = o.optBoolean("required", false),
        name = localized(o.opt("name")),
        tagline = localized(o.opt("tagline")),
        description = localized(o.opt("description")),
        features = objects(o.optJSONArray("features")).map { f ->
            Feature(icon = f.optString("icon", ""), title = localized(f.opt("title")), text = localized(f.opt("text")))
        },
        permissions = objects(o.optJSONArray("permissions")).map { p ->
            Permission(name = localized(p.opt("name")), why = localized(p.opt("why")))
        },
        specs = objects(o.optJSONArray("specs")).map { s -> localized(s.opt("label")) to localized(s.opt("value")) },
        color = o.optString("color", "#5B5BFF"),
        signer = o.optString("signer", ""),
        installAfter = strings(o.optJSONArray("installAfter")),
        platforms = o.optJSONArray("platforms")?.let { strings(it).map { p -> p.lowercase() }.toSet() }?.takeIf { it.isNotEmpty() }
            ?: FormFactor.DEFAULT_PLATFORMS,
        pending = o.optBoolean("pending", false),
        latest = parseRelease(o.getJSONObject("latest")),
        history = objects(o.optJSONArray("history")).map { h ->
            HistoryEntry(versionName = h.optString("versionName", ""), createdAt = h.optString("createdAt", ""), notes = localized(h.opt("notes")))
        },
        website = o.optString("website", "").takeIf { it.isNotBlank() },
    )

    @Throws(JSONException::class)
    private fun parseRelease(o: JSONObject): Release {
        val variants = LinkedHashMap<String, Build>()
        o.optJSONObject("variants")?.let { v ->
            for (key in v.keys()) v.optJSONObject(key)?.let { b -> variants[key] = parseBuild(b) }
        }
        return Release(
            versionCode = o.getLong("versionCode"),
            versionName = o.optString("versionName", ""),
            createdAt = o.optString("createdAt", ""),
            minSdk = o.optInt("minSdk", 1),
            notes = localized(o.opt("notes")),
            build = parseBuild(o.getJSONObject("build")),
            variants = variants,
            tag = o.optString("tag", "").takeIf { it.isNotBlank() },
        )
    }

    @Throws(JSONException::class)
    private fun parseBuild(o: JSONObject): Build {
        val url = o.getString("url")
        return Build(
            url = url,
            sha256 = normalizeFingerprint(o.getString("sha256")),
            size = o.optLong("size", 0L),
            fileName = o.optString("fileName", "").ifBlank { url.substringAfterLast('/').substringBefore('?') },
        )
    }

    /** Accepts `{"en": "...", "ar": "..."}`, a plain string (stored as "en") or null (empty). */
    fun localized(value: Any?): Localized = when (value) {
        null, JSONObject.NULL -> Localized.EMPTY
        is JSONObject -> {
            val map = LinkedHashMap<String, String>()
            for (key in value.keys()) {
                val s = value.opt(key)
                if (s != null && s != JSONObject.NULL) map[key] = s.toString()
            }
            Localized(map)
        }
        else -> Localized(mapOf("en" to value.toString()))
    }

    /** Lowercase hex without colons or spaces, as the app compares fingerprints and digests. */
    fun normalizeFingerprint(raw: String): String = raw.trim().lowercase().replace(":", "").replace(" ", "")

    private fun objects(arr: JSONArray?): List<JSONObject> {
        if (arr == null) return emptyList()
        val out = ArrayList<JSONObject>(arr.length())
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(out::add)
        return out
    }

    private fun strings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) arr.optString(i, "").takeIf { it.isNotBlank() }?.let(out::add)
        return out
    }
}
