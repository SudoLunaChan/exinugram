package com.itsrin.iosexp.chat;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ProfileOpen {
    public static final HashMap<Integer, Integer> PO_BLUR;
    public static final int[] PO_GEN;
    public static final HashMap<Integer, Integer> PO_LAYER;
    public static final double[] PO_TS;
    public static final ValueAnimator[] PO_VA;
    public static final StateMap PROF;
    public static final double PROF_MS = 460.0d;
    public static final HashMap<Integer, RenderEffect> RE_CACHE;
    public static int[] SDK;

    public interface F1 {
        void f(double d);
    }

    public static final class OpenProfileHook extends XC_MethodHook {
        public OpenProfileHook() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args.length == 3 && ProfileOpen.poOn() && StateMap.truthy(methodHookParam.args[1])) {
                    Object obj = Reflect.get(methodHookParam.thisObject, "parentFragment");
                    if (TextFit.isChatFragment(obj)) {
                        ProfileOpen.PROF.put("t", Double.valueOf(Util.now()));
                        ProfileOpen.PROF.put("info", null);
                        try {
                            StateMap stateMap = StateRegistry.CONT.get(Integer.valueOf(methodHookParam.thisObject.hashCode()));
                            StateMap stateMap2 = stateMap != null ? StateRegistry.BARS.get(stateMap.get("bar_key")) : null;
                            if (stateMap2 != null && (!stateMap.b("lone") || !ProfileOpen.isThreadChat(obj))) {
                                ProfileOpen.PROF.put("info", stateMap2);
                                MarqueeControl.marqFreeze(stateMap2.info("cst"));
                                TitleBubble.poStart(stateMap2);
                            }
                        } catch (Throwable thp1) {
                            Util.err("po_start", thp1);
                        }
                        if (StateMap.truthy(methodHookParam.args[0])) {
                            return;
                        }
                        methodHookParam.args[0] = Boolean.TRUE;
                    }
                }
            } catch (Throwable th2) {
                ProfileOpen.PROF.put("off", Boolean.TRUE);
                Util.err("prof_open_hook", th2);
            }
        }
    }

    public static final class Parts {
        public View av;
        public StateMap st;
        public ArrayList<View> btn = new ArrayList<>();
        public ArrayList<View> texts = new ArrayList<>();
    }

    public static final class ProfileOpenAnimHook extends XC_MethodHook {
        public ProfileOpenAnimHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Throwable th = null;
            try {
                if (ProfileOpen.poOn()) {
                    int iHashCode = methodHookParam.thisObject.hashCode();
                    Object result = methodHookParam.getResult();
                    final AnimatorSet animatorSet = result instanceof AnimatorSet ? (AnimatorSet) result : null;
                    boolean zPoStock = ProfileOpen.poStock(methodHookParam.thisObject, animatorSet);
                    if (!StateMap.truthy(methodHookParam.args[0])) {
                        final StateMap stateMap = (StateMap) ProfileOpen.PROF.get("info");
                        Object obj = ProfileOpen.PROF.get("pf");
                        if (stateMap != null && stateMap.get("bar") != null && obj != null && ((Integer) obj).intValue() == iHashCode) {
                            ProfileOpen.PROF.put("info", null);
                            ProfileOpen.PROF.put("pf", null);
                            if (animatorSet == null) {
                                return;
                            }
                            if (!zPoStock) {
                                animatorSet.setDuration(506L);
                                animatorSet.setInterpolator(HeaderTouch.popInterp("PathInterpolator", Float.valueOf(0.25f), Float.valueOf(0.9f), Float.valueOf(0.25f), Float.valueOf(1.0f)));
                            }
                            ArrayList arrayList = new ArrayList();
                            if (zPoStock) {
                                try {
                                    Object obj2 = Reflect.get(methodHookParam.thisObject, "avatarContainer2");
                                    if (obj2 != null) {
                                        arrayList.add((View) obj2);
                                    }
                                } catch (Throwable thp2) {
                                    Util.err("po_hide_prof", thp2);
                                }
                            }
                            Runnable[] runnableArrPoReturnSeq = ProfileOpen.poReturnSeq(stateMap, Reflect.call(methodHookParam.thisObject, "getActionBar", new Object[0]), arrayList);
                            final Runnable runnable = runnableArrPoReturnSeq[0];
                            final Runnable runnable2 = runnableArrPoReturnSeq[1];
                            stateMap.put("ret_hold", Double.valueOf(Util.now()));
                            animatorSet.addListener(ProfileOpen.poAnimListener(new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.ProfileOpenAnimHook.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    TitleBubble.prStart(stateMap);
                                    ProfileOpen.poLinkProgress(animatorSet, stateMap);
                                    Runnable runnable3 = runnable;
                                    if (runnable3 != null) {
                                        runnable3.run();
                                    }
                                }
                            }, new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.ProfileOpenAnimHook.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    Runnable runnable3 = runnable2;
                                    if (runnable3 != null) {
                                        runnable3.run();
                                    }
                                    stateMap.put("ret_prog", null);
                                    if (!stateMap.b("pr_pulsed")) {
                                        stateMap.put("pr_pulsed", Boolean.TRUE);
                                        LiquidPress.pulse(stateMap);
                                    }
                                    TitleBubble.prEnd(stateMap);
                                    LiquidGlass.resync();
                                    HeaderAvatar.chatViewRecover(stateMap.get("parent"));
                                }
                            }));
                            return;
                        }
                        return;
                    }
                    StateMap stateMapPoChatInfoFor = (StateMap) ProfileOpen.PROF.get("info");
                    if (Util.now() - ProfileOpen.PROF.d("t", 0.0d) > 2500.0d) {
                        ProfileOpen.poAbort(stateMapPoChatInfoFor);
                        ProfileOpen.PROF.put("info", null);
                        if (animatorSet == null) {
                            return;
                        }
                        stateMapPoChatInfoFor = ProfileOpen.poChatInfoFor(methodHookParam.thisObject);
                        if (stateMapPoChatInfoFor != null) {
                            try {
                                TitleBubble.poStart(stateMapPoChatInfoFor);
                                ProfileOpen.PROF.put("info", stateMapPoChatInfoFor);
                            } catch (Throwable th2) {
                                Util.err("po_start_late", th2);
                                stateMapPoChatInfoFor = null;
                            }
                        }
                        if (stateMapPoChatInfoFor == null) {
                            ProfileOpen.PROF.put("pf", null);
                            return;
                        }
                    }
                    ProfileOpen.PROF.put("t", Double.valueOf(0.0d));
                    if (animatorSet == null) {
                        ProfileOpen.poAbort(stateMapPoChatInfoFor);
                        ProfileOpen.PROF.put("info", null);
                        return;
                    }
                    if (!zPoStock) {
                        animatorSet.setDuration(460L);
                        animatorSet.setInterpolator(HeaderTouch.popInterp("PathInterpolator", Float.valueOf(0.2f), Float.valueOf(0.85f), Float.valueOf(0.25f), Float.valueOf(1.0f)));
                    }
                    Object objCall = Reflect.call(methodHookParam.thisObject, "getActionBar", new Object[0]);
                    ProfileOpen.PROF.put("pf", Integer.valueOf(iHashCode));
                    Runnable[] runnableArrPoOpenSeq = ProfileOpen.poOpenSeq(stateMapPoChatInfoFor, objCall);
                    final StateMap stateMapFinal = stateMapPoChatInfoFor;
                    final Runnable runnable3 = runnableArrPoOpenSeq[0];
                    final Runnable runnable4 = runnableArrPoOpenSeq[1];
                    animatorSet.addListener(ProfileOpen.poAnimListener(new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.ProfileOpenAnimHook.3
                        @Override // java.lang.Runnable
                        public void run() {
                            StateMap stateMap2 = stateMapFinal;
                            if (stateMap2 != null) {
                                ProfileOpen.poGo(stateMap2);
                            }
                            runnable3.run();
                        }
                    }, new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.ProfileOpenAnimHook.4
                        @Override // java.lang.Runnable
                        public void run() {
                            runnable4.run();
                            StateMap stateMap2 = stateMapFinal;
                            if (stateMap2 != null) {
                                ProfileOpen.poDone(stateMap2);
                            }
                        }
                    }));
                    return;
                }
            } catch (Throwable th3) {
                ProfileOpen.PROF.put("off", Boolean.TRUE);
                Util.err("prof_anim_hook", th3);
            }
        }
    }

    static {
        StateMap stateMap = new StateMap();
        PROF = stateMap;
        stateMap.put("t", Double.valueOf(0.0d));
        SDK = new int[]{-1};
        RE_CACHE = new HashMap<>();
        PO_BLUR = new HashMap<>();
        PO_LAYER = new HashMap<>();
        PO_VA = new ValueAnimator[]{null};
        PO_TS = new double[]{1.0d};
        PO_GEN = new int[]{0};
    }

    private ProfileOpen() {
    }

    private static void holdProfileNames(ArrayList<Object[]> arrayList) {
        try {
            Iterator<Object> it = StateRegistry.PROF_FRAG.values().iterator();
            Object next = null;
            while (it.hasNext()) {
                next = it.next();
            }
            if (next == null) {
                return;
            }
            String[] strArr = {"nameTextView", "onlineTextView"};
            for (int i = 0; i < 2; i++) {
                Object obj = Reflect.get(next, strArr[i]);
                if (obj != null && obj.getClass().isArray()) {
                    for (int i2 = 0; i2 < Array.getLength(obj); i2++) {
                        Object obj2 = Array.get(obj, i2);
                        if ((obj2 instanceof View) && ((View) obj2).getVisibility() == 0) {
                            arrayList.add(new Object[]{obj2});
                            ((View) obj2).setVisibility(4);
                        }
                    }
                }
            }
        } catch (Throwable thp3) {
            Util.err("hold_profile_names", thp3);
        }
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "openProfile", new OpenProfileHook()) + 0 + Hooks.all("org.telegram.ui.ProfileActivity", "onCustomTransitionAnimation", new ProfileOpenAnimHook());
    }

    public static boolean isThreadChat(Object obj) {
        try {
            Object objCall = Reflect.call(obj, "isThreadChat", new Object[0]);
            if (objCall == null) {
                return true;
            }
            return StateMap.truthy(objCall);
        } catch (Throwable unused) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ArrayList<View> plus(List<View> list, View view) {
        ArrayList<View> arrayList = new ArrayList<>(list);
        arrayList.add(view);
        return arrayList;
    }

    public static void poAbort(StateMap stateMap) {
        if (stateMap == null) {
            return;
        }
        try {
            stateMap.put("po", null);
            stateMap.put("pr", null);
            SpringAnim springAnimAnim = stateMap.anim("fade");
            if (springAnimAnim != null) {
                springAnimAnim.to(255.0d, false);
            }
            MarqueeControl.marqRelease(stateMap, true);
            // ExInuGram: make sure an interrupted profile transition never leaves the chat
            // header faded or its views hidden.
            HeaderAvatar.chatViewRecover(stateMap.get("parent"));
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable thp4) {
            Util.err("po_abort", thp4);
        }
        PROF.put("info", null);
        PROF.put("pf", null);
        PROF.put("t", Double.valueOf(0.0d));
    }

    public static double poAccdec(double d) {
        return HeaderMath.accelDecel(d);
    }

    public static void poAlpha1(List<View> list, StateMap stateMap) {
        for (View view : list) {
            if (view != null) {
                if (stateMap != null) {
                    try {
                        if (view != stateMap.get("avatar") || !stateMap.b("snap_hid")) {
                        }
                    } catch (Throwable unused) {
                    }
                }
                view.setAlpha(1.0f);
            }
        }
    }

    public static Animator.AnimatorListener poAnimListener(final Runnable runnable, final Runnable runnable2) {
        final boolean[] zArr = {false, false};
        return new Animator.AnimatorListener() { // from class: com.itsrin.iosexp.chat.ProfileOpen.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                onAnimationEnd(animator);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                boolean[] zArr2 = zArr;
                if (zArr2[1]) {
                    return;
                }
                zArr2[1] = true;
                try {
                    runnable2.run();
                } catch (Throwable thp5) {
                    Util.err("po_anim_end", thp5);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                boolean[] zArr2 = zArr;
                if (zArr2[0]) {
                    return;
                }
                zArr2[0] = true;
                try {
                    runnable.run();
                } catch (Throwable thp6) {
                    Util.err("po_anim_start", thp6);
                }
            }
        };
    }

    public static void poBlur(Object obj, double d, boolean z) {
        try {
            if (sdk() < 31) {
                return;
            }
            View view = (View) obj;
            int iHashCode = view.hashCode();
            int iIntValue = 0;
            int iMax = d <= 0.5d ? 0 : Math.max(1, (int) Math.rint(d / ((double) Util.dp(1.2d))));
            HashMap<Integer, Integer> map = PO_BLUR;
            Integer num = map.get(Integer.valueOf(iHashCode));
            if (num != null) {
                iIntValue = num.intValue();
            }
            if (iMax != iIntValue || (z && iMax == 0)) {
                if (iMax == 0) {
                    map.remove(Integer.valueOf(iHashCode));
                    view.setRenderEffect(null);
                    return;
                }
                if (map.size() > 64) {
                    map.clear();
                }
                map.put(Integer.valueOf(iHashCode), Integer.valueOf(iMax));
                HashMap<Integer, RenderEffect> map2 = RE_CACHE;
                RenderEffect renderEffectCreateBlurEffect = map2.get(Integer.valueOf(iMax));
                if (renderEffectCreateBlurEffect == null) {
                    float fDp = iMax * Util.dp(1.2d);
                    renderEffectCreateBlurEffect = RenderEffect.createBlurEffect(fDp, fDp, Shader.TileMode.CLAMP);
                    map2.put(Integer.valueOf(iMax), renderEffectCreateBlurEffect);
                }
                view.setRenderEffect(renderEffectCreateBlurEffect);
            }
        } catch (Throwable unused) {
        }
    }

    public static StateMap poChatInfoFor(Object obj) {
        return poChatInfoForRaw(obj);
    }

    public static StateMap poChatInfoForRaw(Object obj) {
        Object obj2;
        try {
            List list = (List) Reflect.call(Reflect.call(obj, "getParentLayout", new Object[0]), "getFragmentStack", new Object[0]);
            int iHashCode = obj.hashCode();
            int size = list.size() - 1;
            while (true) {
                if (size <= 0) {
                    obj2 = null;
                    break;
                }
                if (list.get(size).hashCode() == iHashCode) {
                    obj2 = list.get(size - 1);
                    break;
                }
                size--;
            }
            if (obj2 == null || !TextFit.isChatFragment(obj2) || Math.abs(((Number) Reflect.call(obj, "getDialogId", new Object[0])).longValue()) != Math.abs(((Number) Reflect.call(obj2, "getDialogId", new Object[0])).longValue())) {
                return null;
            }
            for (StateMap stateMap : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                Object obj3 = stateMap.get("parent");
                if (obj3 != null && obj3.hashCode() == obj2.hashCode() && !stateMap.b("preview") && stateMap.b("enabled") && stateMap.get("bar") != null && (!stateMap.info("cst").b("lone") || !isThreadChat(obj2))) {
                    return stateMap;
                }
            }
        } catch (Throwable thp7) {
            Util.err("po_chat_info", thp7);
        }
        return null;
    }

    public static double poDec(double d) {
        return HeaderMath.decelerate(d);
    }

    public static void poDone(StateMap stateMap) {
        try {
            if (stateMap.get("po") != null) {
                TitleBubble.poEnd(stateMap, ProfileTextTransition.profileOver(stateMap.info("cst").get("bar_key")));
            }
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable thp8) {
            Util.err("po_done", thp8);
        }
    }

    public static ValueAnimator poFindVa(Object obj, int i) {
        if (obj != null && i <= 4) {
            try {
                if (obj instanceof AnimatorSet) {
                    ArrayList<Animator> childAnimations = ((AnimatorSet) obj).getChildAnimations();
                    for (int i2 = 0; i2 < childAnimations.size(); i2++) {
                        ValueAnimator valueAnimatorPoFindVa = poFindVa(childAnimations.get(i2), i + 1);
                        if (valueAnimatorPoFindVa != null) {
                            return valueAnimatorPoFindVa;
                        }
                    }
                    return null;
                }
                if (obj instanceof ValueAnimator) {
                    return (ValueAnimator) obj;
                }
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    public static ValueAnimator.AnimatorUpdateListener poFracListener(final ValueAnimator valueAnimator, final F1 f1) {
        return new ValueAnimator.AnimatorUpdateListener() { // from class: com.itsrin.iosexp.chat.ProfileOpen.13
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                try {
                    f1.f(valueAnimator.getAnimatedFraction());
                } catch (Throwable thp9) {
                    Util.err("po_frac", thp9);
                }
            }
        };
    }

    public static void poGo(StateMap stateMap) {
        SpringAnim springAnimAnim = stateMap.anim("po");
        if (springAnimAnim == null) {
            return;
        }
        springAnimAnim.v = -0.06d;
        springAnimAnim.t = 1.0d;
        springAnimAnim.kick(-1.06d, 0.0d);
        stateMap.put("po_t0", Double.valueOf(Util.now()));
        try {
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable unused) {
        }
    }

    public static ArrayList<View> poHeaderViews(StateMap stateMap) {
        Object obj = stateMap.get("bar");
        ArrayList<View> arrayList = new ArrayList<>();
        arrayList.add((View) stateMap.get("cont"));
        try {
            Object objCall = Reflect.call(obj, "getBackButton", new Object[0]);
            if (objCall != null) {
                arrayList.add((View) objCall);
            }
        } catch (Throwable unused) {
        }
        try {
            Object obj2 = Reflect.get(obj, "menu");
            if (obj2 != null) {
                arrayList.add((View) obj2);
            }
        } catch (Throwable unused2) {
        }
        return arrayList;
    }

    public static void poLayer(List<View> list, boolean z) {
        for (View view : list) {
            try {
                int iHashCode = view.hashCode();
                if (z) {
                    int layerType = view.getLayerType();
                    if (layerType != 2) {
                        PO_LAYER.put(Integer.valueOf(iHashCode), Integer.valueOf(layerType));
                        view.setLayerType(2, null);
                    }
                } else {
                    Integer numRemove = PO_LAYER.remove(Integer.valueOf(iHashCode));
                    if (numRemove != null) {
                        view.setLayerType(numRemove.intValue(), null);
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static boolean poLinkProgress(Object obj, final StateMap stateMap) {
        try {
            ValueAnimator valueAnimatorPoFindVa = poFindVa(obj, 0);
            if (valueAnimatorPoFindVa == null) {
                return false;
            }
            final View view = (View) stateMap.get("bar");
            stateMap.put("ret_prog", Double.valueOf(0.0d));
            valueAnimatorPoFindVa.addUpdateListener(poFracListener(valueAnimatorPoFindVa, new F1() { // from class: com.itsrin.iosexp.chat.ProfileOpen.14
                @Override // com.itsrin.iosexp.chat.ProfileOpen.F1
                public void f(double d) {
                    stateMap.put("ret_prog", Double.valueOf(d));
                    if (!stateMap.b("pr_pulsed")) {
                        stateMap.put("pr_pulsed", Boolean.TRUE);
                        LiquidPress.pulse(stateMap);
                    }
                    try {
                        view.postInvalidateOnAnimation();
                    } catch (Throwable unused) {
                    }
                }
            }));
            return true;
        } catch (Throwable thp10) {
            Util.err("po_link", thp10);
            return false;
        }
    }

    public static ValueAnimator.AnimatorUpdateListener poListener(final F1 f1) {
        return new ValueAnimator.AnimatorUpdateListener() { // from class: com.itsrin.iosexp.chat.ProfileOpen.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                try {
                    f1.f(((Number) valueAnimator.getAnimatedValue()).doubleValue());
                } catch (Throwable thp11) {
                    Util.err("po_update", thp11);
                }
            }
        };
    }

    public static boolean poOn() {
        Object obj;
        try {
            if (PROF.b("off")) {
                return false;
            }
            synchronized (StateRegistry.CFG_RAW) {
                try {
                    obj = StateRegistry.CFG_RAW.get("ios_profile_open");
                } catch (Throwable thp12) {
                    throw thp12;
                }
            }
            if (obj == null) {
                return true;
            }
            return StateMap.truthy(obj);
        } catch (Throwable unused) {
            return false;
        }
    }

    /* JADX WARN: Type inference failed for: r14v0 */
    /* JADX WARN: Type inference failed for: r14v4 */
    public static Runnable[] poOpenSeq(final StateMap stateMap, Object obj) {
        ArrayList<View> arrayList;
        final StateMap stateMap2;
        Object obj2;
        View view;
        int[] iArr = PO_GEN;
        int i = 1;
        final int i2 = iArr[0] + 1;
        iArr[0] = i2;
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList<double[]> arrayList3 = new ArrayList();
        char c = 2;
        if (obj != null) {
            try {
                Object objCall = Reflect.call(obj, "getBackButton", new Object[0]);
                if (objCall != null) {
                    arrayList2.add((View) objCall);
                    arrayList3.add(new double[]{184.0d, 230.0d});
                }
                Object obj3 = Reflect.get(obj, "menu");
                if (obj3 != null) {
                    arrayList2.add((View) obj3);
                    arrayList3.add(new double[]{224.0d, 230.0d});
                }
            } catch (Throwable thp13) {
                Util.err("po_seq_prof", thp13);
            }
        }
        ArrayList<View> arrayList4 = new ArrayList<>();
        ArrayList<View> arrayList5 = new ArrayList<>();
        if (stateMap == null || stateMap.get("bar") == null || stateMap.get("cont") == null) {
            arrayList = arrayList5;
            stateMap2 = null;
            obj2 = null;
            view = null;
        } else {
            Object obj4 = stateMap.get("bar");
            Parts partsPoParts = poParts(stateMap);
            ArrayList<View> arrayList6 = partsPoParts.btn;
            ArrayList<View> arrayList7 = partsPoParts.texts;
            View view2 = partsPoParts.av;
            StateMap stateMap3 = partsPoParts.st;
            try {
                setSkip(obj4, false);
            } catch (Throwable unused) {
            }
            obj2 = obj4;
            stateMap2 = stateMap3;
            arrayList4 = arrayList6;
            arrayList = arrayList7;
            view = view2;
        }
        int i3 = 0;
        while (true) {
            if (i3 >= arrayList2.size()) {
                break;
            }
            int i4 = i;
            char c2 = c;
            try {
                poRevealState((View) arrayList2.get(i3), 0.0d, 9.0d);
            } catch (Throwable unused2) {
            }
            i3++;
            c = c2;
            i = i4;
        }
        final ArrayList arrayList8 = new ArrayList(arrayList2);
        arrayList8.addAll(arrayList4);
        poLayer(arrayList8, i != 0);
        ArrayList<Object> arrayListLongViews = stateMap2 != null ? ProfileTextTransition.longViews(stateMap2) : new ArrayList<>();
        if (stateMap2 != null) {
            MarqueeControl.marqFreeze(stateMap2);
        }
        final ArrayList arrayList9 = new ArrayList();
        if (!arrayListLongViews.isEmpty()) {
            holdProfileNames(arrayList9);
        }
        double dMax = (arrayList4.isEmpty() && arrayList.isEmpty()) ? 0.0d : 220.0d;
        for (double[] dArr : arrayList3) {
            dMax = Math.max(dMax, dArr[0] + dArr[i]);
        }
        final double dMax2 = Math.max(dMax, 1.0d);
        final boolean[] zArr = new boolean[i];
        zArr[0] = false;
        final ArrayList<View> arrayList10 = arrayList;
        final View view3 = view;
        final Object obj5 = obj2;
        final Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.5
            @Override // java.lang.Runnable
            public void run() {
                boolean[] zArr2 = zArr;
                if (zArr2[0]) {
                    return;
                }
                zArr2[0] = true;
                ProfileOpen.poRest(arrayList8);
                ProfileOpen.poAlpha1(ProfileOpen.plus(arrayList10, view3), stateMap2);
                ProfileOpen.releaseProfileNames(arrayList9);
                StateMap stateMap4 = stateMap;
                if (stateMap4 != null) {
                    MarqueeControl.marqRelease(stateMap4, false);
                }
                if (obj5 != null) {
                    try {
                        if (ProfileTextTransition.profileOver(stateMap.info("cst").get("bar_key"))) {
                            ProfileOpen.setSkip(obj5, true);
                        }
                    } catch (Throwable unused3) {
                    }
                }
            }
        };
        final ArrayList<View> arrayList11 = arrayList4;
        final ArrayList<View> arrayList12 = arrayList;
        final View view4 = view;
        final F1 f1 = new F1() { // from class: com.itsrin.iosexp.chat.ProfileOpen.6
            @Override // com.itsrin.iosexp.chat.ProfileOpen.F1
            public void f(double d) {
                double dPoSmooth;
                double dPoSmooth2;
                if (ProfileOpen.PO_GEN[0] != i2 || zArr[0]) {
                    return;
                }
                for (int i5 = 0; i5 < arrayList2.size(); i5++) {
                    double[] dArr2 = (double[]) arrayList3.get(i5);
                    ProfileOpen.poRevealState((View) arrayList2.get(i5), ProfileOpen.poP(d, dArr2[0], dArr2[1]), 9.0d);
                }
                double dPoAccdec = ProfileOpen.poAccdec(ProfileOpen.poP(d, 0.0d, 220.0d));
                Iterator it = arrayList11.iterator();
                while (it.hasNext()) {
                    ((View) it.next()).setAlpha((float) (1.0d - dPoAccdec));
                }
                Double dValueOf = null;
                try {
                    StateMap stateMap4 = stateMap;
                    if (stateMap4 != null && stateMap4.get("po") != null && stateMap.get("po_t0") != null) {
                        dValueOf = Double.valueOf(stateMap.anim("po").get());
                    }
                } catch (Throwable unused3) {
                }
                if (dValueOf == null) {
                    dPoSmooth = ProfileOpen.poDec(ProfileOpen.poP(d, 0.0d, 150.0d));
                    dPoSmooth2 = ProfileOpen.poAccdec(ProfileOpen.poP(d, 0.0d, 160.0d));
                } else {
                    dPoSmooth = TitleBubble.poSmooth(Math.max(0.0d, dValueOf.doubleValue()) / 0.22d);
                    dPoSmooth2 = TitleBubble.poSmooth(Math.max(0.0d, dValueOf.doubleValue()) / 0.3d);
                }
                Iterator it2 = arrayList12.iterator();
                while (it2.hasNext()) {
                    ((View) it2.next()).setAlpha((float) (1.0d - dPoSmooth));
                }
                View view5 = view4;
                if (view5 != null) {
                    view5.setAlpha((float) (1.0d - dPoSmooth2));
                }
                if (d >= dMax2 - 0.5d) {
                    runnable.run();
                }
            }
        };
        Runnable runnable2 = new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.7
            @Override // java.lang.Runnable
            public void run() {
                if (ProfileOpen.PO_GEN[0] != i2 || zArr[0]) {
                    return;
                }
                ProfileOpen.poRun(dMax2, f1);
            }
        };
        HeaderTouch.popLater(new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.8
            @Override // java.lang.Runnable
            public void run() {
                if (ProfileOpen.PO_GEN[0] == i2) {
                    runnable.run();
                }
            }
        }, 1500.0d);
        return new Runnable[]{runnable2, runnable};
    }

    public static double poP(double d, double d2, double d3) {
        return HeaderMath.window(d, d2, d3);
    }

    public static Parts poParts(StateMap stateMap) {
        Parts parts = new Parts();
        parts.st = stateMap.info("cst");
        ArrayList<View> arrayListPoHeaderViews = poHeaderViews(stateMap);
        for (int i = 1; i < arrayListPoHeaderViews.size(); i++) {
            parts.btn.add(arrayListPoHeaderViews.get(i));
        }
        Object obj = parts.st.get("title");
        if (obj != null) {
            parts.texts.add((View) obj);
        }
        Object obj2 = parts.st.get("subtitle");
        if (obj2 != null) {
            parts.texts.add((View) obj2);
        }
        parts.av = (View) parts.st.get("avatar");
        return parts;
    }

    public static void poRest(List<View> list) {
        for (View view : list) {
            try {
                view.setAlpha(1.0f);
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                view.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
                poBlur(view, 0.0d, true);
            } catch (Throwable unused) {
            }
        }
        poLayer(list, false);
    }

    public static Runnable[] poReturnSeq(final StateMap stateMap, Object obj, final List<View> list) {
        if (stateMap == null || stateMap.get("bar") == null || stateMap.get("cont") == null) {
            return new Runnable[]{null, null};
        }
        final Object obj2 = stateMap.get("bar");
        int[] iArr = PO_GEN;
        final int i = iArr[0] + 1;
        iArr[0] = i;
        Parts partsPoParts = poParts(stateMap);
        final ArrayList<View> arrayList = partsPoParts.btn;
        final ArrayList<View> arrayList2 = partsPoParts.texts;
        final View view = partsPoParts.av;
        final StateMap stateMap2 = partsPoParts.st;
        final ArrayList arrayList3 = new ArrayList();
        if (obj != null) {
            try {
                Object objCall = Reflect.call(obj, "getBackButton", new Object[0]);
                if (objCall != null) {
                    arrayList3.add((View) objCall);
                }
                Object obj3 = Reflect.get(obj, "menu");
                if (obj3 != null) {
                    arrayList3.add((View) obj3);
                }
            } catch (Throwable thp14) {
                Util.err("po_ret_prof", thp14);
            }
        }
        final double dMax = Math.max(Math.max(253.00000000000003d, 138.0d), 300.0d);
        final boolean[] zArr = {false};
        final Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.9
            @Override // java.lang.Runnable
            public void run() {
                boolean[] zArr2 = zArr;
                if (zArr2[0]) {
                    return;
                }
                zArr2[0] = true;
                stateMap.put("ret_hold", null);
                ProfileOpen.poRest(arrayList);
                ProfileOpen.poAlpha1(ProfileOpen.plus(arrayList2, view), stateMap2);
                MarqueeControl.marqRelease(stateMap, true);
                ProfileOpen.poLayer(arrayList3, false);
            }
        };
        final F1 f1 = new F1() { // from class: com.itsrin.iosexp.chat.ProfileOpen.10
            @Override // com.itsrin.iosexp.chat.ProfileOpen.F1
            public void f(double d) {
                if (ProfileOpen.PO_GEN[0] != i || zArr[0]) {
                    return;
                }
                double dPoDec = ProfileOpen.poDec(ProfileOpen.poP(d, 0.0d, 130.0d));
                Iterator it = arrayList3.iterator();
                while (it.hasNext()) {
                    try {
                        ((View) it.next()).setAlpha((float) Math.max(0.0d, 1.0d - dPoDec));
                    } catch (Throwable unused) {
                    }
                }
                List list2 = list;
                if (list2 != null && !list2.isEmpty()) {
                    double dPoDec2 = ProfileOpen.poDec(ProfileOpen.poP(d, 0.0d, 170.0d));
                    Iterator it2 = list.iterator();
                    while (it2.hasNext()) {
                        try {
                            ((View) it2.next()).setAlpha((float) Math.max(0.0d, 1.0d - dPoDec2));
                        } catch (Throwable unused2) {
                        }
                    }
                }
                Object obj4 = stateMap.get("ret_prog");
                double dPoDec3 = ProfileOpen.poDec(obj4 == null ? ProfileOpen.poP(d, 0.0d, 253.00000000000003d) : Math.min(1.0d, Math.max(0.0d, ((Number) obj4).doubleValue()) / 0.55d));
                Iterator it3 = arrayList2.iterator();
                while (it3.hasNext()) {
                    ((View) it3.next()).setAlpha((float) Math.min(1.0d, 1.4d * dPoDec3));
                }
                if (d >= dMax - 0.5d) {
                    runnable.run();
                }
            }
        };
        Runnable runnable2 = new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.11
            @Override // java.lang.Runnable
            public void run() {
                if (ProfileOpen.PO_GEN[0] != i || zArr[0]) {
                    return;
                }
                try {
                    ProfileOpen.setSkip(obj2, false);
                } catch (Throwable unused) {
                }
                Iterator it = arrayList2.iterator();
                while (it.hasNext()) {
                    ((View) it.next()).setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                }
                StateMap stateMap3 = stateMap2;
                if (stateMap3 != null) {
                    MarqueeControl.marqFreeze(stateMap3);
                }
                ProfileOpen.poLayer(arrayList3, true);
                ProfileOpen.poRun(dMax, f1);
            }
        };
        HeaderTouch.popLater(new Runnable() { // from class: com.itsrin.iosexp.chat.ProfileOpen.12
            @Override // java.lang.Runnable
            public void run() {
                if (ProfileOpen.PO_GEN[0] == i) {
                    runnable.run();
                }
            }
        }, 1500.0d);
        return new Runnable[]{runnable2, runnable};
    }

    public static void poRevealState(View view, double d, double d2) {
        double dPoDec = poDec(d);
        view.setAlpha((float) Math.min(1.0d, 1.6d * dPoDec));
        float f = (float) ((0.28d * dPoDec) + 0.72d);
        view.setScaleX(f);
        view.setScaleY(f);
        poBlur(view, ((double) Util.dp(d2)) * (1.0d - dPoDec), false);
    }

    public static ValueAnimator poRun(final double d, final F1 f1) {
        ValueAnimator valueAnimator = PO_VA[0];
        if (valueAnimator != null) {
            try {
                valueAnimator.cancel();
            } catch (Throwable unused) {
            }
        }
        final ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(EdgeBlur.EDGE_EXTRA_DP, 1.0f);
        valueAnimatorOfFloat.setDuration(Math.max(1, (int) (PO_TS[0] * d)));
        valueAnimatorOfFloat.setInterpolator(HeaderTouch.popInterp("LinearInterpolator", new Object[0]));
        valueAnimatorOfFloat.addUpdateListener(poListener(new F1() { // from class: com.itsrin.iosexp.chat.ProfileOpen.2
            @Override // com.itsrin.iosexp.chat.ProfileOpen.F1
            public void f(double d2) {
                f1.f(d2 * d);
            }
        }));
        valueAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.itsrin.iosexp.chat.ProfileOpen.3
            private void drop() {
                if (ProfileOpen.PO_VA[0] == valueAnimatorOfFloat) {
                    ProfileOpen.PO_VA[0] = null;
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                drop();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                drop();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }
        });
        PO_VA[0] = valueAnimatorOfFloat;
        valueAnimatorOfFloat.start();
        return valueAnimatorOfFloat;
    }

    public static boolean poStock(Object obj, Object obj2) {
        Object objCall;
        double[] dArr = PO_TS;
        dArr[0] = 1.0d;
        if (obj2 == null) {
            return false;
        }
        try {
            Object obj3 = Reflect.get(obj, "avatarImage");
            if (obj3 != null && (objCall = Reflect.call(Reflect.call(obj3, "getImageReceiver", new Object[0]), "hasNotThumb", new Object[0])) != null && !StateMap.truthy(objCall)) {
                int duration = (int) ((AnimatorSet) obj2).getDuration();
                if (duration <= 0) {
                    duration = 180;
                }
                dArr[0] = Math.max(0.2d, Math.min(1.0d, ((double) duration) / 460.0d));
                return true;
            }
            return false;
        } catch (Throwable thp15) {
            Util.err("po_stock", thp15);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void releaseProfileNames(ArrayList<Object[]> arrayList) {
        Iterator<Object[]> it = arrayList.iterator();
        while (it.hasNext()) {
            try {
                View view = (View) it.next()[0];
                if (view.getVisibility() == 4) {
                    view.setVisibility(0);
                }
            } catch (Throwable unused) {
            }
        }
        arrayList.clear();
    }

    public static int sdk() {
        int[] iArr = SDK;
        if (iArr[0] == -1) {
            try {
                iArr[0] = Build.VERSION.SDK_INT;
            } catch (Throwable unused) {
                SDK[0] = 0;
            }
        }
        return SDK[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setSkip(Object obj, boolean z) {
        Reflect.call(obj, "setSkipDrawChild", Boolean.valueOf(z));
    }
}
