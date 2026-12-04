package io.github.pridmy.sakinah;

import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Where the TV is. "Auto" tries Android's network location (coarse permission) and falls back to IP geolocation
 * (ipwho.is, HTTPS, no key), then looks up the local name of the city with Open-Meteo geocoding. The result is cached
 * and refreshed at most once a day. City search uses Open-Meteo geocoding. All methods here block: call off the main thread.
 */
final class Locator {
    static final long DAY = 24L * 3600_000;

    /** A city search result. */
    static final class City {
        final String name, detail;
        final double lat, lon;
        City(String name, String detail, double lat, double lon) { this.name = name; this.detail = detail; this.lat = lat; this.lon = lon; }
        @Override public String toString() { return detail.isEmpty() ? name : name + " · " + detail; }
    }

    private Locator() {
    }

    /** Refreshes the automatic location when Auto mode is on and the cache is older than a day (retries hourly after a failure). */
    static void refreshAutoIfStale(Context c) {
        if (!Config.autoLocation(c)) return;
        long now = System.currentTimeMillis();
        long at = Config.p(c).getLong("a_at", 0), tried = Config.p(c).getLong("a_try", 0);
        if (at != 0 && now - at < DAY) return;
        if (now - tried < 3600_000L && at != 0) return;
        detect(c);
    }

    /** Detects now, ignoring the cache. Returns the saved place, or null if nothing could be found. */
    static Config.Place detect(Context c) {
        Config.p(c).edit().putLong("a_try", System.currentTimeMillis()).apply();
        double lat = Double.NaN, lon = Double.NaN;
        String name = null, source = "";
        try {
            Location l = networkLocation(c);
            if (l != null) {
                lat = l.getLatitude();
                lon = l.getLongitude();
                source = "gps";
                name = geocoderName(c, lat, lon);
            }
        } catch (Throwable ignored) {
            // no location provider on this TV; use the IP
        }
        if (Double.isNaN(lat)) {
            try {
                JSONObject o = new JSONObject(Net.get("https://ipwho.is/?fields=success,city,region,country,latitude,longitude"));
                if (o.optBoolean("success", false)) {
                    lat = o.getDouble("latitude");
                    lon = o.getDouble("longitude");
                    name = o.optString("city", "");
                    if (name.isEmpty()) name = o.optString("region", o.optString("country", ""));
                    source = "ip";
                }
            } catch (Throwable ignored) {
                // offline
            }
        }
        if (Double.isNaN(lat)) return null;
        // Local-language name (and a sanity check) from Open-Meteo geocoding.
        if (name != null && !name.isEmpty()) {
            try {
                String q = name == null ? "" : name;
                if (!q.isEmpty()) {
                    for (City city : search(c, q, 5)) {
                        if (Math.abs(city.lat - lat) < 1.0 && Math.abs(city.lon - lon) < 1.0) { name = city.name; break; }
                    }
                }
            } catch (Throwable ignored) {
                // keep the name as it is
            }
        }
        if (name == null || name.isEmpty()) name = String.format(Locale.US, "%.2f, %.2f", lat, lon);
        Config.saveAuto(c, lat, lon, name);
        Config.p(c).edit().putString("a_source", source).apply();
        return Config.place(c);
    }

    private static Location networkLocation(Context c) {
        if (c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null;
        LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null || !lm.getAllProviders().contains(LocationManager.NETWORK_PROVIDER)) return null;
        return lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
    }

    private static String geocoderName(Context c, double lat, double lon) {
        try {
            if (!Geocoder.isPresent()) return null;
            List<Address> a = new Geocoder(c, Lang.locale(Config.lang(c))).getFromLocation(lat, lon, 1);
            if (a != null && !a.isEmpty()) {
                String n = a.get(0).getLocality();
                if (n == null) n = a.get(0).getSubAdminArea();
                if (n == null) n = a.get(0).getAdminArea();
                return n;
            }
        } catch (Throwable ignored) {
            // no geocoder backend
        }
        return null;
    }

    /** How the last automatic detection was made: "gps", "ip" or "". */
    static String source(Context c) { return Config.p(c).getString("a_source", ""); }

    static List<City> search(Context c, String query, int count) throws Exception {
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + Net.enc(query) + "&count=" + count
                + "&language=" + Config.lang(c) + "&format=json";
        JSONObject o = new JSONObject(Net.get(url));
        JSONArray r = o.optJSONArray("results");
        List<City> out = new ArrayList<>();
        if (r == null) return out;
        for (int i = 0; i < r.length(); i++) {
            JSONObject x = r.getJSONObject(i);
            String detail = x.optString("admin1", "");
            String country = x.optString("country", "");
            if (!country.isEmpty()) detail = detail.isEmpty() ? country : detail + (Lang.rtl(Config.lang(c)) ? "، " : ", ") + country;
            out.add(new City(x.getString("name"), detail, x.getDouble("latitude"), x.getDouble("longitude")));
        }
        return out;
    }
}
