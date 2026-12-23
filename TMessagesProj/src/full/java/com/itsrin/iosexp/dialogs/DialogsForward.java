package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsForward {
    private static final String ABCLS = "org.telegram.ui.ActionBar.ActionBar";
    private static long drawnAt;
    private static long lastTouch;
    private static final String[] PIDS = {"f_back", "f_search"};
    private static final StateMap I = new StateMap();
    private static final double[][] HIT = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 2, 4);
    private static final boolean[] HIT_ON = new boolean[2];
    private static final float[] SHIFT = new float[2];
    private static final WeakReference[] SHIFTED = {new WeakReference(null), new WeakReference(null)};
    private static final float[] PTX = new float[2];
    private static final float[] PTY = new float[2];
    private static final boolean[] PSC = new boolean[2];
    private static final float[][] LAST = new float[2][];
    private static final View[] STOCK = new View[2];
    private static final ArrayList<Object[]> TAKEN = new ArrayList<>();
    private static final Object NONE = new Object();
    private static final WeakHashMap<View, Object> FRAG = new WeakHashMap<>();
    private static WeakReference<View> barRef = new WeakReference<>(null);
    private static int pressed = -1;

    public static final class Draw extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if ((methodHookParam.thisObject instanceof View) && methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof Canvas)) {
                    DialogsForward.draw((View) methodHookParam.thisObject, (Canvas) methodHookParam.args[0]);
                }
            } catch (Throwable thp1) {
                Util.err("dlgfwd_draw", thp1);
            }
        }
    }

    private DialogsForward() {
    }

    private static void align(int i, View view, View view2, float f) {
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        view.getLocationInWindow(iArr);
        view2.getLocationInWindow(iArr2);
        float width = f - ((iArr2[0] - iArr[0]) + (view2.getWidth() / 2.0f));
        if (Math.abs(width) <= 0.5f) {
            return;
        }
        view2.setTranslationX(view2.getTranslationX() + width);
        float[] fArr = SHIFT;
        fArr[i] = fArr[i] + width;
        SHIFTED[i] = new WeakReference<>(view2);
    }

    private static void capsule(int i, View view, Object obj, Canvas canvas, View view2, int i2, int i3, int i4, int i5, int[] iArr) throws Throwable {
        STOCK[i] = view2;
        if (view2 == null || view2.getVisibility() != 0 || view2.getWidth() < 2 || view2.getAlpha() < 0.01f) {
            HIT_ON[i] = false;
            return;
        }
        stripSelectors(view2);
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, view2.getAlpha()));
        float fMax2 = Math.max(0.4f, Math.min(1.0f, view2.getScaleX()));
        if (!((PTX[i] == EdgeBlur.EDGE_EXTRA_DP && PTY[i] == EdgeBlur.EDGE_EXTRA_DP && !PSC[i]) ? false : true)) {
            unpress(i, view2);
            align(i, view, view2, (i2 + i4) / 2.0f);
        }
        String str = PIDS[i];
        int i6 = i3 - (i5 / 2);
        int i7 = i6 + i5;
        StateMap stateMap = I;
        double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, str, i2, i6, i4, i7, false);
        int iRint = (int) Math.rint(dArrLqRect[0]);
        int iRint2 = (int) Math.rint(dArrLqRect[1]);
        int iRint3 = (int) Math.rint(dArrLqRect[2]);
        int iRint4 = (int) Math.rint(dArrLqRect[3]);
        double[] dArr = HIT[i];
        int i8 = iArr[0];
        dArr[0] = i8 + i2;
        int i9 = iArr[1];
        dArr[1] = i9 + i6;
        dArr[2] = i8 + i4;
        dArr[3] = i9 + i7;
        HIT_ON[i] = fMax > 0.9f;
        try {
            glue(i, view2, LiquidPress.lqContent(stateMap, str, i5));
        } catch (Throwable unused) {
        }
        StateMap stateMap2 = I;
        if (stateMap2.info("h" + i) == null) {
            stateMap2.put("h" + i, new StateMap());
        }
        LAST[i] = new float[]{iRint, iRint2, iRint3, iRint4, fMax, fMax2, i2, i3, i4};
        paint(i, view, obj, canvas);
    }

    private static void ctx(View view, Object obj) {
        StateMap stateMap = I;
        if (stateMap.get("parent") == obj && stateMap.get("bar") == view) {
            return;
        }
        stateMap.put("parent", obj);
        stateMap.put("bar", view);
        stateMap.put("glass_tried", null);
        stateMap.put("h0", null);
        stateMap.put("h1", null);
    }

    static void draw(View view, Canvas canvas) throws Throwable {
        Object objFragmentOf = fragmentOf(view);
        if (objFragmentOf == null) {
            return;
        }
        if (!DialogsBar.on()) {
            unshift();
            off();
            return;
        }
        if (!view.isShown() || view.getWidth() < 2 || view.getHeight() < 2) {
            off();
            return;
        }
        try {
            Object objCall = Reflect.call(objFragmentOf, "getParentLayout", new Object[0]);
            if (objCall != null && StateMap.truthy(Reflect.call(objCall, "isActionBarInCrossfade", new Object[0]))) {
                off();
                return;
            }
        } catch (Throwable unused) {
        }
        ctx(view, objFragmentOf);
        barRef = new WeakReference<>(view);
        int width = view.getWidth();
        int iRowCenter = DialogsBar.rowCenter(view);
        int iDp = Util.dp(42.0d);
        int iDp2 = Util.dp(12.0d);
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        capsule(0, view, objFragmentOf, canvas, viewOf(Reflect.call(view, "getBackButton", new Object[0])), iDp2, iRowCenter, iDp2 + iDp, iDp, iArr);
        int i = width - iDp2;
        capsule(1, view, objFragmentOf, canvas, viewOf(Reflect.get(objFragmentOf, "searchItem")), i - iDp, iRowCenter, i, iDp, iArr);
        drawnAt = SystemClock.uptimeMillis();
        if (pressed >= 0 || System.currentTimeMillis() - lastTouch < 1000) {
            view.postInvalidateOnAnimation();
        }
    }

    private static void drawIcon(int i, Canvas canvas, int[] iArr) {
        View view = STOCK[i];
        if (view == null || view.getVisibility() != 0 || view.getWidth() < 2) {
            return;
        }
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, view.getAlpha()));
        if (fMax <= 0.01f) {
            return;
        }
        int[] iArr2 = new int[2];
        view.getLocationInWindow(iArr2);
        int iSave = canvas.save();
        try {
            canvas.translate(iArr2[0] - iArr[0], iArr2[1] - iArr[1]);
            canvas.scale(view.getScaleX(), view.getScaleY(), view.getWidth() / 2.0f, view.getHeight() / 2.0f);
            if (fMax < 0.99f) {
                canvas.saveLayerAlpha(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, view.getWidth(), view.getHeight(), (int) (fMax * 255.0f));
            }
            view.draw(canvas);
            canvas.restoreToCount(iSave);
        } catch (Throwable thp2) {
            canvas.restoreToCount(iSave);
            throw thp2;
        }
    }

    private static Object fragmentOf(View view) {
        Object obj = FRAG.get(view);
        if (obj == null) {
            try {
                obj = Reflect.get(view, "parentFragment");
                if (obj == null || !obj.getClass().getName().endsWith("DialogsActivity") || !StateMap.truthy(Reflect.get(obj, "onlySelect"))) {
                    obj = null;
                }
            } catch (Throwable unused) {
            }
            if (obj == null) {
                obj = NONE;
            }
            FRAG.put(view, obj);
        }
        if (obj == NONE) {
            return null;
        }
        return obj;
    }

    private static void glue(int i, View view, double[] dArr) {
        double d = dArr[0];
        double d2 = dArr[1];
        double d3 = dArr[2];
        double d4 = d - 1.0d;
        if (!(Math.abs(d4) > 0.001d || Math.abs(d2) > 0.05d || Math.abs(d3) > 0.05d)) {
            unpress(i, view);
            return;
        }
        float translationX = view.getTranslationX();
        float[] fArr = PTX;
        float f = (float) d2;
        view.setTranslationX((translationX - fArr[i]) + f);
        float translationY = view.getTranslationY();
        float[] fArr2 = PTY;
        float f2 = (float) d3;
        view.setTranslationY((translationY - fArr2[i]) + f2);
        fArr[i] = f;
        fArr2[i] = f2;
        WeakReference[] weakReferenceArr = SHIFTED;
        if (weakReferenceArr[i].get() != view) {
            weakReferenceArr[i] = new WeakReference<>(view);
        }
        if (Math.abs(d4) > 0.001d && view.getScaleX() > 0.99f) {
            float f3 = (float) d;
            view.setScaleX(f3);
            view.setScaleY(f3);
            PSC[i] = true;
            return;
        }
        boolean[] zArr = PSC;
        if (!zArr[i] || Math.abs(d4) > 0.001d) {
            return;
        }
        view.setScaleX(1.0f);
        view.setScaleY(1.0f);
        zArr[i] = false;
    }

    private static int hit(MotionEvent motionEvent) {
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        for (int i = 0; i < 2; i++) {
            if (HIT_ON[i]) {
                double[] dArr = HIT[i];
                double d = rawX;
                if (d >= dArr[0] && d <= dArr[2]) {
                    double d2 = rawY;
                    if (d2 >= dArr[1] && d2 <= dArr[3]) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.ActionBar.ActionBar", "dispatchDraw", new Draw());
    }

    private static void off() {
        boolean[] zArr = HIT_ON;
        zArr[0] = false;
        zArr[1] = false;
    }

    private static void outside(Canvas canvas, int i, View view, Object obj, int[] iArr, int i2, int i3, int i4, int i5) {
        int iSave = canvas.save();
        try {
            canvas.clipRect(i2, i3, i4, i5);
            paint(i, view, obj, canvas);
            drawIcon(i, canvas, iArr);
            canvas.restoreToCount(iSave);
        } catch (Throwable th) {
            canvas.restoreToCount(iSave);
            Util.err("dlg_forward", th);
        }
    }

    /* JADX WARN: Code duplicated, block: B:50:0x00c5  */
    static void overflow(View view, Canvas canvas) {
        Throwable th = null;
        Object objFragmentOf;
        int i;
        int i2;
        try {
            View view2 = barRef.get();
            if (view2 == null || view == null || !view2.isShown() || !DialogsBar.on() || SystemClock.uptimeMillis() - drawnAt > 50) {
                return;
            }
            int height = view2.getHeight();
            int width = view2.getWidth();
            if (height < 2 || width < 2 || (objFragmentOf = fragmentOf(view2)) == null) {
                return;
            }
            int[] iArr = new int[2];
            int[] iArr2 = new int[2];
            view.getLocationInWindow(iArr);
            view2.getLocationInWindow(iArr2);
            int iSave = canvas.save();
            try {
                canvas.translate(iArr2[0] - iArr[0], iArr2[1] - iArr[1]);
                int i3 = 0;
                while (i3 < 2) {
                    try {
                        float[] fArr = LAST[i3];
                        if (!HIT_ON[i3] || fArr == null) {
                            i3 = i3;
                            i2 = iSave;
                        } else {
                            float f = fArr[3];
                            float f2 = height;
                            if (f > f2 || fArr[1] < EdgeBlur.EDGE_EXTRA_DP) {
                                if (f > f2) {
                                    i2 = iSave;
                                    try {
                                        outside(canvas, i3, view2, objFragmentOf, iArr2, 0, height, width, ((int) Math.ceil(f)) + 2);
                                    } catch (Throwable thp4) {
                                        thp4 = thp4;
                                        i = i2;
                                        canvas.restoreToCount(i);
                                        throw thp4;
                                    }
                                } else {
                                    i2 = iSave;
                                }
                                float f3 = fArr[1];
                                if (f3 < EdgeBlur.EDGE_EXTRA_DP) {
                                    outside(canvas, i3, view2, objFragmentOf, iArr2, 0, ((int) Math.floor(f3)) - 2, width, 0);
                                }
                            } else {
                                i3 = i3;
                                i2 = iSave;
                            }
                        }
                        i3++;
                        iSave = i2;
                    } catch (Throwable th2) {
                        th = th2;
                        i2 = iSave;
                    }
                }
                canvas.restoreToCount(iSave);
            } catch (Throwable th3) {
                th = th3;
                i = iSave;
            }
        } catch (Throwable th4) {
            Util.err("dlgfwd_overflow", th4);
        }
    }

    private static void paint(int i, View view, Object obj, Canvas canvas) throws Throwable {
        Throwable th = null;
        Canvas canvas2;
        int i2;
        float[] fArr = LAST[i];
        if (fArr == null || obj == null) {
            return;
        }
        StateMap stateMap = I;
        StateMap stateMapInfo = stateMap.info("h" + i);
        if (stateMapInfo == null) {
            return;
        }
        int i3 = (int) fArr[0];
        int i4 = (int) fArr[1];
        int i5 = (int) fArr[2];
        int i6 = (int) fArr[3];
        float f = fArr[4];
        float f2 = fArr[5];
        int iSave = canvas.save();
        if (f2 >= 0.999f) {
            double d = f;
            GlassPill.drawPill(stateMapInfo, view, obj, canvas, i3, i4, i5, i6, true, d, null);
            LiquidPress.lqHighlight(stateMap, view, canvas, PIDS[i], i3, i4, i5, i6, d, false);
            canvas.restoreToCount(iSave);
            return;
        }
        try {
            canvas.scale(f2, f2, (fArr[6] + fArr[8]) / 2.0f, fArr[7]);
            double d2 = f;
            try {
                GlassPill.drawPill(stateMapInfo, view, obj, canvas, i3, i4, i5, i6, true, d2, null);
                try {
                    LiquidPress.lqHighlight(stateMap, view, canvas, PIDS[i], i3, i4, i5, i6, d2, false);
                } catch (Throwable unused) {
                }
                canvas.restoreToCount(iSave);
                return;
            } catch (Throwable thp5) {
                thp5 = thp5;
                canvas2 = canvas;
                i2 = iSave;
            }
        } catch (Throwable th2) {
            th = th2;
            i2 = iSave;
            canvas2 = canvas;
        }
        canvas2.restoreToCount(i2);
        throw th;
    }

    private static void stripSelectors(View view) {
        if (view == null) {
            return;
        }
        try {
            if (view.getBackground() != null) {
                TAKEN.add(new Object[]{view, view.getBackground()});
                view.setBackground(null);
            }
        } catch (Throwable unused) {
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                stripSelectors(viewGroup.getChildAt(i));
            }
        }
    }

    public static void touch(MotionEvent motionEvent, int i) {
        int iHit;
        try {
            View view = barRef.get();
            if (i == 0) {
                pressed = -1;
                if (view == null || !view.isShown() || !DialogsBar.on() || (iHit = hit(motionEvent)) < 0) {
                    return;
                }
                pressed = iHit;
                double[] dArr = HIT[iHit];
                double rawX = motionEvent.getRawX();
                double d = dArr[0];
                LiquidPress.lqDown(I, PIDS[iHit], motionEvent.getRawX(), motionEvent.getRawY(), Math.max(0.0d, Math.min(1.0d, (rawX - d) / Math.max(1.0d, dArr[2] - d))), dArr[2] - dArr[0]);
            } else {
                int i2 = pressed;
                if (i2 < 0) {
                    return;
                }
                if (i == 2) {
                    LiquidPress.lqMoveTo(I, PIDS[i2], motionEvent);
                } else if (i == 1 || i == 3) {
                    LiquidPress.lqUp(I, PIDS[i2]);
                    pressed = -1;
                }
            }
            lastTouch = System.currentTimeMillis();
            if (view != null) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable thp6) {
            pressed = -1;
            Util.err("dlgfwd_touch", thp6);
        }
    }

    public static void unloadAll() {
        for (Object[] objArr : TAKEN) {
            try {
                View view = (View) objArr[0];
                if (view.getBackground() == null) {
                    view.setBackground((Drawable) objArr[1]);
                }
            } catch (Throwable unused) {
            }
        }
        TAKEN.clear();
        float[][] fArr = LAST;
        fArr[0] = null;
        fArr[1] = null;
        View[] viewArr = STOCK;
        viewArr[0] = null;
        viewArr[1] = null;
        unshift();
        off();
        pressed = -1;
        I.clear();
        FRAG.clear();
        barRef = new WeakReference<>(null);
    }

    private static void unpress(int i, View view) {
        float[] fArr = PTX;
        if (fArr[i] != EdgeBlur.EDGE_EXTRA_DP || PTY[i] != EdgeBlur.EDGE_EXTRA_DP) {
            view.setTranslationX(view.getTranslationX() - fArr[i]);
            float translationY = view.getTranslationY();
            float[] fArr2 = PTY;
            view.setTranslationY(translationY - fArr2[i]);
            fArr[i] = 0.0f;
            fArr2[i] = 0.0f;
        }
        boolean[] zArr = PSC;
        if (zArr[i]) {
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
            zArr[i] = false;
        }
    }

    private static void unshift() {
        for (int i = 0; i < 2; i++) {
            View view = (View) SHIFTED[i].get();
            if (view != null) {
                try {
                    unpress(i, view);
                } catch (Throwable unused) {
                }
            }
            if (view != null) {
                float[] fArr = SHIFT;
                if (fArr[i] != EdgeBlur.EDGE_EXTRA_DP) {
                    try {
                        view.setTranslationX(view.getTranslationX() - fArr[i]);
                    } catch (Throwable unused2) {
                    }
                }
            }
            SHIFT[i] = 0.0f;
            SHIFTED[i] = new WeakReference<>(null);
        }
    }

    private static View viewOf(Object obj) {
        if (obj instanceof View) {
            return (View) obj;
        }
        return null;
    }
}
