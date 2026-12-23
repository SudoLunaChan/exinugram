package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Lifecycle {
    private static final Object LOCK = new Object();
    private static volatile int gen;

    private Lifecycle() {
    }

    public static int begin() {
        int i;
        synchronized (LOCK) {
            try {
                i = gen + 1;
                gen = i;
            } catch (Throwable thp1) {
                throw thp1;
            }
        }
        return i;
    }

    public static int current() {
        return gen;
    }

    public static int end() {
        int i;
        synchronized (LOCK) {
            try {
                i = gen + 1;
                gen = i;
            } catch (Throwable thp2) {
                throw thp2;
            }
        }
        return i;
    }

    public static Runnable guard(final Runnable runnable) {
        final int i = gen;
        return new Runnable() { // from class: com.itsrin.iosexp.core.Lifecycle.1
            @Override // java.lang.Runnable
            public void run() {
                if (i == Lifecycle.gen) {
                    runnable.run();
                }
            }
        };
    }

    public static boolean valid(int i) {
        return i == gen;
    }
}
