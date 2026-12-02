package io.github.sakinah.screensaver;

import android.content.Context;

/** Arabic and English texts for the screensaver. UI strings of the settings screen are in SettingsActivity. */
final class I18n {
    static final String[] PRAYER_AR = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    static final String[] PRAYER_EN = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};
    static final String[] HIJRI_AR = {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب",
            "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"};
    static final String[] HIJRI_EN = {"Muharram", "Safar", "Rabi' al-awwal", "Rabi' al-thani", "Jumada al-awwal",
            "Jumada al-thani", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"};
    static final String[] GREG_AR = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر",
            "أكتوبر", "نوفمبر", "ديسمبر"};
    static final String[] GREG_EN = {"January", "February", "March", "April", "May", "June", "July", "August",
            "September", "October", "November", "December"};
    static final String[] WEEK_AR = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    static final String[] WEEK_EN = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};

    /** Short adhkar (Arabic text, with an English meaning shown in English mode). */
    static final String[][] AZKAR = {
            {"سبحان الله وبحمده، سبحان الله العظيم", "Glory and praise be to Allah; glory be to Allah, the Almighty"},
            {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير",
                    "There is no god but Allah alone, with no partner; His is the dominion and His the praise, and He has power over all things"},
            {"أستغفر الله وأتوب إليه", "I seek Allah's forgiveness and turn to Him in repentance"},
            {"اللهم صلِّ وسلم على نبينا محمد", "O Allah, send prayers and peace upon our Prophet Muhammad"},
            {"لا حول ولا قوة إلا بالله", "There is no power and no strength except with Allah"},
            {"سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر",
                    "Glory be to Allah, praise be to Allah, there is no god but Allah, Allah is the Greatest"},
            {"حسبي الله لا إله إلا هو، عليه توكلت وهو رب العرش العظيم",
                    "Allah is enough for me; there is no god but Him. In Him I trust, and He is Lord of the Mighty Throne"},
            {"رب اغفر لي وتب عليَّ، إنك أنت التواب الرحيم",
                    "My Lord, forgive me and accept my repentance; You are the Accepting of repentance, the Merciful"},
            {"يا حي يا قيوم، برحمتك أستغيث", "O Ever-Living, O Sustainer, in Your mercy I seek relief"},
            {"رضيت بالله ربًّا، وبالإسلام دينًا، وبمحمد ﷺ نبيًّا",
                    "I am pleased with Allah as my Lord, Islam as my religion, and Muhammad as my Prophet"},
            {"اللهم أعني على ذكرك وشكرك وحسن عبادتك", "O Allah, help me remember You, thank You, and worship You well"},
            {"سبحان الله وبحمده، عدد خلقه ورضا نفسه وزنة عرشه ومداد كلماته",
                    "Glory and praise be to Allah, as many as His creation, as pleases Him, as weighs His Throne, and as the ink of His words"},
    };

    private I18n() {
    }

    static String[] prayers(Context c) { return Config.ar(c) ? PRAYER_AR : PRAYER_EN; }

    static String weather(int code, boolean day, boolean ar) {
        if (ar) {
            if (code == 0) return day ? "مشمس" : "صافٍ";
            if (code == 1) return day ? "مشمس غالبًا" : "صافٍ غالبًا";
            if (code == 2) return "غائم جزئيًا";
            if (code == 3) return "غائم";
            if (code == 45 || code == 48) return "ضباب";
            if (code >= 51 && code <= 57) return "رذاذ";
            if (code >= 61 && code <= 67) return "ممطر";
            if (code >= 71 && code <= 77) return "ثلوج";
            if (code >= 80 && code <= 82) return "زخات مطر";
            if (code == 85 || code == 86) return "زخات ثلج";
            if (code >= 95) return "عاصفة رعدية";
            return "";
        }
        if (code == 0) return day ? "Sunny" : "Clear";
        if (code == 1) return day ? "Mostly sunny" : "Mostly clear";
        if (code == 2) return "Partly cloudy";
        if (code == 3) return "Cloudy";
        if (code == 45 || code == 48) return "Fog";
        if (code >= 51 && code <= 57) return "Drizzle";
        if (code >= 61 && code <= 67) return "Rain";
        if (code >= 71 && code <= 77) return "Snow";
        if (code >= 80 && code <= 82) return "Showers";
        if (code == 85 || code == 86) return "Snow showers";
        if (code >= 95) return "Thunderstorm";
        return "";
    }
}
