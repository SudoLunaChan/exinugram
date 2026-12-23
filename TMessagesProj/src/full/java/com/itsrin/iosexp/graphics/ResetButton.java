package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ResetButton extends View {
    private static final float HEAD_BACK_DP = 0.8f;
    private static final float HEAD_HALF_DP = 2.3f;
    private static final float HEAD_LEN_DP = 3.3f;
    private static final float JOIN_DEG = 4.0f;
    private static final float RING_DP = 7.0f;
    private static final float STROKE_DP = 1.6f;
    private final Runnable action;
    private boolean active;
    private boolean down;
    private final Path head;
    private final int ink;
    private final RectF oval;
    private final Paint paint;
    private final Path ring;
    private int state;

    public ResetButton(Context context, int i, Runnable runnable) {
        super(context);
        this.paint = new Paint(1);
        this.ring = new Path();
        this.head = new Path();
        this.oval = new RectF();
        this.state = -1;
        this.ink = i;
        this.action = runnable;
        setActive(false);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float fDensity = Util.density();
        float width = getWidth() / 2.0f;
        float height = getHeight() / 2.0f;
        float fMin = (Math.min(getWidth(), getHeight()) / 2.0f) - (1.0f * fDensity);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(((this.down ? 48 : 28) << 24) | (this.ink & 16777215));
        canvas.drawCircle(width, height, fMin, this.paint);
        float f = 7.0f * fDensity;
        float f2 = STROKE_DP * fDensity;
        float f3 = HEAD_LEN_DP * fDensity;
        float f4 = HEAD_HALF_DP * fDensity;
        float f5 = -f;
        this.oval.set(f5, f5, f, f);
        this.ring.reset();
        this.ring.arcTo(this.oval, 184.0f, -266.0f, true);
        double radians = Math.toRadians(-90.0d);
        float fSin = (float) Math.sin(radians);
        float f6 = (float) (-Math.cos(radians));
        float fCos = (float) Math.cos(radians);
        float fSin2 = (float) Math.sin(radians);
        float fCos2 = ((float) Math.cos(radians)) * f;
        float fSin3 = ((float) Math.sin(radians)) * f;
        float f7 = fDensity * HEAD_BACK_DP;
        this.head.reset();
        this.head.moveTo((fSin * f3) + fCos2, (f3 * f6) + fSin3);
        float f8 = fCos2 - (fSin * f7);
        float f9 = fCos * f4;
        float f10 = fSin3 - (f6 * f7);
        float f11 = fSin2 * f4;
        this.head.lineTo(f8 + f9, f10 + f11);
        this.head.lineTo(f8 - f9, f10 - f11);
        this.head.close();
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, (f4 - (f2 / 2.0f)) / 2.0f);
        canvas.save();
        try {
            canvas.translate(width, height + fMax);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(f2);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setColor(this.ink);
            canvas.drawPath(this.ring, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(this.head, this.paint);
            canvas.restore();
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setStrokeCap(Paint.Cap.BUTT);
        } catch (Throwable thp1) {
            canvas.restore();
            throw thp1;
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(Util.dp(34.0d), Util.dp(34.0d));
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (!this.active) {
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 0) {
            if (actionMasked != 1) {
                if (actionMasked != 3) {
                    return true;
                }
            } else if (this.down && motionEvent.getX() >= EdgeBlur.EDGE_EXTRA_DP && motionEvent.getX() <= getWidth() && motionEvent.getY() >= EdgeBlur.EDGE_EXTRA_DP && motionEvent.getY() <= getHeight()) {
                performHapticFeedback(4);
                try {
                    this.action.run();
                } catch (Throwable unused) {
                }
            }
            this.down = false;
        } else {
            this.down = true;
        }
        invalidate();
        return true;
    }

    public void setActive(boolean z) {
        if ((this.state != 0) == z) {
            return;
        }
        this.state = z ? 1 : 0;
        this.active = z;
        setAlpha(z ? 1.0f : 0.35f);
        invalidate();
    }
}
