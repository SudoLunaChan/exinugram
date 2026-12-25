package com.exteragram.messenger.exinu.iosexp;

import android.graphics.drawable.StateListDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.bots.BotKeyboardView;

/** Native glass styling for the bot keyboard panel and its keys. */
public final class BotKeyboardGlass {
    private BotKeyboardGlass() {
    }

    public static void apply(BotKeyboardView view, Theme.ResourcesProvider resourcesProvider) {
        if (view == null) return;
        if (!IosExpSettings.botGlass() || !IosExpSettings.liquidGlass()) {
            if (view.getBackground() instanceof GlassDrawable) {
                view.setBackground(null);
            }
            return;
        }
        // IOSEXP: glass background for the bot keyboard panel
        view.setBackground(new GlassDrawable(AndroidUtilities.dp(24), AndroidUtilities.dp(2)));
        view.setClipToOutline(false);
    }

    public static void styleButton(View button, Theme.ResourcesProvider resourcesProvider) {
        if (button == null) return;
        if (!IosExpSettings.botGlass() || !IosExpSettings.liquidGlass()) return;
        int normalColor = Theme.getColor(Theme.key_chat_botKeyboardButtonBackground, resourcesProvider);
        int pressedColor = Theme.getColor(Theme.key_chat_botKeyboardButtonBackgroundPressed, resourcesProvider);
        float radius = AndroidUtilities.dp(14);
        GradientDrawable normal = new GradientDrawable();
        normal.setShape(GradientDrawable.RECTANGLE);
        normal.setCornerRadius(radius);
        normal.setColor(Theme.multAlpha(normalColor, 0.78f));
        GradientDrawable pressed = new GradientDrawable();
        pressed.setShape(GradientDrawable.RECTANGLE);
        pressed.setCornerRadius(radius);
        pressed.setColor(pressedColor);
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        button.setBackground(states);
        if (IosExpSettings.press()) {
            PressFeedback.attach(button);
        }
    }
}
