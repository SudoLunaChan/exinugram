/*
 * ExInuGram: per-account passcode, panic code and hidden accounts settings.
 * Adapted from Inugram (MIT, Copyright 2026 alina sireneva) for exteraGram's
 * BasePreferencesActivity / UniversalAdapter UI.
 */

package com.exteragram.messenger.exinu.preferences

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.view.View
import android.widget.TextView
import com.exteragram.messenger.exinu.security.PasscodeHelper
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.ContactsController
import org.telegram.messenger.Emoji
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.UserCell
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.Components.URLSpanNoUnderline
import org.telegram.ui.PasscodeActivity
import java.util.ArrayList

class PasscodeSettingsActivity : BasePreferencesActivity() {

    private var passcodeSet = false
    private val accountCells = HashMap<Int, UserCell>()
    private val nameFm by lazy { TextPaint().apply { textSize = AndroidUtilities.dp(16f).toFloat() }.fontMetricsInt }

    override fun getTitle(): String = getString(R.string.ExinuPasscode)

    override fun onResume() {
        super.onResume()
        passcodeSet = SharedConfig.passcodeHash.isNotEmpty()
        listView.adapter?.update(true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        if (!passcodeSet) {
            items.add(uButton(OPEN_STOCK, getString(R.string.ExinuPasscodeSetStock), R.drawable.msg_permissions))
            items.add(UItem.asShadow(getString(R.string.ExinuPasscodeNeeded)))
            return
        }

        items.add(uButton(OPEN_STOCK, getString(R.string.ExinuPasscodeOpenStockSettings), R.drawable.msg_permissions))
        items.add(UItem.asShadow(null))
        items.add(uCheck(SHOW_IN_SETTINGS, getString(R.string.ExinuPasscodeShowInSettings), !PasscodeHelper.isSettingsHidden()))
        items.add(UItem.asShadow(buildSettingsLinkInfo()))

        items.add(UItem.asHeader(getString(R.string.Account)))
        val ctx = parentActivity ?: return
        val accounts = (0 until UserConfig.MAX_ACCOUNT_COUNT).mapNotNull { a ->
            UserConfig.getInstance(a).currentUser?.let { a to it }
        }
        accounts.forEachIndexed { idx, (a, _) ->
            items.add(UItem.asCustom(ACCOUNT_ROW_BASE + a, buildAccountCell(ctx, a, idx < accounts.lastIndex)))
        }
        items.add(UItem.asShadow(getString(R.string.ExinuPasscodeAccountsInfo)))

        items.add(UItem.asHeader(getString(R.string.ExinuPasscodePanic)))
        items.add(
            uButton(
                SET_PANIC,
                getString(if (PasscodeHelper.hasPanicCode()) R.string.ExinuPasscodePanicEdit else R.string.ExinuPasscodePanicSet)
            )
        )
        if (PasscodeHelper.hasPanicCode()) {
            items.add(uButton(REMOVE_PANIC, getString(R.string.ExinuPasscodePanicRemove), red = true))
        }
        items.add(UItem.asShadow(getString(R.string.ExinuPasscodePanicInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val id = item.id
        if (id >= ACCOUNT_ROW_BASE && id < ACCOUNT_ROW_BASE + UserConfig.MAX_ACCOUNT_COUNT) {
            presentFragment(PasscodeAccountSettingsActivity(id - ACCOUNT_ROW_BASE))
            return
        }
        when (id) {
            OPEN_STOCK -> presentFragment(PasscodeActivity.determineOpenFragment())
            SHOW_IN_SETTINGS -> toggleBooleanSettingAndRefresh(item) { visible ->
                PasscodeHelper.setSettingsHidden(!visible)
            }
            SET_PANIC -> {
                val frag = PasscodeActivity(PasscodeActivity.TYPE_SETUP_CODE)
                frag.exinu_account = PasscodeHelper.PANIC_ACCOUNT
                presentFragment(frag)
            }
            REMOVE_PANIC -> confirmRemovePanic()
        }
    }

    private fun confirmRemovePanic() {
        val ctx = parentActivity ?: return
        val dialog = AlertDialog.Builder(ctx, resourceProvider)
            .setTitle(getString(R.string.ExinuPasscodePanicRemove))
            .setMessage(getString(R.string.ExinuPasscodePanicRemoveConfirm))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.DisablePasscodeTurnOff)) { _, _ ->
                PasscodeHelper.removeForAccount(PasscodeHelper.PANIC_ACCOUNT)
                listView.adapter?.update(true)
            }
            .create()
        showDialog(dialog)
        (dialog.getButton(Dialog.BUTTON_POSITIVE) as? TextView)
            ?.setTextColor(getThemedColor(Theme.key_text_RedBold))
    }

    private fun buildSettingsLinkInfo(): CharSequence {
        val link = "https://t.me/exinusettings/${PasscodeHelper.getSettingsKey()}"
        val info = SpannableStringBuilder(getString(R.string.ExinuPasscodeShowInSettingsInfo))
        info.append("\n").append(link)
        info.setSpan(object : URLSpanNoUnderline(link) {
            override fun onClick(view: View) {
                val cm = ApplicationLoader.applicationContext
                    .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("label", link))
                BulletinFactory.of(this@PasscodeSettingsActivity)
                    .createCopyBulletin(getString(R.string.LinkCopied))
                    .show()
            }
        }, info.length - link.length, info.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return info
    }

    private fun buildAccountCell(ctx: Context, account: Int, divider: Boolean): UserCell {
        val cell = accountCells.getOrPut(account) { UserCell(ctx, 6, 0, false, false, resourceProvider) }
        val user = UserConfig.getInstance(account).currentUser
        val rawName = ContactsController.formatName(user?.first_name, user?.last_name)
        val name = Emoji.replaceEmoji(rawName, nameFm, false)
        val status = getString(
            when {
                PasscodeHelper.isAccountHiddenByPasscode(account) -> R.string.ExinuPasscodeStateHidden
                PasscodeHelper.hasPasscodeForAccount(account) -> R.string.ExinuPasscodeStateSet
                else -> R.string.ExinuPasscodeStateNone
            }
        )
        cell.setData(user, name, status, 0, divider)
        return cell
    }

    companion object {
        private const val OPEN_STOCK = 1
        private const val SHOW_IN_SETTINGS = 2
        private const val SET_PANIC = 3
        private const val REMOVE_PANIC = 4
        private const val ACCOUNT_ROW_BASE = 10_000
    }
}
