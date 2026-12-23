package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsSelectionHooks {

    public static final class AfterContent extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object obj;
            try {
                Object obj2 = methodHookParam.thisObject;
                if (!(obj2 instanceof View) || methodHookParam.args == null || methodHookParam.args.length == 0 || !(methodHookParam.args[0] instanceof Canvas) || DialogsHeader.capturingNow() || (obj = Reflect.get(obj2, "this$0")) == null || DialogsSelection.arc((View) obj2, obj, (Canvas) methodHookParam.args[0])) {
                    return;
                }
                DialogsSelection.overlay((View) obj2, obj, (Canvas) methodHookParam.args[0]);
            } catch (Throwable thp1) {
                Util.err("dlgsel_overlay_hook", thp1);
            }
        }
    }

    public static final class BackPress extends XC_MethodHook {
        /* JADX WARN: Code duplicated, block: B:15:0x0031  */
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            boolean z = false;
            try {
                if (DialogsSelection.editIdle() && methodHookParam.thisObject == DialogsSelection.ST.actRef.get()) {
                    if (methodHookParam.args != null && methodHookParam.args.length > 0) {
                        z = !(methodHookParam.args[0] instanceof Boolean) || ((Boolean) methodHookParam.args[0]).booleanValue();
                    }
                    if (z && SystemClock.uptimeMillis() - DialogsSelection.ST.editSince > 500) {
                        DialogsSelection.exitEdit(methodHookParam.thisObject);
                    }
                    methodHookParam.setResult((methodHookParam.method instanceof Method ? ((Method) methodHookParam.method).getReturnType() : null) == Boolean.TYPE ? Boolean.FALSE : null);
                }
            } catch (Throwable thp2) {
                Util.err("dlgsel_back", thp2);
            }
        }
    }

    public static final class CellChecked extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsSelection.on()) {
                    Object obj = Reflect.get(methodHookParam.thisObject, "checkBox");
                    if (obj instanceof View) {
                        float f = (DialogsSelection.ST.want || DialogsSelection.ST.prog > 0.002f) ? EdgeBlur.EDGE_EXTRA_DP : 1.0f;
                        if (((View) obj).getAlpha() != f) {
                            ((View) obj).setAlpha(f);
                        }
                    }
                }
            } catch (Throwable thp3) {
                Util.err("dlgsel_checked", thp3);
            }
        }
    }

    public static final class CellMeasure extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsSelection.ST.rowQ > 0 && methodHookParam.args != null && methodHookParam.args.length >= 1 && (methodHookParam.thisObject instanceof View)) {
                    View view = (View) methodHookParam.thisObject;
                    Class<?> cls = Reflect.cls("org.telegram.ui.DialogsActivity$DialogsRecyclerView");
                    if (cls != null && cls.isInstance(view.getParent()) && DialogsSelection.rowOk(view, (View) view.getParent())) {
                        methodHookParam.args[0] = Integer.valueOf(View.MeasureSpec.makeMeasureSpec(Math.max(0, View.MeasureSpec.getSize(((Integer) methodHookParam.args[0]).intValue()) - DialogsSelection.ST.rowQ), HeaderLayout.EXACTLY));
                    }
                }
            } catch (Throwable thp4) {
                Util.err("dlgsel_measure", thp4);
            }
        }
    }

    public static final class ListDraw extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsSelection.ST.needInv && (methodHookParam.thisObject instanceof View)) {
                    ((View) methodHookParam.thisObject).postInvalidateOnAnimation();
                }
            } catch (Throwable thp5) {
                Util.err("dlgsel_list_after", thp5);
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object obj;
            try {
                if (DialogsSelection.on() && (methodHookParam.thisObject instanceof View) && (obj = Reflect.get(methodHookParam.thisObject, "this$0")) != null) {
                    DialogsSelection.tick(obj, null);
                    DialogsSelection.applyRows((View) methodHookParam.thisObject);
                }
            } catch (Throwable thp6) {
                Util.err("dlgsel_list_before", thp6);
            }
        }
    }

    public static final class RowDraw extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length >= 2 && (methodHookParam.args[0] instanceof Canvas) && (methodHookParam.args[1] instanceof View)) {
                    boolean z = DialogsSelection.ST.prog > 0.002f;
                    if (z || DialogsSelection.ST.cbTouched) {
                        View view = (View) methodHookParam.args[1];
                        if (DialogsSelection.isDialogCell(view)) {
                            Object obj = Reflect.get(view, "checkBox");
                            if (obj instanceof View) {
                                float f = z ? EdgeBlur.EDGE_EXTRA_DP : 1.0f;
                                if (((View) obj).getAlpha() != f) {
                                    ((View) obj).setAlpha(f);
                                }
                                if (z) {
                                    DialogsSelection.ST.cbTouched = true;
                                    DialogsSelection.ST.cbGrace = 3;
                                }
                            }
                            if (z && (methodHookParam.thisObject instanceof View)) {
                                View view2 = (View) methodHookParam.thisObject;
                                if (DialogsSelection.rowOk(view, view2)) {
                                    long j = DialogsSelection.rowInfo(view, view2)[2];
                                    DialogsSelection.circle((Canvas) methodHookParam.args[0], view2, view, j, DialogsSelection.isSelected(j), DialogsSelection.dir(view2));
                                }
                            }
                        }
                    }
                }
            } catch (Throwable thp7) {
                Util.err("dlgsel_row", thp7);
            }
        }
    }

    public static final class TabsHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsSelection.ST.want && methodHookParam.args != null && methodHookParam.args.length == 1 && (methodHookParam.args[0] instanceof Boolean) && ((Boolean) methodHookParam.args[0]).booleanValue()) {
                    methodHookParam.args[0] = Boolean.FALSE;
                }
            } catch (Throwable thp8) {
                Util.err("dlgsel_tabs", thp8);
            }
        }
    }

    private DialogsSelectionHooks() {
    }
}
