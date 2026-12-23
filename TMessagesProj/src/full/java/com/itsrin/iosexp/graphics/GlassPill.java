package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import com.itsrin.iosexp.core.GlassKeeper;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.dialogs.DialogsBar;
import com.itsrin.iosexp.utils.PaintKit;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GlassPill {
    private static boolean FALLBACK_DLG = false;
    private static final double REARM_GAP_MS = 400.0d;
    private static int jfCount;
    public static final int[] GLARE = {0};
    public static final int[] LIQUID = {0};
    public static final Double[] LIQ_VALUES = {null, Double.valueOf(0.5d), Double.valueOf(1.0d), Double.valueOf(1.4d)};
    public static final Shine SHINE_LIGHT = new Shine(48, 144, 48, 1.0d);
    public static final Shine SHINE_DARK = new Shine(8, 44, 12, 1.0d);
    private static final Matrix GLARE_M = new Matrix();
    private static final HashMap<Class<?>, HashMap<String, Object>> JF = new HashMap<>();
    private static final Object JF_NONE = new Object();
    private static final WeakHashMap<Object, Boolean> ALLOWED = new WeakHashMap<>();
    private static WeakReference<Object> FALLBACK_FACTORY = new WeakReference<>(null);

    private static final class GlareKey {
        public final int bottom;
        public final boolean dark;
        public final int top;

        public GlareKey(int i, int i2, boolean z) {
            this.top = i;
            this.bottom = i2;
            this.dark = z;
        }
    }

    private static final class RimGeo {
        public Path clip;
        public long k0;
        public long k1;
        public long k2;
        public long k3;
        public long kr;
        public Path path;

        private RimGeo() {
        }
    }

    public static final class Shine {
        public final int rimBot;
        public final int rimTop;
        public final double rimW;
        public final int sheen;

        public Shine(int i, int i2, int i3, double d) {
            this.sheen = i;
            this.rimTop = i2;
            this.rimBot = i3;
            this.rimW = d;
        }
    }

    private GlassPill() {
    }

    public static void drawGlare(StateMap stateMap, Canvas canvas, int i, int i2, int i3, int i4, double d) {
        drawGlare(stateMap, canvas, i, i2, i3, i4, d, -1.0d);
    }

    public static void drawGlare(StateMap stateMap, Canvas canvas, int i, int i2, int i3, int i4, double d, double d2) {
        int i5;
        int iIntValue;
        int i6 = GLARE[0];
        if (i6 == 4) {
            drawIosRim(stateMap, canvas, i, i2, i3, i4, d, d2);
            return;
        }
        if ((i6 == 1 || i6 == 3) && i3 - i >= 2 && (i5 = i4 - i2) >= 2) {
            try {
                double dMax = Math.max(0.0d, Math.min(1.0d, d));
                StateMap stateMap2 = PaintKit.get();
                RectF rectF = (RectF) stateMap2.get("rect");
                if (i6 == 1) {
                    Paint paint = (Paint) stateMap2.get("ring_paint");
                    if (paint == null) {
                        paint = new Paint(1);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(Util.dp(1.0d));
                        stateMap2.put("ring_paint", paint);
                    }
                    Object obj = stateMap.get("ring");
                    if (obj == null) {
                        iIntValue = Util.dark() ? 352321535 : -1;
                    } else {
                        iIntValue = ((Number) obj).intValue();
                    }
                    Util.pcolor(paint, iIntValue, (float) dMax);
                    double strokeWidth = ((double) paint.getStrokeWidth()) / 2.0d;
                    rectF.set((float) (((double) i) + strokeWidth), (float) (((double) i2) + strokeWidth), (float) (((double) i3) - strokeWidth), (float) (((double) i4) - strokeWidth));
                    double dMax2 = Math.max(0.0d, (((double) i5) / 2.0d) - strokeWidth);
                    if (d2 >= 0.0d) {
                        dMax2 = Math.max(0.0d, Math.min(dMax2, d2 - strokeWidth));
                    }
                    float f = (float) dMax2;
                    canvas.drawRoundRect(rectF, f, f, paint);
                    return;
                }
                boolean zDark = Util.dark();
                Shine shine = shine(zDark);
                Object obj2 = stateMap2.get("glare_key");
                if (!(obj2 instanceof GlareKey) || ((GlareKey) obj2).dark != zDark) {
                    Paint paint2 = new Paint(1);
                    paint2.setStyle(Paint.Style.FILL);
                    paint2.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, (shine.sheen << 24) | 16777215, 16777215, Shader.TileMode.CLAMP));
                    Paint paint3 = new Paint(1);
                    paint3.setStyle(Paint.Style.STROKE);
                    paint3.setStrokeWidth((float) ((Math.max(1.0d, Util.dp(shine.rimW)) * 0.5d) + 0.5d));
                    paint3.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, (shine.rimTop << 24) | 16777215, (shine.rimBot << 24) | 16777215, Shader.TileMode.CLAMP));
                    stateMap2.put("glare_sheen", paint2);
                    stateMap2.put("glare_rim", paint3);
                    stateMap2.put("glare_key", new GlareKey(0, 0, zDark));
                }
                Paint paint4 = (Paint) stateMap2.get("glare_sheen");
                Paint paint5 = (Paint) stateMap2.get("glare_rim");
                int i7 = (int) (dMax * 255.0d);
                paint4.setAlpha(i7);
                paint5.setAlpha(i7);
                Matrix matrix = GLARE_M;
                matrix.reset();
                double d3 = i5;
                matrix.setScale(1.0f, (float) (0.62d * d3), EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP);
                float f2 = i2;
                matrix.postTranslate(EdgeBlur.EDGE_EXTRA_DP, f2);
                paint4.getShader().setLocalMatrix(matrix);
                matrix.reset();
                matrix.setScale(1.0f, i5, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP);
                matrix.postTranslate(EdgeBlur.EDGE_EXTRA_DP, f2);
                paint5.getShader().setLocalMatrix(matrix);
                double strokeWidth2 = ((double) paint5.getStrokeWidth()) / 2.0d;
                rectF.set((float) (((double) i) + strokeWidth2), (float) (((double) i2) + strokeWidth2), (float) (((double) i3) - strokeWidth2), (float) (((double) i4) - strokeWidth2));
                double dMax3 = (d3 / 2.0d) - strokeWidth2;
                if (d2 >= 0.0d) {
                    dMax3 = Math.max(0.0d, Math.min(dMax3, d2 - strokeWidth2));
                }
                float f3 = (float) dMax3;
                canvas.drawRoundRect(rectF, f3, f3, paint4);
                canvas.drawRoundRect(rectF, f3, f3, paint5);
            } catch (Throwable thp1) {
                Util.err("glare", thp1);
            }
        }
    }

    public static void drawIosRim(StateMap stateMap, Canvas canvas, int i, int i2, int i3, int i4, double d) {
        drawIosRim(stateMap, canvas, i, i2, i3, i4, d, -1.0d);
    }

    public static void drawIosRim(StateMap stateMap, Canvas canvas, int i, int i2, int i3, int i4, double d, double d2) {
        try {
            int width = i3 - i;
            int height = i4 - i2;
            if (width < 4 || height < 4) {
                return;
            }
            StateMap paints = PaintKit.get();
            boolean dark = Util.dark();
            double stroke = Math.max(1.0d, Util.dp(0.8d));
            double strength = dark ? 0.15d : 0.6d;
            Paint paint = (Paint) paints.get("ios_rim");
            if (paint == null) {
                paint = new Paint(1);
                paint.setStyle(Paint.Style.STROKE);
                paints.put("ios_rim", paint);
            }
            paint.setStrokeWidth((float) stroke);
            Util.pcolor(paint, -1, (float) (Math.max(0.0d, Math.min(1.0d, d)) * strength));
            double half = stroke / 2.0d;
            double left = ((double) i) + half;
            double top = ((double) i2) + half;
            double right = ((double) i3) - half;
            double bottom = ((double) i4) - half;
            double radius = (bottom - top) / 2.0d;
            if (d2 >= 0.0d) {
                radius = Math.max(0.0d, Math.min(radius, Math.min((right - left) / 2.0d, d2 - half)));
            }
            double inner = Math.max(0.0d, radius - (stroke * 1.33d));
            long k0 = (long) Math.rint(left);
            long k1 = (long) Math.rint(top);
            long k2 = (long) Math.rint(right);
            long k3 = (long) Math.rint(bottom);
            long kr = (long) Math.rint(10.0d * radius);
            Object cached = stateMap.get("ios_rim_geo");
            RimGeo geo = cached instanceof RimGeo ? (RimGeo) cached : null;
            if (geo == null || geo.k0 != k0 || geo.k1 != k1 || geo.k2 != k2 || geo.k3 != k3 || geo.kr != kr) {
                Path clip = new Path();
                float corner = d2 >= 0.0d
                        ? (float) Math.min(d2, ((double) Math.min(width, height)) / 2.0d)
                        : height / 2.0f;
                clip.addRoundRect(new RectF(i, i2, i3, i4), corner, corner, Path.Direction.CW);
                geo = new RimGeo();
                geo.k0 = k0;
                geo.k1 = k1;
                geo.k2 = k2;
                geo.k3 = k3;
                geo.kr = kr;
                geo.clip = clip;
                geo.path = iosRimPath(left, top, right, bottom, radius, inner);
                stateMap.put("ios_rim_geo", geo);
            }
            canvas.save();
            try {
                canvas.clipPath(geo.clip);
                canvas.drawPath(geo.path, paint);
            } finally {
                canvas.restore();
            }
        } catch (Throwable th) {
            Util.err("ios_rim", th);
        }
    }

    

    /* JADX WARN: Code duplicated, block: B:133:0x02e2  */
    /* JADX WARN: Code duplicated, block: B:136:0x030d  */
    /* JADX WARN: Code duplicated, block: B:137:0x0310  */
    /* JADX WARN: Code duplicated, block: B:140:0x036e  */
    /* JADX WARN: Code duplicated, block: B:143:0x0385  */
    /* JADX WARN: Code duplicated, block: B:144:0x0389  */
    /* JADX WARN: Code duplicated, block: B:147:0x038f  */
    /* JADX WARN: Code duplicated, block: B:148:0x0393  */
    /* JADX WARN: Code duplicated, block: B:151:0x03a4  */
    /* JADX WARN: Code duplicated, block: B:155:0x03aa  */
    /* JADX WARN: Code duplicated, block: B:161:0x03df  */
    /* JADX WARN: Code duplicated, block: B:185:0x013e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:23:0x00a0 A[Catch: all -> 0x02a6, TryCatch #4 {all -> 0x02a6, blocks: (B:21:0x0094, B:24:0x00ae, B:26:0x00c6, B:23:0x00a0), top: B:175:0x0094 }] */
    /* JADX WARN: Code duplicated, block: B:26:0x00c6 A[Catch: all -> 0x02a6, TRY_LEAVE, TryCatch #4 {all -> 0x02a6, blocks: (B:21:0x0094, B:24:0x00ae, B:26:0x00c6, B:23:0x00a0), top: B:175:0x0094 }] */
    /* JADX WARN: Code duplicated, block: B:33:0x00e7 A[Catch: all -> 0x0295, TRY_LEAVE, TryCatch #14 {all -> 0x0295, blocks: (B:29:0x00d7, B:31:0x00df, B:37:0x00f9, B:39:0x0106, B:33:0x00e7, B:36:0x00f3), top: B:195:0x00d7 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x0106 A[Catch: all -> 0x0295, TRY_LEAVE, TryCatch #14 {all -> 0x0295, blocks: (B:29:0x00d7, B:31:0x00df, B:37:0x00f9, B:39:0x0106, B:33:0x00e7, B:36:0x00f3), top: B:195:0x00d7 }] */
    /* JADX WARN: Code duplicated, block: B:43:0x0122 A[Catch: all -> 0x0286, TryCatch #3 {all -> 0x0286, blocks: (B:41:0x0110, B:43:0x0122, B:44:0x013a), top: B:173:0x0110 }] */
    /* JADX WARN: Code duplicated, block: B:65:0x0199 A[Catch: all -> 0x027d, TRY_LEAVE, TryCatch #19 {all -> 0x027d, blocks: (B:59:0x0186, B:60:0x0188, B:65:0x0199, B:69:0x01b2, B:73:0x01bb, B:51:0x0171), top: B:205:0x013c, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:90:0x020d A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:95:0x0215  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r13v23 */
    /* JADX WARN: Type inference failed for: r13v24 */
    /* JADX WARN: Type inference failed for: r13v25 */
    /* JADX WARN: Type inference failed for: r13v9, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r14v10 */
    /* JADX WARN: Type inference failed for: r14v11 */
    /* JADX WARN: Type inference failed for: r14v16 */
    /* JADX WARN: Type inference failed for: r14v17 */
    /* JADX WARN: Type inference failed for: r14v21 */
    /* JADX WARN: Type inference failed for: r14v22 */
    /* JADX WARN: Type inference failed for: r14v23 */
    /* JADX WARN: Type inference failed for: r14v24 */
    /* JADX WARN: Type inference failed for: r14v25 */
    /* JADX WARN: Type inference failed for: r14v6, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r14v8 */
    /* JADX WARN: Type inference failed for: r14v9 */
    /* JADX WARN: Type inference failed for: r26v4 */
    /* JADX WARN: Type inference failed for: r5v10, types: [double] */
    /* JADX WARN: Type inference failed for: r5v11 */
    /* JADX WARN: Type inference failed for: r5v12 */
    /* JADX WARN: Type inference failed for: r5v13 */
    /* JADX WARN: Type inference failed for: r5v14 */
    /* JADX WARN: Type inference failed for: r5v15 */
    /* JADX WARN: Type inference failed for: r5v2 */
    /* JADX WARN: Type inference failed for: r5v26 */
    /* JADX WARN: Type inference failed for: r5v3 */
    /* JADX WARN: Type inference failed for: r5v8 */
        public static void drawPill(StateMap stateMap, View view, Object obj, Canvas canvas, int i, int i2, int i3, int i4, boolean z, double d, Double d2) {
        int pad = Util.dp(6.0d);
        String themeKey = "key_chat_topPanelBackground";
        boolean glassDrawn = false;
        if (z) {
            long now = SystemClock.uptimeMillis();
            if (!stateMap.b("glass_tried") && now >= stateMap.d("glass_retry", 0.0d)) {
                stateMap.put("glass_tried", Boolean.TRUE);
                stateMap.put("glass", makeGlass(view, obj));
                Object made = stateMap.get("glass");
                if (made != null) {
                    glareStrokes(stateMap, made);
                    GlassKeeper.watch(stateMap, made, view);
                } else {
                    stateMap.put("glass_tried", null);
                    stateMap.put("glass_retry", Double.valueOf(now + 150.0d));
                    GlassKeeper.later(view, 170L);
                }
            }
            Object glass = stateMap.get("glass");
            if (glass != null) {
                try {
                    if (stateMap.i("ep", -1) != GlassKeeper.epoch() || now - stateMap.d("draw_t", 0.0d) > REARM_GAP_MS) {
                        stateMap.put("ep", Integer.valueOf(GlassKeeper.epoch()));
                        rearm(stateMap, glass, view);
                    }
                    stateMap.put("draw_t", Double.valueOf((double) now));
                    if (now - stateMap.d("liq_chk", 0.0d) > 1000.0d) {
                        stateMap.put("liq_chk", Double.valueOf((double) now));
                        ensureLiquid(glass, view);
                    }
                    int themeColor = Util.themeColor(themeKey, 0);
                    Object bg = stateMap.get("bg");
                    if (!(bg instanceof Integer) || ((Integer) bg).intValue() != themeColor) {
                        stateMap.put("bg", Integer.valueOf(themeColor));
                        Reflect.call(glass, "updateColors", new Object[0]);
                        glareStrokes(stateMap, glass);
                    }
                    double radius = Math.min(i3 - i, i4 - i2) / 2.0d;
                    if (d2 != null) {
                        radius = Math.min(radius, d2.doubleValue());
                    }
                    if (Math.abs(stateMap.d("rad", -1.0d) - radius) > 0.4d) {
                        stateMap.put("rad", Double.valueOf(radius));
                        Reflect.call(glass, "setRadius", Float.valueOf((float) radius));
                    }
                    if (glass instanceof Drawable) {
                        Drawable drawable = (Drawable) glass;
                        drawable.setBounds(i - pad, i2 - pad, i3 + pad, i4 + pad);
                        try {
                            drawable.setAlpha((int) (Math.max(0.0d, Math.min(1.0d, d)) * 255.0d));
                        } catch (Throwable unused) {
                        }
                        posSettle(stateMap, glass, view, now);
                        GlassKeeper.inDraw = true;
                        try {
                            drawable.draw(canvas);
                        } finally {
                            GlassKeeper.inDraw = false;
                        }
                    } else {
                        Reflect.call(glass, "setBounds", Integer.valueOf(i - pad), Integer.valueOf(i2 - pad), Integer.valueOf(i3 + pad), Integer.valueOf(i4 + pad));
                        try {
                            Reflect.call(glass, "setAlpha", Integer.valueOf((int) (Math.max(0.0d, Math.min(1.0d, d)) * 255.0d)));
                        } catch (Throwable unused) {
                        }
                        posSettle(stateMap, glass, view, now);
                        GlassKeeper.inDraw = true;
                        try {
                            Reflect.call(glass, "draw", canvas);
                        } finally {
                            GlassKeeper.inDraw = false;
                        }
                    }
                    glassDrawn = true;
                } catch (Throwable th) {
                    Util.err("draw_glass", th);
                    stateMap.put("glass", null);
                    stateMap.put("glass_tried", null);
                    stateMap.put("glass_retry", Double.valueOf(SystemClock.uptimeMillis() + 300.0d));
                    GlassKeeper.later(view, 320L);
                }
            }
        }
        double alpha = Math.max(0.0d, Math.min(1.0d, d));
        double glareRadius = d2 != null ? d2.doubleValue() : -1.0d;
        if (glassDrawn) {
            if (GLARE[0] != 0) {
                drawGlare(stateMap, canvas, i, i2, i3, i4, d, glareRadius);
            }
            return;
        }
        StateMap paints = PaintKit.get();
        int themeColor = Util.themeColor(themeKey, -13948117);
        boolean dark = Util.lum(themeColor) < 128.0d;
        Paint fill = (Paint) paints.get("fill");
        Paint stroke = (Paint) paints.get("stroke");
        Util.pcolor(fill, Util.withAlpha(themeColor, (int) (216.75d * alpha)));
        double strokeWidth = Math.max(1.0d, ((double) Util.dp(1.0d)) * 0.55d);
        stroke.setStrokeWidth((float) strokeWidth);
        RectF rect = (RectF) paints.get("rect");
        double half = strokeWidth / 2.0d;
        rect.set((float) (((double) i) + half), (float) (((double) i2) + half), (float) (((double) i3) - half), (float) (((double) i4) - half));
        double radius = (((double) (i4 - i2)) / 2.0d) - half;
        if (d2 != null) {
            radius = Math.min(radius, d2.doubleValue() - half);
        }
        if (radius < 0.0d) {
            radius = 0.0d;
        }
        float rf = (float) radius;
        canvas.drawRoundRect(rect, rf, rf, fill);
        int ring = dark ? 352321535 : 469762048;
        stateMap.put("ring", Integer.valueOf(ring));
        if (GLARE[0] != 2) {
            int topColor = dark ? 553648127 : 771751936;
            float midY = ((float) (i2 + i4)) / 2.0f;
            try {
                fallbackStroke(canvas, paints, rect, i, i3, i2, midY, topColor, alpha, radius);
                fallbackStroke(canvas, paints, rect, i, i3, midY, i4, ring, alpha, radius);
            } catch (Throwable th) {
                Util.err("fallback_stroke", th);
            }
        }
        drawGlare(stateMap, canvas, i, i2, i3, i4, alpha, glareRadius);
    }

    

    public static void ensureLiquid(Object obj, View view) {
        try {
            Field fieldJfield = jfield(obj, "liquidGlassEffect");
            if (fieldJfield == null) {
                if (Reflect.has(obj, "setLiquidGlassEffectAllowed", 0) && ALLOWED.put(obj, Boolean.TRUE) == null) {
                    Reflect.call(obj, "setLiquidGlassEffectAllowed", new Object[0]);
                    try {
                        Reflect.call(obj, "invalidateDisplayList", new Object[0]);
                    } catch (Throwable unused) {
                    }
                    GlassKeeper.later(view, 40L);
                    return;
                }
                return;
            }
            if (fieldJfield.get(obj) == null && liquidWanted()) {
                Reflect.call(obj, "setLiquidGlassEffectAllowed", new Object[0]);
                try {
                    Reflect.call(obj, "invalidateDisplayList", new Object[0]);
                } catch (Throwable unused2) {
                }
                GlassKeeper.later(view, 40L);
            }
        } catch (Throwable thp4) {
            Util.err("ensure_liquid", thp4);
        }
    }

    private static void fallbackStroke(Canvas canvas, StateMap stateMap, RectF rectF, int i, int i2, float f, float f2, int i3, double d, double d2) {
        canvas.save();
        try {
            canvas.clipRect(i, f, i2, f2);
            Paint paint = (Paint) stateMap.get("stroke");
            Util.pcolor(paint, Util.withAlpha(i3, (int) (((double) ((i3 >>> 24) & 255)) * d)));
            float f3 = (float) d2;
            canvas.drawRoundRect(rectF, f3, f3, paint);
            canvas.restore();
        } catch (Throwable thp5) {
            canvas.restore();
            throw thp5;
        }
    }

    public static void glareStrokes(StateMap stateMap, Object obj) {
        int i;
        int i2 = GLARE[0];
        if (i2 == 1 || i2 == 2 || i2 == 4) {
            stateMap.put("stroke_off", Boolean.FALSE);
            try {
                Field fieldJfield = jfield(obj, "strokeColorTop");
                Field fieldJfield2 = jfield(obj, "strokeColorBottom");
                if (fieldJfield2 != null && (i = fieldJfield2.getInt(obj)) != 0) {
                    stateMap.put("ring", Integer.valueOf(i));
                }
                if (fieldJfield == null || fieldJfield2 == null) {
                    return;
                }
                fieldJfield.setInt(obj, 0);
                fieldJfield2.setInt(obj, 0);
                stateMap.put("stroke_off", Boolean.TRUE);
                try {
                    invalidateSelf(obj);
                } catch (Throwable unused) {
                }
            } catch (Throwable thp6) {
                Util.err("glare_strokes", thp6);
            }
        }
    }

    private static void invalidateSelf(Object obj) {
        if (obj instanceof Drawable) {
            ((Drawable) obj).invalidateSelf();
        } else {
            Reflect.call(obj, "invalidateSelf", new Object[0]);
        }
    }

    public static Path iosRimPath(double d, double d2, double d3, double d4, double d5, double d6) {
        Path path = new Path();
        float f = (float) d;
        path.moveTo(f, (float) (d2 + d5));
        float f2 = (float) d2;
        double d7 = d5 * 2.0d;
        path.arcTo(new RectF(f, f2, (float) (d + d7), (float) (d2 + d7)), 180.0f, 90.0f);
        path.lineTo((float) (d3 - d6), f2);
        double d8 = 2.0d * d6;
        float f3 = (float) d3;
        path.arcTo(new RectF((float) (d3 - d8), f2, f3, (float) (d2 + d8)), 270.0f, 90.0f);
        path.lineTo(f3, (float) (d4 - d5));
        float f4 = (float) d4;
        path.arcTo(new RectF((float) (d3 - d7), (float) (d4 - d7), f3, f4), EdgeBlur.EDGE_EXTRA_DP, 90.0f);
        path.lineTo((float) (d + d6), f4);
        path.arcTo(new RectF(f, (float) (d4 - d8), (float) (d + d8), f4), 90.0f, 90.0f);
        path.close();
        return path;
    }

    public static Field jfield(Object obj, String str) {
        Field declaredField;
        Object obj2;
        try {
            Class<?> superclass = obj.getClass();
            HashMap<String, Object> map = JF.get(superclass);
            if (map != null && (obj2 = map.get(str)) != null) {
                if (obj2 == JF_NONE) {
                    return null;
                }
                return (Field) obj2;
            }
            while (true) {
                if (superclass == null) {
                    declaredField = null;
                    break;
                }
                try {
                    declaredField = superclass.getDeclaredField(str);
                    declaredField.setAccessible(true);
                    break;
                } catch (Throwable unused) {
                    superclass = superclass.getSuperclass();
                }
            }
            if (jfCount > 512) {
                JF.clear();
                jfCount = 0;
            }
            Class<?> cls = obj.getClass();
            HashMap<Class<?>, HashMap<String, Object>> map2 = JF;
            HashMap<String, Object> map3 = map2.get(cls);
            if (map3 == null) {
                map3 = new HashMap<>();
                map2.put(cls, map3);
            }
            if (map3.put(str, declaredField == null ? JF_NONE : declaredField) == null) {
                jfCount++;
            }
            return declaredField;
        } catch (Throwable unused2) {
            return null;
        }
    }

    public static boolean liquidWanted() {
        try {
            if (Build.VERSION.SDK_INT < 33) {
                return false;
            }
            Class<?> cls = Reflect.cls("org.telegram.messenger.LiteMode");
            if (cls != null) {
                return StateMap.truthy(Reflect.callStatic(cls, "isEnabled", Reflect.getStatic(cls, "FLAG_LIQUID_GLASS")));
            }
            throw new NullPointerException("LiteMode");
        } catch (Throwable thp7) {
            Util.err("liquid_wanted", thp7);
            return false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:48:0x00ea  */
    public static Object makeGlass(View view, Object obj) {
        Object objCall;
        Double d;
        try {
            Object objPf = Util.pf(obj, "glassBackgroundDrawableFactory");
            boolean z = objPf == null && (objPf = Util.pf(obj, "iBlur3FactoryLiquidGlass")) != null;
            if (objPf != null) {
                FALLBACK_FACTORY = new WeakReference<>(objPf);
                FALLBACK_DLG = z;
            } else {
                objPf = FALLBACK_FACTORY.get();
                z = FALLBACK_DLG;
                if (objPf != null) {
                    Log.once("glass factory borrowed for " + obj.getClass().getSimpleName());
                }
            }
            if (objPf == null) {
                return null;
            }
            Class<?> cls = Reflect.cls("org.telegram.ui.Components.blur3.drawable.color.impl.BlurredBackgroundProviderImpl");
            try {
                objCall = Reflect.call(obj, "getResourceProvider", new Object[0]);
            } catch (Throwable unused) {
                objCall = null;
            }
            Object objCall2 = Reflect.call(objPf, "create", view);
            if (objCall2 == null) {
                throw new NullPointerException("factory.create");
            }
            Object objStockProvider = stockProvider(view);
            if (objStockProvider == null && z) {
                objStockProvider = stockProvider(DialogsBar.actionBar());
            }
            if (objStockProvider == null && z && cls != null) {
                objStockProvider = Reflect.callStatic(cls, "topPanel", objCall);
            }
            if (objStockProvider == null) {
                if (cls == null) {
                    throw new NullPointerException("BlurredBackgroundProviderImpl");
                }
                objStockProvider = Reflect.callStatic(cls, "topPanelChatActivity", objCall);
            }
            Object objCall3 = Reflect.call(objCall2, "setColorProvider", objStockProvider);
            if (objCall3 == null) {
                throw new NullPointerException("setColorProvider");
            }
            Object objCall4 = Reflect.call(objCall3, "setPadding", Integer.valueOf(Util.dp(6.0d)));
            if (objCall4 == null) {
                throw new NullPointerException("setPadding");
            }
            Object objCall5 = Reflect.call(objCall4, "setRadius", Float.valueOf(Util.dp(23.0d)));
            if (objCall5 == null) {
                throw new NullPointerException("setRadius");
            }
            ensureLiquid(objCall5, view);
            try {
                jfield(objCall5, "liquidGlassEffect");
            } catch (Throwable unused2) {
            }
            try {
                int i = LIQUID[0];
                if (i >= 0) {
                    Double[] dArr = LIQ_VALUES;
                    if (i < dArr.length) {
                        d = dArr[i];
                    } else {
                        d = null;
                    }
                } else {
                    d = null;
                }
                if (d != null) {
                    Reflect.call(objCall5, "setIntensity", Float.valueOf((float) d.doubleValue()));
                }
            } catch (Throwable thp8) {
                Util.err("liquid", thp8);
            }
            return objCall5;
        } catch (Throwable th2) {
            Util.err("make_glass", th2);
            return null;
        }
    }

    private static void posSettle(StateMap stateMap, Object obj, View view, double d) {
        try {
            int[] iArr = Util.LOC;
            view.getLocationInWindow(iArr);
            double d2 = (((double) iArr[0]) * 100000.0d) + ((double) iArr[1]);
            if (d2 != stateMap.d("wp", -1.0d)) {
                stateMap.put("wp", Double.valueOf(d2));
                stateMap.put("wp_t", Double.valueOf(d));
                stateMap.put("wp_fix", Double.valueOf(0.0d));
                if (d - stateMap.d("wp_post", 0.0d) > 40.0d) {
                    stateMap.put("wp_post", Double.valueOf(d));
                    view.postInvalidateDelayed(100L);
                    view.postInvalidateDelayed(470L);
                    return;
                }
                return;
            }
            double d3 = d - stateMap.d("wp_t", d);
            double d4 = stateMap.d("wp_fix", 0.0d);
            if (d4 < 1.0d && d3 >= 90.0d) {
                stateMap.put("wp_fix", Double.valueOf(1.0d));
                Reflect.call(obj, "invalidateDisplayList", new Object[0]);
                Log.once("glass re-recorded after its view stopped moving: " + view.getClass().getSimpleName());
                return;
            }
            if (d4 >= 2.0d || d4 < 1.0d || d3 < 450.0d) {
                return;
            }
            stateMap.put("wp_fix", Double.valueOf(2.0d));
            Reflect.call(obj, "invalidateDisplayList", new Object[0]);
        } catch (Throwable unused) {
        }
    }

    public static void prebuild(StateMap stateMap, View view, Object obj) {
        try {
            if (!stateMap.b("glass_tried") && stateMap.get("glass") == null) {
                stateMap.put("glass_tried", Boolean.TRUE);
                Object objMakeGlass = makeGlass(view, obj);
                stateMap.put("glass", objMakeGlass);
                if (objMakeGlass != null) {
                    glareStrokes(stateMap, objMakeGlass);
                    GlassKeeper.watch(stateMap, objMakeGlass, view);
                } else {
                    stateMap.put("glass_tried", null);
                    stateMap.put("glass_retry", Double.valueOf(SystemClock.uptimeMillis() + 150.0d));
                    GlassKeeper.later(view, 170L);
                }
            }
        } catch (Throwable thp9) {
            Util.err("prebuild", thp9);
        }
    }

    private static void rearm(StateMap stateMap, Object obj, View view) {
        try {
            Reflect.call(obj, "invalidateDisplayList", new Object[0]);
        } catch (Throwable unused) {
        }
        try {
            ensureLiquid(obj, view);
        } catch (Throwable unused2) {
        }
        stateMap.put("bg", null);
        stateMap.put("rad", null);
        stateMap.put("stroke_off", null);
    }

    public static Shine shine(boolean z) {
        return z ? SHINE_DARK : SHINE_LIGHT;
    }

    public static Object stockProvider(View view) {
        Field fieldJfield;
        Object obj;
        if (view == null) {
            return null;
        }
        try {
            if (!view.getClass().getName().contains("ActionBar")) {
                return null;
            }
            String[] strArr = {"glassDrawableMenu", "glassDrawable", "glassDrawableBack"};
            for (int i = 0; i < 3; i++) {
                Object objPf = Util.pf(view, strArr[i]);
                if (objPf != null && (fieldJfield = jfield(objPf, "colorProvider")) != null && (obj = fieldJfield.get(objPf)) != null) {
                    return obj;
                }
            }
            return null;
        } catch (Throwable thp10) {
            Util.err("stock_provider", thp10);
            return null;
        }
    }
}
