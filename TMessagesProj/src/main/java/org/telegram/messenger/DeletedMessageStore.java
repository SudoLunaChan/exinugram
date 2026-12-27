package org.telegram.messenger;

import android.content.SharedPreferences;

import com.exteragram.messenger.backup.PreferencesUtils;

import org.json.JSONObject;
import org.telegram.SQLite.SQLiteDatabase;
import org.telegram.SQLite.SQLitePreparedStatement;
import org.telegram.tgnet.TLRPC;

import java.io.File;

public final class DeletedMessageStore {

    private static final String PREFS_NAME = "exinu_settings";
    private static final String KEY_ENABLED = "deleted_keep_enabled";
    private static final String DB_NAME = "deleted_messages.db";
    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS deleted_messages (" +
                    "id INTEGER, " +
                    "dialog_id INTEGER, " +
                    "date INTEGER, " +
                    "text TEXT, " +
                    "media_type INTEGER, " +
                    "media_data TEXT, " +
                    "deleted_at INTEGER, " +
                    "PRIMARY KEY (id, dialog_id));";

    private static final Object LOCK = new Object();
    private static SQLiteDatabase database;
    private static int openAccount = -1;

    private DeletedMessageStore() {
    }

    private static SharedPreferences prefs() {
        return PreferencesUtils.getPreferences(PREFS_NAME);
    }

    public static boolean isEnabled() {
        return prefs().getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(boolean enabled) {
        prefs().edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    private static SQLiteDatabase openDb() {
        File filesDir = ApplicationLoader.getFilesDirFixed();
        if (filesDir == null) {
            return null;
        }
        int account = UserConfig.selectedAccount;
        File dbDir = filesDir;
        if (account > 0) {
            File accountDir = new File(filesDir, "account" + account);
            if (accountDir.isDirectory() || accountDir.mkdirs()) {
                dbDir = accountDir;
            }
        }
        File dbFile = new File(dbDir, DB_NAME);
        SQLiteDatabase db = null;
        try {
            db = new SQLiteDatabase(dbFile.getPath());
            db.executeFast("PRAGMA secure_delete = ON").stepThis().dispose();
            db.executeFast("PRAGMA temp_store = MEMORY").stepThis().dispose();
            db.executeFast(CREATE_TABLE_SQL).stepThis().dispose();
            return db;
        } catch (Exception e) {
            FileLog.e(e);
            if (db != null) {
                db.close();
            }
            return null;
        }
    }

    private static SQLiteDatabase getDatabaseLocked() {
        int account = UserConfig.selectedAccount;
        if (database != null && openAccount == account) {
            return database;
        }
        if (database != null) {
            try {
                database.close();
            } catch (Exception e) {
                FileLog.e(e);
            }
            database = null;
            openAccount = -1;
        }
        SQLiteDatabase db = openDb();
        if (db != null) {
            database = db;
            openAccount = account;
        }
        return db;
    }

    public static void store(TLRPC.Message msg, long dialogId) {
        if (msg == null || !isEnabled()) {
            return;
        }
        synchronized (LOCK) {
            SQLiteDatabase db = getDatabaseLocked();
            if (db == null) {
                return;
            }
            SQLitePreparedStatement state = null;
            try {
                state = db.executeFast("INSERT OR REPLACE INTO deleted_messages " +
                        "(id, dialog_id, date, text, media_type, media_data, deleted_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)");
                state.requery();
                state.bindLong(1, msg.id);
                state.bindLong(2, dialogId);
                state.bindLong(3, msg.date);
                state.bindString(4, msg.message != null ? msg.message : "");
                state.bindInteger(5, getMediaType(msg.media));
                state.bindString(6, getMediaData(msg.media));
                state.bindLong(7, System.currentTimeMillis());
                state.step();
            } catch (Exception e) {
                FileLog.e(e);
            } finally {
                if (state != null) {
                    state.dispose();
                }
            }
        }
    }

    public static int getCount() {
        synchronized (LOCK) {
            SQLiteDatabase db = getDatabaseLocked();
            if (db == null) {
                return 0;
            }
            try {
                Integer count = db.executeInt("SELECT COUNT(*) FROM deleted_messages");
                return count != null ? count : 0;
            } catch (Exception e) {
                FileLog.e(e);
                return 0;
            }
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            SQLiteDatabase db = getDatabaseLocked();
            if (db == null) {
                return;
            }
            try {
                db.executeFast("DELETE FROM deleted_messages").stepThis().dispose();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
    }

    private static int getMediaType(TLRPC.MessageMedia media) {
        if (media == null || media instanceof TLRPC.TL_messageMediaEmpty || media instanceof TLRPC.TL_messageMediaUnsupported) {
            return 0;
        }
        if (media instanceof TLRPC.TL_messageMediaPhoto) {
            return 1;
        }
        if (media instanceof TLRPC.TL_messageMediaDocument) {
            return 2;
        }
        if (media instanceof TLRPC.TL_messageMediaWebPage) {
            return 3;
        }
        if (media instanceof TLRPC.TL_messageMediaGeo || media instanceof TLRPC.TL_messageMediaGeoLive) {
            return 4;
        }
        if (media instanceof TLRPC.TL_messageMediaContact) {
            return 5;
        }
        if (media instanceof TLRPC.TL_messageMediaPoll) {
            return 6;
        }
        return 99;
    }

    private static String getMediaData(TLRPC.MessageMedia media) {
        if (media == null) {
            return "";
        }
        try {
            JSONObject json = new JSONObject();
            json.put("class", media.getClass().getSimpleName());
            putIfNotEmpty(json, "description", media.description);
            putIfNotEmpty(json, "title", media.title);
            putIfNotEmpty(json, "address", media.address);
            putIfNotEmpty(json, "phone_number", media.phone_number);
            putIfNotEmpty(json, "first_name", media.first_name);
            putIfNotEmpty(json, "last_name", media.last_name);
            putIfNotEmpty(json, "caption", media.captionLegacy);
            if (media.webpage != null) {
                putIfNotEmpty(json, "url", media.webpage.url);
            }
            return json.toString();
        } catch (Exception e) {
            FileLog.e(e);
            return media.getClass().getSimpleName();
        }
    }

    private static void putIfNotEmpty(JSONObject json, String key, String value) throws Exception {
        if (value != null && !value.isEmpty()) {
            json.put(key, value);
        }
    }
}
