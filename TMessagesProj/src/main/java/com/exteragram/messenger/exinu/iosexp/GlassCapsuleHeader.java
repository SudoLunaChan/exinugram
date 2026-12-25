package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.SimpleTextView;

/**
 * iOS-style glass capsule drawn around the action bar title. It is a
 * non-interactive overlay so the stock ActionBar keeps all of its buttons,
 * menus and accessibility behaviour.
 */
public final class GlassCapsuleHeader extends View {
    private final ActionBar actionBar;
    private final GlassRenderer renderer = new GlassRenderer();
    private final IosExpPrefs.Listener listener = key -> {
        renderer.reload();
        invalidate();
    };

    public GlassCapsuleHeader(Context context, ActionBar actionBar) {
        super(context);
        this.actionBar = actionBar;
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public static void apply(ActionBar actionBar) {
        if (actionBar == null) return;
        boolean enabled = IosExpSettings.bubbleEnabled() && IosExpSettings.liquidGlass();
        actionBar.setCenterTitleAndGlass(enabled);
        IosExpLog.write("header", "capsule=" + enabled);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IosExpPrefs.init(getContext());
        IosExpPrefs.addListener(listener);
        renderer.reload();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        IosExpPrefs.removeListener(listener);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!IosExpSettings.bubbleEnabled() || !IosExpSettings.liquidGlass()) return;
        if (actionBar == null) return;
        int w = getWidth();
        if (w <= 0) return;
        float dp = getResources().getDisplayMetrics().density;
        float left;
        float right;
        float centerY;
        SimpleTextView title = actionBar.getTitleTextView();
        if (title != null && title.getWidth() > 0 && title.getVisibility() == VISIBLE) {
            int[] titleLoc = new int[2];
            int[] selfLoc = new int[2];
            title.getLocationInWindow(titleLoc);
            getLocationInWindow(selfLoc);
            float tx = titleLoc[0] - selfLoc[0];
            float ty = titleLoc[1] - selfLoc[1];
            float tw = title.getWidth();
            float pad = 18f * dp;
            left = Math.max(62f * dp, tx - pad);
            right = Math.min(w - 62f * dp, tx + tw + pad);
            centerY = ty + title.getHeight() / 2f;
            if (right - left < 96f * dp) {
                float cx = w / 2f;
                left = cx - 58f * dp;
                right = cx + 58f * dp;
                centerY = AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight() / 2f;
            }
        } else {
            float cx = w / 2f;
            left = Math.max(62f * dp, cx - 78f * dp);
            right = Math.min(w - 62f * dp, cx + 78f * dp);
            centerY = AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight() / 2f;
        }
        float halfH = 20f * dp;
        float top = centerY - halfH;
        float bottom = centerY + halfH;
        if (bottom <= 0 || top >= getHeight()) return;
        renderer.draw(canvas, left, top, right, bottom, halfH, 0.72f);
    }
}
