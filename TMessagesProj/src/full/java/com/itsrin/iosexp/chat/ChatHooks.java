package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.GlassKeeper;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.CentralGlass;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ChatHooks {
    public static final double TP_BOUNCE = 0.45d;
    public static final double TP_SCALE_MIN = 0.8d;
    public static final double TP_SLIDE = 0.95d;
    public static final HashMap<Integer, Object> TP_PIN = new HashMap<>();
    public static final HashMap<Integer, StateMap> TP_ST = new HashMap<>();

    public static final class ChatActivityCreateViewHook extends XC_MethodHook {
        public ChatActivityCreateViewHook() {
            super(50);
        }

        public static void setupChat(Object obj) {
            ViewGroup.LayoutParams layoutParams;
            try {
                Object obj2 = Reflect.get(obj, "actionBar");
                if (obj2 != null) {
                    try {
                        if (StateRegistry.loadCfg().b("bubble", true) && Reflect.has(obj2, "setDrawGlassTitle", 1)) {
                            Reflect.call(obj2, "setDrawGlassTitle", Boolean.FALSE);
                        }
                    } catch (Throwable unused) {
                    }
                }
                if (TextFit.isSavedChat(obj)) {
                    return;
                }
                SearchBarGrid.attach(obj);
                Object obj3 = Reflect.get(obj, "avatarContainer");
                if ((obj3 instanceof View) && (layoutParams = ((View) obj3).getLayoutParams()) != null) {
                    if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
                        ((ViewGroup.MarginLayoutParams) layoutParams).rightMargin = 0;
                    }
                    ((View) obj3).setLayoutParams(layoutParams);
                }
            } catch (Throwable thp1) {
                Util.err("createView", thp1);
            }
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            setupChat(methodHookParam.thisObject);
        }
    }

    public static final class ChatDestroyHook extends XC_MethodHook {
        public ChatDestroyHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            ChatHooks.forgetChat(methodHookParam.thisObject);
        }
    }

    public static final class ChatTransitionEndHook extends XC_MethodHook {
        public ChatTransitionEndHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (StateMap.truthy(methodHookParam.args[0])) {
                    LiquidGlass.resync();
                    HeaderAvatar.chatViewRecover(methodHookParam.thisObject);
                    GlassKeeper.settle();
                }
            } catch (Throwable thp2) {
                Util.err("chat_transition_end", thp2);
            }
        }
    }

    public static final class ChatTransitionHook extends XC_MethodHook {
        public ChatTransitionHook() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                boolean zTruthy = false;
                if (StateMap.truthy(methodHookParam.args[0])) {
                    LiquidGlass.resync();
                    Object obj = Reflect.get(methodHookParam.thisObject, "actionBar");
                    StateMap stateMap = obj != null ? StateRegistry.BARS.get(Integer.valueOf(obj.hashCode())) : null;
                    if (stateMap != null) {
                        try {
                            zTruthy = StateMap.truthy(methodHookParam.args[1]);
                        } catch (Throwable unused) {
                        }
                        StateMap stateMapInfo = stateMap.info("cst");
                        if (!zTruthy) {
                            if (!ProfileTextTransition.profileOver(stateMapInfo != null ? stateMapInfo.get("bar_key") : null)) {
                                if (LiquidPress.entOn()) {
                                    LiquidPress.entStart(stateMap);
                                } else {
                                    LiquidPress.pulse(stateMap);
                                }
                            }
                        }
                        ((View) obj).postInvalidateOnAnimation();
                    }
                }
            } catch (Throwable thp3) {
                Util.err("chat_transition", thp3);
            }
        }
    }

    public static final class TopPanelCapsuleHook extends XC_MethodHook {
        public TopPanelCapsuleHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                StateMap stateMap = ChatHooks.TP_ST.get(Integer.valueOf(methodHookParam.thisObject.hashCode()));
                if (stateMap == null || !stateMap.b("saved")) {
                    return;
                }
                stateMap.put("saved", Boolean.FALSE);
                ((Canvas) methodHookParam.args[0]).restore();
            } catch (Throwable thp4) {
                Util.err("top_panel_restore", thp4);
            }
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            boolean zTpPinBefore;
            try {
                Object obj = methodHookParam.thisObject;
                int iHashCode = obj.hashCode();
                try {
                    zTpPinBefore = ChatHooks.tpPinBefore(obj, (Canvas) methodHookParam.args[0], iHashCode);
                } catch (Throwable thp5) {
                    Util.err("top_panel_pin", thp5);
                    zTpPinBefore = false;
                }
                StateMap stateMap = ChatHooks.TP_ST.get(Integer.valueOf(iHashCode));
                if (stateMap != null) {
                    stateMap.put("saved", Boolean.valueOf(zTpPinBefore));
                }
                Object obj2 = Reflect.get(obj, "clipRectF");
                Object obj3 = Reflect.get(obj, "clipPath");
                if ((obj2 instanceof RectF) && (obj3 instanceof Path)) {
                    RectF rectF = (RectF) obj2;
                    Path path = (Path) obj3;
                    float fWidth = rectF.width();
                    float fHeight = rectF.height();
                    if (fWidth <= EdgeBlur.EDGE_EXTRA_DP || fHeight <= EdgeBlur.EDGE_EXTRA_DP) {
                        return;
                    }
                    float fMin = Math.min(Util.dp(24.0d), Math.min(fWidth, fHeight) / 2.0f);
                    path.rewind();
                    path.addRoundRect(rectF, fMin, fMin, Path.Direction.CW);
                    Object obj4 = Reflect.get(obj, "backgroundDrawable");
                    if (obj4 != null) {
                        CentralGlass.pinned(obj4, obj);
                        Reflect.call(obj4, "setRadius", Float.valueOf(Math.min(Util.dp(24.0d), fHeight / 2.0f)));
                    }
                }
            } catch (Throwable th2) {
                Util.err("top_panel_capsule", th2);
            }
        }
    }

    private ChatHooks() {
    }

    public static void forgetChat(Object obj) {
        try {
            ArrayList<Integer> arrayList = new ArrayList();
            for (Map.Entry entry : new ArrayList<Map.Entry>(StateRegistry.BARS.entrySet())) {
                try {
                    Object obj2 = ((StateMap) entry.getValue()).get("parent");
                    if (obj2 != null && obj2.equals(obj)) {
                        arrayList.add((Integer) entry.getKey());
                    }
                } catch (Throwable unused) {
                }
            }
            for (Integer num : arrayList) {
                StateMap stateMapRemove = StateRegistry.BARS.remove(num);
                if (stateMapRemove != null) {
                    try {
                        if (stateMapRemove.get("chip") != null) {
                            BackChip.hideChipView((View) stateMapRemove.get("chip"));
                        }
                    } catch (Throwable unused2) {
                    }
                    if (HeaderTouch.TT_info == stateMapRemove) {
                        HeaderTouch.TT_track = false;
                        HeaderTouch.TT_info = null;
                    }
                    for (Map.Entry entry2 : new ArrayList<Map.Entry>(StateRegistry.CONT.entrySet())) {
                        try {
                            StateMap stateMap = (StateMap) entry2.getValue();
                            Object obj3 = stateMap.get("bar_key");
                            if (obj3 != null && obj3.equals(num)) {
                                stateMap.put("bar", null);
                                StateRegistry.CONT.remove(entry2.getKey());
                            }
                        } catch (Throwable unused3) {
                        }
                    }
                    BackChip.PLAIN.remove(num);
                }
            }
        } catch (Throwable thp6) {
            Util.err("forget_chat", thp6);
        }
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.Components.ChatActivityTopPanelLayout", "dispatchDraw", new TopPanelCapsuleHook()) + 0 + Hooks.all("org.telegram.ui.ChatActivity", "createView", new ChatActivityCreateViewHook()) + Hooks.all("org.telegram.ui.ChatActivity", "onFragmentDestroy", new ChatDestroyHook()) + Hooks.all("org.telegram.ui.ChatActivity", "onTransitionAnimationStart", new ChatTransitionHook()) + Hooks.all("org.telegram.ui.ChatActivity", "onTransitionAnimationEnd", new ChatTransitionEndHook());
    }

    private static boolean otherPanelPresent(View view, View view2) {
        try {
            if (!(view instanceof ViewGroup)) {
                return false;
            }
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View childAt = viewGroup.getChildAt(i);
                if (childAt != view2) {
                    Object objCall = Reflect.call(view, "isViewVisible", childAt);
                    if (objCall instanceof Boolean ? ((Boolean) objCall).booleanValue() : childAt.getVisibility() == 0 && childAt.getAlpha() > 0.5f) {
                        return true;
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    public static boolean tpPinBefore(Object obj, Canvas canvas, int i) {
        Object objTpPinnedView = tpPinnedView(obj, i);
        HashMap<Integer, StateMap> map = TP_ST;
        StateMap stateMap = map.get(Integer.valueOf(i));
        Double dValueOf = Double.valueOf(1.0d);
        if (stateMap == null) {
            if (map.size() > 24) {
                map.clear();
            }
            stateMap = new StateMap();
            stateMap.put("f", dValueOf);
            stateMap.put("app", Boolean.TRUE);
            stateMap.put("saved", Boolean.FALSE);
            map.put(Integer.valueOf(i), stateMap);
        }
        View view = objTpPinnedView instanceof View ? (View) objTpPinnedView : null;
        if (view == null || view.getVisibility() != 0) {
            stateMap.put("f", dValueOf);
            return false;
        }
        double alpha = view.getAlpha();
        double d = stateMap.d("f", 1.0d);
        if (Math.abs(alpha - d) > 1.0E-4d) {
            stateMap.put("app", Boolean.valueOf(alpha > d));
        }
        stateMap.put("f", Double.valueOf(alpha));
        if (alpha >= 0.999d || alpha <= 0.001d) {
            return false;
        }
        double measuredHeight = view.getMeasuredHeight();
        if (measuredHeight <= 0.0d) {
            return false;
        }
        View view2 = (View) obj;
        Object objCall = Reflect.call(Reflect.call(obj, "getMetadata", new Object[0]), "getTotalHeight", new Object[0]);
        if ((objCall instanceof Number ? ((Number) objCall).doubleValue() : 0.0d) > ((double) Util.dp(3.0d)) + measuredHeight || otherPanelPresent(view2, view)) {
            return false;
        }
        if (stateMap.b("app")) {
            alpha += Math.sin(3.141592653589793d * alpha) * 0.45d;
        }
        double d2 = (-(1.0d - alpha)) * measuredHeight * 0.95d;
        double d3 = (alpha * 0.19999999999999996d) + 0.8d;
        Object obj2 = Reflect.get(obj, "clipRectF");
        if (!(obj2 instanceof RectF)) {
            return false;
        }
        RectF rectF = (RectF) obj2;
        float f = rectF.top;
        float f2 = rectF.left;
        float f3 = rectF.right;
        double d4 = f;
        rectF.set(f2, f, f3, (float) (d4 + measuredHeight));
        Object obj3 = Reflect.get(obj, "backgroundDrawable");
        if (obj3 instanceof Drawable) {
            Drawable drawable = (Drawable) obj3;
            Rect bounds = drawable.getBounds();
            drawable.setBounds(bounds.left, bounds.top, bounds.right, (int) (((double) (view2.getPaddingTop() + view2.getPaddingBottom())) + measuredHeight));
        }
        canvas.save();
        try {
            canvas.translate(EdgeBlur.EDGE_EXTRA_DP, (float) d2);
            float f4 = (float) d3;
            canvas.scale(f4, f4, (f2 + f3) / 2.0f, (float) (d4 + (measuredHeight / 2.0d)));
            return true;
        } catch (Throwable unused) {
            canvas.restore();
            return false;
        }
    }

    public static Object tpPinnedView(Object obj, int i) {
        Object obj2;
        Object obj3 = TP_PIN.get(Integer.valueOf(i));
        if (obj3 != null) {
            return obj3;
        }
        Iterator it = new ArrayList<StateMap>(StateRegistry.BARS.values()).iterator();
        while (it.hasNext()) {
            try {
                Object obj4 = ((StateMap) it.next()).get("parent");
                if (obj4 != null && (obj2 = Reflect.get(obj4, "topPanelLayout")) != null && obj2.hashCode() == i) {
                    Object obj5 = Reflect.get(obj4, "pinnedMessageView");
                    if (obj5 != null) {
                        HashMap<Integer, Object> map = TP_PIN;
                        if (map.size() > 24) {
                            map.clear();
                        }
                        map.put(Integer.valueOf(i), obj5);
                    }
                    return obj5;
                }
            } catch (Throwable unused) {
            }
        }
        return null;
    }
}
