package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import androidx.annotation.NonNull;

import org.telegram.ui.ActionBar.Theme;

/** Soft top fade under the iOS-style header. */
public final class ChatTopFade extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private LinearGradient gradient;
    private int cachedHeight;
    private int cachedColor;

    private final IosExpPrefs.Listener listener = key -> updateVisibility();

    public ChatTopFade(Context context) {
        super(context);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void updateVisibility() {
        int wanted = IosExpSettings.fade() ? VISIBLE : GONE;
        if (getVisibility() != wanted) setVisibility(wanted);
        if (wanted == VISIBLE) {
            gradient = null;
            invalidate();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IosExpPrefs.init(getContext());
        IosExpPrefs.addListener(listener);
        updateVisibility();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        IosExpPrefs.removeListener(listener);
    }

    private void ensureGradient() {
        int h = getHeight();
        int color;
        try {
            color = Theme.getColor(Theme.key_windowBackgroundWhite);
        } catch (Throwable t) {
            color = 0xFF101418;
        }
        if (gradient != null && h == cachedHeight && color == cachedColor) return;
        cachedHeight = h;
        cachedColor = color;
        int top = color | 0xFF000000;
        int mid = (color & 0x00FFFFFF) | 0xAA000000;
        int bottom = color & 0x00FFFFFF;
        gradient = new LinearGradient(0f, 0f, 0f, Math.max(1, h), new int[]{top, mid, bottom}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (getVisibility() != VISIBLE) return;
        if (gradient == null || cachedHeight != getHeight()) ensureGradient();
        paint.setShader(gradient);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
    }
}
