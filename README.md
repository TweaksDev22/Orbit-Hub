<div align="center">

# 🪐 Orbit Hub

**by [TweaksDev22](https://github.com/TweaksDev22)**

### Every Orbit app. One place.

**Orbit Hub is the single public home of the Orbit family.** Download, install and update **Orbit Services**, **Orbit Companion**, **Orbit Manager** and **Orbit Files** from one app, with signature‑verified downloads.

[**🇸🇦 العربية — اقرأ هذا الدليل بالعربية**](README.ar.md)

[![Build Orbit Hub](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml/badge.svg)](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml)
![Hub version](https://img.shields.io/badge/Hub-1.0.0-5B5BFF)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![Languages](https://img.shields.io/badge/languages-EN%20%2F%20AR-F97316)
![License](https://img.shields.io/badge/license-Apache%202.0-10B981)

[![Latest release](https://img.shields.io/github/v/release/TweaksDev22/Orbit-Hub?label=latest)](https://github.com/TweaksDev22/Orbit-Hub/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/total?label=downloads&color=5B5BFF)](https://github.com/TweaksDev22/Orbit-Hub/releases)
[![Orbit Hub downloads](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/hub-1.0.0/total?label=Orbit%20Hub%20downloads)](https://github.com/TweaksDev22/Orbit-Hub/releases/tag/hub-1.0.0)
![Visitors](https://komarev.com/ghpvc/?username=TweaksDev22-Orbit-Hub&label=visitors&color=22D3EE&style=flat)

[![Download Orbit Hub](https://img.shields.io/badge/Download-Orbit_Hub_1.0.0-5B5BFF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/hub-1.0.0/Orbit-Hub-1.0.0.apk)

**Direct APKs** (if you prefer not to use the Hub)

[![Orbit Services](https://img.shields.io/badge/Orbit_Services-252432100-5B4BFF?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/services-0.3.18.252432-63/Orbit-Services-252432100.apk)
[![Orbit Services · Huawei](https://img.shields.io/badge/Orbit_Services-Huawei_build-5B4BFF?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/services-0.3.18.252432-63/Orbit-Services-252432100-hw.apk)
[![Orbit Companion](https://img.shields.io/badge/Orbit_Companion-84022637-7C3AED?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/companion-0.3.18.40226-63/Orbit-Companion-84022637.apk)
[![Orbit Companion · Huawei](https://img.shields.io/badge/Orbit_Companion-Huawei_build-7C3AED?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/companion-0.3.18.40226-63/Orbit-Companion-84022637-hw.apk)
[![Orbit Manager](https://img.shields.io/badge/Orbit_Manager-2.7.3-F97316?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/manager-2.7.3/Orbit-Manager-2.7.3.apk)
[![Orbit Files](https://img.shields.io/badge/Orbit_Files-1.8.0-10B981?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/files-1.8.0/Orbit-Files-1.8.0.apk)

[The apps](#-the-apps) · [Orbit Services](#-orbit-services) · [Orbit Companion](#-orbit-companion) · [Orbit Manager](#-orbit-manager) · [Orbit Files](#-orbit-files) · [Orbit Hub](#-orbit-hub-the-app) · [Install](#-install-guide) · [Verify](#-verify-your-download) · [Report](#-report-a-problem) · [Developers](#-for-developers) · [Privacy](#-privacy) · [FAQ](#-faq)

</div>

---

## 🌌 What is Orbit?

Orbit gives patched apps the Google services they need — Google sign‑in, push notifications, location and maps — the way ReVanced and Vanced apps do. It needs **no root**, no signature spoofing and no custom ROM, and it **installs next to Google Play services** without conflict. Orbit Services is built on the open‑source [microG](https://github.com/microg/GmsCore) project. Around it grew a family of tools, and **Orbit Hub** is where all of them live: one catalogue, one installer, one place to check for updates. The source repositories of the apps are private; this repository is their public face and the only download location.

---

## 📦 The apps

| App | Package | Latest | Size | Min Android | Downloads | What it does |
|---|---|---|---|---|---|---|
| **Orbit Services** | `app.orbit.android.gms` | 0.3.18.252432‑63 (build 252432100) | ≈ 68 MB | 10 (API 29) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/services-0.3.18.252432-63/total?label=) | The core services: account, notifications, location and maps |
| **Orbit Companion** | `app.orbit.android.vending` | 0.3.18.40226‑63 (build 84022637) | ≈ 4 MB | 4.4 (API 19) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/companion-0.3.18.40226-63/total?label=) | Licences and in‑app purchases for patched apps |
| **Orbit Manager** | `app.orbit.manager` | 2.7.3 | ≈ 65 MB | 8.0 (API 26) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/manager-2.7.3/total?label=) | Patches your apps so they work with Orbit |
| **Orbit Files** | `app.orbit.files` | 1.8.0 | ≈ 13 MB | 8.0 (API 26) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/files-1.8.0/total?label=) | A 3D, feature‑complete file manager |
| **Orbit Hub** | `app.orbit.hub` | 1.0.0 | see [Releases](https://github.com/TweaksDev22/Orbit-Hub/releases) | 7.0 (API 24) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/hub-1.0.0/total?label=) | Downloads, verifies, installs and updates all of the above |

Services and Companion also ship a **Huawei build** (`-hw.apk`) for Huawei / Honor phones and the HarmonyOS 卓易通 Android container. The Hub picks it for you automatically. Download counters come from GitHub Releases; the owner also sees full traffic analytics in the repository's **Insights → Traffic**.

---

## 🛰️ Orbit Services

The heart of Orbit: a private, independent build of microG GmsCore with its own package name, so it can live beside Google Play services on any phone. Only **apps patched for Orbit** use it; your other apps keep using Google's own services.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.android.gms` |
| **Latest** | 0.3.18.252432‑63 · build 252432100 |
| **Android** | 10 (API 29) and newer |
| **APK** | `Orbit-Services-252432100.apk` ≈ 68 MB · Huawei build `Orbit-Services-252432100-hw.apk` ≈ 68 MB |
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

> **Huawei build.** `Orbit-Services-252432100-hw.apk` is the same version packaged for Huawei / Honor phones and the HarmonyOS 卓易通 container. Install one build or the other, never both.

---

## 🧩 Orbit Companion

The companion to Orbit Services: it answers the **licence checks and in‑app purchase** calls that patched apps make to the Play Store, so they keep working. Install it right after Orbit Services.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.android.vending` |
| **Latest** | 0.3.18.40226‑63 · build 84022637 |
| **Android** | 4.4 (API 19) and newer |
| **APK** | `Orbit-Companion-84022637.apk` ≈ 4 MB · Huawei build `Orbit-Companion-84022637-hw.apk` ≈ 4 MB |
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
| **APK** | `Orbit-Manager-2.7.3.apk` ≈ 65 MB |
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
| **Latest** | 1.8.0 (versionCode 11) |
| **Android** | 8.0 Oreo (API 26) and newer · targets Android 16 (API 36) |
| **APK** | `Orbit-Files-1.8.0.apk` ≈ 13 MB (universal, R8 shrunk) |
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

## 🪐 Orbit Hub (the app)

The app this repository builds. It reads [`hub.json`](hub.json), compares it with what is installed on your phone and does the rest.

| | |
|---|---|
| **Developer** | [TweaksDev22](https://github.com/TweaksDev22) |
| **Package** | `app.orbit.hub` |
| **Latest** | 1.0.0 (versionCode 1) |
| **Android** | 7.0 (API 24) and newer · targets Android 16 (API 36) |
| **Architecture** | Kotlin 2.3 · Jetpack Compose · Material 3 |
| **Languages** | English, Arabic — full RTL, switchable in Settings |
| **Permissions** | Internet, network state, install packages, notifications |
| **Signer** | Separate key today; moving to the Orbit key |

- 🗂️ **Catalogue of every Orbit app** in three groups — Core (Services, Companion), Tools (Manager, Files) and the Hub itself — with description, features, permissions and specifications for each.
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

### With Orbit Hub (recommended)

1. Download [`Orbit-Hub-1.0.0.apk`](https://github.com/TweaksDev22/Orbit-Hub/releases/download/hub-1.0.0/Orbit-Hub-1.0.0.apk), open it and allow *Install unknown apps* if asked.
2. Open the Hub, choose your language, then tap **Install everything** — it installs **Orbit Services → Orbit Companion → Orbit Manager** in order; confirm each system dialog.
3. Open Orbit Services → **Orbit health** and tap any item that isn't green to fix it. Add your Google account from **Accounts**.
4. Open Orbit Manager, pick an app and patch it.
5. **Orbit Files** is independent — install it whenever you like from the Tools section.

### By hand

Install in this order: **Orbit Services → Orbit Companion → Orbit Manager**. Orbit Files and Orbit Hub do not depend on anything. Updating? Install the new APK over the old one without uninstalling.

### Huawei / HarmonyOS

- On **HarmonyOS NEXT**, Android apps run inside the 卓易通 (DroiTong) container. Install the Orbit apps inside that container; the Hub detects it and selects the `-hw` builds of Services and Companion.
- Orbit Manager can install patched apps **under another package name** on Huawei and Honor phones.

### Keep notifications working

- Let Orbit ignore **battery optimization** (the persistent notification asks you to).
- **Huawei / HarmonyOS:** Settings → Apps → Orbit (or 卓易通) → **App launch**. Turn off automatic management, then turn on auto‑launch, secondary launch and run in background.
- **Xiaomi:** turn on **Autostart** and set battery saver to **No restrictions**.
- **Samsung:** add Orbit to **Never sleeping apps**.
- Lock Orbit in the recent apps screen (pull the card down 🔒).

---

## 🔐 Verify your download

The Hub verifies every download for you. If you install an APK by hand, check it yourself.

**1. Signing certificate.** Orbit Services, Orbit Companion and Orbit Manager are signed with the Orbit certificate. Its SHA‑256 fingerprint:

```
85:12:99:D3:34:07:23:3D:50:21:44:C4:9E:BF:97:61:14:B8:1B:B6:03:FA:2B:E7:0A:4A:EF:45:0B:E5:D3:77
```

If the fingerprint is different, the app is **not** from Orbit. Don't install it. Check it with `apksigner verify --print-certs <file>.apk`, or in Orbit Files → Apps → the app's signing certificate.

> **Orbit Files and Orbit Hub 1.x** are currently signed with a separate key (listed as `debug` in [`hub.json`](hub.json)) and will move to the Orbit key. Android does not update an app across keys, so when that happens the Hub will ask you to uninstall and reinstall once.

**2. File hash.** [`releases/SHA256SUMS.txt`](releases/SHA256SUMS.txt) lists the SHA‑256 of every APK in `releases/`:

```bash
cd releases && sha256sum -c SHA256SUMS.txt
```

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

**The catalogue.** [`hub.json`](hub.json) (`schema` 1) is the machine‑readable catalogue the Hub downloads from `https://raw.githubusercontent.com/TweaksDev22/Orbit-Hub/main/hub.json`:

| Field | Meaning |
|---|---|
| `schema`, `updatedAt` | Schema version and the time the catalogue was last generated |
| `signers` | Named signing certificates (`orbit`, `debug`) as SHA‑256 hex |
| `apps[]` | One entry per app: `id`, `package`, `order`, `group` (`core` / `tools` / `hub`), `required`, `signer`, `installAfter`, `color`, `website` |
| `name`, `tagline`, `description`, `features[]`, `permissions[]`, `specs[]` | Localised text — every object carries `en` and `ar` |
| `latest` | `versionCode`, `versionName`, `createdAt`, `minSdk`, `notes`, the `build` (`url`, `sha256`, `size`, `fileName`) and optional `variants.huawei` |
| `history[]` | Earlier versions with their release notes |

`tools/publish.py` adds or updates one app release in `hub.json` and `releases/`; the **Build Orbit Hub** workflow builds and signs the Hub app and publishes it the same way.

**Update feeds.** Orbit Services and Orbit Manager also check for their own updates through `orbit-update.json` and `orbit-manager-update.json` (version, URL, SHA‑256, release notes and history). The Hub carries the same versions and notes in `hub.json`.

---

## 🔒 Privacy

Nothing is collected. Orbit Hub has no accounts, no analytics and no trackers; it only downloads `hub.json` and the APKs from this repository. Orbit Services talks to Google's servers only for the services your patched apps ask for (sign‑in, notifications…), and its privacy log stays on your device.

---

## ❓ FAQ

**Do I need to remove Google services?** No. Orbit installs next to them, with its own package names.

**Does any of this need root?** No. Orbit works without root, signature spoofing or a custom ROM. Orbit Files uses root only if you have it, to reach protected system folders.

**Which order do I install in?** Services → Companion → Manager. The Hub's *Install everything* does it for you. Orbit Files and the Hub itself can be installed at any time.

**Why doesn't my app from the Play Store use Orbit?** Orbit only works with apps patched for it. Patch the app with Orbit Manager.

**Does it work on Huawei?** Yes — on Huawei / Honor phones and inside the HarmonyOS 卓易通 Android container. Use the `-hw` builds of Services and Companion; the Hub selects them automatically.

**The Hub says "signed by a different key: uninstall first". Why?** The app on your phone was signed with a different certificate than the one in the catalogue, and Android refuses to update across keys. Uninstall it, then install from the Hub.

**Can I use the APKs without the Hub?** Yes. Every APK is in [`releases/`](releases/) with its hash in `SHA256SUMS.txt`; see [Verify your download](#-verify-your-download).

**Does the Hub update itself?** Yes — it is listed in its own catalogue, so a new Hub shows up like any other update. **Settings → About → Check for Hub update** checks on demand.

**Found a problem?** Use the [report form](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=app-report.yml) (or the **Report a problem** button inside the Hub), and attach the report from Orbit Services → **Export logs** if it helps.

---

## 📄 License

Orbit Hub is released under the **Apache License 2.0** — see [LICENSE](LICENSE). Each app keeps its own licence: Orbit Services and Orbit Companion are built on [microG GmsCore](https://github.com/microg/GmsCore) (Apache 2.0); Orbit Manager is built on ReVanced Manager (GPLv3) with the Morphe patcher (GPLv3); Orbit Files is Apache 2.0. Thanks to the microG, ReVanced and Morphe teams.

Orbit is an independent project, **not affiliated with or endorsed by Google**. Google and Android are trademarks of Google LLC.

<div align="center">

Made with 🪐 by [**TweaksDev22**](https://github.com/TweaksDev22) · [العربية](README.ar.md)

</div>
