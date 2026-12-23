package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewParent;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsBarHooks {

    public static final class AfterContent extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = methodHookParam.thisObject;
                if (methodHookParam.args == null || methodHookParam.args.length == 0 || !(methodHookParam.args[0] instanceof Canvas) || DialogsHeader.capturingNow()) {
                    return;
                }
                Object obj2 = Reflect.get(obj, "this$0");
                try {
                    DialogsSearch.overlay(obj, (Canvas) methodHookParam.args[0], obj2);
                } catch (Throwable unused) {
                }
                Object obj3 = obj2 == null ? null : Reflect.get(obj2, "actionBar");
                if (obj3 instanceof View) {
                    DialogsBar.draw(obj, (View) obj3, (Canvas) methodHookParam.args[0]);
                }
            } catch (Throwable thp1) {
                Util.err("dlgbar_hook", thp1);
            }
        }
    }

    public static final class CellDraw extends XC_MethodHook {
        private int saveCount;
        private boolean saved;

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (this.saved) {
                this.saved = false;
                try {
                    ((Canvas) methodHookParam.args[0]).restoreToCount(this.saveCount);
                } catch (Throwable thp2) {
                    Util.err("dlgbar_cell2", thp2);
                }
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            DialogsBar.ST.groupDx = EdgeBlur.EDGE_EXTRA_DP;
            this.saved = false;
            try {
                Object obj = methodHookParam.thisObject;
                DialogsBar.ST.cellRef = new WeakReference<>(obj);
                if (DialogsBar.peekNow()) {
                    methodHookParam.setResult((Object) null);
                    return;
                }
                try {
                    View view = (View) obj;
                    float fNum = (DialogsBar.num(Reflect.get(obj, "collapsedProgress")) * 11.0f) + (DialogsBar.num(Reflect.get(obj, "collapsedProgress2")) * 7.0f) + (view.getTranslationY() * 0.013f) + (view.getAlpha() * 3.0f) + (view.getHeight() * 0.001f) + view.getVisibility();
                    if (fNum != DialogsBar.ST.lastCellSig) {
                        DialogsBar.ST.lastCellSig = fNum;
                        DialogsBar.poke();
                    }
                } catch (Throwable unused) {
                }
                DialogsBar.ST.ttlViewRef = new WeakReference<>(Reflect.get(obj, "titleView"));
                if (DialogsBar.centering()) {
                    View view2 = DialogsBar.ST.barRef.get();
                    if (view2 != null) {
                        DialogsBar.layoutGroup(view2);
                    }
                    float f = DialogsBar.ST.normalCellDx;
                    float f2 = 1.0f - (DialogsBar.ST.connAlpha * DialogsBar.ST.lastProg);
                    if (f != EdgeBlur.EDGE_EXTRA_DP || f2 <= 0.99f) {
                        DialogsBar.ST.groupDx = f;
                        Canvas canvas = (Canvas) methodHookParam.args[0];
                        this.saveCount = canvas.save();
                        if (f != EdgeBlur.EDGE_EXTRA_DP) {
                            canvas.translate(f, EdgeBlur.EDGE_EXTRA_DP);
                        }
                        if (f2 <= 0.99f) {
                            View view3 = (View) obj;
                            canvas.saveLayerAlpha(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, view3.getWidth(), view3.getHeight(), Math.round(Math.max(EdgeBlur.EDGE_EXTRA_DP, f2) * 255.0f));
                        }
                        this.saved = true;
                    }
                }
            } catch (Throwable thp3) {
                DialogsBar.ST.groupDx = EdgeBlur.EDGE_EXTRA_DP;
                this.saved = false;
                Util.err("dlgbar_cell", thp3);
            }
        }
    }

    public static final class CellTitleDraw extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.thisObject == DialogsBar.ST.ttlViewRef.get() && DialogsBar.centering()) {
                    methodHookParam.setResult((Object) null);
                }
            } catch (Throwable thp4) {
                Util.err("dlgbar_celltitle", thp4);
            }
        }
    }

    public static final class CellTitleSizeHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof Float) && methodHookParam.thisObject == DialogsBar.ST.ttlViewRef.get() && DialogsBar.centering()) {
                    float fDp = Util.dp(17.0d);
                    if (Math.abs(((Float) methodHookParam.args[0]).floatValue() - fDp) > 0.5f) {
                        methodHookParam.args[0] = Float.valueOf(fDp);
                    }
                }
            } catch (Throwable thp5) {
                Util.err("dlgbar_ctsize", thp5);
            }
        }
    }

    public static final class ExitHide extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                View view = DialogsBar.ST.barRef.get();
                if (view != null && methodHookParam.thisObject == view && DialogsBar.ST.wasActive && (Reflect.get(view, "menu") instanceof View)) {
                    DialogsBar.hideMenu(view, true);
                    view.postInvalidateOnAnimation();
                }
            } catch (Throwable thp6) {
                Util.err("dlgbar_exit_hide", thp6);
            }
        }
    }

    public static final class IconSkip extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            ViewParent parent;
            try {
                Object obj = methodHookParam.thisObject;
                if (obj == null) {
                    return;
                }
                if (DialogsBar.ST.ownTitle && (obj instanceof View) && DialogsBar.centering() && (parent = ((View) obj).getParent()) != null && DialogsBar.isStoriesCell(parent)) {
                    methodHookParam.setResult((Object) null);
                } else if ((obj == DialogsBar.ST.logoRef.get() || obj == DialogsBar.ST.statusRef.get()) && DialogsBar.centering() && DialogsBar.ST.ownTitle) {
                    methodHookParam.setResult((Object) null);
                }
            } catch (Throwable thp7) {
                Util.err("dlgbar_icon", thp7);
            }
        }
    }

    public static final class Kick extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                DialogsBar.kick();
            } catch (Throwable thp8) {
                Util.err("dlgbar_kick", thp8);
            }
        }
    }

    public static final class NoDotsShift extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsBar.ST.dotsOpening) {
                    methodHookParam.setResult((Object) null);
                }
            } catch (Throwable thp9) {
                Util.err("dlgbar_shift", thp9);
            }
        }
    }

    public static final class PreviewBack extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = methodHookParam.thisObject;
                if (obj != null && !obj.getClass().getName().endsWith("ActionBarLayout")) {
                    obj = Reflect.get(obj, "actionBarLayout");
                }
                if (obj == null || !StateMap.truthy(Reflect.call(obj, "isInPreviewMode", new Object[0]))) {
                    return;
                }
                DialogsBar.ST.peekClosedAt = SystemClock.uptimeMillis();
                DialogsBar.flushStock();
                DialogsBar.poke();
                DialogsBar.settle();
            } catch (Throwable thp10) {
                Util.err("dlgbar_preview_back", thp10);
            }
        }
    }

    public static final class PreviewClose extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                View view = DialogsBar.ST.barRef.get();
                if (view == null) {
                    return;
                }
                final int iCurrent = Lifecycle.current();
                Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsBarHooks.PreviewClose.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (Lifecycle.valid(iCurrent)) {
                                DialogsBar.flushStock();
                            }
                        } catch (Throwable unused) {
                        }
                    }
                };
                view.postDelayed(runnable, 150L);
                view.postDelayed(runnable, 450L);
                view.postDelayed(runnable, 900L);
            } catch (Throwable thp11) {
                Util.err("dlgbar_preview_close2", thp11);
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                DialogsBar.ST.peekClosedAt = SystemClock.uptimeMillis();
                DialogsBar.flushStock();
                DialogsBar.poke();
                DialogsBar.settle();
            } catch (Throwable thp12) {
                Util.err("dlgbar_preview_close", thp12);
            }
        }
    }

    public static final class ScrimOff extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsBar.ST.dotsOpening && methodHookParam.thisObject != null) {
                    DialogsBar.ST.lastIo = methodHookParam.thisObject;
                    Reflect.call(methodHookParam.thisObject, "setDrawScrim", Boolean.FALSE);
                }
            } catch (Throwable thp13) {
                Util.err("dlgbar_scrim", thp13);
            }
        }
    }

    public static final class TitleDraw extends XC_MethodHook {
        private final DialogsBar.Clip clip = new DialogsBar.Clip();
        private boolean used;

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (this.used) {
                this.used = false;
                try {
                    this.clip.end((Canvas) methodHookParam.args[0]);
                } catch (Throwable unused) {
                }
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            this.used = false;
            try {
                Object obj = methodHookParam.thisObject;
                if (DialogsBar.ST.ownTitle && DialogsBar.ST.statusDr != null && !DialogsBar.isBarTitle(obj) && (obj instanceof View) && DialogsBar.centering() && Reflect.call(obj, "getRightDrawable", new Object[0]) == DialogsBar.ST.statusDr) {
                    methodHookParam.setResult((Object) null);
                    return;
                }
                if (DialogsBar.isBarTitle(obj) && DialogsBar.centering()) {
                    View view = (View) obj;
                    float alpha = (view.getAlpha() * 5.0f) + (view.getTranslationX() * 0.011f) + (view.getTranslationY() * 0.019f) + (view.getScaleX() * 3.0f) + (view.getLeft() * 7.0E-4f) + (DialogsBar.textOf(view).hashCode() * 1.3E-6f);
                    if (alpha != DialogsBar.ST.lastTitleSig) {
                        DialogsBar.ST.lastTitleSig = alpha;
                        DialogsBar.poke();
                    }
                    if (DialogsBar.ST.ownTitle) {
                        methodHookParam.setResult((Object) null);
                    } else {
                        this.clip.begin((Canvas) methodHookParam.args[0], view);
                        this.used = this.clip.layer >= 0;
                    }
                }
            } catch (Throwable thp14) {
                this.used = false;
                Util.err("dlgbar_title", thp14);
            }
        }
    }

    public static final class TitleSizeHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof Integer) && DialogsBar.ST.barIos && DialogsBar.isBarTitle(methodHookParam.thisObject) && DialogsBar.centering() && ((Integer) methodHookParam.args[0]).intValue() != 17) {
                    methodHookParam.args[0] = 17;
                }
            } catch (Throwable thp15) {
                Util.err("dlgbar_tsize", thp15);
            }
        }
    }

    private DialogsBarHooks() {
    }
}
