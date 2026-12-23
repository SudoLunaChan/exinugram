package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.ListSpring;
import com.itsrin.iosexp.utils.Util;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Collapse {
    private static final WeakHashMap<View, State> STATES = new WeakHashMap<>();

    private static final class State {
        float h;
        long last;
        float natural;
        boolean open;
        boolean running;
        Runnable step;
        float v;

        private State() {
        }
    }

    private Collapse() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void apply(View view, float f, float f2) {
        view.setAlpha(Math.min(1.0f, f * 1.6f));
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            float fDensity = (-f2) * 12.0f * Util.density();
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                viewGroup.getChildAt(i).setTranslationY(fDensity);
            }
        }
    }

    public static LinearLayout group(Context context, boolean z) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setClipChildren(true);
        linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, z ? -2 : 0));
        if (!z) {
            linearLayout.setVisibility(8);
            linearLayout.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
        }
        State state = new State();
        state.open = z;
        WeakHashMap<View, State> weakHashMap = STATES;
        synchronized (weakHashMap) {
            try {
                weakHashMap.put(linearLayout, state);
            } catch (Throwable thp1) {
                throw thp1;
            }
        }
        return linearLayout;
    }

    private static float measureNatural(View view) {
        int width;
        if (view.getWidth() > 0) {
            width = view.getWidth();
        } else {
            width = (!(view.getParent() instanceof View) || ((View) view.getParent()).getWidth() <= 0) ? view.getResources().getDisplayMetrics().widthPixels : ((View) view.getParent()).getWidth();
        }
        view.measure(View.MeasureSpec.makeMeasureSpec(width, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, 0));
        return view.getMeasuredHeight();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refresh(View view) {
        view.invalidate();
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                refresh(viewGroup.getChildAt(i));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void relayout(View view) {
        for (int i = 0; i < 6 && view != null; i++) {
            view.requestLayout();
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:44:0x0079  */
    public static void setOpen(final View view, boolean z, boolean z2) {
        float f;
        final State state = state(view);
        int i = 0;
        if (state.open == z && !state.running) {
            if ((view.getVisibility() == 0) == z) {
                return;
            }
        }
        state.open = z;
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams == null) {
            layoutParams = new ViewGroup.LayoutParams(-1, -2);
            view.setLayoutParams(layoutParams);
        }
        if (z2 && view.isAttachedToWindow()) {
            relayout(view);
            state.natural = measureNatural(view);
            if (!state.running) {
                int height = view.getHeight();
                if (height > 0) {
                    f = height;
                } else if (layoutParams.height > 0) {
                    height = layoutParams.height;
                    f = height;
                } else {
                    f = z ? 0.0f : state.natural;
                }
                state.h = f;
            }
            if (state.natural > 1.0f) {
                view.setVisibility(0);
                state.last = System.nanoTime();
                if (state.step == null) {
                    state.step = new Runnable() { // from class: com.itsrin.iosexp.graphics.Collapse.1
                        @Override // java.lang.Runnable
                        public void run() {
                            long jNanoTime = System.nanoTime();
                            float fMin = Math.min(0.033333335f, Math.max(0.001f, (jNanoTime - state.last) / 1.0E9f));
                            state.last = jNanoTime;
                            float f2 = state.open ? state.natural : 0.0f;
                            float[] fArr = {state.h, state.v};
                            ListSpring.step(fArr, f2, fMin);
                            state.h = fArr[0];
                            state.v = fArr[1];
                            ViewGroup.LayoutParams layoutParams2 = view.getLayoutParams();
                            if (!ListSpring.settled(state.h, state.v, f2)) {
                                float fMax = state.natural > EdgeBlur.EDGE_EXTRA_DP ? Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, state.h / state.natural)) : 1.0f;
                                Collapse.apply(view, fMax, 1.0f - fMax);
                                if (layoutParams2 != null) {
                                    layoutParams2.height = Math.max(0, Math.round(state.h));
                                    view.setLayoutParams(layoutParams2);
                                }
                                Collapse.relayout(view);
                                view.postOnAnimation(this);
                                return;
                            }
                            state.running = false;
                            state.h = f2;
                            state.v = EdgeBlur.EDGE_EXTRA_DP;
                            Collapse.apply(view, state.open ? 1.0f : 0.0f, EdgeBlur.EDGE_EXTRA_DP);
                            if (layoutParams2 != null) {
                                layoutParams2.height = state.open ? -2 : 0;
                                view.setLayoutParams(layoutParams2);
                            }
                            view.setVisibility(state.open ? 0 : 8);
                            Collapse.relayout(view);
                            Collapse.refresh(view);
                        }
                    };
                }
                if (state.running) {
                    return;
                }
                state.running = true;
                view.postOnAnimation(state.step);
                return;
            }
            apply(view, z ? 1.0f : 0.0f, EdgeBlur.EDGE_EXTRA_DP);
            layoutParams.height = z ? -2 : 0;
            view.setLayoutParams(layoutParams);
            if (!z) {
                i = 8;
            }
        } else {
            state.running = false;
            if (state.step != null) {
                view.removeCallbacks(state.step);
            }
            apply(view, z ? 1.0f : 0.0f, EdgeBlur.EDGE_EXTRA_DP);
            if (layoutParams != null) {
                layoutParams.height = z ? -2 : 0;
                view.setLayoutParams(layoutParams);
            }
            if (!z) {
                i = 8;
            }
        }
        view.setVisibility(i);
        relayout(view);
        refresh(view);
    }

    private static State state(View view) {
        State state;
        WeakHashMap<View, State> weakHashMap = STATES;
        synchronized (weakHashMap) {
            try {
                state = weakHashMap.get(view);
                if (state == null) {
                    state = new State();
                    state.open = view.getVisibility() == 0;
                    weakHashMap.put(view, state);
                }
            } catch (Throwable thp2) {
                throw thp2;
            }
        }
        return state;
    }
}
