package org.telegram.ui;

import android.content.SharedPreferences;

import com.exteragram.messenger.backup.PreferencesUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PerformanceModeController {
    private static final String PREFS_NAME = "exinu_settings";
    private static final String KEY_PROFILE = "perf_profile";
    private static final String KEY_FLAGS_PREFIX = "perf_flags_";

    private static final Map<PerformanceProfile, Set<String>> DEFAULT_FLAGS;

    static {
        Map<PerformanceProfile, Set<String>> flags = new HashMap<>();
        flags.put(PerformanceProfile.BALANCED, Collections.emptySet());
        flags.put(PerformanceProfile.PERFORMANCE, Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
                "perf.disable_prefetch",
                "perf.lower_decode",
                "perf.static_stickers"
        ))));
        flags.put(PerformanceProfile.BATTERY_SAVER, Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
                "perf.disable_prefetch",
                "perf.lower_decode",
                "perf.static_stickers",
                "perf.disable_background_animations"
        ))));
        DEFAULT_FLAGS = Collections.unmodifiableMap(flags);
    }

    private PerformanceModeController() {
    }

    private static SharedPreferences prefs() {
        // ExInuConfig is Kotlin-only; access the same exinu_settings file from Java.
        return PreferencesUtils.getPreferences(PREFS_NAME);
    }

    private static String flagsKey(PerformanceProfile profile) {
        return KEY_FLAGS_PREFIX + profile.name().toLowerCase(Locale.ROOT);
    }

    public static PerformanceProfile getCurrentProfile() {
        int id = prefs().getInt(KEY_PROFILE, PerformanceProfile.BALANCED.getPrefId());
        for (PerformanceProfile profile : PerformanceProfile.values()) {
            if (profile.getPrefId() == id) {
                return profile;
            }
        }
        return PerformanceProfile.BALANCED;
    }

    public static void setProfile(PerformanceProfile profile) {
        if (profile == null) {
            profile = PerformanceProfile.BALANCED;
        }
        prefs().edit().putInt(KEY_PROFILE, profile.getPrefId()).apply();
    }

    private static Set<String> getEnabledFlags(PerformanceProfile profile) {
        Set<String> defaults = DEFAULT_FLAGS.get(profile);
        if (defaults == null || defaults.isEmpty()) {
            return Collections.emptySet();
        }
        SharedPreferences prefs = prefs();
        String storeKey = flagsKey(profile);
        if (!prefs.contains(storeKey)) {
            return defaults;
        }
        String stored = prefs.getString(storeKey, "");
        if (stored == null || stored.isEmpty()) {
            return defaults;
        }
        Set<String> result = new HashSet<>();
        for (String token : stored.split(",")) {
            String trimmed = token.trim();
            if (defaults.contains(trimmed)) {
                result.add(trimmed);
            }
        }
        return result;
    }

    public static boolean isEnabled(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        return getEnabledFlags(getCurrentProfile()).contains(key);
    }
}
