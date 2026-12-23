package com.itsrin.iosexp.core;

import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.chat.ChatHooks;
import com.itsrin.iosexp.chat.GiftButton;
import com.itsrin.iosexp.chat.HeaderLayoutHooks;
import com.itsrin.iosexp.chat.TextFit;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class LiveRefresh {
    private static final Handler H = Util.ui();

    private LiveRefresh() {
    }

    public static void apply() {
        try {
            for (Object obj : fragments()) {
                try {
                    if (TextFit.isChatFragment(obj)) {
                        ChatHooks.ChatActivityCreateViewHook.setupChat(obj);
                        GiftButton.refresh(obj);
                        Object obj2 = Reflect.get(obj, "avatarContainer");
                        if (obj2 != null) {
                            HeaderLayoutHooks.CtorHook.setupContainer(obj2);
                        }
                        Object obj3 = Reflect.get(obj, "actionBar");
                        if (obj2 instanceof View) {
                            ((View) obj2).requestLayout();
                            ((View) obj2).invalidate();
                        }
                        if (obj3 instanceof View) {
                            ((View) obj3).requestLayout();
                            ((View) obj3).invalidate();
                        }
                    }
                } catch (Throwable thp1) {
                    Util.err("live_chat", thp1);
                }
            }
            LiquidGlass.resync();
        } catch (Throwable th2) {
            Util.err("live", th2);
        }
    }

    public static void clear() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<Object> dialogsFragments() {
        ArrayList arrayList = new ArrayList();
        try {
            for (Object obj : fragments()) {
                String simpleName = obj.getClass().getSimpleName();
                if ("MainTabsActivity".equals(simpleName)) {
                    obj = Reflect.get(obj, "dialogsActivity");
                } else if (!"DialogsActivity".equals(simpleName)) {
                    obj = null;
                }
                if (obj != null && !arrayList.contains(obj)) {
                    arrayList.add(obj);
                }
            }
        } catch (Throwable thp2) {
            Util.err("live_dialogs", thp2);
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<Object> fragments() {
        ArrayList arrayList = new ArrayList();
        try {
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0]);
            if (objCallStatic == null) {
                return arrayList;
            }
            Object objCall = Reflect.call(objCallStatic, "getParentLayout", new Object[0]);
            Object obj = objCall != null ? Reflect.get(objCall, "fragmentsStack") : null;
            if (obj instanceof List) {
                arrayList.addAll((List) obj);
            }
            if (!arrayList.contains(objCallStatic)) {
                arrayList.add(objCallStatic);
            }
        } catch (Throwable thp3) {
            Util.err("live_frags", thp3);
        }
        return arrayList;
    }

    public static void invalidateAll() {
        final int iCurrent = Lifecycle.current();
        H.post(new Runnable() { // from class: com.itsrin.iosexp.core.LiveRefresh.3
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(iCurrent)) {
                    try {
                        for (Object obj : LiveRefresh.fragments()) {
                            try {
                                Object obj2 = Reflect.get(obj, "fragmentView");
                                if (obj2 instanceof View) {
                                    ((View) obj2).invalidate();
                                }
                                Object obj3 = Reflect.get(obj, "actionBar");
                                if (obj3 instanceof View) {
                                    ((View) obj3).invalidate();
                                }
                            } catch (Throwable thp4) {
                                Util.err("live_invalidate", thp4);
                            }
                        }
                        Iterator it = LiveRefresh.dialogsFragments().iterator();
                        while (it.hasNext()) {
                            LiveRefresh.invalidateTree(it.next());
                        }
                    } catch (Throwable th2) {
                        Util.err("live_invalidate_all", th2);
                    }
                }
            }
        });
    }

    public static void invalidateBars() {
        try {
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0]);
            Object obj = objCallStatic != null ? Reflect.get(objCallStatic, "actionBar") : null;
            if (obj instanceof View) {
                ((View) obj).postInvalidateOnAnimation();
            }
        } catch (Throwable thp5) {
            Util.err("live_bars", thp5);
        }
    }

    public static void invalidateScreen() {
        try {
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0]);
            if (objCallStatic == null) {
                return;
            }
            Object obj = Reflect.get(objCallStatic, "actionBar");
            if (obj instanceof View) {
                ((View) obj).postInvalidateOnAnimation();
            }
            Object obj2 = Reflect.get(objCallStatic, "fragmentView");
            if (obj2 instanceof View) {
                ((View) obj2).postInvalidateOnAnimation();
            }
            if (TextFit.isChatFragment(objCallStatic)) {
                Object obj3 = Reflect.get(objCallStatic, "chatListView");
                if (obj3 instanceof View) {
                    ((View) obj3).postInvalidateOnAnimation();
                }
            }
        } catch (Throwable thp6) {
            Util.err("live_screen", thp6);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void invalidateTree(Object obj) {
        try {
            Object obj2 = Reflect.get(obj, "actionBar");
            if (obj2 instanceof View) {
                ((View) obj2).invalidate();
            }
            Object obj3 = Reflect.get(obj, "fragmentView");
            if (obj3 instanceof View) {
                walk((View) obj3, 0);
            }
        } catch (Throwable thp7) {
            Util.err("live_dlg_tree", thp7);
        }
    }

    public static void refresh() {
        final int iCurrent = Lifecycle.current();
        Handler handler = H;
        handler.post(new Runnable() { // from class: com.itsrin.iosexp.core.LiveRefresh.1
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(iCurrent)) {
                    LiveRefresh.apply();
                }
            }
        });
        handler.postDelayed(new Runnable() { // from class: com.itsrin.iosexp.core.LiveRefresh.2
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(iCurrent)) {
                    LiveRefresh.apply();
                }
            }
        }, 700L);
    }

    private static void walk(View view, int i) {
        view.invalidate();
        if (i >= 4 || !(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        if (viewGroup.getClass().getSimpleName().contains("RecyclerView")) {
            return;
        }
        int iMin = Math.min(viewGroup.getChildCount(), 40);
        for (int i2 = 0; i2 < iMin; i2++) {
            walk(viewGroup.getChildAt(i2), i + 1);
        }
    }
}
