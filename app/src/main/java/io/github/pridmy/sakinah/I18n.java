package io.github.pridmy.sakinah;

import android.content.Context;

import java.util.Locale;

/** Texts of the screensaver that are not plain string resources: dates, prayer names, weather words and the adhkar. */
final class I18n {
    private I18n() {
    }

    /** Fajr, Dhuhr, Asr, Maghrib, Isha. The context must already use the app's language (see Lang.wrap). */
    static String[] prayers(Context c) {
        return new String[]{c.getString(R.string.prayer_fajr), c.getString(R.string.prayer_dhuhr), c.getString(R.string.prayer_asr),
                c.getString(R.string.prayer_maghrib), c.getString(R.string.prayer_isha)};
    }

    /** The dhikr, always in Arabic. */
    static String[] adhkar(Context c) { return c.getResources().getStringArray(R.array.adhkar_ar); }

    /** What each dhikr means, in the app's language (same order). Not shown in Arabic. */
    static String[] meanings(Context c) { return c.getResources().getStringArray(R.array.adhkar_meanings); }

    /** Weekday names, Sunday first. */
    static String[] weekdays(String lang) {
        String[] w = android.icu.text.DateFormatSymbols.getInstance(Lang.locale(lang)).getWeekdays(); // index 1 = Sunday
        String[] out = new String[7];
        System.arraycopy(w, 1, out, 0, 7);
        return out;
    }

    /** Gregorian month names (the form used in front of a year, as in "4 December 2026"). */
    static String[] gregMonths(String lang) {
        return android.icu.text.DateFormatSymbols.getInstance(Lang.locale(lang)).getMonths();
    }

    /**
     * Hijri month names. Arabic and English use the curated lists in the resources; the other languages use the
     * platform's own (CLDR) names for the Islamic calendar, falling back to the English list.
     */
    static String[] hijriMonths(Context c, String lang) {
        if (!lang.equals("ar") && !lang.equals("en")) {
            try {
                String[] m = new android.icu.text.DateFormatSymbols(new android.icu.util.IslamicCalendar(), Lang.locale(lang)).getMonths();
                if (m != null && m.length >= 12) return m;
            } catch (Throwable ignored) {
                // use the list in the resources
            }
        }
        return c.getResources().getStringArray(R.array.hijri_months);
    }

    /** The weather in words for an Open-Meteo (WMO) weather code. */
    static String weather(Context c, int code, boolean day) {
        int id;
        if (code == 0) id = day ? R.string.wx_sunny : R.string.wx_clear;
        else if (code == 1) id = day ? R.string.wx_mostly_sunny : R.string.wx_mostly_clear;
        else if (code == 2) id = R.string.wx_partly_cloudy;
        else if (code == 3) id = R.string.wx_cloudy;
        else if (code == 45 || code == 48) id = R.string.wx_fog;
        else if (code >= 51 && code <= 57) id = R.string.wx_drizzle;
        else if (code >= 61 && code <= 67) id = R.string.wx_rain;
        else if (code >= 71 && code <= 77) id = R.string.wx_snow;
        else if (code >= 80 && code <= 82) id = R.string.wx_showers;
        else if (code == 85 || code == 86) id = R.string.wx_snow_showers;
        else if (code >= 95) id = R.string.wx_thunderstorm;
        else return "";
        return c.getString(id);
    }
}
