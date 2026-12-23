/*
 * ExInuGram: dedicated fork settings menu (appearance, motion, typing,
 * disappearing media, iOS Experience and screenshot control) with inline previews.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuIosEngine
import com.exteragram.messenger.exinu.ExInuMotionBlur
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.MessageDrawable
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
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
        ALLOW_SCREENSHOTS,
        IOS_CAPSULE,
        IOS_PROFILE_FADE,
        IOS_UNREAD_BADGE,
        IOS_SEARCH_BAR,
        IOS_SELECTION,
        IOS_FADE,
        IOS_HIDE_GIFT,
        IOS_DIALOGS_BUTTONS,
        IOS_DIALOGS_HEADER,
        IOS_DIALOGS_SELECTION,
        IOS_TAB_LENS,
        IOS_PRESS,
        IOS_PROFILE_OPEN,
        IOS_CHAT_ENTER,
        IOS_BOT_GLASS,
        IOS_LIQUID_GLASS,
        IOS_GLASS_PRESET,
        IOS_GLASS_REFRACT,
        IOS_GLASS_OPTICS,
        IOS_GLASS_TINT,
        IOS_GLASS_BLUR,
        IOS_GLASS_VIBRANCE,
        IOS_GLASS_RIM,
        IOS_GLASS_LIGHT,
        IOS_GLASS_FRINGE,
        IOS_GLASS_GLARE,
        IOS_PERF_QUALITY,
        IOS_RESET_ALL,
        IOS_ADV_SCROLLING,
        IOS_ADV_ADAPTIVE,
        IOS_ADV_BUBBLE_GLASS,
        IOS_ADV_MARGIN,
        IOS_ADV_X_IDX,
        IOS_ADV_Y_IDX,
        IOS_ADV_PAD_IDX,
        IOS_ADV_LIQUID_IDX,
        IOS_LOG_VIEW,
        IOS_LOG_COPY,
        IOS_LOG_CLEAR;
    }

    private var tailPreview: TailPreviewView? = null
    private val liveHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var liveGlassKey: String? = null
    private var presetDirty = false

    private val liveEndRunnable = Runnable {
        val key = liveGlassKey
        liveGlassKey = null
        if (key != null) {
            ExInuIosEngine.liveEnd()
        } else {
            ExInuIosEngine.refresh()
        }
        if (presetDirty) {
            presetDirty = false
            listView.adapter?.update(true)
        }
    }

    override fun getTitle(): String = getString(R.string.ExinuSettingsTitle)

    override fun onPause() {
        super.onPause()
        liveHandler.removeCallbacks(liveEndRunnable)
        if (liveGlassKey != null) {
            liveGlassKey = null
            ExInuIosEngine.liveEnd()
        }
    }

    private fun scheduleLiveEnd(delayMs: Long) {
        liveHandler.removeCallbacks(liveEndRunnable)
        liveHandler.postDelayed(liveEndRunnable, delayMs)
    }

    private fun onGlassSlider(key: String, value: Int) {
        ExInuConfig.iosGlassPreset = 0
        presetDirty = true
        liveGlassKey = key
        ExInuIosEngine.live(key, value)
        scheduleLiveEnd(180)
    }

    private fun onPlainSlider() {
        liveGlassKey = null
        scheduleLiveEnd(180)
    }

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

        // ----- iOS Experience (native port of iOSExp.plugin) -----
        items.add(UItem.asHeader(getString(R.string.ExinuIosSection)))
        items.add(
            uCheck(
                ExInuItem.IOS_CAPSULE,
                getString(R.string.ExinuIosCapsule),
                ExInuConfig.iosHeaderCapsule,
                getString(R.string.ExinuIosCapsuleInfo),
                linkAlias = "exinuIosCapsule"
            )
        )
        if (ExInuConfig.iosHeaderCapsule) {
            items.add(
                uCheck(
                    ExInuItem.IOS_PROFILE_FADE,
                    getString(R.string.ExinuIosProfileFade),
                    ExInuConfig.iosBubbleProfileFade,
                    linkAlias = "exinuIosProfileFade"
                )
            )
            items.add(
                uCheck(
                    ExInuItem.IOS_UNREAD_BADGE,
                    getString(R.string.ExinuIosUnreadBadge),
                    ExInuConfig.iosUnreadBadge,
                    linkAlias = "exinuIosUnreadBadge"
                )
            )
        }
        items.add(
            uCheck(
                ExInuItem.IOS_SEARCH_BAR,
                getString(R.string.ExinuIosSearchBar),
                ExInuConfig.iosSearchBar,
                linkAlias = "exinuIosSearchBar"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_SELECTION,
                getString(R.string.ExinuIosSelection),
                ExInuConfig.iosSelection,
                linkAlias = "exinuIosSelection"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_FADE,
                getString(R.string.ExinuIosFade),
                ExInuConfig.iosFade,
                linkAlias = "exinuIosFade"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_HIDE_GIFT,
                getString(R.string.ExinuIosHideGift),
                ExInuConfig.iosHideGift,
                linkAlias = "exinuIosHideGift"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_DIALOGS_BUTTONS,
                getString(R.string.ExinuIosDialogsButtons),
                ExInuConfig.iosDialogsButtons,
                linkAlias = "exinuIosDialogsButtons"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_DIALOGS_HEADER,
                getString(R.string.ExinuIosDialogsHeader),
                ExInuConfig.iosDialogsHeader,
                linkAlias = "exinuIosDialogsHeader"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_DIALOGS_SELECTION,
                getString(R.string.ExinuIosDialogsSelection),
                ExInuConfig.iosDialogsSelection,
                linkAlias = "exinuIosDialogsSelection"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_TAB_LENS,
                getString(R.string.ExinuIosTabLens),
                ExInuConfig.iosTabLens,
                linkAlias = "exinuIosTabLens"
            )
        )
        if (ExInuIosEngine.active) {
            ExInuIosEngine.preview(ctx, true)?.let { preview ->
                items.add(UItem.asCustom(PREVIEW_LIST_ID, preview))
            }
        }
        items.add(
            uCheck(
                ExInuItem.IOS_PRESS,
                getString(R.string.ExinuIosPress),
                ExInuConfig.iosPress,
                linkAlias = "exinuIosPress"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_PROFILE_OPEN,
                getString(R.string.ExinuIosProfileOpen),
                ExInuConfig.iosProfileOpen,
                linkAlias = "exinuIosProfileOpen"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_CHAT_ENTER,
                getString(R.string.ExinuIosChatEnter),
                ExInuConfig.iosChatEnter,
                linkAlias = "exinuIosChatEnter"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_BOT_GLASS,
                getString(R.string.ExinuIosBotGlass),
                ExInuConfig.iosBotGlass,
                linkAlias = "exinuIosBotGlass"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_LIQUID_GLASS,
                getString(R.string.ExinuIosLiquidGlass),
                ExInuConfig.iosLiquidGlass,
                getString(R.string.ExinuIosLiquidGlassInfo),
                linkAlias = "exinuIosLiquidGlass"
            )
        )
        if (ExInuConfig.iosLiquidGlass) {
            items.add(
                uButton(
                    ExInuItem.IOS_GLASS_PRESET,
                    getString(R.string.ExinuIosGlassPreset),
                    value = label(PRESET_OPTIONS, ExInuConfig.iosGlassPreset),
                    linkAlias = "exinuIosGlassPreset"
                )
            )
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_REFRACT, R.string.ExinuIosGlassRefract, 40, 180, 5, ExInuConfig.iosGlassRefract) { v ->
                ExInuConfig.iosGlassRefract = v
                onGlassSlider("glass_refract", v)
            })
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_OPTICS, R.string.ExinuIosGlassOptics, 0, 150, 5, ExInuConfig.iosGlassOptics) { v ->
                ExInuConfig.iosGlassOptics = v
                onGlassSlider("glass_optics", v)
            })
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_TINT, R.string.ExinuIosGlassTint, 10, 100, 5, ExInuConfig.iosGlassTint) { v ->
                ExInuConfig.iosGlassTint = v
                onGlassSlider("glass_tint", v)
            })
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_BLUR, R.string.ExinuIosGlassBlur, 0, 100, 5, ExInuConfig.iosGlassBlur) { v ->
                ExInuConfig.iosGlassBlur = v
                onGlassSlider("glass_blur", v)
            })
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_VIBRANCE, R.string.ExinuIosGlassVibrance, 0, 150, 5, ExInuConfig.iosGlassVibrance) { v ->
                ExInuConfig.iosGlassVibrance = v
                onGlassSlider("glass_vibrance", v)
            })
            items.add(iosSlider(ctx, ExInuItem.IOS_GLASS_RIM, R.string.ExinuIosGlassRim, 0, 200, 5, ExInuConfig.iosGlassRim) { v ->
                ExInuConfig.iosGlassRim = v
                onGlassSlider("glass_rim", v)
            })
            items.add(
                uButton(
                    ExInuItem.IOS_GLASS_LIGHT,
                    getString(R.string.ExinuIosGlassLight),
                    value = label(LIGHT_OPTIONS, ExInuConfig.iosGlassLight),
                    linkAlias = "exinuIosGlassLight"
                )
            )
            items.add(
                uButton(
                    ExInuItem.IOS_GLASS_FRINGE,
                    getString(R.string.ExinuIosGlassFringe),
                    value = label(FRINGE_OPTIONS, ExInuConfig.iosGlassFringe),
                    linkAlias = "exinuIosGlassFringe"
                )
            )
            items.add(
                uButton(
                    ExInuItem.IOS_GLASS_GLARE,
                    getString(R.string.ExinuIosGlassGlare),
                    value = label(GLARE_OPTIONS, ExInuConfig.iosGlareV4),
                    linkAlias = "exinuIosGlassGlare"
                )
            )
            if (ExInuIosEngine.active) {
                ExInuIosEngine.preview(ctx, false)?.let { preview ->
                    items.add(UItem.asCustom(PREVIEW_GLASS_ID, preview))
                }
            }
        }
        items.add(
            uButton(
                ExInuItem.IOS_PERF_QUALITY,
                getString(R.string.ExinuIosPerfQuality),
                value = label(PERF_OPTIONS, ExInuConfig.iosPerfQuality),
                linkAlias = "exinuIosPerfQuality"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_RESET_ALL,
                getString(R.string.ExinuIosResetAll),
                linkAlias = "exinuIosResetAll",
                red = true
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuIosAdvancedSection)))
        items.add(
            uCheck(
                ExInuItem.IOS_ADV_SCROLLING,
                getString(R.string.ExinuIosAdvScrolling),
                ExInuConfig.iosLegacyScrolling,
                linkAlias = "exinuIosAdvScrolling"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_ADV_ADAPTIVE,
                getString(R.string.ExinuIosAdvAdaptive),
                ExInuConfig.iosBubbleAdaptive,
                linkAlias = "exinuIosAdvAdaptive"
            )
        )
        items.add(
            uCheck(
                ExInuItem.IOS_ADV_BUBBLE_GLASS,
                getString(R.string.ExinuIosAdvBubbleGlass),
                ExInuConfig.iosBubbleGlass,
                linkAlias = "exinuIosAdvBubbleGlass"
            )
        )
        items.add(iosSlider(ctx, ExInuItem.IOS_ADV_MARGIN, R.string.ExinuIosAdvMargin, 0, 64, 1, ExInuConfig.iosSafeMargin, "dp") { v ->
            ExInuConfig.iosSafeMargin = v
            onPlainSlider()
        })
        items.add(
            uButton(
                ExInuItem.IOS_ADV_X_IDX,
                getString(R.string.ExinuIosAdvXIdx),
                value = ExInuConfig.iosBubbleXIdx.toString(),
                linkAlias = "exinuIosAdvXIdx"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_ADV_Y_IDX,
                getString(R.string.ExinuIosAdvYIdx),
                value = ExInuConfig.iosBubbleYIdx.toString(),
                linkAlias = "exinuIosAdvYIdx"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_ADV_PAD_IDX,
                getString(R.string.ExinuIosAdvPadIdx),
                value = ExInuConfig.iosBubblePadIdx.toString(),
                linkAlias = "exinuIosAdvPadIdx"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_ADV_LIQUID_IDX,
                getString(R.string.ExinuIosAdvLiquidIdx),
                value = ExInuConfig.iosLiquidIdx.toString(),
                linkAlias = "exinuIosAdvLiquidIdx"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuIosDiagnosticsSection)))
        items.add(
            uButton(
                ExInuItem.IOS_LOG_VIEW,
                getString(R.string.ExinuIosLogView),
                linkAlias = "exinuIosLogView"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_LOG_COPY,
                getString(R.string.ExinuIosLogCopy),
                linkAlias = "exinuIosLogCopy"
            )
        )
        items.add(
            uButton(
                ExInuItem.IOS_LOG_CLEAR,
                getString(R.string.ExinuIosLogClear),
                linkAlias = "exinuIosLogClear"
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

    private fun label(options: IntArray, index: Int): String =
        getString(options[index.coerceIn(0, options.lastIndex)])

    private fun optionTexts(options: IntArray): Array<CharSequence> =
        Array(options.size) { getString(options[it]) }

    private fun iosSlider(
        context: Context,
        id: ExInuItem,
        titleRes: Int,
        min: Int,
        max: Int,
        step: Int,
        value: Int,
        suffix: String = "",
        onChange: (Int) -> Unit
    ): UItem = UItem.asCustom(
        id.ordinal + 1,
        IosSliderView(context, getString(titleRes), min, max, step, value, suffix, onChange)
    )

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

            // ----- iOS Experience toggles -----
            ExInuItem.IOS_CAPSULE.ordinal + 1 -> toggleIos(item, rebuild = true) { ExInuConfig.iosHeaderCapsule = it }
            ExInuItem.IOS_PROFILE_FADE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleProfileFade = it }
            ExInuItem.IOS_UNREAD_BADGE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosUnreadBadge = it }
            ExInuItem.IOS_SEARCH_BAR.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosSearchBar = it }
            ExInuItem.IOS_SELECTION.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosSelection = it }
            ExInuItem.IOS_FADE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosFade = it }
            ExInuItem.IOS_HIDE_GIFT.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosHideGift = it }
            ExInuItem.IOS_DIALOGS_BUTTONS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsButtons = it }
            ExInuItem.IOS_DIALOGS_HEADER.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsHeader = it }
            ExInuItem.IOS_DIALOGS_SELECTION.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsSelection = it }
            ExInuItem.IOS_TAB_LENS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosTabLens = it }
            ExInuItem.IOS_PRESS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosPress = it }
            ExInuItem.IOS_PROFILE_OPEN.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosProfileOpen = it }
            ExInuItem.IOS_CHAT_ENTER.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosChatEnter = it }
            ExInuItem.IOS_BOT_GLASS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBotGlass = it }
            ExInuItem.IOS_LIQUID_GLASS.ordinal + 1 -> toggleIos(item, rebuild = true) { ExInuConfig.iosLiquidGlass = it }

            // ----- iOS Experience selectors -----
            ExInuItem.IOS_GLASS_PRESET.ordinal + 1 ->
                showListDialog(
                    item,
                    optionTexts(PRESET_OPTIONS),
                    getString(R.string.ExinuIosGlassPreset),
                    ExInuConfig.iosGlassPreset
                ) { index ->
                    ExInuConfig.applyIosGlassPreset(index)
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_GLASS_LIGHT.ordinal + 1 ->
                showListDialog(
                    item,
                    optionTexts(LIGHT_OPTIONS),
                    getString(R.string.ExinuIosGlassLight),
                    ExInuConfig.iosGlassLight
                ) { index ->
                    ExInuConfig.iosGlassLight = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_GLASS_FRINGE.ordinal + 1 ->
                showListDialog(
                    item,
                    optionTexts(FRINGE_OPTIONS),
                    getString(R.string.ExinuIosGlassFringe),
                    ExInuConfig.iosGlassFringe
                ) { index ->
                    ExInuConfig.iosGlassFringe = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_GLASS_GLARE.ordinal + 1 ->
                showListDialog(
                    item,
                    optionTexts(GLARE_OPTIONS),
                    getString(R.string.ExinuIosGlassGlare),
                    ExInuConfig.iosGlareV4
                ) { index ->
                    ExInuConfig.iosGlareV4 = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_PERF_QUALITY.ordinal + 1 ->
                showListDialog(
                    item,
                    optionTexts(PERF_OPTIONS),
                    getString(R.string.ExinuIosPerfQuality),
                    ExInuConfig.iosPerfQuality
                ) { index ->
                    ExInuConfig.iosPerfQuality = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_RESET_ALL.ordinal + 1 -> {
                ExInuConfig.resetIosSettings()
                ExInuIosEngine.liveEnd()
                listView.adapter?.update(true)
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosResetAllDone))
                    .show()
            }

            // ----- Advanced engine settings -----
            ExInuItem.IOS_ADV_SCROLLING.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosLegacyScrolling = it }
            ExInuItem.IOS_ADV_ADAPTIVE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleAdaptive = it }
            ExInuItem.IOS_ADV_BUBBLE_GLASS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleGlass = it }
            ExInuItem.IOS_ADV_X_IDX.ordinal + 1 ->
                showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvXIdx), ExInuConfig.iosBubbleXIdx) { index ->
                    ExInuConfig.iosBubbleXIdx = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_ADV_Y_IDX.ordinal + 1 ->
                showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvYIdx), ExInuConfig.iosBubbleYIdx) { index ->
                    ExInuConfig.iosBubbleYIdx = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_ADV_PAD_IDX.ordinal + 1 ->
                showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvPadIdx), ExInuConfig.iosBubblePadIdx) { index ->
                    ExInuConfig.iosBubblePadIdx = index
                    ExInuIosEngine.refresh()
                }
            ExInuItem.IOS_ADV_LIQUID_IDX.ordinal + 1 ->
                showListDialog(item, optionTexts(LIQUID_OPTIONS), getString(R.string.ExinuIosAdvLiquidIdx), ExInuConfig.iosLiquidIdx) { index ->
                    ExInuConfig.iosLiquidIdx = index
                    ExInuIosEngine.refresh()
                }

            // ----- Diagnostics -----
            ExInuItem.IOS_LOG_VIEW.ordinal + 1 -> showIosLog()
            ExInuItem.IOS_LOG_COPY.ordinal + 1 -> {
                AndroidUtilities.addToClipboard(ExInuIosEngine.log())
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCopied))
                    .show()
            }
            ExInuItem.IOS_LOG_CLEAR.ordinal + 1 -> {
                ExInuIosEngine.clearLog()
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCleared))
                    .show()
            }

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

    private fun toggleIos(item: UItem, rebuild: Boolean = false, setter: (Boolean) -> Unit) {
        toggleBooleanSettingAndRefresh(item) { value ->
            setter(value)
            ExInuIosEngine.refresh()
        }
        if (rebuild) {
            listView.adapter?.update(true)
        }
    }

    private fun showIosLog() {
        val text = ExInuIosEngine.log().ifEmpty { getString(R.string.ExinuIosLogEmpty) }
        AlertDialog.Builder(parentActivity)
            .setTitle(getString(R.string.ExinuIosLogView))
            .setMessage(text)
            .setPositiveButton(getString(R.string.ExinuIosLogClose), null)
            .show()
    }

    private class IosSliderView(
        context: Context,
        title: String,
        min: Int,
        max: Int,
        step: Int,
        value: Int,
        suffix: String,
        onChange: (Int) -> Unit
    ) : LinearLayout(context) {

        init {
            orientation = VERTICAL
            setPadding(AndroidUtilities.dp(20f), AndroidUtilities.dp(10f), AndroidUtilities.dp(20f), AndroidUtilities.dp(6f))

            val header = LinearLayout(context)
            header.orientation = HORIZONTAL
            val titleView = TextView(context).apply {
                text = title
                textSize = 16f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val valueView = TextView(context).apply {
                text = "$value$suffix"
                textSize = 14f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteValueText))
            }
            header.addView(titleView)
            header.addView(valueView)
            addView(header)

            val safeStep = if (step <= 0) 1 else step
            val seek = SeekBar(context)
            seek.max = ((max - min) / safeStep).coerceAtLeast(1)
            seek.progress = ((value - min) / safeStep).coerceIn(0, seek.max)
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val newValue = (min + progress * safeStep).coerceIn(min, max)
                    valueView.text = "$newValue$suffix"
                    if (fromUser) onChange(newValue)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
            addView(
                seek,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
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

    companion object {
        private const val PREVIEW_GLASS_ID = 1000
        private const val PREVIEW_LIST_ID = 1001
        private val PRESET_OPTIONS = intArrayOf(
            R.string.ExinuIosGlassPresetCustom,
            R.string.ExinuIosGlassPresetIos,
            R.string.ExinuIosGlassPresetClear,
            R.string.ExinuIosGlassPresetFrosted,
            R.string.ExinuIosGlassPresetVivid
        )
        private val LIGHT_OPTIONS = intArrayOf(
            R.string.ExinuIosLightTopLeft,
            R.string.ExinuIosLightTop,
            R.string.ExinuIosLightTopRight,
            R.string.ExinuIosLightBottomLeft,
            R.string.ExinuIosLightBottomRight
        )
        private val FRINGE_OPTIONS = intArrayOf(
            R.string.ExinuIosFringeAuto,
            R.string.ExinuIosFringeAlways,
            R.string.ExinuIosFringeOff
        )
        private val GLARE_OPTIONS = intArrayOf(
            R.string.ExinuIosGlareDefault,
            R.string.ExinuIosGlareStroke,
            R.string.ExinuIosGlareOff,
            R.string.ExinuIosGlareExtra,
            R.string.ExinuIosGlareIos
        )
        private val PERF_OPTIONS = intArrayOf(
            R.string.ExinuIosPerfHigh,
            R.string.ExinuIosPerfMedium,
            R.string.ExinuIosPerfLow,
            R.string.ExinuIosPerfAuto
        )
        private val INDEX_OPTIONS = intArrayOf(
            R.string.ExinuIosIdx0, R.string.ExinuIosIdx1, R.string.ExinuIosIdx2, R.string.ExinuIosIdx3,
            R.string.ExinuIosIdx4, R.string.ExinuIosIdx5, R.string.ExinuIosIdx6, R.string.ExinuIosIdx7,
            R.string.ExinuIosIdx8, R.string.ExinuIosIdx9
        )
        private val LIQUID_OPTIONS = intArrayOf(
            R.string.ExinuIosLiquid0, R.string.ExinuIosLiquid1, R.string.ExinuIosLiquid2, R.string.ExinuIosLiquid3
        )
    }
}
