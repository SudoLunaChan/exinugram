/*
 * ExInuGram: dedicated fork settings menu (appearance, motion, typing,
 * disappearing media and screenshot control) with inline previews.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.view.WindowManager
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuMotionBlur
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.ui.ActionBar.MessageDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuPreferencesActivity : BasePreferencesActivity() {

    private enum class ExInuItem {
        PASSCODE_SECURITY,
        MOTION_BLUR,
        MOTION_BLUR_LEVEL,
        IOS_TAILS,
        TAIL_PREVIEW,
        SMOOTH_SCROLL,
        IOS_PROFILE_ANIMATION,
        TYPING_ANIMATION,
        SMART_TYPOGRAPHY,
        SAVE_DISAPPEARING,
        ALLOW_SCREENSHOTS;
    }

    private var tailPreview: TailPreviewView? = null

    override fun getTitle(): String = getString(R.string.ExinuSettingsTitle)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val ctx = parentActivity ?: return
        val preview = tailPreview ?: TailPreviewView(ctx).also { tailPreview = it }

        items.add(UItem.asHeader(getString(R.string.ExinuSecuritySection)))
        items.add(
            uButton(
                ExInuItem.PASSCODE_SECURITY,
                getString(R.string.ExinuPasscode),
                R.drawable.msg_permissions,
                linkAlias = "exinuPasscode"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuAppearanceSection)))
        items.add(
            uCheck(
                ExInuItem.MOTION_BLUR,
                getString(R.string.ExinuMotionBlur),
                ExInuConfig.motionBlur,
                getString(R.string.ExinuMotionBlurInfo),
                linkAlias = "exinuMotionBlur",
                icon = R.drawable.msg_blur_linear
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
                    ExInuItem.MOTION_BLUR_LEVEL.ordinal + 1,
                    arrayOf(
                        getString(R.string.ExinuBlurLow),
                        getString(R.string.ExinuBlurMedium),
                        getString(R.string.ExinuBlurHigh)
                    ),
                    level
                ) { index ->
                    ExInuConfig.motionBlurIntensity = levels[index]
                    ExInuMotionBlur.refresh()
                }.setLinkAlias("exinuMotionBlurLevel", this)
            )
        }
        items.add(
            uCheck(
                ExInuItem.IOS_TAILS,
                getString(R.string.ExinuIosTails),
                ExInuConfig.iosMessageTails,
                getString(R.string.ExinuIosTailsInfo),
                linkAlias = "exinuIosTails",
                icon = R.drawable.msg_copy
            )
        )
        preview.invalidate()
        items.add(UItem.asCustom(ExInuItem.TAIL_PREVIEW.ordinal + 1, preview))
        items.add(UItem.asShadow(getString(R.string.ExinuIosTailsPreviewInfo)))
        items.add(
            uCheck(
                ExInuItem.SMOOTH_SCROLL,
                getString(R.string.ExinuSmoothScroll),
                ExInuConfig.smoothScroll,
                getString(R.string.ExinuSmoothScrollInfo),
                linkAlias = "exinuSmoothScroll",
                icon = R.drawable.msg_go_down
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_PROFILE_ANIMATION,
                getString(R.string.ExinuIosProfileAnimation),
                ExInuConfig.iosProfileAnimation,
                getString(R.string.ExinuIosProfileAnimationInfo),
                linkAlias = "exinuIosProfileAnimation",
                icon = R.drawable.msg_contact
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuInputSection)))
        items.add(
            uCheck(
                ExInuItem.TYPING_ANIMATION,
                getString(R.string.ExinuTypingAnimation),
                ExInuConfig.typingAnimation,
                getString(R.string.ExinuTypingAnimationInfo),
                linkAlias = "exinuTypingAnimation",
                icon = R.drawable.msg_speed
            )
        )
        items.add(
            uCheck(
                ExInuItem.SMART_TYPOGRAPHY,
                getString(R.string.ExinuSmartTypography),
                ExInuConfig.smartTypography,
                getString(R.string.ExinuSmartTypographyInfo),
                linkAlias = "exinuSmartTypography",
                icon = R.drawable.msg_translate
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuMediaPrivacySection)))
        items.add(
            uCheck(
                ExInuItem.SAVE_DISAPPEARING,
                getString(R.string.ExinuSaveDisappearing),
                ExInuConfig.saveDisappearingMedia,
                getString(R.string.ExinuSaveDisappearingInfo),
                linkAlias = "exinuSaveDisappearing",
                icon = R.drawable.msg_autodelete
            )
        )
        items.add(
            uCheck(
                ExInuItem.ALLOW_SCREENSHOTS,
                getString(R.string.ExinuAllowScreenshots),
                ExInuConfig.allowScreenshots,
                getString(R.string.ExinuAllowScreenshotsInfo),
                linkAlias = "exinuAllowScreenshots",
                icon = R.drawable.msg_filled_unlockedrecord
            )
        )
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            ExInuItem.PASSCODE_SECURITY.ordinal + 1 -> presentFragment(PasscodeSettingsActivity())
            ExInuItem.MOTION_BLUR.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) {
                    ExInuConfig.motionBlur = it
                    ExInuMotionBlur.refresh()
                }
                listView.adapter?.update(true)
            }
            ExInuItem.IOS_TAILS.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosMessageTails = it }
                tailPreview?.invalidate()
                listView.adapter?.update(true)
            }
            ExInuItem.SMOOTH_SCROLL.ordinal + 1 ->
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.smoothScroll = it }
            ExInuItem.IOS_PROFILE_ANIMATION.ordinal + 1 ->
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosProfileAnimation = it }
            ExInuItem.TYPING_ANIMATION.ordinal + 1 ->
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.typingAnimation = it }
            ExInuItem.SMART_TYPOGRAPHY.ordinal + 1 ->
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.smartTypography = it }
            ExInuItem.SAVE_DISAPPEARING.ordinal + 1 ->
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.saveDisappearingMedia = it }
            ExInuItem.ALLOW_SCREENSHOTS.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.allowScreenshots = it }
                if (ExInuConfig.allowScreenshots) {
                    parentActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else if (SharedConfig.passcodeHash.isNotEmpty() && !SharedConfig.allowScreenCapture) {
                    parentActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }
    }

    private inner class TailPreviewView(context: Context) : View(context) {
        private val incoming = MessageDrawable(MessageDrawable.TYPE_TEXT, false, false, resourceProvider)
        private val outgoing = MessageDrawable(MessageDrawable.TYPE_TEXT, true, false, resourceProvider)
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = AndroidUtilities.dp(15f).toFloat()
        }

        init {
            incoming.overrideColor = 0
            outgoing.overrideColor = 0
            setWillNotDraw(false)
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(
                MeasureSpec.getSize(widthMeasureSpec),
                AndroidUtilities.dp(130f)
            )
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
            val baselineIn = inTop + bubbleH / 2f - (fm.ascent + fm.descent) / 2f
            canvas.drawText(getString(R.string.ExinuTailSampleIn), margin + AndroidUtilities.dp(16f), baselineIn, textPaint)

            val outTop = h - bubbleH - AndroidUtilities.dp(14f)
            val outRight = w - margin
            inboundRect(outgoing, outRight - bubbleW, outTop, outRight, outTop + bubbleH)
            fillPaint.color = Theme.getColor(Theme.key_chat_outBubble, resourceProvider)
            outgoing.draw(canvas, fillPaint)
            textPaint.color = Theme.getColor(Theme.key_chat_messageTextOut, resourceProvider)
            val baselineOut = outTop + bubbleH / 2f - (fm.ascent + fm.descent) / 2f
            canvas.drawText(getString(R.string.ExinuTailSampleOut), outRight - bubbleW + AndroidUtilities.dp(16f), baselineOut, textPaint)
        }

        private fun inboundRect(drawable: MessageDrawable, left: Float, top: Float, right: Float, bottom: Float) {
            drawable.setBounds(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
        }
    }
}
