package io.github.sakinah.screensaver;

import android.content.Context;
import android.graphics.Typeface;

import java.io.File;

/** Bundled open-licensed fonts (SIL OFL), the system font, or a font file the user pushed to the app's files dir. */
final class Fonts {
    /** key, English label, Arabic label. */
    static final String[][] CHOICES = {
            {"plex", "IBM Plex Sans Arabic", "آي بي إم بلكس عربي"},
            {"tajawal", "Tajawal", "تجوال"},
            {"kufi", "Noto Kufi Arabic", "نوتو كوفي عربي"},
            {"system", "System default", "خط النظام"},
            {"custom", "My own font (fonts/custom.ttf or .otf)", "خطي الخاص (fonts/custom.ttf أو .otf)"},
    };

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
