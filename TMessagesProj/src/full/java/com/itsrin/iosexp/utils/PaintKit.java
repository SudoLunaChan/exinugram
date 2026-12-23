package com.itsrin.iosexp.utils;

import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class PaintKit {
    private static StateMap g;

    private PaintKit() {
    }

    public static Paint badge() {
        return (Paint) get().get("badge");
    }

    public static Paint fill() {
        return (Paint) get().get("fill");
    }

    public static StateMap get() {
        StateMap stateMap = g;
        if (stateMap != null) {
            return stateMap;
        }
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.FILL);
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        Paint paint3 = new Paint(1);
        paint3.setTextAlign(Paint.Align.CENTER);
        try {
            paint3.setTypeface(Typeface.DEFAULT_BOLD);
        } catch (Throwable unused) {
        }
        Paint paint4 = new Paint(1);
        paint4.setStyle(Paint.Style.FILL);
        paint4.setTextAlign(Paint.Align.CENTER);
        try {
            paint4.setTypeface(Typeface.DEFAULT_BOLD);
        } catch (Throwable unused2) {
        }
        StateMap stateMap2 = new StateMap();
        stateMap2.put("fill", paint);
        stateMap2.put("stroke", paint2);
        stateMap2.put("text", paint3);
        stateMap2.put("badge", paint4);
        stateMap2.put("rect", new RectF());
        g = stateMap2;
        return stateMap2;
    }

    public static RectF rect() {
        return (RectF) get().get("rect");
    }

    public static Paint stroke() {
        return (Paint) get().get("stroke");
    }

    public static Paint text() {
        return (Paint) get().get("text");
    }
}
