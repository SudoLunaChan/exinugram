package com.itsrin.iosexp.chat;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class SearchBarGrid {
    private static final WeakHashMap<View, Boolean> ARMED = new WeakHashMap<>();

    private static final class Corrector implements ViewTreeObserver.OnPreDrawListener {
        private final View cal;
        private final View cnt;
        private final ViewGroup cont;
        private final View flt;
        private final View usr;
        private final int[] ca = new int[2];
        private final int[] va = new int[2];
        private final boolean[] logged = new boolean[4];

        Corrector(View view, View view2, View view3, View view4, ViewGroup viewGroup) {
            this.cal = view;
            this.usr = view2;
            this.flt = view3;
            this.cnt = view4;
            this.cont = viewGroup;
        }

        private boolean countHasText() {
            if (!SearchBarGrid.shown(this.cnt)) {
                return false;
            }
            try {
                View view = this.cnt;
                if (view instanceof TextView) {
                    CharSequence text = ((TextView) view).getText();
                    return text != null && text.length() > 0;
                }
                Object objCall = Reflect.call(view, "getText", new Object[0]);
                return objCall != null && objCall.toString().length() > 0;
            } catch (Throwable unused) {
                return true;
            }
        }

        private void snapTo(View view, int i, int i2, String str) {
            view.getLocationOnScreen(this.va);
            int i3 = i - this.va[0];
            if (Math.abs(i3) < 1) {
                return;
            }
            if (Math.abs(i3) <= Util.dp(200.0d)) {
                view.setTranslationX(view.getTranslationX() + i3);
                boolean[] zArr = this.logged;
                if (zArr[i2]) {
                    return;
                }
                zArr[i2] = true;
                return;
            }
            boolean[] zArr2 = this.logged;
            if (zArr2[i2]) {
                return;
            }
            zArr2[i2] = true;
            Log.once("srch snap SKIP " + str + ": scr=" + this.va[0] + " want=" + i + " d=" + i3 + " (too large)");
        }

        private void unshift(View view) {
            if (view == null || Math.abs(view.getTranslationX()) <= 0.5f) {
                return;
            }
            view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            try {
                if (!SearchBarGrid.shown(this.cal) && !SearchBarGrid.shown(this.usr) && !SearchBarGrid.shown(this.flt)) {
                    unshift(this.cal);
                    unshift(this.usr);
                    unshift(this.flt);
                    unshift(this.cnt);
                    return true;
                }
                this.cont.getLocationOnScreen(this.ca);
                int i = 0;
                int paddingLeft = this.ca[0] + this.cont.getPaddingLeft() + Util.dp(1.0d);
                int iDp = Util.dp(40.0d);
                if (SearchBarGrid.shown(this.cal)) {
                    snapTo(this.cal, (iDp * 0) + paddingLeft, 0, "cal");
                    i = 1;
                } else {
                    unshift(this.cal);
                }
                if (SearchBarGrid.shown(this.usr)) {
                    snapTo(this.usr, (i * iDp) + paddingLeft, 1, "user");
                    i++;
                } else {
                    unshift(this.usr);
                }
                if (SearchBarGrid.shown(this.flt)) {
                    snapTo(this.flt, (i * iDp) + paddingLeft, 2, "filter");
                    i++;
                } else {
                    unshift(this.flt);
                }
                if (countHasText()) {
                    snapTo(this.cnt, paddingLeft + (i * iDp) + Util.dp(6.0d), 3, "count");
                } else {
                    unshift(this.cnt);
                }
                return true;
            } catch (Throwable unused) {
                return true;
            }
        }
    }

    private SearchBarGrid() {
    }

    public static void armViews(View view, View view2, View view3, View view4) {
        View view5;
        if (view3 != null) {
            view5 = view3;
        } else if (view != null) {
            view5 = view;
        } else {
            view5 = view2 != null ? view2 : view4;
        }
        try {
            if (view5 == null) {
                Log.once("srch grid: arm with no views");
                return;
            }
            ViewGroup viewGroup = view5.getParent() instanceof ViewGroup ? (ViewGroup) view5.getParent() : null;
            if (viewGroup == null) {
                return;
            }
            WeakHashMap<View, Boolean> weakHashMap = ARMED;
            synchronized (weakHashMap) {
                try {
                    if (weakHashMap.containsKey(viewGroup)) {
                        return;
                    }
                    weakHashMap.put(viewGroup, Boolean.TRUE);
                    viewGroup.getViewTreeObserver().addOnPreDrawListener(new Corrector(view, view2, view3, view4, viewGroup));
                    viewGroup.getClass().getSimpleName();
                } catch (Throwable thp1) {
                    throw thp1;
                }
            }
        } catch (Throwable th2) {
            Util.err("srch_grid_arm", th2);
        }
    }

    private static View asView(Object obj) {
        if (obj instanceof View) {
            return (View) obj;
        }
        return null;
    }

    public static void attach(Object obj) {
        if (obj == null) {
            return;
        }
        View viewAsView = asView(Reflect.get(obj, "searchCalendarButton"));
        View viewAsView2 = asView(Reflect.get(obj, "searchUserButton"));
        View viewAsView3 = asView(Reflect.get(obj, "searchFilterButton"));
        View viewAsView4 = asView(Reflect.get(obj, "searchCountText"));
        if (viewAsView == null && viewAsView2 == null && viewAsView3 == null && viewAsView4 == null) {
            Log.once("srch grid: engine field lookup found no search views");
        } else {
            armViews(viewAsView, viewAsView2, viewAsView3, viewAsView4);
        }
    }

    public static boolean shown(View view) {
        return view != null && view.getVisibility() == 0;
    }
}
