/*
 * ExInuGram: security helpers ported from Inugram (MIT, Copyright 2026 alina sireneva).
 * Adapted for exteraGram's package layout and preferences.
 */

package com.exteragram.messenger.exinu.security

import android.content.SharedPreferences
import android.util.Base64
import org.telegram.messenger.FileLog
import org.telegram.messenger.Utilities
import java.nio.charset.StandardCharsets

/**
 * Salted SHA-256 for fork-local secrets (per-account passcodes, panic code).
 *
 * These secrets deliberately live in a separate SharedPreferences file and are never
 * included in exteraGram settings backups.
 */
object SecretHash {
    private fun hash(code: String, salt: ByteArray): String {
        val pwd = code.toByteArray(StandardCharsets.UTF_8)
        val bytes = ByteArray(16 + pwd.size + 16)
        System.arraycopy(salt, 0, bytes, 0, 16)
        System.arraycopy(pwd, 0, bytes, 16, pwd.size)
        System.arraycopy(salt, 0, bytes, pwd.size + 16, 16)
        return Utilities.bytesToHex(Utilities.computeSHA256(bytes, 0, bytes.size.toLong()))
    }

    fun store(prefs: SharedPreferences, hashKey: String, saltKey: String, code: String) {
        try {
            val salt = ByteArray(16).also { Utilities.random.nextBytes(it) }
            prefs.edit()
                .putString(hashKey, hash(code, salt))
                .putString(saltKey, Base64.encodeToString(salt, Base64.NO_WRAP))
                .apply()
        } catch (e: Exception) {
            FileLog.e(e)
        }
    }

    fun verify(prefs: SharedPreferences, hashKey: String, saltKey: String, code: String): Boolean = try {
        val stored = prefs.getString(hashKey, "") ?: ""
        if (stored.isEmpty()) {
            false
        } else {
            val saltB64 = prefs.getString(saltKey, "") ?: ""
            val salt = if (saltB64.isNotEmpty()) Base64.decode(saltB64, Base64.NO_WRAP) else ByteArray(0)
            stored == hash(code, salt)
        }
    } catch (e: Exception) {
        FileLog.e(e)
        false
    }
}
