package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.widget.SeekBar;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GlassSlider extends View {
    private int accent;
    private int bg;
    private final int count;
    private boolean dragging;
    private float drawnX;
    private final GlassBackdrop.Painter floorPainter;
    private final Runnable frame;
    private final GlassThumb glass;
    private long lastFrame;
    private final SeekBar.OnSeekBarChangeListener listener;
    private final Paint paint;
    private float pop;
    private float popV;
    private boolean pressed;
    private int progress;
    private final RectF rect;
    private float targetX;
    private final float[] trackAt;
    private final RectF trackBox;
    private int trackOff;
    private final GlassBackdrop.Painter trackPainter;
    private RenderNode under;
    private final GlassBackdrop.Watch watch;

    public GlassSlider(Context context, int i, int i2, int i3, int i4, int i5, SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        super(context);
        this.paint = new Paint(1);
        this.rect = new RectF();
        this.trackBox = new RectF();
        this.accent = -13397780;
        this.trackOff = 864059520;
        this.drawnX = -1.0f;
        this.glass = new GlassThumb();
        this.watch = new GlassBackdrop.Watch(this);
        this.trackAt = new float[3];
        this.floorPainter = new GlassBackdrop.Painter() { // from class: com.itsrin.iosexp.graphics.GlassSlider.1
            @Override // com.itsrin.iosexp.graphics.GlassBackdrop.Painter
            public void draw(Canvas canvas) {
                GlassSlider.this.fillFloor(canvas);
            }
        };
        this.trackPainter = new GlassBackdrop.Painter() { // from class: com.itsrin.iosexp.graphics.GlassSlider.2
            @Override // com.itsrin.iosexp.graphics.GlassBackdrop.Painter
            public void draw(Canvas canvas) {
                GlassSlider glassSlider = GlassSlider.this;
                glassSlider.drawTrack(canvas, glassSlider.trackAt[1], GlassSlider.this.trackAt[0], GlassSlider.this.trackAt[2]);
            }
        };
        this.frame = new Runnable() { // from class: com.itsrin.iosexp.graphics.GlassSlider.3
            @Override // java.lang.Runnable
            public void run() {
                GlassSlider.this.step();
            }
        };
        this.bg = i5;
        int iMax = Math.max(1, i);
        this.count = iMax;
        this.progress = Math.max(0, Math.min(iMax, i2));
        this.accent = i3;
        this.trackOff = i4;
        this.listener = onSeekBarChangeListener;
        setLayerType(2, null);
    }

    private void disallow(boolean z) {
        for (ViewParent parent = getParent(); parent != null; parent = parent.getParent()) {
            parent.requestDisallowInterceptTouchEvent(z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawTrack(Canvas canvas, float f, float f2, float f3) {
        float fPad = pad();
        float width = getWidth() - pad();
        float fMax = ((Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, this.pop)) * 2.0f) + 6.0f) * f3;
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
        this.paint.setColor(this.trackOff);
        float f4 = fMax / 2.0f;
        float f5 = f - f4;
        float f6 = f + f4;
        this.trackBox.set(fPad, f5, width, f6);
        canvas.drawRoundRect(this.trackBox, f4, f4, this.paint);
        this.paint.setColor(this.accent);
        this.trackBox.set(fPad, f5, Math.max(fPad, f2), f6);
        canvas.drawRoundRect(this.trackBox, f4, f4, this.paint);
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

    private void moveTo(float f) {
        this.targetX = Math.max(pad(), Math.min(getWidth() - pad(), f));
        int iProgressAt = progressAt(f);
        if (iProgressAt != this.progress) {
            this.progress = iProgressAt;
            performHapticFeedback(4);
            try {
                SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = this.listener;
                if (onSeekBarChangeListener != null) {
                    onSeekBarChangeListener.onProgressChanged(null, this.progress, true);
                }
            } catch (Throwable unused) {
            }
        }
        kick();
    }

    private float pad() {
        return Util.dp(22.0d);
    }

    private int progressAt(float f) {
        float fPad = pad();
        float width = getWidth() - pad();
        int i = this.count;
        return Math.max(0, Math.min(i, Math.round(((f - fPad) / (width - fPad)) * i)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void step() {
        long jNanoTime = System.nanoTime();
        long j = this.lastFrame;
        float fMin = j == 0 ? 0.016666668f : Math.min(0.05f, (jNanoTime - j) / 1.0E9f);
        this.lastFrame = jNanoTime;
        boolean z = this.pressed;
        float f = z ? 1.0f : 0.0f;
        float[] fArrSpring = GlassThumb.spring(this.pop, this.popV, f, z, fMin);
        this.pop = fArrSpring[0];
        this.popV = fArrSpring[1];
        float f2 = this.drawnX;
        this.drawnX = f2 + ((this.targetX - f2) * Math.min(1.0f, fMin * 30.0f));
        invalidate();
        if (Math.abs(this.targetX - this.drawnX) > 0.2f || Math.abs(this.pop - f) > 0.002f || Math.abs(this.popV) > 0.01f) {
            postOnAnimation(this.frame);
            return;
        }
        this.lastFrame = 0L;
        this.pop = f;
        this.popV = EdgeBlur.EDGE_EXTRA_DP;
        this.drawnX = this.targetX;
        invalidate();
    }

    private float xFor(int i) {
        float fPad = pad();
        return fPad + ((((getWidth() - pad()) - fPad) * i) / this.count);
    }

    public int getProgressValue() {
        return this.progress;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.watch.attach();
        float fXFor = xFor(this.progress);
        this.targetX = fXFor;
        this.drawnX = fXFor;
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        this.watch.detach();
        super.onDetachedFromWindow();
    }

    /* JADX WARN: Code duplicated, block: B:21:0x00e4  */
    /* JADX WARN: Code duplicated, block: B:23:0x0119 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:24:0x011a  */
    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f;
        float f2;
        float fDensity = Util.density();
        float height = getHeight() / 2.0f;
        float fXFor = this.drawnX;
        if (fXFor < EdgeBlur.EDGE_EXTRA_DP) {
            fXFor = xFor(this.progress);
        }
        float f3 = fXFor;
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.2f, this.pop));
        float fMax2 = Math.max((-16.0f) * fDensity, Math.min(16.0f * fDensity, (this.targetX - this.drawnX) * 0.9f));
        float fAbs = (((22.0f * fMax) + 38.0f) * fDensity) + Math.abs(fMax2);
        float fMin = ((14.0f * fMax) + 24.0f) * fDensity * (1.0f - Math.min(0.12f, Math.abs(fMax2) / (140.0f * fDensity)));
        float f4 = (fMax2 / 2.0f) + f3;
        float f5 = fAbs / 2.0f;
        float f6 = fMin / 2.0f;
        this.rect.set(f4 - f5, height - f6, f4 + f5, height + f6);
        boolean z = canvas.isHardwareAccelerated() && GlassThumb.supported();
        if (z) {
            if (this.under == null) {
                this.under = new RenderNode("sliderUnder");
            }
            this.under.setPosition(0, 0, getWidth(), getHeight());
            float[] fArr = this.trackAt;
            fArr[0] = f3;
            fArr[1] = height;
            fArr[2] = fDensity;
            f = f6;
            if (GlassBackdrop.record(this, this.under, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, getWidth(), getHeight(), this.floorPainter, this.trackPainter)) {
                canvas.drawRenderNode(this.under);
            }
            if (z) {
                f2 = EdgeBlur.EDGE_EXTRA_DP;
                if (this.glass.draw(canvas, this.under, this.rect.left, this.rect.top, this.rect.right, this.rect.bottom, Math.max(EdgeBlur.EDGE_EXTRA_DP, 1.0f - (fMax * 1.6f)), (this.rect.bottom - this.rect.top) / 2.0f)) {
                    return;
                }
            } else {
                f2 = EdgeBlur.EDGE_EXTRA_DP;
            }
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShadowLayer(fDensity * 9.0f, f2, fDensity * 2.0f, 1140850688);
            this.paint.setColor(-1);
            float f7 = f;
            canvas.drawRoundRect(this.rect, f7, f7, this.paint);
            this.paint.setShadowLayer(f2, f2, f2, 0);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(fDensity * 0.8f);
            this.paint.setColor(637534208);
            canvas.drawRoundRect(this.rect, f7, f7, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
        }
        f = f6;
        fillFloor(canvas);
        drawTrack(canvas, height, f3, fDensity);
        if (z) {
            f2 = EdgeBlur.EDGE_EXTRA_DP;
            if (this.glass.draw(canvas, this.under, this.rect.left, this.rect.top, this.rect.right, this.rect.bottom, Math.max(EdgeBlur.EDGE_EXTRA_DP, 1.0f - (fMax * 1.6f)), (this.rect.bottom - this.rect.top) / 2.0f)) {
                return;
            }
        } else {
            f2 = EdgeBlur.EDGE_EXTRA_DP;
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShadowLayer(fDensity * 9.0f, f2, fDensity * 2.0f, 1140850688);
        this.paint.setColor(-1);
        float f8 = f;
        canvas.drawRoundRect(this.rect, f8, f8, this.paint);
        this.paint.setShadowLayer(f2, f2, f2, 0);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(fDensity * 0.8f);
        this.paint.setColor(637534208);
        canvas.drawRoundRect(this.rect, f8, f8, this.paint);
        this.paint.setStyle(Paint.Style.FILL);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(View.MeasureSpec.getSize(i), Util.dp(46.0d));
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        float fXFor = xFor(this.progress);
        this.targetX = fXFor;
        this.drawnX = fXFor;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            disallow(true);
            this.pressed = true;
            this.dragging = true;
            try {
                SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = this.listener;
                if (onSeekBarChangeListener != null) {
                    onSeekBarChangeListener.onStartTrackingTouch(null);
                }
            } catch (Throwable unused) {
            }
            moveTo(motionEvent.getX());
            return true;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                if (this.dragging) {
                    moveTo(motionEvent.getX());
                }
                return true;
            }
            if (actionMasked != 3) {
                return true;
            }
        }
        if (this.dragging) {
            this.dragging = false;
            this.pressed = false;
            this.targetX = xFor(this.progress);
            disallow(false);
            try {
                SeekBar.OnSeekBarChangeListener onSeekBarChangeListener2 = this.listener;
                if (onSeekBarChangeListener2 != null) {
                    onSeekBarChangeListener2.onStopTrackingTouch(null);
                }
            } catch (Throwable unused2) {
            }
            kick();
        }
        return true;
    }

    public void setValue(int i) {
        int iMax = Math.max(0, Math.min(this.count, i));
        if (iMax == this.progress) {
            return;
        }
        this.progress = iMax;
        this.targetX = xFor(iMax);
        try {
            SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = this.listener;
            if (onSeekBarChangeListener != null) {
                onSeekBarChangeListener.onStartTrackingTouch(null);
                this.listener.onProgressChanged(null, this.progress, true);
                this.listener.onStopTrackingTouch(null);
            }
        } catch (Throwable unused) {
        }
        kick();
    }

    public void setValueQuiet(int i) {
        int iMax = Math.max(0, Math.min(this.count, i));
        this.progress = iMax;
        this.targetX = xFor(iMax);
        try {
            SeekBar.OnSeekBarChangeListener onSeekBarChangeListener = this.listener;
            if (onSeekBarChangeListener != null) {
                onSeekBarChangeListener.onProgressChanged(null, this.progress, false);
            }
        } catch (Throwable unused) {
        }
        kick();
    }
}
