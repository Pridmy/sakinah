package io.github.pridmy.sakinah;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The screensaver scene, shared by the DreamService and the in-app preview: clock, Hijri and Gregorian dates, a rotating
 * short dhikr, today's five prayers with the next one highlighted and a countdown, and the weather now. Every part can be
 * switched off in the settings. Everything drifts a little every couple of minutes so nothing stays on the same pixels.
 */
final class SakinahScene {
    private static final int GOLD = 0xFFE8C77A;

    private final Context ctx;
    /** The language in use, whether it is written right to left, and whether it uses Arabic-Indic digits (Arabic only). */
    private final String lang;
    private final boolean rtl, arabicDigits;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private ExecutorService io;
    private Data data;
    private Typeface light, regular, zikrFont;

    private boolean showClock, showHijri, showGreg, showAzkar, showPrayers, showWeather;

    final View root;
    private FrameLayout stage;
    private GlowView glow;
    private TextView clock, ampm, hijri, greg, zikr, zikrTr, countdown, temp, wdesc, wminmax;
    private LinearLayout zikrBox;
    private WeatherIcon wicon;
    private final TextView[] pName = new TextView[5], pTime = new TextView[5];
    private final LinearLayout[] pCell = new LinearLayout[5];
    private int zikrIndex;
    private final String[] adhkar, meanings;
    private boolean fetching, running;

    SakinahScene(Context context) {
        ctx = context;
        lang = Config.lang(ctx);
        rtl = Lang.rtl(lang);
        arabicDigits = lang.equals("ar");
        showClock = Config.flag(ctx, "show_clock");
        showHijri = Config.flag(ctx, "show_hijri");
        showGreg = Config.flag(ctx, "show_greg");
        showAzkar = Config.flag(ctx, "show_azkar");
        showPrayers = Config.flag(ctx, "show_prayers");
        showWeather = Config.flag(ctx, "show_weather");
        data = new Data(ctx);
        adhkar = I18n.adhkar(ctx);
        meanings = I18n.meanings(ctx);
        Typeface[] f = Fonts.loadFor(ctx, Config.font(ctx), lang);
        light = f[0];
        regular = f[1];
        zikrFont = f[2];
        root = build();
        zikrIndex = rnd.nextInt(adhkar.length);
        showZikr();
        refreshAll();
    }

    void start() {
        if (running) return;
        running = true;
        io = Executors.newSingleThreadExecutor();
        h.post(tick);
        if (showAzkar) h.postDelayed(zikrTask, 40_000);
        h.postDelayed(driftTask, 90_000);
        h.post(glowTask);
        fetch();
    }

    void stop() {
        running = false;
        h.removeCallbacksAndMessages(null);
        if (io != null) io.shutdownNow();
    }

