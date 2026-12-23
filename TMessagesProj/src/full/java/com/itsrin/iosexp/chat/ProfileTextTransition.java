package com.itsrin.iosexp.chat;

import android.view.View;
import android.view.ViewParent;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ProfileTextTransition {
    private ProfileTextTransition() {
    }

    public static void gestureReturn(StateMap stateMap, Object obj) {
        if (stateMap.o("pr") == null && stateMap.o("po") == null) {
            Double dProfReveal = !StateRegistry.PROFILES.isEmpty() ? profReveal(stateMap, obj) : null;
            if (dProfReveal == null) {
                if (stateMap.b("g_on")) {
                    stateMap.put("g_on", false);
                    stateMap.put("ret_prog", null);
                    try {
                        if (profileOver(stateMap.info("cst").o("bar_key"))) {
                            Reflect.call(obj, "setSkipDrawChild", Boolean.TRUE);
                        }
                    } catch (Throwable unused) {
                    }
                    MarqueeControl.marqRelease(stateMap, true);
                    return;
                }
                return;
            }
            if (!stateMap.b("g_on")) {
                stateMap.put("g_on", true);
                stateMap.put("g_pulsed", false);
                retPrime(stateMap);
                MarqueeControl.marqFreeze(stateMap.info("cst"));
                try {
                    Reflect.call(obj, "setSkipDrawChild", Boolean.FALSE);
                } catch (Throwable unused2) {
                }
            }
            stateMap.put("ret_prog", dProfReveal);
            if (!stateMap.b("g_pulsed")) {
                stateMap.put("g_pulsed", true);
                LiquidPress.pulse(stateMap);
            }
            try {
                ((View) obj).postInvalidateOnAnimation();
            } catch (Throwable unused3) {
            }
        }
    }

    public static void keepDotsHidden(Object obj) {
        try {
            View view = (View) Reflect.get(obj, "headerItem");
            if (view == null || view.getAlpha() <= 0.01d) {
                return;
            }
            view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0041 A[Catch: all -> 0x0064, TryCatch #0 {all -> 0x0064, blocks: (B:5:0x0008, B:7:0x0014, B:9:0x0018, B:11:0x001c, B:13:0x0034, B:17:0x003b, B:19:0x0041, B:20:0x0045, B:22:0x0057), top: B:30:0x0008 }] */
    public static ArrayList<Object> longViews(StateMap stateMap) {
        ArrayList<Object> arrayList = new ArrayList<>();
        if (stateMap == null) {
            return arrayList;
        }
        try {
            Object objO = stateMap.o("scroll_views");
            Collection collection = (StateMap.truthy(objO) && (objO instanceof Collection)) ? (Collection) objO : null;
            Object[] objArr = {stateMap.o("title"), stateMap.o("subtitle")};
            for (int i = 0; i < 2; i++) {
                Object obj = objArr[i];
                if (obj != null) {
                    if (collection == null || !collection.contains(obj)) {
                        int iSafeInt = Util.safeInt(Reflect.call(obj, "getWidth", new Object[0]), 0);
                        int iExactW = TextFit.exactW(obj);
                        if (iSafeInt > 0 && iExactW > iSafeInt + Util.dp(2.0d)) {
                            arrayList.add(obj);
                        }
                    } else {
                        arrayList.add(obj);
                    }
                }
            }
        } catch (Throwable thp1) {
            Util.err("long_views", thp1);
        }
        return arrayList;
    }

    public static Double profReveal(StateMap stateMap, Object obj) {
        Object obj2;
        try {
            double dMin = 0.0d;
            double d = stateMap.d("reg_t", 0.0d);
            for (Map.Entry entry : new ArrayList<Map.Entry>(StateRegistry.PROFILES.entrySet())) {
                if (((Double) entry.getValue()).doubleValue() > d && (obj2 = TextFit.PROF_FRAG.get(entry.getKey())) != null) {
                    View view = (View) Reflect.call(obj2, "getFragmentView", new Object[0]);
                    if (view != null) {
                        double width = view.getWidth();
                        if (width == 0.0d) {
                            width = ((View) obj).getWidth();
                        }
                        double translationX = view.getTranslationX();
                        ViewParent parent = view.getParent();
                        for (int i = 0; i < 2 && parent != null; i++) {
                            try {
                                translationX = Math.max(translationX, ((View) parent).getTranslationX());
                                parent = parent.getParent();
                            } catch (Throwable unused) {
                            }
                        }
                        if (width > 0.0d && translationX > 1.0d) {
                            if (translationX > 0.0d) {
                                dMin = Math.min(1.0d, translationX / width);
                            }
                            return Double.valueOf(dMin);
                        }
                    }
                }
            }
            return null;
        } catch (Throwable unused2) {
            return null;
        }
    }

    public static boolean profileOver(Object obj) {
        StateMap stateMap = null;
        if (obj != null) {
            try {
                stateMap = TextFit.BARS.get(obj);
            } catch (Throwable unused) {
            }
        } else {
            stateMap = null;
        }
        if (stateMap != null && !StateRegistry.PROFILES.isEmpty()) {
            double d = stateMap.d("reg_t", 0.0d);
            Iterator<Double> it = StateRegistry.PROFILES.values().iterator();
            while (it.hasNext()) {
                if (it.next().doubleValue() > d) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void retPrime(StateMap stateMap) {
        double dNow = Util.now();
        Double dValueOf = Double.valueOf(0.0d);
        stateMap.put("hide_until", dValueOf);
        try {
            int iD = (int) stateMap.d("last", 0.0d);
            if (iD <= 0 || !stateMap.b("enabled")) {
                stateMap.put("t_count", dValueOf);
            } else {
                stateMap.put("raw", Integer.valueOf(iD));
                stateMap.put("count", Integer.valueOf(iD));
                stateMap.put("t_count", Double.valueOf(dNow));
                stateMap.anim("extra").to(Util.dp(35.0d), false);
                View view = (View) stateMap.o("chip");
                if (view != null) {
                    view.animate().cancel();
                    view.setScaleX(1.0f);
                    view.setScaleY(1.0f);
                }
                stateMap.put("chip_on", true);
                stateMap.put("arrow_at", dValueOf);
                StateMap stateMap2 = BackChip.ARROWS.get(stateMap.o("bd_h"));
                if (stateMap2 != null) {
                    StateMap stateMap3 = stateMap2;
                    stateMap3.put("want", true);
                    stateMap3.anim("mb").to(1.0d, false);
                }
            }
            if (iD <= 0 || !stateMap.b("enabled")) {
                return;
            }
            retRelayout(stateMap);
        } catch (Throwable thp2) {
            Util.err("ret_prime", thp2);
        }
    }

    public static void retRelayout(StateMap stateMap) {
        try {
            StateMap stateMapInfo = stateMap.info("cst");
            if (stateMapInfo == null || !stateMapInfo.b("ready") || longViews(stateMapInfo).isEmpty()) {
                return;
            }
            stateMapInfo.put("sig", null);
            stateMapInfo.put("first", true);
            ((View) stateMap.o("cont")).requestLayout();
        } catch (Throwable thp3) {
            Util.err("ret_relayout", thp3);
        }
    }
}
