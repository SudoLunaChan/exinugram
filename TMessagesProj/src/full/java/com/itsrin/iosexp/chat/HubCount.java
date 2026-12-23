package com.itsrin.iosexp.chat;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.utils.Reflect;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HubCount {
    private static final Map<String, WeakReference<View>> CELLS = new LinkedHashMap();
    private static volatile Set<String> titles = Collections.emptySet();

    public static final class Capture extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (HubCount.titles.isEmpty()) {
                    return;
                }
                HubCount.capture(methodHookParam.thisObject);
            } catch (Throwable unused) {
            }
        }
    }

    private HubCount() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void capture(Object obj) {
        View view;
        String strTitleOf;
        if ((obj instanceof View) && (strTitleOf = titleOf((view = (View) obj))) != null && titles.contains(strTitleOf)) {
            Map<String, WeakReference<View>> map = CELLS;
            synchronized (map) {
                try {
                    map.put(strTitleOf, new WeakReference<>(view));
                } catch (Throwable thp1) {
                    throw thp1;
                }
            }
        }
    }

    public static void clear() {
        Map<String, WeakReference<View>> map = CELLS;
        synchronized (map) {
            try {
                map.clear();
            } catch (Throwable thp2) {
                throw thp2;
            }
        }
        titles = Collections.emptySet();
    }

    public static int install() {
        String[] strArr = {"setText", "setTextAndValue", "setTextAndValueAndIcon", "setSubtitle"};
        int iAll = 0;
        for (int i = 0; i < 4; i++) {
            iAll += Hooks.all("org.telegram.ui.Cells.TextCell", strArr[i], new Capture());
        }
        return iAll;
    }

    private static String titleOf(View view) {
        try {
            Object obj = Reflect.get(view, "textView");
            Object objCall = obj == null ? null : Reflect.call(obj, "getText", new Object[0]);
            if (objCall == null) {
                return null;
            }
            return objCall.toString();
        } catch (Throwable unused) {
            return null;
        }
    }

    public static void titles(String[] strArr) {
        HashSet hashSet = new HashSet();
        for (int i = 0; i < strArr.length; i++) {
            String str = strArr[i];
            if (str != null && str.length() > 0) {
                hashSet.add(strArr[i]);
            }
        }
        titles = hashSet;
    }

    public static boolean update(final String str, final String str2) {
        final View view;
        Map<String, WeakReference<View>> map = CELLS;
        synchronized (map) {
            try {
                WeakReference<View> weakReference = map.get(str);
                view = weakReference != null ? weakReference.get() : null;
            } catch (Throwable thp3) {
                throw thp3;
            }
        }
        if (view == null) {
            return false;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return write(view, str, str2);
        }
        try {
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.itsrin.iosexp.chat.HubCount.1
                @Override // java.lang.Runnable
                public void run() {
                    HubCount.write(view, str, str2);
                }
            });
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean write(View view, String str, String str2) {
        boolean z = false;
        String strTitleOf = titleOf(view);
        if (strTitleOf == null || !strTitleOf.equals(str)) {
            return false;
        }
        boolean z2 = true;
        try {
            if (Reflect.has(view, "setSubtitle", 1)) {
                Reflect.call(view, "setSubtitle", str2);
                z = true;
            } else {
                z = false;
            }
        } catch (Throwable unused) {
        }
        if (!z) {
            try {
                Object obj = Reflect.get(view, "subtitleView");
                if (obj != null) {
                    Reflect.call(obj, "setText", str2);
                    Reflect.call(obj, "setVisibility", 0);
                } else {
                    z2 = z;
                }
                z = z2;
            } catch (Throwable unused2) {
            }
        }
        if (z) {
            try {
                view.requestLayout();
                view.invalidate();
            } catch (Throwable unused3) {
            }
        }
        return z;
    }
}
