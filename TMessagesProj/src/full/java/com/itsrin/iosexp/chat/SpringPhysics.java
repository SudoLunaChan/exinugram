package com.itsrin.iosexp.chat;

import android.content.res.Resources;
import android.os.SystemClock;
import com.itsrin.iosexp.graphics.EdgeBlur;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class SpringPhysics {
    private static float cachedDensity;

    public static final class Spring2D {
        public float maxPullPx;
        public float pressScale;
        public float offsetX = EdgeBlur.EDGE_EXTRA_DP;
        public float offsetY = EdgeBlur.EDGE_EXTRA_DP;
        private float velX = EdgeBlur.EDGE_EXTRA_DP;
        private float velY = EdgeBlur.EDGE_EXTRA_DP;
        private float targetX = EdgeBlur.EDGE_EXTRA_DP;
        private float targetY = EdgeBlur.EDGE_EXTRA_DP;
        public float scale = 1.0f;
        private float scaleVel = EdgeBlur.EDGE_EXTRA_DP;
        private float targetScale = 1.0f;
        public float stretchAmount = EdgeBlur.EDGE_EXTRA_DP;
        private float stretchVel = EdgeBlur.EDGE_EXTRA_DP;
        private float targetStretch = EdgeBlur.EDGE_EXTRA_DP;
        public float dragAngleRad = EdgeBlur.EDGE_EXTRA_DP;
        public float pressAmount = EdgeBlur.EDGE_EXTRA_DP;
        private float targetPress = EdgeBlur.EDGE_EXTRA_DP;
        public float touchNormX = -0.35f;
        public float touchNormY = -0.35f;
        public boolean isPressed = false;
        private long lastStepMs = 0;
        private final float posStiffness = 340.0f;
        private final float posDamping = 15.5f;
        private final float scaleStiffness = 420.0f;
        private final float scaleDamping = 17.5f;

        public Spring2D(float f, float f2) {
            this.maxPullPx = SpringPhysics.dpf(f);
            this.pressScale = f2;
        }

        private void updateTouchNorm(float f, float f2, float f3, float f4, float f5) {
            float fMax = Math.max(SpringPhysics.dpf(16.0f), f5);
            this.touchNormX = Math.max(-1.0f, Math.min(1.0f, (f - f3) / fMax));
            this.touchNormY = Math.max(-1.0f, Math.min(1.0f, (f2 - f4) / fMax));
        }

        public void drag(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
            if (this.isPressed) {
                float fDpf = this.maxPullPx;
                if (fDpf <= EdgeBlur.EDGE_EXTRA_DP) {
                    fDpf = SpringPhysics.dpf(15.0f);
                }
                float fHypot = (float) Math.hypot(f, f2);
                if (fHypot > 0.5f) {
                    float fRubberband = SpringPhysics.rubberband(fHypot, fDpf);
                    float f8 = f / fHypot;
                    float f9 = f2 / fHypot;
                    this.targetX = f8 * fRubberband;
                    this.targetY = f9 * fRubberband;
                    this.dragAngleRad = (float) Math.atan2(f9, f8);
                    this.targetStretch = SpringPhysics.clamp01(fRubberband / fDpf);
                } else {
                    this.targetX = EdgeBlur.EDGE_EXTRA_DP;
                    this.targetY = EdgeBlur.EDGE_EXTRA_DP;
                    this.targetStretch = EdgeBlur.EDGE_EXTRA_DP;
                }
                updateTouchNorm(f3, f4, f5, f6, f7);
            }
        }

        public float getStretchX(float f) {
            return (this.stretchAmount * 0.17f * f) + 1.0f;
        }

        public float getStretchY(float f) {
            return 1.0f / (Math.max(-0.2f, (this.stretchAmount * 0.105f) * f) + 1.0f);
        }

        public boolean isActive() {
            return this.isPressed || Math.abs(this.offsetX) > 0.15f || Math.abs(this.offsetY) > 0.15f || Math.abs(this.velX) > 1.2f || Math.abs(this.velY) > 1.2f || Math.abs(this.scale - 1.0f) > 0.002f || Math.abs(this.scaleVel) > 0.015f || Math.abs(this.stretchAmount) > 0.004f || this.pressAmount > 0.01f;
        }

        public void press(float f, float f2, float f3, float f4, float f5) {
            this.isPressed = true;
            this.targetScale = this.pressScale;
            this.targetPress = 1.0f;
            this.targetX = EdgeBlur.EDGE_EXTRA_DP;
            this.targetY = EdgeBlur.EDGE_EXTRA_DP;
            this.targetStretch = EdgeBlur.EDGE_EXTRA_DP;
            updateTouchNorm(f, f2, f3, f4, f5);
            if (this.lastStepMs == 0) {
                this.lastStepMs = SystemClock.uptimeMillis();
            }
        }

        public void release(boolean z) {
            this.isPressed = false;
            this.targetX = EdgeBlur.EDGE_EXTRA_DP;
            this.targetY = EdgeBlur.EDGE_EXTRA_DP;
            this.targetScale = 1.0f;
            this.targetStretch = EdgeBlur.EDGE_EXTRA_DP;
            this.targetPress = EdgeBlur.EDGE_EXTRA_DP;
            if (z) {
                this.scaleVel += 1.45f;
            }
        }

        public boolean step() {
            long jUptimeMillis = SystemClock.uptimeMillis();
            long j = this.lastStepMs;
            if (j == 0) {
                this.lastStepMs = jUptimeMillis;
                return this.isPressed;
            }
            long j2 = jUptimeMillis - j;
            if (j2 <= 0) {
                return isActive();
            }
            this.lastStepMs = jUptimeMillis;
            float fMin = Math.min(0.032f, j2 / 1000.0f);
            float f = 0.5f * fMin;
            for (int i = 0; i < 2; i++) {
                boolean z = this.isPressed;
                float f2 = this.posStiffness;
                if (z) {
                    f2 *= 1.45f;
                }
                float f3 = z ? this.posDamping * 1.55f : this.posDamping;
                float f4 = this.velX;
                float f5 = this.targetX;
                float f6 = this.offsetX;
                float f7 = f4 + ((((f5 - f6) * f2) - (f4 * f3)) * f);
                this.velX = f7;
                float f8 = this.velY;
                float f9 = this.targetY;
                float f10 = this.offsetY;
                float f11 = f8 + ((((f9 - f10) * f2) - (f3 * f8)) * f);
                this.velY = f11;
                this.offsetX = f6 + (f7 * f);
                this.offsetY = f10 + (f11 * f);
                float f12 = this.scaleVel;
                float f13 = this.targetScale;
                float f14 = this.scale;
                float f15 = f12 + ((((f13 - f14) * this.scaleStiffness) - (this.scaleDamping * f12)) * f);
                this.scaleVel = f15;
                this.scale = f14 + (f15 * f);
                float f16 = this.stretchVel;
                float f17 = this.targetStretch;
                float f18 = this.stretchAmount;
                float f19 = f16 + ((((f17 - f18) * 320.0f) - (16.0f * f16)) * f);
                this.stretchVel = f19;
                this.stretchAmount = f18 + (f19 * f);
            }
            float f20 = this.pressAmount;
            this.pressAmount = f20 + ((this.targetPress - f20) * Math.min(1.0f, fMin * 14.0f));
            if (this.scale < 0.82f) {
                this.scale = 0.82f;
            }
            if (this.scale > 1.32f) {
                this.scale = 1.32f;
            }
            if (this.stretchAmount < -0.25f) {
                this.stretchAmount = -0.25f;
            }
            if (this.stretchAmount > 1.25f) {
                this.stretchAmount = 1.25f;
            }
            if (this.isPressed || isActive()) {
                return true;
            }
            this.velY = EdgeBlur.EDGE_EXTRA_DP;
            this.velX = EdgeBlur.EDGE_EXTRA_DP;
            this.offsetY = EdgeBlur.EDGE_EXTRA_DP;
            this.offsetX = EdgeBlur.EDGE_EXTRA_DP;
            this.scale = 1.0f;
            this.scaleVel = EdgeBlur.EDGE_EXTRA_DP;
            this.stretchVel = EdgeBlur.EDGE_EXTRA_DP;
            this.stretchAmount = EdgeBlur.EDGE_EXTRA_DP;
            this.pressAmount = EdgeBlur.EDGE_EXTRA_DP;
            this.lastStepMs = 0L;
            return false;
        }
    }

    public static float clamp01(float f) {
        if (f < EdgeBlur.EDGE_EXTRA_DP) {
            return EdgeBlur.EDGE_EXTRA_DP;
        }
        if (f > 1.0f) {
            return 1.0f;
        }
        return f;
    }

    public static float density() {
        float f = cachedDensity;
        if (f > EdgeBlur.EDGE_EXTRA_DP) {
            return f;
        }
        try {
            cachedDensity = Resources.getSystem().getDisplayMetrics().density;
        } catch (Throwable unused) {
            cachedDensity = 2.75f;
        }
        return cachedDensity;
    }

    public static float dpf(float f) {
        return f * density();
    }

    public static float rubberband(float f, float f2) {
        if (f2 <= 0.001f || f == EdgeBlur.EDGE_EXTRA_DP) {
            return EdgeBlur.EDGE_EXTRA_DP;
        }
        return f2 * (1.0f - (1.0f / ((Math.abs(f) / (1.42f * f2)) + 1.0f))) * (f < EdgeBlur.EDGE_EXTRA_DP ? -1.0f : 1.0f);
    }
}
