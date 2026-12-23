package com.itsrin.iosexp.chat;

import android.animation.ValueAnimator;
import android.os.SystemClock;
import android.view.View;
import com.itsrin.iosexp.graphics.EdgeBlur;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Jelly {
    private static final long MAX_HOLD_MS = 25000;
    private static final float MAX_PULL_DP = 12.0f;
    private static final float PRESS_SCALE = 1.14f;
    public static final JellyState ST = new JellyState();

    private Jelly() {
    }

    private static boolean active() {
        JellyState jellyState = ST;
        return jellyState.pressed || Math.abs(jellyState.offX) > 0.15f || Math.abs(jellyState.offY) > 0.15f || Math.abs(jellyState.velX) > 1.2f || Math.abs(jellyState.velY) > 1.2f || Math.abs(jellyState.scale - 1.0f) > 0.002f || Math.abs(jellyState.scaleVel) > 0.015f || Math.abs(jellyState.stretch) > 0.004f;
    }

    private static void apply(View view) {
        JellyState jellyState = ST;
        float f = jellyState.stretch;
        float f2 = (0.17f * f) + 1.0f;
        float fMax = 1.0f / (Math.max(-0.2f, f * 0.105f) + 1.0f);
        float fCos = (float) Math.cos(jellyState.ang);
        float fSin = (float) Math.sin(jellyState.ang);
        float f3 = f2 - 1.0f;
        float f4 = fMax - 1.0f;
        view.setScaleX(jellyState.bx * jellyState.scale * ((f3 * fCos * fCos) + 1.0f + (f4 * fSin * fSin)));
        view.setScaleY(jellyState.by * jellyState.scale * ((f3 * fSin * fSin) + 1.0f + (f4 * fCos * fCos)));
        view.setTranslationX(jellyState.btx + jellyState.offX);
        view.setTranslationY(jellyState.bty + jellyState.offY);
    }

    public static void begin(View view, float f, float f2, float f3, float f4) {
        ProfilePress.jellyHaptic(view, f, f2);
        if (view == null) {
            return;
        }
        try {
            if (f2 > f) {
                JellyState jellyState = ST;
                if (jellyState.cur != view || !active()) {
                    reset(view);
                }
                jellyState.pressed = true;
                jellyState.tScale = PRESS_SCALE;
                jellyState.tY = EdgeBlur.EDGE_EXTRA_DP;
                jellyState.tX = EdgeBlur.EDGE_EXTRA_DP;
                jellyState.tStretch = EdgeBlur.EDGE_EXTRA_DP;
                long jUptimeMillis = SystemClock.uptimeMillis();
                jellyState.tPress = jUptimeMillis;
                if (jellyState.last == 0) {
                    jellyState.last = jUptimeMillis;
                    return;
                }
                return;
            }
            JellyState jellyState2 = ST;
            if (jellyState2.cur == view && jellyState2.pressed) {
                float f5 = view.getResources().getDisplayMetrics().density * 48.0f;
                jellyState2.pressed = false;
                jellyState2.tY = EdgeBlur.EDGE_EXTRA_DP;
                jellyState2.tX = EdgeBlur.EDGE_EXTRA_DP;
                jellyState2.tScale = 1.0f;
                jellyState2.tStretch = EdgeBlur.EDGE_EXTRA_DP;
                if (jellyState2.dragDist < f5) {
                    jellyState2.scaleVel += 1.45f;
                }
                if (jellyState2.last == 0) {
                    jellyState2.last = SystemClock.uptimeMillis();
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static void clear() {
        ST.cur = null;
    }

    public static void drag(View view, float f, float f2, float f3, float f4) {
        try {
            JellyState jellyState = ST;
            if (jellyState.cur == view && jellyState.pressed) {
                float f5 = view.getResources().getDisplayMetrics().density * 16.0f;
                float fHypot = (float) Math.hypot(f, f2);
                jellyState.dragDist = Math.max(jellyState.dragDist, fHypot);
                if (fHypot > 0.5f) {
                    float f6 = (1.0f - (1.0f / ((fHypot / (1.42f * f5)) + 1.0f))) * f5;
                    float f7 = f / fHypot;
                    jellyState.tX = f7 * f6;
                    float f8 = f2 / fHypot;
                    jellyState.tY = f8 * f6;
                    jellyState.ang = (float) Math.atan2(f8, f7);
                    jellyState.tStretch = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, f6 / f5));
                } else {
                    jellyState.tY = EdgeBlur.EDGE_EXTRA_DP;
                    jellyState.tX = EdgeBlur.EDGE_EXTRA_DP;
                    jellyState.tStretch = EdgeBlur.EDGE_EXTRA_DP;
                }
            } else {
                double d = ((double) view.getResources().getDisplayMetrics().density) * 10.0d;
                double d2 = 1.6d * d;
                view.setTranslationX((float) (((double) f3) + (Math.tanh(((double) f) / d2) * d)));
                view.setTranslationY((float) (((double) f4) + (d * Math.tanh(((double) f2) / d2))));
            }
        } catch (Throwable unused) {
        }
    }

    public static void frame(View view, ValueAnimator valueAnimator, boolean z) {
        try {
            try {
                JellyState jellyState = ST;
                if (jellyState.cur != view) {
                    if (z) {
                        valueAnimator.end();
                        return;
                    }
                    return;
                }
                long jUptimeMillis = SystemClock.uptimeMillis();
                if (jellyState.pressed && jUptimeMillis - jellyState.tPress > MAX_HOLD_MS) {
                    jellyState.pressed = false;
                    jellyState.tY = EdgeBlur.EDGE_EXTRA_DP;
                    jellyState.tX = EdgeBlur.EDGE_EXTRA_DP;
                    jellyState.tScale = 1.0f;
                    jellyState.tStretch = EdgeBlur.EDGE_EXTRA_DP;
                }
                if (!view.isAttachedToWindow()) {
                    jellyState.pressed = false;
                    reset(view);
                    if (z) {
                        valueAnimator.end();
                        return;
                    } else {
                        valueAnimator.cancel();
                        return;
                    }
                }
                step(jUptimeMillis);
                if (jellyState.pressed || active()) {
                    apply(view);
                    return;
                }
                float f = jellyState.bx;
                float f2 = jellyState.by;
                float f3 = jellyState.btx;
                float f4 = jellyState.bty;
                view.setScaleX(f);
                view.setScaleY(f2);
                view.setTranslationX(f3);
                view.setTranslationY(f4);
                jellyState.cur = null;
                if (z) {
                    valueAnimator.end();
                } else {
                    valueAnimator.cancel();
                }
            } catch (Throwable unused) {
                if (z) {
                    valueAnimator.end();
                } else {
                    valueAnimator.cancel();
                }
            }
        } catch (Throwable unused2) {
        }
    }

    private static void reset(View view) {
        JellyState jellyState = ST;
        jellyState.cur = view;
        jellyState.bx = view.getScaleX();
        jellyState.by = view.getScaleY();
        jellyState.btx = view.getTranslationX();
        jellyState.bty = view.getTranslationY();
        jellyState.velY = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.velX = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.offY = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.offX = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.scale = 1.0f;
        jellyState.scaleVel = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.tScale = 1.0f;
        jellyState.ang = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.tStretch = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.stretchVel = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.stretch = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.tY = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.tX = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.dragDist = EdgeBlur.EDGE_EXTRA_DP;
        jellyState.pressed = false;
        jellyState.last = 0L;
    }

    private static void step(long j) {
        JellyState jellyState = ST;
        long j2 = jellyState.last;
        if (j2 == 0) {
            jellyState.last = j;
            return;
        }
        long j3 = j - j2;
        if (j3 <= 0) {
            return;
        }
        jellyState.last = j;
        float fMin = Math.min(0.032f, j3 / 1000.0f) * 0.5f;
        for (int i = 0; i < 2; i++) {
            JellyState jellyState2 = ST;
            boolean z = jellyState2.pressed;
            float f = z ? 493.00003f : 340.0f;
            float f2 = z ? 24.025f : 15.5f;
            float f3 = jellyState2.velX;
            float f4 = jellyState2.tX;
            float f5 = jellyState2.offX;
            float f6 = f3 + ((((f4 - f5) * f) - (f3 * f2)) * fMin);
            jellyState2.velX = f6;
            float f7 = jellyState2.velY;
            float f8 = jellyState2.tY;
            float f9 = jellyState2.offY;
            float f10 = f7 + ((((f8 - f9) * f) - (f2 * f7)) * fMin);
            jellyState2.velY = f10;
            jellyState2.offX = f5 + (f6 * fMin);
            jellyState2.offY = f9 + (f10 * fMin);
            float f11 = jellyState2.scaleVel;
            float f12 = jellyState2.tScale;
            float f13 = jellyState2.scale;
            float f14 = f11 + ((((f12 - f13) * 420.0f) - (17.5f * f11)) * fMin);
            jellyState2.scaleVel = f14;
            jellyState2.scale = f13 + (f14 * fMin);
            float f15 = jellyState2.stretchVel;
            float f16 = jellyState2.tStretch;
            float f17 = jellyState2.stretch;
            float f18 = f15 + ((((f16 - f17) * 320.0f) - (16.0f * f15)) * fMin);
            jellyState2.stretchVel = f18;
            jellyState2.stretch = f17 + (f18 * fMin);
        }
        JellyState jellyState3 = ST;
        jellyState3.scale = Math.max(0.82f, Math.min(1.32f, jellyState3.scale));
        jellyState3.stretch = Math.max(-0.25f, Math.min(1.25f, jellyState3.stretch));
    }
}
