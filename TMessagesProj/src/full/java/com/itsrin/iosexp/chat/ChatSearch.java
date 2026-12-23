package com.itsrin.iosexp.chat;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.core.Strings;
import com.itsrin.iosexp.dialogs.DialogsSelection;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
/* loaded from: /tmp/opencode/ios_experience.dex */
public final class ChatSearch {
    public static final int SRCH_BTN_DP = 46;
    public static final int SRCH_CHIP_SHIFT_DP = 12;
    public static final int SRCH_CLEAR_DP = 18;
    public static final int SRCH_CLEAR_RIGHT_DP = 24;
    public static final int SRCH_EDGE_DP = 6;
    public static final int SRCH_GAP_DP = 8;
    public static final int SRCH_RIGHT_CUT_DP = 14;
    public static final String SRCH_TAG = "iosexp_search_close";
    public static final int SRCH_TAGS_GAP_DP = 8;
    public static final int SRCH_TAGS_H_DP = 30;
    public static final String SRCH_TAGS_TAG = "iosexp_search_tags";
    public static final int SRCH_TEXT_SHIFT_DP = 28;
    private static StateMap oInfo;
    private static int oMode;
    private static WeakReference<View> oPill = new WeakReference<>(null);
    private static StateMap xInfo;
    private static boolean xPill;
    private static boolean xTrack;

