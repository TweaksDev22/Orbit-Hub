<div dir="rtl" align="center">

# 🪐 Orbit Hub

**من تطوير [TweaksDev22](https://github.com/TweaksDev22)**

### كل تطبيقات Orbit. في مكان واحد.

**Orbit Hub هو البيت العام الوحيد لعائلة Orbit.** حمّل وثبّت وحدّث **Orbit Services** و**Orbit Companion** و**Orbit Manager** و**Orbit Files** من تطبيق واحد، مع تنزيلات مُتحقَّق من توقيعها.

[**🇬🇧 English — read this guide in English**](README.md)

[![Build Orbit Hub](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml/badge.svg)](https://github.com/TweaksDev22/Orbit-Hub/actions/workflows/build.yml)
![إصدار Hub](https://img.shields.io/badge/Hub-1.0.0-5B5BFF)
![أندرويد](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![اللغات](https://img.shields.io/badge/%D8%A7%D9%84%D9%84%D8%BA%D8%A7%D8%AA-EN%20%2F%20AR-F97316)
![الرخصة](https://img.shields.io/badge/%D8%A7%D9%84%D8%B1%D8%AE%D8%B5%D8%A9-Apache%202.0-10B981)

[![أحدث إصدار](https://img.shields.io/github/v/release/TweaksDev22/Orbit-Hub?label=latest)](https://github.com/TweaksDev22/Orbit-Hub/releases/latest)
[![التنزيلات](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/total?label=%D8%A7%D9%84%D8%AA%D9%86%D8%B2%D9%8A%D9%84%D8%A7%D8%AA&color=5B5BFF)](https://github.com/TweaksDev22/Orbit-Hub/releases)
[![تنزيلات Orbit Hub](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/hub-1.0.0/total?label=Orbit%20Hub%20downloads)](https://github.com/TweaksDev22/Orbit-Hub/releases/tag/hub-1.0.0)
![الزوار](https://komarev.com/ghpvc/?username=TweaksDev22-Orbit-Hub&label=%D8%A7%D9%84%D8%B2%D9%88%D8%A7%D8%B1&color=22D3EE&style=flat)

[![تحميل Orbit Hub](https://img.shields.io/badge/%D8%AA%D8%AD%D9%85%D9%8A%D9%84-Orbit_Hub_1.0.0-5B5BFF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/hub-1.0.0/Orbit-Hub-1.0.0.apk)

**روابط APK مباشرة** (إذا كنت تفضّل عدم استخدام Hub)

[![Orbit Services](https://img.shields.io/badge/Orbit_Services-252432100-5B4BFF?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/services-0.3.18.252432-63/Orbit-Services-252432100.apk)
[![Orbit Services · هواوي](https://img.shields.io/badge/Orbit_Services-%D9%86%D8%B3%D8%AE%D8%A9_%D9%87%D9%88%D8%A7%D9%88%D9%8A-5B4BFF?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/services-0.3.18.252432-63/Orbit-Services-252432100-hw.apk)
[![Orbit Companion](https://img.shields.io/badge/Orbit_Companion-84022637-7C3AED?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/companion-0.3.18.40226-63/Orbit-Companion-84022637.apk)
[![Orbit Companion · هواوي](https://img.shields.io/badge/Orbit_Companion-%D9%86%D8%B3%D8%AE%D8%A9_%D9%87%D9%88%D8%A7%D9%88%D9%8A-7C3AED?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/companion-0.3.18.40226-63/Orbit-Companion-84022637-hw.apk)
[![Orbit Manager](https://img.shields.io/badge/Orbit_Manager-2.7.3-F97316?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/manager-2.7.3/Orbit-Manager-2.7.3.apk)
[![Orbit Files](https://img.shields.io/badge/Orbit_Files-1.8.0-10B981?style=for-the-badge)](https://github.com/TweaksDev22/Orbit-Hub/releases/download/files-1.8.0/Orbit-Files-1.8.0.apk)

[التطبيقات](#-التطبيقات) · [Orbit Services](#-orbit-services) · [Orbit Companion](#-orbit-companion) · [Orbit Manager](#-orbit-manager) · [Orbit Files](#-orbit-files) · [Orbit Hub](#-orbit-hub-التطبيق) · [التثبيت](#-دليل-التثبيت) · [التحقق](#-تحقق-من-نسختك) · [بلّغ](#-بلغ-عن-مشكلة) · [للمطوّرين](#-للمطورين) · [الخصوصية](#-الخصوصية) · [أسئلة شائعة](#-أسئلة-شائعة)

</div>

<div dir="rtl">

---

## 🌌 ما هو Orbit؟

Orbit يقدّم للتطبيقات المعدّلة خدمات Google التي تحتاجها — تسجيل الدخول بحساب Google، والإشعارات الفورية، والموقع، والخرائط — بنفس فكرة تطبيقات ReVanced وVanced. **لا يحتاج روت** ولا signature spoofing ولا ROM معدّل، و**يُثبَّت بجانب Google Play Services** بدون أي تعارض. Orbit Services مبني على مشروع [microG](https://github.com/microg/GmsCore) مفتوح المصدر. ونمت حوله عائلة من الأدوات، و**Orbit Hub** هو بيتها جميعاً: كتالوج واحد، ومثبّت واحد، ومكان واحد للتحقق من التحديثات. مستودعات الكود الخاصة بالتطبيقات خاصة؛ وهذا المستودع هو واجهتها العامة ومكان التحميل الوحيد.

---

## 📦 التطبيقات

| التطبيق | الحزمة | الأحدث | الحجم | أقل إصدار أندرويد | التنزيلات | الوظيفة |
|---|---|---|---|---|---|---|
| **Orbit Services** | `app.orbit.android.gms` | 0.3.18.252432‑63 (بناء 252432100) | ≈ 68 م.ب | 10 (API 29) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/services-0.3.18.252432-63/total?label=) | الخدمات الأساسية: الحساب، والإشعارات، والموقع، والخرائط |
| **Orbit Companion** | `app.orbit.android.vending` | 0.3.18.40226‑63 (بناء 84022637) | ≈ 4 م.ب | 4.4 (API 19) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/companion-0.3.18.40226-63/total?label=) | التراخيص والمشتريات داخل التطبيقات المعدّلة |
| **Orbit Manager** | `app.orbit.manager` | 2.7.3 | ≈ 65 م.ب | 8.0 (API 26) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/manager-2.7.3/total?label=) | يعدّل تطبيقاتك لتعمل مع Orbit |
| **Orbit Files** | `app.orbit.files` | 1.8.0 | ≈ 13 م.ب | 8.0 (API 26) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/files-1.8.0/total?label=) | مدير ملفات ثلاثي الأبعاد ومتكامل |
| **Orbit Hub** | `app.orbit.hub` | 1.0.0 | انظر [Releases](https://github.com/TweaksDev22/Orbit-Hub/releases) | 7.0 (API 24) | ![](https://img.shields.io/github/downloads/TweaksDev22/Orbit-Hub/hub-1.0.0/total?label=) | يحمّل ويتحقق ويثبّت ويحدّث كل ما سبق |

لـ Services وCompanion أيضاً **نسخة هواوي** (`-hw.apk`) لهواتف هواوي / هونر ولحاوية أندرويد 卓易通 في HarmonyOS. يختارها Hub لك تلقائياً. عدّادات التنزيل تأتي من GitHub Releases؛ ويرى المالك أيضاً إحصائيات الزيارات الكاملة في **Insights ← Traffic** داخل المستودع.

---

## 🛰️ Orbit Services

قلب Orbit: نسخة خاصة ومستقلة من microG GmsCore باسم حزمة خاص بها، لذلك تعيش بجانب Google Play Services على أي هاتف. يستخدمها فقط **التطبيقات المعدّلة لـ Orbit**؛ باقي تطبيقاتك تستمر في استخدام خدمات Google الأصلية.

| | |
|---|---|
| **المطوّر** | [TweaksDev22](https://github.com/TweaksDev22) |
| **الحزمة** | `app.orbit.android.gms` |
| **الأحدث** | 0.3.18.252432‑63 · بناء 252432100 |
| **أندرويد** | 10 (API 29) فأحدث |
| **APK** | `Orbit-Services-252432100.apk` ≈ 68 م.ب · نسخة هواوي `Orbit-Services-252432100-hw.apk` ≈ 68 م.ب |
| **مبني على** | [microG GmsCore](https://github.com/microg/GmsCore) (رخصة Apache 2.0) |
| **التوقيع** | مفتاح Orbit (انظر [التحقق](#-تحقق-من-نسختك)) |

| الميزة | ماذا تفعل |
|---|---|
| 🩺 **صحة Orbit** | تفحص الحساب والإشعارات والبطارية والأذونات، وتصلح أي مشكلة بضغطة. |
| 🔔 **إشعارات بدون انقطاع** | يبقى متصلاً حتى في وضع السكون، ويعيد الاتصال فوراً عند تغيّر الشبكة. شاشة **Notifications** تعرض كل تطبيق مسجّل للدفع مع مفتاح *إبقاء نشِط* لكلٍّ منها، إضافة إلى **اختبار وتشخيص** لمسار الدفع كاملاً. |
| 👤 **التطبيقات والحسابات** | اختر الحساب الذي يستخدمه كل تطبيق، وبدّله بضغطة. |
| 🛡️ **لوحة الخصوصية** | شاهد أي تطبيق استخدم حسابك أو موقعك ومتى. السجل يبقى على جهازك فقط. |
| 💾 **النسخ الاحتياطي** | احفظ إعداداتك في ملف واستعدها في أي وقت. |
| 📋 **تصدير السجلات** | تقرير جاهز للمشاركة عند وجود مشكلة، مع إخفاء بياناتك الحساسة. |
| ⬆️ **تحديثات تلقائية** | يخبرك بالنسخة الجديدة ويثبّتها بعد التحقق من توقيعها. |
| 🧹 **تنظيف التطبيقات المحذوفة** | التطبيقات التي ما زالت مسجّلة للدفع لكنها لم تعد مثبّتة تُعلَّم وتُزال بضغطة واحدة، وتُلغى توكناتها عند الخادم. |
| ✨ **مظهر جديد** | واجهة فضائية زجاجية مُعاد تصميمها وأيقونة Orbit جديدة متوهّجة. |

> **نسخة هواوي.** `Orbit-Services-252432100-hw.apk` هي نفس الإصدار مُعبَّأ لهواتف هواوي / هونر ولحاوية 卓易通 في HarmonyOS. ثبّت إحدى النسختين فقط، لا الاثنتين.

---

## 🧩 Orbit Companion

رفيق Orbit Services: يجيب على طلبات **فحص التراخيص والمشتريات داخل التطبيقات** التي ترسلها التطبيقات المعدّلة إلى متجر Play، فتستمر في العمل. ثبّته مباشرة بعد Orbit Services.

| | |
|---|---|
| **المطوّر** | [TweaksDev22](https://github.com/TweaksDev22) |
| **الحزمة** | `app.orbit.android.vending` |
| **الأحدث** | 0.3.18.40226‑63 · بناء 84022637 |
| **أندرويد** | 4.4 (API 19) فأحدث |
| **APK** | `Orbit-Companion-84022637.apk` ≈ 4 م.ب · نسخة هواوي `Orbit-Companion-84022637-hw.apk` ≈ 4 م.ب |
| **يُثبَّت بعد** | Orbit Services |
| **التوقيع** | مفتاح Orbit |

يعرض Orbit Services حالته تحت **التطبيق المرافق** — آخر عمليات التحقق من التراخيص والمشتريات ونتيجتها.

---

## 🛠️ Orbit Manager

Orbit Manager يعدّل تطبيقات مثل يوتيوب وتيك توك لتعمل مع Orbit.

| | |
|---|---|
| **المطوّر** | [TweaksDev22](https://github.com/TweaksDev22) |
| **الحزمة** | `app.orbit.manager` |
| **الأحدث** | 2.7.3 (versionCode 200700399) |
| **أندرويد** | 8.0 (API 26) فأحدث |
| **APK** | `Orbit-Manager-2.7.3.apk` ≈ 65 م.ب |
| **يُثبَّت بعد** | Orbit Services وOrbit Companion |
| **مبني على** | ReVanced Manager (رخصة GPLv3) مع محرك Morphe (رخصة GPLv3) |
| **التوقيع** | مفتاح Orbit |

- 🔗 **مرتبط بـ Orbit فقط:** كل تطبيق تعدّله يستخدم Orbit، والمدير يزيل الارتباط بأي MicroG آخر تلقائياً.
- 🧩 **باتشات من مطورين مختلفين:** أضف أي مستودع GitHub بصيغة (`مطور/مستودع`)، أو رابط ملف باتشات مباشر.
- ⚙️ **ثلاثة محركات باتش:** Orbit (ReVanced) وMorphe وReseam (مصادر `.reseam`)، ويُختار المحرك المناسب لكل مصدر.
- 🗂️ **أيقونات المستودعات:** في تبويب التطبيقات اضغط أيقونة المطور لترى التطبيقات التي تدعمها باتشاته.
- 📱 **تطبيقاتي:** تجد تطبيقاتك المعدّلة، ويصلك تنبيه عند صدور نسخة جديدة منها.
- 👤 **تبديل سريع للحسابات:** بطاقة تعرض حسابات Google المشتركة بين تطبيقاتك المعدّلة وتفتح Orbit لإضافتها أو تبديلها.
- 📦 **ملفات APK وAPKM وXAPK.**
- 🪐 **حالة Orbit:** افحص Orbit وحدّثه من داخل المدير.
- 📲 **هواوي / هونر:** ثبّت التطبيق المعدّل باسم حزمة مختلف.

**ملاحظات الإصدارات**

| الإصدار | أبرز ما فيه |
|---|---|
| **2.7.3** | لم تعد نافذة GmsCore «مطلوب إجراء» تظهر في التطبيقات المعدّلة (تُعطَّل أثناء التعديل) — يزيل إنذاراً كاذباً على HarmonyOS وهواتف هواوي / هونر · استيراد حزمة باتشات من التخزين يعرض كل أنواع الملفات |
| **2.7.2** | بطاقة التبديل السريع للحسابات · شاشة Orbit مجدّدة برأس حالة واضح وحركات قوائم سلسة · إصلاح انهيار عند التمرير في شاشة Orbit |
| **2.7.1** | إصلاح تجمّد أو بطء التمرير في شاشة Orbit خصوصاً بالعربية · قوائم التطبيقات والخصوصية لم تعد تعيد فحص كل التطبيقات المثبتة في كل زيارة |
| **2.7.0** | دعم محرك Reseam · التثبيت باسم حزمة مختلف لهواوي وهونر · محدّث داخل التطبيق وسجل تغييرات خاص بـ Orbit · أسماء التطبيقات المعروفة في القائمة · مصدر معطّل لم يعد يعطّل البقية |
| **2.6.1** | أول إصدار من Orbit Manager · محركات Orbit وMorphe وReseam · كل تطبيق معدّل مرتبط بـ Orbit |

---

## 📁 Orbit Files

مدير ملفات ثلاثي الأبعاد ومتكامل لأندرويد — مستكشف، محرر أكواد، أدوات PDF، أرشيفات، أدوات وسائط، روت، شبكة وسحابة، نسخ احتياطي وأمان — بـ **14 لغة**. كل شيء يعمل على الجهاز.

| | |
|---|---|
| **المطوّر** | [TweaksDev22](https://github.com/TweaksDev22) |
| **الحزمة** | `app.orbit.files` |
| **الأحدث** | 1.8.0 (versionCode 11) |
| **أندرويد** | 8.0 Oreo (API 26) فأحدث · يستهدف Android 16 (API 36) |
| **APK** | `Orbit-Files-1.8.0.apk` ≈ 13 م.ب (عام، مصغّر بـR8) |
| **البنية** | Kotlin 2.3 بنسبة 100 % · Jetpack Compose · Material 3 · نشاط واحد |
| **اللغات** | الإنجليزية، العربية، الإسبانية، الفرنسية، الألمانية، التركية، الروسية، الصينية (المبسطة)، الهندية، الأردية، الإندونيسية، البرتغالية (البرازيل)، الفارسية، اليابانية — دعم كامل لـRTL |
| **الروت** | اختياري (libsu)؛ غير مطلوب أبداً |
| **التوقيع** | مفتاح منفصل حالياً؛ سينتقل إلى مفتاح Orbit (انظر [التحقق](#-تحقق-من-نسختك)) |

- 📁 **مستكشف كلاسيكي** بتبويبات للمجلدات وشريط مسار قابل للنقر ووضع **لوحتين** مع سحب وإفلات بينهما.
- 🔎 **بحث** بالاسم (أحرف بدل / Regex) والنوع والحجم والتاريخ، إضافة إلى **بحث نصي داخل المستندات والأكواد**.
- 🔐 **كل مجلد قابل للوصول:** وصول مباشر ← روت ← صدفة ← إطار الوصول للتخزين (SAF) ← منح لكل تطبيق، لذلك تظهر محتويات `Android/data` و`Android/obb` وجذر النظام.
- 🗜️ **الأرشيفات:** إنشاء ZIP و7z وTAR (GZ / XZ / BZ2) بكلمات مرور AES وتقسيم إلى أجزاء؛ تصفّح ZIP و7z وTAR وRAR وCBZ / CBR وغيرها دون استخراج.
- 📲 **مثبّت تطبيقات** لـ APK وXAPK وAPKS وAPKM مع **فاحص أمني** يحذّرك قبل تثبيت مشبوه، و**مدير تطبيقات** باستخراج APK والصلاحيات وبصمة شهادة التوقيع SHA‑256.
- ✏️ **محرر أكواد:** أكثر من 40 لغة، بحث واستبدال بـRegex، ترميزات وLF / CRLF، استرجاع المسودات، معاينة Markdown، اختصارات لوحة المفاتيح.
- 📄 **صندوق أدوات PDF:** دمج، تقسيم، إعادة ترتيب، صور ↔ PDF، علامة مائية، ترقيم الصفحات، **توقيع مرسوم بالإصبع**، حماية بكلمة مرور / فك الحماية، ضغط.
- 🖼️ **أدوات الوسائط:** محرر صور ومحوّل JPEG / PNG / WEBP، تصغير الصور قبل المشاركة، ضغط الفيديو إلى 1080p / 720p / 480p.
- 📑 **مستندات المكتب** (Word وExcel وPowerPoint وOpenDocument وRTF) تُفتح داخل التطبيق؛ والصور والفيديو والصوت تعمل مع تذكّر موضع التوقف.
- 🧹 **منظّف وباحث مكررات ومحلّل وسلة محذوفات** وسجل مع تراجع بضغطة واحدة.
- 🛡️ **الأمان:** خزنة مشفّرة، قفل التطبيق، تشفير AES‑256‑GCM لكل ملف، فحص أمني دون إنترنت.
- 🌐 **الشبكة والسحابة:** FTP وFTPS وSFTP وSMB وWebDAV وGoogle Drive وOneDrive؛ بث الوسائط دون تنزيل؛ نقل لاسلكي بربط QR؛ مزامنة المجلدات.
- 💾 **نسخ احتياطي كامل للهاتف** — جهات الاتصال وسجل المكالمات والرسائل والتقويم والتطبيقات والإعدادات والملفات — في ملف ZIP واحد مشفّر اختيارياً، محلي أو سحابي، مع نسخ مجدول.
- 🎨 **التصميم:** خلفية نجوم تميل مع هاتفك، ستة ألوان (Orbit، Nebula، Emerald، Sunset، Ocean، Mono)، داكن / فاتح / حسب النظام، دعم كامل لـRTL.

---

## 🪐 Orbit Hub (التطبيق)

التطبيق الذي يبنيه هذا المستودع. يقرأ [`hub.json`](hub.json)، ويقارنه بما هو مثبّت على هاتفك، ويتولى الباقي.

| | |
|---|---|
| **المطوّر** | [TweaksDev22](https://github.com/TweaksDev22) |
| **الحزمة** | `app.orbit.hub` |
| **الأحدث** | 1.0.0 (versionCode 1) |
| **أندرويد** | 7.0 (API 24) فأحدث · يستهدف Android 16 (API 36) |
| **البنية** | Kotlin 2.3 · Jetpack Compose · Material 3 |
| **اللغات** | الإنجليزية والعربية — دعم كامل لـRTL، تبديل من الإعدادات |
| **الصلاحيات** | الإنترنت، حالة الشبكة، تثبيت الحزم، الإشعارات |
| **التوقيع** | مفتاح منفصل حالياً؛ سينتقل إلى مفتاح Orbit |

- 🗂️ **كتالوج لكل تطبيقات Orbit** في ثلاث مجموعات — الأساسية (Services وCompanion)، والأدوات (Manager وFiles)، وHub نفسه — مع الوصف والمزايا والصلاحيات والمواصفات لكلٍّ منها.
- 🔍 **يكتشف الإصدارات المثبتة** ويعرض *غير مثبّت* أو *تحديث متاح* أو *محدَّث* لكل تطبيق.
- ⬇️ **تنزيل مع شريط تقدّم واستئناف**، مع إلغاء وإعادة محاولة.
- 🔏 **التحقق من SHA‑256 وشهادة التوقيع** لكل APK قبل تثبيته؛ وإذا كان التطبيق المثبّت موقّعاً بمفتاح مختلف يخبرك Hub بإلغاء تثبيته أولاً.
- 🧭 **ترتيب تثبيت موجَّه:** شريط *تثبيت الكل* يثبّت Services ← Companion ← Manager واحداً تلو الآخر.
- 📲 **اختيار نسخ هواوي تلقائياً** على هواتف هواوي / هونر وداخل حاوية 卓易通 (ويمكن فرضها أو تعطيلها من الإعدادات).
- 🔔 **إشعارات التحديث:** فحص في الخلفية كل 12 ساعة، وإشعار واحد لكل تطبيق له نسخة أحدث.
- 🌍 **الإنجليزية والعربية**، يُطبَّق التبديل فوراً.
- 🎨 **ستة ألوان** (Orbit، Nebula، Emerald، Sunset، Ocean، Mono)، داكن / فاتح / حسب النظام.
- 📴 **ذاكرة دون اتصال:** يُعرض آخر كتالوج عند انقطاع الإنترنت.
- 📶 خيار **التنزيل عبر Wi‑Fi فقط**، وشاشة دليل الإعداد، و*مشاركة الرابط* / *نسخ SHA‑256* لكل تطبيق.

---

## 📲 دليل التثبيت

### عبر Orbit Hub (الموصى به)

1. حمّل [`Orbit-Hub-1.0.0.apk`](https://github.com/TweaksDev22/Orbit-Hub/releases/download/hub-1.0.0/Orbit-Hub-1.0.0.apk)، وافتحه واسمح بـ*تثبيت التطبيقات غير المعروفة* إن طُلب منك.
2. افتح Hub، واختر لغتك، ثم اضغط **تثبيت الكل** — يثبّت **Orbit Services ← Orbit Companion ← Orbit Manager** بالترتيب؛ أكّد كل نافذة نظام.
3. افتح Orbit Services ← **صحة Orbit** واضغط على أي بند غير أخضر لإصلاحه. أضف حساب Google من **الحسابات**.
4. افتح Orbit Manager، واختر تطبيقاً وعدّله.
5. **Orbit Files** مستقل — ثبّته متى شئت من قسم الأدوات.

### يدوياً

ثبّت بهذا الترتيب: **Orbit Services ← Orbit Companion ← Orbit Manager**. أما Orbit Files وOrbit Hub فلا يعتمدان على شيء. عند التحديث ثبّت ملف APK الجديد فوق القديم بدون حذف.

### هواوي / HarmonyOS

- على **HarmonyOS NEXT** تعمل تطبيقات أندرويد داخل حاوية 卓易通 (DroiTong). ثبّت تطبيقات Orbit داخل تلك الحاوية؛ يكتشفها Hub ويختار نسخ `-hw` من Services وCompanion.
- يستطيع Orbit Manager تثبيت التطبيقات المعدّلة **باسم حزمة مختلف** على هواتف هواوي وهونر.

### حتى لا تتوقف الإشعارات

- اسمح لـ Orbit بتجاهل **تحسين البطارية** (يطلبه منك الإشعار الثابت).
- **هواوي / HarmonyOS:** الإعدادات ← التطبيقات ← Orbit (أو 卓易通) ← **تشغيل التطبيقات**. أوقف الإدارة التلقائية، ثم فعّل التشغيل التلقائي والتشغيل الثانوي والتشغيل في الخلفية.
- **شاومي:** فعّل **التشغيل التلقائي** واختر **بلا قيود** في توفير البطارية.
- **سامسونج:** أضف Orbit إلى **التطبيقات التي لا تنام أبداً**.
- اقفل Orbit في قائمة التطبيقات الأخيرة (اسحب البطاقة للأسفل 🔒).

---

## 🔐 تحقق من نسختك

يتحقق Hub من كل تنزيل نيابة عنك. وإذا ثبّت ملف APK يدوياً فتحقق منه بنفسك.

**1. شهادة التوقيع.** Orbit Services وOrbit Companion وOrbit Manager موقّعة بشهادة Orbit. بصمة SHA‑256 هي:

</div>

```
85:12:99:D3:34:07:23:3D:50:21:44:C4:9E:BF:97:61:14:B8:1B:B6:03:FA:2B:E7:0A:4A:EF:45:0B:E5:D3:77
```

<div dir="rtl">

إذا كانت البصمة مختلفة، فالتطبيق **ليس** من Orbit، فلا تثبّته. تحقق منها بالأمر `apksigner verify --print-certs <file>.apk`، أو من Orbit Files ← التطبيقات ← شهادة توقيع التطبيق.

> **Orbit Files وOrbit Hub 1.x** موقّعان حالياً بمفتاح منفصل (مُدرج باسم `debug` في [`hub.json`](hub.json)) وسينتقلان إلى مفتاح Orbit. أندرويد لا يحدّث تطبيقاً بين مفتاحين مختلفين، لذلك عندما يحدث ذلك سيطلب منك Hub إلغاء التثبيت وإعادة التثبيت مرة واحدة.

**2. بصمة الملف.** يعرض [`releases/SHA256SUMS.txt`](releases/SHA256SUMS.txt) بصمة SHA‑256 لكل ملف APK في `releases/`:

</div>

```bash
cd releases && sha256sum -c SHA256SUMS.txt
```

<div dir="rtl">

---

## 🐞 بلّغ عن مشكلة

شيء معطّل في أي تطبيق من تطبيقات Orbit، أو عندك فكرة لميزة؟ أخبرنا — تُراجَع البلاغات **يومياً**.

- [**بلّغ عن مشكلة في تطبيق**](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=app-report.yml) — نموذج موجَّه: أي تطبيق، وإصداره، وهاتفك، وماذا حدث.
- [**اقترح ميزة**](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=feature-request.yml)
- من داخل **Orbit Hub**: لكل تطبيق زر **بلّغ عن مشكلة** يفتح النموذج نفسه والتطبيق محدَّد مسبقاً.

أرفق التقرير من Orbit Services ← **تصدير السجلات** إذا كانت المشكلة في الإشعارات أو الحسابات أو تسجيل الدخول.

---

## 🧑‍💻 للمطوّرين

**بادئة المزوّد.** Orbit يستخدم نفس نظام GmsCore في ReVanced، لكن بالبادئة **`app.orbit`** بدل `app.revanced`. Orbit Manager يقوم بذلك تلقائياً؛ وفي أدوات الباتش الأخرى فعّل باتش **GmsCore support** واجعل مزوّد GmsCore هو `app.orbit`. كل اسم في التطبيق يبدأ بـ `com.google.android.gms` (الحزمة، والأذونات، والـ authorities) يصبح `app.orbit.android.gms`.

**الكتالوج.** [`hub.json`](hub.json) (‏`schema` 1) هو الكتالوج القابل للقراءة آلياً الذي يحمّله Hub من `https://raw.githubusercontent.com/TweaksDev22/Orbit-Hub/main/hub.json`:

| الحقل | المعنى |
|---|---|
| `schema`، `updatedAt` | إصدار المخطط ووقت آخر توليد للكتالوج |
| `signers` | شهادات التوقيع المسمّاة (`orbit`، `debug`) بصيغة SHA‑256 hex |
| `apps[]` | عنصر لكل تطبيق: `id`، `package`، `order`، `group` (‏`core` / `tools` / `hub`)، `required`، `signer`، `installAfter`، `color`، `website` |
| `name`، `tagline`، `description`، `features[]`، `permissions[]`، `specs[]` | نصوص مترجمة — كل كائن يحمل `en` و`ar` |
| `latest` | `versionCode`، `versionName`، `createdAt`، `minSdk`، `notes`، و`build` (‏`url`، `sha256`، `size`، `fileName`) و`variants.huawei` اختيارياً |
| `history[]` | الإصدارات السابقة مع ملاحظاتها |

يضيف `tools/publish.py` إصدار تطبيق أو يحدّثه في `hub.json` و`releases/`؛ وسير العمل **Build Orbit Hub** يبني تطبيق Hub ويوقّعه وينشره بالطريقة نفسها.

**خلاصات التحديث.** يتحقق Orbit Services وOrbit Manager أيضاً من تحديثاتهما عبر `orbit-update.json` و`orbit-manager-update.json` (الإصدار، الرابط، SHA‑256، ملاحظات الإصدار والسجل). ويحمل Hub الإصدارات والملاحظات نفسها في `hub.json`.

---

## 🔒 الخصوصية

لا يُجمع أي شيء. Orbit Hub بلا حسابات ولا تحليلات ولا متتبّعات؛ يحمّل فقط `hub.json` وملفات APK من هذا المستودع. يتصل Orbit Services بخوادم Google فقط للخدمات التي تطلبها تطبيقاتك المعدّلة (تسجيل الدخول، والإشعارات…)، وسجل الخصوصية يبقى على جهازك.

---

## ❓ أسئلة شائعة

**هل أحتاج حذف خدمات Google؟** لا. Orbit يُثبَّت بجانبها بأسماء حزم خاصة به.

**هل يحتاج أي من هذا روت؟** لا. Orbit يعمل بدون روت ولا signature spoofing ولا ROM معدّل. Orbit Files يستخدم الروت فقط إن توفّر، للوصول إلى مجلدات النظام المحمية.

**ما ترتيب التثبيت؟** Services ← Companion ← Manager. زر *تثبيت الكل* في Hub يقوم بذلك عنك. أما Orbit Files وHub نفسه فيُثبَّتان في أي وقت.

**لماذا لا يستخدم تطبيقي من المتجر Orbit؟** لأن Orbit يعمل فقط مع التطبيقات المعدّلة له. عدّل التطبيق بـ Orbit Manager.

**هل يعمل على هواوي؟** نعم — على هواتف هواوي / هونر وداخل حاوية أندرويد 卓易通 في HarmonyOS. استخدم نسخ `-hw` من Services وCompanion؛ يختارها Hub تلقائياً.

**يقول Hub «موقّع بمفتاح مختلف: ألغِ التثبيت أولاً». لماذا؟** التطبيق على هاتفك موقّع بشهادة مختلفة عن التي في الكتالوج، وأندرويد يرفض التحديث بين مفتاحين. ألغِ تثبيته ثم ثبّته من Hub.

**هل أستطيع استخدام ملفات APK بدون Hub؟** نعم. كل ملف APK موجود في [`releases/`](releases/) مع بصمته في `SHA256SUMS.txt`؛ انظر [تحقق من نسختك](#-تحقق-من-نسختك).

**هل يحدّث Hub نفسه؟** نعم — فهو مُدرج في كتالوجه، لذلك يظهر إصدار Hub الجديد كأي تحديث آخر. و**الإعدادات ← حول ← التحقق من تحديث Hub** يفحص عند الطلب.

**وجدت مشكلة؟** استخدم [نموذج البلاغ](https://github.com/TweaksDev22/Orbit-Hub/issues/new?template=app-report.yml) (أو زر **بلّغ عن مشكلة** داخل Hub)، وأرفق التقرير من Orbit Services ← **تصدير السجلات** إن كان مفيداً.

---

## 📄 الرخصة

Orbit Hub منشور برخصة **Apache License 2.0** — انظر [LICENSE](LICENSE). ويحتفظ كل تطبيق برخصته: Orbit Services وOrbit Companion مبنيان على [microG GmsCore](https://github.com/microg/GmsCore) (رخصة Apache 2.0)؛ وOrbit Manager مبني على ReVanced Manager (رخصة GPLv3) مع محرك Morphe (رخصة GPLv3)؛ وOrbit Files برخصة Apache 2.0. شكراً لفرق microG وReVanced وMorphe.

Orbit مشروع مستقل، **غير تابع لشركة Google** ولا مدعوم منها. Google وأندرويد علامتان تجاريتان لشركة Google LLC.

<div align="center">

صُنع بـ🪐 من [**TweaksDev22**](https://github.com/TweaksDev22) · [English](README.md)

</div>

</div>
