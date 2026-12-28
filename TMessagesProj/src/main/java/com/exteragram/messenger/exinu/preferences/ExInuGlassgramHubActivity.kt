/*
 * ExInuGram: full Glassgram-inspired appearance & behaviour settings.
 *
 * Every row here is wired to a live ExteraGram / ExInuGram preference and calls
 * rebuildFragments(0) or a direct refresh so the change is immediately visible.
 */

package com.exteragram.messenger.exinu.preferences

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import com.exteragram.messenger.*
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuMotionBlur
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.MessageDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.CubicBezierInterpolator
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.Paint.ColorPickerBottomSheet
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList
import java.util.Locale

class ExInuGlassgramHubActivity : ExInuHubActivity() {

    private enum class GgItem {
        CHANNEL,
        GLASS_OUTLINE,
        GLASS_MESSAGE_MENU,
        HEADER_BLUR,
        NEW_CHAT_HEADER,
        AVATAR_CORNERS,
        SINGLE_CORNER,
        CENTER_TITLE,
        HIDE_STORIES,
        HIDE_FAB,
        HIDE_DIALOGS_SEARCH,
        HIDE_NAV_LABELS,
        TAB_ICONS,
        TAB_COUNTER,
        HIDE_ALL_CHATS,
        NEW_FAB_STYLE,
        NEW_NAV_STYLE,
        DIVIDER_STYLE,
        SECTION_RADIUS,
        SECTIONS_SEPARATED,
        NEW_LOADING_STYLE,
        NEW_SLIDER_STYLE,
        NEW_SWITCH_STYLE,
        SYSTEM_FONTS,
        GOOEY_AVATARS,
        MINI_AVATARS,
        STICKER_SIZE,
        STICKER_TIME,
        TAIL_STYLE,
        SMOOTH_SCROLL,
        PROFILE_ANIMATION,
        MOTION_BLUR,
        MOTION_BLUR_LEVEL,
        TYPING_ANIMATION,
        SMART_TYPOGRAPHY,
        GENERAL,
        DISABLE_NUM_ROUND,
        TIME_SECONDS,
        RELATIVE_LAST_SEEN,
        FILTER_ZALGO,
        UPLOAD_BOOST,
        CHATS_MORE,
        HIDE_REACTIONS_PRIVATE,
        HIDE_REACTIONS_GROUPS,
        HIDE_REACTIONS_CHANNELS,
        HIDE_SEND_AS,
        HIDE_KEYBOARD_SCROLL,
        COMMA_MENTION,
        UNLIMITED_RECENT_STICKERS,
        DISABLE_GREETING_STICKER,
        HIDE_ARCHIVE_FOLDER,
        ARCHIVE_ON_PULL,
        MESSAGES_MORE,
        REMOVE_MESSAGE_TAIL,
        REPLACE_EDITED_ICON,
        SHOW_ONLINE_STATUS,
        SHOW_FORWARDS_COUNT,
        HIDE_SHARE_BUTTON,
        INLINE_SECTION,
        INLINE_RESULTS,
        INLINE_MATH,
        INLINE_CURRENCY,
        INLINE_UNITS,
        INLINE_TIMEZONES,
        TAIL_STROKE,
        TAIL_STROKE_WIDTH,
        TAIL_STROKE_COLOR_IN,
        TAIL_STROKE_COLOR_OUT,
        TAIL_STROKE_RESET,
        TAIL_CREDITS,
    }

    private var tailPreview: TailPreviewView? = null
    private var tailAnimator: ValueAnimator? = null

