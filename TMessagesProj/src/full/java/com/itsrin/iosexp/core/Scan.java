package com.itsrin.iosexp.core;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Scan {
    private static final HashMap<Class<?>, Method[]> CACHE = new HashMap<>();

    private Scan() {
    }

    public static synchronized void clear() {
        try {
            synchronized (Scan.class) {
                try {
                    CACHE.clear();
                } catch (Throwable thp1) {
                    throw thp1;
                }
            }
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static synchronized Method[] get(Class<?> cls) {
        Method[] declaredMethods;
        try {
            synchronized (Scan.class) {
                try {
                    HashMap<Class<?>, Method[]> map = CACHE;
                    declaredMethods = map.get(cls);
                    if (declaredMethods == null) {
                        declaredMethods = cls.getDeclaredMethods();
                        map.put(cls, declaredMethods);
                    }
                } catch (Throwable thp2) {
                    throw thp2;
                }
            }
            return declaredMethods;
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static Set<XC_MethodHook.Unhook> hookAll(Class<?> cls, String str, XC_MethodHook xC_MethodHook) {
        HashSet hashSet = new HashSet();
        for (Method method : get(cls)) {
            if (method.getName().equals(str)) {
                hashSet.add(XposedBridge.hookMethod(method, xC_MethodHook));
            }
        }
        return hashSet;
    }
}
