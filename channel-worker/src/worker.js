/**
 * Orbit channel worker.
 *
 * Routes (all GET):
 *   /hub.json            the catalogue, read from the private repository (cached 2 minutes); apps
 *                        flagged "pending" (no build yet) are dropped, and for Orbit Hub 1.0.0-1.0.2
 *                        (which cannot filter by "platforms") apps not made for phones are dropped too
 *   /dl/<tag>/<file>     302 to a short-lived GitHub download URL for that release asset
 *   /stats               { "<app id>": downloads } summed over every .apk asset (cached 10 minutes)
 *   /link                the sign-in page for televisions, from the private repository (cached 5 minutes)
 *   /health              "ok"
 *
 * Every route except /health and /link (opened in a browser) must be signed by Orbit Hub when APP_KEY is configured:
 *   X-Orbit-Ts:  unix seconds
 *   X-Orbit-Sig: hex(HMAC-SHA256(APP_KEY, "GET\n" + pathname + "\n" + ts))
 * The GitHub token never leaves this worker; clients only ever see pre-signed asset URLs that
 * expire within minutes.
 */

const API = "https://api.github.com";
const JSON_HEADERS = { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" };

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const path = url.pathname.replace(/\/+$/, "") || "/";
    if (request.method !== "GET" && request.method !== "HEAD") return text("method not allowed", 405);
    if (path === "/health") return text("ok");
    if (path === "/link") {
      try { return await linkPage(env, ctx); } catch (e) { return text("unavailable", 502); }
    }

    const auth = await verify(request, path, env);
    if (!auth.ok) return text(auth.reason, 401);

    try {
      if (path === "/hub.json") return await catalogue(request, env, ctx);
      if (path === "/stats") return await stats(env, ctx);
      const dl = path.match(/^\/dl\/([^/]+)\/([^/]+)$/);
      if (dl) return await download(decodeURIComponent(dl[1]), decodeURIComponent(dl[2]), env, ctx);
      return text("not found", 404);
    } catch (e) {
      return text(`upstream error: ${e.message}`, 502);
    }
  },
};

function text(body, status = 200) {
  return new Response(body, { status, headers: { "content-type": "text/plain; charset=utf-8", "cache-control": "no-store" } });
}

/** Signature check. Without APP_KEY the worker is open (useful before the secret is set). */
async function verify(request, path, env) {
  if (!env.APP_KEY) return { ok: true };
  const ts = request.headers.get("x-orbit-ts");
  const sig = request.headers.get("x-orbit-sig");
  if (!ts || !sig) return { ok: false, reason: "missing signature" };
  const now = Math.floor(Date.now() / 1000);
  const window = Number(env.SIGNATURE_WINDOW || "600");
  if (!/^\d+$/.test(ts) || Math.abs(now - Number(ts)) > window) return { ok: false, reason: "stale signature" };
  const expected = await hmacHex(env.APP_KEY, `GET\n${path}\n${ts}`);
  return timingSafeEqual(expected, sig.toLowerCase()) ? { ok: true } : { ok: false, reason: "bad signature" };
}

