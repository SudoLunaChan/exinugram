package com.itsrin.iosexp.chat;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Parcelable;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.core.Strings;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.io.File;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class MessageSelection {
    public static final int CANCEL = 2;
    public static final int CLEAR = 0;
    public static final int COUNT = 1;
    public static final String[] PIDS = {"sel_l", "sel_c", "sel_r"};
    public static int tDown = -1;
    public static StateMap tInfo;
    public static Paint tp;

    /* JADX WARN: Code duplicated, block: B:103:0x011d A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:34:0x0072 A[Catch: all -> 0x0097, TryCatch #1 {all -> 0x0097, blocks: (B:32:0x006c, B:34:0x0072, B:35:0x007d, B:38:0x0085, B:40:0x008b), top: B:95:0x006c }] */
    /* JADX WARN: Code duplicated, block: B:36:0x0081  */
    /* JADX WARN: Code duplicated, block: B:38:0x0085 A[Catch: all -> 0x0097, TryCatch #1 {all -> 0x0097, blocks: (B:32:0x006c, B:34:0x0072, B:35:0x007d, B:38:0x0085, B:40:0x008b), top: B:95:0x006c }] */
    /* JADX WARN: Code duplicated, block: B:51:0x00be A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x00ca A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:56:0x00d5 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:57:0x00d7 A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:60:0x00eb A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:62:0x00f7 A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:65:0x011a A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x0120 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:68:0x0122 A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:71:0x0130 A[Catch: all -> 0x0028, LOOP:1: B:69:0x012a->B:71:0x0130, LOOP_END, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x0158 A[Catch: all -> 0x0028, TRY_LEAVE, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:78:0x015e A[Catch: all -> 0x0028, TRY_ENTER, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:80:0x0164 A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:81:0x016d A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:83:0x0173 A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:85:0x017e A[Catch: all -> 0x0028, TryCatch #2 {all -> 0x0028, blocks: (B:4:0x0020, B:17:0x0041, B:26:0x005c, B:28:0x0062, B:42:0x0097, B:44:0x00a2, B:46:0x00a6, B:48:0x00af, B:49:0x00b4, B:51:0x00be, B:53:0x00ca, B:54:0x00cd, B:57:0x00d7, B:58:0x00df, B:60:0x00eb, B:62:0x00f7, B:63:0x0102, B:65:0x011a, B:66:0x011d, B:68:0x0122, B:69:0x012a, B:71:0x0130, B:72:0x014a, B:73:0x014e, B:75:0x0158, B:78:0x015e, B:80:0x0164, B:81:0x016d, B:83:0x0173, B:85:0x017e, B:86:0x0181), top: B:97:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:93:0x0030 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:95:0x006c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:9:0x002b  */
    public static double begin(StateMap stateMap, View view) {
        boolean z;
        Object obj;
        Object objCall;
        Object obj2;
        Object obj3;
        View view2;
        ViewGroup viewGroup;
        HashMap map;
        float fHf;
        int childCount;
        int i = 0;
        View childAt;
        Float fValueOf;
        float fMin;
        Boolean bool = Boolean.FALSE;
        Object obj4;
        double dFactor = factor(stateMap, view);
        stateMap.put("sel_f", Double.valueOf(dFactor));
        if (dFactor > 0.002d) {
            try {
                if (rawShown(view)) {
                    z = true;
                } else {
                    z = false;
                }
                if (dFactor > 0.002d) {
                    try {
                        obj = Reflect.get(view, "doNotDrawGlassMenu");
                        if (obj != null && !StateMap.truthy(obj)) {
                            Reflect.set(view, "doNotDrawGlassMenu", Boolean.TRUE);
                        }
                    } catch (Throwable unused) {
                    }
                }
                if (HeaderLayout.stockMode() && dFactor <= 0.002d) {
                    try {
                        obj4 = Reflect.get(view, "doNotDrawGlassMenu");
                        if (obj4 != null && StateMap.truthy(obj4)) {
                            Reflect.set(view, "doNotDrawGlassMenu", Boolean.FALSE);
                        }
                    } catch (Throwable unused2) {
                    }
                }
                if (HeaderLayout.stockMode() && Reflect.has(view, "setDrawGlassTitle", 1)) {
                    if (dFactor > 0.002d) {
                        try {
                            if (!stateMap.b("sel_gt_off")) {
                                Reflect.call(view, "setDrawGlassTitle", Boolean.FALSE);
                                bool = Boolean.TRUE;
                            } else if (dFactor <= 0.002d && stateMap.b("sel_gt_off")) {
                                Reflect.call(view, "setDrawGlassTitle", Boolean.TRUE);
                                bool = Boolean.FALSE;
                            }
                            stateMap.put("sel_gt_off", bool);
                        } catch (Throwable unused3) {
                        }
                    } else if (dFactor <= 0.002d) {
                        Reflect.call(view, "setDrawGlassTitle", Boolean.TRUE);
                        bool = Boolean.FALSE;
                        stateMap.put("sel_gt_off", bool);
                    }
                }
                objCall = Reflect.call(view, "getActionMode", new Object[0]);
                if (z && (objCall instanceof View) && ((View) objCall).getVisibility() == 0) {
                    ((View) objCall).setVisibility(4);
                }
                obj2 = stateMap.get("cont");
                if (obj2 instanceof ViewGroup) {
                    viewGroup = (ViewGroup) obj2;
                    if (viewGroup.getAlpha() < 1.0f) {
                        viewGroup.setAlpha(1.0f);
                    }
                    map = (HashMap) stateMap.get("sel_orig");
                    if (dFactor > 0.002d) {
                        if (map == null) {
                            map = new HashMap();
                            stateMap.put("sel_orig", map);
                        }
                        fHf = (float) hf(dFactor);
                        childCount = viewGroup.getChildCount();
                        for (i = 0; i < childCount; i++) {
                            childAt = viewGroup.getChildAt(i);
                            fValueOf = (Float) map.get(childAt);
                            if (fValueOf == null) {
                                fValueOf = Float.valueOf(childAt.getAlpha());
                                map.put(childAt, fValueOf);
                            }
                            fMin = Math.min(fValueOf.floatValue(), fHf);
                            if (Math.abs(childAt.getAlpha() - fMin) > 0.004f) {
                                childAt.setAlpha(fMin);
                            }
                        }
                    } else if (map != null) {
                        for (Map.Entry entry : new ArrayList<Map.Entry>(map.entrySet())) {
                            ((View) entry.getKey()).setAlpha(((Float) entry.getValue()).floatValue());
                        }
                        stateMap.put("sel_orig", null);
                    }
                }
                obj3 = stateMap.get("chip");
                if (obj3 instanceof View) {
                    view2 = (View) obj3;
                    if (dFactor > 0.002d) {
                        if (view2.getVisibility() == 0) {
                            view2.setVisibility(4);
                            stateMap.put("sel_chip", Boolean.TRUE);
                        }
                    } else if (stateMap.b("sel_chip")) {
                        stateMap.put("sel_chip", Boolean.FALSE);
                        if (view2.getVisibility() == 4) {
                            view2.setVisibility(0);
                        }
                    }
                }
                bottomTick(stateMap, view, dFactor, z);
            } catch (Throwable thp1) {
                Util.err("sel_begin", thp1);
            }
        } else {
            z = false;
            if (dFactor > 0.002d) {
                obj = Reflect.get(view, "doNotDrawGlassMenu");
                if (obj != null) {
                    Reflect.set(view, "doNotDrawGlassMenu", Boolean.TRUE);
                }
            }
            if (HeaderLayout.stockMode()) {
                obj4 = Reflect.get(view, "doNotDrawGlassMenu");
                if (obj4 != null) {
                    Reflect.set(view, "doNotDrawGlassMenu", Boolean.FALSE);
                }
            }
            if (HeaderLayout.stockMode()) {
                if (dFactor > 0.002d) {
                    if (!stateMap.b("sel_gt_off")) {
                        Reflect.call(view, "setDrawGlassTitle", Boolean.FALSE);
                        bool = Boolean.TRUE;
                    } else if (dFactor <= 0.002d) {
                        Reflect.call(view, "setDrawGlassTitle", Boolean.TRUE);
                        bool = Boolean.FALSE;
                    }
                    stateMap.put("sel_gt_off", bool);
                } else if (dFactor <= 0.002d) {
                    Reflect.call(view, "setDrawGlassTitle", Boolean.TRUE);
                    bool = Boolean.FALSE;
                    stateMap.put("sel_gt_off", bool);
                }
            }
            objCall = Reflect.call(view, "getActionMode", new Object[0]);
            if (z) {
                ((View) objCall).setVisibility(4);
            }
            obj2 = stateMap.get("cont");
            if (obj2 instanceof ViewGroup) {
                viewGroup = (ViewGroup) obj2;
                if (viewGroup.getAlpha() < 1.0f) {
                    viewGroup.setAlpha(1.0f);
                }
                map = (HashMap) stateMap.get("sel_orig");
                if (dFactor > 0.002d) {
                    if (map == null) {
                        map = new HashMap();
                        stateMap.put("sel_orig", map);
                    }
                    fHf = (float) hf(dFactor);
                    childCount = viewGroup.getChildCount();
                    while (i < childCount) {
                        childAt = viewGroup.getChildAt(i);
                        fValueOf = (Float) map.get(childAt);
                        if (fValueOf == null) {
                            fValueOf = Float.valueOf(childAt.getAlpha());
                            map.put(childAt, fValueOf);
                        }
                        fMin = Math.min(fValueOf.floatValue(), fHf);
                        if (Math.abs(childAt.getAlpha() - fMin) > 0.004f) {
                            childAt.setAlpha(fMin);
                        }
                    }
                } else if (map != null) {
                    for (Map.Entry entry : new ArrayList<Map.Entry>(map.entrySet())) {
                        ((View) entry.getKey()).setAlpha(((Float) entry.getValue()).floatValue());
                    }
                    stateMap.put("sel_orig", null);
                }
            }
            obj3 = stateMap.get("chip");
            if (obj3 instanceof View) {
                view2 = (View) obj3;
                if (dFactor > 0.002d) {
                    if (view2.getVisibility() == 0) {
                        view2.setVisibility(4);
                        stateMap.put("sel_chip", Boolean.TRUE);
                    }
                } else if (stateMap.b("sel_chip")) {
                    stateMap.put("sel_chip", Boolean.FALSE);
                    if (view2.getVisibility() == 4) {
                        view2.setVisibility(0);
                    }
                }
            }
            bottomTick(stateMap, view, dFactor, z);
        }
        return dFactor;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x005f  */
    /* JADX WARN: Code duplicated, block: B:25:0x006b  */
    /* JADX WARN: Code duplicated, block: B:26:0x006e  */
    public static void bottomTick(StateMap stateMap, View view, double d, boolean z) {
        Object obj;
        Object objCall;
        ViewGroup viewGroup;
        ViewGroup.LayoutParams layoutParams;
        FrameLayout.LayoutParams layoutParams2;
        Object obj2 = stateMap.get("parent");
        liftSide(stateMap, obj2, z ? d : 0.0d);
        Object obj3 = stateMap.get("sel_bottom");
        try {
            obj = Reflect.get(obj2, "actionsButtonsLayout");
        } catch (Throwable unused) {
            obj = null;
        }
        if (d <= 0.002d) {
            if (obj3 instanceof View) {
                View view2 = (View) obj3;
                stateMap.put("sel_bottom", null);
                if (view2.getParent() instanceof ViewGroup) {
                    ((ViewGroup) view2.getParent()).removeView(view2);
                }
            }
            Object obj4 = stateMap.get("sel_stock_hidden");
            if (obj4 instanceof View) {
                View view3 = (View) obj4;
                if (view3.getVisibility() == 4) {
                    view3.setVisibility(0);
                }
                stateMap.put("sel_stock_hidden", null);
                return;
            }
            return;
        }
        boolean z2 = obj instanceof View;
        if (z2) {
            View view4 = (View) obj;
            if (view4.getVisibility() == 0) {
                view4.setVisibility(4);
                stateMap.put("sel_stock_hidden", obj);
            }
        }
        if (obj3 == null && z) {
            if (z2) {
                View view5 = (View) obj;
                if (view5.getParent() instanceof ViewGroup) {
                    viewGroup = (ViewGroup) view5.getParent();
                    layoutParams = view5.getLayoutParams();
                } else {
                    objCall = Reflect.call(obj2, "getFragmentView", new Object[0]);
                    if (objCall instanceof ViewGroup) {
                        viewGroup = (ViewGroup) objCall;
                    } else {
                        viewGroup = null;
                    }
                    layoutParams = null;
                }
            } else {
                objCall = Reflect.call(obj2, "getFragmentView", new Object[0]);
                if (objCall instanceof ViewGroup) {
                    viewGroup = (ViewGroup) objCall;
                } else {
                    viewGroup = null;
                }
                layoutParams = null;
            }
            if (viewGroup != null) {
                SelectionBottomBar.SelBottom selBottom = new SelectionBottomBar.SelBottom(view.getContext(), stateMap, view);
                if (layoutParams instanceof FrameLayout.LayoutParams) {
                    layoutParams2 = new FrameLayout.LayoutParams((FrameLayout.LayoutParams) layoutParams);
                    layoutParams2.width = -1;
                    layoutParams2.height = Util.dp(76.0d);
                    layoutParams2.gravity = 80;
                } else {
                    layoutParams2 = new FrameLayout.LayoutParams(-1, Util.dp(76.0d), 80);
                    layoutParams2.bottomMargin = Util.dp(8.0d) + navInset(view, viewGroup);
                }
                try {
                    viewGroup.addView(selBottom, layoutParams2);
                    stateMap.put("sel_bottom", selBottom);
                    obj3 = selBottom;
                } catch (Throwable thp2) {
                    Util.err("sel_bottom_add", thp2);
                }
            } else {
                Log.once("sel: no parent for the bottom bar");
            }
        }
        if (obj3 instanceof SelectionBottomBar.SelBottom) {
            ((SelectionBottomBar.SelBottom) obj3).step(d, enabled(stateMap, view), z2 ? (View) obj : null);
        }
    }

    public static Object chatOf(Object obj) {
        try {
            return Reflect.call(obj, "getCurrentChat", new Object[0]);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static int clearKind(Object obj) {
        try {
            if (ProfileOpen.isThreadChat(obj) || Reflect.get(obj, "clearHistoryItem") == null) {
                return 0;
            }
            Object objCall = Reflect.call(obj, "getChatMode", new Object[0]);
            if ((objCall instanceof Number) && ((Number) objCall).intValue() == 1) {
                return 0;
            }
            Object objChatOf = chatOf(obj);
            if (objChatOf == null) {
                return 1;
            }
            boolean zFlag = flag(objChatOf, "broadcast");
            boolean zFlag2 = flag(objChatOf, "megagroup");
            if (!zFlag && !zFlag2) {
                return 1;
            }
            if (!(zFlag || hasStr(objChatOf, "username") || flag(objChatOf, "has_geo"))) {
                return 1;
            }
            boolean zFlag3 = flag(objChatOf, "creator");
            if (!zFlag3) {
                Object obj2 = Reflect.get(objChatOf, "admin_rights");
                zFlag3 = obj2 != null && flag(obj2, "change_info");
            }
            if (zFlag3) {
                return zFlag ? 2 : 1;
            }
            return 0;
        } catch (Throwable unused) {
            return 0;
        }
    }

    public static int count(Object obj) {
        Throwable th = null;
        int i = 0;
        try {
            Object obj2 = Reflect.get(obj, "selectedMessagesIds");
            if (obj2 == null || !obj2.getClass().isArray()) {
                return 0;
            }
            int size = 0;
            while (i < Array.getLength(obj2)) {
                try {
                    Object obj3 = Array.get(obj2, i);
                    if (obj3 instanceof SparseArray) {
                        size += ((SparseArray) obj3).size();
                    }
                    i++;
                } catch (Throwable thp3) {
                    thp3 = thp3;
                    i = size;
                    Util.err("sel_count", thp3);
                    return i;
                }
            }
            return size;
        } catch (Throwable th2) {
            th = th2;
            return 0;
        }
    }

    public static void doBottom(StateMap stateMap, View view, int i) {
        Object obj = stateMap.get("parent");
        try {
            if (i == 0) {
                Object obj2 = Reflect.get(view, "actionBarMenuOnItemClick");
                if (obj2 != null) {
                    Reflect.call(obj2, "onItemClick", 12);
                }
            } else if (i == 1) {
                Reflect.callStatic(Reflect.cls("org.telegram.ui.ReportBottomSheet"), "open", Reflect.call(obj, "getCurrentAccount", new Object[0]), Reflect.call(obj, "getContext", new Object[0]), Reflect.call(obj, "getDialogId", new Object[0]), Boolean.FALSE, Boolean.FALSE, ids(obj), Reflect.callStatic(Reflect.cls("org.telegram.ui.Components.BulletinFactory"), "of", obj), Reflect.call(obj, "getResourceProvider", new Object[0]), new byte[0], null, null);
            } else if (i == 2) {
                if (shareable(obj)) {
                    doShare(obj);
                } else {
                    Object obj3 = Reflect.get(view, "actionBarMenuOnItemClick");
                    if (obj3 != null) {
                        Reflect.call(obj3, "onItemClick", 10);
                    }
                }
            } else {
                if (i != 3) {
                    return;
                }
                Object obj4 = Reflect.get(view, "actionBarMenuOnItemClick");
                if (obj4 != null) {
                    Reflect.call(obj4, "onItemClick", 11);
                }
            }
        } catch (Throwable thp4) {
            Util.err("sel_bottom_" + i, thp4);
        }
    }

    public static void doCancel(Object obj) {
        try {
            Reflect.call(obj, "clearSelectionMode", new Object[0]);
        } catch (Throwable thp5) {
            Util.err("sel_cancel", thp5);
        }
    }

    public static void doClearChat(Object obj, Object obj2) {
        try {
            Object obj3 = Reflect.get(obj, "clearHistoryItem");
            Object obj4 = obj3 != null ? Reflect.get(obj3, "id") : null;
            Object obj5 = Reflect.get(obj2, "actionBarMenuOnItemClick");
            if (!(obj4 instanceof Number) || obj5 == null) {
                Log.once("sel: clearHistoryItem not available");
            } else {
                doCancel(obj);
                Reflect.call(obj5, "onItemClick", Integer.valueOf(((Number) obj4).intValue()));
            }
        } catch (Throwable thp6) {
            Util.err("sel_clear", thp6);
        }
    }

    public static void doShare(Object obj) {
        try {
            Context context = (Context) Reflect.call(obj, "getParentActivity", new Object[0]);
            if (context == null) {
                return;
            }
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.FileLoader"), "getInstance", Reflect.call(obj, "getCurrentAccount", new Object[0]));
            ArrayList<Parcelable> arrayList = new ArrayList<>();
            String str = String.valueOf(Reflect.callStatic(Reflect.cls("org.telegram.messenger.ApplicationLoader"), "getApplicationId", new Object[0])) + ".provider";
            Class<?> cls = Reflect.cls("androidx.core.content.FileProvider");
            Iterator<Object> it = selected(obj).iterator();
            boolean z = false;
            String str2 = null;
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Object next = it.next();
                if (hasMedia(next)) {
                    Object obj2 = Reflect.get(next, "messageOwner");
                    Object objCall = objCallStatic != null ? Reflect.call(objCallStatic, "getPathToMessage", obj2) : null;
                    File file = objCall instanceof File ? (File) objCall : null;
                    if (file == null || !file.exists()) {
                        Object obj3 = obj2 != null ? Reflect.get(obj2, "attachPath") : null;
                        if ((obj3 instanceof String) && ((String) obj3).length() > 0) {
                            file = new File((String) obj3);
                        }
                    }
                    if (file != null && file.exists()) {
                        Object objCallStatic2 = Reflect.callStatic(cls, "getUriForFile", context, str, file);
                        if (objCallStatic2 instanceof Uri) {
                            arrayList.add((Parcelable) objCallStatic2);
                            Object objCall2 = Reflect.call(next, "getMimeType", new Object[0]);
                            String str3 = objCall2 instanceof String ? (String) objCall2 : "*/*";
                            if (str2 == null) {
                                str2 = str3;
                            } else if (!str2.equals(str3)) {
                                z = true;
                            }
                        }
                    }
                }
            }
            if (arrayList.isEmpty()) {
                toast(context, Strings.get("engine.download_first", "Download the file first to share it"));
                return;
            }
            Intent intent = new Intent(arrayList.size() == 1 ? "android.intent.action.SEND" : "android.intent.action.SEND_MULTIPLE");
            if (z || str2 == null) {
                str2 = "*/*";
            }
            intent.setType(str2);
            if (arrayList.size() == 1) {
                intent.putExtra("android.intent.extra.STREAM", arrayList.get(0));
            } else {
                intent.putParcelableArrayListExtra("android.intent.extra.STREAM", arrayList);
            }
            intent.addFlags(1);
            context.startActivity(Intent.createChooser(intent, null));
            doCancel(obj);
        } catch (Throwable thp7) {
            Util.err("sel_share", thp7);
        }
    }

    public static int[] drawOrder(StateMap stateMap, String[] strArr) {
        int[] iArr = {0, 1, 2};
        try {
            HashMap<String, LiquidPress.LqSlot> mapLqMap = LiquidPress.lqMap(stateMap, false);
            if (mapLqMap == null) {
                return iArr;
            }
            double[] dArr = new double[3];
            for (int i = 0; i < 3; i++) {
                LiquidPress.LqSlot lqSlot = mapLqMap.get(strArr[i]);
                dArr[i] = (lqSlot == null || !lqSlot.active()) ? 0.0d : (lqSlot.down ? 2.0E15d : 1.0E15d) + lqSlot.t_down;
            }
            for (int i2 = 1; i2 < 3; i2++) {
                int i3 = iArr[i2];
                int i4 = i2 - 1;
                while (i4 >= 0) {
                    int i5 = iArr[i4];
                    if (dArr[i5] <= dArr[i3]) {
                        break;
                    }
                    iArr[i4 + 1] = i5;
                    i4--;
                }
                iArr[i4 + 1] = i3;
            }
        } catch (Throwable unused) {
        }
        return iArr;
    }

    /* JADX WARN: Code duplicated, block: B:110:0x02f3 A[EDGE_INSN: B:110:0x02f3->B:81:0x02f3 BREAK  A[LOOP:1: B:76:0x02d0->B:80:0x02f0], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:111:0x02f3 A[EDGE_INSN: B:111:0x02f3->B:81:0x02f3 BREAK  A[LOOP:1: B:76:0x02d0->B:80:0x02f0], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:75:0x02cc A[Catch: all -> 0x034c, TRY_LEAVE, TryCatch #4 {all -> 0x034c, blocks: (B:3:0x0006, B:6:0x0012, B:9:0x0021, B:11:0x002d, B:13:0x0085, B:15:0x008e, B:17:0x0098, B:19:0x00a9, B:21:0x00be, B:23:0x00c2, B:26:0x00d8, B:28:0x00ef, B:30:0x00f5, B:32:0x00fd, B:33:0x0100, B:34:0x0102, B:36:0x0109, B:38:0x011c, B:40:0x0177, B:84:0x0329, B:44:0x0195, B:46:0x01df, B:47:0x01f6, B:73:0x02b3, B:75:0x02cc, B:78:0x02d5, B:80:0x02f0, B:81:0x02f3, B:83:0x0308, B:62:0x026b, B:87:0x0348, B:37:0x0110, B:22:0x00c1, B:14:0x008a, B:10:0x0029), top: B:101:0x0006 }] */
    /* JADX WARN: Code duplicated, block: B:78:0x02d5 A[Catch: all -> 0x034c, TRY_ENTER, TryCatch #4 {all -> 0x034c, blocks: (B:3:0x0006, B:6:0x0012, B:9:0x0021, B:11:0x002d, B:13:0x0085, B:15:0x008e, B:17:0x0098, B:19:0x00a9, B:21:0x00be, B:23:0x00c2, B:26:0x00d8, B:28:0x00ef, B:30:0x00f5, B:32:0x00fd, B:33:0x0100, B:34:0x0102, B:36:0x0109, B:38:0x011c, B:40:0x0177, B:84:0x0329, B:44:0x0195, B:46:0x01df, B:47:0x01f6, B:73:0x02b3, B:75:0x02cc, B:78:0x02d5, B:80:0x02f0, B:81:0x02f3, B:83:0x0308, B:62:0x026b, B:87:0x0348, B:37:0x0110, B:22:0x00c1, B:14:0x008a, B:10:0x0029), top: B:101:0x0006 }] */
    /* JADX WARN: Code duplicated, block: B:80:0x02f0 A[Catch: all -> 0x034c, LOOP:1: B:76:0x02d0->B:80:0x02f0, LOOP_END, TryCatch #4 {all -> 0x034c, blocks: (B:3:0x0006, B:6:0x0012, B:9:0x0021, B:11:0x002d, B:13:0x0085, B:15:0x008e, B:17:0x0098, B:19:0x00a9, B:21:0x00be, B:23:0x00c2, B:26:0x00d8, B:28:0x00ef, B:30:0x00f5, B:32:0x00fd, B:33:0x0100, B:34:0x0102, B:36:0x0109, B:38:0x011c, B:40:0x0177, B:84:0x0329, B:44:0x0195, B:46:0x01df, B:47:0x01f6, B:73:0x02b3, B:75:0x02cc, B:78:0x02d5, B:80:0x02f0, B:81:0x02f3, B:83:0x0308, B:62:0x026b, B:87:0x0348, B:37:0x0110, B:22:0x00c1, B:14:0x008a, B:10:0x0029), top: B:101:0x0006 }] */
    /* JADX WARN: Code duplicated, block: B:82:0x0307  */
    /* JADX WARN: Instruction removed from duplicated block: B:78:0x02d5, please report this as an issue */
    public static void drawTop(StateMap stateMap, View view, Canvas canvas, double d, double d2) {
        Throwable th = null;
        double[] dArr;
        char c;
        String[] strArr;
        int i = 0;
        double d3 = 0.0d;
        int i2 = 0;
        char c2 = 0;
        int i3 = 0;
        char c3 = 0;
        int i4 = 0;
        int i5 = 0;
        Paint paintTextPaint = null;
        String str = null;
        int i6 = 0;
        float f = 0.0f;
        int length = 0;
        String str2 = "sel_h";
        try {
            double width = view.getWidth();
            if (width <= 0.0d) {
                return;
            }
            Object obj = stateMap.get("parent");
            int iCount = count(obj);
            if (iCount > 0) {
                stateMap.put("sel_n", Integer.valueOf(iCount));
            } else {
                iCount = stateMap.i("sel_n", 0);
            }
            int iThemeColor = Util.themeColor("key_actionBarDefaultIcon", -1);
            int iSafeInt = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
            int iDp = Util.dp(44.0d);
            double height = ((double) view.getHeight()) - (((double) iSafeInt) / 2.0d);
            double d4 = ((double) iDp) / 2.0d;
            double d5 = height - d4;
            double d6 = height + d4;
            int iDp2 = Util.dp(14.0d);
            int iDp3 = Util.dp(14.0d);
            int iDp4 = Util.dp(8.0d);
            Paint paintTextPaint2 = textPaint(iThemeColor, 255);
            int iClearKind = clearKind(obj);
            int i7 = iThemeColor;
            stateMap.put("sel_kind", Integer.valueOf(iClearKind));
            String strTClearChannel = iClearKind == 2 ? tClearChannel() : tClear();
            String strTCount = tCount(iCount);
            String strTCancel = tCancel();
            double dMeasureText = iClearKind != 0 ? paintTextPaint2.measureText(strTClearChannel) + (iDp2 * 2) : 0.0d;
            String str3 = strTClearChannel;
            float f2 = iDp2 * 2;
            int i8 = iDp2;
            double dMeasureText2 = paintTextPaint2.measureText(strTCancel) + f2;
            double d7 = iDp3;
            double dMax = iClearKind == 0 ? iDp3 - iDp4 : dMeasureText + d7;
            double d8 = width - d7;
            double d9 = d8 - dMeasureText2;
            double dMeasureText3 = paintTextPaint2.measureText(strTCount) + f2;
            double d10 = iDp4;
            double d11 = dMax + d10;
            double d12 = d9 - d10;
            double d13 = d12 - d11;
            if (d13 < dMeasureText3 && iClearKind != 0) {
                dMax = Math.max(((double) Util.dp(60.0d)) + d7, dMax - (dMeasureText3 - d13));
                d11 = dMax + d10;
            }
            if (d12 - d11 < dMeasureText3) {
                d11 = dMax + d10;
                double d14 = d12 - d11;
                if (d14 < dMeasureText3) {
                    d9 -= dMeasureText3 - d14;
                }
                d12 = d9 - d10;
            }
            int i9 = 3;
            double[][] dArr2 = new double[3][];
            char c4 = 1;
            if (iClearKind == 0) {
                dArr = new double[]{-100000.0d, -100000.0d, -100000.0d, -100000.0d};
                c = 0;
            } else {
                c = 0;
                dArr = new double[]{d7, d5, dMax, d6};
            }
            dArr2[c] = dArr;
            double[] dArr3 = new double[4];
            dArr3[c] = d11;
            dArr3[1] = d5;
            dArr3[2] = d12;
            dArr3[3] = d6;
            dArr2[1] = dArr3;
            dArr2[2] = new double[]{d9, d5, d8, d6};
            StateMap stateMap2 = stateMap;
            stateMap2.put("sel_rects", dArr2);
            String[] strArr2 = {str3, strTCount, strTCancel};
            String[] strArr3 = {"sel_l", "sel_c", "sel_r"};
            double d15 = (0.12d * d2) + 0.88d;
            int iRound = (int) Math.round(255.0d * d2);
            int[] iArrDrawOrder = drawOrder(stateMap2, strArr3);
            int i10 = 0;
            while (i10 < i9) {
                int i11 = iArrDrawOrder[i10];
                if (i11 == 0 && iClearKind == 0) {
                    d3 = d15;
                    i = i9;
                    i3 = iClearKind;
                    strArr = strArr3;
                    i5 = iRound;
                    i4 = i7;
                    i6 = i8;
                } else {
                    String str4 = strArr3[i11];
                    double[] dArr4 = dArr2[i11];
                    int i12 = iClearKind;
                    int i13 = i11;
                    strArr = strArr3;
                    int i14 = iRound;
                    double d16 = d15;
                    char c5 = c4;
                    int i15 = i8;
                    i = i9;
                    int i16 = i7;
                    double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, str4, dArr4[0], dArr4[c4], dArr4[2], dArr4[i9]);
                    StringBuilder sb = new StringBuilder();
                    String str5 = str2;
                    sb.append(str5);
                    sb.append(i13);
                    StateMap stateMapInfo = stateMap2.info(sb.toString());
                    if (stateMapInfo == null) {
                        stateMapInfo = new StateMap();
                        stateMap2.put(str5 + i13, stateMapInfo);
                    }
                    StateMap stateMap3 = stateMapInfo;
                    double d17 = (dArrLqRect[0] + dArrLqRect[2]) / 2.0d;
                    double d18 = (dArrLqRect[c5] + dArrLqRect[i]) / 2.0d;
                    canvas.save();
                    d3 = d16;
                    float f3 = (float) d3;
                    canvas.scale(f3, f3, (float) d17, (float) d18);
                    try {
                        int i17 = (int) dArrLqRect[0];
                        int i18 = (int) dArrLqRect[c5];
                        i2 = i16;
                        try {
                            d3 = d3;
                            d18 = d18;
                            d17 = d17;
                            str5 = str5;
                            i13 = i13;
                            c2 = 0;
                            i3 = i12;
                            try {
                                GlassPill.drawPill(stateMap3, view, obj, canvas, i17, i18, (int) dArrLqRect[2], (int) dArrLqRect[i], true, d2, null);
                            } catch (Throwable thp8) {
                                thp8 = thp8;
                                Util.err("sel_pill", thp8);
                            }
                        } catch (Throwable th2) {
                            th = th2;
                            c2 = 0;
                            i3 = i12;
                            Util.err("sel_pill", th);
                            String str6 = strArr[i13];
                            c3 = 2;
                            i2 = i2;
                            strArr = strArr;
                            i14 = i14;
                            d3 = d3;
                            str2 = str5;
                            LiquidPress.lqHighlight(stateMap, view, canvas, str6, dArrLqRect[c2], dArrLqRect[1], dArrLqRect[2], dArrLqRect[i], d2, false);
                            i4 = i2;
                            i5 = i14;
                            paintTextPaint = textPaint(i4, i5);
                            str = strArr2[i13];
                            i6 = i15;
                            f = (float) ((dArrLqRect[c3] - dArrLqRect[0]) - ((double) i6));
                            if (paintTextPaint.measureText(str) > f) {
                                length = str.length();
                                while (true) {
                                    c4 = 1;
                                    if (length > 1) {
                                        break;
                                    }
                                    if (paintTextPaint.measureText(str.substring(0, length) + "…") > f) {
                                        break;
                                    } else {
                                        length--;
                                    }
                                }
                                str = str.substring(0, length) + "…";
                            } else {
                                c4 = 1;
                            }
                            Paint.FontMetrics fontMetrics = paintTextPaint.getFontMetrics();
                            canvas.drawText(str, (float) (d17 - (((double) paintTextPaint.measureText(str)) / 2.0d)), (float) (d18 - (((double) (fontMetrics.ascent + fontMetrics.descent)) / 2.0d)), paintTextPaint);
                            canvas.restore();
                            stateMap2 = stateMap;
                            i10++;
                            iRound = i5;
                            i8 = i6;
                            iClearKind = i3;
                            dArr2 = dArr2;
                            strArr3 = strArr;
                            d15 = d3;
                            i9 = i;
                            i7 = i4;
                        }
                    } catch (Throwable th3) {
                        th = th3;
                        i2 = i16;
                    }
                    try {
                        String str7 = strArr[i13];
                        try {
                            c3 = 2;
                            i2 = i2;
                            strArr = strArr;
                            i14 = i14;
                            d3 = d3;
                            str2 = str5;
                            try {
                                LiquidPress.lqHighlight(stateMap, view, canvas, str7, dArrLqRect[c2], dArrLqRect[1], dArrLqRect[2], dArrLqRect[i], d2, false);
                            } catch (Throwable unused) {
                            }
                        } catch (Throwable unused2) {
                            c3 = 2;
                            str2 = str5;
                        }
                    } catch (Throwable unused3) {
                        c3 = 2;
                    }
                    i4 = i2;
                    i5 = i14;
                    paintTextPaint = textPaint(i4, i5);
                    str = strArr2[i13];
                    i6 = i15;
                    f = (float) ((dArrLqRect[c3] - dArrLqRect[0]) - ((double) i6));
                    if (paintTextPaint.measureText(str) > f) {
                        length = str.length();
                        while (true) {
                            c4 = 1;
                            if (length > 1) {
                                break;
                            }
                            if (paintTextPaint.measureText(str.substring(0, length) + "…") > f) {
                                break;
                            }
                            length--;
                        }
                        str = str.substring(0, length) + "…";
                    } else {
                        c4 = 1;
                    }
                    Paint.FontMetrics fontMetrics2 = paintTextPaint.getFontMetrics();
                    canvas.drawText(str, (float) (d17 - (((double) paintTextPaint.measureText(str)) / 2.0d)), (float) (d18 - (((double) (fontMetrics2.ascent + fontMetrics2.descent)) / 2.0d)), paintTextPaint);
                    canvas.restore();
                }
                stateMap2 = stateMap;
                i10++;
                iRound = i5;
                i8 = i6;
                iClearKind = i3;
                dArr2 = dArr2;
                strArr3 = strArr;
                d15 = d3;
                i9 = i;
                i7 = i4;
            }
            if (d2 < 0.999d) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable th4) {
            Util.err("sel_top", th4);
        }
    }

    public static boolean[] enabled(StateMap stateMap, View view) {
        Object obj = stateMap.get("parent");
        boolean z = true;
        boolean z2 = count(obj) > 0;
        if (!z2 && (stateMap.get("sel_en") instanceof boolean[])) {
            return (boolean[]) ((boolean[]) stateMap.get("sel_en")).clone();
        }
        boolean z3 = z2 && itemVisible(view, 12);
        boolean z4 = z2 && itemVisible(view, 11);
        boolean z5 = z2 && reportable(obj);
        boolean zFlag = flag(chatOf(obj), "broadcast");
        boolean z6 = z2 && shareable(obj);
        boolean z7 = z6 || (z2 && itemVisible(view, 10));
        boolean[] zArr = new boolean[6];
        zArr[0] = z3;
        zArr[1] = z5;
        zArr[2] = z7;
        zArr[3] = z4;
        if (!z5 && !zFlag) {
            z = false;
        }
        zArr[4] = z;
        zArr[5] = z6;
        if (z2) {
            stateMap.put("sel_en", zArr.clone());
        }
        return zArr;
    }

    public static double factor(StateMap stateMap, View view) {
        if (on() && !stateMap.b("preview") && stateMap.info("cst").b("ready")) {
            return raw(view);
        }
        return 0.0d;
    }

    public static boolean flag(Object obj, String str) {
        if (obj == null) {
            return false;
        }
        try {
            return StateMap.truthy(Reflect.get(obj, str));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean hasMedia(Object obj) {
        return StateMap.truthy(Reflect.call(obj, "isPhoto", new Object[0])) || StateMap.truthy(Reflect.call(obj, "isVoice", new Object[0])) || StateMap.truthy(Reflect.call(obj, "isRoundVideo", new Object[0])) || Reflect.call(obj, "getDocument", new Object[0]) != null;
    }

    public static boolean hasStr(Object obj, String str) {
        Object obj2;
        if (obj != null) {
            try {
                obj2 = Reflect.get(obj, str);
            } catch (Throwable unused) {
                return false;
            }
        } else {
            obj2 = null;
        }
        return (obj2 instanceof String) && ((String) obj2).length() > 0;
    }

    public static double hf(double d) {
        return HeaderMath.headerFadeInSelection(d);
    }

    public static int hit(StateMap stateMap, MotionEvent motionEvent) {
        try {
            int[] iArr = new int[2];
            ((View) stateMap.get("bar")).getLocationOnScreen(iArr);
            double rawX = motionEvent.getRawX() - iArr[0];
            double rawY = motionEvent.getRawY() - iArr[1];
            double[][] dArr = (double[][]) stateMap.get("sel_rects");
            int iDp = Util.dp(4.0d);
            for (int i = 0; i < 3; i++) {
                double[] dArr2 = dArr[i];
                double d = iDp;
                if (rawX >= dArr2[0] - d && rawX <= dArr2[2] + d && rawY >= dArr2[1] - d && rawY <= dArr2[3] + d) {
                    return i;
                }
            }
            return -1;
        } catch (Throwable unused) {
            return -1;
        }
    }

    public static ArrayList<Integer> ids(Object obj) {
        ArrayList<Integer> arrayList = new ArrayList<>();
        try {
            Object obj2 = Reflect.get(obj, "selectedMessagesIds");
            if (obj2 != null && obj2.getClass().isArray()) {
                for (int i = 0; i < Array.getLength(obj2); i++) {
                    Object obj3 = Array.get(obj2, i);
                    if (obj3 instanceof SparseArray) {
                        SparseArray sparseArray = (SparseArray) obj3;
                        for (int i2 = 0; i2 < sparseArray.size(); i2++) {
                            arrayList.add(Integer.valueOf(sparseArray.keyAt(i2)));
                        }
                    }
                }
            }
        } catch (Throwable thp9) {
            Util.err("sel_ids", thp9);
        }
        return arrayList;
    }

    public static boolean itemVisible(Object obj, int i) {
        try {
            Object objCall = Reflect.call(obj, "getActionMode", new Object[0]);
            if (objCall == null) {
                return false;
            }
            Object objCall2 = Reflect.call(objCall, "getItem", Integer.valueOf(i));
            return (objCall2 instanceof View) && ((View) objCall2).getVisibility() == 0;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void liftSide(StateMap stateMap, Object obj, double d) {
        try {
            Object obj2 = Reflect.get(obj, "sideControlsButtonsLayout");
            if (obj2 instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) obj2;
                if (d > 0.002d) {
                    if (stateMap.get("sel_lift_clip") == null) {
                        stateMap.put("sel_lift_clip", new boolean[]{viewGroup.getClipChildren(), viewGroup.getClipToPadding()});
                        stateMap.put("sel_lift_vg", viewGroup);
                    }
                    if (viewGroup.getClipChildren()) {
                        viewGroup.setClipChildren(false);
                    }
                    if (viewGroup.getClipToPadding()) {
                        viewGroup.setClipToPadding(false);
                    }
                    int iRound = Math.round((float) (((double) Util.dp(24.0d)) * d));
                    if (viewGroup.getScrollY() != iRound) {
                        viewGroup.setScrollY(iRound);
                        return;
                    }
                    return;
                }
                Object obj3 = stateMap.get("sel_lift_clip");
                if (obj3 instanceof boolean[]) {
                    Object obj4 = stateMap.get("sel_lift_vg");
                    if (obj4 instanceof ViewGroup) {
                        viewGroup = (ViewGroup) obj4;
                    }
                    boolean[] zArr = (boolean[]) obj3;
                    if (viewGroup.getScrollY() != 0) {
                        viewGroup.setScrollY(0);
                    }
                    viewGroup.setClipChildren(zArr[0]);
                    viewGroup.setClipToPadding(zArr[1]);
                    stateMap.put("sel_lift_clip", null);
                    stateMap.put("sel_lift_vg", null);
                }
            }
        } catch (Throwable thp10) {
            Util.err("sel_lift", thp10);
        }
    }

    public static int navInset(View view, ViewGroup viewGroup) {
        WindowInsets rootWindowInsets;
        try {
            if (viewGroup.getPaddingBottom() <= 0 && (rootWindowInsets = view.getRootWindowInsets()) != null) {
                return Math.max(0, Math.min(rootWindowInsets.getSystemWindowInsetBottom(), Util.dp(48.0d)));
            }
        } catch (Throwable unused) {
        }
        return 0;
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_selection", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static double raw(Object obj) {
        try {
            Object objCall = Reflect.call(obj, "getActionModeFactor", new Object[0]);
            if (objCall instanceof Number) {
                return Math.max(0.0d, Math.min(1.0d, ((Number) objCall).floatValue()));
            }
            Object objCall2 = Reflect.call(obj, "isActionModeShowed", new Object[0]);
            return ((objCall2 instanceof Boolean) && ((Boolean) objCall2).booleanValue()) ? 1.0d : 0.0d;
        } catch (Throwable unused) {
            return 0.0d;
        }
    }

    public static boolean rawShown(Object obj) {
        try {
            return StateMap.truthy(Reflect.call(obj, "isActionModeShowed", new Object[0]));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean reportable(Object obj) {
        Object obj2;
        try {
            Object objCall = Reflect.call(obj, "getDialogId", new Object[0]);
            long jLongValue = objCall instanceof Number ? ((Number) objCall).longValue() : 0L;
            Object objCall2 = Reflect.call(obj, "getUserConfig", new Object[0]);
            Object objCall3 = objCall2 != null ? Reflect.call(objCall2, "getClientUserId", new Object[0]) : null;
            if (((objCall3 instanceof Number) && ((Number) objCall3).longValue() == jLongValue) || jLongValue == 777000 || jLongValue == 1271266957 || (obj2 = Reflect.get(obj, "selectedMessagesIds")) == null || !obj2.getClass().isArray()) {
                return false;
            }
            boolean z = false;
            for (int i = 0; i < Array.getLength(obj2); i++) {
                Object obj3 = Array.get(obj2, i);
                if (obj3 instanceof SparseArray) {
                    SparseArray sparseArray = (SparseArray) obj3;
                    for (int i2 = 0; i2 < sparseArray.size(); i2++) {
                        Object objValueAt = sparseArray.valueAt(i2);
                        if (objValueAt != null) {
                            if (StateMap.truthy(Reflect.call(objValueAt, "isOutOwner", new Object[0])) || StateMap.truthy(Reflect.call(objValueAt, "isService", new Object[0]))) {
                                return false;
                            }
                            z = true;
                        }
                    }
                }
            }
            return z;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void restoreContent(StateMap stateMap) {
        Object obj = stateMap.get("sel_orig");
        if (obj instanceof HashMap) {
            for (Map.Entry entry : new ArrayList<Map.Entry>(((HashMap) obj).entrySet())) {
                ((View) entry.getKey()).setAlpha(((Float) entry.getValue()).floatValue());
            }
        }
        stateMap.put("sel_orig", null);
    }

    public static ArrayList<Object> selected(Object obj) {
        ArrayList<Object> arrayList = new ArrayList<>();
        try {
            Object obj2 = Reflect.get(obj, "selectedMessagesIds");
            for (int i = 0; i < Array.getLength(obj2); i++) {
                Object obj3 = Array.get(obj2, i);
                if (obj3 instanceof SparseArray) {
                    SparseArray sparseArray = (SparseArray) obj3;
                    for (int i2 = 0; i2 < sparseArray.size(); i2++) {
                        if (sparseArray.valueAt(i2) != null) {
                            arrayList.add(sparseArray.valueAt(i2));
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return arrayList;
    }

    public static boolean shareable(Object obj) {
        try {
            Iterator<Object> it = selected(obj).iterator();
            while (it.hasNext()) {
                if (hasMedia(it.next())) {
                    return true;
                }
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static String tCancel() {
        return Strings.get("engine.cancel", "Cancel");
    }

    public static String tClear() {
        return Strings.get("engine.clear_chat", "Clear Chat");
    }

    public static String tClearChannel() {
        return Strings.get("engine.clear_channel", "Clear Channel");
    }

    public static String tCount(int i) {
        return Strings.count("engine.selected", "%d Selected", i);
    }

    public static StateMap target() {
        try {
            for (StateMap stateMap : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                Object obj = stateMap.get("bar");
                if ((obj instanceof View) && ((View) obj).isShown() && factor(stateMap, (View) obj) > 0.5d && rawShown(obj) && stateMap.get("sel_rects") != null) {
                    return stateMap;
                }
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    public static Paint textPaint(int i, int i2) {
        if (tp == null) {
            Paint paint = new Paint(1);
            tp = paint;
            paint.setTypeface(Typeface.create("sans-serif-medium", 0));
            tp.setTextSize(Util.dp(15.0d));
        }
        tp.setColor(Util.withAlpha(i, i2));
        return tp;
    }

    public static void toast(Context context, String str) {
        try {
            Toast.makeText(context, str, 0).show();
        } catch (Throwable unused) {
        }
    }

    public static boolean touch(MotionEvent motionEvent, int i) {
        StateMap stateMap;
        int iHit;
        try {
            if (i == 0) {
                tDown = -1;
                tInfo = null;
                StateMap stateMapTarget = target();
                if (stateMapTarget == null || (iHit = hit(stateMapTarget, motionEvent)) < 0) {
                    return false;
                }
                tDown = iHit;
                tInfo = stateMapTarget;
                try {
                    double[][] dArr = (double[][]) stateMapTarget.get("sel_rects");
                    View view = (View) stateMapTarget.get("bar");
                    int[] iArr = new int[2];
                    view.getLocationOnScreen(iArr);
                    double[] dArr2 = dArr[iHit];
                    double dMax = Math.max(1.0d, dArr2[2] - dArr2[0]);
                    LiquidPress.lqDown(stateMapTarget, PIDS[iHit], motionEvent.getRawX(), motionEvent.getRawY(), (((double) (motionEvent.getRawX() - iArr[0])) - dArr[iHit][0]) / dMax, dMax);
                    view.postInvalidateOnAnimation();
                } catch (Throwable unused) {
                }
                return true;
            }
            int i2 = tDown;
            if (i2 >= 0 && (stateMap = tInfo) != null) {
                if (i == 2) {
                    LiquidPress.lqMoveTo(stateMap, PIDS[i2], motionEvent);
                    ((View) tInfo.get("bar")).postInvalidateOnAnimation();
                    return true;
                }
                if (i != 1) {
                    if (i == 3) {
                        LiquidPress.lqUp(stateMap, PIDS[i2]);
                        tDown = -1;
                        tInfo = null;
                    }
                    return true;
                }
                LiquidPress.lqUp(stateMap, PIDS[i2]);
                int iHit2 = hit(tInfo, motionEvent);
                int i3 = tDown;
                StateMap stateMap2 = tInfo;
                tDown = -1;
                tInfo = null;
                if (iHit2 == i3) {
                    View view2 = (View) stateMap2.get("bar");
                    Object obj = stateMap2.get("parent");
                    if (i3 == 2) {
                        doCancel(obj);
                    } else if (i3 == 0) {
                        doClearChat(obj, view2);
                    }
                }
                return true;
            }
            return false;
        } catch (Throwable thp11) {
            tDown = -1;
            tInfo = null;
            Util.err("sel_touch", thp11);
            return false;
        }
    }

    public static void unloadAll() {
        tDown = -1;
        tInfo = null;
    }
}
