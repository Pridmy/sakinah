package io.github.sakinah.screensaver;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/** Prayer times (Aladhan) and weather (Open-Meteo) for the configured place, cached on disk for offline use. */
final class Data {
    static final String[] KEYS = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};

    private final Context ctx;
    private final SharedPreferences prefs;

    Data(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        prefs = this.ctx.getSharedPreferences("sakinah_cache", Context.MODE_PRIVATE);
    }

    /** The timezone is the device's own. */
    static TimeZone tz() { return TimeZone.getDefault(); }

    static Calendar now() { return Calendar.getInstance(tz(), Locale.US); }

    // ---------- prayer times ----------
    private String tag() {
        return Config.place(ctx).key() + "-m" + Config.method(ctx);
    }

    private File monthFile(int year, int month) {
        return new File(ctx.getFilesDir(), String.format(Locale.US, "aladhan-%s-%04d-%02d.json", tag(), year, month));
    }

    /** Fetches the month of {@code c} if it is not cached yet. Network; call off the main thread. */
    void ensureMonth(Calendar c) {
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH) + 1;
        File f = monthFile(y, m);
        if (f.exists() && f.length() > 1000) return;
        Config.Place p = Config.place(ctx);
        int method = Config.method(ctx);
        String url = String.format(Locale.US,
                "https://api.aladhan.com/v1/calendar/%d/%d?latitude=%.4f&longitude=%.4f&method=%d&calendarMethod=%s&timezonestring=%s",
                y, m, p.lat, p.lon, method, method == 4 ? "HJCoSA" : "UAQ", Net.enc(tz().getID()));
        try {
            String body = Net.get(url);
            JSONObject o = new JSONObject(body);
            if (o.optInt("code") != 200 || o.getJSONArray("data").length() < 28) return;
            File tmp = new File(f.getPath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) { out.write(body.getBytes(StandardCharsets.UTF_8)); }
            tmp.renameTo(f);
            prune(f);
        } catch (Exception ignored) { }
    }

    /** Drops cached months of another place or method, and months of the past. */
    private void prune(File keep) {
        File[] all = ctx.getFilesDir().listFiles();
        if (all == null) return;
        String keepPrefix = "aladhan-" + tag() + "-";
        for (File f : all) {
            if (f.getName().startsWith("aladhan-") && !f.getName().startsWith(keepPrefix)) f.delete();
        }
    }

    JSONObject day(Calendar c) {
        File f = monthFile(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1);
        if (!f.exists()) return null;
        try {
            JSONArray arr = new JSONObject(read(f)).getJSONArray("data");
            String want = String.format(Locale.US, "%02d-%02d-%04d",
                    c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject d = arr.getJSONObject(i);
                if (want.equals(d.getJSONObject("date").getJSONObject("gregorian").optString("date"))) return d;
            }
        } catch (Exception ignored) { }
        return null;
    }

    /** Minutes after midnight for the five prayers of that day, or null when not cached. */
    int[] times(Calendar c) {
        JSONObject d = day(c);
        if (d == null) return null;
        try {
            JSONObject t = d.getJSONObject("timings");
            int[] r = new int[5];
            for (int i = 0; i < 5; i++) {
                String s = t.getString(KEYS[i]).trim();
                r[i] = Integer.parseInt(s.substring(0, 2)) * 60 + Integer.parseInt(s.substring(3, 5));
            }
            return r;
        } catch (Exception e) { return null; }
    }

    /** {day, month, year} of the Hijri date from Aladhan, or null. */
    int[] hijri(Calendar c) {
        JSONObject d = day(c);
        if (d == null) return null;
        try {
            JSONObject h = d.getJSONObject("date").getJSONObject("hijri");
            return new int[]{Integer.parseInt(h.getString("day")), h.getJSONObject("month").getInt("number"),
                    Integer.parseInt(h.getString("year"))};
        } catch (Exception e) { return null; }
    }

    // ---------- weather ----------
    private boolean sameWeatherPlace() { return Config.place(ctx).key().equals(prefs.getString("w_key", "")); }
    long weatherAge() { return sameWeatherPlace() ? System.currentTimeMillis() - prefs.getLong("w_at", 0) : Long.MAX_VALUE; }
    boolean hasWeather() { return prefs.contains("w_temp") && sameWeatherPlace(); }
    float temp() { return prefs.getFloat("w_temp", 0); }
    int code() { return prefs.getInt("w_code", -1); }
    boolean isDay() { return prefs.getBoolean("w_day", true); }
    float max() { return prefs.getFloat("w_max", Float.NaN); }
    float min() { return prefs.getFloat("w_min", Float.NaN); }

    void fetchWeather() {
        Config.Place p = Config.place(ctx);
        String url = String.format(Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,is_day&daily=temperature_2m_max,temperature_2m_min&timezone=%s&forecast_days=1",
                p.lat, p.lon, Net.enc(tz().getID()));
        try {
            JSONObject o = new JSONObject(Net.get(url));
            JSONObject cur = o.getJSONObject("current");
            JSONObject daily = o.getJSONObject("daily");
            prefs.edit()
                    .putString("w_key", p.key())
                    .putFloat("w_temp", (float) cur.getDouble("temperature_2m"))
                    .putInt("w_code", cur.getInt("weather_code"))
                    .putBoolean("w_day", cur.optInt("is_day", 1) == 1)
                    .putFloat("w_max", (float) daily.getJSONArray("temperature_2m_max").getDouble(0))
                    .putFloat("w_min", (float) daily.getJSONArray("temperature_2m_min").getDouble(0))
                    .putLong("w_at", System.currentTimeMillis())
                    .apply();
        } catch (Exception ignored) { }
    }

    private static String read(File f) throws Exception {
        try (FileInputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            return bo.toString("UTF-8");
        }
    }
}
