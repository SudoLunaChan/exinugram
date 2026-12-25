package com.exteragram.messenger.exinu.iosexp;

import com.exteragram.messenger.exinu.ExInuConfig;

/**
 * Typed access to every iOS Experience preference: keys, defaults, hard ranges
 * and presets. All reads clamp values to their allowed range, and all writes
 * clamp before storing.
 */
public final class IosExpSettings {
    // Boolean keys
    public static final String BUBBLE_ENABLED = "bubble_enabled";
    public static final String UNREAD_BADGE = "unread_badge";
    public static final String SEARCH_BAR = "ios_search_bar";
    public static final String SELECTION = "ios_selection";
    public static final String FADE = "ios_fade";
    public static final String HIDE_GIFT = "hide_gift";
    public static final String BUBBLE_PROFILE_FADE = "bubble_profile_fade";
    public static final String DIALOGS_BUTTONS = "ios_dialogs_buttons";
    public static final String DIALOGS_HEADER = "ios_dialogs_header";
    public static final String DIALOGS_SELECTION = "ios_dialogs_selection";
    public static final String TAB_LENS = "ios_tab_lens";
    public static final String PRESS = "ios_press";
    public static final String PROFILE_OPEN = "ios_profile_open";
    public static final String CHAT_ENTER = "ios_chat_enter";
    public static final String LIQUID_GLASS = "ios_liquid_glass";
    public static final String BOT_GLASS = "ios_bot_glass";
    public static final String SCROLLING_ENABLED = "scrolling_enabled";
    public static final String BUBBLE_ADAPTIVE = "bubble_adaptive";
    public static final String BUBBLE_GLASS = "bubble_glass";

    // Integer keys
    public static final String GLASS_PRESET = "glass_preset";
    public static final String GLASS_REFRACT = "glass_refract";
    public static final String GLASS_OPTICS = "glass_optics";
    public static final String GLASS_TINT = "glass_tint";
    public static final String GLASS_BLUR = "glass_blur";
    public static final String GLASS_VIBRANCE = "glass_vibrance";
    public static final String GLASS_RIM = "glass_rim";
    public static final String GLASS_LIGHT = "glass_light";
    public static final String GLASS_FRINGE = "glass_fringe";
    public static final String GLARE_V4 = "glare_v4";
    public static final String PERF_QUALITY = "perf_quality";
    public static final String SAFE_MARGIN = "safe_margin";
    public static final String X_IDX = "x_idx";
    public static final String Y_IDX = "y_idx";
    public static final String BUBBLE_PAD = "bubble_pad_v3";
    public static final String LIQUID_IDX = "liquid_idx";

    public static final String UI_LANGUAGE = "ui_language";

    // Defaults
    public static final int REFRACT_MIN = 40, REFRACT_MAX = 180, REFRACT_DEF = 100;
    public static final int OPTICS_MIN = 0, OPTICS_MAX = 150, OPTICS_DEF = 100;
    public static final int TINT_MIN = 10, TINT_MAX = 100, TINT_DEF = 30;
    public static final int BLUR_MIN = 0, BLUR_MAX = 100, BLUR_DEF = 0;
    public static final int VIBRANCE_MIN = 0, VIBRANCE_MAX = 150, VIBRANCE_DEF = 100;
    public static final int RIM_MIN = 0, RIM_MAX = 200, RIM_DEF = 100;
    public static final int LIGHT_MIN = 0, LIGHT_MAX = 4, LIGHT_DEF = 0;
    public static final int FRINGE_MIN = 0, FRINGE_MAX = 2, FRINGE_DEF = 0;
    public static final int GLARE_MIN = 0, GLARE_MAX = 4, GLARE_DEF = 0;
    public static final int QUALITY_MIN = 0, QUALITY_MAX = 3, QUALITY_DEF = 0;
    public static final int MARGIN_MIN = 0, MARGIN_MAX = 48, MARGIN_DEF = 12;
    public static final int INDEX_MIN = 0, INDEX_MAX = 9, X_IDX_DEF = 3, Y_IDX_DEF = 4, PAD_DEF = 2;

