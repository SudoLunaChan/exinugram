package com.itsrin.iosexp.chat;

import android.animation.ValueAnimator;
import android.view.View;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class PressSwellState {
    public ValueAnimator anim;
    public Runnable armRun;
    public boolean armed;
    public float baseTx;
    public float baseTy;
    public boolean down;
    public boolean lazy;
    public long tDown;
    public float x0;
    public float y0;
    public WeakReference<View> cur = new WeakReference<>(null);
    public float baseX = 1.0f;
    public float baseY = 1.0f;
}
