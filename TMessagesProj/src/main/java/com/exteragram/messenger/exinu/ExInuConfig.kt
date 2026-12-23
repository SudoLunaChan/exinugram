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

    private val stringCache = ConcurrentHashMap<String, String>()

    private fun getPrefString(key: String, def: String): String {
        val cached = stringCache[key]
        if (cached != null) return cached
        val value = prefs.getString(key, def) ?: def
        stringCache[key] = value
        return value
    }

    private fun setPrefString(key: String, value: String) {
        stringCache[key] = value
        prefs.edit { putString(key, value) }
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


    // ----- iOS Experience (native port of iOSExp.plugin) -----
    // All engine settings are enabled by default so the port behaves like the plugin out of the box.

    /** Header capsule (bubble_enabled). */
    @get:JvmStatic @set:JvmStatic
    var iosHeaderCapsule: Boolean
        get() = getBoolean("iosHeaderCapsule", true)
        set(value) = setBoolean("iosHeaderCapsule", value)

    /** Fade the header capsule while a profile is open (bubble_profile_fade). */
    @get:JvmStatic @set:JvmStatic
    var iosBubbleProfileFade: Boolean
        get() = getBoolean("iosBubbleProfileFade", true)
        set(value) = setBoolean("iosBubbleProfileFade", value)

    /** Liquid glass surfaces and bars (ios_liquid_glass). */
    @get:JvmStatic @set:JvmStatic
    var iosLiquidGlass: Boolean
        get() = getBoolean("iosLiquidGlass", true)
        set(value) = setBoolean("iosLiquidGlass", value)

    /** Top edge fade (ios_fade). */
    @get:JvmStatic @set:JvmStatic
    var iosFade: Boolean
        get() = getBoolean("iosFade", true)
        set(value) = setBoolean("iosFade", value)

    /** iOS-style buttons in the chat list header (ios_dialogs_buttons). */
    @get:JvmStatic @set:JvmStatic
    var iosDialogsButtons: Boolean
        get() = getBoolean("iosDialogsButtons", true)
        set(value) = setBoolean("iosDialogsButtons", value)

    /** Clean chat list header (ios_dialogs_header). */
    @get:JvmStatic @set:JvmStatic
    var iosDialogsHeader: Boolean
        get() = getBoolean("iosDialogsHeader", true)
        set(value) = setBoolean("iosDialogsHeader", value)

    /** Chat list selection mode (ios_dialogs_selection). */
    @get:JvmStatic @set:JvmStatic
    var iosDialogsSelection: Boolean
        get() = getBoolean("iosDialogsSelection", true)
        set(value) = setBoolean("iosDialogsSelection", value)

    /** Hide the gifts button in the composer (hide_gift). */
    @get:JvmStatic @set:JvmStatic
    var iosHideGift: Boolean
        get() = getBoolean("iosHideGift", true)
        set(value) = setBoolean("iosHideGift", value)

    /** iOS-style search bar (ios_search_bar). */
    @get:JvmStatic @set:JvmStatic
    var iosSearchBar: Boolean
        get() = getBoolean("iosSearchBar", true)
        set(value) = setBoolean("iosSearchBar", value)

    /** Message selection mode (ios_selection). */
    @get:JvmStatic @set:JvmStatic
    var iosSelection: Boolean
        get() = getBoolean("iosSelection", true)
        set(value) = setBoolean("iosSelection", value)

    /** Glass bot keyboard (ios_bot_glass). */
    @get:JvmStatic @set:JvmStatic
    var iosBotGlass: Boolean
        get() = getBoolean("iosBotGlass", true)
        set(value) = setBoolean("iosBotGlass", value)

    /** Unread counter inside the header capsule (unread_badge). */
    @get:JvmStatic @set:JvmStatic
    var iosUnreadBadge: Boolean
        get() = getBoolean("iosUnreadBadge", true)
        set(value) = setBoolean("iosUnreadBadge", value)

    /** Chat open animation (ios_chat_enter); enabled by default natively. */
    @get:JvmStatic @set:JvmStatic
    var iosChatEnter: Boolean
        get() = getBoolean("iosChatEnter", true)
        set(value) = setBoolean("iosChatEnter", value)

    /** Profile transition (ios_profile_open). */
    @get:JvmStatic @set:JvmStatic
    var iosProfileOpen: Boolean
        get() = getBoolean("iosProfileOpen", true)
        set(value) = setBoolean("iosProfileOpen", value)

    /** Liquid press feedback (ios_press). */
    @get:JvmStatic @set:JvmStatic
    var iosPress: Boolean
        get() = getBoolean("iosPress", true)
        set(value) = setBoolean("iosPress", value)

    /** Glass lens on the tab bar (ios_tab_lens). */
    @get:JvmStatic @set:JvmStatic
    var iosTabLens: Boolean
        get() = getBoolean("iosTabLens", true)
        set(value) = setBoolean("iosTabLens", value)

    /** iOS-style connecting progress hairline at the top of the screen. */
    @get:JvmStatic @set:JvmStatic
    var iosConnectingBar: Boolean
        get() = getBoolean("iosConnectingBar", true)
        set(value) = setBoolean("iosConnectingBar", value)

    /** Engine diagnostic logging (off by default: it caused measurable lag). */
    @get:JvmStatic @set:JvmStatic
    var iosEngineLog: Boolean
        get() = getBoolean("iosEngineLog", false)
        set(value) = setBoolean("iosEngineLog", value)

    /** Hyper Fast Mode: turns off all extra visual effects for maximum smoothness and free RAM. */
    @get:JvmStatic @set:JvmStatic
    var hyperFastMode: Boolean
        get() = getBoolean("hyperFastMode", false)
        set(value) = setBoolean("hyperFastMode", value)

    /** Native iOS-style chat list header (Glassgram / iOSExp look). */
    @get:JvmStatic @set:JvmStatic
    var iosChatsHeader: Boolean
        get() = getBoolean("iosChatsHeader", true)
        set(value) = setBoolean("iosChatsHeader", value)

    /** Native iOS split compose field and animated send button. */
    @get:JvmStatic @set:JvmStatic
    var iosCompose: Boolean
        get() = getBoolean("iosCompose", true)
        set(value) = setBoolean("iosCompose", value)

    /** Native rebuild of Glass Touch: spring taps, glass lens and haptics. */
    @get:JvmStatic @set:JvmStatic
    var glassTouch: Boolean
        get() = getBoolean("glassTouch", true)
        set(value) = setBoolean("glassTouch", value)

    /** 0 = soft squeeze, 1 = spring, 2 = jelly. */
    @get:JvmStatic @set:JvmStatic
    var glassTouchStyle: Int
        get() = getInt("glassTouchStyle", 1).coerceIn(0, 2)
        set(value) = setInt("glassTouchStyle", value.coerceIn(0, 2))

    @get:JvmStatic @set:JvmStatic
    var glassTouchLens: Boolean
        get() = getBoolean("glassTouchLens", true)
        set(value) = setBoolean("glassTouchLens", value)

    @get:JvmStatic @set:JvmStatic
    var glassTouchHaptic: Boolean
        get() = getBoolean("glassTouchHaptic", true)
        set(value) = setBoolean("glassTouchHaptic", value)

    /** Custom ExInu developer badge enabled. */
    @get:JvmStatic @set:JvmStatic
    var developerBadgeEnabled: Boolean
        get() = getBoolean("developerBadgeEnabled", true)
        set(value) = setBoolean("developerBadgeEnabled", value)

    /** Locally assigned numeric user IDs (JSON array of strings) for the ExInu badge. */
    @get:JvmStatic @set:JvmStatic
    var developerBadgeIds: String
        get() = getPrefString("developerBadgeIds", "[]")
        set(value) = setPrefString("developerBadgeIds", value)

    /** Remote manifest URL used to add new badge holders without an app update. */
    @get:JvmStatic @set:JvmStatic
    var developerBadgeUrl: String
        get() = getPrefString("developerBadgeUrl", "https://raw.githubusercontent.com/SudoLunaChan/exinugram/main/exinu-badges.json")
        set(value) = setPrefString("developerBadgeUrl", value)

    @JvmStatic
    fun getRemoteBadgeIdsCache(): String = getPrefString("developerBadgeRemoteIds", "[]")

    @JvmStatic
    fun setRemoteBadgeIdsCache(value: String) = setPrefString("developerBadgeRemoteIds", value)

    // Legacy engine options kept for protocol parity with the original plugin.
    @get:JvmStatic @set:JvmStatic
    var iosLegacyScrolling: Boolean
        get() = getBoolean("iosLegacyScrolling", true)
        set(value) = setBoolean("iosLegacyScrolling", value)

    @get:JvmStatic @set:JvmStatic
    var iosBubbleAdaptive: Boolean
        get() = getBoolean("iosBubbleAdaptive", true)
        set(value) = setBoolean("iosBubbleAdaptive", value)

    @get:JvmStatic @set:JvmStatic
    var iosBubbleGlass: Boolean
        get() = getBoolean("iosBubbleGlass", true)
        set(value) = setBoolean("iosBubbleGlass", value)

    @get:JvmStatic @set:JvmStatic
    var iosSafeMargin: Int
        get() = getInt("iosSafeMargin", 12).coerceIn(0, 120)
        set(value) = setInt("iosSafeMargin", value.coerceIn(0, 120))

    @get:JvmStatic @set:JvmStatic
    var iosBubbleXIdx: Int
        get() = getInt("iosBubbleXIdx", 3).coerceIn(0, 9)
        set(value) = setInt("iosBubbleXIdx", value.coerceIn(0, 9))

    @get:JvmStatic @set:JvmStatic
    var iosBubbleYIdx: Int
        get() = getInt("iosBubbleYIdx", 4).coerceIn(0, 9)
        set(value) = setInt("iosBubbleYIdx", value.coerceIn(0, 9))

    @get:JvmStatic @set:JvmStatic
    var iosBubblePadIdx: Int
        get() = getInt("iosBubblePadIdx", 2).coerceIn(0, 9)
        set(value) = setInt("iosBubblePadIdx", value.coerceIn(0, 9))

    @get:JvmStatic @set:JvmStatic
    var iosLiquidIdx: Int
        get() = getInt("iosLiquidIdx", 0).coerceIn(0, 3)
        set(value) = setInt("iosLiquidIdx", value.coerceIn(0, 3))

    /** Liquid glass refraction, 40..180. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassRefract: Int
        get() = getInt("iosGlassRefract", 100).coerceIn(40, 180)
        set(value) = setInt("iosGlassRefract", value.coerceIn(40, 180))

    /** Whole-app glass optics, 0..150. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassOptics: Int
        get() = getInt("iosGlassOptics", 100).coerceIn(0, 150)
        set(value) = setInt("iosGlassOptics", value.coerceIn(0, 150))

    /** Frost/tint, 10..100. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassTint: Int
        get() = getInt("iosGlassTint", 30).coerceIn(10, 100)
        set(value) = setInt("iosGlassTint", value.coerceIn(10, 100))

    /** Blur, 0..100. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassBlur: Int
        get() = getInt("iosGlassBlur", 0).coerceIn(0, 100)
        set(value) = setInt("iosGlassBlur", value.coerceIn(0, 100))

    /** Colour vibrance, 0..150. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassVibrance: Int
        get() = getInt("iosGlassVibrance", 100).coerceIn(0, 150)
        set(value) = setInt("iosGlassVibrance", value.coerceIn(0, 150))

    /** Edge light, 0..200. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassRim: Int
        get() = getInt("iosGlassRim", 100).coerceIn(0, 200)
        set(value) = setInt("iosGlassRim", value.coerceIn(0, 200))

    /** Light direction index, 0..4. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassLight: Int
        get() = getInt("iosGlassLight", 0).coerceIn(0, 4)
        set(value) = setInt("iosGlassLight", value.coerceIn(0, 4))

    /** Colour fringe mode, 0..2. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassFringe: Int
        get() = getInt("iosGlassFringe", 0).coerceIn(0, 2)
        set(value) = setInt("iosGlassFringe", value.coerceIn(0, 2))

    /** Glass edge/glare mode, 0..4. */
    @get:JvmStatic @set:JvmStatic
    var iosGlareV4: Int
        get() = getInt("iosGlareV4", 0).coerceIn(0, 4)
        set(value) = setInt("iosGlareV4", value.coerceIn(0, 4))

    /** Glass style preset: 0 custom, 1 iOS, 2 Clear, 3 Frosted, 4 Vivid. */
    @get:JvmStatic @set:JvmStatic
    var iosGlassPreset: Int
        get() = getInt("iosGlassPreset", 1).coerceIn(0, 4)
        set(value) = setInt("iosGlassPreset", value.coerceIn(0, 4))

    /** Effects quality: 0 high, 1 medium, 2 low, 3 auto. */
    @get:JvmStatic @set:JvmStatic
    var iosPerfQuality: Int
        get() = getInt("iosPerfQuality", 3).coerceIn(0, 3)
        set(value) = setInt("iosPerfQuality", value.coerceIn(0, 3))

    /** Applies one live glass slider value by its engine key. */
    @JvmStatic
    fun applyGlassValue(key: String, value: Int) {
        when (key) {
            "glass_refract" -> iosGlassRefract = value
            "glass_optics" -> iosGlassOptics = value
            "glass_tint" -> iosGlassTint = value
            "glass_blur" -> iosGlassBlur = value
            "glass_vibrance" -> iosGlassVibrance = value
            "glass_rim" -> iosGlassRim = value
        }
        iosGlassPreset = 0
    }

    /** Applies one of the original glass presets; any slider edit switches to Custom (0). */
    @JvmStatic
    fun applyIosGlassPreset(index: Int) {
        when (index) {
            1 -> { iosGlassRefract = 100; iosGlassOptics = 100; iosGlassTint = 30; iosGlassBlur = 0; iosGlassVibrance = 100; iosGlassRim = 100; iosGlassLight = 0; iosGlassFringe = 0; iosGlareV4 = 0 }
            2 -> { iosGlassRefract = 120; iosGlassOptics = 100; iosGlassTint = 10; iosGlassBlur = 0; iosGlassVibrance = 100; iosGlassRim = 100; iosGlassLight = 0; iosGlassFringe = 0; iosGlareV4 = 0 }
            3 -> { iosGlassRefract = 70; iosGlassOptics = 60; iosGlassTint = 70; iosGlassBlur = 40; iosGlassVibrance = 80; iosGlassRim = 70; iosGlassLight = 0; iosGlassFringe = 2; iosGlareV4 = 0 }
            4 -> { iosGlassRefract = 140; iosGlassOptics = 140; iosGlassTint = 20; iosGlassBlur = 0; iosGlassVibrance = 150; iosGlassRim = 140; iosGlassLight = 0; iosGlassFringe = 1; iosGlareV4 = 3 }
        }
        iosGlassPreset = index
    }

    /** Resets every iOS Experience setting to its default (all enabled). */
    @JvmStatic
    fun resetIosSettings() {
        iosHeaderCapsule = true; iosBubbleProfileFade = true; iosLiquidGlass = true; iosFade = true
        iosDialogsButtons = true; iosDialogsHeader = true; iosDialogsSelection = true; iosHideGift = true
        iosSearchBar = true; iosSelection = true; iosBotGlass = true; iosUnreadBadge = true
        iosChatEnter = true; iosProfileOpen = true; iosPress = true; iosTabLens = true
        iosConnectingBar = true
        iosLegacyScrolling = true; iosBubbleAdaptive = true; iosBubbleGlass = true
        iosSafeMargin = 12; iosBubbleXIdx = 3; iosBubbleYIdx = 4; iosBubblePadIdx = 2; iosLiquidIdx = 0
        applyIosGlassPreset(1)
        iosPerfQuality = 3
    }
}