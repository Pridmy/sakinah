package io.github.pridmy.sakinah;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.LocaleList;

import java.util.Locale;

/**
 * The languages of the app. The language is a setting of its own ("System default" or one of {@link #CODES}), so a
 * Context is wrapped with the chosen locale ({@link #wrap}) and every text then comes from the normal string resources
 * (res/values = English, res/values-xx = the others).
 */
final class Lang {
    static final String SYSTEM = "system";
    /** Language codes; Indonesian is "id" here and lives in res/values-in. */
    static final String[] CODES = {"ar", "en", "fr", "es", "tr", "id", "ur", "de", "ru", "hi", "bn", "ms"};
    /** Each language written in itself, in the same order as {@link #CODES}. */
    static final String[] NAMES = {"العربية", "English", "Français", "Español", "Türkçe", "Bahasa Indonesia", "اردو", "Deutsch",
            "Русский", "हिन्दी", "বাংলা", "Bahasa Melayu"};

    private Lang() {
    }

    private static String norm(String l) {
        if (l == null) return "";
        l = l.toLowerCase(Locale.ROOT);
        return l.equals("in") ? "id" : l;
    }

    static boolean supported(String code) {
        for (String c : CODES) if (c.equals(code)) return true;
        return false;
    }

    /** First of the system's preferred languages that the app has, else English. */
    static String system() {
        LocaleList ll = Resources.getSystem().getConfiguration().getLocales();
        for (int i = 0; i < ll.size(); i++) {
            String l = norm(ll.get(i).getLanguage());
            if (supported(l)) return l;
        }
        return "en";
    }

    /** The saved choice: SYSTEM or a code. */
    static String pref(Context c) {
        String l = Config.p(c).getString("lang", SYSTEM);
        return supported(l) ? l : SYSTEM;
    }

    /** The language in use (never SYSTEM). */
    static String resolve(Context c) {
        String l = pref(c);
        return l.equals(SYSTEM) ? system() : l;
    }

    static Locale locale(String code) { return Locale.forLanguageTag(code); }

    /** Arabic and Urdu are written right to left. */
    static boolean rtl(String code) { return code.equals("ar") || code.equals("ur"); }

    static String nativeName(String code) {
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) return NAMES[i];
        return code;
    }

    /** A Context whose resources use the app's language. */
    static Context wrap(Context base) {
        Locale loc = locale(resolve(base));
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(loc);
        cfg.setLayoutDirection(loc);
        return base.createConfigurationContext(cfg);
    }

    /** One string in the app's language from any Context. */
    static String str(Context c, int id) { return wrap(c).getString(id); }

    private static java.util.Map<String, String> makkahNames;

    /** The built-in name of Makkah in each of the app's languages, by code. Read once from the resources. */
    static synchronized java.util.Map<String, String> makkahNames(Context c) {
        if (makkahNames == null) {
            java.util.Map<String, String> m = new java.util.HashMap<>();
            Configuration base = c.getResources().getConfiguration();
            for (String code : CODES) {
                Configuration cfg = new Configuration(base);
                cfg.setLocale(locale(code));
                m.put(code, c.createConfigurationContext(cfg).getString(R.string.makkah));
            }
            makkahNames = m;
        }
        return makkahNames;
    }
}
