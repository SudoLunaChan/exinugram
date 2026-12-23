package com.itsrin.iosexp.chat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class PressSwell {
    private static final long LONG_MS = 350;
    private static final long MIN_MS = 150;
    private static final float SWELL = 1.16f;
    public static final PressSwellState ST = new PressSwellState();
    private static final ArrayList<Object[]> CLIPS = new ArrayList<>();
    private static final ArrayList<Object[]> TRACK = new ArrayList<>();

    private PressSwell() {
    }

    private static View capsule(View view) {
        if (view == null) {
            return null;
        }
        try {
            Object parent = view.getParent();
            int i = 0;
            View view2 = view;
            while (i < 3 && (parent instanceof View)) {
                View view3 = (View) parent;
                int width = view3.getWidth();
                int height = view3.getHeight();
                if (width > Util.dp(84.0d) || height > Util.dp(84.0d) || width < view2.getWidth() || height < view2.getHeight() || excluded(view3) || ((view3 instanceof ViewGroup) && ((ViewGroup) view3).getChildCount() > 4)) {
                    break;
                }
                i++;
                view2 = view3;
                parent = view3.getParent();
            }
            return view2;
        } catch (Throwable unused) {
            return view;
        }
    }

    private static void chain(View view, int i, int i2) {
        int i3;
        int i4 = 0;
        while (i4 < 16 && view != null) {
            try {
                view.getClass().getSimpleName();
                Math.round(view.getWidth() / Util.density());
                Math.round(view.getHeight() / Util.density());
                view.isClickable();
                if (view instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
                        View childAt = viewGroup.getChildAt(childCount);
                        if (childAt.getVisibility() == 0) {
                            int[] iArr = new int[2];
                            childAt.getLocationOnScreen(iArr);
                            int i5 = iArr[0];
                            if (i >= i5 && i <= i5 + childAt.getWidth() && i2 >= (i3 = iArr[1]) && i2 <= i3 + childAt.getHeight()) {
                                break;
                            }
                        }
                    }
                }
                i4++;
                view = null;
            } catch (Throwable unused) {
                return;
            }
        }
    }

    private static boolean excluded(View view) {
        String name = view.getClass().getName();
        String simpleName = view.getClass().getSimpleName();
        return name.contains("RecyclerView") || name.contains("RecyclerListView") || simpleName.equals("ActionBar") || simpleName.startsWith("ActionBarMenu") || name.contains("SelBottom") || name.contains("EnterView") || name.contains("EmojiView") || name.contains("Popup") || simpleName.endsWith("Cell") || name.contains("iosexp");
    }

    private static View find(View view, int i, int i2, int i3) {
        int i4;
        if (view == null || i3 > 14 || view.getVisibility() != 0 || view.getAlpha() < 0.05f || excluded(view)) {
            return null;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int i5 = iArr[0];
        if (i < i5 || i > i5 + view.getWidth() || i2 < (i4 = iArr[1]) || i2 > i4 + view.getHeight()) {
            return null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
                View viewFind = find(viewGroup.getChildAt(childCount), i, i2, i3 + 1);
                if (viewFind != null) {
                    return viewFind;
                }
            }
        }
        if ((!view.isClickable() && !(view instanceof ImageView) && !view.getClass().getName().contains("Button")) || !view.isEnabled() || ChatSearch.SRCH_TAG.equals(String.valueOf(view.getTag()))) {
            return null;
        }
        int width = view.getWidth();
        int height = view.getHeight();
        if (width < Util.dp(30.0d) || width > Util.dp(66.0d) || height < Util.dp(30.0d) || height > Util.dp(66.0d) || Math.abs(width - height) > Util.dp(10.0d)) {
            return null;
        }
        return view;
    }

    private static boolean isLazy(View view) {
        return view.getClass().getName().contains("PageDownButton");
    }

    public static void restore(View view) {
        try {
            float scaleX = view.getScaleX();
            PressSwellState pressSwellState = ST;
            run(view, Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.4f, ((scaleX / pressSwellState.baseX) - 1.0f) / 0.15999997f)), EdgeBlur.EDGE_EXTRA_DP, view.getTranslationX() - pressSwellState.baseTx, view.getTranslationY() - pressSwellState.baseTy, 380L, new OvershootInterpolator(2.4f), true);
            final Object[] objArr = {new WeakReference(view), Float.valueOf(pressSwellState.baseX), Float.valueOf(pressSwellState.baseY), Float.valueOf(pressSwellState.baseTx), Float.valueOf(pressSwellState.baseTy)};
            final int iCurrent = Lifecycle.current();
            view.postDelayed(new Runnable() { // from class: com.itsrin.iosexp.chat.PressSwell.1
                @Override // java.lang.Runnable
                public void run() {
                    if (PressSwell.ST.down || !Lifecycle.valid(iCurrent)) {
                        return;
                    }
                    PressSwell.snap(objArr);
                    PressSwell.restoreClips();
                }
            }, 700L);
        } catch (Throwable unused) {
        }
    }

    public static void restoreClips() {
        for (Object[] objArr : CLIPS) {
            try {
                View view = (View) objArr[0];
                if (objArr[2] != null) {
                    ((ViewGroup) view).setClipChildren(((Boolean) objArr[1]).booleanValue());
                    ((ViewGroup) view).setClipToPadding(((Boolean) objArr[2]).booleanValue());
                } else {
                    view.setClipToOutline(((Boolean) objArr[1]).booleanValue());
                }
            } catch (Throwable unused) {
            }
        }
        CLIPS.clear();
    }

    public static void run(final View view, float f, float f2, float f3, float f4, long j, Interpolator interpolator, final boolean z) {
        Jelly.begin(view, f, f2, f3, f4);
        PressSwellState pressSwellState = ST;
        ValueAnimator valueAnimator = pressSwellState.anim;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        final float f5 = pressSwellState.baseX;
        final float f6 = pressSwellState.baseY;
        final float f7 = pressSwellState.baseTx;
        final float f8 = pressSwellState.baseTy;
        final ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(EdgeBlur.EDGE_EXTRA_DP, 1.0f);
        valueAnimatorOfFloat.setDuration(j);
        valueAnimatorOfFloat.setInterpolator(interpolator);
        valueAnimatorOfFloat.setRepeatCount(-1);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.itsrin.iosexp.chat.PressSwell.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                Jelly.frame(view, valueAnimator2, z);
            }
        });
        if (z) {
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.itsrin.iosexp.chat.PressSwell.3
                private boolean done;

                private void fin() {
                    if (this.done) {
                        return;
                    }
                    this.done = true;
                    view.setScaleX(f5);
                    view.setScaleY(f6);
                    view.setTranslationX(f7);
                    view.setTranslationY(f8);
                    if (PressSwell.ST.down) {
                        return;
                    }
                    PressSwell.restoreClips();
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    if (PressSwell.ST.anim == valueAnimatorOfFloat || PressSwell.ST.anim == null) {
                        fin();
                    }
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    fin();
                }
            });
        }
        pressSwellState.anim = valueAnimatorOfFloat;
        valueAnimatorOfFloat.start();
    }

    public static void snap(Object[] objArr) {
        View view = (View) ((WeakReference) objArr[0]).get();
        if (view == null) {
            return;
        }
        view.setScaleX(((Float) objArr[1]).floatValue());
        view.setScaleY(((Float) objArr[2]).floatValue());
        view.setTranslationX(((Float) objArr[3]).floatValue());
        view.setTranslationY(((Float) objArr[4]).floatValue());
    }

    private static void sweep() {
        try {
            PressSwellState pressSwellState = ST;
            boolean z = pressSwellState.anim != null && pressSwellState.anim.isRunning();
            View view = pressSwellState.down ? pressSwellState.cur.get() : null;
            Iterator<Object[]> it = TRACK.iterator();
            while (it.hasNext()) {
                Object[] next = it.next();
                View view2 = (View) ((WeakReference) next[0]).get();
                if (view2 != null) {
                    if (view2 != view) {
                        boolean z2 = (view2.getVisibility() == 0 && view2.getAlpha() >= 0.05f && view2.isAttachedToWindow()) ? false : true;
                        if (!z || z2 || view2 != ST.cur.get()) {
                            snap(next);
                            if (!z) {
                            }
                        }
                    }
                }
                it.remove();
            }
            if (ST.down || z) {
                return;
            }
            restoreClips();
        } catch (Throwable unused) {
        }
    }

    public static void touch(MotionEvent motionEvent, int i) {
        try {
            if (LiquidPress.LQ_CFG.b("on")) {
                if (i == 0 || !ST.down) {
                    sweep();
                }
                View rootView = null;
                if (i != 0) {
                    PressSwellState pressSwellState = ST;
                    if (pressSwellState.down) {
                        final View view = pressSwellState.cur.get();
                        if (view == null) {
                            pressSwellState.down = false;
                            return;
                        }
                        if (pressSwellState.lazy && !pressSwellState.armed) {
                            boolean z = i == 2 && (Math.abs(motionEvent.getRawX() - pressSwellState.x0) > ((float) Util.dp(14.0d)) || Math.abs(motionEvent.getRawY() - pressSwellState.y0) > ((float) Util.dp(14.0d)));
                            if (i != 1 && i != 3 && !z) {
                                return;
                            }
                            pressSwellState.down = false;
                            Runnable runnable = pressSwellState.armRun;
                            if (runnable != null) {
                                view.removeCallbacks(runnable);
                            }
                            pressSwellState.armRun = null;
                            return;
                        }
                        if (i == 2) {
                            Jelly.drag(view, motionEvent.getRawX() - pressSwellState.x0, motionEvent.getRawY() - pressSwellState.y0, pressSwellState.baseTx, pressSwellState.baseTy);
                        }
                        if (i != 1 && i != 3) {
                            if (SystemClock.uptimeMillis() - pressSwellState.tDown > 20000) {
                                pressSwellState.down = false;
                                restore(view);
                                return;
                            }
                            return;
                        }
                        pressSwellState.down = false;
                        long jMax = Math.max(0L, MIN_MS - (SystemClock.uptimeMillis() - pressSwellState.tDown));
                        if (jMax == 0) {
                            restore(view);
                            return;
                        } else {
                            final int iCurrent = Lifecycle.current();
                            view.postDelayed(new Runnable() { // from class: com.itsrin.iosexp.chat.PressSwell.4
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (Lifecycle.valid(iCurrent)) {
                                        PressSwell.restore(view);
                                    }
                                }
                            }, jMax);
                            return;
                        }
                    }
                    return;
                }
                PressSwellState pressSwellState2 = ST;
                View view2 = pressSwellState2.cur.get();
                if (view2 != null && pressSwellState2.down) {
                    restore(view2);
                }
                pressSwellState2.down = false;
                pressSwellState2.cur = new WeakReference<>(null);
                View viewTarget = ProfileJelly.target(motionEvent);
                if (viewTarget == null && StateRegistry.BARS.isEmpty()) {
                    return;
                }
                Iterator it = new ArrayList<StateMap>(StateRegistry.BARS.values()).iterator();
                while (it.hasNext()) {
                    Object obj = ((StateMap) it.next()).get("bar");
                    if ((obj instanceof View) && ((View) obj).isShown()) {
                        rootView = ((View) obj).getRootView();
                        break;
                    }
                }
                if (rootView == null && viewTarget == null) {
                    return;
                }
                final View viewCapsule = viewTarget != null ? viewTarget : capsule(find(rootView, (int) motionEvent.getRawX(), (int) motionEvent.getRawY(), 0));
                if (viewTarget == null && viewCapsule == null && motionEvent.getRawY() > Util.dp(120.0d)) {
                    chain(rootView, (int) motionEvent.getRawX(), (int) motionEvent.getRawY());
                }
                if (viewCapsule == null || Math.abs(viewCapsule.getScaleX() - 1.0f) > 0.01f || Math.abs(viewCapsule.getScaleY() - 1.0f) > 0.01f) {
                    return;
                }
                PressSwellState pressSwellState3 = ST;
                pressSwellState3.cur = new WeakReference<>(viewCapsule);
                pressSwellState3.x0 = motionEvent.getRawX();
                pressSwellState3.y0 = motionEvent.getRawY();
                pressSwellState3.baseTx = viewCapsule.getTranslationX();
                pressSwellState3.baseTy = viewCapsule.getTranslationY();
                pressSwellState3.baseX = viewCapsule.getScaleX();
                pressSwellState3.baseY = viewCapsule.getScaleY();
                pressSwellState3.down = true;
                pressSwellState3.tDown = SystemClock.uptimeMillis();
                boolean zIsLazy = isLazy(viewCapsule);
                pressSwellState3.lazy = zIsLazy;
                pressSwellState3.armed = !zIsLazy;
                if (!zIsLazy) {
                    unclip(viewCapsule);
                    track(viewCapsule);
                    run(viewCapsule, EdgeBlur.EDGE_EXTRA_DP, 1.0f, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 120L, new DecelerateInterpolator(1.6f), false);
                } else {
                    final int iCurrent2 = Lifecycle.current();
                    Runnable runnable2 = new Runnable() { // from class: com.itsrin.iosexp.chat.PressSwell.5
                        @Override // java.lang.Runnable
                        public void run() {
                            if (Lifecycle.valid(iCurrent2)) {
                                try {
                                    if (PressSwell.ST.down && PressSwell.ST.cur.get() == viewCapsule && !PressSwell.ST.armed) {
                                        PressSwell.ST.armed = true;
                                        PressSwell.unclip(viewCapsule);
                                        PressSwell.track(viewCapsule);
                                        PressSwell.run(viewCapsule, EdgeBlur.EDGE_EXTRA_DP, 1.0f, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 160L, new DecelerateInterpolator(1.6f), false);
                                    }
                                } catch (Throwable thp1) {
                                    Util.err("press_arm", thp1);
                                }
                            }
                        }
                    };
                    pressSwellState3.armRun = runnable2;
                    viewCapsule.postDelayed(runnable2, LONG_MS);
                }
            }
        } catch (Throwable thp2) {
            ST.down = false;
            Util.err("press_swell", thp2);
        }
    }

    public static void track(View view) {
        Iterator<Object[]> it = TRACK.iterator();
        while (it.hasNext()) {
            if (((WeakReference) it.next()[0]).get() == view) {
                return;
            }
        }
        ArrayList<Object[]> arrayList = TRACK;
        if (arrayList.size() > 8) {
            arrayList.remove(0);
        }
        WeakReference weakReference = new WeakReference(view);
        PressSwellState pressSwellState = ST;
        arrayList.add(new Object[]{weakReference, Float.valueOf(pressSwellState.baseX), Float.valueOf(pressSwellState.baseY), Float.valueOf(pressSwellState.baseTx), Float.valueOf(pressSwellState.baseTy)});
    }

    public static void unclip(View view) {
        restoreClips();
        try {
            ArrayList<Object[]> arrayList = CLIPS;
            arrayList.add(new Object[]{view, Boolean.valueOf(view.getClipToOutline()), null});
            view.setClipToOutline(false);
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                arrayList.add(new Object[]{viewGroup, Boolean.valueOf(viewGroup.getClipChildren()), Boolean.valueOf(viewGroup.getClipToPadding())});
                viewGroup.setClipChildren(false);
                viewGroup.setClipToPadding(false);
            }
            ViewParent parent = view.getParent();
            if (parent instanceof ViewGroup) {
                ViewGroup viewGroup2 = (ViewGroup) parent;
                String name = viewGroup2.getClass().getName();
                if (name.contains("RecyclerListView") || name.contains("RecyclerView")) {
                    return;
                }
                arrayList.add(new Object[]{viewGroup2, Boolean.valueOf(viewGroup2.getClipChildren()), Boolean.valueOf(viewGroup2.getClipToPadding())});
                viewGroup2.setClipChildren(false);
                viewGroup2.setClipToPadding(false);
                viewGroup2.getParent();
            }
        } catch (Throwable unused) {
        }
    }

    public static void unloadAll() {
        restoreClips();
        CLIPS.clear();
    }
}
