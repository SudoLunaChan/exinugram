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
import org.telegram.messenger.NotificationCenter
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

    /** Message bubble tail styles. Numeric values match Cherrygram. */
    const val TAIL_TELEGRAM = 0
    const val TAIL_IOS = 1
    const val TAIL_NONE = 2

    private const val BUBBLE_STROKE_WIDTH_DEFAULT = 4

    @Volatile
    private var bubbleTailMigrated = false

    private fun migrateBubbleTailIfNeeded() {
        if (bubbleTailMigrated) return
        synchronized(this) {
            if (bubbleTailMigrated) return
            val p = prefs
            if (!p.contains("bubbleTailStyle")) {
                val style = if (p.contains("iosMessageTails")) {
                    if (p.getBoolean("iosMessageTails", true)) {
                        TAIL_IOS
                    } else if (com.exteragram.messenger.removeMessageTail) {
                        TAIL_NONE
                    } else {
                        TAIL_TELEGRAM
                    }
                } else {
                    TAIL_IOS
                }
                intCache["bubbleTailStyle"] = style
                p.edit { putInt("bubbleTailStyle", style) }
            }
            bubbleTailMigrated = true
        }
    }

    private fun reloadBubbleSettings(remeasure: Boolean = false) {
        org.telegram.ui.ActionBar.MessageDrawable.cgReloadBubbleSettings()
        NotificationCenter.getGlobalInstance()
            .postNotificationNameOnUIThread(NotificationCenter.exinuBubbleSettingsChanged, remeasure)
    }

    /**
     * Legacy exteraGram setting kept as a compatibility alias:
     * true = iOS tail; false = no tail when exteraGram's remove-tail option is
     * enabled, otherwise Telegram tail.
     */
    @get:JvmStatic
    @set:JvmStatic
    var iosMessageTails: Boolean
        get() = bubbleTailStyle == TAIL_IOS
        set(value) {
            bubbleTailStyle = when {
                value -> TAIL_IOS
                com.exteragram.messenger.removeMessageTail -> TAIL_NONE
                else -> TAIL_TELEGRAM
            }
        }

    /** Bubble tail style: TAIL_TELEGRAM, TAIL_IOS or TAIL_NONE. */
    @get:JvmStatic
    @set:JvmStatic
    var bubbleTailStyle: Int
        get() {
            migrateBubbleTailIfNeeded()
            val value = getInt("bubbleTailStyle", TAIL_IOS)
            return if (value in TAIL_TELEGRAM..TAIL_NONE) value else TAIL_IOS
        }
        set(value) {
            migrateBubbleTailIfNeeded()
            setInt("bubbleTailStyle", value.coerceIn(TAIL_TELEGRAM, TAIL_NONE))
            reloadBubbleSettings()
        }

    /** Optional bubble outline stroke. */
    @get:JvmStatic
    @set:JvmStatic
    var bubbleStroke: Boolean
        get() = getBoolean("bubbleStroke", false)
        set(value) {
            setBoolean("bubbleStroke", value)
            reloadBubbleSettings(true)
        }

    /** Stroke width in quarter-dp units (4 = 1dp), matching Cherrygram. */
    @get:JvmStatic
    @set:JvmStatic
    var bubbleStrokeWidth: Int
        get() = getInt("bubbleStrokeWidth", BUBBLE_STROKE_WIDTH_DEFAULT).coerceIn(0, 16)
        set(value) {
            setInt("bubbleStrokeWidth", value.coerceIn(0, 16))
            reloadBubbleSettings(true)
        }

    /** Incoming bubble stroke color; 0 = automatic. */
    @get:JvmStatic
    @set:JvmStatic
    var bubbleStrokeColorIn: Int
        get() = getInt("bubbleStrokeColorIn", 0)
        set(value) {
            setInt("bubbleStrokeColorIn", value)
            reloadBubbleSettings(false)
        }

    /** Outgoing bubble stroke color; 0 = automatic. */
    @get:JvmStatic
    @set:JvmStatic
    var bubbleStrokeColorOut: Int
        get() = getInt("bubbleStrokeColorOut", 0)
        set(value) {
            setInt("bubbleStrokeColorOut", value)
            reloadBubbleSettings(false)
        }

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

    /** Liquid-glass bot keyboard buttons (ios_bot_liquid). */
    @get:JvmStatic @set:JvmStatic
    var iosBotLiquid: Boolean
        get() = getBoolean("iosBotLiquid", true)
        set(value) = setBoolean("iosBotLiquid", value)

    /** Soft edge blur / glow on glass surfaces (ios_edge_effect). */
    @get:JvmStatic @set:JvmStatic
    var iosEdgeEffect: Boolean
        get() = getBoolean("iosEdgeEffect", true)
        set(value) = setBoolean("iosEdgeEffect", value)

    /** Dot indicator on collapsed bot panel (ios_panel_dots). */
    @get:JvmStatic @set:JvmStatic
    var iosPanelDots: Boolean
        get() = getBoolean("iosPanelDots", true)
        set(value) = setBoolean("iosPanelDots", value)

    /** Unread counter inside the header capsule (unread_badge). */
    @get:JvmStatic @set:JvmStatic
    var iosUnreadBadge: Boolean
        get() = getBoolean("iosUnreadBadge", true)
        set(value) = setBoolean("iosUnreadBadge", value)

    /** Chat open animation (ios_chat_enter). */
    @get:JvmStatic @set:JvmStatic
    var iosChatEnter: Boolean
        get() = getBoolean("iosChatEnter", false)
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
        get() = gtPressStyle
        set(value) = setGtInt("press_style", value.coerceIn(0, 4))

    @get:JvmStatic @set:JvmStatic
    var glassTouchLens: Boolean
        get() = gtLens
        set(value) = setGtBool("lens", value)

    @get:JvmStatic @set:JvmStatic
    var glassTouchHaptic: Boolean
        get() = gtHaptic != 0
        set(value) = setGtInt("haptic", if (value) 1 else 0)

    // ----- Glass Touch 1.0 (native port of glass_touch.plugin) -----
    // Keys and defaults match the original plugin one-to-one.

    @JvmStatic private fun gtBool(key: String, def: Boolean) = getBoolean("gt_$key", def)
    @JvmStatic private fun setGtBool(key: String, v: Boolean) = setBoolean("gt_$key", v)
    @JvmStatic private fun gtInt(key: String, def: Int) = getInt("gt_$key", def)
    @JvmStatic private fun setGtInt(key: String, v: Int) = setInt("gt_$key", v)

    @get:JvmStatic @set:JvmStatic var gtLanguage: Int get() = gtInt("language", 0).coerceIn(0, 2); set(v) = setGtInt("language", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtPressEnabled: Boolean get() = gtBool("press_enabled", true); set(v) = setGtBool("press_enabled", v)
    /** 0 soft squeeze, 1 spring, 2 jelly, 3 lift, 4 no squeeze. */
    @get:JvmStatic @set:JvmStatic var gtPressStyle: Int get() = gtInt("press_style", 1).coerceIn(0, 4); set(v) = setGtInt("press_style", v.coerceIn(0, 4))
    @get:JvmStatic @set:JvmStatic var gtPressDepth: Int get() = gtInt("press_depth", 1).coerceIn(0, 2); set(v) = setGtInt("press_depth", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtPressButtons: Boolean get() = gtBool("press_buttons", true); set(v) = setGtBool("press_buttons", v)
    @get:JvmStatic @set:JvmStatic var gtLists: Boolean get() = gtBool("lists", true); set(v) = setGtBool("lists", v)
    @get:JvmStatic @set:JvmStatic var gtPressTiles: Boolean get() = gtBool("press_tiles", true); set(v) = setGtBool("press_tiles", v)
    @get:JvmStatic @set:JvmStatic var gtTabbar: Boolean get() = gtBool("tabbar", true); set(v) = setGtBool("tabbar", v)
    @get:JvmStatic @set:JvmStatic var gtMenuItems: Boolean get() = gtBool("menu_items", true); set(v) = setGtBool("menu_items", v)
    @get:JvmStatic @set:JvmStatic var gtInputs: Boolean get() = gtBool("inputs", true); set(v) = setGtBool("inputs", v)
    @get:JvmStatic @set:JvmStatic var gtVoiceCancel: Boolean get() = gtBool("voice_cancel", true); set(v) = setGtBool("voice_cancel", v)
    @get:JvmStatic @set:JvmStatic var gtLens: Boolean get() = gtBool("lens", true); set(v) = setGtBool("lens", v)
    @get:JvmStatic @set:JvmStatic var gtLensFollow: Boolean get() = gtBool("lens_follow", true); set(v) = setGtBool("lens_follow", v)
    @get:JvmStatic @set:JvmStatic var gtShine: Boolean get() = gtBool("shine", true); set(v) = setGtBool("shine", v)
    @get:JvmStatic @set:JvmStatic var gtShineLevel: Int get() = gtInt("shine_level", 1).coerceIn(0, 2); set(v) = setGtInt("shine_level", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtHaptic: Int get() = gtInt("haptic", 1).coerceIn(0, 2); set(v) = setGtInt("haptic", v.coerceIn(0, 2))

    @get:JvmStatic @set:JvmStatic var gtSelect: Boolean get() = gtBool("select", true); set(v) = setGtBool("select", v)
    @get:JvmStatic @set:JvmStatic var gtSelectAnim: Int get() = gtInt("select_anim", 3).coerceIn(0, 3); set(v) = setGtInt("select_anim", v.coerceIn(0, 3))
    @get:JvmStatic @set:JvmStatic var gtSelectHaptic: Boolean get() = gtBool("select_haptic", true); set(v) = setGtBool("select_haptic", v)
    @get:JvmStatic @set:JvmStatic var gtSelectChats: Boolean get() = gtBool("select_chats", true); set(v) = setGtBool("select_chats", v)

    @get:JvmStatic @set:JvmStatic var gtTransEnabled: Boolean get() = gtBool("trans_enabled", true); set(v) = setGtBool("trans_enabled", v)
    @get:JvmStatic @set:JvmStatic var gtTransOpen: Boolean get() = gtBool("trans_open", true); set(v) = setGtBool("trans_open", v)
    @get:JvmStatic @set:JvmStatic var gtTransClose: Boolean get() = gtBool("trans_close", true); set(v) = setGtBool("trans_close", v)
    @get:JvmStatic @set:JvmStatic var gtTransStyle: Int get() = gtInt("trans_style", 0).coerceIn(0, 4); set(v) = setGtInt("trans_style", v.coerceIn(0, 4))
    @get:JvmStatic @set:JvmStatic var gtTransLevel: Int get() = gtInt("trans_level", 1).coerceIn(0, 2); set(v) = setGtInt("trans_level", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtGlass: Int get() = gtInt("glass", 2).coerceIn(0, 5); set(v) = setGtInt("glass", v.coerceIn(0, 5))
    @get:JvmStatic @set:JvmStatic var gtGlassLevel: Int get() = gtInt("glass_level", 1).coerceIn(0, 2); set(v) = setGtInt("glass_level", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtBackFollow: Boolean get() = gtBool("back_follow", true); set(v) = setGtBool("back_follow", v)
    @get:JvmStatic @set:JvmStatic var gtBackScale: Boolean get() = gtBool("back_scale", true); set(v) = setGtBool("back_scale", v)
    @get:JvmStatic @set:JvmStatic var gtFastBack: Boolean get() = gtBool("fast_back", false); set(v) = setGtBool("fast_back", v)
    @get:JvmStatic @set:JvmStatic var gtTabSwitch: Boolean get() = gtBool("tab_switch", true); set(v) = setGtBool("tab_switch", v)
    @get:JvmStatic @set:JvmStatic var gtFolderSwitch: Boolean get() = gtBool("folder_switch", true); set(v) = setGtBool("folder_switch", v)

    @get:JvmStatic @set:JvmStatic var gtMenus: Boolean get() = gtBool("menus", true); set(v) = setGtBool("menus", v)
    @get:JvmStatic @set:JvmStatic var gtMenuBlur: Boolean get() = gtBool("menu_blur", true); set(v) = setGtBool("menu_blur", v)
    @get:JvmStatic @set:JvmStatic var gtDialogs: Boolean get() = gtBool("dialogs", true); set(v) = setGtBool("dialogs", v)
    @get:JvmStatic @set:JvmStatic var gtDialogZoom: Boolean get() = gtBool("dialog_zoom", true); set(v) = setGtBool("dialog_zoom", v)

    @get:JvmStatic @set:JvmStatic var gtSpeed: Int get() = gtInt("speed", 1).coerceIn(0, 2); set(v) = setGtInt("speed", v.coerceIn(0, 2))
    @get:JvmStatic @set:JvmStatic var gtTrace: Boolean get() = gtBool("trace", false); set(v) = setGtBool("trace", v)

    /** Resets every Glass Touch setting to the plugin defaults. */
    @JvmStatic
    fun resetGlassTouchSettings() {
        gtLanguage = 0; gtPressEnabled = true; gtPressStyle = 1; gtPressDepth = 1
        gtPressButtons = true; gtLists = true; gtPressTiles = true; gtTabbar = true
        gtMenuItems = true; gtInputs = true; gtVoiceCancel = true
        gtLens = true; gtLensFollow = true; gtShine = true; gtShineLevel = 1; gtHaptic = 1
        gtSelect = true; gtSelectAnim = 3; gtSelectHaptic = true; gtSelectChats = true
        gtTransEnabled = true; gtTransOpen = true; gtTransClose = true; gtTransStyle = 0
        gtTransLevel = 1; gtGlass = 2; gtGlassLevel = 1; gtBackFollow = true; gtBackScale = true
        gtFastBack = false; gtTabSwitch = true; gtFolderSwitch = true
        gtMenus = true; gtMenuBlur = true; gtDialogs = true; gtDialogZoom = true
        gtSpeed = 1; gtTrace = false
    }

    // ----- Copy Profile (native port of copyprofile.plugin) -----

    @JvmStatic private fun cpBool(key: String, def: Boolean) = getBoolean("cp_$key", def)
    @JvmStatic private fun setCpBool(key: String, v: Boolean) = setBoolean("cp_$key", v)
    @JvmStatic private fun cpStr(key: String, def: String = "") = getPrefString("cp_$key", def)
    @JvmStatic private fun setCpStr(key: String, v: String) = setPrefString("cp_$key", v)

    @get:JvmStatic @set:JvmStatic var cpCopyName: Boolean get() = cpBool("copy_name", true); set(v) = setCpBool("copy_name", v)
    @get:JvmStatic @set:JvmStatic var cpCopyBio: Boolean get() = cpBool("copy_bio", true); set(v) = setCpBool("copy_bio", v)
    @get:JvmStatic @set:JvmStatic var cpCopyEmojiStatus: Boolean get() = cpBool("copy_emoji_status", true); set(v) = setCpBool("copy_emoji_status", v)
    @get:JvmStatic @set:JvmStatic var cpCopyNameColor: Boolean get() = cpBool("copy_name_color", true); set(v) = setCpBool("copy_name_color", v)
    @get:JvmStatic @set:JvmStatic var cpCopyProfileColor: Boolean get() = cpBool("copy_profile_color", true); set(v) = setCpBool("copy_profile_color", v)
    @get:JvmStatic @set:JvmStatic var cpCopyAvatar: Boolean get() = cpBool("copy_avatar", true); set(v) = setCpBool("copy_avatar", v)
    @get:JvmStatic @set:JvmStatic var cpCopyProfilePhoto: Boolean get() = cpBool("copy_profile_photo", false); set(v) = setCpBool("copy_profile_photo", v)
    @get:JvmStatic @set:JvmStatic var cpCopyPersonalPhoto: Boolean get() = cpBool("copy_personal_photo", false); set(v) = setCpBool("copy_personal_photo", v)
    @get:JvmStatic @set:JvmStatic var cpCopyFallbackPhoto: Boolean get() = cpBool("copy_fallback_photo", false); set(v) = setCpBool("copy_fallback_photo", v)
    @get:JvmStatic @set:JvmStatic var cpEnableBackup: Boolean get() = cpBool("enable_backup", true); set(v) = setCpBool("enable_backup", v)
    @get:JvmStatic @set:JvmStatic var cpBackupName: Boolean get() = cpBool("backup_name", true); set(v) = setCpBool("backup_name", v)
    @get:JvmStatic @set:JvmStatic var cpBackupBio: Boolean get() = cpBool("backup_bio", true); set(v) = setCpBool("backup_bio", v)
    @get:JvmStatic @set:JvmStatic var cpBackupEmojiStatus: Boolean get() = cpBool("backup_emoji_status", true); set(v) = setCpBool("backup_emoji_status", v)
    @get:JvmStatic @set:JvmStatic var cpBackupNameColor: Boolean get() = cpBool("backup_name_color", true); set(v) = setCpBool("backup_name_color", v)
    @get:JvmStatic @set:JvmStatic var cpBackupProfileColor: Boolean get() = cpBool("backup_profile_color", true); set(v) = setCpBool("backup_profile_color", v)
    @get:JvmStatic @set:JvmStatic var cpBackupAvatar: Boolean get() = cpBool("backup_avatar", true); set(v) = setCpBool("backup_avatar", v)
    @get:JvmStatic @set:JvmStatic var cpBackupProfilePhoto: Boolean get() = cpBool("backup_profile_photo", false); set(v) = setCpBool("backup_profile_photo", v)
    @get:JvmStatic @set:JvmStatic var cpBackupPersonalPhoto: Boolean get() = cpBool("backup_personal_photo", false); set(v) = setCpBool("backup_personal_photo", v)
    @get:JvmStatic @set:JvmStatic var cpBackupFallbackPhoto: Boolean get() = cpBool("backup_fallback_photo", false); set(v) = setCpBool("backup_fallback_photo", v)
    @get:JvmStatic @set:JvmStatic var cpShowDetailedLogs: Boolean get() = cpBool("show_detailed_logs", false); set(v) = setCpBool("show_detailed_logs", v)
    @get:JvmStatic @set:JvmStatic var cpAutoSaveAvatars: Boolean get() = cpBool("auto_save_avatars", true); set(v) = setCpBool("auto_save_avatars", v)

    @get:JvmStatic @set:JvmStatic var cpBackupFirstName: String get() = cpStr("backup_first_name"); set(v) = setCpStr("backup_first_name", v)
    @get:JvmStatic @set:JvmStatic var cpBackupLastName: String get() = cpStr("backup_last_name"); set(v) = setCpStr("backup_last_name", v)
    @get:JvmStatic @set:JvmStatic var cpBackupBioData: String get() = cpStr("backup_bio"); set(v) = setCpStr("backup_bio", v)
    @get:JvmStatic @set:JvmStatic var cpBackupEmojiStatusData: String get() = cpStr("backup_emoji_status"); set(v) = setCpStr("backup_emoji_status", v)
    @get:JvmStatic @set:JvmStatic var cpBackupNameColorData: String get() = cpStr("backup_name_color"); set(v) = setCpStr("backup_name_color", v)
    @get:JvmStatic @set:JvmStatic var cpBackupProfileColorData: String get() = cpStr("backup_profile_color"); set(v) = setCpStr("backup_profile_color", v)
    @get:JvmStatic @set:JvmStatic var cpBackupExists: Boolean get() = cpBool("backup_exists", false); set(v) = setCpBool("backup_exists", v)
    @get:JvmStatic @set:JvmStatic var cpBackupAvatarPath: String get() = cpStr("backup_avatar_path"); set(v) = setCpStr("backup_avatar_path", v)
    @get:JvmStatic @set:JvmStatic var cpBackupProfilePhotoData: String get() = cpStr("backup_profile_photo_data"); set(v) = setCpStr("backup_profile_photo_data", v)
    @get:JvmStatic @set:JvmStatic var cpBackupPersonalPhotoData: String get() = cpStr("backup_personal_photo_data"); set(v) = setCpStr("backup_personal_photo_data", v)
    @get:JvmStatic @set:JvmStatic var cpBackupFallbackPhotoData: String get() = cpStr("backup_fallback_photo_data"); set(v) = setCpStr("backup_fallback_photo_data", v)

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
        get() = getInt("iosPerfQuality", 0).coerceIn(0, 3)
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

    // ---- Anime & Cute UI ----------------------------------------------------

    /** Master switch for the ported profile redesign. */
    @get:JvmStatic @set:JvmStatic
    var animeProfileRedesign: Boolean
        get() = getBoolean("animeProfileRedesign", false)
        set(value) = setBoolean("animeProfileRedesign", value)

    /** Liquid-glass materials over the redesigned profile header and action controls. */
    @get:JvmStatic @set:JvmStatic
    var animeLiquidGlassProfile: Boolean
        get() = getBoolean("animeLiquidGlassProfile", false)
        set(value) = setBoolean("animeLiquidGlassProfile", value)

    /** Spherical gift bubbles orbiting the profile avatar. */
    @get:JvmStatic @set:JvmStatic
    var animeNftGiftBubbles: Boolean
        get() = getBoolean("animeNftGiftBubbles", false)
        set(value) = setBoolean("animeNftGiftBubbles", value)

    /** Gift bubbles pulse and bounce with the currently playing music. */
    @get:JvmStatic @set:JvmStatic
    var animeMusicReactiveBubbles: Boolean
        get() = getBoolean("animeMusicReactiveBubbles", false)
        set(value) = setBoolean("animeMusicReactiveBubbles", value)

    /** Music-reactive glow and pattern pulse behind the profile avatar. */
    @get:JvmStatic @set:JvmStatic
    var animeMusicReactiveBackground: Boolean
        get() = getBoolean("animeMusicReactiveBackground", false)
        set(value) = setBoolean("animeMusicReactiveBackground", value)

    /** Reduce or disable orbit, bounce and particle motion. */
    @get:JvmStatic @set:JvmStatic
    var animeReducedMotion: Boolean
        get() = getBoolean("animeReducedMotion", false)
        set(value) = setBoolean("animeReducedMotion", value)

    /** Refract the avatar and header through the gift bubbles on Android 13+. */
    @get:JvmStatic @set:JvmStatic
    var animeGiftRefraction: Boolean
        get() = getBoolean("animeGiftRefraction", false)
        set(value) = setBoolean("animeGiftRefraction", value)

    /** iOS-style centered glass chat header with avatar at the end. */
    @get:JvmStatic @set:JvmStatic
    var animeIosChatHeader: Boolean
        get() = getBoolean("animeIosChatHeader", false)
        set(value) = setBoolean("animeIosChatHeader", value)

    /** iOS-style split glass chat composer. */
    @get:JvmStatic @set:JvmStatic
    var animeIosChatComposer: Boolean
        get() = getBoolean("animeIosChatComposer", false)
        set(value) = setBoolean("animeIosChatComposer", value)

    /** Resets every iOS Experience setting to its default (all enabled). */
    @JvmStatic
    fun resetIosSettings() {
        iosHeaderCapsule = true; iosBubbleProfileFade = true; iosLiquidGlass = true; iosFade = true
        iosDialogsButtons = true; iosDialogsHeader = true; iosDialogsSelection = true; iosHideGift = true
        iosSearchBar = true; iosSelection = true; iosBotGlass = true; iosUnreadBadge = true
        iosChatEnter = false; iosProfileOpen = true; iosPress = true; iosTabLens = true
        iosConnectingBar = true; iosBotLiquid = true; iosEdgeEffect = true; iosPanelDots = true
        iosLegacyScrolling = true; iosBubbleAdaptive = true; iosBubbleGlass = true
        iosSafeMargin = 12; iosBubbleXIdx = 3; iosBubbleYIdx = 4; iosBubblePadIdx = 2; iosLiquidIdx = 0
        applyIosGlassPreset(1)
        iosPerfQuality = 0
    }
}
