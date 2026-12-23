package com.itsrin.iosexp.chat;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.graphics.EdgeBlur;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ProfilePress {
    private static final long LONG_MS = 250;
    private static final long MAX_HOLD_MS = 30000;
    private static final float PULL_DP = 16.0f;
    private static final float RADIUS_DP = 23.0f;
    private static final float REF_DP = 46.0f;
    private static final float SWELL = 1.14f;
    private static final float TAP_SLOP_DP = 48.0f;
    private static float density;
    private static RadialGradient finger;
    private static final WeakHashMap<Object, State> SLOTS = new WeakHashMap<>();
    private static final WeakHashMap<View, State> VIEWS = new WeakHashMap<>();
    private static final Paint FILL = new Paint(1);
    private static final Paint LIGHT = new Paint(1);
    private static final Paint RIM = new Paint(1);
    private static final Path SHAPE = new Path();
    private static final Path SHIFTED = new Path();
    private static final Path CRESCENT = new Path();
    private static final RectF RECT = new RectF();
    private static final Matrix MATRIX = new Matrix();

    private static final class Frame implements Runnable {
        private final int gen;
        private final State s;
        private final int session = Lifecycle.current();
        private final View view;

        Frame(View view, State state, int i) {
            this.view = view;
            this.s = state;
            this.gen = i;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.gen == this.s.gen && Lifecycle.valid(this.session)) {
                SpringPhysics.Spring2D spring2D = this.s.spring;
                boolean zStep = spring2D.step();
                if (!this.view.isAttachedToWindow() || (!(this.s.down || zStep) || SystemClock.uptimeMillis() - this.s.tDown >= 25000)) {
                    this.s.down = false;
                    this.s.applied = false;
                    this.view.setScaleX(this.s.baseSx);
                    this.view.setScaleY(this.s.baseSy);
                    this.view.setTranslationX(this.s.baseTx);
                    this.view.setTranslationY(this.s.baseTy);
                    return;
                }
                float fCos = (float) Math.cos(spring2D.dragAngleRad);
                float fSin = (float) Math.sin(spring2D.dragAngleRad);
                float stretchX = spring2D.getStretchX(1.0f) - 1.0f;
                float stretchY = spring2D.getStretchY(1.0f) - 1.0f;
                this.view.setScaleX(this.s.baseSx * spring2D.scale * ((stretchX * fCos * fCos) + 1.0f + (stretchY * fSin * fSin)));
                this.view.setScaleY(this.s.baseSy * spring2D.scale * ((stretchX * fSin * fSin) + 1.0f + (stretchY * fCos * fCos)));
                this.view.setTranslationX(this.s.baseTx + spring2D.offsetX);
                this.view.setTranslationY(this.s.baseTy + spring2D.offsetY);
                this.view.postOnAnimation(this);
            }
        }
    }

    private static final class State {
        boolean applied;
        float baseSx;
        float baseSy;
        float baseTx;
        float baseTy;
        boolean down;
        int gen;
        boolean hapticDone;
        float maxDrag;
        SpringPhysics.Spring2D spring;
        long tDown;
        float touchX;
        double x0;
        double y0;

        private State() {
        }
    }

    private ProfilePress() {
    }

    public static boolean active(Object obj) {
        State state = SLOTS.get(obj);
        if (state == null) {
            return false;
        }
        return state.down || state.spring.step();
    }

    private static float clamp(float f, float f2, float f3) {
        if (f < f2) {
            return f2;
        }
        return f > f3 ? f3 : f;
    }

    public static double[] content(Object obj) {
        State state = SLOTS.get(obj);
        if (state == null || !active(obj)) {
            return null;
        }
        SpringPhysics.Spring2D spring2D = state.spring;
        return new double[]{((double) ((spring2D.scale - 1.0f) * 0.72f)) + 1.0d, spring2D.offsetX * 0.88f, spring2D.offsetY * 0.88f};
    }

    private static void crescent(Canvas canvas, float f, int i) {
        if (i <= 0) {
            return;
        }
        Path path = SHIFTED;
        Path path2 = SHAPE;
        path.set(path2);
        path.offset(EdgeBlur.EDGE_EXTRA_DP, f);
        Path path3 = CRESCENT;
        if (path3.op(path2, path, Path.Op.DIFFERENCE)) {
            Paint paint = FILL;
            paint.setColor((Math.min(255, i) << 24) | 16777215);
            canvas.drawPath(path3, paint);
        }
    }

    public static void down(Object obj, double d, double d2, double d3) {
        Object obj2;
        if (obj == null) {
            return;
        }
        try {
            obj2 = obj.getClass().getField("pid").get(obj);
        } catch (Throwable unused) {
            obj2 = null;
        }
        if (obj2 == null || "title".equals(obj2)) {
            SLOTS.remove(obj);
            return;
        }
        WeakHashMap<Object, State> weakHashMap = SLOTS;
        State state = weakHashMap.get(obj);
        if (state == null) {
            state = new State();
            weakHashMap.put(obj, state);
        }
        state.x0 = d;
        state.y0 = d2;
        press(state, clamp((((float) d3) - 0.5f) * 2.0f, -1.0f, 1.0f) * dp(RADIUS_DP));
    }

    private static float dp(float f) {
        if (density <= EdgeBlur.EDGE_EXTRA_DP) {
            density = Resources.getSystem().getDisplayMetrics().density;
        }
        return f * density;
    }

    private static void drag(State state, float f, float f2) {
        if (state.down) {
            state.maxDrag = Math.max(state.maxDrag, (float) Math.hypot(f, f2));
            float fDp = dp(RADIUS_DP);
            state.spring.drag(f, f2, state.touchX + f, ((-0.35f) * fDp) + f2, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, fDp);
        }
    }

    public static void frame(Object obj, View view) {
        State state = SLOTS.get(obj);
        if (state == null || view == null) {
            return;
        }
        if (state.down && !state.hapticDone) {
            state.hapticDone = true;
            if (SystemClock.uptimeMillis() - state.tDown < 120) {
                view.performHapticFeedback(3, 1);
            }
        }
        if (active(obj)) {
            view.postInvalidateOnAnimation();
        }
    }

    public static boolean highlight(Object obj, View view, Canvas canvas, String str, double d, double d2, double d3, double d4, double d5, boolean z, double d6) {
        Object objLookup = lookup(obj, "lq", str);
        State state = objLookup == null ? null : SLOTS.get(objLookup);
        if (state == null) {
            return false;
        }
        SpringPhysics.Spring2D spring2D = state.spring;
        float fClamp = clamp(spring2D.pressAmount, EdgeBlur.EDGE_EXTRA_DP, 1.0f);
        float fClamp2 = clamp((float) d5, EdgeBlur.EDGE_EXTRA_DP, 1.0f) * fClamp;
        if (active(objLookup) && view != null) {
            view.postInvalidateOnAnimation();
        }
        if (fClamp2 <= 0.02f || canvas == null) {
            return true;
        }
        float fDp = (float) d;
        float f = (float) d2;
        float fDp2 = (float) d3;
        float f2 = (float) d4;
        float f3 = spring2D.touchNormX;
        if (z) {
            float f4 = (fDp + fDp2) / 2.0f;
            float fDp3 = dp(2.5f);
            if (f3 >= EdgeBlur.EDGE_EXTRA_DP) {
                fDp2 -= fDp3;
                fDp = f4 - dp(2.0f);
            } else {
                fDp += fDp3;
                fDp2 = f4 + dp(2.0f);
            }
            f += fDp3;
            f2 -= fDp3;
        }
        float f5 = fDp2 - fDp;
        if (f5 < 2.0f) {
            return true;
        }
        float f6 = f2 - f;
        if (f6 < 2.0f) {
            return true;
        }
        float fMin = (Math.min(f5, f6) / 2.0f) * clamp((float) d6, EdgeBlur.EDGE_EXTRA_DP, 1.0f);
        RectF rectF = RECT;
        rectF.set(fDp, f, fDp2, f2);
        Path path = SHAPE;
        path.rewind();
        path.addRoundRect(rectF, fMin, fMin, Path.Direction.CW);
        Paint paint = FILL;
        paint.setColor((Math.round(26.0f * fClamp2) << 24) | 16777215);
        canvas.drawPath(path, paint);
        if (finger == null) {
            finger = new RadialGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, new int[]{1224736767, 419430399, 16777215}, new float[]{EdgeBlur.EDGE_EXTRA_DP, 0.55f, 1.0f}, Shader.TileMode.CLAMP);
        }
        float f7 = f6 / 2.0f;
        float f8 = ((fDp + fDp2) / 2.0f) + (f3 * (f5 / 2.0f) * 0.42f);
        float f9 = ((f + f2) / 2.0f) + (spring2D.touchNormY * f7 * 0.42f);
        float f10 = f7 * 0.88f;
        Matrix matrix = MATRIX;
        matrix.reset();
        matrix.setScale(f10, f10);
        matrix.postTranslate(f8, f9);
        finger.setLocalMatrix(matrix);
        Paint paint2 = LIGHT;
        paint2.setShader(finger);
        paint2.setAlpha(Math.min(255, Math.round(180.0f * fClamp2)));
        canvas.save();
        canvas.clipPath(path);
        canvas.drawCircle(f8, f9, f10, paint2);
        canvas.restore();
        crescent(canvas, dp(1.05f), Math.round(((30.0f * fClamp) + 96.0f) * fClamp2));
        crescent(canvas, -dp(0.7f), Math.round(((fClamp * 14.0f) + 44.0f) * fClamp2));
        Paint paint3 = RIM;
        paint3.setStyle(Paint.Style.STROKE);
        paint3.setStrokeWidth(dp(0.55f));
        paint3.setColor((Math.round(fClamp2 * 36.0f) << 24) | 16777215);
        canvas.drawPath(path, paint3);
        return true;
    }

    public static void jellyHaptic(View view, float f, float f2) {
        if (view == null || f2 <= f) {
            return;
        }
        view.performHapticFeedback(3, 1);
    }

    public static boolean keep(Object obj, View view) {
        State state = SLOTS.get(obj);
        return state != null && state.down && view != null && view.hasWindowFocus() && SystemClock.uptimeMillis() - state.tDown < MAX_HOLD_MS;
    }

    private static boolean lift(State state, boolean z) {
        if (!state.down) {
            return false;
        }
        state.down = false;
        boolean z2 = !z && state.maxDrag <= dp(TAP_SLOP_DP);
        state.spring.release(z2);
        return z2 && SystemClock.uptimeMillis() - state.tDown > LONG_MS;
    }

    private static Object lookup(Object obj, String str, String str2) {
        if (!(obj instanceof Map)) {
            return null;
        }
        Object obj2 = ((Map) obj).get(str);
        if (obj2 instanceof Map) {
            return ((Map) obj2).get(str2);
        }
        return null;
    }

    public static void move(Object obj, MotionEvent motionEvent) {
        State state = SLOTS.get(obj);
        if (state == null || motionEvent == null) {
            return;
        }
        drag(state, (float) (((double) motionEvent.getRawX()) - state.x0), (float) (((double) motionEvent.getRawY()) - state.y0));
    }

    public static boolean owns(Object obj) {
        return SLOTS.containsKey(obj);
    }

    public static double[] params(Object obj, Object obj2, String str) {
        State state = SLOTS.get(obj);
        if (state == null) {
            return null;
        }
        SpringPhysics.Spring2D spring2D = state.spring;
        spring2D.step();
        float fDp = dp(REF_DP);
        float fDp2 = dp(REF_DP);
        Object objLookup = lookup(obj2, "lq_rect", str);
        if (objLookup instanceof double[]) {
            double[] dArr = (double[]) objLookup;
            fDp = Math.max(1.0f, (float) (dArr[2] - dArr[0]));
            fDp2 = Math.max(1.0f, (float) (dArr[3] - dArr[1]));
        }
        float fCos = (float) Math.cos(spring2D.dragAngleRad);
        float fSin = (float) Math.sin(spring2D.dragAngleRad);
        float stretchX = spring2D.getStretchX(1.0f) - 1.0f;
        float stretchY = spring2D.getStretchY(1.0f) - 1.0f;
        return new double[]{0.0d, spring2D.offsetX, spring2D.offsetY, (((spring2D.scale * ((((stretchX * fCos) * fCos) + 1.0f) + ((stretchY * fSin) * fSin))) - 1.0f) * Math.min(1.0f, dp(REF_DP) / fDp)) + 1.0f, (((spring2D.scale * ((((stretchX * fSin) * fSin) + 1.0f) + ((stretchY * fCos) * fCos))) - 1.0f) * Math.min(1.0f, dp(REF_DP) / fDp2)) + 1.0f, 0.0d, 0.0d};
    }

    private static void press(State state, float f) {
        if (state.spring == null || !state.spring.isActive()) {
            state.spring = new SpringPhysics.Spring2D(PULL_DP, SWELL);
        }
        float fDp = dp(RADIUS_DP);
        state.down = true;
        state.hapticDone = false;
        state.maxDrag = EdgeBlur.EDGE_EXTRA_DP;
        state.tDown = SystemClock.uptimeMillis();
        state.touchX = f;
        state.spring.press(f, fDp * (-0.35f), EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, fDp);
    }

    public static void release(Object obj, boolean z) {
        State state = SLOTS.get(obj);
        if (state != null) {
            lift(state, z);
        }
    }

    public static void viewTouch(View view, MotionEvent motionEvent) {
        if (view == null || motionEvent == null) {
            return;
        }
        int actionMasked = motionEvent.getActionMasked();
        WeakHashMap<View, State> weakHashMap = VIEWS;
        State state = weakHashMap.get(view);
        if (actionMasked != 0) {
            if (state != null && actionMasked == 2) {
                drag(state, (float) (((double) motionEvent.getRawX()) - state.x0), (float) (((double) motionEvent.getRawY()) - state.y0));
                return;
            }
            if (state != null) {
                if (actionMasked == 1 || actionMasked == 3) {
                    if (lift(state, actionMasked == 3)) {
                        view.performHapticFeedback(0, 1);
                        return;
                    }
                    return;
                }
                return;
            }
            return;
        }
        if (state == null) {
            state = new State();
            weakHashMap.put(view, state);
        }
        if (!state.applied) {
            state.baseSx = view.getScaleX();
            state.baseSy = view.getScaleY();
            state.baseTx = view.getTranslationX();
            state.baseTy = view.getTranslationY();
            state.applied = true;
        }
        view.animate().cancel();
        state.x0 = motionEvent.getRawX();
        state.y0 = motionEvent.getRawY();
        press(state, clamp((motionEvent.getX() / Math.max(1.0f, view.getWidth())) - 0.5f, -0.5f, 0.5f) * 2.0f * dp(RADIUS_DP));
        view.performHapticFeedback(3, 1);
        int i = state.gen + 1;
        state.gen = i;
        view.postOnAnimation(new Frame(view, state, i));
    }
}
