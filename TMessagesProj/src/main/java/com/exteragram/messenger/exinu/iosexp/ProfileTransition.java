package com.exteragram.messenger.exinu.iosexp;

import android.view.View;

import org.telegram.messenger.AndroidUtilities;

import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/** Springy profile opening transition controlled by ios_profile_open. */
public final class ProfileTransition {
    private ProfileTransition() {
    }

    public static void apply(final View root) {
        if (root == null || !IosExpSettings.profileOpen()) return;
        root.setAlpha(0.65f);
        root.setScaleX(0.96f);
        root.setScaleY(0.96f);
        root.setTranslationY(AndroidUtilities.dp(12));
        root.post(() -> {
            if (root.getParent() == null) return;
            root.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setDuration(240)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        });
        IosExpLog.write("profile", "open transition");
    }
}
