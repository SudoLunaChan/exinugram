package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.itsrin.iosexp.core.GlassKeeper;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class BackChip {
    public static final int AVATAR_BOX_DP = 42;
    public static final int AVATAR_DRAW_DP = 40;
    public static final double BACK_CENTRE_DP = 4.0d;
    public static final double CAP_DEFAULT_INSET_DP = 16.0d;
    public static final double CAP_MIN_VISIBLE_DP = 96.0d;
    public static final double CAP_PILL_GAP_DP = 6.0d;
    public static final double CHIP_NUDGE_DP = 0.0d;
    public static final String CHIP_TAG = "ios_header_unread_chip";
    private static PathInterpolator bezI;
    private static volatile boolean unreadBusy;
    private static ThreadPoolExecutor unreadPool;
    private static volatile long unreadT;
    public static final double[] CAP_PAD_VALUES = {8.0d, 12.0d, 16.0d, 20.0d, 24.0d};
    public static final HashMap<Integer, StateMap> ARROWS = new HashMap<>();
    public static final HashMap<Integer, StateMap> PLAIN = new HashMap<>();
    public static final boolean[] ALL = {false};
    private static volatile int unreadV = -1;

    private BackChip() {
    }

    public static double arrowCur(StateMap stateMap, Object obj, double d) {
        if (stateMap.d("cur", 0.0d) != stateMap.d("fin", 0.0d)) {
            double d5 = (d - stateMap.d("t0", 0.0d)) / Math.max(1.0d, stateMap.d("dur", 300.0d));
            if (d5 >= 1.0d) {
                stateMap.put("cur", Double.valueOf(stateMap.d("fin", 0.0d)));
            } else {
                stateMap.put("cur", Double.valueOf(stateMap.d("from", 0.0d) + ((stateMap.d("fin", 0.0d) - stateMap.d("from", 0.0d)) * Util.ease(d5, 2))));
            }
        }
        Object objCall = Reflect.call(obj, "getRotation", new Object[0]);
        double d3 = objCall instanceof Number ? ((Number) objCall).floatValue() : stateMap.d("fin", 0.0d);
        if (d3 == stateMap.d("fin", 0.0d)) {
            return stateMap.d("cur", 0.0d);
        }
        double d6 = stateMap.d("cur", 0.0d);
        if (d6 == 1.0d) {
            stateMap.put("rev", Boolean.TRUE);
        } else if (d6 == 0.0d) {
            stateMap.put("rev", Boolean.FALSE);
        }
        stateMap.put("from", Double.valueOf(d6));
        stateMap.put("fin", Double.valueOf(d3));
        stateMap.put("t0", Double.valueOf(d));
        stateMap.put("dur", Double.valueOf(Math.max(1.0d, Math.min(1.0d, Math.abs(d3 - d6)) * 300.0d)));
        return stateMap.d("cur", 0.0d);
    }

    public static void arrowMove(StateMap stateMap, boolean z) {
        StateMap stateMap2 = ARROWS.get(stateMap.o("bd_h"));
        if (stateMap2 == null) {
            return;
        }
        stateMap2.put("want", Boolean.valueOf(z));
        stateMap2.anim("mb").to(z ? 1.0d : 0.0d, true);
    }

    public static void barAfterDraw(View view, Canvas canvas) {
        int iHashCode = view.hashCode();
        StateMap stateMap = StateRegistry.BARS.get(Integer.valueOf(iHashCode));
        if (stateMap == null) {
            stateMap = PLAIN.get(Integer.valueOf(iHashCode));
        }
        if (stateMap == null) {
            return;
        }
        try {
            drawBackArrow(stateMap, view, canvas);
        } catch (Throwable thp1) {
            Util.err("bar_arrow_after", thp1);
        }
        if (!StateRegistry.BARS.containsKey(Integer.valueOf(iHashCode)) || stateMap.d("sel_f", 0.0d) > 0.002d || HeaderLayout.stockMode()) {
            return;
        }
        try {
            if (stateMap.info("cst").b("lone")) {
                HeaderMenu.drawThreadTitle(stateMap, view, canvas);
            }
        } catch (Throwable th2) {
            Util.err("thread_title_draw", th2);
        }
        try {
            HeaderAvatar.drawAvatarSnap(stateMap, view, canvas);
        } catch (Throwable th3) {
            Util.err("avatar_snap_draw", th3);
        }
    }

    public static boolean barFlags(View view, View view2) {
        boolean z = view2 != null && view2.getVisibility() == 0;
        if (z) {
            try {
                if (!MessageSelection.on() && StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0]))) {
                    z = false;
                }
            } catch (Throwable unused) {
            }
        }
        if (!z) {
            return z;
        }
        try {
            return !StateMap.truthy(Reflect.call(view, "isSearchFieldVisible", new Object[0]));
        } catch (Throwable unused2) {
            return z;
        }
    }

    public static boolean bdWant(StateMap stateMap) {
        return stateMap.b("chip_on") && !stateMap.b("arrow_at");
    }

    public static PathInterpolator bezierDefault() {
        if (bezI == null) {
            bezI = new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f);
        }
        return bezI;
    }

    public static Drawable blankDrawable(StateMap stateMap) {
        Object objO = stateMap.o("blank");
        if (objO != null) {
            return (Drawable) objO;
        }
        ColorDrawable colorDrawable = new ColorDrawable(0);
        stateMap.put("blank", colorDrawable);
        stateMap.put("blank_h", Integer.valueOf(colorDrawable.hashCode()));
        return colorDrawable;
    }

    public static int blendArgb(int i, int i2, double d) {
        return HeaderMath.blendArgb(i, i2, d);
    }

    public static double[] chipGeometry(int i) {
        int length = String.valueOf(Math.max(1, Math.min(999, i))).length();
        if (length == 1) {
            return new double[]{18.0d, 16.0d, 3.5d};
        }
        return length == 2 ? new double[]{24.0d, 16.0d, 7.5d} : new double[]{30.0d, 16.0d, 13.5d};
    }

    public static boolean counterOn() {
        try {
            return StateRegistry.CFG_RAW.b("badge", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0202  */
    /* JADX WARN: Code duplicated, block: B:104:0x0210 A[Catch: all -> 0x0221, TryCatch #1 {all -> 0x0221, blocks: (B:57:0x0121, B:102:0x020b, B:104:0x0210, B:111:0x021d, B:112:0x0220), top: B:124:0x0121 }] */
    /* JADX WARN: Code duplicated, block: B:129:0x01ad A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:142:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:76:0x0186  */
    /* JADX WARN: Code duplicated, block: B:95:0x01e5  */
    /* JADX WARN: Code duplicated, block: B:99:0x0200  */
    public static void drawBackArrow(StateMap stateMap, View view, Canvas canvas) {
        Throwable th = null;
        ImageView imageView;
        double dDoubleValue = 0.0d;
        Canvas canvas2;
        boolean z = false;
        boolean z2 = false;
        boolean zDrawChevron;
        SpringAnim springAnimAnim;
        StateMap stateMap2 = ARROWS.get(stateMap.o("bd_h"));
        if (stateMap2 == null || stateMap.b("arrow_broken")) {
            return;
        }
        Object objO = stateMap.o("back");
        if (objO == null) {
            objO = Reflect.call(view, "getBackButton", new Object[0]);
        }
        if (objO == null) {
            return;
        }
        ImageView imageView2 = (ImageView) objO;
        try {
            if (imageView2.getVisibility() != 0) {
                return;
            }
            try {
                if (stateMap.has("ret_t0") || stateMap.has("ret_hold") || !StateMap.truthy(pf(view, "doNotDrawChild"))) {
                    dDoubleValue = 1.0d;
                } else if (Util.safeInt(stateMap.o("count"), 0) > 0 || stateMap.b("chip_on")) {
                    Object objPf = pf(view, "skipDrawChildProgress");
                    dDoubleValue = 1.0d - ((StateMap.truthy(objPf) && (objPf instanceof Number)) ? ((Number) objPf).doubleValue() : 0.0d);
                } else {
                    dDoubleValue = 0.0d;
                }
            } catch (Throwable unused) {
            }
            double dHf = dDoubleValue * MessageSelection.hf(stateMap.d("sel_f", 0.0d));
            if (dHf <= 0.01d) {
                return;
            }
            Object objO2 = stateMap2.o("bd");
            boolean z3 = !MessageSelection.on() && StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0]));
            if (z3 != stateMap2.b("am")) {
                stateMap2.put("am", Boolean.valueOf(z3));
                Object[] objArr = new Object[2];
                objArr[0] = Float.valueOf(z3 ? 1.0f : EdgeBlur.EDGE_EXTRA_DP);
                objArr[1] = Boolean.TRUE;
                Reflect.call(objO2, "setRotation", objArr);
            }
            int paddingLeft = imageView2.getPaddingLeft();
            double left = ((double) imageView2.getLeft()) + ((double) imageView2.getTranslationX()) + ((double) paddingLeft) + (((double) ((imageView2.getWidth() - paddingLeft) - imageView2.getPaddingRight())) / 2.0d);
            imageView = imageView2;
            double top = ((double) imageView2.getTop()) + (((double) imageView2.getHeight()) / 2.0d);
            try {
                canvas.save();
                try {
                    Object objO3 = stateMap.o("lq_back");
                    if (objO3 == null) {
                        canvas2 = canvas;
                        canvas2.translate((float) (left - (((double) Util.dp(24.0d)) / 2.0d)), (float) (top - (((double) Util.dp(24.0d)) / 2.0d)));
                        if (stateMap.i("count", 0) > 0) {
                            z = false;
                        } else if (stateMap.b("chip_on")) {
                            z = false;
                        } else {
                            z = false;
                        }
                        double d = stateMap.d("ret_a", 1.0d) * ((double) imageView.getAlpha()) * dHf;
                        if (stateMap.b("bare_arrow")) {
                            z2 = z;
                        } else {
                            z2 = true;
                        }
                        zDrawChevron = drawChevron(objO2, stateMap2, canvas, d, z2);
                        canvas.restore();
                        if (zDrawChevron) {
                            view.postInvalidateOnAnimation();
                            return;
                        }
                        return;
                    }
                    try {
                        double[] dArr = (double[]) objO3;
                        if (Math.abs(dArr[0] - 1.0d) > 0.001d || Math.abs(dArr[1]) > 0.05d || Math.abs(dArr[2]) > 0.05d) {
                            canvas2 = canvas;
                            try {
                                canvas2.translate((float) dArr[1], (float) dArr[2]);
                                double d2 = dArr[0];
                                canvas2.scale((float) d2, (float) d2, (float) dArr[3], (float) dArr[4]);
                            } catch (Throwable thp2) {
                                thp2 = thp2;
                            }
                        } else {
                            canvas2 = canvas;
                        }
                        canvas2.translate((float) (left - (((double) Util.dp(24.0d)) / 2.0d)), (float) (top - (((double) Util.dp(24.0d)) / 2.0d)));
                        try {
                            if (stateMap.i("count", 0) > 0) {
                                try {
                                    if (stateMap.b("chip_on") || retWin(stateMap) || (springAnimAnim = stateMap2.anim("mb")) == null || (springAnimAnim.get() <= 0.001d && !stateMap2.b("want"))) {
                                        z = false;
                                    } else {
                                        z = false;
                                        try {
                                            stateMap2.put("want", false);
                                            springAnimAnim.to(0.0d, true);
                                        } catch (Throwable unused2) {
                                        }
                                    }
                                } catch (Throwable unused3) {
                                }
                            } else {
                                z = false;
                            }
                        } catch (Throwable unused4) {
                            z = false;
                        }
                        try {
                            double d3 = stateMap.d("ret_a", 1.0d) * ((double) imageView.getAlpha()) * dHf;
                            if (stateMap.b("bare_arrow")) {
                                z2 = true;
                            } else {
                                z2 = z;
                            }
                            zDrawChevron = drawChevron(objO2, stateMap2, canvas, d3, z2);
                            canvas.restore();
                            if (zDrawChevron) {
                                view.postInvalidateOnAnimation();
                                return;
                            }
                            return;
                        } catch (Throwable th2) {
                            th = th2;
                        }
                    } catch (Throwable th3) {
                        th = th3;
                    }
                } catch (Throwable th4) {
                    th = th4;
                }
                canvas.restore();
                throw th;
            } catch (Throwable th5) {
                th = th5;
            }
        } catch (Throwable th6) {
            th = th6;
            imageView = imageView2;
        }
        Util.err("back_arrow", th);
        stateMap.put("arrow_broken", true);
        restoreStockArrow(stateMap, imageView);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x023d  */
    /* JADX WARN: Code duplicated, block: B:108:0x0291  */
    /* JADX WARN: Code duplicated, block: B:111:0x0298  */
    /* JADX WARN: Code duplicated, block: B:120:0x02ad  */
    /* JADX WARN: Code duplicated, block: B:122:0x02b2  */
    /* JADX WARN: Code duplicated, block: B:124:0x02b6  */
    /* JADX WARN: Code duplicated, block: B:133:0x0311 A[Catch: all -> 0x031d, TRY_LEAVE, TryCatch #15 {all -> 0x031d, blocks: (B:131:0x0304, B:133:0x0311, B:143:0x0326), top: B:196:0x0304 }] */
    /* JADX WARN: Code duplicated, block: B:140:0x0320 A[DONT_INVERT, PHI: r16
      0x0320: PHI (r16v6 boolean) = (r16v4 boolean), (r16v4 boolean), (r16v4 boolean), (r16v5 boolean) binds: [B:130:0x0302, B:132:0x030f, B:135:0x0317, B:137:0x031a] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:141:0x0322  */
    /* JADX WARN: Code duplicated, block: B:148:0x0367 A[Catch: all -> 0x037e, TryCatch #16 {all -> 0x037e, blocks: (B:126:0x02c3, B:146:0x032e, B:148:0x0367, B:149:0x0370), top: B:198:0x02c3 }] */
    /* JADX WARN: Code duplicated, block: B:158:0x038a  */
    /* JADX WARN: Code duplicated, block: B:196:0x0304 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:203:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:40:0x00d2 A[Catch: all -> 0x00d6, TRY_LEAVE, TryCatch #10 {all -> 0x00d6, blocks: (B:34:0x00b9, B:38:0x00c5, B:40:0x00d2), top: B:186:0x00b9 }] */
    /* JADX WARN: Code duplicated, block: B:54:0x0124  */
    /* JADX WARN: Code duplicated, block: B:75:0x0166  */
    /* JADX WARN: Code duplicated, block: B:83:0x0195  */
    /* JADX WARN: Code duplicated, block: B:85:0x01e8  */
    /* JADX WARN: Code duplicated, block: B:87:0x01f2  */
    /* JADX WARN: Code duplicated, block: B:92:0x021c  */
    /* JADX WARN: Code duplicated, block: B:95:0x0221  */
    /* JADX WARN: Code duplicated, block: B:96:0x0227  */
    /* JADX WARN: Code duplicated, block: B:98:0x022a  */
    public static void drawBackCounter(StateMap stateMap, View view, Canvas canvas, double d) throws Throwable {
        Throwable th = null;
        SpringAnim springAnim = stateMap.anim("extra");
        String str = "back";
        double d2 = 1.0d;
        Object objO;
        int iDp;
        int iDp2;
        int iPillBoundsW;
        boolean zB;
        int height;
        double d3;
        double d4;
        boolean z;
        double d5;
        double d6;
        double d7;
        double d8;
        double d9;
        double dSrch;
        double d10;
        String str2 = "lq_back";
        StateMap stateMap2 = stateMap;
        String str3 = "lq_back";
        double d11;
        double d12;
        double d13;
        double d14;
        double d15;
        String str4 = "lq_back";
        View view2;
        double d16;
        int iSaveLayerAlpha;
        int iSave;
        Canvas canvas2;
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        boolean z2 = false;
        double d17 = 0.0d;
        Object objO2 = stateMap.o("back");
        if (objO2 == null) {
            objO2 = Reflect.get(view, "backButtonImageView");
            stateMap.put("back", objO2);
        }
        if (objO2 == null) {
            return;
        }
        View view3 = (View) objO2;
        updateChip(stateMap, view, view3, d);
        double d18 = LiquidPress.retK(stateMap)[1];
        try {
            SpringAnim springAnimAnim = stateMap.anim("pulse");
            d18 *= springAnimAnim.get();
            if (springAnimAnim.running()) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable unused) {
        }
        double d19 = d18;
        stateMap.put("ret_a", Double.valueOf(1.0d));
        int i6 = stateMap.i("count", 0);
        SpringAnim springAnimAnim2 = stateMap.anim("extra");
        int iDp3 = Util.dp(35.0d);
        springAnimAnim2.to(i6 > 0 ? iDp3 : 0.0d, true);
        double d20 = springAnimAnim2.get();
        try {
            try {
                springAnim = springAnimAnim2;
                try {
                    View view4 = (View) stateMap.o("chip");
                    try {
                        if (view4 != null) {
                            str = "back";
                            try {
                                try {
                                    d2 = 1.0d;
                                    try {
                                        view4.setAlpha((float) (Math.max(0.0d, Math.min(1.0d, d20 / ((double) Math.max(1, iDp3)))) * (1.0d - srch(stateMap)) * 1.0d));
                                    } catch (Throwable unused2) {
                                    }
                                } catch (Throwable unused3) {
                                    d2 = 1.0d;
                                }
                            } catch (Throwable unused4) {
                                d2 = 1.0d;
                            }
                            d17 = stateMap.d("arrow_at", 0.0d);
                            if (d17 != 0.0d && d >= d17) {
                                stateMap.put("arrow_at", Double.valueOf(0.0d));
                                if (stateMap.b("chip_on")) {
                                    arrowMove(stateMap, true);
                                }
                            }
                            objO = stateMap.o("stock");
                            if (objO == null && !stateMap.b("stock_tried")) {
                                stateMap.put("stock_tried", true);
                                objO = Reflect.get(view, "glassDrawableBack");
                                stateMap.put("stock", objO);
                            }
                            iDp = Util.dp(46.0d);
                            iDp2 = Util.dp(6.0d);
                            if (view3.getVisibility() != 8 || stateMap.b("preview")) {
                                return;
                            }
                            iPillBoundsW = pillBoundsW(stateMap);
                            zB = stateMap.b("bare_arrow");
                            if (!stateMap.has("bare_arrow")) {
                                stateMap.put("bare_arrow", false);
                            }
                            if (objO == null && !stateMap.b("hidden")) {
                                try {
                                    if (objO instanceof Drawable) {
                                        try {
                                            ((Drawable) objO).setAlpha(0);
                                            z2 = true;
                                        } catch (Throwable thp3) {
                                            thp3 = thp3;
                                            Util.err("hide_stock", thp3);
                                        }
                                    } else {
                                        z2 = true;
                                        try {
                                            Reflect.call(objO, "setAlpha", 0);
                                        } catch (Throwable th2) {
                                            th = th2;
                                            Util.err("hide_stock", th);
                                        }
                                    }
                                    stateMap.put("hidden", Boolean.valueOf(z2));
                                } catch (Throwable th3) {
                                    th = th3;
                                }
                            }
                            height = view.getHeight() - Math.floorDiv(Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0) + iDp, 2);
                            if (zB || stateMap.i("count", 0) > 0 || stateMap.b("chip_on")) {
                                d3 = height;
                                d4 = d19;
                                String str5 = str;
                                z = true;
                                d5 = d2;
                                double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, "back", iDp2, d3, iPillBoundsW - iDp2, height + iDp);
                                d6 = dArrLqRect[0];
                                d7 = dArrLqRect[1];
                                d8 = dArrLqRect[2];
                                d9 = dArrLqRect[3];
                                dSrch = d5 - ((d5 - srch(stateMap)) * d5);
                                if (dSrch < 0.999d) {
                                    if (dSrch > 0.002d) {
                                        try {
                                            double dDp = Util.dp(14.0d);
                                            iSaveLayerAlpha = canvas.saveLayerAlpha((float) (d6 - dDp), (float) (d7 - dDp), (float) (d8 + dDp), (float) (d9 + dDp), (int) ((d5 - dSrch) * 255.0d));
                                        } catch (Throwable th4) {
                                            Util.err("back_fade_layer", th4);
                                            iSaveLayerAlpha = -1;
                                        }
                                    } else {
                                        iSaveLayerAlpha = -1;
                                    }
                                    if (d4 != d5) {
                                        iSave = canvas.save();
                                    } else {
                                        iSave = -1;
                                    }
                                    if (iSave != -1) {
                                        float f = (float) d4;
                                        canvas2 = canvas;
                                        try {
                                            canvas2.scale(f, f, (float) ((d6 + d8) / 2.0d), (float) ((d7 + d9) / 2.0d));
                                        } catch (Throwable th5) {
                                            th = th5;
                                            i = iSaveLayerAlpha;
                                            i2 = -1;
                                            i3 = iSave;
                                            if (i3 != i2) {
                                                canvas2.restoreToCount(i3);
                                            }
                                            if (i != i2) {
                                                canvas2.restoreToCount(i);
                                            }
                                            throw th;
                                        }
                                    } else {
                                        canvas2 = canvas;
                                    }
                                    d10 = d3;
                                    stateMap2 = stateMap;
                                    try {
                                        i4 = iSave;
                                        i5 = iSaveLayerAlpha;
                                        str2 = "lq_back";
                                        try {
                                            GlassPill.drawPill(stateMap2.info("backh"), view, stateMap2.o("parent"), canvas, (int) Math.round(d6), (int) Math.round(d7), (int) Math.round(d8), (int) Math.round(d9), true, 1.0d, null);
                                            LiquidPress.lqHighlight(stateMap, view, canvas, "back", d6, d7, d8, d9);
                                            if (i4 != -1) {
                                                canvas2.restoreToCount(i4);
                                            }
                                            if (i5 != -1) {
                                                canvas2.restoreToCount(i5);
                                            }
                                        } catch (Throwable th6) {
                                            th = th6;
                                            i3 = i4;
                                            i = i5;
                                            i2 = -1;
                                            if (i3 != i2) {
                                                canvas2.restoreToCount(i3);
                                            }
                                            if (i != i2) {
                                                canvas2.restoreToCount(i);
                                            }
                                            throw th;
                                        }
                                    } catch (Throwable th7) {
                                        th = th7;
                                        i3 = iSave;
                                        i = iSaveLayerAlpha;
                                    }
                                } else {
                                    d10 = d3;
                                    d4 = d4;
                                    str2 = "lq_back";
                                    stateMap2 = stateMap;
                                }
                                double d21 = iDp;
                                try {
                                    double[] dArrLqContent = LiquidPress.lqContent(stateMap2, str5, d21);
                                    d11 = dArrLqContent[0] * d4;
                                    d12 = dArrLqContent[1];
                                    d13 = dArrLqContent[2];
                                    d14 = ((double) ((iDp2 + iPillBoundsW) - iDp2)) / 2.0d;
                                    d15 = d10 + (d21 / 2.0d);
                                    str4 = str2;
                                    try {
                                        stateMap2.put(str4, new double[]{d11, d12, d13, d14, d15});
                                        view2 = (View) stateMap2.o("chip");
                                        d16 = d11 - d5;
                                        if (Math.abs(d16) <= 0.001d) {
                                            try {
                                                if (Math.abs(d12) <= 0.05d && Math.abs(d13) <= 0.05d) {
                                                    z = false;
                                                }
                                                if (view2 != null && (z || stateMap2.b("chip_moved"))) {
                                                    str2 = str4;
                                                    double left = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                                                    double top = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                                                    view2.setTranslationX((float) (d12 + ((left - d14) * d16)));
                                                    view2.setTranslationY((float) (d13 + (d16 * (top - d15))));
                                                    if (stateMap.b("chip_on")) {
                                                        float f2 = (float) d11;
                                                        view2.setScaleX(f2);
                                                        view2.setScaleY(f2);
                                                    }
                                                    stateMap.put("chip_moved", Boolean.valueOf(z));
                                                }
                                            } catch (Throwable th8) {
                                                th = th8;
                                                str3 = str4;
                                                Util.err(str3, th);
                                            }
                                        } else if (view2 != null) {
                                            str2 = str4;
                                            double left2 = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                                            double top2 = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                                            view2.setTranslationX((float) (d12 + ((left2 - d14) * d16)));
                                            view2.setTranslationY((float) (d13 + (d16 * (top2 - d15))));
                                            if (stateMap.b("chip_on")) {
                                                float f3 = (float) d11;
                                                view2.setScaleX(f3);
                                                view2.setScaleY(f3);
                                            }
                                            stateMap.put("chip_moved", Boolean.valueOf(z));
                                        }
                                    } catch (Throwable th9) {
                                        th = th9;
                                        str2 = str4;
                                        str3 = str2;
                                        Util.err(str3, th);
                                        if (springAnim.running()) {
                                            view.postInvalidateOnAnimation();
                                        }
                                    }
                                } catch (Throwable th10) {
                                    th = th10;
                                }
                            }
                            if (springAnim.running()) {
                                view.postInvalidateOnAnimation();
                            }
                        }
                        str = "back";
                        d17 = stateMap.d("arrow_at", 0.0d);
                        if (d17 != 0.0d) {
                            stateMap.put("arrow_at", Double.valueOf(0.0d));
                            if (stateMap.b("chip_on")) {
                                arrowMove(stateMap, true);
                            }
                        }
                    } catch (Throwable unused5) {
                    }
                } catch (Throwable unused6) {
                }
            } catch (Throwable unused7) {
                springAnim = springAnimAnim2;
            }
            if (view3.getVisibility() != 8) {
                return;
            } else {
                return;
            }
        } catch (Throwable unused8) {
        }
        d2 = 1.0d;
        objO = stateMap.o("stock");
        if (objO == null) {
            stateMap.put("stock_tried", true);
            objO = Reflect.get(view, "glassDrawableBack");
            stateMap.put("stock", objO);
        }
        iDp = Util.dp(46.0d);
        iDp2 = Util.dp(6.0d);
        iPillBoundsW = pillBoundsW(stateMap);
        zB = stateMap.b("bare_arrow");
        if (!stateMap.has("bare_arrow")) {
            stateMap.put("bare_arrow", false);
        }
        if (objO == null) {
        }
        height = view.getHeight() - Math.floorDiv(Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0) + iDp, 2);
        if (zB) {
            d3 = height;
            d4 = d19;
            String str6 = str;
            z = true;
            d5 = d2;
            double[] dArrLqRect2 = LiquidPress.lqRect(stateMap, view, "back", iDp2, d3, iPillBoundsW - iDp2, height + iDp);
            d6 = dArrLqRect2[0];
            d7 = dArrLqRect2[1];
            d8 = dArrLqRect2[2];
            d9 = dArrLqRect2[3];
            dSrch = d5 - ((d5 - srch(stateMap)) * d5);
            if (dSrch < 0.999d) {
                if (dSrch > 0.002d) {
                    double dDp2 = Util.dp(14.0d);
                    iSaveLayerAlpha = canvas.saveLayerAlpha((float) (d6 - dDp2), (float) (d7 - dDp2), (float) (d8 + dDp2), (float) (d9 + dDp2), (int) ((d5 - dSrch) * 255.0d));
                } else {
                    iSaveLayerAlpha = -1;
                }
                if (d4 != d5) {
                    iSave = canvas.save();
                } else {
                    iSave = -1;
                }
                if (iSave != -1) {
                    float f4 = (float) d4;
                    canvas2 = canvas;
                    canvas2.scale(f4, f4, (float) ((d6 + d8) / 2.0d), (float) ((d7 + d9) / 2.0d));
                } else {
                    canvas2 = canvas;
                }
                d10 = d3;
                stateMap2 = stateMap;
                i4 = iSave;
                i5 = iSaveLayerAlpha;
                str2 = "lq_back";
                GlassPill.drawPill(stateMap2.info("backh"), view, stateMap2.o("parent"), canvas, (int) Math.round(d6), (int) Math.round(d7), (int) Math.round(d8), (int) Math.round(d9), true, 1.0d, null);
                LiquidPress.lqHighlight(stateMap, view, canvas, "back", d6, d7, d8, d9);
                if (i4 != -1) {
                    canvas2.restoreToCount(i4);
                }
                if (i5 != -1) {
                    canvas2.restoreToCount(i5);
                }
            } else {
                d10 = d3;
                d4 = d4;
                str2 = "lq_back";
                stateMap2 = stateMap;
            }
            double d22 = iDp;
            double[] dArrLqContent2 = LiquidPress.lqContent(stateMap2, str6, d22);
            d11 = dArrLqContent2[0] * d4;
            d12 = dArrLqContent2[1];
            d13 = dArrLqContent2[2];
            d14 = ((double) ((iDp2 + iPillBoundsW) - iDp2)) / 2.0d;
            d15 = d10 + (d22 / 2.0d);
            str4 = str2;
            stateMap2.put(str4, new double[]{d11, d12, d13, d14, d15});
            view2 = (View) stateMap2.o("chip");
            d16 = d11 - d5;
            if (Math.abs(d16) <= 0.001d) {
                if (Math.abs(d12) <= 0.05d) {
                    z = false;
                }
                if (view2 != null) {
                    str2 = str4;
                    double left3 = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                    double top3 = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                    view2.setTranslationX((float) (d12 + ((left3 - d14) * d16)));
                    view2.setTranslationY((float) (d13 + (d16 * (top3 - d15))));
                    if (stateMap.b("chip_on")) {
                        float f5 = (float) d11;
                        view2.setScaleX(f5);
                        view2.setScaleY(f5);
                    }
                    stateMap.put("chip_moved", Boolean.valueOf(z));
                }
            } else if (view2 != null) {
                str2 = str4;
                double left4 = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                double top4 = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                view2.setTranslationX((float) (d12 + ((left4 - d14) * d16)));
                view2.setTranslationY((float) (d13 + (d16 * (top4 - d15))));
                if (stateMap.b("chip_on")) {
                    float f6 = (float) d11;
                    view2.setScaleX(f6);
                    view2.setScaleY(f6);
                }
                stateMap.put("chip_moved", Boolean.valueOf(z));
            }
        } else {
            d3 = height;
            d4 = d19;
            String str7 = str;
            z = true;
            d5 = d2;
            double[] dArrLqRect3 = LiquidPress.lqRect(stateMap, view, "back", iDp2, d3, iPillBoundsW - iDp2, height + iDp);
            d6 = dArrLqRect3[0];
            d7 = dArrLqRect3[1];
            d8 = dArrLqRect3[2];
            d9 = dArrLqRect3[3];
            dSrch = d5 - ((d5 - srch(stateMap)) * d5);
            if (dSrch < 0.999d) {
                if (dSrch > 0.002d) {
                    double dDp3 = Util.dp(14.0d);
                    iSaveLayerAlpha = canvas.saveLayerAlpha((float) (d6 - dDp3), (float) (d7 - dDp3), (float) (d8 + dDp3), (float) (d9 + dDp3), (int) ((d5 - dSrch) * 255.0d));
                } else {
                    iSaveLayerAlpha = -1;
                }
                if (d4 != d5) {
                    iSave = canvas.save();
                } else {
                    iSave = -1;
                }
                if (iSave != -1) {
                    float f7 = (float) d4;
                    canvas2 = canvas;
                    canvas2.scale(f7, f7, (float) ((d6 + d8) / 2.0d), (float) ((d7 + d9) / 2.0d));
                } else {
                    canvas2 = canvas;
                }
                d10 = d3;
                stateMap2 = stateMap;
                i4 = iSave;
                i5 = iSaveLayerAlpha;
                str2 = "lq_back";
                GlassPill.drawPill(stateMap2.info("backh"), view, stateMap2.o("parent"), canvas, (int) Math.round(d6), (int) Math.round(d7), (int) Math.round(d8), (int) Math.round(d9), true, 1.0d, null);
                LiquidPress.lqHighlight(stateMap, view, canvas, "back", d6, d7, d8, d9);
                if (i4 != -1) {
                    canvas2.restoreToCount(i4);
                }
                if (i5 != -1) {
                    canvas2.restoreToCount(i5);
                }
            } else {
                d10 = d3;
                d4 = d4;
                str2 = "lq_back";
                stateMap2 = stateMap;
            }
            double d23 = iDp;
            double[] dArrLqContent3 = LiquidPress.lqContent(stateMap2, str7, d23);
            d11 = dArrLqContent3[0] * d4;
            d12 = dArrLqContent3[1];
            d13 = dArrLqContent3[2];
            d14 = ((double) ((iDp2 + iPillBoundsW) - iDp2)) / 2.0d;
            d15 = d10 + (d23 / 2.0d);
            str4 = str2;
            stateMap2.put(str4, new double[]{d11, d12, d13, d14, d15});
            view2 = (View) stateMap2.o("chip");
            d16 = d11 - d5;
            if (Math.abs(d16) <= 0.001d) {
                if (Math.abs(d12) <= 0.05d) {
                    z = false;
                }
                if (view2 != null) {
                    str2 = str4;
                    double left5 = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                    double top5 = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                    view2.setTranslationX((float) (d12 + ((left5 - d14) * d16)));
                    view2.setTranslationY((float) (d13 + (d16 * (top5 - d15))));
                    if (stateMap.b("chip_on")) {
                        float f8 = (float) d11;
                        view2.setScaleX(f8);
                        view2.setScaleY(f8);
                    }
                    stateMap.put("chip_moved", Boolean.valueOf(z));
                }
            } else if (view2 != null) {
                str2 = str4;
                double left6 = ((double) view2.getLeft()) + (((double) view2.getWidth()) / 2.0d);
                double top6 = ((double) view2.getTop()) + (((double) view2.getHeight()) / 2.0d);
                view2.setTranslationX((float) (d12 + ((left6 - d14) * d16)));
                view2.setTranslationY((float) (d13 + (d16 * (top6 - d15))));
                if (stateMap.b("chip_on")) {
                    float f9 = (float) d11;
                    view2.setScaleX(f9);
                    view2.setScaleY(f9);
                }
                stateMap.put("chip_moved", Boolean.valueOf(z));
            }
        }
        if (springAnim.running()) {
            view.postInvalidateOnAnimation();
        }
    }

    public static boolean drawChevron(Object obj, StateMap stateMap, Canvas canvas) {
        return drawChevron(obj, stateMap, canvas, 1.0d, false);
    }

    public static boolean drawChevron(Object obj, StateMap stateMap, Canvas canvas, double d) {
        return drawChevron(obj, stateMap, canvas, d, false);
    }

    public static boolean drawChevron(Object obj, StateMap stateMap, Canvas canvas, double d, boolean z) {
        double d2;
        double dArrowCur = arrowCur(stateMap, obj, Util.now());
        Paint paint = (Paint) stateMap.o("paint");
        if (paint == null) {
            paint = new Paint(1);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Util.dp(2.0d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            stateMap.put("paint", paint);
        }
        Paint paint2 = paint;
        int i = stateMap.i("col", -1);
        int i2 = stateMap.i("rcol", -9079435);
        boolean zTruthy = StateMap.truthy(pf(obj, "alwaysClose"));
        int iSafeInt = Util.safeInt(pf(obj, "arrowRotation"), 0);
        Util.pcolor(paint2, blendArgb(i, i2, dArrowCur), d < 0.99d ? (float) d : 1.0f);
        double d3 = stateMap.anim("mb").get();
        canvas.save();
        try {
            double strokeWidth = paint2.getStrokeWidth();
            double dDp = zTruthy ? 0.0d : ((double) Util.dp(3.5d)) * (1.0d - dArrowCur);
            double d4 = -dDp;
            double dDp2 = dDp + ((d4 - dDp) * d3);
            if (z) {
                dDp2 = (((double) Util.dp(4.0d)) * (1.0d - d3)) + (d4 * d3);
            }
            canvas.translate((float) ((((double) Util.dp(24.0d)) / 2.0d) + dDp2), (float) (((double) Util.dp(24.0d)) / 2.0d));
            if (iSafeInt != 0) {
                canvas.rotate(iSafeInt);
            }
            canvas.translate(-Util.dp(0.66d), EdgeBlur.EDGE_EXTRA_DP);
            if (zTruthy) {
                canvas.rotate((float) (135.0d + (dArrowCur * (stateMap.b("rev") ? -180.0d : 180.0d))));
                d2 = 1.0d;
            } else {
                canvas.rotate((float) ((stateMap.b("rev") ? -225.0d : 135.0d) * dArrowCur));
                d2 = dArrowCur;
            }
            float fDp = Util.dp(lerp(-6.75d, -8.0d, d2));
            double d5 = 1.0d - d2;
            canvas.drawLine(fDp, EdgeBlur.EDGE_EXTRA_DP, (float) lerp(fDp, ((double) Util.dp(8.0d)) - ((strokeWidth / 2.0d) * d5), d2), EdgeBlur.EDGE_EXTRA_DP, paint2);
            float fDp2 = Util.dp(-0.25d);
            float fDp3 = (float) (((double) Util.dp(lerp(7.0d, 8.0d, d2))) - ((strokeWidth / 4.0d) * d5));
            float fDp4 = Util.dp(lerp(-7.25d, 0.0d, d2));
            canvas.drawLine(fDp4, -fDp2, EdgeBlur.EDGE_EXTRA_DP, -fDp3, paint2);
            canvas.drawLine(fDp4, fDp2, EdgeBlur.EDGE_EXTRA_DP, fDp3, paint2);
            canvas.restore();
            return stateMap.d("cur", 0.0d) != stateMap.d("fin", 0.0d) || stateMap.anim("mb").running();
        } catch (Throwable thp4) {
            canvas.restore();
            throw thp4;
        }
    }

    public static TextView ensureChip(StateMap stateMap, View view) {
        TextView textView = (TextView) stateMap.o("chip");
        if (textView != null || stateMap.b("chip_failed")) {
            return textView;
        }
        try {
            TextView textView2 = new TextView(view.getContext());
            textView2.setGravity(17);
            textView2.setIncludeFontPadding(false);
            textView2.setSingleLine(true);
            textView2.setTextSize(1, 12.0f);
            try {
                Object objCallStatic = Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "bold", new Object[0]);
                if (!(objCallStatic instanceof Typeface)) {
                    throw new RuntimeException("no bold()");
                }
                textView2.setTypeface((Typeface) objCallStatic);
            } catch (Throwable th) {
                try {
                    textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
                } catch (Throwable th2) {
                    try {
                        textView2.setTypeface(Typeface.DEFAULT_BOLD);
                    } catch (Throwable unused) {
                    }
                }
            }
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(Util.dp(8.0d));
            textView2.setBackground(gradientDrawable);
            textView2.setPadding(0, 0, 0, 0);
            textView2.setClickable(false);
            textView2.setFocusable(false);
            textView2.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            textView2.setScaleX(EdgeBlur.EDGE_EXTRA_DP);
            textView2.setScaleY(EdgeBlur.EDGE_EXTRA_DP);
            try {
                textView2.setTag(CHIP_TAG);
            } catch (Throwable thp5) {
                Util.err("chip_tag", thp5);
            }
            ((ViewGroup) view).addView(textView2, new FrameLayout.LayoutParams(Util.dp(24.0d), Util.dp(16.0d)));
            purgeChips(view, textView2);
            stateMap.put("chip", textView2);
            stateMap.put("chip_bg", gradientDrawable);
            return textView2;
        } catch (Throwable th2) {
            stateMap.put("chip_failed", true);
            Util.err("chip_create", th2);
            return null;
        }
    }

    public static int getUnread(final Object obj) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (unreadV < 0) {
            int iIntValue = 0;
            try {
                Object objCall = Reflect.call(obj, "getMessagesStorage", new Object[0]);
                Object objCall2 = objCall == null ? null : Reflect.call(objCall, "getMainUnreadCount", new Object[0]);
                if (objCall2 instanceof Number) {
                    iIntValue = ((Number) objCall2).intValue();
                }
            } catch (Throwable thp6) {
                Util.err("count_main", thp6);
            }
            unreadV = iIntValue;
        }
        if (jCurrentTimeMillis - unreadT >= 700 && !unreadBusy) {
            unreadBusy = true;
            unreadT = jCurrentTimeMillis;
            unreadPool().execute(new Runnable() { // from class: com.itsrin.iosexp.chat.BackChip.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        int iSumUnread = BackChip.sumUnread(obj);
                        if (iSumUnread >= 0) {
                            int i = BackChip.unreadV;
                            int unused = BackChip.unreadV = iSumUnread;
                            if (iSumUnread != i) {
                                GlassKeeper.poke(270L);
                            }
                        }
                    } catch (Throwable unused2) {
                    }
                    boolean unused3 = BackChip.unreadBusy = false;
                }
            });
        }
        return unreadV;
    }

    public static void hideChipView(View view) {
        try {
            hideChipViewStrict(view);
        } catch (Throwable thp7) {
            Util.err("chip_hide", thp7);
        }
    }

    public static void hideChipViewStrict(View view) {
        try {
            view.animate().cancel();
        } catch (Throwable unused) {
        }
        view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
        view.setScaleX(EdgeBlur.EDGE_EXTRA_DP);
        view.setScaleY(EdgeBlur.EDGE_EXTRA_DP);
        view.setVisibility(8);
    }

    public static void hideStockArrow(StateMap stateMap, ImageView imageView) {
        Drawable drawable = imageView.getDrawable();
        if (drawable == null) {
            return;
        }
        Drawable drawableBlankDrawable = blankDrawable(stateMap);
        if (drawable.hashCode() != stateMap.i("blank_h", 0)) {
            if (isBackDrawable(drawable)) {
                stateMap.put("real", drawable);
            }
            imageView.setImageDrawable(drawableBlankDrawable);
        }
    }

    public static boolean isBackDrawable(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            if (obj.getClass().getName().endsWith("BackDrawable")) {
                return true;
            }
            return Reflect.has(obj, "setRotatedColor", 1) && Reflect.has(obj, "getRotation", 0);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean isChip(Object obj) {
        try {
            return (obj instanceof View) && CHIP_TAG.equals(String.valueOf(((View) obj).getTag()));
        } catch (Throwable unused) {
            return false;
        }
    }

    private static double lerp(double d, double d2, double d3) {
        return d + ((d2 - d) * d3);
    }

    public static Object pf(Object obj, String str) {
        try {
            return Reflect.get(obj, str);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static int pillBoundsW(StateMap stateMap) {
        int iDp = Util.dp(46.0d) + (Util.dp(6.0d) * 2);
        try {
            double d = stateMap.anim("extra").get();
            if (d <= 0.5d) {
                return iDp;
            }
            int iDp2 = 0;
            if (stateMap.i("count", 0) > 0) {
                int i = stateMap.i("last", 0);
                if (i <= 0) {
                    i = 1;
                }
                iDp2 = Util.dp(chipGeometry(i)[2] + 0.0d);
            }
            return Math.max(iDp, Util.dp(30.0d) + ((int) d) + iDp2);
        } catch (Throwable unused) {
            return iDp;
        }
    }

    public static void placeChip(StateMap stateMap, View view) {
        TextView textView = (TextView) stateMap.o("chip");
        if (textView == null) {
            return;
        }
        int i = stateMap.i("chip_n", 0);
        if (i == 0) {
            i = 1;
        }
        double[] dArrChipGeometry = chipGeometry(i);
        int iDp = Util.dp(dArrChipGeometry[0]);
        int iDp2 = Util.dp(dArrChipGeometry[1]);
        int iRint = (int) Math.rint((((double) view.getHeight()) - (((double) Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0)) / 2.0d)) - (((double) iDp2) / 2.0d));
        int iDp3 = Util.dp(30.0d);
        int[] iArr = {iDp3, iRint, iDp, iDp2};
        Object objO = stateMap.o("chip_key");
        if ((objO instanceof int[]) && Arrays.equals((int[]) objO, iArr)) {
            return;
        }
        stateMap.put("chip_key", iArr);
        textView.measure(View.MeasureSpec.makeMeasureSpec(iDp, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(iDp2, HeaderLayout.EXACTLY));
        textView.layout(iDp3, iRint, iDp + iDp3, iDp2 + iRint);
    }

    public static StateMap plainInfo(Object obj, View view) {
        HashMap<Integer, StateMap> map = PLAIN;
        StateMap stateMap = map.get(obj);
        if (stateMap != null) {
            return stateMap;
        }
        if (map.size() > 64) {
            map.clear();
        }
        StateMap stateMap2 = new StateMap();
        stateMap2.put("bar", view);
        stateMap2.put("chip_on", false);
        stateMap2.put("arrow_at", Double.valueOf(0.0d));
        stateMap2.put("bd_h", null);
        stateMap2.put("trk_t", Double.valueOf(0.0d));
        stateMap2.put("back", null);
        map.put((Integer) obj, stateMap2);
        return stateMap2;
    }

    public static void prepareArrow(StateMap stateMap, View view) {
        if (stateMap.b("arrow_broken") || ARROWS.get(stateMap.o("bd_h")) == null) {
            return;
        }
        try {
            Object objO = stateMap.o("back");
            if (objO == null) {
                objO = Reflect.call(view, "getBackButton", new Object[0]);
            }
            if (objO != null) {
                hideStockArrow(stateMap, (ImageView) objO);
            }
        } catch (Throwable thp8) {
            Util.err("hide_stock_arrow", thp8);
        }
    }

    public static void purgeChips(View view, View view2) {
        try {
            ViewGroup viewGroup = (ViewGroup) view;
            Integer numValueOf = view2 != null ? Integer.valueOf(view2.hashCode()) : null;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (childAt != null && isChip(childAt) && (numValueOf == null || childAt.hashCode() != numValueOf.intValue())) {
                    hideChipView(childAt);
                }
            }
        } catch (Throwable thp9) {
            Util.err("chip_purge", thp9);
        }
    }

    /* JADX WARN: Code duplicated, block: B:25:0x0095  */
    public static void refreshCount(StateMap stateMap, View view, View view2, double d) {
        int i = 0;
        if (d - stateMap.d("t_count", 0.0d) < 250.0d) {
            return;
        }
        stateMap.put("t_count", Double.valueOf(d));
        StateMap stateMapInfo = stateMap.info("cst").info("cfg");
        int iMax = Math.max(0, Math.min((!barFlags(view, view2) || stateMap.b("preview")) ? 0 : getUnread(stateMap.o("parent")), 999));
        if (!StateRegistry.CFG_RAW.b("badge", true)) {
            stateMap.put("last", 0);
            iMax = 0;
        }
        stateMap.put("raw", Integer.valueOf(iMax));
        if (iMax > 0) {
            stateMap.put("last", Integer.valueOf(iMax));
        }
        if (iMax > 0) {
            try {
                if (stateMapInfo.b("pfade", true) && !stateMap.has("pr") && ProfileTextTransition.profileOver(Integer.valueOf(view.hashCode()))) {
                    i = 0;
                } else {
                    i = iMax;
                }
            } catch (Throwable unused) {
            }
        } else {
            i = iMax;
        }
        if (retWin(stateMap) && i <= 0 && stateMap.i("last", 0) > 0 && stateMap.b("enabled")) {
            i = stateMap.i("last", 0);
        }
        stateMap.put("count", Integer.valueOf(i));
        StringBuilder sb = new StringBuilder();
        sb.append(iMax > 0);
        sb.append(":");
        sb.append(iMax > 0 ? String.valueOf(stateMap.i("last", 0)).length() : 0);
        String string = sb.toString();
        Object objO = stateMap.o("rk");
        if (objO == null) {
            objO = "false:0";
        }
        if (string.equals(objO)) {
            return;
        }
        stateMap.put("rk", string);
        try {
            ((View) stateMap.o("cont")).requestLayout();
        } catch (Throwable thp10) {
            Util.err("relayout", thp10);
        }
    }

    public static void restoreStockArrow(StateMap stateMap, ImageView imageView) {
        try {
            restoreStockArrowStrict(stateMap, imageView);
        } catch (Throwable unused) {
        }
    }

    public static void restoreStockArrowStrict(StateMap stateMap, ImageView imageView) {
        Object objO = stateMap.o("real");
        if (objO == null || imageView == null) {
            return;
        }
        imageView.setImageDrawable((Drawable) objO);
    }

    public static boolean retWin(StateMap stateMap) {
        return stateMap.has("ret_t0") || stateMap.has("ret_hold") || stateMap.has("ret_prog") || stateMap.has("pr");
    }

    private static long safeLong(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        return 0L;
    }

    public static synchronized void shutdown() {
        try {
            ThreadPoolExecutor threadPoolExecutor = unreadPool;
            if (threadPoolExecutor != null) {
                try {
                    threadPoolExecutor.shutdownNow();
                } catch (Throwable unused) {
                }
                unreadPool = null;
            }
            unreadBusy = false;
            unreadV = -1;
        } catch (Throwable thp11) {
            throw thp11;
        }
    }

    private static double srch(StateMap stateMap) {
        Double dValueOf = Double.valueOf(ChatSearch.srchFactor(stateMap));
        if (dValueOf instanceof Number) {
            return dValueOf.doubleValue();
        }
        return 0.0d;
    }

    public static void styleChip(StateMap stateMap, TextView textView) {
        int iWithAlpha = Util.withAlpha(Util.themeColor("key_actionBarActionModeDefaultIcon", 0), 255);
        int iWithAlpha2 = Util.withAlpha(Util.themeColor("key_actionBarActionModeDefault", 0), 255);
        if (Math.abs(Util.lum(iWithAlpha) - Util.lum(iWithAlpha2)) < 70.0d) {
            iWithAlpha2 = -1;
            iWithAlpha = Util.withAlpha(Util.themeColor("key_actionBarDefaultIcon", -1), 255);
            if (Util.lum(iWithAlpha) > 140.0d) {
                iWithAlpha2 = -16777216;
            }
        }
        int[] iArr = {iWithAlpha, iWithAlpha2};
        Object objO = stateMap.o("chip_colors");
        if ((objO instanceof int[]) && Arrays.equals((int[]) objO, iArr)) {
            return;
        }
        stateMap.put("chip_colors", iArr);
        ((GradientDrawable) stateMap.o("chip_bg")).setColor(iWithAlpha);
        textView.setTextColor(iWithAlpha2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int sumUnread(Object obj) {
        boolean zTruthy;
        try {
            Object objCall = Reflect.call(obj, "getMessagesController", new Object[0]);
            List list = (List) Reflect.call(objCall, "getDialogs", 0);
            long jSafeLong = safeLong(Reflect.call(obj, "getDialogId", new Object[0]));
            int iMin = Math.min(list.size(), HeaderTouch.POP_IN_MS);
            int i = 0;
            for (int i2 = 0; i2 < iMin; i2++) {
                Object obj2 = list.get(i2);
                long jSafeLong2 = safeLong(Reflect.get(obj2, "id"));
                int iSafeInt = Util.safeInt(Reflect.get(obj2, "unread_count"), 0);
                if (jSafeLong2 != jSafeLong && (iSafeInt > 0 || StateMap.truthy(Reflect.get(obj2, "unread_mark")))) {
                    try {
                        Object objCall2 = Reflect.call(objCall, "isDialogMuted", Long.valueOf(jSafeLong2), 0);
                        if (objCall2 == null) {
                            objCall2 = Reflect.call(objCall, "isDialogMuted", Long.valueOf(jSafeLong2));
                        }
                        zTruthy = StateMap.truthy(objCall2);
                    } catch (Throwable unused) {
                        zTruthy = false;
                    }
                    if (!zTruthy) {
                        i++;
                    }
                }
            }
            return i;
        } catch (Throwable thp12) {
            Util.err("count_sum", thp12);
            return -1;
        }
    }

    public static void trackBackDrawable(StateMap stateMap, View view) {
        trackBackDrawable(stateMap, view, false);
    }

    public static void trackBackDrawable(StateMap stateMap, View view, boolean z) {
        double d;
        double dNow = Util.now();
        if (z || dNow - stateMap.d("trk_t", 0.0d) >= 300.0d) {
            stateMap.put("trk_t", Double.valueOf(dNow));
            try {
                Object objCall = Reflect.call(view, "getBackButtonDrawable", new Object[0]);
                if (!isBackDrawable(objCall)) {
                    objCall = stateMap.o("real");
                }
                if (isBackDrawable(objCall)) {
                    stateMap.put("real", objCall);
                    int iHashCode = objCall.hashCode();
                    HashMap<Integer, StateMap> map = ARROWS;
                    StateMap stateMap2 = map.get(Integer.valueOf(iHashCode));
                    if (stateMap2 == null) {
                        if (map.size() > 24) {
                            map.clear();
                        }
                        Object objCall2 = Reflect.call(objCall, "getRotation", new Object[0]);
                        double dFloatValue = objCall2 instanceof Number ? ((Number) objCall2).floatValue() : 0.0d;
                        boolean z2 = !MessageSelection.on() && StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0]));
                        if (z2 && dFloatValue < 1.0d && Reflect.has(objCall, "setRotation", 2)) {
                            Reflect.call(objCall, "setRotation", Float.valueOf(1.0f), Boolean.FALSE);
                            dFloatValue = 1.0d;
                        }
                        stateMap2 = new StateMap();
                        stateMap2.put("cur", Double.valueOf(dFloatValue));
                        stateMap2.put("from", Double.valueOf(dFloatValue));
                        stateMap2.put("fin", Double.valueOf(dFloatValue));
                        d = 0.0d;
                        stateMap2.put("t0", Double.valueOf(0.0d));
                        stateMap2.put("dur", Double.valueOf(300.0d));
                        stateMap2.put("rev", false);
                        stateMap2.put("am", Boolean.valueOf(z2));
                        stateMap2.put("mb", new SpringAnim(0.0d, 220.0d, 0.01d, 1.0d));
                        stateMap2.put("paint", null);
                        stateMap2.put("bd", objCall);
                        stateMap2.put("want", false);
                        map.put(Integer.valueOf(iHashCode), stateMap2);
                    } else {
                        d = 0.0d;
                    }
                    stateMap.put("bd_h", Integer.valueOf(iHashCode));
                    Object objPf = pf(view, "itemsColor");
                    Object objPf2 = pf(view, "itemsActionModeColor");
                    if (objPf == null) {
                        objPf = pf(objCall, "color");
                    }
                    if (objPf2 == null) {
                        objPf2 = pf(objCall, "rotatedColor");
                    }
                    stateMap2.put("col", Integer.valueOf(Util.safeInt(objPf, Util.themeColor("key_actionBarDefaultIcon", -1))));
                    stateMap2.put("rcol", Integer.valueOf(Util.safeInt(objPf2, -9079435)));
                    boolean zBdWant = bdWant(stateMap);
                    if (zBdWant != stateMap2.b("want")) {
                        stateMap2.put("want", Boolean.valueOf(zBdWant));
                        stateMap2.anim("mb").to(zBdWant ? 1.0d : d, true);
                    }
                }
            } catch (Throwable thp13) {
                Util.err("track_back", thp13);
            }
        }
    }

    public static void unreadDirty() {
        unreadT = 0L;
    }

    private static synchronized ThreadPoolExecutor unreadPool() {
        try {
            if (unreadPool == null) {
                ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(1, 1, 5L, TimeUnit.SECONDS, new LinkedBlockingQueue(), new ThreadFactory() { // from class: com.itsrin.iosexp.chat.BackChip.2
                    @Override // java.util.concurrent.ThreadFactory
                    public Thread newThread(Runnable runnable) {
                        Thread thread = new Thread(runnable, "iosexp-unread");
                        thread.setDaemon(true);
                        return thread;
                    }
                });
                threadPoolExecutor.allowCoreThreadTimeOut(true);
                unreadPool = threadPoolExecutor;
            }
        } catch (Throwable thp14) {
            throw thp14;
        }
        return unreadPool;
    }

    public static void updateChip(StateMap stateMap, View view, View view2, double d) {
        updateChip(stateMap, view, view2, d, false);
    }

    public static void updateChip(StateMap stateMap, View view, View view2, double d, boolean z) {
        if (!counterOn()) {
            View view3 = (View) stateMap.o("chip");
            if (view3 != null && !stateMap.b("chip_off")) {
                stateMap.put("chip_off", true);
                stateMap.put("chip_on", false);
                hideChipView(view3);
            }
            stateMap.put("count", 0);
            stateMap.put("chip_on", false);
            arrowMove(stateMap, false);
            return;
        }
        if (view2 == null) {
            return;
        }
        if (stateMap.b("chip_off")) {
            stateMap.put("chip_off", false);
            View view4 = (View) stateMap.o("chip");
            if (view4 != null) {
                try {
                    view4.setVisibility(0);
                } catch (Throwable thp15) {
                    Util.err("chip_show", thp15);
                }
            }
        }
        double d2 = 0.0d;
        if (z) {
            stateMap.put("t_count", Double.valueOf(0.0d));
        }
        refreshCount(stateMap, view, view2, d);
        TextView textViewEnsureChip = ensureChip(stateMap, view);
        if (textViewEnsureChip == null) {
            return;
        }
        boolean z2 = stateMap.i("count", 0) > 0;
        boolean z3 = retWin(stateMap) && stateMap.i("last", 0) > 0;
        if (z3) {
            z2 = true;
        }
        int i = stateMap.i("last", 0) > 0 ? stateMap.i("last", 0) : 0;
        if (i != 0 && stateMap.i("chip_n", -1) != i) {
            stateMap.put("chip_n", Integer.valueOf(i));
            textViewEnsureChip.setText(String.valueOf(i));
            stateMap.put("chip_key", null);
        }
        if (i != 0) {
            styleChip(stateMap, textViewEnsureChip);
        }
        if (stateMap.b("chip_on") != z2) {
            stateMap.put("chip_on", Boolean.valueOf(z2));
            try {
                textViewEnsureChip.animate().cancel();
                float f = z2 ? 1.0f : EdgeBlur.EDGE_EXTRA_DP;
                if (z3 && z2) {
                    textViewEnsureChip.setScaleX(1.0f);
                    textViewEnsureChip.setScaleY(1.0f);
                    stateMap.anim("extra").to(Util.dp(35.0d), false);
                } else {
                    textViewEnsureChip.animate().scaleX(f).scaleY(f).setDuration(380L).setInterpolator(bezierDefault()).start();
                }
                if (z2) {
                    boolean z4 = retWin(stateMap) || srch(stateMap) < 0.999d;
                    if (!z4) {
                        d2 = d + 190.0d;
                    }
                    stateMap.put("arrow_at", Double.valueOf(d2));
                    if (z4) {
                        arrowMove(stateMap, true);
                    }
                } else {
                    stateMap.put("arrow_at", Double.valueOf(0.0d));
                    arrowMove(stateMap, false);
                }
            } catch (Throwable th2) {
                Util.err("chip_anim", th2);
            }
        }
        placeChip(stateMap, view);
    }
}
