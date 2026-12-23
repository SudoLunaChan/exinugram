package com.itsrin.iosexp.chat;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderAvatar {
    public static final double SRCH_AV_END = 0.28d;
    private static final HashMap<Class<?>, Object> ZSD = new HashMap<>();

    public static double[] actionBounds(StateMap stateMap, Object obj, double d, double d2, double d3) {
        int iMax = 0;
        int iMax2 = 0;
        View view = (View) obj;
        int iDp = Util.dp(6.0d);
        int iDp2 = Util.dp(46.0d);
        double width = view.getWidth();
        StateMap stateMapInfo = stateMap.info("cst");
        try {
            Object objCall = Reflect.call(view, "getActionMode", new Object[0]);
            iMax = objCall != null ? Math.max(0, Util.safeInt(Reflect.call(objCall, "getItemsWidth", new Object[0]), 0) - Util.dp(2.0d)) : 0;
        } catch (Throwable unused) {
        }
        try {
            Object obj2 = stateMapInfo.get("menu");
            if (obj2 == null) {
                obj2 = Reflect.get(view, "menu");
                stateMapInfo.put("menu", obj2);
            }
            iMax2 = obj2 != null ? Math.max(0, HeaderLayout.menuItemsW(stateMapInfo, obj2) - Util.dp(2.0d)) : 0;
        } catch (Throwable unused2) {
        }
        int i = iDp * 2;
        double d4 = i;
        double d5 = d + ((((double) (iDp2 + i)) - d) * d3);
        double dMax = d2 + ((((width - ((double) Math.max(iDp2, iMax))) - d4) - d2) * d3);
        double d6 = iDp2;
        double dMax2 = (width - Math.max(d6, ((double) iMax2) + (((double) (iMax - iMax2)) * amK(d3)))) - d4;
        if (dMax > dMax2) {
            dMax = dMax2;
        }
        double d7 = d5 + d6;
        if (dMax < d7) {
            dMax = d7;
        }
        return new double[]{d5, dMax};
    }

    public static double actionFactor(Object obj) {
        if (MessageSelection.on()) {
            return 0.0d;
        }
        Object objCall = Reflect.call(obj, "getActionModeFactor", new Object[0]);
        if (objCall instanceof Number) {
            return Math.max(0.0d, Math.min(1.0d, ((Number) objCall).floatValue()));
        }
        Object objCall2 = Reflect.call(obj, "isActionModeShowed", new Object[0]);
        return ((objCall2 instanceof Boolean) && ((Boolean) objCall2).booleanValue()) ? 1.0d : 0.0d;
    }

    public static int amItemsW(Object obj) {
        try {
            Object objCall = Reflect.call(obj, "getActionMode", new Object[0]);
            if (objCall != null) {
                return Math.max(0, Util.safeInt(Reflect.call(objCall, "getItemsWidth", new Object[0]), 0) - Util.dp(2.0d));
            }
        } catch (Throwable unused) {
        }
        return 0;
    }

    public static double amK(double d) {
        return HeaderMath.actionPillGrowth(d);
    }

    public static double avatarSearchAlpha(double d) {
        return HeaderMath.avatarSearchAlpha(d, 0.28d);
    }

    /* JADX WARN: Code duplicated, block: B:102:0x01e3  */
    /* JADX WARN: Code duplicated, block: B:104:0x01e9  */
    /* JADX WARN: Code duplicated, block: B:106:0x01ed  */
    /* JADX WARN: Code duplicated, block: B:108:0x01f3  */
    /* JADX WARN: Code duplicated, block: B:83:0x0181  */
    /* JADX WARN: Code duplicated, block: B:87:0x0192  */
    /* JADX WARN: Code duplicated, block: B:90:0x019e  */
    /* JADX WARN: Code duplicated, block: B:92:0x01b1  */
    public static void avatarSnapshotStep(StateMap stateMap, StateMap stateMap2, View view, View view2) {
        double dActionFactor = 0.0d;
        double d = 0.0d;
        String strS;
        double dAvatarSearchAlpha;
        if (view == null || stateMap2.b("saved")) {
            return;
        }
        double dNow = Util.now();
        double d2 = stateMap.d("sfe", 0.0d);
        double d3 = stateMap2.d("sf_prev", 0.0d);
        stateMap2.put("sf_prev", Double.valueOf(d2));
        try {
            Object obj = stateMap.get("bar");
            dActionFactor = obj != null ? actionFactor(obj) : 0.0d;
        } catch (Throwable unused) {
        }
        String strS2 = stateMap2.s("snap_mode");
        if (d2 <= 0.002d && (strS2 == null || strS2.equals("fx") || strS2.equals("sel")) && (dActionFactor > 0.002d || menuPressActive(stateMap))) {
            boolean z = view.getVisibility() == 0;
            if (strS2 == null && z && view.getAlpha() > 0.995f) {
                takeAvatarSnap(stateMap2, view);
            }
            if (stateMap2.get("snap") != null && (z || strS2 != null)) {
                if (dActionFactor > 0.002d) {
                    double dMax = Math.max(0.0d, Math.min(1.0d, dActionFactor / 0.45d));
                    stateMap2.put("snap_a", Double.valueOf(1.0d - ((dMax * dMax) * (3.0d - (dMax * 2.0d)))));
                    stateMap2.put("snap_mode", "sel");
                } else {
                    stateMap2.put("snap_a", Double.valueOf(1.0d));
                    stateMap2.put("snap_mode", "fx");
                }
                stateMap2.put("snap_hid", Boolean.TRUE);
                if (view.getAlpha() > EdgeBlur.EDGE_EXTRA_DP) {
                    view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
                view2.postInvalidateOnAnimation();
                try {
                    ((View) stateMap.get("bar")).postInvalidateOnAnimation();
                    return;
                } catch (Throwable unused2) {
                    return;
                }
            }
        }
        if ("fx".equals(strS2) || "sel".equals(strS2)) {
            stateMap2.put("snap_mode", null);
            stateMap2.put("snap_a", Double.valueOf(0.0d));
            stateMap2.put("snap_hid", Boolean.FALSE);
            view.setAlpha(1.0f);
        }
        boolean z2 = d2 < d3 - 5.0E-4d && d2 > 0.002d;
        String strS3 = stateMap2.s("snap_mode");
        if (d2 <= 0.002d && "close".equals(strS3)) {
            stateMap2.put("snap_t", Double.valueOf(dNow));
            strS3 = "settle";
        } else {
            if (d2 <= 0.002d) {
                d = dNow;
                if ("settle".equals(strS3)) {
                    if (d - stateMap2.d("snap_t", d) >= 150.0d) {
                        strS3 = null;
                    }
                }
                strS = stateMap2.s("snap_mode");
                stateMap2.put("snap_mode", strS3);
                if (strS3 == null) {
                    if (stateMap2.get("snap") == null) {
                        stateMap2.put("snap_mode", null);
                        return;
                    }
                    stateMap2.put("snap_a", Double.valueOf("close".equals(strS3) ? avatarSearchAlpha(d2) : 1.0d));
                    stateMap2.put("snap_hid", Boolean.TRUE);
                    view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                    view2.postInvalidateOnAnimation();
                    return;
                }
                stateMap2.put("snap_a", Double.valueOf(0.0d));
                if (strS == null || stateMap2.b("snap_hid")) {
                    stateMap2.put("snap_hid", Boolean.FALSE);
                    view.setAlpha(1.0f);
                }
                if (d2 > 0.002d) {
                    dAvatarSearchAlpha = avatarSearchAlpha(d2);
                    if (view.getAlpha() > 0.01d + dAvatarSearchAlpha) {
                        view.setAlpha((float) dAvatarSearchAlpha);
                    }
                }
                if (d2 <= 0.002d || view.getVisibility() != 0 || view.getAlpha() <= 0.995f || d - stateMap2.d("snap_at", 0.0d) <= 1500.0d) {
                    return;
                }
                stateMap2.put("snap_at", Double.valueOf(d));
                takeAvatarSnap(stateMap2, view);
                return;
            }
            strS3 = (z2 || "close".equals(strS3)) ? "close" : null;
        }
        d = dNow;
        strS = stateMap2.s("snap_mode");
        stateMap2.put("snap_mode", strS3);
        if (strS3 == null) {
            if (stateMap2.get("snap") == null) {
                stateMap2.put("snap_mode", null);
                return;
            }
            stateMap2.put("snap_a", Double.valueOf("close".equals(strS3) ? avatarSearchAlpha(d2) : 1.0d));
            stateMap2.put("snap_hid", Boolean.TRUE);
            view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            view2.postInvalidateOnAnimation();
            return;
        }
        stateMap2.put("snap_a", Double.valueOf(0.0d));
        if (strS == null) {
            stateMap2.put("snap_hid", Boolean.FALSE);
            view.setAlpha(1.0f);
        } else {
            stateMap2.put("snap_hid", Boolean.FALSE);
            view.setAlpha(1.0f);
        }
        if (d2 > 0.002d) {
            dAvatarSearchAlpha = avatarSearchAlpha(d2);
            if (view.getAlpha() > 0.01d + dAvatarSearchAlpha) {
                view.setAlpha((float) dAvatarSearchAlpha);
            }
        }
        if (d2 <= 0.002d) {
        }
    }

    public static void calmAvatar(StateMap stateMap) {
        int iRound;
        Object parent;
        StateMap stateMapInfo = stateMap.info("cst");
        View view = (View) stateMapInfo.get("avatar");
        if (view != null && stateMapInfo.b("saved")) {
            try {
                if (view.getVisibility() == 0) {
                    view.setVisibility(4);
                }
                if (view.getAlpha() > 0.001f) {
                    view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
            } catch (Throwable thp1) {
                Util.err("saved_avatar_hide", thp1);
            }
        }
        if (view != null && !stateMapInfo.b("saved")) {
            double d = stateMap.d("av_sc", 1.0d);
            if (Math.abs(((double) view.getScaleX()) - d) > 0.002d) {
                float f = (float) d;
                view.setScaleX(f);
                view.setScaleY(f);
            }
        }
        View view2 = (View) stateMap.get("cont");
        try {
            MarqueeControl.calmFit(stateMapInfo);
        } catch (Throwable th2) {
            Util.err("calm_fit", th2);
        }
        try {
            ViewGroup viewGroup = (ViewGroup) view2;
            if (viewGroup.getClipChildren()) {
                viewGroup.setClipChildren(false);
            }
            if (viewGroup.getClipToPadding()) {
                viewGroup.setClipToPadding(false);
            }
        } catch (Throwable th3) {
            Util.err("avatar_noclip", th3);
        }
        try {
            avatarSnapshotStep(stateMap, stateMapInfo, view, view2);
        } catch (Throwable th4) {
            Util.err("avatar_snap", th4);
        }
        try {
            Object obj = stateMapInfo.get("av_ax");
            if (view != null && obj != null && !stateMapInfo.b("saved") && view.getVisibility() == 0 && (parent = view2.getParent()) != null) {
                int width = view.getWidth();
                int width2 = ((((((View) parent).getWidth() - Util.dp(4.0d)) - view2.getLeft()) + ((Number) obj).intValue()) - (width > 0 ? Math.max(0, Util.dp(42.0d) - width) / 2 : 0)) - view.getRight();
                if (width2 != 0 && Math.abs(width2) < Util.dp(200.0d)) {
                    view.offsetLeftAndRight(width2);
                }
            }
        } catch (Throwable th5) {
            Util.err("avatar_glue", th5);
        }
        if (view != null) {
            try {
                if (!stateMapInfo.b("saved") && stateMapInfo.i("rf_b", -1) != (iRound = (int) Math.round(roundFrac(stateMapInfo, view) * 20.0d))) {
                    stateMapInfo.put("rf_b", Integer.valueOf(iRound));
                    stateMapInfo.put("sig", null);
                    view2.requestLayout();
                }
            } catch (Throwable th6) {
                Util.err("avatar_badges", th6);
            }
        }
        syncBadges(stateMap, stateMapInfo, view, view2);
        if (Math.abs(((double) view2.getScaleX()) - 1.0d) > 0.002d) {
            view2.setScaleX(1.0f);
            view2.setScaleY(1.0f);
        }
    }

    public static void centerBarTitle(StateMap stateMap, Object obj, double d, boolean z) {
        try {
            if (stateMap.get("tt_dy") != null) {
                View view = (View) Reflect.call(obj, "getTitleTextView", new Object[0]);
                if (view != null) {
                    view.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                }
                stateMap.put("tt_dy", null);
            }
        } catch (Throwable thp2) {
            Util.err("center_title", thp2);
        }
    }

    public static void chatViewRecover(Object obj) {
        View view;
        if (obj != null) {
            try {
                view = (View) Reflect.call(obj, "getFragmentView", new Object[0]);
            } catch (Throwable thp3) {
                Util.err("chat_recover", thp3);
                return;
            }
        } else {
            view = null;
        }
        if (view == null) {
            return;
        }
        view.setAlpha(1.0f);
        view.setScaleX(1.0f);
        view.setScaleY(1.0f);
        view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
        try {
            if (view.getLayerType() != 0) {
                view.setLayerType(0, null);
            }
        } catch (Throwable unused) {
        }
        ProfileOpen.poBlur(view, 0.0d, true);
        view.invalidate();
    }

    public static StateMap contState(Object obj) {
        int iHashCode = obj.hashCode();
        StateMap stateMap = StateRegistry.CONT.get(Integer.valueOf(iHashCode));
        if (stateMap != null) {
            return stateMap;
        }
        if (StateRegistry.CONT.size() > 24) {
            StateRegistry.CONT.clear();
        }
        StateMap stateMap2 = new StateMap();
        stateMap2.put("ready", Boolean.FALSE);
        stateMap2.put("al", new SpringAnim(0.0d, 500.0d, 0.6d, 0.62d));
        stateMap2.put("ar", new SpringAnim(0.0d, 500.0d, 0.6d, 0.62d));
        stateMap2.put("first", Boolean.TRUE);
        stateMap2.put("sig", null);
        stateMap2.put("rects", new ArrayList());
        stateMap2.put("frames", 0);
        stateMap2.put("cfg", null);
        stateMap2.put("bar_key", null);
        StateRegistry.CONT.put(Integer.valueOf(iHashCode), stateMap2);
        return stateMap2;
    }

    public static void drawAvatarSnap(StateMap stateMap, Object obj, Canvas canvas) {
        double d;
        double d2;
        double[] dArrFxTriple;
        View view = (View) obj;
        StateMap stateMapInfo = stateMap.info("cst");
        double d3 = stateMapInfo.d("snap_a", 0.0d);
        Object obj2 = stateMapInfo.get("snap");
        Bitmap bitmap = obj2 instanceof Bitmap ? (Bitmap) obj2 : null;
        View view2 = (View) stateMapInfo.get("avatar");
        String strS = stateMapInfo.s("snap_mode");
        if (d3 <= 0.01d || bitmap == null || view2 == null || strS == null || strS.isEmpty()) {
            return;
        }
        View view3 = (View) stateMap.get("cont");
        float left = (float) (((double) view3.getLeft()) + ((double) view2.getLeft()));
        float top = (float) (((double) view3.getTop()) + ((double) view2.getTop()));
        Paint paint = (Paint) stateMapInfo.get("snap_paint");
        if (paint == null) {
            paint = new Paint(3);
            stateMapInfo.put("snap_paint", paint);
        }
        double d4 = 0.0d;
        paint.setAlpha((int) (Math.max(0.0d, Math.min(1.0d, d3)) * 255.0d));
        if (!"fx".equals(strS) || (dArrFxTriple = fxTriple(stateMap.get("av_fx"))) == null) {
            d = 0.0d;
            d2 = 1.0d;
        } else {
            d2 = dArrFxTriple[0];
            d4 = dArrFxTriple[1];
            d = dArrFxTriple[2];
        }
        if (Math.abs(d2 - 1.0d) >= 0.001d || Math.abs(d4) >= 0.05d || Math.abs(d) >= 0.05d) {
            float width = (float) (((double) left) + (((double) bitmap.getWidth()) / 2.0d));
            float height = (float) (((double) top) + (((double) bitmap.getHeight()) / 2.0d));
            int iSave = canvas.save();
            try {
                canvas.translate((float) d4, (float) d);
                float f = (float) d2;
                canvas.scale(f, f, width, height);
                canvas.drawBitmap(bitmap, left, top, paint);
                drawSnapBadges(canvas, view3, d3);
                canvas.restoreToCount(iSave);
            } catch (Throwable thp4) {
                canvas.restoreToCount(iSave);
                throw thp4;
            }
        } else {
            canvas.drawBitmap(bitmap, left, top, paint);
            drawSnapBadges(canvas, view3, d3);
        }
        view.postInvalidateOnAnimation();
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0017  */
    private static void drawSnapBadges(Canvas canvas, View view, double d) {
        Throwable th = null;
        Canvas canvas2;
        Canvas canvas3 = canvas;
        String[] strArr = HeaderLayout.BADGE_NAMES;
        int length = strArr.length;
        int i = 0;
        while (i < length) {
            try {
                Object obj = Reflect.get(view, strArr[i]);
                if (obj instanceof View) {
                    View view2 = (View) obj;
                    if (view2.getVisibility() != 0 || view2.getWidth() <= 0 || view2.getHeight() <= 0) {
                        canvas2 = canvas3;
                    } else {
                        int iSave = canvas.save();
                        try {
                            canvas3.translate(view.getLeft() + view2.getLeft(), view.getTop() + view2.getTop());
                            if (d < 0.995d) {
                                try {
                                    canvas.saveLayerAlpha(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, view2.getWidth(), view2.getHeight(), (int) (Math.max(0.0d, Math.min(1.0d, d)) * 255.0d));
                                } catch (Throwable thp5) {
                                    thp5 = thp5;
                                    canvas2 = canvas;
                                    canvas2.restoreToCount(iSave);
                                    throw thp5;
                                }
                            }
                            canvas2 = canvas;
                            try {
                                view2.draw(canvas2);
                                try {
                                    canvas2.restoreToCount(iSave);
                                } catch (Throwable th2) {
                                    th = th2;
                                    Util.err("snap_badge", th);
                                }
                            } catch (Throwable th3) {
                                th = th3;
                                canvas2.restoreToCount(iSave);
                                throw th;
                            }
                        } catch (Throwable th4) {
                            th = th4;
                            canvas2 = canvas3;
                        }
                    }
                } else {
                    canvas2 = canvas3;
                }
            } catch (Throwable th5) {
                th = th5;
                canvas2 = canvas3;
            }
            i++;
            canvas3 = canvas2;
        }
    }

    private static double edgeDist(double d, double d2, double d3, double d4) {
        double dMax = Math.max(Math.abs(d3), Math.abs(d4));
        if (dMax < 1.0E-6d) {
            return d;
        }
        double d5 = d / dMax;
        double d6 = d - d2;
        double dAbs = Math.abs(d3);
        double dAbs2 = Math.abs(d4);
        double d7 = d5 * dAbs2;
        if (d5 * dAbs <= d6 || d7 <= d6 || d2 <= 0.01d) {
            return Math.min(d5, d / Math.max(1.0E-6d, dMax));
        }
        double d8 = (dAbs * d6) + (dAbs2 * d6);
        double d9 = ((d8 * d8) - ((2.0d * d6) * d6)) + (d2 * d2);
        return d9 < 0.0d ? d5 : d8 + Math.sqrt(d9);
    }

    public static double[] edgePush(double d, double d2, double d3, double d4) {
        double dHypot = Math.hypot(d, d2);
        if (d4 >= 0.999d || dHypot < 1.0d) {
            return new double[]{0.0d, 0.0d};
        }
        double d5 = d / dHypot;
        double d6 = d2 / dHypot;
        double dMax = Math.max(0.0d, edgeDist(d3, d4 * d3, d5, d6) - d3);
        return new double[]{d5 * dMax, d6 * dMax};
    }

    private static double[] fxTriple(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof double[]) {
            double[] dArr = (double[]) obj;
            if (dArr.length >= 3) {
                return dArr;
            }
            return null;
        }
        if (obj instanceof float[]) {
            float[] fArr = (float[]) obj;
            if (fArr.length >= 3) {
                return new double[]{fArr[0], fArr[1], fArr[2]};
            }
            return null;
        }
        if (obj instanceof Object[]) {
            Object[] objArr = (Object[]) obj;
            if (objArr.length >= 3) {
                return new double[]{num(objArr[0]), num(objArr[1]), num(objArr[2])};
            }
            return null;
        }
        if (!(obj instanceof List)) {
            return null;
        }
        List list = (List) obj;
        if (list.size() >= 3) {
            return new double[]{num(list.get(0)), num(list.get(1)), num(list.get(2))};
        }
        return null;
    }

    public static void geoCheck(StateMap stateMap, Object obj, double d) {
        if (d - stateMap.d("geo_t", 0.0d) < 100.0d) {
            return;
        }
        stateMap.put("geo_t", Double.valueOf(d));
        StateMap stateMapInfo = stateMap.info("cst");
        Object obj2 = stateMapInfo.get("geo");
        if (obj2 == null || !stateMapInfo.b("ready") || StateMap.truthy(Boolean.valueOf(ProfileTextTransition.profileOver(stateMapInfo.get("bar_key"))))) {
            return;
        }
        try {
            int[] iArr = (int[]) obj2;
            int[] iArrGeoNow = geoNow(stateMapInfo, obj, stateMap.get("cont"));
            if (Arrays.equals(iArrGeoNow, iArr)) {
                return;
            }
            if (iArrGeoNow[0] != iArr[0] && d - stateMap.d("reg_t", 0.0d) < 1500.0d) {
                stateMapInfo.put("first", Boolean.TRUE);
            }
            stateMapInfo.put("geo", iArrGeoNow);
            ((View) stateMap.get("cont")).requestLayout();
        } catch (Throwable thp6) {
            Util.err("geo_check", thp6);
        }
    }

    public static int[] geoNow(StateMap stateMap, Object obj, Object obj2) {
        View view = (View) obj;
        View view2 = (View) obj2;
        int[] iArr = new int[4];
        iArr[0] = (int) num(Integer.valueOf(HeaderLayout.menuPillLeftBar(stateMap, stateMap.b("saved"), view.getWidth())));
        iArr[1] = (int) num(Integer.valueOf(HeaderLayout.backVisibleRight(stateMap, view)));
        iArr[2] = view2 != null ? view2.getLeft() : 0;
        iArr[3] = view.getWidth();
        return iArr;
    }

    public static void hideMenuItems(StateMap stateMap, Object obj) {
        StateMap stateMapInfo = stateMap.info("cst");
        if (stateMapInfo.b("hide_items")) {
            ViewGroup viewGroup = (ViewGroup) stateMapInfo.get("menu");
            if (viewGroup == null) {
                viewGroup = (ViewGroup) Reflect.get(obj, "menu");
                stateMapInfo.put("menu", viewGroup);
            }
            if (viewGroup == null) {
                return;
            }
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (childAt.getVisibility() == 0 && childAt.getAlpha() > 0.01f) {
                    childAt.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
            }
        }
    }

    public static int itemVis(Object obj) {
        if (obj instanceof View) {
            return ((View) obj).getVisibility();
        }
        Object objCall = Reflect.call(obj, "getVisibility", new Object[0]);
        if (objCall instanceof Number) {
            return ((Number) objCall).intValue();
        }
        return 0;
    }

    public static void killPressFx(StateMap stateMap) {
        View[] viewArr = {(View) stateMap.info("cst").get("avatar"), (View) stateMap.get("cont")};
        for (int i = 0; i < 2; i++) {
            View view = viewArr[i];
            if (view != null) {
                try {
                    if (view.getStateListAnimator() != null) {
                        view.setStateListAnimator(null);
                        view.setScaleX(1.0f);
                        view.setScaleY(1.0f);
                    }
                } catch (Throwable unused) {
                }
                try {
                    if (view.getBackground() != null) {
                        view.setBackground(null);
                    }
                } catch (Throwable unused2) {
                }
                try {
                    if (view.getForeground() != null) {
                        view.setForeground(null);
                    }
                } catch (Throwable unused3) {
                }
            }
        }
    }

    public static void liveCheck(StateMap stateMap, double d) {
        if (d - stateMap.d("live_t", 0.0d) < 400.0d) {
            return;
        }
        stateMap.put("live_t", Double.valueOf(d));
        StateMap stateMapInfo = stateMap.info("cst");
        try {
            killPressFx(stateMap);
        } catch (Throwable thp7) {
            Util.err("press_fx", thp7);
        }
        Object[] objArr = (Object[]) stateMapInfo.get("live");
        if (objArr == null || StateMap.truthy(Boolean.valueOf(ProfileTextTransition.profileOver(stateMapInfo.get("bar_key"))))) {
            return;
        }
        try {
            Object obj = stateMapInfo.get("title");
            if ((obj instanceof View) && ((View) obj).getWidth() > 0 && TextFit.trimPending((View) obj) && TextFit.trimResolve((View) obj)) {
                stateMapInfo.put("sig", null);
                ((View) stateMap.get("cont")).requestLayout();
            }
        } catch (Throwable th2) {
            Util.err("trim_live", th2);
        }
        Object[] objArrLiveSig = liveSig(stateMapInfo, stateMapInfo.get("title"), stateMapInfo.get("subtitle"), stateMapInfo.get("avatar"));
        if (objArrLiveSig == null || Arrays.equals(objArrLiveSig, objArr)) {
            return;
        }
        if (!objArr[0].equals(objArrLiveSig[0])) {
            LiquidPress.pulse(stateMap);
        }
        stateMapInfo.put("live", objArrLiveSig);
        ((View) stateMap.get("cont")).requestLayout();
    }

    /* JADX WARN: Code duplicated, block: B:13:0x001c  */
    public static Object[] liveSig(StateMap stateMap, Object obj, Object obj2, Object obj3) {
        boolean z = false;
        try {
            View view = (View) obj2;
            int visibility = view != null ? view.getVisibility() : 8;
            if (view == null || visibility == 8) {
                z = false;
            } else {
                try {
                    if (Reflect.get(view, "leftDrawable") != null) {
                        z = true;
                    } else {
                        z = false;
                    }
                } catch (Throwable unused) {
                }
            }
            Object[] objArr = new Object[8];
            String strDrawSig = "";
            objArr[0] = obj != null ? String.valueOf(Reflect.call(obj, "getText", new Object[0])) : "";
            objArr[1] = (view == null || visibility == 8) ? "" : String.valueOf(Reflect.call(view, "getText", new Object[0]));
            objArr[2] = Integer.valueOf(visibility);
            objArr[3] = Integer.valueOf(obj3 != null ? ((View) obj3).getVisibility() : 8);
            objArr[4] = Boolean.valueOf(z);
            objArr[5] = Double.valueOf((view == null || visibility == 8) ? 0.0d : num(Integer.valueOf(TextFit.statusShiftDp(view))));
            objArr[6] = obj != null ? TextFit.drawSig(obj) : "";
            if (view != null && visibility != 8) {
                strDrawSig = TextFit.drawSig(view);
            }
            objArr[7] = strDrawSig;
            return objArr;
        } catch (Throwable unused2) {
            return null;
        }
    }

    public static boolean lqAnyActive(StateMap stateMap) {
        try {
            Object obj = stateMap.get("lq");
            if (!(obj instanceof Map)) {
                return false;
            }
            for (LiquidPress.LqSlot lqSlot : new ArrayList<LiquidPress.LqSlot>(((Map) obj).values())) {
                if (lqSlot.down || lqSlot.active()) {
                    return true;
                }
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean menuPressActive(StateMap stateMap) {
        try {
            Object obj = stateMap.get("lq");
            Object obj2 = obj instanceof Map ? ((Map) obj).get("menu") : null;
            return obj2 != null && ((LiquidPress.LqSlot) obj2).active();
        } catch (Throwable unused) {
            return false;
        }
    }

    private static double num(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return 0.0d;
    }

    public static double pillCorner(StateMap stateMap, View view) {
        double dRoundFrac = roundFrac(stateMap, view);
        if (dRoundFrac >= 0.999d || view == null) {
            return 1.0d;
        }
        double dDp = ((double) Util.dp(40.0d)) / 2.0d;
        int width = view.getWidth() > 0 ? view.getWidth() : view.getMeasuredWidth();
        if (width > 0) {
            dDp = ((double) width) / 2.0d;
        }
        double dDp2 = ((double) Util.dp(46.0d)) / 2.0d;
        return Math.max(0.0d, Math.min(1.0d, ((dRoundFrac * dDp) + Math.max(0.0d, dDp2 - dDp)) / dDp2));
    }

    /* JADX WARN: Code duplicated, block: B:40:0x00a8  */
    public static double roundFrac(StateMap stateMap, View view) {
        double d = 1.0d;
        if (view == null) {
            return 1.0d;
        }
        double dNow = Util.now();
        if (stateMap.get("rf_v") != null && dNow - stateMap.d("rf_t", 0.0d) < 250.0d) {
            return stateMap.d("rf_v", 1.0d);
        }
        double d2 = stateMap.d("rf_v", 1.0d);
        try {
            int width = view.getWidth() > 0 ? view.getWidth() : view.getMeasuredWidth();
            int height = view.getHeight() > 0 ? view.getHeight() : view.getMeasuredHeight();
            if (width <= 0 || height <= 0) {
                d = d2;
            } else {
                Object objCall = Reflect.call(view, "getImageReceiver", new Object[0]);
                Object objCall2 = objCall != null ? Reflect.call(objCall, "getRoundRadius", new Object[0]) : null;
                if (!(objCall2 instanceof int[]) && objCall != null) {
                    objCall2 = Reflect.get(objCall, "roundRadius");
                }
                if (objCall2 instanceof int[]) {
                    int iMax = 0;
                    for (int i : (int[]) objCall2) {
                        iMax = Math.max(iMax, i);
                    }
                    double dMax = Math.max(0.0d, Math.min(1.0d, ((double) iMax) / (((double) Math.min(width, height)) / 2.0d)));
                    if (dMax <= 0.97d) {
                        d = dMax;
                    }
                } else {
                    d = d2;
                }
            }
            d2 = d;
        } catch (Throwable thp8) {
            Util.err("round_frac", thp8);
        }
        stateMap.put("rf_t", Double.valueOf(dNow));
        stateMap.put("rf_v", Double.valueOf(d2));
        return d2;
    }

    public static void savedMenuClean(StateMap stateMap, Object obj) {
        Object obj2;
        if (stateMap.info("cst").b("saved") && (obj2 = stateMap.get("parent")) != null) {
            try {
                Object obj3 = Reflect.get(obj2, "attachItem");
                if (obj3 != null && itemVis(obj3) != 8) {
                    Reflect.call(obj3, "setVisibility", 8);
                }
            } catch (Throwable thp9) {
                Util.err("saved_attach", thp9);
            }
            try {
                Object obj4 = Reflect.get(obj2, "editTextItem");
                if (obj4 == null || itemVis(obj4) == 8) {
                    return;
                }
                Reflect.call(obj4, "setVisibility", 8);
            } catch (Throwable th2) {
                Util.err("saved_edit_item", th2);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:48:0x00d9  */
    public static void syncBadges(StateMap stateMap, StateMap stateMap2, View view, View view2) {
        double d;
        double d2;
        double d3;
        double alpha;
        double d4;
        double d5;
        double d6;
        View view3 = view2;
        if (view == null || stateMap2.b("saved") || view3 == null) {
            return;
        }
        double[] dArrFxTriple = fxTriple(stateMap.get("av_fx"));
        if (dArrFxTriple != null) {
            d3 = dArrFxTriple[0];
            d = dArrFxTriple[1];
            d2 = dArrFxTriple[2];
        } else {
            d = 0.0d;
            d2 = 0.0d;
            d3 = 1.0d;
        }
        if (stateMap2.b("snap_hid")) {
            alpha = stateMap2.d("snap_a", 0.0d);
        } else {
            alpha = view.getVisibility() == 0 ? view.getAlpha() : 1.0d;
        }
        boolean z = (!stateMap2.b("snap_hid") || stateMap2.get("snap") == null || stateMap2.s("snap_mode") == null) ? false : true;
        boolean z2 = z || Math.abs(d3 - 1.0d) > 0.002d || Math.abs(d) > 0.05d || Math.abs(d2) > 0.05d || alpha < 0.995d;
        if (z2 || stateMap2.b("bdg_fx")) {
            double left = ((double) view.getLeft()) + (((double) view.getWidth()) / 2.0d);
            double d7 = alpha;
            double top = ((double) view.getTop()) + (((double) view.getHeight()) / 2.0d);
            String[] strArr = HeaderLayout.BADGE_NAMES;
            int length = strArr.length;
            int i = 0;
            while (i < length) {
                int i2 = length;
                Object obj = Reflect.get(view3, strArr[i]);
                String[] strArr2 = strArr;
                if (obj instanceof View) {
                    View view4 = (View) obj;
                    if (view4.getVisibility() != 0) {
                        z = z;
                        d4 = top;
                        d5 = d2;
                        d6 = d7;
                        i = i;
                    } else {
                        float fMax = 1.0f;
                        if (z) {
                            view4.setScaleX(1.0f);
                            view4.setScaleY(1.0f);
                            view4.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                            view4.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                            view4.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                            z = z;
                            d4 = top;
                            d5 = d2;
                            d6 = d7;
                            i = i;
                        } else {
                            if (z2) {
                                d5 = d2;
                                double left2 = ((double) view4.getLeft()) + (((double) view4.getWidth()) / 2.0d);
                                d4 = top;
                                double top2 = ((double) view4.getTop()) + (((double) view4.getHeight()) / 2.0d);
                                float f = (float) d3;
                                view4.setScaleX(f);
                                view4.setScaleY(f);
                                double d8 = d3 - 1.0d;
                                view4.setTranslationX((float) (((left2 - left) * d8) + d));
                                view4.setTranslationY((float) (d5 + ((top2 - d4) * d8)));
                                d6 = d7;
                                fMax = (float) Math.max(0.0d, Math.min(1.0d, d6));
                            } else {
                                d4 = top;
                                d5 = d2;
                                d6 = d7;
                                view4.setScaleX(1.0f);
                                view4.setScaleY(1.0f);
                                view4.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                                view4.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                            }
                            view4.setAlpha(fMax);
                        }
                    }
                } else {
                    z = z;
                    d4 = top;
                    d5 = d2;
                    d6 = d7;
                    i = i;
                }
                i++;
                d7 = d6;
                length = i2;
                z = z;
                d2 = d5;
                top = d4;
                strArr = strArr2;
                view3 = view2;
            }
            stateMap2.put("bdg_fx", Boolean.valueOf(z2));
        }
    }

    public static void takeAvatarSnap(StateMap stateMap, View view) {
        int width = view.getWidth();
        int height = view.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        Object obj = stateMap.get("snap");
        Bitmap bitmapCreateBitmap = obj instanceof Bitmap ? (Bitmap) obj : null;
        if (bitmapCreateBitmap == null || bitmapCreateBitmap.getWidth() != width || bitmapCreateBitmap.getHeight() != height) {
            bitmapCreateBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        }
        bitmapCreateBitmap.eraseColor(0);
        view.draw(new Canvas(bitmapCreateBitmap));
        stateMap.put("snap", bitmapCreateBitmap);
    }

    private static int toInt(Object obj) {
        return obj instanceof Number ? ((Number) obj).intValue() : Integer.parseInt(String.valueOf(obj).trim());
    }

    public static void trimForward(StateMap stateMap, Object obj) {
        int iIntValue;
        ViewGroup viewGroup = (ViewGroup) Reflect.call(obj, "getActionMode", new Object[0]);
        if (viewGroup == null) {
            return;
        }
        Object obj2 = stateMap.get("fwd_id");
        if (obj2 == null) {
            iIntValue = 11;
            try {
                Object obj3 = Reflect.get(stateMap.get("parent"), "forward");
                if (obj3 != null) {
                    iIntValue = ((Number) obj3).intValue();
                }
            } catch (Throwable unused) {
            }
            stateMap.put("fwd_id", Integer.valueOf(iIntValue));
        } else {
            iIntValue = ((Number) obj2).intValue();
        }
        boolean z = false;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            try {
                Object tag = childAt.getTag();
                if (tag != null && toInt(tag) == iIntValue && childAt.getVisibility() != 8) {
                    childAt.setVisibility(8);
                    z = true;
                }
            } catch (Throwable unused2) {
            }
        }
        if (z) {
            viewGroup.requestLayout();
            ((View) obj).requestLayout();
        }
    }

    public static void zeroScrollDelay(Object obj) {
        Class<?> cls = obj.getClass();
        HashMap<Class<?>, Object> map = ZSD;
        Object objField = map.get(cls);
        if (objField == null) {
            objField = Reflect.field(cls, "currentScrollDelay");
            if (objField == null) {
                objField = Boolean.FALSE;
            }
            map.put(cls, objField);
        }
        if (objField instanceof Field) {
            try {
                if (MarqueeControl.isHeld(obj)) {
                    MarqueeControl.marqPark(obj);
                } else {
                    ((Field) objField).setInt(obj, 0);
                }
            } catch (Throwable unused) {
            }
        }
    }
}
