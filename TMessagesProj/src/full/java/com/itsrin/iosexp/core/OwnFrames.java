package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class OwnFrames {
    private OwnFrames() {
    }

    public static boolean contains(Throwable th, String str) {
        for (int i = 0; th != null && i < 12; i++) {
            StackTraceElement[] stackTrace = th.getStackTrace();
            if (stackTrace != null) {
                for (StackTraceElement stackTraceElement : stackTrace) {
                    String className = stackTraceElement.getClassName();
                    if (className != null && className.startsWith(str)) {
                        return true;
                    }
                }
            }
            th = th.getCause();
        }
        return false;
    }
}
