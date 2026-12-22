/*
 * ExInuGram: per-account passcodes, panic code and hidden accounts.
 * Ported and adapted from Inugram's PasscodeHelper (MIT, Copyright 2026 alina sireneva).
 */

package com.exteragram.messenger.exinu.security

import android.content.Context
import android.content.Intent
import android.util.Base64
import com.exteragram.messenger.exinu.preferences.PasscodeSettingsActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.MessagesController
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import org.telegram.ui.LaunchActivity
import org.telegram.ui.PasscodeActivity

object PasscodeHelper {
    const val PANIC_ACCOUNT = Int.MAX_VALUE
    private const val DEEP_LINK_HOST = "exinusettings"

    private val prefs by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences("exinu_passcode", Context.MODE_PRIVATE)
    }

    /**
     * Checks the stock passcode plus ExInuGram's panic code and per-account passcodes.
     *
     * - Panic code logs out every activated account that has not opted out and keeps the app locked.
     * - A per-account passcode unlocks the app and switches to that account when called from
     *   [LaunchActivity].
     * - Otherwise falls back to the stock passcode.
     */
    @JvmStatic
    fun check(activity: Any?, passcode: String): Boolean {
        if (hasPasscodeForAccount(PANIC_ACCOUNT) && verify(PANIC_ACCOUNT, passcode)) {
            for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
                if (UserConfig.getInstance(a).isClientActivated && isAccountAllowPanic(a)) {
                    MessagesController.getInstance(a).performLogout(1)
                }
            }
            return false
        }
        val launch = activity as? LaunchActivity
        if (launch != null) {
            for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
                if (!UserConfig.getInstance(a).isClientActivated) continue
                if (hasPasscodeForAccount(a) && verify(a, passcode)) {
                    if (a != UserConfig.selectedAccount) {
                        launch.switchToAccount(a, true)
                    }
                    return true
                }
            }
        }
        return SharedConfig.checkPasscode(passcode)
    }

    private fun verify(account: Int, passcode: String): Boolean =
        SecretHash.verify(prefs, "passcodeHash$account", "passcodeSalt$account", passcode)

    @JvmStatic
    fun handleSetupSubmit(activity: PasscodeActivity, passcode: String): Boolean {
        if (activity.exinu_account == -1) return false
        setForAccount(passcode, activity.exinu_account)
        AndroidUtilities.hideKeyboard(activity.fragmentView)
        activity.finishFragment()
        return true
    }

    @JvmStatic
    fun setForAccount(passcode: String, account: Int) {
        SecretHash.store(prefs, "passcodeHash$account", "passcodeSalt$account", passcode)
    }

    @JvmStatic
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    @JvmStatic
    fun removeForAccount(account: Int) {
        prefs.edit()
            .remove("passcodeHash$account")
            .remove("passcodeSalt$account")
            .remove("hide$account")
            .remove("allowPanic$account")
            .apply()
    }

    @JvmStatic
    fun hasPasscodeForAccount(account: Int): Boolean =
        prefs.contains("passcodeHash$account") && prefs.contains("passcodeSalt$account")

    /** Raw hidden preference, independent from password changes. */
    @JvmStatic
    fun isAccountHiddenByPasscode(account: Int): Boolean =
        hasPasscodeForAccount(account) && prefs.getBoolean("hide$account", false)

    @JvmStatic
    fun isAccountHidden(account: Int): Boolean =
        isAccountHiddenByPasscode(account) ||
            (ParanoiaHelper.hidesOtherAccounts() && account != UserConfig.selectedAccount)

    /**
     * Called when the last visible account logs out. Hidden accounts must stay reachable only
     * through the lock screen, so lock the app if any activated hidden account remains.
     */
    @JvmStatic
    fun lockIfHiddenAccountsLeft(): Boolean {
        val hasHidden = (0 until UserConfig.MAX_ACCOUNT_COUNT).any {
            UserConfig.getInstance(it).isClientActivated && isAccountHiddenByPasscode(it)
        }
        if (!hasHidden) return false
        SharedConfig.appLocked = true
        SharedConfig.saveConfig()
        return true
    }

    @JvmStatic
    fun setAccountHidden(account: Int, hide: Boolean) {
        prefs.edit().putBoolean("hide$account", hide).apply()
    }

    @JvmStatic
    fun isAccountAllowPanic(account: Int): Boolean = prefs.getBoolean("allowPanic$account", true)

    @JvmStatic
    fun setAccountAllowPanic(account: Int, allow: Boolean) {
        prefs.edit().putBoolean("allowPanic$account", allow).apply()
    }

    @JvmStatic
    fun hasPanicCode(): Boolean = hasPasscodeForAccount(PANIC_ACCOUNT)

    @JvmStatic
    fun isSettingsHidden(): Boolean = prefs.getBoolean("hideSettings", false)

    @JvmStatic
    fun setSettingsHidden(hide: Boolean) {
        prefs.edit().putBoolean("hideSettings", hide).apply()
    }

    @JvmStatic
    fun getSettingsKey(): String {
        prefs.getString("settingsHash", null)?.takeIf { it.isNotEmpty() }?.let { return it }
        val bytes = ByteArray(8).also { Utilities.random.nextBytes(it) }
        val hash = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        prefs.edit().putString("settingsHash", hash).apply()
        return hash
    }

    @JvmStatic
    fun tryHandleDeepLink(activity: LaunchActivity, intent: Intent?): Boolean {
        val uri = intent?.data ?: return false
        if (AndroidUtilities.needShowPasscode(true) || SharedConfig.isWaitingForPasscodeEnter) return false
        val (host, key) = when (uri.scheme) {
            "tg" -> (uri.host ?: return false) to (uri.pathSegments.firstOrNull() ?: uri.getQueryParameter("key"))
            "http", "https" -> {
                if (uri.host != "t.me" && uri.host != "telegram.me") return false
                val segs = uri.pathSegments
                if (segs.size < 2) return false
                segs[0] to segs[1]
            }
            else -> return false
        }
        if (host != DEEP_LINK_HOST || key.isNullOrEmpty() || key != getSettingsKey()) return false
        activity.actionBarLayout.presentFragment(PasscodeSettingsActivity())
        return true
    }
}
