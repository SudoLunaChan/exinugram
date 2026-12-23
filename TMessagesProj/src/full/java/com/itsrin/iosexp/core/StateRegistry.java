package com.itsrin.iosexp.core;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.itsrin.iosexp.chat.BackChip;
import com.itsrin.iosexp.chat.ChatHooks;
import com.itsrin.iosexp.chat.HeaderBarDraw;
import com.itsrin.iosexp.chat.HeaderMenu;
import com.itsrin.iosexp.chat.HeaderTouch;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.chat.MarqueeControl;
import com.itsrin.iosexp.chat.MessageSelection;
import com.itsrin.iosexp.chat.ProfileOpen;
import com.itsrin.iosexp.chat.TextFit;
import com.itsrin.iosexp.dialogs.DialogsBar;
import com.itsrin.iosexp.utils.StateMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class StateRegistry {
    public static volatile int cfgVersion;
    private static long sweepT;
    public static final HashMap<Integer, StateMap> CONT = new HashMap<>();
    public static final HashMap<Integer, StateMap> BARS = new HashMap<>();
    public static final HashMap<Integer, Double> PROFILES = new HashMap<>();
    public static final HashMap<Integer, Object> PROF_FRAG = new HashMap<>();
    public static final StateMap CFG_RAW = new StateMap();

    private StateRegistry() {
    }

    public static Cleanup.Tally clearAll(Cleanup.Tally tally) {
        Cleanup.Tally tally2 = new Cleanup.Tally();
        for (Map.Entry entry : new ArrayList<Map.Entry>(BARS.entrySet())) {
            Integer num = (Integer) entry.getKey();
            final StateMap stateMap = (StateMap) entry.getValue();
            if (stateMap != null) {
                if (tally != null && tally.failed(num)) {
                    tally2.attempt("bar (screens step)", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.1
                        @Override // com.itsrin.iosexp.core.Cleanup.Step
                        public Cleanup.Outcome run() {
                            return Cleanup.Outcome.RETRYABLE;
                        }
                    });
                }
                tally2.attempt("bar.arrow", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.2
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() {
                        StateMap stateMap2 = stateMap;
                        BackChip.restoreStockArrowStrict(stateMap2, (ImageView) stateMap2.get("back"));
                        return Cleanup.Outcome.RESTORED;
                    }
                });
                tally2.attempt("bar.chip", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.3
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() {
                        if (stateMap.get("chip") != null) {
                            BackChip.hideChipViewStrict((View) stateMap.get("chip"));
                        }
                        return Cleanup.Outcome.RESTORED;
                    }
                });
                tally2.attempt("bar.added", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.4
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() throws Throwable {
                        StateRegistry.removeAdded(stateMap, "sel_bottom");
                        StateRegistry.removeAdded(stateMap, "srch_btn");
                        StateRegistry.removeAdded(stateMap, "srch_tags");
                        return Cleanup.Outcome.RESTORED;
                    }
                });
                tally2.attempt("bar.content", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.5
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() {
                        MessageSelection.restoreContent(stateMap);
                        return Cleanup.Outcome.RESTORED;
                    }
                });
                tally2.attempt("bar.invalidate", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.StateRegistry.6
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() {
                        if (stateMap.get("bar") != null) {
                            ((View) stateMap.get("bar")).invalidate();
                        }
                        return Cleanup.Outcome.RESTORED;
                    }
                });
                if (!tally2.failed(num)) {
                }
            }
            BARS.remove(num);
        }
        dropCaches();
        return tally2;
    }

    private static boolean detached(Object obj) {
        try {
            return (obj instanceof View) && !((View) obj).isAttachedToWindow();
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void dropAll() {
        BARS.clear();
        dropCaches();
    }

    private static void dropCaches() {
        CONT.clear();
        PROFILES.clear();
        PROF_FRAG.clear();
        BackChip.PLAIN.clear();
        BackChip.ARROWS.clear();
        ChatHooks.TP_PIN.clear();
        ChatHooks.TP_ST.clear();
        HeaderMenu.FORUM_DONE.clear();
        ProfileOpen.PO_BLUR.clear();
        ProfileOpen.PO_LAYER.clear();
        ProfileOpen.RE_CACHE.clear();
        ProfileOpen.PROF.clear();
        TextFit.PROBE_CACHE.clear();
        TextFit.TRIM_CACHE.clear();
        MarqueeControl.CLIP_CACHE.clear();
        MarqueeControl.CLIP_CACHE_R.clear();
        DialogsBar.cancelKick();
        TextFit.COLS_CACHE.clear();
        MarqueeControl.HELD.clear();
        HeaderBarDraw.RET_LAYERS.clear();
        LiquidPress.LQ_DOWN.clear();
        LiquidPress.LQA.clear();
        HeaderTouch.TT_track = false;
        HeaderTouch.TT_info = null;
        HeaderTouch.POP.clear();
    }

    public static StateMap loadCfg() {
        StateMap stateMap = new StateMap();
        StateMap stateMap2 = CFG_RAW;
        synchronized (stateMap2) {
            try {
                stateMap.putAll(stateMap2);
            } catch (Throwable thp1) {
                throw thp1;
            }
        }
        return stateMap;
    }

    public static void maybeSweep() {
        Object obj;
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - sweepT < 4000) {
            return;
        }
        sweepT = jCurrentTimeMillis;
        try {
            Iterator<Map.Entry<Integer, StateMap>> it = BackChip.PLAIN.entrySet().iterator();
            while (it.hasNext()) {
                StateMap value = it.next().getValue();
                if (value == null || detached(value.get("bar"))) {
                    it.remove();
                }
            }
            if (BackChip.PLAIN.size() > 12) {
                BackChip.PLAIN.clear();
            }
            if (ChatHooks.TP_PIN.size() > 6) {
                Iterator<Map.Entry<Integer, Object>> it2 = ChatHooks.TP_PIN.entrySet().iterator();
                while (it2.hasNext()) {
                    Map.Entry<Integer, Object> next = it2.next();
                    if (detached(next.getValue())) {
                        ChatHooks.TP_ST.remove(next.getKey());
                        it2.remove();
                    }
                }
                if (ChatHooks.TP_PIN.size() > 12) {
                    ChatHooks.TP_PIN.clear();
                    ChatHooks.TP_ST.clear();
                }
            }
            if (ChatHooks.TP_ST.size() > 24) {
                ChatHooks.TP_ST.clear();
            }
            Iterator<Map.Entry<Integer, StateMap>> it3 = CONT.entrySet().iterator();
            while (it3.hasNext()) {
                StateMap value2 = it3.next().getValue();
                if (value2 == null || ((obj = value2.get("bar_key")) != null && !BARS.containsKey(obj) && detached(value2.get("title")))) {
                    it3.remove();
                }
            }
            HashMap<Integer, StateMap> map = BARS;
            if (map.size() > 30) {
                Iterator<Map.Entry<Integer, StateMap>> it4 = map.entrySet().iterator();
                while (it4.hasNext()) {
                    StateMap value3 = it4.next().getValue();
                    if (value3 == null || detached(value3.get("bar"))) {
                        it4.remove();
                    }
                }
            }
            if (BackChip.ARROWS.size() > 12) {
                Iterator<Map.Entry<Integer, StateMap>> it5 = BackChip.ARROWS.entrySet().iterator();
                while (it5.hasNext()) {
                    StateMap value4 = it5.next().getValue();
                    if (value4 == null || detached(value4.get("bd"))) {
                        it5.remove();
                    }
                }
            }
            if (TextFit.COLS_CACHE.size() > 80) {
                TextFit.COLS_CACHE.clear();
            }
            if (HeaderMenu.FORUM_DONE.size() > 64) {
                HeaderMenu.FORUM_DONE.clear();
            }
            if (ProfileOpen.PO_BLUR.size() > 64) {
                ProfileOpen.PO_BLUR.clear();
            }
            if (ProfileOpen.PO_LAYER.size() > 64) {
                ProfileOpen.PO_LAYER.clear();
            }
            if (TextFit.PROBE_CACHE.size() > 200) {
                TextFit.PROBE_CACHE.clear();
            }
            if (HeaderBarDraw.RET_LAYERS.size() > 16) {
                HeaderBarDraw.RET_LAYERS.clear();
            }
            if (MarqueeControl.HELD.size() > 8) {
                MarqueeControl.HELD.clear();
            }
            if (LiquidPress.LQ_DOWN.size() > 8) {
                LiquidPress.LQ_DOWN.clear();
            }
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void removeAdded(StateMap stateMap, String str) {
        Object obj = stateMap.get(str);
        if (obj instanceof View) {
            View view = (View) obj;
            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
        }
        stateMap.put(str, null);
    }
}
