package com.itsrin.iosexp.chat;

import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ProfileJelly {

    public static final class PillFollow extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof RectF) && ProfileJelly.factor(methodHookParam.thisObject, "getSearchFactor") <= 5.0E-4f && ProfileJelly.factor(methodHookParam.thisObject, "getActionModeFactor") <= 5.0E-4f) {
                    Object obj = Reflect.get(methodHookParam.thisObject, "menu");
                    if (obj instanceof View) {
                        View view = (View) obj;
                        float scaleX = view.getScaleX();
                        float scaleY = view.getScaleY();
                        float translationX = view.getTranslationX();
                        float translationY = view.getTranslationY();
                        if (scaleX == 1.0f && scaleY == 1.0f && translationX == EdgeBlur.EDGE_EXTRA_DP && translationY == EdgeBlur.EDGE_EXTRA_DP) {
                            return;
                        }
                        float left = view.getLeft() + view.getPivotX();
                        float top = view.getTop() + view.getPivotY();
                        RectF rectF = (RectF) methodHookParam.args[0];
                        rectF.set(((rectF.left - left) * scaleX) + left + translationX, ((rectF.top - top) * scaleY) + top + translationY, left + (scaleX * (rectF.right - left)) + translationX, top + (scaleY * (rectF.bottom - top)) + translationY);
                    }
                }
            } catch (Throwable thp1) {
                Util.err("profile_pill", thp1);
            }
        }
    }

    private ProfileJelly() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float factor(Object obj, String str) {
        try {
            Object objCall = Reflect.call(obj, str, new Object[0]);
            return objCall instanceof Number ? ((Number) objCall).floatValue() : EdgeBlur.EDGE_EXTRA_DP;
        } catch (Throwable unused) {
            return EdgeBlur.EDGE_EXTRA_DP;
        }
    }

    private static boolean hit(Object obj, int i, int i2) {
        int i3;
        if (!(obj instanceof View)) {
            return false;
        }
        View view = (View) obj;
        if (view.getVisibility() != 0 || view.getAlpha() < 0.05f || !view.isShown() || view.getWidth() <= 0) {
            return false;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int i4 = iArr[0];
        return i >= i4 && i <= i4 + view.getWidth() && i2 >= (i3 = iArr[1]) && i2 <= i3 + view.getHeight();
    }

    public static int install() {
        if (Reflect.cls("org.telegram.ui.ActionBar.SimpleActionBar") == null) {
            return 0;
        }
        return Hooks.all("org.telegram.ui.ActionBar.SimpleActionBar", "computeMenuPill", new PillFollow());
    }

    public static View target(MotionEvent motionEvent) {
        try {
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0]);
            if (objCallStatic != null && "ProfileActivity".equals(objCallStatic.getClass().getSimpleName())) {
                Object obj = Reflect.get(objCallStatic, "simpleActionBar");
                if ((obj instanceof View) && ((View) obj).isShown()) {
                    int rawX = (int) motionEvent.getRawX();
                    int rawY = (int) motionEvent.getRawY();
                    Object objCall = Reflect.call(obj, "getBackButton", new Object[0]);
                    if (hit(objCall, rawX, rawY)) {
                        return (View) objCall;
                    }
                    Object obj2 = Reflect.get(obj, "menu");
                    if (hit(obj2, rawX, rawY)) {
                        return (View) obj2;
                    }
                    return null;
                }
            }
            return null;
        } catch (Throwable thp2) {
            Util.err("profile_jelly", thp2);
        }
        return null;
    }
}