    // ---------- layout ----------
    private int dp(float v) { return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics())); }

    private TextView text(float sp, Typeface tf, int color) {
        TextView t = new TextView(ctx);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(tf);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setSingleLine(false);
        return t;
    }

    private View build() {
        int dir = rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
        FrameLayout root = new FrameLayout(ctx);
        root.setLayoutDirection(dir);
        root.setBackgroundColor(Color.BLACK);
        glow = new GlowView(ctx);
        root.addView(glow, new FrameLayout.LayoutParams(-1, -1));

        stage = new FrameLayout(ctx);
        stage.setLayoutDirection(dir);
        stage.setPadding(dp(64), dp(48), dp(64), dp(44));
        root.addView(stage, new FrameLayout.LayoutParams(-1, -1));

        // Top start: clock and the dates.
        LinearLayout timeBox = new LinearLayout(ctx);
        timeBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout clockRow = new LinearLayout(ctx);
        clockRow.setOrientation(LinearLayout.HORIZONTAL);
        clockRow.setGravity(Gravity.BOTTOM);
        clock = text(58, light, 0xF2FFFFFF);
        ampm = text(18, regular, 0x99FFFFFF);
        clockRow.addView(clock);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
        ap.setMarginStart(dp(10));
        ap.bottomMargin = dp(10);
        clockRow.addView(ampm, ap);
        if (showClock) timeBox.addView(clockRow, new LinearLayout.LayoutParams(-2, -2));
        hijri = text(17, regular, 0xD9FFFFFF);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
        hp.topMargin = showClock ? dp(10) : 0;
        timeBox.addView(hijri, hp);
        greg = text(14, light, 0x8CFFFFFF);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-2, -2);
        gp.topMargin = dp(4);
        timeBox.addView(greg, gp);
        if (!showHijri && !showGreg) hijri.setVisibility(View.GONE);
        if (!(showHijri && showGreg)) greg.setVisibility(View.GONE);
        stage.addView(timeBox, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START));

        // Top end: weather.
        LinearLayout wBox = new LinearLayout(ctx);
        wBox.setOrientation(LinearLayout.HORIZONTAL);
        wBox.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout wText = new LinearLayout(ctx);
        wText.setOrientation(LinearLayout.VERTICAL);
        temp = text(30, light, 0xF2FFFFFF);
        wdesc = text(13, regular, 0xB3FFFFFF);
        wminmax = text(12, light, 0x80FFFFFF);
        wText.addView(temp);
        LinearLayout.LayoutParams dpm = new LinearLayout.LayoutParams(-2, -2);
        dpm.topMargin = dp(4);
        wText.addView(wdesc, dpm);
        LinearLayout.LayoutParams mpm = new LinearLayout.LayoutParams(-2, -2);
        mpm.topMargin = dp(2);
        wText.addView(wminmax, mpm);
        wicon = new WeatherIcon(ctx);
        wBox.addView(wText);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(52), dp(52));
        ip.setMarginStart(dp(14));
        wBox.addView(wicon, ip);
        if (showWeather) stage.addView(wBox, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));

        // Middle: one short dhikr.
        zikrBox = new LinearLayout(ctx);
        zikrBox.setOrientation(LinearLayout.VERTICAL);
        zikrBox.setGravity(Gravity.CENTER_HORIZONTAL);
        zikr = text(22, zikrFont, 0xC8FFFFFF);
        zikr.setGravity(Gravity.CENTER);
        zikr.setLineSpacing(0, 1.25f);
        zikr.setMaxWidth(dp(620));
        zikr.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        zikrBox.addView(zikr);
        zikrTr = text(13, light, 0x80FFFFFF);
        zikrTr.setGravity(Gravity.CENTER);
        zikrTr.setMaxWidth(dp(560));
        LinearLayout.LayoutParams trp = new LinearLayout.LayoutParams(-2, -2);
        trp.topMargin = dp(10);
        if (!lang.equals("ar")) zikrBox.addView(zikrTr, trp);
        FrameLayout.LayoutParams zp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        zp.topMargin = dp(10);
        if (showAzkar) stage.addView(zikrBox, zp);

        // Bottom: countdown and the five prayers.
        LinearLayout bottom = new LinearLayout(ctx);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setGravity(Gravity.CENTER_HORIZONTAL);
        countdown = text(14, regular, 0xB3FFFFFF);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, -2);
        cp.bottomMargin = dp(12);
        bottom.addView(countdown, cp);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = I18n.prayers(ctx);
        for (int i = 0; i < 5; i++) {
            LinearLayout cell = new LinearLayout(ctx);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(18), dp(8), dp(18), dp(9));
            pName[i] = text(12, regular, 0x8CFFFFFF);
            pName[i].setText(names[i]);
            pTime[i] = text(18, light, 0xD9FFFFFF);
            pTime[i].setText("--:--");
            cell.addView(pName[i]);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
            tp.topMargin = dp(3);
            cell.addView(pTime[i], tp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), -2);
            lp.setMarginStart(dp(6));
            lp.setMarginEnd(dp(6));
            row.addView(cell, lp);
            pCell[i] = cell;
        }
        bottom.addView(row, new LinearLayout.LayoutParams(-2, -2));
        if (showPrayers) stage.addView(bottom, new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        return root;
    }

    // ---------- updates ----------
    /** Digits in the language of the screensaver. */
    private String dg(String s) {
        if (!arabicDigits) return s;
        StringBuilder b = new StringBuilder(s.length());
        for (char c : s.toCharArray()) b.append(c >= '0' && c <= '9' ? (char) ('\u0660' + (c - '0')) : c);
        return b.toString();
    }

    /** A temperature with the degree sign on its right, isolated from the RTL text around it. */
    private String deg(float v) { return rtl ? "\u2066" + dg(String.valueOf(Math.round(v))) + "°\u2069" : Math.round(v) + "°"; }

    private boolean h24() { return DateFormat.is24HourFormat(ctx); }

    private String hm(int minutes) {
        int hh = minutes / 60, mm = minutes % 60;
        if (!h24()) { hh = hh % 12; if (hh == 0) hh = 12; }
        return dg(String.format(Locale.US, h24() ? "%02d:%02d" : "%d:%02d", hh, mm));
    }

    private void showZikr() {
        zikr.setText(adhkar[zikrIndex]);
        zikrTr.setText(meanings[zikrIndex]);
    }

    private void refreshAll() {
        Calendar now = Data.now();
        updateClock(now);
        updateDates(now);
        updatePrayers(now);
        updateWeather();
    }

    private int lastDay = -1, lastMinute = -1;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            Calendar now = Data.now();
            int m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
            if (m != lastMinute) {
                lastMinute = m;
                updateClock(now);
                if (now.get(Calendar.DAY_OF_YEAR) != lastDay) updateDates(now);
                if (m % 10 == 0) fetch();
            }
            updatePrayers(now);
            h.postDelayed(this, 1000 - (System.currentTimeMillis() % 1000));
        }
    };

    private void updateClock(Calendar now) {
        int hh = now.get(Calendar.HOUR_OF_DAY), mm = now.get(Calendar.MINUTE);
        clock.setText(hm(hh * 60 + mm));
        ampm.setVisibility(h24() ? View.GONE : View.VISIBLE);
        ampm.setText(ctx.getString(hh < 12 ? R.string.am : R.string.pm));
    }

    private void updateDates(Calendar now) {
        lastDay = now.get(Calendar.DAY_OF_YEAR);
        String wd = I18n.weekdays(lang)[now.get(Calendar.DAY_OF_WEEK) - 1];
        String gregText = dg(ctx.getString(R.string.fmt_greg, String.valueOf(now.get(Calendar.DAY_OF_MONTH)),
                I18n.gregMonths(lang)[now.get(Calendar.MONTH)], String.valueOf(now.get(Calendar.YEAR))));
        if (showHijri) {
            int[] hj = data.hijri(now);
            if (hj == null) {
                android.icu.util.IslamicCalendar ic = new android.icu.util.IslamicCalendar(
                        android.icu.util.TimeZone.getTimeZone(Data.tz().getID()));
                ic.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
                ic.setTimeInMillis(now.getTimeInMillis());
                hj = new int[]{ic.get(android.icu.util.Calendar.DAY_OF_MONTH), ic.get(android.icu.util.Calendar.MONTH) + 1,
                        ic.get(android.icu.util.Calendar.YEAR)};
            }
            String hijriText = dg(ctx.getString(R.string.fmt_hijri, String.valueOf(hj[0]),
                    I18n.hijriMonths(ctx, lang)[(hj[1] - 1 + 12) % 12], String.valueOf(hj[2])));
            hijri.setText(dg(ctx.getString(R.string.fmt_weekday_date, wd, hijriText)));
            greg.setText(gregText);
        } else {
            hijri.setText(ctx.getString(R.string.fmt_weekday_date, wd, gregText));
        }
        updatePrayers(now);
    }

    private int highlighted = -2;

    private void updatePrayers(Calendar now) {
        if (!showPrayers) return;
        int[] t = data.times(now);
        if (t == null) {
            countdown.setText("");
            return;
        }
        String[] names = I18n.prayers(ctx);
        String jumuah = ctx.getString(R.string.prayer_jumuah);
        boolean friday = now.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY;
        int sec = now.get(Calendar.HOUR_OF_DAY) * 3600 + now.get(Calendar.MINUTE) * 60 + now.get(Calendar.SECOND);
        int next = -1;
        for (int i = 0; i < 5; i++) if (t[i] * 60 > sec) { next = i; break; }
        int left;
        String nextName;
        if (next >= 0) {
            left = t[next] * 60 - sec;
            nextName = (next == 1 && friday) ? jumuah : names[next];
        } else {
            Calendar tomorrow = (Calendar) now.clone();
            tomorrow.add(Calendar.DAY_OF_MONTH, 1);
            int[] tt = data.times(tomorrow);
            int fajr = tt != null ? tt[0] : t[0];
            left = 24 * 3600 - sec + fajr * 60;
            nextName = names[0];
        }
        for (int i = 0; i < 5; i++) {
            pTime[i].setText(hm(t[i]));
            if (i == 1) pName[i].setText(friday ? jumuah : names[1]);
        }
        int hi = next >= 0 ? next : 0;
        if (hi != highlighted) {
            highlighted = hi;
            for (int i = 0; i < 5; i++) {
                boolean on = i == hi;
                if (on) {
                    GradientDrawable g = new GradientDrawable();
                    g.setCornerRadius(dp(14));
                    g.setColor(0x14FFFFFF);
                    g.setStroke(dp(1), 0x40E8C77A);
                    pCell[i].setBackground(g);
                } else pCell[i].setBackground(null);
                pName[i].setTextColor(on ? GOLD : 0x8CFFFFFF);
                pTime[i].setTextColor(on ? 0xFFFFFFFF : 0xBFFFFFFF);
                pTime[i].setTypeface(on ? regular : light);
            }
        }
        int hh = left / 3600, mm = (left % 3600) / 60, ss = left % 60;
        String clockLeft = String.format(Locale.US, hh > 0 ? "%d:%02d:%02d" : "%2$d:%3$02d", hh, mm, ss);
        countdown.setText(dg(ctx.getString(R.string.countdown_fmt, nextName, clockLeft)));
    }

    private void updateWeather() {
        if (!showWeather) return;
        String city = Config.place(ctx).name;
        if (!data.hasWeather()) {
            temp.setText("");
            wdesc.setText(city);
            wminmax.setText("");
            return;
        }
        temp.setText(deg(data.temp()));
        String d = I18n.weather(ctx, data.code(), data.isDay());
        wdesc.setText(d.isEmpty() ? city : city + " · " + d);
        float mx = data.max(), mn = data.min();
        wminmax.setText(Float.isNaN(mx) ? "" : ctx.getString(R.string.highlow_fmt, deg(mx), deg(mn)));
        wicon.set(data.code(), data.isDay());
    }

    private void fetch() {
        if (fetching || io == null || io.isShutdown()) return;
        fetching = true;
        io.execute(() -> {
            try {
                Locator.refreshAutoIfStale(ctx);
                Calendar now = Data.now();
                if (showPrayers || showHijri) {
                    data.ensureMonth(now);
                    Calendar tomorrow = (Calendar) now.clone();
                    tomorrow.add(Calendar.DAY_OF_MONTH, 1);
                    if (tomorrow.get(Calendar.MONTH) != now.get(Calendar.MONTH)) data.ensureMonth(tomorrow);
                }
                if (showWeather && data.weatherAge() > 30 * 60_000L) data.fetchWeather();
            } finally {
                h.post(() -> {
                    fetching = false;
                    if (!running) return;
                    highlighted = -2;
                    refreshAll();
                });
            }
        });
    }

    private final Runnable zikrTask = new Runnable() {
        @Override public void run() {
            zikrBox.animate().alpha(0f).setDuration(1500).withEndAction(() -> {
                zikrIndex = (zikrIndex + 1 + rnd.nextInt(adhkar.length - 1)) % adhkar.length;
                showZikr();
                zikrBox.animate().alpha(1f).setDuration(1500).start();
            }).start();
            h.postDelayed(this, 45_000);
        }
    };

    private final Runnable driftTask = new Runnable() {
        @Override public void run() {
            float x = (rnd.nextFloat() * 2 - 1) * dp(22), y = (rnd.nextFloat() * 2 - 1) * dp(14);
            stage.animate().translationX(x).translationY(y).setDuration(12_000).start();
            h.postDelayed(this, 120_000);
        }
    };

    private final Runnable glowTask = new Runnable() {
        @Override public void run() {
            glow.step();
            h.postDelayed(this, 4_000);
        }
    };
}
