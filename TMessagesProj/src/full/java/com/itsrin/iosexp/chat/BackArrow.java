package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class BackArrow {
    private static final WeakHashMap<Object, StateMap> STATE = new WeakHashMap<>();
    private static int backResId;

    public static final class Chevron extends Drawable {
        private final Paint p;

        public Chevron() {
            Paint paint = new Paint(1);
            this.p = paint;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Util.density() * 2.0f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(-1);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float fDensity = Util.density();
            float f = (-7.25f) * fDensity;
            float f2 = fDensity * 0.25f;
            float strokeWidth = (7.0f * fDensity) - (this.p.getStrokeWidth() / 4.0f);
            canvas.save();
            canvas.translate((bounds.exactCenterX() + (3.5f * fDensity)) - (fDensity * 0.66f), bounds.exactCenterY());
            canvas.drawLine(f, f2, EdgeBlur.EDGE_EXTRA_DP, -strokeWidth, this.p);
            canvas.drawLine(f, -f2, EdgeBlur.EDGE_EXTRA_DP, strokeWidth, this.p);
            canvas.restore();
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return Util.dp(24.0d);
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return Util.dp(24.0d);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            this.p.setAlpha(i);
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.p.setColorFilter(colorFilter);
            invalidateSelf();
        }
    }

    public static final class Draw extends XC_MethodHook {
        public Draw() {
            super(20);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (BackArrow.on() && methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof Canvas)) {
                    Object obj = methodHookParam.thisObject;
                    if (BackChip.isBackDrawable(obj)) {
                        StateMap stateMapState = BackArrow.state(obj);
                        stateMapState.put("col", Integer.valueOf(Util.safeInt(Reflect.get(obj, "color"), Util.themeColor("key_actionBarDefaultIcon", -1))));
                        stateMapState.put("rcol", Integer.valueOf(Util.safeInt(Reflect.get(obj, "rotatedColor"), -9079435)));
                        Object obj2 = Reflect.get(obj, "alpha");
                        double dMax = obj2 instanceof Number ? Math.max(0.0d, Math.min(1.0d, ((Number) obj2).doubleValue() / 255.0d)) : 1.0d;
                        if (dMax <= 0.0d) {
                            methodHookParam.setResult((Object) null);
                            return;
                        }
                        boolean zDrawChevron = BackChip.drawChevron(obj, stateMapState, (Canvas) methodHookParam.args[0], dMax);
                        methodHookParam.setResult((Object) null);
                        if (zDrawChevron && (obj instanceof Drawable)) {
                            ((Drawable) obj).invalidateSelf();
                        }
                    }
                }
            } catch (Throwable thp1) {
                Util.err("allback", thp1);
            }
        }
    }

    public static final class OldSet extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (BackArrow.on() && methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof Integer) && BackArrow.isStockBack((View) methodHookParam.thisObject, ((Integer) methodHookParam.args[0]).intValue())) {
                    Object obj = Reflect.get(methodHookParam.thisObject, "backButtonImageView");
                    if (obj instanceof ImageView) {
                        ((ImageView) obj).setImageDrawable(new Chevron());
                    }
                }
            } catch (Throwable thp2) {
                Util.err("allback_old", thp2);
            }
        }
    }

    public static final class SimpleSet extends XC_MethodHook {
        private final boolean animated;

        public SimpleSet(boolean z) {
            this.animated = z;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (BackArrow.on() && methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof Integer) && BackArrow.isStockBack((View) methodHookParam.thisObject, ((Integer) methodHookParam.args[0]).intValue())) {
                    Chevron chevron = new Chevron();
                    if (this.animated) {
                        Object obj = Reflect.get(methodHookParam.thisObject, "backButton");
                        if (obj == null) {
                            return;
                        }
                        Object objCall = Reflect.call(methodHookParam.thisObject, "hasBackButton", new Object[0]);
                        Reflect.call(obj, "replaceDrawable", chevron);
                        if (!StateMap.truthy(objCall)) {
                            Reflect.call(methodHookParam.thisObject, "applyFactors", new Object[0]);
                            ((View) methodHookParam.thisObject).requestLayout();
                        }
                    } else {
                        Reflect.call(methodHookParam.thisObject, "setBackButtonDrawable", chevron);
                    }
                    methodHookParam.setResult((Object) null);
                }
            } catch (Throwable thp3) {
                Util.err("allback_simple", thp3);
            }
        }
    }

    private BackArrow() {
    }

    public static void clear() {
        STATE.clear();
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.ActionBar.BackDrawable", "draw", new Draw()) + Hooks.all("org.telegram.ui.ActionBar.SimpleActionBar", "setBackButtonImage", new SimpleSet(false)) + Hooks.all("org.telegram.ui.ActionBar.SimpleActionBar", "setBackButtonImageAnimated", new SimpleSet(true)) + Hooks.all(HeaderLayout.AB_NAME, "setBackButtonImage", new OldSet());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isStockBack(View view, int i) {
        if (i == 0 || view == null) {
            return false;
        }
        if (backResId == 0) {
            try {
                backResId = view.getResources().getIdentifier("ic_ab_back", "drawable", view.getContext().getPackageName());
            } catch (Throwable unused) {
            }
        }
        int i2 = backResId;
        return i2 != 0 && i == i2;
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_all_back", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static StateMap state(Object obj) {
        WeakHashMap<Object, StateMap> weakHashMap = STATE;
        StateMap stateMap = weakHashMap.get(obj);
        if (stateMap != null) {
            return stateMap;
        }
        Object objCall = Reflect.call(obj, "getRotation", new Object[0]);
        double dFloatValue = objCall instanceof Number ? ((Number) objCall).floatValue() : 0.0d;
        StateMap stateMap2 = new StateMap();
        stateMap2.put("cur", Double.valueOf(dFloatValue));
        stateMap2.put("from", Double.valueOf(dFloatValue));
        stateMap2.put("fin", Double.valueOf(dFloatValue));
        stateMap2.put("t0", Double.valueOf(0.0d));
        stateMap2.put("dur", Double.valueOf(300.0d));
        stateMap2.put("rev", false);
        stateMap2.put("mb", new SpringAnim(0.0d, 220.0d, 0.01d, 1.0d));
        stateMap2.put("paint", null);
        stateMap2.put("bd", obj);
        weakHashMap.put(obj, stateMap2);
        return stateMap2;
    }
}
