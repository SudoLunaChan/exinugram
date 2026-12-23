package com.itsrin.iosexp.chat;

import android.view.View;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GiftButton {

    public static final class Update extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (GiftButton.on()) {
                    GiftButton.hide(methodHookParam.thisObject);
                }
            } catch (Throwable thp1) {
                Util.err("gift_hide", thp1);
            }
        }
    }

    private GiftButton() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void hide(Object obj) {
        Object obj2 = Reflect.get(obj, "giftButton");
        if (obj2 instanceof View) {
            View view = (View) obj2;
            if (view.getVisibility() == 8 && view.getAlpha() == EdgeBlur.EDGE_EXTRA_DP) {
                return;
            }
            view.animate().cancel();
            view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
            view.setVisibility(8);
        }
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.Components.ChatActivityEnterView", "updateGiftButton", new Update());
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("hide_gift", false);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void refresh(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            Object obj2 = Reflect.get(obj, "chatActivityEnterView");
            if (obj2 != null && Reflect.has(obj2, "updateGiftButton", 1)) {
                Reflect.call(obj2, "updateGiftButton", Boolean.FALSE);
            }
        } catch (Throwable thp2) {
            Util.err("gift_refresh", thp2);
        }
    }
}
