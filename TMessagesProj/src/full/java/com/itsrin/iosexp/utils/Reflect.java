package com.itsrin.iosexp.utils;

import com.itsrin.iosexp.core.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Reflect {
    private static final int MAX_ARGC = 8;
    private static final int MAX_SIGS = 24;
    private static final Method MISS_M;
    private static ClassLoader cl;
    private static final Object MISSING = new Object();
    private static final ConcurrentHashMap<String, Object> CLASSES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, Object>> FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, Method[]>> BY_ARGC = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, Sig[]>> CALLS = new ConcurrentHashMap<>();

    private static final class Sig {
        public final boolean conv;
        public volatile boolean logged;
        public final Method m;
        public final Class<?>[] pt;
        public final boolean stat;
        public final Class<?>[] types;

        public Sig(Method method, Class<?>[] clsArr, boolean z, Object[] objArr) {
            Class<?>[] parameterTypes;
            this.m = method;
            this.types = clsArr;
            this.stat = z;
            boolean z2 = false;
            if (method != null) {
                parameterTypes = method.getParameterTypes();
                boolean z3 = false;
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> clsBox = Reflect.box(parameterTypes[i]);
                    Object obj = objArr[i];
                    if ((obj instanceof Number) && clsBox != obj.getClass() && Number.class.isAssignableFrom(clsBox)) {
                        z3 = true;
                    }
                }
                z2 = z3;
            } else {
                parameterTypes = null;
            }
            this.pt = parameterTypes;
            this.conv = z2;
        }

        public boolean matches(Object[] objArr, boolean z) {
            if (this.stat != z || this.types.length != objArr.length) {
                return false;
            }
            for (int i = 0; i < objArr.length; i++) {
                Class<?> cls = this.types[i];
                Object obj = objArr[i];
                if (obj == null) {
                    if (cls != null) {
                        return false;
                    }
                } else if (cls != obj.getClass()) {
                    return false;
                }
            }
            return true;
        }
    }

    static {
        Method method;
        try {
            method = Object.class.getMethod("hashCode", new Class[0]);
        } catch (Throwable unused) {
            method = null;
        }
        MISS_M = method;
    }

    private Reflect() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Class<?> box(Class<?> cls) {
        if (!cls.isPrimitive()) {
            return cls;
        }
        if (cls == Integer.TYPE) {
            return Integer.class;
        }
        if (cls == Float.TYPE) {
            return Float.class;
        }
        if (cls == Double.TYPE) {
            return Double.class;
        }
        if (cls == Long.TYPE) {
            return Long.class;
        }
        if (cls == Boolean.TYPE) {
            return Boolean.class;
        }
        if (cls == Short.TYPE) {
            return Short.class;
        }
        if (cls == Byte.TYPE) {
            return Byte.class;
        }
        return cls == Character.TYPE ? Character.class : cls;
    }

    public static Object call(Object obj, String str, Object... objArr) {
        if (obj == null) {
            return null;
        }
        Class<?> cls = obj.getClass();
        Sig sig = sig(cls, str, objArr, false);
        if (sig.m != null) {
            try {
                return invoke(sig, obj, objArr);
            } catch (Throwable thp1) {
                Log.w("call " + str, thp1);
                return null;
            }
        }
        if (!sig.logged) {
            sig.logged = true;
            Log.once("nomethod " + cls.getName() + "." + str + "/" + objArr.length);
        }
        return null;
    }

    public static Object callStatic(Class<?> cls, String str, Object... objArr) {
        if (cls == null) {
            return null;
        }
        Sig sig = sig(cls, str, objArr, true);
        if (sig.m != null) {
            try {
                return invoke(sig, null, objArr);
            } catch (Throwable thp2) {
                Log.w("callStatic " + str, thp2);
                return null;
            }
        }
        if (!sig.logged) {
            sig.logged = true;
            Log.once("nostatic " + cls.getName() + "." + str + "/" + objArr.length);
        }
        return null;
    }

    public static Class<?> cls(String str) {
        Object cls = CLASSES.get(str);
        if (cls == null) {
            try {
                cls = Class.forName(str, false, cl);
            } catch (Throwable unused) {
                cls = MISSING;
            }
            CLASSES.put(str, cls);
        }
        if (cls == MISSING) {
            return null;
        }
        return (Class) cls;
    }

    private static Object convert(Class<?> cls, Object obj) {
        Class<?> clsBox = box(cls);
        if ((obj instanceof Number) && clsBox != obj.getClass() && Number.class.isAssignableFrom(clsBox)) {
            Number number = (Number) obj;
            if (clsBox == Long.class) {
                return Long.valueOf(number.longValue());
            }
            if (clsBox == Float.class) {
                return Float.valueOf(number.floatValue());
            }
            if (clsBox == Double.class) {
                return Double.valueOf(number.doubleValue());
            }
            if (clsBox == Integer.class) {
                return Integer.valueOf(number.intValue());
            }
            if (clsBox == Short.class) {
                return Short.valueOf(number.shortValue());
            }
            if (clsBox == Byte.class) {
                return Byte.valueOf(number.byteValue());
            }
        }
        return obj;
    }

    public static Field field(Class<?> cls, String str) {
        if (cls == null) {
            return null;
        }
        ConcurrentHashMap concurrentHashMapLevel = level(FIELDS, cls);
        Object obj = concurrentHashMapLevel.get(str);
        if (obj == null) {
            obj = MISSING;
            while (cls != null && cls != Object.class) {
                try {
                    Field declaredField = cls.getDeclaredField(str);
                    declaredField.setAccessible(true);
                    obj = declaredField;
                    break;
                } catch (Throwable unused) {
                    cls = cls.getSuperclass();
                }
            }
            concurrentHashMapLevel.put(str, obj);
        }
        if (obj == MISSING) {
            return null;
        }
        return (Field) obj;
    }

    public static Object get(Object obj, String str) {
        Field field;
        if (obj == null || (field = field(obj.getClass(), str)) == null) {
            return null;
        }
        try {
            return field.get(obj);
        } catch (Throwable thp3) {
            Log.w("get " + str, thp3);
            return null;
        }
    }

    public static Object getStatic(Class<?> cls, String str) {
        Field field = field(cls, str);
        if (field == null) {
            return null;
        }
        try {
            return field.get(null);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static boolean has(Object obj, String str, int i) {
        return (obj == null || method(obj.getClass(), str, i) == null) ? false : true;
    }

    public static void init(ClassLoader classLoader) {
        cl = classLoader;
        CLASSES.clear();
        FIELDS.clear();
        BY_ARGC.clear();
        CALLS.clear();
    }

    private static Object invoke(Sig sig, Object obj, Object[] objArr) throws Throwable {
        if (sig.conv) {
            Object[] objArr2 = new Object[objArr.length];
            for (int i = 0; i < objArr.length; i++) {
                objArr2[i] = convert(sig.pt[i], objArr[i]);
            }
            objArr = objArr2;
        }
        try {
            return sig.m.invoke(obj, objArr);
        } catch (InvocationTargetException e) {
            if (e.getCause() != null) {
                throw e.getCause();
            }
            throw e;
        }
    }

    private static <V> ConcurrentHashMap<String, V> level(ConcurrentHashMap<Class<?>, ConcurrentHashMap<String, V>> concurrentHashMap, Class<?> cls) {
        ConcurrentHashMap<String, V> concurrentHashMap2 = concurrentHashMap.get(cls);
        if (concurrentHashMap2 != null) {
            return concurrentHashMap2;
        }
        ConcurrentHashMap<String, V> concurrentHashMap3 = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, V> concurrentHashMapPutIfAbsent = concurrentHashMap.putIfAbsent(cls, concurrentHashMap3);
        return concurrentHashMapPutIfAbsent != null ? concurrentHashMapPutIfAbsent : concurrentHashMap3;
    }

    public static Method method(Class<?> cls, String str, int i) {
        if (cls == null) {
            return null;
        }
        if (i < 0 || i >= 8) {
            return methodSlow(cls, str, i);
        }
        ConcurrentHashMap concurrentHashMapLevel = level(BY_ARGC, cls);
        Method[] methodArr = (Method[]) concurrentHashMapLevel.get(str);
        if (methodArr == null) {
            methodArr = new Method[16];
            concurrentHashMapLevel.put(str, methodArr);
        }
        int i2 = i + 8;
        if (methodArr[i2] != null) {
            return methodArr[i];
        }
        Method methodMethodSlow = methodSlow(cls, str, i);
        methodArr[i] = methodMethodSlow;
        methodArr[i2] = methodMethodSlow != null ? methodMethodSlow : MISS_M;
        return methodMethodSlow;
    }

    private static Method methodSlow(Class<?> cls, String str, int i) {
        while (cls != null) {
            for (Method method : cls.getDeclaredMethods()) {
                if (method.getName().equals(str) && method.getParameterTypes().length == i) {
                    method.setAccessible(true);
                    return method;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    public static Object newObj(Class<?> cls, Object... objArr) {
        boolean z;
        if (cls == null) {
            return null;
        }
        try {
            for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == objArr.length) {
                    int i = 0;
                    while (true) {
                        if (i >= parameterTypes.length) {
                            z = true;
                            break;
                        }
                        if (score(parameterTypes[i], objArr[i]) == 0) {
                            z = false;
                            break;
                        }
                        i++;
                    }
                    if (z) {
                        constructor.setAccessible(true);
                        Object[] objArr2 = new Object[objArr.length];
                        for (int i2 = 0; i2 < objArr.length; i2++) {
                            objArr2[i2] = convert(parameterTypes[i2], objArr[i2]);
                        }
                        return constructor.newInstance(objArr2);
                    }
                }
            }
        } catch (Throwable thp4) {
            Log.w("newObj " + cls.getName(), thp4);
        }
        return null;
    }

    private static int numRank(Class<?> cls) {
        if (cls == Byte.class) {
            return 1;
        }
        if (cls == Short.class) {
            return 2;
        }
        if (cls == Integer.class) {
            return 3;
        }
        if (cls == Long.class) {
            return 4;
        }
        if (cls == Float.class) {
            return 5;
        }
        return cls == Double.class ? 6 : 0;
    }

    public static Object pf(Object obj, String str) {
        return get(obj, str);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x004c  */
    private static Method resolveSlow(Class<?> cls, String str, Object[] objArr, boolean z) {
        HashSet hashSet;
        HashSet hashSet2;
        boolean z2;
        HashSet hashSet3 = new HashSet();
        ArrayDeque arrayDeque = new ArrayDeque();
        for (Class<?> superclass = cls; superclass != null; superclass = superclass.getSuperclass()) {
            arrayDeque.add(superclass);
        }
        Method method = null;
        int i = -1;
        while (!arrayDeque.isEmpty()) {
            Class cls2 = (Class) arrayDeque.poll();
            if (hashSet3.add(cls2)) {
                try {
                    Method[] declaredMethods = cls2.getDeclaredMethods();
                    int length = declaredMethods.length;
                    int i2 = 0;
                    while (i2 < length) {
                        Method method2 = declaredMethods[i2];
                        if (method2.getName().equals(str) && Modifier.isStatic(method2.getModifiers()) == z) {
                            Class<?>[] parameterTypes = method2.getParameterTypes();
                            if (parameterTypes.length != objArr.length) {
                                hashSet2 = hashSet3;
                            } else {
                                int i3 = 0;
                                int i4 = 0;
                                while (true) {
                                    if (i3 >= parameterTypes.length) {
                                        hashSet2 = hashSet3;
                                        z2 = true;
                                        break;
                                    }
                                    hashSet2 = hashSet3;
                                    int iScore = score(parameterTypes[i3], objArr[i3]);
                                    if (iScore == 0) {
                                        z2 = false;
                                        break;
                                    }
                                    i4 += iScore;
                                    i3++;
                                    hashSet3 = hashSet2;
                                }
                                if (z2 && i4 > i) {
                                    method = method2;
                                    i = i4;
                                }
                            }
                        } else {
                            hashSet2 = hashSet3;
                        }
                        i2++;
                        hashSet3 = hashSet2;
                    }
                    hashSet = hashSet3;
                    for (Class<?> cls3 : cls2.getInterfaces()) {
                        arrayDeque.add(cls3);
                    }
                } catch (Throwable unused) {
                    hashSet = hashSet3;
                }
            } else {
                hashSet = hashSet3;
            }
            hashSet3 = hashSet;
        }
        if (method != null) {
            method.setAccessible(true);
        }
        return method;
    }

    private static int score(Class<?> cls, Object obj) {
        if (obj == null) {
            return !cls.isPrimitive() ? 1 : 0;
        }
        Class<?> clsBox = box(cls);
        Class<?> cls2 = obj.getClass();
        if (clsBox.isAssignableFrom(cls2)) {
            return clsBox == cls2 ? 4 : 3;
        }
        if (!(obj instanceof Number) || !Number.class.isAssignableFrom(clsBox)) {
            return 0;
        }
        int iNumRank = numRank(cls2);
        return (iNumRank <= 0 || numRank(clsBox) < iNumRank) ? 0 : 2;
    }

    public static boolean set(Object obj, String str, Object obj2) {
        Field field;
        if (obj == null || (field = field(obj.getClass(), str)) == null) {
            return false;
        }
        try {
            field.set(obj, obj2);
            return true;
        } catch (Throwable thp5) {
            Log.w("set " + str, thp5);
            return false;
        }
    }

    private static Sig sig(Class<?> cls, String str, Object[] objArr, boolean z) {
        ConcurrentHashMap concurrentHashMapLevel = level(CALLS, cls);
        Sig[] sigArr = (Sig[]) concurrentHashMapLevel.get(str);
        if (sigArr != null) {
            for (int i = 0; i < sigArr.length; i++) {
                if (sigArr[i].matches(objArr, z)) {
                    return sigArr[i];
                }
            }
        }
        Method methodResolveSlow = resolveSlow(cls, str, objArr, z);
        Class[] clsArr = new Class[objArr.length];
        for (int i2 = 0; i2 < objArr.length; i2++) {
            Object obj = objArr[i2];
            clsArr[i2] = obj == null ? null : obj.getClass();
        }
        Sig sig = new Sig(methodResolveSlow, clsArr, z, objArr);
        synchronized (Reflect.class) {
            try {
                Sig[] sigArr2 = (Sig[]) concurrentHashMapLevel.get(str);
                int length = sigArr2 == null ? 0 : sigArr2.length;
                if (length < 24) {
                    Sig[] sigArr3 = new Sig[length + 1];
                    if (length > 0) {
                        System.arraycopy(sigArr2, 0, sigArr3, 0, length);
                    }
                    sigArr3[length] = sig;
                    concurrentHashMapLevel.put(str, sigArr3);
                }
            } catch (Throwable thp6) {
                throw thp6;
            }
        }
        return sig;
    }
}
