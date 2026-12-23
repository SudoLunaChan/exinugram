// 
// Decompiled by Procyon v0.6.0
// 

package com.itsrin.iosexp.chat;

import android.view.ViewGroup;
import com.itsrin.iosexp.utils.SpringAnim;
import java.util.Collection;
import android.view.View;
import com.itsrin.iosexp.core.CapsuleClamp;
import de.robv.android.xposed.XC_MethodHook;
import com.itsrin.iosexp.core.Hooks;
import java.util.Iterator;
import android.view.ViewParent;
import java.util.HashMap;
import com.itsrin.iosexp.graphics.MarqueeFade;
import android.animation.TimeInterpolator;
import android.view.animation.DecelerateInterpolator;
import java.util.Arrays;
import android.animation.StateListAnimator;
import java.util.ArrayList;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XC_MethodHook;
import android.view.View;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.utils.StateMap;

public final class HeaderLayout
{
    public static final String AB_NAME = "org.telegram.ui.ActionBar.ActionBar";
    public static final int AT_MOST = Integer.MIN_VALUE;
    public static final String AU_NAME = "org.telegram.messenger.AndroidUtilities";
    public static final String[] BADGE_NAMES;
    public static final double[][] BADGE_OFF;
    public static final int[] BADGE_SZ;
    public static final int EXACTLY = 1073741824;
    
    static {
        BADGE_NAMES = new String[] { "communityItem", "timeItem", "starBgItem", "starFgItem" };
        BADGE_SZ = new int[] { 14, 34, 20, 20 };
        BADGE_OFF = new double[][] { { 28.0, 26.33 }, { 18.333, -9.0 }, { 27.0, 23.0 }, { 27.0, 23.0 } };
    }
    
    public static int backCounterReserve(StateMap stateMap) {
        final Object value = ((HashMap)stateMap).get("bar_key");
        if (value != null) {
            stateMap = StateRegistry.BARS.get(value);
        }
        else {
            stateMap = null;
        }
        if (stateMap == null || !stateMap.b("enabled") || stateMap.b("preview")) {
            return 0;
        }
        if (stateMap.d("raw", 0.0) <= 0.0) {
            return 0;
        }
        int i;
        if (stateMap.i("last", 0) > 0) {
            i = stateMap.i("last", 0);
        }
        else {
            i = 1;
        }
        final double n = BackChip.chipGeometry(i)[2];
        final int dp = Util.dp(46.0);
        final int dp2 = Util.dp(6.0);
        return Math.max(dp + dp2 * 2, Util.dp(30.0) + Util.dp(35.0) + Util.dp(n)) - dp2;
    }
    
    public static int backVisibleRight(final StateMap stateMap, Object call) {
        if (call != null) {
            call = Reflect.call(call, "getBackButton", new Object[0]);
        }
        else {
            call = null;
        }
        if (call != null && ((View)call).getVisibility() != 8) {
            return Math.max(Util.dp(46.0) + Util.dp(6.0), backCounterReserve(stateMap));
        }
        return 0;
    }
    
