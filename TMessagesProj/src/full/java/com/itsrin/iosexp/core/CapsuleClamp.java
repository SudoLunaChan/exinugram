package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class CapsuleClamp {
    private CapsuleClamp() {
    }

    public static double afterLeave(double d, double d2) {
        return d - d2;
    }

    public static boolean applies(boolean z) {
        return !z;
    }

    public static boolean menuReserveApplies(boolean z) {
        return !z;
    }

    public static double[] sides(double d, double d2, double d3, double d4, double d5) {
        if (d2 > d4) {
            d2 = d4;
        }
        if (d < d3) {
            d = d3;
        }
        double d6 = d5 + d;
        if (d2 < d6) {
            d2 = d6;
        }
        return new double[]{d, d2};
    }
}
