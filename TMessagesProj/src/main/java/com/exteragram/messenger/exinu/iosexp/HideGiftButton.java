package com.exteragram.messenger.exinu.iosexp;

/** Preference gate for the native hide-gift-button hook. */
public final class HideGiftButton {
    private HideGiftButton() {
    }

    public static boolean shouldHide() {
        return IosExpSettings.hideGift();
    }
}
