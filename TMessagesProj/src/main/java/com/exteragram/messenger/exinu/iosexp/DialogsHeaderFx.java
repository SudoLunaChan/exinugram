package com.exteragram.messenger.exinu.iosexp;

import android.view.View;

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
            actionBar.setTitleRightMargin(AndroidUtilities.dp(IosExpSettings.dialogsButtons() ? 4 : 0));
        }
        if (searchField != null) {
            boolean ios = IosExpSettings.searchBar();
            int h = AndroidUtilities.dp(ios ? 7 : 4);
            int v = AndroidUtilities.dp(ios ? 4 : 4);
            searchField.setPadding(h, v, h, v);
            searchField.setClipToPadding(!ios);
            searchField.setElevation(ios ? AndroidUtilities.dp(1.5f) : 0f);
        }
        IosExpLog.write("dialogs", "headerFx header=" + IosExpSettings.dialogsHeader()
                + " buttons=" + IosExpSettings.dialogsButtons()
                + " search=" + IosExpSettings.searchBar());
    }
}
