package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.content.SharedPreferences;

import com.exteragram.messenger.exinu.ExInuConfig;

import org.telegram.messenger.ApplicationLoader;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Storage and change listeners for the native iOS Experience port.
 *
 * Values live in the existing ExInuGram preference store (via ExInuConfig) so
 * older settings and migrations keep working. No polling is used anywhere:
 * callers register a Listener and are notified directly by SharedPreferences.
 */
public final class IosExpPrefs {
    public interface Listener {
        void onIosExpChanged(String prefKey);
    }

    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();
    private static SharedPreferences prefs;
    private static boolean listening;
    // Strong reference required: SharedPreferences keeps listeners weakly.
    private static final SharedPreferences.OnSharedPreferenceChangeListener PREFS_LISTENER = (sp, key) -> {
        if (key == null) {
            return;
        }
        for (Listener l : LISTENERS) {
            try {
                l.onIosExpChanged(key);
            } catch (Throwable ignored) {
            }
        }
    };

    private IosExpPrefs() {
    }

    public static synchronized void init(Context context) {
        if (prefs != null) {
            return;
        }
        Context ctx = context != null ? context.getApplicationContext() : ApplicationLoader.applicationContext;
        if (ctx == null) {
            return;
        }
        prefs = ctx.getSharedPreferences("exinu_settings", Context.MODE_PRIVATE);
        if (!listening) {
            listening = true;
            prefs.registerOnSharedPreferenceChangeListener(PREFS_LISTENER);
        }
    }

