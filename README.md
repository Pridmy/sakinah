# سكينة · Sakinah

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://github.com/pridmy/sakinah/blob/main/LICENSE)
[![GitHub](https://img.shields.io/badge/GitHub-pridmy%2Fsakinah-181717?logo=github)](https://github.com/pridmy/sakinah)
[![Releases](https://img.shields.io/github/v/release/pridmy/sakinah?include_prereleases)](https://github.com/pridmy/sakinah/releases)

**المصدر:** [github.com/pridmy/sakinah](https://github.com/pridmy/sakinah) · **Source:** [github.com/pridmy/sakinah](https://github.com/pridmy/sakinah)

**شاشة توقف هادئة لتلفزيون أندرويد (Android TV / Google TV)** — ساعة، تاريخ هجري وميلادي، أذكار متجددة، مواقيت الصلاة مع العد التنازلي للصلاة القادمة، والطقس. خلفية داكنة وتوزيع بسيط يترك معظم الشاشة فارغة.

**A calm Android TV / Google TV screensaver (DreamService)** — clock, Hijri and Gregorian dates, rotating adhkar, the five prayer times with a countdown to the next one, and the weather. Dark background, minimal layout, most of the screen left empty.

<!-- TODO: add screenshots: docs/settings.png, docs/screensaver.png -->
> 📷 Screenshots: *placeholder — add `docs/screensaver.png` and `docs/settings.png`.*

---

## العربية

### المزايا
- يعمل على أندرويد 8 فما فوق (`minSdk 26`)، واجهة صديقة للريموت (D-pad) ومدعومة في شاشة تطبيقات التلفزيون.
- **شاشة إعدادات** (تُفتح من شاشة التوقف أو من أيقونة التطبيق):
  - **المدينة**: تلقائي (الافتراضي)، أو بحث بالاسم، أو إدخال خط العرض والطول.
  - **طريقة حساب المواقيت** (الافتراضي أم القرى) مع قائمة كاملة بطرق Aladhan.
  - **المنطقة الزمنية** تؤخذ تلقائيًا من الجهاز.
  - **اللغة**: عربي أو English.
  - **الخط**: IBM Plex Sans Arabic، Tajawal، Noto Kufi Arabic (كلها OFL)، خط النظام، أو خطك الخاص.
  - تشغيل/إيقاف: الأذكار، المواقيت والعد التنازلي، الطقس، التاريخ الهجري، التاريخ الميلادي، الساعة.
- أول تشغيل يطلب اختيار المدينة؛ إن تخطّيت يُستخدم **مكة المكرمة**.
- يعمل دون اتصال بعد أول تحميل (تُحفظ مواقيت الشهر).
- بلا إعلانات ولا تتبّع ولا مفاتيح API.

### التثبيت
1. فعّل خيارات المطوّر وتصحيح USB / ADB عبر الشبكة على التلفزيون، ثم:
   ```bash
   adb connect <TV-IP>:5555
   adb install -r sakinah-release.apk      # أو app-debug.apk
   ```
2. أو نزّل APK من [صفحة الإصدارات](https://github.com/pridmy/sakinah/releases) وثبّته بأي مدير ملفات.

### تعيين سكينة كشاشة توقف
- من إعدادات التلفزيون: **الإعدادات ← الجهاز ← شاشة التوقف** (تختلف التسمية حسب الجهاز)، أو من زر «تعيين سكينة كشاشة توقف» داخل التطبيق.
- إن كان جهازك يخفي هذا الإعداد:
  ```bash
  adb shell settings put secure screensaver_components io.github.pridmy.sakinah/.SakinahDream
  adb shell settings put secure screensaver_enabled 1
  adb shell settings put secure screensaver_activate_on_sleep 1
  ```
- لمدة الانتظار قبل التشغيل (مثلًا 5 دقائق):
  ```bash
  adb shell settings put system screen_off_timeout 300000
  ```
- لتجربتها فورًا: زر «معاينة» داخل التطبيق، أو `adb shell am start -n com.android.systemui/.Somnambulator`.

### الموقع التلقائي
وضع «تلقائي» هو الافتراضي: يحاول أولًا موقع أندرويد (مزوّد الشبكة، إذن الموقع التقريبي)، وإن لم يتوفر (أغلب التلفزيونات بلا GPS) يستخدم الموقع التقريبي من عنوان IP عبر خدمة **ipwho.is** (HTTPS، بدون مفتاح). يُحفظ الناتج ويُحدَّث مرة يوميًا على الأكثر، ويظهر اسم المدينة المكتشفة في الإعدادات. يمكنك تجاوزه يدويًا (بحث أو إحداثيات) في أي وقت. موقع الـIP تقريبي (غالبًا على مستوى المدينة) وقد يخطئ مع شبكات VPN أو بعض المزوّدين.

### الخطوط
الخطوط المرفقة مرخّصة SIL OFL (انظر مجلد `licenses/`). لاستخدام خطك الخاص دون إعادة توزيعه:
```bash
adb shell mkdir -p /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts
adb push MyFont.ttf /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts/custom.ttf
```
ثم اختر «خطي الخاص» من الإعدادات (يدعم `custom.ttf` أو `custom.otf`). إن لم يظهر المجلد شغّل التطبيق مرة واحدة أولًا.

### مصادر البيانات
- **مواقيت الصلاة والتاريخ الهجري**: [Aladhan API](https://aladhan.com/prayer-times-api) — بدون مفتاح.
- **الطقس والبحث عن المدن**: [Open-Meteo](https://open-meteo.com/) (بيانات CC BY 4.0؛ للاستخدام غير التجاري المجاني). البحث عن المدن عبر [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api).
- **الموقع من عنوان IP (احتياطي)**: [ipwho.is](https://ipwho.is/) — خدمة مجانية بلا مفتاح بحدود استخدام معقولة (طلب واحد يوميًا فقط من هذا التطبيق).

### البناء من المصدر
```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # موقّع بمفتاح debug للتثبيت عبر ADB؛ استخدم مفتاحك للنشر
```
المتطلبات: JDK 17 وAndroid SDK 34. معرّف الحزمة: `io.github.pridmy.sakinah`. المستودع: [github.com/pridmy/sakinah](https://github.com/pridmy/sakinah).

---

## English

### Features
- Android 8+ (`minSdk 26`), D-pad friendly, shows up in the Android TV launcher.
- **Settings screen** (from the screensaver's settings button or the app icon):
  - **City**: Auto (default), search by name, or manual latitude/longitude.
  - **Calculation method** (default Umm al-Qura) with the full Aladhan list.
  - **Time zone** is taken from the device.
  - **Language**: Arabic or English.
  - **Font**: IBM Plex Sans Arabic, Tajawal, Noto Kufi Arabic (all OFL), the system font, or your own font file.
  - Toggles: adhkar, prayer times and countdown, weather, Hijri date, Gregorian date, clock.
- First run asks you to pick your city; if skipped, **Makkah** is used.
- Works offline after the first load (the month's prayer times are cached).
- No ads, no tracking, no API keys.

### Install
```bash
adb connect <TV-IP>:5555
adb install -r sakinah-release.apk      # or app-debug.apk
```
Or download the APK from [Releases](https://github.com/pridmy/sakinah/releases) and sideload it with any file manager.

### Set it as the screensaver
- TV **Settings → Device Preferences → Screen saver** (wording varies), or the "Set Sakinah as the screensaver" button in the app.
- If your device hides the setting:
  ```bash
  adb shell settings put secure screensaver_components io.github.pridmy.sakinah/.SakinahDream
  adb shell settings put secure screensaver_enabled 1
  adb shell settings put secure screensaver_activate_on_sleep 1
  ```
- Idle time before it starts (e.g. 5 minutes): `adb shell settings put system screen_off_timeout 300000`
- Try it right now: the "Preview" row in the app, or `adb shell am start -n com.android.systemui/.Somnambulator`.

### Automatic location
"Auto" is the default. It first tries Android's network location (coarse permission). Most TVs have no GPS or location provider, so it falls back to approximate **IP geolocation** through **ipwho.is** (HTTPS, no key). The result is cached and refreshed at most once a day; the detected city is shown in Settings. Override it any time with a city search or coordinates. IP geolocation is approximate (city level at best) and can be wrong behind a VPN or with some ISPs. If everything fails, Makkah is used.

### Fonts
Bundled fonts are under the SIL OFL (see `licenses/`). To use your own font privately, without redistributing it:
```bash
adb shell mkdir -p /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts
adb push MyFont.ttf /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts/custom.ttf
```
Then choose "My own font" in Settings (`custom.ttf` or `custom.otf`). Launch the app once first so the folder exists.

### Data sources & attribution
- **Prayer times and Hijri date**: [Aladhan API](https://aladhan.com/prayer-times-api), no key.
- **Weather and city search**: [Open-Meteo](https://open-meteo.com/) (CC BY 4.0 data, free for non-commercial use) and its [Geocoding API](https://open-meteo.com/en/docs/geocoding-api).
- **IP location (fallback)**: [ipwho.is](https://ipwho.is/), free without a key, with fair-use limits (this app makes at most one request a day).

Please respect each service's terms. If you fork and distribute this widely, consider hosting your own proxy.

### Build
```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # signed with the debug key for ADB sideloading; use your own key to publish
```
Requires JDK 17 and Android SDK 34. Package name: `io.github.pridmy.sakinah`. Repository: [github.com/pridmy/sakinah](https://github.com/pridmy/sakinah).

### Project layout
`SakinahScene` (the drawing, shared by the dream and the preview) · `SakinahDream` (DreamService) · `SettingsActivity` · `Locator` (auto location, city search) · `Data` (Aladhan + Open-Meteo + cache) · `Fonts` · `I18n` · `Config`.

## Credits & license
Code: [MIT](LICENSE). Fonts: SIL OFL 1.1 — IBM Plex Sans Arabic, Tajawal, Noto Kufi Arabic (see [licenses/](licenses/)).
