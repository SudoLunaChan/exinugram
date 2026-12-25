package com.exteragram.messenger.exinu.iosexp;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Drawable wrapper around GlassRenderer with automatic style refresh on pref changes. */
public final class GlassDrawable extends Drawable {
    private final GlassRenderer renderer = new GlassRenderer();
    private float cornerRadius;
    private int padding;
    private long lastSignature = Long.MIN_VALUE;
    private float alpha = 1f;

    public GlassDrawable(float cornerRadius, int padding) {
        this.cornerRadius = cornerRadius;
        this.padding = padding;
    }

    public GlassDrawable setCornerRadius(float radius) {
        this.cornerRadius = radius;
        invalidateSelf();
        return this;
    }

    public GlassDrawable setPaddingPx(int padding) {
        this.padding = Math.max(0, padding);
        invalidateSelf();
        return this;
    }

    private void ensureFresh() {
        long sig = ((long) IosExpSettings.getGlassRefract() << 40)
                ^ ((long) IosExpSettings.getGlassOptics() << 32)
                ^ ((long) IosExpSettings.getGlassTint() << 24)
                ^ ((long) IosExpSettings.getGlassBlur() << 16)
                ^ ((long) IosExpSettings.getGlassVibrance() << 8)
                ^ IosExpSettings.getGlassRim()
                ^ ((long) IosExpSettings.getGlassLight() << 44)
                ^ ((long) IosExpSettings.getGlassFringe() << 48)
                ^ ((long) IosExpSettings.getGlareV4() << 52)
                ^ ((long) IosExpSettings.getPerfQuality() << 56);
        if (sig != lastSignature) {
            lastSignature = sig;
            renderer.reload();
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        ensureFresh();
        float l = getBounds().left + padding;
        float t = getBounds().top + padding;
        float r = getBounds().right - padding;
        float b = getBounds().bottom - padding;
        renderer.draw(canvas, l, t, r, b, cornerRadius, alpha);
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = Math.max(0f, Math.min(1.5f, alpha / 255f));
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        // GlassRenderer derives its tint from the current theme.
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
