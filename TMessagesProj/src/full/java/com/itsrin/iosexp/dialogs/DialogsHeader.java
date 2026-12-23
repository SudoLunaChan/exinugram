package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Member;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsHeader {
    private static final String ACT = "org.telegram.ui.DialogsActivity";
    private static final String CV = "org.telegram.ui.DialogsActivity$ContentView";
    private static final ArrayList<Pending> PENDING = new ArrayList<>();
    private static Class<?> actionBarCls;
    static boolean inBarDraw;
    private static Class<?> snflCls;
    private static int zeroNext;

    public static final class AfterDispatch extends XC_MethodHook {
        public AfterDispatch() {
            super(-10000);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length > 0 && (methodHookParam.args[0] instanceof Canvas)) {
                    DialogsHeader.flush(methodHookParam.thisObject, (Canvas) methodHookParam.args[0]);
                    if (methodHookParam.thisObject instanceof View) {
                        DialogsForward.overflow((View) methodHookParam.thisObject, (Canvas) methodHookParam.args[0]);
                    }
                }
            } catch (Throwable thp1) {
                Util.err("dlg_after", thp1);
            }
            int unused = DialogsHeader.zeroNext = 0;
        }
    }

    public static final class BarDraw extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            DialogsHeader.inBarDraw = false;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            DialogsHeader.inBarDraw = true;
        }
    }

    public static final class BlurRect extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object[] objArr;
            try {
                if (!DialogsHeader.on() || DialogsHeader.capturing() || (objArr = methodHookParam.args) == null || objArr.length < 5 || !(objArr[2] instanceof Rect) || !(objArr[3] instanceof Paint)) {
                    return;
                }
                Pending pending = new Pending();
                pending.owner = methodHookParam.thisObject;
                pending.method = methodHookParam.method;
                pending.y = ((Number) objArr[1]).floatValue();
                pending.rect = new Rect((Rect) objArr[2]);
                pending.paint = (Paint) objArr[3];
                Object obj = objArr[4];
                pending.top = (obj instanceof Boolean) && ((Boolean) obj).booleanValue();
                if (DialogsHeader.inBarDraw) {
                    DialogsHeader.drawEdge(pending, (Canvas) objArr[0]);
                    methodHookParam.setResult((Object) null);
                    return;
                }
                synchronized (DialogsHeader.PENDING) {
                    try {
                        if (DialogsHeader.PENDING.size() > 4) {
                            DialogsHeader.PENDING.clear();
                        }
                        DialogsHeader.PENDING.add(pending);
                    } catch (Throwable thp2) {
                        throw thp2;
                    }
                }
                methodHookParam.setResult((Object) null);
            } catch (Throwable th2) {
                Util.err("dlg_blurRect", th2);
            }
        }
    }

    public static final class DrawChild extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            int unused = DialogsHeader.zeroNext = 0;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsHeader.on() && !DialogsHeader.capturing()) {
                    Object obj = methodHookParam.args[1];
                    if (DialogsHeader.isViewPage(obj)) {
                        int unused = DialogsHeader.zeroNext = 1;
                    } else if ((obj instanceof View) && DialogsHeader.veil((View) obj)) {
                        methodHookParam.setResult(Boolean.FALSE);
                    } else if (DialogsHeader.isActionBar(obj)) {
                        DialogsBar.pre((View) obj);
                        DialogsHeader.flush(methodHookParam.thisObject, (Canvas) methodHookParam.args[0]);
                    }
                }
            } catch (Throwable thp3) {
                int unused2 = DialogsHeader.zeroNext = 0;
                Util.err("dlg_drawChild", thp3);
            }
        }
    }

    public static final class FullHeight extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (DialogsHeader.zeroNext > 0) {
                DialogsHeader.access$210();
                methodHookParam.setResult(0);
            }
        }
    }

    public static final class NoShadow extends XC_MethodHook {
        public NoShadow() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (DialogsHeader.on()) {
                methodHookParam.setResult((Object) null);
            }
        }
    }

    private static final class Pending {
        public Member method;
        public Object owner;
        public Paint paint;
        public Rect rect;
        public boolean top;
        public float y;

        private Pending() {
        }
    }

    private DialogsHeader() {
    }

    static int access$210() {
        int i = zeroNext;
        zeroNext = i - 1;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean capturing() {
        try {
            if (snflCls == null) {
                snflCls = Reflect.cls("org.telegram.ui.Components.SizeNotifierFrameLayout");
            }
            Class<?> cls = snflCls;
            Object obj = cls == null ? null : Reflect.getStatic(cls, "drawingBlur");
            return (obj instanceof Boolean) && ((Boolean) obj).booleanValue();
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean capturingNow() {
        return capturing();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void drawEdge(Pending pending, Canvas canvas) {
        int iIntValue = 0;
        try {
            Object obj = Reflect.getStatic(Reflect.cls(HeaderLayout.AU_NAME), "statusBarHeight");
            iIntValue = obj instanceof Number ? ((Number) obj).intValue() : 0;
        } catch (Throwable unused) {
        }
        int iSafeInt = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), Util.dp(56.0d));
        Rect rect = new Rect(pending.rect);
        int iMax = Math.max(0, rect.top);
        int i = iSafeInt + iIntValue + iMax;
        try {
            Object obj2 = Reflect.get(pending.owner, "this$0");
            if (EdgeBlur.on() && obj2 != null) {
                Object obj3 = Reflect.get(obj2, "iBlur3SourceGlassFrosted");
                Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.SharedConfig"), "chatBlurEnabled", new Object[0]);
                if (obj3 != null && ((!(objCallStatic instanceof Boolean) || ((Boolean) objCallStatic).booleanValue()) && EdgeBlur.applySource(canvas, obj3, rect.left, iMax, rect.right, i + Util.dp(0.0d), pending.paint.getColor(), 56, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP))) {
                    return;
                }
            }
        } catch (Throwable thp4) {
            Util.err("dlg_edge_src", thp4);
        }
        rect.bottom = i;
        Object[] objArr = {canvas, Float.valueOf(pending.y), rect, pending.paint, Boolean.valueOf(pending.top)};
        if (EdgeBlur.on() && EdgeBlur.apply(canvas, pending.method, pending.owner, objArr, Util.dp(0.0d), 0)) {
            return;
        }
        try {
            XposedBridge.invokeOriginalMethod(pending.method, pending.owner, objArr);
        } catch (Throwable th2) {
            Util.err("dlg_edge_plain", th2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void flush(Object obj, Canvas canvas) {
        ArrayList<Pending> arrayList = new ArrayList();
        ArrayList<Pending> arrayList2 = PENDING;
        synchronized (arrayList2) {
            try {
                for (int size = arrayList2.size() - 1; size >= 0; size--) {
                    ArrayList<Pending> arrayList3 = PENDING;
                    if (arrayList3.get(size).owner == obj) {
                        arrayList.add(0, arrayList3.remove(size));
                    }
                }
            } catch (Throwable thp5) {
                throw thp5;
            }
        }
        for (Pending pending : arrayList) {
            int alpha = pending.paint.getAlpha();
            try {
                if (solidPaint(pending.owner, pending.paint)) {
                    XposedBridge.invokeOriginalMethod(pending.method, pending.owner, new Object[]{canvas, Float.valueOf(pending.y), pending.rect, pending.paint, Boolean.valueOf(pending.top)});
                } else if (pending.rect.top <= Util.dp(2.0d)) {
                    drawEdge(pending, canvas);
                }
            } catch (Throwable th2) {
                try {
                    Util.err("dlg_flush", th2);
                } catch (Throwable th3) {
                    pending.paint.setAlpha(alpha);
                    throw th3;
                }
            }
            pending.paint.setAlpha(alpha);
        }
    }

    public static int install() {
        if (Reflect.cls(ACT) == null) {
            return 0;
        }
        int iAll = Hooks.all(ACT, "drawHeaderShadow", new NoShadow()) + 0 + Hooks.all(HeaderLayout.AB_NAME, "dispatchDraw", new BarDraw());
        return Reflect.cls(CV) != null ? iAll + Hooks.all(CV, "drawChild", new DrawChild()) + Hooks.all(CV, "getActionBarFullHeight", new FullHeight()) + Hooks.all(CV, "drawBlurRect", new BlurRect()) + Hooks.all(CV, "dispatchDraw", new AfterDispatch()) : iAll;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isActionBar(Object obj) {
        if (actionBarCls == null) {
            actionBarCls = Reflect.cls(HeaderLayout.AB_NAME);
        }
        Class<?> cls = actionBarCls;
        return cls != null && cls.isInstance(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isViewPage(Object obj) {
        return obj != null && obj.getClass().getName().contains("DialogsActivity$ViewPage");
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_dialogs_header", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    private static boolean solidPaint(Object obj, Paint paint) {
        try {
            Object obj2 = Reflect.get(obj, "this$0");
            Object obj3 = obj2 == null ? null : Reflect.get(obj2, "actionBarSearchPaint");
            return obj3 != null && obj3 == paint;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void unloadAll() {
        ArrayList<Pending> arrayList = PENDING;
        synchronized (arrayList) {
            try {
                arrayList.clear();
            } catch (Throwable thp6) {
                throw thp6;
            }
        }
        zeroNext = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean veil(View view) {
        return on() && !capturing() && view.getClass().getName().endsWith("DialogsActivityTopBubblesFadeView");
    }
}
