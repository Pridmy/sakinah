# Sakinah

A calm screensaver for Android TV and Google TV: the clock, the Hijri and Gregorian dates, a rotating short
dhikr, today's five prayer times with a countdown to the next one, and the weather. Dark background, most of
the screen left empty. In the app the name is written سكينة. Twelve languages, no ads, no account, no API key.

![Sakinah on an Android TV](docs/screenshot.jpg)

*Rendered at 1280×720 with the app's own drawing code (English, IBM Plex Sans Arabic).*

- **Offline after the first load.** The month's prayer times are cached.
- **Automatic city.** Android's network location, else approximate IP location; or search a city, or type coordinates.
- **Everything optional.** Switch off the clock, either date, the adhkar, the prayer row or the weather.
- **Android 8 or newer**, driven with the remote only.

## Two ways to use it

Sakinah is one small APK. It is an ordinary app, so there are two ways to use it.

### With CleanYourTV (recommended)

[CleanYourTV](https://github.com/Gathin23/cleanyourtv) is a home launcher for Android TV. Sakinah is a **separate
app that becomes the TV's Android screensaver**. Nothing in the launcher changes: Sakinah never edits it and the
launcher never needs Sakinah. They meet in two places only:

| Where | What happens |
|---|---|
| **Home** | Sakinah declares a CleanYourTV [module card](https://github.com/Gathin23/cleanyourtv/blob/main/docs/modules.md). The launcher asks once; answer **Show** and a **Sakinah** tile (gold glow) opens Sakinah's settings, with Preview and the language, city and font choices. Hold OK on Settings, then Module cards, to change the answer. |
| **TV settings > Screen saver** | Choose **Sakinah**. The system, not the launcher, starts it when the TV is idle. |

1. Build and install the APK (see [Build](#build)), for example `adb install -r app-release.apk`.
2. Press Home and answer the card prompt.
3. Choose Sakinah as the screensaver, from the tile's **Set Sakinah as the screensaver** row or in the TV's settings.
   If your TV hides that chooser (many Google TV builds do), run this once:
   ```sh
   adb shell 'settings put secure screensaver_components io.github.pridmy.sakinah/.SakinahDream; settings put secure screensaver_enabled 1'
   ```

CleanYourTV also has a **Clock** screensaver and a Home-only idle clock (`home_idle_clock_minutes`, off by default).
Both are separate from Android's selected screensaver: choosing Sakinah replaces the Android screensaver, not that
Home clock, so leave the Home clock off if Sakinah is the one you want.

On a TV without CleanYourTV the card declaration is only a few lines in the manifest and does nothing.

### On its own

Install the APK on any Android TV or Google TV (Android 8+), open **Sakinah** from the apps row to pick your city,
then choose it in **Settings > Device Preferences > Screen saver** (the wording varies) or use the same `adb`
command as above. No launcher is needed and nothing else is installed.

## Settings

Open the app (or its tile) for: **City** (automatic, search or coordinates), **Calculation method** (Umm al-Qura
by default, the full Aladhan list), **Language**, **Font**, what to show, **Preview** and **Set Sakinah as the
screensaver**. The time zone and the 12/24-hour format follow the TV.

## Languages

The app has its own language setting, **System default** or one of these. Arabic and Urdu are right to left.

![Four of the languages: Arabic, Turkish, Russian and Bengali](docs/languages.jpg)

| Code | Language | Code | Language |
|---|---|---|---|
| ar | العربية | ur | اردو |
| en | English | de | Deutsch |
| fr | Français | ru | Русский |
| es | Español | hi | हिन्दी |
| tr | Türkçe | bn | বাংলা |
| id | Bahasa Indonesia | ms | Bahasa Melayu |

- The **dhikr is always shown in Arabic**. In every other language a line with its meaning sits under it.
- Weekday and month names come from Android's own locale data. The Hijri months of Arabic and English are
  written out in the app; the other languages use Android's names for them.
- Arabic-Indic digits are used for Arabic only. Prayer-method names are shown in English (Arabic for Arabic).
- Strings are normal Android resources (`res/values-xx`), so a new language is one file: see [CONTRIBUTING](CONTRIBUTING.md).

## Fonts

IBM Plex Sans Arabic (default), Tajawal and Noto Kufi Arabic are bundled under the SIL Open Font License
([licenses/](licenses/)), or choose the system font, or your own file:

```sh
adb shell mkdir -p /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts
adb push MyFont.ttf /sdcard/Android/data/io.github.pridmy.sakinah/files/fonts/custom.ttf
```

A bundled font that lacks a language's letters is swapped automatically so nothing shows as an empty box: Plex and
Tajawal have no Turkish letters (Noto Kufi is used), Tajawal has no Urdu letters (Plex is used), and Russian, Hindi
and Bengali use the system font, which must contain those scripts.

## Permissions

| Permission | Why |
|---|---|
| `INTERNET` | Prayer times from Aladhan, weather and city search from Open-Meteo, and, only if the TV has no location, an approximate city from ipwho.is. |
| `ACCESS_COARSE_LOCATION` | Optional. Lets "Automatic" use the TV's network location, asked only when you choose Automatic. If it is refused or the TV has no location provider, the IP address is used. |

That is all. No account, no ads, no analytics, no background service other than the system-bound screensaver,
no boot receiver, no overlay. Backups are off. What leaves the TV: the latitude and longitude (four decimals) to Aladhan and Open-Meteo, and the TV's public IP address to ipwho.is when the
location fallback runs, at most once a day. Settings and cached data stay in the app's private storage.

## Data sources

[Aladhan](https://aladhan.com/prayer-times-api) (prayer times, Hijri date, no key),
[Open-Meteo](https://open-meteo.com/) (weather and [city search](https://open-meteo.com/en/docs/geocoding-api);
CC BY 4.0, free for non-commercial use) and [ipwho.is](https://ipwho.is/) (location fallback, no key). Please follow
each service's terms; if you distribute a fork widely, consider your own proxy.

## Build

JDK 17 and Android SDK 34. No third-party libraries.

```sh
./gradlew assembleDebug assembleRelease
```

The APKs are in `app/build/outputs/apk/`. The release build is signed with the local debug key so it installs over
ADB; use your own key if you hand builds to others (keep the same key for updates). Package: `io.github.pridmy.sakinah`.
There are no published releases yet, so build from source.

## For CleanYourTV maintainers

Sakinah is an independent MIT project that can be added under `addons/sakinah/` unchanged:

- Its own Gradle project (`settings.gradle`, `app/`), own package, own README; nothing outside the folder is touched.
- Module card on the exported `LEANBACK_LAUNCHER` activity (`SettingsActivity`): a `DOCK_CARD` filter,
  `com.gathin.tvhome.card` meta-data and `res/xml/module_card.xml` (`label="Sakinah"`, `caption="Calm TV screensaver"`).
- Permissions are listed above and match the manifest (`INTERNET`, `ACCESS_COARSE_LOCATION`).
- A system screensaver (`DreamService`), like the Photo screensaver add-on; it does not use the launcher's idle clock.
- No prebuilt APK in the repo, and the fonts are OFL (licences in `licenses/`).
- Suggested table row: *Calm prayer-times, dates, adhkar and weather screensaver in 12 languages, from Aladhan and
  Open-Meteo (no key)* · permissions `INTERNET`, coarse location (only for Automatic city).

**Tested on:** the code comes from a build that runs on a Xiaomi Mi TV Stick (Android TV 9). Version 1.1.0 (languages,
this card) has been built and rendered but has not been installed on a TV yet; a photo or screenshot from a real
TV will replace the rendered image above before any pull request.

## License

Code: [MIT](LICENSE). Fonts: SIL OFL 1.1, see [licenses/](licenses/).
