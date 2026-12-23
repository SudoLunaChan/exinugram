package com.itsrin.iosexp.dialogs;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.core.Strings;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.HashMap;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsSelection {
    public static final float CIRCLE_CX_DP = 22.0f;
    public static final float CIRCLE_D_DP = 22.0f;
    public static final float ICON_PILL_DP = 62.0f;
    public static final int N = 8;
    public static final float OUTER_DP = 28.0f;
    public static final float PILL_MIN_DP = 64.0f;
    public static final float PILL_PAD_DP = 18.0f;
    public static final float PILL_TEXT_DP = 15.0f;
    public static final boolean REVERSE_ORDER = false;
    public static final float RING_DP = 1.5f;
    public static final float SHIFT_DP = 38.0f;
    public static final float SLIDE_MS = 260.0f;
    public static final float TABS_H_DP = 56.0f;
    public static final float TABS_MARGIN_DP = 8.0f;
    public static final float TICK_MS = 190.0f;
    public static final String[] PIDS = {"s_a", "s_b", "s_c", "s_dots", "s_done", "s_title", "s_aback", "s_adots"};
    public static final double[][] HIT = (double[][]) Array.newInstance((Class<?>) Double.TYPE, 8, 4);
    public static final boolean[] HIT_ON = new boolean[8];
    public static final boolean[] HIT_EN = new boolean[8];
    public static final DialogsSelectionState ST = new DialogsSelectionState();
    private static final int[] OV_LOC = new int[2];
    private static final int[] ARC_LOC = new int[2];
    private static final int[] OV_W = new int[3];
    private static final int[] IC_REV = {3, 2, 1};
    private static final int[] IC_FWD = {1, 2, 3};
    public static final HashMap<Long, Float> CHK = new HashMap<>();
    public static final WeakHashMap<View, long[]> ROWC = new WeakHashMap<>();
    public static final Path ICO = new Path();

    public static void applyRows(View view) {
        ViewGroup viewGroup;
        int width;
        if (view instanceof ViewGroup) {
            DialogsSelectionState dialogsSelectionState = ST;
            if ((dialogsSelectionState.rowQ != 0 || dialogsSelectionState.rowsDirty) && (width = (viewGroup = (ViewGroup) view).getWidth()) > 0) {
                boolean z = dir(view) < EdgeBlur.EDGE_EXTRA_DP;
                boolean z2 = false;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    View childAt = viewGroup.getChildAt(i);
                    if (rowOk(childAt, view)) {
                        DialogsSelectionState dialogsSelectionState2 = ST;
                        int i2 = width - dialogsSelectionState2.rowQ;
                        int i3 = z ? 0 : dialogsSelectionState2.rowQ;
                        if (dialogsSelectionState2.rowQ > 0) {
                            z2 = true;
                        }
                        if (childAt.getMeasuredWidth() != i2 || childAt.getLeft() != i3 || childAt.getRight() != i2 + i3) {
                            int height = childAt.getHeight() > 0 ? childAt.getHeight() : childAt.getMeasuredHeight();
                            childAt.forceLayout();
                            childAt.measure(View.MeasureSpec.makeMeasureSpec(width, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, HeaderLayout.EXACTLY));
                            childAt.layout(i3, childAt.getTop(), childAt.getMeasuredWidth() + i3, childAt.getTop() + height);
                        }
                    }
                }
                ST.rowsDirty = z2;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:113:0x02d8 A[Catch: all -> 0x02dc, TRY_LEAVE, TryCatch #2 {all -> 0x02dc, blocks: (B:3:0x0005, B:6:0x0014, B:8:0x0018, B:10:0x0021, B:12:0x002b, B:14:0x0031, B:16:0x003d, B:18:0x0049, B:20:0x0055, B:22:0x0063, B:28:0x0079, B:30:0x007f, B:32:0x0087, B:33:0x008a, B:35:0x008e, B:37:0x0096, B:39:0x00a0, B:41:0x00a8, B:42:0x00aa, B:44:0x00b3, B:46:0x00e2, B:48:0x00e8, B:50:0x00ec, B:52:0x00f2, B:54:0x011d, B:56:0x0123, B:61:0x017a, B:65:0x01c1, B:101:0x029b, B:103:0x02a3, B:106:0x02aa, B:108:0x02b0, B:109:0x02b4, B:111:0x02cb, B:113:0x02d8, B:98:0x0292, B:64:0x01bb, B:57:0x015f), top: B:122:0x0005 }] */
    /* JADX WARN: Code duplicated, block: B:70:0x01d5 A[Catch: all -> 0x0290, TryCatch #0 {all -> 0x0290, blocks: (B:67:0x01c6, B:71:0x01de, B:73:0x01e2, B:75:0x01e6, B:77:0x01ef, B:79:0x01f9, B:80:0x01fc, B:82:0x0207, B:70:0x01d5), top: B:118:0x01c6 }] */
    /* JADX WARN: Code duplicated, block: B:95:0x028e  */
    public static boolean arc(View view, Object obj, Canvas canvas) {
        Throwable th = null;
        int[] iArr;
        View view2 = null;
        DialogsSelectionState dialogsSelectionState = ST;
        boolean z;
        View view3;
        View view4;
        DialogsSelectionState dialogsSelectionState2;
        Object objCall;
        try {
            Object obj2 = Reflect.get(obj, "actionBar");
            if (!((!on() || !(obj2 instanceof View) || !((View) obj2).isShown() || Util.safeInt(Reflect.get(obj, "folderId"), 0) == 0 || DialogsBar.forumOpen(obj) || StateMap.truthy(Reflect.get(obj, "onlySelect")) || StateMap.truthy(Reflect.get(obj, "searching")) || StateMap.truthy(Reflect.get(obj, "searchIsShowed")) || StateMap.truthy(Reflect.call(obj2, "isActionModeShowed", new Object[0])) || StateMap.truthy(Reflect.call(obj2, "isSearchFieldVisible", new Object[0]))) ? false : true)) {
                DialogsSelectionState dialogsSelectionState3 = ST;
                if (dialogsSelectionState3.arcHidden && dialogsSelectionState3.arcActRef.get() == obj) {
                    restoreArc();
                }
                if (dialogsSelectionState3.arcOn && (dialogsSelectionState3.arcActRef.get() == obj || Util.safeInt(Reflect.get(obj, "folderId"), 0) == 0)) {
                    if (dialogsSelectionState3.arcActRef.get() != obj) {
                        dialogsSelectionState3.arcHidden = false;
                    }
                    dialogsSelectionState3.arcOn = false;
                    boolean[] zArr = HIT_ON;
                    zArr[6] = false;
                    zArr[7] = false;
                }
                return false;
            }
            View view5 = (View) obj2;
            paints();
            DialogsBar.ctx(view, obj);
            DialogsSelectionState dialogsSelectionState4 = ST;
            dialogsSelectionState4.arcActRef = new WeakReference<>(obj);
            dialogsSelectionState4.cvRef = new WeakReference<>(view);
            dialogsSelectionState4.arcOn = true;
            Object objCall2 = Reflect.call(view5, "getBackButton", new Object[0]);
            Object obj3 = Reflect.get(view5, "menu");
            View view6 = objCall2 instanceof View ? (View) objCall2 : null;
            View view7 = obj3 instanceof View ? (View) obj3 : null;
            View viewItem = item(obj, "optionsItem");
            int width = view5.getWidth();
            int left = view5.getLeft();
            int top = view5.getTop();
            int iDp = Util.dp(42.0d);
            int iDp2 = Util.dp(12.0d);
            int iRowCenter = top + rowCenter(view5);
            int[] iArr2 = ARC_LOC;
            view.getLocationOnScreen(iArr2);
            if (view6 == null || view6.getVisibility() != 0) {
                iArr = iArr2;
                HIT_ON[6] = false;
            } else {
                dialogsSelectionState4.chev = true;
                int i = left + iDp2;
                iArr = iArr2;
                pill(6, view, canvas, i, iRowCenter, i + iDp, iDp, iArr, null, true, 1.0f, EdgeBlur.EDGE_EXTRA_DP, 0);
            }
            try {
                if (viewItem != null) {
                    View view8 = view7;
                    if (view8 != null) {
                        width = width;
                        int i2 = (left + width) - iDp2;
                        dialogsSelectionState4.chev = false;
                        dialogsSelectionState = dialogsSelectionState4;
                        left = left;
                        view2 = view8;
                        pill(7, view, canvas, i2 - iDp, iRowCenter, i2, iDp, iArr, null, true, 1.0f, EdgeBlur.EDGE_EXTRA_DP, 0);
                    } else {
                        view2 = view8;
                    }
                    DialogsSelectionState dialogsSelectionState5 = dialogsSelectionState;
                    dialogsSelectionState5.chev = false;
                    objCall = Reflect.call(view5, "getTitleTextView", new Object[0]);
                    Object objCall3 = objCall != null ? Reflect.call(objCall, "getText", new Object[0]) : null;
                    if ((objCall instanceof View) || !(objCall3 instanceof CharSequence) || ((CharSequence) objCall3).length() <= 0) {
                        z = true;
                    } else {
                        View view9 = (View) objCall;
                        if (view9.getAlpha() != EdgeBlur.EDGE_EXTRA_DP) {
                            view9.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                        }
                        dialogsSelectionState5.arcTitleRef = new WeakReference<>(view9);
                        if (dialogsSelectionState5.arcTitleP == null) {
                            z = true;
                            try {
                                dialogsSelectionState5.arcTitleP = new Paint(1);
                                dialogsSelectionState5.arcTitleP.setTypeface(DialogsBar.bold());
                            } catch (Throwable thp1) {
                                thp1 = thp1;
                                Util.err("dlgsel_arc_title", thp1);
                            }
                        } else {
                            z = true;
                        }
                        String string = objCall3.toString();
                        int i3 = left;
                        float fDp = ((((i3 + width) - iDp2) - iDp) - Util.dp(8.0d)) - (((i3 + iDp2) + iDp) + Util.dp(8.0d));
                        float fDp2 = Util.dp(17.0d);
                        dialogsSelectionState5.arcTitleP.setTextSize(fDp2);
                        float fMeasureText = dialogsSelectionState5.arcTitleP.measureText(string);
                        if (fMeasureText > fDp && fDp > EdgeBlur.EDGE_EXTRA_DP) {
                            dialogsSelectionState5.arcTitleP.setTextSize((fDp2 * fDp) / fMeasureText);
                        }
                        Util.pcolor(dialogsSelectionState5.arcTitleP, Util.themeColor("key_actionBarDefaultTitle", -1), 1.0f);
                        Paint.FontMetrics fontMetrics = dialogsSelectionState5.arcTitleP.getFontMetrics();
                        dialogsSelectionState5.arcTitleP.setTextAlign(Paint.Align.CENTER);
                        canvas.drawText(string, i3 + (width / 2.0f), iRowCenter - ((fontMetrics.ascent + fontMetrics.descent) / 2.0f), dialogsSelectionState5.arcTitleP);
                    }
                    view3 = view6;
                    if (view3 != null && view3.getAlpha() != EdgeBlur.EDGE_EXTRA_DP) {
                        view3.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                    }
                    view4 = view2;
                    if (view4 != null && view4.getVisibility() == 0) {
                        view4.setVisibility(4);
                    }
                    dialogsSelectionState2 = ST;
                    dialogsSelectionState2.arcBackRef = new WeakReference<>(view3);
                    dialogsSelectionState2.arcMenuRef = new WeakReference<>(view4);
                    dialogsSelectionState2.arcHidden = z;
                    if (dialogsSelectionState2.pressed < 6 || SystemClock.uptimeMillis() - dialogsSelectionState2.lastTouch < 1000) {
                        view.postInvalidateOnAnimation();
                    }
                    return z;
                }
                view2 = view7;
                objCall = Reflect.call(view5, "getTitleTextView", new Object[0]);
                Object objCall4 = objCall != null ? Reflect.call(objCall, "getText", new Object[0]) : null;
                if (objCall instanceof View) {
                    z = true;
                } else {
                    z = true;
                }
            } catch (Throwable th2) {
                th = th2;
                z = true;
            }
            dialogsSelectionState = dialogsSelectionState4;
            HIT_ON[7] = false;
            DialogsSelectionState dialogsSelectionState6 = dialogsSelectionState;
            dialogsSelectionState6.chev = false;
            view3 = view6;
            if (view3 != null) {
                view3.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            }
            view4 = view2;
            if (view4 != null) {
                view4.setVisibility(4);
            }
            dialogsSelectionState2 = ST;
            dialogsSelectionState2.arcBackRef = new WeakReference<>(view3);
            dialogsSelectionState2.arcMenuRef = new WeakReference<>(view4);
            dialogsSelectionState2.arcHidden = z;
            if (dialogsSelectionState2.pressed < 6) {
                view.postInvalidateOnAnimation();
            } else {
                view.postInvalidateOnAnimation();
            }
            return z;
        } catch (Throwable th3) {
            ST.chev = false;
            Util.err("dlgsel_arc", th3);
            return false;
        }
    }

    public static void circle(Canvas canvas, View view, View view2, long j, boolean z, float f) {
        paints();
        float fStepChk = stepChk(j, z);
        DialogsSelectionState dialogsSelectionState = ST;
        float fMin = Math.min(1.0f, dialogsSelectionState.prog * 3.0f);
        if (fMin <= 0.01f) {
            return;
        }
        float fDp = Util.dp(22.0d) / 2.0f;
        float y = view2.getY() + (view2.getMeasuredHeight() / 2.0f);
        float fDp2 = f > EdgeBlur.EDGE_EXTRA_DP ? Util.dp(22.0d) : view.getWidth() - Util.dp(22.0d);
        int iThemeColor = Util.themeColor("key_chats_actionBackground", Util.themeColor("key_featuredStickers_addButton", -13397780));
        int iThemeColor2 = Util.themeColor("key_windowBackgroundWhiteGrayText2", -7434605);
        float fDensity = Util.density() * 1.5f;
        dialogsSelectionState.ring.setStrokeWidth(fDensity);
        Util.pcolor(dialogsSelectionState.ring, iThemeColor2, (1.0f - fStepChk) * fMin * 0.85f);
        if (fStepChk < 1.0f) {
            canvas.drawCircle(fDp2, y, fDp - (fDensity / 2.0f), dialogsSelectionState.ring);
        }
        if (fStepChk > EdgeBlur.EDGE_EXTRA_DP) {
            Util.pcolor(dialogsSelectionState.fillP, iThemeColor, Math.min(1.0f, 1.5f * fStepChk) * fMin);
            float f2 = fDensity / 2.0f;
            canvas.drawCircle(fDp2, y, ((fDp - f2) * ((Math.min(1.0f, 1.4f * fStepChk) * 0.3f) + 0.7f)) + (f2 * fStepChk), dialogsSelectionState.fillP);
            if (fStepChk > 0.25f) {
                dialogsSelectionState.tick.setStrokeWidth(Util.density() * 2.0f);
                Util.pcolor(dialogsSelectionState.tick, -1, fMin);
                float fDp3 = fDp2 - Util.dp(5.2d);
                float fDp4 = Util.dp(0.4d) + y;
                float fDp5 = fDp2 - Util.dp(1.6d);
                float fDp6 = Util.dp(3.9d) + y;
                float fDp7 = fDp2 + Util.dp(5.4d);
                float fDp8 = y - Util.dp(3.7d);
                float f3 = ((fStepChk - 0.25f) / 0.75f) * 2.0f;
                float fMin2 = Math.min(1.0f, f3);
                float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, f3 - 1.0f));
                canvas.drawLine(fDp3, fDp4, ((fDp5 - fDp3) * fMin2) + fDp3, fDp4 + ((fDp6 - fDp4) * fMin2), dialogsSelectionState.tick);
                if (fMax > EdgeBlur.EDGE_EXTRA_DP) {
                    canvas.drawLine(fDp5, fDp6, fDp5 + ((fDp7 - fDp5) * fMax), fDp6 + ((fDp8 - fDp6) * fMax), dialogsSelectionState.tick);
                }
            }
        }
    }

    public static float dir(View view) {
        try {
            return view.getLayoutDirection() == 1 ? -1.0f : 1.0f;
        } catch (Throwable unused) {
            return 1.0f;
        }
    }

    public static String done() {
        return str("Done", Strings.get("engine.done", "Done"));
    }

    public static void drawIcon(Canvas canvas, int i, int i2, float f) {
        int iSaveLayer;
        boolean z;
        DialogsSelectionState dialogsSelectionState = ST;
        if (dialogsSelectionState.icoP == null) {
            dialogsSelectionState.icoP = new Paint(1);
            dialogsSelectionState.icoP.setStyle(Paint.Style.STROKE);
            dialogsSelectionState.icoP.setStrokeCap(Paint.Cap.ROUND);
            dialogsSelectionState.icoP.setStrokeJoin(Paint.Join.ROUND);
        }
        float fDp = Util.dp(1.0d);
        if (i == 2 || i == 3) {
            float f2 = fDp * (-14.0f);
            float f3 = fDp * 14.0f;
            iSaveLayer = canvas.saveLayer(f2, f2, f3, f3, null);
        } else {
            iSaveLayer = -1;
        }
        int i3 = iSaveLayer;
        dialogsSelectionState.icoP.setStrokeWidth(1.9f * fDp);
        Util.pcolor(dialogsSelectionState.icoP, i2, f);
        Paint paint = dialogsSelectionState.icoP;
        Path path = ICO;
        path.rewind();
        if (i == 1) {
            float f4 = fDp * (-6.0f);
            canvas.drawLine(fDp * (-8.0f), f4, fDp * 8.0f, f4, paint);
            float f5 = fDp * (-3.0f);
            path.moveTo(f5, f4);
            float f6 = fDp * (-9.0f);
            path.lineTo(f5, f6);
            float f7 = fDp * 3.0f;
            path.lineTo(f7, f6);
            path.lineTo(f7, f4);
            path.moveTo((-6.5f) * fDp, f4);
            float f8 = 7.0f * fDp;
            path.lineTo((-5.6f) * fDp, f8);
            float f9 = fDp * 9.0f;
            path.quadTo((-5.5f) * fDp, f9, (-3.5f) * fDp, f9);
            path.lineTo(3.5f * fDp, f9);
            path.quadTo(5.5f * fDp, f9, fDp * 5.6f, f8);
            path.lineTo(6.5f * fDp, f4);
            canvas.drawPath(path, paint);
            float f10 = fDp * (-2.4f);
            float f11 = fDp * (-2.0f);
            float f12 = fDp * 5.0f;
            canvas.drawLine(f10, f11, f10, f12, paint);
            float f13 = fDp * 2.4f;
            canvas.drawLine(f13, f11, f13, f12, paint);
            z = false;
        } else if (i == 2) {
            float f14 = 4.5f * fDp;
            path.moveTo((-7.5f) * fDp, f14);
            float f15 = fDp * (-5.6f);
            float f16 = 2.6f * fDp;
            float f17 = (-0.5f) * fDp;
            float f18 = fDp * (-3.0f);
            path.cubicTo(f15, f16, f15, f17, f15, f18);
            float f19 = fDp * (-9.5f);
            float f20 = fDp * 5.6f;
            path.cubicTo(f15, f19, f20, f19, f20, f18);
            path.cubicTo(f20, f17, f20, f16, fDp * 7.5f, f14);
            path.close();
            canvas.drawPath(path, paint);
            path.rewind();
            path.addArc(new RectF((-2.6f) * fDp, 4.8f * fDp, f16, 9.6f * fDp), 20.0f, 140.0f);
            canvas.drawPath(path, paint);
            z = !dialogsSelectionState.lastUnmute;
        } else {
            canvas.save();
            canvas.rotate(45.0f);
            canvas.translate(EdgeBlur.EDGE_EXTRA_DP, (-1.3f) * fDp);
            float f21 = fDp * (-9.0f);
            canvas.drawLine(fDp * (-5.2f), f21, fDp * 5.2f, f21, paint);
            float f22 = fDp * (-3.0f);
            path.moveTo(f22, f21);
            float f23 = (-4.0f) * fDp;
            path.lineTo(f22, f23);
            float f24 = (-6.4f) * fDp;
            float f25 = 0.8f * fDp;
            path.lineTo(f24, f25);
            float f26 = 4.0f * fDp;
            path.lineTo(f24, f26);
            float f27 = 6.4f * fDp;
            path.lineTo(f27, f26);
            path.lineTo(f27, f25);
            float f28 = fDp * 3.0f;
            path.lineTo(f28, f23);
            path.lineTo(f28, f21);
            canvas.drawPath(path, paint);
            canvas.drawLine(EdgeBlur.EDGE_EXTRA_DP, f26, EdgeBlur.EDGE_EXTRA_DP, fDp * 11.5f, paint);
            canvas.restore();
            z = dialogsSelectionState.lastUnpin;
        }
        if (z) {
            if (dialogsSelectionState.gapP == null) {
                dialogsSelectionState.gapP = new Paint(1);
                dialogsSelectionState.gapP.setStyle(Paint.Style.STROKE);
                dialogsSelectionState.gapP.setStrokeCap(Paint.Cap.ROUND);
                dialogsSelectionState.gapP.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            }
            dialogsSelectionState.gapP.setStrokeWidth(fDp * 5.2f);
            float f29 = fDp * (-9.0f);
            float f30 = fDp * 9.0f;
            canvas.drawLine(f29, f29, f30, f30, dialogsSelectionState.gapP);
            canvas.drawLine(f29, f29, f30, f30, paint);
        }
        if (i3 >= 0) {
            canvas.restoreToCount(i3);
        }
    }

    public static boolean editIdle() {
        DialogsSelectionState dialogsSelectionState = ST;
        return dialogsSelectionState.edit && !dialogsSelectionState.stock && on();
    }

    public static boolean editOn() {
        return ST.edit && on();
    }

    public static void enterEdit(Object obj) {
        try {
            if (!on() || obj == null || StateMap.truthy(Reflect.get(obj, "onlySelect"))) {
                return;
            }
            DialogsSelectionState dialogsSelectionState = ST;
            dialogsSelectionState.edit = true;
            dialogsSelectionState.editSince = SystemClock.uptimeMillis();
            View view = dialogsSelectionState.cvRef.get();
            if (view != null) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable thp2) {
            Util.err("dlgsel_enter", thp2);
        }
    }

    public static void exitEdit(Object obj) {
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            dialogsSelectionState.edit = false;
            if (obj != null && modeNow(obj)) {
                Reflect.call(obj, "hideActionMode", Boolean.TRUE);
            }
            View view = dialogsSelectionState.cvRef.get();
            if (view != null) {
                view.postInvalidateOnAnimation();
            }
        } catch (Throwable thp3) {
            Util.err("dlgsel_exit", thp3);
        }
    }

    public static void fire(final int i) {
        final Object obj = (i >= 6 ? ST.arcActRef : ST.actRef).get();
        View view = ST.cvRef.get();
        if (obj == null || view == null) {
            return;
        }
        final int iCurrent = Lifecycle.current();
        view.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsSelection.3
            @Override // java.lang.Runnable
            public void run() {
                View viewItem;
                Object obj2;
                String str;
                if (Lifecycle.valid(iCurrent)) {
                    try {
                        int i2 = i;
                        if (i2 == 4) {
                            DialogsSelection.exitEdit(obj);
                            return;
                        }
                        if (i2 == 6) {
                            View view2 = DialogsSelection.ST.arcBackRef.get();
                            if (view2 != null) {
                                view2.performClick();
                                return;
                            }
                            return;
                        }
                        if (i2 == 7) {
                            DialogsBar.openOptions(obj);
                            return;
                        }
                        if (i2 == 3) {
                            viewItem = DialogsSelection.otherItem(obj);
                        } else {
                            if (i2 == 0) {
                                obj2 = obj;
                                str = "deleteItem";
                            } else if (i2 == 1) {
                                obj2 = obj;
                                str = "muteItem";
                            } else {
                                obj2 = obj;
                                str = "pin2Item";
                            }
                            viewItem = DialogsSelection.item(obj2, str);
                        }
                        if (viewItem == null) {
                            Log.once("dlg sel action: no item for " + i);
                        } else {
                            viewItem.performClick();
                            int i3 = i;
                            if (i3 >= 3 || i3 == 0) {
                                return;
                            }
                            DialogsSelection.ST.edit = false;
                        }
                    } catch (Throwable thp4) {
                        Log.once("dlg sel action FAILED " + i + " " + thp4);
                    }
                }
            }
        });
    }

    public static boolean has(View view, String str) {
        CharSequence contentDescription;
        return (view == null || (contentDescription = view.getContentDescription()) == null || !contentDescription.toString().equals(str)) ? false : true;
    }

    public static void hideStock(Object obj, int i) {
        String[] strArr = {"pinItem", "muteItem", "deleteItem"};
        for (int i2 = 0; i2 < 3; i2++) {
            View viewItem = item(obj, strArr[i2]);
            if (viewItem != null) {
                if (viewItem.getAlpha() != EdgeBlur.EDGE_EXTRA_DP) {
                    viewItem.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
                if (viewItem.isEnabled()) {
                    viewItem.setEnabled(false);
                }
            }
        }
        String[] strArr2 = {"actionModeCloseView", "selectedDialogsCountTextView"};
        for (int i3 = 0; i3 < 2; i3++) {
            View viewItem2 = item(obj, strArr2[i3]);
            if (viewItem2 != null) {
                if (viewItem2.getAlpha() != EdgeBlur.EDGE_EXTRA_DP) {
                    viewItem2.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
                if (viewItem2.isEnabled()) {
                    viewItem2.setEnabled(false);
                }
            }
        }
        View viewOtherItem = otherItem(obj);
        if (viewOtherItem != null) {
            if (viewOtherItem.getAlpha() != EdgeBlur.EDGE_EXTRA_DP) {
                viewOtherItem.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            }
            int[] iArr = new int[2];
            viewOtherItem.getLocationOnScreen(iArr);
            float width = i - (iArr[0] + (viewOtherItem.getWidth() / 2.0f));
            if (Math.abs(width) > 0.5f) {
                viewOtherItem.setTranslationX(viewOtherItem.getTranslationX() + width);
            }
        }
        ST.stockHidden = true;
    }

    public static int hit(MotionEvent motionEvent, double d) {
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        for (int i = 0; i < 8; i++) {
            if (HIT_ON[i]) {
                double[] dArr = HIT[i];
                double d2 = rawX;
                if (d2 >= dArr[0] - d && d2 <= dArr[2] + d) {
                    double d3 = rawY;
                    if (d3 >= dArr[1] - d && d3 <= dArr[3] + d) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    public static int install() {
        int iAll = Hooks.all("org.telegram.ui.DialogsActivity", "onBackPressed", new DialogsSelectionHooks.BackPress()) + 0;
        if (Reflect.cls("org.telegram.ui.DialogsActivity$DialogsRecyclerView") != null) {
            iAll = iAll + Hooks.all("org.telegram.ui.DialogsActivity$DialogsRecyclerView", "dispatchDraw", new DialogsSelectionHooks.ListDraw()) + Hooks.all("org.telegram.ui.DialogsActivity$DialogsRecyclerView", "drawChild", new DialogsSelectionHooks.RowDraw());
        }
        if (Reflect.cls("org.telegram.ui.DialogsActivity$ContentView") != null) {
            iAll += Hooks.all("org.telegram.ui.DialogsActivity$ContentView", "dispatchDraw", new DialogsSelectionHooks.AfterContent());
        }
        if (Reflect.cls("org.telegram.ui.Cells.DialogCell") != null) {
            iAll = iAll + Hooks.all("org.telegram.ui.Cells.DialogCell", "setChecked", new DialogsSelectionHooks.CellChecked()) + Hooks.all("org.telegram.ui.Cells.DialogCell", "onMeasure", new DialogsSelectionHooks.CellMeasure());
        }
        return Reflect.cls("org.telegram.ui.MainTabsActivity$MainTabsActivityControllerImpl") != null ? iAll + Hooks.all("org.telegram.ui.MainTabsActivity$MainTabsActivityControllerImpl", "setTabsVisible", new DialogsSelectionHooks.TabsHook()) : iAll;
    }

    public static void inval() {
        DialogsSelectionState dialogsSelectionState = ST;
        dialogsSelectionState.lastTouch = SystemClock.uptimeMillis();
        View view = dialogsSelectionState.cvRef.get();
        if (view != null) {
            view.postInvalidateOnAnimation();
        }
    }

    public static void invalidateLists(Object obj, boolean z) {
        try {
            if (ST.needInv || z) {
                Object obj2 = Reflect.get(obj, "viewPages");
                if (obj2 instanceof Object[]) {
                    Object[] objArr = (Object[]) obj2;
                    int length = objArr.length;
                    for (int i = 0; i < length; i++) {
                        Object obj3 = objArr[i];
                        Object obj4 = obj3 == null ? null : Reflect.get(obj3, "listView");
                        if (obj4 instanceof View) {
                            ((View) obj4).postInvalidateOnAnimation();
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static boolean isDialogCell(View view) {
        Class<?> cls = Reflect.cls("org.telegram.ui.Cells.DialogCell");
        return cls != null && cls.isInstance(view);
    }

    public static boolean isSelected(long j) {
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            return (dialogsSelectionState.selList instanceof Collection) && ((Collection) dialogsSelectionState.selList).contains(Long.valueOf(j));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static View item(Object obj, String str) {
        Object obj2 = Reflect.get(obj, str);
        if (obj2 instanceof View) {
            return (View) obj2;
        }
        return null;
    }

    public static void labels(Object obj) {
        String str;
        String str2;
        long jUptimeMillis = SystemClock.uptimeMillis();
        DialogsSelectionState dialogsSelectionState = ST;
        if (dialogsSelectionState.lastPin == null || jUptimeMillis - dialogsSelectionState.labelsAt >= 150) {
            dialogsSelectionState.labelsAt = jUptimeMillis;
            boolean zHas = has(item(obj, "pinItem"), str("UnpinFromTop", Strings.get("engine.unpin_from_top", "Unpin from top")));
            if (zHas) {
                str = "DialogUnpin";
                str2 = "Unpin";
            } else {
                str = "DialogPin";
                str2 = "Pin";
            }
            dialogsSelectionState.lastPin = str(str, str2);
            String str3 = "ChatsUnmute";
            String str4 = "Unmute";
            boolean zHas2 = has(item(obj, "muteItem"), str("ChatsUnmute", "Unmute"));
            if (!zHas2) {
                str3 = "ChatsMute";
                str4 = "Mute";
            }
            dialogsSelectionState.lastMute = str(str3, str4);
            dialogsSelectionState.lastDel = str("Delete", "Delete");
            dialogsSelectionState.lastUnpin = zHas;
            dialogsSelectionState.lastUnmute = zHas2;
        }
    }

    public static boolean modeNow(Object obj) {
        if (obj != null) {
            try {
                if (on()) {
                    Object obj2 = Reflect.get(obj, "actionBar");
                    if ((obj2 instanceof View) && StateMap.truthy(Reflect.call(obj2, "isActionModeShowed", new Object[0])) && !StateMap.truthy(Reflect.get(obj, "onlySelect")) && !StateMap.truthy(Reflect.get(obj, "searchIsShowed")) && !StateMap.truthy(Reflect.get(obj, "searching"))) {
                        return true;
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_dialogs_selection", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static View otherItem(Object obj) {
        View view = ST.otherRef.get();
        if (view != null && view.isAttachedToWindow()) {
            return view;
        }
        try {
            Object obj2 = Reflect.get(obj, "actionBar");
            Object objCall = obj2 == null ? null : Reflect.call(obj2, "getActionMode", new Object[0]);
            if (!(objCall instanceof ViewGroup)) {
                return null;
            }
            ViewGroup viewGroup = (ViewGroup) objCall;
            for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
                View childAt = viewGroup.getChildAt(childCount);
                if (childAt.getClass().getName().endsWith("ActionBarMenuItem")) {
                    ST.otherRef = new WeakReference<>(childAt);
                    return childAt;
                }
            }
        } catch (Throwable thp5) {
            Util.err("dlgsel_other", thp5);
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v43 */
    /* JADX WARN: Type inference failed for: r0v51 */
    /* JADX WARN: Type inference failed for: r10v16 */
    /* JADX WARN: Type inference failed for: r10v7 */
    /* JADX WARN: Type inference failed for: r10v8 */
    /* JADX WARN: Type inference failed for: r10v9 */
    /* JADX WARN: Type inference failed for: r12v7 */
    /* JADX WARN: Type inference failed for: r13v3 */
    /* JADX WARN: Type inference failed for: r13v4, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r13v5 */
    /* JADX WARN: Type inference failed for: r1v38 */
    /* JADX WARN: Type inference failed for: r1v40 */
    /* JADX WARN: Type inference failed for: r1v41, types: [int] */
    /* JADX WARN: Type inference failed for: r1v75 */
    /* JADX WARN: Type inference failed for: r1v76 */
    /* JADX WARN: Type inference failed for: r20v1 */
    /* JADX WARN: Type inference failed for: r26v2 */
    /* JADX WARN: Type inference failed for: r26v3 */
    /* JADX WARN: Type inference failed for: r26v4 */
    /* JADX WARN: Type inference failed for: r9v11 */
    /* JADX WARN: Type inference failed for: r9v12 */
    /* JADX WARN: Type inference failed for: r9v4 */
    /* JADX WARN: Type inference failed for: r9v5, types: [int] */
    /* JADX WARN: Type inference failed for: r9v6 */
    /* JADX WARN: Type inference failed for: r9v7 */
    public static void overlay(View view, Object obj, Canvas canvas) {
        int r13;
        float f;
        float fMin;
        tick(obj, view);
        DialogsSelectionState dialogsSelectionState = ST;
        if (!dialogsSelectionState.want && dialogsSelectionState.prog <= 0.002f) {
            if (dialogsSelectionState.stockHidden && stockFaded(obj)) {
                restoreStock();
            }
            if (dialogsSelectionState.stockHidden) {
                view.postInvalidateOnAnimation();
            }
            if (dialogsSelectionState.cbTouched) {
                invalidateLists(obj, true);
                view.postInvalidateOnAnimation();
                int i = dialogsSelectionState.cbGrace - 1;
                dialogsSelectionState.cbGrace = i;
                if (i <= 0) {
                    dialogsSelectionState.cbTouched = false;
                }
            }
            for (int i2 = 0; i2 < 8; i2++) {
                HIT_ON[i2] = false;
            }
            DialogsSelectionState dialogsSelectionState2 = ST;
            dialogsSelectionState2.pressed = -1;
            dialogsSelectionState2.lastPill = EdgeBlur.EDGE_EXTRA_DP;
            return;
        }
        Object obj2 = Reflect.get(obj, "actionBar");
        if (obj2 instanceof View) {
            View view2 = (View) obj2;
            paints();
            DialogsBar.ctx(view, obj);
            labels(obj);
            int width = view2.getWidth();
            int left = view2.getLeft();
            int top = view2.getTop();
            int iDp = Util.dp(42.0d);
            int iDp2 = Util.dp(12.0d);
            int[] iArr = OV_LOC;
            view.getLocationOnScreen(iArr);
            if (dialogsSelectionState.stock || (dialogsSelectionState.prog > 0.002f && !dialogsSelectionState.edit)) {
                scrim(canvas, left, left + width, view2.getHeight() + top, dialogsSelectionState.stock ? Math.min(1.0f, dialogsSelectionState.prog * 6.0f) : dialogsSelectionState.prog * dialogsSelectionState.prog);
            }
            int iRowCenter = top + rowCenter(view2);
            int i3 = (left + width) - iDp2;
            int i4 = i3 - iDp;
            if (dialogsSelectionState.stock) {
                hideStock(obj, iArr[0] + ((i4 + i3) / 2));
            } else if (dialogsSelectionState.stockHidden) {
                if (stockFaded(obj)) {
                    restoreStock();
                } else {
                    view.postInvalidateOnAnimation();
                }
            }
            View viewOtherItem = dialogsSelectionState.stock ? otherItem(obj) : null;
            float f2 = dialogsSelectionState.stock ? 1.0f : 0.0f;
            float fMax = dialogsSelectionState.stock ? 1.0f : Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, (dialogsSelectionState.prog * 4.0f) - 2.2f));
            if (dialogsSelectionState.stock || (dialogsSelectionState.prog > 0.002f && !dialogsSelectionState.edit)) {
                pill(3, view, canvas, i4, iRowCenter, i3, iDp, iArr, null, (viewOtherItem == null && dialogsSelectionState.stock) ? false : true, f2, EdgeBlur.EDGE_EXTRA_DP, 0);
            } else {
                HIT_ON[3] = false;
            }
            if (dialogsSelectionState.stock || (dialogsSelectionState.prog > 0.002f && !dialogsSelectionState.edit)) {
                dialogsSelectionState.txt.setTextSize(Util.dp(17.0d));
                int i5 = left + iDp2;
                int iMax = i5 + Math.max(((int) Math.ceil(dialogsSelectionState.txt.measureText(done()))) + Util.dp(25.0d), iDp + Util.dp(8.0d));
                pill(4, view, canvas, i5, iRowCenter, iMax, iDp, iArr, done(), true, f2, 17.0f, DialogsBar.editInk());
                boolean[] zArr = HIT_ON;
                zArr[4] = zArr[4] && dialogsSelectionState.stock;
                int iSelCount = selCount();
                if (dialogsSelectionState.stock && iSelCount > 0) {
                    String strPlural = Strings.plural("engine.chats_selected", "%d Chat Selected", "%d Chats Selected", iSelCount);
                    int iDp3 = Util.dp(16.0d);
                    int iMax2 = Math.max(Util.dp(80.0d), (i4 - Util.dp(8.0d)) - (iMax + Util.dp(8.0d)));
                    int i6 = iDp3 * 2;
                    int iCeil = ((int) Math.ceil(dialogsSelectionState.txt.measureText(strPlural))) + i6;
                    if (iCeil > iMax2) {
                        f = ((iMax2 - i6) * 17.0f) / (iCeil - i6);
                    } else {
                        iMax2 = iCeil;
                        f = 17.0f;
                    }
                    int i7 = iMax2 / 2;
                    int iMax3 = Math.max(iMax + Util.dp(8.0d) + i7, Math.min(left + (width / 2), (i4 - Util.dp(8.0d)) - i7));
                    pill(5, view, canvas, iMax3 - i7, iRowCenter, iMax3 + i7, iDp, iArr, strPlural, true, f2, f, Util.themeColor("key_actionBarDefaultTitle", -1));
                }
                r13 = 0;
                zArr[5] = false;
            } else {
                boolean[] zArr2 = HIT_ON;
                zArr2[4] = false;
                zArr2[5] = false;
                r13 = 0;
            }
            int height = ((view.getHeight() - Util.safeInt(Reflect.get(obj, "navigationBarHeight"), r13)) - Util.dp(8.0d)) - (Util.dp(56.0d) / 2);
            int r10 = (shown(item(obj, "pinItem")) || shown(item(obj, "pin2Item"))) ? 1 : r13;
            boolean z = !(!dialogsSelectionState.stock || selCount() <= 0);
            char c = 3;
            boolean[] zArr3 = new boolean[3];
            zArr3[r13] = z && shown(item(obj, "deleteItem"));
            int i8 = 1;
            zArr3[1] = z;
            zArr3[2] = z && r10 != 0;
            int[] iArr2 = OV_W;
            int r1 = r13;
            for (int r9 = r1; r9 < 3; r9++) {
                int iDp4 = Util.dp(62.0d);
                iArr2[r9] = iDp4;
                r1 += iDp4;
            }
            int[] iArr3 = IC_FWD;
            int iDp5 = Util.dp(28.0d);
            int i9 = width - r1;
            int iMax4 = (i9 - (iDp5 * 2)) / 2;
            if (iMax4 < Util.dp(8.0d)) {
                iDp5 = Util.dp(12.0d);
                iMax4 = Math.max(Util.dp(4.0d), (i9 - (iDp5 * 2)) / 2);
            }
            int i10 = iMax4;
            int i11 = left + iDp5;
            if (z) {
                fMin = 1.0f;
            } else {
                DialogsSelectionState dialogsSelectionState3 = ST;
                fMin = dialogsSelectionState3.edit ? 0.0f : Math.min(fMax, dialogsSelectionState3.lastPill);
            }
            DialogsSelectionState dialogsSelectionState4 = ST;
            dialogsSelectionState4.lastPill = fMin;
            dialogsSelectionState4.bubA = fMin;
            int i12 = i11;
            int r11 = r13;
            while (r11 < c) {
                int i13 = iArr3[r11];
                DialogsSelectionState dialogsSelectionState5 = ST;
                dialogsSelectionState5.icon = i13;
                int r20 = r11;
                pill(r11, view, canvas, i12, height, i12 + iArr2[r11], iDp, iArr, null, zArr3[r11], fMin, 15.0f, i13 == i8 ? -47814 : r13);
                dialogsSelectionState5.icon = r13;
                i12 += iArr2[r20] + i10;
                zArr3 = zArr3;
                i8 = 1;
                c = 3;
                r11 = r20 + 1;
            }
            DialogsSelectionState dialogsSelectionState6 = ST;
            float f3 = dialogsSelectionState6.prog;
            if ((f3 > 0.002f && f3 < 0.998f) || dialogsSelectionState6.pressed >= 0 || SystemClock.uptimeMillis() - dialogsSelectionState6.lastTouch < 1000 || dialogsSelectionState6.needInv) {
                view.postInvalidateOnAnimation();
            }
            invalidateLists(obj, false);
            if (dialogsSelectionState6.loggedBubbles) {
                return;
            }
            dialogsSelectionState6.loggedBubbles = true;
        }
    }

    public static void paints() {
        DialogsSelectionState dialogsSelectionState = ST;
        if (dialogsSelectionState.txt != null) {
            return;
        }
        Paint paint = new Paint(1);
        dialogsSelectionState.txt = paint;
        paint.setTypeface(Typeface.create("sans-serif-medium", 0));
        dialogsSelectionState.txt.setTextAlign(Paint.Align.CENTER);
        Paint paint2 = new Paint(1);
        dialogsSelectionState.ring = paint2;
        paint2.setStyle(Paint.Style.STROKE);
        Paint paint3 = new Paint(1);
        dialogsSelectionState.fillP = paint3;
        paint3.setStyle(Paint.Style.FILL);
        Paint paint4 = new Paint(1);
        dialogsSelectionState.tick = paint4;
        paint4.setStyle(Paint.Style.STROKE);
        dialogsSelectionState.tick.setStrokeCap(Paint.Cap.ROUND);
        dialogsSelectionState.tick.setStrokeJoin(Paint.Join.ROUND);
    }

    /* JADX WARN: Code duplicated, block: B:15:0x009c  */
    public static void pill(int i, View view, Canvas canvas, int i2, int i3, int i4, int i5, int[] iArr, String str, boolean z, float f, float f2, int i6) {
        boolean z2;
        if (f <= 0.01f) {
            HIT_ON[i] = false;
            return;
        }
        String str2 = PIDS[i];
        int i7 = i3 - (i5 / 2);
        int i8 = i7 + i5;
        StateMap stateMap = DialogsBar.I;
        double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, str2, i2, i7, i4, i8, false);
        double[] dArrLqContent = LiquidPress.lqContent(stateMap, str2, i5);
        int iRint = (int) Math.rint(dArrLqRect[0]);
        int iRint2 = (int) Math.rint(dArrLqRect[1]);
        int iRint3 = (int) Math.rint(dArrLqRect[2]);
        int iRint4 = (int) Math.rint(dArrLqRect[3]);
        double[] dArr = HIT[i];
        int i9 = iArr[0];
        dArr[0] = i9 + i2;
        int i10 = iArr[1];
        dArr[1] = i10 + i7;
        dArr[2] = i9 + i4;
        dArr[3] = i10 + i8;
        boolean[] zArr = HIT_ON;
        if (i < 6) {
            DialogsSelectionState dialogsSelectionState = ST;
            if (!dialogsSelectionState.want || (i >= 3 && !dialogsSelectionState.stock)) {
                z2 = false;
            } else {
                z2 = true;
            }
        } else {
            z2 = true;
        }
        zArr[i] = z2;
        HIT_EN[i] = z;
        String str3 = "sh" + i;
        StateMap stateMapInfo = stateMap.info(str3);
        if (stateMapInfo == null) {
            stateMapInfo = new StateMap();
            stateMap.put(str3, stateMapInfo);
        }
        double d = f;
        GlassPill.drawPill(stateMapInfo, view, stateMap.get("parent"), canvas, iRint, iRint2, iRint3, iRint4, true, d, null);
        try {
            LiquidPress.lqHighlight(stateMap, view, canvas, str2, iRint, iRint2, iRint3, iRint4, d, false);
        } catch (Throwable unused) {
        }
        double d2 = (((double) (i2 + i4)) / 2.0d) + dArrLqContent[1];
        double d3 = ((double) i3) + dArrLqContent[2];
        float f3 = (float) dArrLqContent[0];
        int iThemeColor = i6 != 0 ? i6 : Util.themeColor("key_actionBarDefaultIcon", -1);
        float f4 = (z ? 1.0f : 0.38f) * f;
        canvas.save();
        canvas.translate((float) d2, (float) d3);
        canvas.scale(f3, f3);
        if (str != null) {
            DialogsSelectionState dialogsSelectionState2 = ST;
            Util.pcolor(dialogsSelectionState2.txt, iThemeColor, f4);
            dialogsSelectionState2.txt.setTextSize(Util.dp(f2));
            Paint.FontMetrics fontMetrics = dialogsSelectionState2.txt.getFontMetrics();
            canvas.drawText(str, EdgeBlur.EDGE_EXTRA_DP, (-(fontMetrics.ascent + fontMetrics.descent)) / 2.0f, dialogsSelectionState2.txt);
        } else {
            DialogsSelectionState dialogsSelectionState3 = ST;
            if (dialogsSelectionState3.icon > 0) {
                drawIcon(canvas, dialogsSelectionState3.icon, iThemeColor, f4);
            } else if (dialogsSelectionState3.chev) {
                if (dialogsSelectionState3.chevP == null) {
                    dialogsSelectionState3.chevP = new Paint(1);
                    dialogsSelectionState3.chevP.setStyle(Paint.Style.STROKE);
                    dialogsSelectionState3.chevP.setStrokeCap(Paint.Cap.ROUND);
                }
                dialogsSelectionState3.chevP.setStrokeWidth(Util.dp(2.0d));
                Util.pcolor(dialogsSelectionState3.chevP, iThemeColor, f4);
                float fDp = Util.dp(3.6d);
                float fDp2 = Util.dp(7.0d);
                float f5 = -fDp;
                canvas.drawLine(f5, EdgeBlur.EDGE_EXTRA_DP, fDp, -fDp2, dialogsSelectionState3.chevP);
                canvas.drawLine(f5, EdgeBlur.EDGE_EXTRA_DP, fDp, fDp2, dialogsSelectionState3.chevP);
            } else {
                dialogsSelectionState3.fillP.setStyle(Paint.Style.FILL);
                Util.pcolor(dialogsSelectionState3.fillP, iThemeColor, f4);
                float fDp3 = Util.dp(2.4d);
                float fDp4 = Util.dp(7.2d);
                for (int i11 = -1; i11 <= 1; i11++) {
                    canvas.drawCircle(i11 * fDp4, EdgeBlur.EDGE_EXTRA_DP, fDp3, ST.fillP);
                }
            }
        }
        canvas.restore();
    }

    public static void restoreArc() {
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            View view = dialogsSelectionState.arcBackRef.get();
            if (view != null && view.getAlpha() != 1.0f) {
                view.setAlpha(1.0f);
            }
            View view2 = dialogsSelectionState.arcMenuRef.get();
            if (view2 != null && view2.getVisibility() != 0) {
                view2.setVisibility(0);
            }
            View view3 = dialogsSelectionState.arcTitleRef.get();
            if (view3 != null && view3.getAlpha() != 1.0f) {
                view3.setAlpha(1.0f);
            }
        } catch (Throwable unused) {
        }
        DialogsSelectionState dialogsSelectionState2 = ST;
        dialogsSelectionState2.arcHidden = false;
        dialogsSelectionState2.arcOn = false;
        boolean[] zArr = HIT_ON;
        zArr[6] = false;
        zArr[7] = false;
    }

    public static void restoreStock() {
        try {
            Object obj = ST.actRef.get();
            if (obj != null) {
                String[] strArr = {"pinItem", "muteItem", "deleteItem", "actionModeCloseView", "selectedDialogsCountTextView"};
                for (int i = 0; i < 5; i++) {
                    View viewItem = item(obj, strArr[i]);
                    if (viewItem != null) {
                        if (viewItem.getAlpha() != 1.0f) {
                            viewItem.setAlpha(1.0f);
                        }
                        if (!viewItem.isEnabled()) {
                            viewItem.setEnabled(true);
                        }
                    }
                }
            }
            View view = ST.otherRef.get();
            if (view != null) {
                if (view.getAlpha() != 1.0f) {
                    view.setAlpha(1.0f);
                }
                if (view.getTranslationX() != EdgeBlur.EDGE_EXTRA_DP) {
                    view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                }
            }
        } catch (Throwable unused) {
        }
        ST.stockHidden = false;
    }

    public static View rowAt(MotionEvent motionEvent) {
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            Object obj = dialogsSelectionState.actRef.get();
            if (obj == null) {
                return null;
            }
            Object obj2 = Reflect.get(obj, "actionBar");
            View view = dialogsSelectionState.cvRef.get();
            if ((obj2 instanceof View) && view != null) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                if (motionEvent.getRawY() < iArr[1] + ((View) obj2).getBottom()) {
                    return null;
                }
                Object obj3 = Reflect.get(obj, "viewPages");
                Object obj4 = obj3 instanceof Object[] ? ((Object[]) obj3)[0] : null;
                Object obj5 = obj4 == null ? null : Reflect.get(obj4, "listView");
                if (!(obj5 instanceof ViewGroup)) {
                    return null;
                }
                ViewGroup viewGroup = (ViewGroup) obj5;
                int[] iArr2 = new int[2];
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    View childAt = viewGroup.getChildAt(i);
                    if (rowOk(childAt, viewGroup)) {
                        childAt.getLocationOnScreen(iArr2);
                        if (motionEvent.getRawX() >= iArr2[0] && motionEvent.getRawX() <= iArr2[0] + childAt.getWidth() && motionEvent.getRawY() >= iArr2[1] && motionEvent.getRawY() <= iArr2[1] + childAt.getHeight()) {
                            return childAt;
                        }
                    }
                }
            }
            return null;
        } catch (Throwable thp6) {
            Util.err("dlgsel_rowat", thp6);
        }
        return null;
    }

    public static int rowCenter(View view) {
        int iIntValue = 0;
        int iSafeInt = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), Util.dp(56.0d));
        if (StateMap.truthy(Reflect.call(view, "getOccupyStatusBar", new Object[0]))) {
            Object obj = Reflect.getStatic(Reflect.cls(HeaderLayout.AU_NAME), "statusBarHeight");
            if (obj instanceof Number) {
                iIntValue = ((Number) obj).intValue();
            }
        }
        return iIntValue + (iSafeInt / 2);
    }

    public static long[] rowInfo(View view, View view2) {
        long jLongValue = 0;
        long[] jArr = ROWC.get(view);
        if (jArr != null && jArr[0] == ST.lastTick) {
            return jArr;
        }
        long j = 0;
        try {
            if (isDialogCell(view) && view.getParent() == view2) {
                Object objCall = Reflect.call(view, "getDialogId", new Object[0]);
                jLongValue = objCall instanceof Number ? ((Number) objCall).longValue() : 0L;
                if (jLongValue != 0) {
                    try {
                        if (!StateMap.truthy(Reflect.call(view, "isDialogFolder", new Object[0]))) {
                            j = 1;
                        }
                    } catch (Throwable unused) {
                    }
                }
            } else {
                jLongValue = 0;
            }
        } catch (Throwable unused2) {
        }
        if (jArr == null) {
            WeakHashMap<View, long[]> weakHashMap = ROWC;
            if (weakHashMap.size() > 64) {
                weakHashMap.clear();
            }
            jArr = new long[3];
            weakHashMap.put(view, jArr);
        }
        jArr[0] = ST.lastTick;
        jArr[1] = j;
        jArr[2] = jLongValue;
        return jArr;
    }

    public static boolean rowOk(View view, View view2) {
        return rowInfo(view, view2)[1] == 1;
    }

    public static void scrim(Canvas canvas, int i, int i2, int i3, float f) {
        if (f <= 0.01f) {
            return;
        }
        int iThemeColor = Util.themeColor("key_windowBackgroundWhite", -14935010) | (-16777216);
        int iDp = Util.dp(22.0d) + i3;
        DialogsSelectionState dialogsSelectionState = ST;
        if (dialogsSelectionState.scrimShader == null || dialogsSelectionState.scrimH != iDp || dialogsSelectionState.scrimColor != iThemeColor) {
            dialogsSelectionState.scrimH = iDp;
            dialogsSelectionState.scrimColor = iThemeColor;
            float f2 = iDp;
            dialogsSelectionState.scrimShader = new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f2, new int[]{iThemeColor, iThemeColor, 16777215 & iThemeColor}, new float[]{EdgeBlur.EDGE_EXTRA_DP, Math.max(0.01f, i3 / f2), 1.0f}, Shader.TileMode.CLAMP);
            if (dialogsSelectionState.scrimP == null) {
                dialogsSelectionState.scrimP = new Paint();
            }
            dialogsSelectionState.scrimP.setShader(dialogsSelectionState.scrimShader);
        }
        dialogsSelectionState.scrimP.setAlpha((int) (Math.min(1.0f, f) * 255.0f));
        canvas.drawRect(i, EdgeBlur.EDGE_EXTRA_DP, i2, iDp, dialogsSelectionState.scrimP);
    }

    public static int selCount() {
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            if (dialogsSelectionState.selList instanceof Collection) {
                return ((Collection) dialogsSelectionState.selList).size();
            }
            return 0;
        } catch (Throwable unused) {
            return 0;
        }
    }

    public static boolean shown(View view) {
        return view != null && view.getVisibility() == 0;
    }

    public static float stepChk(long j, boolean z) {
        HashMap<Long, Float> map = CHK;
        Float f = map.get(Long.valueOf(j));
        float fFloatValue = f == null ? 0.0f : f.floatValue();
        float f2 = z ? 1.0f : 0.0f;
        if (fFloatValue != f2) {
            DialogsSelectionState dialogsSelectionState = ST;
            float f3 = dialogsSelectionState.frameDt / 190.0f;
            fFloatValue = fFloatValue < f2 ? Math.min(f2, fFloatValue + f3) : Math.max(f2, fFloatValue - f3);
            if (fFloatValue != f2) {
                dialogsSelectionState.needInv = true;
            }
        }
        Long lValueOf = Long.valueOf(j);
        if (fFloatValue <= EdgeBlur.EDGE_EXTRA_DP) {
            map.remove(lValueOf);
        } else {
            map.put(lValueOf, Float.valueOf(fFloatValue));
        }
        return fFloatValue;
    }

    public static boolean stockFaded(Object obj) {
        try {
            if (SystemClock.uptimeMillis() - ST.lastStockAt > 1500) {
                return true;
            }
            Object obj2 = Reflect.get(obj, "actionBar");
            Object obj3 = obj2 == null ? null : Reflect.get(obj2, "actionMode");
            if (!(obj3 instanceof View)) {
                return true;
            }
            View view = (View) obj3;
            if (view.getVisibility() == 0 && view.getAlpha() >= 0.02f && view.isAttachedToWindow()) {
                return !StateMap.truthy(Reflect.call(obj2, "isActionModeShowed", new Object[0])) && view.getAlpha() < 0.02f;
            }
            return true;
        } catch (Throwable unused) {
            return true;
        }
    }

    public static String str(String str, String str2) {
        try {
            Object obj = Reflect.getStatic(Reflect.cls("org.telegram.messenger.R$string"), str);
            if (obj instanceof Number) {
                Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", Integer.valueOf(((Number) obj).intValue()));
                if ((objCallStatic instanceof CharSequence) && ((CharSequence) objCallStatic).length() > 0) {
                    return objCallStatic.toString();
                }
            }
        } catch (Throwable unused) {
        }
        return str2;
    }

    public static void tick(final Object obj, View view) {
        long jUptimeMillis = SystemClock.uptimeMillis();
        DialogsSelectionState dialogsSelectionState = ST;
        Object obj2 = dialogsSelectionState.actRef.get();
        int iMin = 0;
        if (obj2 != obj) {
            if (obj2 != null) {
                restoreStock();
            }
            dialogsSelectionState.actRef = new WeakReference<>(obj);
            dialogsSelectionState.lin = EdgeBlur.EDGE_EXTRA_DP;
            dialogsSelectionState.prog = EdgeBlur.EDGE_EXTRA_DP;
            dialogsSelectionState.want = false;
            dialogsSelectionState.wasWant = false;
            CHK.clear();
            for (int i = 0; i < 8; i++) {
                HIT_ON[i] = false;
                DialogsBar.I.put("sh" + i, null);
            }
            DialogsSelectionState dialogsSelectionState2 = ST;
            dialogsSelectionState2.pressed = -1;
            dialogsSelectionState2.lastTick = 0L;
        }
        if (view != null) {
            DialogsSelectionState dialogsSelectionState3 = ST;
            if (dialogsSelectionState3.cvRef.get() != view && view.getClass().getName().contains("ContentView")) {
                dialogsSelectionState3.cvRef = new WeakReference<>(view);
            }
        }
        DialogsSelectionState dialogsSelectionState4 = ST;
        if (jUptimeMillis == dialogsSelectionState4.lastTick) {
            return;
        }
        float fMin = dialogsSelectionState4.lastTick == 0 ? 16.0f : Math.min(50.0f, jUptimeMillis - dialogsSelectionState4.lastTick);
        dialogsSelectionState4.lastTick = jUptimeMillis;
        dialogsSelectionState4.frameDt = fMin;
        dialogsSelectionState4.stock = modeNow(obj);
        if (dialogsSelectionState4.stock) {
            dialogsSelectionState4.lastStockAt = jUptimeMillis;
        }
        if (dialogsSelectionState4.edit && (StateMap.truthy(Reflect.get(obj, "onlySelect")) || StateMap.truthy(Reflect.get(obj, "searchIsShowed")) || StateMap.truthy(Reflect.get(obj, "searching")))) {
            dialogsSelectionState4.edit = false;
        }
        dialogsSelectionState4.want = dialogsSelectionState4.stock || dialogsSelectionState4.edit;
        dialogsSelectionState4.selList = (dialogsSelectionState4.want || dialogsSelectionState4.prog > EdgeBlur.EDGE_EXTRA_DP) ? Reflect.get(obj, "selectedDialogs") : null;
        float f = fMin / 260.0f;
        dialogsSelectionState4.lin = dialogsSelectionState4.want ? Math.min(1.0f, dialogsSelectionState4.lin + f) : Math.max(EdgeBlur.EDGE_EXTRA_DP, dialogsSelectionState4.lin - f);
        dialogsSelectionState4.prog = dialogsSelectionState4.lin * dialogsSelectionState4.lin * (3.0f - (dialogsSelectionState4.lin * 2.0f));
        dialogsSelectionState4.needInv = dialogsSelectionState4.lin > EdgeBlur.EDGE_EXTRA_DP && dialogsSelectionState4.lin < 1.0f;
        int iDp = Util.dp(38.0d);
        int iDp2 = Util.dp(4.0d);
        if (dialogsSelectionState4.prog >= 0.995f) {
            iMin = iDp;
        } else if (dialogsSelectionState4.prog > 0.005f) {
            iMin = Math.min(iDp, Math.round((iDp * dialogsSelectionState4.prog) / iDp2) * iDp2);
        }
        dialogsSelectionState4.rowQ = iMin;
        if (dialogsSelectionState4.want != dialogsSelectionState4.wasWant) {
            dialogsSelectionState4.wasWant = dialogsSelectionState4.want;
            if (dialogsSelectionState4.cvRef.get() != null) {
                view = dialogsSelectionState4.cvRef.get();
            }
            final int iCurrent = Lifecycle.current();
            if (view != null) {
                view.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsSelection.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Lifecycle.valid(iCurrent)) {
                            try {
                                Reflect.call(obj, "checkUi_mainTabsVisible", new Object[0]);
                            } catch (Throwable unused) {
                            }
                        }
                    }
                });
            }
        }
        if (dialogsSelectionState4.want || dialogsSelectionState4.lin != EdgeBlur.EDGE_EXTRA_DP) {
            return;
        }
        CHK.clear();
    }

    public static boolean touch(MotionEvent motionEvent, int i, Object obj) {
        View viewRowAt;
        try {
            DialogsSelectionState dialogsSelectionState = ST;
            if (dialogsSelectionState.injecting) {
                return false;
            }
            View view = dialogsSelectionState.cvRef.get();
            if (i == 0) {
                dialogsSelectionState.pressed = -1;
                dialogsSelectionState.tapCell = null;
                if (on() && view != null && view.isShown()) {
                    if (!dialogsSelectionState.arcOn && (!dialogsSelectionState.want || dialogsSelectionState.prog < 0.6f)) {
                        return false;
                    }
                    int iHit = hit(motionEvent, 0.0d);
                    if (iHit < 0) {
                        if (dialogsSelectionState.edit && !dialogsSelectionState.stock && !dialogsSelectionState.arcOn && (viewRowAt = rowAt(motionEvent)) != null) {
                            dialogsSelectionState.tapCell = viewRowAt;
                            dialogsSelectionState.tapX = motionEvent.getRawX();
                            dialogsSelectionState.tapY = motionEvent.getRawY();
                        }
                        return false;
                    }
                    dialogsSelectionState.pressed = iHit;
                    if (HIT_EN[iHit]) {
                        double[] dArr = HIT[iHit];
                        double rawX = motionEvent.getRawX();
                        double d = dArr[0];
                        LiquidPress.lqDown(DialogsBar.I, PIDS[iHit], motionEvent.getRawX(), motionEvent.getRawY(), Math.max(0.0d, Math.min(1.0d, (rawX - d) / Math.max(1.0d, dArr[2] - d))), dArr[2] - dArr[0]);
                    }
                    inval();
                    return true;
                }
                return false;
            }
            if (dialogsSelectionState.pressed < 0) {
                if (dialogsSelectionState.tapCell == null) {
                    return false;
                }
                if (dialogsSelectionState.stock) {
                    dialogsSelectionState.tapCell = null;
                    return false;
                }
                float fMax = Math.max(Math.abs(motionEvent.getRawX() - dialogsSelectionState.tapX), Math.abs(motionEvent.getRawY() - dialogsSelectionState.tapY));
                if (i == 2) {
                    if (fMax > Util.dp(8.0d)) {
                        dialogsSelectionState.tapCell = null;
                    }
                    return false;
                }
                if (i == 3) {
                    dialogsSelectionState.tapCell = null;
                    return false;
                }
                if (i == 1) {
                    final View view2 = dialogsSelectionState.tapCell;
                    dialogsSelectionState.tapCell = null;
                    if (fMax <= Util.dp(8.0d) && (obj instanceof Activity)) {
                        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                        motionEventObtain.setAction(3);
                        dialogsSelectionState.injecting = true;
                        try {
                            ((Activity) obj).dispatchTouchEvent(motionEventObtain);
                            dialogsSelectionState.injecting = false;
                            motionEventObtain.recycle();
                            final Object obj2 = dialogsSelectionState.actRef.get();
                            final int iCurrent = Lifecycle.current();
                            view2.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsSelection.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (Lifecycle.valid(iCurrent)) {
                                        try {
                                            Reflect.call(obj2, "showOrUpdateActionMode", Long.valueOf(((Number) Reflect.call(view2, "getDialogId", new Object[0])).longValue()), view2);
                                        } catch (Throwable thp7) {
                                            Log.once("dlg sel first select FAILED " + thp7);
                                        }
                                    }
                                }
                            });
                            return true;
                        } catch (Throwable thp8) {
                            ST.injecting = false;
                            motionEventObtain.recycle();
                            throw thp8;
                        }
                    }
                }
                return false;
            }
            if (i == 2) {
                if (HIT_EN[dialogsSelectionState.pressed]) {
                    LiquidPress.lqMoveTo(DialogsBar.I, PIDS[dialogsSelectionState.pressed], motionEvent);
                }
                inval();
                return true;
            }
            if (i == 1 || i == 3) {
                int i2 = dialogsSelectionState.pressed;
                dialogsSelectionState.pressed = -1;
                boolean[] zArr = HIT_EN;
                if (zArr[i2]) {
                    LiquidPress.lqUp(DialogsBar.I, PIDS[i2]);
                }
                inval();
                if (i == 1 && zArr[i2] && ((dialogsSelectionState.want || i2 >= 6) && hit(motionEvent, Util.dp(10.0d)) == i2)) {
                    fire(i2);
                }
                return true;
            }
        } catch (Throwable th2) {
            DialogsSelectionState dialogsSelectionState2 = ST;
            dialogsSelectionState2.pressed = -1;
            dialogsSelectionState2.tapCell = null;
            Util.err("dlgsel_touch", th2);
        }
        return false;
    }

    public static void unloadAll() {
        try {
            restoreStock();
            restoreArc();
            Object obj = ST.actRef.get();
            if (obj != null) {
                Object obj2 = Reflect.get(obj, "viewPages");
                if (obj2 instanceof Object[]) {
                    Object[] objArr = (Object[]) obj2;
                    int length = objArr.length;
                    for (int i = 0; i < length; i++) {
                        Object obj3 = objArr[i];
                        Object obj4 = obj3 == null ? null : Reflect.get(obj3, "listView");
                        if (obj4 instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) obj4;
                            for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                                Object obj5 = isDialogCell(viewGroup.getChildAt(i2)) ? Reflect.get(viewGroup.getChildAt(i2), "checkBox") : null;
                                if ((obj5 instanceof View) && ((View) obj5).getAlpha() != 1.0f) {
                                    ((View) obj5).setAlpha(1.0f);
                                }
                            }
                            viewGroup.invalidate();
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
        DialogsSelectionState dialogsSelectionState = ST;
        dialogsSelectionState.edit = false;
        dialogsSelectionState.stock = false;
        dialogsSelectionState.rowQ = 0;
        dialogsSelectionState.prog = EdgeBlur.EDGE_EXTRA_DP;
        try {
            Object obj6 = dialogsSelectionState.actRef.get();
            Object obj7 = obj6 == null ? null : Reflect.get(obj6, "viewPages");
            if (obj7 instanceof Object[]) {
                Object[] objArr2 = (Object[]) obj7;
                int length2 = objArr2.length;
                for (int i3 = 0; i3 < length2; i3++) {
                    Object obj8 = objArr2[i3];
                    Object obj9 = obj8 == null ? null : Reflect.get(obj8, "listView");
                    if (obj9 instanceof View) {
                        ST.rowsDirty = true;
                        applyRows((View) obj9);
                    }
                }
            }
        } catch (Throwable unused2) {
        }
        DialogsSelectionState dialogsSelectionState2 = ST;
        dialogsSelectionState2.lin = EdgeBlur.EDGE_EXTRA_DP;
        dialogsSelectionState2.prog = EdgeBlur.EDGE_EXTRA_DP;
        dialogsSelectionState2.want = false;
        dialogsSelectionState2.wasWant = false;
        dialogsSelectionState2.needInv = false;
        dialogsSelectionState2.cbTouched = false;
        dialogsSelectionState2.rowsDirty = false;
        CHK.clear();
        for (int i4 = 0; i4 < 8; i4++) {
            HIT_ON[i4] = false;
        }
        DialogsSelectionState dialogsSelectionState3 = ST;
        dialogsSelectionState3.pressed = -1;
        dialogsSelectionState3.selList = null;
        dialogsSelectionState3.actRef = new WeakReference<>(null);
        dialogsSelectionState3.cvRef = new WeakReference<>(null);
        dialogsSelectionState3.otherRef = new WeakReference<>(null);
    }
}
