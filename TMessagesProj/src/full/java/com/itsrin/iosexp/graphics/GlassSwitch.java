package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.view.View;
import android.view.ViewParent;
import android.widget.CompoundButton;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GlassSwitch extends View {
    private final int bg;
    private boolean checked;
    private float downX;
    private float dragPos;
    private boolean dragging;
    private final GlassBackdrop.Painter floorPainter;
    private final Runnable frame;
    private final GlassThumb glass;
    private long lastFrame;
    private final CompoundButton.OnCheckedChangeListener listener;
    private final int off;
    private final int on;
    private final Paint paint;
    private float pop;
    private float popV;
    private float pos;
    private float posV;
    private boolean pressed;
    private final RectF rect;
    private final RectF trackBox;
    private final GlassBackdrop.Painter trackPainter;
    private final float[] trackRect;
    private RenderNode under;
    private final GlassBackdrop.Watch watch;

    public GlassSwitch(Context context, boolean z, int i, int i2, int i3, CompoundButton.OnCheckedChangeListener onCheckedChangeListener) {
        super(context);
        this.paint = new Paint(1);
        this.rect = new RectF();
        this.trackBox = new RectF();
        this.glass = new GlassThumb();
        this.watch = new GlassBackdrop.Watch(this);
        this.trackRect = new float[4];
        this.floorPainter = new GlassBackdrop.Painter() { // from class: com.itsrin.iosexp.graphics.GlassSwitch.1
            @Override // com.itsrin.iosexp.graphics.GlassBackdrop.Painter
            public void draw(Canvas canvas) {
                GlassSwitch.this.fillFloor(canvas);
            }
        };
        this.trackPainter = new GlassBackdrop.Painter() { // from class: com.itsrin.iosexp.graphics.GlassSwitch.2
            @Override // com.itsrin.iosexp.graphics.GlassBackdrop.Painter
            public void draw(Canvas canvas) {
                GlassSwitch glassSwitch = GlassSwitch.this;
                glassSwitch.drawTrack(canvas, glassSwitch.trackRect[0], GlassSwitch.this.trackRect[1], GlassSwitch.this.trackRect[2], GlassSwitch.this.trackRect[3]);
            }
        };
        this.frame = new Runnable() { // from class: com.itsrin.iosexp.graphics.GlassSwitch.3
            @Override // java.lang.Runnable
            public void run() {
                GlassSwitch.this.step();
            }
        };
        this.checked = z;
        this.pos = z ? 1.0f : EdgeBlur.EDGE_EXTRA_DP;
        this.on = i;
        this.off = i2;
        this.bg = i3;
        this.listener = onCheckedChangeListener;
        setLayerType(2, null);
    }

    private void commit(boolean z) {
        if (z == this.checked) {
            return;
        }
        this.checked = z;
        performHapticFeedback(4);
        try {
            CompoundButton.OnCheckedChangeListener onCheckedChangeListener = this.listener;
            if (onCheckedChangeListener != null) {
                onCheckedChangeListener.onCheckedChanged(null, this.checked);
            }
        } catch (Throwable unused) {
        }
    }

    private void disallow(boolean z) {
        for (ViewParent parent = getParent(); parent != null; parent = parent.getParent()) {
            parent.requestDisallowInterceptTouchEvent(z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawTrack(Canvas canvas, float f, float f2, float f3, float f4) {
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
        this.paint.setColor(mix(this.off, this.on, this.pos));
        this.trackBox.set(f, f2, f3, f4);
        float f5 = (f4 - f2) / 2.0f;
        canvas.drawRoundRect(this.trackBox, f5, f5, this.paint);
    }

    private void drawUnder(Canvas canvas, float f, float f2, float f3, float f4) {
        fillFloor(canvas);
        drawTrack(canvas, f, f2, f3, f4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillFloor(Canvas canvas) {
        if (this.bg == 0) {
            return;
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
        this.paint.setColor(this.bg);
        canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, getWidth(), getHeight(), this.paint);
    }

    private void kick() {
        removeCallbacks(this.frame);
        postOnAnimation(this.frame);
    }

    private static int mix(int i, int i2, float f) {
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, f));
        float f2 = 1.0f - fMax;
        return (Math.round((((i >>> 24) & 255) * f2) + (((i2 >>> 24) & 255) * fMax)) << 24) | (Math.round((((i >> 16) & 255) * f2) + (((i2 >> 16) & 255) * fMax)) << 16) | (Math.round((((i >> 8) & 255) * f2) + (((i2 >> 8) & 255) * fMax)) << 8) | Math.round(((i & 255) * f2) + ((i2 & 255) * fMax));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void step() {
        long jNanoTime = System.nanoTime();
        long j = this.lastFrame;
        float fMin = j == 0 ? 0.016666668f : Math.min(0.05f, (jNanoTime - j) / 1.0E9f);
        this.lastFrame = jNanoTime;
        boolean z = this.pressed;
        float f = 1.0f;
        float f2 = z ? 1.0f : 0.0f;
        float[] fArrSpring = GlassThumb.spring(this.pop, this.popV, f2, z, fMin);
        this.pop = fArrSpring[0];
        this.popV = fArrSpring[1];
        if (this.dragging) {
            f = this.dragPos;
        } else if (!this.checked) {
            f = 0.0f;
        }
        float f3 = this.posV;
        float f4 = this.pos;
        float f5 = f3 + ((((f - f4) * 520.0f) - (32.0f * f3)) * fMin);
        this.posV = f5;
        this.pos = f4 + (f5 * fMin);
        invalidate();
        if (Math.abs(f - this.pos) > 0.002f || Math.abs(this.posV) > 0.01f || Math.abs(f2 - this.pop) > 0.002f || Math.abs(this.popV) > 0.01f) {
            postOnAnimation(this.frame);
            return;
        }
        this.lastFrame = 0L;
        this.pos = f;
        this.pop = f2;
        this.popV = EdgeBlur.EDGE_EXTRA_DP;
        this.posV = EdgeBlur.EDGE_EXTRA_DP;
        invalidate();
    }

    private float trackH() {
        return Util.density() * 30.0f;
    }

    private float trackW() {
        return Util.density() * 62.0f;
    }

    public boolean isOn() {
        return this.checked;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.watch.attach();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        this.watch.detach();
        super.onDetachedFromWindow();
    }

    /* JADX WARN: Code duplicated, block: B:15:0x007f  */
    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float fDensity = Util.density();
        float fTrackW = trackW();
        float fTrackH = trackH();
        float width = (getWidth() - fTrackW) / 2.0f;
        float height = (getHeight() - fTrackH) / 2.0f;
        float f = width + fTrackW;
        float f2 = height + fTrackH;
        boolean z = canvas.isHardwareAccelerated() && GlassThumb.supported();
        if (z) {
            if (this.under == null) {
                this.under = new RenderNode("switchUnder");
            }
            this.under.setPosition(0, 0, getWidth(), getHeight());
            float[] fArr = this.trackRect;
            fArr[0] = width;
            fArr[1] = height;
            fArr[2] = f;
            fArr[3] = f2;
            if (GlassBackdrop.record(this, this.under, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, getWidth(), getHeight(), this.floorPainter, this.trackPainter)) {
                canvas.drawRenderNode(this.under);
            } else {
                drawUnder(canvas, width, height, f, f2);
            }
        } else {
            drawUnder(canvas, width, height, f, f2);
        }
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.2f, this.pop));
        float f3 = fDensity * 2.0f;
        float f4 = (((12.0f * fMax) + 38.0f) * fDensity) / 2.0f;
        float f5 = width + f3 + f4;
        float f6 = f5 + ((((f - f3) - f4) - f5) * this.pos);
        float f7 = (height + f2) / 2.0f;
        float f8 = (((8.0f * fMax) + 26.0f) * fDensity) / 2.0f;
        this.rect.set(f6 - f4, f7 - f8, f6 + f4, f7 + f8);
        if (z) {
            if (this.glass.draw(canvas, this.under, this.rect.left, this.rect.top, this.rect.right, this.rect.bottom, Math.max(EdgeBlur.EDGE_EXTRA_DP, 1.0f - (fMax * 1.6f)), f8)) {
                return;
            }
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShadowLayer(7.0f * fDensity, EdgeBlur.EDGE_EXTRA_DP, f3, 1140850688);
        this.paint.setColor(-1);
        canvas.drawRoundRect(this.rect, f8, f8, this.paint);
        this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(((int) trackW()) + Util.dp(4.0d), ((int) trackH()) + Util.dp(14.0d));
    }

    /* JADX WARN: Code restructure failed: missing block: B:31:0x0082, code lost:
    
        r7 = true;
     */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public boolean onTouchEvent(android.view.MotionEvent r7) {
        /*
            r6 = this;
            float r0 = com.itsrin.iosexp.utils.Util.density()
            int r1 = r7.getActionMasked()
            r2 = 0
            r3 = 1
            if (r1 == 0) goto L93
            r4 = 3
            if (r1 == r3) goto L66
            r5 = 2
            if (r1 == r5) goto L15
            if (r1 == r4) goto L66
            return r3
        L15:
            boolean r1 = r6.dragging
            r2 = 1082130432(0x40800000, float:4.0)
            if (r1 != 0) goto L2e
            float r1 = r7.getX()
            float r4 = r6.downX
            float r1 = r1 - r4
            float r1 = java.lang.Math.abs(r1)
            float r4 = r0 * r2
            int r1 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r1 <= 0) goto L2e
            r6.dragging = r3
        L2e:
            boolean r1 = r6.dragging
            if (r1 == 0) goto L65
            float r1 = r6.trackW()
            float r2 = r2 * r0
            float r1 = r1 - r2
            r2 = 1108869120(0x42180000, float:38.0)
            float r0 = r0 * r2
            float r1 = r1 - r0
            float r0 = r6.pos
            float r2 = r7.getX()
            float r4 = r6.downX
            float r2 = r2 - r4
            r4 = 1065353216(0x3f800000, float:1.0)
            float r1 = java.lang.Math.max(r4, r1)
            float r2 = r2 / r1
            float r0 = r0 + r2
            float r0 = java.lang.Math.min(r4, r0)
            r1 = 0
            float r0 = java.lang.Math.max(r1, r0)
            r6.dragPos = r0
            float r7 = r7.getX()
            r6.downX = r7
            float r7 = r6.dragPos
            r6.pos = r7
            r6.kick()
        L65:
            return r3
        L66:
            int r7 = r7.getActionMasked()
            if (r7 != r4) goto L6e
            r7 = r3
            goto L6f
        L6e:
            r7 = r2
        L6f:
            if (r7 != 0) goto L88
            boolean r7 = r6.dragging
            if (r7 == 0) goto L7e
            float r7 = r6.dragPos
            r0 = 1056964608(0x3f000000, float:0.5)
            int r7 = (r7 > r0 ? 1 : (r7 == r0 ? 0 : -1))
            if (r7 <= 0) goto L84
            goto L82
        L7e:
            boolean r7 = r6.checked
            if (r7 != 0) goto L84
        L82:
            r7 = r3
            goto L85
        L84:
            r7 = r2
        L85:
            r6.commit(r7)
        L88:
            r6.pressed = r2
            r6.dragging = r2
            r6.disallow(r2)
        L8f:
            r6.kick()
            return r3
        L93:
            r6.disallow(r3)
            r6.pressed = r3
            r6.dragging = r2
            float r7 = r7.getX()
            r6.downX = r7
            float r7 = r6.pos
            r6.dragPos = r7
            goto L8f
        */
        throw new UnsupportedOperationException("Method not decompiled: com.itsrin.iosexp.graphics.GlassSwitch.onTouchEvent(android.view.MotionEvent):boolean");
    }

    public void toggle() {
        commit(!this.checked);
        kick();
    }
}
