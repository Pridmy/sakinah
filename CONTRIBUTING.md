# Contributing

Bug reports, translations, device fixes and new adhkar are welcome. Open an issue first for a big change.

- **Build:** `./gradlew assembleDebug assembleRelease` (JDK 17, Android SDK 34). No third-party libraries.
- **Keep it light.** It runs on small TV sticks: no heavy libraries, no analytics, no ads, no API keys.
- **Fonts:** only SIL OFL (or similarly permissive) fonts, with the licence file in `licenses/`.
- **Test on a real Android TV or Google TV** if you can (`minSdk` 26) and name the device in the pull request.
- **Repository text is English:** README, this file, code comments and commit messages. The app's own texts are
  translated through string resources.

## Adding or fixing a language

1. Copy `app/src/main/res/values/strings.xml` to `values-<code>/strings.xml` (Indonesian is `values-in`) and translate
   every string, including the twelve `adhkar_meanings`. Keep the `%1$s` placeholders and put them where the
   language needs them.
2. For the adhkar use the standard, widely accepted translation of each Arabic text; do not paraphrase. Ask a
   native speaker to check the rest.
3. Add the code and the language's own name to `Lang.CODES` and `Lang.NAMES`, and the code to the right-to-left
   check in `Lang.rtl` if it is written right to left.
4. Check the glyphs: every character must exist in the bundled font or in Android's system font. If a script is
   missing from the bundled fonts, add the language to `Fonts.loadFor` so it uses the system font.
5. Preview the screensaver in the new language and attach a screenshot.

Dates use Android's locale data; only the Hijri months of Arabic and English are in `res/values*/arrays.xml`.
