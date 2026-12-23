package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.utils.LensMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TabBarLensHooks {

    public static final class Draw extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            TabBarLens.S s;
            Throwable th;
            try {
                if ((methodHookParam.thisObject instanceof ViewGroup) && (methodHookParam.args[0] instanceof Canvas)) {
                    ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                    Canvas canvas = (Canvas) methodHookParam.args[0];
                    s = TabBarLens.STATE.get(viewGroup);
                    if (s == null) {
                        return;
                    }
                    try {
                        if (s.saved) {
                            canvas.restoreToCount(s.saveCount);
                            s.saved = false;
                        }
                        if (s.engaged && s.drawn) {
                            TabBarLens.drawLens(s, viewGroup, canvas);
                            viewGroup.postInvalidateOnAnimation();
                        }
                    } catch (Throwable th2) {
                        th = th2;
                        Util.err("tablens after", th);
                        if (s != null) {
                            s.errors++;
                            if (s.saved) {
                                try {
                                    ((Canvas) methodHookParam.args[0]).restoreToCount(s.saveCount);
                                } catch (Throwable unused) {
                                }
                                s.saved = false;
                            }
                            if (s.errors < 3 || !(methodHookParam.thisObject instanceof ViewGroup)) {
                                return;
                            }
                            s.pressing = false;
                            s.lifted = false;
                            s.flexActive = false;
                            TabBarLens.disengage(s, (ViewGroup) methodHookParam.thisObject);
                        }
                    }
                }
            } catch (Throwable th3) {
                s = null;
                th = th3;
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (TabBarLens.on() && (methodHookParam.thisObject instanceof ViewGroup) && (methodHookParam.args[0] instanceof Canvas)) {
                    ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                    TabBarLens.S s = TabBarLens.STATE.get(viewGroup);
                    if (s == null || s.errors < 3) {
                        if (TabBarLens.flag(Reflect.get(viewGroup, "drawCustomSelector"))) {
                            Object obj = Reflect.get(viewGroup, "selectorPaint");
                            if (obj instanceof Paint) {
                                ((Paint) obj).setAlpha(0);
                            }
                        }
                        if (s == null || !s.engaged || viewGroup.getWidth() < 2 || viewGroup.getHeight() < 2) {
                            return;
                        }
                        Canvas canvas = (Canvas) methodHookParam.args[0];
                        double dNow = TabBarLens.now();
                        if (!s.pressing) {
                            View viewSelectedTab = s.intended != null ? s.intended : TabBarLens.selectedTab(viewGroup);
                            if (viewSelectedTab != null) {
                                float fItemCenter = TabBarLens.itemCenter(viewGroup, viewSelectedTab);
                                if (s.seg == null || Math.abs(s.seg.to - ((double) fItemCenter)) > 1.0d) {
                                    s.width.go(TabBarLens.itemWidth(viewSelectedTab), dNow, 0.4d, LensMath.MOVE);
                                    TabBarLens.moveLens(s, fItemCenter, dNow, true);
                                }
                            }
                        }
                        TabBarLens.advance(s, viewGroup, dNow);
                        if (TabBarLens.idle(s, dNow)) {
                            TabBarLens.disengage(s, viewGroup);
                            return;
                        }
                        for (int i = 0; i < viewGroup.getChildCount(); i++) {
                            Reflect.call(viewGroup.getChildAt(i), "setSkipDrawSelector", Boolean.TRUE);
                        }
                        s.drawn = true;
                        s.saveCount = canvas.save();
                        s.saved = true;
                        float fMin = Math.min(s.lens.width(), s.lens.height()) / 2.0f;
                        s.path.reset();
                        s.path.addRoundRect(s.lens, fMin, fMin, Path.Direction.CW);
                        canvas.clipOutPath(s.path);
                    }
                }
            } catch (Throwable thp1) {
                Util.err("tablens before", thp1);
            }
        }
    }

    public static final class Touch extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            View view;
            try {
                if (methodHookParam.thisObject instanceof ViewGroup) {
                    WeakHashMap<Object, TabBarLens.S> weakHashMap = TabBarLens.STATE;
                    ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                    TabBarLens.S s = weakHashMap.get(viewGroup);
                    if (s != null) {
                        if (s.clickOnUp) {
                            s.clickOnUp = false;
                            view = s.clickTarget;
                            s.clickTarget = null;
                            s.tapTarget = null;
                            if (view == null) {
                                return;
                            }
                        } else {
                            if (s.tapTarget == null) {
                                return;
                            }
                            view = s.tapTarget;
                            s.tapTarget = null;
                            if (TabBarLens.selectedTab(viewGroup) == view) {
                                return;
                            }
                        }
                        TabBarLens.intentSelect(s, viewGroup, view);
                    }
                }
            } catch (Throwable thp2) {
                Util.err("tablens click", thp2);
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (TabBarLens.on() && (methodHookParam.thisObject instanceof ViewGroup) && (methodHookParam.args[0] instanceof MotionEvent)) {
                    ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
                    MotionEvent motionEvent = (MotionEvent) methodHookParam.args[0];
                    int actionMasked = motionEvent.getActionMasked();
                    TabBarLens.S sState = TabBarLens.state(viewGroup);
                    if (sState.errors >= 3) {
                        return;
                    }
                    if (actionMasked != 0) {
                        if (sState.pressing) {
                            if (actionMasked == 2) {
                                TabBarLens.move(sState, viewGroup, motionEvent.getX(), TabBarLens.now());
                                return;
                            } else {
                                if (actionMasked == 1 || actionMasked == 3) {
                                    sState.stockLong = TabBarLens.flag(Reflect.get(viewGroup, "isInLongPress"));
                                    TabBarLens.end(sState, viewGroup, motionEvent.getX(), motionEvent.getY(), actionMasked == 1, TabBarLens.now());
                                    return;
                                }
                                return;
                            }
                        }
                        return;
                    }
                    sState.pressing = false;
                    sState.clickOnUp = false;
                    if (viewGroup.getWidth() >= 2 && viewGroup.getHeight() >= 2) {
                        View viewItemUnder = TabBarLens.itemUnder(viewGroup, motionEvent.getX(), motionEvent.getY());
                        if (viewItemUnder != null) {
                            TabBarLens.begin(sState, viewGroup, viewItemUnder, motionEvent.getX(), TabBarLens.now());
                            return;
                        }
                        Log.once("tablens: touch on " + viewGroup.getClass().getSimpleName() + " but no tab under " + ((int) motionEvent.getX()) + "," + ((int) motionEvent.getY()) + " (" + viewGroup.getChildCount() + " children)");
                    }
                }
            } catch (Throwable thp3) {
                Util.err("tablens touch", thp3);
            }
        }
    }

    private TabBarLensHooks() {
    }
}
