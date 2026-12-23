package com.itsrin.iosexp.core;

import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import com.itsrin.iosexp.chat.BackChip;
import com.itsrin.iosexp.chat.HeaderAvatar;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GlassKeeper {
    private static final HashMap<Class<?>, Method[]> BLUR_INV;
    private static final BurstBook<View> BURSTS;
    private static final WeakHashMap<View, Integer> KB;
    private static final Runnable REFRESH;
    private static final Coalesce SETTLE_PASSES;
    public static final Coalesce.Poster UI_POSTER;
    private static volatile int epoch;
    private static volatile int gen;
    private static int[] ids;
    public static boolean inDraw;
    private static long notifAt;
    private static long panelAt;
    private static long pokeAt;
    private static long settleAt;
    private static final Handler H = Util.ui();
    private static final WeakHashMap<Object, WeakReference<View>> REG = new WeakHashMap<>();

    private static final class Cb implements Drawable.Callback {
        public final Drawable.Callback orig;
        public final WeakReference<View> view;

        public Cb(Drawable.Callback callback, View view) {
            this.orig = callback;
            this.view = new WeakReference<>(view);
        }

        @Override // android.graphics.drawable.Drawable.Callback
        public void invalidateDrawable(Drawable drawable) {
            View view;
            Drawable.Callback callback = this.orig;
            if (callback != null) {
                try {
                    callback.invalidateDrawable(drawable);
                } catch (Throwable unused) {
                }
            }
            if (GlassKeeper.inDraw || (view = this.view.get()) == null) {
                return;
            }
            view.postInvalidateOnAnimation();
        }

        @Override // android.graphics.drawable.Drawable.Callback
        public void scheduleDrawable(Drawable drawable, Runnable runnable, long j) {
            Drawable.Callback callback = this.orig;
            if (callback != null) {
                callback.scheduleDrawable(drawable, runnable, j);
            }
        }

        @Override // android.graphics.drawable.Drawable.Callback
        public void unscheduleDrawable(Drawable drawable, Runnable runnable) {
            Drawable.Callback callback = this.orig;
            if (callback != null) {
                callback.unscheduleDrawable(drawable, runnable);
            }
        }
    }

    private static final class KbHook extends XC_MethodHook {
        public KbHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.thisObject instanceof View) {
                    View view = (View) methodHookParam.thisObject;
                    Object obj = Reflect.get(view, "keyboardHeight");
                    if (obj instanceof Number) {
                        int iIntValue = ((Number) obj).intValue();
                        Integer num = (Integer) GlassKeeper.KB.put(view, Integer.valueOf(iIntValue));
                        if (num != null && num.intValue() != iIntValue) {
                            GlassKeeper.burst(view, 900L);
                        }
                    }
                }
            } catch (Throwable thp1) {
                Util.err("keep_kb", thp1);
            }
        }
    }

    private static final class NotifHook extends XC_MethodHook {
        public NotifHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args == null || methodHookParam.args.length == 0) {
                    return;
                }
                boolean z = false;
                if (methodHookParam.args[0] instanceof Integer) {
                    int iIntValue = ((Integer) methodHookParam.args[0]).intValue();
                    for (int i : GlassKeeper.ids()) {
                        if (i == iIntValue) {
                            z = true;
                            break;
                        }
                    }
                    if (z) {
                        long jUptimeMillis = SystemClock.uptimeMillis();
                        if (jUptimeMillis - GlassKeeper.notifAt < 300) {
                            return;
                        }
                        long unused = GlassKeeper.notifAt = jUptimeMillis;
                        BackChip.unreadDirty();
                        GlassKeeper.poke(0L);
                    }
                }
            } catch (Throwable thp2) {
                Util.err("keep_notif", thp2);
            }
        }
    }

    private static final class PreviewHook extends XC_MethodHook {
        public PreviewHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (methodHookParam.args != null && methodHookParam.args.length != 0 && (methodHookParam.args[0] instanceof Boolean)) {
                    boolean zBooleanValue = ((Boolean) methodHookParam.args[0]).booleanValue();
                    for (StateMap stateMap : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                        try {
                            if (stateMap.get("parent") == methodHookParam.thisObject && stateMap.b("preview") != zBooleanValue) {
                                stateMap.put("preview", Boolean.valueOf(zBooleanValue));
                                View view = (View) stateMap.get("cont");
                                if (!zBooleanValue && view != null) {
                                    view.setTranslationX((float) CapsuleClamp.afterLeave(view.getTranslationX(), stateMap.d("pv_tx", 0.0d)));
                                    stateMap.put("pv_tx", Double.valueOf(0.0d));
                                    StateMap stateMapContState = HeaderAvatar.contState(view);
                                    stateMapContState.put("sig", null);
                                    stateMapContState.put("live", null);
                                    view.requestLayout();
                                    Object obj = stateMap.get("bar");
                                    if (obj instanceof View) {
                                        ((View) obj).postInvalidateOnAnimation();
                                    }
                                }
                            }
                        } catch (Throwable thp3) {
                            Util.err("keep_preview_one", thp3);
                        }
                    }
                }
            } catch (Throwable th2) {
                Util.err("keep_preview", th2);
            }
        }
    }

    private static final class SettleHook extends XC_MethodHook {
        public SettleHook() {
            super(50);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                GlassKeeper.settle();
            } catch (Throwable thp4) {
                Util.err("keep_settle", thp4);
            }
        }
    }

    static {
        Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.core.GlassKeeper.2
            @Override // java.lang.Runnable
            public void run() {
                GlassKeeper.refresh();
            }
        };
        REFRESH = runnable;
        Coalesce.Poster poster = new Coalesce.Poster() { // from class: com.itsrin.iosexp.core.GlassKeeper.3
            @Override // com.itsrin.iosexp.core.Coalesce.Poster
            public void post(Runnable runnable2, long j) {
                if (j <= 0) {
                    GlassKeeper.H.post(runnable2);
                } else {
                    GlassKeeper.H.postDelayed(runnable2, j);
                }
            }

            @Override // com.itsrin.iosexp.core.Coalesce.Poster
            public void remove(Runnable runnable2) {
                GlassKeeper.H.removeCallbacks(runnable2);
            }
        };
        UI_POSTER = poster;
        SETTLE_PASSES = new Coalesce(poster, runnable, 150, 500);
        KB = new WeakHashMap<>();
        BLUR_INV = new HashMap<>();
        BURSTS = new BurstBook<>();
    }

    private GlassKeeper() {
    }

    private static Method[] blurInvalidators(Class<?> cls) {
        Method[] methodArr = BLUR_INV.get(cls);
        if (methodArr != null) {
            return methodArr;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Class<?> superclass = cls;
        while (true) {
            if (superclass == null || superclass == View.class || superclass == Object.class) {
                break;
            }
            try {
                for (Method method : superclass.getDeclaredMethods()) {
                    if (method.getParameterTypes().length == 0 && !Modifier.isStatic(method.getModifiers())) {
                        String lowerCase = method.getName().toLowerCase(Locale.ROOT);
                        if (lowerCase.contains("invalidate") && lowerCase.contains("blur")) {
                            method.getName();
                            try {
                                method.setAccessible(true);
                                arrayList2.add(method);
                                if (lowerCase.contains("blur3")) {
                                    arrayList.add(method);
                                }
                            } catch (Throwable unused) {
                            }
                        }
                    }
                }
            } catch (Throwable unused2) {
            }
            superclass = superclass.getSuperclass();
        }
        if (arrayList.isEmpty()) {
            arrayList.addAll(arrayList2);
        }
        Method[] methodArr2 = (Method[]) arrayList.toArray(new Method[0]);
        BLUR_INV.put(cls, methodArr2);
        return methodArr2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void burst(final View view, long j) {
        final long[] jArrBegin = BURSTS.begin(view, SystemClock.uptimeMillis() + j);
        if (jArrBegin == null) {
            return;
        }
        final int i = gen;
        view.postOnAnimation(new Runnable() { // from class: com.itsrin.iosexp.core.GlassKeeper.4
            @Override // java.lang.Runnable
            public void run() {
                if (i == GlassKeeper.gen && view.isAttachedToWindow() && SystemClock.uptimeMillis() <= jArrBegin[0]) {
                    GlassKeeper.frame(view);
                    view.postOnAnimation(this);
                    return;
                }
                GlassKeeper.BURSTS.finish(view);
                if (i == GlassKeeper.gen && view.isAttachedToWindow()) {
                    GlassKeeper.frame(view);
                }
            }
        });
    }

    public static void clear() {
        ArrayList arrayList = new ArrayList();
        WeakHashMap<Object, WeakReference<View>> weakHashMap = REG;
        synchronized (weakHashMap) {
            try {
                arrayList.addAll(weakHashMap.keySet());
                weakHashMap.clear();
            } catch (Throwable thp5) {
                throw thp5;
            }
        }
        for (Object obj : arrayList) {
            try {
                if ((obj instanceof Drawable) && (((Drawable) obj).getCallback() instanceof Cb)) {
                    ((Drawable) obj).setCallback(((Cb) ((Drawable) obj).getCallback()).orig);
                }
            } catch (Throwable unused) {
            }
        }
        gen++;
        SETTLE_PASSES.cancel();
        H.removeCallbacks(REFRESH);
        KB.clear();
        BLUR_INV.clear();
        BURSTS.clear();
    }

    public static int epoch() {
        return epoch;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void frame(View view) {
        try {
            for (Method method : blurInvalidators(view.getClass())) {
                try {
                    method.invoke(view, new Object[0]);
                } catch (Throwable unused) {
                }
            }
            refresh();
        } catch (Throwable thp6) {
            Util.err("keep_frame", thp6);
        }
    }

    public static int[] ids() {
        Object obj = null;
        int[] iArr = ids;
        if (iArr != null) {
            return iArr;
        }
        ArrayList arrayList = new ArrayList();
        Class<?> cls = Reflect.cls("org.telegram.messenger.NotificationCenter");
        String[] strArr = {"updateInterfaces", "dialogsNeedReload", "dialogsUnreadCounterChanged", "notificationsSettingsUpdated"};
        for (int i = 0; i < 4; i++) {
            String str = strArr[i];
            if (cls != null) {
                try {
                    obj = Reflect.getStatic(cls, str);
                } catch (Throwable unused) {
                }
            } else {
                obj = null;
            }
            if (obj instanceof Number) {
                arrayList.add(Integer.valueOf(((Number) obj).intValue()));
            }
        }
        int size = arrayList.size();
        int[] iArr2 = new int[size];
        for (int i2 = 0; i2 < size; i2++) {
            iArr2[i2] = ((Integer) arrayList.get(i2)).intValue();
        }
        ids = iArr2;
        return iArr2;
    }

    public static int install() {
        int iAll = Hooks.all("org.telegram.ui.ActionBar.BaseFragment", "onTransitionAnimationEnd", new SettleHook()) + 0 + Hooks.all("org.telegram.ui.ActionBar.BaseFragment", "onResume", new SettleHook()) + Hooks.all("org.telegram.ui.ActionBar.BaseFragment", "onBecomeFullyVisible", new SettleHook()) + Hooks.all("org.telegram.ui.LaunchActivity", "onResume", new SettleHook()) + Hooks.all("org.telegram.ui.ActionBar.BaseFragment", "setInPreviewMode", new PreviewHook()) + Hooks.all("org.telegram.ui.ChatActivity", "didReceivedNotification", new NotifHook());
        int iAll2 = Hooks.all("org.telegram.ui.Components.SizeNotifierFrameLayout", "notifyHeightChanged", new KbHook());
        if (iAll2 == 0) {
            iAll2 = Hooks.all("org.telegram.ui.Components.SizeNotifierFrameLayout", "onLayout", new KbHook());
        }
        return iAll + iAll2;
    }

    public static void later(View view, long j) {
        if (view == null) {
            return;
        }
        final WeakReference weakReference = new WeakReference(view);
        final int i = gen;
        H.postDelayed(new Runnable() { // from class: com.itsrin.iosexp.core.GlassKeeper.1
            @Override // java.lang.Runnable
            public void run() {
                View view2;
                if (i == GlassKeeper.gen && (view2 = (View) weakReference.get()) != null && view2.isAttachedToWindow()) {
                    view2.postInvalidateOnAnimation();
                }
            }
        }, j);
    }

    public static void panel(View view) {
        View rootView;
        try {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (jUptimeMillis - panelAt < 120) {
                return;
            }
            panelAt = jUptimeMillis;
            int i = 0;
            Object parent = view;
            while (true) {
                if (i >= 40 || !(parent instanceof View)) {
                    rootView = null;
                    break;
                } else if (blurInvalidators(parent.getClass()).length > 0) {
                    rootView = (View) parent;
                    break;
                } else {
                    i++;
                    parent = ((View) parent).getParent();
                }
            }
            if (rootView == null) {
                rootView = view.getRootView();
            }
            WeakHashMap<Object, WeakReference<View>> weakHashMap = REG;
            synchronized (weakHashMap) {
                try {
                    weakHashMap.size();
                } catch (Throwable thp7) {
                    throw thp7;
                }
            }
            burst(rootView, 900L);
        } catch (Throwable th2) {
            Util.err("keep_panel", th2);
        }
    }

    public static void poke(long j) {
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - pokeAt < 120) {
            return;
        }
        pokeAt = jUptimeMillis;
        final int i = gen;
        H.postDelayed(new Runnable() { // from class: com.itsrin.iosexp.core.GlassKeeper.5
            @Override // java.lang.Runnable
            public void run() {
                if (i == GlassKeeper.gen) {
                    LiveRefresh.invalidateBars();
                }
            }
        }, j);
    }

    public static void refresh() {
        try {
            ArrayList arrayList = new ArrayList();
            WeakHashMap<Object, WeakReference<View>> weakHashMap = REG;
            synchronized (weakHashMap) {
                try {
                    arrayList.addAll(weakHashMap.keySet());
                } catch (Throwable thp8) {
                    throw thp8;
                }
            }
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                try {
                    Reflect.call(it.next(), "invalidateDisplayList", new Object[0]);
                } catch (Throwable unused) {
                }
            }
            LiveRefresh.invalidateScreen();
        } catch (Throwable th2) {
            Util.err("keep_refresh", th2);
        }
    }

    public static void settle() {
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - settleAt < 200) {
            return;
        }
        settleAt = jUptimeMillis;
        touch();
        REFRESH.run();
        SETTLE_PASSES.fire();
    }

    public static void touch() {
        epoch++;
    }

    public static void watch(StateMap stateMap, Object obj, View view) {
        if (obj == null || view == null) {
            return;
        }
        try {
            WeakHashMap<Object, WeakReference<View>> weakHashMap = REG;
            synchronized (weakHashMap) {
                try {
                    weakHashMap.put(obj, new WeakReference<>(view));
                } catch (Throwable thp9) {
                    throw thp9;
                }
            }
            if (obj instanceof Drawable) {
                Drawable drawable = (Drawable) obj;
                Drawable.Callback callback = drawable.getCallback();
                if (callback instanceof Cb) {
                    return;
                }
                Cb cb = new Cb(callback, view);
                stateMap.put("keep_cb", cb);
                drawable.setCallback(cb);
            }
        } catch (Throwable th2) {
            Util.err("keep_watch", th2);
        }
    }
}
