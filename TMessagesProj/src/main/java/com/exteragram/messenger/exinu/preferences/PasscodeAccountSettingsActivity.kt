/*
 * ExInuGram: per-account passcode settings.
 * Adapted from Inugram (MIT, Copyright 2026 alina sireneva).
 */

package com.exteragram.messenger.exinu.preferences

import android.app.Dialog
import android.view.View
import android.widget.TextView
import com.exteragram.messenger.exinu.security.PasscodeHelper
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.ContactsController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.PasscodeActivity
import java.util.ArrayList

class PasscodeAccountSettingsActivity(private val account: Int) : BasePreferencesActivity() {

    override fun getTitle(): String {
        val user = UserConfig.getInstance(account).currentUser ?: return ""
        return ContactsController.formatName(user.first_name, user.last_name)
    }

    override fun onResume() {
        super.onResume()
        listView.adapter?.update(true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val hasCode = PasscodeHelper.hasPasscodeForAccount(account)

        items.add(
            uButton(
                EDIT,
                getString(if (hasCode) R.string.ExinuPasscodeEdit else R.string.ExinuPasscodeSet)
            )
        )
        if (hasCode) {
            items.add(uButton(REMOVE, getString(R.string.ExinuPasscodeRemove), red = true))
        }
        items.add(UItem.asShadow(null))

        if (hasCode) {
            items.add(
                uCheck(
                    HIDE,
                    getString(R.string.ExinuPasscodeHideAccount),
                    PasscodeHelper.isAccountHiddenByPasscode(account)
                )
            )
            items.add(UItem.asShadow(getString(R.string.ExinuPasscodeHideAccountInfo)))
        }

        items.add(
            uCheck(
                ALLOW_PANIC,
                getString(R.string.ExinuPasscodeAllowPanic),
                PasscodeHelper.isAccountAllowPanic(account)
            )
        )
        items.add(UItem.asShadow(getString(R.string.ExinuPasscodeAllowPanicInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            EDIT -> {
                val frag = PasscodeActivity(PasscodeActivity.TYPE_SETUP_CODE)
                frag.exinu_account = account
                presentFragment(frag)
            }
            REMOVE -> confirmRemove()
            HIDE -> {
                toggleBooleanSettingAndRefresh(item) { hide ->
                    PasscodeHelper.setAccountHidden(account, hide)
                }
                postAccountsChanged()
            }
            ALLOW_PANIC -> toggleBooleanSettingAndRefresh(item) { allow ->
                PasscodeHelper.setAccountAllowPanic(account, allow)
            }
        }
    }

    private fun confirmRemove() {
        val ctx = parentActivity ?: return
        val dialog = AlertDialog.Builder(ctx, resourceProvider)
            .setTitle(getString(R.string.ExinuPasscodeRemove))
            .setMessage(getString(R.string.ExinuPasscodeRemoveConfirm))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.DisablePasscodeTurnOff)) { _, _ ->
                val wasHidden = PasscodeHelper.isAccountHiddenByPasscode(account)
                PasscodeHelper.removeForAccount(account)
                if (wasHidden) postAccountsChanged()
                listView.adapter?.update(true)
            }
            .create()
        showDialog(dialog)
        (dialog.getButton(Dialog.BUTTON_POSITIVE) as? TextView)
            ?.setTextColor(getThemedColor(Theme.key_text_RedBold))
    }

    private fun postAccountsChanged() {
        for (i in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
            if (UserConfig.getInstance(i).isClientActivated) {
                NotificationCenter.getInstance(i).postNotificationName(NotificationCenter.mainUserInfoChanged)
            }
        }
    }

    companion object {
        private const val EDIT = 1
        private const val REMOVE = 2
        private const val HIDE = 3
        private const val ALLOW_PANIC = 4
    }
}
