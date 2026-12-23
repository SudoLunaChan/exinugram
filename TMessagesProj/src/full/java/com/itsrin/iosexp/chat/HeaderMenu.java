package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderMenu {
    public static final HashMap<Integer, Object> FORUM_DONE = new HashMap<>();

    public static final class SetupGlassHook extends XC_MethodHook {
        public SetupGlassHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = methodHookParam.thisObject;
                int iHashCode = obj.hashCode();
                HeaderMenu.FORUM_DONE.remove(Integer.valueOf(iHashCode));
                HeaderMenu.dropForumBackCircle(obj, iHashCode);
            } catch (Throwable thp1) {
                Util.err("setup_glass_hook", thp1);
            }
        }
    }

    private HeaderMenu() {
    }

    /* JADX WARN: Code duplicated, block: B:102:0x01df  */
    /* JADX WARN: Code duplicated, block: B:104:0x01e5  */
    /* JADX WARN: Code duplicated, block: B:106:0x01ea  */
    /* JADX WARN: Code duplicated, block: B:107:0x01ec A[Catch: all -> 0x01dc, TRY_ENTER, TryCatch #11 {all -> 0x01dc, blocks: (B:97:0x01c0, B:107:0x01ec, B:109:0x01f2), top: B:272:0x01b3 }] */
    /* JADX WARN: Code duplicated, block: B:119:0x0214  */
    /* JADX WARN: Code duplicated, block: B:123:0x021c  */
    /* JADX WARN: Code duplicated, block: B:126:0x0235  */
    /* JADX WARN: Code duplicated, block: B:129:0x023c  */
    /* JADX WARN: Code duplicated, block: B:131:0x0240  */
    /* JADX WARN: Code duplicated, block: B:134:0x0276  */
    /* JADX WARN: Code duplicated, block: B:135:0x02bb  */
    /* JADX WARN: Code duplicated, block: B:138:0x02eb  */
    /* JADX WARN: Code duplicated, block: B:140:0x02ef  */
    /* JADX WARN: Code duplicated, block: B:143:0x02fb  */
    /* JADX WARN: Code duplicated, block: B:145:0x02ff  */
    /* JADX WARN: Code duplicated, block: B:159:0x0346  */
    /* JADX WARN: Code duplicated, block: B:162:0x0350  */
    /* JADX WARN: Code duplicated, block: B:163:0x0356  */
    /* JADX WARN: Code duplicated, block: B:167:0x0362  */
    /* JADX WARN: Code duplicated, block: B:172:0x0389 A[Catch: all -> 0x0404, TryCatch #2 {all -> 0x0404, blocks: (B:169:0x0366, B:170:0x036f, B:172:0x0389, B:174:0x039c, B:164:0x035a), top: B:265:0x035a }] */
    /* JADX WARN: Code duplicated, block: B:173:0x039b  */
    /* JADX WARN: Code duplicated, block: B:177:0x03a8  */
    /* JADX WARN: Code duplicated, block: B:178:0x03ab  */
    /* JADX WARN: Code duplicated, block: B:182:0x03d3  */
    /* JADX WARN: Code duplicated, block: B:184:0x03d7  */
    /* JADX WARN: Code duplicated, block: B:187:0x03f2  */
    /* JADX WARN: Code duplicated, block: B:189:0x03f6  */
    /* JADX WARN: Code duplicated, block: B:195:0x040a  */
    /* JADX WARN: Code duplicated, block: B:197:0x040e  */
    /* JADX WARN: Code duplicated, block: B:200:0x0422  */
    /* JADX WARN: Code duplicated, block: B:201:0x042f  */
    /* JADX WARN: Code duplicated, block: B:204:0x0448  */
    /* JADX WARN: Code duplicated, block: B:206:0x0452  */
    /* JADX WARN: Code duplicated, block: B:209:0x0462  */
    /* JADX WARN: Code duplicated, block: B:212:0x046d A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:217:0x0481  */
    /* JADX WARN: Code duplicated, block: B:218:0x0498  */
    /* JADX WARN: Code duplicated, block: B:220:0x04a0  */
    /* JADX WARN: Code duplicated, block: B:225:0x04ac  */
    /* JADX WARN: Code duplicated, block: B:228:0x04bc  */
    /* JADX WARN: Code duplicated, block: B:229:0x04c5  */
    /* JADX WARN: Code duplicated, block: B:234:0x04d7 A[Catch: all -> 0x051d, TryCatch #12 {all -> 0x051d, blocks: (B:232:0x04d1, B:234:0x04d7, B:236:0x04dd, B:239:0x04ec, B:241:0x04f4, B:243:0x04fa, B:245:0x050a, B:249:0x0515), top: B:281:0x04d1 }] */
    /* JADX WARN: Code duplicated, block: B:281:0x04d1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:285:0x010e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:287:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:290:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:291:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:45:0x00ce  */
    /* JADX WARN: Code duplicated, block: B:55:0x0108 A[Catch: all -> 0x0524, TRY_LEAVE, TryCatch #3 {all -> 0x0524, blocks: (B:53:0x0102, B:55:0x0108, B:67:0x0126, B:69:0x012e, B:71:0x0136, B:73:0x013c, B:84:0x0156, B:86:0x015c), top: B:267:0x0102 }] */
    /* JADX WARN: Code duplicated, block: B:59:0x0114 A[Catch: all -> 0x011f, TRY_LEAVE, TryCatch #14 {all -> 0x011f, blocks: (B:57:0x010e, B:59:0x0114), top: B:285:0x010e }] */
    /* JADX WARN: Code duplicated, block: B:63:0x011f  */
    /* JADX WARN: Code duplicated, block: B:66:0x0124 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:77:0x0149  */
    /* JADX WARN: Code duplicated, block: B:79:0x014d A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:83:0x0154  */
    /* JADX WARN: Code duplicated, block: B:86:0x015c A[Catch: all -> 0x0524, TRY_LEAVE, TryCatch #3 {all -> 0x0524, blocks: (B:53:0x0102, B:55:0x0108, B:67:0x0126, B:69:0x012e, B:71:0x0136, B:73:0x013c, B:84:0x0156, B:86:0x015c), top: B:267:0x0102 }] */
    /* JADX WARN: Code duplicated, block: B:89:0x0169  */
    /* JADX WARN: Code duplicated, block: B:91:0x0177  */
    public static void drawMenuPill(StateMap stateMap, View view, Canvas canvas, boolean z, double d) {
        try {
            StateMap info = stateMap.info("cst");
            boolean saved = info.b("saved");
            boolean noAv = !z && noAvatarHeader(stateMap, info);
            boolean active = !z && !noAv && !stateMap.b("preview") && info.b("ready") && !stateMap.b("menu_na");
            int pillH = Util.dp(46.0d);
            int pad = Util.dp(6.0d);
            int width = view.getWidth();
            int right = width - pad;
            int maxLeft = right - pillH;
            int menuLeft = maxLeft;
            double actionF = 0.0d;
            if (active) {
                menuLeft = Util.safeInt(Integer.valueOf(HeaderLayout.menuPillLeftBar(info, saved, width)), 0);
                if (menuLeft < maxLeft - Util.dp(3.0d) && !saved) {
                    active = false;
                    actionF = 0.0d;
                } else if (saved) {
                    actionF = 0.0d;
                } else {
                    try {
                        actionF = HeaderAvatar.actionFactor(view);
                        if (actionF > 0.002d) {
                            int items = HeaderAvatar.amItemsW(view);
                            if (items > 0) {
                                menuLeft = (int) Math.rint(((double) right) - (((double) pillH) + (((double) (Math.max(pillH, items) - pillH)) * HeaderAvatar.amK(actionF))));
                                if (actionF < 0.999d) {
                                    view.postInvalidateOnAnimation();
                                }
                            } else {
                                actionF = 0.0d;
                            }
                        }
                    } catch (Throwable th) {
                        Util.err("menu_morph", th);
                        actionF = 0.0d;
                    }
                }
            }
            boolean baseActive = active;
            Object doNotDraw = Reflect.get(view, "doNotDrawGlassMenu");
            if (doNotDraw == null) {
                stateMap.put("menu_na", Boolean.TRUE);
                return;
            }
            boolean selectionActive = false;
            if (MessageSelection.on() && MessageSelection.raw(view) > 0.002d) {
                selectionActive = true;
            }
            if (!selectionActive && z && (info.b("lone") || info.b("ab_title") || noAvatarHeader(stateMap, info) || isThreadFragment(stateMap.get("parent")))) {
                selectionActive = true;
            }
            // ExInuGram: only suppress the stock glass menu while this engine actually draws
            // its own pill. Suppressing it on avatar-less / action-mode screens (where we
            // return early below) left the header with no menu pill at all.
            boolean drawGlass = baseActive;
            if (StateMap.truthy(doNotDraw) != drawGlass) {
                Reflect.set(view, "doNotDrawGlassMenu", Boolean.valueOf(drawGlass));
            }
            if (!baseActive) {
                menuScaleReset(stateMap, view);
                stateMap.put("av_sc", Double.valueOf(1.0d));
                LiquidPress.lqReleaseInfo(stateMap);
                return;
            }
            int actionBarHeight = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
            int topBase = view.getHeight() - Math.floorDiv(actionBarHeight + pillH, 2);
            StateMap menuh = stateMap.info("menuh");
            if (menuh == null) {
                menuh = new StateMap();
                stateMap.put("menuh", menuh);
            }
            View avatar = (View) info.get("avatar");
            double scaleMul;
            double alpha;
            if (saved) {
                alpha = Math.max(0.0d, Math.min(1.0d, 1.0d - (3.2d * d)));
                scaleMul = (0.16d * alpha) + 0.84d;
            } else if (actionF > 0.002d) {
                alpha = 1.0d;
                scaleMul = 1.0d;
            } else if (avatar != null && avatar.getVisibility() == 0) {
                alpha = avatar.getAlpha();
                if (info.b("snap_mode")) {
                    alpha = info.d("snap_a", 0.0d);
                }
                scaleMul = 1.0d;
            } else {
                alpha = 1.0d;
                scaleMul = 1.0d;
            }
            double ret = LiquidPress.retK(stateMap)[1];
            int curLeft = (saved || actionF > 0.002d) ? Math.min(maxLeft, menuLeft) : maxLeft;
            double pulseScale = scaleMul * ret * stateMap.anim("pulse").get();
            boolean idle = d <= 0.002d && actionF <= 0.002d;
            if (!idle) {
                LiquidPress.lqReleaseInfo(stateMap);
            }
            double shrinkRange = right - curLeft;
            double delta = pulseScale - 1.0d;
            int shiftX = (int) Math.rint((shrinkRange * delta) / 2.0d);
            double pillHd = pillH;
            int shiftY = (int) Math.rint((pillHd * delta) / 2.0d);
            double left = curLeft - shiftX;
            double top = topBase - shiftY;
            double right2 = right + shiftX;
            double bottom = pillH + topBase + shiftY;
            if (idle) {
                double[] rect = LiquidPress.lqRect(stateMap, view, "menu", left, top, right2, bottom);
                left = rect[0];
                top = rect[1];
                right2 = rect[2];
                bottom = rect[3];
            }
            if (Math.abs(delta) > 0.002d || alpha < 0.99d) {
                view.postInvalidateOnAnimation();
            }
            double drawAlpha = 0.0d;
            if (alpha > 0.01d) {
                boolean layered = false;
                int saveLayer = -1;
                if (alpha < 0.99d) {
                    int pad14 = Util.dp(14.0d);
                    double p = pad14;
                    float sl = (float) (left - p);
                    float st = (float) (top - p);
                    float sr = (float) (right2 + p);
                    float sb = (float) (bottom + p);
                    double layerA = Math.max(0.0d, Math.min(1.0d, alpha));
                    try {
                        saveLayer = canvas.saveLayerAlpha(sl, st, sr, sb, (int) (layerA * 255.0d));
                        layered = true;
                    } catch (Throwable th) {
                        Util.err("menu_layer", th);
                    }
                }
                try {
                    double corner;
                    if (saved) {
                        corner = 1.0d;
                    } else {
                        corner = HeaderAvatar.pillCorner(info, avatar);
                    }
                    double pillScale = corner;
                    if (pillScale < 0.999d && actionF > 0.002d) {
                        pillScale += (1.0d - pillScale) * HeaderAvatar.amK(actionF);
                    }
                    int rLeft = (int) Math.rint(left);
                    int rTop = (int) Math.rint(top);
                    int rRight = (int) Math.rint(right2);
                    int rBottom = (int) Math.rint(bottom);
                    Double cornerOverride = pillScale < 0.999d ? Double.valueOf((((double) Math.min(rRight - rLeft, rBottom - rTop)) / 2.0d) * pillScale) : null;
                    Object parent = stateMap.get("parent");
                    double pillAlpha = layered ? 1.0d : alpha;
                    GlassPill.drawPill(menuh, view, parent, canvas, rLeft, rTop, rRight, rBottom, true, pillAlpha, cornerOverride);
                    if (idle) {
                        double hlAlpha = layered ? 1.0d : alpha;
                        LiquidPress.lqHighlight(stateMap, view, canvas, "menu", left, top, right2, bottom, hlAlpha, saved, pillScale);
                    }
                    drawAlpha = 0.0d;
                    if (layered) {
                        canvas.restoreToCount(saveLayer);
                    }
                } catch (Throwable th) {
                    if (layered) {
                        canvas.restoreToCount(saveLayer);
                    }
                    throw th;
                }
            }
            double contentScale;
            double lqY;
            if (idle) {
                double[] content = LiquidPress.lqContent(stateMap, "menu", pillHd);
                contentScale = content[0];
                drawAlpha = content[1];
                lqY = content[2];
            } else {
                contentScale = 1.0d;
                lqY = drawAlpha;
            }
            double menuScaleVal = pulseScale * contentScale;
            double centerX = ((double) curLeft + (double) right) / 2.0d;
            double centerY = topBase;
            double halfH = pillHd / 2.0d;
            if (saved) {
                Object menu = info.get("menu");
                if (menu == null) {
                    menu = Reflect.get(view, "menu");
                    info.put("menu", menu);
                }
                if (ChatSearch.srchFactor(stateMap) > 0.002d) {
                    menuScaleReset(stateMap, view);
                    try {
                        if (stateMap.b("menu_tx_set") && menu != null) {
                            ((View) menu).setTranslationX(0.0f);
                            stateMap.put("menu_tx_set", Boolean.FALSE);
                        }
                    } catch (Throwable th) {
                        Util.err("menu_tx_close", th);
                    }
                } else {
                    double inner = menuInnerShift(stateMap, menu, null, curLeft, right);
                    menuScale(stateMap, menu, menuScaleVal, centerX, centerY + halfH, drawAlpha + inner, lqY);
                }
            } else {
                double avScale = (avatar != null && !info.b("snap_mode") && actionF <= 0.002d) ? menuScaleVal : 1.0d;
                stateMap.put("av_sc", Double.valueOf(avScale));
                stateMap.put("av_fx", actionF <= 0.002d ? new double[]{menuScaleVal, drawAlpha, lqY} : new double[]{1.0d, 0.0d, 0.0d});
                try {
                    if (avatar != null && avatar.getVisibility() == 0 && !info.b("snap_mode")) {
                        double bx = Math.abs(drawAlpha);
                        double by = Math.abs(lqY);
                        if (bx > 0.05d || by > 0.05d || stateMap.b("av_moved")) {
                            avatar.setTranslationX((float) drawAlpha);
                            avatar.setTranslationY((float) lqY);
                            stateMap.put("av_moved", Boolean.valueOf(bx > 0.05d || by > 0.05d));
                        }
                    }
                } catch (Throwable th) {
                    Util.err("av_move", th);
                }
            }
        } catch (Throwable th) {
            stateMap.put("menu_na", Boolean.TRUE);
            Util.err("menu_take", th);
        }
    }

    public static void drawThreadTitle(StateMap stateMap, View view, Canvas canvas) {
        StateMap stateMapInfo = stateMap.info("cst");
        if (stateMapInfo.b("t_ovr")) {
            View view2 = (View) stateMapInfo.get("title");
            View view3 = (View) stateMap.get("cont");
            if (view2 == null || view2.getVisibility() != 0) {
                return;
            }
            double dMax = Math.max(0.0d, Math.min(1.0d, 1.0d - (stateMap.d("sfe", 0.0d) * 1.6d)));
            if (dMax <= 0.01d) {
                return;
            }
            int width = view2.getWidth();
            int height = view2.getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            double left = ((double) view3.getLeft()) + ((double) view2.getLeft()) + stateMapInfo.d("t_tx", 0.0d);
            double top = ((double) view3.getTop()) + ((double) view3.getTranslationY()) + ((double) view2.getTop()) + ((double) view2.getTranslationY());
            int iSaveLayerAlpha = canvas.saveLayerAlpha((float) (left - 4.0d), (float) (top - 4.0d), (float) (((double) width) + left + 4.0d), (float) (((double) height) + top + 4.0d), (int) (dMax * 255.0d));
            try {
                canvas.translate((float) left, (float) top);
                view2.draw(canvas);
                canvas.restoreToCount(iSaveLayerAlpha);
            } catch (Throwable thp3) {
                canvas.restoreToCount(iSaveLayerAlpha);
                throw thp3;
            }
        }
    }

    public static void dropForumBackCircle(Object obj, int i) {
        HashMap<Integer, Object> map = FORUM_DONE;
        Object obj2 = map.get(Integer.valueOf(i));
        if (Boolean.TRUE.equals(obj2)) {
            return;
        }
        int iIntValue = obj2 instanceof Integer ? ((Integer) obj2).intValue() : 0;
        if (iIntValue > 40) {
            return;
        }
        try {
            Object objPf = Util.pf(obj, "glassDrawableBack");
            if (objPf == null) {
                map.put(Integer.valueOf(i), Boolean.TRUE);
                return;
            }
            Object objPf2 = Util.pf(obj, "parentFragment");
            if (objPf2 == null) {
                map.put(Integer.valueOf(i), Integer.valueOf(iIntValue + 1));
                return;
            }
            boolean zTruthy = StateMap.truthy(Util.pf(obj, "glassOnlyBack"));
            boolean zContains = objPf2.getClass().getName().contains("TopicsFragment");
            if (!zContains && !TextFit.isChatFragment(objPf2)) {
                zContains = StateMap.truthy(Util.pf(obj, "glassModeIsForum"));
            }
            if (!zContains && !zTruthy) {
                map.put(Integer.valueOf(i), Boolean.TRUE);
                return;
            }
            Field fieldJfield = GlassPill.jfield(obj, "glassDrawableBack");
            try {
                fieldJfield.setAccessible(true);
                fieldJfield.set(obj, null);
            } catch (Throwable unused) {
                Reflect.set(obj, "glassDrawableBack", null);
            }
            if (Util.pf(obj, "glassDrawableBack") != null) {
                Reflect.call(objPf, "setAlpha", 0);
            }
            FORUM_DONE.put(Integer.valueOf(i), Boolean.TRUE);
            ((View) obj).invalidate();
        } catch (Throwable thp4) {
            Util.err("forum_circle", thp4);
            FORUM_DONE.put(Integer.valueOf(i), Integer.valueOf(iIntValue + 1));
        }
    }

    public static int install() {
        String[] strArr = {"setupGlass", "setGlassOnlyBack", "setTitleCentered"};
        int iAll = 0;
        for (int i = 0; i < 3; i++) {
            iAll += Hooks.all(HeaderLayout.AB_NAME, strArr[i], new SetupGlassHook());
        }
        return iAll;
    }

    private static boolean isThreadFragment(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            return ProfileOpen.isThreadChat(obj);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static double menuInnerShift(StateMap stateMap, Object obj, Object obj2, double d, double d2) {
        ViewGroup viewGroup;
        View view;
        if (obj == null) {
            return 0.0d;
        }
        try {
            ViewGroup viewGroup2 = (ViewGroup) obj;
            View view2 = (View) obj2;
            if (view2 == null) {
                for (int i = 0; i < viewGroup2.getChildCount(); i++) {
                    View childAt = viewGroup2.getChildAt(i);
                    if (childAt.getVisibility() == 0 && childAt.getWidth() > 0 && (view2 == null || childAt.getLeft() > view2.getLeft())) {
                        view2 = childAt;
                    }
                }
                if (view2 == null) {
                    return 0.0d;
                }
            }
            int[] iArr = {(int) d, (int) d2, viewGroup2.getLeft(), view2.getLeft(), view2.getWidth(), viewGroup2.getChildCount()};
            Object obj3 = stateMap.get("menu_sh");
            if (obj3 != null) {
                Object[] objArr = (Object[]) obj3;
                if (Arrays.equals((int[]) objArr[0], iArr)) {
                    return ((Double) objArr[1]).doubleValue();
                }
            }
            double left = viewGroup2.getLeft();
            double left2 = ((double) view2.getLeft()) + left + (((double) view2.getWidth()) / 2.0d);
            Double dValueOf = null;
            int i2 = 0;
            while (i2 < viewGroup2.getChildCount()) {
                View childAt2 = viewGroup2.getChildAt(i2);
                if (childAt2 == view2 || childAt2.getVisibility() != 0 || childAt2.getWidth() <= 0) {
                    viewGroup = viewGroup2;
                    view = view2;
                } else {
                    viewGroup = viewGroup2;
                    view = view2;
                    double left3 = ((double) childAt2.getLeft()) + left + (((double) childAt2.getWidth()) / 2.0d);
                    if (dValueOf == null || left3 < dValueOf.doubleValue()) {
                        dValueOf = Double.valueOf(left3);
                    }
                }
                i2++;
                viewGroup2 = viewGroup;
                view2 = view;
            }
            double dMax = (dValueOf == null || dValueOf.doubleValue() >= left2) ? 0.0d : Math.max(-Util.dp(26.0d), Math.min(Util.dp(6.0d), (-((dValueOf.doubleValue() - d) - (d2 - left2))) / 2.0d));
            stateMap.put("menu_sh", new Object[]{iArr, Double.valueOf(dMax)});
            return dMax;
        } catch (Throwable thp5) {
            Util.err("menu_inner_shift", thp5);
            return 0.0d;
        }
    }

    public static void menuScale(StateMap stateMap, Object obj, double d, double d2, double d3) {
        menuScale(stateMap, obj, d, d2, d3, 0.0d, 0.0d);
    }

    public static void menuScale(StateMap stateMap, Object obj, double d, double d2, double d3, double d4, double d5) {
        if (obj == null) {
            return;
        }
        try {
            View view = (View) obj;
            double[] dArr = {Math.rint(d * 1000.0d) / 1000.0d, Math.rint(d2), Math.rint(d3), Math.rint(d4 * 10.0d) / 10.0d, Math.rint(d5 * 10.0d) / 10.0d};
            Object obj2 = stateMap.get("menu_key");
            if (obj2 == null || !Arrays.equals((double[]) obj2, dArr)) {
                stateMap.put("menu_key", dArr);
                stateMap.put("menu_pk", Double.valueOf(d));
                view.setPivotX((float) (d2 - ((double) view.getLeft())));
                view.setPivotY((float) (d3 - ((double) view.getTop())));
                float f = (float) d;
                view.setScaleX(f);
                view.setScaleY(f);
                view.setTranslationX((float) d4);
                view.setTranslationY((float) d5);
            }
        } catch (Throwable thp6) {
            Util.err("menu_scale", thp6);
        }
    }

    public static void menuScaleReset(StateMap stateMap, Object obj) {
        try {
            menuScaleResetStrict(stateMap, obj);
        } catch (Throwable thp7) {
            Util.err("menu_scale_reset", thp7);
        }
    }

    public static void menuScaleResetStrict(StateMap stateMap, Object obj) {
        if (stateMap.get("menu_key") != null) {
            Object obj2 = stateMap.info("cst").get("menu");
            if (obj2 == null) {
                obj2 = Reflect.get(obj, "menu");
            }
            if (obj2 != null) {
                View view = (View) obj2;
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                view.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
            }
            stateMap.put("menu_pk", Double.valueOf(1.0d));
            stateMap.put("menu_key", null);
        }
    }

    public static boolean noAvatarHeader(StateMap stateMap, StateMap stateMap2) {
        try {
            if (stateMap2.b("saved")) {
                return false;
            }
            Object obj = stateMap.get("parent");
            if (obj != null) {
                Object objCall = Reflect.call(obj, "getChatMode", new Object[0]);
                Class<?> cls = Reflect.cls("org.telegram.ui.ChatActivity");
                if ((objCall instanceof Number) && cls != null) {
                    int iIntValue = ((Number) objCall).intValue();
                    Object obj2 = Reflect.getStatic(cls, "MODE_PINNED");
                    Object obj3 = Reflect.getStatic(cls, "MODE_SCHEDULED");
                    if (((obj2 instanceof Number) && ((Number) obj2).intValue() == iIntValue) || ((obj3 instanceof Number) && ((Number) obj3).intValue() == iIntValue)) {
                        return true;
                    }
                }
            }
            Object obj4 = stateMap2.get("avatar");
            if ((obj4 instanceof View) && ((View) obj4).getVisibility() == 8) {
                return true;
            }
        } catch (Throwable thp8) {
            Util.err("no_avatar_hdr", thp8);
        }
        return false;
    }

    public static void stabilizeThreadHeader(StateMap stateMap, double d) {
        double translationX;
        int i;
        StateMap stateMapInfo = stateMap.info("cst");
        View view = (View) stateMap.get("cont");
        View view2 = (View) stateMapInfo.get("title");
        View view3 = (View) stateMap.get("bar");
        double dNow = Util.now();
        if (view2 != null) {
            try {
                translationX = view2.getTranslationX();
            } catch (Throwable unused) {
                translationX = 0.0d;
            }
        } else {
            translationX = 0.0d;
        }
        if (view2 != null && d <= 0.002d && dNow >= stateMapInfo.d("t_tail", 0.0d)) {
            stateMapInfo.put("t_tx", Double.valueOf(translationX));
        }
        View[] viewArr = {view, view2, (View) stateMapInfo.get("subtitle")};
        int i2 = 0;
        for (int i3 = 3; i2 < i3; i3 = 3) {
            View view4 = viewArr[i2];
            if (view4 != null && Math.abs(view4.getTranslationX()) > 0.5d) {
                view4.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
            }
            i2++;
        }
        if (view2 == null) {
            return;
        }
        if (d <= 0.002d && dNow >= stateMapInfo.d("t_tail", 0.0d) && !stateMapInfo.b("t_ovr")) {
            try {
                if (Math.abs(view2.getTranslationY()) > 0.5d) {
                    view2.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                }
            } catch (Throwable thp9) {
                Util.err("thr_ty", thp9);
            }
        }
        if (d > 0.002d) {
            stateMapInfo.put("t_tail", Double.valueOf(220.0d + dNow));
        }
        if (d > 0.002d || dNow < stateMapInfo.d("t_tail", 0.0d)) {
            stateMapInfo.put("t_ovr", Boolean.TRUE);
            if (view2.getAlpha() > 0.01d) {
                view2.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            }
            try {
                Field fieldJfield = GlassPill.jfield(view2, "scrollingOffset");
                if (fieldJfield != null) {
                    i = 1;
                    fieldJfield.setAccessible(true);
                    fieldJfield.setFloat(view2, EdgeBlur.EDGE_EXTRA_DP);
                } else {
                    i = 1;
                }
                if (Reflect.has(view2, "setScrolling", i)) {
                    Object[] objArr = new Object[i];
                    objArr[0] = Boolean.FALSE;
                    Reflect.call(view2, "setScrolling", objArr);
                }
            } catch (Throwable unused2) {
            }
            if (view3 == null) {
                return;
            }
        } else {
            if (!stateMapInfo.b("t_ovr")) {
                return;
            }
            if (Math.abs(translationX - stateMapInfo.d("t_tx", 0.0d)) < 1.5d || dNow > stateMapInfo.d("t_tail", 0.0d) + 600.0d) {
                stateMapInfo.put("t_ovr", Boolean.FALSE);
                view2.setAlpha(1.0f);
                return;
            } else if (view3 == null) {
                return;
            }
        }
        view3.postInvalidateOnAnimation();
    }

    public static double wave(double d) {
        return HeaderMath.ellipsisWave(d);
    }
}
