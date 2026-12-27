package org.telegram.ui;

import android.content.SharedPreferences;

import com.exteragram.messenger.backup.PreferencesUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public final class BadgeRegistry {
    private static final String ENDPOINT = "https://entaytion.is-a.dev/api/entinygram/badges";
    private static final String PREFS_NAME = "exinu_settings";
    private static final String KEY_MANIFEST = "badges_manifest";
    private static final String KEY_ETAG = "badges_etag";
    private static final String KEY_LAST_FETCH = "badges_last_fetch";
    private static final String KEY_AUTO_REFRESH = "badges_auto_refresh";

    private static final long REFRESH_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private static final Object LOCK = new Object();

    private static Map<String, BadgeInfo> badges;
    private static Map<Long, String> holderToSlug;

    public static final class BadgeInfo {
        public final String slug;
        public final String title;
        public final String description;
        public final long emojiId;

        public BadgeInfo(String slug, String title, String description, long emojiId) {
            this.slug = slug;
            this.title = title;
            this.description = description;
            this.emojiId = emojiId;
        }
    }

    private BadgeRegistry() {
    }

    private static SharedPreferences prefs() {
        return PreferencesUtils.getPreferences(PREFS_NAME);
    }

    public static void init() {
        synchronized (LOCK) {
            if (badges != null && holderToSlug != null) {
                return;
            }
            badges = new HashMap<>();
            holderToSlug = new HashMap<>();
            loadFromPrefs();
        }
    }

    private static void loadFromPrefs() {
        String manifest = prefs().getString(KEY_MANIFEST, null);
        if (manifest == null || manifest.isEmpty()) {
            return;
        }
        parse(manifest);
    }

    public static void fetchIfStale(boolean force) {
        init();
        long now = System.currentTimeMillis();
        long lastFetch = getLastFetchTime();
        if (!force && lastFetch > 0 && now - lastFetch < REFRESH_INTERVAL_MS) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            HttpURLConnection connection = null;
            try {
                SharedPreferences prefs = prefs();
                String etag = prefs.getString(KEY_ETAG, "");
                connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestProperty("Accept", "application/json");
                if (etag != null && !etag.isEmpty()) {
                    connection.setRequestProperty("If-None-Match", etag);
                }

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    String body = readResponseBody(connection);
                    parse(body);
                    String newEtag = connection.getHeaderField("ETag");
                    SharedPreferences.Editor editor = prefs.edit();
                    if (newEtag != null && !newEtag.isEmpty()) {
                        editor.putString(KEY_ETAG, newEtag);
                    } else {
                        editor.remove(KEY_ETAG);
                    }
                    editor.putLong(KEY_LAST_FETCH, System.currentTimeMillis());
                    editor.apply();
                } else if (responseCode == HttpURLConnection.HTTP_NOT_MODIFIED) {
                    prefs.edit().putLong(KEY_LAST_FETCH, System.currentTimeMillis()).apply();
                } else {
                    FileLog.e("BadgeRegistry: unexpected HTTP " + responseCode);
                }
            } catch (Exception e) {
                FileLog.e("BadgeRegistry: fetch failed", e);
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private static String readResponseBody(HttpURLConnection connection) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString();
    }

    private static void parse(String json) {
        if (json == null || json.isEmpty()) {
            return;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONArray badgesArray = root.optJSONArray("badges");
            JSONArray holdersArray = root.optJSONArray("holders");
            if (badgesArray == null) {
                badgesArray = new JSONArray();
            }
            if (holdersArray == null) {
                holdersArray = new JSONArray();
            }

            Map<String, BadgeInfo> newBadges = new HashMap<>();
            for (int i = 0; i < badgesArray.length(); i++) {
                JSONObject badgeObject = badgesArray.optJSONObject(i);
                if (badgeObject == null) {
                    continue;
                }
                String slug = badgeObject.optString("slug", "");
                if (slug.isEmpty()) {
                    continue;
                }
                long emojiId = 0;
                try {
                    String emojiIdString = badgeObject.optString("emojiId", "");
                    if (!emojiIdString.isEmpty()) {
                        emojiId = Long.parseLong(emojiIdString);
                    }
                } catch (NumberFormatException e) {
                    FileLog.e("BadgeRegistry: invalid emojiId for " + slug, e);
                }
                BadgeInfo info = new BadgeInfo(
                        slug,
                        readLocalizedString(badgeObject, "title"),
                        readLocalizedString(badgeObject, "description"),
                        emojiId
                );
                newBadges.put(slug, info);
            }

            Map<Long, String> newHolders = new HashMap<>();
            for (int i = 0; i < holdersArray.length(); i++) {
                JSONObject holderObject = holdersArray.optJSONObject(i);
                if (holderObject == null) {
                    continue;
                }
                String idString = holderObject.optString("id", "");
                String badgeSlug = holderObject.optString("badge", "");
                if (idString.isEmpty() || badgeSlug.isEmpty() || !newBadges.containsKey(badgeSlug)) {
                    continue;
                }
                long id;
                try {
                    id = Long.parseLong(idString);
                } catch (NumberFormatException e) {
                    continue;
                }
                newHolders.put(normalizeId(id), badgeSlug);
            }

            synchronized (LOCK) {
                badges = newBadges;
                holderToSlug = newHolders;
            }
            prefs().edit().putString(KEY_MANIFEST, json).apply();
        } catch (Exception e) {
            FileLog.e("BadgeRegistry: failed to parse manifest", e);
        }
    }

    private static String readLocalizedString(JSONObject object, String key) {
        Object value = object.opt(key);
        if (value instanceof JSONObject) {
            JSONObject localized = (JSONObject) value;
            String preferred = localized.optString("en", "");
            if (!preferred.isEmpty()) {
                return preferred;
            }
            String language = Locale.getDefault().getLanguage();
            if (language != null && !language.isEmpty()) {
                String languageValue = localized.optString(language, "");
                if (!languageValue.isEmpty()) {
                    return languageValue;
                }
            }
            Iterator<String> keys = localized.keys();
            while (keys.hasNext()) {
                String candidate = localized.optString(keys.next(), "");
                if (!candidate.isEmpty()) {
                    return candidate;
                }
            }
            return "";
        }
        if (value instanceof String) {
            return (String) value;
        }
        return object.optString(key, "");
    }

    public static String getBadgeForUser(long userId) {
        init();
        if (userId == 0) {
            return null;
        }
        long normalized = normalizeId(userId);
        synchronized (LOCK) {
            return holderToSlug.get(normalized);
        }
    }

    public static void applyTo(TLRPC.User user) {
        if (user == null) return;
        if (user.bot_verification_icon != 0) return;
        String slug = getBadgeForUser(user.id);
        if (slug == null) return;
        synchronized (LOCK) {
            BadgeInfo info = badges.get(slug);
            if (info != null && info.emojiId != 0) {
                user.bot_verification_icon = info.emojiId;
            }
        }
    }

    public static void applyTo(TLRPC.Chat chat) {
        if (chat == null) return;
        if (chat.bot_verification_icon != 0) return;
        String slug = getBadgeForUser(-chat.id);
        if (slug == null) return;
        synchronized (LOCK) {
            BadgeInfo info = badges.get(slug);
            if (info != null && info.emojiId != 0) {
                chat.bot_verification_icon = info.emojiId;
            }
        }
    }

    public static boolean isAutoRefreshEnabled() {
        return prefs().getBoolean(KEY_AUTO_REFRESH, false);
    }

    public static void setAutoRefreshEnabled(boolean enabled) {
        prefs().edit().putBoolean(KEY_AUTO_REFRESH, enabled).apply();
    }

    public static long getLastFetchTime() {
        return prefs().getLong(KEY_LAST_FETCH, 0L);
    }

    public static int getHolderCount() {
        init();
        synchronized (LOCK) {
            return holderToSlug.size();
        }
    }

    private static long normalizeId(long rawId) {
        long id = Math.abs(rawId);
        if (id > 1_000_000_000_000L) {
            id -= 1_000_000_000_000L;
        }
        return id;
    }
}
