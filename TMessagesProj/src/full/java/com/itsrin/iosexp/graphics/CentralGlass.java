package com.itsrin.iosexp.graphics;

import android.view.View;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class CentralGlass {
    private static final WeakHashMap<Object, Boolean> ASKED = new WeakHashMap<>();

    private CentralGlass() {
    }

    public static void pinned(Object obj, Object obj2) {
        if (obj != null && (obj2 instanceof View) && ASKED.put(obj, Boolean.TRUE) == null) {
            GlassPill.ensureLiquid(obj, (View) obj2);
        }
    }
}
