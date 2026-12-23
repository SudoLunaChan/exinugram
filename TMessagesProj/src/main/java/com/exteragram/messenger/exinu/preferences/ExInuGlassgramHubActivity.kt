/*
 * ExInuGram: Glassgram-inspired appearance, chat-list and message settings.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.exteragram.messenger.*
import com.exteragram.messenger.GlassOutlineStyle
import com.exteragram.messenger.HeaderBlurStyle
import com.exteragram.messenger.StickerTimeMode
import com.exteragram.messenger.TabIconsMode
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuMotionBlur
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.MessageDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuGlassgramHubActivity : ExInuHubActivity() {

    private enum class GgItem {
        GLASS_OUTLINE,
        GLASS_MESSAGE_MENU,
        HEADER_BLUR,
        NEW_CHAT_HEADER,
        CENTER_TITLE,
        HIDE_STORIES,
        HIDE_FAB,
        HIDE_DIALOGS_SEARCH,
        HIDE_NAV_LABELS,
        TAB_ICONS,
        NEW_FAB_STYLE,
        MINI_AVATARS,
        STICKER_TIME,
        IOS_TAILS,
        SMOOTH_SCROLL,
        PROFILE_ANIMATION,
        MOTION_BLUR,
        MOTION_BLUR_LEVEL,
        TYPING_ANIMATION,
        SMART_TYPOGRAPHY
    }

    private var tailPreview: TailPreviewView? = null

    override fun getTitle(): String = getString(R.string.ExinuHubGlassgram)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_3, R.string.ExinuBannerGlassgramTitle, R.string.ExinuBannerGlassgramSubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramGlassSection)))
        items.add(
            selector(
                GgItem.GLASS_OUTLINE, R.string.ExinuGlassOutlineStyle,
                GLASS_OUTLINE_OPTIONS, glassOutlineStyle.ordinal, "glassOutlineStyle"
            )
        )
        items.add(
            uCheck(
                GgItem.GLASS_MESSAGE_MENU, getString(R.string.ExinuGlassMessageMenu),
                glassMessageMenu, getString(R.string.ExinuGlassMessageMenuInfo),
                linkAlias = "glassMessageMenu"
            )
        )
        items.add(
            selector(
                GgItem.HEADER_BLUR, R.string.ExinuHeaderBlurStyle,
                HEADER_BLUR_OPTIONS, headerBlurStyle.ordinal.coerceIn(0, 2), "headerBlurStyle"
            )
        )
        items.add(check(GgItem.NEW_CHAT_HEADER, R.string.ExinuNewChatHeaderStyle, newChatHeaderStyle, "newChatHeaderStyle"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramChatsSection)))
        items.add(check(GgItem.CENTER_TITLE, R.string.ExinuCenterTitle, centerTitle, "centerTitle"))
        items.add(check(GgItem.HIDE_STORIES, R.string.ExinuHideStories, hideStories, "hideStories"))
        items.add(check(GgItem.HIDE_FAB, R.string.ExinuHideFloatingButton, hideFloatingButton, "hideFloatingButton"))
        items.add(check(GgItem.HIDE_DIALOGS_SEARCH, R.string.ExinuHideDialogsSearchBar, hideDialogsSearchBar, "hideDialogsSearchBar"))
        items.add(check(GgItem.HIDE_NAV_LABELS, R.string.ExinuHideNavBarLabels, hideNavigationBarLabels, "hideNavigationBarLabels"))
        items.add(selector(GgItem.TAB_ICONS, R.string.ExinuTabIcons, TAB_ICON_OPTIONS, tabIcons.ordinal, "tabIcons"))
        items.add(check(GgItem.NEW_FAB_STYLE, R.string.NewFabStyle, newFabStyle, "newFabStyle"))

        items.add(UItem.asHeader(getString(R.string.ExinuGlassgramMessagesSection)))
        items.add(check(GgItem.MINI_AVATARS, R.string.ExinuSenderMiniAvatars, senderMiniAvatars, "senderMiniAvatars"))
        items.add(selector(GgItem.STICKER_TIME, R.string.ExinuStickerTimeMode, STICKER_TIME_OPTIONS, stickerTimeMode.ordinal, "stickerTimeMode"))
        items.add(
            uCheck(
                GgItem.IOS_TAILS, getString(R.string.ExinuIosTails),
                ExInuConfig.iosMessageTails, getString(R.string.ExinuIosTailsInfo),
                linkAlias = "exinuIosTails"
            )
        )
        val preview = tailPreview ?: TailPreviewView(context).also { tailPreview = it }
        preview.invalidate()
        items.add(UItem.asCustom(1201, preview))
        items.add(UItem.asShadow(getString(R.string.ExinuIosTailsPreviewInfo)))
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
    }

    private fun check(item: GgItem, titleRes: Int, checked: Boolean, alias: String): UItem =
        uCheck(item, getString(titleRes), checked, linkAlias = alias)

    private fun selector(item: GgItem, titleRes: Int, options: IntArray, index: Int, alias: String): UItem =
        uButton(item, getString(titleRes), value = label(options, index), linkAlias = alias)

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            GgItem.GLASS_OUTLINE.ordinal + 1 -> showListDialog(item, optionTexts(GLASS_OUTLINE_OPTIONS), getString(R.string.ExinuGlassOutlineStyle), glassOutlineStyle.ordinal) { i ->
                glassOutlineStyle = GlassOutlineStyle.entries[i.coerceIn(0, 2)]
                parentLayout.rebuildFragments(0)
            }
            GgItem.GLASS_MESSAGE_MENU.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { glassMessageMenu = it }
            GgItem.HEADER_BLUR.ordinal + 1 -> showListDialog(item, optionTexts(HEADER_BLUR_OPTIONS), getString(R.string.ExinuHeaderBlurStyle), headerBlurStyle.ordinal.coerceIn(0, 2)) { i ->
                headerBlurStyle = HeaderBlurStyle.entries[i.coerceIn(0, 2)]
                parentLayout.rebuildFragments(0)
            }
            GgItem.NEW_CHAT_HEADER.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { newChatHeaderStyle = it }
            GgItem.CENTER_TITLE.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { centerTitle = it }
            GgItem.HIDE_STORIES.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { hideStories = it }
            GgItem.HIDE_FAB.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { hideFloatingButton = it }
            GgItem.HIDE_DIALOGS_SEARCH.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { hideDialogsSearchBar = it }
            GgItem.HIDE_NAV_LABELS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { hideNavigationBarLabels = it }
            GgItem.TAB_ICONS.ordinal + 1 -> showListDialog(item, optionTexts(TAB_ICON_OPTIONS), getString(R.string.ExinuTabIcons), tabIcons.ordinal) { i ->
                tabIcons = TabIconsMode.entries[i.coerceIn(0, 2)]
                showRestartBulletin()
            }
            GgItem.NEW_FAB_STYLE.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { newFabStyle = it }
            GgItem.MINI_AVATARS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { senderMiniAvatars = it }
            GgItem.STICKER_TIME.ordinal + 1 -> showListDialog(item, optionTexts(STICKER_TIME_OPTIONS), getString(R.string.ExinuStickerTimeMode), stickerTimeMode.ordinal) { i ->
                stickerTimeMode = StickerTimeMode.entries[i.coerceIn(0, 2)]
                parentLayout.rebuildFragments(0)
            }
            GgItem.IOS_TAILS.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosMessageTails = it }
                tailPreview?.invalidate()
            }
            GgItem.SMOOTH_SCROLL.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.smoothScroll = it }
            GgItem.PROFILE_ANIMATION.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosProfileAnimation = it }
            GgItem.MOTION_BLUR.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.motionBlur = it; ExInuMotionBlur.refresh() }
                listView.adapter?.update(true)
            }
            GgItem.TYPING_ANIMATION.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.typingAnimation = it }
            GgItem.SMART_TYPOGRAPHY.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.smartTypography = it }
        }
    }

    private inner class TailPreviewView(context: Context) : View(context) {
        private val incoming = MessageDrawable(MessageDrawable.TYPE_TEXT, false, false, resourceProvider)
        private val outgoing = MessageDrawable(MessageDrawable.TYPE_TEXT, true, false, resourceProvider)
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = AndroidUtilities.dp(15f).toFloat() }

        init {
            incoming.overrideColor = 0
            outgoing.overrideColor = 0
            setWillNotDraw(false)
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), AndroidUtilities.dp(130f))
        }

        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(Theme.getColor(Theme.key_windowBackgroundWhite, resourceProvider))
            val enabled = ExInuConfig.iosMessageTails
            incoming.previewIosTail = enabled
            outgoing.previewIosTail = enabled
            val w = width.toFloat()
            val h = height.toFloat()
            val margin = AndroidUtilities.dp(28f).toFloat()
            val bubbleW = minOf(w - margin * 2, AndroidUtilities.dp(190f).toFloat())
            val bubbleH = AndroidUtilities.dp(46f).toFloat()
            val fm = textPaint.fontMetrics

            val inTop = AndroidUtilities.dp(14f).toFloat()
            inboundRect(incoming, margin, inTop, margin + bubbleW, inTop + bubbleH)
            fillPaint.color = Theme.getColor(Theme.key_chat_inBubble, resourceProvider)
            incoming.draw(canvas, fillPaint)
            textPaint.color = Theme.getColor(Theme.key_chat_messageTextIn, resourceProvider)
            canvas.drawText(getString(R.string.ExinuTailSampleIn), margin + AndroidUtilities.dp(16f), inTop + bubbleH / 2f - (fm.ascent + fm.descent) / 2f, textPaint)

            val outTop = h - bubbleH - AndroidUtilities.dp(14f)
            val outRight = w - margin
            inboundRect(outgoing, outRight - bubbleW, outTop, outRight, outTop + bubbleH)
            fillPaint.color = Theme.getColor(Theme.key_chat_outBubble, resourceProvider)
            outgoing.draw(canvas, fillPaint)
            textPaint.color = Theme.getColor(Theme.key_chat_messageTextOut, resourceProvider)
            canvas.drawText(getString(R.string.ExinuTailSampleOut), outRight - bubbleW + AndroidUtilities.dp(16f), outTop + bubbleH / 2f - (fm.ascent + fm.descent) / 2f, textPaint)
        }

        private fun inboundRect(drawable: MessageDrawable, left: Float, top: Float, right: Float, bottom: Float) {
            drawable.setBounds(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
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
        private val STICKER_TIME_OPTIONS = intArrayOf(
            R.string.ExinuStickerTimeDefault, R.string.ExinuStickerTimeSide, R.string.ExinuStickerTimeHidden
        )
    }
}
