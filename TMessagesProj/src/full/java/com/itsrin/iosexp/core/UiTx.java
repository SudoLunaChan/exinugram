package com.itsrin.iosexp.core;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class UiTx {
    public static volatile ErrorSink sink;

    public interface ErrorSink {
        void error(Throwable th);
    }

    public interface Poster {
        boolean post(Runnable runnable);
    }

    public enum Result {
        COMPLETED,
        COMPLETED_WITH_ERROR,
        TIMED_OUT_PENDING,
        POST_FAILED,
        INTERRUPTED
    }

    private UiTx() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void report(Throwable th) {
        try {
            ErrorSink errorSink = sink;
            if (errorSink != null) {
                errorSink.error(th);
            }
        } catch (Throwable unused) {
        }
    }

    public static Result run(boolean z, Poster poster, final Runnable runnable, long j) {
        boolean zPost;
        if (z) {
            try {
                runnable.run();
                return Result.COMPLETED;
            } catch (Throwable thp1) {
                report(thp1);
                return Result.COMPLETED_WITH_ERROR;
            }
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        final boolean[] zArr = new boolean[1];
        try {
            zPost = poster.post(new Runnable() { // from class: com.itsrin.iosexp.core.UiTx.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        runnable.run();
                    } catch (Throwable th2) {
                        try {
                            zArr[0] = true;
                            UiTx.report(th2);
                        } catch (Throwable th3) {
                            countDownLatch.countDown();
                            throw th3;
                        }
                    }
                    countDownLatch.countDown();
                }
            });
        } catch (Throwable th2) {
            report(th2);
            zPost = false;
        }
        if (!zPost) {
            return Result.POST_FAILED;
        }
        try {
            if (countDownLatch.await(j, TimeUnit.MILLISECONDS)) {
                return zArr[0] ? Result.COMPLETED_WITH_ERROR : Result.COMPLETED;
            }
            return Result.TIMED_OUT_PENDING;
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
            return Result.INTERRUPTED;
        }
    }
}
