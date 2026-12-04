package io.github.pridmy.sakinah;

import android.content.Context;
import android.graphics.Typeface;

import java.io.File;

/** Bundled open-licensed fonts (SIL OFL), the system font, or a font file the user pushed to the app's files dir. */
final class Fonts {
    /** The choices in the font list; "system" and "custom" are labelled by string resources, the others are font names. */
    static final String[] CHOICES = {"plex", "tajawal", "kufi", "system", "custom"};

    /** The name of a choice in the font list. */
    static String label(Context c, String key) {
        switch (key) {
            case "plex": return "IBM Plex Sans Arabic";
            case "tajawal": return "Tajawal";
            case "kufi": return "Noto Kufi Arabic";
            case "system": return c.getString(R.string.font_system);
            case "custom": return c.getString(R.string.font_custom);
            default: return key;
        }
    }

    private Fonts() {
    }

    /** The folder for a user's own font: Android/data/<package>/files/fonts/. */
    static File customDir(Context c) {
        File base = c.getExternalFilesDir(null);
        return base == null ? null : new File(base, "fonts");
    }

    static File customFile(Context c) {
        File d = customDir(c);
        if (d == null) return null;
        File ttf = new File(d, "custom.ttf"), otf = new File(d, "custom.otf");
        return ttf.isFile() ? ttf : otf.isFile() ? otf : null;
    }

    /**
     * The fonts for the screensaver in one language: {light, regular, light for the Arabic dhikr}. A bundled font that
     * lacks the letters of the language is swapped for one that has them, so nothing shows as an empty box:
     * Plex and Tajawal have no Turkish letters (ğ İ ş), Tajawal has no Urdu letters, and no bundled font has Cyrillic,
     * Devanagari or Bengali, so those languages use the system font. The dhikr is always set in the chosen bundled font.
     */
    static Typeface[] loadFor(Context c, String key, String lang) {
        String ui = key;
        boolean bundled = key.equals("plex") || key.equals("tajawal") || key.equals("kufi");
        if (bundled) {
            if (lang.equals("ru") || lang.equals("hi") || lang.equals("bn")) ui = "system";
            else if (lang.equals("tr") && !key.equals("kufi")) ui = "kufi";
            else if (lang.equals("ur") && key.equals("tajawal")) ui = "plex";
        }
        Typeface[] u = load(c, ui);
        Typeface[] a = ui.equals(key) ? u : load(c, key);
        return new Typeface[]{u[0], u[1], a[0]};
    }

    /** {light, regular}; never null, falls back to the system font when a choice is unavailable. */
    static Typeface[] load(Context c, String key) {
        try {
            switch (key) {
                case "tajawal":
                    return new Typeface[]{c.getResources().getFont(R.font.tajawal_light), c.getResources().getFont(R.font.tajawal_regular)};
                case "kufi": {
                    Typeface light = variable(c, R.raw.notokufi_var, 300);
                    Typeface reg = variable(c, R.raw.notokufi_var, 400);
                    if (light != null && reg != null) return new Typeface[]{light, reg};
                    break;
                }
                case "custom": {
                    File f = customFile(c);
                    if (f != null) {
                        Typeface t = Typeface.createFromFile(f);
                        return new Typeface[]{t, t};
                    }
                    break;
                }
                case "system":
                    return new Typeface[]{Typeface.create("sans-serif-light", Typeface.NORMAL), Typeface.create("sans-serif", Typeface.NORMAL)};
                default:
                    return new Typeface[]{c.getResources().getFont(R.font.plex_light), c.getResources().getFont(R.font.plex_regular)};
            }
        } catch (Throwable ignored) {
            // fall through to the system font
        }
        return new Typeface[]{Typeface.create("sans-serif-light", Typeface.NORMAL), Typeface.create("sans-serif", Typeface.NORMAL)};
    }

    /** One weight of a variable font through the raw resource (Android 8+). */
    private static Typeface variable(Context c, int res, int weight) {
        try {
            File out = new File(c.getCacheDir(), "kufi.ttf");
            if (!out.isFile()) {
                try (java.io.InputStream in = c.getResources().openRawResource(res);
                     java.io.FileOutputStream o = new java.io.FileOutputStream(out)) {
                    byte[] b = new byte[16384];
                    int n;
                    while ((n = in.read(b)) > 0) o.write(b, 0, n);
                }
            }
            return new Typeface.Builder(out).setFontVariationSettings("'wght' " + weight).build();
        } catch (Throwable t) {
            return null;
        }
    }
}
