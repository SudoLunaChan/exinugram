package com.exteragram.messenger.exinu.iosexp;

import android.view.View;
import android.view.ViewGroup;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;

/** Applies the native iOS-style chat-list header and search-bar styling. */
public final class DialogsHeaderFx {
    private DialogsHeaderFx() {
    }

    public static void apply(ActionBar actionBar, View searchField) {
        if (actionBar != null) {
            boolean clean = IosExpSettings.dialogsHeader() || IosExpSettings.bubbleEnabled();
            if (clean) {
                actionBar.setCenterTitleAndGlass(true);
            }
            if (IosExpSettings.dialogsButtons()) {
                actionBar.setTitleRightMargin(AndroidUtilities.dp(4));
            }
        }
        if (searchField != null && IosExpSettings.searchBar()) {
            int h = AndroidUtilities.dp(7);
            int v = AndroidUtilities.dp(4);
            searchField.setPadding(h, v, h, v);
            if (searchField instanceof ViewGroup) {
                ((ViewGroup) searchField).setClipToPadding(false);
            }
            searchField.setElevation(AndroidUtilities.dp(1.5f));
        }
        IosExpLog.write("dialogs", "headerFx header=" + IosExpSettings.dialogsHeader()
                + " buttons=" + IosExpSettings.dialogsButtons()
                + " search=" + IosExpSettings.searchBar());
    }
}
