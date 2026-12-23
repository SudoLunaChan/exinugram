/*
 * ExInuGram: organized security, privacy and media hub.
 */

package com.exteragram.messenger.exinu.preferences

import android.view.View
import android.view.WindowManager
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuSecurityHubActivity : ExInuHubActivity() {

    private enum class SecItem {
        PASSCODE_SECURITY,
        HIDE_PHONE,
        HIDE_BALANCE,
        DISABLE_SENSITIVE,
        CONFIRM_LINKS,
        SAVE_DISAPPEARING,
        ALLOW_SCREENSHOTS,
        DISABLE_DRAFT_UPLOAD,
        HIDE_MEDIA_CACHE,
        HIDE_TRENDING_STICKERS,
        DISABLE_CHAT_BUBBLES,
        HIDE_RICH_EDITOR,
        HIDE_MESSAGE_SUMMARY,
        HIDE_AI_EDITOR,
        HIDE_REPOST_TO_STORY,
        DELETE_BOTH_MESSAGES,
        DELETE_BOTH_DMS,
        DELETE_BOTH_GROUPS,
        DISABLE_SWIPE_UNARCHIVE,
        SPOILER_BLOCKED,
        SPOILER_REPLIES
    }

    override fun getTitle(): String = getString(R.string.ExinuHubSecurity)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_3, R.string.ExinuBannerSecurityTitle, R.string.ExinuBannerSecuritySubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuSecuritySection)))
        items.add(
            uButton(
                SecItem.PASSCODE_SECURITY,
                getString(R.string.ExinuPasscode),
                R.drawable.msg_permissions,
                linkAlias = "exinuPasscode"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuPrivacySection)))
        items.add(chk(SecItem.HIDE_PHONE, R.string.ExinuHideMyPhone, ExInuConfig.hideMyPhoneNumber, "exinuHideMyPhone"))
        items.add(chk(SecItem.HIDE_BALANCE, R.string.ExinuHideProfileBalance, ExInuConfig.hideProfileBalance, "exinuHideProfileBalance"))
        items.add(chk(SecItem.DISABLE_SENSITIVE, R.string.ExinuDisableSensitive, ExInuConfig.disableSensitive, "exinuDisableSensitive"))
        items.add(chk(SecItem.CONFIRM_LINKS, R.string.ExinuConfirmInternalLinks, ExInuConfig.confirmInternalLinks, "exinuConfirmInternalLinks"))
        items.add(UItem.asShadow(getString(R.string.ExinuPrivacyInfo)))

        items.add(UItem.asHeader(getString(R.string.ExinuMediaPrivacySection)))
        items.add(chk(SecItem.SAVE_DISAPPEARING, R.string.ExinuSaveDisappearing, ExInuConfig.saveDisappearingMedia, "exinuSaveDisappearing", R.string.ExinuSaveDisappearingInfo))
        items.add(chk(SecItem.ALLOW_SCREENSHOTS, R.string.ExinuAllowScreenshots, ExInuConfig.allowScreenshots, "exinuAllowScreenshots", R.string.ExinuAllowScreenshotsInfo))
        items.add(chk(SecItem.DISABLE_DRAFT_UPLOAD, R.string.ExinuDisableDraftUpload, ExInuConfig.disableDraftUpload, "exinuDisableDraftUpload"))
        items.add(chk(SecItem.HIDE_MEDIA_CACHE, R.string.ExinuHideMediaCache, ExInuConfig.hideMediaCacheFromGallery, "exinuHideMediaCache"))

        items.add(UItem.asHeader(getString(R.string.ExinuHiddenUiSection)))
        items.add(chk(SecItem.HIDE_TRENDING_STICKERS, R.string.ExinuHideTrendingStickers, ExInuConfig.hideTrendingStickers, "exinuHideTrendingStickers"))
        items.add(chk(SecItem.DISABLE_CHAT_BUBBLES, R.string.ExinuDisableChatBubbles, ExInuConfig.disableChatBubbles, "exinuDisableChatBubbles"))
        items.add(chk(SecItem.HIDE_RICH_EDITOR, R.string.ExinuHideRichEditorButton, ExInuConfig.hideRichEditorButton, "exinuHideRichEditorButton"))
        items.add(chk(SecItem.HIDE_MESSAGE_SUMMARY, R.string.ExinuHideMessageSummary, ExInuConfig.hideMessageSummary, "exinuHideMessageSummary"))
        items.add(chk(SecItem.HIDE_AI_EDITOR, R.string.ExinuHideAiEditor, ExInuConfig.hideAiEditor, "exinuHideAiEditor"))
        items.add(chk(SecItem.HIDE_REPOST_TO_STORY, R.string.ExinuHideRepostToStory, ExInuConfig.hideRepostToStory, "exinuHideRepostToStory"))
        items.add(chk(SecItem.DISABLE_SWIPE_UNARCHIVE, R.string.ExinuDisableSwipeToUnarchive, ExInuConfig.disableSwipeToUnarchive, "exinuDisableSwipeToUnarchive"))

        items.add(UItem.asHeader(getString(R.string.ExinuActionsSection)))
        items.add(chk(SecItem.DELETE_BOTH_MESSAGES, R.string.ExinuDeleteForBothMessages, ExInuConfig.deleteForBothMessages, "exinuDeleteForBothMessages"))
        items.add(chk(SecItem.DELETE_BOTH_DMS, R.string.ExinuDeleteForBothDms, ExInuConfig.deleteForBothDms, "exinuDeleteForBothDms"))
        items.add(chk(SecItem.DELETE_BOTH_GROUPS, R.string.ExinuDeleteForBothGroups, ExInuConfig.deleteForBothGroups, "exinuDeleteForBothGroups"))
        items.add(chk(SecItem.SPOILER_BLOCKED, R.string.ExinuSpoilerBlockedMessages, ExInuConfig.spoilerBlockedMessages, "exinuSpoilerBlockedMessages"))
        items.add(chk(SecItem.SPOILER_REPLIES, R.string.ExinuSpoilerBlockedReplies, ExInuConfig.spoilerBlockedReplies, "exinuSpoilerBlockedReplies"))
    }

    private fun chk(item: SecItem, titleRes: Int, checked: Boolean, alias: String, infoRes: Int? = null): UItem =
        uCheck(item, getString(titleRes), checked, infoRes?.let { getString(it) }, linkAlias = alias)

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == SecItem.PASSCODE_SECURITY.ordinal + 1) {
            presentFragment(PasscodeSettingsActivity())
            return
        }
        toggleBooleanSettingAndRefresh(item) { value ->
            when (item.id) {
                SecItem.HIDE_PHONE.ordinal + 1 -> ExInuConfig.hideMyPhoneNumber = value
                SecItem.HIDE_BALANCE.ordinal + 1 -> ExInuConfig.hideProfileBalance = value
                SecItem.DISABLE_SENSITIVE.ordinal + 1 -> ExInuConfig.disableSensitive = value
                SecItem.CONFIRM_LINKS.ordinal + 1 -> ExInuConfig.confirmInternalLinks = value
                SecItem.SAVE_DISAPPEARING.ordinal + 1 -> ExInuConfig.saveDisappearingMedia = value
                SecItem.ALLOW_SCREENSHOTS.ordinal + 1 -> {
                    ExInuConfig.allowScreenshots = value
                    if (value) {
                        parentActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    } else if (SharedConfig.passcodeHash.isNotEmpty() && !SharedConfig.allowScreenCapture) {
                        parentActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }
                SecItem.DISABLE_DRAFT_UPLOAD.ordinal + 1 -> ExInuConfig.disableDraftUpload = value
                SecItem.HIDE_MEDIA_CACHE.ordinal + 1 -> ExInuConfig.hideMediaCacheFromGallery = value
                SecItem.HIDE_TRENDING_STICKERS.ordinal + 1 -> ExInuConfig.hideTrendingStickers = value
                SecItem.DISABLE_CHAT_BUBBLES.ordinal + 1 -> ExInuConfig.disableChatBubbles = value
                SecItem.HIDE_RICH_EDITOR.ordinal + 1 -> ExInuConfig.hideRichEditorButton = value
                SecItem.HIDE_MESSAGE_SUMMARY.ordinal + 1 -> ExInuConfig.hideMessageSummary = value
                SecItem.HIDE_AI_EDITOR.ordinal + 1 -> ExInuConfig.hideAiEditor = value
                SecItem.HIDE_REPOST_TO_STORY.ordinal + 1 -> ExInuConfig.hideRepostToStory = value
                SecItem.DISABLE_SWIPE_UNARCHIVE.ordinal + 1 -> ExInuConfig.disableSwipeToUnarchive = value
                SecItem.DELETE_BOTH_MESSAGES.ordinal + 1 -> ExInuConfig.deleteForBothMessages = value
                SecItem.DELETE_BOTH_DMS.ordinal + 1 -> ExInuConfig.deleteForBothDms = value
                SecItem.DELETE_BOTH_GROUPS.ordinal + 1 -> ExInuConfig.deleteForBothGroups = value
                SecItem.SPOILER_BLOCKED.ordinal + 1 -> ExInuConfig.spoilerBlockedMessages = value
                SecItem.SPOILER_REPLIES.ordinal + 1 -> ExInuConfig.spoilerBlockedReplies = value
            }
        }
    }
}
