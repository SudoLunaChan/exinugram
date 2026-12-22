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

    /** Hide your own phone number in profile and settings headers. */
    @get:JvmStatic
    @set:JvmStatic
    var hideMyPhoneNumber: Boolean
        get() = getBoolean("hideMyPhoneNumber", true)
        set(value) = setBoolean("hideMyPhoneNumber", value)

    /** Hide the wallet balance row in your own profile. */
    @get:JvmStatic
    @set:JvmStatic
    var hideProfileBalance: Boolean
        get() = getBoolean("hideProfileBalance", false)
        set(value) = setBoolean("hideProfileBalance", value)

    /** Ignore Telegram's local "sensitive content" blur/restrictions. */
    @get:JvmStatic
    @set:JvmStatic
    var disableSensitive: Boolean
        get() = getBoolean("disableSensitive", false)
        set(value) = setBoolean("disableSensitive", value)

    /** Show a confirmation before opening tg:// or t.me internal links. */
    @get:JvmStatic
    @set:JvmStatic
    var confirmInternalLinks: Boolean
        get() = getBoolean("confirmInternalLinks", false)
        set(value) = setBoolean("confirmInternalLinks", value)

    /** Keep drafts local only; never upload them to Telegram cloud. */
    @get:JvmStatic
    @set:JvmStatic
    var disableDraftUpload: Boolean
        get() = getBoolean("disableDraftUpload", false)
        set(value) = setBoolean("disableDraftUpload", value)

    /** Add .nomedia to private cached media folders so galleries do not index them. */
    @get:JvmStatic
    @set:JvmStatic
    var hideMediaCacheFromGallery: Boolean
        get() = getBoolean("hideMediaCacheFromGallery", true)
        set(value) = setBoolean("hideMediaCacheFromGallery", value)

    /** Do not show Telegram's trending sticker/emoji packs. */
    @get:JvmStatic
    @set:JvmStatic
    var hideTrendingStickers: Boolean
        get() = getBoolean("hideTrendingStickers", true)
        set(value) = setBoolean("hideTrendingStickers", value)

    /** Disable Android notification bubbles for chats. */
    @get:JvmStatic
    @set:JvmStatic
    var disableChatBubbles: Boolean
        get() = getBoolean("disableChatBubbles", true)
        set(value) = setBoolean("disableChatBubbles", value)

    /** Hide the rich-text composer button. */
    @get:JvmStatic
    @set:JvmStatic
    var hideRichEditorButton: Boolean
        get() = getBoolean("hideRichEditorButton", false)
        set(value) = setBoolean("hideRichEditorButton", value)

    /** Hide the AI message summary button. */
    @get:JvmStatic
    @set:JvmStatic
    var hideMessageSummary: Boolean
        get() = getBoolean("hideMessageSummary", false)
        set(value) = setBoolean("hideMessageSummary", value)

    /** Hide AI compose/editor buttons across the app. */
    @get:JvmStatic
    @set:JvmStatic
    var hideAiEditor: Boolean
        get() = getBoolean("hideAiEditor", false)
        set(value) = setBoolean("hideAiEditor", value)

    /** Hide "Post to story" / repost-to-story entry points. */
    @get:JvmStatic
    @set:JvmStatic
    var hideRepostToStory: Boolean
        get() = getBoolean("hideRepostToStory", true)
        set(value) = setBoolean("hideRepostToStory", value)

    /** Pre-check "delete for both sides" when deleting own messages. */
    @get:JvmStatic
    @set:JvmStatic
    var deleteForBothMessages: Boolean
        get() = getBoolean("deleteForBothMessages", true)
        set(value) = setBoolean("deleteForBothMessages", value)

    /** Pre-check delete-for-both when clearing/deleting private chats. */
    @get:JvmStatic
    @set:JvmStatic
    var deleteForBothDms: Boolean
        get() = getBoolean("deleteForBothDms", false)
        set(value) = setBoolean("deleteForBothDms", value)

    /** Pre-check delete-for-all when clearing/deleting groups. */
    @get:JvmStatic
    @set:JvmStatic
    var deleteForBothGroups: Boolean
        get() = getBoolean("deleteForBothGroups", false)
        set(value) = setBoolean("deleteForBothGroups", value)

    /** Show messages from blocked users behind a spoiler. */
    @get:JvmStatic
    @set:JvmStatic
    var spoilerBlockedMessages: Boolean
        get() = getBoolean("spoilerBlockedMessages", false)
        set(value) = setBoolean("spoilerBlockedMessages", value)

    /** Also spoiler replies/forwards referencing blocked users. */
    @get:JvmStatic
    @set:JvmStatic
    var spoilerBlockedReplies: Boolean
        get() = getBoolean("spoilerBlockedReplies", false)
        set(value) = setBoolean("spoilerBlockedReplies", value)
}