    private IosExpSettings() {
    }

    public static boolean getBool(String key, boolean def) {
        return IosExpPrefs.getBool(key, def);
    }

    public static boolean bubbleEnabled() { return getBool(BUBBLE_ENABLED, true); }
    public static boolean unreadBadge() { return getBool(UNREAD_BADGE, true); }
    public static boolean searchBar() { return getBool(SEARCH_BAR, true); }
    public static boolean selection() { return getBool(SELECTION, true); }
    public static boolean fade() { return getBool(FADE, true); }
    public static boolean hideGift() { return getBool(HIDE_GIFT, true); }
    public static boolean bubbleProfileFade() { return getBool(BUBBLE_PROFILE_FADE, true); }
    public static boolean dialogsButtons() { return getBool(DIALOGS_BUTTONS, true); }
    public static boolean dialogsHeader() { return getBool(DIALOGS_HEADER, true); }
    public static boolean dialogsSelection() { return getBool(DIALOGS_SELECTION, true); }
    public static boolean tabLens() { return getBool(TAB_LENS, true); }
    public static boolean press() { return getBool(PRESS, true); }
    public static boolean profileOpen() { return getBool(PROFILE_OPEN, true); }
    public static boolean chatEnter() { return getBool(CHAT_ENTER, false); }
    public static boolean liquidGlass() { return getBool(LIQUID_GLASS, true); }
    public static boolean botGlass() { return getBool(BOT_GLASS, true); }
    public static boolean scrollingEnabled() { return getBool(SCROLLING_ENABLED, true); }
    public static boolean bubbleAdaptive() { return getBool(BUBBLE_ADAPTIVE, true); }
    public static boolean bubbleGlass() { return getBool(BUBBLE_GLASS, true); }

