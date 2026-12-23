package com.itsrin.iosexp.core;

import com.itsrin.iosexp.utils.Reflect;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Hooks {
    private static final HookScopes<XC_MethodHook.Unhook> HOOKS = new HookScopes<>();
    private static final HookScopes.Remover<XC_MethodHook.Unhook> UNHOOK = new HookScopes.Remover<XC_MethodHook.Unhook>() { // from class: com.itsrin.iosexp.core.Hooks.1
        @Override // com.itsrin.iosexp.core.HookScopes.Remover
        public void remove(XC_MethodHook.Unhook unhook) {
            unhook.unhook();
        }
    };

    private Hooks() {
    }

    public static synchronized int all(String str, String str2, XC_MethodHook xC_MethodHook) {
        try {
            Class<?> cls = Reflect.cls(str);
            if (cls == null) {
                Compat.missing("class " + str + " (hook " + str2 + ")");
                return 0;
            }
            try {
                Set<XC_MethodHook.Unhook> setHookAll = Scan.hookAll(cls, str2, xC_MethodHook);
                if (setHookAll != null && !setHookAll.isEmpty()) {
                    Iterator<XC_MethodHook.Unhook> it = setHookAll.iterator();
                    while (it.hasNext()) {
                        HOOKS.add(it.next());
                    }
                    return setHookAll.size();
                }
                Compat.missing(str.substring(str.lastIndexOf(46) + 1) + "." + str2 + " (hook)");
                return 0;
            } catch (Throwable thp1) {
                Log.w("hook failed: " + str + "." + str2, thp1);
                return 0;
            }
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static synchronized int allCtors(String str, XC_MethodHook xC_MethodHook) {
        try {
            Class<?> cls = Reflect.cls(str);
            if (cls == null) {
                Compat.missing("class " + str + " (constructor hook)");
                return 0;
            }
            try {
                Set setHookAllConstructors = XposedBridge.hookAllConstructors(cls, xC_MethodHook);
                if (setHookAllConstructors != null && !setHookAllConstructors.isEmpty()) {
                    Iterator it = setHookAllConstructors.iterator();
                    while (it.hasNext()) {
                        HOOKS.add((XC_MethodHook.Unhook) it.next());
                    }
                    return setHookAllConstructors.size();
                }
                return 0;
            } catch (Throwable thp2) {
                Log.w("ctor hook failed: " + str, thp2);
                return 0;
            }
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static HookScopes.Scope<XC_MethodHook.Unhook> begin() {
        return HOOKS.begin();
    }

    public static void end(HookScopes.Scope<XC_MethodHook.Unhook> scope) {
        HOOKS.end(scope);
    }

    public static int pending() {
        return HOOKS.size();
    }

    public static HookScopes.Result removeAll() {
        return HOOKS.removeAll(UNHOOK);
    }

    public static HookScopes.Result rollback(HookScopes.Scope<XC_MethodHook.Unhook> scope) {
        return HOOKS.rollback(scope, UNHOOK);
    }

    public static void track(XC_MethodHook.Unhook unhook) {
        HOOKS.add(unhook);
    }

    public static void untrack(Object obj) {
        if (obj instanceof XC_MethodHook.Unhook) {
            HOOKS.untrack((XC_MethodHook.Unhook) obj);
        }
    }
}
