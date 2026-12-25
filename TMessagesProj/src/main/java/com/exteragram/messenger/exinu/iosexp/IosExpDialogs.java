package com.exteragram.messenger.exinu.iosexp;

import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBar;

/** Installs the native iOS Experience overlays on the chat list screen. */
public final class IosExpDialogs {
    private IosExpDialogs() {
    }

    public static void attach(ViewGroup contentView, ActionBar actionBar, android.view.View searchField, int unreadCount, int account) {
        if (contentView == null) return;
        DialogsHeaderFx.apply(actionBar, searchField);

        int statusBar = AndroidUtilities.statusBarHeight;
        int barHeight = ActionBar.getCurrentActionBarHeight();

        // IOSEXP: glass capsule overlay around the dialogs title (live pref listener)
        GlassCapsuleHeader capsule = new GlassCapsuleHeader(contentView.getContext(), actionBar);
        FrameLayout.LayoutParams capsuleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, statusBar + barHeight);
        capsuleLp.gravity = Gravity.TOP;
        contentView.addView(capsule, capsuleLp);

        // IOSEXP: top fade under the header (visibility follows ios_fade live)
        ChatTopFade fade = new ChatTopFade(contentView.getContext());
        FrameLayout.LayoutParams fadeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(32));
        fadeLp.gravity = Gravity.TOP;
        fadeLp.topMargin = Math.max(0, statusBar + barHeight - AndroidUtilities.dp(10));
        contentView.addView(fade, fadeLp);

        // IOSEXP: unread counter pill (live count + unread_badge preference)
        UnreadBadge badge = new UnreadBadge(contentView.getContext(), account);
        badge.setCount(unreadCount);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, AndroidUtilities.dp(20));
        badgeLp.gravity = Gravity.TOP | Gravity.END;
        badgeLp.topMargin = statusBar + AndroidUtilities.dp(12);
        badgeLp.rightMargin = AndroidUtilities.dp(62);
        contentView.addView(badge, badgeLp);
        IosExpLog.write("dialogs", "native overlays attached unread=" + unreadCount);
    }
}
