package com.itsrin.iosexp.core;

import java.util.Map;
/* loaded from: /tmp/opencode/ios_experience.dex */
public final class CfgParser {
    private CfgParser() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v1, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r4v3, types: [java.lang.Object] */
    /* JADX WARN: Type inference failed for: r4v4, types: [java.lang.Integer] */
    /* JADX WARN: Type inference failed for: r8v0, types: [java.util.Map<java.lang.String, java.lang.Object>, java.util.Map] */
    public static int apply(String str, Map<String, Object> map) {
        String[] split;
        if (str == null || map == null) {
            return 0;
        }
        int i = 0;
        for (String str2 : str.split(";")) {
            int indexOf = str2.indexOf(61);
            if (indexOf > 0) {
                String trim = str2.substring(0, indexOf).trim();
                Object substring = str2.substring(indexOf + 1);
                try {
                    substring = Integer.valueOf(Integer.parseInt(String.valueOf(substring).trim()));
                } catch (Exception unused) {
                }
                map.put(trim, substring);
                i++;
            }
        }
        return i;
    }
}
