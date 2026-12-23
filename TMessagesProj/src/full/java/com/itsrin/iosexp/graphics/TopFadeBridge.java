package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.view.View;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.utils.Reflect;
import java.lang.reflect.Method;
import java.util.List;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TopFadeBridge {
    private static volatile boolean active;
    private static boolean failed;
    private static TopFade instance;
    private static volatile Runnable pending;

    private TopFadeBridge() {
    }

    public static void applyRefresh() {
        Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0]);
        if (objCallStatic == null) {
            return;
        }
        Class<?> cls = Reflect.cls("org.telegram.ui.ChatActivity");
        try {
            Object objCall = Reflect.call(objCallStatic, "getParentLayout", new Object[0]);
            Object objCall2 = objCall == null ? null : Reflect.call(objCall, "getFragmentStack", new Object[0]);
            if (objCall2 instanceof List) {
                for (Object obj : (List) objCall2) {
                    if (obj != null && cls.isInstance(obj)) {
                        refreshChat(obj);
                    }
                }
            }
        } catch (Throwable unused) {
        }
        if (cls.isInstance(objCallStatic)) {
            refreshChat(objCallStatic);
        }
    }

    private static synchronized void cancelPending() {
        try {
            Runnable runnable = pending;
            pending = null;
            if (runnable == null) {
                return;
            }
            try {
                Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "cancelRunOnUIThread", runnable);
            } catch (Throwable thp1) {
                Log.w("iOS fade cancel failed", thp1);
            }
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static synchronized void init(Context context) {
        try {
            synchronized (TopFadeBridge.class) {
                try {
                    unload();
                    active = true;
                    try {
                        TopFade topFade = new TopFade();
                        topFade.onLoad(context, new Object());
                        instance = topFade;
                    } catch (Throwable thp2) {
                        instance = null;
                        failed = true;
                        Log.w("iOS fade start failed", thp2);
                    }
                    refresh();
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        } catch (Throwable th3) {
            throw th3;
        }
    }

    static boolean isLive(Runnable runnable) {
        return active && pending == runnable;
    }

    public static synchronized void refresh() {
        try {
            if (active) {
                cancelPending();
                try {
                    Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.graphics.TopFadeBridge.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (TopFadeBridge.isLive(this)) {
                                try {
                                    TopFadeBridge.applyRefresh();
                                } catch (Throwable thp3) {
                                    Log.w("iOS fade refresh failed", thp3);
                                }
                            }
                        }
                    };
                    pending = runnable;
                    Class<?> cls = Reflect.cls(HeaderLayout.AU_NAME);
                    Reflect.callStatic(cls, "runOnUIThread", runnable);
                    Reflect.callStatic(cls, "runOnUIThread", runnable, 700L);
                    Reflect.callStatic(cls, "runOnUIThread", runnable, 2000L);
                } catch (Throwable thp4) {
                    Log.w("iOS fade refresh failed", thp4);
                }
            }
        } catch (Throwable th2) {
            throw th2;
        }
    }

    private static void refreshChat(Object obj) {
        if (active) {
            try {
                Object obj2 = Reflect.get(obj, "chatActivityFadeView");
                Object obj3 = Reflect.get(obj, "actionBar");
                if (!(obj2 instanceof View) || obj3 == null) {
                    return;
                }
                Class<?> cls = Reflect.cls("com.exteragram.messenger.utils.ui.ChatHeaderUiHelper");
                Object objCallStatic = Reflect.callStatic(cls, "getChatFadeColorKey", new Object[0]);
                Object[] objArr = new Object[1];
                objArr[0] = Integer.valueOf(objCallStatic instanceof Number ? ((Number) objCallStatic).intValue() : 0);
                Object objCall = Reflect.call(obj, "getThemedColor", objArr);
                int iIntValue = objCall instanceof Number ? ((Number) objCall).intValue() : 0;
                Method method = Reflect.method(cls, "setupChatTopFade", 4);
                if (method == null) {
                    return;
                }
                method.setAccessible(true);
                method.invoke(null, obj2, obj3, Integer.valueOf(iIntValue), 0);
            } catch (Throwable thp5) {
                Log.w("iOS fade refresh chat failed", thp5);
            }
        }
    }

    public static synchronized void sync(Context context, boolean z) {
        try {
            if (!z) {
                failed = false;
                if (instance != null) {
                    unload();
                }
            } else if (instance == null && !failed && context != null) {
                init(context);
            }
        } catch (Throwable thp6) {
            throw thp6;
        }
    }

    public static synchronized void unload() {
        try {
            synchronized (TopFadeBridge.class) {
                try {
                    active = false;
                    cancelPending();
                    TopFade topFade = instance;
                    instance = null;
                    if (topFade == null) {
                        return;
                    }
                    try {
                        topFade.onUnload();
                    } catch (Throwable thp7) {
                        Log.w("iOS fade unload failed", thp7);
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        } catch (Throwable th3) {
            throw th3;
        }
    }
}