    public static void doLayout(final XC_MethodHook.MethodHookParam xc_MethodHook$MethodHookParam) throws Throwable {
        final View view = (View)xc_MethodHook$MethodHookParam.thisObject;
        final Class<?> cls = Reflect.cls("org.telegram.messenger.AndroidUtilities");
        final Class<?> cls2 = Reflect.cls("org.telegram.ui.ActionBar.ActionBar");
        if (cls == null || cls2 == null) {
            XposedBridge.invokeOriginalMethod(xc_MethodHook$MethodHookParam.method, xc_MethodHook$MethodHookParam.thisObject, xc_MethodHook$MethodHookParam.args);
            return;
        }
        final StateMap contState = HeaderAvatar.contState(view);
        if (((HashMap)contState).get("cfg") == null) {
            ((HashMap)contState).put("cfg", StateRegistry.loadCfg());
        }
        final StateMap info = contState.info("cfg");
        if (((HashMap)contState).get("parent") == null) {
            ((HashMap)contState).put("parent", Reflect.get(view, "parentFragment"));
        }
        if (((HashMap)contState).get("title") == null) {
            ((HashMap)contState).put("title", Reflect.get(view, "titleTextView"));
        }
        if (((HashMap)contState).get("subtitle") == null) {
            ((HashMap)contState).put("subtitle", Reflect.get(view, "subtitleTextView"));
        }
        if (((HashMap)contState).get("avatar") == null) {
            ((HashMap)contState).put("avatar", Reflect.get(view, "avatarImageView"));
        }
        final Object value = ((HashMap)contState).get("parent");
        if (!TextFit.isChatFragment(value)) {
            stockLayout(view);
            return;
        }
        final boolean stockMode = stockMode();
        final HashMap hashMap = null;
        if (stockMode) {
            final ViewParent parent = view.getParent();
            registerBar(contState, view, value, info);
            Cloneable cloneable = hashMap;
            if (parent != null) {
                cloneable = StateRegistry.BARS.get(parent.hashCode());
            }
            if (cloneable != null) {
                ((HashMap)cloneable).put("enabled", Boolean.FALSE);
            }
            ((HashMap)contState).put("ready", Boolean.TRUE);
            releaseHeader(contState, view, parent);
            stockLayout(view);
            return;
        }
        if (contState.b("stock_done")) {
            ((HashMap)contState).put("stock_done", Boolean.FALSE);
            ((HashMap)contState).put("sig", null);
            ((HashMap)contState).put("live", null);
            ((HashMap)contState).put("rects", null);
        }
        final View title = (View)((HashMap)contState).get("title");
        View subtitle = (View)((HashMap)contState).get("subtitle");
        final View view2 = (View)((HashMap)contState).get("avatar");
        if (!contState.b("sla")) {
            ((HashMap)contState).put("sla", Boolean.TRUE);
            view.setStateListAnimator((StateListAnimator)null);
        }
        if (!contState.containsKey("saved") && value != null) {
            ((HashMap)contState).put("saved", TextFit.isSavedChat(value));
        }
        final boolean b = contState.b("saved");
        final int width = view.getWidth();
        final int height = view.getHeight();
        final int top = view.getTop();
        final int left = view.getLeft();
        int si;
        if (xc_MethodHook$MethodHookParam.args != null && xc_MethodHook$MethodHookParam.args.length >= 5) {
            si = si(xc_MethodHook$MethodHookParam.args[1]);
        }
        else {
            si = 0;
        }
        final View view3 = (View)view.getParent();
        int width2;
        if (view3 != null) {
            width2 = view3.getWidth();
        }
        else {
            width2 = width;
        }
        int visibility;
        if (view2 != null) {
            visibility = view2.getVisibility();
        }
        else {
            visibility = 8;
        }
        int visibility2;
        if (subtitle != null) {
            visibility2 = subtitle.getVisibility();
        }
        else {
            visibility2 = 8;
        }
        final ArrayList list = (ArrayList)((HashMap)contState).get("rects");
        final Object[] liveSig = HeaderAvatar.liveSig(contState, title, subtitle, view2);
        final Object value2 = ((HashMap)contState).get("live");
        if (liveSig == null || !(value2 instanceof Object[]) || !Arrays.equals(liveSig, (Object[])(Object)value2) || list == null || list.isEmpty()) {
            final int ms = ms(Math.max(width, 1) * 2, Integer.MIN_VALUE);
            final int ms2 = ms(Math.max(height, 1), Integer.MIN_VALUE);
            if (title != null) {
                title.measure(ms, ms2);
            }
            if (subtitle != null && visibility2 != 8) {
                subtitle.measure(ms, ms2);
            }
        }
        int tightBoxWidth;
        if (title != null) {
            tightBoxWidth = TextFit.tightBoxWidth(title, null);
        }
        else {
            tightBoxWidth = 0;
        }
        int n;
        if (title != null) {
            int safeInt;
            if (tightBoxWidth <= Util.dp(6.0) && !b) {
                safeInt = Util.safeInt(HeaderTouch.barTitleWidth(view.getParent()), 0);
            }
            else {
                safeInt = 0;
            }
            n = safeInt;
        }
        else {
            n = 0;
        }
        int tightBoxWidth2;
        if (subtitle != null && visibility2 != 8) {
            tightBoxWidth2 = TextFit.tightBoxWidth(subtitle, null);
        }
        else {
            tightBoxWidth2 = 0;
        }
        ((HashMap)contState).put("ab_title", n > 0);
        int n2;
        int n3;
        if (b) {
            n2 = tightBoxWidth;
            n3 = tightBoxWidth2;
        }
        else {
            int n4;
            if (title != null) {
                n4 = TextFit.exactW(title);
            }
            else {
                n4 = 0;
            }
            int n5;
            if (subtitle != null && visibility2 != 8) {
                n5 = TextFit.exactW(subtitle);
            }
            else {
                n5 = 0;
            }
            if (n4 <= 0 && title != null) {
                n4 = TextFit.getTightWidth(title, null);
            }
            if (n5 <= 0 && subtitle != null && visibility2 != 8) {
                n5 = TextFit.getTightWidth(subtitle, null);
            }
            int n6;
            if ((n6 = n4) <= 0) {
                n6 = tightBoxWidth;
            }
            int n7;
            if ((n7 = n5) <= 0) {
                n7 = n5;
                if (visibility2 != 8) {
                    n7 = tightBoxWidth2;
                }
            }
            n3 = n7;
            n2 = n6;
        }
        final int[] array = new int[22];
        array[0] = width;
        array[1] = height;
        array[2] = top;
        array[3] = left;
        array[4] = si;
        array[5] = width2;
        final boolean b2 = subEmptyText(subtitle, visibility2) || (contState.b("lone") && subtitle != null && subtitle.getAlpha() <= 0.05f);
        array[6] = visibility;
        int n8;
        if (b2) {
            n8 = 100;
        }
        else {
            n8 = 0;
        }
        array[7] = n8 + visibility2;
        array[8] = tightBoxWidth;
        array[9] = tightBoxWidth2;
        array[10] = n2;
        array[11] = n3;
        int measuredWidth;
        if (view2 != null) {
            measuredWidth = view2.getMeasuredWidth();
        }
        else {
            measuredWidth = 0;
        }
        array[12] = measuredWidth;
        int exactW;
        if (title != null) {
            exactW = TextFit.exactW(title);
        }
        else {
            exactW = 0;
        }
        array[13] = exactW;
        int exactW2;
        if (subtitle != null && visibility2 != 8) {
            exactW2 = TextFit.exactW(subtitle);
        }
        else {
            exactW2 = 0;
        }
        array[14] = exactW2;
        array[15] = n;
        array[21] = (int)Math.round(HeaderAvatar.roundFrac(contState, view2) * 20.0);
        array[19] = TextFit.drawSig(title).hashCode();
        int hashCode;
        if (subtitle != null && visibility2 != 8) {
            hashCode = TextFit.drawSig(subtitle).hashCode();
        }
        else {
            hashCode = 0;
        }
        array[20] = hashCode;
        final int backCounterReserve = backCounterReserve(contState);
        final int n9 = width2 + left;
        final int menuPillLeftBar = menuPillLeftBar(contState, b, n9);
        final int backVisibleRight = backVisibleRight(contState, ((HashMap)contState).get("bar"));
        array[16] = backCounterReserve;
        array[17] = menuPillLeftBar;
        array[18] = backVisibleRight;
        final Object value3 = ((HashMap)contState).get("sig");
        if (list != null && !list.isEmpty() && ((value3 instanceof int[] && Arrays.equals((int[])value3, array)) || (value3 != null && ProfileTextTransition.profileOver(((HashMap)contState).get("bar_key"))))) {
            for (int size = list.size(), i = 0; i < size; ++i) {
                final Object[] array2 = (Object[])list.get(i);
                ((View)array2[0]).layout((int)array2[1], (int)array2[2], (int)array2[3], (int)array2[4]);
            }
            if (!b && value != null && ProfileTextTransition.profileOver(((HashMap)contState).get("bar_key"))) {
                ProfileTextTransition.keepDotsHidden(value);
            }
            return;
        }
        final int si2 = si(Reflect.callStatic(cls2, "getCurrentActionBarHeight", new Object[0]));
        final int si3 = si(Reflect.getStatic(cls, "statusBarHeight"));
        final Object value4 = Reflect.get(view, "occupyStatusBar");
        final boolean b3 = value4 == null || StateMap.truthy(value4);
        final int floorDiv = Math.floorDiv(si2 - Util.dp(42.0), 2);
        int n10;
        if (b3) {
            n10 = si3;
        }
        else {
            n10 = 0;
        }
        final int n11 = n10 + floorDiv;
        final double n12 = width2 / 2.0;
        final double n13 = si;
        final double n14 = n12 - n13;
        double headerCenterLocal = 0.0;
        Label_1726: {
            if (b) {
                double n15 = backVisibleRight + (double)Util.dp(6.0);
                final double n16 = menuPillLeftBar - (double)Util.dp(6.0);
                if (backVisibleRight <= 0) {
                    n15 = Util.dp(6.0);
                }
                if (n16 - n15 > Util.dp(96.0)) {
                    headerCenterLocal = (n16 + n15) / 2.0 - n13;
                    break Label_1726;
                }
            }
            headerCenterLocal = n14;
        }
        int n17;
        if (width2 > 0) {
            n17 = width2;
        }
        else {
            n17 = width + left;
        }
        int n18;
        if (b3 && top == 0) {
            n18 = si3;
        }
        else {
            n18 = 0;
        }
        final int[] array4;
        final int[] array3 = array4 = new int[9];
        array4[0] = -16;
        array4[1] = -12;
        array4[2] = -8;
        array4[3] = -4;
        array4[4] = 0;
        array4[5] = 4;
        array4[6] = 8;
        array4[7] = 12;
        array4[8] = 16;
        final int j = info.i("x_idx", 3);
        final int k = info.i("y_idx", 4);
        int n19;
        if (j >= 0 && j < 9) {
            n19 = array3[j];
        }
        else {
            n19 = -4;
        }
        int n20;
        if (k >= 0 && k < 9) {
            n20 = array3[k];
        }
        else {
            n20 = 0;
        }
        registerBar(contState, view, value, info);
        final int backCounterReserve2 = backCounterReserve(contState);
        final int menuPillLeftBar2 = menuPillLeftBar(contState, b, n9);
        final int backVisibleRight2 = backVisibleRight(contState, ((HashMap)contState).get("bar"));
        array[16] = backCounterReserve2;
        array[17] = menuPillLeftBar2;
        array[18] = backVisibleRight2;
        int[] geoNow;
        if (((HashMap)contState).get("bar") != null) {
            geoNow = HeaderAvatar.geoNow(contState, ((HashMap)contState).get("bar"), view);
        }
        else {
            geoNow = new int[] { menuPillLeftBar2, backVisibleRight2, left, width2 };
        }
        ((HashMap)contState).put("geo", geoNow);
        final ArrayList<Object[]> rects = new ArrayList<Object[]>();
        int[] array5 = null;
        Label_2370: {
            if (view2 != null) {
                if (visibility != 8) {
                    int n21;
                    if (view2.getMeasuredWidth() > 0) {
                        n21 = view2.getMeasuredWidth();
                    }
                    else {
                        n21 = Util.dp(42.0);
                    }
                    int n22;
                    if (view2.getMeasuredHeight() > 0) {
                        n22 = view2.getMeasuredHeight();
                    }
                    else {
                        n22 = Util.dp(42.0);
                    }
                    final int n23 = Math.floorDiv(si2 - n22, 2) + n18;
                    final int n24 = n17 - Util.dp(4.0) - left - Math.floorDiv(Math.max(0, Util.dp(42.0) - n21), 2);
                    final int dp = Util.dp(n19);
                    final int dp2 = Util.dp(n20);
                    if (!b) {
                        final int l = n24 - n21 + dp;
                        final int m = n23 + dp2;
                        final int i2 = n24 + dp;
                        final int i3 = n23 + n22 + dp2;
                        rects.add(new Object[] { view2, l, m, i2, i3 });
                        view2.layout(l, m, i2, i3);
                        ((HashMap)contState).put("av_ax", dp);
                        array5 = new int[] { l, m, n21, n22 };
                        break Label_2370;
                    }
                    view2.setAlpha(0.0f);
                    view2.setVisibility(4);
                    rects.add(new Object[] { view2, 0, 0, 0, 0 });
                    view2.layout(0, 0, 0, 0);
                }
            }
            array5 = null;
        }
        final boolean b4 = visibility != 8 && !b;
        if (value != null) {
            final Object value5 = Reflect.get(value, "headerItem");
            if (value5 != null) {
                double n25;
                if (!b4 && (b || !ProfileTextTransition.profileOver(((HashMap)contState).get("bar_key")))) {
                    n25 = 1.0;
                }
                else {
                    n25 = 0.0;
                }
                ((HashMap)contState).put("hide_items", n25 == 0.0 && !b);
                if (Math.abs(((View)value5).getAlpha() - n25) > 0.01) {
                    ((View)value5).setAlpha((float)n25);
                }
            }
            else {
                ((HashMap)contState).put("hide_items", b4 && !b);
                ((HashMap)contState).put("lone", contState.b("hide_items"));
                if (contState.b("hide_items")) {
                    HeaderTouch.attachThreadClick(contState, view);
                }
            }
        }
        final boolean b5 = info.b("bubble") && value != null;
        final boolean b6 = backVisibleRight2 > 0;
        final int i4 = info.i("pad_idx", 2);
        double n26;
        if (i4 >= 0 && i4 < BackChip.CAP_PAD_VALUES.length) {
            n26 = BackChip.CAP_PAD_VALUES[i4];
        }
        else {
            n26 = 16.0;
        }
        int n27 = Util.dp(n26);
        if (n > 0) {
            n27 = Util.dp(22.0);
        }
        final int dp3 = Util.dp(info.i("margin", 12));
        int min;
        if (b4) {
            if (!rects.isEmpty()) {
                min = (int)((Object[])rects.get(rects.size() - 1))[1] - Util.dp(info.i("margin", 12) + 12);
            }
            else {
                min = width - dp3;
            }
        }
        else {
            final int a = width - Util.dp(info.i("margin", 12));
            final Double menuLeftInContainer = menuLeftInContainer(contState, view, b);
            min = a;
            if (menuLeftInContainer != null) {
                min = Math.min(a, (int)(double)menuLeftInContainer);
            }
        }
        int safeRight = min;
        int safeLeft;
        int n29;
        if ((backCounterReserve2 > 0 || backVisibleRight2 > 0) && !contState.b("lone")) {
            final boolean b7 = info.b("bubble") && info.b("adaptive");
            int a2;
            if (b7) {
                a2 = n27;
            }
            else {
                a2 = 0;
            }
            final int n28 = Math.max(backCounterReserve2, backVisibleRight2) + Util.dp(6.0) - left;
            int a3;
            if (title != null) {
                a3 = n2;
            }
            else {
                a3 = 0;
            }
            int b8;
            if (visibility2 != 8) {
                b8 = n3;
            }
            else {
                b8 = 0;
            }
            final int max = Math.max(a3, b8);
            int max2 = a2;
            if (b7) {
                max2 = a2;
                if (max > 0) {
                    max2 = a2;
                    if (max > safeRight - (n28 + a2)) {
                        max2 = Math.max(Util.dp(6.0), Math.min(a2, safeRight - n28 - max));
                    }
                }
            }
            safeLeft = Math.max(dp3, Math.min(max2 + n28, safeRight - Util.dp(96.0)));
            n29 = n28;
        }
        else {
            n29 = 0;
            safeLeft = dp3;
        }
        if (b5 && info.b("adaptive")) {
            int a4;
            if (title != null) {
                a4 = n2;
            }
            else {
                a4 = 0;
            }
            int b9;
            if (visibility2 != 8) {
                b9 = n3;
            }
            else {
                b9 = 0;
            }
            final int max3 = Math.max(a4, b9);
            final int n30 = safeRight - safeLeft;
            if (max3 > n30) {
                final int n31 = (int)Math.min((max3 - n30) / 2.0 + 1.0, Math.max(0, n27 - Util.dp(6.0)));
                final int a5 = safeLeft - n31;
                final int n32 = safeRight + n31;
                safeLeft = a5;
                safeRight = n32;
                if (n29 > 0) {
                    safeLeft = Math.max(a5, Util.dp(6.0) + n29);
                    safeRight = n32;
                }
            }
        }
        final Ctx ctx = new Ctx();
        ctx.title = title;
        ctx.subtitle = subtitle;
        ctx.w = width;
        ctx.height = height;
        ctx.st = contState;
        ctx.cfg = info;
        ctx.rects = rects;
        ctx.headerCenterLocal = headerCenterLocal;
        Util.dp(6.0);
        Util.dp(2.0);
        ctx.badgeTotal = 0;
        ctx.shift = ctx.badgeTotal / 2.0;
        ctx.safeLeft = safeLeft;
        ctx.safeRight = safeRight;
        ctx.maxAvailable = safeRight - safeLeft - ctx.badgeTotal;
        if (n > 0) {
            final double n33 = n / 2.0;
            ctx.bounds.add(new double[] { headerCenterLocal - n33, n33 + headerCenterLocal });
        }
        else if (title != null) {
            final boolean b10 = visibility2 != 8 && !b2;
            double n34;
            if (b10) {
                n34 = 1.3;
            }
            else {
                n34 = 11.0;
            }
            place(ctx, title, n11 + Util.dp(n34) - title.getPaddingTop(), tightBoxWidth, n2);
            if (contState.b("lone")) {
                final Object value6 = ((HashMap)contState).get("tl_two");
                ((HashMap)contState).put("tl_two", b10);
                if (value6 instanceof Boolean && (Boolean)value6 != b10) {
                    double n35;
                    if ((Boolean)value6) {
                        n35 = 1.3;
                    }
                    else {
                        n35 = 11.0;
                    }
                    final int dp4 = Util.dp(n35);
                    double n36;
                    if (b10) {
                        n36 = 1.3;
                    }
                    else {
                        n36 = 11.0;
                    }
                    final float n37 = (float)(dp4 - Util.dp(n36));
                    final float translationY = title.getTranslationY();
                    title.animate().cancel();
                    title.setTranslationY(n37 + translationY);
                    title.animate().translationY(0.0f).setDuration(280L).setInterpolator((TimeInterpolator)new DecelerateInterpolator(1.8f)).start();
                }
            }
            if (visibility2 != 8) {
                place(ctx, subtitle, n11 + Util.dp(24.0), tightBoxWidth2, n3);
            }
        }
        ((HashMap)contState).put("enabled", b5);
        ((HashMap)contState).put("has_back", b6);
        ArrayList<Object[]> value7;
        Cloneable cloneable3;
        if (b5 && width > 0) {
            View view5;
            double a8;
            double a9;
            if (info.b("adaptive") && !ctx.bounds.isEmpty()) {
                double min2 = ctx.bounds.get(0)[0];
                double max4 = ctx.bounds.get(0)[1];
                for (final double[] array6 : ctx.bounds) {
                    min2 = Math.min(min2, array6[0]);
                    max4 = Math.max(max4, array6[1]);
                }
                double max5 = n27;
                final double n38 = min2 - max5;
                final double n39 = max4 + max5;
                double n45;
                double n46;
                if (!ctx.anyScroll) {
                    final double n40 = max4 - min2;
                    final double max6 = Math.max(0.0, Math.max(n29, safeLeft - max5));
                    double n41;
                    if (b4) {
                        n41 = Math.min(width, (double)(menuPillLeftBar2 - left - Util.dp(6.0)));
                    }
                    else {
                        n41 = Math.min(width, ctx.safeRight + max5);
                    }
                    final double n42 = n41 - max6;
                    final double a6 = n40 + max5 * 2.0;
                    if (a6 > n42) {
                        max5 = Math.max(Util.dp(4.0), (n42 - n40) / 2.0);
                    }
                    final double max7 = Math.max(Math.max(max5 * 2.0 + n40, Math.min(a6, n42)), Math.min(n42, n40 + Util.dp(4.0) * 2.0));
                    final double n43 = (min2 + max4) / 2.0;
                    double n44;
                    if ((n44 = n43 - max7 / 2.0) + max7 > n41) {
                        n44 = n41 - max7;
                    }
                    if (n44 < max6) {
                        n45 = max6;
                    }
                    else {
                        n45 = n44;
                    }
                    n46 = n45 + max7;
                    final double a7 = (n45 + n46) / 2.0 - n43;
                    ArrayList list2 = rects;
                    View view4 = subtitle;
                    if (Math.abs(a7) >= 0.5) {
                        list2 = rects;
                        view4 = subtitle;
                        if (Math.abs(a7) < Util.dp(120.0)) {
                            final int n47 = (int)Math.rint(a7);
                            int n48 = 0;
                            while (true) {
                                list2 = rects;
                                view4 = subtitle;
                                if (n48 >= rects.size()) {
                                    break;
                                }
                                final Object[] array7 = rects.get(n48);
                                final Object o = array7[0];
                                if (o == title || o == subtitle) {
                                    final int i5 = (int)array7[1] + n47;
                                    final int i6 = (int)array7[3] + n47;
                                    ((View)array7[0]).layout(i5, (int)array7[2], i6, (int)array7[4]);
                                    rects.set(n48, new Object[] { array7[0], i5, array7[2], i6, array7[4] });
                                }
                                ++n48;
                            }
                        }
                    }
                    view5 = view4;
                    value7 = list2;
                }
                else {
                    n46 = n39;
                    n45 = n38;
                    value7 = rects;
                    view5 = subtitle;
                }
                final double n49 = Util.dp(96.0);
                a8 = n45;
                double n50 = n46;
                if (n46 - n45 < n49) {
                    final double n51 = (n45 + n46) / 2.0;
                    final double n52 = n49 / 2.0;
                    n50 = n51 + n52;
                    a8 = n51 - n52;
                }
                a9 = n50;
            }
            else {
                final Ctx ctx2 = ctx;
                a8 = ctx2.safeLeft;
                a9 = ctx2.safeRight;
                value7 = rects;
                view5 = subtitle;
            }
            final Ctx ctx3 = ctx;
            Cloneable cloneable2 = contState;
            double n53;
            final double a10 = n53 = Math.max(a8, 0.0);
            if (n29 > 0) {
                n53 = Math.max(a10, n29);
            }
            double n54;
            final double a11 = n54 = Math.min(a9, width);
            if (b4) {
                n54 = Math.min(a11, menuPillLeftBar2 - left - Util.dp(6.0));
            }
            View view6 = view5;
            if (ctx3.anyScroll) {
                final double n55 = (n53 + n54) / 2.0;
                Iterator<Object> iterator2 = ctx3.fitList.iterator();
                while (true) {
                    view6 = view5;
                    if (!iterator2.hasNext()) {
                        break;
                    }
                    final View next = (View)iterator2.next();
                    final double[] array8 = ctx3.vb.get(next);
                    if (array8 == null) {
                        continue;
                    }
                    final double a12 = n55 - (array8[0] + array8[1]) / 2.0;
                    if (Math.abs(a12) < 0.5) {
                        continue;
                    }
                    View view7;
                    Iterator iterator3;
                    if (Math.abs(a12) > Util.dp(120.0)) {
                        view7 = view5;
                        iterator3 = iterator2;
                    }
                    else {
                        final int n56 = (int)Math.rint(a12);
                        int n57 = 0;
                        while (true) {
                            iterator3 = iterator2;
                            view7 = view5;
                            if (n57 >= value7.size()) {
                                break;
                            }
                            final Object[] array9 = value7.get(n57);
                            if (array9[0] == next) {
                                final int i7 = (int)array9[1] + n56;
                                final int i8 = (int)array9[3] + n56;
                                next.layout(i7, (int)array9[2], i8, (int)array9[4]);
                                value7.set(n57, new Object[] { array9[0], i7, array9[2], i8, array9[4] });
                            }
                            ++n57;
                        }
                    }
                    iterator2 = iterator3;
                    view5 = view7;
                }
            }
            cloneable3 = cloneable2;
            if (ctx3.anyScroll) {
                cloneable3 = cloneable2;
                if (!ctx3.nfList.isEmpty()) {
                    final int dp5 = Util.dp(4.0);
                    int n58 = (int)Math.ceil(n53) + dp5;
                    int n59 = (int)Math.floor(n54) - dp5;
                    int n60 = n59 - n58;
                    cloneable3 = cloneable2;
                    if (n60 >= Util.dp(48.0)) {
                        Iterator<View> iterator4 = ctx3.nfList.iterator();
                        while (true) {
                            cloneable3 = cloneable2;
                            if (!iterator4.hasNext()) {
                                break;
                            }
                            final View view8 = iterator4.next();
                            int n61 = 0;
                            final HashMap hashMap2 = (HashMap)cloneable2;
                            final Iterator iterator5 = iterator4;
                            final int n62 = n59;
                            final int n63 = n58;
                            final int n64 = n60;
                            while (true) {
                                n60 = n64;
                                n58 = n63;
                                n59 = n62;
                                iterator4 = iterator5;
                                cloneable2 = hashMap2;
                                if (n61 >= value7.size()) {
                                    break;
                                }
                                final Object[] array10 = value7.get(n61);
                                if (array10[0] == view8) {
                                    final int scrollClipLeft = MarqueeControl.scrollClipLeft(view8);
                                    int n65;
                                    if (scrollClipLeft <= Util.dp(10.0) || (n65 = scrollClipLeft) > Util.dp(48.0)) {
                                        n65 = 0;
                                    }
                                    MarqueeFade.setShift(view8, n65);
                                    MarqueeFade.setClipLeft(view8, n65);
                                    final int scrollClipRight = MarqueeControl.scrollClipRight(view8);
                                    int n66;
                                    if (scrollClipRight <= Util.dp(10.0) || (n66 = scrollClipRight) > Util.dp(60.0)) {
                                        n66 = 0;
                                    }
                                    int dp6 = n66;
                                    if (n65 > 0 && (dp6 = n66) < Util.dp(26.0)) {
                                        dp6 = Util.dp(26.0);
                                    }
                                    final int n67 = dp6 + n65;
                                    MarqueeFade.setShiftRight(view8, n67);
                                    final int textLaidW = TextFit.textLaidW(view8);
                                    int i9;
                                    int n70;
                                    if (textLaidW > 0 && n64 >= textLaidW - Util.dp(2.0)) {
                                        final int n68 = n64 - Math.max(Util.dp(48.0), textLaidW - Util.dp(14.0));
                                        final int n69 = n68 / 2;
                                        i9 = n63 + n69;
                                        n70 = n62 - (n68 - n69);
                                    }
                                    else {
                                        i9 = n63;
                                        n70 = n62;
                                    }
                                    view8.measure(ms(n70 - i9 + n67, 1073741824), ms(ctx3.height, Integer.MIN_VALUE));
                                    final int intValue = (int)array10[2];
                                    final int i10 = n70 + n67;
                                    view8.layout(i9, intValue, i10, (int)array10[4]);
                                    value7.set(n61, new Object[] { view8, i9, array10[2], i10, array10[4] });
                                }
                                ++n61;
                            }
                        }
                    }
                }
            }
            final Iterator<double[]> iterator6 = ctx3.bounds.iterator();
            double[] array11 = null;
            while (iterator6.hasNext()) {
                final double[] array12 = iterator6.next();
                if (array11 == null) {
                    array11 = new double[] { array12[0], array12[1] };
                }
                else {
                    array11 = new double[] { Math.min(array11[0], array12[0]), Math.max(array11[1], array12[1]) };
                }
            }
            ((HashMap)cloneable3).put("cy", Double.valueOf(n18 + si2 / 2.0));
            final boolean b11 = !((StateMap)cloneable3).b("first");
            ((HashMap)cloneable3).put("first", Boolean.FALSE);
            final Object value8 = ((HashMap)cloneable3).get("bar_key");
            StateMap stateMap;
            if (value8 != null) {
                stateMap = StateRegistry.BARS.get(value8);
            }
            else {
                stateMap = null;
            }
            double n71;
            if (stateMap != null && (stateMap.d("sfe", 0.0) > 0.002 || "close".equals(((HashMap)cloneable3).get((Object)"snap_mode")) || "settle".equals(((HashMap)cloneable3).get((Object)"snap_mode")))) {
                n71 = 230.0;
            }
            else {
                n71 = 380.0;
            }
            if (((StateMap)cloneable3).b("ready") && ((HashMap)cloneable3).get("cap_l") != null && ((HashMap)cloneable3).get("cap_r") != null) {
                final double d = ((StateMap)cloneable3).d("cap_l", n53);
                final double d2 = ((StateMap)cloneable3).d("cap_r", n54);
                if (Math.abs(n53 - d) < Util.dp(3.0)) {
                    n53 = d;
                }
                if (Math.abs(n54 - d2) < Util.dp(3.0)) {
                    n54 = d2;
                }
            }
            ((HashMap)cloneable3).put("cap_l", n53);
            ((HashMap)cloneable3).put("cap_r", n54);
            ((StateMap)cloneable3).anim("al").to(n53, b11, n71);
            ((StateMap)cloneable3).anim("ar").to(n54, b11, n71);
            ((HashMap)cloneable3).put("ready", Boolean.TRUE);
            final Object value9 = ((HashMap)cloneable3).get("bar");
            if (value9 != null) {
                ((View)value9).invalidate();
                subtitle = view6;
            }
            else {
                view.invalidate();
                subtitle = view6;
            }
        }
        else {
            value7 = rects;
            cloneable3 = contState;
        }
        if (array5 != null && visibility != 8) {
            layoutBadges(view, (StateMap)cloneable3, value7, array5[0], array5[1], array5[2], array5[3]);
        }
        ((HashMap)cloneable3).put("rects", value7);
        ((HashMap)cloneable3).put("sig", (Object)array);
        ((HashMap)cloneable3).put("scroll_views", ctx.svList);
        ((HashMap)cloneable3).put("fit_views", ctx.fitList);
        ((HashMap)cloneable3).put("live", HeaderAvatar.liveSig((StateMap)cloneable3, title, subtitle, view2));
    }
    
