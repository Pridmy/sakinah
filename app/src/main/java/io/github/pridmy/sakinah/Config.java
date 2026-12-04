package io.github.pridmy.sakinah;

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
        Context app = c.getApplicationContext();
        return (app != null ? app : c).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** The language in use: the one chosen in the settings, else the system's if the app has it, else English. */
    static String lang(Context c) { return Lang.resolve(c); }

    static boolean flag(Context c, String key) { return p(c).getBoolean(key, true); }

    static int method(Context c) { return p(c).getInt("method", 4); }

    static String methodName(Context c, int id) {
        for (Object[] m : METHODS) if ((Integer) m[0] == id) return (String) m["ar".equals(lang(c)) ? 2 : 1];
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
            double lat = Double.longBitsToDouble(p.getLong("m_lat", 0)), lon = Double.longBitsToDouble(p.getLong("m_lon", 0));
            String name = p.getString("m_name", "");
            // The built-in Makkah choice stores its name in the language of that moment; show it in the current one.
            if (lat == MAKKAH_LAT && lon == MAKKAH_LON) {
                java.util.Map<String, String> names = Lang.makkahNames(c);
                if (names.containsValue(name)) name = names.get(lang(c));
            }
            return new Place(lat, lon, name);
        }
        if (autoLocation(c) && p.contains("a_lat")) {
            return new Place(Double.longBitsToDouble(p.getLong("a_lat", 0)), Double.longBitsToDouble(p.getLong("a_lon", 0)),
                    p.getString("a_name", ""));
        }
        return new Place(MAKKAH_LAT, MAKKAH_LON, Lang.str(c, R.string.makkah));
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
