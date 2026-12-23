package com.itsrin.iosexp.chat;

import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderLayoutHooks {

    public static final class ChatNotificationHook extends XC_MethodHook {
        public ChatNotificationHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            StateMap stateMap;
            try {
                Object obj = Reflect.get(methodHookParam.thisObject, "actionBar");
                if (obj == null || (stateMap = StateRegistry.BARS.get(Integer.valueOf(obj.hashCode()))) == null) {
                    return;
                }
                stateMap.put("t_count", Double.valueOf(0.0d));
                try {
                    Object obj2 = stateMap.get("back");
                    if (!StateMap.truthy(obj2)) {
                        obj2 = Reflect.get(obj, "backButtonImageView");
                    }
                    BackChip.updateChip(stateMap, (View) obj, (View) obj2, Util.now(), true);
                } catch (Throwable thp1) {
                    Util.err("chip_notif", thp1);
                }
                ((View) obj).invalidate();
            } catch (Throwable unused) {
            }
        }
    }

    public static final class CtorHook extends XC_MethodHook {
        public CtorHook() {
            super(50);
        }

        public static void setupContainer(Object obj) {
            try {
                if (TextFit.isChatFragment(Reflect.get(obj, "parentFragment"))) {
                    ((ViewGroup) obj).setClipChildren(false);
                    ((ViewGroup) obj).setClipToPadding(false);
                    Object obj2 = Reflect.get(obj, "titleTextView");
                    Object obj3 = Reflect.get(obj, "subtitleTextView");
                    if (obj2 != null) {
                        Reflect.call(obj2, "setRightDrawableOutside", Boolean.FALSE);
                        Reflect.call(obj2, "setGravity", 19);
                        if (!Reflect.has(obj2, "setScrolling", 1)) {
                            Log.once("ctor: no setScrolling on title -> subtitle untouched (python parity)");
                            return;
                        }
                        Reflect.call(obj2, "setScrolling", Boolean.FALSE);
                    }
                    if (obj3 != null) {
                        Reflect.call(obj3, "setGravity", 19);
                        Reflect.call(obj3, "setScrolling", Boolean.FALSE);
                    }
                }
            } catch (Throwable unused) {
            }
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            setupContainer(methodHookParam.thisObject);
        }
    }

    public static final class OnLayoutReplacement extends XC_MethodHook {
        public OnLayoutReplacement() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            methodHookParam.setResult((Object) null);
            try {
                HeaderLayout.doLayout(methodHookParam);
            } catch (Throwable thp2) {
                Util.err("layout", thp2);
                try {
                    XposedBridge.invokeOriginalMethod(methodHookParam.method, methodHookParam.thisObject, methodHookParam.args);
                } catch (Throwable unused) {
                }
            }
        }
    }

    public static final class OnMeasureReplacement extends XC_MethodHook {
        public OnMeasureReplacement() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            methodHookParam.setResult((Object) null);
            try {
                Object obj = methodHookParam.thisObject;
                int iIntValue = ((Number) methodHookParam.args[0]).intValue();
                int iIntValue2 = ((Number) methodHookParam.args[1]).intValue();
                if (Reflect.cls(HeaderLayout.AU_NAME) == null) {
                    XposedBridge.invokeOriginalMethod(methodHookParam.method, obj, methodHookParam.args);
                    return;
                }
                StateMap stateMapContState = HeaderAvatar.contState(obj);
                if (stateMapContState.get("parent") == null) {
                    stateMapContState.put("parent", Reflect.get(obj, "parentFragment"));
                }
                if (TextFit.isChatFragment(stateMapContState.get("parent")) && !HeaderLayout.stockMode()) {
                    if (stateMapContState.get("title") == null) {
                        stateMapContState.put("title", Reflect.get(obj, "titleTextView"));
                    }
                    if (stateMapContState.get("subtitle") == null) {
                        stateMapContState.put("subtitle", Reflect.get(obj, "subtitleTextView"));
                    }
                    if (stateMapContState.get("avatar") == null) {
                        stateMapContState.put("avatar", Reflect.get(obj, "avatarImageView"));
                    }
                    int size = View.MeasureSpec.getSize(iIntValue);
                    int size2 = View.MeasureSpec.getSize(iIntValue2);
                    View view = (View) stateMapContState.get("title");
                    View view2 = (View) stateMapContState.get("subtitle");
                    View view3 = (View) stateMapContState.get("avatar");
                    if (stateMapContState.get("parent") == null) {
                        HeaderLayout.setMD(obj, size, size2);
                        return;
                    }
                    int iDp = Util.dp(40.0d) + size;
                    int iMs = HeaderLayout.ms(size * 2, HeaderLayout.AT_MOST);
                    int iMs2 = HeaderLayout.ms(size2, HeaderLayout.AT_MOST);
                    if (view != null) {
                        view.measure(iMs, iMs2);
                    }
                    if (view2 != null) {
                        view2.measure(iMs, iMs2);
                    }
                    if (view3 != null && view3.getVisibility() != 8) {
                        if (!stateMapContState.containsKey("saved")) {
                            stateMapContState.put("saved", Boolean.valueOf(TextFit.isSavedChat(stateMapContState.get("parent"))));
                        }
                        int iDp2 = Util.dp(stateMapContState.b("saved") ? 42.0d : 40.0d);
                        view3.measure(HeaderLayout.ms(iDp2, HeaderLayout.EXACTLY), HeaderLayout.ms(iDp2, HeaderLayout.EXACTLY));
                    }
                    HeaderLayout.measureBadges(obj);
                    HeaderLayout.setMD(obj, iDp, size2);
                    return;
                }
                HeaderLayout.stockMeasure(obj, iIntValue, iIntValue2);
            } catch (Throwable thp3) {
                Util.err("measure", thp3);
                try {
                    HeaderLayout.setMD(methodHookParam.thisObject, View.MeasureSpec.getSize(((Number) methodHookParam.args[0]).intValue()), View.MeasureSpec.getSize(((Number) methodHookParam.args[1]).intValue()));
                } catch (Throwable unused) {
                }
            }
        }
    }

    public static final class ProfileLifeHook extends XC_MethodHook {
        public final boolean add;

        public ProfileLifeHook(boolean z) {
            super(50);
            this.add = z;
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                int iHashCode = methodHookParam.thisObject.hashCode();
                double dNow = Util.now();
                if (this.add) {
                    if (HeaderLayout.profIsOwn(methodHookParam.thisObject)) {
                        if (StateRegistry.PROFILES.size() > 8) {
                            StateRegistry.PROFILES.clear();
                        }
                        StateRegistry.PROFILES.put(Integer.valueOf(iHashCode), Double.valueOf(dNow));
                        if (StateRegistry.PROF_FRAG.size() > 8) {
                            StateRegistry.PROF_FRAG.clear();
                        }
                        StateRegistry.PROF_FRAG.put(Integer.valueOf(iHashCode), methodHookParam.thisObject);
                        for (StateMap stateMap : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                            if (stateMap.d("reg_t", 0.0d) < dNow) {
                                stateMap.put("hide_until", Double.valueOf(1500.0d + dNow));
                                stateMap.put("t_count", Double.valueOf(0.0d));
                                Object obj = stateMap.get("bar");
                                if (obj != null) {
                                    try {
                                        ((View) obj).invalidate();
                                    } catch (Throwable unused) {
                                    }
                                }
                            }
                        }
                        return;
                    }
                    return;
                }
                StateRegistry.PROF_FRAG.remove(Integer.valueOf(iHashCode));
                if (StateRegistry.PROFILES.containsKey(Integer.valueOf(iHashCode))) {
                    ArrayList<StateMap> arrayList = new ArrayList();
                    for (StateMap stateMap2 : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                        if (ProfileTextTransition.profileOver(stateMap2.info("cst").get("bar_key"))) {
                            arrayList.add(stateMap2);
                        }
                    }
                    StateRegistry.PROFILES.remove(Integer.valueOf(iHashCode));
                    StateRegistry.PROF_FRAG.remove(Integer.valueOf(iHashCode));
                    for (StateMap stateMap3 : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                        if (stateMap3.get("pr") == null) {
                            stateMap3.put("ret_prog", null);
                            stateMap3.put("g_on", Boolean.FALSE);
                        }
                        stateMap3.put("hide_until", Double.valueOf(0.0d));
                        stateMap3.put("t_count", Double.valueOf(0.0d));
                        Object obj2 = stateMap3.get("bar");
                        if (obj2 != null) {
                            try {
                                ((View) obj2).invalidate();
                            } catch (Throwable unused2) {
                            }
                        }
                    }
                    for (StateMap stateMap4 : arrayList) {
                        if (stateMap4.get("pr") == null) {
                            try {
                                Reflect.call(stateMap4.get("bar"), "setSkipDrawChild", Boolean.FALSE);
                            } catch (Throwable unused3) {
                            }
                            try {
                                ((View) stateMap4.get("bar")).postInvalidateOnAnimation();
                            } catch (Throwable unused4) {
                            }
                        }
                    }
                }
            } catch (Throwable thp4) {
                Util.err("profile_hook", thp4);
            }
        }
    }

    public static final class SearchGridHook extends XC_MethodHook {
        public static volatile boolean GRID_ON;
        public final boolean count;

        public SearchGridHook(boolean z) {
            super(50);
            this.count = z;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            int iDp;
            GRID_ON = true;
            try {
                int i = 0;
                Object[] objArr = (Object[]) methodHookParam.args[0];
                if (objArr != null) {
                    int length = objArr.length;
                    int i2 = 0;
                    while (i < length) {
                        Object obj = objArr[i];
                        if ((obj instanceof View) && ((View) obj).getVisibility() != 8) {
                            i2++;
                        }
                        i++;
                    }
                    i = i2;
                }
                if (this.count) {
                    iDp = i == 0 ? Util.dp(18.0d) : Util.dp((i * 40) + 1 + 6);
                } else {
                    iDp = Util.dp((i * 40) + 1);
                }
                methodHookParam.setResult(Integer.valueOf(iDp));
            } catch (Throwable unused) {
            }
        }
    }

    public static final class UpdateSubtitleHook extends XC_MethodHook {
        public static final long[] SETTLE_MS = {160, 260, 480};

        public UpdateSubtitleHook() {
            super(50);
        }

        public static void settle(final View view) {
            try {
                StateMap stateMapContState = HeaderAvatar.contState(view);
                Object obj = stateMapContState.get("settle_r");
                if (obj instanceof Runnable) {
                    view.removeCallbacks((Runnable) obj);
                }
                final int iCurrent = Lifecycle.current();
                Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.chat.HeaderLayoutHooks.UpdateSubtitleHook.1
                    int n = 0;

                    @Override // java.lang.Runnable
                    public void run() {
                        if (Lifecycle.valid(iCurrent)) {
                            try {
                                StateMap stateMapContState2 = HeaderAvatar.contState(view);
                                stateMapContState2.put("sig", null);
                                stateMapContState2.put("live", null);
                                view.requestLayout();
                            } catch (Throwable unused) {
                            }
                            int i = this.n + 1;
                            this.n = i;
                            if (i >= UpdateSubtitleHook.SETTLE_MS.length || !view.isAttachedToWindow()) {
                                return;
                            }
                            view.postDelayed(this, UpdateSubtitleHook.SETTLE_MS[this.n]);
                        }
                    }
                };
                stateMapContState.put("settle_r", runnable);
                view.postDelayed(runnable, SETTLE_MS[0]);
            } catch (Throwable unused) {
            }
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = methodHookParam.thisObject;
                try {
                    StateMap stateMapContState = HeaderAvatar.contState(obj);
                    stateMapContState.put("sig", null);
                    stateMapContState.put("live", null);
                } catch (Throwable unused) {
                }
                ((View) obj).requestLayout();
                settle((View) obj);
            } catch (Throwable unused2) {
            }
        }
    }

    private HeaderLayoutHooks() {
    }
}
