package io.github.pridmy.sakinah;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Settings screen, remote-friendly (every row is focusable and opens a list or toggles). Also the app's launcher entry. */
public class SettingsActivity extends Activity {
    private static final int GOLD = 0xFFE8C77A;
    private static final int REQ_LOCATION = 7;
    private static final String ADB_CMD = "adb shell settings put secure screensaver_components io.github.pridmy.sakinah/.SakinahDream";

    private String lang;
    private LinearLayout list;
    private final List<Runnable> updaters = new ArrayList<>();

    /** Every string of this screen follows the language chosen in the app, not the system one (see Lang.wrap). */
    @Override protected void attachBaseContext(Context base) { super.attachBaseContext(Lang.wrap(base)); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        lang = Config.lang(this);
        build();
        if (!Config.p(this).getBoolean("first_run_done", false)) firstRun();
        else if (Config.autoLocation(this)) refreshAutoInBackground(false);
    }

    /** Aligns a text to the start of the screen's direction even when the text itself is in another script. */
    private static TextView start(TextView t) {
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return t;
    }

    private int dp(float v) { return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics())); }

    // ---------- ui ----------
    private void build() {
        updaters.clear();
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0D12);
        scroll.setLayoutDirection(Lang.rtl(lang) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        scroll.setFillViewport(true);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(120), dp(36), dp(120), dp(36));
        scroll.addView(list);
        setContentView(scroll);

        TextView title = start(new TextView(this));
        title.setText(getString(R.string.app_name));
        title.setTextColor(GOLD);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        list.addView(title);
        TextView sub = start(new TextView(this));
        sub.setText(getString(R.string.subtitle));
        sub.setTextColor(0x99FFFFFF);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sub.setPadding(0, 0, 0, dp(14));
        list.addView(sub);

        section(getString(R.string.sec_location));
        row(getString(R.string.row_city), () -> {
            if (Config.autoLocation(this)) return getString(R.string.auto) + " · " + Config.place(this).name;
            return Config.place(this).name;
        }, this::chooseCity);
        row(getString(R.string.row_detected), () -> {
            String n = Config.p(this).getString("a_name", null);
            if (n == null) return getString(R.string.not_detected);
            String src = Locator.source(this);
            String how = "gps".equals(src) ? getString(R.string.src_device) : getString(R.string.src_ip);
            return n + " · " + how + " · " + getString(R.string.press_refresh);
        }, () -> {
            Config.setAuto(this);
            ensureLocationPermissionThenDetect();
            refreshRows();
        });

        section(getString(R.string.sec_prayer));
        row(getString(R.string.row_method), () -> Config.methodName(this, Config.method(this)), this::chooseMethod);

        section(getString(R.string.sec_appearance));
        row(getString(R.string.row_language), () -> Lang.pref(this).equals(Lang.SYSTEM) ? getString(R.string.lang_system) : Lang.nativeName(lang), this::chooseLanguage);
        row(getString(R.string.row_font), () -> {
            return Fonts.label(this, Config.font(this));
        }, this::chooseFont);

        section(getString(R.string.sec_show));
        toggle(getString(R.string.t_clock), "show_clock");
        toggle(getString(R.string.t_hijri), "show_hijri");
        toggle(getString(R.string.t_greg), "show_greg");
        toggle(getString(R.string.t_adhkar), "show_azkar");
        toggle(getString(R.string.t_prayers), "show_prayers");
        toggle(getString(R.string.t_weather), "show_weather");

        section(getString(R.string.sec_try));
        row(getString(R.string.row_preview), () -> getString(R.string.preview_hint),
                () -> startActivity(new Intent(this, PreviewActivity.class)));
        row(getString(R.string.row_set), () -> getString(R.string.set_hint),
                this::setAsScreensaver);

        TextView foot = start(new TextView(this));
        foot.setText(getString(R.string.footer));
        foot.setTextColor(0x66FFFFFF);
        foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        foot.setPadding(0, dp(18), 0, 0);
        list.addView(foot);
        refreshRows();
    }

    private void section(String s) {
        TextView v = start(new TextView(this));
        v.setText(s);
        v.setTextColor(GOLD);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        v.setPadding(dp(8), dp(18), dp(8), dp(4));
        list.addView(v);
    }

    private interface Str { String get(); }

    private LinearLayout row(String label, Str value, Runnable onClick) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setFocusable(true);
        r.setClickable(true);
        r.setPadding(dp(18), dp(10), dp(18), dp(10));
        StateListDrawable bg = new StateListDrawable();
        GradientDrawable focused = new GradientDrawable();
        focused.setCornerRadius(dp(12));
        focused.setColor(0x33FFFFFF);
        focused.setStroke(dp(2), GOLD);
        GradientDrawable normal = new GradientDrawable();
        normal.setCornerRadius(dp(12));
        normal.setColor(0x0DFFFFFF);
        bg.addState(new int[]{android.R.attr.state_focused}, focused);
        bg.addState(new int[]{}, normal);
        r.setBackground(bg);
        TextView l = start(new TextView(this));
        l.setText(label);
        l.setTextColor(Color.WHITE);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        TextView v = start(new TextView(this));
        v.setTextColor(0xB3FFFFFF);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        r.addView(l);
        r.addView(v);
        r.setOnClickListener(x -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        list.addView(r, lp);
        updaters.add(() -> v.setText(value.get()));
        return r;
    }

    private void toggle(String label, String key) {
        row(label, () -> Config.flag(this, key) ? getString(R.string.on) : getString(R.string.off), () -> {
            Config.p(this).edit().putBoolean(key, !Config.flag(this, key)).apply();
            refreshRows();
        });
    }

    private void refreshRows() { for (Runnable r : updaters) r.run(); }

    private AlertDialog.Builder dialog(String title) {
        return new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle(title);
    }

    // ---------- location ----------
    private void chooseCity() {
        String[] items = {getString(R.string.city_auto), getString(R.string.city_search),
                getString(R.string.city_coords)};
        dialog(getString(R.string.row_city)).setItems(items, (d, i) -> {
            if (i == 0) {
                Config.setAuto(this);
                ensureLocationPermissionThenDetect();
            } else if (i == 1) searchDialog();
            else coordsDialog();
            refreshRows();
        }).show();
    }

    private void searchDialog() {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(getString(R.string.hint_city));
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0x66FFFFFF);
        dialog(getString(R.string.dlg_search)).setView(e)
                .setPositiveButton(getString(R.string.btn_search), (d, w) -> runSearch(e.getText().toString().trim()))
                .setNegativeButton(getString(R.string.btn_cancel), null).show();
    }

    private void runSearch(String q) {
        if (q.isEmpty()) return;
        Toast.makeText(this, getString(R.string.toast_searching), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<Locator.City> res = null;
            try { res = Locator.search(this, q, 10); } catch (Exception ignored) { }
            final List<Locator.City> found = res;
            runOnUiThread(() -> {
                if (found == null) { Toast.makeText(this, getString(R.string.toast_offline), Toast.LENGTH_LONG).show(); return; }
                if (found.isEmpty()) { Toast.makeText(this, getString(R.string.toast_none), Toast.LENGTH_LONG).show(); return; }
                String[] names = new String[found.size()];
                for (int i = 0; i < names.length; i++) names[i] = found.get(i).toString();
                dialog(getString(R.string.dlg_pick)).setItems(names, (d, i) -> {
                    Locator.City c = found.get(i);
                    Config.setManual(this, c.lat, c.lon, c.name);
                    Toast.makeText(this, c.name, Toast.LENGTH_SHORT).show();
                    refreshRows();
                }).show();
            });
        }).start();
    }

    private void coordsDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = field(getString(R.string.hint_name), InputType.TYPE_CLASS_TEXT);
        EditText lat = field(getString(R.string.hint_lat), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText lon = field(getString(R.string.hint_lon), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        box.addView(name);
        box.addView(lat);
        box.addView(lon);
        dialog(getString(R.string.dlg_coords)).setView(box)
                .setPositiveButton(getString(R.string.btn_save), (d, w) -> {
                    try {
                        double la = Double.parseDouble(lat.getText().toString().trim()), lo = Double.parseDouble(lon.getText().toString().trim());
                        if (la < -90 || la > 90 || lo < -180 || lo > 180) throw new NumberFormatException();
                        String n = name.getText().toString().trim();
                        Config.setManual(this, la, lo, n.isEmpty() ? String.format(Locale.US, "%.2f, %.2f", la, lo) : n);
                        refreshRows();
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, getString(R.string.toast_bad_coords), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(getString(R.string.btn_cancel), null).show();
    }

    private EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(type);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0x66FFFFFF);
        return e;
    }

    private void ensureLocationPermissionThenDetect() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_NETWORK)) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
        } else {
            refreshAutoInBackground(true);
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_LOCATION) refreshAutoInBackground(true); // granted or not: the IP is the fallback
    }

    private void refreshAutoInBackground(boolean force) {
        if (force) Toast.makeText(this, getString(R.string.toast_detecting), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Config.Place p = force ? Locator.detect(this) : null;
            if (!force) Locator.refreshAutoIfStale(this);
            runOnUiThread(() -> {
                if (force && p == null) Toast.makeText(this, getString(R.string.toast_detect_failed), Toast.LENGTH_LONG).show();
                refreshRows();
            });
        }).start();
    }

    // ---------- other choices ----------
    private void chooseMethod() {
        String[] names = new String[Config.METHODS.length];
        int cur = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = (String) Config.METHODS[i][lang.equals("ar") ? 2 : 1];
            if ((Integer) Config.METHODS[i][0] == Config.method(this)) cur = i;
        }
        dialog(getString(R.string.row_method)).setSingleChoiceItems(names, cur, (d, i) -> {
            Config.p(this).edit().putInt("method", (Integer) Config.METHODS[i][0]).apply();
            d.dismiss();
            refreshRows();
        }).show();
    }

    private void chooseLanguage() {
        String[] names = new String[Lang.CODES.length + 1];
        names[0] = getString(R.string.lang_system);
        System.arraycopy(Lang.NAMES, 0, names, 1, Lang.CODES.length);
        String pref = Lang.pref(this);
        int cur = 0;
        for (int i = 0; i < Lang.CODES.length; i++) if (Lang.CODES[i].equals(pref)) cur = i + 1;
        dialog(getString(R.string.row_language)).setSingleChoiceItems(names, cur, (d, i) -> {
            Config.p(this).edit().putString("lang", i == 0 ? Lang.SYSTEM : Lang.CODES[i - 1]).apply();
            d.dismiss();
            recreate();
        }).show();
    }

    private void chooseFont() {
        String[] names = new String[Fonts.CHOICES.length];
        int cur = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = Fonts.label(this, Fonts.CHOICES[i]);
            if (Fonts.CHOICES[i].equals(Config.font(this))) cur = i;
        }
        dialog(getString(R.string.row_font)).setSingleChoiceItems(names, cur, (d, i) -> {
            String key = Fonts.CHOICES[i];
            if (key.equals("custom") && Fonts.customFile(this) == null) {
                java.io.File dir = Fonts.customDir(this);
                String where = dir == null ? "Android/data/" + getPackageName() + "/files/fonts/custom.ttf" : dir.getPath() + "/custom.ttf";
                Toast.makeText(this, getString(R.string.toast_font_missing, where), Toast.LENGTH_LONG).show();
                return;
            }
            Config.p(this).edit().putString("font", key).apply();
            d.dismiss();
            refreshRows();
        }).show();
    }

    private void setAsScreensaver() {
        try {
            startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
        } catch (Exception e) {
            dialog(getString(R.string.dlg_set_title))
                    .setMessage(getString(R.string.dlg_set_msg, ADB_CMD))
                    .setPositiveButton(getString(R.string.btn_ok), null).show();
        }
    }

    // ---------- first run ----------
    private void firstRun() {
        Config.p(this).edit().putBoolean("first_run_done", true).apply();
        String[] items = {getString(R.string.first_auto),
                getString(R.string.city_search), getString(R.string.first_makkah)};
        dialog(getString(R.string.first_title)).setItems(items, (d, i) -> {
            if (i == 0) { Config.setAuto(this); ensureLocationPermissionThenDetect(); }
            else if (i == 1) searchDialog();
            else Config.setManual(this, Config.MAKKAH_LAT, Config.MAKKAH_LON, getString(R.string.makkah));
            refreshRows();
        }).setOnCancelListener(d -> {
            Config.setManual(this, Config.MAKKAH_LAT, Config.MAKKAH_LON, getString(R.string.makkah));
            refreshRows();
        }).show();
    }
}
