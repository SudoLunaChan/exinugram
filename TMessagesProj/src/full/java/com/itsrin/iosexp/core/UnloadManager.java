package com.itsrin.iosexp.core;

import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.chat.BotKeys;
import com.itsrin.iosexp.chat.ChatSearch;
import com.itsrin.iosexp.chat.HeaderMenu;
import com.itsrin.iosexp.chat.MessageSelection;
import com.itsrin.iosexp.chat.PressSwell;
import com.itsrin.iosexp.dialogs.DialogsBar;
import com.itsrin.iosexp.dialogs.DialogsForward;
import com.itsrin.iosexp.dialogs.DialogsHeader;
import com.itsrin.iosexp.dialogs.DialogsSearch;
import com.itsrin.iosexp.dialogs.DialogsSelection;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class UnloadManager {
    private UnloadManager() {
    }

    private static void bar(Cleanup.Tally tally, Object obj, final StateMap stateMap) {
        Cleanup.Step step;
        String str = "bar";
        Object obj2 = stateMap.get("bar");
        if (obj2 == null) {
            step = new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.13
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    return Cleanup.Outcome.NOT_APPLICABLE;
                }
            };
        } else if (obj2 instanceof View) {
            final View view = (View) obj2;
            tally.attempt("bar.menu", obj, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.15
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    HeaderMenu.menuScaleResetStrict(stateMap, view);
                    return Cleanup.Outcome.RESTORED;
                }
            });
            tally.attempt("bar.content", obj, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.16
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    MessageSelection.restoreContent(stateMap);
                    return Cleanup.Outcome.RESTORED;
                }
            });
            tally.attempt("bar.lift", obj, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.17
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    Object obj3 = stateMap.get("sel_lift_vg");
                    Object obj4 = stateMap.get("sel_lift_clip");
                    if (!(obj3 instanceof ViewGroup) || !(obj4 instanceof boolean[])) {
                        return Cleanup.Outcome.NOT_APPLICABLE;
                    }
                    ViewGroup viewGroup = (ViewGroup) obj3;
                    viewGroup.setScrollY(0);
                    boolean[] zArr = (boolean[]) obj4;
                    viewGroup.setClipChildren(zArr[0]);
                    viewGroup.setClipToPadding(zArr[1]);
                    return Cleanup.Outcome.RESTORED;
                }
            });
            step = new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.18
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    View view2 = view;
                    if (!(view2 instanceof ViewGroup)) {
                        return Cleanup.Outcome.NOT_APPLICABLE;
                    }
                    ViewGroup viewGroup = (ViewGroup) view2;
                    for (int i = 0; i < viewGroup.getChildCount(); i++) {
                        View childAt = viewGroup.getChildAt(i);
                        UnloadManager.plain(childAt);
                        if ((childAt instanceof ViewGroup) && childAt.getClass().getName().contains("ChatAvatarContainer")) {
                            ViewGroup viewGroup2 = (ViewGroup) childAt;
                            for (int i2 = 0; i2 < viewGroup2.getChildCount(); i2++) {
                                UnloadManager.plain(viewGroup2.getChildAt(i2));
                            }
                        }
                    }
                    view.invalidate();
                    return Cleanup.Outcome.RESTORED;
                }
            };
            str = "bar.children";
        } else {
            step = new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.14
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() {
                    return Cleanup.Outcome.SKIPPED_STALE;
                }
            };
        }
        tally.attempt(str, obj, step);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void plain(View view) {
        if (view == null) {
            return;
        }
        if (view.getAlpha() != 1.0f) {
            view.setAlpha(1.0f);
        }
        if (view.getScaleX() != 1.0f) {
            view.setScaleX(1.0f);
        }
        if (view.getScaleY() != 1.0f) {
            view.setScaleY(1.0f);
        }
        if (view.getTranslationX() != EdgeBlur.EDGE_EXTRA_DP) {
            view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
        }
        if (view.getTranslationY() != EdgeBlur.EDGE_EXTRA_DP) {
            view.setTranslationY(EdgeBlur.EDGE_EXTRA_DP);
        }
    }

    public static Cleanup.Tally run() {
        Cleanup.Tally tally = new Cleanup.Tally();
        for (Integer num : new ArrayList<Integer>(StateRegistry.BARS.keySet())) {
            StateMap stateMap = StateRegistry.BARS.get(num);
            if (stateMap == null) {
                tally.attempt("bar", num, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.1
                    @Override // com.itsrin.iosexp.core.Cleanup.Step
                    public Cleanup.Outcome run() {
                        return Cleanup.Outcome.SKIPPED_STALE;
                    }
                });
            } else {
                bar(tally, num, stateMap);
            }
        }
        screen(tally, "dlgbar", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.2
            @Override // java.lang.Runnable
            public void run() {
                DialogsBar.unloadAll();
            }
        });
        screen(tally, "dlgforward", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.3
            @Override // java.lang.Runnable
            public void run() {
                DialogsForward.unloadAll();
            }
        });
        screen(tally, "dlgsearch", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.4
            @Override // java.lang.Runnable
            public void run() {
                DialogsSearch.unloadAll();
            }
        });
        screen(tally, "dlgsel", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.5
            @Override // java.lang.Runnable
            public void run() {
                DialogsSelection.unloadAll();
            }
        });
        screen(tally, "dlgheader", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.6
            @Override // java.lang.Runnable
            public void run() {
                DialogsHeader.unloadAll();
            }
        });
        screen(tally, "press", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.7
            @Override // java.lang.Runnable
            public void run() {
                PressSwell.unloadAll();
            }
        });
        screen(tally, "search", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.8
            @Override // java.lang.Runnable
            public void run() {
                ChatSearch.unloadAll();
            }
        });
        screen(tally, "sel", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.9
            @Override // java.lang.Runnable
            public void run() {
                MessageSelection.unloadAll();
            }
        });
        screen(tally, "botkeys", new Runnable() { // from class: com.itsrin.iosexp.core.UnloadManager.10
            @Override // java.lang.Runnable
            public void run() {
                BotKeys.unloadAll();
            }
        });
        try {
            Util.cancelUi();
        } catch (Throwable unused) {
            tally.attempt("cancelUi", null, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.11
                @Override // com.itsrin.iosexp.core.Cleanup.Step
                public Cleanup.Outcome run() throws Throwable {
                    throw new RuntimeException("cancelUi");
                }
            });
        }
        Iterator<Throwable> it = tally.errors().iterator();
        while (it.hasNext()) {
            Log.w("unload screens", it.next());
        }
        if (!tally.ok()) {
            Log.w("unload: screens not fully restored, will retry (" + tally.summary() + "); failed: " + tally.failedNames());
        }
        return tally;
    }

    private static void screen(Cleanup.Tally tally, String str, final Runnable runnable) {
        tally.attempt(str, null, new Cleanup.Step() { // from class: com.itsrin.iosexp.core.UnloadManager.12
            @Override // com.itsrin.iosexp.core.Cleanup.Step
            public Cleanup.Outcome run() {
                runnable.run();
                return Cleanup.Outcome.RESTORED;
            }
        });
    }
}
