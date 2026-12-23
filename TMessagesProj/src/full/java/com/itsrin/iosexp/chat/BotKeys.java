package com.itsrin.iosexp.chat;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class BotKeys {
    private static final float INSET_DP = 1.0f;
    private static final float RADIUS_DP = 12.0f;
    private static final WeakHashMap<View, Boolean> DONE = new WeakHashMap<>();
    private static final WeakHashMap<View, Runnable> SETTLE = new WeakHashMap<>();

    public static final class ButtonHook extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (BotKeys.on() && (methodHookParam.thisObject instanceof View)) {
                    View view = (View) methodHookParam.thisObject;
                    if (BotKeys.styled(view)) {
                        return;
                    }
                    view.setBackground(new RippleDrawable(ColorStateList.valueOf(872415231), new Glass(view), new Mask()));
                    BotKeys.DONE.put(view, Boolean.TRUE);
                    BotKeys.ink(view);
                }
            } catch (Throwable thp1) {
                Util.err("botkeys_btn", thp1);
            }
        }
    }

    static final class Glass extends Drawable {
        public final StateMap holder;
        private final float insetDp;
        public boolean kicked;
        public int lx;
        public int ly;
        public Object parent;
        private final float radiusDp;
        public boolean synced;
        public final WeakReference<View> view;

        public Glass(View view) {
            this(view, 1.0f, BotKeys.RADIUS_DP);
        }

        public Glass(View view, float f, float f2) {
            this.holder = new StateMap();
            this.lx = HeaderLayout.AT_MOST;
            this.ly = HeaderLayout.AT_MOST;
            this.view = new WeakReference<>(view);
            this.insetDp = f;
            this.radiusDp = f2;
        }

        private Object findParent(View view) {
            Object obj = this.parent;
            if (obj != null) {
                return obj;
            }
            Object parent = view.getParent();
            for (int i = 0; i < 24 && parent != null; i++) {
                Object obj2 = Reflect.get(parent, "parentFragment");
                if (obj2 == null) {
                    obj2 = Reflect.get(parent, "chatActivity");
                }
                if (obj2 != null && obj2.getClass().getName().contains("Activity")) {
                    this.parent = obj2;
                    return obj2;
                }
                parent = parent instanceof View ? ((View) parent).getParent() : null;
            }
            try {
                Iterator it = new ArrayList<StateMap>(StateRegistry.BARS.values()).iterator();
                while (it.hasNext()) {
                    Object obj3 = ((StateMap) it.next()).get("parent");
                    if (obj3 != null) {
                        Object obj4 = Reflect.get(obj3, "fragmentView");
                        if ((obj4 instanceof View) && isInside(view, (View) obj4)) {
                            this.parent = obj3;
                            return obj3;
                        }
                    }
                }
            } catch (Throwable unused) {
            }
            return null;
        }

        private boolean isInside(View view, View view2) {
            int i = 0;
            for (Object parent = view; i < 40 && parent != null; parent = parent instanceof View ? ((View) parent).getParent() : null) {
                if (parent == view2) {
                    return true;
                }
                i++;
            }
            return false;
        }

        private void syncSource(View view) {
            try {
                Object obj = this.holder.get("glass");
                if (obj != null && Reflect.has(obj, "setSourceOffset", 2)) {
                    int[] iArr = new int[2];
                    view.getLocationInWindow(iArr);
                    Object obj2 = Reflect.get(obj, "sourceOffsetX");
                    Object obj3 = Reflect.get(obj, "sourceOffsetY");
                    boolean z = obj2 instanceof Float;
                    float fFloatValue = EdgeBlur.EDGE_EXTRA_DP;
                    float fFloatValue2 = z ? ((Float) obj2).floatValue() : 0.0f;
                    if (obj3 instanceof Float) {
                        fFloatValue = ((Float) obj3).floatValue();
                    }
                    if (Math.abs(fFloatValue2 - iArr[0]) >= 1.5f || Math.abs(fFloatValue - iArr[1]) >= 1.5f) {
                        Reflect.call(obj, "setSourceOffset", Float.valueOf(iArr[0]), Float.valueOf(iArr[1]));
                        if (!this.synced) {
                            this.synced = true;
                            Log.once("bot glass source offset pushed " + iArr[0] + "," + iArr[1] + " (was " + fFloatValue2 + "," + fFloatValue + ")");
                        }
                        view.postInvalidateOnAnimation();
                    }
                }
            } catch (Throwable thp2) {
                Util.err("botkeys_sync", thp2);
            }
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Object objFindParent;
            try {
                View view = this.view.get();
                if (view == null || (objFindParent = findParent(view)) == null) {
                    return;
                }
                Rect bounds = getBounds();
                int iDp = Util.dp(this.insetDp);
                int i = iDp * 2;
                if (bounds.width() > i && bounds.height() > i) {
                    if (!this.kicked) {
                        this.kicked = true;
                        BotKeys.ink(view);
                    }
                    int[] iArr = Util.LOC;
                    view.getLocationInWindow(iArr);
                    int i2 = iArr[0];
                    if (i2 != this.lx || iArr[1] != this.ly) {
                        this.lx = i2;
                        this.ly = iArr[1];
                        BotKeys.settleAfterMove(view);
                    }
                    if (this.holder.get("glass") == null && BotKeys.liquid()) {
                        GlassPill.prebuild(this.holder, view, objFindParent);
                    }
                    boolean z = this.holder.get("glass") == null && BotKeys.liquid();
                    syncSource(view);
                    int iSaveLayerAlpha = z ? canvas.saveLayerAlpha(bounds.left - Util.dp(12.0d), bounds.top - Util.dp(12.0d), bounds.right + Util.dp(12.0d), bounds.bottom + Util.dp(12.0d), 0) : -1;
                    StateMap stateMap = this.holder;
                    int i3 = bounds.left + iDp;
                    int i4 = bounds.top + iDp;
                    int i5 = bounds.right - iDp;
                    int i6 = bounds.bottom - iDp;
                    boolean zLiquid = BotKeys.liquid();
                    float f = this.radiusDp;
                    GlassPill.drawPill(stateMap, view, objFindParent, canvas, i3, i4, i5, i6, zLiquid, 1.0d, Double.valueOf(f < EdgeBlur.EDGE_EXTRA_DP ? (((double) Math.min(bounds.width(), bounds.height())) / 2.0d) - ((double) iDp) : Util.dp(f)));
                    if (iSaveLayerAlpha >= 0) {
                        canvas.restoreToCount(iSaveLayerAlpha);
                    }
                    if (z) {
                        syncSource(view);
                        if (this.holder.get("glass") != null) {
                            view.postInvalidateOnAnimation();
                        }
                    }
                }
            } catch (Throwable thp3) {
                Util.err("botkeys_draw", thp3);
            }
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }
    }

    public static final class Hook extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (BotKeys.on() && (methodHookParam.thisObject instanceof ViewGroup)) {
                    BotKeys.scan((ViewGroup) methodHookParam.thisObject, 0);
                }
            } catch (Throwable thp4) {
                Util.err("botkeys", thp4);
            }
        }
    }

    private static final class Mask extends Drawable {
        private final Paint p;
        private final RectF r;

        private Mask() {
            this.p = new Paint(1);
            this.r = new RectF();
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            this.r.set(getBounds());
            float fMin = Math.min(Util.dp(12.0d), Math.min(this.r.width(), this.r.height()) / 2.0f);
            canvas.drawRoundRect(this.r, fMin, fMin, this.p);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }
    }

    private BotKeys() {
    }

    public static void clear() {
        DONE.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void ink(View view) {
        try {
            int i = Util.dark() ? -1 : -436207616;
            if (view instanceof TextView) {
                ((TextView) view).setTextColor(i);
                return;
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                    ink(viewGroup.getChildAt(i2));
                }
            }
            String[] strArr = {"textPaint", "paint"};
            for (int i3 = 0; i3 < 2; i3++) {
                Object obj = Reflect.get(view, strArr[i3]);
                if (obj instanceof Paint) {
                    ((Paint) obj).setColor(i);
                }
            }
            Object obj2 = Reflect.get(view, "text");
            if (obj2 != null) {
                try {
                    Reflect.call(obj2, "setTextColor", Integer.valueOf(i));
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable thp5) {
            Util.err("botkeys_ink", thp5);
        }
    }

    public static int install() {
        int iAll = Hooks.all("org.telegram.ui.bots.BotKeyboardView$Button", "updateColors", new ButtonHook());
        return iAll == 0 ? iAll + Hooks.all("org.telegram.ui.Components.BotKeyboardView", "setButtons", new Hook()) + Hooks.all("org.telegram.ui.Components.BotKeyboardView", "onLayout", new Hook()) : iAll;
    }

    public static boolean liquid() {
        try {
            return StateRegistry.CFG_RAW.b("ios_bot_liquid", true);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_bot_glass", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void scan(ViewGroup viewGroup, int i) {
        for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
            View childAt = viewGroup.getChildAt(i2);
            if (childAt instanceof TextView) {
                WeakHashMap<View, Boolean> weakHashMap = DONE;
                if (!weakHashMap.containsKey(childAt)) {
                    weakHashMap.put(childAt, Boolean.TRUE);
                    childAt.setBackground(new RippleDrawable(ColorStateList.valueOf(872415231), new Glass(childAt), new Mask()));
                }
            } else if ((childAt instanceof ViewGroup) && i < 4) {
                scan((ViewGroup) childAt, i + 1);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void settleAfterMove(final View view) {
        try {
            WeakHashMap<View, Runnable> weakHashMap = SETTLE;
            Runnable runnable = weakHashMap.get(view);
            if (runnable != null) {
                view.removeCallbacks(runnable);
            }
            final int iCurrent = Lifecycle.current();
            Runnable runnable2 = new Runnable() { // from class: com.itsrin.iosexp.chat.BotKeys.1
                @Override // java.lang.Runnable
                public void run() {
                    if (Lifecycle.valid(iCurrent)) {
                        try {
                            if (view.isAttachedToWindow()) {
                                view.invalidate();
                            }
                        } catch (Throwable unused) {
                        }
                    }
                }
            };
            weakHashMap.put(view, runnable2);
            view.postDelayed(runnable2, 140L);
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean styled(Object obj) {
        try {
            Object obj2 = Reflect.get(obj, "button");
            Object obj3 = obj2 == null ? null : Reflect.get(obj2, "style");
            if (obj3 == null) {
                return false;
            }
            return StateMap.truthy(Reflect.get(obj3, "bg_primary")) || StateMap.truthy(Reflect.get(obj3, "bg_danger")) || StateMap.truthy(Reflect.get(obj3, "bg_success"));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void unloadAll() {
        for (View view : new ArrayList<View>(DONE.keySet())) {
            try {
                if (view.getBackground() instanceof RippleDrawable) {
                    if (Reflect.has(view, "updateColors", 0)) {
                        Reflect.call(view, "updateColors", new Object[0]);
                    } else {
                        view.setBackground(null);
                    }
                    view.invalidate();
                }
            } catch (Throwable unused) {
            }
        }
        DONE.clear();
    }
}