    override fun getTitle(): String = getString(R.string.ExinuGlassgramFull)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_3, R.string.ExinuBannerGlassgramTitle, R.string.ExinuBannerGlassgramSubtitle))
        items.add(uButton(GgItem.CHANNEL, getString(R.string.ExinuChannel), R.drawable.msg_link, value = "@exinugram", linkAlias = "exinuChannel"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramGlassSection)))
        items.add(selector(GgItem.GLASS_OUTLINE, R.string.ExinuGlassOutlineStyle, GLASS_OUTLINE_OPTIONS, glassOutlineStyle.ordinal, "glassOutlineStyle"))
        items.add(uCheck(GgItem.GLASS_MESSAGE_MENU, getString(R.string.ExinuGlassMessageMenu), glassMessageMenu, getString(R.string.ExinuGlassMessageMenuInfo), linkAlias = "glassMessageMenu"))
        items.add(selector(GgItem.HEADER_BLUR, R.string.ExinuHeaderBlurStyle, HEADER_BLUR_OPTIONS, headerBlurStyle.ordinal.coerceIn(0, 2), "headerBlurStyle"))
        items.add(check(GgItem.NEW_CHAT_HEADER, R.string.ExinuNewChatHeaderStyle, newChatHeaderStyle, "newChatHeaderStyle"))
        items.add(iosSlider(GgItem.AVATAR_CORNERS.ordinal + 1, R.string.ExinuAvatarCorners, 0, 50, 1, avatarCorners.toInt(), "%") { v ->
            avatarCorners = v.toFloat(); rebuild()
        })
        items.add(check(GgItem.SINGLE_CORNER, R.string.ExinuSingleCorner, singleCornerRadius, "singleCornerRadius"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramChatsSection)))
        items.add(check(GgItem.CENTER_TITLE, R.string.ExinuCenterTitle, centerTitle, "centerTitle"))
        items.add(check(GgItem.HIDE_STORIES, R.string.ExinuHideStories, hideStories, "hideStories"))
        items.add(check(GgItem.HIDE_FAB, R.string.ExinuHideFloatingButton, hideFloatingButton, "hideFloatingButton"))
        items.add(check(GgItem.HIDE_DIALOGS_SEARCH, R.string.ExinuHideDialogsSearchBar, hideDialogsSearchBar, "hideDialogsSearchBar"))
        items.add(check(GgItem.HIDE_NAV_LABELS, R.string.ExinuHideNavBarLabels, hideNavigationBarLabels, "hideNavigationBarLabels"))
        items.add(selector(GgItem.TAB_ICONS, R.string.ExinuTabIcons, TAB_ICON_OPTIONS, tabIcons.ordinal, "tabIcons"))
        items.add(selector(GgItem.TAB_COUNTER, R.string.ExinuTabCounterMode, TAB_COUNTER_OPTIONS, tabCounterMode.ordinal, "tabCounterMode"))
        items.add(check(GgItem.HIDE_ALL_CHATS, R.string.ExinuHideAllChats, hideAllChats, "hideAllChats"))
        items.add(check(GgItem.NEW_FAB_STYLE, R.string.NewFabStyle, newFabStyle, "newFabStyle"))
        items.add(check(GgItem.NEW_NAV_STYLE, R.string.ExinuNewNavStyle, newNavigationBarStyle, "newNavigationBarStyle"))
        items.add(selector(GgItem.DIVIDER_STYLE, R.string.ExinuDividerStyle, DIVIDER_OPTIONS, dividerStyle.ordinal, "dividerStyle"))
        items.add(iosSlider(GgItem.SECTION_RADIUS.ordinal + 1, R.string.ExinuSectionRadius, 0, 28, 1, sectionRadius.toInt(), "dp") { v ->
            sectionRadius = v.toFloat(); rebuild()
        })
        items.add(check(GgItem.SECTIONS_SEPARATED, R.string.ExinuSectionsSeparated, sectionsSeparatedHeaders, "sectionsSeparatedHeaders"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramUiSection)))
        items.add(check(GgItem.NEW_LOADING_STYLE, R.string.ExinuNewLoadingStyle, newLoadingStyle, "newLoadingStyle"))
        items.add(check(GgItem.NEW_SLIDER_STYLE, R.string.ExinuNewSliderStyle, newSliderStyle, "newSliderStyle"))
        items.add(check(GgItem.NEW_SWITCH_STYLE, R.string.ExinuNewSwitchStyle, newSwitchStyle, "newSwitchStyle"))
        items.add(check(GgItem.SYSTEM_FONTS, R.string.ExinuSystemFonts, useSystemFonts, "useSystemFonts"))
        items.add(check(GgItem.GOOEY_AVATARS, R.string.ExinuGooeyAvatars, gooeyAvatarAnimation, "gooeyAvatarAnimation"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramMessagesSection)))
        items.add(check(GgItem.MINI_AVATARS, R.string.ExinuSenderMiniAvatars, senderMiniAvatars, "senderMiniAvatars"))
        items.add(iosSlider(GgItem.STICKER_SIZE.ordinal + 1, R.string.ExinuStickerSize, 8, 20, 1, stickerSize.toInt()) { v ->
            stickerSize = v.toFloat(); rebuild()
        })
        items.add(selector(GgItem.STICKER_TIME, R.string.ExinuStickerTimeMode, STICKER_TIME_OPTIONS, stickerTimeMode.ordinal, "stickerTimeMode"))
        items.add(UItem.asHeader(getString(R.string.ExinuBubbleTailsSection)))
        items.add(
            UItem.asSlideView(
                GgItem.TAIL_STYLE.ordinal + 1,
                arrayOf(getString(R.string.ExinuTailTelegram), getString(R.string.ExinuTailIos), getString(R.string.None)),
                ExInuConfig.bubbleTailStyle
            ) { style ->
                val from = ExInuConfig.bubbleTailStyle
                if (from != style) {
                    ExInuConfig.bubbleTailStyle = style
                    animateTail(from)
                    tailPreview?.invalidate()
                    if ((from == ExInuConfig.TAIL_NONE) != (style == ExInuConfig.TAIL_NONE)) {
                        listView.adapter?.update(true)
                    }
                }
            }.setLinkAlias("exinuBubbleTailStyle", this)
        )
        val preview = tailPreview ?: TailPreviewView(context).also { tailPreview = it }
        preview.invalidate()
        items.add(UItem.asCustom(1201, preview))
        items.add(UItem.asShadow(getString(R.string.ExinuIosTailsPreviewInfo)))
        items.add(
            uCheck(
                GgItem.TAIL_STROKE, getString(R.string.ExinuBubbleStroke),
                ExInuConfig.bubbleStroke, linkAlias = "exinuBubbleStroke"
            )
        )
        if (ExInuConfig.bubbleStroke) {
            val widthItem = UItem.asIntSlideView(
                1, 0, ExInuConfig.bubbleStrokeWidth, 16,
                { value -> String.format(Locale.US, "%.2f dp", value / 4f) }
            ) { width ->
                val wasDefault = isStrokeDefault()
                ExInuConfig.bubbleStrokeWidth = width
                tailPreview?.invalidate()
                if (wasDefault != isStrokeDefault()) listView.adapter?.update(true)
            }.apply {
                id = GgItem.TAIL_STROKE_WIDTH.ordinal + 1
                text = getString(R.string.ExinuBubbleStrokeWidth)
            }
            widthItem.setLinkAlias("exinuBubbleStrokeWidth", this)
            items.add(widthItem)
            items.add(
                uButton(
                    GgItem.TAIL_STROKE_COLOR_IN, getString(R.string.ExinuBubbleStrokeColorIn),
                    value = getStrokeColorValue(false), linkAlias = "exinuBubbleStrokeColorIn"
                )
            )
            items.add(
                uButton(
                    GgItem.TAIL_STROKE_COLOR_OUT, getString(R.string.ExinuBubbleStrokeColorOut),
                    value = getStrokeColorValue(true), linkAlias = "exinuBubbleStrokeColorOut"
                )
            )
            if (!isStrokeDefault()) {
                items.add(
                    uButton(
                        GgItem.TAIL_STROKE_RESET, getString(R.string.ThemeResetToDefaults), R.drawable.msg_reset,
                        linkAlias = "exinuBubbleStrokeReset"
                    )
                )
            }
        }
        items.add(UItem.asShadow(getString(R.string.ExinuBubbleStrokeInfo)))
        items.add(
            uButton(
                GgItem.TAIL_CREDITS, getString(R.string.ExinuCherrygramCreditTitle), R.drawable.msg_link,
                value = "GitHub", subtext = getString(R.string.ExinuCherrygramCreditInfo),
                linkAlias = "exinuCherrygramCredit"
            )
        )
        items.add(
            uCheck(
                GgItem.SMOOTH_SCROLL, getString(R.string.ExinuSmoothScroll),
                ExInuConfig.smoothScroll, getString(R.string.ExinuSmoothScrollInfo),
                linkAlias = "exinuSmoothScroll"
            )
        )
        items.add(
            uCheck(
                GgItem.PROFILE_ANIMATION, getString(R.string.ExinuIosProfileAnimation),
                ExInuConfig.iosProfileAnimation, getString(R.string.ExinuIosProfileAnimationInfo),
                linkAlias = "exinuIosProfileAnimation"
            )
        )
        items.add(
            uCheck(
                GgItem.MOTION_BLUR, getString(R.string.ExinuMotionBlur),
                ExInuConfig.motionBlur, getString(R.string.ExinuMotionBlurInfo),
                linkAlias = "exinuMotionBlur"
            )
        )
        if (ExInuConfig.motionBlur) {
            val levels = intArrayOf(18, 34, 60)
            val level = when {
                ExInuConfig.motionBlurIntensity <= 25 -> 0
                ExInuConfig.motionBlurIntensity <= 46 -> 1
                else -> 2
            }
            items.add(
                UItem.asSlideView(
                    GgItem.MOTION_BLUR_LEVEL.ordinal + 1,
                    arrayOf(getString(R.string.ExinuBlurLow), getString(R.string.ExinuBlurMedium), getString(R.string.ExinuBlurHigh)),
                    level
                ) { index ->
                    ExInuConfig.motionBlurIntensity = levels[index]
                    ExInuMotionBlur.refresh()
                }.setLinkAlias("exinuMotionBlurLevel", this)
            )
        }
        items.add(
            uCheck(
                GgItem.TYPING_ANIMATION, getString(R.string.ExinuTypingAnimation),
                ExInuConfig.typingAnimation, getString(R.string.ExinuTypingAnimationInfo),
                linkAlias = "exinuTypingAnimation"
            )
        )
        items.add(
            uCheck(
                GgItem.SMART_TYPOGRAPHY, getString(R.string.ExinuSmartTypography),
                ExInuConfig.smartTypography, getString(R.string.ExinuSmartTypographyInfo),
                linkAlias = "exinuSmartTypography"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramGeneralSection)))
        items.add(check(GgItem.DISABLE_NUM_ROUND, R.string.ExinuDisableNumberRounding, disableNumberRounding, "disableNumberRounding"))
        items.add(check(GgItem.TIME_SECONDS, R.string.ExinuFormatTimeWithSeconds, formatTimeWithSeconds, "formatTimeWithSeconds"))
        items.add(check(GgItem.RELATIVE_LAST_SEEN, R.string.ExinuRelativeLastSeen, relativeLastSeen, "relativeLastSeen"))
        items.add(check(GgItem.FILTER_ZALGO, R.string.ExinuFilterZalgo, filterZalgo, "filterZalgo"))
        items.add(check(GgItem.UPLOAD_BOOST, R.string.ExinuUploadBoost, uploadSpeedBoost, "uploadSpeedBoost"))
        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramChatsMoreSection)))
        items.add(check(GgItem.HIDE_REACTIONS_PRIVATE, R.string.ExinuHideReactionsPrivate, hideReactionsInPrivateChats, "hideReactionsInPrivateChats"))
        items.add(check(GgItem.HIDE_REACTIONS_GROUPS, R.string.ExinuHideReactionsGroups, hideReactionsInGroups, "hideReactionsInGroups"))
        items.add(check(GgItem.HIDE_REACTIONS_CHANNELS, R.string.ExinuHideReactionsChannels, hideReactionsInChannels, "hideReactionsInChannels"))
        items.add(check(GgItem.HIDE_SEND_AS, R.string.ExinuHideSendAs, hideSendAsPeer, "hideSendAsPeer"))
        items.add(check(GgItem.HIDE_KEYBOARD_SCROLL, R.string.ExinuHideKeyboardOnScroll, hideKeyboardOnScroll, "hideKeyboardOnScroll"))
        items.add(check(GgItem.COMMA_MENTION, R.string.ExinuCommaAfterMention, addCommaAfterMention, "addCommaAfterMention"))
        items.add(check(GgItem.UNLIMITED_RECENT_STICKERS, R.string.ExinuUnlimitedRecentStickers, unlimitedRecentStickers, "unlimitedRecentStickers"))
        items.add(check(GgItem.DISABLE_GREETING_STICKER, R.string.ExinuDisableGreetingSticker, disableGreetingSticker, "disableGreetingSticker"))
        items.add(check(GgItem.HIDE_ARCHIVE_FOLDER, R.string.ExinuHideArchiveFolder, hideArchiveFolder, "hideArchiveFolder"))
        items.add(check(GgItem.ARCHIVE_ON_PULL, R.string.ExinuArchiveOnPull, archiveOnPull, "archiveOnPull"))
        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramMessagesMoreSection)))
        items.add(check(GgItem.REMOVE_MESSAGE_TAIL, R.string.ExinuRemoveMessageTail, ExInuConfig.bubbleTailStyle == ExInuConfig.TAIL_NONE, "removeMessageTail"))
        items.add(check(GgItem.REPLACE_EDITED_ICON, R.string.ExinuReplaceEditedIcon, replaceEditedWithIcon, "replaceEditedWithIcon"))
        items.add(check(GgItem.SHOW_ONLINE_STATUS, R.string.ExinuShowOnlineStatus, showOnlineStatus, "showOnlineStatus"))
        items.add(check(GgItem.SHOW_FORWARDS_COUNT, R.string.ExinuShowForwardsCount, showForwardsCount, "showForwardsCount"))
        items.add(check(GgItem.HIDE_SHARE_BUTTON, R.string.ExinuHideShareButton, hideShareButton, "hideShareButton"))
        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramInlineSection)))
        items.add(check(GgItem.INLINE_RESULTS, R.string.ExinuInlineResults, inlineResults, "inlineResults"))
        items.add(check(GgItem.INLINE_MATH, R.string.ExinuInlineMath, inlineMathResult, "inlineMathResult"))
        items.add(check(GgItem.INLINE_CURRENCY, R.string.ExinuInlineCurrency, inlineCurrencyRates, "inlineCurrencyRates"))
        items.add(check(GgItem.INLINE_UNITS, R.string.ExinuInlineUnits, inlineUnitConversion, "inlineUnitConversion"))
        items.add(check(GgItem.INLINE_TIMEZONES, R.string.ExinuInlineTimeZones, inlineTimeZones, "inlineTimeZones"))
    }

    private fun rebuild() {
        parentLayout.rebuildFragments(0)
    }

    private fun check(item: GgItem, titleRes: Int, checked: Boolean, alias: String): UItem =
        uCheck(item, getString(titleRes), checked, linkAlias = alias)

    private fun selector(item: GgItem, titleRes: Int, options: IntArray, index: Int, alias: String): UItem =
        uButton(item, getString(titleRes), value = label(options, index), linkAlias = alias)

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            GgItem.CHANNEL.ordinal + 1 -> {
                try {
                    parentActivity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/exinugram")))
                } catch (_: Throwable) {
                }
            }
            GgItem.GLASS_OUTLINE.ordinal + 1 -> showListDialog(item, optionTexts(GLASS_OUTLINE_OPTIONS), getString(R.string.ExinuGlassOutlineStyle), glassOutlineStyle.ordinal) { i ->
                glassOutlineStyle = GlassOutlineStyle.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.GLASS_MESSAGE_MENU.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { glassMessageMenu = it }
                rebuild()
            }
            GgItem.HEADER_BLUR.ordinal + 1 -> showListDialog(item, optionTexts(HEADER_BLUR_OPTIONS), getString(R.string.ExinuHeaderBlurStyle), headerBlurStyle.ordinal.coerceIn(0, 2)) { i ->
                headerBlurStyle = HeaderBlurStyle.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.NEW_CHAT_HEADER.ordinal + 1 -> toggleAndRebuild(item) { newChatHeaderStyle = it }
            GgItem.SINGLE_CORNER.ordinal + 1 -> toggleAndRebuild(item) { singleCornerRadius = it }
            GgItem.CENTER_TITLE.ordinal + 1 -> toggleAndRebuild(item) { centerTitle = it }
            GgItem.HIDE_STORIES.ordinal + 1 -> toggleAndRebuild(item) { hideStories = it }
            GgItem.HIDE_FAB.ordinal + 1 -> toggleAndRebuild(item) { hideFloatingButton = it }
            GgItem.HIDE_DIALOGS_SEARCH.ordinal + 1 -> toggleAndRebuild(item) { hideDialogsSearchBar = it }
            GgItem.HIDE_NAV_LABELS.ordinal + 1 -> toggleAndRebuild(item) { hideNavigationBarLabels = it }
            GgItem.TAB_ICONS.ordinal + 1 -> showListDialog(item, optionTexts(TAB_ICON_OPTIONS), getString(R.string.ExinuTabIcons), tabIcons.ordinal) { i ->
                tabIcons = TabIconsMode.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.TAB_COUNTER.ordinal + 1 -> showListDialog(item, optionTexts(TAB_COUNTER_OPTIONS), getString(R.string.ExinuTabCounterMode), tabCounterMode.ordinal) { i ->
                tabCounterMode = TabCounterMode.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.HIDE_ALL_CHATS.ordinal + 1 -> toggleAndRebuild(item) { hideAllChats = it }
            GgItem.NEW_FAB_STYLE.ordinal + 1 -> toggleAndRebuild(item) { newFabStyle = it }
            GgItem.NEW_NAV_STYLE.ordinal + 1 -> toggleAndRebuild(item) { newNavigationBarStyle = it }
            GgItem.DIVIDER_STYLE.ordinal + 1 -> showListDialog(item, optionTexts(DIVIDER_OPTIONS), getString(R.string.ExinuDividerStyle), dividerStyle.ordinal) { i ->
                dividerStyle = DividerStyle.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.SECTIONS_SEPARATED.ordinal + 1 -> toggleAndRebuild(item) { sectionsSeparatedHeaders = it }
            GgItem.NEW_LOADING_STYLE.ordinal + 1 -> toggleAndRebuild(item) { newLoadingStyle = it }
            GgItem.NEW_SLIDER_STYLE.ordinal + 1 -> toggleAndRebuild(item) { newSliderStyle = it }
            GgItem.NEW_SWITCH_STYLE.ordinal + 1 -> toggleAndRebuild(item) { newSwitchStyle = it }
            GgItem.SYSTEM_FONTS.ordinal + 1 -> toggleAndRebuild(item) { useSystemFonts = it }
            GgItem.GOOEY_AVATARS.ordinal + 1 -> toggleAndRebuild(item) { gooeyAvatarAnimation = it }
            GgItem.MINI_AVATARS.ordinal + 1 -> toggleAndRebuild(item) { senderMiniAvatars = it }
            GgItem.STICKER_TIME.ordinal + 1 -> showListDialog(item, optionTexts(STICKER_TIME_OPTIONS), getString(R.string.ExinuStickerTimeMode), stickerTimeMode.ordinal) { i ->
                stickerTimeMode = StickerTimeMode.entries[i.coerceIn(0, 2)]; rebuild()
            }
            GgItem.TAIL_STROKE.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.bubbleStroke = it }
                tailPreview?.invalidate()
                listView.adapter?.update(true)
            }
            GgItem.TAIL_STROKE_COLOR_IN.ordinal + 1 -> {
                val out = false
                if (getStrokeColor(out) == 0) {
                    showStrokeColorPicker(out)
                } else {
                    ItemOptions.makeOptions(this, view)
                        .setScrimViewBackground(listView.getClipBackground(view))
                        .add(R.drawable.msg_palette, getString(R.string.SelectColor)) { showStrokeColorPicker(out) }
                        .add(R.drawable.msg_reset, getString(R.string.Reset)) { setStrokeColor(out, 0) }
                        .setMinWidth(190)
                        .show()
                }
            }
            GgItem.TAIL_STROKE_COLOR_OUT.ordinal + 1 -> {
                val out = true
                if (getStrokeColor(out) == 0) {
                    showStrokeColorPicker(out)
                } else {
                    ItemOptions.makeOptions(this, view)
                        .setScrimViewBackground(listView.getClipBackground(view))
                        .add(R.drawable.msg_palette, getString(R.string.SelectColor)) { showStrokeColorPicker(out) }
                        .add(R.drawable.msg_reset, getString(R.string.Reset)) { setStrokeColor(out, 0) }
                        .setMinWidth(190)
                        .show()
                }
            }
            GgItem.TAIL_STROKE_RESET.ordinal + 1 -> {
                ExInuConfig.bubbleStrokeWidth = 4
                ExInuConfig.bubbleStrokeColorIn = 0
                ExInuConfig.bubbleStrokeColorOut = 0
                tailPreview?.invalidate()
                listView.adapter?.update(true)
            }
            GgItem.TAIL_CREDITS.ordinal + 1 -> {
                try {
                    parentActivity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/arsLan4k1390/Cherrygram")))
                } catch (_: Throwable) {
                }
            }
            GgItem.SMOOTH_SCROLL.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.smoothScroll = it }
            GgItem.PROFILE_ANIMATION.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosProfileAnimation = it }
            GgItem.MOTION_BLUR.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.motionBlur = it; ExInuMotionBlur.refresh() }
                listView.adapter?.update(true)
            }
            GgItem.TYPING_ANIMATION.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.typingAnimation = it }
            GgItem.SMART_TYPOGRAPHY.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.smartTypography = it }
            GgItem.DISABLE_NUM_ROUND.ordinal + 1 -> toggleAndRebuild(item) { disableNumberRounding = it }
            GgItem.TIME_SECONDS.ordinal + 1 -> toggleAndRebuild(item) { formatTimeWithSeconds = it }
            GgItem.RELATIVE_LAST_SEEN.ordinal + 1 -> toggleAndRebuild(item) { relativeLastSeen = it }
            GgItem.FILTER_ZALGO.ordinal + 1 -> toggleAndRebuild(item) { filterZalgo = it }
            GgItem.UPLOAD_BOOST.ordinal + 1 -> toggleAndRebuild(item) { uploadSpeedBoost = it }
            GgItem.HIDE_REACTIONS_PRIVATE.ordinal + 1 -> toggleAndRebuild(item) { hideReactionsInPrivateChats = it }
            GgItem.HIDE_REACTIONS_GROUPS.ordinal + 1 -> toggleAndRebuild(item) { hideReactionsInGroups = it }
            GgItem.HIDE_REACTIONS_CHANNELS.ordinal + 1 -> toggleAndRebuild(item) { hideReactionsInChannels = it }
            GgItem.HIDE_SEND_AS.ordinal + 1 -> toggleAndRebuild(item) { hideSendAsPeer = it }
            GgItem.HIDE_KEYBOARD_SCROLL.ordinal + 1 -> toggleAndRebuild(item) { hideKeyboardOnScroll = it }
            GgItem.COMMA_MENTION.ordinal + 1 -> toggleAndRebuild(item) { addCommaAfterMention = it }
            GgItem.UNLIMITED_RECENT_STICKERS.ordinal + 1 -> toggleAndRebuild(item) { unlimitedRecentStickers = it }
            GgItem.DISABLE_GREETING_STICKER.ordinal + 1 -> toggleAndRebuild(item) { disableGreetingSticker = it }
            GgItem.HIDE_ARCHIVE_FOLDER.ordinal + 1 -> toggleAndRebuild(item) { hideArchiveFolder = it }
            GgItem.ARCHIVE_ON_PULL.ordinal + 1 -> toggleAndRebuild(item) { archiveOnPull = it }
            GgItem.REMOVE_MESSAGE_TAIL.ordinal + 1 -> {
                toggleAndRebuild(item) { enabled ->
                    removeMessageTail = enabled
                    if (enabled) {
                        ExInuConfig.bubbleTailStyle = ExInuConfig.TAIL_NONE
                    } else if (ExInuConfig.bubbleTailStyle == ExInuConfig.TAIL_NONE) {
                        ExInuConfig.bubbleTailStyle = ExInuConfig.TAIL_TELEGRAM
                    }
                }
                tailPreview?.invalidate()
            }
            GgItem.REPLACE_EDITED_ICON.ordinal + 1 -> toggleAndRebuild(item) { replaceEditedWithIcon = it }
            GgItem.SHOW_ONLINE_STATUS.ordinal + 1 -> toggleAndRebuild(item) { showOnlineStatus = it }
            GgItem.SHOW_FORWARDS_COUNT.ordinal + 1 -> toggleAndRebuild(item) { showForwardsCount = it }
            GgItem.HIDE_SHARE_BUTTON.ordinal + 1 -> toggleAndRebuild(item) { hideShareButton = it }
            GgItem.INLINE_RESULTS.ordinal + 1 -> toggleAndRebuild(item) { inlineResults = it }
            GgItem.INLINE_MATH.ordinal + 1 -> toggleAndRebuild(item) { inlineMathResult = it }
            GgItem.INLINE_CURRENCY.ordinal + 1 -> toggleAndRebuild(item) { inlineCurrencyRates = it }
            GgItem.INLINE_UNITS.ordinal + 1 -> toggleAndRebuild(item) { inlineUnitConversion = it }
            GgItem.INLINE_TIMEZONES.ordinal + 1 -> toggleAndRebuild(item) { inlineTimeZones = it }
        }
    }

    private fun toggleAndRebuild(item: UItem, setter: (Boolean) -> Unit) {
        toggleBooleanSettingAndRefresh(item, setter)
        rebuild()
    }

    override fun onFragmentDestroy() {
        tailAnimator?.cancel()
        tailAnimator = null
        super.onFragmentDestroy()
    }

    private fun animateTail(fromStyle: Int) {
        tailAnimator?.cancel()
        tailPreview?.setTailMorph(fromStyle, 0f)
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 350
        animator.interpolator = CubicBezierInterpolator.EASE_OUT_QUINT
        animator.addUpdateListener { animation ->
            tailPreview?.setTailMorph(fromStyle, animation.animatedValue as Float)
        }
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                tailPreview?.setTailMorph(fromStyle, 1f)
            }
        })
        tailAnimator = animator
        animator.start()
    }

    private fun isStrokeDefault(): Boolean =
        ExInuConfig.bubbleStrokeWidth == 4 && ExInuConfig.bubbleStrokeColorIn == 0 && ExInuConfig.bubbleStrokeColorOut == 0

    private fun getStrokeColor(out: Boolean): Int =
        if (out) ExInuConfig.bubbleStrokeColorOut else ExInuConfig.bubbleStrokeColorIn

    private fun setStrokeColor(out: Boolean, color: Int) {
        if (out) ExInuConfig.bubbleStrokeColorOut = color else ExInuConfig.bubbleStrokeColorIn = color
        tailPreview?.invalidate()
        listView.adapter?.update(true)
    }

    private fun getStrokeColorValue(out: Boolean): String {
        val color = getStrokeColor(out)
        return if (color == 0) getString(R.string.QualityAuto) else String.format("#%08X", color)
    }

    private fun showStrokeColorPicker(out: Boolean) {
        val color = getStrokeColor(out)
        val initialColor = if (color != 0) color else getThemedColor(
            if (out) Theme.key_chat_outBubble else Theme.key_chat_inBubble
        )
        ColorPickerBottomSheet(context, resourceProvider)
            .setColor(initialColor)
            .setColorListener { newColor ->
                if (newColor != initialColor) {
                    setStrokeColor(out, newColor)
                }
            }
            .setPipetteDelegate(object : ColorPickerBottomSheet.PipetteDelegate {
                override fun onStartColorPipette() {}
                override fun onStopColorPipette() {}
                override fun getContainerView(): ViewGroup? = null
                override fun getSnapshotDrawingView(): View? = null
                override fun onDrawImageOverCanvas(bitmap: Bitmap, canvas: Canvas) {}
                override fun isPipetteVisible(): Boolean = false
                override fun isPipetteAvailable(): Boolean = false
                override fun onColorSelected(color: Int) {}
            })
            .show()
    }

    private inner class TailPreviewView(context: Context) : View(context) {
        private val inText = MessageDrawable(MessageDrawable.TYPE_TEXT, false, false, resourceProvider)
        private val outText = MessageDrawable(MessageDrawable.TYPE_TEXT, true, false, resourceProvider)
        private val inMedia = MessageDrawable(MessageDrawable.TYPE_MEDIA, false, false, resourceProvider)
        private val outMedia = MessageDrawable(MessageDrawable.TYPE_MEDIA, true, false, resourceProvider)
        private val mediaPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = AndroidUtilities.dp(15f).toFloat()
            textAlign = Paint.Align.LEFT
        }

        init {
            setWillNotDraw(false)
            inText.setPreviewDrawable(true)
            outText.setPreviewDrawable(true)
            inMedia.setPreviewDrawable(true)
            outMedia.setPreviewDrawable(true)
        }

        fun setTailMorph(fromStyle: Int, progress: Float) {
            inText.cgSetTailMorph(fromStyle, progress)
            outText.cgSetTailMorph(fromStyle, progress)
            inMedia.cgSetTailMorph(fromStyle, progress)
            outMedia.cgSetTailMorph(fromStyle, progress)
            invalidate()
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), AndroidUtilities.dp(190f))
        }

        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(Theme.getColor(Theme.key_windowBackgroundWhite, resourceProvider))
            val w = width.toFloat()
            val margin = AndroidUtilities.dp(18f).toFloat()
            val gap = AndroidUtilities.dp(14f).toFloat()
            val bubbleW = ((w - margin * 2 - gap) / 2f).coerceAtLeast(AndroidUtilities.dp(110f).toFloat())
            val bubbleH = AndroidUtilities.dp(48f).toFloat()
            val top1 = AndroidUtilities.dp(16f).toFloat()
            val top2 = top1 + bubbleH + AndroidUtilities.dp(22f)
            val col2 = margin + bubbleW + gap
            val fm = textPaint.fontMetrics

            drawBubble(canvas, inText, margin, top1, margin + bubbleW, top1 + bubbleH, false)
            textPaint.color = Theme.getColor(Theme.key_chat_messageTextIn, resourceProvider)
            drawCenteredText(canvas, getString(R.string.ExinuTailSampleIn), margin, margin + bubbleW, top1, bubbleH, fm)

            drawBubble(canvas, inMedia, col2, top1, col2 + bubbleW, top1 + bubbleH, true)

            drawBubble(canvas, outMedia, margin, top2, margin + bubbleW, top2 + bubbleH, true)

            drawBubble(canvas, outText, col2, top2, col2 + bubbleW, top2 + bubbleH, false)
            textPaint.color = Theme.getColor(Theme.key_chat_messageTextOut, resourceProvider)
            drawCenteredText(canvas, getString(R.string.ExinuTailSampleOut), col2, col2 + bubbleW, top2, bubbleH, fm)
        }

        private fun drawBubble(canvas: Canvas, drawable: MessageDrawable, left: Float, top: Float, right: Float, bottom: Float, media: Boolean) {
            val l = left.toInt()
            val t = top.toInt()
            val r = right.toInt()
            val b = bottom.toInt()
            drawable.setTop(t, r - l, b - t, false, false)
            drawable.setBounds(l, t, r, b)
            drawable.draw(canvas)
            if (media) {
                val radius = AndroidUtilities.dp(8f).toFloat()
                val insetX = AndroidUtilities.dp(12f).toFloat()
                val insetY = AndroidUtilities.dp(9f).toFloat()
                mediaPaint.color = if (drawable === outMedia) 0x2EFFFFFF else 0x22000000
                canvas.drawRoundRect(left + insetX, top + insetY, right - insetX, bottom - insetY, radius, radius, mediaPaint)
                mediaPaint.color = if (drawable === outMedia) 0x4DFFFFFF else 0x33000000
                canvas.drawCircle(right - insetX - AndroidUtilities.dp(12f), top + insetY + AndroidUtilities.dp(10f), AndroidUtilities.dp(4f).toFloat(), mediaPaint)
            }
        }

        private fun drawCenteredText(canvas: Canvas, text: String, left: Float, right: Float, top: Float, height: Float, fm: Paint.FontMetrics) {
            canvas.drawText(text, left + AndroidUtilities.dp(14f), top + height / 2f - (fm.ascent + fm.descent) / 2f, textPaint)
        }
    }

    companion object {
        private val GLASS_OUTLINE_OPTIONS = intArrayOf(
            R.string.ExinuGlassOutlineGlare, R.string.ExinuGlassOutlineSolid, R.string.ExinuGlassOutlineHidden
        )
        private val HEADER_BLUR_OPTIONS = intArrayOf(
            R.string.ExinuHeaderBlurDefault, R.string.ExinuHeaderBlurProgressive, R.string.ExinuHeaderBlurFade
        )
        private val TAB_ICON_OPTIONS = intArrayOf(
            R.string.ExinuTabIconsAndTitles, R.string.ExinuTabTitlesOnly, R.string.ExinuTabIconsOnly
        )
        private val TAB_COUNTER_OPTIONS = intArrayOf(R.string.ExinuTabCounterAll, R.string.ExinuTabCounterUnmuted, R.string.ExinuTabCounterHidden)
        private val DIVIDER_OPTIONS = intArrayOf(R.string.ExinuDividerHidden, R.string.ExinuDividerLine, R.string.ExinuDividerSegments)
        private val STICKER_TIME_OPTIONS = intArrayOf(
            R.string.ExinuStickerTimeDefault, R.string.ExinuStickerTimeSide, R.string.ExinuStickerTimeHidden
        )
    }
}
