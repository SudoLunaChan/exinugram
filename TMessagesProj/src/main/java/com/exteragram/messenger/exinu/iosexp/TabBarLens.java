package com.exteragram.messenger.exinu.iosexp;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

/** Draggable liquid-glass lens that follows touches on the bottom tab bar. */
public final class TabBarLens extends View {
    private final GlassRenderer renderer = new GlassRenderer();
    private float touchX;
    private float touchY;
    private float lensAlpha;
    private ValueAnimator fadeAnimator;
    private boolean down;

    private TabBarLens(Context context) {
        super(context);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        renderer.reload();
    }

    public static void install(FrameLayout container, View tabs) {
        if (container == null || tabs == null) return;
        final TabBarLens lens = new TabBarLens(tabs.getContext());
        // IMPORTANT: tabsViewWrapper is a wrap_content FrameLayout. Adding a full-height
        // (MATCH_PARENT) child here makes the wrapper measure to the whole screen, covering
        // the app and swallowing every touch. Match the tab bar's own height instead.
        ViewGroup.LayoutParams tabsLp = tabs.getLayoutParams();
        int lensHeight = tabsLp != null && tabsLp.height > 0
                ? tabsLp.height
                : org.telegram.messenger.AndroidUtilities.dp(60);
        container.addView(lens, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, lensHeight));
        tabs.setOnTouchListener((v, event) -> {
            lens.handleTouch(event);
            return false;
        });
        IosExpLog.write("tabs", "lens installed");
    }

    private void handleTouch(MotionEvent event) {
        if (!IosExpSettings.tabLens() || !IosExpSettings.liquidGlass()) {
            fadeOut();
            return;
        }
        touchX = event.getX();
        touchY = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                down = true;
                if (fadeAnimator != null) {
                    fadeAnimator.cancel();
                    fadeAnimator = null;
                }
                lensAlpha = 1f;
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                down = false;
                fadeOut();
                break;
        }
    }

    private void fadeOut() {
        if (fadeAnimator != null) fadeAnimator.cancel();
        fadeAnimator = ValueAnimator.ofFloat(lensAlpha, 0f);
        fadeAnimator.setDuration(220);
        fadeAnimator.addUpdateListener(a -> {
            lensAlpha = (Float) a.getAnimatedValue();
            invalidate();
        });
        fadeAnimator.start();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (lensAlpha <= 0.01f || !IosExpSettings.tabLens() || !IosExpSettings.liquidGlass()) return;
        float dp = getResources().getDisplayMetrics().density;
        float radius = 25f * dp;
        float cx = Math.max(radius, Math.min(getWidth() - radius, touchX));
        float cy = Math.max(radius, Math.min(getHeight() - radius, touchY));
        renderer.draw(canvas, cx - radius, cy - radius, cx + radius, cy + radius, radius, 0.95f * lensAlpha);
    }
}
