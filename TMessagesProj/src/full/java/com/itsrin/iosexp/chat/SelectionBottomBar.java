package com.itsrin.iosexp.chat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class SelectionBottomBar {

    public static final class SelBottom extends View {
        private final View bar;
        private final float[] cxs;
        private float cy;
        private int down;
        private boolean[] en;
        private double f;
        private final StateMap[] gh;
        private final StateMap info;
        private final Paint ip;
        private final StateMap lqi;
        private final Path path;
        private float rad;
        private final boolean[] vis;

        public SelBottom(Context context, StateMap stateMap, View view) {
            super(context);
            this.gh = new StateMap[]{new StateMap(), new StateMap(), new StateMap(), new StateMap()};
            this.lqi = new StateMap();
            Paint paint = new Paint(1);
            this.ip = paint;
            this.path = new Path();
            this.en = new boolean[]{false, false, false, false, false};
            this.vis = new boolean[]{true, false, true, true};
            this.cxs = new float[4];
            this.f = 0.0d;
            this.down = -1;
            this.info = stateMap;
            this.bar = view;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setAlpha(EdgeBlur.EDGE_EXTRA_DP);
        }

        private void drawIcon(Canvas canvas, int i) {
            Paint.Style style;
            boolean[] zArr;
            float fDensity = Util.density();
            this.path.reset();
            if (i == 0) {
                float f = 7.0f * fDensity;
                this.path.moveTo(fDensity * 4.0f, f);
                this.path.lineTo(20.0f * fDensity, f);
                float f2 = 9.0f * fDensity;
                this.path.moveTo(f2, f);
                float f3 = 4.5f * fDensity;
                this.path.lineTo(f2, f3);
                float f4 = 15.0f * fDensity;
                this.path.lineTo(f4, f3);
                this.path.lineTo(f4, f);
                this.path.moveTo(6.0f * fDensity, f);
                float f5 = 19.5f * fDensity;
                this.path.lineTo(f, f5);
                this.path.lineTo(17.0f * fDensity, f5);
                this.path.lineTo(18.0f * fDensity, f);
                float f6 = 10.0f * fDensity;
                float f7 = 10.5f * fDensity;
                this.path.moveTo(f6, f7);
                float f8 = fDensity * 16.0f;
                this.path.lineTo(f6, f8);
                float f9 = fDensity * 14.0f;
                this.path.moveTo(f9, f7);
                this.path.lineTo(f9, f8);
                canvas.drawPath(this.path, this.ip);
                return;
            }
            if (i != 1) {
                if (i == 2 && ((zArr = this.en) == null || zArr.length <= 5 || !zArr[5])) {
                    float f10 = 8.5f * fDensity;
                    float f11 = 2.2f * fDensity;
                    canvas.drawRoundRect(new RectF(9.0f * fDensity, f10, 19.5f * fDensity, 20.0f * fDensity), f11, f11, this.ip);
                    float f12 = 5.0f * fDensity;
                    this.path.moveTo(f12, 15.5f * fDensity);
                    float f13 = 6.5f * fDensity;
                    this.path.lineTo(f12, f13);
                    float f14 = 4.5f * fDensity;
                    this.path.quadTo(f12, f14, 7.0f * fDensity, f14);
                    this.path.lineTo(14.5f * fDensity, f14);
                    float f15 = fDensity * 16.5f;
                    this.path.quadTo(f15, f14, f15, f13);
                    this.path.lineTo(f15, f10);
                } else if (i == 2) {
                    float f16 = 10.0f * fDensity;
                    this.path.moveTo(8.0f * fDensity, f16);
                    float f17 = 5.5f * fDensity;
                    this.path.lineTo(f17, f16);
                    float f18 = 20.0f * fDensity;
                    this.path.lineTo(f17, f18);
                    float f19 = 18.5f * fDensity;
                    this.path.lineTo(f19, f18);
                    this.path.lineTo(f19, f16);
                    this.path.lineTo(fDensity * 16.0f, f16);
                    float f20 = fDensity * 12.0f;
                    float f21 = 3.5f * fDensity;
                    this.path.moveTo(f20, f21);
                    this.path.lineTo(f20, 14.5f * fDensity);
                    float f22 = 7.0f * fDensity;
                    this.path.moveTo(8.2f * fDensity, f22);
                    this.path.lineTo(f20, f21);
                    this.path.lineTo(fDensity * 15.8f, f22);
                } else {
                    float f23 = fDensity * 4.0f;
                    this.path.moveTo(f23, 19.0f * fDensity);
                    float f24 = 9.5f * fDensity;
                    this.path.cubicTo(f23, fDensity * 12.0f, fDensity * 8.0f, f24, fDensity * 14.0f, f24);
                    canvas.drawPath(this.path, this.ip);
                    this.path.reset();
                    float f25 = 13.5f * fDensity;
                    this.path.moveTo(f25, 4.2f * fDensity);
                    this.path.lineTo(20.5f * fDensity, f24);
                    this.path.lineTo(f25, fDensity * 14.8f);
                    this.path.close();
                    style = this.ip.getStyle();
                    this.ip.setStyle(Paint.Style.FILL);
                    canvas.drawPath(this.path, this.ip);
                }
                canvas.drawPath(this.path, this.ip);
                return;
            }
            float f26 = 12.0f * fDensity;
            canvas.drawCircle(f26, f26, 8.5f * fDensity, this.ip);
            canvas.drawLine(f26, fDensity * 7.5f, f26, fDensity * 13.0f, this.ip);
            style = this.ip.getStyle();
            this.ip.setStyle(Paint.Style.FILL);
            canvas.drawCircle(f26, 16.2f * fDensity, fDensity * 1.1f, this.ip);
            this.ip.setStyle(style);
        }

        private void layout() {
            int width = getWidth();
            int height = getHeight();
            boolean[] zArr = this.vis;
            zArr[0] = true;
            boolean[] zArr2 = this.en;
            zArr[1] = zArr2 != null && zArr2.length > 4 && zArr2[4];
            zArr[2] = true;
            zArr[3] = true;
            int i = 0;
            for (int i2 = 0; i2 < 4; i2++) {
                if (this.vis[i2]) {
                    i++;
                }
            }
            float f = width;
            float fMin = Math.min(f - (Util.dp(16.0d) * 2.0f), Util.dp(480.0d));
            this.rad = Util.dp(25.0d);
            float fDp = Util.dp(8.0d);
            if (i > 1) {
                float f2 = (i - 1) * fDp;
                if (fMin < (i * 2 * this.rad) + f2) {
                    this.rad = Math.max(Util.dp(20.0d), (fMin - f2) / (i * 2.0f));
                }
            }
            this.cy = height / 2.0f;
            float f3 = this.rad;
            float f4 = ((f - fMin) / 2.0f) + f3;
            float f5 = ((f + fMin) / 2.0f) - f3;
            int i3 = 0;
            for (int i4 = 0; i4 < 4; i4++) {
                if (this.vis[i4]) {
                    this.cxs[i4] = i <= 1 ? f5 : (((f5 - f4) * i3) / (i - 1)) + f4;
                    i3++;
                }
            }
        }

        private int slotAt(float f, float f2) {
            layout();
            int i = -1;
            if (Math.abs(f2 - this.cy) > this.rad + Util.dp(8.0d)) {
                return -1;
            }
            float fDp = this.rad + Util.dp(8.0d);
            for (int i2 = 0; i2 < 4; i2++) {
                if (this.vis[i2]) {
                    float fAbs = Math.abs(f - this.cxs[i2]);
                    if (fAbs <= fDp) {
                        i = i2;
                        fDp = fAbs;
                    }
                }
            }
            return i;
        }

        @Override // android.view.View
        public void onDraw(Canvas canvas) {
            try {
                layout();
                int iThemeColor = Util.themeColor("key_actionBarDefaultIcon", -1);
                for (int i = 0; i < 4; i++) {
                    if (!this.vis[i]) {
                        continue;
                    }
                    boolean[] zArr = this.en;
                    boolean z = zArr != null && zArr[i];
                    float f = this.cxs[i];
                    String str = "sb" + i;
                    float f2 = this.rad;
                    float f3 = this.cy;
                    double[] dArrLqRect = LiquidPress.lqRect(this.lqi, this, str, f - f2, f3 - f2, f + f2, f3 + f2, false);
                    double[] dArrLqContent = LiquidPress.lqContent(this.lqi, str, ((double) this.rad) * 2.0d);
                    try {
                        GlassPill.drawPill(this.gh[i], this, this.info.get("parent"), canvas, (int) dArrLqRect[0], (int) dArrLqRect[1], (int) dArrLqRect[2], (int) dArrLqRect[3], true, z ? 1.0d : 0.55d, null);
                    } catch (Throwable th) {
                        Util.err("sel_bottom_pill", th);
                    }
                    try {
                        LiquidPress.lqHighlight(this.lqi, this, canvas, str, dArrLqRect[0], dArrLqRect[1], dArrLqRect[2], dArrLqRect[3], 1.0d, false);
                    } catch (Throwable unused) {
                    }
                    try {
                        float f4 = (float) ((dArrLqRect[0] + dArrLqRect[2]) / 2.0d);
                        float f5 = (float) ((dArrLqRect[1] + dArrLqRect[3]) / 2.0d);
                        this.ip.setStyle(Paint.Style.STROKE);
                        this.ip.setStrokeWidth(Util.dp(1.8d));
                        this.ip.setColor(Util.withAlpha((i == 0 && z) ? -47814 : iThemeColor, z ? 255 : 110));
                        canvas.save();
                        float f6 = (float) (dArrLqContent[0] * 1.15d);
                        canvas.scale(f6, f6, f4, f5);
                        canvas.translate(f4 - (Util.density() * 12.0f), f5 - (Util.density() * 12.0f));
                        drawIcon(canvas, i);
                        canvas.restore();
                    } catch (Throwable th2) {
                        Util.err("sel_bottom_draw", th2);
                        return;
                    }
                }
            } catch (Throwable th4) {
                Util.err("sel_bottom_draw", th4);
            }
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            boolean[] zArr;
            if (this.f < 0.5d) {
                return false;
            }
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                int iSlotAt = slotAt(motionEvent.getX(), motionEvent.getY());
                if (iSlotAt < 0 || (zArr = this.en) == null || !zArr[iSlotAt]) {
                    return false;
                }
                this.down = iSlotAt;
                StateMap stateMap = this.lqi;
                String str = "sb" + iSlotAt;
                double rawX = motionEvent.getRawX();
                double rawY = motionEvent.getRawY();
                float x = motionEvent.getX();
                float f = this.cxs[iSlotAt];
                float f2 = this.rad;
                double d = ((double) f2) * 2.0d;
                LiquidPress.lqDown(stateMap, str, rawX, rawY, ((double) (x - (f - f2))) / d, d);
            } else {
                if (this.down < 0) {
                    return false;
                }
                if (actionMasked != 2) {
                    if (actionMasked != 1) {
                        if (actionMasked == 3) {
                            LiquidPress.lqUp(this.lqi, "sb" + this.down);
                            this.down = -1;
                            invalidate();
                        }
                        return true;
                    }
                    int iSlotAt2 = slotAt(motionEvent.getX(), motionEvent.getY());
                    int i = this.down;
                    this.down = -1;
                    LiquidPress.lqUp(this.lqi, "sb" + i);
                    invalidate();
                    if (iSlotAt2 == i) {
                        MessageSelection.doBottom(this.info, this.bar, i);
                    }
                    return true;
                }
                LiquidPress.lqMoveTo(this.lqi, "sb" + this.down, motionEvent);
            }
            invalidate();
            return true;
        }

        public void step(double d, boolean[] zArr, View view) {
            this.f = d;
            this.en = zArr;
            setAlpha((float) d);
            float f = EdgeBlur.EDGE_EXTRA_DP;
            if (view != null) {
                try {
                    if (view.getHeight() > 0 && getHeight() > 0 && view.getParent() == getParent()) {
                        float bottom = (view.getBottom() + view.getTranslationY()) - getBottom();
                        if (Math.abs(bottom) <= Util.dp(400.0d)) {
                            f = bottom;
                        }
                    }
                } catch (Throwable unused) {
                }
            }
            setTranslationY(f + ((float) ((1.0d - d) * ((double) Util.dp(26.0d)))));
            invalidate();
        }
    }

    private SelectionBottomBar() {
    }
}
