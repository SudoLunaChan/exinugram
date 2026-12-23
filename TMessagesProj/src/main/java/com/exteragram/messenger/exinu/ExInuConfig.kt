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
import java.util.concurrent.ConcurrentHashMap

object ExInuConfig {
    private val prefs: SharedPreferences by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences("exinu_settings", Context.MODE_PRIVATE)
    }
    private val cache = ConcurrentHashMap<String, Boolean>()
    private val intCache = ConcurrentHashMap<String, Int>()

    private fun getBoolean(key: String, def: Boolean): Boolean {
        val cached = cache[key]
        if (cached != null) return cached
        val value = prefs.getBoolean(key, def)
        cache[key] = value
        return value
    }

    private fun setBoolean(key: String, value: Boolean) {
        cache[key] = value
        prefs.edit { putBoolean(key, value) }
    }

    private fun getInt(key: String, def: Int): Int {
        val cached = intCache[key]
        if (cached != null) return cached
        val value = prefs.getInt(key, def)
        intCache[key] = value
        return value
    }

    private fun setInt(key: String, value: Int) {
        intCache[key] = value
        prefs.edit { putInt(key, value) }
    }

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

    /** Hide paid-reaction upsell buttons, gradients and star particles. */
    @get:JvmStatic
    @set:JvmStatic
    var hidePaidReactionUpsell: Boolean
        get() = getBoolean("hidePaidReactionUpsell", true)
        set(value) = setBoolean("hidePaidReactionUpsell", value)

    /** Disable swipe-left on archived chats to unarchive them. */
    @get:JvmStatic
    @set:JvmStatic
    var disableSwipeToUnarchive: Boolean
        get() = getBoolean("disableSwipeToUnarchive", true)
        set(value) = setBoolean("disableSwipeToUnarchive", value)

    /** Internal flag: whether the voice/video button hint has been shown once. */
    @get:JvmStatic
    @set:JvmStatic
    var voiceHintShown: Boolean
        get() = getBoolean("voiceHintShown", false)
        set(value) = setBoolean("voiceHintShown", value)

    /** Hide server-pushed birthday setup suggestion. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionBirthdaySetup: Boolean
        get() = getBoolean("hideSuggestionBirthdaySetup", false)
        set(value) = setBoolean("hideSuggestionBirthdaySetup", value)

    /** Hide server-pushed birthday contacts suggestion. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionBirthdayContacts: Boolean
        get() = getBoolean("hideSuggestionBirthdayContacts", false)
        set(value) = setBoolean("hideSuggestionBirthdayContacts", value)

    /** Hide password setup/validation suggestions. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionPassword: Boolean
        get() = getBoolean("hideSuggestionPassword", false)
        set(value) = setBoolean("hideSuggestionPassword", value)

    /** Hide phone number suggestions. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionPhone: Boolean
        get() = getBoolean("hideSuggestionPhone", false)
        set(value) = setBoolean("hideSuggestionPhone", value)

    /** Hide Telegram Premium upsell suggestions. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionPremium: Boolean
        get() = getBoolean("hideSuggestionPremium", true)
        set(value) = setBoolean("hideSuggestionPremium", value)

    /** Hide custom server-pushed suggestions. */
    @get:JvmStatic
    @set:JvmStatic
    var hideSuggestionCustom: Boolean
        get() = getBoolean("hideSuggestionCustom", false)
        set(value) = setBoolean("hideSuggestionCustom", value)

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

    // ----- ExInuGram appearance & performance (Level 2) -----

    /** Subtle scroll motion blur on the active list (API 31+). */
    @get:JvmStatic
    @set:JvmStatic
    var motionBlur: Boolean
        get() = getBoolean("motionBlur", true)
        set(value) = setBoolean("motionBlur", value)

    /** Motion blur strength, 0..100. Default is intentionally low. */
    @get:JvmStatic
    @set:JvmStatic
    var motionBlurIntensity: Int
        get() = getInt("motionBlurIntensity", 18).coerceIn(0, 100)
        set(value) = setInt("motionBlurIntensity", value.coerceIn(0, 100))

    /** iOS-style curved message bubble tails. */
    @get:JvmStatic
    @set:JvmStatic
    var iosMessageTails: Boolean
        get() = getBoolean("iosMessageTails", true)
        set(value) = setBoolean("iosMessageTails", value)

    /** Slower, longer deceleration for list flings to feel closer to iOS. */
    @get:JvmStatic
    @set:JvmStatic
    var smoothScroll: Boolean
        get() = getBoolean("smoothScroll", true)
        set(value) = setBoolean("smoothScroll", value)

    /** iOS-like spring opening and scroll shrink/grow bounce on profile screens. */
    @get:JvmStatic
    @set:JvmStatic
    var iosProfileAnimation: Boolean
        get() = getBoolean("iosProfileAnimation", true)
        set(value) = setBoolean("iosProfileAnimation", value)

    /** Lightweight caret/typing glow animation in the message composer. */
    @get:JvmStatic
    @set:JvmStatic
    var typingAnimation: Boolean
        get() = getBoolean("typingAnimation", true)
        set(value) = setBoolean("typingAnimation", value)

    /** Smart typography: Persian letter normalization/ZWNJ joins without touching English words. */
    @get:JvmStatic
    @set:JvmStatic
    var smartTypography: Boolean
        get() = getBoolean("smartTypography", true)
        set(value) = setBoolean("smartTypography", value)

    /** Allow saving media opened from disappearing/self-destructing viewers. */
    @get:JvmStatic
    @set:JvmStatic
    var saveDisappearingMedia: Boolean
        get() = getBoolean("saveDisappearingMedia", true)
        set(value) = setBoolean("saveDisappearingMedia", value)

    /** Remove FLAG_SECURE across the app so screenshots/screen capture work everywhere. */
    @get:JvmStatic
    @set:JvmStatic
    var allowScreenshots: Boolean
        get() = getBoolean("allowScreenshots", true)
        set(value) = setBoolean("allowScreenshots", value)
}
