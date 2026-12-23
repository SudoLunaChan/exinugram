package com.itsrin.iosexp.core;

import android.content.Context;
import android.os.Build;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.itsrin.iosexp.chat.BackArrow;
import com.itsrin.iosexp.chat.BackChip;
import com.itsrin.iosexp.chat.BotKeys;
import com.itsrin.iosexp.chat.ChatHooks;
import com.itsrin.iosexp.chat.ChatSearch;
import com.itsrin.iosexp.chat.GiftButton;
import com.itsrin.iosexp.chat.HeaderBarDraw;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.chat.HeaderMenu;
import com.itsrin.iosexp.chat.HeaderTouch;
import com.itsrin.iosexp.chat.HubCount;
import com.itsrin.iosexp.chat.Jelly;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.chat.PanelDots;
import com.itsrin.iosexp.chat.ProfileOpen;
import com.itsrin.iosexp.dialogs.DialogsBar;
import com.itsrin.iosexp.dialogs.DialogsForward;
import com.itsrin.iosexp.dialogs.DialogsHeader;
import com.itsrin.iosexp.dialogs.DialogsSearch;
import com.itsrin.iosexp.dialogs.DialogsSelection;
import com.itsrin.iosexp.graphics.ChoiceMenu;
import com.itsrin.iosexp.graphics.Collapse;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.graphics.GlassPreview;
import com.itsrin.iosexp.graphics.GlassSlider;
import com.itsrin.iosexp.graphics.GlassSwitch;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.graphics.MarqueeFade;
import com.itsrin.iosexp.graphics.ResetButton;
import com.itsrin.iosexp.graphics.TabBarLens;
import com.itsrin.iosexp.graphics.TopFadeBridge;
import com.itsrin.iosexp.ui.FrontPage;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.Callable;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Bridge {
    static final int MAX_UI_TRIES = 3;
    private static final long UNLOAD_WAIT_MS = 2000;
    private static Context appContext = null;
    private static boolean glassHooked = false;
    private static boolean groupsOn = false;
    private static int hooks = 0;
    private static volatile boolean loaded = false;
    private static volatile String previewErr = null;
    private static volatile boolean teardownIncomplete = false;
    private static int uiTries = 0;
    private static volatile boolean unloadPending = false;
    private static volatile String unloadStatus = "not loaded";

    /* JADX INFO: renamed from: com.itsrin.iosexp.core.Bridge$47, reason: invalid class name */
    static /* synthetic */ class AnonymousClass47 {
        static final /* synthetic */ int[] $SwitchMap$com$itsrin$iosexp$core$UiTx$Result;

        static {
            int[] iArr = new int[UiTx.Result.values().length];
            $SwitchMap$com$itsrin$iosexp$core$UiTx$Result = iArr;
            try {
                iArr[UiTx.Result.COMPLETED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$itsrin$iosexp$core$UiTx$Result[UiTx.Result.COMPLETED_WITH_ERROR.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$itsrin$iosexp$core$UiTx$Result[UiTx.Result.POST_FAILED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private Bridge() {
    }

    public static boolean active() {
        return loaded;
    }

    private static void applyCfg(String str) {
        synchronized (StateRegistry.CFG_RAW) {
            try {
                CfgParser.apply(str, StateRegistry.CFG_RAW);
            } catch (Throwable thp1) {
                throw thp1;
            }
        }
        StateMap stateMapLoadCfg = StateRegistry.loadCfg();
        GlassPill.GLARE[0] = Math.max(0, Math.min(4, stateMapLoadCfg.i("glare", 0)));
        GlassPill.LIQUID[0] = Math.max(0, Math.min(3, stateMapLoadCfg.i("liquid", 0)));
        LiquidPress.LQ_CFG.put("on", Boolean.valueOf(stateMapLoadCfg.b("press_on", true)));
        LiquidGlass.enabled = stateMapLoadCfg.b("ios_glass", true);
        boolean zApplyGlassVars = applyGlassVars(stateMapLoadCfg);
        boolean zWanted = FramePerf.wanted();
        boolean pref = QualityTier.setPref(stateMapLoadCfg.i("perf_quality", 0));
        if (zWanted != FramePerf.wanted()) {
            FramePerf.sync();
        }
        if ((pref || zApplyGlassVars) && glassHooked) {
            LiquidGlass.resync();
            LiveRefresh.invalidateAll();
        }
        GlassKeeper.touch();
        if (!stateMapLoadCfg.b("ios_tab_lens", true)) {
            TabBarLens.off();
        }
        TopFadeBridge.sync(appContext, stateMapLoadCfg.b("ios_fade", true));
        StateRegistry.cfgVersion++;
    }

    private static boolean applyGlassVars(StateMap stateMap) {
        float fMax = Math.max(0.2f, Math.min(2.5f, stateMap.i("glass_refract", 100) / 100.0f));
        float fMax2 = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.5f, stateMap.i("glass_optics", 100) / 100.0f));
        float fMax3 = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, stateMap.i("glass_tint", 30) / 100.0f));
        float fMax4 = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(2.0f, stateMap.i("glass_rim", 100) / 100.0f));
        float fMax5 = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.5f, stateMap.i("glass_vibrance", 100) / 100.0f));
        float fMax6 = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, stateMap.i("glass_blur", 0) / 100.0f));
        int iMax = Math.max(0, Math.min(4, stateMap.i("glass_light", 0)));
        int iMax2 = Math.max(0, Math.min(2, stateMap.i("glass_fringe", 0)));
        boolean z = (LiquidGlass.rimK == fMax4 && LiquidGlass.vibK == fMax5 && LiquidGlass.lightIdx == iMax && LiquidGlass.fringe == iMax2 && LiquidGlass.blurK == fMax6 && LiquidGlass.strength == fMax && LiquidGlass.optics == fMax2 && LiquidGlass.tint == fMax3) ? false : true;
        if (z) {
            LiquidGlass.rimK = fMax4;
            LiquidGlass.vibK = fMax5;
            LiquidGlass.lightIdx = iMax;
            LiquidGlass.fringe = iMax2;
            LiquidGlass.blurK = fMax6;
            LiquidGlass.strength = fMax;
            LiquidGlass.optics = fMax2;
            LiquidGlass.tint = fMax3;
            LiquidGlass.style++;
        }
        return z;
    }

    public static Object choice(final Context context, String str, final SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        try {
            final String[] strArrSplit = str.split("\u001f", -1);
            final String[] strArr = (String[]) Arrays.copyOfRange(strArrSplit, 2, strArrSplit.length);
            int iThemeColor = themeColor("key_windowBackgroundWhiteBlackText", -8355712);
            int iThemeColor2 = themeColor("key_windowBackgroundWhiteValueText", -13397780);
            int iThemeColor3 = themeColor("key_windowBackgroundWhite", 0);
            final LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            int iDp = Util.dp(21.0d);
            int iDp2 = Util.dp(14.0d);
            linearLayout.setPadding(iDp, iDp2, iDp, iDp2);
            if (iThemeColor3 != 0) {
                linearLayout.setBackgroundColor(iThemeColor3);
            }
            TextView textView = new TextView(context);
            textView.setText(strArrSplit[0]);
            textView.setTextSize(16.0f);
            textView.setTextColor(iThemeColor);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            final TextView textView2 = new TextView(context);
            int iMax = Math.max(0, Math.min(strArr.length - 1, Integer.parseInt(strArrSplit[1])));
            textView2.setText(strArr[iMax]);
            textView2.setTextSize(15.0f);
            textView2.setTextColor(iThemeColor2);
            linearLayout.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
            final int[] iArr = {iMax};
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.core.Bridge.26
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ChoiceMenu.show(context, linearLayout, strArrSplit[0], strArr, iArr[0], new ChoiceMenu.OnPick() { // from class: com.itsrin.iosexp.core.Bridge.26.1
                        @Override // com.itsrin.iosexp.graphics.ChoiceMenu.OnPick
                        public void onPick(int i) {
                            iArr[0] = i;
                            textView2.setText(strArr[i]);
                            try {
                                if (onSeekBarChangeListener != null) {
                                    onSeekBarChangeListener.onProgressChanged(null, i, true);
                                }
                            } catch (Throwable unused) {
                            }
                        }
                    });
                }
            });
            linearLayout.setTag(new Object[]{textView2, strArr, iArr});
            linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            return linearLayout;
        } catch (Throwable thp2) {
            previewErr = "choice: " + thp2;
            return null;
        }
    }

    public static void choiceTo(View view, String str) {
        try {
            Object[] objArr = (Object[]) view.getTag();
            String[] strArr = (String[]) objArr[1];
            int iMax = Math.max(0, Math.min(strArr.length - 1, Integer.parseInt(str)));
            ((TextView) objArr[0]).setText(strArr[iMax]);
            if (objArr.length > 2) {
                Object obj = objArr[2];
                if (obj instanceof int[]) {
                    ((int[]) obj)[0] = iMax;
                }
            }
        } catch (Throwable thp3) {
            previewErr = "choiceTo: " + thp3;
        }
    }

    public static void choose(Context context, View view, String str, String str2, String str3, final SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        int i;
        try {
            String[] strArrSplit = str2.split("\u001f", -1);
            try {
                i = Integer.parseInt(str3);
            } catch (Throwable unused) {
                i = 0;
            }
            ChoiceMenu.show(context, view, str, strArrSplit, (i < 0 || i >= strArrSplit.length) ? 0 : i, new ChoiceMenu.OnPick() { // from class: com.itsrin.iosexp.core.Bridge.27
                @Override // com.itsrin.iosexp.graphics.ChoiceMenu.OnPick
                public void onPick(int i2) {
                    try {
                        SeekBar.OnSeekBarChangeListener onSeekBarChangeListener2 = onSeekBarChangeListener;
                        if (onSeekBarChangeListener2 != null) {
                            onSeekBarChangeListener2.onProgressChanged(null, i2, true);
                        }
                    } catch (Throwable unused2) {
                    }
                }
            });
        } catch (Throwable thp4) {
            Log.w("choose", thp4);
        }
    }

    public static synchronized String cmd(String str) {
        try {
            synchronized (Bridge.class) {
                try {
                    if (str == null) {
                        return "";
                    }
                    try {
                        if (str.startsWith("panel:")) {
                            return "error: panel removed";
                        }
                        if (str.equals("unload:status")) {
                            return unloadStatus;
                        }
                        if (str.equals("version")) {
                            return BuildInfo.VERSION;
                        }
                        if (str.equals("hooked:glass")) {
                            return glassHooked ? "1" : "0";
                        }
                        if (str.equals("engine:full")) {
                            int iInstallGroups = installGroups();
                            if (iInstallGroups > 0) {
                                LiveRefresh.refresh();
                            }
                            return String.valueOf(iInstallGroups);
                        }
                        if (str.equals("log")) {
                            return Log.report();
                        }
                        if (str.equals("log:on")) {
                            Log.ENABLED = true;
                            return "ok";
                        }
                        if (str.equals("log:off")) {
                            Log.ENABLED = false;
                            return "ok";
                        }
                        if (!str.equals("fronterr") && !str.equals("prefserr") && !str.equals("linkserr")) {
                            if (str.equals("logclear")) {
                                Log.clear();
                                return "ok";
                            }
                            if (str.startsWith("pyline:")) {
                                String strSubstring = str.substring(7);
                                int iIndexOf = strSubstring.indexOf(31);
                                if (iIndexOf < 0) {
                                    return "0";
                                }
                                String strSubstring2 = strSubstring.substring(0, iIndexOf);
                                String strSubstring3 = strSubstring.substring(iIndexOf + 1);
                                if ("d".equals(strSubstring2)) {
                                    Log.d(strSubstring3);
                                } else if ("i".equals(strSubstring2)) {
                                    Log.i(strSubstring3);
                                } else if ("w".equals(strSubstring2)) {
                                    Log.w(strSubstring3);
                                } else {
                                    Log.e("python", strSubstring3);
                                }
                                return "ok";
                            }
                            if (str.startsWith("note:")) {
                                return "ok";
                            }
                            if (str.equals("compat")) {
                                return Compat.line();
                            }
                            if (str.equals("hooked:all")) {
                                return hooks > 0 ? "1" : "0";
                            }
                            if (str.startsWith("cfg:")) {
                                applyCfg(str.substring(4));
                                return "ok";
                            }
                            if (str.startsWith("strings:")) {
                                int iLoad = Strings.load(str.substring(8));
                                if (iLoad >= 0) {
                                    DialogsBar.labelsChanged();
                                    LiveRefresh.invalidateAll();
                                }
                                return String.valueOf(iLoad);
                            }
                            if (str.startsWith("hubtitles:")) {
                                HubCount.titles(str.substring(10).split("\u001f"));
                                return "ok";
                            }
                            if (str.startsWith("hubcount:")) {
                                String strSubstring4 = str.substring(9);
                                int iIndexOf2 = strSubstring4.indexOf(31);
                                if (iIndexOf2 < 0) {
                                    return "0";
                                }
                                return HubCount.update(strSubstring4.substring(0, iIndexOf2), strSubstring4.substring(iIndexOf2 + 1)) ? "1" : "0";
                            }
                            if (str.equals("glass:resync")) {
                                if (glassHooked) {
                                    LiquidGlass.resync();
                                }
                                return "ok";
                            }
                            if (str.startsWith("live:")) {
                                String strSubstring5 = str.substring(5);
                                if (!strSubstring5.equals("end")) {
                                    synchronized (StateRegistry.CFG_RAW) {
                                        try {
                                            CfgParser.apply(strSubstring5, StateRegistry.CFG_RAW);
                                        } catch (Throwable thp5) {
                                            throw thp5;
                                        }
                                    }
                                    applyGlassVars(StateRegistry.loadCfg());
                                    GlassKeeper.touch();
                                } else if (glassHooked) {
                                    LiquidGlass.resync();
                                    LiveRefresh.invalidateAll();
                                }
                                return "ok";
                            }
                            if (str.startsWith("glass:")) {
                                for (String str2 : str.substring(6).split(";")) {
                                    int iIndexOf3 = str2.indexOf(61);
                                    if (iIndexOf3 >= 0) {
                                        String strSubstring6 = str2.substring(0, iIndexOf3);
                                        String strSubstring7 = str2.substring(iIndexOf3 + 1);
                                        if (strSubstring6.equals("on")) {
                                            LiquidGlass.enabled = strSubstring7.equals("1");
                                        } else if (strSubstring6.equals("strength")) {
                                            LiquidGlass.strength = Float.parseFloat(strSubstring7);
                                        }
                                    }
                                }
                                return "ok";
                            }
                        }
                        return frontError();
                    } catch (Throwable th2) {
                        Log.w("cmd " + str, th2);
                    }
                    return "";
                } catch (Throwable th3) {
                    throw th3;
                }
            }
        } catch (Throwable th4) {
            throw th4;
        }
    }

    public static Object front(Context context, String str, View.OnClickListener onClickListener) {
        try {
            return FrontPage.create(context, str, onClickListener);
        } catch (Throwable thp6) {
            Log.w("front page", thp6);
            return null;
        }
    }

    public static String frontError() {
        try {
            String strLastError = FrontPage.lastError();
            return strLastError == null ? "" : strLastError;
        } catch (Throwable thp7) {
            return "unknown: " + thp7;
        }
    }

    public static Object group(Context context, String str) {
        try {
            return Collapse.group(context, "1".equals(str));
        } catch (Throwable thp8) {
            previewErr = "group: " + thp8;
            return null;
        }
    }

    public static void groupAdd(View view, View view2) {
        try {
            ((ViewGroup) view).addView(view2);
        } catch (Throwable thp9) {
            previewErr = "groupAdd: " + thp9;
        }
    }

    private static int guard(String str, Callable<Integer> callable) {
        HookScopes.Scope<XC_MethodHook.Unhook> scopeBegin = Hooks.begin();
        try {
            Integer numCall = callable.call();
            int iIntValue = numCall == null ? 0 : numCall.intValue();
            Compat.feature(str, iIntValue);
            Hooks.end(scopeBegin);
            return iIntValue;
        } catch (Throwable thp10) {
            try {
                Log.w("install " + str, thp10);
                try {
                    Hooks.rollback(scopeBegin);
                } catch (Throwable unused) {
                }
                Compat.feature(str, 0);
                Compat.missing("install of " + str + " failed: " + thp10);
                Hooks.end(scopeBegin);
                return 0;
            } catch (Throwable th2) {
                Hooks.end(scopeBegin);
                throw th2;
            }
        }
    }

    public static void init(Context context, String str) {
        if (teardownIncomplete) {
            unload();
        }
        synchronized (Bridge.class) {
            try {
                if (loaded) {
                    if (unloadPending || teardownIncomplete) {
                        throw new IllegalStateException("unload not finished");
                    }
                    return;
                }
                if (Hooks.pending() > 0) {
                    HookScopes.Result resultRemoveAll = Hooks.removeAll();
                    if (!resultRemoveAll.complete()) {
                        throw new IllegalStateException("old hooks could not be removed: " + resultRemoveAll);
                    }
                }
                Lifecycle.begin();
                appContext = context;
                CrashLog.reportPending(context);
                CrashLog.install(context);
                // ExInuGram hosts the engine inside the app's own classloader (it used to be
                // loaded as an external dex whose parent was the app classloader). Using the
                // parent here would be the boot classloader, which cannot see app classes.
                Reflect.init(Bridge.class.getClassLoader());
                if (Build.VERSION.SDK_INT >= 33) {
                    try {
                        boolean z = LiquidGlass.install() > 0;
                        glassHooked = z;
                        Compat.feature("Glass", z ? 1 : 0);
                    } catch (Throwable thp11) {
                        try {
                            HookScopes.Result resultRemoveAll2 = Hooks.removeAll();
                            if (!resultRemoveAll2.complete()) {
                                Log.w("init: partial start, hooks kept for retry: " + resultRemoveAll2);
                            }
                        } catch (Throwable unused) {
                        }
                        glassHooked = false;
                        throw thp11;
                    }
                }
                loaded = true;
                unloadStatus = "loaded";
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    private static int installGroups() {
        if (groupsOn) {
            return hooks;
        }
        int iGuard = guard("BarDraw", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(HeaderBarDraw.install());
            }
        }) + 0 + guard("Layout", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.2
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(HeaderLayout.install());
            }
        }) + guard("Touch", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.3
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(HeaderTouch.install());
            }
        }) + guard("Menu", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.4
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(HeaderMenu.install());
            }
        }) + guard("Search", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.5
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(ChatSearch.install());
            }
        }) + guard("ProfileOpen", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.6
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(ProfileOpen.install());
            }
        }) + guard("ChatHooks", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.7
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(ChatHooks.install());
            }
        }) + guard("DlgHeader", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.8
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(DialogsHeader.install());
            }
        }) + guard("DlgBar", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.9
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(DialogsBar.install());
            }
        }) + guard("DlgForward", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.10
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(DialogsForward.install());
            }
        }) + guard("DlgSearch", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.11
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(DialogsSearch.install());
            }
        }) + guard("DlgSel", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.12
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(DialogsSelection.install());
            }
        }) + guard("Fade", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.13
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(MarqueeFade.install());
            }
        }) + guard("Perf", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.14
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(FramePerf.install());
            }
        }) + guard("AllBack", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.15
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(BackArrow.install());
            }
        }) + guard("PanelDots", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.16
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(PanelDots.install());
            }
        }) + guard("HubCount", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.17
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(HubCount.install());
            }
        }) + guard("BotKeys", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.18
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(BotKeys.install());
            }
        }) + guard("Gift", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.19
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(GiftButton.install());
            }
        }) + guard("TabLens", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.20
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(TabBarLens.install());
            }
        }) + guard("Keep", new Callable<Integer>() { // from class: com.itsrin.iosexp.core.Bridge.21
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Integer call() {
                return Integer.valueOf(GlassKeeper.install());
            }
        });
        hooks = iGuard;
        try {
            Compat.runProbes();
        } catch (Throwable thp12) {
            Log.w("compat probes", thp12);
        }
        groupsOn = iGuard > 0;
        if (iGuard > 0) {
            LiveRefresh.invalidateAll();
            final int iCurrent = Lifecycle.current();
            Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.22
                @Override // java.lang.Runnable
                public void run() {
                    if (Lifecycle.valid(iCurrent) && Bridge.groupsOn) {
                        LiveRefresh.invalidateAll();
                    }
                }
            };
            Util.ui().postDelayed(runnable, 400L);
            Util.ui().postDelayed(runnable, 1500L);
        }
        return iGuard;
    }

    public static Object links(Context context, String str, View.OnClickListener onClickListener) {
        try {
            return FrontPage.links(context, str, onClickListener);
        } catch (Throwable thp13) {
            Log.w("links section", thp13);
            return null;
        }
    }

    public static Object prefs(Context context, String str, View.OnClickListener onClickListener) {
        try {
            return FrontPage.prefs(context, str, onClickListener);
        } catch (Throwable thp14) {
            Log.w("preferences page", thp14);
            return null;
        }
    }

    public static Object preview(Context context) {
        return preview(context, 0);
    }

    private static Object preview(Context context, int i) {
        previewErr = null;
        try {
            if (!loaded) {
                previewErr = "engine not loaded";
                return null;
            }
            View viewCreate = GlassPreview.create(context, i);
            if (viewCreate == null) {
                previewErr = "not created: " + GlassPreview.why();
            }
            return viewCreate;
        } catch (Throwable thp15) {
            previewErr = "bridge: " + thp15;
            Log.w("preview", thp15);
            return null;
        }
    }

    public static String previewError() {
        return previewErr;
    }

    public static Object previewList(Context context) {
        return preview(context, 1);
    }

    public static void setOpen(View view, String str, String str2) {
        try {
            Collapse.setOpen(view, "1".equals(str), "1".equals(str2));
        } catch (Throwable thp16) {
            previewErr = "setOpen: " + thp16;
        }
    }

    public static Object slider(Context context, String str, final SeekBar.OnSeekBarChangeListener onSeekBarChangeListener) {
        try {
            String[] strArrSplit = str.split("\u001f", -1);
            String str2 = strArrSplit[0];
            String str3 = strArrSplit.length > 5 ? strArrSplit[5] : "%";
            final int i = Integer.parseInt(strArrSplit[1]);
            int i2 = Integer.parseInt(strArrSplit[2]);
            final int iMax = Math.max(1, Integer.parseInt(strArrSplit[3]));
            int i3 = Integer.parseInt(strArrSplit[4]);
            int iMax2 = Math.max(1, (i2 - i) / iMax);
            int iThemeColor = themeColor("key_windowBackgroundWhiteValueText", -13397780);
            int iThemeColor2 = themeColor("key_windowBackgroundWhiteBlackText", -8355712);
            int iThemeColor3 = themeColor("key_windowBackgroundWhite", 0);
            final TextView textView = new TextView(context);
            textView.setText(i3 + str3);
            textView.setTextSize(15.0f);
            textView.setTextColor(iThemeColor);
            int iMax3 = (strArrSplit.length <= 6 || strArrSplit[6].isEmpty()) ? -1 : Math.max(0, Math.min(iMax2, (Integer.parseInt(strArrSplit[6]) - i) / iMax));
            final ResetButton[] resetButtonArr = new ResetButton[1];
            int i4 = i3 - i;
            final int[] iArr = {i4 / iMax};
            final String str4 = str3;
            final int i5 = iMax3;
            SeekBar.OnSeekBarChangeListener onSeekBarChangeListener2 = new SeekBar.OnSeekBarChangeListener() { // from class: com.itsrin.iosexp.core.Bridge.23
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar, int i6, boolean z) {
                    ResetButton resetButton;
                    textView.setText((i + (iMax * i6)) + str4);
                    iArr[0] = i6;
                    if (!z && (resetButton = resetButtonArr[0]) != null) {
                        resetButton.setActive(i6 != i5);
                    }
                    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener3 = onSeekBarChangeListener;
                    if (onSeekBarChangeListener3 != null) {
                        onSeekBarChangeListener3.onProgressChanged(null, i6, z);
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar) {
                    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener3 = onSeekBarChangeListener;
                    if (onSeekBarChangeListener3 != null) {
                        onSeekBarChangeListener3.onStartTrackingTouch(null);
                    }
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar) {
                    ResetButton resetButton = resetButtonArr[0];
                    if (resetButton != null) {
                        resetButton.setActive(iArr[0] != i5);
                    }
                    SeekBar.OnSeekBarChangeListener onSeekBarChangeListener3 = onSeekBarChangeListener;
                    if (onSeekBarChangeListener3 != null) {
                        onSeekBarChangeListener3.onStopTrackingTouch(null);
                    }
                }
            };
            final int i6 = iMax3;
            final GlassSlider glassSlider = new GlassSlider(context, iMax2, i4 / iMax, iThemeColor, (16777215 & iThemeColor2) | 855638016, iThemeColor3, onSeekBarChangeListener2);
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(1);
            int iDp = Util.dp(21.0d);
            linearLayout.setPadding(iDp, Util.dp(10.0d), iDp, Util.dp(2.0d));
            if (iThemeColor3 != 0) {
                linearLayout.setBackgroundColor(iThemeColor3);
            }
            LinearLayout linearLayout2 = new LinearLayout(context);
            TextView textView2 = new TextView(context);
            textView2.setText(str2);
            textView2.setTextSize(16.0f);
            textView2.setTextColor(iThemeColor2);
            linearLayout2.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(-2, -2));
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout linearLayout3 = new LinearLayout(context);
            linearLayout3.setGravity(16);
            linearLayout3.addView(glassSlider, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (i6 >= 0) {
                ResetButton resetButton = new ResetButton(context, iThemeColor2, new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.24
                    @Override // java.lang.Runnable
                    public void run() {
                        glassSlider.setValue(i6);
                    }
                });
                resetButtonArr[0] = resetButton;
                resetButton.setActive(i4 / iMax != i6);
                linearLayout3.addView(resetButtonArr[0], new LinearLayout.LayoutParams(-2, -2));
            }
            linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
            linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            linearLayout.setTag(glassSlider);
            return linearLayout;
        } catch (Throwable thp17) {
            previewErr = "slider: " + thp17;
            Log.w("slider", thp17);
            return null;
        }
    }

    public static void sliderTo(View view, String str) {
        try {
            Object tag = view.getTag();
            if (tag instanceof GlassSlider) {
                ((GlassSlider) tag).setValueQuiet(Integer.parseInt(str));
            }
        } catch (Throwable thp18) {
            previewErr = "sliderTo: " + thp18;
        }
    }

    private static boolean stage(String str, Runnable runnable) {
        try {
            runnable.run();
            return true;
        } catch (Throwable thp19) {
            Log.w("unload " + str, thp19);
            return false;
        }
    }

    private static int themeColor(String str, int i) {
        try {
            Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.Theme");
            Object obj = Reflect.getStatic(cls, str);
            Object objCallStatic = obj == null ? null : Reflect.callStatic(cls, "getColor", obj);
            if (objCallStatic instanceof Integer) {
                return ((Integer) objCallStatic).intValue();
            }
        } catch (Throwable unused) {
        }
        return i;
    }

    public static Object toggle(Context context, String str, CompoundButton.OnCheckedChangeListener onCheckedChangeListener) {
        try {
            String[] strArrSplit = str.split("\u001f", -1);
            String str2 = strArrSplit[0];
            String str3 = strArrSplit[1];
            boolean zEquals = strArrSplit[2].equals("1");
            int iThemeColor = themeColor("key_windowBackgroundWhiteBlackText", -8355712);
            int iThemeColor2 = themeColor("key_windowBackgroundWhiteGrayText2", -7697778);
            int iThemeColor3 = themeColor("key_windowBackgroundWhite", 0);
            final GlassSwitch glassSwitch = new GlassSwitch(context, zEquals, themeColor("key_switchTrackChecked", -13318311), (16777215 & iThemeColor) | 855638016, iThemeColor3, onCheckedChangeListener);
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            int iDp = Util.dp(21.0d);
            int iDp2 = Util.dp(str3.isEmpty() ? 6.0d : 10.0d);
            linearLayout.setPadding(iDp, iDp2, iDp - Util.dp(2.0d), iDp2);
            if (iThemeColor3 != 0) {
                linearLayout.setBackgroundColor(iThemeColor3);
            }
            LinearLayout linearLayout2 = new LinearLayout(context);
            linearLayout2.setOrientation(1);
            TextView textView = new TextView(context);
            textView.setText(str2);
            textView.setTextSize(16.0f);
            textView.setTextColor(iThemeColor);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(-2, -2));
            if (!str3.isEmpty()) {
                TextView textView2 = new TextView(context);
                textView2.setText(str3);
                textView2.setTextSize(13.0f);
                textView2.setTextColor(iThemeColor2);
                linearLayout2.addView(textView2, new LinearLayout.LayoutParams(-2, -2));
            }
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.addView(glassSwitch, new LinearLayout.LayoutParams(-2, -2));
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.core.Bridge.25
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    glassSwitch.toggle();
                }
            });
            linearLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
            return linearLayout;
        } catch (Throwable thp20) {
            previewErr = "toggle: " + thp20;
            Log.w("toggle", thp20);
            return null;
        }
    }

    public static void unload() {
        Throwable th = null;
        String str;
        UiTx.sink = new UiTx.ErrorSink() {
            Throwable th = null; // from class: com.itsrin.iosexp.core.Bridge.28
            @Override // com.itsrin.iosexp.core.UiTx.ErrorSink
            public void error(Throwable th) {
                Log.w("unload transaction", th);
            }
        };
        UiTx.Poster poster = new UiTx.Poster() { // from class: com.itsrin.iosexp.core.Bridge.29
            @Override // com.itsrin.iosexp.core.UiTx.Poster
            public boolean post(Runnable runnable) {
                try {
                    return Util.ui().post(runnable);
                } catch (Throwable unused) {
                    return false;
                }
            }
        };
        boolean z = Looper.myLooper() == Looper.getMainLooper();
        if (loaded) {
            if (!z) {
                unloadPending = true;
            }
            UiTx.Result resultRun = UiTx.run(z, poster, new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.30
                @Override // java.lang.Runnable
                public void run() {
                    Bridge.unloadOnUi();
                }
            }, UNLOAD_WAIT_MS);
            int i = AnonymousClass47.$SwitchMap$com$itsrin$iosexp$core$UiTx$Result[resultRun.ordinal()];
            if (i == 1) {
                unloadPending = false;
                return;
            }
            if (i == 2) {
                unloadPending = false;
                if (loaded) {
                    teardownIncomplete = true;
                }
                str = "unload: the teardown threw, engine not marked unloaded";
            } else if (i != 3) {
                str = "unload: teardown still queued (" + resultRun + ")";
            } else {
                unloadPending = false;
                teardownIncomplete = true;
                str = "unload: the UI thread refused the teardown, engine not unloaded";
            }
            Log.w(str);
        }
    }

    /* JADX WARN: Code duplicated, block: B:61:0x014c  */
    private static synchronized void unloadBody() {
        HookScopes.Result resultRemoveAll;
        Cleanup.Tally tallyRun;
        int i;
        String str;
        String str2;
        try {
            synchronized (Bridge.class) {
                try {
                    if (loaded) {
                        Lifecycle.end();
                        stage("topfade", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.31
                            @Override // java.lang.Runnable
                            public void run() {
                                TopFadeBridge.unload();
                            }
                        });
                        stage("compat", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.32
                            @Override // java.lang.Runnable
                            public void run() {
                                Compat.clear();
                            }
                        });
                        stage("scan", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.33
                            @Override // java.lang.Runnable
                            public void run() {
                                Scan.clear();
                            }
                        });
                        if (glassHooked) {
                            stage("glass release", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.34
                                @Override // java.lang.Runnable
                                public void run() {
                                    LiquidGlass.release();
                                }
                            });
                        }
                        Cleanup.Tally tallyClearAll = null;
                        try {
                            resultRemoveAll = Hooks.removeAll();
                        } catch (Throwable thp21) {
                            Log.w("unload hooks", thp21);
                            resultRemoveAll = null;
                        }
                        boolean z = resultRemoveAll != null && resultRemoveAll.complete();
                        if (resultRemoveAll != null && resultRemoveAll.status != HookScopes.Status.NONE) {
                            Log.w("unload hooks: " + resultRemoveAll);
                        }
                        stage("live refresh", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.35
                            @Override // java.lang.Runnable
                            public void run() {
                                LiveRefresh.clear();
                            }
                        });
                        try {
                            tallyRun = UnloadManager.run();
                        } catch (Throwable th2) {
                            Log.w("unload screens", th2);
                            tallyRun = null;
                        }
                        try {
                            tallyClearAll = StateRegistry.clearAll(tallyRun);
                        } catch (Throwable th3) {
                            Log.w("unload registries", th3);
                        }
                        int iCount = (tallyRun == null ? 1 : tallyRun.count(Cleanup.Outcome.RETRYABLE)) + (tallyClearAll == null ? 1 : tallyClearAll.count(Cleanup.Outcome.RETRYABLE));
                        if (tallyClearAll != null) {
                            Iterator<Throwable> it = tallyClearAll.errors().iterator();
                            while (it.hasNext()) {
                                Log.w("unload registries", it.next());
                            }
                        }
                        stage("fade", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.36
                            @Override // java.lang.Runnable
                            public void run() {
                                MarqueeFade.clear();
                            }
                        });
                        stage("keeper", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.37
                            @Override // java.lang.Runnable
                            public void run() {
                                GlassKeeper.clear();
                            }
                        });
                        stage("back arrow", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.38
                            @Override // java.lang.Runnable
                            public void run() {
                                BackArrow.clear();
                            }
                        });
                        stage("jelly", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.39
                            @Override // java.lang.Runnable
                            public void run() {
                                Jelly.clear();
                            }
                        });
                        stage("panel dots", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.40
                            @Override // java.lang.Runnable
                            public void run() {
                                PanelDots.clear();
                            }
                        });
                        stage("hub counts", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.41
                            @Override // java.lang.Runnable
                            public void run() {
                                HubCount.clear();
                            }
                        });
                        stage("frame perf", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.42
                            @Override // java.lang.Runnable
                            public void run() {
                                FramePerf.clear();
                            }
                        });
                        stage("bot keys", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.43
                            @Override // java.lang.Runnable
                            public void run() {
                                BotKeys.clear();
                            }
                        });
                        stage("tab lens", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.44
                            @Override // java.lang.Runnable
                            public void run() {
                                TabBarLens.clear();
                            }
                        });
                        stage("strings", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.45
                            @Override // java.lang.Runnable
                            public void run() {
                                Strings.clear();
                            }
                        });
                        stage("back chip", new Runnable() { // from class: com.itsrin.iosexp.core.Bridge.46
                            @Override // java.lang.Runnable
                            public void run() {
                                BackChip.shutdown();
                            }
                        });
                        glassHooked = false;
                        groupsOn = false;
                        hooks = 0;
                        boolean z2 = iCount == 0;
                        if (z2 || !z) {
                            i = 0;
                        } else {
                            int i2 = uiTries + 1;
                            uiTries = i2;
                            if (i2 >= 3) {
                                StateRegistry.dropAll();
                                i = iCount;
                                z2 = true;
                            } else {
                                i = 0;
                            }
                        }
                        if (z && z2) {
                            teardownIncomplete = false;
                            loaded = false;
                            uiTries = 0;
                            if (i > 0) {
                                str2 = "unloaded, gave up restoring " + i + " screen item(s) after 3 tries";
                            } else {
                                str2 = "unloaded";
                            }
                            unloadStatus = str2;
                            if (i > 0) {
                                str = "unload: " + unloadStatus;
                            }
                        }
                        teardownIncomplete = true;
                        StringBuilder sb = new StringBuilder();
                        sb.append("incomplete: hooks ");
                        sb.append(z ? "ok" : String.valueOf(resultRemoveAll));
                        sb.append(", screen items left ");
                        sb.append(iCount);
                        sb.append(" (try ");
                        sb.append(uiTries);
                        sb.append("/");
                        sb.append(3);
                        sb.append(")");
                        unloadStatus = sb.toString();
                        str = "unload finished with failed critical stage(s), engine NOT marked unloaded: " + unloadStatus;
                        Log.w(str);
                    }
                } catch (Throwable th4) {
                    throw th4;
                }
            }
        } catch (Throwable th5) {
            throw th5;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void unloadOnUi() {
        try {
            unloadBody();
            unloadPending = false;
        } catch (Throwable thp22) {
            unloadPending = false;
            throw thp22;
        }
    }

    public static String unloadStatus() {
        return unloadStatus;
    }
}
