package io.github.sakinah.screensaver;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/**
 * Apple-style dark background: deep black blending into graphite / space gray (#000000 -> #1C1C1E -> #2C2C2E),
 * with a faint silver sheen that drifts very slowly (one redraw every few seconds) so nothing burns in.
 */
final class GlowView extends View {
    private final Paint base = new Paint();
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase;
    private int lastW, lastH;

    GlowView(Context c) { super(c); }

    void step() { phase += 0.004f; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (w != lastW || h != lastH) {
            lastW = w; lastH = h;
            // Diagonal base: black top-right (where the clock sits, RTL) to space gray bottom-left.
            base.setShader(new LinearGradient(w, 0, 0, h,
                    new int[]{0xFF000000, 0xFF0B0B0C, 0xFF1C1C1E, 0xFF2C2C2E},
                    new float[]{0f, 0.35f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        }
        c.drawRect(0, 0, w, h, base);
        // Faint silver sheen, drifting slowly around the upper middle.
        float x1 = w * (0.45f + 0.12f * (float) Math.sin(phase));
        float y1 = h * (0.18f + 0.08f * (float) Math.cos(phase * 0.8f));
        glow.setShader(new RadialGradient(x1, y1, w * 0.55f,
                new int[]{0x1AE5E5EA, 0x0AC7C7CC, 0x00000000}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, glow);
        // Soft graphite pool low on the screen, under the prayer row.
        float x2 = w * (0.30f + 0.10f * (float) Math.cos(phase * 0.6f));
        float y2 = h * (0.95f + 0.04f * (float) Math.sin(phase * 0.9f));
        glow.setShader(new RadialGradient(x2, y2, w * 0.5f, 0x332C2C2E, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, glow);
    }
}
