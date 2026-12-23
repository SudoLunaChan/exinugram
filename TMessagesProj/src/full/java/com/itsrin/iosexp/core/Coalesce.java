package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Coalesce {
    private final long[] delays;
    private final Runnable job;
    private final Poster poster;

    public interface Poster {
        void post(Runnable runnable, long j);

        void remove(Runnable runnable);
    }

    public Coalesce(Poster poster, Runnable runnable, long... jArr) {
        this.poster = poster;
        this.job = runnable;
        this.delays = jArr;
    }

    public void cancel() {
        this.poster.remove(this.job);
    }

    public void fire() {
        this.poster.remove(this.job);
        for (long j : this.delays) {
            this.poster.post(this.job, j);
        }
    }
}
