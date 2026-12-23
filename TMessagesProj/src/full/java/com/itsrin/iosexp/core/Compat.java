package com.itsrin.iosexp.core;

import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.Reflect;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Compat {
    private static final Map<String, Integer> FEATURES = new LinkedHashMap();
    private static final Set<String> MISSING = new LinkedHashSet();
    private static final Set<String> OPTIONAL = new LinkedHashSet();
    private static final String[][] LABELS = {new String[]{"Glass", "liquid glass hook (Android 13+)"}, new String[]{"BarDraw", "header bar drawing"}, new String[]{"Layout", "chat header layout (avatar, title, capsule)"}, new String[]{"Touch", "header touch handling"}, new String[]{"Menu", "header menu glass"}, new String[]{"Search", "chat search bar"}, new String[]{"ProfileOpen", "profile opening"}, new String[]{"ChatHooks", "chat screen hooks (top panel, create/destroy)"}, new String[]{"DlgHeader", "chat list header"}, new String[]{"DlgBar", "chat list buttons"}, new String[]{"DlgSearch", "chat list search"}, new String[]{"DlgSel", "chat list selection mode"}, new String[]{"Fade", "title fade"}, new String[]{"Perf", "frame measuring"}, new String[]{"AllBack", "back arrow"}, new String[]{"PanelDots", "topics panel dots"}, new String[]{"BotKeys", "bot keyboard glass"}, new String[]{"TabLens", "tab bar lens"}, new String[]{"Keep", "glass keeper"}, new String[]{"TopFade", "chat top fade"}};
    private static final Object[][] PROBES = {new Object[]{"org.telegram.ui.Stories.DialogStoriesCell", new String[]{"telegramLogoView", "emojiStatusView"}, Boolean.FALSE}, new Object[]{"org.telegram.ui.Components.ChatAvatarContainer", new String[]{"communityItem", "timeItem", "starBgItem", "starFgItem"}, Boolean.FALSE}, new Object[]{HeaderLayout.AB_NAME, new String[]{"setupGlass", "setGlassOnlyBack", "setTitleCentered"}, Boolean.FALSE}, new Object[]{"org.telegram.ui.DialogsActivity", new String[]{"pinItem", "muteItem", "deleteItem", "actionModeCloseView", "selectedDialogsCountTextView"}, Boolean.FALSE}, new Object[]{"org.telegram.ui.Components.glass.GlassTabView", new String[]{"colorSelected", "colorSelectedText"}, Boolean.FALSE}, new Object[]{LiquidGlass.CLASS, new String[]{"width", "effect", "update"}, Boolean.FALSE}, new Object[]{LiquidGlass.CLASS, new String[]{"resolutionX"}, Boolean.TRUE}, new Object[]{"org.telegram.ui.ActionBar.SimpleTextView", new String[]{"setScrolling", "setFadeWidth"}, Boolean.TRUE}, new Object[]{"org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable", new String[]{"setIntensity"}, Boolean.FALSE}, new Object[]{"com.exteragram.messenger.utils.ui.ChatHeaderUiHelper", new String[]{"setupChatTopFade"}, Boolean.FALSE}, new Object[]{"org.telegram.ui.ActionBar.SimpleActionBar", new String[]{"computeMenuPill", "getBackButton"}, Boolean.TRUE}, new Object[]{"org.telegram.ui.MainTabsLayout", new String[]{"setTabSelected", "checkLongMove", "isInLongPress", "tabsWithIgnoreClick"}, Boolean.TRUE}, new Object[]{"org.telegram.ui.ActionBar.ActionBarLayout", new String[]{"isInPreviewMode"}, Boolean.FALSE}, new Object[]{"org.telegram.messenger.NotificationCenter", new String[]{"updateInterfaces", "dialogsNeedReload", "dialogsUnreadCounterChanged", "notificationsSettingsUpdated"}, Boolean.FALSE}};

    private Compat() {
    }

    public static synchronized void clear() {
        try {
            FEATURES.clear();
            MISSING.clear();
            OPTIONAL.clear();
        } catch (Throwable thp1) {
            throw thp1;
        }
    }

    private static boolean declares(Class<?> cls, String str) {
        while (true) {
            if (cls == null || cls == Object.class) {
                break;
            }
            try {
                for (Field field : cls.getDeclaredFields()) {
                    if (field.getName().equals(str)) {
                        return true;
                    }
                }
                for (Method method : cls.getDeclaredMethods()) {
                    if (method.getName().equals(str)) {
                        return true;
                    }
                }
                cls = cls.getSuperclass();
            } catch (Throwable unused) {
                return true;
            }
        }
        return false;
    }

    public static synchronized void feature(String str, int i) {
        try {
            FEATURES.put(str, Integer.valueOf(i));
        } catch (Throwable thp2) {
            throw thp2;
        }
    }

    private static String label(String str) {
        for (String[] strArr : LABELS) {
            if (strArr[0].equals(str)) {
                return strArr[1];
            }
        }
        return str;
    }

    public static synchronized String line() {
        StringBuilder sb;
        try {
            int iIntValue = 0;
            int i = 0;
            for (Integer num : FEATURES.values()) {
                iIntValue += num.intValue();
                if (num.intValue() > 0) {
                    i++;
                }
            }
            sb = new StringBuilder(96);
            sb.append("hooks ");
            sb.append(iIntValue);
            sb.append(", ");
            sb.append(i);
            sb.append('/');
            sb.append(FEATURES.size());
            sb.append(" features");
            Set<String> set = MISSING;
            if (!set.isEmpty()) {
                sb.append(", ");
                sb.append(set.size());
                sb.append(" missing");
            }
            Set<String> set2 = OPTIONAL;
            if (!set2.isEmpty()) {
                sb.append(", ");
                sb.append(set2.size());
                sb.append(" optional not in this client");
            }
        } catch (Throwable thp3) {
            throw thp3;
        }
        return sb.toString();
    }

    public static synchronized void missing(String str) {
        if (str != null) {
            try {
                Set<String> set = MISSING;
                if (set.size() < 200) {
                    set.add(str);
                }
            } catch (Throwable thp4) {
                throw thp4;
            }
        }
    }

    private static synchronized void note(boolean z, String str) {
        try {
            (z ? OPTIONAL : MISSING).add(str);
        } catch (Throwable thp5) {
            throw thp5;
        }
    }

    public static void probe(String str, String[] strArr, boolean z) {
        Class<?> cls;
        try {
            cls = Reflect.cls(str);
        } catch (Throwable unused) {
            cls = null;
        }
        if (cls == null) {
            note(z, "class " + str);
            return;
        }
        String strSubstring = str.substring(str.lastIndexOf(46) + 1);
        for (String str2 : strArr) {
            if (!declares(cls, str2)) {
                note(z, strSubstring + "." + str2);
            }
        }
    }

    public static void runProbes() {
        for (Object[] objArr : PROBES) {
            try {
                probe((String) objArr[0], (String[]) objArr[1], ((Boolean) objArr[2]).booleanValue());
            } catch (Throwable unused) {
            }
        }
    }
}
