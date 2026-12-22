/*
 * ExInuGram: Paranoia mode settings (hidden chats, exit code, extra hiding toggles).
 * Adapted from Inugram's ParanoiaActivity (MIT, Copyright 2026 alina sireneva).
 */

package com.exteragram.messenger.exinu.preferences

import android.content.DialogInterface
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import com.exteragram.messenger.exinu.security.ParanoiaHelper
import com.exteragram.messenger.exinu.security.PasscodeHelper
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.formatString
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.EditTextBoldCursor
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.GroupCreateActivity
import java.util.ArrayList

class ParanoiaActivity : BasePreferencesActivity() {

    override fun getTitle(): String = getString(R.string.ExinuParanoiaMode)

    override fun onResume() {
        super.onResume()
        listView.adapter?.update(true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val armed = ParanoiaHelper.isParanoia()
        items.add(
            UItem.asShadow(
                getString(if (armed) R.string.ExinuParanoiaArmedInfo else R.string.ExinuParanoiaModeInfo)
            )
        )

        items.add(
            uButton(
                TOGGLE_PARANOIA,
                getString(if (armed) R.string.ExinuParanoiaDisable else R.string.ExinuParanoiaEnable),
                R.drawable.msg_permissions,
                red = armed
            )
        )

        if (armed) {
            items.add(UItem.asShadow(getString(R.string.ExinuParanoiaExitHint)))
            return
        }

        val count = ParanoiaHelper.getHidden(currentAccount).size
        val whitelist = ParanoiaHelper.whitelist
        items.add(
            uButton(
                SET_CODE,
                getString(if (ParanoiaHelper.hasExitCode()) R.string.ExinuParanoiaExitCodeChange else R.string.ExinuParanoiaExitCodeSet),
                R.drawable.msg_permissions
            )
        )
        if (ParanoiaHelper.hasExitCode()) {
            items.add(uButton(REMOVE_CODE, getString(R.string.ExinuParanoiaExitCodeRemove), red = true))
        }
        items.add(UItem.asShadow(getString(R.string.ExinuParanoiaExitCodeInfo)))

        items.add(
            uCheck(
                TOGGLE_WHITELIST,
                getString(R.string.ExinuParanoiaWhitelist),
                whitelist
            )
        )
        items.add(
            uButton(
                SELECT_CHATS,
                getString(if (whitelist) R.string.ExinuParanoiaSelectWhitelist else R.string.ExinuParanoiaSelect),
                if (whitelist) R.drawable.msg2_chats_add else R.drawable.msg_chats_remove,
                value = formatString(R.string.ExinuParanoiaCount, count)
            )
        )
        items.add(UItem.asShadow(getString(R.string.ExinuParanoiaSelectInfo)))

        items.add(UItem.asCheck(TOGGLE_HIDE_OTHER_ACCOUNTS, getString(R.string.ExinuParanoiaHideOtherAccounts)).setChecked(ParanoiaHelper.hideOtherAccounts))
        items.add(UItem.asCheck(TOGGLE_HIDE_FOLDERS, getString(R.string.ExinuParanoiaHideFolders)).setChecked(ParanoiaHelper.hideFolders))
        items.add(UItem.asCheck(TOGGLE_HIDE_MY_STORIES, getString(R.string.ExinuParanoiaHideMyStories)).setChecked(ParanoiaHelper.hideMyStories))
        items.add(UItem.asCheck(TOGGLE_HIDE_STARS, getString(R.string.ExinuParanoiaHideStars)).setChecked(ParanoiaHelper.hideStars))
        items.add(UItem.asCheck(TOGGLE_HIDE_GRAM, getString(R.string.ExinuParanoiaHideGram)).setChecked(ParanoiaHelper.hideGram))
        items.add(UItem.asCheck(TOGGLE_DISABLE_NOTIFICATIONS, getString(R.string.ExinuParanoiaDisableNotifications)).setChecked(ParanoiaHelper.disableNotifications))
        items.add(UItem.asCheck(TOGGLE_HIDE_SETTINGS, getString(R.string.ExinuParanoiaHideSettings)).setChecked(ParanoiaHelper.hideSettings))
        items.add(UItem.asShadow(getString(R.string.ExinuParanoiaOptionsInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            TOGGLE_PARANOIA -> {
                if (ParanoiaHelper.isParanoia()) {
                    showCodeDialog(
                        title = getString(R.string.ExinuParanoiaDisable),
                        hint = getString(R.string.ExinuParanoiaExitCodeHint),
                        onCode = { code ->
                            if (!ParanoiaHelper.matchesExitCode(code)) {
                                BulletinFactory.of(this)
                                    .createErrorBulletin(getString(R.string.ExinuParanoiaExitCodeWrong))
                                    .show()
                                false
                            } else {
                                ParanoiaHelper.disableParanoia(this)
                                true
                            }
                        }
                    )
                } else {
                    tryEnableParanoia()
                }
            }
            SET_CODE -> showCodeDialog(
                title = getString(R.string.ExinuParanoiaExitCode),
                hint = getString(R.string.ExinuParanoiaExitCodeHint),
                onCode = { code ->
                    if (code.isEmpty()) {
                        BulletinFactory.of(this)
                            .createErrorBulletin(getString(R.string.ExinuParanoiaExitCodeEmpty))
                            .show()
                        false
                    } else {
                        ParanoiaHelper.setExitCode(code)
                        listView.adapter?.update(true)
                        BulletinFactory.of(this)
                            .createSimpleBulletin(R.raw.done, getString(R.string.ExinuParanoiaExitCodeSaved))
                            .show()
                        true
                    }
                }
            )
            REMOVE_CODE -> confirmRemoveCode()
            SELECT_CHATS -> openPicker()
            TOGGLE_WHITELIST -> {
                ParanoiaHelper.whitelist = !ParanoiaHelper.whitelist
                listView.adapter?.update(true)
            }
            TOGGLE_HIDE_OTHER_ACCOUNTS -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideOtherAccounts = it }
            TOGGLE_HIDE_FOLDERS -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideFolders = it }
            TOGGLE_HIDE_MY_STORIES -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideMyStories = it }
            TOGGLE_HIDE_STARS -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideStars = it }
            TOGGLE_HIDE_GRAM -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideGram = it }
            TOGGLE_DISABLE_NOTIFICATIONS -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.disableNotifications = it }
            TOGGLE_HIDE_SETTINGS -> toggleBooleanSettingAndRefresh(item) { ParanoiaHelper.hideSettings = it }
        }
    }

    private fun openPicker() {
        val args = Bundle().apply {
            putBoolean("isNeverShare", true)
            putInt("chatAddType", 2)
            putBoolean("inu_allowChannels", true)
        }
        val fragment = GroupCreateActivity(args)
        fragment.select(ArrayList(ParanoiaHelper.getHidden(currentAccount)), false, false)
        fragment.setDelegate { _, _, ids ->
            ParanoiaHelper.setHidden(currentAccount, ids)
            listView.adapter?.update(true)
        }
        presentFragment(fragment)
    }

    private fun tryEnableParanoia() {
        if (!ParanoiaHelper.canEnterParanoia()) {
            BulletinFactory.of(this)
                .createErrorBulletin(getString(R.string.ExinuParanoiaNeedSetup))
                .show()
            return
        }
        val ctx = parentActivity ?: return
        val dialog = AlertDialog.Builder(ctx, resourceProvider)
            .setTitle(getString(R.string.ExinuParanoiaEnable))
            .setMessage(getString(R.string.ExinuParanoiaEnableConfirm))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.ExinuParanoiaEnable)) { _, _ ->
                ParanoiaHelper.enableParanoia(this)
            }
            .create()
        showDialog(dialog)
    }

    private fun confirmRemoveCode() {
        val ctx = parentActivity ?: return
        val dialog = AlertDialog.Builder(ctx, resourceProvider)
            .setTitle(getString(R.string.ExinuParanoiaExitCodeRemove))
            .setMessage(getString(R.string.ExinuParanoiaExitCodeRemoveConfirm))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.DisablePasscodeTurnOff)) { _, _ ->
                ParanoiaHelper.removeExitCode()
                listView.adapter?.update(true)
            }
            .create()
        showDialog(dialog)
    }

    private fun showCodeDialog(title: String, hint: String, onCode: (String) -> Boolean) {
        val ctx = parentActivity ?: return
        val editText = EditTextBoldCursor(ctx).apply {
            lineYFix = true
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f)
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resourceProvider))
            setHintColor(Theme.getColor(Theme.key_groupcreate_hintText, resourceProvider))
            setHintText(hint)
            isFocusable = true
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            background = null
            setLineColors(
                Theme.getColor(Theme.key_windowBackgroundWhiteInputField, resourceProvider),
                Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, resourceProvider),
                Theme.getColor(Theme.key_text_RedRegular, resourceProvider)
            )
            setCursorColor(Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, resourceProvider))
            setPadding(0, AndroidUtilities.dp(6f), 0, AndroidUtilities.dp(6f))
        }
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(
                editText,
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24f, 0f, 24f, 10f)
            )
        }
        val dialog = AlertDialog.Builder(ctx, resourceProvider)
            .setTitle(title)
            .makeCustomMaxHeight()
            .setView(container)
            .setWidth(AndroidUtilities.dp(292f))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.Done)) { _, _ -> }
            .create()
        dialog.setOnShowListener {
            editText.requestFocus()
            AndroidUtilities.showKeyboard(editText)
        }
        showDialog(dialog)
        dialog.getButton(DialogInterface.BUTTON_POSITIVE)?.setOnClickListener {
            val ok = onCode(editText.text?.toString()?.trim() ?: "")
            if (ok) {
                dialog.dismiss()
            } else {
                AndroidUtilities.shakeView(editText)
            }
        }
    }

    companion object {
        private const val TOGGLE_PARANOIA = 1
        private const val SET_CODE = 2
        private const val REMOVE_CODE = 3
        private const val SELECT_CHATS = 4
        private const val TOGGLE_WHITELIST = 5
        private const val TOGGLE_HIDE_OTHER_ACCOUNTS = 6
        private const val TOGGLE_HIDE_FOLDERS = 7
        private const val TOGGLE_HIDE_MY_STORIES = 8
        private const val TOGGLE_HIDE_STARS = 9
        private const val TOGGLE_HIDE_GRAM = 10
        private const val TOGGLE_DISABLE_NOTIFICATIONS = 11
        private const val TOGGLE_HIDE_SETTINGS = 12
    }
}
