/*
 * ExInuGram: stable, small entry points for hooks added to stock exteraGram classes.
 */

package com.exteragram.messenger.exinu

import android.content.Intent
import com.exteragram.messenger.exinu.security.PasscodeHelper
import org.telegram.ui.LaunchActivity

object ExInuHooks {
    @JvmStatic
    fun handleIntent(activity: LaunchActivity, intent: Intent?): Boolean =
        PasscodeHelper.tryHandleDeepLink(activity, intent)

    @JvmStatic
    fun onAuthSuccess(account: Int) {
        // A fresh login starts with a clean slate for the reused account slot.
        PasscodeHelper.removeForAccount(account)
    }
}
