package io.github.sakinah.screensaver;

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
    private static final String ADB_CMD = "adb shell settings put secure screensaver_components io.github.sakinah.screensaver/.SakinahDream";

    private boolean ar;
    private LinearLayout list;
    private final List<Runnable> updaters = new ArrayList<>();

    private String t(String arabic, String english) { return ar ? arabic : english; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ar = Config.ar(this);
        build();
        if (!Config.p(this).getBoolean("first_run_done", false)) firstRun();
        else if (Config.autoLocation(this)) refreshAutoInBackground(false);
    }

    private int dp(float v) { return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics())); }

    // ---------- ui ----------
    private void build() {
        updaters.clear();
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF0B0D12);
        scroll.setLayoutDirection(ar ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        scroll.setFillViewport(true);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(120), dp(36), dp(120), dp(36));
        scroll.addView(list);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText(t("سكينة", "Sakinah"));
        title.setTextColor(GOLD);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        list.addView(title);
        TextView sub = new TextView(this);
        sub.setText(t("إعدادات شاشة التوقف", "Screensaver settings"));
        sub.setTextColor(0x99FFFFFF);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sub.setPadding(0, 0, 0, dp(14));
        list.addView(sub);

        section(t("الموقع", "Location"));
        row(t("المدينة", "City"), () -> {
            if (Config.autoLocation(this)) return t("تلقائي", "Auto") + " · " + Config.place(this).name;
            return Config.place(this).name;
        }, this::chooseCity);
        row(t("الموقع المكتشف", "Detected location"), () -> {
            String n = Config.p(this).getString("a_name", null);
            if (n == null) return t("لم يُكتشف بعد · اضغط للكشف الآن", "Not detected yet · press to detect now");
            String src = Locator.source(this);
            String how = "gps".equals(src) ? t("موقع الجهاز", "device location") : t("حسب عنوان الإنترنت (IP)", "from the internet address (IP)");
            return n + " · " + how + " · " + t("اضغط للتحديث", "press to refresh");
        }, () -> {
            Config.setAuto(this);
            ensureLocationPermissionThenDetect();
            refreshRows();
        });

        section(t("مواقيت الصلاة", "Prayer times"));
        row(t("طريقة الحساب", "Calculation method"), () -> Config.methodName(this, Config.method(this)), this::chooseMethod);

        section(t("المظهر", "Appearance"));
        row(t("اللغة", "Language"), () -> ar ? "العربية" : "English", this::chooseLanguage);
        row(t("الخط", "Font"), () -> {
            String f = Config.font(this);
            for (String[] c : Fonts.CHOICES) if (c[0].equals(f)) return c[ar ? 2 : 1];
            return f;
        }, this::chooseFont);

        section(t("ما يظهر على الشاشة", "What to show"));
        toggle(t("الساعة", "Clock"), "show_clock");
        toggle(t("التاريخ الهجري", "Hijri date"), "show_hijri");
        toggle(t("التاريخ الميلادي", "Gregorian date"), "show_greg");
        toggle(t("الأذكار", "Adhkar"), "show_azkar");
        toggle(t("مواقيت الصلاة والعد التنازلي", "Prayer times and countdown"), "show_prayers");
        toggle(t("الطقس", "Weather"), "show_weather");

        section(t("تجربة", "Try it"));
        row(t("معاينة شاشة التوقف", "Preview the screensaver"), () -> t("اضغط أي زر للخروج", "press any button to exit"),
                () -> startActivity(new Intent(this, PreviewActivity.class)));
        row(t("تعيين سكينة كشاشة توقف", "Set Sakinah as the screensaver"), () -> t("يفتح إعدادات شاشة التوقف", "opens the system screensaver settings"),
                this::setAsScreensaver);

        TextView foot = new TextView(this);
        foot.setText(t("المصادر: Aladhan (مواقيت الصلاة) · Open-Meteo (الطقس والبحث عن المدن) · ipwho.is (الموقع من عنوان IP)",
                "Data: Aladhan (prayer times) · Open-Meteo (weather, city search) · ipwho.is (IP location)"));
        foot.setTextColor(0x66FFFFFF);
        foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        foot.setPadding(0, dp(18), 0, 0);
        list.addView(foot);
        refreshRows();
    }

    private void section(String s) {
        TextView v = new TextView(this);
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
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextColor(Color.WHITE);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        TextView v = new TextView(this);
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
        row(label, () -> Config.flag(this, key) ? t("مفعّل", "On") : t("متوقف", "Off"), () -> {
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
        String[] items = {t("تلقائي (موصى به)", "Automatic (recommended)"), t("البحث عن مدينة…", "Search for a city…"),
                t("إدخال خط العرض والطول…", "Enter latitude / longitude…")};
        dialog(t("المدينة", "City")).setItems(items, (d, i) -> {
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
        e.setHint(t("اسم المدينة", "City name"));
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0x66FFFFFF);
        dialog(t("البحث عن مدينة", "Search for a city")).setView(e)
                .setPositiveButton(t("بحث", "Search"), (d, w) -> runSearch(e.getText().toString().trim()))
                .setNegativeButton(t("إلغاء", "Cancel"), null).show();
    }

    private void runSearch(String q) {
        if (q.isEmpty()) return;
        Toast.makeText(this, t("جارٍ البحث…", "Searching…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<Locator.City> res = null;
            try { res = Locator.search(this, q, 10); } catch (Exception ignored) { }
            final List<Locator.City> found = res;
            runOnUiThread(() -> {
                if (found == null) { Toast.makeText(this, t("تعذّر الاتصال بالإنترنت", "Could not reach the internet"), Toast.LENGTH_LONG).show(); return; }
                if (found.isEmpty()) { Toast.makeText(this, t("لا نتائج", "No results"), Toast.LENGTH_LONG).show(); return; }
                String[] names = new String[found.size()];
                for (int i = 0; i < names.length; i++) names[i] = found.get(i).toString();
                dialog(t("اختر المدينة", "Pick the city")).setItems(names, (d, i) -> {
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
        EditText name = field(t("الاسم (اختياري)", "Name (optional)"), InputType.TYPE_CLASS_TEXT);
        EditText lat = field(t("خط العرض، مثل 21.4225", "Latitude, e.g. 21.4225"), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText lon = field(t("خط الطول، مثل 39.8262", "Longitude, e.g. 39.8262"), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        box.addView(name);
        box.addView(lat);
        box.addView(lon);
        dialog(t("إحداثيات", "Coordinates")).setView(box)
                .setPositiveButton(t("حفظ", "Save"), (d, w) -> {
                    try {
                        double la = Double.parseDouble(lat.getText().toString().trim()), lo = Double.parseDouble(lon.getText().toString().trim());
                        if (la < -90 || la > 90 || lo < -180 || lo > 180) throw new NumberFormatException();
                        String n = name.getText().toString().trim();
                        Config.setManual(this, la, lo, n.isEmpty() ? String.format(Locale.US, "%.2f, %.2f", la, lo) : n);
                        refreshRows();
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, t("إحداثيات غير صحيحة", "Invalid coordinates"), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(t("إلغاء", "Cancel"), null).show();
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
        if (force) Toast.makeText(this, t("جارٍ تحديد الموقع…", "Detecting location…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Config.Place p = force ? Locator.detect(this) : null;
            if (!force) Locator.refreshAutoIfStale(this);
            runOnUiThread(() -> {
                if (force && p == null) Toast.makeText(this, t("تعذّر تحديد الموقع، تم استخدام مكة المكرمة", "Could not detect the location; using Makkah"), Toast.LENGTH_LONG).show();
                refreshRows();
            });
        }).start();
    }

    // ---------- other choices ----------
    private void chooseMethod() {
        String[] names = new String[Config.METHODS.length];
        int cur = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = (String) Config.METHODS[i][ar ? 2 : 1];
            if ((Integer) Config.METHODS[i][0] == Config.method(this)) cur = i;
        }
        dialog(t("طريقة الحساب", "Calculation method")).setSingleChoiceItems(names, cur, (d, i) -> {
            Config.p(this).edit().putInt("method", (Integer) Config.METHODS[i][0]).apply();
            d.dismiss();
            refreshRows();
        }).show();
    }

    private void chooseLanguage() {
        String[] names = {"العربية", "English"};
        dialog(t("اللغة", "Language")).setSingleChoiceItems(names, ar ? 0 : 1, (d, i) -> {
            Config.p(this).edit().putString("lang", i == 0 ? "ar" : "en").apply();
            d.dismiss();
            recreate();
        }).show();
    }

    private void chooseFont() {
        String[] names = new String[Fonts.CHOICES.length];
        int cur = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = Fonts.CHOICES[i][ar ? 2 : 1];
            if (Fonts.CHOICES[i][0].equals(Config.font(this))) cur = i;
        }
        dialog(t("الخط", "Font")).setSingleChoiceItems(names, cur, (d, i) -> {
            String key = Fonts.CHOICES[i][0];
            if (key.equals("custom") && Fonts.customFile(this) == null) {
                java.io.File dir = Fonts.customDir(this);
                Toast.makeText(this, t("لم يُعثر على الخط. ضع الملف هنا: ", "Font file not found. Put it here: ")
                        + (dir == null ? "Android/data/" + getPackageName() + "/files/fonts/custom.ttf" : dir.getPath() + "/custom.ttf"), Toast.LENGTH_LONG).show();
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
            dialog(t("تعيين شاشة التوقف", "Set the screensaver"))
                    .setMessage(t("هذا الجهاز يخفي إعداد شاشة التوقف. من الحاسوب نفّذ:\n\n", "This device hides the screensaver setting. From a computer run:\n\n") + ADB_CMD)
                    .setPositiveButton("OK", null).show();
        }
    }

    // ---------- first run ----------
    private void firstRun() {
        Config.p(this).edit().putBoolean("first_run_done", true).apply();
        String[] items = {t("تحديد المدينة تلقائيًا (موصى به)", "Detect my city automatically (recommended)"),
                t("البحث عن مدينة…", "Search for a city…"), t("استخدام مكة المكرمة", "Use Makkah")};
        dialog(t("أهلًا بك في سكينة — اختر مدينتك", "Welcome to Sakinah — choose your city")).setItems(items, (d, i) -> {
            if (i == 0) { Config.setAuto(this); ensureLocationPermissionThenDetect(); }
            else if (i == 1) searchDialog();
            else Config.setManual(this, Config.MAKKAH_LAT, Config.MAKKAH_LON, t("مكة المكرمة", "Makkah"));
            refreshRows();
        }).setOnCancelListener(d -> {
            Config.setManual(this, Config.MAKKAH_LAT, Config.MAKKAH_LON, t("مكة المكرمة", "Makkah"));
            refreshRows();
        }).show();
    }
}
