package com.itsrin.iosexp.core;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import org.json.JSONObject;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Strings {
    private static volatile Map<String, String> table = new HashMap();

    private Strings() {
    }

    public static String category(String str, int i) {
        int iAbs = Math.abs(i);
        if ("ru".equals(str)) {
            int i2 = iAbs % 10;
            int i3 = iAbs % 100;
            if (i2 != 1 || i3 == 11) {
                return (i2 < 2 || i2 > 4 || (i3 >= 12 && i3 <= 14)) ? "many" : "few";
            }
            return "one";
        }
        if (!"ar".equals(str)) {
            return iAbs == 1 ? "one" : "other";
        }
        if (iAbs == 1) {
            return "one";
        }
        if (iAbs == 2) {
            return "two";
        }
        int i4 = iAbs % 100;
        if (i4 < 3 || i4 > 10) {
            return i4 >= 11 ? "many" : "other";
        }
        return "few";
    }

    public static void clear() {
        table = new HashMap();
    }

    public static String count(String str, String str2, int i) {
        try {
            return String.format(Locale.ROOT, get(str, str2), Integer.valueOf(i));
        } catch (RuntimeException unused) {
            return String.format(Locale.ROOT, str2, Integer.valueOf(i));
        }
    }

    public static String get(String str, String str2) {
        String str3 = table.get(str);
        return (str3 == null || str3.length() <= 0) ? str2 : str3;
    }

    public static int load(String str) {
        try {
            JSONObject jSONObject = new JSONObject(str);
            HashMap map = new HashMap();
            Iterator<String> itKeys = jSONObject.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                Object objOpt = jSONObject.opt(next);
                if (objOpt instanceof String) {
                    map.put(next, (String) objOpt);
                }
            }
            table = map;
            return map.size();
        } catch (Throwable thp1) {
            Log.w("strings load", thp1);
            return -1;
        }
    }

    public static String plural(String str, String str2, String str3, int i) {
        String strCategory = category(get("engine.plural_rule", "en"), i);
        String str4 = table.get(str + "." + strCategory);
        if (str4 == null || str4.length() == 0) {
            str4 = table.get(str + ".other");
        }
        if (i != 1) {
            str2 = str3;
        }
        if (str4 == null || str4.length() == 0) {
            str4 = str2;
        }
        try {
            return String.format(Locale.ROOT, str4, Integer.valueOf(i));
        } catch (RuntimeException unused) {
            return String.format(Locale.ROOT, str2, Integer.valueOf(i));
        }
    }

    public static void put(String str, String str2) {
        HashMap map = new HashMap(table);
        map.put(str, str2);
        table = map;
    }
}
