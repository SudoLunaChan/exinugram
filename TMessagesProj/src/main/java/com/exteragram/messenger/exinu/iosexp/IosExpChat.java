package com.exteragram.messenger.exinu.iosexp;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;

/** Installs native iOS Experience effects on a chat screen. */
public final class IosExpChat {
    private IosExpChat() {
    }

    public static void attach(ViewGroup contentView, ActionBar actionBar, View fragmentView) {
        // IOSEXP: header capsule toggle for the chat screen
        GlassCapsuleHeader.apply(actionBar);
        if (contentView != null) {
            // IOSEXP: chat top fade (visibility follows ios_fade live)
            ChatTopFade fade = new ChatTopFade(contentView.getContext());
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(30));
            lp.gravity = Gravity.TOP;
            lp.topMargin = Math.max(0, AndroidUtilities.statusBarHeight
                    + ActionBar.getCurrentActionBarHeight() - AndroidUtilities.dp(8));
            contentView.addView(fade, lp);
        }
        // IOSEXP: chat open animation (ios_chat_enter)
        ChatOpenAnimation.apply(fragmentView);
        IosExpLog.write("chat", "native chat effects attached");
    }
}