    /* loaded from: /tmp/opencode/ios_experience.dex */
    public static final class BubbleDrawHook extends XC_MethodHook {
        public BubbleDrawHook() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                ChatSearch.drawBubbleFallback((View) methodHookParam.thisObject, (Canvas) methodHookParam.args[0]);
            } catch (Throwable thp1) {
                Util.err("bubble_draw", thp1);
            }
        }
    }

    private ChatSearch() {
    }

    private static int abHeight() {
        return Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
    }

    public static void drawBubbleFallback(View view, Canvas canvas) {
        StateMap stateMap = StateRegistry.CONT.get(Integer.valueOf(view.hashCode()));
        if (stateMap != null && stateMap.b("ready") && stateMap.info("cfg").b("bubble")) {
            stateMap.put("frames", Integer.valueOf(stateMap.i("frames", 0) + 1));
            Object obj = stateMap.get("bar_key");
            StateMap stateMap2 = obj != null ? StateRegistry.BARS.get(obj) : null;
            if (stateMap2 == null || (stateMap.i("frames", 0) >= 12 && Util.now() - stateMap2.d("bar_t", 0.0d) >= 800.0d)) {
                double d = stateMap.anim("al").get();
                double d2 = stateMap.anim("ar").get();
                if (d2 - d < 1.0d) {
                    return;
                }
                int dp = Util.dp(46.0d);
                int rint = (int) Math.rint(stateMap.d("cy", 0.0d) - (dp / 2.0d));
                GlassPill.drawPill(stateMap, view, stateMap.get("parent"), canvas, (int) Math.rint(d), rint, (int) Math.rint(d2), rint + dp, stateMap.info("cfg").b("glass"), 1.0d, null);
                if (stateMap.anim("al").running() || stateMap.anim("ar").running()) {
                    view.postInvalidateOnAnimation();
                }
            }
        }
    }

    private static boolean fwd(StateMap stateMap, MotionEvent motionEvent) {
        try {
            StateMap info = stateMap.info("srch");
            Object obj = info != null ? info.get("c") : null;
            if (obj instanceof View) {
                View view = (View) obj;
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                MotionEvent obtain = MotionEvent.obtain(motionEvent);
                obtain.setLocation(motionEvent.getRawX() - iArr[0], motionEvent.getRawY() - iArr[1]);
                boolean dispatchTouchEvent = view.dispatchTouchEvent(obtain);
                obtain.recycle();
                return dispatchTouchEvent;
            }
            return false;
        } catch (Throwable thp2) {
            Util.err("srch_fwd", thp2);
            return false;
        }
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "dispatchDraw", new BubbleDrawHook());
    }

    private static boolean pillHit(StateMap stateMap, MotionEvent motionEvent) {
        try {
            View view = (View) stateMap.get("bar");
            int dp = Util.dp(46.0d);
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            int height = view.getHeight() - Math.floorDiv(abHeight() + dp, 2);
            int i = iArr[0];
            float f = i;
            float width = (((i + view.getWidth()) - Util.dp(6.0d)) - dp) - Util.dp(4.0d);
            float dp2 = (iArr[1] + height) - Util.dp(4.0d);
            float dp3 = iArr[1] + height + dp + Util.dp(4.0d);
            float rawX = motionEvent.getRawX();
            float rawY = motionEvent.getRawY();
            return f <= rawX && rawX <= width && dp2 <= rawY && rawY <= dp3;
        } catch (Throwable unused) {
            return false;
        }
    }

    private static void pillRestore() {
        View view = oPill.get();
        if (view == null) {
            return;
        }
        try {
            view.animate().cancel();
            view.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator(2.4f)).setDuration(380L).start();
        } catch (Throwable unused) {
        }
    }

    public static View srchButton(final StateMap stateMap, View view) {
        Object obj = stateMap.get("srch_btn");
        if (obj != null || stateMap.b("srch_btn_failed")) {
            return (View) obj;
        }
        try {
            ViewGroup viewGroup = (ViewGroup) view;
            View view2 = new View(view.getContext());
            view2.setClickable(true);
            view2.setFocusable(false);
            view2.setVisibility(8);
            try {
                view2.setTag(SRCH_TAG);
            } catch (Throwable unused) {
            }
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(Util.dp(46.0d), Util.dp(46.0d));
            layoutParams.gravity = 53;
            layoutParams.rightMargin = Util.dp(6.0d);
            layoutParams.topMargin = 0;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                try {
                    View childAt = viewGroup.getChildAt(i);
                    if (childAt != null && SRCH_TAG.equals(String.valueOf(childAt.getTag()))) {
                        childAt.setVisibility(8);
                    }
                } catch (Throwable unused2) {
                }
            }
            viewGroup.addView(view2, layoutParams);
            view2.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.chat.ChatSearch.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    try {
                        ChatSearch.srchClose(stateMap);
                    } catch (Throwable thp3) {
                        Util.err("srch_click", thp3);
                    }
                }
            });
            stateMap.put("srch_btn", view2);
            return view2;
        } catch (Throwable thp4) {
            stateMap.put("srch_btn_failed", Boolean.TRUE);
            Util.err("srch_button", thp4);
            return null;
        }
    }

    public static Drawable srchClearDrawable(StateMap stateMap, View view, int i) {
        Object obj = stateMap.get("clr_d");
        if (obj == null || !Integer.valueOf(i).equals(stateMap.get("clr_ink"))) {
            int max = Math.max(8, Util.dp(18.0d));
            Bitmap createBitmap = Bitmap.createBitmap(max, max, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(createBitmap);
            Paint paint = new Paint(1);
            paint.setStyle(Paint.Style.FILL);
            Util.pcolor(paint, Util.withAlpha(i, 235));
            double d = max;
            double d2 = d / 2.0d;
            float f = (float) d2;
            canvas.drawCircle(f, f, f, paint);
            int i2 = Util.lum(i) > 127.0d ? -12961220 : -1;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(max * 0.11f);
            Util.pcolor(paint, i2);
            double d3 = d * 0.17d;
            float f2 = (float) (d2 - d3);
            float f3 = (float) (d2 + d3);
            canvas.drawLine(f2, f2, f3, f3, paint);
            canvas.drawLine(f2, f3, f3, f2, paint);
            BitmapDrawable bitmapDrawable = new BitmapDrawable(view.getContext().getResources(), createBitmap);
            stateMap.put("clr_d", bitmapDrawable);
            stateMap.put("clr_ink", Integer.valueOf(i));
            return bitmapDrawable;
        }
        return (Drawable) obj;
    }

    public static void srchClearReset(StateMap stateMap) {
        try {
            ImageView imageView = (ImageView) stateMap.get("clr");
            TextView textView = (TextView) stateMap.get("fld");
            if (imageView != null && stateMap.get("clr_rm0") != null) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) imageView.getLayoutParams();
                if (marginLayoutParams.rightMargin != stateMap.i("clr_rm0", 0)) {
                    marginLayoutParams.rightMargin = stateMap.i("clr_rm0", 0);
                    imageView.setLayoutParams(marginLayoutParams);
                }
            }
            if (textView != null && stateMap.get("fm_orig") != null) {
                ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
                if (marginLayoutParams2.rightMargin != stateMap.i("fm_orig", 0)) {
                    marginLayoutParams2.rightMargin = stateMap.i("fm_orig", 0);
                    textView.setLayoutParams(marginLayoutParams2);
                }
            }
            if (textView != null && stateMap.b("hcut")) {
                CharSequence hint = textView.getHint();
                String charSequence = hint != null ? hint.toString() : "";
                String s = stateMap.get("hint_full") != null ? stateMap.s("hint_full") : "";
                if (!s.isEmpty() && charSequence.equals(s.substring(0, s.length() - 1))) {
                    textView.setHint(s);
                }
            }
            stateMap.put("hcut", Boolean.FALSE);
            stateMap.put("hpad", Double.valueOf(0.0d));
            stateMap.put("cx", Double.valueOf(0.0d));
            stateMap.put("fm_t", Double.valueOf(0.0d));
        } catch (Throwable thp5) {
            Util.err("srch_clear_reset", thp5);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:64:0x0198  */
    /* JADX WARN: Removed duplicated region for block: B:79:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void srchClearStep(StateMap stateMap, View view, StateMap stateMap2, ViewGroup viewGroup, double d) {
        boolean z;
        boolean z2;
        ImageView imageView = (ImageView) stateMap2.get("clr");
        TextView textView = (TextView) stateMap2.get("fld");
        if (imageView == null) {
            if (stateMap2.i("clr_tried", 0) > 6) {
                return;
            }
            stateMap2.put("clr_tried", Integer.valueOf(stateMap2.i("clr_tried", 0) + 1));
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (childAt instanceof ImageView) {
                    imageView = (ImageView) childAt;
                } else if (childAt instanceof TextView) {
                    textView = (TextView) childAt;
                }
            }
            if (imageView == null) {
                return;
            }
            stateMap2.put("clr", imageView);
            stateMap2.put("fld", textView);
            try {
                stateMap2.put("clr_rm0", Integer.valueOf(((ViewGroup.MarginLayoutParams) imageView.getLayoutParams()).rightMargin));
                if (textView != null) {
                    stateMap2.put("fm_orig", Integer.valueOf(((ViewGroup.MarginLayoutParams) textView.getLayoutParams()).rightMargin));
                }
            } catch (Throwable unused) {
            }
        }
        if (textView != null) {
            try {
                CharSequence hint = textView.getHint();
                String charSequence = hint != null ? hint.toString() : "";
                if (charSequence.endsWith("tags")) {
                    stateMap2.put("hint_full", charSequence);
                    textView.setHint(charSequence.substring(0, charSequence.length() - 1));
                    stateMap2.put("hcut", Boolean.TRUE);
                }
            } catch (Throwable thp6) {
                Util.err("srch_hint", thp6);
            }
        }
        Object obj = stateMap.get("srch_pr");
        if (obj == null) {
            return;
        }
        double doubleValue = ((Number) obj).doubleValue();
        Drawable srchClearDrawable = srchClearDrawable(stateMap2, view, Util.themeColor("key_actionBarDefaultIcon", -1));
        Drawable drawable = imageView.getDrawable();
        if (drawable == null || drawable.hashCode() != srchClearDrawable.hashCode()) {
            imageView.setImageDrawable(srchClearDrawable);
            try {
                imageView.setScaleType(ImageView.ScaleType.CENTER);
                imageView.clearColorFilter();
                imageView.setImageTintList(null);
            } catch (Throwable unused2) {
            }
        }
        if (d < 0.999d || Util.now() - stateMap2.d("fm_t", 0.0d) < 90.0d) {
            return;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        viewGroup.getLocationOnScreen(iArr);
        double width = iArr[0] + viewGroup.getWidth();
        double dp = (iArr[0] + doubleValue) - Util.dp(24.0d);
        int rint = (int) Math.rint(width - (((imageView.getWidth() > 0 ? imageView.getWidth() : Util.dp(48.0d)) / 2.0d) + dp));
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) imageView.getLayoutParams();
        if (Math.abs(marginLayoutParams.rightMargin - rint) > 1) {
            marginLayoutParams.rightMargin = rint;
            imageView.setLayoutParams(marginLayoutParams);
            z = true;
        } else {
            z = false;
        }
        if (textView != null && stateMap2.get("fm_orig") != null) {
            int rint2 = (int) Math.rint(width - ((dp - (Util.dp(18.0d) / 2.0d)) - Util.dp(6.0d)));
            ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
            if (Math.abs(marginLayoutParams2.rightMargin - rint2) > 1) {
                marginLayoutParams2.rightMargin = rint2;
                textView.setLayoutParams(marginLayoutParams2);
                z2 = true;
                if (z2) {
                    return;
                }
                stateMap2.put("fm_t", Double.valueOf(Util.now()));
                view.postInvalidateOnAnimation();
                return;
            }
        }
        z2 = z;
        if (z2) {
        }
    }

    public static void srchClose(StateMap stateMap) {
        Object obj = stateMap.get("bar");
        if (obj == null) {
            return;
        }
        try {
            if (Reflect.has(obj, "closeSearchField", 1)) {
                try {
                    Reflect.call(obj, "closeSearchField", Boolean.TRUE);
                    return;
                } catch (Throwable unused) {
                }
            }
            if (Reflect.has(obj, "closeSearchField", 0)) {
                try {
                    Reflect.call(obj, "closeSearchField", new Object[0]);
                    return;
                } catch (Throwable unused2) {
                }
            }
            Object obj2 = stateMap.get("back");
            if (!StateMap.truthy(obj2)) {
                obj2 = Reflect.call(obj, "getBackButton", new Object[0]);
            }
            if (obj2 instanceof View) {
                ((View) obj2).performClick();
            }
        } catch (Throwable thp7) {
            Util.err("srch_close", thp7);
        }
    }

    public static Object srchContainer(StateMap stateMap, StateMap stateMap2) {
        Object obj;
        if (stateMap2.get("c") != null) {
            return stateMap2.get("c");
        }
        if (stateMap2.i("tried", 0) > 6) {
            return null;
        }
        stateMap2.put("tried", Integer.valueOf(stateMap2.i("tried", 0) + 1));
        try {
            Object pf = Util.pf(stateMap.get("parent"), "searchItem");
            if (pf != null) {
                obj = Reflect.has(pf, "getSearchContainer", 0) ? Reflect.call(pf, "getSearchContainer", new Object[0]) : null;
                if (obj == null) {
                    obj = Util.pf(pf, "searchContainer");
                }
            } else {
                obj = null;
            }
            if (obj != null) {
                stateMap2.put("c", obj);
                stateMap2.put("m", obj instanceof View ? ((View) obj).getParent() : null);
            }
        } catch (Throwable thp8) {
            Util.err("srch_container", thp8);
        }
        return stateMap2.get("c");
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x00d2  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x00db  */
    /* JADX WARN: Removed duplicated region for block: B:20:0x00f2 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:73:0x00f3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void srchDraw(StateMap stateMap, View view, Canvas canvas, int i, int i2, int i3, int i4, double d, double d2) {
        Throwable th = null;
        int i5;
        double srchEase;
        int rint = 0;
        int i6;
        boolean z;
        Canvas canvas2;
        int i7;
        double srchEase2 = srchEase(d2);
        int themeColor = Util.themeColor("key_actionBarDefaultIcon", -1);
        double srchEase3 = srchEase((d2 - 0.35d) / 0.65d);
        if (srchEase3 > 0.01d) {
            try {
                Paint srchPaint = srchPaint(stateMap, "srch_p1");
                srchPaint.setStrokeWidth(Util.dp(1.8d));
                Util.pcolor(srchPaint, Util.withAlpha(themeColor, 255), (float) (srchEase3 * 0.62d));
                double dp = i + Util.dp(22.0d);
                double dp2 = dp - Util.dp(1.6d);
                double dp3 = d - Util.dp(1.6d);
                i5 = themeColor;
                try {
                    canvas.drawCircle((float) dp2, (float) dp3, Util.dp(5.6d), srchPaint);
                    canvas.drawLine((float) (dp2 + Util.dp(4.0d)), (float) (dp3 + Util.dp(4.0d)), (float) (dp + Util.dp(6.8d)), (float) (d + Util.dp(6.8d)), srchPaint);
                } catch (Throwable thp9) {
                    thp9 = thp9;
                    Util.err("srch_lens", thp9);
                    srchEase = srchEase(!stateMap.info("cst").b("saved") ? (d2 - 0.12d) / 0.55d : (d2 - 0.28d) / 0.39d);
                    if (srchEase >= 0.01d) {
                    }
                }
            } catch (Throwable th2) {
                th = th2;
                i5 = themeColor;
            }
        } else {
            i5 = themeColor;
        }
        srchEase = srchEase(!stateMap.info("cst").b("saved") ? (d2 - 0.12d) / 0.55d : (d2 - 0.28d) / 0.39d);
        if (srchEase >= 0.01d) {
            return;
        }
        try {
            double width = view.getWidth();
            double dp4 = Util.dp(46.0d);
            double d3 = dp4 / 2.0d;
            double dp5 = (width - Util.dp(6.0d)) - d3;
            double d4 = (srchEase2 * 0.45d) + 0.55d;
            double d5 = d3 * d4;
            int rint2 = (int) Math.rint(dp5 - d5);
            int rint3 = (int) Math.rint(d - d5);
            int rint4 = (int) Math.rint(dp5 + d5);
            int i8 = i5;
            double[] lqRect = LiquidPress.lqRect(stateMap, view, "x", rint2, rint3, rint4, (int) Math.rint(d + d5), false);
            double[] lqContent = LiquidPress.lqContent(stateMap, "x", dp4);
            int i9 = rint4 - rint2;
            if (lqRect[2] - lqRect[0] > i9 + 1) {
                Log.once("srch x swell active w=" + Math.round(lqRect[2] - lqRect[0]) + " base=" + i9);
            }
            int rint5 = (int) Math.rint(lqRect[0]);
            int rint6 = (int) Math.rint(lqRect[1]);
            int rint7 = (int) Math.rint(lqRect[2]);
            int rint8 = (int) Math.rint(lqRect[3]);
            if (srchEase < 0.99d) {
                int dp6 = Util.dp(14.0d);
                i6 = canvas.saveLayerAlpha(rint2 - dp6, rint3 - dp6, rint4 + dp6, rint + dp6, (int) (255.0d * srchEase));
                z = true;
            } else {
                i6 = -1;
                z = false;
            }
            try {
                StateMap info = stateMap.info("srch_h");
                if (info == null) {
                    info = new StateMap();
                    stateMap.put("srch_h", info);
                }
                int i10 = i6;
                try {
                    GlassPill.drawPill(info, view, stateMap.get("parent"), canvas, rint5, rint6, rint7, rint8, true, z ? 1.0d : srchEase, null);
                    try {
                        LiquidPress.lqHighlight(stateMap, view, canvas, "x", rint5, rint6, rint7, rint8, z ? 1.0d : srchEase, false);
                    } catch (Throwable unused) {
                    }
                    Paint srchPaint2 = srchPaint(stateMap, "srch_p2");
                    srchPaint2.setStrokeWidth(Util.dp(2.0d));
                    Util.pcolor(srchPaint2, Util.withAlpha(i8, 255), (float) (z ? 1.0d : srchEase));
                    double dp7 = Util.dp(5.6d) * d4 * lqContent[0];
                    double d6 = dp5 + lqContent[1];
                    double d7 = d + lqContent[2];
                    float f = (float) (d6 - dp7);
                    float f2 = (float) (d7 - dp7);
                    float f3 = (float) (d6 + dp7);
                    float f4 = (float) (d7 + dp7);
                    canvas.drawLine(f, f2, f3, f4, srchPaint2);
                    canvas.drawLine(f, f4, f3, f2, srchPaint2);
                    if (z) {
                        canvas.restoreToCount(i10);
                    }
                } catch (Throwable th3) {
                    th = th3;
                    canvas2 = canvas;
                    i7 = i10;
                    if (z) {
                        canvas2.restoreToCount(i7);
                    }
                    throw th;
                }
            } catch (Throwable th4) {
                th = th4;
                canvas2 = canvas;
                i7 = i6;
            }
        } catch (Throwable th5) {
            Util.err("srch_x", th5);
        }
    }

    public static double srchEase(double d) {
        return HeaderMath.smoothstep(d);
    }

    public static double srchFactor(StateMap stateMap) {
        try {
            if (srchOn() && stateMap.info("cst").info("cfg").b("bubble") && !stateMap.b("preview")) {
                return Math.max(0.0d, Math.min(1.0d, stateMap.d("sfe", 0.0d)));
            }
            return 0.0d;
        } catch (Throwable unused) {
            return 0.0d;
        }
    }

    public static boolean srchOn() {
        Object obj;
        try {
            synchronized (StateRegistry.CFG_RAW) {
                obj = StateRegistry.CFG_RAW.get("ios_search_bar");
            }
            if (obj == null) {
                return true;
            }
            return StateMap.truthy(obj);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static void srchOpenTags(StateMap stateMap) {
        try {
            Reflect.call(stateMap.get("parent"), "presentFragment", Reflect.newObj(Reflect.cls("org.telegram.ui.PremiumPreviewFragment"), "saved_tags"));
        } catch (Throwable thp10) {
            Util.err("srch_tags_open", thp10);
        }
    }

    public static Paint srchPaint(StateMap stateMap, String str) {
        Object obj = stateMap.get(str);
        if (obj == null) {
            Paint paint = new Paint(1);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            stateMap.put(str, paint);
            return paint;
        }
        return (Paint) obj;
    }

    public static void srchPlace(StateMap stateMap, View view) {
        View view2 = (View) stateMap.get("srch_btn");
        if (view2 == null || view2.getVisibility() == 8) {
            return;
        }
        int dp = Util.dp(46.0d);
        int abHeight = abHeight();
        int width = view.getWidth();
        int height = view.getHeight() - Math.floorDiv(abHeight + dp, 2);
        int dp2 = width - Util.dp(6.0d);
        int[] iArr = {dp2, height, dp};
        Object obj = stateMap.get("srch_key");
        if ((obj instanceof int[]) && Arrays.equals((int[]) obj, iArr) && view2.getLeft() == dp2 - dp && view2.getTop() == height) {
            return;
        }
        stateMap.put("srch_key", iArr);
        view2.measure(View.MeasureSpec.makeMeasureSpec(dp, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(dp, HeaderLayout.EXACTLY));
        view2.layout(dp2 - dp, height, dp2, dp + height);
    }

    public static boolean srchPremium(StateMap stateMap) {
        try {
            try {
                Object call = Reflect.call(stateMap.get("parent"), "getUserConfig", new Object[0]);
                Object call2 = call == null ? null : Reflect.call(call, "isPremium", new Object[0]);
                if (call2 != null) {
                    return StateMap.truthy(call2);
                }
                throw new RuntimeException("no isPremium");
            } catch (Throwable unused) {
                return true;
            }
        } catch (Throwable unused2) {
            Class<?> cls = Reflect.cls("org.telegram.messenger.UserConfig");
            Object call3 = Reflect.call(Reflect.callStatic(cls, "getInstance", Reflect.getStatic(cls, "selectedAccount")), "isPremium", new Object[0]);
            if (call3 != null) {
                return StateMap.truthy(call3);
            }
            throw new RuntimeException("no isPremium");
        }
    }

    public static StateMap srchState(StateMap stateMap) {
        StateMap info = stateMap.info("srch");
        if (info == null) {
            StateMap stateMap2 = new StateMap();
            stateMap2.put("c", null);
            stateMap2.put("m", null);
            stateMap2.put("tried", 0);
            stateMap2.put("on", Boolean.FALSE);
            stateMap2.put("tx", Double.valueOf(0.0d));
            stateMap2.put("orig_r", 0);
            stateMap2.put("clip", Boolean.TRUE);
            stateMap2.put("back_dim", Boolean.FALSE);
            stateMap2.put("back_click", Boolean.TRUE);
            stateMap.put("srch", stateMap2);
            return stateMap2;
        }
        return info;
    }

    /* JADX WARN: Can't wrap try/catch for region: R(23:26|(1:28)(1:255)|29|(1:31)(1:254)|32|(4:35|(6:39|40|(1:42)|43|44|45)|51|(31:53|54|(3:56|(4:59|(5:61|62|63|64|(2:66|67)(1:242))(2:246|247)|243|57)|248)|250|68|(25:74|75|76|(3:78|79|80)|83|(1:85)|(1:239)(3:89|90|91)|92|(5:95|96|(1:98)|99|100)|104|105|106|(1:108)|109|(1:111)|112|(6:114|115|(4:118|(3:120|121|122)(1:124)|123|116)|125|126|(2:128|(5:130|(1:134)|135|(1:137)|138)))(4:223|(3:225|(2:228|226)|229)|230|(1:233))|139|(6:213|214|215|216|217|218)(1:141)|142|(3:144|145|(7:190|191|(1:193)|194|(2:198|(2:200|201))|203|(2:207|150))(2:147|(2:149|150)))(1:212)|151|(9:153|154|155|(1:157)|(1:185)(1:163)|164|(1:166)|167|(2:169|(4:171|172|173|(2:175|(1:179))))(2:182|(1:184)))|188|189)|241|76|(0)|83|(0)|(1:87)|239|92|(5:95|96|(0)|99|100)|104|105|106|(0)|109|(0)|112|(0)(0)|139|(0)(0)|142|(0)(0)|151|(0)|188|189))|253|104|105|106|(0)|109|(0)|112|(0)(0)|139|(0)(0)|142|(0)(0)|151|(0)|188|189) */
    /* JADX WARN: Code restructure failed: missing block: B:147:0x02f8, code lost:
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:148:0x02f9, code lost:
        com.itsrin.iosexp.utils.Util.err("srch_fade", r0);
        r5 = r5;
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:100:0x01dc A[Catch: all -> 0x01fb, TryCatch #12 {all -> 0x01fb, blocks: (B:98:0x01c6, B:100:0x01dc, B:101:0x01f1), top: B:250:0x01c6 }] */
    /* JADX WARN: Removed duplicated region for block: B:110:0x0228 A[Catch: all -> 0x02f8, TryCatch #11 {all -> 0x02f8, blocks: (B:108:0x020f, B:110:0x0228, B:111:0x022d, B:113:0x0231, B:117:0x024a, B:118:0x0255, B:120:0x025b, B:122:0x0274, B:123:0x0279, B:125:0x0280, B:127:0x0286, B:129:0x029d, B:132:0x02ab, B:134:0x02be, B:135:0x02c2, B:136:0x02c8, B:138:0x02ce, B:139:0x02d7, B:141:0x02dd, B:142:0x02e7, B:145:0x02ef), top: B:249:0x020f }] */
    /* JADX WARN: Removed duplicated region for block: B:113:0x0231 A[Catch: all -> 0x02f8, TRY_LEAVE, TryCatch #11 {all -> 0x02f8, blocks: (B:108:0x020f, B:110:0x0228, B:111:0x022d, B:113:0x0231, B:117:0x024a, B:118:0x0255, B:120:0x025b, B:122:0x0274, B:123:0x0279, B:125:0x0280, B:127:0x0286, B:129:0x029d, B:132:0x02ab, B:134:0x02be, B:135:0x02c2, B:136:0x02c8, B:138:0x02ce, B:139:0x02d7, B:141:0x02dd, B:142:0x02e7, B:145:0x02ef), top: B:249:0x020f }] */
    /* JADX WARN: Removed duplicated region for block: B:116:0x0243  */
    /* JADX WARN: Removed duplicated region for block: B:136:0x02c8 A[Catch: all -> 0x02f8, TryCatch #11 {all -> 0x02f8, blocks: (B:108:0x020f, B:110:0x0228, B:111:0x022d, B:113:0x0231, B:117:0x024a, B:118:0x0255, B:120:0x025b, B:122:0x0274, B:123:0x0279, B:125:0x0280, B:127:0x0286, B:129:0x029d, B:132:0x02ab, B:134:0x02be, B:135:0x02c2, B:136:0x02c8, B:138:0x02ce, B:139:0x02d7, B:141:0x02dd, B:142:0x02e7, B:145:0x02ef), top: B:249:0x020f }] */
    /* JADX WARN: Removed duplicated region for block: B:157:0x0317  */
    /* JADX WARN: Removed duplicated region for block: B:160:0x031d  */
    /* JADX WARN: Removed duplicated region for block: B:187:0x0394  */
    /* JADX WARN: Removed duplicated region for block: B:190:0x039b  */
    /* JADX WARN: Removed duplicated region for block: B:243:0x0306 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:81:0x0151  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x018c  */
    /* JADX WARN: Removed duplicated region for block: B:87:0x0199  */
    /* JADX WARN: Removed duplicated region for block: B:97:0x01c4 A[ADDED_TO_REGION] */
    /* JADX WARN: Type inference failed for: r0v65 */
    /* JADX WARN: Type inference failed for: r0v74 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void srchStep(StateMap stateMap, View view, boolean z, double d) {
        Throwable th = null;
        String str;
        ViewGroup viewGroup;
        String str2;
        Object str3;
        int i = 0;
        Object obj;
        int i2 = 0;
        View srchButton;
        boolean b;
        Object obj2;
        Object obj3;
        String str4;
        double d2;
        double d3;
        ViewGroup viewGroup2;
        double d4;
        String obj4;
        String str5;
        Object str6;
        ViewGroup viewGroup3 = null;
        StateMap srchState = srchState(stateMap);
        boolean z2 = z && d > 0.002d;
        String str7 = "on";
        if (!z2 && !srchState.b("on") && !srchState.b("back_dim")) {
            View view2 = (View) stateMap.get("srch_btn");
            if (view2 != null && view2.getVisibility() != 8) {
                view2.setVisibility(8);
            }
            View view3 = (View) stateMap.get("srch_tags");
            if (view3 == null || view3.getVisibility() == 8) {
                return;
            }
            view3.setVisibility(8);
            return;
        }
        double srchEase = srchEase(d);
        Object srchContainer = srchContainer(stateMap, srchState);
        Object obj5 = null;
        ViewGroup viewGroup4 = srchContainer instanceof ViewGroup ? (ViewGroup) srchContainer : null;
        Object obj6 = srchState.get("m");
        ViewGroup viewGroup5 = obj6 instanceof ViewGroup ? (ViewGroup) obj6 : null;
        if (viewGroup4 != null && viewGroup5 != null) {
            String str8 = "lp_changed";
            if (z2 && !srchState.b("on")) {
                try {
                    ViewGroup.LayoutParams layoutParams = viewGroup4.getLayoutParams();
                    if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                        srchState.put("orig_r", Integer.valueOf(marginLayoutParams.rightMargin));
                        marginLayoutParams.rightMargin = srchState.i("orig_r", 0) + Util.dp(14.0d);
                        viewGroup4.setLayoutParams(marginLayoutParams);
                        srchState.put("lp_changed", Boolean.TRUE);
                    }
                    try {
                        srchState.put("clip", Boolean.valueOf(viewGroup5.getClipChildren()));
                        viewGroup5.setClipChildren(false);
                    } catch (Throwable unused) {
                    }
                    srchState.put("on", Boolean.TRUE);
                } catch (Throwable thp11) {
                    Util.err("srch_field_on", thp11);
                }
            }
            if (srchState.b("on")) {
                try {
                    Object obj7 = srchState.get("lf");
                    if (obj7 == null) {
                        int i3 = 0;
                        while (i3 < viewGroup4.getChildCount()) {
                            View childAt = viewGroup4.getChildAt(i3);
                            Object obj8 = obj7;
                            if (childAt instanceof ViewGroup) {
                                str4 = str8;
                                try {
                                    if (Reflect.has(childAt, "getOrientation", 0)) {
                                        srchState.put("lf", childAt);
                                        viewGroup3 = (ViewGroup) childAt;
                                        break;
                                    }
                                } catch (Throwable th2) {
                                    th = th2;
                                    Util.err("srch_chip", th);
                                    d2 = 0.0d;
                                    str2 = "cst";
                                    d3 = srchState.d("cx", 0.0d);
                                    if (Math.abs(d3 - d2) > 0.4d) {
                                    }
                                    srchState.put("cx", Double.valueOf(d2));
                                    viewGroup2 = viewGroup5;
                                    d4 = (((-Util.dp(28.0d)) * srchEase) - srchState.d("hpad", 0.0d)) + (d2 * srchEase);
                                    if (Math.abs(d4 - srchState.d("tx", 0.0d)) > 0.3d) {
                                    }
                                    if (z) {
                                    }
                                    obj4 = "tx";
                                    str = "on";
                                    viewGroup = viewGroup4;
                                    str5 = str4;
                                    str6 = str7;
                                    str3 = str6;
                                    str3 = str6;
                                    if (d < 0.002d) {
                                    }
                                    String str9 = str2;
                                    StateMap info = stateMap.info(str9);
                                    ArrayList arrayList = new ArrayList();
                                    obj2 = info.get("title");
                                    obj3 = info.get("subtitle");
                                    if (obj2 instanceof View) {
                                    }
                                    if (obj3 instanceof View) {
                                    }
                                    String str10 = "fa";
                                    if (d <= 0.002d) {
                                    }
                                    obj = stateMap.get("back");
                                    if (obj != null) {
                                    }
                                    if (obj instanceof View) {
                                    }
                                    srchButton = srchButton(stateMap, view);
                                    if (srchButton != null) {
                                    }
                                    srchTagsRemove(stateMap);
                                }
                            } else {
                                str4 = str8;
                            }
                            i3++;
                            obj7 = obj8;
                            str8 = str4;
                        }
                    }
                    str4 = str8;
                    viewGroup3 = (ViewGroup) obj7;
                } catch (Throwable th3) {
                    th = th3;
                    str4 = str8;
                }
                if ((viewGroup3 instanceof ViewGroup) && viewGroup3.getChildCount() > 0 && viewGroup3.getWidth() > 0) {
                    d2 = Util.dp(12.0d);
                    str2 = "cst";
                    d3 = srchState.d("cx", 0.0d);
                    if (Math.abs(d3 - d2) > 0.4d) {
                        d2 = d3 + ((d2 - d3) * 0.4d);
                        try {
                            view.postInvalidateOnAnimation();
                        } catch (Throwable unused2) {
                        }
                    }
                    srchState.put("cx", Double.valueOf(d2));
                    viewGroup2 = viewGroup5;
                    d4 = (((-Util.dp(28.0d)) * srchEase) - srchState.d("hpad", 0.0d)) + (d2 * srchEase);
                    if (Math.abs(d4 - srchState.d("tx", 0.0d)) > 0.3d) {
                        srchState.put("tx", Double.valueOf(d4));
                        viewGroup4.setTranslationX((float) d4);
                    }
                    if (z || d <= 0.5d) {
                        obj4 = "tx";
                        str = "on";
                        viewGroup = viewGroup4;
                        str5 = str4;
                        str6 = str7;
                    } else {
                        obj4 = "tx";
                        str5 = str4;
                        str = "on";
                        viewGroup = viewGroup4;
                        double d5 = d;
                        try {
                            srchClearStep(stateMap, view, srchState, viewGroup4, d5);
                            str6 = d5;
                        } catch (Throwable th4) {
                            Util.err("srch_clear", th4);
                            str6 = d5;
                        }
                    }
                    str3 = str6;
                    str3 = str6;
                    if (d < 0.002d && !z) {
                        try {
                            srchClearReset(srchState);
                            viewGroup.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                            srchState.put(obj4, Double.valueOf(0.0d));
                            if (srchState.b(str5)) {
                                ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) viewGroup.getLayoutParams();
                                marginLayoutParams2.rightMargin = srchState.i("orig_r", 0);
                                viewGroup.setLayoutParams(marginLayoutParams2);
                                srchState.put(str5, Boolean.FALSE);
                            }
                            viewGroup2.setClipChildren(srchState.b("clip"));
                        } catch (Throwable th5) {
                            Util.err("srch_field_off", th5);
                        }
                        srchState.put(str, Boolean.FALSE);
                        str3 = str6;
                    }
                    String str92 = str2;
                    StateMap info2 = stateMap.info(str92);
                    ArrayList arrayList2 = new ArrayList();
                    obj2 = info2.get("title");
                    obj3 = info2.get("subtitle");
                    if (obj2 instanceof View) {
                        arrayList2.add((View) obj2);
                    }
                    if (obj3 instanceof View) {
                        arrayList2.add((View) obj3);
                    }
                    String str102 = "fa";
                    if (d <= 0.002d) {
                        double srchEase2 = 1.0d - srchEase(d / 0.35d);
                        Iterator it = arrayList2.iterator();
                        while (it.hasNext()) {
                            View view4 = (View) it.next();
                            if (Math.abs(view4.getAlpha() - srchEase2) > 0.01d) {
                                view4.setAlpha((float) srchEase2);
                            }
                        }
                        srchState.put("ta", Boolean.TRUE);
                        i = 0;
                        if (viewGroup != null) {
                            i = 0;
                            if (srchState.b(str)) {
                                double srchEase3 = srchEase((d - 0.3d) / 0.5d) * MessageSelection.hf(stateMap.d("sel_f", 0.0d));
                                if (!z && stateMap.info(str92).b("saved")) {
                                    srchEase3 = 0.0d;
                                }
                                if (Math.abs(viewGroup.getAlpha() - srchEase3) > 0.01d) {
                                    viewGroup.setAlpha((float) srchEase3);
                                }
                                srchState.put("fa", Boolean.TRUE);
                                i = 0;
                            }
                        }
                    } else {
                        if (srchState.b("ta")) {
                            srchState.put("ta", Boolean.FALSE);
                            Iterator it2 = arrayList2.iterator();
                            while (it2.hasNext()) {
                                ((View) it2.next()).setAlpha(1.0f);
                            }
                        }
                        i = 0;
                        i = 0;
                        if (srchState.b("fa") && viewGroup != null) {
                            srchState.put("fa", Boolean.FALSE);
                            viewGroup.setAlpha(1.0f);
                            i = 0;
                        }
                    }
                    obj = stateMap.get("back");
                    if (obj != null) {
                        try {
                            try {
                                obj5 = Reflect.call(view, "getBackButton", new Object[0]);
                            } catch (Throwable unused3) {
                            }
                        } catch (Throwable unused4) {
                        }
                        obj = obj5;
                    }
                    if (obj instanceof View) {
                        i2 = 0;
                    } else {
                        View view5 = (View) obj;
                        try {
                            if (d > 0.002d) {
                                try {
                                    if (!srchState.b("back_dim")) {
                                        srchState.put("back_dim", Boolean.TRUE);
                                        srchState.put("back_click", Boolean.valueOf(view5.isClickable()));
                                    }
                                    view5.setAlpha((float) Math.max(0.0d, 1.0d - (2.2d * d)));
                                    if (z && d > 0.5d) {
                                        if (view5.isClickable()) {
                                            i2 = 0;
                                            view5.setClickable(false);
                                        }
                                    }
                                    i2 = 0;
                                    if (!z && !view5.isClickable()) {
                                        b = srchState.b("back_click");
                                        view5.setClickable(b);
                                        i2 = i2;
                                    }
                                } catch (Throwable th6) {
                                    th = th6;
                                    i = 0;
                                    Util.err("srch_back", th);
                                    i2 = i;
                                    srchButton = srchButton(stateMap, view);
                                    if (srchButton != null) {
                                    }
                                    srchTagsRemove(stateMap);
                                }
                            } else {
                                i2 = 0;
                                if (srchState.b("back_dim")) {
                                    srchState.put("back_dim", Boolean.FALSE);
                                    view5.setAlpha(1.0f);
                                    b = srchState.b("back_click");
                                    view5.setClickable(b);
                                    i2 = i2;
                                }
                            }
                        } catch (Throwable th7) {
                            th = th7;
                        }
                    }
                    srchButton = srchButton(stateMap, view);
                    if (srchButton != null) {
                        try {
                            int height = view.getHeight() - Math.floorDiv(abHeight() + Util.dp(46.0d), 2);
                            FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) srchButton.getLayoutParams();
                            if (layoutParams2.topMargin != height) {
                                layoutParams2.topMargin = height;
                                srchButton.setLayoutParams(layoutParams2);
                            }
                            int i4 = (!z || d <= 0.3d || stateMap.d("sel_f", 0.0d) > 0.002d) ? 8 : i2;
                            if (srchButton.getVisibility() != i4) {
                                srchButton.setVisibility(i4);
                            }
                            if (i4 == 0) {
                                srchPlace(stateMap, view);
                                if (!stateMap.b("srch_front")) {
                                    stateMap.put("srch_front", Boolean.TRUE);
                                    try {
                                        if (srchButton.getParent() instanceof ViewGroup) {
                                            ViewGroup viewGroup6 = (ViewGroup) srchButton.getParent();
                                            if (viewGroup6.getChildCount() > 0 && viewGroup6.getChildAt(viewGroup6.getChildCount() - 1) != srchButton) {
                                                srchButton.bringToFront();
                                            }
                                        }
                                    } catch (Throwable unused5) {
                                    }
                                }
                            } else if (stateMap.b("srch_front")) {
                                stateMap.put("srch_front", Boolean.FALSE);
                            }
                        } catch (Throwable th8) {
                            Util.err("srch_btn_step", th8);
                        }
                    }
                    srchTagsRemove(stateMap);
                }
                d2 = 0.0d;
                str2 = "cst";
                d3 = srchState.d("cx", 0.0d);
                if (Math.abs(d3 - d2) > 0.4d) {
                }
                srchState.put("cx", Double.valueOf(d2));
                viewGroup2 = viewGroup5;
                d4 = (((-Util.dp(28.0d)) * srchEase) - srchState.d("hpad", 0.0d)) + (d2 * srchEase);
                if (Math.abs(d4 - srchState.d("tx", 0.0d)) > 0.3d) {
                }
                if (z) {
                }
                obj4 = "tx";
                str = "on";
                viewGroup = viewGroup4;
                str5 = str4;
                str6 = str7;
                str3 = str6;
                str3 = str6;
                if (d < 0.002d) {
                    srchClearReset(srchState);
                    viewGroup.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
                    srchState.put(obj4, Double.valueOf(0.0d));
                    if (srchState.b(str5)) {
                    }
                    viewGroup2.setClipChildren(srchState.b("clip"));
                    srchState.put(str, Boolean.FALSE);
                    str3 = str6;
                }
                String str922 = str2;
                StateMap info22 = stateMap.info(str922);
                ArrayList arrayList22 = new ArrayList();
                obj2 = info22.get("title");
                obj3 = info22.get("subtitle");
                if (obj2 instanceof View) {
                }
                if (obj3 instanceof View) {
                }
                String str1022 = "fa";
                if (d <= 0.002d) {
                }
                obj = stateMap.get("back");
                if (obj != null) {
                }
                if (obj instanceof View) {
                }
                srchButton = srchButton(stateMap, view);
                if (srchButton != null) {
                }
                srchTagsRemove(stateMap);
            }
        }
        str = "on";
        viewGroup = viewGroup4;
        str2 = "cst";
        str3 = str7;
        String str9222 = str2;
        StateMap info222 = stateMap.info(str9222);
        ArrayList arrayList222 = new ArrayList();
        obj2 = info222.get("title");
        obj3 = info222.get("subtitle");
        if (obj2 instanceof View) {
        }
        if (obj3 instanceof View) {
        }
        String str10222 = "fa";
        if (d <= 0.002d) {
        }
        obj = stateMap.get("back");
        if (obj != null) {
        }
        if (obj instanceof View) {
        }
        srchButton = srchButton(stateMap, view);
        if (srchButton != null) {
        }
        srchTagsRemove(stateMap);
    }

    public static void srchTagsRemove(StateMap stateMap) {
        try {
            Object obj = stateMap.get("srch_tags");
            stateMap.put("srch_tags", null);
            stateMap.put("srch_prem", null);
            if (obj instanceof View) {
                ViewParent parent = ((View) obj).getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).removeView((View) obj);
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static void srchTagsStep(StateMap stateMap, View view, boolean z, double d) {
        View view2 = (View) stateMap.get("srch_tags");
        boolean z2 = z && d > 0.02d && stateMap.info("cst").b("saved");
        if (z2) {
            if (stateMap.get("srch_prem") == null) {
                stateMap.put("srch_prem", Boolean.valueOf(srchPremium(stateMap)));
            }
            if (stateMap.b("srch_prem")) {
                z2 = false;
            }
        }
        if (!z2) {
            if (view2 == null || view2.getVisibility() == 8) {
                return;
            }
            if (d <= 0.02d || z) {
                view2.setVisibility(8);
                return;
            }
            view2.setAlpha((float) srchEase((d - 0.55d) / 0.45d));
            view2.setClickable(false);
            return;
        }
        View srchTagsView = srchTagsView(stateMap, view);
        if (srchTagsView == null) {
            return;
        }
        try {
            int dp = Util.dp(46.0d);
            int top = view.getTop() + (view.getHeight() - Math.floorDiv(abHeight() + dp, 2)) + dp + Util.dp(8.0d);
            int width = view.getWidth();
            double srchEase = srchEase((d - 0.55d) / 0.45d);
            if (srchTagsView.getVisibility() != 0) {
                srchTagsView.setVisibility(0);
            }
            srchTagsView.setClickable(true);
            srchTagsView.setAlpha((float) srchEase);
            srchTagsView.setTranslationY((float) ((-Util.dp(8.0d)) * (1.0d - srchEase)));
            int measuredWidth = srchTagsView.getMeasuredWidth();
            if (measuredWidth <= 0 || srchTagsView.getMeasuredHeight() != Util.dp(30.0d)) {
                srchTagsView.measure(View.MeasureSpec.makeMeasureSpec(Math.max(0, width - (Util.dp(6.0d) * 2)), HeaderLayout.AT_MOST), View.MeasureSpec.makeMeasureSpec(Util.dp(30.0d), HeaderLayout.EXACTLY));
                measuredWidth = srchTagsView.getMeasuredWidth();
            }
            int dp2 = Util.dp(6.0d);
            if (srchTagsView.getLeft() == dp2 && srchTagsView.getTop() == top && srchTagsView.getRight() == dp2 + measuredWidth) {
                return;
            }
            srchTagsView.layout(dp2, top, measuredWidth + dp2, Util.dp(30.0d) + top);
        } catch (Throwable thp12) {
            Util.err("srch_tags_step", thp12);
        }
    }

    /* JADX WARN: Can't wrap try/catch for region: R(32:11|(1:13)(1:79)|14|(2:15|16)|17|(1:19)(1:76)|20|21|22|23|(2:25|(2:28|29)(1:27))|74|30|(18:32|(1:34)|35|(1:37)(1:71)|38|39|40|(1:42)|44|45|46|47|48|49|(5:53|(2:57|58)|59|50|51)|62|63|64)|73|(0)|35|(0)(0)|38|39|40|(0)|44|45|46|47|48|49|(2:50|51)|62|63|64) */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00dc A[Catch: all -> 0x0208, TRY_ENTER, TryCatch #0 {all -> 0x0208, blocks: (B:8:0x0019, B:11:0x0022, B:15:0x003e, B:17:0x004e, B:21:0x007e, B:35:0x00dc, B:36:0x00eb, B:38:0x00f0, B:40:0x0105, B:45:0x014f, B:47:0x01be, B:57:0x01f9, B:39:0x0100), top: B:69:0x0019 }] */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00f0 A[Catch: all -> 0x0208, TryCatch #0 {all -> 0x0208, blocks: (B:8:0x0019, B:11:0x0022, B:15:0x003e, B:17:0x004e, B:21:0x007e, B:35:0x00dc, B:36:0x00eb, B:38:0x00f0, B:40:0x0105, B:45:0x014f, B:47:0x01be, B:57:0x01f9, B:39:0x0100), top: B:69:0x0019 }] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x0100 A[Catch: all -> 0x0208, TryCatch #0 {all -> 0x0208, blocks: (B:8:0x0019, B:11:0x0022, B:15:0x003e, B:17:0x004e, B:21:0x007e, B:35:0x00dc, B:36:0x00eb, B:38:0x00f0, B:40:0x0105, B:45:0x014f, B:47:0x01be, B:57:0x01f9, B:39:0x0100), top: B:69:0x0019 }] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x0148 A[Catch: all -> 0x014d, TRY_LEAVE, TryCatch #3 {all -> 0x014d, blocks: (B:41:0x0136, B:43:0x0148), top: B:75:0x0136 }] */
    /* JADX WARN: Removed duplicated region for block: B:51:0x01df A[Catch: all -> 0x01f9, TryCatch #1 {all -> 0x01f9, blocks: (B:49:0x01d9, B:51:0x01df, B:53:0x01e5, B:55:0x01f3), top: B:71:0x01d9 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static View srchTagsView(final StateMap stateMap, View view) {
        View textView;
        int i = 0;
        Object callStatic;
        int i2 = 0;
        Object obj = stateMap.get("srch_tags");
        if (obj != null || stateMap.b("srch_tags_failed")) {
            return (View) obj;
        }
        try {
            ViewGroup viewGroup = (ViewGroup) view.getParent();
            if (viewGroup == null) {
                return null;
            }
            Context context = view.getContext();
            int themeColor = Util.themeColor("key_chat_topPanelBackground", -13948117);
            boolean z = Util.lum(themeColor) < 128.0d;
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            try {
                linearLayout.setLayoutDirection(0);
            } catch (Throwable unused) {
            }
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(0);
            gradientDrawable.setCornerRadius(Util.dp(15.0d));
            gradientDrawable.setColor(Util.withAlpha(themeColor, 224));
            gradientDrawable.setStroke(Math.max(1, Util.dp(0.6d)), z ? 587202559 : 855638016);
            linearLayout.setBackground(gradientDrawable);
            linearLayout.setPadding(Util.dp(12.0d), 0, Util.dp(10.0d), 0);
            try {
                Resources resources = context.getResources();
                String[] strArr = {"msg_mini_lock3", "msg_mini_lock2", "input_lock"};
                int i3 = 0;
                int i4 = 0;
                for (int i5 = 3; i3 < i5; i5 = 3) {
                    i4 = resources.getIdentifier(strArr[i3], "drawable", context.getPackageName());
                    if (i4 != 0) {
                        break;
                    }
                    i3++;
                }
                i2 = i4;
            } catch (Throwable unused2) {
            }
            if (i2 != 0) {
                ImageView imageView = new ImageView(context);
                imageView.setImageResource(i2);
                imageView.setColorFilter(Util.themeColor("key_chat_messageLinkIn", -11557889));
                textView = imageView;
                if (textView == null) {
                    TextView textViewFallback = new TextView(context);
                    textViewFallback.setText("🔒");
                    textViewFallback.setTextSize(1, 11.0f);
                    textView = textViewFallback;
                }
                linearLayout.addView(textView, !(textView instanceof ImageView) ? new LinearLayout.LayoutParams(Util.dp(14.0d), Util.dp(14.0d)) : new LinearLayout.LayoutParams(-2, -2));
                int themeColor2 = Util.themeColor("key_chat_messageLinkIn", -11557889);
                int withAlpha = Util.withAlpha(Util.themeColor("key_actionBarDefaultSubtitle", -5592406), 210);
                TextView textView2 = new TextView(context);
                textView2.setText(tagsHintTitle());
                textView2.setTextSize(1, 12.5f);
                textView2.setTextColor(themeColor2);
                textView2.setSingleLine(true);
                textView2.setIncludeFontPadding(false);
                callStatic = Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "bold", new Object[0]);
                if (callStatic instanceof Typeface) {
                    textView2.setTypeface((Typeface) callStatic);
                }
                textView2.setPadding(Util.dp(5.0d), 0, 0, 0);
                linearLayout.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
                TextView textView3 = new TextView(context);
                textView3.setText(" " + tagsHintRest());
                textView3.setTextSize(1, 12.5f);
                textView3.setTextColor(withAlpha);
                textView3.setSingleLine(true);
                textView3.setIncludeFontPadding(false);
                linearLayout.addView(textView3, new LinearLayout.LayoutParams(-2, -2));
                TextView textView4 = new TextView(context);
                textView4.setText(" ›");
                textView4.setTextSize(1, 15.0f);
                textView4.setTextColor(withAlpha);
                textView4.setIncludeFontPadding(false);
                linearLayout.addView(textView4, new LinearLayout.LayoutParams(-2, -2));
                linearLayout.setClickable(true);
                linearLayout.setVisibility(8);
                linearLayout.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                linearLayout.setTag(SRCH_TAGS_TAG);
                FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, Util.dp(30.0d));
                layoutParams.gravity = 51;
                layoutParams.leftMargin = Util.dp(6.0d);
                layoutParams.topMargin = 0;
                for (i = 0; i < viewGroup.getChildCount(); i++) {
                    try {
                        View childAt = viewGroup.getChildAt(i);
                        if (childAt != null && SRCH_TAGS_TAG.equals(String.valueOf(childAt.getTag()))) {
                            childAt.setVisibility(8);
                        }
                    } catch (Throwable unused3) {
                    }
                }
                viewGroup.addView(linearLayout, layoutParams);
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.chat.ChatSearch.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        try {
                            ChatSearch.srchOpenTags(stateMap);
                        } catch (Throwable thp13) {
                            Util.err("srch_tags_click", thp13);
                        }
                    }
                });
                stateMap.put("srch_tags", linearLayout);
                return linearLayout;
            }
            textView = null;
            if (textView == null) {
            }
            linearLayout.addView(textView, !(textView instanceof ImageView) ? new LinearLayout.LayoutParams(Util.dp(14.0d), Util.dp(14.0d)) : new LinearLayout.LayoutParams(-2, -2));
            int themeColor22 = Util.themeColor("key_chat_messageLinkIn", -11557889);
            int withAlpha2 = Util.withAlpha(Util.themeColor("key_actionBarDefaultSubtitle", -5592406), 210);
            TextView textView22 = new TextView(context);
            textView22.setText(tagsHintTitle());
            textView22.setTextSize(1, 12.5f);
            textView22.setTextColor(themeColor22);
            textView22.setSingleLine(true);
            textView22.setIncludeFontPadding(false);
            callStatic = Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "bold", new Object[0]);
            if (callStatic instanceof Typeface) {
            }
            textView22.setPadding(Util.dp(5.0d), 0, 0, 0);
            linearLayout.addView(textView22, new LinearLayout.LayoutParams(-2, -2));
            TextView textView32 = new TextView(context);
            textView32.setText(" " + tagsHintRest());
            textView32.setTextSize(1, 12.5f);
            textView32.setTextColor(withAlpha2);
            textView32.setSingleLine(true);
            textView32.setIncludeFontPadding(false);
            linearLayout.addView(textView32, new LinearLayout.LayoutParams(-2, -2));
            TextView textView42 = new TextView(context);
            textView42.setText(" ›");
            textView42.setTextSize(1, 15.0f);
            textView42.setTextColor(withAlpha2);
            textView42.setIncludeFontPadding(false);
            linearLayout.addView(textView42, new LinearLayout.LayoutParams(-2, -2));
            linearLayout.setClickable(true);
            linearLayout.setVisibility(8);
            linearLayout.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            linearLayout.setTag(SRCH_TAGS_TAG);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-2, Util.dp(30.0d));
            layoutParams2.gravity = 51;
            layoutParams2.leftMargin = Util.dp(6.0d);
            layoutParams2.topMargin = 0;
            while (i < viewGroup.getChildCount()) {
            }
            viewGroup.addView(linearLayout, layoutParams2);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.chat.ChatSearch.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    try {
                        ChatSearch.srchOpenTags(stateMap);
                    } catch (Throwable thp14) {
                        Util.err("srch_tags_click", thp14);
                    }
                }
            });
            stateMap.put("srch_tags", linearLayout);
            return linearLayout;
        } catch (Throwable thp15) {
            stateMap.put("srch_tags_failed", Boolean.TRUE);
            Util.err("srch_tags_view", thp15);
            return null;
        }
    }

    private static String tagsHintRest() {
        return DialogsSelection.str("AddTagsToYourSavedMessages2", Strings.get("engine.tags_hint_rest", "to your Saved Messages"));
    }

    private static String tagsHintTitle() {
        return DialogsSelection.str("AddTagsToYourSavedMessages1", Strings.get("engine.tags_hint_title", "Add tags"));
    }

    public static void unloadAll() {
        pillRestore();
        xTrack = false;
        xInfo = null;
        oInfo = null;
        oMode = 0;
        oPill = new WeakReference<>(null);
    }

    private static boolean xHit(StateMap stateMap, MotionEvent motionEvent) {
        try {
            View view = (View) stateMap.get("bar");
            View view2 = (View) stateMap.get("srch_btn");
            if (view != null && view2 != null && view2.getVisibility() == 0) {
                int dp = Util.dp(46.0d);
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                int height = view.getHeight() - Math.floorDiv(abHeight() + dp, 2);
                float width = (((iArr[0] + view.getWidth()) - Util.dp(6.0d)) - dp) - Util.dp(6.0d);
                float width2 = iArr[0] + view.getWidth();
                float dp2 = (iArr[1] + height) - Util.dp(6.0d);
                float dp3 = iArr[1] + height + dp + Util.dp(6.0d);
                float rawX = motionEvent.getRawX();
                float rawY = motionEvent.getRawY();
                return width <= rawX && rawX <= width2 && dp2 <= rawY && rawY <= dp3;
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static void xObserve(MotionEvent motionEvent, int i) {
        Throwable th = null;
        int i2 = 0;
        StateMap stateMap;
        StateMap stateMap2;
        StateMap stateMap3;
        int i3 = 0;
        int i4 = 1;
        try {
            if (i != 0) {
                int i5 = oMode;
                if (i5 == 0) {
                    return;
                }
                if (i == 2) {
                    if (i5 != 1 || (stateMap2 = oInfo) == null) {
                        return;
                    }
                    LiquidPress.lqMoveTo(stateMap2, "x", motionEvent);
                    Object obj = oInfo.get("bar");
                    if (obj instanceof View) {
                        ((View) obj).postInvalidateOnAnimation();
                        return;
                    }
                    return;
                } else if (i == 1 || i == 3) {
                    if (i5 == 1 && (stateMap = oInfo) != null) {
                        LiquidPress.lqUp(stateMap, "x");
                        Object obj2 = oInfo.get("bar");
                        if (obj2 instanceof View) {
                            ((View) obj2).postInvalidateOnAnimation();
                        }
                    } else if (i5 == 2) {
                        pillRestore();
                    }
                    oMode = 0;
                    oInfo = null;
                    return;
                } else {
                    return;
                }
            }
            if (oMode == 2) {
                try {
                    pillRestore();
                } catch (Throwable thp16) {
                    thp16 = thp16;
                    i2 = 0;
                    oMode = i2;
                    Util.err("srch_observe", thp16);
                    return;
                }
            }
            if (oMode == 1 && (stateMap3 = oInfo) != null) {
                LiquidPress.lqUp(stateMap3, "x");
            }
            oMode = 0;
            oInfo = null;
            if (LiquidPress.LQ_CFG.b("on")) {
                Iterator it = new ArrayList<StateMap>(StateRegistry.BARS.values()).iterator();
                while (it.hasNext()) {
                    StateMap stateMap4 = (StateMap) it.next();
                    if (!stateMap4.b("preview")) {
                        Object obj3 = stateMap4.get("bar");
                        if ((obj3 instanceof View) && ((View) obj3).isShown()) {
                            if (StateMap.truthy(Reflect.call(obj3, "isSearchFieldVisible", new Object[i3])) && srchFactor(stateMap4) >= 0.5d && (!MessageSelection.on() || MessageSelection.raw(obj3) <= 0.002d)) {
                                boolean xHit = xHit(stateMap4, motionEvent);
                                boolean z = !xHit && pillHit(stateMap4, motionEvent);
                                if (xHit || z) {
                                    Log.once("srch press x=" + xHit + " pill=" + z + " top=" + HeaderTouch.headerIsTop(stateMap4) + " sf=" + Math.round(srchFactor(stateMap4) * 100.0d));
                                }
                                if (xHit) {
                                    oMode = i4;
                                    oInfo = stateMap4;
                                    LiquidPress.lqDown(stateMap4, "x", motionEvent.getRawX(), motionEvent.getRawY(), 0.5d, Util.dp(46.0d));
                                    ((View) obj3).postInvalidateOnAnimation();
                                    return;
                                } else if (z) {
                                    StateMap info = stateMap4.info("srch");
                                    Object obj4 = info != null ? info.get("c") : null;
                                    if ((obj4 instanceof View) && ((View) obj4).getVisibility() == 0 && Math.abs(((View) obj4).getScaleX() - 1.0f) < 0.01f) {
                                        View view = (View) obj4;
                                        oMode = 2;
                                        oInfo = stateMap4;
                                        oPill = new WeakReference<>(view);
                                        view.setPivotX(view.getWidth() / 2.0f);
                                        view.setPivotY(view.getHeight() / 2.0f);
                                        view.animate().cancel();
                                        view.animate().scaleX(1.035f).scaleY(1.08f).setInterpolator(new DecelerateInterpolator(1.6f)).setDuration(120L).start();
                                        return;
                                    }
                                    return;
                                } else {
                                    return;
                                }
                            }
                        }
                        i3 = 0;
                        i4 = 1;
                    }
                }
            }
        } catch (Throwable th2) {
            th = th2;
            i2 = 0;
        }
    }

    private static StateMap xTarget() {
        Iterator it = new ArrayList<StateMap>(StateRegistry.BARS.values()).iterator();
        while (it.hasNext()) {
            StateMap stateMap = (StateMap) it.next();
            try {
                StateMap info = stateMap.info("cst");
                if (info != null && !stateMap.b("preview") && (info.b("lone") || info.b("ab_title"))) {
                    Object obj = stateMap.get("bar");
                    if ((obj instanceof View) && ((View) obj).isShown() && StateMap.truthy(Reflect.call(obj, "isSearchFieldVisible", new Object[0])) && srchFactor(stateMap) >= 0.5d && (!MessageSelection.on() || MessageSelection.raw(obj) <= 0.002d)) {
                        if (HeaderTouch.headerIsTop(stateMap)) {
                            return stateMap;
                        }
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    public static boolean xTouch(MotionEvent motionEvent, int i) {
        StateMap stateMap;
        try {
            if (i == 0) {
                xTrack = false;
                xInfo = null;
                xPill = false;
                StateMap xTarget = xTarget();
                if (xTarget == null) {
                    return false;
                }
                if (xHit(xTarget, motionEvent)) {
                    xTrack = true;
                    xInfo = xTarget;
                    return true;
                } else if (pillHit(xTarget, motionEvent)) {
                    xTrack = true;
                    xInfo = xTarget;
                    xPill = true;
                    fwd(xTarget, motionEvent);
                    return true;
                } else {
                    return false;
                }
            }
            if (xTrack && (stateMap = xInfo) != null) {
                if (xPill) {
                    fwd(stateMap, motionEvent);
                    if (i == 1 || i == 3) {
                        xTrack = false;
                        xInfo = null;
                        xPill = false;
                    }
                    return true;
                } else if (i != 1) {
                    if (i == 3) {
                        xTrack = false;
                        xInfo = null;
                    }
                    return true;
                } else {
                    boolean xHit = xHit(stateMap, motionEvent);
                    xTrack = false;
                    xInfo = null;
                    if (xHit) {
                        srchClose(stateMap);
                    }
                    return true;
                }
            }
            return false;
        } catch (Throwable thp17) {
            xTrack = false;
            xInfo = null;
            Util.err("srch_x_touch", thp17);
            return false;
        }
    }
}
