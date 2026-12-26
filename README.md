<div align="center">

# 🪐 Orbit Hub

**by [TweaksDev22](https://github.com/TweaksDev22)**

### Every Orbit app. One place.

**Orbit Hub is the single public home of the Orbit family.** Download, install and update **Orbit Services**, **Orbit Companion**, **Orbit Manager**, **Orbit Files**, **Orbit Stream**, **Orbit Stream TV** and **APKOrbit** from one app, with signature‑verified downloads, on phones, tablets and **Android TV**. The apps are available **only through Orbit Hub**; the Hub itself is the one public download.

[**🇸🇦 العربية — اقرأ هذا الدليل بالعربية**](README.ar.md)

[![Build Orbit Hub](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml/badge.svg)](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml)
![Hub version](https://img.shields.io/badge/Hub-1.0.4-5B5BFF)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Android TV](https://img.shields.io/badge/Android%20TV-Leanback-3DDC84?logo=androidtv&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![Languages](https://img.shields.io/badge/languages-EN%20%2F%20AR-F97316)
![License](https://img.shields.io/badge/license-Apache%202.0-10B981)

[![Latest release](https://img.shields.io/github/v/release/TweaksDev22/Orbit-Hub?label=latest)](https://github.com/TweaksDev22/Orbit-Hub/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/total?label=downloads&color=5B5BFF)](https://github.com/TweaksDev22/Orbit-Hub/releases)
[![Orbit Hub downloads](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/hub-1.0.4/total?label=Orbit%20Hub%20downloads)](https://github.com/TweaksDev22/Orbit-Hub/releases/latest)
![Visitors](https://komarev.com/ghpvc/?username=TweaksDev22-Orbit-Hub&label=visitors&color=22D3EE&style=flat)

[![Download Orbit Hub](https://img.shields.io/badge/Download-Orbit_Hub_1.0.4-5B5BFF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/TweaksDev22/Orbit-Hub/releases/latest)

Orbit Services, Orbit Companion, Orbit Manager, Orbit Files, Orbit Stream, Orbit Stream TV and APKOrbit are installed **from inside Orbit Hub** — read their specifications below, then let the Hub download, verify and install them.

[The apps](#-the-apps) · [Orbit Services](#-orbit-services) · [Orbit Companion](#-orbit-companion) · [Orbit Manager](#-orbit-manager) · [Orbit Files](#-orbit-files) · [Orbit Stream](#-orbit-stream) · [Orbit Stream TV](#-orbit-stream-tv) · [APKOrbit](#-apkorbit) · [Orbit Hub](#-orbit-hub-the-app) · [Install](#-install-guide) · [Android TV](#-on-android-tv) · [Verify](#-verify-your-download) · [Report](#-report-a-problem) · [Developers](#-for-developers) · [Privacy](#-privacy) · [FAQ](#-faq)

</div>

---

## 🌌 What is Orbit?

Orbit gives patched apps the Google services they need — Google sign‑in, push notifications, location and maps — the way ReVanced and Vanced apps do. It needs **no root**, no signature spoofing and no custom ROM, and it **installs next to Google Play services** without conflict. Orbit Services is built on the open‑source [microG](https://github.com/microg/GmsCore) project. Around it grew a family of tools, and **Orbit Hub** is where all of them live: one catalogue, one installer, one place to check for updates. The source repositories of the apps are private; this repository is their public face, and Orbit Hub is the only way to get them.

---

## 📦 The apps

| App | Package | Latest | Size | Min Android | Devices | Get it from | What it does |
|---|---|---|---|---|---|---|---|
| **Orbit Services** | `app.orbit.android.gms` | 0.3.18.252432‑63 (build 252432100) | ≈ 68 MB | 10 (API 29) | 📱 📟 📺 | Orbit Hub | The core services: account, notifications, location and maps |
| **Orbit Companion** | `app.orbit.android.vending` | 0.3.18.40226‑63 (build 84022637) | ≈ 4 MB | 4.4 (API 19) | 📱 📟 📺 | Orbit Hub | Licences and in‑app purchases for patched apps |
| **Orbit Manager** | `app.orbit.manager` | 2.7.3 | ≈ 65 MB | 8.0 (API 26) | 📱 📟 | Orbit Hub | Patches your apps so they work with Orbit |
| **Orbit Files** | `app.orbit.files` | 1.8.1 | ≈ 13 MB | 8.0 (API 26) | 📱 📟 | Orbit Hub | A 3D, feature‑complete file manager |
| **Orbit Stream** | `app.orbit.stream` | 0.6.1 | ≈ 83 MB | 7.0 (API 24), arm64 only | 📱 📟 | Orbit Hub | Media hub for the open addon protocol, with a libVLC player (experimental) |
| **Orbit Stream TV** | `app.orbit.stream.tv` | first build pending | — | 7.0 (API 24), arm64 only | 📺 | Orbit Hub (on Android TV) | Orbit Stream for Android TV / Google TV, built for the remote |
| **APKOrbit** | `com.apkorbit.store` | 0.22.1 | ≈ 6 MB | 8.0 (API 26) | 📱 📟 | Orbit Hub | A glassy store for Google Play apps, signed in through Orbit Services |
| **Orbit Hub** | `app.orbit.hub` | 1.0.4 | see [latest release](https://github.com/TweaksDev22/Orbit-Hub/releases/latest) | 7.0 (API 24) | 📱 📟 | [GitHub Releases](https://github.com/TweaksDev22/Orbit-Hub/releases/latest) | Downloads, verifies, installs and updates all of the above |
| **Orbit Hub TV** | `app.orbit.hub.tv` | 1.0.0 | see [its release](https://github.com/TweaksDev22/Orbit-Hub/releases/tag/hub-tv-1.0.0) | 7.0 (API 24) | 📺 | [GitHub Releases](https://github.com/TweaksDev22/Orbit-Hub/releases/tag/hub-tv-1.0.0) | The same for televisions, made for the remote |

**Devices:** 📱 phones · 📟 tablets · 📺 Android TV / Google TV. Every app is offered **only on the devices it is made for**: the television apps are in **Orbit Hub TV**, everything for phones and tablets is in **Orbit Hub** (see [On Android TV](#-on-android-tv)).

Services and Companion also ship a **Huawei build** for Huawei / Honor phones and the HarmonyOS 卓易通 Android container. The Hub picks it for you automatically. The Hub download counter comes from GitHub Releases; the owner also sees full traffic analytics in the repository's **Insights → Traffic**.

---

## 🛰️ Orbit Services

The heart of Orbit: a private, independent build of microG GmsCore with its own package name, so it can live beside Google Play services on any phone. Only **apps patched for Orbit** use it; your other apps keep using Google's own services.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.android.gms` |
| **Latest** | 0.3.18.252432‑63 · build 252432100 |
| **Android** | 10 (API 29) and newer |
| **Download** | Orbit Hub only · ≈ 68 MB (Huawei build ≈ 68 MB) |
| **Based on** | [microG GmsCore](https://github.com/microg/GmsCore) (Apache 2.0) |
| **Signer** | Orbit key (see [Verify](#-verify-your-download)) |

| Feature | What it does |
|---|---|
| 🩺 **Orbit health** | Checks your account, notifications, battery and permissions, and fixes problems with one tap. |
| 🔔 **Reliable notifications** | Stays connected in sleep mode and reconnects as soon as the network changes. A **Notifications** screen lists every app registered for push, each with a *keep awake* switch, plus **Test & diagnose** for the whole push pipe. |
| 👤 **Apps and accounts** | Choose which account each app uses, and switch with one tap. |
| 🛡️ **Privacy dashboard** | See which app used your account or location, and when. The log stays on your device. |
| 💾 **Backup** | Save your settings to a file and restore them at any time. |
| 📋 **Export logs** | A report ready to share when something goes wrong, with your private data hidden. |
| ⬆️ **Automatic updates** | Tells you about a new version and installs it after checking its signature. |
| 🧹 **Clean up removed apps** | Apps still registered for push but no longer installed are marked and removed in one tap; their tokens are revoked at the server. |
| ✨ **New look** | A redesigned space + glass interface and a luminous new Orbit icon. |

> **Huawei build.** The same version is also packaged for Huawei / Honor phones and the HarmonyOS 卓易通 container; the Hub offers that build automatically on those devices. One build or the other is installed, never both.

---

## 🧩 Orbit Companion

The companion to Orbit Services: it answers the **licence checks and in‑app purchase** calls that patched apps make to the Play Store, so they keep working. Install it right after Orbit Services.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.android.vending` |
| **Latest** | 0.3.18.40226‑63 · build 84022637 |
| **Android** | 4.4 (API 19) and newer |
| **Download** | Orbit Hub only · ≈ 4 MB (Huawei build ≈ 4 MB) |
| **Install after** | Orbit Services |
| **Signer** | Orbit key |

Orbit Services shows its status under **Companion** — the last licence and purchase checks and their results.

---

## 🛠️ Orbit Manager

Orbit Manager patches apps such as YouTube and TikTok so they run on Orbit.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.manager` |
| **Latest** | 2.7.3 (versionCode 200700399) |
| **Android** | 8.0 (API 26) and newer |
| **Download** | Orbit Hub only · ≈ 65 MB |
| **Install after** | Orbit Services, Orbit Companion |
| **Based on** | ReVanced Manager (GPLv3) with the Morphe patcher (GPLv3) |
| **Signer** | Orbit key |

- 🔗 **Linked to Orbit only.** Every patched app uses Orbit; links to any other MicroG are removed for you.
- 🧩 **Patches from many developers.** Add any GitHub repository (`developer/repository`) or a direct link to a patch file.
- ⚙️ **Three patch engines.** Orbit (ReVanced), Morphe and Reseam (`.reseam` sources); the right engine is picked for each source.
- 🗂️ **Repository icons.** In the Apps tab, tap a developer's icon to see the apps their patches support.
- 📱 **My apps.** Find your patched apps and get an alert when a new version is ready.
- 👤 **Quick account switching.** A card lists the Google accounts shared by your patched apps and opens Orbit to add or switch them.
- 📦 **APK, APKM and XAPK files.**
- 🪐 **Orbit status.** Check Orbit and update it from inside the manager.
- 📲 **Huawei / Honor:** install a patched app under another package name.

**Release notes**

| Version | Highlights |
|---|---|
| **2.7.3** | The GmsCore "Action needed" dialog no longer appears in patched apps (it is disabled while patching) — removes a false alarm on HarmonyOS and Huawei / Honor phones · importing a patches bundle from storage shows every file type |
| **2.7.2** | Quick account switching card · refreshed Orbit screen with a status header and smooth list animations · fixes a crash when scrolling the Orbit screen |
| **2.7.1** | Fixes scrolling that froze or slowed on the Orbit screen, especially in Arabic · apps and privacy lists no longer re‑scan every installed app on each visit |
| **2.7.0** | Reseam engine support · install under another package name for Huawei and Honor · in‑app updater and Orbit‑only changelog · known‑app names in the apps list · a broken source no longer takes down the others |
| **2.6.1** | First Orbit Manager release · Orbit, Morphe and Reseam engines · every patched app linked to Orbit |

---

## 📁 Orbit Files

A 3D, feature‑complete file manager for Android — explorer, code editor, PDF toolbox, archives, media tools, root, network and cloud, backup and security — in **14 languages**. Everything runs on the device.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.files` |
| **Latest** | 1.8.1 (versionCode 12) |
| **Android** | 8.0 Oreo (API 26) and newer · targets Android 16 (API 36) |
| **Download** | Orbit Hub only · ≈ 13 MB (universal, R8 shrunk) |
| **Architecture** | 100 % Kotlin 2.3 · Jetpack Compose · Material 3 · single‑activity |
| **Languages** | English, Arabic, Spanish, French, German, Turkish, Russian, Chinese (Simplified), Hindi, Urdu, Indonesian, Portuguese (Brazil), Persian, Japanese — full RTL |
| **Root** | Optional (libsu); never required |
| **Signer** | Separate key today; moving to the Orbit key (see [Verify](#-verify-your-download)) |

- 📁 **Classic explorer** with folder tabs, a tappable path bar and a **dual‑pane** mode with drag‑and‑drop between panes.
- 🔎 **Search** by name (wildcard / regex), type, size and date, plus **full‑text search inside documents and code**.
- 🔐 **Every folder reachable:** direct access → root → shell → Storage Access Framework → per‑app grants, so `Android/data`, `Android/obb` and the system root show their contents.
- 🗜️ **Archives:** create ZIP, 7z, TAR (GZ / XZ / BZ2) with AES passwords and split volumes; browse ZIP, 7z, TAR, RAR, CBZ / CBR and more without extracting.
- 📲 **App installer** for APK, XAPK, APKS and APKM, with a **security scanner** that warns before a suspicious install, and an **apps manager** with APK extraction, permissions and signing‑certificate SHA‑256.
- ✏️ **Code editor:** 40+ languages, regex find & replace, encodings and LF / CRLF, draft recovery, Markdown preview, hardware keyboard shortcuts.
- 📄 **PDF toolbox:** merge, split, reorder, images ↔ PDF, watermark, page numbers, **finger‑drawn signature**, password protect / unlock, compress.
- 🖼️ **Media tools:** image editor and JPEG / PNG / WEBP converter, shrink photos before sharing, compress video to 1080p / 720p / 480p.
- 📑 **Office documents** (Word, Excel, PowerPoint, OpenDocument, RTF) open in‑app; images, video and audio play with resume positions.
- 🧹 **Cleaner, duplicate finder, analyzer, recycle bin** and a history with one‑tap undo.
- 🛡️ **Security:** encrypted vault, app lock, per‑file AES‑256‑GCM encryption, offline security scan.
- 🌐 **Network and cloud:** FTP, FTPS, SFTP, SMB, WebDAV, Google Drive and OneDrive; stream media without downloading; wireless transfer with QR connect; folder sync.
- 💾 **Full phone backup** — contacts, call log, SMS, calendar, apps, settings and files — into one optionally encrypted ZIP, local or cloud, with scheduled backups.
- 🎨 **Design:** starfield that leans with your phone, six palettes (Orbit, Nebula, Emerald, Sunset, Ocean, Mono), dark / light / system, full RTL.

---

## 🎬 Orbit Stream

A phone‑first media hub that speaks the **open addon protocol**: add the addons you choose, browse their catalogues, search, keep a library and continue watching. Arabic‑first interface and metadata, Liquid Glass design, and a player built on libVLC. **Experimental**, arm64 devices only.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.stream` |
| **Latest** | 0.6.1 (versionCode 10) |
| **Android** | 7.0 (API 24) and newer · targets Android 16 (API 36) · **arm64‑v8a only** |
| **Download** | Orbit Hub only · ≈ 83 MB (libVLC and the torrent engine account for most of it) |
| **Architecture** | Kotlin 2.3 · Jetpack Compose · libVLC 3.6 (LGPL 2.1, dynamically linked) |
| **Languages** | Arabic, English — full RTL |
| **Signer** | Orbit key |

- 🧩 **Addons, your way:** any addon that speaks the open protocol, added from its manifest URL; catalogues, search, metadata and streams come from your addons only.
- 🎬 **A player for every format:** hardware or software decoding, speed 0.25–4×, zoom and aspect ratio, chapters, A‑B repeat, sleep timer, equalizer, audio delay and night mode.
- 💬 **Subtitles done right:** embedded, addon or device subtitles; live style, timing and sync to a line; Arabic listed first; **on‑device translation to Arabic** with Google ML Kit (a language pack of about 30 MB, downloaded once).
- 🔀 **Quality and audio sheets:** switch between sources of the same title by resolution, codec, size and seeders, with a speed test; audio tracks show language, codec and channels.
- 📺 **Chromecast and DLNA**, picture‑in‑picture, background audio, D‑pad support.
- ⚡ **Sources:** addon streams, direct links, a torrent transport that streams while you watch (no background downloading), and optional bring‑your‑own‑account Debrid (off by default; you pay the provider directly).
- 🆓 **Free, no ads, no accounts, no payments.** Orbit Stream ships **no content and no addons**: you add your own.

---

## 📺 Orbit Stream TV

Orbit Stream for **Android TV and Google TV** boxes and televisions: the same open addon protocol, library and libVLC player in a 10‑foot interface built for the **D‑pad first** — large focusable cards, row‑based browsing and a player whose quality, audio and subtitle sheets are reachable from the remote. Built from the `:tv` module of the Orbit Stream repository. **Offered only on televisions:** Orbit Hub lists it on Android TV and hides it on phones and tablets, where Orbit Stream is the app to install. First build pending; the catalogue entry is ready and fills itself in the moment the Orbit Stream CI publishes it.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.stream.tv` |
| **Latest** | first build pending (appears in the Hub on Android TV when published) |
| **Android** | 7.0 (API 24) and newer · **arm64‑v8a only** · Android TV / Google TV |
| **Download** | Orbit Hub on Android TV only |
| **Architecture** | Kotlin 2.3 · Jetpack Compose · libVLC 3.6 (LGPL 2.1, dynamically linked) |
| **Languages** | Arabic, English — full RTL |
| **Signer** | Orbit key |

- 📺 **Made for the remote:** every screen is navigable with the D‑pad, with focus highlights and row‑based browsing.
- 🧩 **The same addons:** any addon that speaks the open protocol, added from its manifest URL.
- 🎬 **libVLC on the big screen:** hardware decoding, every format, quality and audio‑track sheets, chapters, speed and aspect ratio.
- 💬 **Subtitles and on‑device translation to Arabic** (Google ML Kit, one‑time language pack of about 30 MB).
- ⚡ **Sources:** addon streams, direct links, a torrent transport that streams while you watch, optional bring‑your‑own‑account Debrid (off by default).
- 🔤 **Arabic first, light glass:** Liquid Glass without heavy blur, so it stays smooth on TV boxes. Free, no ads, no accounts, no content and no addons shipped.

---

## 🛒 APKOrbit

A glassy, independent Android store for **Google Play apps**: browse, install, update and manage them without the official Play Store. The Google account comes from **Orbit Services** (microG); in‑app purchases go through **Orbit Companion** with Google's own payment sheet. Built first for EasyAbroad (卓易通) on HarmonyOS.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `com.apkorbit.store` |
| **Latest** | 0.22.1 (versionCode 46) |
| **Android** | 8.0 (API 26) and newer |
| **Download** | Orbit Hub · ≈ 6 MB |
| **Install after** | Orbit Services, Orbit Companion |
| **Languages** | Arabic, English, French, Turkish, Spanish — full RTL |
| **License** | GPLv3 |
| **Signer** | APKOrbit key (the developer's own key, see [Verify](#-verify-your-download)) |

- 👤 **Sign‑in through Orbit only:** pick a Google account that lives in Orbit Services, approve APKOrbit once; it never sees a password. Several accounts, switch and sign out.
- 🧭 **Discover:** home and charts, "Because you installed…", New this week, follow developers, search with suggestions and voice, full app pages with screenshots, reviews, Data safety and betas; wishlist and shareable collections.
- ⬇️ **Downloads that survive:** a queue with pause, resume and reorder, parallel segmented downloads, delta updates, and downloads that wait through lost connections and restarts.
- 🛡️ **Checks before every update:** SHA‑256 integrity, same‑signature rule, a pause for new sensitive permissions, an optional tracker check and one‑tap rollback.
- 📦 **Install and manage:** split APKs, XAPK / APKS / APKM from the device, backup and sharing, uninstall several apps at once, "My apps" with your Play library.
- 🔄 **Background auto‑updates**, Wi‑Fi‑only mode, update count on the icon, a home‑screen widget and a Quick Settings tile.
- 🎨 **Frosted glass, six themes, five languages**, layouts for tablets and foldables. APKOrbit is free and open source and charges nothing.

---

## 🪐 Orbit Hub (the app)

The app this repository builds. It fetches the Orbit catalogue from the private Orbit channel, compares it with what is installed on your device and does the rest — on phones, tablets and Android TV.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.hub` |
| **Latest** | 1.0.4 |
| **Download** | [GitHub Releases](https://github.com/TweaksDev22/Orbit-Hub/releases/latest) — the only public download of the family |
| **Android** | 7.0 (API 24) and newer · targets Android 16 (API 36) · phones and tablets (televisions: Orbit Hub TV, `app.orbit.hub.tv`) |
| **Architecture** | Kotlin 2.3 · Jetpack Compose · Material 3 |
| **Languages** | English, Arabic — full RTL, switchable in Settings |
| **Permissions** | Internet, network state, install packages, notifications |
| **Signer** | Separate key today; moving to the Orbit key |

- 🗂️ **Catalogue of every Orbit app** in three groups — Core (Services, Companion), Tools (Manager, Files, Stream, Stream TV, APKOrbit) and the Hub itself — with description, features, permissions and specifications for each.
- 📺 **The right apps for the device:** each catalogue entry names the devices it is for. Orbit Hub lists the phone and tablet apps, Orbit Hub TV the television apps.
- 🎮 **Orbit Hub TV:** a separate app for Android TV / Google TV with its own interface for the remote: the app under the remote described large, solid white focus, *Update all*, and no blur or background animation so it stays quick on slow boxes.
- 🔍 **Detects installed versions** and shows *Not installed*, *Update available* or *Up to date* per app.
- ⬇️ **Downloads with progress and resume**, with Cancel and Retry.
- 🔏 **SHA‑256 and signing‑certificate verification** of every APK before it is installed; if an installed app was signed by a different key, the Hub tells you to uninstall it first.
- 🧭 **Guided install order:** an *Install everything* banner installs Services → Companion → Manager one after another.
- 📲 **Huawei variants auto‑selected** on Huawei / Honor phones and inside the 卓易通 container (can be forced on or off in Settings).
- 🔔 **Update notifications:** a background check every 12 hours, one notification per app with a newer version.
- 🌍 **English and Arabic**, applied immediately.
- 🎨 **Six colour palettes** (Orbit, Nebula, Emerald, Sunset, Ocean, Mono), dark / light / system.
- 📴 **Offline cache:** the last catalogue is shown when you are offline.
- 📶 **Download over Wi‑Fi only** option, a Setup guide screen, and *Share link* / *Copy SHA‑256* for every app.

---

## 📲 Install guide

### With Orbit Hub

1. Download Orbit Hub from the [latest release](https://github.com/TweaksDev22/Orbit-Hub/releases/latest), open the APK and allow *Install unknown apps* if asked.
2. Open the Hub, choose your language, then tap **Install everything** — it installs **Orbit Services → Orbit Companion → Orbit Manager** in order; confirm each system dialog.
3. Open Orbit Services → **Orbit health** and tap any item that isn't green to fix it. Add your Google account from **Accounts**.
4. Open Orbit Manager, pick an app and patch it.
5. **Orbit Files** and **Orbit Stream** are independent — install them whenever you like from the Tools section. **APKOrbit** needs Orbit Services and Orbit Companion, so install it after them.

### Updates

The order is always **Orbit Services → Orbit Companion → Orbit Manager**; Orbit Files, Orbit Stream and Orbit Hub do not depend on anything; APKOrbit depends on Services and Companion. New versions appear in the Hub as *Update available* (and as a notification if you keep automatic checks on); tap **Update** and the new version is installed over the old one without uninstalling.

### 📺 On Android TV

1. Sideload `Orbit-Hub-TV-<version>.apk` from [its release](https://github.com/TweaksDev22/Orbit-Hub/releases/tag/hub-tv-1.0.0) onto the TV or box (a USB stick and a file manager, `adb install`, or any "send files to TV" app) and open **Orbit Hub TV**. If the older Orbit Hub is already on the television, it offers Orbit Hub TV itself; it can be uninstalled afterwards.
2. Allow **Install unknown apps** for Orbit Hub TV when the TV asks (Settings → Apps → Security & restrictions → Unknown sources on most Android TV builds). The install continues by itself when you come back.
3. It lists only the apps made for televisions, plus Orbit Services and Orbit Companion if you want Google sign‑in for patched apps on the TV.
4. Move with the D‑pad and press the centre button to open an app's page, then **Install**. The confirmation is the system dialog, as on a phone.
5. Orbit Hub TV looks for updates whenever it opens; **Update all** installs them one after another.

### Huawei / HarmonyOS

- On **HarmonyOS NEXT**, Android apps run inside the 卓易通 (DroiTong) container. Install Orbit Hub inside that container; it detects the container and selects the Huawei builds of Services and Companion.
- Orbit Manager can install patched apps **under another package name** on Huawei and Honor phones.

### Keep notifications working

- Let Orbit ignore **battery optimization** (the persistent notification asks you to).
- **Huawei / HarmonyOS:** Settings → Apps → Orbit (or 卓易通) → **App launch**. Turn off automatic management, then turn on auto‑launch, secondary launch and run in background.
- **Xiaomi:** turn on **Autostart** and set battery saver to **No restrictions**.
- **Samsung:** add Orbit to **Never sleeping apps**.
- Lock Orbit in the recent apps screen (pull the card down 🔒).

---

## 🔐 Verify your download

The Hub verifies every download before it installs anything. Here is what it checks, and how you can check it yourself.

**1. Signing certificate.** Orbit Services, Orbit Companion and Orbit Manager are signed with the Orbit certificate. Its SHA‑256 fingerprint:

```
85:12:99:D3:34:07:23:3D:50:21:44:C4:9E:BF:97:61:14:B8:1B:B6:03:FA:2B:E7:0A:4A:EF:45:0B:E5:D3:77
```

If the fingerprint is different, the app is **not** from Orbit. Don't install it. You can read an installed app's certificate in Orbit Files → Apps, or in the Hub's Specifications for that app.

> **APKOrbit** is signed with its developer's own key, whose fingerprint the Hub carries in its catalogue (`B9:70:EE:08:EF:2D:84:B3:91:55:DB:83:50:3A:D2:46:6A:C8:51:1D:F0:0A:B6:F7:43:32:49:F1:B2:F4:D7:F5`); the Hub verifies it the same way.
>
> **Orbit Files and Orbit Hub 1.x** are currently signed with a separate key and will move to the Orbit key. Android does not update an app across keys, so when that happens the Hub will ask you to uninstall and reinstall once.

**2. File hash and signer, in the Hub.** Every app's **Specifications** screen in Orbit Hub lists the SHA‑256 of its build and the fingerprint of its signer; once an app is installed and its signer matches, the Hub marks it **Verified ✓**. The Hub refuses to install a download whose hash or certificate does not match the catalogue.

**3. The Hub itself.** The SHA‑256 of each Orbit Hub APK is listed on its [release page](https://github.com/TweaksDev22/Orbit-Hub/releases/latest); compare it with `sha256sum Orbit-Hub-<version>.apk` after downloading.

---

## 🐞 Report a problem

Something broken in any Orbit app, or an idea for a feature? Tell us — reports are **reviewed daily**.

- [**Report a problem with an app**](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=app-report.yml) — a guided form: which app, its version, your phone and what happened.
- [**Suggest a feature**](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=feature-request.yml)
- From inside **Orbit Hub**: every app has a **Report a problem** button that opens the same form with the app pre‑selected.

Attach the report from Orbit Services → **Export logs** when the problem is about notifications, accounts or sign‑in.

---

## 🧑‍💻 For developers

**Vendor prefix.** Orbit uses the same GmsCore system as ReVanced, with the prefix **`app.orbit`** instead of `app.revanced`. Orbit Manager does this for you; in other patching tools turn on the **GmsCore support** patch and set the GmsCore vendor to `app.orbit`. Every name in the app that starts with `com.google.android.gms` (the package, permissions and authorities) becomes `app.orbit.android.gms`.

**How the Hub gets the apps.** The catalogue (one JSON document with every app's metadata, bilingual texts, versions, hashes, signers and the device types it is offered on: `platforms`, any of `phone`, `tablet`, `tv`) and the APKs live in a **private channel repository**, not here. A small **Cloudflare Worker** — source in [`channel-worker/`](channel-worker/) in this repo — sits in front of it: the Hub signs each request, the worker checks the signature and answers with the catalogue or a **short‑lived download link** for one build. The Hub then verifies the file's SHA‑256 and its signing certificate against the catalogue before it installs anything. Nothing in the pipeline trusts a plain URL.

**This repository** holds the Hub's Android app (`app/`), the worker source (`channel-worker/`), the **Build Orbit Hub** workflow that builds, signs and publishes the Hub to GitHub Releases, and the issue forms.

---

## 🔒 Privacy

Nothing is collected. Orbit Hub has no accounts, no analytics and no trackers. It talks to exactly two places: the Orbit channel worker (to fetch the catalogue and download the apps) and GitHub (the Hub's own release downloads and the issue forms). Orbit Services talks to Google's servers only for the services your patched apps ask for (sign‑in, notifications…), and its privacy log stays on your device.

---

## ❓ FAQ

**Do I need to remove Google services?** No. Orbit installs next to them, with its own package names.

**Does any of this need root?** No. Orbit works without root, signature spoofing or a custom ROM. Orbit Files uses root only if you have it, to reach protected system folders.

**Which order do I install in?** Services → Companion → Manager. The Hub's *Install everything* does it for you. Orbit Files, Orbit Stream and the Hub itself can be installed at any time.

**Why doesn't my app from the Play Store use Orbit?** Orbit only works with apps patched for it. Patch the app with Orbit Manager.

**Does it work on Huawei?** Yes — on Huawei / Honor phones and inside the HarmonyOS 卓易通 Android container. Services and Companion have Huawei builds, and the Hub selects them automatically.

**Does it work on Android TV?** Yes. Sideload the Hub on an Android TV / Google TV box or set and open it from the launcher; it works with the remote. It then offers **Orbit Stream TV** (and Services / Companion) — the phone apps are not listed on a television, and Orbit Stream TV is never listed on a phone. See [On Android TV](#-on-android-tv).

**The Hub says "signed by a different key: uninstall first". Why?** The app on your phone was signed with a different certificate than the one in the catalogue, and Android refuses to update across keys. Uninstall it, then install from the Hub.

**Can I get the APKs without the Hub?** No. Orbit Services, Companion, Manager, Files, Stream, Stream TV and APKOrbit are available only through Orbit Hub, which verifies every download before installing it. The Hub itself is the only public download, from [GitHub Releases](https://github.com/TweaksDev22/Orbit-Hub/releases/latest). An "Orbit" APK found anywhere else is not from Orbit.

**Does the Hub update itself?** Yes — it is listed in its own catalogue, so a new Hub shows up like any other update. **Settings → About → Check for Hub update** checks on demand.

**Found a problem?** Use the [report form](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=app-report.yml) (or the **Report a problem** button inside the Hub), and attach the report from Orbit Services → **Export logs** if it helps.

---

## 📄 License

Orbit Hub is released under the **Apache License 2.0** — see [LICENSE](LICENSE). Each app keeps its own licence: Orbit Services and Orbit Companion are built on [microG GmsCore](https://github.com/microg/GmsCore) (Apache 2.0); Orbit Manager is built on ReVanced Manager (GPLv3) with the Morphe patcher (GPLv3); Orbit Files is Apache 2.0. Thanks to the microG, ReVanced and Morphe teams.

Orbit is an independent project, **not affiliated with or endorsed by Google**. Google and Android are trademarks of Google LLC.

<div align="center">

Made with 🪐 by [**TweaksDev22**](https://github.com/TweaksDev22) · [العربية](README.ar.md)

</div>
