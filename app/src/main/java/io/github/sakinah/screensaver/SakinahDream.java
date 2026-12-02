package io.github.sakinah.screensaver;

import android.service.dreams.DreamService;

/** The screensaver itself (Android daydream). All the drawing is in {@link SakinahScene}. */
public class SakinahDream extends DreamService {
    private SakinahScene scene;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(true);
        scene = new SakinahScene(this);
        setContentView(scene.root);
    }

    @Override public void onDreamingStarted() {
        super.onDreamingStarted();
        scene.start();
    }

    @Override public void onDreamingStopped() {
        if (scene != null) scene.stop();
        super.onDreamingStopped();
    }

    @Override public void onDetachedFromWindow() {
        if (scene != null) scene.stop();
        super.onDetachedFromWindow();
    }
}
