package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.view.View;

import com.exteragram.messenger.exinu.iosexp.i18n.IosExpStrings;

import java.util.Locale;

/** Process-wide entry point for the native iOS Experience implementation. */
public final class IosExpNative {
    private IosExpNative() {
    }

    public static void start(Context context) {
        IosExpPrefs.init(context);
        IosExpLog.write("init", "Native iOS Experience 2.0.0 started");
    }

    public static void refresh() {
        IosExpLog.write("refresh", "prefs refreshed preset=" + IosExpSettings.getGlassPreset()
                + " quality=" + IosExpSettings.getPerfQuality());
    }

    public static void pushLanguage(String language) {
        IosExpLog.write("i18n", "language=" + (language == null ? Locale.getDefault().getLanguage() : language)
                + " ui=" + IosExpStrings.effectiveLanguage());
    }

    public static void syncLogging() {
        IosExpLog.write("log", "engineLog=" + com.exteragram.messenger.exinu.ExInuConfig.INSTANCE.getIosEngineLog());
    }

    public static String compat() {
        return "Native iOS Experience 2.0.0"
                + "\nLanguage: " + IosExpStrings.effectiveLanguage()
                + "\nPreset: " + IosExpSettings.getGlassPreset()
                + "\nQuality: " + IosExpSettings.getPerfQuality()
                + "\nHooks: native (no dex, no reflection)";
    }

    public static View preview(Context context, boolean list) {
        return new GlassPreviewView(context);
    }
}
