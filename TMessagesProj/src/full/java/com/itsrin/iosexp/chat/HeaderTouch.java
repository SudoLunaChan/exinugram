package com.itsrin.iosexp.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.dialogs.DialogsBar;
import com.itsrin.iosexp.dialogs.DialogsForward;
import com.itsrin.iosexp.dialogs.DialogsSearch;
import com.itsrin.iosexp.dialogs.DialogsSelection;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HeaderTouch {
    private static final HashMap<Integer, Drawable> OVERLAY_ICONS;
    public static final StateMap POP;
    public static final double POP_BELOW_DP = 50.0d;
    public static final int POP_IN_MS = 400;
    public static final int POP_OUT_MS = 200;
    public static boolean TT_cap = false;
    public static StateMap TT_info = null;
    public static double TT_t0 = 0.0d;
    public static boolean TT_track = false;
    private static Class<?> cacCls;

    public static final class ActTouchReplacement extends XC_MethodHook {
        public ActTouchReplacement() {
            super(50);
        }

        /* JADX WARN: Code duplicated, block: B:100:0x0132 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:102:0x0135 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:104:0x0139  */
        /* JADX WARN: Code duplicated, block: B:106:0x013d A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:108:0x0140 A[DONT_INVERT] */
        /* JADX WARN: Code duplicated, block: B:109:0x0142 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:114:0x015d A[DONT_INVERT] */
        /* JADX WARN: Code duplicated, block: B:115:0x015f A[Catch: all -> 0x0162, TRY_LEAVE, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:46:0x0080 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:51:0x008f A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:60:0x00a6 A[RETURN] */
        /* JADX WARN: Code duplicated, block: B:83:0x00e6 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:85:0x00f0 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:96:0x011e A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        /* JADX WARN: Code duplicated, block: B:98:0x0122 A[Catch: all -> 0x0162, TryCatch #1 {all -> 0x0162, blocks: (B:3:0x0001, B:26:0x0046, B:28:0x004c, B:77:0x00d7, B:79:0x00df, B:83:0x00e6, B:85:0x00f0, B:87:0x00f6, B:89:0x00fc, B:92:0x010b, B:94:0x0111, B:96:0x011e, B:98:0x0122, B:100:0x0132, B:102:0x0135, B:106:0x013d, B:109:0x0142, B:111:0x0148, B:113:0x014e, B:115:0x015f, B:76:0x00d2, B:69:0x00bd, B:62:0x00a8, B:57:0x009b, B:53:0x0091, B:48:0x0082, B:43:0x0075, B:39:0x0068, B:44:0x007a, B:58:0x00a0, B:30:0x004f, B:32:0x0057, B:36:0x0063, B:49:0x0087, B:70:0x00c2, B:72:0x00ca, B:40:0x006d, B:54:0x0096, B:63:0x00ad, B:65:0x00b5), top: B:123:0x0001, inners: #0, #3, #4, #6, #7, #8, #10, #11 }] */
        private boolean run(XC_MethodHook.MethodHookParam methodHookParam) {
            StateMap stateMap;
            StateMap stateMapThreadTarget;
            try {
                MotionEvent motionEvent = (MotionEvent) methodHookParam.args[0];
                int actionMasked = motionEvent.getActionMasked();
                try {
                    if (!((Activity) methodHookParam.thisObject).hasWindowFocus()) {
                        HeaderTouch.TT_track = false;
                        if (actionMasked != 0) {
                            try {
                                if (!LiquidPress.LQ_DOWN.isEmpty() || actionMasked == 1 || actionMasked == 3) {
                                    LiquidPress.lqTouch(motionEvent, actionMasked);
                                }
                            } catch (Throwable thp1) {
                                Util.err("lq_touch_nf", thp1);
                            }
                            try {
                                ChatSearch.xObserve(motionEvent, actionMasked);
                            } catch (Throwable th2) {
                                Util.err("srch_obs_nf", th2);
                            }
                            try {
                                PressSwell.touch(motionEvent, actionMasked);
                            } catch (Throwable th3) {
                                Util.err("press_nf", th3);
                            }
                        }
                        return false;
                    }
                } catch (Throwable unused) {
                }
                if (HeaderTouch.popViewerOpen()) {
                    HeaderTouch.TT_track = false;
                    return false;
                }
                try {
                    if (!StateRegistry.BARS.isEmpty() || !LiquidPress.LQ_DOWN.isEmpty() || actionMasked == 1 || actionMasked == 3) {
                        LiquidPress.lqTouch(motionEvent, actionMasked);
                        try {
                            ChatSearch.xObserve(motionEvent, actionMasked);
                            PressSwell.touch(motionEvent, actionMasked);
                        } catch (Throwable th4) {
                            Util.err("press_hook", th4);
                        }
                        try {
                            if (DialogsSearch.touch(motionEvent, actionMasked)) {
                                return true;
                            }
                        } catch (Throwable th5) {
                            Util.err("dlgsearch_touch_hook", th5);
                        }
                        try {
                            if (DialogsSelection.touch(motionEvent, actionMasked, methodHookParam.thisObject)) {
                                return true;
                            }
                        } catch (Throwable th6) {
                            Util.err("dlgsel_touch_hook", th6);
                        }
                        try {
                            DialogsForward.touch(motionEvent, actionMasked);
                        } catch (Throwable th7) {
                            Util.err("dlgfwd_touch_hook", th7);
                        }
                        try {
                            if (DialogsBar.touch(motionEvent, actionMasked)) {
                                return true;
                            }
                        } catch (Throwable th8) {
                            Util.err("dlgbar_touch_hook", th8);
                        }
                        try {
                            if (!StateRegistry.BARS.isEmpty() && MessageSelection.touch(motionEvent, actionMasked)) {
                                return true;
                            }
                        } catch (Throwable th9) {
                            Util.err("sel_touch_hook", th9);
                        }
                        try {
                            if (!StateRegistry.BARS.isEmpty() && ChatSearch.xTouch(motionEvent, actionMasked)) {
                                return true;
                            }
                        } catch (Throwable th10) {
                            Util.err("srch_x_hook", th10);
                        }
                        if (!StateRegistry.BARS.isEmpty() && !HeaderTouch.TT_track) {
                            return false;
                        }
                        if (actionMasked == 0) {
                            HeaderTouch.TT_track = false;
                            if (!StateRegistry.BARS.isEmpty()) {
                                stateMapThreadTarget = HeaderTouch.threadTarget();
                                if (stateMapThreadTarget == null && HeaderTouch.threadHit(stateMapThreadTarget, motionEvent)) {
                                    HeaderTouch.TT_track = true;
                                    HeaderTouch.TT_cap = false;
                                    HeaderTouch.TT_info = stateMapThreadTarget;
                                    HeaderTouch.TT_t0 = Util.now();
                                    return true;
                                }
                                if (stateMapThreadTarget != null && HeaderTouch.threadCapHit(stateMapThreadTarget, motionEvent)) {
                                    HeaderTouch.TT_track = true;
                                    HeaderTouch.TT_cap = true;
                                    HeaderTouch.TT_info = stateMapThreadTarget;
                                    HeaderTouch.TT_t0 = Util.now();
                                    return true;
                                }
                            }
                        } else if (HeaderTouch.TT_track) {
                            if (Util.now() - HeaderTouch.TT_t0 > 1500.0d) {
                                HeaderTouch.TT_track = false;
                                return false;
                            }
                            if (HeaderTouch.TT_cap) {
                                if (actionMasked != 1 || actionMasked == 3) {
                                    HeaderTouch.TT_track = false;
                                }
                                return true;
                            }
                            if (actionMasked == 1) {
                                HeaderTouch.TT_track = false;
                                stateMap = HeaderTouch.TT_info;
                                if (stateMap != null && HeaderTouch.threadHit(stateMap, motionEvent)) {
                                    HeaderTouch.openThreadSearch(stateMap.get("cont"), new ArrayList());
                                }
                            } else if (actionMasked == 3) {
                                HeaderTouch.TT_track = false;
                            }
                            return true;
                        }
                    } else {
                        ChatSearch.xObserve(motionEvent, actionMasked);
                        PressSwell.touch(motionEvent, actionMasked);
                        if (DialogsSearch.touch(motionEvent, actionMasked)) {
                            return true;
                        }
                        if (DialogsSelection.touch(motionEvent, actionMasked, methodHookParam.thisObject)) {
                            return true;
                        }
                        DialogsForward.touch(motionEvent, actionMasked);
                        if (DialogsBar.touch(motionEvent, actionMasked)) {
                            return true;
                        }
                        if (!StateRegistry.BARS.isEmpty()) {
                            return true;
                        }
                        if (!StateRegistry.BARS.isEmpty()) {
                            return true;
                        }
                        if (!StateRegistry.BARS.isEmpty()) {
                        }
                        if (actionMasked == 0) {
                            HeaderTouch.TT_track = false;
                            if (!StateRegistry.BARS.isEmpty()) {
                                stateMapThreadTarget = HeaderTouch.threadTarget();
                                if (stateMapThreadTarget == null) {
                                }
                                if (stateMapThreadTarget != null) {
                                    HeaderTouch.TT_track = true;
                                    HeaderTouch.TT_cap = true;
                                    HeaderTouch.TT_info = stateMapThreadTarget;
                                    HeaderTouch.TT_t0 = Util.now();
                                    return true;
                                }
                            }
                        } else if (HeaderTouch.TT_track) {
                            if (Util.now() - HeaderTouch.TT_t0 > 1500.0d) {
                                HeaderTouch.TT_track = false;
                                return false;
                            }
                            if (HeaderTouch.TT_cap) {
                                if (actionMasked != 1) {
                                    HeaderTouch.TT_track = false;
                                } else {
                                    HeaderTouch.TT_track = false;
                                }
                                return true;
                            }
                            if (actionMasked == 1) {
                                HeaderTouch.TT_track = false;
                                stateMap = HeaderTouch.TT_info;
                                if (stateMap != null) {
                                    HeaderTouch.openThreadSearch(stateMap.get("cont"), new ArrayList());
                                }
                            } else if (actionMasked == 3) {
                                HeaderTouch.TT_track = false;
                            }
                            return true;
                        }
                    }
                } catch (Throwable th11) {
                    Util.err("lq_touch", th11);
                }
            } catch (Throwable th12) {
                HeaderTouch.TT_track = false;
                Util.err("act_touch", th12);
            }
            return false;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (run(methodHookParam)) {
                methodHookParam.setResult(Boolean.TRUE);
            }
        }
    }

    public static final class NoopReplacement extends XC_MethodHook {
        public NoopReplacement() {
            super(50);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            methodHookParam.setResult((Object) null);
        }
    }

    public static final class OnAvatarClickReplacement extends XC_MethodHook {
        public OnAvatarClickReplacement() {
            super(100);
        }

        private boolean run(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = methodHookParam.thisObject;
                Object obj2 = Reflect.get(obj, "parentFragment");
                if (TextFit.isChatFragment(obj2) && obj2 != null) {
                    Object obj3 = Reflect.get(obj2, "headerItem");
                    if (obj3 != null) {
                        Reflect.call(obj3, "toggleSubMenu", new Object[0]);
                        return true;
                    }
                    try {
                        if (HeaderTouch.openThreadSearch(obj, null)) {
                            return true;
                        }
                    } catch (Throwable thp2) {
                        Util.err("avatar_click_search", thp2);
                    }
                }
            } catch (Throwable unused) {
            }
            return false;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            methodHookParam.setResult(Boolean.valueOf(run(methodHookParam)));
        }
    }

    public static final class OverlayFinishHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Drawable drawable;
            try {
                Object obj = Reflect.get(methodHookParam.thisObject, "item");
                if (obj != null) {
                    Integer key = Integer.valueOf(System.identityHashCode(obj));
                    Object objCall = Reflect.call(obj, "getIconView", new Object[0]);
                    drawable = (Drawable) HeaderTouch.OVERLAY_ICONS.remove(key);
                    if (objCall instanceof ImageView) {
                        ImageView iconView = (ImageView) objCall;
                        if (drawable != null) {
                            iconView.setImageDrawable(drawable);
                        }
                        // ExInuGram: ensure a top button never stays invisible after its
                        // overlay menu closes, even on an interrupted finish.
                        iconView.setAlpha(1.0f);
                    }
                }
            } catch (Throwable thp3) {
                Util.err("ovl_finish", thp3);
            }
        }
    }

    public static final class OverlayOpenHook extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = (methodHookParam.args == null || methodHookParam.args.length < 2) ? null : methodHookParam.args[1];
                if (obj != null && String.valueOf(obj.getClass().getName()).contains("ActionBarMenuItem") && HeaderTouch.popHeaderItem(obj)) {
                    Object objCall = Reflect.call(obj, "getIconView", new Object[0]);
                    if (objCall instanceof ImageView) {
                        ImageView iconView = (ImageView) objCall;
                        Integer numValueOf = Integer.valueOf(System.identityHashCode(obj));
                        Drawable original = iconView.getDrawable();
                        // ExInuGram: never overwrite a saved icon with null (a second open of
                        // the same item would otherwise permanently erase the top button).
                        if (original != null && !HeaderTouch.OVERLAY_ICONS.containsKey(numValueOf)) {
                            HeaderTouch.OVERLAY_ICONS.put(numValueOf, original);
                        }
                        if (HeaderTouch.OVERLAY_ICONS.containsKey(numValueOf)) {
                            iconView.setImageDrawable(null);
                        }
                    }
                }
            } catch (Throwable thp4) {
                Util.err("ovl_open", thp4);
            }
        }
    }

    public static final class PopDismissHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object obj;
            StateMap stateMap;
            try {
                if (HeaderTouch.POP.b("off") || (obj = methodHookParam.thisObject) == null || (stateMap = (StateMap) HeaderTouch.wins().get(Integer.valueOf(obj.hashCode()))) == null || !"open".equals(stateMap.get("phase"))) {
                    return;
                }
                try {
                    if (methodHookParam.args.length > 0 && !StateMap.truthy(methodHookParam.args[0])) {
                        stateMap.put("phase", "closing");
                        return;
                    }
                } catch (Throwable unused) {
                }
                Object objCall = Reflect.call(obj, "getContentView", new Object[0]);
                if (objCall != null && StateMap.truthy(Reflect.call(obj, "isShowing", new Object[0]))) {
                    View view = (View) objCall;
                    stateMap.put("phase", "closing");
                    Reflect.call(obj, "setDismissAnimationDuration", Integer.valueOf(HeaderTouch.POP_OUT_MS));
                    view.animate().cancel();
                    view.animate().scaleX(0.12f).scaleY(0.12f).setDuration(200L).setInterpolator(HeaderTouch.popInterp("AccelerateInterpolator", Float.valueOf(1.2f))).start();
                }
            } catch (Throwable thp5) {
                HeaderTouch.popOff("pop_dismiss", thp5);
            }
        }
    }

    public static final class PopStartReplacement extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            Object objCall;
            try {
                if (!HeaderTouch.POP.b("off") && Util.now() - HeaderTouch.POP.d("t", 0.0d) <= 900.0d) {
                    if (HeaderTouch.popViewerOpen()) {
                        HeaderTouch.POP.put("t", Double.valueOf(0.0d));
                        return;
                    }
                    final Object obj = methodHookParam.thisObject;
                    if (obj == null || (objCall = Reflect.call(obj, "getContentView", new Object[0])) == null) {
                        return;
                    }
                    final View view = (View) objCall;
                    if (view.getMeasuredWidth() <= EdgeBlur.EDGE_EXTRA_DP) {
                        return;
                    }
                    float measuredWidth = view.getMeasuredWidth();
                    HeaderTouch.POP.put("t", Double.valueOf(0.0d));
                    if (HeaderTouch.wins().size() > 8) {
                        HeaderTouch.wins().clear();
                    }
                    StateMap stateMap = new StateMap();
                    stateMap.put("phase", "open");
                    HeaderTouch.wins().put(Integer.valueOf(obj.hashCode()), stateMap);
                    HeaderTouch.popRestoreItems((ViewGroup) view);
                    view.animate().cancel();
                    view.setPivotX(measuredWidth - Util.dp(28.0d));
                    view.setPivotY(-Util.dp(31.0d));
                    view.setScaleX(0.12f);
                    view.setScaleY(0.12f);
                    view.setAlpha(EdgeBlur.EDGE_EXTRA_DP);
                    view.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(400L).setInterpolator(HeaderTouch.popInterp("OvershootInterpolator", Float.valueOf(1.15f))).start();
                    HeaderTouch.popLater(new Runnable() { // from class: com.itsrin.iosexp.chat.HeaderTouch.PopStartReplacement.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                StateMap stateMap2 = (StateMap) HeaderTouch.wins().get(Integer.valueOf(obj.hashCode()));
                                if (StateMap.truthy(Reflect.call(obj, "isShowing", new Object[0])) && stateMap2 != null && "open".equals(stateMap2.get("phase"))) {
                                    view.setScaleX(1.0f);
                                    view.setScaleY(1.0f);
                                    view.setAlpha(1.0f);
                                }
                            } catch (Throwable thp6) {
                                Util.err("pop_settle", thp6);
                            }
                        }
                    }, 650.0d);
                    methodHookParam.setResult((Object) null);
                }
            } catch (Throwable thp7) {
                HeaderTouch.popOff("pop_start", thp7);
                try {
                    View view2 = (View) Reflect.call(methodHookParam.thisObject, "getContentView", new Object[0]);
                    view2.animate().cancel();
                    view2.setScaleX(1.0f);
                    view2.setScaleY(1.0f);
                    view2.setAlpha(1.0f);
                } catch (Throwable unused) {
                }
            }
        }
    }

    public static final class PopToggleHook extends XC_MethodHook {
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            boolean zTruthy;
            try {
                Object obj = methodHookParam.thisObject;
                try {
                    zTruthy = StateMap.truthy(Reflect.call(obj, "isSubMenuShowing", new Object[0]));
                } catch (Throwable unused) {
                    zTruthy = false;
                }
                if (!zTruthy && HeaderTouch.popHeaderItem(obj)) {
                    Reflect.call(obj, "setMenuYOffset", Integer.valueOf(Util.dp(50.0d)));
                    HeaderTouch.POP.put("t", Double.valueOf(Util.now()));
                }
            } catch (Throwable thp8) {
                Util.err("pop_toggle", thp8);
            }
        }
    }

    public static final class StaticPressReplacement extends XC_MethodHook {
        public StaticPressReplacement() {
            super(100);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = Reflect.get(methodHookParam.thisObject, "view");
                if (obj != null) {
                    String.valueOf(obj.getClass().getName());
                    if (HeaderTouch.isCac(obj)) {
                        Log.once("static press swallowed (container)");
                        methodHookParam.setResult((Object) null);
                    } else if (HeaderTouch.isCac(((View) obj).getParent())) {
                        methodHookParam.setResult((Object) null);
                    }
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static final class StaticScaleReplacement extends XC_MethodHook {
        public StaticScaleReplacement() {
            super(100);
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                Object obj = Reflect.get(methodHookParam.thisObject, "view");
                if (obj == null) {
                    return;
                }
                boolean zIsCac = HeaderTouch.isCac(obj);
                if (!zIsCac) {
                    zIsCac = HeaderTouch.isCac(((View) obj).getParent());
                }
                if (zIsCac) {
                    Log.once("static scale applied");
                    methodHookParam.setResult(Float.valueOf(1.0f));
                }
            } catch (Throwable unused) {
            }
        }
    }

    static {
        StateMap stateMap = new StateMap();
        POP = stateMap;
        OVERLAY_ICONS = new HashMap<>();
        stateMap.put("t", Double.valueOf(0.0d));
        stateMap.put("wins", new HashMap());
    }

    private HeaderTouch() {
    }

    public static void attachThreadClick(StateMap stateMap, final Object obj) {
        Object obj2 = stateMap.get("avatar");
        if (obj2 == null || stateMap.b("saved") || stateMap.b("tclick")) {
            return;
        }
        try {
            View view = (View) obj2;
            view.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.chat.HeaderTouch.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    try {
                        HeaderTouch.openThreadSearch(obj, null);
                    } catch (Throwable thp9) {
                        Util.err("thread_click", thp9);
                    }
                }
            });
            view.setClickable(true);
            stateMap.put("tclick", Boolean.TRUE);
        } catch (Throwable thp10) {
            Util.err("attach_click", thp10);
        }
    }

    public static int barTitleWidth(Object obj) {
        Object objCall;
        try {
            objCall = Reflect.call(obj, "getTitleTextView", new Object[0]);
        } catch (Throwable unused) {
            objCall = null;
        }
        if (objCall == null) {
            try {
                Object objPf = Util.pf(obj, "titleTextView");
                if (objPf != null) {
                    objCall = ((Object[]) objPf)[0];
                }
            } catch (Throwable thp11) {
                Util.err("bar_title_w", thp11);
                return 0;
            }
        }
        if (objCall == null) {
            return 0;
        }
        int iExactW = TextFit.exactW(objCall);
        return iExactW > 0 ? iExactW : Util.safeInt(Reflect.call(objCall, "getTextWidth", new Object[0]), 0);
    }

    public static boolean headerIsTop(StateMap stateMap) {
        Object objCallStatic;
        try {
            Class<?> cls = Util.cls("org.telegram.ui.PhotoViewer");
            if (StateMap.truthy(Reflect.callStatic(cls, "hasInstance", new Object[0])) && StateMap.truthy(Reflect.call(Reflect.callStatic(cls, "getInstance", new Object[0]), "isVisible", new Object[0]))) {
                return false;
            }
        } catch (Throwable unused) {
        }
        try {
            Object obj = stateMap.get("parent");
            if (obj == null || (objCallStatic = Reflect.callStatic(Util.cls("org.telegram.ui.LaunchActivity"), "getLastFragment", new Object[0])) == null) {
                return true;
            }
            return objCallStatic.equals(obj);
        } catch (Throwable unused2) {
            return true;
        }
    }

    public static int install() {
        int iAll = Hooks.all("android.app.Activity", "dispatchTouchEvent", new ActTouchReplacement()) + 0 + Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", "onAvatarClick", new OnAvatarClickReplacement()) + Hooks.all("org.telegram.ui.Components.ButtonBounce", "setPressed", new StaticPressReplacement()) + Hooks.all("org.telegram.ui.Components.ButtonBounce", "getScale", new StaticScaleReplacement());
        String[] strArr = {"alignAvatarCenter", "resetAvatarAlignment"};
        for (int i = 0; i < 2; i++) {
            iAll += Hooks.all("org.telegram.ui.Components.ChatAvatarContainer", strArr[i], new NoopReplacement());
        }
        if (Reflect.cls("org.telegram.ui.ActionBar.ActionBarMenuItem") != null && Reflect.cls("org.telegram.ui.ActionBar.ActionBarPopupWindow") != null) {
            iAll = iAll + Hooks.all("org.telegram.ui.ActionBar.ActionBarPopupWindow", "startAnimation", new PopStartReplacement()) + Hooks.all("org.telegram.ui.ActionBar.ActionBarPopupWindow", "dismiss", new PopDismissHook());
        }
        int iInstall = iAll + ProfileJelly.install();
        return Reflect.cls("org.telegram.ui.ActionBar.SimpleActionBarMenuOverlay") != null ? iInstall + Hooks.all("org.telegram.ui.ActionBar.SimpleActionBarMenuOverlay", "open", new OverlayOpenHook()) + Hooks.all("org.telegram.ui.ActionBar.SimpleActionBarMenuOverlay", "finish", new OverlayFinishHook()) : iInstall;
    }

    public static boolean isCac(Object obj) {
        if (obj == null) {
            return false;
        }
        if (cacCls == null) {
            cacCls = Reflect.cls("org.telegram.ui.Components.ChatAvatarContainer");
        }
        Class<?> cls = cacCls;
        return cls != null && cls.isInstance(obj);
    }

    public static boolean openThreadSearch(Object obj, List<String> list) {
        if (list == null) {
            list = new ArrayList<>();
        }
        ViewParent parent = ((View) obj).getParent();
        Object obj2 = Reflect.get(obj, "parentFragment");
        if (parent == null) {
            list.add("no bar");
            return false;
        }
        Object obj3 = Reflect.get(parent, "menu");
        ArrayList arrayList = new ArrayList();
        if (obj3 instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) obj3;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View childAt = viewGroup.getChildAt(i);
                if (!childAt.getClass().getName().contains("$")) {
                    arrayList.add(childAt);
                }
            }
        }
        list.add("items=" + arrayList.size());
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            View view = (View) arrayList.get(i2);
            try {
                boolean z = Reflect.has(view, "isSearchField", 0) && StateMap.truthy(Reflect.call(view, "isSearchField", new Object[0]));
                list.add("i" + i2 + " field=" + z + " vis=" + view.getVisibility());
                if (z) {
                    boolean zTruthy = StateMap.truthy(Reflect.call(view, "toggleSearch", Boolean.TRUE));
                    list.add("toggle=" + zTruthy);
                    try {
                        Reflect.call(parent, "onSearchFieldVisibilityChanged", Boolean.valueOf(zTruthy));
                    } catch (Throwable unused) {
                        list.add("ovc err");
                    }
                    list.add("open=" + searchOpen(parent));
                    if (zTruthy) {
                        return true;
                    }
                } else {
                    continue;
                }
            } catch (Throwable thp12) {
                list.add("i" + i2 + " err " + thp12);
                Util.err("thread_search_toggle", thp12);
            }
        }
        for (int i3 = 0; i3 < arrayList.size(); i3++) {
            View view2 = (View) arrayList.get(i3);
            try {
                if (view2.getVisibility() == 0) {
                    boolean zPerformClick = view2.performClick();
                    list.add("click i" + i3 + "=" + zPerformClick + " open=" + searchOpen(parent));
                    if (zPerformClick) {
                        return true;
                    }
                } else {
                    continue;
                }
            } catch (Throwable th2) {
                list.add("click err " + th2);
                Util.err("thread_search_click", th2);
            }
        }
        if (obj2 != null) {
            try {
                if (Reflect.has(obj2, "openSearchWithText", 1)) {
                    Reflect.call(obj2, "openSearchWithText", null);
                    list.add("openSearchWithText open=" + searchOpen(parent));
                    return true;
                }
                list.add("osw err no method");
            } catch (Throwable th3) {
                list.add("osw err " + th3);
            }
        }
        return false;
    }

    public static boolean popHeaderItem(Object obj) {
        ViewParent parent;
        try {
            if (popViewerOpen() || !popMainWindow(obj) || (parent = ((View) obj).getParent()) == null || !String.valueOf(parent.getClass().getName()).contains("ActionBarMenu")) {
                return false;
            }
            ViewParent parent2 = parent.getParent();
            StateMap stateMap = parent2 != null ? StateRegistry.BARS.get(Integer.valueOf(parent2.hashCode())) : null;
            if (stateMap == null || !stateMap.b("enabled")) {
                return false;
            }
            return headerIsTop(stateMap);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static Interpolator popInterp(String str, Object... objArr) {
        if (str.equals("OvershootInterpolator")) {
            return new OvershootInterpolator(((Number) objArr[0]).floatValue());
        }
        if (str.equals("AccelerateInterpolator")) {
            return new AccelerateInterpolator(((Number) objArr[0]).floatValue());
        }
        return (Interpolator) Reflect.newObj(Reflect.cls("android.view.animation." + str), objArr);
    }

    public static void popLater(Runnable runnable, double d) {
        final int iCurrent = Lifecycle.current();
        final Runnable runnablePopRunnable = popRunnable(runnable);
        Util.ui().postDelayed(new Runnable() { // from class: com.itsrin.iosexp.chat.HeaderTouch.3
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(iCurrent)) {
                    runnablePopRunnable.run();
                }
            }
        }, (long) d);
    }

    public static boolean popMainWindow(Object obj) {
        try {
            Context context = ((View) obj).getContext();
            int i = 0;
            while (true) {
                if (i < 8 && context != null) {
                    if ((context instanceof Activity) || Reflect.has(context, "getWindow", 0)) {
                        break;
                    }
                    if (context instanceof ContextWrapper) {
                        context = ((ContextWrapper) context).getBaseContext();
                        i++;
                    }
                }
                context = null;
                break;
            }
            if (context == null) {
                return false;
            }
            View decorView = ((Window) (context instanceof Activity ? ((Activity) context).getWindow() : Reflect.call(context, "getWindow", new Object[0]))).getDecorView();
            View rootView = ((View) obj).getRootView();
            return (rootView == null || decorView == null || rootView.hashCode() != decorView.hashCode()) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void popOff(String str, Throwable th) {
        POP.put("off", Boolean.TRUE);
        if (th != null) {
            Util.err(str, th);
        }
    }

    public static void popRestoreItems(ViewGroup viewGroup) {
        try {
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View childAt = viewGroup.getChildAt(i);
                if (Reflect.has(childAt, "getItemsCount", 0)) {
                    int iSafeInt = Util.safeInt(Reflect.call(childAt, "getItemsCount", new Object[0]), 0);
                    for (int i2 = 0; i2 < iSafeInt; i2++) {
                        View view = (View) Reflect.call(childAt, "getItemAt", Integer.valueOf(i2));
                        view.setAlpha(view.isEnabled() ? 1.0f : 0.5f);
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static Runnable popRunnable(final Runnable runnable) {
        return new Runnable() { // from class: com.itsrin.iosexp.chat.HeaderTouch.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    runnable.run();
                } catch (Throwable thp13) {
                    Util.err("pop_run", thp13);
                }
            }
        };
    }

    public static boolean popViewerOpen() {
        Object objCallStatic;
        try {
            Class<?> cls = Util.cls("org.telegram.ui.PhotoViewer");
            return cls != null && StateMap.truthy(Reflect.callStatic(cls, "hasInstance", new Object[0])) && (objCallStatic = Reflect.callStatic(cls, "getInstance", new Object[0])) != null && StateMap.truthy(Reflect.call(objCallStatic, "isVisible", new Object[0]));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean searchOpen(Object obj) {
        try {
            return StateMap.truthy(Reflect.call(obj, "isSearchFieldVisible", new Object[0]));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean threadCapHit(StateMap stateMap, MotionEvent motionEvent) {
        try {
            Object obj = stateMap.get("lq_rect");
            double[] dArr = obj == null ? null : (double[]) ((HashMap) obj).get("title");
            if (dArr == null) {
                return false;
            }
            int[] iArr = new int[2];
            ((View) stateMap.get("bar")).getLocationOnScreen(iArr);
            double rawX = motionEvent.getRawX() - iArr[0];
            double rawY = motionEvent.getRawY() - iArr[1];
            return dArr[0] <= rawX && rawX <= dArr[2] && dArr[1] <= rawY && rawY <= dArr[3];
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean threadHit(StateMap stateMap, MotionEvent motionEvent) {
        View view = (View) stateMap.get("bar");
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int iDp = Util.dp(46.0d);
        int iDp2 = Util.dp(6.0d);
        int iDp3 = Util.dp(4.0d);
        int width = view.getWidth();
        int height = view.getHeight() - Math.floorDiv(Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0) + iDp, 2);
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        int i = iArr[0];
        float f = (((i + width) - iDp2) - iDp) - iDp3;
        float f2 = i + width;
        int i2 = iArr[1];
        return f <= rawX && rawX <= f2 && ((float) ((i2 + height) - iDp3)) <= rawY && rawY <= ((float) (((i2 + height) + iDp) + iDp3));
    }

    public static StateMap threadTarget() {
        Object obj;
        for (StateMap stateMap : new ArrayList<StateMap>(StateRegistry.BARS.values())) {
            try {
                if (stateMap.info("cst").b("lone") && !stateMap.b("preview") && (obj = stateMap.get("bar")) != null && ((View) obj).isShown()) {
                    Object objCall = Reflect.call(obj, "isSearchFieldVisible", new Object[0]);
                    Object objCall2 = Reflect.call(obj, "isActionModeShowed", new Object[0]);
                    if (objCall != null && objCall2 != null && !StateMap.truthy(objCall) && !StateMap.truthy(objCall2) && stateMap.d("sfe", 0.0d) <= 0.002d && headerIsTop(stateMap)) {
                        return stateMap;
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static HashMap<Integer, StateMap> wins() {
        return (HashMap) POP.get("wins");
    }
}
