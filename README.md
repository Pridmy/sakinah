# Sakinah

A calm screensaver for Android TV and Google TV. It shows the clock, the Hijri and Gregorian dates, a rotating short
dhikr, today's five prayer times with a countdown to the next one, and the weather, on a dark background with most of
the screen left empty. In the app the name is written سكينة.

It is for Muslim households that want a quiet, useful screen when the TV is idle, in their own language: 12 languages,
no ads, no account and no API key.

> **CleanYourTV users:** Sakinah works as an add-on for the [CleanYourTV](https://github.com/Gathin23/cleanyourtv)
> launcher. It is a separate app that becomes the TV's screensaver and adds an optional **Sakinah** tile to Home.
> See [With CleanYourTV](#with-cleanyourtv-recommended).

| | |
|---|---|
| **Status** | Version 1.1.0, usable. No published release yet: build the APK from source. |
| **Platform** | Android TV / Google TV, Android 8.0+ (`minSdk` 26, `targetSdk` 34). Controlled with the remote only. |
| **Type** | A native Android app: a screensaver (`DreamService`) and a settings screen. |
| **License** | [MIT](LICENSE) |

## Screenshots

| Arabic | English |
|---|---|
| ![Sakinah running as the screensaver, in Arabic](docs/screenshots/screensaver-ar.png) | ![Sakinah running as the screensaver, in English](docs/screenshots/screensaver-en.png) |
| **Turkish** | **Bengali** |
| ![Sakinah running as the screensaver, in Turkish](docs/screenshots/screensaver-tr.png) | ![Sakinah running as the screensaver, in Bengali](docs/screenshots/screensaver-bn.png) |

*Screen captures (`adb shell screencap`, 1920×1080) of the real screensaver (`DreamService`) of version 1.1.0 on a
Xiaomi Mi TV Stick, with the built-in Makkah city and live prayer times and weather.*

## Features

- **Clock and dates:** 12- or 24-hour as set on the TV, Hijri date (Umm al-Qura) and Gregorian date, each switchable.
- **Adhkar:** 12 short adhkar, always in Arabic, with their meaning underneath in the chosen language (not shown for Arabic).
- **Prayer times:** the five prayers for the chosen city, the next one highlighted with a countdown, and Jumu'ah in place
  of Dhuhr on Fridays. Method: Umm al-Qura by default, or any method in the Aladhan list.
- **Weather:** temperature, a one-word description, the day's high and low, and an icon, from Open-Meteo.
- **City:** automatic (Android network location, else approximate IP location), a city search, or typed coordinates.
- **Offline use:** the month's prayer times are cached; the last weather is kept.
- **12 languages**, right to left for Arabic and Urdu, with fonts chosen so no text shows as an empty box.
- **Burn-in care:** the layout drifts a little every couple of minutes.

## Quick start

You need JDK 17 and the Android SDK (platform 34), with `ANDROID_HOME` set or `sdk.dir` in a `local.properties` file.

```sh
git clone https://github.com/Pridmy/sakinah.git
cd sakinah
./gradlew assembleDebug assembleRelease
```

The APKs are `app/build/outputs/apk/debug/app-debug.apk` and `app/build/outputs/apk/release/app-release.apk`. The
release build is signed with the local debug key so it installs over ADB. Install it with
`adb install -r app/build/outputs/apk/release/app-release.apk` (turn on network debugging on the TV and run
`adb connect <tv-address>:5555` first), or copy the file to the TV and open it with a file manager.

Then choose how to use it:

## Two ways to use it

### With CleanYourTV (recommended)

CleanYourTV is a home launcher for Android TV. Sakinah is a **separate app that becomes the TV's Android screensaver**.
Nothing in the launcher changes: Sakinah never edits it and the launcher never depends on Sakinah. They meet in two places:

| Where | What happens |
|---|---|
| **Home** | Sakinah declares a CleanYourTV [module card](https://github.com/Gathin23/cleanyourtv/blob/main/docs/modules.md). The launcher asks once; answer **Show** and a **Sakinah** tile (gold glow) opens Sakinah's settings, with Preview and the language, city and font choices. Hold OK on Settings, then Module cards, to change the answer later. |
| **TV settings > Screen saver** | Choose **Sakinah**. Android, not the launcher, starts it when the TV is idle. Some TVs then open Sakinah's settings; press Back. |

1. Install the APK (see [Quick start](#quick-start)).
2. Press Home and answer the card prompt.
3. Choose Sakinah as the screensaver in the TV's settings, or use the **Set Sakinah as the screensaver** row in the
   app. If the TV gives the app no way to open that chooser (the Mi TV Stick does not, although its own Settings has
   it), the row shows the command below instead. If the TV hides the chooser itself (some Google TV builds do), run
   this once from a computer:
   ```sh
   adb shell 'settings put secure screensaver_components io.github.pridmy.sakinah/.SakinahDream; settings put secure screensaver_enabled 1'
   ```

CleanYourTV also has its own **Clock** screensaver and a Home-only idle clock (`home_idle_clock_minutes`, off by default).
Both are separate from Android's selected screensaver: choosing Sakinah replaces the Android screensaver, not that Home
clock, so leave the Home clock off if Sakinah is the one you want.

On a TV without CleanYourTV the card declaration is a few lines in the manifest and has no effect.

### On its own

Install the APK on any Android TV or Google TV (Android 8+) and open **Sakinah** from the apps row to choose your city.
Then choose it in **Settings > Device Preferences > Screen saver** (the wording varies), or use the same `adb` command as
above. No launcher is needed and nothing else is installed. Use **Preview** in the app to see it at once.

## Settings

Open the app (or its Home tile). The first run asks for your city; if you skip it, Makkah is used.

| Setting | Options | Default |
|---|---|---|
| City | Automatic, search by name, or latitude / longitude | Automatic |
| Calculation method | The Aladhan methods (23) | Umm al-Qura, Makkah |
| Language | System default or one of the 12 languages | System default |
| Font | IBM Plex Sans Arabic, Tajawal, Noto Kufi Arabic, system font, your own font | IBM Plex Sans Arabic |
| What to show | Clock, Hijri date, Gregorian date, Adhkar, Prayer times and countdown, Weather | All on |

The time zone and the 12/24-hour format follow the TV.

## Languages

The app has its own language setting, independent of the TV's.

| Code | Language | Code | Language |
|---|---|---|---|
| ar | العربية | ur | اردو |
| en | English | de | Deutsch |
| fr | Français | ru | Русский |
| es | Español | hi | हिन्दी |
| tr | Türkçe | bn | বাংলা |
| id | Bahasa Indonesia | ms | Bahasa Melayu |

- Arabic and Urdu are right to left. Arabic-Indic digits are used for Arabic only.
- Weekday and month names come from Android's own locale data. The Hijri months of Arabic and English are written out
  in the app; the other languages use Android's names for them.
- Prayer-method names are shown in English (Arabic for Arabic).
- The translations have not yet been reviewed by native speakers. To add or correct a language, see
  [CONTRIBUTING.md](CONTRIBUTING.md).

## Fonts

IBM Plex Sans Arabic (default), Tajawal and Noto Kufi Arabic are bundled under the SIL Open Font License
([licenses/](licenses/)). You can also pick the system font or your own file, which is read from the app's own folder and
is never redistributed:

```sh
adb shell mkdir -p /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts
adb push MyFont.ttf /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts/custom.ttf
```

Open the app once first so the folder exists, then choose **My own font** (`custom.ttf` or `custom.otf`).

A bundled font that lacks a language's letters is swapped for one that has them: Plex and Tajawal have no Turkish
letters (Noto Kufi is used), Tajawal has no Urdu letters (Plex is used), and Russian, Hindi and Bengali use the system
font, which must contain those scripts. The Arabic dhikr always uses the chosen bundled font.

## Permissions and privacy

| Permission | Why |
|---|---|
| `INTERNET` | Prayer times from Aladhan, weather and city search from Open-Meteo, and, only if the TV has no network location, an approximate city from ipwho.is. |
| `ACCESS_COARSE_LOCATION` | Optional. Lets "Automatic" use the TV's network location; it is asked only when Automatic is chosen. If refused, or if the TV has no location provider, the IP address is used. |

No account, no ads, no analytics, no background service other than the system-bound screensaver, no boot receiver and no
overlay. Backups are off and HTTP (cleartext) traffic is disabled. What leaves the TV: the latitude and longitude (four
decimals) to Aladhan and Open-Meteo, and the TV's public IP address to ipwho.is when the location fallback runs (at most
once a day, retried hourly after a failure). Settings and cached data stay in the app's private storage.

## Data sources

| Service | Used for | Key |
|---|---|---|
| [Aladhan](https://aladhan.com/prayer-times-api) | Prayer times and the Hijri date (a month at a time, cached) | None |
| [Open-Meteo](https://open-meteo.com/) | Weather (CC BY 4.0 data, free for non-commercial use) | None |
| [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api) | City search and the local name of the detected city | None |
| [ipwho.is](https://ipwho.is/) | Approximate location when the TV has none | None |

Please follow each service's terms; if you distribute a fork widely, consider your own proxy.

## How it works

```mermaid
flowchart LR
    Dream[SakinahDream<br/>screensaver] --> Scene[SakinahScene<br/>drawing]
    Preview[PreviewActivity] --> Scene
    Settings[SettingsActivity<br/>app and card entry] --> Config[(Config<br/>SharedPreferences)]
    Scene --> Config
    Scene --> Data[Data<br/>prayer times, weather, cache]
    Scene --> Locator[Locator<br/>auto location, city search]
    Settings --> Locator
    Data --> Net[Net<br/>HTTPS GET]
    Locator --> Net
    Net --> Aladhan[Aladhan]
    Net --> Meteo[Open-Meteo]
    Net --> IP[ipwho.is]
```

The screensaver and the in-app preview share one drawing class, `SakinahScene`. Texts come from Android string
resources through `Lang` (which applies the app's own language) and `I18n`; `Fonts` picks the typefaces.

```text
app/src/main/
├── AndroidManifest.xml      # screensaver service, settings activity, CleanYourTV card declaration
├── java/io/github/pridmy/sakinah/
│   ├── SakinahDream.java    # the DreamService
│   ├── SakinahScene.java    # the screensaver's layout and updates
│   ├── SettingsActivity.java, PreviewActivity.java
│   ├── Data.java, Locator.java, Net.java, Config.java
│   └── Lang.java, I18n.java, Fonts.java, GlowView.java, WeatherIcon.java
└── res/                     # strings per language (values-*), bundled fonts, icon, banner, card
docs/                        # README images
licenses/                    # font licenses
```

## Technology

Java 17 on the Android SDK (compileSdk 34), built with Gradle 8.9 and the Android Gradle plugin 8.5.2. The app has no
third-party libraries. Bundled fonts: IBM Plex Sans Arabic, Tajawal, Noto Kufi Arabic.

## Building and checking

```sh
./gradlew assembleDebug assembleRelease   # builds both APKs
./gradlew lint                            # optional: Android lint
```

There is no automated test suite and no CI yet; changes are checked by building and by running the app. Lint reports two
`Range` errors in `Locator.java` (a `NaN` placeholder); they are known false positives and do not fail the build.

## Tested on

Version 1.1.0 on a Xiaomi Mi TV Stick (Android TV 9, 1920×1080), installed with ADB next to other screensavers.

| Status | What |
|---|---|
| Tested successfully | Install over ADB. Sakinah listed in **Settings > Device Preferences > Screen saver** and selected there. The screensaver started from **Start now** and after the TV's idle timeout (5 minutes), exited with Back or OK, and started again. Clock, Hijri and Gregorian dates, dhikr, prayer times with the Jumu'ah countdown, and weather loaded live. Arabic (right to left), English, Turkish and Bengali on screen, with the city name in the chosen language. Settings screen and Preview. The physical remote was tested by the owner and worked. No crash or ANR in the log during these runs. |
| Tested with a local simulation only | Failed requests: HTTP errors, a timeout, an empty or invalid answer and a short month, simulated in-process with Robolectric in a local harness that is not part of this repository, without cutting the TV's network. Nothing is cached or shown from a failed answer, the cached month and last weather are kept, and a later good answer is used. |
| Not tested | The other 8 languages on the TV. Automatic city detection and city search on the TV. A real loss of network on the TV. Long runs (hours). Google TV and other devices. |

## Limitations

- No published release: build from source.
- IP location is approximate (city level at best) and can be wrong behind a VPN. If everything fails, Makkah is used.
- Prayer times need an internet connection the first time each month; after that they work offline.
- Urdu is set in Plex Sans Arabic, not in a Nastaliq face.
- Calculation method names are shown in Arabic when the language is Arabic and in English for every other language.
- Translations are unreviewed (see [Languages](#languages)).

## For CleanYourTV maintainers

Sakinah is an independent MIT project that can be added under `addons/sakinah/` unchanged:

- Its own Gradle project (`settings.gradle`, `app/`), package `io.github.pridmy.sakinah`, and this README; nothing outside
  its folder is touched.
- A module card on the exported `LEANBACK_LAUNCHER` activity (`SettingsActivity`): a `DOCK_CARD` filter,
  `com.gathin.tvhome.card` meta-data and `res/xml/module_card.xml` (`label="Sakinah"`, `caption="Calm TV screensaver"`,
  `accent="#E8C77A"`).
- Permissions are listed above and match the manifest: `INTERNET` and `ACCESS_COARSE_LOCATION`.
- A system screensaver (`DreamService`), like the Photo screensaver add-on; it does not use the launcher's idle clock.
- No prebuilt APK in the repository; the fonts are under the OFL, with licenses in [licenses/](licenses/).
- Suggested table row: *Prayer times, dates, adhkar and weather as a calm screensaver, in 12 languages (Aladhan and
  Open-Meteo, no key)*; permissions `INTERNET`, coarse location (only for the automatic city).

Before a pull request: the add-on rules ask for a screenshot from a real TV and a "Tested on" line for a real TV. Both
are above ([Screenshots](#screenshots), [Tested on](#tested-on)); the physical remote was tested by the owner and worked.

## Contributing

Bug reports, translations and fixes are welcome; see [CONTRIBUTING.md](CONTRIBUTING.md) (including how to add a language).
Report bugs and ask questions in [GitHub Issues](https://github.com/Pridmy/sakinah/issues).

## Versioning

The current version is 1.1.0 (`versionCode` 2, in `app/build.gradle`). There is no changelog or release page yet.

## License and credits

Code: [MIT](LICENSE). Fonts: SIL Open Font License 1.1 (IBM Plex Sans Arabic, Tajawal, Noto Kufi Arabic), see
[licenses/](licenses/). Prayer times by [Aladhan](https://aladhan.com/), weather by [Open-Meteo](https://open-meteo.com/).
