package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;

/** Live glass preview card used by the native iOS Experience settings screen. */
public final class GlassPreviewView extends View {
    private final GlassRenderer renderer = new GlassRenderer();
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private LinearGradient bgGradient;
    private RadialGradient blobGradient;
    private int cachedW;
    private int cachedH;

    private final IosExpPrefs.Listener listener = key -> {
        renderer.reload();
        invalidate();
    };

    public GlassPreviewView(Context context) {
        super(context);
        setWillNotDraw(false);
        setMinimumHeight(AndroidUtilities.dp(220));
        renderer.reload();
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

    private void ensureBackground() {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());
        if (bgGradient != null && w == cachedW && h == cachedH) return;
        cachedW = w;
        cachedH = h;
        bgGradient = new LinearGradient(0, 0, w, h,
                new int[]{0xFF1D4ED8, 0xFF7C3AED, 0xFFDB2777, 0xFFF59E0B},
                new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP);
        blobGradient = new RadialGradient(w * 0.78f, h * 0.24f, Math.max(w, h) * 0.45f,
                new int[]{0x99FFD166, 0x33FFD166, 0x00FFD166}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        ensureBackground();
        float dp = getResources().getDisplayMetrics().density;
        float radius = 20f * dp;
        clipPath.reset();
        rect.set(0, 0, w, h);
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        bgPaint.setShader(bgGradient);
        canvas.drawRect(0, 0, w, h, bgPaint);
        blobPaint.setShader(blobGradient);
        canvas.drawCircle(w * 0.78f, h * 0.24f, Math.max(w, h) * 0.45f, blobPaint);
        blobPaint.setShader(null);
        blobPaint.setColor(0x33FFFFFF);
        canvas.drawCircle(w * 0.16f, h * 0.84f, w * 0.26f, blobPaint);
        canvas.drawCircle(w * 0.92f, h * 0.78f, w * 0.2f, blobPaint);

        if (IosExpSettings.liquidGlass()) {
            // Header capsule
            float capTop = 14f * dp;
            float capBottom = 54f * dp;
            renderer.draw(canvas, w * 0.13f, capTop, w * 0.87f, capBottom, (capBottom - capTop) / 2f);
            // Incoming bubble
            renderer.draw(canvas, w * 0.07f, h * 0.36f, w * 0.63f, h * 0.58f, 18f * dp);
            // Outgoing bubble
            renderer.draw(canvas, w * 0.37f, h * 0.64f, w * 0.93f, h * 0.86f, 18f * dp);
            // Floating compose button
            float bx = w * 0.86f;
            float by = h * 0.28f;
            float br = 17f * dp;
            renderer.draw(canvas, bx - br, by - br, bx + br, by + br, br);
        } else {
            bgPaint.setShader(null);
            bgPaint.setColor(0x33FFFFFF);
            canvas.drawRect(0, 0, w, h, bgPaint);
        }
        canvas.restore();
    }
}
