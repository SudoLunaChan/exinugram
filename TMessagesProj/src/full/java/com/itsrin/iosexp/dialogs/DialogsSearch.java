package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsSearch {
    private static final float ANIM_MS = 300.0f;
    private static final String FSF = "org.telegram.ui.Components.FragmentSearchField";
    private static final float GAP_DP = 8.0f;
    private static final float ICON_GAP_CUT_DP = 6.0f;
    private static final String PID = "s_close";
    public static final DialogsSearchState ST = new DialogsSearchState();
    private static final double[] HIT_C = new double[4];
    private static final double[] HIT_S = new double[4];

    public static final class DrawHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                View view = (View) methodHookParam.thisObject;
                if (DialogsSearch.isDialogsField(view)) {
                    DialogsSearch.update(view);
                }
            } catch (Throwable thp1) {
                Util.err("dlgsearch_draw", thp1);
            }
        }
    }

    public static final class HintHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (DialogsSearch.on() && methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof CharSequence)) {
                    DialogsSearch.hints((CharSequence) methodHookParam.args[0]);
                    if (DialogsSearch.ST.stockHint == null || DialogsSearch.ST.newHint == null || !methodHookParam.args[0].toString().equals(DialogsSearch.ST.stockHint)) {
                        return;
                    }
                    methodHookParam.args[0] = DialogsSearch.ST.newHint;
                    DialogsSearch.ST.hintNow = DialogsSearch.ST.newHint;
                }
            } catch (Throwable thp2) {
                Util.err("dlgsearch_hint", thp2);
            }
        }
    }

    private DialogsSearch() {
    }

    private static void fireClose() {
        DialogsSearchState dialogsSearchState = ST;
        View view = dialogsSearchState.fRef.get();
        final TextView textView = dialogsSearchState.editRef.get();
        if (view == null || textView == null) {
            return;
        }
        ViewParent parent = view.getParent();
        final Object obj = parent == null ? null : Reflect.get(parent, "this$0");
        final int iCurrent = Lifecycle.current();
        textView.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsSearch.2
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(iCurrent)) {
                    try {
                        Object obj2 = obj;
                        Object obj3 = null;
                        Object obj4 = obj2 == null ? null : Reflect.get(obj2, "searchViewPager");
                        if (obj4 != null && StateMap.truthy(Reflect.call(obj4, "actionModeShowing", new Object[0]))) {
                            Reflect.call(obj4, "hideActionMode", new Object[0]);
                            return;
                        }
                        textView.setText("");
                        Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "hideKeyboard", textView);
                        textView.clearFocus();
                        Object obj5 = obj;
                        if (obj5 != null) {
                            obj3 = Reflect.get(obj5, "fragmentSearchFieldWatcher");
                        }
                        if (obj3 != null) {
                            Reflect.call(obj3, "toggleSearch", Boolean.FALSE);
                        }
                        DialogsBar.settle();
                    } catch (Throwable thp3) {
                        Util.err("dlgsearch_close", thp3);
                    }
                }
            }
        });
    }

    private static void geometry(View view) {
        if (view != null) {
            DialogsSearchState dialogsSearchState = ST;
            if (dialogsSearchState.so >= 0.5f && dialogsSearchState.padR0 >= 0) {
                int width = view.getWidth();
                int height = view.getHeight();
                int paddingTop = view.getPaddingTop();
                int paddingBottom = view.getPaddingBottom();
                float f = (height - paddingTop) - paddingBottom;
                float f2 = dialogsSearchState.rtlNow ? dialogsSearchState.padL0 : (width - dialogsSearchState.padR0) - f;
                float f3 = dialogsSearchState.rtlNow ? dialogsSearchState.padL0 + f : width - dialogsSearchState.padR0;
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                double[] dArr = HIT_C;
                int i = iArr[0];
                dArr[0] = i + f2;
                int i2 = iArr[1];
                dArr[1] = paddingTop + i2;
                dArr[2] = i + f3;
                dArr[3] = (i2 + height) - paddingBottom;
                dialogsSearchState.hitC = true;
                return;
            }
        }
        ST.hitC = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hints(CharSequence charSequence) {
        String string = charSequence == null ? null : charSequence.toString();
        DialogsSearchState dialogsSearchState = ST;
        if (dialogsSearchState.stockHint == null || !(string == null || string.equals(dialogsSearchState.stockHint) || string.equals(dialogsSearchState.newHint))) {
            String str = str("SearchChats");
            String str2 = str("Search");
            if (str == null || str2 == null) {
                return;
            }
            dialogsSearchState.stockHint = str;
            dialogsSearchState.newHint = str2;
        }
    }

    private static boolean in(double[] dArr, MotionEvent motionEvent, double d) {
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        double d2 = rawX;
        if (d2 < dArr[0] - d || d2 > dArr[2] + d) {
            return false;
        }
        double d3 = rawY;
        return d3 >= dArr[1] - d && d3 <= dArr[3] + d;
    }

    public static int install() {
        if (Reflect.cls(FSF) == null) {
            return 0;
        }
        return Hooks.all(FSF, "setHintText", new HintHook()) + 0 + Hooks.all(FSF, "dispatchDraw", new DrawHook());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isDialogsField(View view) {
        try {
            ViewParent parent = view.getParent();
            return parent != null && parent.getClass().getName().startsWith("org.telegram.ui.DialogsActivity");
        } catch (Throwable unused) {
            return false;
        }
    }

    private static boolean live() {
        DialogsSearchState dialogsSearchState = ST;
        View view = dialogsSearchState.fRef.get();
        return view != null && view.isShown() && view.getAlpha() > 0.4f && on() && searchActive(dialogsSearchState.actRef.get(), dialogsSearchState.editRef.get());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean on() {
        return DialogsBar.on();
    }

    /* JADX WARN: Code duplicated, block: B:37:0x00a8 A[Catch: all -> 0x032d, TryCatch #1 {all -> 0x032d, blocks: (B:3:0x0004, B:5:0x0010, B:7:0x0014, B:9:0x001a, B:12:0x0022, B:14:0x0028, B:17:0x0035, B:21:0x0063, B:23:0x0069, B:25:0x006f, B:28:0x0077, B:30:0x007f, B:31:0x0087, B:35:0x0099, B:37:0x00a8, B:41:0x00ee, B:42:0x00f0, B:44:0x00f6, B:47:0x0102, B:49:0x0108, B:52:0x010f, B:55:0x0122, B:57:0x0147, B:58:0x0155, B:61:0x0164, B:63:0x01bc, B:64:0x01c4, B:66:0x01f8, B:68:0x0287, B:70:0x0292, B:72:0x0298, B:76:0x02ba, B:46:0x00fc, B:32:0x008a, B:34:0x0090, B:20:0x0050), top: B:85:0x0004 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00eb  */
    /* JADX WARN: Code duplicated, block: B:40:0x00ed  */
    /* JADX WARN: Code duplicated, block: B:46:0x00fc A[Catch: all -> 0x032d, TryCatch #1 {all -> 0x032d, blocks: (B:3:0x0004, B:5:0x0010, B:7:0x0014, B:9:0x001a, B:12:0x0022, B:14:0x0028, B:17:0x0035, B:21:0x0063, B:23:0x0069, B:25:0x006f, B:28:0x0077, B:30:0x007f, B:31:0x0087, B:35:0x0099, B:37:0x00a8, B:41:0x00ee, B:42:0x00f0, B:44:0x00f6, B:47:0x0102, B:49:0x0108, B:52:0x010f, B:55:0x0122, B:57:0x0147, B:58:0x0155, B:61:0x0164, B:63:0x01bc, B:64:0x01c4, B:66:0x01f8, B:68:0x0287, B:70:0x0292, B:72:0x0298, B:76:0x02ba, B:46:0x00fc, B:32:0x008a, B:34:0x0090, B:20:0x0050), top: B:85:0x0004 }] */
    /* JADX WARN: Code duplicated, block: B:57:0x0147 A[Catch: all -> 0x032d, TryCatch #1 {all -> 0x032d, blocks: (B:3:0x0004, B:5:0x0010, B:7:0x0014, B:9:0x001a, B:12:0x0022, B:14:0x0028, B:17:0x0035, B:21:0x0063, B:23:0x0069, B:25:0x006f, B:28:0x0077, B:30:0x007f, B:31:0x0087, B:35:0x0099, B:37:0x00a8, B:41:0x00ee, B:42:0x00f0, B:44:0x00f6, B:47:0x0102, B:49:0x0108, B:52:0x010f, B:55:0x0122, B:57:0x0147, B:58:0x0155, B:61:0x0164, B:63:0x01bc, B:64:0x01c4, B:66:0x01f8, B:68:0x0287, B:70:0x0292, B:72:0x0298, B:76:0x02ba, B:46:0x00fc, B:32:0x008a, B:34:0x0090, B:20:0x0050), top: B:85:0x0004 }] */
    /* JADX WARN: Code duplicated, block: B:61:0x0164 A[Catch: all -> 0x032d, TRY_ENTER, TryCatch #1 {all -> 0x032d, blocks: (B:3:0x0004, B:5:0x0010, B:7:0x0014, B:9:0x001a, B:12:0x0022, B:14:0x0028, B:17:0x0035, B:21:0x0063, B:23:0x0069, B:25:0x006f, B:28:0x0077, B:30:0x007f, B:31:0x0087, B:35:0x0099, B:37:0x00a8, B:41:0x00ee, B:42:0x00f0, B:44:0x00f6, B:47:0x0102, B:49:0x0108, B:52:0x010f, B:55:0x0122, B:57:0x0147, B:58:0x0155, B:61:0x0164, B:63:0x01bc, B:64:0x01c4, B:66:0x01f8, B:68:0x0287, B:70:0x0292, B:72:0x0298, B:76:0x02ba, B:46:0x00fc, B:32:0x008a, B:34:0x0090, B:20:0x0050), top: B:85:0x0004 }] */
    /* JADX WARN: Code duplicated, block: B:63:0x01bc A[Catch: all -> 0x032d, TryCatch #1 {all -> 0x032d, blocks: (B:3:0x0004, B:5:0x0010, B:7:0x0014, B:9:0x001a, B:12:0x0022, B:14:0x0028, B:17:0x0035, B:21:0x0063, B:23:0x0069, B:25:0x006f, B:28:0x0077, B:30:0x007f, B:31:0x0087, B:35:0x0099, B:37:0x00a8, B:41:0x00ee, B:42:0x00f0, B:44:0x00f6, B:47:0x0102, B:49:0x0108, B:52:0x010f, B:55:0x0122, B:57:0x0147, B:58:0x0155, B:61:0x0164, B:63:0x01bc, B:64:0x01c4, B:66:0x01f8, B:68:0x0287, B:70:0x0292, B:72:0x0298, B:76:0x02ba, B:46:0x00fc, B:32:0x008a, B:34:0x0090, B:20:0x0050), top: B:85:0x0004 }] */
    /* JADX WARN: Code duplicated, block: B:67:0x0280  */
    public static void overlay(Object obj, Canvas canvas, Object obj2) {
        float fMax;
        View view;
        StateMap stateMap;
        float left;
        float top;
        float alpha;
        float f;
        float f2;
        String str;
        DialogsSearchState dialogsSearchState;
        StateMap stateMapInfo;
        boolean z;
        try {
            DialogsSearchState dialogsSearchState2 = ST;
            View view2 = dialogsSearchState2.fRef.get();
            if (view2 != null && (obj instanceof View) && view2.getParent() == obj && on() && view2.getVisibility() == 0 && view2.getAlpha() >= 0.02f) {
                update(view2);
                TextView textView = dialogsSearchState2.editRef.get();
                long jNanoTime = System.nanoTime();
                long j = dialogsSearchState2.lastOv;
                float f3 = EdgeBlur.EDGE_EXTRA_DP;
                float fMax2 = j == 0 ? 16.0f : Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(64.0f, (jNanoTime - dialogsSearchState2.lastOv) / 1000000.0f));
                dialogsSearchState2.lastOv = jNanoTime;
                if (textView != null && dialogsSearchState2.gE > 0.5f && textView.length() > 0) {
                    f3 = 1.0f;
                }
                if (dialogsSearchState2.clr >= f3) {
                    if (dialogsSearchState2.clr > f3) {
                        fMax = Math.max(f3, dialogsSearchState2.clr - (fMax2 / 140.0f));
                    }
                    dialogsSearchState2.hitS = false;
                    if (dialogsSearchState2.clr > 0.01f) {
                        dialogsSearchState2.sxCx = dialogsSearchState2.sxBaseX;
                        int[] iArr = new int[2];
                        view2.getLocationOnScreen(iArr);
                        float fDp = Util.dp(16.0d);
                        double[] dArr = HIT_S;
                        dArr[0] = (iArr[0] + dialogsSearchState2.sxCx) - fDp;
                        dArr[1] = (iArr[1] + dialogsSearchState2.sxCy) - fDp;
                        dArr[2] = iArr[0] + dialogsSearchState2.sxCx + fDp;
                        dArr[3] = iArr[1] + dialogsSearchState2.sxCy + fDp;
                        if (dialogsSearchState2.clr > 0.3f) {
                            z = true;
                        } else {
                            z = false;
                        }
                        dialogsSearchState2.hitS = z;
                    }
                    if (dialogsSearchState2.clr == f3 || dialogsSearchState2.gE > 0.5f) {
                        ((View) obj).postInvalidateOnAnimation();
                    }
                    if ((dialogsSearchState2.gE < 0.01f || dialogsSearchState2.clr >= 0.01f) && Math.abs(view2.getScaleX() - 1.0f) <= 0.02f) {
                        view = (View) obj;
                        DialogsBar.ctx(view, obj2);
                        stateMap = DialogsBar.I;
                        left = view2.getLeft() + view2.getTranslationX();
                        top = view2.getTop() + view2.getTranslationY();
                        alpha = view2.getAlpha();
                        if (dialogsSearchState2.pg == null) {
                            dialogsSearchState2.pg = new Paint(1);
                            dialogsSearchState2.pg.setStrokeCap(Paint.Cap.ROUND);
                        }
                        if (dialogsSearchState2.gE > 0.01f) {
                            f = left;
                            f2 = top;
                            str = "key_actionBarDefaultIcon";
                            double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, PID, dialogsSearchState2.gL + left, dialogsSearchState2.gT + top, dialogsSearchState2.gR + left, dialogsSearchState2.gB + top, false);
                            double[] dArrLqContent = LiquidPress.lqContent(stateMap, PID, dialogsSearchState2.gD);
                            int iRint = (int) Math.rint(dArrLqRect[0]);
                            int iRint2 = (int) Math.rint(dArrLqRect[1]);
                            int iRint3 = (int) Math.rint(dArrLqRect[2]);
                            int iRint4 = (int) Math.rint(dArrLqRect[3]);
                            stateMapInfo = stateMap.info("hx");
                            if (stateMapInfo == null) {
                                stateMapInfo = new StateMap();
                                stateMap.put("hx", stateMapInfo);
                            }
                            GlassPill.drawPill(stateMapInfo, view, obj2, canvas, iRint, iRint2, iRint3, iRint4, true, dialogsSearchState2.gE * alpha, null);
                            try {
                                LiquidPress.lqHighlight(stateMap, view, canvas, PID, iRint, iRint2, iRint3, iRint4, 1.0d, false);
                            } catch (Throwable unused) {
                            }
                            DialogsSearchState dialogsSearchState3 = ST;
                            float f4 = f + ((dialogsSearchState3.gL + dialogsSearchState3.gR) / 2.0f) + ((float) dArrLqContent[1]);
                            float f5 = f2 + ((dialogsSearchState3.gT + dialogsSearchState3.gB) / 2.0f) + ((float) dArrLqContent[2]);
                            float fDp2 = ((float) (((double) Util.dp(5.6d)) * (((double) dialogsSearchState3.gD) / ((double) Util.dp(46.0d))))) * ((float) dArrLqContent[0]);
                            int iThemeColor = Util.themeColor(str, -1);
                            dialogsSearchState3.pg.setStyle(Paint.Style.STROKE);
                            dialogsSearchState3.pg.setStrokeWidth(Util.dp(2.0d) * ((float) dArrLqContent[0]));
                            dialogsSearchState3.pg.setColor((iThemeColor & 16777215) | (Math.round((dialogsSearchState3.gE * 255.0f) * alpha) << 24));
                            float f6 = f4 - fDp2;
                            float f7 = f5 - fDp2;
                            float f8 = f4 + fDp2;
                            float f9 = fDp2 + f5;
                            canvas.drawLine(f6, f7, f8, f9, dialogsSearchState3.pg);
                            canvas.drawLine(f6, f9, f8, f7, dialogsSearchState3.pg);
                        } else {
                            f = left;
                            f2 = top;
                            str = "key_actionBarDefaultIcon";
                        }
                        dialogsSearchState = ST;
                        if (dialogsSearchState.clr > 0.01f || dialogsSearchState.sxF != view2) {
                        }
                        float f10 = f + dialogsSearchState.sxCx;
                        float f11 = f2 + dialogsSearchState.sxCy;
                        float f12 = dialogsSearchState.clr * alpha;
                        int iThemeColor2 = Util.themeColor(str, -1);
                        int i = Util.lum(iThemeColor2) > 127.0d ? -12961220 : -1;
                        float f13 = dialogsSearchState.sxR * 2.0f;
                        dialogsSearchState.pg.setStyle(Paint.Style.FILL);
                        dialogsSearchState.pg.setColor((iThemeColor2 & 16777215) | (Math.round(235.0f * f12) << 24));
                        canvas.drawCircle(f10, f11, dialogsSearchState.sxR, dialogsSearchState.pg);
                        float f14 = 0.17f * f13;
                        dialogsSearchState.pg.setStyle(Paint.Style.STROKE);
                        dialogsSearchState.pg.setStrokeCap(Paint.Cap.ROUND);
                        dialogsSearchState.pg.setStrokeWidth(f13 * 0.11f);
                        dialogsSearchState.pg.setColor((Math.round(f12 * 255.0f) << 24) | (i & 16777215));
                        float f15 = f10 - f14;
                        float f16 = f11 - f14;
                        float f17 = f10 + f14;
                        float f18 = f14 + f11;
                        canvas.drawLine(f15, f16, f17, f18, dialogsSearchState.pg);
                        canvas.drawLine(f15, f18, f17, f16, dialogsSearchState.pg);
                        return;
                    }
                    return;
                }
                fMax = Math.min(f3, dialogsSearchState2.clr + (fMax2 / 140.0f));
                dialogsSearchState2.clr = fMax;
                dialogsSearchState2.hitS = false;
                if (dialogsSearchState2.clr > 0.01f) {
                    dialogsSearchState2.sxCx = dialogsSearchState2.sxBaseX;
                    int[] iArr2 = new int[2];
                    view2.getLocationOnScreen(iArr2);
                    float fDp3 = Util.dp(16.0d);
                    double[] dArr2 = HIT_S;
                    dArr2[0] = (iArr2[0] + dialogsSearchState2.sxCx) - fDp3;
                    dArr2[1] = (iArr2[1] + dialogsSearchState2.sxCy) - fDp3;
                    dArr2[2] = iArr2[0] + dialogsSearchState2.sxCx + fDp3;
                    dArr2[3] = iArr2[1] + dialogsSearchState2.sxCy + fDp3;
                    if (dialogsSearchState2.clr > 0.3f) {
                        z = true;
                    } else {
                        z = false;
                    }
                    dialogsSearchState2.hitS = z;
                }
                if (dialogsSearchState2.clr == f3) {
                    ((View) obj).postInvalidateOnAnimation();
                } else {
                    ((View) obj).postInvalidateOnAnimation();
                }
                if (dialogsSearchState2.gE < 0.01f) {
                }
                view = (View) obj;
                DialogsBar.ctx(view, obj2);
                stateMap = DialogsBar.I;
                left = view2.getLeft() + view2.getTranslationX();
                top = view2.getTop() + view2.getTranslationY();
                alpha = view2.getAlpha();
                if (dialogsSearchState2.pg == null) {
                    dialogsSearchState2.pg = new Paint(1);
                    dialogsSearchState2.pg.setStrokeCap(Paint.Cap.ROUND);
                }
                if (dialogsSearchState2.gE > 0.01f) {
                    f = left;
                    f2 = top;
                    str = "key_actionBarDefaultIcon";
                    double[] dArrLqRect2 = LiquidPress.lqRect(stateMap, view, PID, dialogsSearchState2.gL + left, dialogsSearchState2.gT + top, dialogsSearchState2.gR + left, dialogsSearchState2.gB + top, false);
                    double[] dArrLqContent2 = LiquidPress.lqContent(stateMap, PID, dialogsSearchState2.gD);
                    int iRint5 = (int) Math.rint(dArrLqRect2[0]);
                    int iRint6 = (int) Math.rint(dArrLqRect2[1]);
                    int iRint7 = (int) Math.rint(dArrLqRect2[2]);
                    int iRint8 = (int) Math.rint(dArrLqRect2[3]);
                    stateMapInfo = stateMap.info("hx");
                    if (stateMapInfo == null) {
                        stateMapInfo = new StateMap();
                        stateMap.put("hx", stateMapInfo);
                    }
                    GlassPill.drawPill(stateMapInfo, view, obj2, canvas, iRint5, iRint6, iRint7, iRint8, true, dialogsSearchState2.gE * alpha, null);
                    LiquidPress.lqHighlight(stateMap, view, canvas, PID, iRint5, iRint6, iRint7, iRint8, 1.0d, false);
                    DialogsSearchState dialogsSearchState4 = ST;
                    float f19 = f + ((dialogsSearchState4.gL + dialogsSearchState4.gR) / 2.0f) + ((float) dArrLqContent2[1]);
                    float f20 = f2 + ((dialogsSearchState4.gT + dialogsSearchState4.gB) / 2.0f) + ((float) dArrLqContent2[2]);
                    float fDp4 = ((float) (((double) Util.dp(5.6d)) * (((double) dialogsSearchState4.gD) / ((double) Util.dp(46.0d))))) * ((float) dArrLqContent2[0]);
                    int iThemeColor3 = Util.themeColor(str, -1);
                    dialogsSearchState4.pg.setStyle(Paint.Style.STROKE);
                    dialogsSearchState4.pg.setStrokeWidth(Util.dp(2.0d) * ((float) dArrLqContent2[0]));
                    dialogsSearchState4.pg.setColor((iThemeColor3 & 16777215) | (Math.round((dialogsSearchState4.gE * 255.0f) * alpha) << 24));
                    float f21 = f19 - fDp4;
                    float f22 = f20 - fDp4;
                    float f23 = f19 + fDp4;
                    float f24 = fDp4 + f20;
                    canvas.drawLine(f21, f22, f23, f24, dialogsSearchState4.pg);
                    canvas.drawLine(f21, f24, f23, f22, dialogsSearchState4.pg);
                } else {
                    f = left;
                    f2 = top;
                    str = "key_actionBarDefaultIcon";
                }
                dialogsSearchState = ST;
                if (dialogsSearchState.clr > 0.01f) {
                }
            }
        } catch (Throwable thp4) {
            Util.err("dlgsearch_overlay", thp4);
        }
    }

    private static void reset(View view) {
        try {
            DialogsSearchState dialogsSearchState = ST;
            if (dialogsSearchState.wasOn) {
                dialogsSearchState.wasOn = false;
                Object obj = Reflect.get(view, "editText");
                Object obj2 = Reflect.get(view, "searchIcon");
                Object obj3 = Reflect.get(view, "closeIcon");
                if (obj instanceof View) {
                    ((View) obj).setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                }
                if (obj2 instanceof View) {
                    ((View) obj2).setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                }
                if (obj3 instanceof View) {
                    ((View) obj3).setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                }
                if (dialogsSearchState.padR0 >= 0 && (view.getPaddingRight() != dialogsSearchState.padR0 || view.getPaddingLeft() != dialogsSearchState.padL0)) {
                    view.setPadding(dialogsSearchState.padL0, view.getPaddingTop(), dialogsSearchState.padR0, view.getPaddingBottom());
                }
                dialogsSearchState.so = EdgeBlur.EDGE_EXTRA_DP;
                dialogsSearchState.clr = EdgeBlur.EDGE_EXTRA_DP;
                dialogsSearchState.hitC = false;
                dialogsSearchState.hitS = false;
                dialogsSearchState.pressed = 0;
                if (obj3 instanceof View) {
                    ((View) obj3).setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                    ((View) obj3).setScaleX(1.0f);
                    ((View) obj3).setScaleY(1.0f);
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static boolean searchActive(Object obj, TextView textView) {
        if (obj != null) {
            try {
                if (StateMap.truthy(Reflect.get(obj, "searching")) || StateMap.truthy(Reflect.get(obj, "searchIsShowed"))) {
                    return true;
                }
            } catch (Throwable unused) {
            }
        }
        return textView != null && textView.isFocused();
    }

    private static String str(String str) {
        try {
            Object obj = Reflect.getStatic(Reflect.cls("org.telegram.messenger.R$string"), str);
            if (!(obj instanceof Number)) {
                return null;
            }
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", Integer.valueOf(((Number) obj).intValue()));
            if (!(objCallStatic instanceof CharSequence) || objCallStatic.toString().length() <= 0) {
                return null;
            }
            return objCallStatic.toString();
        } catch (Throwable unused) {
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0071 A[Catch: all -> 0x00ee, TryCatch #0 {all -> 0x00ee, blocks: (B:3:0x0005, B:6:0x0015, B:9:0x001e, B:11:0x0027, B:13:0x0036, B:20:0x0081, B:14:0x0071, B:16:0x0075, B:18:0x007d, B:23:0x0086, B:27:0x008d, B:29:0x0091, B:31:0x0098, B:36:0x00a1, B:38:0x00a7, B:40:0x00ae, B:44:0x00b7, B:46:0x00c4, B:48:0x00ca, B:50:0x00d7, B:52:0x00e5), top: B:57:0x0005 }] */
    public static boolean touch(MotionEvent motionEvent, int i) {
        try {
            DialogsSearchState dialogsSearchState = ST;
            View view = dialogsSearchState.fRef.get();
            if (i == 0) {
                dialogsSearchState.pressed = 0;
                if (!live()) {
                    return false;
                }
                geometry(view);
                if (!dialogsSearchState.hitC) {
                    if (dialogsSearchState.hitS) {
                    }
                    return false;
                }
                double[] dArr = HIT_C;
                if (in(dArr, motionEvent, Util.dp(4.0d))) {
                    dialogsSearchState.pressed = 1;
                    LiquidPress.lqUp(DialogsBar.I, PID);
                    double rawX = motionEvent.getRawX();
                    double d = dArr[0];
                    LiquidPress.lqDown(DialogsBar.I, PID, motionEvent.getRawX(), motionEvent.getRawY(), Math.max(0.0d, Math.min(1.0d, (rawX - d) / Math.max(1.0d, dArr[2] - d))), dArr[2] - dArr[0]);
                } else {
                    if (dialogsSearchState.hitS || !in(HIT_S, motionEvent, 0.0d)) {
                        return false;
                    }
                    dialogsSearchState.pressed = 2;
                }
                if (view != null) {
                    view.postInvalidateOnAnimation();
                }
                return true;
            }
            if (dialogsSearchState.pressed == 0) {
                return false;
            }
            if (i == 2) {
                if (dialogsSearchState.pressed == 1) {
                    LiquidPress.lqMoveTo(DialogsBar.I, PID, motionEvent);
                }
                if (view != null) {
                    view.postInvalidateOnAnimation();
                }
                return true;
            }
            if (i == 1 || i == 3) {
                int i2 = dialogsSearchState.pressed;
                dialogsSearchState.pressed = 0;
                if (i2 == 1) {
                    LiquidPress.lqUp(DialogsBar.I, PID);
                }
                if (view != null) {
                    view.postInvalidateOnAnimation();
                }
                if (i == 1) {
                    if (i2 == 1 && in(HIT_C, motionEvent, Util.dp(10.0d))) {
                        fireClose();
                    } else if (i2 == 2 && in(HIT_S, motionEvent, Util.dp(10.0d))) {
                        final TextView textView = dialogsSearchState.editRef.get();
                        final int iCurrent = Lifecycle.current();
                        if (textView != null) {
                            textView.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsSearch.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (Lifecycle.valid(iCurrent)) {
                                        try {
                                            textView.setText("");
                                        } catch (Throwable unused) {
                                        }
                                    }
                                }
                            });
                        }
                    }
                }
                return true;
            }
            return false;
        } catch (Throwable thp5) {
            ST.pressed = 0;
            Util.err("dlgsearch_touch", thp5);
        }
        return false;
    }

    public static void unloadAll() {
        CharSequence hint;
        DialogsSearchState dialogsSearchState = ST;
        View view = dialogsSearchState.fRef.get();
        if (view != null) {
            reset(view);
            try {
                Object obj = Reflect.get(view, "editText");
                if ((obj instanceof TextView) && dialogsSearchState.stockHint != null && dialogsSearchState.newHint != null && (hint = ((TextView) obj).getHint()) != null && hint.toString().equals(dialogsSearchState.newHint)) {
                    ((TextView) obj).setHint(dialogsSearchState.stockHint);
                }
                Object obj2 = Reflect.get(view, "closeIcon");
                if ((obj2 instanceof View) && ((View) obj2).getTranslationX() != EdgeBlur.EDGE_EXTRA_DP) {
                    ((View) obj2).setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                }
                view.invalidate();
            } catch (Throwable unused) {
            }
        }
        DialogsSearchState dialogsSearchState2 = ST;
        dialogsSearchState2.fRef = new WeakReference<>(null);
        dialogsSearchState2.closeRef = new WeakReference<>(null);
        dialogsSearchState2.editRef = new WeakReference<>(null);
        dialogsSearchState2.sxF = null;
        dialogsSearchState2.hitC = false;
        dialogsSearchState2.hitS = false;
        dialogsSearchState2.pressed = 0;
        dialogsSearchState2.wasOn = false;
        dialogsSearchState2.wasOpen = false;
    }

    /* JADX WARN: Code duplicated, block: B:102:0x0227 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:103:0x022b A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:105:0x0233 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:106:0x0238 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:109:0x0253 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:110:0x025b A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:112:0x0264 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:115:0x0279  */
    /* JADX WARN: Code duplicated, block: B:116:0x027b  */
    /* JADX WARN: Code duplicated, block: B:119:0x0280 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:120:0x0287 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:123:0x02c8  */
    /* JADX WARN: Code duplicated, block: B:124:0x02cb  */
    /* JADX WARN: Code duplicated, block: B:127:0x02dd A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:128:0x02e1  */
    /* JADX WARN: Code duplicated, block: B:58:0x012c  */
    /* JADX WARN: Code duplicated, block: B:59:0x012e  */
    /* JADX WARN: Code duplicated, block: B:66:0x014f  */
    /* JADX WARN: Code duplicated, block: B:67:0x0152  */
    /* JADX WARN: Code duplicated, block: B:70:0x0169 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:71:0x016d A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:73:0x0171 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:74:0x0176 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:80:0x0188  */
    /* JADX WARN: Code duplicated, block: B:81:0x018a A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:83:0x0191 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:94:0x01c4  */
    /* JADX WARN: Code duplicated, block: B:95:0x01c7 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:98:0x01d5 A[Catch: all -> 0x02fb, TryCatch #0 {all -> 0x02fb, blocks: (B:3:0x0002, B:5:0x0008, B:7:0x000c, B:9:0x0022, B:11:0x0026, B:14:0x002c, B:18:0x0040, B:20:0x0049, B:21:0x004d, B:23:0x0053, B:24:0x0070, B:26:0x0076, B:27:0x0082, B:31:0x0090, B:35:0x00b2, B:39:0x00c7, B:45:0x00d5, B:46:0x00d7, B:48:0x00db, B:49:0x00e0, B:51:0x00fd, B:52:0x0105, B:56:0x0117, B:60:0x012f, B:68:0x0154, B:70:0x0169, B:73:0x0171, B:75:0x017b, B:77:0x0181, B:84:0x0198, B:86:0x01a3, B:89:0x01a9, B:91:0x01b5, B:92:0x01be, B:96:0x01cf, B:98:0x01d5, B:100:0x01df, B:102:0x0227, B:105:0x0233, B:107:0x023d, B:109:0x0253, B:113:0x0267, B:117:0x027c, B:119:0x0280, B:121:0x028f, B:125:0x02cc, B:127:0x02dd, B:130:0x02e5, B:132:0x02ed, B:134:0x02f2, B:136:0x02f6, B:120:0x0287, B:110:0x025b, B:112:0x0264, B:106:0x0238, B:103:0x022b, B:95:0x01c7, B:81:0x018a, B:83:0x0191, B:74:0x0176, B:71:0x016d, B:53:0x0108, B:55:0x010e, B:38:0x00bc, B:34:0x00a9, B:30:0x008a), top: B:142:0x0002 }] */
    /* JADX WARN: Code duplicated, block: B:99:0x01de  */
    public static void update(View view) {
        float fMax = 0.0f;
        float f;
        boolean z;
        int paddingTop;
        int paddingBottom;
        float f2;
        boolean zTruthy;
        float f3;
        DialogsSearchState dialogsSearchState;
        int iRound;
        boolean z2;
        int i;
        int i2;
        String string;
        float fMeasureText;
        int i3;
        float f4;
        float f5;
        float translationX;
        float f6;
        boolean z3;
        float fDp;
        float f7;
        float length;
        boolean z4;
        View view2;
        try {
            if (!on()) {
                reset(view);
                return;
            }
            Object obj = Reflect.get(view, "editText");
            Object obj2 = Reflect.get(view, "searchIcon");
            Object obj3 = Reflect.get(view, "closeIcon");
            if ((obj instanceof TextView) && (obj2 instanceof View) && (obj3 instanceof View)) {
                TextView textView = (TextView) obj;
                View view3 = (View) obj2;
                View view4 = (View) obj3;
                int width = view.getWidth();
                int height = view.getHeight();
                if (width > 0 && height > 0) {
                    ST.wasOn = true;
                    if (view instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) view;
                        for (int i4 = 0; i4 < viewGroup.getChildCount(); i4++) {
                            View childAt = viewGroup.getChildAt(i4);
                            childAt.getClass().getSimpleName();
                            childAt.getLeft();
                            childAt.getTop();
                            childAt.getRight();
                            childAt.getBottom();
                            childAt.getVisibility();
                        }
                    }
                    DialogsSearchState dialogsSearchState2 = ST;
                    if (dialogsSearchState2.padR0 < 0) {
                        dialogsSearchState2.padR0 = view.getPaddingRight();
                        dialogsSearchState2.padL0 = view.getPaddingLeft();
                    }
                    ViewParent parent = view.getParent();
                    Object obj4 = parent == null ? null : Reflect.get(parent, "this$0");
                    dialogsSearchState2.actRef = new WeakReference<>(obj4);
                    boolean zSearchActive = searchActive(obj4, textView);
                    long jNanoTime = System.nanoTime();
                    long j = dialogsSearchState2.lastNs == 0 ? 0L : (jNanoTime - dialogsSearchState2.lastNs) / 1000000;
                    float fMax2 = dialogsSearchState2.lastNs == 0 ? 16.0f : Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(64.0f, j));
                    dialogsSearchState2.lastNs = jNanoTime;
                    float f8 = zSearchActive ? 1.0f : 0.0f;
                    if (j > 150) {
                        dialogsSearchState2.so = f8;
                    }
                    if (zSearchActive != dialogsSearchState2.wasOpen) {
                        dialogsSearchState2.wasOpen = zSearchActive;
                        DialogsBar.settle();
                    }
                    dialogsSearchState2.fRef = new WeakReference<>(view);
                    dialogsSearchState2.closeRef = new WeakReference<>(view4);
                    dialogsSearchState2.editRef = new WeakReference<>(textView);
                    try {
                        if (dialogsSearchState2.so >= f8) {
                            if (dialogsSearchState2.so > f8) {
                                fMax = Math.max(f8, dialogsSearchState2.so - (fMax2 / ANIM_MS));
                            }
                            f = dialogsSearchState2.so * dialogsSearchState2.so * (3.0f - (dialogsSearchState2.so * 2.0f));
                            if (dialogsSearchState2.so != f8) {
                                z = true;
                            } else {
                                z = false;
                            }
                            paddingTop = view.getPaddingTop();
                            paddingBottom = view.getPaddingBottom();
                            f2 = (height - paddingTop) - paddingBottom;
                            zTruthy = StateMap.truthy(Reflect.getStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "isRTL"));
                            if (zTruthy) {
                                f3 = -1.0f;
                            } else {
                                f3 = 1.0f;
                            }
                            dialogsSearchState = ST;
                            dialogsSearchState.rtlNow = zTruthy;
                            iRound = Math.round((Util.dp(8.0d) + f2) * f);
                            z2 = z;
                            if (zTruthy) {
                                i = dialogsSearchState.padL0 + iRound;
                            } else {
                                i = dialogsSearchState.padL0;
                            }
                            if (zTruthy) {
                                i2 = dialogsSearchState.padR0;
                            } else {
                                i2 = iRound + dialogsSearchState.padR0;
                            }
                            if (view.getPaddingRight() == i2 || view.getPaddingLeft() != i) {
                                view.setPadding(i, paddingTop, i2, paddingBottom);
                                if (view instanceof ViewGroup) {
                                    ((ViewGroup) view).setClipToPadding(false);
                                }
                            }
                            CharSequence hint = textView.getHint();
                            hints(hint);
                            if (dialogsSearchState.stockHint != null && dialogsSearchState.newHint != null && hint != null && hint.toString().equals(dialogsSearchState.stockHint)) {
                                textView.setHint(dialogsSearchState.newHint);
                                dialogsSearchState.hintNow = dialogsSearchState.newHint;
                            }
                            if (textView.getHint() == null) {
                                string = "";
                            } else {
                                string = textView.getHint().toString();
                            }
                            if (string.length() > 0) {
                                fMeasureText = textView.getPaint().measureText(string);
                            } else {
                                fMeasureText = EdgeBlur.EDGE_EXTRA_DP;
                            }
                            i3 = i2;
                            float fMax3 = Math.max(EdgeBlur.EDGE_EXTRA_DP, ((((width - dialogsSearchState.padL0) - dialogsSearchState.padR0) - (((Util.dp(24.0d) + Util.dp(12.0d)) - Util.dp(6.0d)) + fMeasureText)) / 2.0f) - Util.dp(12.0d));
                            float f9 = 1.0f - f;
                            view3.setTranslationX(f3 * fMax3 * f9);
                            textView.setTranslationX(f3 * (fMax3 - Util.dp(6.0d)) * f9);
                            if (zTruthy) {
                                f4 = dialogsSearchState.padL0;
                            } else {
                                f4 = (width - dialogsSearchState.padR0) - f2;
                            }
                            if (zTruthy) {
                                f5 = dialogsSearchState.padL0 + f2;
                            } else {
                                f5 = width - dialogsSearchState.padR0;
                            }
                            dialogsSearchState.gL = f4;
                            dialogsSearchState.gR = f5;
                            float f10 = paddingTop;
                            dialogsSearchState.gT = f10;
                            dialogsSearchState.gB = height - paddingBottom;
                            dialogsSearchState.gD = f2;
                            dialogsSearchState.gE = f;
                            if (f > 0.01f) {
                                view4.setTranslationX(-9000.0f);
                                f6 = EdgeBlur.EDGE_EXTRA_DP;
                            } else {
                                translationX = view4.getTranslationX();
                                f6 = EdgeBlur.EDGE_EXTRA_DP;
                                if (translationX != EdgeBlur.EDGE_EXTRA_DP) {
                                    view4.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                                }
                            }
                            view4.setTranslationY(f6);
                            view4.setScaleX(1.0f);
                            view4.setScaleY(1.0f);
                            if (f > 0.9f) {
                                z3 = true;
                            } else {
                                z3 = false;
                            }
                            dialogsSearchState.hitC = z3;
                            if (zTruthy) {
                                fDp = i + Util.dp(24.0d);
                            } else {
                                fDp = (width - i3) - Util.dp(24.0d);
                            }
                            dialogsSearchState.sxBaseX = fDp;
                            dialogsSearchState.sxCy = f10 + (f2 / 2.0f);
                            dialogsSearchState.sxR = Util.dp(18.0d) / 2.0f;
                            dialogsSearchState.sxF = view;
                            float alpha = (view.getAlpha() * 7.0f) + (view.getTranslationX() * 0.013f) + (view.getTranslationY() * 0.017f) + (view.getScaleX() * 3.0f);
                            if (zSearchActive) {
                                f7 = 5.0f;
                            } else {
                                f7 = f6;
                            }
                            length = alpha + f7 + (textView.length() * 0.31f);
                            if (length != dialogsSearchState.lastSig) {
                                dialogsSearchState.lastSig = length;
                                z4 = true;
                            } else {
                                z4 = z2;
                            }
                            if (z4 && (view2 = (View) view.getParent()) != null) {
                                view2.postInvalidateOnAnimation();
                            }
                            if (z4 && dialogsSearchState.pressed == 0) {
                                return;
                            }
                            view.postInvalidateOnAnimation();
                        }
                        fMax = Math.min(f8, dialogsSearchState2.so + (fMax2 / ANIM_MS));
                        zTruthy = StateMap.truthy(Reflect.getStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "isRTL"));
                    } catch (Throwable unused) {
                        zTruthy = false;
                    }
                    dialogsSearchState2.so = fMax;
                    f = dialogsSearchState2.so * dialogsSearchState2.so * (3.0f - (dialogsSearchState2.so * 2.0f));
                    if (dialogsSearchState2.so != f8) {
                        z = true;
                    } else {
                        z = false;
                    }
                    paddingTop = view.getPaddingTop();
                    paddingBottom = view.getPaddingBottom();
                    f2 = (height - paddingTop) - paddingBottom;
                    if (zTruthy) {
                        f3 = -1.0f;
                    } else {
                        f3 = 1.0f;
                    }
                    dialogsSearchState = ST;
                    dialogsSearchState.rtlNow = zTruthy;
                    iRound = Math.round((Util.dp(8.0d) + f2) * f);
                    z2 = z;
                    if (zTruthy) {
                        i = dialogsSearchState.padL0 + iRound;
                    } else {
                        i = dialogsSearchState.padL0;
                    }
                    if (zTruthy) {
                        i2 = dialogsSearchState.padR0;
                    } else {
                        i2 = iRound + dialogsSearchState.padR0;
                    }
                    if (view.getPaddingRight() == i2) {
                        view.setPadding(i, paddingTop, i2, paddingBottom);
                        if (view instanceof ViewGroup) {
                            ((ViewGroup) view).setClipToPadding(false);
                        }
                    } else {
                        view.setPadding(i, paddingTop, i2, paddingBottom);
                        if (view instanceof ViewGroup) {
                            ((ViewGroup) view).setClipToPadding(false);
                        }
                    }
                    CharSequence hint2 = textView.getHint();
                    hints(hint2);
                    if (dialogsSearchState.stockHint != null) {
                        textView.setHint(dialogsSearchState.newHint);
                        dialogsSearchState.hintNow = dialogsSearchState.newHint;
                    }
                    if (textView.getHint() == null) {
                        string = "";
                    } else {
                        string = textView.getHint().toString();
                    }
                    if (string.length() > 0) {
                        fMeasureText = textView.getPaint().measureText(string);
                    } else {
                        fMeasureText = EdgeBlur.EDGE_EXTRA_DP;
                    }
                    i3 = i2;
                    float fMax4 = Math.max(EdgeBlur.EDGE_EXTRA_DP, ((((width - dialogsSearchState.padL0) - dialogsSearchState.padR0) - (((Util.dp(24.0d) + Util.dp(12.0d)) - Util.dp(6.0d)) + fMeasureText)) / 2.0f) - Util.dp(12.0d));
                    float f11 = 1.0f - f;
                    view3.setTranslationX(f3 * fMax4 * f11);
                    textView.setTranslationX(f3 * (fMax4 - Util.dp(6.0d)) * f11);
                    if (zTruthy) {
                        f4 = dialogsSearchState.padL0;
                    } else {
                        f4 = (width - dialogsSearchState.padR0) - f2;
                    }
                    if (zTruthy) {
                        f5 = dialogsSearchState.padL0 + f2;
                    } else {
                        f5 = width - dialogsSearchState.padR0;
                    }
                    dialogsSearchState.gL = f4;
                    dialogsSearchState.gR = f5;
                    float f12 = paddingTop;
                    dialogsSearchState.gT = f12;
                    dialogsSearchState.gB = height - paddingBottom;
                    dialogsSearchState.gD = f2;
                    dialogsSearchState.gE = f;
                    if (f > 0.01f) {
                        view4.setTranslationX(-9000.0f);
                        f6 = EdgeBlur.EDGE_EXTRA_DP;
                    } else {
                        translationX = view4.getTranslationX();
                        f6 = EdgeBlur.EDGE_EXTRA_DP;
                        if (translationX != EdgeBlur.EDGE_EXTRA_DP) {
                            view4.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                        }
                    }
                    view4.setTranslationY(f6);
                    view4.setScaleX(1.0f);
                    view4.setScaleY(1.0f);
                    if (f > 0.9f) {
                        z3 = true;
                    } else {
                        z3 = false;
                    }
                    dialogsSearchState.hitC = z3;
                    if (zTruthy) {
                        fDp = i + Util.dp(24.0d);
                    } else {
                        fDp = (width - i3) - Util.dp(24.0d);
                    }
                    dialogsSearchState.sxBaseX = fDp;
                    dialogsSearchState.sxCy = f12 + (f2 / 2.0f);
                    dialogsSearchState.sxR = Util.dp(18.0d) / 2.0f;
                    dialogsSearchState.sxF = view;
                    float alpha2 = (view.getAlpha() * 7.0f) + (view.getTranslationX() * 0.013f) + (view.getTranslationY() * 0.017f) + (view.getScaleX() * 3.0f);
                    if (zSearchActive) {
                        f7 = 5.0f;
                    } else {
                        f7 = f6;
                    }
                    length = alpha2 + f7 + (textView.length() * 0.31f);
                    if (length != dialogsSearchState.lastSig) {
                        dialogsSearchState.lastSig = length;
                        z4 = true;
                    } else {
                        z4 = z2;
                    }
                    if (z4) {
                        View p = (View) view.getParent();
                        if (p != null) p.postInvalidateOnAnimation();
                    }
                    if (z4) {
                    }
                    view.postInvalidateOnAnimation();
                }
            }
        } catch (Throwable thp6) {
            Util.err("dlgsearch_update", thp6);
        }
    }
}
