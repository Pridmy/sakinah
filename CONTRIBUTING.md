# Contributing / المساهمة

**English** — Thanks for helping! Bug reports, translations, new open-licensed fonts, more adhkar and device-specific fixes are all welcome.

- Build: `./gradlew assembleDebug` (JDK 17, Android SDK 34). No third-party dependencies.
- Keep it light: a screensaver runs on very small TV sticks. No heavy libraries, no analytics, no ads, no API keys.
- Only add fonts under the SIL Open Font License (or similarly permissive) and include the license file in `licenses/`.
- Test on a real Android TV / Google TV device if you can (`minSdk` is 26). Mention the device in the pull request.
- Keep texts bilingual: every new string needs an Arabic and an English version.
- Open an issue before a big change.

**العربية** — شكرًا لمساهمتك! نرحّب بتقارير الأخطاء والترجمات والخطوط المفتوحة وأذكار جديدة وإصلاحات للأجهزة المختلفة.

- البناء: `./gradlew assembleDebug` (JDK 17 وAndroid SDK 34)، بدون مكتبات خارجية.
- حافظ على الخفة: الشاشة تعمل على أجهزة صغيرة. لا إعلانات ولا تتبّع ولا مفاتيح API.
- أضف خطوطًا برخصة SIL OFL (أو ما يشبهها) فقط مع ملف الرخصة في `licenses/`.
- جرّب على جهاز Android TV حقيقي إن أمكن، وأذكر الجهاز في طلب الدمج.
- كل نص جديد يحتاج نسخة عربية وإنجليزية.
