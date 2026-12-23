package com.itsrin.iosexp.utils;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderMath {
    private HeaderMath() {
    }

    public static double accelDecel(double d) {
        return (Math.cos((d + 1.0d) * 3.141592653589793d) / 2.0d) + 0.5d;
    }

    public static double actionPillGrowth(double d) {
        return smoothstep(d * 1.6d);
    }

    public static double avatarSearchAlpha(double d, double d2) {
        return clamp01(1.0d - (d / d2));
    }

    public static int blendArgb(int i, int i2, double d) {
        int iRint = 0;
        for (int i3 = 24; i3 >= 0; i3 -= 8) {
            iRint |= (((int) Math.rint((((double) ((i >>> i3) & 255)) * (1.0d - d)) + (((double) ((i2 >>> i3) & 255)) * d))) & 255) << i3;
        }
        return iRint;
    }

    public static double clamp01(double d) {
        double d2 = 0.0d;
        if (d >= 0.0d) {
            d2 = 1.0d;
            if (d <= 1.0d) {
                return d;
            }
        }
        return d2;
    }

    public static double decelerate(double d) {
        return 1.0d - Math.pow(1.0d - d, 3.2d);
    }

    public static double easeOut(double d, int i) {
        if (d >= 1.0d) {
            return 1.0d;
        }
        if (d <= 0.0d) {
            return 0.0d;
        }
        return 1.0d - Math.pow(1.0d - d, i);
    }

    public static double ellipsisWave(double d) {
        if (d <= 0.0d) {
            return 0.0d;
        }
        if (d < 0.14d) {
            return 1.0d - Math.pow(1.0d - (d / 0.14d), 3.0d);
        }
        double d2 = d - 0.14d;
        double dSqrt = Math.sqrt(0.91d);
        double d3 = 23.0d * dSqrt * d2;
        return Math.exp(d2 * (-6.8999999999999995d)) * (Math.cos(d3) + ((0.3d / dSqrt) * Math.sin(d3)));
    }

    public static double headerFadeInSelection(double d) {
        return clamp01(1.0d - (d * 2.5d));
    }

    public static double luminance(int i) {
        return (((double) ((i >> 16) & 255)) * 0.299d) + (((double) ((i >> 8) & 255)) * 0.587d) + (((double) (i & 255)) * 0.114d);
    }

    public static double rubber(double d, double d2) {
        return d2 * Math.tanh(d / (1.6d * d2));
    }

    public static int savedMenuWidth(int i, int i2, int i3, int i4) {
        int i5 = i > 0 ? i - i2 : 0;
        if (i5 > 0) {
            i5 += i3;
        }
        return Math.max(i5, i4);
    }

    public static double smoothstep(double d) {
        double dClamp01 = clamp01(d);
        return dClamp01 * dClamp01 * (3.0d - (dClamp01 * 2.0d));
    }

    public static double spring(double d, double d2, double d3) {
        if (d <= 0.0d) {
            return 0.0d;
        }
        double d4 = 6.283185307179586d / d2;
        double d5 = 1.0d - d3;
        if (d5 >= 0.999d) {
            return 1.0d - (((d4 * d) + 1.0d) * Math.exp((-d4) * d));
        }
        double dSqrt = Math.sqrt(1.0d - (d5 * d5)) * d4;
        double dExp = Math.exp((-d5) * d4 * d);
        double d6 = d * dSqrt;
        return 1.0d - (dExp * (Math.cos(d6) + (((d5 * d4) / dSqrt) * Math.sin(d6))));
    }

    public static double window(double d, double d2, double d3) {
        if (d3 <= 0.0d) {
            return 1.0d;
        }
        return clamp01((d - d2) / d3);
    }

    public static int withAlpha(int i, int i2) {
        return (i & 16777215) | ((i2 & 255) << 24);
    }
}
