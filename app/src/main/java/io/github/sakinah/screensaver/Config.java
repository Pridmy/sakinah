package io.github.sakinah.screensaver;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/** User settings in SharedPreferences ("sakinah_settings"). */
final class Config {
    static final String PREFS = "sakinah_settings";
    static final double MAKKAH_LAT = 21.4225, MAKKAH_LON = 39.8262;

    /** Aladhan calculation methods: id, English name, Arabic name. */
    static final Object[][] METHODS = {
            {4, "Umm Al-Qura University, Makkah", "جامعة أم القرى، مكة المكرمة"},
            {3, "Muslim World League", "رابطة العالم الإسلامي"},
            {2, "ISNA (North America)", "الجمعية الإسلامية لأمريكا الشمالية"},
            {5, "Egyptian General Authority of Survey", "الهيئة المصرية العامة للمساحة"},
            {1, "University of Islamic Sciences, Karachi", "جامعة العلوم الإسلامية، كراتشي"},
            {8, "Gulf Region", "منطقة الخليج"},
            {9, "Kuwait", "الكويت"},
            {10, "Qatar", "قطر"},
            {16, "Dubai", "دبي"},
            {23, "Jordan", "الأردن"},
            {21, "Morocco", "المغرب"},
            {19, "Algeria", "الجزائر"},
            {18, "Tunisia", "تونس"},
            {13, "Diyanet (Turkey)", "رئاسة الشؤون الدينية (تركيا)"},
            {11, "Singapore", "سنغافورة"},
            {17, "JAKIM (Malaysia)", "جاكيم (ماليزيا)"},
            {20, "KEMENAG (Indonesia)", "كيمناج (إندونيسيا)"},
            {12, "UOIF (France)", "اتحاد المنظمات الإسلامية (فرنسا)"},
            {14, "Spiritual Administration of Muslims of Russia", "الإدارة الدينية لمسلمي روسيا"},
            {15, "Moonsighting Committee Worldwide", "لجنة رؤية الهلال"},
            {22, "Portugal (Lisbon)", "البرتغال (لشبونة)"},
            {7, "Institute of Geophysics, Tehran", "معهد الجيوفيزياء، طهران"},
            {0, "Shia Ithna-Ashari (Jafari)", "الشيعة الاثنا عشرية (الجعفري)"},
    };

    private Config() {
    }

    static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String lang(Context c) {
        String l = p(c).getString("lang", null);
        if (l != null) return l;
        return "ar".equals(Locale.getDefault().getLanguage()) ? "ar" : "en";
    }

    static boolean ar(Context c) { return "ar".equals(lang(c)); }

    static boolean flag(Context c, String key) { return p(c).getBoolean(key, true); }

    static int method(Context c) { return p(c).getInt("method", 4); }

    static String methodName(Context c, int id) {
        for (Object[] m : METHODS) if ((Integer) m[0] == id) return (String) m[ar(c) ? 2 : 1];
        return "#" + id;
    }

    static boolean autoLocation(Context c) { return "auto".equals(p(c).getString("city_mode", "auto")); }

    static String font(Context c) { return p(c).getString("font", "plex"); }

    /** Where the prayer times and the weather are for. */
    static final class Place {
        final double lat, lon;
        final String name;
        Place(double lat, double lon, String name) { this.lat = lat; this.lon = lon; this.name = name; }
        String key() { return String.format(Locale.US, "%.2f_%.2f", lat, lon); }
    }

    /** The place in use: the manual city, else the last automatic detection, else Makkah. */
    static Place place(Context c) {
        SharedPreferences p = p(c);
        if (!autoLocation(c) && p.contains("m_lat")) {
            return new Place(Double.longBitsToDouble(p.getLong("m_lat", 0)), Double.longBitsToDouble(p.getLong("m_lon", 0)),
                    p.getString("m_name", ""));
        }
        if (autoLocation(c) && p.contains("a_lat")) {
            return new Place(Double.longBitsToDouble(p.getLong("a_lat", 0)), Double.longBitsToDouble(p.getLong("a_lon", 0)),
                    p.getString("a_name", ""));
        }
        return new Place(MAKKAH_LAT, MAKKAH_LON, ar(c) ? "مكة المكرمة" : "Makkah");
    }

    static void setManual(Context c, double lat, double lon, String name) {
        p(c).edit().putString("city_mode", "manual").putLong("m_lat", Double.doubleToLongBits(lat))
                .putLong("m_lon", Double.doubleToLongBits(lon)).putString("m_name", name).apply();
    }

    static void setAuto(Context c) {
        p(c).edit().putString("city_mode", "auto").putLong("a_at", 0).apply();
    }

    static void saveAuto(Context c, double lat, double lon, String name) {
        p(c).edit().putLong("a_lat", Double.doubleToLongBits(lat)).putLong("a_lon", Double.doubleToLongBits(lon))
                .putString("a_name", name).putLong("a_at", System.currentTimeMillis()).apply();
    }
}
