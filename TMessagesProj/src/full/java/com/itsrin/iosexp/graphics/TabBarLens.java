package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.utils.LensMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TabBarLens {
    public static final double HANG_TIME = 0.22d;
    public static final double IMMEDIATE_WINDOW = 0.1d;
    public static final float INNER_INSET_DP = 4.0f;
    public static final float LIFTED_INSET_DP = 4.0f;
    public static final float LIFTED_ITEM_SCALE = 1.15f;
    public static final double LIFT_RESPONSE = 0.25d;
    public static final double MAX_CARRIED_SPEED_DP = 3000.0d;
    public static final double MIN_IMMEDIATE_INTERVAL = 0.03d;
    public static final long RETRY_DELAY_MS = 280;
    public static final int RETRY_MAX = 4;
    public static final String[] LAYOUTS = {"org.telegram.ui.MainTabsLayout", "org.telegram.ui.Components.MainTabsLayout"};
    public static final int[] RIM_COLORS = {-520093697, 822083583, 822083583, -1593835521};
    public static final float[] RIM_POS = {EdgeBlur.EDGE_EXTRA_DP, 0.35f, 0.65f, 1.0f};
    public static final WeakHashMap<Object, S> STATE = new WeakHashMap<>();

    static final class RetrySelect implements Runnable {
        final ViewGroup g;
        final View item;
        final int session = Lifecycle.current();
        final S st;

        RetrySelect(S s, ViewGroup viewGroup, View view) {
            this.st = s;
            this.g = viewGroup;
            this.item = view;
        }

        /* JADX WARN: Code duplicated, block: B:15:0x003d  */
        @Override // java.lang.Runnable
        public void run() {
            if (Lifecycle.valid(this.session)) {
                View view = this.st.intended;
                View view2 = this.item;
                if (view != view2) {
                    return;
                }
                view2.performClick();
                TabBarLens.resync(this.g, this.item);
                if (TabBarLens.selectedTab(this.g) != this.item) {
                    S s = this.st;
                    int i = s.retryN - 1;
                    s.retryN = i;
                    if (i > 0) {
                        this.g.postDelayed(this, 280L);
                    } else {
                        this.st.intended = null;
                    }
                } else {
                    this.st.intended = null;
                }
                this.g.invalidate();
            }
        }
    }

    public static final class S {
        public boolean clickOnUp;
        public View clickTarget;
        public float curX;
        public View downItem;
        public float downX;
        public boolean drawn;
        public boolean engaged;
        public int errors;
        public float fillB;
        public boolean fillDark;
        public boolean flexActive;
        public float glassK;
        public Object gpu;
        public boolean gpuOff;
        public int imN;
        public View intended;
        public View itemAt;
        public float itemLen;
        public double lastNow;
        public float liftScale;
        public double liftTs;
        public boolean lifted;
        public boolean moved;
        public boolean pressing;
        public float restAlpha;
        public int retryN;
        public float rimB;
        public boolean rimBuilt;
        public float rimL;
        public float rimR;
        public float rimT;
        public int saveCount;
        public boolean saved;
        public LensMath.Seg seg;
        public View selectedAtDown;
        public float startX;
        public boolean stockLong;
        public View tapTarget;
        public View visualItem;
        public double unliftAt = -1.0d;
        public final LensMath.Spring size = new LensMath.Spring(0.0d);
        public final LensMath.Tween width = new LensMath.Tween(0.0d);
        public final LensMath.Tween restA = new LensMath.Tween(1.0d);
        public final LensMath.Tween scaleT = new LensMath.Tween(1.0d);
        public final double[] imT = new double[32];
        public final double[] imX = new double[32];
        public LensMath.Motion motion = new LensMath.Motion();
        public final LensMath.FlexAnimator anim = new LensMath.FlexAnimator();
        public final RectF lens = new RectF();
        public final Path path = new Path();
        public final Paint fill = new Paint(1);
        public final Paint rim = new Paint(1);
        public final Paint pill = new Paint(1);
        public float fillT = Float.NaN;
    }

    public static void advance(S s, ViewGroup viewGroup, double d) {
        double d2;
        double dMax = s.lastNow == 0.0d ? 0.016666666666666666d : Math.max(0.001d, Math.min(d - s.lastNow, 0.05d));
        s.lastNow = d;
        float fDensity = Util.density();
        if (!s.pressing && s.lifted && d >= s.unliftAt && s.unliftAt > 0.0d) {
            s.lifted = false;
            s.restA.go(1.0d, d, 0.4d, LensMath.MOVE);
        }
        s.size.step(s.lifted ? 1.0d : 0.0d, 0.25d, 1.0d, dMax);
        if (!s.lifted && !s.pressing && s.flexActive && s.size.settled(0.0d)) {
            s.flexActive = false;
        }
        float f = (float) s.size.x;
        float fValue = ((float) s.width.value(d)) + (dp(4.0f) * 4.0f * f);
        float fMax = Math.max(dp(30.0f), (viewGroup.getHeight() - viewGroup.getPaddingTop()) - viewGroup.getPaddingBottom()) + (dp(4.0f) * 4.0f * f);
        double d3 = fValue / fDensity;
        double d4 = fMax / fDensity;
        double dPosition = s.seg != null ? s.seg.position(d) : viewGroup.getWidth() / 2.0f;
        LensMath.Flex flex = new LensMath.Flex();
        if (s.flexActive) {
            d2 = d4;
            s.motion.add(dPosition / ((double) fDensity), 0.0d, d);
            flex = LensMath.target(d3, d2, s.motion.vx, 0.0d, s.motion.ax, 0.0d);
        } else {
            d2 = d4;
        }
        s.anim.step(flex, d3, d2, s.flexActive, dMax);
        float paddingTop = viewGroup.getPaddingTop() + (((viewGroup.getHeight() - viewGroup.getPaddingTop()) - viewGroup.getPaddingBottom()) / 2.0f);
        float f2 = ((float) dPosition) + (((float) s.anim.sx) * ((float) s.anim.dx) * fDensity);
        float f3 = paddingTop + (((float) s.anim.sy) * ((float) s.anim.dy) * fDensity);
        float f4 = (fValue * ((float) s.anim.sx)) / 2.0f;
        float f5 = (fMax * ((float) s.anim.sy)) / 2.0f;
        s.lens.set(f2 - f4, f3 - f5, f2 + f4, f3 + f5);
        s.lens.intersect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, viewGroup.getWidth(), viewGroup.getHeight());
        s.glassK = clamp(f, EdgeBlur.EDGE_EXTRA_DP, 1.0f);
        s.liftScale = (float) s.scaleT.value(d);
        s.restAlpha = (float) s.restA.value(d);
    }

    public static void begin(S s, ViewGroup viewGroup, View view, float f, double d) {
        s.pressing = true;
        s.moved = false;
        s.stockLong = false;
        s.downX = f;
        s.downItem = view;
        s.itemAt = view;
        s.selectedAtDown = selectedTab(viewGroup);
        s.intended = null;
        s.tapTarget = null;
        s.itemLen = itemWidth(view);
        s.startX = itemLeft(view) - dp(4.0f);
        s.curX = s.startX;
        engage(s, viewGroup, view, d);
        s.lifted = true;
        s.liftTs = d;
        s.unliftAt = -1.0d;
        if (!s.flexActive) {
            s.flexActive = true;
            s.motion = new LensMath.Motion();
        }
        s.scaleT.go(1.149999976158142d, d, 0.4d, LensMath.MOVE);
        s.restA.go(0.0d, d, 0.4d, LensMath.MOVE);
        s.width.go(s.itemLen, d, 0.4d, LensMath.MOVE);
        moveLens(s, dragCenter(s, viewGroup), d, true);
        viewGroup.invalidate();
    }

    public static float centerFor(ViewGroup viewGroup, float f, float f2) {
        return Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(f, viewGroup.getWidth() - f2)) + (f2 * 0.5f);
    }

    public static float clamp(float f, float f2, float f3) {
        if (f < f2) {
            return f2;
        }
        return f > f3 ? f3 : f;
    }

    public static void clear() {
        STATE.clear();
    }

    public static void disengage(S s, ViewGroup viewGroup) {
        s.engaged = false;
        s.drawn = false;
        s.seg = null;
        s.imN = 0;
        if (!flag(Reflect.get(viewGroup, "drawCustomSelector"))) {
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                Reflect.call(viewGroup.getChildAt(i), "setSkipDrawSelector", Boolean.FALSE);
            }
        }
        viewGroup.invalidate();
    }

    public static float dp(float f) {
        return f * Util.density();
    }

    public static float dragCenter(S s, ViewGroup viewGroup) {
        return centerFor(viewGroup, s.curX, s.itemLen + (dp(4.0f) * 2.0f));
    }

    public static void drawLens(S s, ViewGroup viewGroup, Canvas canvas) {
        boolean zDraw;
        int iIntValue;
        RectF rectF = s.lens;
        float fMin = Math.min(rectF.width(), rectF.height()) / 2.0f;
        if (s.restAlpha > 0.005f) {
            View viewSelectedTab = s.selectedAtDown != null ? s.selectedAtDown : selectedTab(viewGroup);
            Object obj = viewSelectedTab != null ? Reflect.get(viewSelectedTab, "colorSelected") : null;
            if (obj instanceof Integer) {
                iIntValue = ((Integer) obj).intValue();
            } else {
                iIntValue = Util.dark() ? -1 : -16777216;
            }
            s.pill.setColor(iIntValue);
            s.pill.setAlpha((int) (s.restAlpha * 22.95f));
            canvas.drawRoundRect(rectF, fMin, fMin, s.pill);
        }
        if (Build.VERSION.SDK_INT < 33 || s.gpuOff || !canvas.isHardwareAccelerated()) {
            zDraw = false;
        } else {
            try {
                zDraw = TabBarLensGpu.Gpu.draw(s, viewGroup, canvas);
            } catch (Throwable thp1) {
                s.gpuOff = true;
                Log.w("tablens gpu (canvas lens used instead)", thp1);
                zDraw = false;
            }
        }
        if (zDraw) {
            return;
        }
        soft(s, viewGroup, canvas);
    }

    public static void end(S s, ViewGroup viewGroup, float f, float f2, boolean z, double d) {
        View view;
        View viewItemNearest;
        boolean z2 = false;
        s.pressing = false;
        if (z) {
            view = s.itemAt != null ? s.itemAt : s.downItem;
        } else {
            view = s.selectedAtDown;
        }
        if (z && s.itemAt != null && (viewItemNearest = itemNearest(viewGroup, f)) != null) {
            view = viewItemNearest;
        }
        if (view == null) {
            view = s.downItem;
        }
        View view2 = view;
        if (view2 != null) {
            s.width.go(itemWidth(view2), d, 0.4d, LensMath.MOVE);
            moveLens(s, itemCenter(viewGroup, view2), d, true);
        }
        s.scaleT.go(1.0d, d, 0.4d, LensMath.MOVE);
        s.unliftAt = Math.max(d, s.liftTs + 0.22d) + 0.008333333333333333d;
        if (z && s.moved && !s.stockLong && view2 != null) {
            if (s.downItem != null && f >= s.downItem.getLeft() && f <= s.downItem.getRight() && f2 >= s.downItem.getTop() && f2 <= s.downItem.getBottom()) {
                z2 = true;
            }
            if (view2 != s.downItem || !z2) {
                s.clickOnUp = true;
                s.clickTarget = view2;
            }
        }
        if (z && !s.moved && !s.stockLong && view2 != null) {
            s.tapTarget = view2;
        }
        viewGroup.invalidate();
    }

    public static void engage(S s, ViewGroup viewGroup, View view, double d) {
        if (s.engaged) {
            return;
        }
        s.engaged = true;
        if (s.selectedAtDown != null) {
            view = s.selectedAtDown;
        }
        s.seg = LensMath.Seg.resting(itemCenter(viewGroup, view), d);
        s.imN = 0;
        s.width.jump(itemWidth(view));
        s.restA.jump(1.0d);
        s.scaleT.jump(1.0d);
        s.size.x = 0.0d;
        s.size.v = 0.0d;
        s.anim.reset();
        s.motion = new LensMath.Motion();
        s.flexActive = false;
        s.lastNow = 0.0d;
    }

    public static boolean flag(Object obj) {
        return (obj instanceof Boolean) && ((Boolean) obj).booleanValue();
    }

    public static boolean idle(S s, double d) {
        return !s.pressing && !s.lifted && s.size.settled(0.0d) && (s.seg == null || s.seg.endTime() <= d) && !s.flexActive && s.anim.isSettled() && s.restA.done(d) && s.scaleT.done(d) && s.width.done(d);
    }

    public static int install() {
        if (Build.VERSION.SDK_INT < 29) {
            return 0;
        }
        int iAll = 0;
        for (String str : LAYOUTS) {
            iAll = iAll + Hooks.all(str, "dispatchDraw", new TabBarLensHooks.Draw()) + Hooks.all(str, "dispatchTouchEvent", new TabBarLensHooks.Touch());
        }
        return iAll;
    }

    public static void intentSelect(S s, ViewGroup viewGroup, View view) {
        s.intended = view;
        s.retryN = 4;
        view.performClick();
        resync(viewGroup, view);
        if (selectedTab(viewGroup) == view) {
            s.intended = null;
        } else {
            viewGroup.postDelayed(new RetrySelect(s, viewGroup, view), 280L);
        }
        viewGroup.invalidate();
    }

    public static float itemCenter(ViewGroup viewGroup, View view) {
        return centerFor(viewGroup, itemLeft(view) - dp(4.0f), itemWidth(view) + (dp(4.0f) * 2.0f));
    }

    public static float itemLeft(View view) {
        return view.getX() - ((itemWidth(view) - view.getWidth()) * 0.5f);
    }

    public static View itemNearest(ViewGroup viewGroup, float f) {
        View view = null;
        float f2 = Float.MAX_VALUE;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getVisibility() == 0) {
                float fAbs = Math.abs(f - (childAt.getX() + (childAt.getWidth() * 0.5f)));
                if (fAbs < f2) {
                    view = childAt;
                    f2 = fAbs;
                }
            }
        }
        return view;
    }

    public static View itemUnder(ViewGroup viewGroup, float f, float f2) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getVisibility() == 0 && f >= childAt.getLeft() && f <= childAt.getRight() && f2 >= childAt.getTop() && f2 <= childAt.getBottom()) {
                return childAt;
            }
        }
        return null;
    }

    public static float itemWidth(View view) {
        float width = view.getWidth();
        float height = view.getHeight();
        return width < height ? 1.2f * height : width;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0068  */
    public static double lensVelocity(S s, double d) {
        double dMax;
        if (s.seg != null && d < s.seg.endTime()) {
            dMax = s.seg.velocity(d);
        } else if (s.imN > 1) {
            int i = -1;
            int i2 = -1;
            for (int i3 = 0; i3 < s.imN; i3++) {
                if (d - s.imT[i3] <= 0.1d) {
                    if (i < 0) {
                        i = i3;
                    }
                    i2 = i3;
                }
            }
            if (i < 0 || i2 <= i || d - s.imT[i2] > 0.05d) {
                dMax = 0.0d;
            } else {
                dMax = (s.imX[i2] - s.imX[i]) / Math.max(s.imT[i2] - s.imT[i], 0.03d);
            }
        } else {
            dMax = 0.0d;
        }
        double dDensity = ((double) Util.density()) * 3000.0d;
        return Math.max(-dDensity, Math.min(dDensity, dMax));
    }

    /* JADX WARN: Code duplicated, block: B:24:0x008f  */
    public static void liftedItems(S s, ViewGroup viewGroup, Canvas canvas, float f) {
        boolean zSelectedStyle;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getVisibility() == 0) {
                float alpha = childAt.getAlpha();
                if (alpha >= 0.01f) {
                    int iSave = canvas.save();
                    canvas.translate(childAt.getX(), childAt.getY());
                    float scaleX = childAt.getScaleX() * f;
                    canvas.scale(scaleX, scaleX, childAt.getWidth() / 2.0f, childAt.getHeight() / 2.0f);
                    if (alpha < 0.99f) {
                        canvas.saveLayerAlpha(-childAt.getWidth(), -childAt.getHeight(), childAt.getWidth() * 2.0f, childAt.getHeight() * 2.0f, (int) (alpha * 255.0f));
                    }
                    try {
                        zSelectedStyle = selectedStyle(s, childAt, canvas);
                    } catch (Throwable thp2) {
                        Log.w("tablens selected style", thp2);
                        zSelectedStyle = false;
                    }
                    if (!zSelectedStyle) {
                        childAt.draw(canvas);
                    }
                    canvas.restoreToCount(iSave);
                }
            }
        }
    }

    public static void move(S s, ViewGroup viewGroup, float f, double d) {
        s.curX = s.startX + (f - s.downX);
        if (Math.abs(f - s.downX) > ViewConfiguration.get(viewGroup.getContext()).getScaledTouchSlop()) {
            s.moved = true;
        }
        View viewItemNearest = itemNearest(viewGroup, f);
        if (viewItemNearest != null) {
            s.itemAt = viewItemNearest;
        }
        moveLens(s, dragCenter(s, viewGroup), d, false);
        viewGroup.invalidate();
    }

    public static void moveLens(S s, double d, double d2, boolean z) {
        if (s.seg == null || Math.abs(s.seg.to - d) >= 0.01d) {
            double dPosition = s.seg != null ? s.seg.position(d2) : d;
            if (!z || Math.abs(dPosition - d) <= 0.01d) {
                s.seg = LensMath.Seg.resting(d, d2);
                recordImmediate(s, d2, d);
            } else {
                s.seg = new LensMath.Seg(dPosition, d, d2, 0.4d, LensMath.MOVE, lensVelocity(s, d2));
                s.imN = 0;
            }
        }
    }

    public static double now() {
        return System.nanoTime() / 1.0E9d;
    }

    public static float num(Object obj) {
        return obj instanceof Number ? ((Number) obj).floatValue() : EdgeBlur.EDGE_EXTRA_DP;
    }

    public static void off() {
        ArrayList arrayList = new ArrayList();
        WeakHashMap<Object, S> weakHashMap = STATE;
        synchronized (weakHashMap) {
            try {
                arrayList.addAll(weakHashMap.keySet());
            } catch (Throwable thp3) {
                throw thp3;
            }
        }
        if (arrayList.isEmpty()) {
            return;
        }
        weakHashMap.clear();
        for (Object obj : arrayList) {
            try {
                if (obj instanceof View) {
                    ((View) obj).invalidate();
                }
            } catch (Throwable th2) {
                Util.err("tablens_off", th2);
            }
        }
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_tab_lens", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static void recordImmediate(S s, double d, double d2) {
        if (s.imN == s.imT.length) {
            System.arraycopy(s.imT, 1, s.imT, 0, s.imN - 1);
            System.arraycopy(s.imX, 1, s.imX, 0, s.imN - 1);
            s.imN--;
        }
        s.imT[s.imN] = d;
        s.imX[s.imN] = d2;
        s.imN++;
        int i = 0;
        while (i < s.imN && d - s.imT[i] > 0.1d) {
            i++;
        }
        if (i > 0) {
            System.arraycopy(s.imT, i, s.imT, 0, s.imN - i);
            System.arraycopy(s.imX, i, s.imX, 0, s.imN - i);
            s.imN -= i;
        }
    }

    static void resync(ViewGroup viewGroup, View view) {
        try {
            Reflect.call(viewGroup, "setTabSelected", view, Boolean.TRUE);
        } catch (Throwable unused) {
        }
    }

    public static void selectVisual(S s, ViewGroup viewGroup, View view) {
        if (s.visualItem == view) {
            return;
        }
        s.visualItem = view;
        Reflect.call(viewGroup, "setTabSelected", view, Boolean.TRUE);
    }

    public static boolean selectedStyle(S s, View view, Canvas canvas) {
        Object obj = Reflect.get(view, "textView");
        Object obj2 = Reflect.get(view, "imageView");
        Object obj3 = Reflect.get(view, "colorSelected");
        Object obj4 = Reflect.get(view, "colorSelectedText");
        if (!(obj instanceof TextView) || !(obj2 instanceof ImageView) || !(obj3 instanceof Integer) || !(obj4 instanceof Integer)) {
            return false;
        }
        TextView textView = (TextView) obj;
        ImageView imageView = (ImageView) obj2;
        int currentTextColor = textView.getCurrentTextColor();
        ColorFilter colorFilter = imageView.getColorFilter();
        try {
            if (currentTextColor != ((Integer) obj4).intValue()) {
                textView.setTextColor(((Integer) obj4).intValue());
            }
            imageView.setColorFilter(new PorterDuffColorFilter(((Integer) obj3).intValue(), PorterDuff.Mode.SRC_IN));
            view.draw(canvas);
            textView.setTextColor(currentTextColor);
            imageView.setColorFilter(colorFilter);
            return true;
        } catch (Throwable thp4) {
            textView.setTextColor(currentTextColor);
            imageView.setColorFilter(colorFilter);
            throw thp4;
        }
    }

    public static View selectedTab(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null && childAt.getVisibility() == 0 && flag(Reflect.call(childAt, "isTabSelected", new Object[0]))) {
                return childAt;
            }
        }
        return null;
    }

    public static void soft(S s, ViewGroup viewGroup, Canvas canvas) {
        boolean zDark = Util.dark();
        RectF rectF = s.lens;
        float fMin = Math.min(rectF.width(), rectF.height()) / 2.0f;
        float fDensity = Util.density();
        float f = s.glassK;
        int iSave = canvas.save();
        s.path.reset();
        s.path.addRoundRect(rectF, fMin, fMin, Path.Direction.CW);
        canvas.clipPath(s.path);
        liftedItems(s, viewGroup, canvas, s.liftScale);
        canvas.restoreToCount(iSave);
        if (f <= 0.01f) {
            return;
        }
        if (s.fillT != rectF.top || s.fillB != rectF.bottom || s.fillDark != zDark) {
            s.fillT = rectF.top;
            s.fillB = rectF.bottom;
            s.fillDark = zDark;
            s.fill.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, rectF.top, EdgeBlur.EDGE_EXTRA_DP, rectF.bottom, zDark ? 486539263 : 234881024, zDark ? 150994943 : 83886080, Shader.TileMode.CLAMP));
        }
        int i = (int) (f * 255.0f);
        s.fill.setAlpha(i);
        canvas.drawRoundRect(rectF, fMin, fMin, s.fill);
        s.rim.setStrokeWidth(Math.max(1.0f, fDensity * 1.1f));
        if (!s.rimBuilt || s.rimL != rectF.left || s.rimT != rectF.top || s.rimR != rectF.right || s.rimB != rectF.bottom) {
            s.rimBuilt = true;
            s.rimL = rectF.left;
            s.rimT = rectF.top;
            s.rimR = rectF.right;
            s.rimB = rectF.bottom;
            s.rim.setShader(new LinearGradient(rectF.left, rectF.top, rectF.right, rectF.bottom, RIM_COLORS, RIM_POS, Shader.TileMode.CLAMP));
        }
        s.rim.setAlpha(i);
        float strokeWidth = s.rim.getStrokeWidth() / 2.0f;
        float f2 = fMin - strokeWidth;
        canvas.drawRoundRect(rectF.left + strokeWidth, rectF.top + strokeWidth, rectF.right - strokeWidth, rectF.bottom - strokeWidth, f2, f2, s.rim);
    }

    public static S state(Object obj) {
        WeakHashMap<Object, S> weakHashMap = STATE;
        S s = weakHashMap.get(obj);
        if (s != null) {
            return s;
        }
        S s2 = new S();
        s2.rim.setStyle(Paint.Style.STROKE);
        weakHashMap.put(obj, s2);
        return s2;
    }
}