    static boolean inPreview(StateMap stateMap) {
        final boolean b = false;
        final Object value = ((HashMap)stateMap).get("bar_key");
        if (value != null) {
            stateMap = StateRegistry.BARS.get(value);
        }
        else {
            stateMap = null;
        }
        boolean b2 = b;
        if (stateMap != null) {
            b2 = b;
            if (stateMap.b("preview")) {
                b2 = true;
            }
        }
        return b2;
    }
    
    public static int install() {
        int n;
        if (Reflect.cls("org.telegram.ui.Components.ChatAvatarContainer") != null) {
            n = Hooks.allCtors("org.telegram.ui.Components.ChatAvatarContainer", new HeaderLayoutHooks.CtorHook()) + 0 + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "updateSubtitle", new HeaderLayoutHooks.UpdateSubtitleHook()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "setTypingAnimation", new HeaderLayoutHooks.UpdateSubtitleHook()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "setSubtitle", new HeaderLayoutHooks.UpdateSubtitleHook()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "updateCurrentConnectionState", new HeaderLayoutHooks.UpdateSubtitleHook()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "setTitle", new HeaderLayoutHooks.UpdateSubtitleHook()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "onMeasure", new HeaderLayoutHooks.OnMeasureReplacement()) + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "onLayout", new HeaderLayoutHooks.OnLayoutReplacement());
        }
        else {
            n = 0;
        }
        int n2 = n;
        if (Reflect.cls("org.telegram.ui.ProfileActivity") != null) {
            n2 = n + Hooks.all("org.telegram.ui.ProfileActivity", "onFragmentCreate", new HeaderLayoutHooks.ProfileLifeHook(true)) + Hooks.all("org.telegram.ui.ProfileActivity", "onFragmentDestroy", new HeaderLayoutHooks.ProfileLifeHook(false));
        }
        int n3 = n2;
        if (Reflect.cls("com.exteragram.messenger.utils.ui.ChatSearchFilterUiHelper") != null) {
            n3 = n2 + Hooks.all("com.exteragram.messenger.utils.ui.ChatSearchFilterUiHelper", "getButtonLeftMargin", new HeaderLayoutHooks.SearchGridHook(false)) + Hooks.all("com.exteragram.messenger.utils.ui.ChatSearchFilterUiHelper", "getCountTextLeftMargin", new HeaderLayoutHooks.SearchGridHook(true));
        }
        return n3;
    }
    
    public static void layoutBadges(final Object o, final StateMap stateMap, final ArrayList list, final int n, final int n2, int a, int n3) {
        final double roundFrac = HeaderAvatar.roundFrac(stateMap, (View)((HashMap)stateMap).get("avatar"));
        final double n4 = Math.min(a, n3) / 2.0;
        final double n5 = n;
        final double n6 = a / 2.0;
        final double n7 = n2;
        final double n8 = n3 / 2.0;
        a = 0;
        while (true) {
            final String[] badge_NAMES = HeaderLayout.BADGE_NAMES;
            if (a >= badge_NAMES.length) {
                break;
            }
            final Object value = Reflect.get(o, badge_NAMES[a]);
            if (value instanceof View) {
                final View view = (View)value;
                if (view.getMeasuredWidth() <= 0 || view.getMeasuredHeight() <= 0) {
                    final int[] badge_SZ = HeaderLayout.BADGE_SZ;
                    view.measure(ms(Util.dp(badge_SZ[a]), 1073741824), ms(Util.dp(badge_SZ[a]), 1073741824));
                }
                final int measuredWidth = view.getMeasuredWidth();
                final int measuredHeight = view.getMeasuredHeight();
                final double[][] badge_OFF = HeaderLayout.BADGE_OFF;
                int i = n + Util.dp(badge_OFF[a][0]);
                n3 = n2 + Util.dp(badge_OFF[a][1]);
                if (roundFrac < 0.999) {
                    final double[] edgePush = HeaderAvatar.edgePush(i + view.getPaddingLeft() + (measuredWidth - view.getPaddingLeft() - view.getPaddingRight()) / 2.0 - (n5 + n6), n3 + view.getPaddingTop() + (measuredHeight - view.getPaddingTop() - view.getPaddingBottom()) / 2.0 - (n7 + n8), n4, roundFrac);
                    i += (int)Math.round(edgePush[0]);
                    n3 += (int)Math.round(edgePush[1]);
                }
                final int j = i + measuredWidth;
                final int k = n3 + measuredHeight;
                view.layout(i, n3, j, k);
                list.add(new Object[] { view, i, n3, j, k });
            }
            ++a;
        }
    }
    
    public static void measureBadges(final Object o) {
        int n = 0;
        while (true) {
            final String[] badge_NAMES = HeaderLayout.BADGE_NAMES;
            if (n >= badge_NAMES.length) {
                break;
            }
            final Object value = Reflect.get(o, badge_NAMES[n]);
            if (value instanceof View) {
                final View view = (View)value;
                final int[] badge_SZ = HeaderLayout.BADGE_SZ;
                view.measure(ms(Util.dp(badge_SZ[n]), 1073741824), ms(Util.dp(badge_SZ[n]), 1073741824));
            }
            ++n;
        }
    }
    
    public static int menuItemsW(final StateMap stateMap, Object value) {
        int si;
        if (value != null) {
            si = si(Reflect.call(value, "getItemsWidth", new Object[0]));
        }
        else {
            si = 0;
        }
        if (si <= 0) {
            return si;
        }
        if ((stateMap == null || !stateMap.b("saved")) && stateMap != null && stateMap.b("hide_items")) {
            return 0;
        }
        value = null;
        Object value2;
        if (stateMap != null) {
            value2 = ((HashMap)stateMap).get("parent");
        }
        else {
            value2 = null;
        }
        if (value2 != null) {
            value = Reflect.get(value2, "editTextItem");
        }
        int max = si;
        if (value != null) {
            max = si;
            if (HeaderAvatar.itemVis(value) == 0) {
                max = Math.max(0, si - Util.dp(48.0));
            }
        }
        return max;
    }
    
    public static Double menuLeftInContainer(final StateMap stateMap, final Object o, final boolean b) {
        if (!CapsuleClamp.menuReserveApplies(inPreview(stateMap))) {
            return null;
        }
        final View view = (View)((HashMap)stateMap).get("bar");
        final Object value = ((HashMap)stateMap).get("menu");
        if (view == null) {
            return null;
        }
        Object value2;
        if ((value2 = value) == null) {
            value2 = Reflect.get(view, "menu");
            stateMap.put("menu", value2);
        }
        final int dp = Util.dp(46.0);
        final int dp2 = Util.dp(6.0);
        final int n = 0;
        int menuItemsW = 0;
        int savedMenuPx;
        if (b) {
            if (value2 != null) {
                menuItemsW = menuItemsW(stateMap, value2);
            }
            savedMenuPx = LiquidPress.savedMenuPx(menuItemsW);
        }
        else {
            savedMenuPx = n;
            if (value2 != null) {
                savedMenuPx = menuItemsW(stateMap, value2) - Util.dp(2.0);
            }
        }
        if (savedMenuPx <= 0) {
            return null;
        }
        return view.getWidth() - Math.max(dp, savedMenuPx) - dp2 * 2 - (((View)o).getLeft() + (double)((View)o).getTranslationX()) - Util.dp(8.0);
    }
    
    public static int menuPillLeftBar(final StateMap stateMap, final boolean b, int b2) {
        final View view = (View)((HashMap)stateMap).get("bar");
        int width;
        if (view != null) {
            width = view.getWidth();
        }
        else {
            width = b2;
        }
        if (!CapsuleClamp.menuReserveApplies(inPreview(stateMap))) {
            return width;
        }
        final Object value = ((HashMap)stateMap).get("menu");
        Object value2;
        if ((value2 = value) == null) {
            value2 = value;
            if (view != null) {
                value2 = Reflect.get(view, "menu");
                stateMap.put("menu", value2);
            }
        }
        final int dp = Util.dp(46.0);
        final int dp2 = Util.dp(6.0);
        b2 = 0;
        final int n = 0;
        if (b) {
            b2 = n;
            if (value2 != null) {
                b2 = menuItemsW(stateMap, value2);
            }
            b2 = LiquidPress.savedMenuPx(b2);
        }
        else if (value2 != null) {
            b2 = menuItemsW(stateMap, value2) - Util.dp(2.0);
        }
        return width - Math.max(dp, b2) - dp2;
    }
    
    public static int ms(final int n, final int n2) {
        return View.MeasureSpec.makeMeasureSpec(n, n2);
    }
    
    public static void place(final Ctx ctx, final View view, final int i, int n, int n2) {
        if (view != null) {
            if (ctx.maxAvailable > 0) {
                if (view == ctx.title) {
                    TextFit.raiseIcons(view);
                }
                view.measure(ms(Math.max(ctx.w, 1) * 2, Integer.MIN_VALUE), ms(Math.max(ctx.height, 1), Integer.MIN_VALUE));
                if (view == ctx.subtitle) {
                    TextFit.wideProbe(view, Math.max(ctx.w, 1));
                }
                final int exactW = TextFit.exactW(view);
                int n3;
                if (exactW > 0) {
                    n3 = exactW;
                }
                else {
                    n3 = n2;
                }
                int n4 = n3;
                if (view == ctx.subtitle) {
                    final int[] geoCols = TextFit.geoCols(view);
                    n4 = n3;
                    if (geoCols != null) {
                        final int n5 = geoCols[1];
                        final int n6 = geoCols[0];
                        if (n5 - n6 + 1 > (n4 = n3)) {
                            n4 = n5 - n6 + 1;
                        }
                    }
                }
                String s;
                if (view == ctx.subtitle) {
                    s = "fit_s";
                }
                else {
                    s = "fit_t";
                }
                final boolean b = ctx.st.get(s) == null || ctx.st.b(s);
                final int[] geoCols2 = TextFit.geoCols(view);
                int n7;
                if (geoCols2 != null) {
                    n7 = geoCols2[1] - geoCols2[0] + 1;
                }
                else {
                    n7 = 0;
                }
                if (n7 <= 0) {
                    n7 = n4;
                }
                boolean b2 = false;
                Label_0311: {
                    if (n7 > 0) {
                        int maxAvailable;
                        if (b) {
                            maxAvailable = ctx.maxAvailable;
                        }
                        else {
                            maxAvailable = ctx.maxAvailable - Util.dp(8.0);
                        }
                        if (n7 <= maxAvailable) {
                            b2 = true;
                            break Label_0311;
                        }
                    }
                    b2 = false;
                }
                ((HashMap)ctx.st).put(s, b2);
                final boolean b3 = ctx.cfg.b("scrolling");
                double n13;
                double n14;
                if (b2) {
                    ctx.fitList.add(view);
                    MarqueeControl.resetMarquee(view);
                    final double headerCenterLocal = ctx.headerCenterLocal;
                    final double shift = ctx.shift;
                    final double n8 = n4;
                    double n9;
                    if (n8 + (n9 = headerCenterLocal + shift - n8 / 2.0) > ctx.safeRight) {
                        n9 = ctx.safeRight - n4;
                    }
                    double n10 = n9;
                    if (n9 < ctx.safeLeft + ctx.badgeTotal) {
                        n10 = ctx.safeLeft + ctx.badgeTotal;
                    }
                    final int n11 = view.getPaddingLeft() + view.getPaddingRight() + n4;
                    double n12;
                    if (view == ctx.subtitle) {
                        n12 = 16.0;
                    }
                    else {
                        n12 = 4.0;
                    }
                    double max;
                    if (n10 + (max = Math.max(n, Util.dp(n12) + n11)) > ctx.safeRight) {
                        max = Math.max(n11 + Util.dp(2.0), ctx.safeRight - n10);
                    }
                    MarqueeFade.mark(view, false);
                    TextFit.setFadeWidth(view, 0);
                    if (Reflect.has(view, "setScrollNonFitText", 1)) {
                        Reflect.call(view, "setScrollNonFitText", Boolean.FALSE);
                    }
                    n13 = max;
                    n14 = n10;
                    if (Reflect.has(view, "setScrolling", 1)) {
                        Reflect.call(view, "setScrolling", Boolean.FALSE);
                        n13 = max;
                        n14 = n10;
                    }
                }
                else {
                    ctx.anyScroll = true;
                    ctx.nfList.add(view);
                    n14 = ctx.safeLeft + ctx.badgeTotal;
                    n13 = ctx.maxAvailable;
                    if (b3) {
                        if (MarqueeFade.mark(view, true)) {
                            n = 0;
                        }
                        else {
                            n = Util.dp(12.0);
                        }
                    }
                    else {
                        n = 0;
                        MarqueeFade.mark(view, false);
                    }
                    TextFit.setFadeWidth(view, n);
                    if (!b3) {
                        MarqueeControl.resetMarquee(view);
                    }
                    if (Util.now() - ctx.st.d("marq_hold_t", 0.0) < 4000.0) {
                        n = 1;
                    }
                    else {
                        n = 0;
                    }
                    if (Reflect.has(view, "setScrollNonFitText", 1)) {
                        Reflect.call(view, "setScrollNonFitText", b3);
                    }
                    if (Reflect.has(view, "setScrolling", 1)) {
                        Reflect.call(view, "setScrolling", b3 && n == 0);
                    }
                    if (b3) {
                        ctx.svList.add(view);
                        HeaderAvatar.zeroScrollDelay(view);
                    }
                }
                view.measure(ms((int)n13, 1073741824), ms(ctx.height, Integer.MIN_VALUE));
                int n15 = (int)n14;
                final double n16 = n13 + n14;
                int n17 = (int)n16;
                final int j = view.getMeasuredHeight() + i;
                view.layout(n15, i, n17, j);
                double v = 0.0;
                double n22 = 0.0;
                int k = 0;
                Label_1284: {
                    if (b2) {
                        final int[] extent = TextFit.extent(view, view == ctx.subtitle);
                        if (extent != null && extent[1] >= extent[0]) {
                            final double headerCenterLocal2 = ctx.headerCenterLocal;
                            final double shift2 = ctx.shift;
                            v = extent[0] + n15;
                            final double n18 = extent[1] + n15 + 1;
                            final double n19 = headerCenterLocal2 + shift2 - (v + n18) / 2.0;
                            final double n20 = ctx.safeLeft + ctx.badgeTotal;
                            double a = n19;
                            if (v + n19 < n20) {
                                a = n20 - v;
                            }
                            if (n18 + a > ctx.safeRight) {
                                a = ctx.safeRight - n18;
                            }
                            if (Math.abs(a) >= 0.5 && Math.abs(a) < Util.dp(80.0)) {
                                n = (int)Math.rint(a);
                                n15 += n;
                                n17 += n;
                                view.layout(n15, i, n17, j);
                                final double n21 = n;
                                v += n21;
                                n22 = n18 + n21;
                            }
                            else {
                                n22 = n18;
                            }
                            n = n15;
                            k = n17;
                            break Label_1284;
                        }
                        n = n15;
                        k = n17;
                        if (view == ctx.subtitle) {
                            n = Util.dp(TextFit.statusShiftDp(view));
                            int n23 = n15;
                            int n24 = n17;
                            if (n != 0) {
                                n23 = n15 + n;
                                n24 = n17 + n;
                                view.layout(n23, i, n24, j);
                            }
                            final int probeCenterDelta = TextFit.probeCenterDelta(view, n23, ctx.headerCenterLocal + ctx.shift);
                            n = n23;
                            k = n24;
                            if (probeCenterDelta != 0) {
                                n = n23 + probeCenterDelta;
                                k = n24 + probeCenterDelta;
                                view.layout(n, i, k, j);
                            }
                        }
                    }
                    else {
                        k = n17;
                        n = n15;
                    }
                    n22 = Double.NaN;
                    v = Double.NaN;
                }
                if (b2) {
                    if (Double.isNaN(v)) {
                        final double n25 = n;
                        final double n26 = n4 / 2.0 + n25;
                        if (exactW > 0) {
                            n2 = Math.max(n4, Math.min(n2, Util.dp(4.0) + n4));
                        }
                        else {
                            n2 = Math.max(n2, n4);
                        }
                        final double n27 = n2 / 2.0;
                        v = n26 - n27;
                        n22 = n27 + n26;
                        ctx.textLr.add(new double[] { n25, n4 + n });
                    }
                    else {
                        ctx.textLr.add(new double[] { v, n22 });
                    }
                    ctx.bounds.add(new double[] { v, n22 });
                    ctx.vb.put(view, new double[] { v, n22 });
                }
                else {
                    ctx.textLr.add(new double[] { n14, n16 });
                    ctx.bounds.add(new double[] { n14, n16 });
                }
                ctx.rects.add(new Object[] { view, n, i, k, j });
            }
        }
    }
    
    public static boolean profIsOwn(final Object o) {
        final long abs = Math.abs(((Number)Reflect.call(o, "getDialogId", new Object[0])).longValue());
        final Iterator iterator = new ArrayList(StateRegistry.BARS.values()).iterator();
        boolean b = false;
        while (iterator.hasNext()) {
            final StateMap stateMap = (StateMap)iterator.next();
            final Object value = ((HashMap)stateMap).get("parent");
            if (value != null && !stateMap.b("preview")) {
                if (!stateMap.b("enabled")) {
                    continue;
                }
                if (Math.abs(((Number)Reflect.call(value, "getDialogId", new Object[0])).longValue()) == abs) {
                    return true;
                }
                b = true;
            }
        }
        return b ^ true;
    }
    
    public static void registerBar(final StateMap stateMap, final Object value, final Object value2, final StateMap stateMap2) {
        final View view = (View)((View)value).getParent();
        if (view == null) {
            return;
        }
        ((HashMap)stateMap).put("bar", view);
        final int hashCode = view.hashCode();
        ((HashMap)stateMap).put("bar_key", hashCode);
        final StateMap stateMap3 = StateRegistry.BARS.get(hashCode);
        StateMap value3 = null;
        Label_0703: {
            if (stateMap3 != null) {
                value3 = stateMap3;
                if (((HashMap)stateMap3).get("cont") == value) {
                    break Label_0703;
                }
            }
            if (StateRegistry.BARS.size() > 24) {
                for (final StateMap stateMap4 : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
                    if (((HashMap)stateMap4).get("chip") != null) {
                        BackChip.hideChipView((View)((HashMap)stateMap4).get("chip"));
                    }
                }
                StateRegistry.BARS.clear();
            }
            BackChip.purgeChips(view, null);
            int i = 0;
            final boolean truthy = StateMap.truthy(Reflect.call(value2, "isInPreviewMode", new Object[0]));
            value3 = new StateMap();
            ((HashMap)value3).put("cont", value);
            ((HashMap)value3).put("cst", stateMap);
            ((HashMap)value3).put("parent", value2);
            ((HashMap)value3).put("preview", truthy);
            ((HashMap)value3).put("bub", new StateMap());
            ((HashMap)value3).put("backh", new StateMap());
            ((HashMap)value3).put("bar_t", 0.0);
            ((HashMap)value3).put("back", null);
            ((HashMap)value3).put("stock", null);
            ((HashMap)value3).put("stock_tried", Boolean.FALSE);
            ((HashMap)value3).put("hidden", Boolean.FALSE);
            ((HashMap)value3).put("moved", Boolean.FALSE);
            ((HashMap)value3).put("extra", new SpringAnim(0.0, 460.0, 0.6, 0.68));
            ((HashMap)value3).put("count", 0);
            ((HashMap)value3).put("last", 0);
            ((HashMap)value3).put("t_count", 0.0);
            ((HashMap)value3).put("fade", new SpringAnim(255.0, 380.0, 0.6, 1.0));
            ((HashMap)value3).put("pulse", new SpringAnim(1.0, 900.0, 5.0E-4, 0.33));
            ((HashMap)value3).put("hide_until", 0.0);
            ((HashMap)value3).put("reg_t", Util.now());
            ((HashMap)value3).put("bar", view);
            ((HashMap)value3).put("last_draw", 0.0);
            ((HashMap)value3).put("chip", null);
            ((HashMap)value3).put("chip_on", Boolean.FALSE);
            ((HashMap)value3).put("chip_n", 0);
            ((HashMap)value3).put("raw", 0);
            ((HashMap)value3).put("rk", null);
            ((HashMap)value3).put("bd_h", null);
            ((HashMap)value3).put("trk_t", 0.0);
            final StateMap stateMap5 = BackChip.PLAIN.remove(hashCode);
            if (stateMap5 != null) {
                while (i < 5) {
                    final String key = (new String[] { "real", "blank", "blank_h", "bd_h", "arrow_broken" })[i];
                    if (((HashMap)stateMap5).get(key) != null) {
                        ((HashMap)value3).put(key, ((HashMap)stateMap5).get(key));
                    }
                    ++i;
                }
            }
            StateRegistry.BARS.put(hashCode, value3);
        }
        ((HashMap)value3).put("cst", stateMap);
        ((HashMap)value3).put("enabled", ((HashMap)stateMap2).get("bubble"));
    }
    
    public static void releaseHeader(final StateMap stateMap, final View view, Object value) {
        if (stateMap.b("stock_done")) {
            return;
        }
        ((HashMap)stateMap).put("stock_done", Boolean.TRUE);
        final View view2 = (View)((HashMap)stateMap).get("avatar");
        final int n = 0;
        if (view2 != null) {
            rest(view2);
            if (view2.getVisibility() == 4) {
                view2.setVisibility(0);
            }
        }
        rest((View)((HashMap)stateMap).get("title"));
        rest((View)((HashMap)stateMap).get("subtitle"));
        for (int i = 0; i < 4; ++i) {
            final Object value2 = Reflect.get(view, (new String[] { "communityItem", "timeItem", "starBgItem", "starFgItem" })[i]);
            if (value2 instanceof View) {
                final View view3 = (View)value2;
                view3.setTranslationX(0.0f);
                view3.setTranslationY(0.0f);
                view3.setScaleX(1.0f);
                view3.setScaleY(1.0f);
            }
        }
        final Object value3 = ((HashMap)stateMap).get("parent");
        Object value4;
        if (value3 != null) {
            value4 = Reflect.get(value3, "headerItem");
        }
        else {
            value4 = null;
        }
        if (value4 instanceof View && ((View)value4).getAlpha() < 0.99f) {
            ((View)value4).setAlpha(1.0f);
        }
        if (value != null) {
            value = Reflect.get(value, "menu");
        }
        else {
            value = null;
        }
        if (value instanceof ViewGroup) {
            final ViewGroup viewGroup = (ViewGroup)value;
            for (int j = n; j < viewGroup.getChildCount(); ++j) {
                final View child = viewGroup.getChildAt(j);
                if (child.getVisibility() == 0 && child.getAlpha() < 0.99f) {
                    child.setAlpha(1.0f);
                }
            }
        }
        view.setTranslationX(0.0f);
        view.setTranslationY(0.0f);
        ((HashMap)stateMap).put("hide_items", Boolean.FALSE);
        ((HashMap)stateMap).put("lone", Boolean.FALSE);
        ((HashMap)stateMap).put("snap_a", 0.0);
        stateMap.put("snap_mode", null);
        stateMap.put("sig", null);
        stateMap.put("live", null);
        stateMap.put("rects", null);
    }
    
    private static void rest(final View view) {
        if (view == null) {
            return;
        }
        view.setTranslationX(0.0f);
        view.setTranslationY(0.0f);
        view.setScaleX(1.0f);
        view.setScaleY(1.0f);
        view.setAlpha(1.0f);
    }
    
    public static void setMD(final Object o, final int i, final int j) {
        Reflect.call(o, "setMeasuredDimension", i, j);
    }
    
    public static int si(final Object o) {
        return Util.safeInt(o, 0);
    }
    
    public static void stockLayout(Object value) {
        final Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.ActionBar");
        final Class<?> cls2 = Reflect.cls("org.telegram.messenger.AndroidUtilities");
        final Object value2 = Reflect.get(value, "titleTextView");
        final Object value3 = Reflect.get(value, "subtitleTextView");
        final View view = (View)Reflect.get(value, "avatarImageView");
        final int safeInt = Util.safeInt(Reflect.get(value, "leftPadding"), Util.dp(8.0));
        final int safeInt2 = Util.safeInt(Reflect.get(value, "rightAvatarPadding"), 0);
        final boolean truthy = StateMap.truthy(Reflect.get(value, "glassMode"));
        final Object value4 = Reflect.get(value, "occupyStatusBar");
        final boolean b = value4 == null || StateMap.truthy(value4);
        final int si = si(Reflect.callStatic(cls, "getCurrentActionBarHeight", new Object[0]));
        int si2;
        if (b) {
            si2 = si(Reflect.getStatic(cls2, "statusBarHeight"));
        }
        else {
            si2 = 0;
        }
        final int measuredHeight = view.getMeasuredHeight();
        final int measuredWidth = view.getMeasuredWidth();
        final int n = Math.floorDiv(si - measuredHeight - 2, 2) + si2;
        double n2;
        if (truthy) {
            n2 = 23.66;
        }
        else {
            n2 = 24.0;
        }
        final int n3 = Util.dp(n2) + n;
        final int n4 = safeInt + 1;
        final int n5 = n + 1;
        view.layout(n4, n5, measuredWidth + n4, measuredHeight + n5);
        double n6;
        if (view.getVisibility() == 0) {
            if (truthy) {
                n6 = 49.66;
            }
            else {
                n6 = 55.0;
            }
        }
        else if (truthy) {
            n6 = 13.0;
        }
        else {
            n6 = 1.0;
        }
        final int n7 = Util.dp(n6) + safeInt + safeInt2;
        final View view2 = (View)value2;
        final int measuredWidth2 = view2.getMeasuredWidth();
        final int paddingTop = view2.getPaddingTop();
        final int paddingBottom = view2.getPaddingBottom();
        final int si3 = si(Reflect.call(value2, "getTextHeight", new Object[0]));
        double n8;
        if (value3 != null && ((View)value3).getVisibility() == 8) {
            n8 = 11.0;
        }
        else {
            n8 = 1.66;
        }
        final int dp = Util.dp(n8);
        view2.layout(n7, n + dp - paddingTop, measuredWidth2 + n7, si3 + n + dp - paddingTop + paddingBottom);
        final View view3 = (View)Reflect.get(value, "communityItem");
        if (view3 != null) {
            final int n9 = Util.dp(29.0) + safeInt;
            final int n10 = Util.dp(27.33) + n;
            view3.layout(n9, n10, view3.getMeasuredWidth() + n9, view3.getMeasuredHeight() + n10);
        }
        final View view4 = (View)Reflect.get(value, "timeItem");
        if (view4 != null) {
            final int n11 = Util.dp(19.333) + safeInt;
            final int n12 = n - Util.dp(8.0);
            view4.layout(n11, n12, view4.getMeasuredWidth() + n11, view4.getMeasuredHeight() + n12);
        }
        for (int i = 0; i < 2; ++i) {
            final View view5 = (View)Reflect.get(value, (new String[] { "starBgItem", "starFgItem" })[i]);
            if (view5 != null) {
                final int n13 = Util.dp(28.0) + safeInt;
                final int n14 = Util.dp(24.0) + n;
                view5.layout(n13, n14, view5.getMeasuredWidth() + n13, view5.getMeasuredHeight() + n14);
            }
        }
        if (value3 != null) {
            final View view6 = (View)value3;
            view6.layout(n7, n3, view6.getMeasuredWidth() + n7, si(Reflect.call(value3, "getTextHeight", new Object[0])) + n3);
        }
        else {
            value = Reflect.get(value, "animatedSubtitleTextView");
            if (value != null) {
                final View view7 = (View)value;
                view7.layout(n7, n3, view7.getMeasuredWidth() + n7, si(Reflect.call(value, "getTextHeight", new Object[0])) + n3);
            }
        }
    }
    
    public static void stockMeasure(final Object o, int i, final int n) {
        final Object value = Reflect.get(o, "titleTextView");
        final Object value2 = Reflect.get(o, "subtitleTextView");
        final View view = (View)Reflect.get(o, "avatarImageView");
        final Object value3 = Reflect.get(o, "avatarSizeInDp");
        int n2 = 42;
        final int safeInt = Util.safeInt(value3, 42);
        if (safeInt != 0) {
            n2 = safeInt;
        }
        final int size = View.MeasureSpec.getSize(i);
        final int n3 = 0;
        if (value != null) {
            i = ((View)value).getPaddingRight();
        }
        else {
            i = 0;
        }
        final int n4 = size + i;
        if (view != null && view.getVisibility() == 0) {
            i = 54;
        }
        else {
            i = 0;
        }
        i = n4 - Util.dp(i + 16);
        if (view != null) {
            final double n5 = n2;
            view.measure(ms(Util.dp(n5) - 2, 1073741824), ms(Util.dp(n5) - 2, 1073741824));
        }
        if (value != null) {
            ((View)value).measure(ms(i, Integer.MIN_VALUE), ms(Util.dp(32.0), Integer.MIN_VALUE));
        }
        if (value2 != null) {
            ((View)value2).measure(ms(i, Integer.MIN_VALUE), ms(Util.dp(20.0), Integer.MIN_VALUE));
        }
        else {
            final Object value4 = Reflect.get(o, "animatedSubtitleTextView");
            if (value4 != null) {
                ((View)value4).measure(ms(i, 1073741824), ms(Util.dp(20.0), Integer.MIN_VALUE));
            }
        }
        final int[] array = { 14, 34, 20, 20 };
        Object value5;
        for (i = n3; i < 4; ++i) {
            value5 = Reflect.get(o, (new String[] { "communityItem", "timeItem", "starBgItem", "starFgItem" })[i]);
            if (value5 != null) {
                ((View)value5).measure(ms(Util.dp(array[i]), 1073741824), ms(Util.dp(array[i]), 1073741824));
            }
        }
        setMD(o, n4, View.MeasureSpec.getSize(n));
    }
    
    public static boolean stockMode() {
        return StateRegistry.CFG_RAW.b("bubble", true) ^ true;
    }
    
    public static boolean subEmptyText(final View view, final int n) {
        final boolean b = true;
        if (view != null && n != 8) {
            final Object call = Reflect.call(view, "getText", new Object[0]);
            boolean b2 = b;
            if (call != null) {
                b2 = (String.valueOf(call).trim().length() == 0 && b);
            }
            return b2;
        }
        return true;
    }
    
    public static final class Ctx
    {
        public boolean anyScroll;
        public int badgeTotal;
        public ArrayList<double[]> bounds;
        public StateMap cfg;
        public ArrayList<Object> fitList;
        public double headerCenterLocal;
        public int height;
        public int maxAvailable;
        public final ArrayList<View> nfList;
        public ArrayList<Object[]> rects;
        public int safeLeft;
        public int safeRight;
        public double shift;
        public StateMap st;
        public View subtitle;
        public ArrayList<Object> svList;
        public ArrayList<double[]> textLr;
        public View title;
        public HashMap<View, double[]> vb;
        public int w;
        
        public Ctx() {
            this.vb = new HashMap<View, double[]>();
            this.fitList = new ArrayList<Object>();
            this.nfList = new ArrayList<View>();
            this.svList = new ArrayList<Object>();
            this.bounds = new ArrayList<double[]>();
            this.textLr = new ArrayList<double[]>();
        }
    }
}
