package com.exteragram.messenger.exinu.iosexp;

import android.view.View;

import org.telegram.messenger.AndroidUtilities;

import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/** Gentle iOS-like enter animation for the chat screen. */
public final class ChatOpenAnimation {
    private ChatOpenAnimation() {
    }

    public static void apply(final View root) {
        if (root == null || !IosExpSettings.chatEnter()) return;
        root.setAlpha(0.82f);
        root.setTranslationY(AndroidUtilities.dp(14));
        root.post(() -> {
            if (root.getParent() == null) return;
            root.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        });
        IosExpLog.write("chat", "enter animation");
    }
}
