package io.github.sakinah.screensaver;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** A thin line-drawn weather glyph: sun, moon, cloud, rain, fog or storm. */
final class WeatherIcon extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int code = -1;
    private boolean day = true;

    WeatherIcon(Context c) {
        super(c);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xD9FFFFFF);
    }

    void set(int code, boolean day) { this.code = code; this.day = day; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        if (code < 0) return;
        float s = Math.min(getWidth(), getHeight());
        p.setStrokeWidth(s * 0.045f);
        boolean clear = code <= 1, partly = code == 2;
        boolean cloud = code >= 2, rain = (code >= 51 && code <= 67) || (code >= 80 && code <= 82);
        boolean snow = (code >= 71 && code <= 77) || code == 85 || code == 86;
        boolean fog = code == 45 || code == 48, storm = code >= 95;
        if (clear || partly) {
            float cx = partly ? s * 0.62f : s * 0.5f, cy = partly ? s * 0.36f : s * 0.5f, r = partly ? s * 0.16f : s * 0.2f;
            if (day) {
                p.setColor(0xFFE8C77A);
                c.drawCircle(cx, cy, r, p);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * i / 4;
                    c.drawLine(cx + (float) Math.cos(a) * r * 1.45f, cy + (float) Math.sin(a) * r * 1.45f,
                            cx + (float) Math.cos(a) * r * 1.85f, cy + (float) Math.sin(a) * r * 1.85f, p);
                }
            } else {
                p.setColor(0xFFE8C77A);
                Path m = new Path();
                m.addCircle(cx, cy, r * 1.2f, Path.Direction.CW);
                Path cut = new Path();
                cut.addCircle(cx + r * 0.7f, cy - r * 0.45f, r * 1.05f, Path.Direction.CW);
                m.op(cut, Path.Op.DIFFERENCE);
                c.drawPath(m, p);
            }
            p.setColor(0xD9FFFFFF);
        }
        if (cloud) {
            Path cl = new Path();
            cl.addCircle(s * 0.36f, s * 0.6f, s * 0.13f, Path.Direction.CW);
            Path a = new Path(); a.addCircle(s * 0.52f, s * 0.5f, s * 0.18f, Path.Direction.CW);
            Path b = new Path(); b.addCircle(s * 0.68f, s * 0.61f, s * 0.12f, Path.Direction.CW);
            Path r = new Path(); r.addRect(s * 0.36f, s * 0.55f, s * 0.68f, s * 0.73f, Path.Direction.CW);
            cl.op(a, Path.Op.UNION); cl.op(b, Path.Op.UNION); cl.op(r, Path.Op.UNION);
            c.drawPath(cl, p);
        }
        if (rain || storm) for (int i = 0; i < 3; i++) {
            float x = s * (0.36f + 0.14f * i);
            c.drawLine(x, s * 0.8f, x - s * 0.04f, s * 0.92f, p);
        }
        if (snow) for (int i = 0; i < 3; i++) c.drawPoint(s * (0.36f + 0.14f * i), s * 0.86f, p);
        if (fog) for (int i = 0; i < 2; i++) c.drawLine(s * 0.22f, s * (0.82f + 0.08f * i), s * 0.78f, s * (0.82f + 0.08f * i), p);
    }
}