    public static void setBool(String key, boolean value) {
        IosExpPrefs.setBool(key, value);
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int getInt(String key, int def) {
        return IosExpPrefs.getInt(key, def);
    }

    public static int getGlassPreset() { return clamp(getInt(GLASS_PRESET, 1), 0, 4); }
    public static int getGlassRefract() { return clamp(getInt(GLASS_REFRACT, REFRACT_DEF), REFRACT_MIN, REFRACT_MAX); }
    public static int getGlassOptics() { return clamp(getInt(GLASS_OPTICS, OPTICS_DEF), OPTICS_MIN, OPTICS_MAX); }
    public static int getGlassTint() { return clamp(getInt(GLASS_TINT, TINT_DEF), TINT_MIN, TINT_MAX); }
    public static int getGlassBlur() { return clamp(getInt(GLASS_BLUR, BLUR_DEF), BLUR_MIN, BLUR_MAX); }
    public static int getGlassVibrance() { return clamp(getInt(GLASS_VIBRANCE, VIBRANCE_DEF), VIBRANCE_MIN, VIBRANCE_MAX); }
    public static int getGlassRim() { return clamp(getInt(GLASS_RIM, RIM_DEF), RIM_MIN, RIM_MAX); }
    public static int getGlassLight() { return clamp(getInt(GLASS_LIGHT, LIGHT_DEF), LIGHT_MIN, LIGHT_MAX); }
    public static int getGlassFringe() { return clamp(getInt(GLASS_FRINGE, FRINGE_DEF), FRINGE_MIN, FRINGE_MAX); }
    public static int getGlareV4() { return clamp(getInt(GLARE_V4, GLARE_DEF), GLARE_MIN, GLARE_MAX); }
    public static int getPerfQuality() { return clamp(getInt(PERF_QUALITY, QUALITY_DEF), QUALITY_MIN, QUALITY_MAX); }
    public static int getSafeMargin() { return clamp(getInt(SAFE_MARGIN, MARGIN_DEF), MARGIN_MIN, MARGIN_MAX); }
    public static int getXIdx() { return clamp(getInt(X_IDX, X_IDX_DEF), INDEX_MIN, INDEX_MAX); }
    public static int getYIdx() { return clamp(getInt(Y_IDX, Y_IDX_DEF), INDEX_MIN, INDEX_MAX); }
    public static int getBubblePad() { return clamp(getInt(BUBBLE_PAD, PAD_DEF), INDEX_MIN, INDEX_MAX); }
    public static int getLiquidIdx() { return clamp(getInt(LIQUID_IDX, 0), 0, 3); }

    public static int getQualityTier() {
        int q = getPerfQuality();
        if (q == 0) return 0;
        if (q == 1) return 1;
        if (q == 2) return 2;
        return 0;
    }

    public static String getLanguage() {
        return IosExpPrefs.getLanguage();
    }

    public static void setLanguage(String language) {
        IosExpPrefs.setLanguage(language);
    }

    /** Sets a glass preset (writes every value, then selects the preset). */
    public static void setGlassPreset(int preset) {
        if (preset <= 0) {
            setGlassPresetRaw(0);
            return;
        }
        switch (preset) {
            case 1:
                setGlassRefractRaw(100); setGlassOpticsRaw(100); setGlassTintRaw(30); setGlassBlurRaw(0);
                setGlassVibranceRaw(100); setGlassRimRaw(100); setGlassLightRaw(0); setGlassFringeRaw(0); setGlareRaw(0);
                break;
            case 2:
                setGlassRefractRaw(120); setGlassOpticsRaw(100); setGlassTintRaw(10); setGlassBlurRaw(0);
                setGlassVibranceRaw(100); setGlassRimRaw(100); setGlassLightRaw(0); setGlassFringeRaw(0); setGlareRaw(0);
                break;
            case 3:
                setGlassRefractRaw(70); setGlassOpticsRaw(60); setGlassTintRaw(70); setGlassBlurRaw(40);
                setGlassVibranceRaw(80); setGlassRimRaw(70); setGlassLightRaw(0); setGlassFringeRaw(2); setGlareRaw(0);
                break;
            case 4:
                setGlassRefractRaw(140); setGlassOpticsRaw(140); setGlassTintRaw(20); setGlassBlurRaw(0);
                setGlassVibranceRaw(150); setGlassRimRaw(140); setGlassLightRaw(0); setGlassFringeRaw(1); setGlareRaw(3);
                break;
            default:
                setGlassPresetRaw(0);
                return;
        }
        setGlassPresetRaw(clamp(preset, 0, 4));
    }

    // Raw setters used by GlassPresets; they never reset the selected preset.
    public static void setGlassPresetRaw(int v) { IosExpPrefs.setInt(GLASS_PRESET, clamp(v, 0, 4)); }
    public static void setGlassRefractRaw(int v) { IosExpPrefs.setInt(GLASS_REFRACT, clamp(v, REFRACT_MIN, REFRACT_MAX)); }
    public static void setGlassOpticsRaw(int v) { IosExpPrefs.setInt(GLASS_OPTICS, clamp(v, OPTICS_MIN, OPTICS_MAX)); }
    public static void setGlassTintRaw(int v) { IosExpPrefs.setInt(GLASS_TINT, clamp(v, TINT_MIN, TINT_MAX)); }
    public static void setGlassBlurRaw(int v) { IosExpPrefs.setInt(GLASS_BLUR, clamp(v, BLUR_MIN, BLUR_MAX)); }
    public static void setGlassVibranceRaw(int v) { IosExpPrefs.setInt(GLASS_VIBRANCE, clamp(v, VIBRANCE_MIN, VIBRANCE_MAX)); }
    public static void setGlassRimRaw(int v) { IosExpPrefs.setInt(GLASS_RIM, clamp(v, RIM_MIN, RIM_MAX)); }
    public static void setGlassLightRaw(int v) { IosExpPrefs.setInt(GLASS_LIGHT, clamp(v, LIGHT_MIN, LIGHT_MAX)); }
    public static void setGlassFringeRaw(int v) { IosExpPrefs.setInt(GLASS_FRINGE, clamp(v, FRINGE_MIN, FRINGE_MAX)); }
    public static void setGlareRaw(int v) { IosExpPrefs.setInt(GLARE_V4, clamp(v, GLARE_MIN, GLARE_MAX)); }

    // User-facing setters used by sliders: editing a value switches style to Custom.
    public static void setGlassRefract(int v) { setGlassRefractRaw(v); setGlassPresetRaw(0); }
    public static void setGlassOptics(int v) { setGlassOpticsRaw(v); setGlassPresetRaw(0); }
    public static void setGlassTint(int v) { setGlassTintRaw(v); setGlassPresetRaw(0); }
    public static void setGlassBlur(int v) { setGlassBlurRaw(v); setGlassPresetRaw(0); }
    public static void setGlassVibrance(int v) { setGlassVibranceRaw(v); setGlassPresetRaw(0); }
    public static void setGlassRim(int v) { setGlassRimRaw(v); setGlassPresetRaw(0); }
    public static void setGlassLight(int v) { setGlassLightRaw(v); setGlassPresetRaw(0); }
    public static void setGlassFringe(int v) { setGlassFringeRaw(v); setGlassPresetRaw(0); }
    public static void setGlareV4(int v) { setGlareRaw(v); setGlassPresetRaw(0); }
    public static void setPerfQuality(int v) { IosExpPrefs.setInt(PERF_QUALITY, clamp(v, QUALITY_MIN, QUALITY_MAX)); }
    public static void setSafeMargin(int v) { IosExpPrefs.setInt(SAFE_MARGIN, clamp(v, MARGIN_MIN, MARGIN_MAX)); }
    public static void setXIdx(int v) { IosExpPrefs.setInt(X_IDX, clamp(v, INDEX_MIN, INDEX_MAX)); }
    public static void setYIdx(int v) { IosExpPrefs.setInt(Y_IDX, clamp(v, INDEX_MIN, INDEX_MAX)); }
    public static void setBubblePad(int v) { IosExpPrefs.setInt(BUBBLE_PAD, clamp(v, INDEX_MIN, INDEX_MAX)); }
    public static void setLiquidIdx(int v) { IosExpPrefs.setInt(LIQUID_IDX, clamp(v, 0, 3)); }

    /** Restores every §2 preference to its default. */
    public static void resetAll() {
        IosExpPrefs.setBool(BUBBLE_ENABLED, true);
        IosExpPrefs.setBool(UNREAD_BADGE, true);
        IosExpPrefs.setBool(SEARCH_BAR, true);
        IosExpPrefs.setBool(SELECTION, true);
        IosExpPrefs.setBool(FADE, true);
        IosExpPrefs.setBool(HIDE_GIFT, true);
        IosExpPrefs.setBool(BUBBLE_PROFILE_FADE, true);
        IosExpPrefs.setBool(DIALOGS_BUTTONS, true);
        IosExpPrefs.setBool(DIALOGS_HEADER, true);
        IosExpPrefs.setBool(DIALOGS_SELECTION, true);
        IosExpPrefs.setBool(TAB_LENS, true);
        IosExpPrefs.setBool(PRESS, true);
        IosExpPrefs.setBool(PROFILE_OPEN, true);
        IosExpPrefs.setBool(CHAT_ENTER, false);
        IosExpPrefs.setBool(LIQUID_GLASS, true);
        IosExpPrefs.setBool(BOT_GLASS, true);
        IosExpPrefs.setBool(SCROLLING_ENABLED, true);
        IosExpPrefs.setBool(BUBBLE_ADAPTIVE, true);
        IosExpPrefs.setBool(BUBBLE_GLASS, true);
        IosExpPrefs.setInt(SAFE_MARGIN, MARGIN_DEF);
        IosExpPrefs.setInt(X_IDX, X_IDX_DEF);
        IosExpPrefs.setInt(Y_IDX, Y_IDX_DEF);
        IosExpPrefs.setInt(BUBBLE_PAD, PAD_DEF);
        IosExpPrefs.setInt(LIQUID_IDX, 0);
        IosExpPrefs.setInt(PERF_QUALITY, QUALITY_DEF);
        setGlassPreset(1);
        IosExpPrefs.setLanguage("");
    }
}
