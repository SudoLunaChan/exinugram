/*
 * ExInuGram: security preferences.
 * Adapted from Inugram's InuConfig (MIT, Copyright 2026 alina sireneva).
 * Stored in a private prefs file so secrets-like security toggles never mix with cloud backups.
 */

package com.exteragram.messenger.exinu

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.telegram.messenger.ApplicationLoader

object ExInuConfig {
    private val prefs: SharedPreferences by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences("exinu_settings", Context.MODE_PRIVATE)
    }

    private fun getBoolean(key: String, def: Boolean): Boolean = prefs.getBoolean(key, def)
    private fun setBoolean(key: String, value: Boolean) = prefs.edit { putBoolean(key, value) }

    /** Require biometric/device credential confirmation before deleting or clearing chats. */
    @get:JvmStatic
    @set:JvmStatic
    var biometricConfirmDeleteChat: Boolean
        get() = getBoolean("biometricConfirmDeleteChat", false)
        set(value) = setBoolean("biometricConfirmDeleteChat", value)

    /** Require biometric/device credential confirmation before logging out. */
    @get:JvmStatic
    @set:JvmStatic
    var biometricConfirmLogout: Boolean
        get() = getBoolean("biometricConfirmLogout", false)
        set(value) = setBoolean("biometricConfirmLogout", value)

    /** Ask for explicit confirmation on passive biometrics (face/iris) when available. */
    @get:JvmStatic
    @set:JvmStatic
    var biometricRequireConfirmation: Boolean
        get() = getBoolean("biometricRequireConfirmation", true)
        set(value) = setBoolean("biometricRequireConfirmation", value)

    /** Allow device PIN/pattern/password as a fallback instead of biometrics only. */
    @get:JvmStatic
    @set:JvmStatic
    var biometricAllowDeviceCredential: Boolean
        get() = getBoolean("biometricAllowDeviceCredential", false)
        set(value) = setBoolean("biometricAllowDeviceCredential", value)
}
