package com.itsrin.iosexp.core;

import com.itsrin.iosexp.graphics.EdgeBlur;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class QualityTier {
    public static final int AUTO_WINDOW = 120;
    public static final int HIGH = 2;
    public static final int LOW = 0;
    public static final int MEDIUM = 1;
    public static final int PREF_AUTO = 3;
    public static final int PREF_LOW = 2;
    public static final int PREF_MEDIUM = 1;
    public static final int PREF_NORMAL = 0;
    public static final double SLOW_MS = 25.0d;
    public static final double SLOW_SHARE = 0.3d;
    public static volatile int autoDrop;
    public static volatile int pref;

    private QualityTier() {
    }

    public static boolean auto() {
        return pref == 3;
    }

    public static float blur() {
        return level() <= 0 ? 0.6f : 1.0f;
    }

    public static float dispersion() {
        if (level() >= 2) {
            return 1.0f;
        }
        return EdgeBlur.EDGE_EXTRA_DP;
    }

    public static int level() {
        return levelFor(pref, autoDrop);
    }

    public static int levelFor(int i, int i2) {
        int i3 = 1;
        if (i != 1) {
            i3 = 0;
            if (i != 2) {
                if (i != 3) {
                    return 2;
                }
                return Math.max(0, 2 - Math.max(0, Math.min(2, i2)));
            }
        }
        return i3;
    }

    public static float lite() {
        if (level() <= 0) {
            return 1.0f;
        }
        return EdgeBlur.EDGE_EXTRA_DP;
    }

    public static boolean needsMeasuring(int i) {
        return i == 3;
    }

    public static int nextDrop(int i, int i2, int i3) {
        return (i2 >= 120 && ((double) i3) > ((double) i2) * 0.3d && i < 2) ? i + 1 : i;
    }

    public static int recordDivisor() {
        return level() <= 0 ? 2 : 1;
    }

    public static float refraction() {
        int iLevel = level();
        if (iLevel >= 2) {
            return 1.0f;
        }
        if (iLevel == 1) {
            return 0.75f;
        }
        return EdgeBlur.EDGE_EXTRA_DP;
    }

    public static float rim() {
        if (level() <= 0) {
            return EdgeBlur.EDGE_EXTRA_DP;
        }
        return 1.0f;
    }

    public static boolean setPref(int i) {
        int iLevel = level();
        int iMax = Math.max(0, Math.min(3, i));
        if (iMax != pref) {
            autoDrop = 0;
        }
        pref = iMax;
        return level() != iLevel;
    }
}