    public static void addListener(Listener listener) {
        if (listener != null) {
            LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    public static boolean getBool(String key, boolean def) {
        switch (key) {
            case IosExpSettings.BUBBLE_ENABLED: return ExInuConfig.getIosHeaderCapsule();
            case IosExpSettings.UNREAD_BADGE: return ExInuConfig.getIosUnreadBadge();
            case IosExpSettings.SEARCH_BAR: return ExInuConfig.getIosSearchBar();
            case IosExpSettings.SELECTION: return ExInuConfig.getIosSelection();
            case IosExpSettings.FADE: return ExInuConfig.getIosFade();
            case IosExpSettings.HIDE_GIFT: return ExInuConfig.getIosHideGift();
            case IosExpSettings.BUBBLE_PROFILE_FADE: return ExInuConfig.getIosBubbleProfileFade();
            case IosExpSettings.DIALOGS_BUTTONS: return ExInuConfig.getIosDialogsButtons();
            case IosExpSettings.DIALOGS_HEADER: return ExInuConfig.getIosDialogsHeader();
            case IosExpSettings.DIALOGS_SELECTION: return ExInuConfig.getIosDialogsSelection();
            case IosExpSettings.TAB_LENS: return ExInuConfig.getIosTabLens();
            case IosExpSettings.PRESS: return ExInuConfig.getIosPress();
            case IosExpSettings.PROFILE_OPEN: return ExInuConfig.getIosProfileOpen();
            case IosExpSettings.CHAT_ENTER: return ExInuConfig.getIosChatEnter();
            case IosExpSettings.LIQUID_GLASS: return ExInuConfig.getIosLiquidGlass();
            case IosExpSettings.BOT_GLASS: return ExInuConfig.getIosBotGlass();
            case IosExpSettings.SCROLLING_ENABLED: return ExInuConfig.getIosLegacyScrolling();
            case IosExpSettings.BUBBLE_ADAPTIVE: return ExInuConfig.getIosBubbleAdaptive();
            case IosExpSettings.BUBBLE_GLASS: return ExInuConfig.getIosBubbleGlass();
            default: return def;
        }
    }

    public static void setBool(String key, boolean value) {
        switch (key) {
            case IosExpSettings.BUBBLE_ENABLED: ExInuConfig.setIosHeaderCapsule(value); break;
            case IosExpSettings.UNREAD_BADGE: ExInuConfig.setIosUnreadBadge(value); break;
            case IosExpSettings.SEARCH_BAR: ExInuConfig.setIosSearchBar(value); break;
            case IosExpSettings.SELECTION: ExInuConfig.setIosSelection(value); break;
            case IosExpSettings.FADE: ExInuConfig.setIosFade(value); break;
            case IosExpSettings.HIDE_GIFT: ExInuConfig.setIosHideGift(value); break;
            case IosExpSettings.BUBBLE_PROFILE_FADE: ExInuConfig.setIosBubbleProfileFade(value); break;
            case IosExpSettings.DIALOGS_BUTTONS: ExInuConfig.setIosDialogsButtons(value); break;
            case IosExpSettings.DIALOGS_HEADER: ExInuConfig.setIosDialogsHeader(value); break;
            case IosExpSettings.DIALOGS_SELECTION: ExInuConfig.setIosDialogsSelection(value); break;
            case IosExpSettings.TAB_LENS: ExInuConfig.setIosTabLens(value); break;
            case IosExpSettings.PRESS: ExInuConfig.setIosPress(value); break;
            case IosExpSettings.PROFILE_OPEN: ExInuConfig.setIosProfileOpen(value); break;
            case IosExpSettings.CHAT_ENTER: ExInuConfig.setIosChatEnter(value); break;
            case IosExpSettings.LIQUID_GLASS: ExInuConfig.setIosLiquidGlass(value); break;
            case IosExpSettings.BOT_GLASS: ExInuConfig.setIosBotGlass(value); break;
            case IosExpSettings.SCROLLING_ENABLED: ExInuConfig.setIosLegacyScrolling(value); break;
            case IosExpSettings.BUBBLE_ADAPTIVE: ExInuConfig.setIosBubbleAdaptive(value); break;
            case IosExpSettings.BUBBLE_GLASS: ExInuConfig.setIosBubbleGlass(value); break;
            default: break;
        }
    }

    public static int getInt(String key, int def) {
        switch (key) {
            case IosExpSettings.GLASS_PRESET: return ExInuConfig.getIosGlassPreset();
            case IosExpSettings.GLASS_REFRACT: return ExInuConfig.getIosGlassRefract();
            case IosExpSettings.GLASS_OPTICS: return ExInuConfig.getIosGlassOptics();
            case IosExpSettings.GLASS_TINT: return ExInuConfig.getIosGlassTint();
            case IosExpSettings.GLASS_BLUR: return ExInuConfig.getIosGlassBlur();
            case IosExpSettings.GLASS_VIBRANCE: return ExInuConfig.getIosGlassVibrance();
            case IosExpSettings.GLASS_RIM: return ExInuConfig.getIosGlassRim();
            case IosExpSettings.GLASS_LIGHT: return ExInuConfig.getIosGlassLight();
            case IosExpSettings.GLASS_FRINGE: return ExInuConfig.getIosGlassFringe();
            case IosExpSettings.GLARE_V4: return ExInuConfig.getIosGlareV4();
            case IosExpSettings.PERF_QUALITY: return ExInuConfig.getIosPerfQuality();
            case IosExpSettings.SAFE_MARGIN: return ExInuConfig.getIosSafeMargin();
            case IosExpSettings.X_IDX: return ExInuConfig.getIosBubbleXIdx();
            case IosExpSettings.Y_IDX: return ExInuConfig.getIosBubbleYIdx();
            case IosExpSettings.BUBBLE_PAD: return ExInuConfig.getIosBubblePadIdx();
            case IosExpSettings.LIQUID_IDX: return ExInuConfig.getIosLiquidIdx();
            default: return def;
        }
    }

    public static void setInt(String key, int value) {
        switch (key) {
            case IosExpSettings.GLASS_PRESET: ExInuConfig.setIosGlassPreset(value); break;
            case IosExpSettings.GLASS_REFRACT:
                ExInuConfig.setIosGlassRefract(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_OPTICS:
                ExInuConfig.setIosGlassOptics(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_TINT:
                ExInuConfig.setIosGlassTint(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_BLUR:
                ExInuConfig.setIosGlassBlur(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_VIBRANCE:
                ExInuConfig.setIosGlassVibrance(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_RIM:
                ExInuConfig.setIosGlassRim(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_LIGHT:
                ExInuConfig.setIosGlassLight(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLASS_FRINGE:
                ExInuConfig.setIosGlassFringe(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.GLARE_V4:
                ExInuConfig.setIosGlareV4(value);
                ExInuConfig.setIosGlassPreset(0);
                break;
            case IosExpSettings.PERF_QUALITY: ExInuConfig.setIosPerfQuality(value); break;
            case IosExpSettings.SAFE_MARGIN: ExInuConfig.setIosSafeMargin(value); break;
            case IosExpSettings.X_IDX: ExInuConfig.setIosBubbleXIdx(value); break;
            case IosExpSettings.Y_IDX: ExInuConfig.setIosBubbleYIdx(value); break;
            case IosExpSettings.BUBBLE_PAD: ExInuConfig.setIosBubblePadIdx(value); break;
            case IosExpSettings.LIQUID_IDX: ExInuConfig.setIosLiquidIdx(value); break;
            default: break;
        }
    }

    public static String getLanguage() {
        if (prefs == null) {
            init(ApplicationLoader.applicationContext);
        }
        if (prefs == null) {
            return "";
        }
        String v = prefs.getString("iosexp_ui_language", "");
        return v == null ? "" : v;
    }

    public static void setLanguage(String language) {
        if (prefs == null) {
            init(ApplicationLoader.applicationContext);
        }
        if (prefs == null) {
            return;
        }
        String value = language == null ? "" : language;
        prefs.edit().putString("iosexp_ui_language", value).apply();
    }
}
