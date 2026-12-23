package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ListSpring {
    public static final float DAMPING = 47.118f;
    public static final float MASS = 1.0f;
    public static final float MAX_STEP = 0.004166667f;
    public static final float STIFFNESS = 555.027f;

    private ListSpring() {
    }

    public static boolean critical() {
        return Math.abs(47.118f - (((float) Math.sqrt(555.0269775390625d)) * 2.0f)) < 0.5f;
    }

    public static boolean settled(float f, float f2, float f3) {
        return Math.abs(f3 - f) < 0.5f && Math.abs(f2) < 8.0f;
    }

    public static void step(float[] fArr, float f, float f2) {
        int iMax = Math.max(1, (int) Math.ceil(f2 / 0.004166667f));
        float f3 = f2 / iMax;
        float f4 = fArr[0];
        float f5 = fArr[1];
        for (int i = 0; i < iMax; i++) {
            f5 += ((((f - f4) * 555.027f) - (47.118f * f5)) / 1.0f) * f3;
            f4 += f5 * f3;
        }
        fArr[0] = f4;
        fArr[1] = f5;
    }
}
