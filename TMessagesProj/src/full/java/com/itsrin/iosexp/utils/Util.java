package com.itsrin.iosexp.utils;

import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.graphics.EdgeBlur;
import java.util.HashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Util {
    private static float density;
    private static double densityAt;
    private static final HashMap<String, double[]> TC_T = new HashMap<>();
    private static final HashMap<String, Integer> TC_V = new HashMap<>();
    public static final int[] LOC = new int[2];

    private static final class UI {
        public static final Handler H = new Handler(Looper.getMainLooper());

        private UI() {
        }
    }

    private Util() {
    }

    public static void cancelUi() {
        UI.H.removeCallbacksAndMessages(null);
    }

    public static Class<?> cls(String str) {
        return Reflect.cls(str);
    }

    public static boolean dark() {
        return lum(themeColor("key_chat_topPanelBackground", -8355712)) < 128.0d;
    }

    public static float density() {
        double dNowS = nowS();
        if (density <= EdgeBlur.EDGE_EXTRA_DP || dNowS - densityAt > 5.0d) {
            try {
                Object obj = Reflect.getStatic(Reflect.cls(HeaderLayout.AU_NAME), "density");
                if (obj instanceof Number) {
                    density = ((Number) obj).floatValue();
                }
            } catch (Throwable unused) {
            }
            if (density <= EdgeBlur.EDGE_EXTRA_DP) {
                density = 3.0f;
            }
            densityAt = dNowS;
        }
        return density;
    }

    public static int dp(double d) {
        if (d == 0.0d) {
            return 0;
        }
        return (int) Math.ceil(((double) density()) * d);
    }

    public static double ease(double d) {
        return ease(d, 5);
    }

    public static double ease(double d, int i) {
        return HeaderMath.easeOut(d, i);
    }

    public static void err(String str, Throwable th) {
        Log.w(str, th);
    }

    public static double lum(int i) {
        return HeaderMath.luminance(i);
    }

    public static double now() {
        return System.nanoTime() / 1000000.0d;
    }

    public static double nowS() {
        return System.nanoTime() / 1.0E9d;
    }

    public static void pcolor(Paint paint, int i) {
        pcolor(paint, i, 1.0f);
    }

    public static void pcolor(Paint paint, int i, float f) {
        paint.setARGB(Math.round(((i >>> 24) & 255) * Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, f))), (i >> 16) & 255, (i >> 8) & 255, i & 255);
    }

    public static Object pf(Object obj, String str) {
        return Reflect.get(obj, str);
    }

    public static int safeInt(Object obj, int i) {
        return obj instanceof Number ? ((Number) obj).intValue() : i;
    }

    public static synchronized int themeColor(String str, int i) {
        try {
            double dNowS = nowS();
            double[] dArr = TC_T.get(str);
            if (dArr != null && dNowS - dArr[0] < 0.25d) {
                return TC_V.get(str).intValue();
            }
            try {
                Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.Theme");
                Object obj = Reflect.getStatic(cls, str);
                Object objCallStatic = obj == null ? null : Reflect.callStatic(cls, "getColor", obj);
                if (objCallStatic instanceof Number) {
                    i = ((Number) objCallStatic).intValue();
                }
            } catch (Throwable unused) {
            }
            if (dArr != null) {
                dArr[0] = dNowS;
            } else {
                TC_T.put(str, new double[]{dNowS});
            }
            TC_V.put(str, Integer.valueOf(i));
            return i;
        } catch (Throwable thp1) {
            throw thp1;
        }
    }

    public static Handler ui() {
        return UI.H;
    }

    public static int withAlpha(int i, int i2) {
        return HeaderMath.withAlpha(i, i2);
    }
}
