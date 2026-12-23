package com.itsrin.iosexp.core;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class FrameAuto {
    public static final int CHANGED = 1;
    public static final int CHANGED_REDRAW_REFUSED = 2;
    public static final int NONE = 0;
    public static final int STALE = 3;
    private final int gen;
    private int winFrames;
    private int winSlow;

    public FrameAuto(int i) {
        this.gen = i;
    }

    public int generation() {
        return this.gen;
    }

    public int step(double d, final Runnable runnable, UiTx.Poster poster) {
        if (!Lifecycle.valid(this.gen)) {
            return 3;
        }
        int i = this.winFrames + 1;
        this.winFrames = i;
        if (d > 25.0d) {
            this.winSlow++;
        }
        boolean zPost = false;
        if (i < 120) {
            return 0;
        }
        int iNextDrop = QualityTier.nextDrop(QualityTier.autoDrop, this.winFrames, this.winSlow);
        boolean z = iNextDrop != QualityTier.autoDrop;
        this.winFrames = 0;
        this.winSlow = 0;
        if (!z) {
            return 0;
        }
        if (!Lifecycle.valid(this.gen)) {
            return 3;
        }
        QualityTier.autoDrop = iNextDrop;
        try {
            zPost = poster.post(new Runnable() { // from class: com.itsrin.iosexp.core.FrameAuto.1
                @Override // java.lang.Runnable
                public void run() {
                    if (Lifecycle.valid(FrameAuto.this.gen)) {
                        runnable.run();
                    }
                }
            });
        } catch (Throwable unused) {
        }
        return zPost ? 1 : 2;
    }
}
