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
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.security.BiometricHelper
import com.exteragram.messenger.exinu.security.ParanoiaHelper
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
            if (ParanoiaHelper.hidesOtherAccounts() && a != UserConfig.selectedAccount) return@mapNotNull null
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

        items.add(UItem.asHeader(getString(R.string.ExinuParanoiaMode)))
        items.add(
            uButton(
                OPEN_PARANOIA,
                getString(R.string.ExinuParanoiaMode),
                R.drawable.menu_hide_gift,
                value = getString(if (ParanoiaHelper.isParanoia()) R.string.ExinuParanoiaArmedState else R.string.ExinuParanoiaOffState)
            )
        )
        if (ParanoiaHelper.isParanoia()) {
            items.add(UItem.asShadow(getString(R.string.ExinuParanoiaArmedInfo)))
        } else {
            items.add(UItem.asShadow(getString(R.string.ExinuParanoiaModeInfo)))
        }

        if (BiometricHelper.isSupported()) {
            items.add(UItem.asHeader(getString(R.string.ExinuBiometricSection)))
            items.add(
                uCheck(
                    BIOMETRIC_DELETE,
                    getString(R.string.ExinuBiometricDelete),
                    ExInuConfig.biometricConfirmDeleteChat
                )
            )
            items.add(
                uCheck(
                    BIOMETRIC_LOGOUT,
                    getString(R.string.ExinuBiometricLogout),
                    ExInuConfig.biometricConfirmLogout
                )
            )
            items.add(
                uCheck(
                    BIOMETRIC_CREDENTIAL,
                    getString(R.string.ExinuBiometricAllowCredential),
                    ExInuConfig.biometricAllowDeviceCredential
                )
            )
            if (BiometricHelper.hasPassiveBiometricSensor()) {
                items.add(
                    uCheck(
                        BIOMETRIC_CONFIRMATION,
                        getString(R.string.ExinuBiometricRequireConfirmation),
                        ExInuConfig.biometricRequireConfirmation
                    )
                )
                items.add(UItem.asShadow(getString(R.string.ExinuBiometricRequireConfirmationInfo)))
            } else {
                items.add(UItem.asShadow(getString(R.string.ExinuBiometricAllowCredentialInfo)))
            }
        }

        items.add(UItem.asHeader(getString(R.string.ExinuPrivacySection)))
        items.add(uCheck(HIDE_MY_PHONE, getString(R.string.ExinuHideMyPhone), ExInuConfig.hideMyPhoneNumber))
        items.add(uCheck(HIDE_PROFILE_BALANCE, getString(R.string.ExinuHideProfileBalance), ExInuConfig.hideProfileBalance))
        items.add(uCheck(DISABLE_SENSITIVE, getString(R.string.ExinuDisableSensitive), ExInuConfig.disableSensitive))
        items.add(uCheck(CONFIRM_INTERNAL_LINKS, getString(R.string.ExinuConfirmInternalLinks), ExInuConfig.confirmInternalLinks))
        items.add(uCheck(DISABLE_DRAFT_UPLOAD, getString(R.string.ExinuDisableDraftUpload), ExInuConfig.disableDraftUpload))
        items.add(uCheck(HIDE_MEDIA_CACHE, getString(R.string.ExinuHideMediaCache), ExInuConfig.hideMediaCacheFromGallery))
        items.add(uCheck(HIDE_TRENDING_STICKERS, getString(R.string.ExinuHideTrendingStickers), ExInuConfig.hideTrendingStickers))
        items.add(uCheck(DISABLE_CHAT_BUBBLES, getString(R.string.ExinuDisableChatBubbles), ExInuConfig.disableChatBubbles))
        items.add(uCheck(HIDE_RICH_EDITOR_BUTTON, getString(R.string.ExinuHideRichEditorButton), ExInuConfig.hideRichEditorButton))
        items.add(uCheck(HIDE_MESSAGE_SUMMARY, getString(R.string.ExinuHideMessageSummary), ExInuConfig.hideMessageSummary))
        items.add(uCheck(HIDE_AI_EDITOR, getString(R.string.ExinuHideAiEditor), ExInuConfig.hideAiEditor))
        items.add(uCheck(HIDE_REPOST_TO_STORY, getString(R.string.ExinuHideRepostToStory), ExInuConfig.hideRepostToStory))
        items.add(uCheck(DELETE_FOR_BOTH_MESSAGES, getString(R.string.ExinuDeleteForBothMessages), ExInuConfig.deleteForBothMessages))
        items.add(uCheck(DELETE_FOR_BOTH_DMS, getString(R.string.ExinuDeleteForBothDms), ExInuConfig.deleteForBothDms))
        items.add(uCheck(DELETE_FOR_BOTH_GROUPS, getString(R.string.ExinuDeleteForBothGroups), ExInuConfig.deleteForBothGroups))
        items.add(uCheck(DISABLE_SWIPE_TO_UNARCHIVE, getString(R.string.ExinuDisableSwipeToUnarchive), ExInuConfig.disableSwipeToUnarchive))
        items.add(uCheck(HIDE_PAID_REACTION_UPSELL, getString(R.string.ExinuHidePaidReactionUpsell), ExInuConfig.hidePaidReactionUpsell))
        items.add(uCheck(HIDE_SUGGESTION_BIRTHDAY_SETUP, getString(R.string.ExinuHideSuggestionBirthdaySetup), ExInuConfig.hideSuggestionBirthdaySetup))
        items.add(uCheck(HIDE_SUGGESTION_BIRTHDAY_CONTACTS, getString(R.string.ExinuHideSuggestionBirthdayContacts), ExInuConfig.hideSuggestionBirthdayContacts))
        items.add(uCheck(HIDE_SUGGESTION_PASSWORD, getString(R.string.ExinuHideSuggestionPassword), ExInuConfig.hideSuggestionPassword))
        items.add(uCheck(HIDE_SUGGESTION_PHONE, getString(R.string.ExinuHideSuggestionPhone), ExInuConfig.hideSuggestionPhone))
        items.add(uCheck(HIDE_SUGGESTION_PREMIUM, getString(R.string.ExinuHideSuggestionPremium), ExInuConfig.hideSuggestionPremium))
        items.add(uCheck(HIDE_SUGGESTION_CUSTOM, getString(R.string.ExinuHideSuggestionCustom), ExInuConfig.hideSuggestionCustom))
        items.add(uCheck(SPOILER_BLOCKED_MESSAGES, getString(R.string.ExinuSpoilerBlockedMessages), ExInuConfig.spoilerBlockedMessages))
        items.add(uCheck(SPOILER_BLOCKED_REPLIES, getString(R.string.ExinuSpoilerBlockedReplies), ExInuConfig.spoilerBlockedReplies))
        items.add(UItem.asShadow(getString(R.string.ExinuPrivacyInfo)))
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
            BIOMETRIC_DELETE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.biometricConfirmDeleteChat = it }
            BIOMETRIC_LOGOUT -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.biometricConfirmLogout = it }
            BIOMETRIC_CREDENTIAL -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.biometricAllowDeviceCredential = it }
            BIOMETRIC_CONFIRMATION -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.biometricRequireConfirmation = it }
            HIDE_MY_PHONE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideMyPhoneNumber = it }
            HIDE_PROFILE_BALANCE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideProfileBalance = it }
            DISABLE_SENSITIVE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.disableSensitive = it }
            CONFIRM_INTERNAL_LINKS -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.confirmInternalLinks = it }
            DISABLE_DRAFT_UPLOAD -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.disableDraftUpload = it }
            HIDE_MEDIA_CACHE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideMediaCacheFromGallery = it }
            HIDE_TRENDING_STICKERS -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideTrendingStickers = it }
            DISABLE_CHAT_BUBBLES -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.disableChatBubbles = it }
            HIDE_RICH_EDITOR_BUTTON -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideRichEditorButton = it }
            HIDE_MESSAGE_SUMMARY -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideMessageSummary = it }
            HIDE_AI_EDITOR -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideAiEditor = it }
            HIDE_REPOST_TO_STORY -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideRepostToStory = it }
            DELETE_FOR_BOTH_MESSAGES -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.deleteForBothMessages = it }
            DELETE_FOR_BOTH_DMS -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.deleteForBothDms = it }
            DELETE_FOR_BOTH_GROUPS -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.deleteForBothGroups = it }
            DISABLE_SWIPE_TO_UNARCHIVE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.disableSwipeToUnarchive = it }
            HIDE_PAID_REACTION_UPSELL -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hidePaidReactionUpsell = it }
            HIDE_SUGGESTION_BIRTHDAY_SETUP -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionBirthdaySetup = it }
            HIDE_SUGGESTION_BIRTHDAY_CONTACTS -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionBirthdayContacts = it }
            HIDE_SUGGESTION_PASSWORD -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionPassword = it }
            HIDE_SUGGESTION_PHONE -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionPhone = it }
            HIDE_SUGGESTION_PREMIUM -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionPremium = it }
            HIDE_SUGGESTION_CUSTOM -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.hideSuggestionCustom = it }
            SPOILER_BLOCKED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.spoilerBlockedMessages = it }
            SPOILER_BLOCKED_REPLIES -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.spoilerBlockedReplies = it }
            OPEN_PARANOIA -> presentFragment(ParanoiaActivity())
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
        private const val BIOMETRIC_DELETE = 5
        private const val BIOMETRIC_LOGOUT = 6
        private const val BIOMETRIC_CREDENTIAL = 7
        private const val BIOMETRIC_CONFIRMATION = 8
        private const val OPEN_PARANOIA = 9
        private const val HIDE_MY_PHONE = 10
        private const val HIDE_PROFILE_BALANCE = 11
        private const val DISABLE_SENSITIVE = 12
        private const val CONFIRM_INTERNAL_LINKS = 13
        private const val DISABLE_DRAFT_UPLOAD = 14
        private const val HIDE_MEDIA_CACHE = 15
        private const val HIDE_TRENDING_STICKERS = 16
        private const val DISABLE_CHAT_BUBBLES = 17
        private const val HIDE_RICH_EDITOR_BUTTON = 18
        private const val HIDE_MESSAGE_SUMMARY = 19
        private const val HIDE_REPOST_TO_STORY = 20
        private const val SPOILER_BLOCKED_MESSAGES = 21
        private const val SPOILER_BLOCKED_REPLIES = 22
        private const val HIDE_AI_EDITOR = 23
        private const val DELETE_FOR_BOTH_MESSAGES = 24
        private const val DELETE_FOR_BOTH_DMS = 25
        private const val DELETE_FOR_BOTH_GROUPS = 26
        private const val DISABLE_SWIPE_TO_UNARCHIVE = 27
        private const val HIDE_SUGGESTION_BIRTHDAY_SETUP = 28
        private const val HIDE_SUGGESTION_BIRTHDAY_CONTACTS = 29
        private const val HIDE_SUGGESTION_PASSWORD = 30
        private const val HIDE_SUGGESTION_PHONE = 31
        private const val HIDE_SUGGESTION_PREMIUM = 32
        private const val HIDE_SUGGESTION_CUSTOM = 33
        private const val HIDE_PAID_REACTION_UPSELL = 34
        private const val ACCOUNT_ROW_BASE = 10_000
    }
}
