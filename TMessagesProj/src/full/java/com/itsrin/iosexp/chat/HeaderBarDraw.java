package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.view.View;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderBarDraw {
    private static final String ABCLS = "org.telegram.ui.ActionBar.ActionBar";
    public static final HashMap<Integer, int[]> RET_LAYERS = new HashMap<>();

    public static final class BarDrawHook extends XC_MethodHook {
        public final String tag;

        public BarDrawHook(String str) {
            super(50);
            this.tag = str;
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if ("d".equals(this.tag)) {
                View view = (View) methodHookParam.thisObject;
                Canvas canvas = (Canvas) methodHookParam.args[0];
                try {
                    BackChip.barAfterDraw(view, canvas);
                } catch (Throwable thp1) {
                    Util.err("bar_draw_after", thp1);
                }
                try {
                    HeaderBarDraw.retLayerClose(view, canvas);
                } catch (Throwable th2) {
                    Util.err("ret_layer_close", th2);
                }
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            View view = (View) methodHookParam.thisObject;
            Canvas canvas = (Canvas) methodHookParam.args[0];
            StateRegistry.maybeSweep();
            try {
                HeaderBarDraw.retLayerOpen(view, canvas, this.tag);
            } catch (Throwable thp2) {
                Util.err("ret_layer_open", thp2);
            }
            try {
                HeaderBarDraw.barBeforeDraw(view, canvas, this.tag);
            } catch (Throwable th2) {
                Util.err("bar_draw", th2);
            }
        }
    }

    public static final class BarLayoutHook extends XC_MethodHook {
        public BarLayoutHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                HeaderBarDraw.barAfterLayout((View) methodHookParam.thisObject);
            } catch (Throwable thp3) {
                Util.err("bar_layout", thp3);
            }
        }
    }

    private HeaderBarDraw() {
    }

    public static void barAfterLayout(View view) {
        StateMap stateMap = StateRegistry.BARS.get(Integer.valueOf(view.hashCode()));
        if (stateMap == null) {
            return;
        }
        boolean zB = stateMap.b("enabled");
        if (zB) {
            try {
                relayoutBarTitle(stateMap, view);
            } catch (Throwable thp4) {
                Util.err("relayout_title", thp4);
            }
        }
        Object objPf = stateMap.get("back");
        if (!StateMap.truthy(objPf)) {
            objPf = Util.pf(view, "backButtonImageView");
        }
        if (objPf == null) {
            return;
        }
        View view2 = (View) objPf;
        stateMap.put("back", view2);
        if (zB) {
            try {
                stateMap.put("srch_key", null);
                ChatSearch.srchPlace(stateMap, view);
            } catch (Throwable th2) {
                Util.err("srch_place", th2);
            }
        }
        try {
            stateMap.put("chip_key", null);
            BackChip.updateChip(stateMap, view, view2, Util.now());
        } catch (Throwable th3) {
            Util.err("chip_layout", th3);
        }
        BackChip.trackBackDrawable(stateMap, view);
        int i = stateMap.i("last", 0);
        if (i <= 0) {
            i = 1;
        }
        double d = BackChip.chipGeometry(i)[2];
        boolean z = stateMap.i("count", 0) > 0;
        int iDp = Util.dp(46.0d);
        int iDp2 = Util.dp(6.0d);
        int iMax = Math.max(Util.dp(54.0d), ((z ? Math.max(iDp + (iDp2 * 2), (Util.dp(30.0d) + Util.dp(35.0d)) + Util.dp(d)) : iDp + (iDp2 * 2)) - iDp2) - Util.dp(2.0d)) - Util.dp(54.0d);
        if (z || view2.getPaddingRight() != 0) {
            if (view2.getPaddingRight() != iMax) {
                Object objPf2 = Util.pf(view, "ignoreLayoutRequest");
                if (objPf2 != null) {
                    Reflect.set(view, "ignoreLayoutRequest", Boolean.TRUE);
                }
                view2.setPadding(view2.getPaddingLeft(), 0, iMax, 0);
                if (objPf2 != null) {
                    Reflect.set(view, "ignoreLayoutRequest", Boolean.valueOf(StateMap.truthy(objPf2)));
                }
            }
            int left = view2.getLeft();
            int top = view2.getTop();
            if (iMax > 0) {
                view2.layout(left, top, Util.dp(54.0d) + left + iMax, view2.getMeasuredHeight() + top);
            } else if (view2.getRight() - left != Util.dp(54.0d)) {
                view2.layout(left, top, Util.dp(54.0d) + left, view2.getMeasuredHeight() + top);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:133:0x0217  */
    /* JADX WARN: Code duplicated, block: B:149:0x0246  */
    /* JADX WARN: Code duplicated, block: B:158:0x0262 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:159:0x0264 A[Catch: all -> 0x026e, TryCatch #2 {all -> 0x026e, blocks: (B:157:0x025b, B:159:0x0264, B:161:0x026a), top: B:293:0x025b }] */
    /* JADX WARN: Code duplicated, block: B:173:0x028f A[Catch: all -> 0x0299, TRY_LEAVE, TryCatch #22 {all -> 0x0299, blocks: (B:171:0x0283, B:173:0x028f), top: B:332:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:183:0x02ae A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:193:0x02c8 A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:196:0x02d9 A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:198:0x02e2 A[Catch: all -> 0x0316, LOOP:0: B:197:0x02e0->B:198:0x02e2, LOOP_END, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:199:0x02ec A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:201:0x02f0 A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:203:0x02f6 A[Catch: all -> 0x0316, LOOP:1: B:202:0x02f4->B:203:0x02f6, LOOP_END, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:204:0x02fe A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:206:0x0302 A[Catch: all -> 0x0316, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:209:0x030e A[Catch: all -> 0x0316, LOOP:2: B:207:0x0308->B:209:0x030e, LOOP_END, TRY_LEAVE, TryCatch #19 {all -> 0x0316, blocks: (B:191:0x02c3, B:193:0x02c8, B:194:0x02cb, B:196:0x02d9, B:198:0x02e2, B:199:0x02ec, B:201:0x02f0, B:203:0x02f6, B:204:0x02fe, B:206:0x0302, B:207:0x0308, B:209:0x030e), top: B:327:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:216:0x0341 A[Catch: all -> 0x0352, TryCatch #17 {all -> 0x0352, blocks: (B:214:0x0327, B:216:0x0341, B:218:0x034e), top: B:323:0x0327 }] */
    /* JADX WARN: Code duplicated, block: B:221:0x035a A[Catch: all -> 0x035f, TRY_LEAVE, TryCatch #24 {all -> 0x035f, blocks: (B:219:0x0352, B:221:0x035a), top: B:336:0x0352 }] */
    /* JADX WARN: Code duplicated, block: B:224:0x0370  */
    /* JADX WARN: Code duplicated, block: B:229:0x03a7  */
    /* JADX WARN: Code duplicated, block: B:232:0x03b2  */
    /* JADX WARN: Code duplicated, block: B:235:0x03b9  */
    /* JADX WARN: Code duplicated, block: B:237:0x03bd  */
    /* JADX WARN: Code duplicated, block: B:242:0x03cd  */
    /* JADX WARN: Code duplicated, block: B:246:0x03df  */
    /* JADX WARN: Code duplicated, block: B:247:0x03e1 A[Catch: all -> 0x0406, TRY_LEAVE, TryCatch #15 {all -> 0x0406, blocks: (B:244:0x03d3, B:247:0x03e1), top: B:319:0x03d3 }] */
    /* JADX WARN: Code duplicated, block: B:251:0x03ea  */
    /* JADX WARN: Code duplicated, block: B:252:0x03ed  */
    /* JADX WARN: Code duplicated, block: B:253:0x03ef  */
    /* JADX WARN: Code duplicated, block: B:256:0x03f5  */
    /* JADX WARN: Code duplicated, block: B:264:0x040f  */
    /* JADX WARN: Code duplicated, block: B:271:0x0420  */
    /* JADX WARN: Code duplicated, block: B:273:0x0425  */
    /* JADX WARN: Code duplicated, block: B:275:0x042b  */
    /* JADX WARN: Code duplicated, block: B:278:0x0435 A[Catch: all -> 0x043a, TRY_LEAVE, TryCatch #9 {all -> 0x043a, blocks: (B:276:0x042d, B:278:0x0435), top: B:307:0x042d }] */
    /* JADX WARN: Code duplicated, block: B:291:0x02a1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:293:0x025b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:319:0x03d3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:330:0x0413 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:341:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:51:0x0105 A[Catch: all -> 0x015c, TryCatch #23 {all -> 0x015c, blocks: (B:43:0x00e0, B:45:0x00e8, B:47:0x00f2, B:49:0x00fc, B:51:0x0105, B:53:0x010b, B:55:0x0113, B:57:0x0119, B:61:0x0125, B:63:0x012e, B:66:0x013b, B:67:0x0140, B:69:0x014a, B:72:0x0157), top: B:334:0x00e0 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x010b A[Catch: all -> 0x015c, TryCatch #23 {all -> 0x015c, blocks: (B:43:0x00e0, B:45:0x00e8, B:47:0x00f2, B:49:0x00fc, B:51:0x0105, B:53:0x010b, B:55:0x0113, B:57:0x0119, B:61:0x0125, B:63:0x012e, B:66:0x013b, B:67:0x0140, B:69:0x014a, B:72:0x0157), top: B:334:0x00e0 }] */
    /* JADX WARN: Code duplicated, block: B:54:0x0112  */
    /* JADX WARN: Code duplicated, block: B:60:0x0124  */
    public static void barBeforeDraw(View view, Canvas canvas, String str) {
        Throwable th = null;
        boolean zRb = false;
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        double dDoubleValue = 0.0d;
        double d;
        int i;
        double dBegin;
        int iSaveLayerAlpha;
        int i2;
        boolean z4;
        Canvas canvas2;
        double d2;
        double d3;
        Canvas canvas3;
        Object obj;
        Object obj2;
        View view2;
        Object obj3;
        Iterator it;
        Object[] objArr;
        int length;
        int i3 = 0;
        List list;
        int size;
        int i4 = 0;
        boolean z5;
        boolean z6;
        int i5;
        boolean z7 = false;
        boolean z8;
        Object obj4;
        Object obj5;
        boolean z9;
        Object obj6;
        int iHashCode = view.hashCode();
        if (HeaderMenu.FORUM_DONE.size() > 64) {
            HeaderMenu.FORUM_DONE.clear();
        }
        HeaderMenu.dropForumBackCircle(view, iHashCode);
        StateMap stateMap = StateRegistry.BARS.get(Integer.valueOf(iHashCode));
        if (stateMap != null) {
            cfgRefresh(view, stateMap);
        }
        if (stateMap == null) {
            if (BackChip.ALL[0]) {
                StateMap stateMapPlainInfo = BackChip.plainInfo(Integer.valueOf(iHashCode), view);
                try {
                    int drawingTime = (int) view.getDrawingTime();
                    Object obj7 = stateMapPlainInfo.get("dt");
                    if ((obj7 instanceof Number) && ((Number) obj7).intValue() == drawingTime && !str.equals(stateMapPlainInfo.get("dtag"))) {
                        return;
                    }
                    stateMapPlainInfo.put("dt", Integer.valueOf(drawingTime));
                    stateMapPlainInfo.put("dtag", str);
                } catch (Throwable unused) {
                }
                BackChip.trackBackDrawable(stateMapPlainInfo, view);
                BackChip.prepareArrow(stateMapPlainInfo, view);
                return;
            }
            return;
        }
        boolean zStockMode = HeaderLayout.stockMode();
        if (zStockMode) {
            stateMap.put("enabled", Boolean.FALSE);
        }
        double dNow = Util.now();
        try {
            int drawingTime2 = (int) view.getDrawingTime();
            Object obj8 = stateMap.get("dt");
            if ((obj8 instanceof Number) && ((Number) obj8).intValue() == drawingTime2 && !str.equals(stateMap.get("dtag"))) {
                return;
            }
            stateMap.put("dt", Integer.valueOf(drawingTime2));
            stateMap.put("dtag", str);
        } catch (Throwable unused2) {
        }
        stateMap.put("bar_t", Double.valueOf(dNow));
        BackChip.trackBackDrawable(stateMap, view);
        BackChip.prepareArrow(stateMap, view);
        try {
            HeaderAvatar.liveCheck(stateMap, dNow);
        } catch (Throwable thp5) {
            Util.err("live_check", thp5);
        }
        HeaderAvatar.geoCheck(stateMap, view, dNow);
        String str2 = "saved";
        boolean z10 = true;
        if (!zStockMode) {
            try {
                if (!StateRegistry.PROFILES.isEmpty() && !stateMap.info("cst").b("saved") && ProfileTextTransition.profileOver(Integer.valueOf(iHashCode))) {
                    ProfileTextTransition.keepDotsHidden(stateMap.get("parent"));
                }
                if (zStockMode) {
                    obj4 = stateMap.get("parent");
                    if (obj4 != null) {
                        obj5 = Reflect.get(obj4, "headerItem");
                    } else {
                        obj5 = null;
                    }
                    if (MessageSelection.on() || MessageSelection.raw(view) <= 0.002d) {
                        z9 = false;
                    } else {
                        z9 = true;
                    }
                    if ((obj5 instanceof View) && ((View) obj5).getAlpha() < 0.99f && !z9) {
                        ((View) obj5).setAlpha(1.0f);
                    }
                    obj6 = Reflect.get(view, "menu");
                    if ((obj6 instanceof View) && ((View) obj6).getAlpha() < 0.99f && !z9) {
                        ((View) obj6).setAlpha(1.0f);
                    }
                }
            } catch (Throwable unused3) {
            }
        } else if (zStockMode) {
            obj4 = stateMap.get("parent");
            if (obj4 != null) {
                obj5 = Reflect.get(obj4, "headerItem");
            } else {
                obj5 = null;
            }
            if (MessageSelection.on()) {
                z9 = false;
            } else {
                z9 = false;
            }
            if (obj5 instanceof View) {
                ((View) obj5).setAlpha(1.0f);
            }
            obj6 = Reflect.get(view, "menu");
            if (obj6 instanceof View) {
                ((View) obj6).setAlpha(1.0f);
            }
        }
        try {
            ProfileTextTransition.gestureReturn(stateMap, view);
        } catch (Throwable th2) {
            Util.err("gesture_ret", th2);
        }
        try {
            zRb = rb(view, "isSearchFieldVisible");
            try {
                z = zRb;
                z2 = !MessageSelection.on() && rb(view, "isActionModeShowed");
            } catch (Throwable unused4) {
                z = zRb;
                z2 = false;
            }
        } catch (Throwable unused5) {
            zRb = false;
        }
        try {
            Object objPf = Util.pf(view, "searchFactor");
            if (objPf != null) {
                dDoubleValue = ((Number) objPf).doubleValue();
                z3 = true;
            } else {
                z3 = false;
                dDoubleValue = 0.0d;
            }
        } catch (Throwable unused6) {
        }
        stateMap.put("sfe", Double.valueOf(z3 ? dDoubleValue : z ? 1.0d : 0.0d));
        try {
            ChatSearch.srchStep(stateMap, view, z, ChatSearch.srchFactor(stateMap));
        } catch (Throwable th3) {
            Util.err("srch_step", th3);
        }
        boolean z11 = z || dDoubleValue > 0.002d;
        try {
            boolean[] zArr = (boolean[]) stateMap.get("edge");
            boolean z12 = zArr != null;
            if (z12) {
                i5 = 0;
                z6 = zArr[0];
                z5 = zArr[1];
            } else {
                zArr = new boolean[2];
                stateMap.put("edge", zArr);
                z5 = false;
                z6 = false;
                i5 = 0;
            }
            try {
                zArr[i5] = z2;
                zArr[1] = z11;
                boolean z13 = z || dDoubleValue > 0.002d;
                if (z || dDoubleValue <= 0.002d) {
                    z7 = false;
                } else {
                    try {
                        if (stateMap.b("s_was_open")) {
                            z7 = true;
                        } else {
                            z7 = false;
                        }
                    } catch (Throwable th4) {
                        th = th4;
                        d = dNow;
                        i = 0;
                        Util.err("edge_pulse", th);
                        if (stateMap.info("cst").b("lone")) {
                            HeaderMenu.stabilizeThreadHeader(stateMap, stateMap.d("sfe", 0.0d));
                        }
                        if (z2) {
                            try {
                                HeaderAvatar.trimForward(stateMap, view);
                            } catch (Throwable th5) {
                                Util.err("trim_forward", th5);
                            }
                        }
                        if (!zStockMode) {
                            try {
                                HeaderAvatar.hideMenuItems(stateMap, view);
                                HeaderAvatar.savedMenuClean(stateMap, view);
                            } catch (Throwable th6) {
                                Util.err("pin_hide", th6);
                            }
                        }
                        LiquidPress.killHeaderRipples(stateMap, view);
                        if (!zStockMode) {
                            HeaderAvatar.calmAvatar(stateMap);
                        }
                        obj3 = stateMap.info("cst").get("scroll_views");
                        if (obj3 instanceof List) {
                            list = (List) obj3;
                            size = list.size();
                            for (i4 = i; i4 < size; i4++) {
                                HeaderAvatar.zeroScrollDelay(list.get(i4));
                            }
                        } else if (obj3 instanceof Object[]) {
                            objArr = (Object[]) obj3;
                            length = objArr.length;
                            for (i3 = i; i3 < length; i3++) {
                                HeaderAvatar.zeroScrollDelay(objArr[i3]);
                            }
                        } else if (obj3 instanceof Collection) {
                            it = ((Collection) obj3).iterator();
                            while (it.hasNext()) {
                                HeaderAvatar.zeroScrollDelay(it.next());
                            }
                        }
                        stateMap.put("mode", Boolean.valueOf(z));
                        view2 = (View) stateMap.get("cont");
                        if (stateMap.info("cst").info("cfg").b("bubble")) {
                            view2.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                        }
                        obj2 = stateMap.get("lq_rect");
                        if (obj2 instanceof Map) {
                            ((Map) obj2).clear();
                        }
                        dBegin = MessageSelection.begin(stateMap, view);
                        double dHf = MessageSelection.hf(dBegin);
                        if (dBegin > 0.002d) {
                            iSaveLayerAlpha = -1;
                        } else {
                            iSaveLayerAlpha = -1;
                        }
                        i2 = iSaveLayerAlpha;
                        if (dBegin > 0.002d) {
                            z4 = false;
                        } else {
                            z4 = false;
                        }
                        if (z4) {
                            canvas2 = canvas;
                            d2 = d;
                        } else {
                            canvas2 = canvas;
                            d2 = d;
                            try {
                                try {
                TitleBubble.drawBubbleBar(stateMap, view, canvas2, d2);
            } catch (Throwable thBubble) {
                Util.err("bubble_bar", thBubble);
            }
                            } catch (Throwable th7) {
                                Util.err("bar_bubble", th7);
                            }
                        }
                        if (z4) {
                            d3 = d2;
                            canvas3 = canvas2;
                        } else {
                            try {
                                if (stateMap.info("cst").b(str2)) {
                                    if (!z2) {
                                        z10 = false;
                                    }
                                } else if (!z) {
                                    z10 = false;
                                }
                                if (zStockMode) {
                                    d3 = d2;
                                    canvas3 = canvas2;
                                } else {
                                    d3 = d2;
                                    canvas3 = canvas2;
                                    try {
                                        HeaderMenu.drawMenuPill(stateMap, view, canvas, z10, dDoubleValue);
                                    } catch (Throwable th8) {
                                        th = th8;
                                        Util.err("bar_menu", th);
                                    }
                                }
                            } catch (Throwable th9) {
                                th = th9;
                                d3 = d2;
                                canvas3 = canvas2;
                            }
                        }
                        if (!z4) {
                            try {
                                try {
                BackChip.drawBackCounter(stateMap, view, canvas3, d3);
            } catch (Throwable thBackDraw) {
                Util.err("back_draw", thBackDraw);
            }
                            } catch (Throwable th10) {
                                Util.err("bar_counter", th10);
                            }
                        }
                        if (i2 >= 0) {
                            canvas3.restoreToCount(i2);
                        }
                        if (dBegin > 0.002d) {
                            if (dBegin > 0.5d) {
                                try {
                                    obj = stateMap.get("lq_rect");
                                    if (obj instanceof Map) {
                                        ((Map) obj).clear();
                                    }
                                } catch (Throwable unused7) {
                                }
                            }
                            MessageSelection.drawTop(stateMap, view, canvas, d3, dBegin);
                        }
                    }
                }
                d = dNow;
                if (z) {
                    try {
                        stateMap.put("s_was_open", true);
                        stateMap.put("s_cl_pulsed", false);
                        if (z12 || ((z6 == z2 && z5 == z11) || (z6 == z2 && !z11 && stateMap.b("s_cl_pulsed")))) {
                            z8 = false;
                        } else {
                            z8 = true;
                        }
                        if (z7 && !stateMap.b("s_cl_pulsed")) {
                            stateMap.put("s_cl_pulsed", true);
                            z8 = true;
                        }
                        i = 0;
                        if (!z13) {
                            try {
                                stateMap.put("s_was_open", false);
                                if (z8 && !HeaderAvatar.lqAnyActive(stateMap)) {
                                    LiquidPress.pulse(stateMap);
                                }
                            } catch (Throwable th11) {
                                th = th11;
                                Util.err("edge_pulse", th);
                            }
                        } else if (z8) {
                            LiquidPress.pulse(stateMap);
                        }
                    } catch (Throwable th12) {
                        th = th12;
                        i = 0;
                        Util.err("edge_pulse", th);
                        if (stateMap.info("cst").b("lone")) {
                            HeaderMenu.stabilizeThreadHeader(stateMap, stateMap.d("sfe", 0.0d));
                        }
                        if (z2) {
                            HeaderAvatar.trimForward(stateMap, view);
                        }
                        if (!zStockMode) {
                            HeaderAvatar.hideMenuItems(stateMap, view);
                            HeaderAvatar.savedMenuClean(stateMap, view);
                        }
                        LiquidPress.killHeaderRipples(stateMap, view);
                        if (!zStockMode) {
                            HeaderAvatar.calmAvatar(stateMap);
                        }
                        obj3 = stateMap.info("cst").get("scroll_views");
                        if (obj3 instanceof List) {
                            list = (List) obj3;
                            size = list.size();
                            while (i4 < size) {
                                HeaderAvatar.zeroScrollDelay(list.get(i4));
                            }
                        } else if (obj3 instanceof Object[]) {
                            objArr = (Object[]) obj3;
                            length = objArr.length;
                            while (i3 < length) {
                                HeaderAvatar.zeroScrollDelay(objArr[i3]);
                            }
                        } else if (obj3 instanceof Collection) {
                            it = ((Collection) obj3).iterator();
                            while (it.hasNext()) {
                                HeaderAvatar.zeroScrollDelay(it.next());
                            }
                        }
                        stateMap.put("mode", Boolean.valueOf(z));
                        view2 = (View) stateMap.get("cont");
                        if (stateMap.info("cst").info("cfg").b("bubble")) {
                            view2.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                        }
                        obj2 = stateMap.get("lq_rect");
                        if (obj2 instanceof Map) {
                            ((Map) obj2).clear();
                        }
                        dBegin = MessageSelection.begin(stateMap, view);
                        double dHf2 = MessageSelection.hf(dBegin);
                        if (dBegin > 0.002d) {
                            iSaveLayerAlpha = -1;
                        } else {
                            iSaveLayerAlpha = -1;
                        }
                        i2 = iSaveLayerAlpha;
                        if (dBegin > 0.002d) {
                            z4 = false;
                        } else {
                            z4 = false;
                        }
                        if (z4) {
                            canvas2 = canvas;
                            d2 = d;
                            TitleBubble.drawBubbleBar(stateMap, view, canvas2, d2);
                        } else {
                            canvas2 = canvas;
                            d2 = d;
                        }
                        if (z4) {
                            if (stateMap.info("cst").b(str2)) {
                                if (!z2) {
                                    z10 = false;
                                }
                            } else if (!z) {
                                z10 = false;
                            }
                            if (zStockMode) {
                                d3 = d2;
                                canvas3 = canvas2;
                                HeaderMenu.drawMenuPill(stateMap, view, canvas, z10, dDoubleValue);
                            } else {
                                d3 = d2;
                                canvas3 = canvas2;
                            }
                        } else {
                            d3 = d2;
                            canvas3 = canvas2;
                        }
                        if (!z4) {
                            BackChip.drawBackCounter(stateMap, view, canvas3, d3);
                        }
                        if (i2 >= 0) {
                            canvas3.restoreToCount(i2);
                        }
                        if (dBegin > 0.002d) {
                            if (dBegin > 0.5d) {
                                obj = stateMap.get("lq_rect");
                                if (obj instanceof Map) {
                                    ((Map) obj).clear();
                                }
                            }
                            MessageSelection.drawTop(stateMap, view, canvas, d3, dBegin);
                        }
                    }
                } else {
                    if (z12) {
                        z8 = false;
                    } else {
                        z8 = false;
                    }
                    if (z7) {
                        stateMap.put("s_cl_pulsed", true);
                        z8 = true;
                    }
                    i = 0;
                    if (!z13) {
                        stateMap.put("s_was_open", false);
                        if (z8) {
                            LiquidPress.pulse(stateMap);
                        }
                    } else if (z8) {
                        LiquidPress.pulse(stateMap);
                    }
                }
            } catch (Throwable th13) {
                th = th13;
                d = dNow;
                str2 = "saved";
                i = i5;
            }
        } catch (Throwable th14) {
            th = th14;
            d = dNow;
            str2 = "saved";
        }
        try {
            if (stateMap.info("cst").b("lone")) {
                HeaderMenu.stabilizeThreadHeader(stateMap, stateMap.d("sfe", 0.0d));
            }
        } catch (Throwable th15) {
            Util.err("stabilize", th15);
        }
        if (z2) {
            HeaderAvatar.trimForward(stateMap, view);
        }
        if (!zStockMode && !z && !z2 && dDoubleValue < 0.002d) {
            HeaderAvatar.hideMenuItems(stateMap, view);
            HeaderAvatar.savedMenuClean(stateMap, view);
        }
        try {
            LiquidPress.killHeaderRipples(stateMap, view);
            if (!zStockMode) {
                HeaderAvatar.calmAvatar(stateMap);
            }
            obj3 = stateMap.info("cst").get("scroll_views");
            if (obj3 instanceof List) {
                list = (List) obj3;
                size = list.size();
                while (i4 < size) {
                    HeaderAvatar.zeroScrollDelay(list.get(i4));
                }
            } else if (obj3 instanceof Object[]) {
                objArr = (Object[]) obj3;
                length = objArr.length;
                while (i3 < length) {
                    HeaderAvatar.zeroScrollDelay(objArr[i3]);
                }
            } else if (obj3 instanceof Collection) {
                it = ((Collection) obj3).iterator();
                while (it.hasNext()) {
                    HeaderAvatar.zeroScrollDelay(it.next());
                }
            }
        } catch (Throwable th16) {
            Util.err("calm", th16);
        }
        stateMap.put("mode", Boolean.valueOf(z));
        try {
            view2 = (View) stateMap.get("cont");
            if (stateMap.info("cst").info("cfg").b("bubble") && Math.abs(view2.getTranslationX()) > 0.5d) {
                view2.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
            }
        } catch (Throwable unused8) {
        }
        try {
            obj2 = stateMap.get("lq_rect");
            if (obj2 instanceof Map) {
                ((Map) obj2).clear();
            }
        } catch (Throwable unused9) {
        }
        dBegin = MessageSelection.begin(stateMap, view);
        double dHf3 = MessageSelection.hf(dBegin);
        if (dBegin > 0.002d || dHf3 <= 0.001d || dHf3 >= 0.999d) {
            iSaveLayerAlpha = -1;
        } else {
            iSaveLayerAlpha = canvas.saveLayerAlpha(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, view.getWidth(), view.getHeight(), (int) Math.round(255.0d * dHf3));
        }
        i2 = iSaveLayerAlpha;
        if (dBegin > 0.002d || dHf3 > 0.001d) {
            z4 = false;
        } else {
            z4 = true;
        }
        if (z4) {
            canvas2 = canvas;
            d2 = d;
            try {
                TitleBubble.drawBubbleBar(stateMap, view, canvas2, d2);
            } catch (Throwable thBubble2) {
                Util.err("bubble_bar", thBubble2);
            }
        } else {
            canvas2 = canvas;
            d2 = d;
        }
        if (z4) {
            if (stateMap.info("cst").b(str2)) {
                if (!z2 && HeaderAvatar.actionFactor(view) <= 0.002d) {
                    z10 = false;
                }
            } else if (!z && dDoubleValue <= 0.002d) {
                z10 = false;
            }
            if (zStockMode) {
                d3 = d2;
                canvas3 = canvas2;
                HeaderMenu.drawMenuPill(stateMap, view, canvas, z10, dDoubleValue);
            } else {
                d3 = d2;
                canvas3 = canvas2;
            }
        } else {
            d3 = d2;
            canvas3 = canvas2;
        }
        if (!z4) {
            try {
                BackChip.drawBackCounter(stateMap, view, canvas3, d3);
            } catch (Throwable thBackDraw2) {
                Util.err("back_draw", thBackDraw2);
            }
        }
        if (i2 >= 0) {
            canvas3.restoreToCount(i2);
        }
        if (dBegin > 0.002d) {
            if (dBegin > 0.5d) {
                obj = stateMap.get("lq_rect");
                if (obj instanceof Map) {
                    ((Map) obj).clear();
                }
            }
            MessageSelection.drawTop(stateMap, view, canvas, d3, dBegin);
        }
    }

    public static void cfgRefresh(View view, StateMap stateMap) {
        int i;
        try {
            StateMap stateMapInfo = stateMap.info("cst");
            if (stateMapInfo == null || stateMapInfo.i("cfg_v", -1) == (i = StateRegistry.cfgVersion)) {
                return;
            }
            boolean z = stateMapInfo.i("cfg_v", -1) == -1;
            stateMapInfo.put("cfg_v", Integer.valueOf(i));
            if (!z && stateMapInfo.get("cfg") != null) {
                stateMapInfo.put("cfg", StateRegistry.loadCfg());
                stateMap.put("chip_key", null);
                stateMap.put("t_count", Double.valueOf(0.0d));
                Object obj = stateMap.get("cont");
                if (obj instanceof View) {
                    ((View) obj).requestLayout();
                }
                view.requestLayout();
                view.invalidate();
            }
        } catch (Throwable thp6) {
            Util.err("cfg_refresh", thp6);
        }
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.ActionBar.ActionBar", "dispatchDraw", new BarDrawHook("d")) + 0 + Hooks.all("org.telegram.ui.ActionBar.ActionBar", "onLayout", new BarLayoutHook());
    }

    private static boolean rb(Object obj, String str) {
        return StateMap.truthy(Reflect.call(obj, str, new Object[0]));
    }

    public static void relayoutBarTitle(StateMap stateMap, View view) {
        View view2;
        int iRint;
        Object objPf;
        StateMap stateMapInfo = stateMap.info("cst");
        if (stateMapInfo.b("lone") || stateMapInfo.b("ab_title")) {
            try {
                if (rb(view, "isSearchFieldVisible") || rb(view, "isActionModeShowed")) {
                    return;
                }
            } catch (Throwable unused) {
            }
            try {
                view2 = (View) Reflect.call(view, "getTitleTextView", new Object[0]);
            } catch (Throwable unused2) {
                view2 = null;
            }
            if (view2 == null && (objPf = Util.pf(view, "titleTextView")) != null) {
                view2 = (View) Array.get(objPf, 0);
            }
            if (view2 == null || view2.getVisibility() != 0) {
                return;
            }
            Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.ActionBar");
            int iDp = Util.dp(46.0d);
            double height = ((double) (view.getHeight() - Math.floorDiv(Util.safeInt(Reflect.callStatic(cls, "getCurrentActionBarHeight", new Object[0]), 0) + iDp, 2))) + (((double) iDp) / 2.0d);
            int top = view2.getTop();
            int bottom = view2.getBottom();
            if (bottom - top > 0 && (iRint = (int) Math.rint(height - (((double) (top + bottom)) / 2.0d))) != 0 && Math.abs(iRint) <= Util.dp(30.0d)) {
                view2.layout(view2.getLeft(), top + iRint, view2.getRight(), bottom + iRint);
            }
        }
    }

    public static void retLayerClose(View view, Canvas canvas) {
        int[] iArrRemove = RET_LAYERS.remove(Integer.valueOf(view.hashCode()));
        if (iArrRemove == null || iArrRemove[0] != canvas.hashCode()) {
            return;
        }
        canvas.restoreToCount(iArrRemove[1]);
    }

    public static void retLayerOpen(View view, Canvas canvas, String str) {
        StateMap stateMap;
        if ("d".equals(str) && (stateMap = StateRegistry.BARS.get(Integer.valueOf(view.hashCode()))) != null) {
            if (stateMap.get("ret_t0") == null && stateMap.get("ret_hold") == null && !stateMap.b("ret_f") && stateMap.get("ret_prog") == null && stateMap.get("ent_t0") == null) {
                return;
            }
            double d = LiquidPress.retTick(stateMap)[0];
            if (d >= 0.999d) {
                return;
            }
            RET_LAYERS.put(Integer.valueOf(view.hashCode()), new int[]{canvas.hashCode(), canvas.saveLayerAlpha(EdgeBlur.EDGE_EXTRA_DP, -Util.dp(10.0d), view.getWidth(), view.getHeight() + Util.dp(120.0d), (int) (Math.max(0.0d, Math.min(1.0d, d)) * 255.0d))});
        }
    }
}