async function hmacHex(key, message) {
  const k = await crypto.subtle.importKey("raw", new TextEncoder().encode(key), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const mac = await crypto.subtle.sign("HMAC", k, new TextEncoder().encode(message));
  return [...new Uint8Array(mac)].map((b) => b.toString(16).padStart(2, "0")).join("");
}

function timingSafeEqual(a, b) {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

function gh(env, pathname, accept = "application/vnd.github+json") {
  return fetch(`${API}${pathname}`, {
    headers: {
      authorization: `Bearer ${env.GITHUB_TOKEN}`,
      accept,
      "user-agent": "orbit-channel-worker",
      "x-github-api-version": "2022-11-28",
    },
    redirect: "manual",
  });
}

/** Caches a GitHub API JSON response under a synthetic key for `seconds`. */
async function cachedJson(env, ctx, key, pathname, seconds, accept) {
  const cache = caches.default;
  const cacheKey = new Request(`https://orbit-channel.cache/${key}`);
  const hit = await cache.match(cacheKey);
  if (hit) return hit.json();
  const res = await gh(env, pathname, accept);
  if (!res.ok) throw new Error(`GitHub ${res.status} for ${pathname}`);
  const body = await res.text();
  ctx.waitUntil(cache.put(cacheKey, new Response(body, { headers: { "content-type": "application/json", "cache-control": `public, max-age=${seconds}` } })));
  return JSON.parse(body);
}

/** A page anybody may open; its text is cached so visitors never turn into GitHub calls. */
async function linkPage(env, ctx) {
  const page = await cachedJson(env, ctx, "link", `/repos/${env.CHANNEL_REPO}/contents/pages/link.html?ref=main`, 300);
  const html = new TextDecoder().decode(Uint8Array.from(atob(page.content.replace(/\s/g, "")), (c) => c.charCodeAt(0)));
  return new Response(html, {
    headers: {
      "content-type": "text/html; charset=utf-8",
      "cache-control": "public, max-age=300",
      "content-security-policy": "frame-ancestors 'none'",
      "referrer-policy": "no-referrer",
      "x-content-type-options": "nosniff",
    },
  });
}

/** The Hub version from its user agent ("OrbitHub/1.0.3"), as [major, minor, patch]; null for other clients. */
function hubVersion(request) {
  const m = /OrbitHub\/(\d+)\.(\d+)\.(\d+)/.exec(request.headers.get("user-agent") || "");
  return m ? [Number(m[1]), Number(m[2]), Number(m[3])] : null;
}

/** First Hub that reads "platforms" and "pending" itself; older ones get a pre-filtered catalogue. */
const PLATFORM_AWARE_HUB = [1, 0, 3];

function olderThan(version, than) {
  for (let i = 0; i < 3; i++) {
    if (version[i] !== than[i]) return version[i] < than[i];
  }
  return false;
}

/**
 * The catalogue as this client should see it. Entries flagged "pending" have no build and are
 * dropped for everyone. Hubs before 1.0.3 do not know "platforms" and run on phones and tablets
 * only, so apps not offered on phones (Orbit Stream TV) are dropped for them; 1.0.3+ filters by
 * its own form factor (and testers can switch the filter off), so it gets every entry.
 */
function catalogueFor(json, request) {
  const version = hubVersion(request);
  const legacy = version !== null && olderThan(version, PLATFORM_AWARE_HUB);
  const apps = (json.apps || []).filter((app) => {
    if (app.pending === true) return false;
    if (legacy && Array.isArray(app.platforms) && !app.platforms.includes("phone")) return false;
    return true;
  });
  return { ...json, apps };
}

async function catalogue(request, env, ctx) {
  const json = await cachedJson(env, ctx, "hub.json", `/repos/${env.CHANNEL_REPO}/contents/hub.json?ref=main`, 120, "application/vnd.github.raw+json");
  return new Response(JSON.stringify(catalogueFor(json, request)), { headers: JSON_HEADERS });
}

async function releaseByTag(env, ctx, tag) {
  return cachedJson(env, ctx, `release/${tag}`, `/repos/${env.CHANNEL_REPO}/releases/tags/${encodeURIComponent(tag)}`, 600);
}

async function download(tag, file, env, ctx) {
  const release = await releaseByTag(env, ctx, tag);
  const asset = (release.assets || []).find((a) => a.name === file);
  if (!asset) return text("asset not found", 404);
  // Asking for the binary with a manual redirect yields the pre-signed storage URL without
  // streaming the file through the worker.
  const res = await gh(env, `/repos/${env.CHANNEL_REPO}/releases/assets/${asset.id}`, "application/octet-stream");
  const location = res.headers.get("location");
  if (!location) throw new Error(`no redirect for asset ${asset.id} (status ${res.status})`);
  return new Response(null, {
    status: 302,
    headers: {
      location,
      "cache-control": "no-store",
      "x-orbit-size": String(asset.size),
      "x-orbit-downloads": String(asset.download_count),
    },
  });
}

async function stats(env, ctx) {
  const totals = {};
  for (let page = 1; page <= 5; page++) {
    const releases = await cachedJson(env, ctx, `releases/${page}`, `/repos/${env.CHANNEL_REPO}/releases?per_page=100&page=${page}`, 600);
    for (const r of releases) {
      // Tags are "<app id>-<versionName>"; ids may themselves carry a hyphen ("stream-tv-0.1.0"),
      // versions start with a digit ("services-0.3.18.252432-63").
      const id = (/^([a-z]+(?:-[a-z]+)*)-\d/.exec(String(r.tag_name || "")) || [])[1];
      if (!id) continue;
      for (const a of r.assets || []) {
        if (!/\.apk$/i.test(a.name)) continue;
        totals[id] = (totals[id] || 0) + (a.download_count || 0);
      }
    }
    if (releases.length < 100) break;
  }
  return new Response(JSON.stringify(totals), { headers: JSON_HEADERS });
}
