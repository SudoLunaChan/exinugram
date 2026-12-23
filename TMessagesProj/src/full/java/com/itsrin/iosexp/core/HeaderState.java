package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public enum HeaderState {
    NORMAL,
    SELECTION,
    PEEK;

    public static final long PEEK_CLOSE_MS = 900;

    public static HeaderState of(boolean z, boolean z2, long j, long j2) {
        if (z) {
            return SELECTION;
        }
        return peekActive(z2, j, j2) ? PEEK : NORMAL;
    }

    public static boolean peekActive(boolean z, long j, long j2) {
        if (z) {
            return j2 == 0 || j - j2 >= 900;
        }
        return false;
    }
}
