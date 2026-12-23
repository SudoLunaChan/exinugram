package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.PaintKit;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class LiquidPress {
    public static final double ARROW_MOVE_DP = 3.5d;
    public static final double ARROW_MOVE_MS = 220.0d;
    public static final double ARROW_TRIGGER_MS = 190.0d;
    public static final double BACK_COUNTER_MAX_EXTRA_DP = 35.0d;
    public static final double BACK_LEFT_OFFSET_DP = 30.0d;
    public static final int CHIP_ANIM_MS = 380;
    public static final double CHIP_H_DP = 16.0d;
    public static final double CHIP_TEXT_DP = 12.0d;
    public static final double ENT_BLUR_DP = 0.0d;
    public static final double ENT_END_S = 1.15d;
    public static final StateMap LQA;
    public static final double LQ_BIAS_HOLD = 0.86d;
    public static final double LQ_BIAS_TAP = 0.4d;
    public static final double LQ_BIAS_TITLE = 0.35d;
    public static final StateMap LQ_CFG;
    public static final ArrayList<LqSlot> LQ_DOWN;
    public static final double LQ_GROW_DP = 16.0d;
    public static final double LQ_HL_ALPHA = 0.38d;
    public static final double LQ_HOLD_MS = 220.0d;
    public static final double LQ_MAX_OFF_DP = 26.0d;
    public static final double LQ_PRESS_SCALE = 0.09d;
    public static final double LQ_SLOP_DP = 10.0d;
    public static final double LQ_TAP_MIN_MS = 170.0d;
    public static final double LQ_TAP_SWELL = 0.24d;
    public static final double MENU_EXTRA_DP = 12.0d;
    public static final double PULSE_AMP = 0.15d;
    public static final double RET_MS = 300.0d;
    public static final double SAVED_MENU_MIN_DP = 92.0d;

    public static final class LqSlot {
        public final SpringAnim press = new SpringAnim(0.0d, 540.0d, 5.0E-4d, 0.65d);
        public final SpringAnim dx = new SpringAnim(0.0d, 650.0d, 0.05d, 0.55d);
        public final SpringAnim dy = new SpringAnim(0.0d, 650.0d, 0.05d, 0.55d);
        public final SpringAnim hl = new SpringAnim(0.0d, 130.0d, 0.004d, 1.0d);
        public final SpringAnim fx = new SpringAnim(0.5d, 260.0d, 0.002d, 0.8d);
        public String pid = "";
        public boolean down = false;
        public boolean held = false;
        public double t_down = 0.0d;
        public double t_evt = 0.0d;
        public double rel_at = 0.0d;
        public double x0 = 0.0d;
        public double y0 = 0.0d;
        public double fx0 = 0.5d;
        public double pw = 1.0d;
        public double cdx = 0.0d;
        public boolean tap_pulse = false;

        private void settle() {
            this.down = false;
            this.held = false;
            this.rel_at = 0.0d;
            if (this.pid.equals("title")) {
                this.press.setZeta(1.0d);
                this.press.to(0.0d, true, 220.0d);
                this.dx.to(0.0d, false);
                this.dy.to(0.0d, false);
            } else {
                this.press.setZeta(0.57d);
                this.press.to(0.0d, true, 680.0d);
                this.dx.to(0.0d, true, 650.0d);
                this.dy.to(0.0d, true, 650.0d);
            }
            this.hl.to(0.0d, true, 460.0d);
        }

        public boolean active() {
            if (ProfilePress.owns(this)) {
                return ProfilePress.active(this);
            }
            return this.down || this.rel_at > 0.0d || Math.abs(this.press.get()) > 0.002d || Math.abs(this.dx.get()) > 0.05d || Math.abs(this.dy.get()) > 0.05d || this.hl.get() > 0.004d || this.press.running() || this.dx.running() || this.dy.running();
        }

        public void follow(double d) {
            this.fx.to(Math.max(0.0d, Math.min(1.0d, this.fx0 + ((d - this.x0) / this.pw))), true, 260.0d);
        }

        public void hold() {
            if (this.held) {
                return;
            }
            this.held = true;
            if (!this.pid.equals("title")) {
                this.press.to(LiquidPress.LQ_CFG.d("hold", 1.0d), true, 620.0d);
            } else if (!this.tap_pulse) {
                this.press.setZeta(0.65d);
                this.press.to(1.0d, true, 540.0d);
            }
            if (this.pid.equals("title")) {
                this.hl.to(1.0d, true, 130.0d);
            }
        }

        public void release() {
            release(false);
        }

        public void release(boolean z) {
            ProfilePress.release(this, z);
            if (!z && this.down && !this.held && (!this.pid.equals("title") || this.tap_pulse)) {
                double d = this.t_down + 170.0d;
                if (Util.now() < d) {
                    this.down = false;
                    this.rel_at = d;
                    return;
                }
            }
            settle();
        }

        public void start(double d, double d2) {
            start(d, d2, 0.5d, 1.0d);
        }

        public void start(double d, double d2, double d3, double d4) {
            double d5;
            double d6;
            SpringAnim springAnim;
            ProfilePress.down(this, d, d2, d3);
            this.down = true;
            this.held = false;
            this.rel_at = 0.0d;
            double dNow = Util.now();
            this.t_down = dNow;
            this.t_evt = dNow;
            this.x0 = d;
            this.y0 = d2;
            this.fx0 = d3;
            this.pw = Math.max(1.0d, d4);
            this.fx.to(d3, false);
            if (!this.pid.equals("title")) {
                this.press.setZeta(0.57d);
                d5 = 380.0d;
                springAnim = this.press;
                d6 = LiquidPress.LQ_CFG.d("tap", 0.24d);
            } else {
                if (!this.tap_pulse) {
                    return;
                }
                this.press.setZeta(0.65d);
                d5 = 540.0d;
                d6 = 1.0d;
                springAnim = this.press;
            }
            springAnim.to(d6, true, d5);
            this.hl.to(1.0d, true, 130.0d);
        }

        public void tick(double d) {
            double d2 = this.rel_at;
            if (d2 <= 0.0d || d < d2) {
                return;
            }
            settle();
        }
    }

    static {
        StateMap stateMap = new StateMap();
        LQ_CFG = stateMap;
        stateMap.put("on", Boolean.TRUE);
        stateMap.put("tap", Double.valueOf(0.24d));
        stateMap.put("hold", Double.valueOf(1.0d));
        LQ_DOWN = new ArrayList<>();
        LQA = new StateMap();
    }

    private LiquidPress() {
    }

    private static double axEnt(double d, double d2, double d3) {
        double dMax = Math.max(1.0d, d);
        double dSqrt = Math.sqrt(Math.min(1.2d, (16.0d + dMax) / dMax));
        double d4 = 1.0d / dSqrt;
        double d5 = dSqrt - d4;
        return ((d3 * d5) + d4) * (d4 + (d5 * d2));
    }

    private static double dbl(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return 0.0d;
    }

    public static double[] entAxes(StateMap stateMap, double d, double d2) {
        double[] dArr = (double[]) stateMap.get("ent_f");
        if (dArr == null) {
            return new double[]{1.0d, 1.0d};
        }
        double d3 = dArr[1];
        return new double[]{axEnt(d, dArr[3], d3), axEnt(d2, dArr[2], d3)};
    }

    public static boolean entOn() {
        try {
            return StateRegistry.CFG_RAW.b("ios_chat_enter", false);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void entStart(StateMap stateMap) {
        stateMap.put("ent_t0", Double.valueOf(Util.now()));
        stateMap.put("ent_f", null);
        try {
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable unused) {
        }
    }

    public static double[] entStep(StateMap stateMap) {
        Object obj = stateMap.get("ent_t0");
        if (obj == null) {
            return null;
        }
        double dNow = (Util.now() - dbl(obj)) / 1000.0d;
        View view = (View) stateMap.get("bar");
        if (dNow >= 1.15d || view == null) {
            stateMap.put("ent_t0", null);
            stateMap.put("ent_f", null);
            return null;
        }
        double d = 1.0d;
        stateMap.put("ent_f", new double[]{1.0d - nsp(dNow, 0.416d, 0.25d), nsp(dNow, 0.292d, 0.5d), dNow > 0.113d ? 1.0d - nsp(dNow - 0.113d, 0.416d, 0.416d) : 1.0d, dNow > 0.142d ? 1.0d - nsp(dNow - 0.142d, 0.416d, 0.5d) : 1.0d});
        double d2 = dNow / 0.05d;
        if (d2 < 0.0d) {
            d = 0.0d;
        } else if (d2 <= 1.0d) {
            d = d2;
        }
        try {
            view.postInvalidateOnAnimation();
        } catch (Throwable unused) {
        }
        double[] dArrEntAxes = entAxes(stateMap, 46.0d, 46.0d);
        return new double[]{d, Math.sqrt(dArrEntAxes[0] * dArrEntAxes[1])};
    }

    public static void killHeaderRipples(StateMap stateMap, View view) {
        try {
            ArrayList<View> arrayList = new ArrayList();
            Object obj = stateMap.get("back");
            if (obj != null) {
                arrayList.add((View) obj);
            }
            StateMap stateMapInfo = stateMap.info("cst");
            Object objPf = stateMapInfo.get("menu");
            if (objPf == null) {
                objPf = Util.pf(view, "menu");
                stateMapInfo.put("menu", objPf);
            }
            if (objPf != null) {
                ViewGroup viewGroup = (ViewGroup) objPf;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    arrayList.add(viewGroup.getChildAt(i));
                }
            }
            for (View view2 : arrayList) {
                if (view2.getBackground() != null) {
                    view2.setBackground(null);
                }
            }
        } catch (Throwable thp1) {
            Util.err("kill_ripples", thp1);
        }
    }

    public static double[] lqContent(StateMap stateMap, String str, double d) {
        double[] dArrContent = ProfilePress.content(slotOrNull(stateMap, str));
        if (dArrContent != null) {
            return dArrContent;
        }
        double[] dArrLqParams = lqParams(stateMap, str);
        if (dArrLqParams == null) {
            return new double[]{1.0d, 0.0d, 0.0d};
        }
        LqSlot lqSlotSlotOrNull = slotOrNull(stateMap, str);
        double d2 = lqSlotSlotOrNull != null ? lqSlotSlotOrNull.cdx : dArrLqParams[1];
        if (!str.equals("title")) {
            return new double[]{(dArrLqParams[0] / Math.max(1.0d, d)) + 1.0d, d2, dArrLqParams[2]};
        }
        double[] dArr = new double[3];
        dArr[0] = ((lqSlotSlotOrNull != null ? lqSlotSlotOrNull.press.get() : 0.0d) * 0.09d) + 1.0d;
        dArr[1] = d2;
        dArr[2] = dArrLqParams[2];
        return dArr;
    }

    public static void lqDown(StateMap stateMap, String str, double d, double d2, double d3, double d4) {
        try {
            if (LQ_CFG.b("on")) {
                LqSlot lqSlot = lqSlot(stateMap, str);
                lqSlot.tap_pulse = false;
                lqSlot.start(d, d2, Math.max(0.0d, Math.min(1.0d, d3)), Math.max(1.0d, d4));
                LQ_DOWN.add(lqSlot);
            }
        } catch (Throwable thp2) {
            Util.err("lq_down_ext", thp2);
        }
    }

    public static void lqHighlight(StateMap stateMap, View view, Canvas canvas, String str, double d, double d2, double d3, double d4) {
        lqHighlight(stateMap, view, canvas, str, d, d2, d3, d4, 1.0d, false);
    }

    public static void lqHighlight(StateMap stateMap, View view, Canvas canvas, String str, double d, double d2, double d3, double d4, double d5, boolean z) {
        lqHighlight(stateMap, view, canvas, str, d, d2, d3, d4, d5, z, 1.0d);
    }

    public static void lqHighlight(StateMap stateMap, View view, Canvas canvas, String str, double d, double d2, double d3, double d4, double d5, boolean z, double d6) {
        double dDp;
        double d7;
        double d8;
        double d9;
        try {
            if (ProfilePress.highlight(stateMap, view, canvas, str, d, d2, d3, d4, d5, z, d6)) {
                return;
            }
        } catch (Throwable unused) {
        }
        try {
            LqSlot lqSlotSlotOrNull = slotOrNull(stateMap, str);
            if (lqSlotSlotOrNull == null) {
                return;
            }
            double d10 = lqSlotSlotOrNull.hl.get();
            if (d10 <= 0.01d) {
                return;
            }
            if (z) {
                double dDp2 = Util.dp(2.5d);
                double d11 = (d + d3) / 2.0d;
                if (lqSlotSlotOrNull.fx.get() < 0.5d) {
                    double dDp3 = d11 + ((double) Util.dp(2.0d));
                    dDp = d + dDp2;
                    d8 = dDp3;
                } else {
                    dDp = d11 - ((double) Util.dp(2.0d));
                    d8 = d3 - dDp2;
                }
                d7 = d2 + dDp2;
                d9 = d4 - dDp2;
            } else {
                dDp = d;
                d7 = d2;
                d8 = d3;
                d9 = d4;
            }
            StateMap stateMap2 = PaintKit.get();
            int iThemeColor = Util.themeColor("key_chat_outBubble", Util.themeColor("key_featuredStickers_addButton", -9745496));
            Paint paint = (Paint) stateMap2.get("fill");
            double d12 = d9;
            Util.pcolor(paint, Util.withAlpha(iThemeColor, (int) (Math.min(1.0d, d10) * 96.9d * Math.max(0.0d, Math.min(1.0d, d5)))), 1.0f);
            RectF rectF = (RectF) stateMap2.get("rect");
            rectF.set((float) dDp, (float) d7, (float) d8, (float) d12);
            float fMin = (((float) Math.min(d8 - dDp, d12 - d7)) / 2.0f) * ((float) Math.max(0.0d, Math.min(1.0d, d6)));
            canvas.drawRoundRect(rectF, fMin, fMin, paint);
            if (lqSlotSlotOrNull.hl.running()) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable thp3) {
            Util.err("lq_hl", thp3);
        }
    }

    public static HashMap<String, LqSlot> lqMap(StateMap stateMap, boolean z) {
        Object map = stateMap.get("lq");
        if (map == null && z) {
            map = new HashMap();
            stateMap.put("lq", map);
        }
        return (HashMap) map;
    }

    public static void lqMoveTo(StateMap stateMap, String str, MotionEvent motionEvent) {
        try {
            LqSlot lqSlot = lqSlot(stateMap, str);
            if (lqSlot.down) {
                lqSlot.t_evt = Util.now();
                ProfilePress.move(lqSlot, motionEvent);
                double dDp = Util.dp(26.0d);
                double rawX = ((double) motionEvent.getRawX()) - lqSlot.x0;
                double rawY = ((double) motionEvent.getRawY()) - lqSlot.y0;
                if (!lqSlot.held && (rawX * rawX) + (rawY * rawY) > Math.pow(Util.dp(10.0d), 2.0d)) {
                    lqSlot.hold();
                }
                lqSlot.follow(motionEvent.getRawX());
                if (lqSlot.held) {
                    lqSlot.dx.to(rubber(rawX, dDp), false);
                    lqSlot.dy.to(rubber(rawY, dDp), false);
                }
            }
        } catch (Throwable thp4) {
            Util.err("lq_move_ext", thp4);
        }
    }

    public static double[] lqParams(StateMap stateMap, String str) {
        LqSlot lqSlotSlotOrNull = slotOrNull(stateMap, str);
        if (lqSlotSlotOrNull == null || !lqSlotSlotOrNull.active()) {
            return null;
        }
        double[] dArrParams = ProfilePress.params(lqSlotSlotOrNull, stateMap, str);
        if (dArrParams != null) {
            return dArrParams;
        }
        double d = lqSlotSlotOrNull.press.get();
        double dMax = Math.max(0.0d, Math.min(1.0d, lqSlotSlotOrNull.fx.get()));
        if (!str.equals("title")) {
            double dDp = Util.dp(26.0d);
            double d2 = lqSlotSlotOrNull.dx.get();
            double d3 = lqSlotSlotOrNull.dy.get();
            double dMin = Math.min(1.0d, Math.abs(d2) / dDp);
            double dMin2 = Math.min(1.0d, Math.abs(d3) / dDp);
            double dDp2 = ((double) Util.dp(16.0d)) * d;
            StateMap stateMap2 = LQ_CFG;
            double dMax2 = Math.max(0.001d, stateMap2.d("tap", 0.24d));
            double dMax3 = (((Math.max(0.0d, Math.min(1.0d, (d - dMax2) / Math.max(0.001d, stateMap2.d("hold", 1.0d) - dMax2))) * 0.45999999999999996d) + 0.4d) * (0.5d - dMax)) + 0.5d;
            return new double[]{dDp2, d2, d3, ((dMin * 0.2d) + 1.0d) - (dMin2 * 0.07d), ((dMin2 * 0.2d) + 1.0d) - (dMin * 0.07d), dDp2 * dMax3, dDp2 * (1.0d - dMax3)};
        }
        double[] dArrRectOf = rectOf(stateMap, str);
        double dDp3 = (dArrRectOf != null ? dArrRectOf[2] - dArrRectOf[0] : Util.dp(46.0d)) * 0.09d * d;
        double d4 = ((0.5d - dMax) * 0.13999999999999999d) + 0.5d;
        double[] dArr = new double[7];
        dArr[0] = (dArrRectOf != null ? dArrRectOf[3] - dArrRectOf[1] : Util.dp(46.0d)) * 0.09d * d;
        dArr[1] = 0.0d;
        dArr[2] = 0.0d;
        dArr[3] = 1.0d;
        dArr[4] = 1.0d;
        dArr[5] = dDp3 * d4;
        dArr[6] = dDp3 * (1.0d - d4);
        return dArr;
    }

    public static double[] lqRect(StateMap stateMap, View view, String str, double d, double d2, double d3, double d4) {
        return lqRect(stateMap, view, str, d, d2, d3, d4, true);
    }

    public static double[] lqRect(StateMap stateMap, View view, String str, double d, double d2, double d3, double d4, boolean z) {
        String str2;
        Throwable th;
        String str3;
        ArrayList<LqSlot> arrayList;
        if (z) {
            try {
                Object map = stateMap.get("lq_rect");
                if (map == null) {
                    map = new HashMap();
                    stateMap.put("lq_rect", map);
                }
                ((HashMap) map).put(str, new double[]{d, d2, d3, d4});
            } catch (Throwable th2) {
                th = th2;
                str2 = "lq_rect";
            }
        }
        try {
            LqSlot lqSlotSlotOrNull = slotOrNull(stateMap, str);
            if (lqSlotSlotOrNull != null) {
                double dNow = Util.now();
                lqSlotSlotOrNull.tick(dNow);
                ProfilePress.frame(lqSlotSlotOrNull, view);
                if (lqSlotSlotOrNull.down) {
                    double d5 = dNow - lqSlotSlotOrNull.t_down;
                    if (!lqSlotSlotOrNull.held && d5 >= 220.0d) {
                        lqSlotSlotOrNull.hold();
                    }
                    if (!ProfilePress.keep(lqSlotSlotOrNull, view)) {
                        if (d5 > (lqSlotSlotOrNull.held ? 8000.0d : 15000.0d) || (lqSlotSlotOrNull.held && dNow - Math.max(lqSlotSlotOrNull.t_evt, lqSlotSlotOrNull.t_down) > 2000.0d)) {
                            lqSlotSlotOrNull.release(true);
                            LQ_DOWN.remove(lqSlotSlotOrNull);
                        }
                    }
                }
            }
            double[] dArrLqParams = lqParams(stateMap, str);
            if (dArrLqParams == null) {
                return new double[]{d, d2, d3, d4};
            }
            double d6 = dArrLqParams[0];
            double d7 = dArrLqParams[1];
            double d8 = dArrLqParams[2];
            double d9 = dArrLqParams[3];
            double d10 = dArrLqParams[4];
            double d11 = d - dArrLqParams[5];
            double d12 = d3 + dArrLqParams[6];
            double d13 = ((d11 + d12) / 2.0d) + d7;
            double d14 = ((d2 + d4) / 2.0d) + d8;
            double d15 = ((d12 - d11) / 2.0d) * d9;
            double d16 = (((d4 - d2) + d6) / 2.0d) * d10;
            double d17 = d13 - d15;
            double d18 = d13 + d15;
            try {
                double width = view.getWidth();
                str3 = "lq_rect";
                double dDp = Util.dp(1.5d);
                if (width > 0.0d) {
                    double d19 = width - dDp;
                    if (d18 > d19) {
                        d17 -= d18 - d19;
                        d18 = d19;
                    }
                    if (d17 < dDp) {
                        d18 += dDp - d17;
                        d17 = dDp;
                    }
                }
            } catch (Throwable unused) {
                str3 = "lq_rect";
            }
            if (lqSlotSlotOrNull != null) {
                try {
                    lqSlotSlotOrNull.cdx = ((d17 + d18) / 2.0d) - ((d + d3) / 2.0d);
                } catch (Throwable th3) {
                    th = th3;
                }
            }
            view.postInvalidateOnAnimation();
            return new double[]{Math.rint(d17), Math.rint(d14 - d16), Math.rint(d18), Math.rint(d14 + d16)};
        } catch (Throwable th4) {
            th = th4;
            str3 = "lq_rect";
        }
        str2 = str3;
        Util.err(str2, th);
        return new double[]{d, d2, d3, d4};
    }

    public static void lqReleaseInfo(StateMap stateMap) {
        try {
            HashMap<String, LqSlot> mapLqMap = lqMap(stateMap, false);
            if (mapLqMap != null) {
                for (LqSlot lqSlot : new ArrayList<LqSlot>(mapLqMap.values())) {
                    if (!"x".equals(lqSlot.pid) && (lqSlot.down || lqSlot.active())) {
                        lqSlot.release(true);
                    }
                }
            }
        } catch (Throwable thp5) {
            Util.err("lq_release", thp5);
        }
    }

    public static LqSlot lqSlot(StateMap stateMap, String str) {
        HashMap<String, LqSlot> mapLqMap = lqMap(stateMap, true);
        LqSlot lqSlot = mapLqMap.get(str);
        if (lqSlot != null) {
            return lqSlot;
        }
        LqSlot lqSlot2 = new LqSlot();
        mapLqMap.put(str, lqSlot2);
        lqSlot2.pid = str;
        return lqSlot2;
    }

    public static void lqText(StateMap stateMap, View view, StateMap stateMap2, double[] dArr, double d) {
        double d2;
        try {
            View view2 = (View) stateMap2.get("title");
            View view3 = (View) stateMap2.get("subtitle");
            View view4 = (View) stateMap.get("cont");
            if (view4 != null && view2 != null) {
                double d3 = dArr[0];
                double d4 = dArr[1];
                double d5 = dArr[2];
                double d6 = dArr[3];
                double[] dArrLqContent = lqContent(stateMap, "title", Math.max(1.0d, d5 - d3));
                double d7 = dArrLqContent[0];
                double d8 = dArrLqContent[1];
                double d9 = dArrLqContent[2];
                double d10 = d7 * d;
                boolean z = Math.abs(d10 - 1.0d) > 0.001d || Math.abs(d8) > 0.05d || Math.abs(d9) > 0.05d;
                if (z || stateMap.b("tx_on")) {
                    double[] dArr2 = (double[]) stateMap.get("t_base");
                    if (dArr2 == null) {
                        dArr2 = new double[2];
                        dArr2[0] = view2.getTranslationX();
                        dArr2[1] = view3 != null ? view3.getTranslationX() : 0.0d;
                        stateMap.put("t_base", dArr2);
                    }
                    double d11 = ((d3 + d5) / 2.0d) - d8;
                    double d12 = ((d4 + d6) / 2.0d) - d9;
                    double left = ((double) view4.getLeft()) + ((double) view4.getTranslationX());
                    double top = ((double) view4.getTop()) + ((double) view4.getTranslationY());
                    View[] viewArr = {view2, view3};
                    int i = 0;
                    for (int i2 = 2; i < i2; i2 = 2) {
                        View view5 = viewArr[i];
                        if (view5 == null) {
                            d2 = top;
                        } else {
                            view5.setPivotX((float) ((d11 - left) - ((double) view5.getLeft())));
                            d2 = top;
                            view5.setPivotY((float) ((d12 - top) - ((double) view5.getTop())));
                            if (z) {
                                float f = (float) d10;
                                view5.setScaleX(f);
                                view5.setScaleY(f);
                                view5.setTranslationX((float) (dArr2[i] + d8));
                                view5.setTranslationY((float) d9);
                            } else {
                                view5.setScaleX(1.0f);
                                view5.setScaleY(1.0f);
                                view5.setTranslationX((float) dArr2[i]);
                                view5.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                            }
                        }
                        i++;
                        top = d2;
                    }
                    if (z && !stateMap.b("tx_on")) {
                        MarqueeControl.marqFreeze(stateMap2);
                    } else if (!z && stateMap.b("tx_on")) {
                        MarqueeControl.marqRelease(stateMap, false);
                    }
                    stateMap.put("tx_on", Boolean.valueOf(z));
                    if (!z) {
                        dArr2 = null;
                    }
                    lqTextClip(stateMap, stateMap2, viewArr, dArr, d10, d8, dArr2, d11, left, z);
                    if (z) {
                        return;
                    }
                    stateMap.put("t_base", null);
                }
            }
        } catch (Throwable thp6) {
            Util.err("lq_text", thp6);
        }
    }

    public static void lqTextClip(StateMap stateMap, StateMap stateMap2, View[] viewArr, double[] dArr, double d, double d2, double[] dArr2, double d3, double d4, boolean z) {
        String str;
        Boolean bool;
        try {
            ArrayList<Object> arrayListLongViews = ProfileTextTransition.longViews(stateMap2);
            for (int i = 0; i < viewArr.length; i++) {
                View view = viewArr[i];
                if (view != null && arrayListLongViews != null && !arrayListLongViews.isEmpty() && arrayListLongViews.contains(view)) {
                    if (!z || dArr2 == null) {
                        if (stateMap.b("clip_on_" + i)) {
                            view.setClipBounds(null);
                            str = "clip_on_" + i;
                            bool = Boolean.FALSE;
                            stateMap.put(str, bool);
                        }
                    } else {
                        double d5 = dArr[0];
                        double d6 = dArr[1];
                        double d7 = dArr[2];
                        double d8 = dArr[3];
                        double dDp = Util.dp(10.0d);
                        double left = view.getLeft();
                        double d9 = (d3 - d4) - left;
                        double d10 = d > 0.01d ? d : 1.0d;
                        double d11 = dArr2[i];
                        double dMax = Math.max(0.0d, (((((((d5 + dDp) - d4) - left) - d11) - d2) - d9) / d10) + d9);
                        double dMin = Math.min(view.getWidth(), (((((((d7 - dDp) - d4) - left) - d11) - d2) - d9) / d10) + d9);
                        if (dMin > 2.0d + dMax) {
                            int iDp = Util.dp(24.0d);
                            view.setClipBounds(new Rect((int) dMax, -iDp, (int) dMin, view.getHeight() + iDp));
                            str = "clip_on_" + i;
                            bool = Boolean.TRUE;
                            stateMap.put(str, bool);
                        }
                    }
                }
            }
        } catch (Throwable thp7) {
            Util.err("lq_text_clip", thp7);
        }
    }

    public static void lqTextReset(StateMap stateMap, StateMap stateMap2) {
        try {
            if (stateMap.b("tx_on")) {
                View view = (View) stateMap2.get("title");
                View view2 = (View) stateMap2.get("subtitle");
                double[] dArr = (double[]) stateMap.get("t_base");
                View[] viewArr = {view, view2};
                for (int i = 0; i < 2; i++) {
                    View view3 = viewArr[i];
                    if (view3 != null) {
                        view3.setScaleX(1.0f);
                        view3.setScaleY(1.0f);
                        if (dArr != null) {
                            view3.setTranslationX((float) dArr[i]);
                        }
                        view3.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                    }
                }
                lqTextClip(stateMap, stateMap2, viewArr, new double[]{0.0d, 0.0d, 0.0d, 0.0d}, 1.0d, 0.0d, null, 0.0d, 0.0d, false);
                stateMap.put("tx_on", Boolean.FALSE);
                stateMap.put("t_base", null);
                MarqueeControl.marqRelease(stateMap, false);
            }
        } catch (Throwable thp8) {
            Util.err("lq_text_reset", thp8);
        }
    }

    public static void lqTouch(MotionEvent motionEvent, int i) {
        if (i != 0) {
            if (i == 1 || i == 3) {
                for (LqSlot slot : new ArrayList<>(LQ_DOWN)) {
                    slot.release();
                }
                LQ_DOWN.clear();
                StateMap stateMap = LQA;
                StateMap info = stateMap.info("info");
                stateMap.put("info", null);
                stateMap.put("pid", null);
                if (info != null) {
                    try {
                        Object bar = info.get("bar");
                        if (bar != null) {
                            ((View) bar).postInvalidateOnAnimation();
                        }
                    } catch (Throwable unused) {
                    }
                }
                return;
            }
            StateMap lqa = LQA;
            StateMap info = lqa.info("info");
            String pid = lqa.s("pid");
            if (i != 2 || info == null || pid == null) {
                return;
            }
            LqSlot slot = lqSlot(info, pid);
            if (!slot.down) {
                return;
            }
            slot.t_evt = Util.now();
            ProfilePress.move(slot, motionEvent);
            double dDp = Util.dp(26.0d);
            double rawX = ((double) motionEvent.getRawX()) - slot.x0;
            double rawY = ((double) motionEvent.getRawY()) - slot.y0;
            if (!slot.held && (rawX * rawX) + (rawY * rawY) > Math.pow(Util.dp(10.0d), 2.0d)) {
                slot.hold();
            }
            slot.follow(motionEvent.getRawX());
            if (slot.held && !pid.equals("title")) {
                slot.dx.to(rubber(rawX, dDp), false);
                slot.dy.to(rubber(rawY, dDp), false);
            }
            Object bar = info.get("bar");
            if (bar != null) {
                ((View) bar).postInvalidateOnAnimation();
            }
            return;
        }
        for (LqSlot slot : new ArrayList<>(LQ_DOWN)) {
            slot.release(true);
        }
        LQ_DOWN.clear();
        StateMap lqa = LQA;
        lqa.put("info", null);
        lqa.put("pid", null);
        if (StateRegistry.BARS.isEmpty() || !LQ_CFG.b("on")) {
            return;
        }
        for (StateMap stateMap : new ArrayList<>(StateRegistry.BARS.values())) {
            try {
                Object barObj = stateMap.get("bar");
                if (barObj == null || stateMap.b("preview") || !((View) barObj).isShown()) {
                    continue;
                }
                View view = (View) barObj;
                if (StateMap.truthy(Reflect.call(view, "isSearchFieldVisible", new Object[0])) || StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0]))) {
                    continue;
                }
                if (stateMap.d("sfe", 0.0d) > 0.002d || !HeaderTouch.headerIsTop(stateMap)) {
                    continue;
                }
                HashMap map = (HashMap) stateMap.get("lq_rect");
                if (map == null || map.isEmpty()) {
                    continue;
                }
                int[] loc = new int[2];
                view.getLocationOnScreen(loc);
                double rawX = motionEvent.getRawX() - loc[0];
                double rawY = motionEvent.getRawY() - loc[1];
                double pad = Util.dp(2.0d);
                double best = 1.0E9d;
                String hit = null;
                for (Object entryObj : new ArrayList(map.entrySet())) {
                    Map.Entry entry = (Map.Entry) entryObj;
                    double[] rect = (double[]) entry.getValue();
                    if (rect[0] - pad <= rawX && rawX <= rect[2] + pad && rect[1] - pad <= rawY && rawY <= rect[3] + pad && rect[2] - rect[0] < best) {
                        hit = (String) entry.getKey();
                        best = rect[2] - rect[0];
                    }
                }
                if (hit == null) {
                    continue;
                }
                LqSlot slot = lqSlot(stateMap, hit);
                try {
                    StateMap cst = stateMap.info("cst");
                    slot.tap_pulse = cst != null && cst.b("lone");
                } catch (Throwable unused) {
                    slot.tap_pulse = false;
                }
                double[] rect = (double[]) map.get(hit);
                double max = Math.max(1.0d, rect[2] - rect[0]);
                double rawX3 = motionEvent.getRawX();
                double rawY3 = motionEvent.getRawY();
                double progress = (rawX - rect[0]) / max;
                slot.start(rawX3, rawY3, Math.max(0.0d, Math.min(1.0d, progress)), max);
                LQ_DOWN.add(slot);
                LQA.put("info", stateMap);
                LQA.put("pid", hit);
                if (hit.equals("menu")) {
                    try {
                        StateMap cst = stateMap.info("cst");
                        if (cst != null && cst.b("saved")) {
                            double[] menuRect = (double[]) map.get("menu");
                            if (rawX >= (menuRect[0] + menuRect[2]) / 2.0d) {
                                stateMap.put("wave_t0", Double.valueOf(Util.now()));
                            }
                        }
                    } catch (Throwable unused) {
                    }
                }
                view.postInvalidateOnAnimation();
                return;
            } catch (Throwable th) {
                Util.err("lq_down", th);
            }
        }
    }

    public static void lqUp(StateMap stateMap, String str) {
        try {
            LqSlot lqSlot = lqSlot(stateMap, str);
            lqSlot.release();
            LQ_DOWN.remove(lqSlot);
        } catch (Throwable thp10) {
            Util.err("lq_up_ext", thp10);
        }
    }

    public static double nsp(double d, double d2, double d3) {
        return HeaderMath.spring(d, d2, d3);
    }

    public static void pulse(StateMap stateMap) {
        try {
            SpringAnim springAnimAnim = stateMap.anim("pulse");
            double dNow = Util.now();
            if (springAnimAnim == null || springAnimAnim.running() || dNow - stateMap.d("pulse_t", 0.0d) <= 1200.0d) {
                return;
            }
            stateMap.put("pulse_t", Double.valueOf(dNow));
            springAnimAnim.kick(0.15d, 0.0d);
        } catch (Throwable thp11) {
            Util.err("pulse", thp11);
        }
    }

    private static double[] rectOf(StateMap stateMap, String str) {
        Object obj = stateMap.get("lq_rect");
        if (obj == null) {
            return null;
        }
        return (double[]) ((HashMap) obj).get(str);
    }

    public static double[] retEval(StateMap stateMap) {
        double[] dArrEntStep = entStep(stateMap);
        if (dArrEntStep != null) {
            return dArrEntStep;
        }
        Object obj = stateMap.get("ret_prog");
        double d = 0.0d;
        if (obj != null) {
            double dDbl = dbl(obj);
            if (dDbl >= 0.0d) {
                d = dDbl > 1.0d ? 1.0d : dDbl;
            }
            return d >= 0.999d ? new double[]{1.0d, 1.0d} : new double[]{dbl(Double.valueOf(ProfileOpen.poDec(Math.min(1.0d, d / 0.35d)))), ((1.0d - dbl(Double.valueOf(ProfileOpen.poDec(d)))) * 0.16d) + 1.0d};
        }
        Object obj2 = stateMap.get("ret_t0");
        if (obj2 == null) {
            Object obj3 = stateMap.get("ret_hold");
            if (obj3 != null) {
                if (Util.now() - dbl(obj3) < 1500.0d) {
                    return new double[]{0.0d, 1.16d};
                }
                stateMap.put("ret_hold", null);
            }
            return new double[]{1.0d, 1.0d};
        }
        double dNow = Util.now() - dbl(obj2);
        if (dNow >= 300.0d) {
            stateMap.put("ret_t0", null);
            return new double[]{1.0d, 1.0d};
        }
        try {
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable unused) {
        }
        double[] dArr = new double[2];
        dArr[0] = dbl(Double.valueOf(ProfileOpen.poDec(dNow < 130.0d ? Math.max(0.0d, dNow) / 130.0d : 1.0d)));
        dArr[1] = ((1.0d - dbl(Double.valueOf(ProfileOpen.poDec(Math.max(0.0d, dNow) / 300.0d)))) * 0.16d) + 1.0d;
        return dArr;
    }

    public static double[] retK(StateMap stateMap) {
        Object obj = stateMap.get("ret_f");
        return obj != null ? (double[]) obj : new double[]{1.0d, 1.0d};
    }

    public static double[] retTick(StateMap stateMap) {
        double[] dArrRetEval = retEval(stateMap);
        stateMap.put("ret_f", (dArrRetEval[0] < 0.999d || dArrRetEval[1] != 1.0d) ? dArrRetEval : null);
        return dArrRetEval;
    }

    public static double rubber(double d, double d2) {
        return HeaderMath.rubber(d, d2);
    }

    public static int savedMenuPx(int i) {
        return HeaderMath.savedMenuWidth(i, Util.dp(2.0d), Util.dp(12.0d), Util.dp(92.0d));
    }

    private static LqSlot slotOrNull(StateMap stateMap, String str) {
        HashMap<String, LqSlot> mapLqMap = lqMap(stateMap, false);
        if (mapLqMap == null) {
            return null;
        }
        return mapLqMap.get(str);
    }
}
