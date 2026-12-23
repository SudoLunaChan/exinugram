package com.itsrin.iosexp.chat;

import android.view.View;
import com.itsrin.iosexp.graphics.EdgeBlur;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class JellyState {
    public float ang = EdgeBlur.EDGE_EXTRA_DP;
    public float btx = EdgeBlur.EDGE_EXTRA_DP;
    public float bty = EdgeBlur.EDGE_EXTRA_DP;
    public float bx = 1.0f;
    public float by = 1.0f;
    public View cur = null;
    public float dragDist = EdgeBlur.EDGE_EXTRA_DP;
    public long last = 0;
    public float offX = EdgeBlur.EDGE_EXTRA_DP;
    public float offY = EdgeBlur.EDGE_EXTRA_DP;
    public boolean pressed = false;
    public float scale = 1.0f;
    public float scaleVel = EdgeBlur.EDGE_EXTRA_DP;
    public float stretch = EdgeBlur.EDGE_EXTRA_DP;
    public float stretchVel = EdgeBlur.EDGE_EXTRA_DP;
    public long tPress = 0;
    public float tScale = 1.0f;
    public float tStretch;
    public float tX;
    public float tY;
    public float velX;
    public float velY;
}
