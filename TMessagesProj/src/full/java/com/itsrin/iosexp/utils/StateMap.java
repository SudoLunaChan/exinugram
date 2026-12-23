package com.itsrin.iosexp.utils;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class StateMap extends HashMap<String, Object> {
    public static boolean truthy(Object obj) {
        if (obj == null) {
            return false;
        }
        if (obj instanceof Boolean) {
            return ((Boolean) obj).booleanValue();
        }
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue() != 0.0d;
        }
        if (obj instanceof CharSequence) {
            return ((CharSequence) obj).length() > 0;
        }
        if (obj instanceof Collection) {
            return !((Collection) obj).isEmpty();
        }
        if (obj instanceof Map) {
            return !((Map) obj).isEmpty();
        }
        return true;
    }

    public SpringAnim anim(String str) {
        Object obj = get(str);
        if (obj instanceof SpringAnim) {
            return (SpringAnim) obj;
        }
        return null;
    }

    public boolean b(String str) {
        return truthy(get(str));
    }

    public boolean b(String str, boolean z) {
        Object obj = get(str);
        return obj == null ? z : truthy(obj);
    }

    public double d(String str, double d) {
        Object obj = get(str);
        return obj instanceof Number ? ((Number) obj).doubleValue() : d;
    }

    public float f(String str, float f) {
        Object obj = get(str);
        return obj instanceof Number ? ((Number) obj).floatValue() : f;
    }

    public boolean has(String str) {
        return get(str) != null;
    }

    public int i(String str, int i) {
        Object obj = get(str);
        return obj instanceof Number ? ((Number) obj).intValue() : i;
    }

    public StateMap info(String str) {
        Object obj = get(str);
        if (obj instanceof StateMap) {
            return (StateMap) obj;
        }
        return null;
    }

    public long l(String str, long j) {
        Object obj = get(str);
        return obj instanceof Number ? ((Number) obj).longValue() : j;
    }

    public Object o(String str) {
        return get(str);
    }

    public String s(String str) {
        Object obj = get(str);
        if (obj == null) {
            return null;
        }
        return obj.toString();
    }

    public StateMap set(String str, Object obj) {
        put(str, obj);
        return this;
    }
}
