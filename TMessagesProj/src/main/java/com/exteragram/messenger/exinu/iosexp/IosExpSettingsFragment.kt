/*
 * ExInuGram: native iOS Experience settings screen.
 * Implements the prompt's settings layout with live preview, presets, sliders,
 * language picker, diagnostics and reset, backed by IosExpSettings/IosExpPrefs.
 */

package com.exteragram.messenger.exinu.iosexp

import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.FrameLayout
import com.exteragram.messenger.exinu.ExInuIosEngine
import com.exteragram.messenger.exinu.preferences.ExInuHubActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class IosExpSettingsFragment : ExInuHubActivity() {

    private enum class Item {
        BUBBLE_ENABLED,
        UNREAD_BADGE,
        SEARCH_BAR,
        SELECTION,
        FADE,
        HIDE_GIFT,
        BUBBLE_PROFILE_FADE,
        DIALOGS_BUTTONS,
        DIALOGS_HEADER,
        DIALOGS_SELECTION,
        TAB_LENS,
        PRESS,
        PROFILE_OPEN,
        CHAT_ENTER,
        LIQUID_GLASS,
        BOT_GLASS,
        BUBBLE_ADAPTIVE,
        BUBBLE_GLASS,
        SCROLLING_ENABLED,
        X_IDX,
        Y_IDX,
        BUBBLE_PAD,
        LIQUID_IDX,
        PRESET,
        LIGHT,
        FRINGE,
        GLARE,
        PERF_QUALITY,
        LANGUAGE,
        VIEW_LOG,
        COPY_LOG,
        CLEAR_LOG,
        RESET_ALL,
        CREDITS_AUTHOR,
        CREDITS_CHANNEL
    }

    override fun getTitle(): String = getString(R.string.ExinuIosSection)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuIosSection, R.string.ExinuHubIosInfo))

        // Live native glass preview (updates from IosExpPrefs listener while sliders move).
        val previewWrap = FrameLayout(context).apply {
            setPadding(dp(12f), dp(8f), dp(12f), dp(8f))
            addView(GlassPreviewView(context), FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(220f)))
        }
        items.add(UItem.asCustom(1500, previewWrap))

        items.add(UItem.asHeader(getString(R.string.ExinuIosLayoutSection)))
        items.add(check(Item.BUBBLE_ENABLED, R.string.ExinuIosCapsule, R.string.ExinuIosCapsuleInfo, IosExpSettings.bubbleEnabled()))
        items.add(check(Item.UNREAD_BADGE, R.string.ExinuIosUnreadBadge, null, IosExpSettings.unreadBadge()))
        items.add(check(Item.BUBBLE_PROFILE_FADE, R.string.ExinuIosProfileFade, null, IosExpSettings.bubbleProfileFade()))
        items.add(check(Item.SEARCH_BAR, R.string.ExinuIosSearchBar, null, IosExpSettings.searchBar()))
        items.add(check(Item.SELECTION, R.string.ExinuIosSelection, null, IosExpSettings.selection()))
        items.add(check(Item.FADE, R.string.ExinuIosFade, null, IosExpSettings.fade()))
        items.add(check(Item.DIALOGS_BUTTONS, R.string.ExinuIosDialogsButtons, null, IosExpSettings.dialogsButtons()))
        items.add(check(Item.DIALOGS_HEADER, R.string.ExinuIosDialogsHeader, null, IosExpSettings.dialogsHeader()))
        items.add(check(Item.DIALOGS_SELECTION, R.string.ExinuIosDialogsSelection, null, IosExpSettings.dialogsSelection()))
        items.add(check(Item.TAB_LENS, R.string.ExinuIosTabLens, null, IosExpSettings.tabLens()))
        items.add(check(Item.PRESS, R.string.ExinuIosPress, null, IosExpSettings.press()))
        items.add(check(Item.PROFILE_OPEN, R.string.ExinuIosProfileOpen, null, IosExpSettings.profileOpen()))
        items.add(check(Item.CHAT_ENTER, R.string.ExinuIosChatEnter, null, IosExpSettings.chatEnter()))
        items.add(check(Item.HIDE_GIFT, R.string.ExinuIosHideGift, null, IosExpSettings.hideGift()))
        items.add(check(Item.BOT_GLASS, R.string.ExinuIosBotGlass, null, IosExpSettings.botGlass()))
        items.add(check(Item.SCROLLING_ENABLED, R.string.ExinuIosAdvScrolling, null, IosExpSettings.scrollingEnabled()))
        items.add(check(Item.BUBBLE_ADAPTIVE, R.string.ExinuIosAdvAdaptive, null, IosExpSettings.bubbleAdaptive()))
        items.add(check(Item.BUBBLE_GLASS, R.string.ExinuIosAdvBubbleGlass, null, IosExpSettings.bubbleGlass()))
        items.add(glassSlider(1507, R.string.ExinuIosAdvMargin, IosExpSettings.MARGIN_MIN, IosExpSettings.MARGIN_MAX, 1, IosExpSettings.getSafeMargin()) { IosExpSettings.setSafeMargin(it) })
        items.add(selector(Item.X_IDX, R.string.ExinuIosAdvXIdx, INDEX_OPTIONS, IosExpSettings.getXIdx()))
        items.add(selector(Item.Y_IDX, R.string.ExinuIosAdvYIdx, INDEX_OPTIONS, IosExpSettings.getYIdx()))
        items.add(selector(Item.BUBBLE_PAD, R.string.ExinuIosAdvPadIdx, INDEX_OPTIONS, IosExpSettings.getBubblePad()))
        items.add(selector(Item.LIQUID_IDX, R.string.ExinuIosAdvLiquidIdx, LIQUID_OPTIONS, IosExpSettings.getLiquidIdx()))

        items.add(UItem.asHeader(getString(R.string.ExinuIosLiquidGlass)))
        items.add(check(Item.LIQUID_GLASS, R.string.ExinuIosLiquidGlass, R.string.ExinuIosLiquidGlassInfo, IosExpSettings.liquidGlass()))
        if (IosExpSettings.liquidGlass()) {
            items.add(selector(Item.PRESET, R.string.ExinuIosGlassPreset, PRESET_OPTIONS, IosExpSettings.getGlassPreset()))
            items.add(glassSlider(1501, R.string.ExinuIosGlassRefract, IosExpSettings.REFRACT_MIN, IosExpSettings.REFRACT_MAX, 5, IosExpSettings.getGlassRefract()) { IosExpSettings.setGlassRefract(it) })
            items.add(glassSlider(1502, R.string.ExinuIosGlassOptics, IosExpSettings.OPTICS_MIN, IosExpSettings.OPTICS_MAX, 5, IosExpSettings.getGlassOptics()) { IosExpSettings.setGlassOptics(it) })
            items.add(glassSlider(1503, R.string.ExinuIosGlassTint, IosExpSettings.TINT_MIN, IosExpSettings.TINT_MAX, 5, IosExpSettings.getGlassTint()) { IosExpSettings.setGlassTint(it) })
            items.add(glassSlider(1504, R.string.ExinuIosGlassBlur, IosExpSettings.BLUR_MIN, IosExpSettings.BLUR_MAX, 5, IosExpSettings.getGlassBlur()) { IosExpSettings.setGlassBlur(it) })
            items.add(glassSlider(1505, R.string.ExinuIosGlassVibrance, IosExpSettings.VIBRANCE_MIN, IosExpSettings.VIBRANCE_MAX, 5, IosExpSettings.getGlassVibrance()) { IosExpSettings.setGlassVibrance(it) })
            items.add(glassSlider(1506, R.string.ExinuIosGlassRim, IosExpSettings.RIM_MIN, IosExpSettings.RIM_MAX, 5, IosExpSettings.getGlassRim()) { IosExpSettings.setGlassRim(it) })
            items.add(selector(Item.LIGHT, R.string.ExinuIosGlassLight, LIGHT_OPTIONS, IosExpSettings.getGlassLight()))
            items.add(selector(Item.FRINGE, R.string.ExinuIosGlassFringe, FRINGE_OPTIONS, IosExpSettings.getGlassFringe()))
            items.add(selector(Item.GLARE, R.string.ExinuIosGlassGlare, GLARE_OPTIONS, IosExpSettings.getGlareV4()))
        }
        items.add(selector(Item.PERF_QUALITY, R.string.ExinuIosPerfQuality, PERF_OPTIONS, IosExpSettings.getPerfQuality()))

        items.add(UItem.asHeader(getString(R.string.ExinuIosLanguageSection)))
        items.add(
            uButton(
                Item.LANGUAGE,
                getString(R.string.ExinuIosLanguage),
                subtext = getString(R.string.ExinuIosLanguageInfo),
                value = getString(LANGUAGE_OPTIONS[languageIndex(IosExpSettings.getLanguage())]),
                linkAlias = "iosexpLanguage"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuIosDiagnosticsSection)))
        items.add(uButton(Item.VIEW_LOG, getString(R.string.ExinuIosLogView), linkAlias = "exinuIosLogView"))
        items.add(uButton(Item.COPY_LOG, getString(R.string.ExinuIosLogCopy), linkAlias = "exinuIosLogCopy"))
        items.add(uButton(Item.CLEAR_LOG, getString(R.string.ExinuIosLogClear), linkAlias = "exinuIosLogClear", red = true))

        items.add(UItem.asHeader(getString(R.string.ExinuIosCreditsTitle)))
        items.add(uButton(Item.CREDITS_AUTHOR, getString(R.string.ExinuIosCreditsAuthor), subtext = getString(R.string.ExinuIosCreditsDesign), linkAlias = "exinuIosCreditsAuthor", accent = true))
        items.add(uButton(Item.CREDITS_CHANNEL, getString(R.string.ExinuIosCreditsChannel), linkAlias = "exinuIosCreditsChannel", accent = true))

        items.add(uButton(Item.RESET_ALL, getString(R.string.ExinuIosResetAll), linkAlias = "exinuIosResetAll", red = true))
    }

    private fun check(item: Item, titleRes: Int, infoRes: Int?, checked: Boolean): UItem =
        uCheck(item, getString(titleRes), checked, infoRes?.let { getString(it) }, linkAlias = "iosexp" + item.name)

    private fun selector(item: Item, titleRes: Int, options: IntArray, index: Int): UItem =
        uButton(item, getString(titleRes), value = label(options, index), linkAlias = "iosexp" + item.name)

    private fun glassSlider(id: Int, titleRes: Int, min: Int, max: Int, step: Int, value: Int, apply: (Int) -> Unit): UItem =
        iosSlider(id, titleRes, min, max, step, value) { v ->
            apply(v)
            ExInuIosEngine.refresh()
        }

    private fun toggleIosNative(item: UItem, key: String, rebuild: Boolean = false, getter: () -> Unit = {}) {
        toggleBooleanSettingAndRefresh(item) { value ->
            IosExpSettings.setBool(key, value)
            getter()
            ExInuIosEngine.refresh()
        }
        if (rebuild) listView.adapter?.update(true)
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            Item.BUBBLE_ENABLED.ordinal + 1 -> toggleIosNative(item, IosExpSettings.BUBBLE_ENABLED, rebuild = true)
            Item.UNREAD_BADGE.ordinal + 1 -> toggleIosNative(item, IosExpSettings.UNREAD_BADGE)
            Item.SEARCH_BAR.ordinal + 1 -> toggleIosNative(item, IosExpSettings.SEARCH_BAR)
            Item.SELECTION.ordinal + 1 -> toggleIosNative(item, IosExpSettings.SELECTION)
            Item.FADE.ordinal + 1 -> toggleIosNative(item, IosExpSettings.FADE)
            Item.HIDE_GIFT.ordinal + 1 -> toggleIosNative(item, IosExpSettings.HIDE_GIFT)
            Item.BUBBLE_PROFILE_FADE.ordinal + 1 -> toggleIosNative(item, IosExpSettings.BUBBLE_PROFILE_FADE)
            Item.DIALOGS_BUTTONS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.DIALOGS_BUTTONS)
            Item.DIALOGS_HEADER.ordinal + 1 -> toggleIosNative(item, IosExpSettings.DIALOGS_HEADER)
            Item.DIALOGS_SELECTION.ordinal + 1 -> toggleIosNative(item, IosExpSettings.DIALOGS_SELECTION)
            Item.TAB_LENS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.TAB_LENS)
            Item.PRESS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.PRESS)
            Item.PROFILE_OPEN.ordinal + 1 -> toggleIosNative(item, IosExpSettings.PROFILE_OPEN)
            Item.CHAT_ENTER.ordinal + 1 -> toggleIosNative(item, IosExpSettings.CHAT_ENTER)
            Item.LIQUID_GLASS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.LIQUID_GLASS, rebuild = true)
            Item.BOT_GLASS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.BOT_GLASS)
            Item.BUBBLE_ADAPTIVE.ordinal + 1 -> toggleIosNative(item, IosExpSettings.BUBBLE_ADAPTIVE)
            Item.BUBBLE_GLASS.ordinal + 1 -> toggleIosNative(item, IosExpSettings.BUBBLE_GLASS)
            Item.SCROLLING_ENABLED.ordinal + 1 -> toggleIosNative(item, IosExpSettings.SCROLLING_ENABLED)
            Item.X_IDX.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvXIdx), IosExpSettings.getXIdx()) { i ->
                IosExpSettings.setXIdx(i)
            }
            Item.Y_IDX.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvYIdx), IosExpSettings.getYIdx()) { i ->
                IosExpSettings.setYIdx(i)
            }
            Item.BUBBLE_PAD.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvPadIdx), IosExpSettings.getBubblePad()) { i ->
                IosExpSettings.setBubblePad(i)
            }
            Item.LIQUID_IDX.ordinal + 1 -> showListDialog(item, optionTexts(LIQUID_OPTIONS), getString(R.string.ExinuIosAdvLiquidIdx), IosExpSettings.getLiquidIdx()) { i ->
                IosExpSettings.setLiquidIdx(i)
            }
            Item.PRESET.ordinal + 1 -> showListDialog(item, optionTexts(PRESET_OPTIONS), getString(R.string.ExinuIosGlassPreset), IosExpSettings.getGlassPreset()) { i ->
                IosExpSettings.setGlassPreset(i)
                ExInuIosEngine.refresh()
                listView.adapter?.update(true)
            }
            Item.LIGHT.ordinal + 1 -> showListDialog(item, optionTexts(LIGHT_OPTIONS), getString(R.string.ExinuIosGlassLight), IosExpSettings.getGlassLight()) { i ->
                IosExpSettings.setGlassLight(i)
                ExInuIosEngine.refresh()
            }
            Item.FRINGE.ordinal + 1 -> showListDialog(item, optionTexts(FRINGE_OPTIONS), getString(R.string.ExinuIosGlassFringe), IosExpSettings.getGlassFringe()) { i ->
                IosExpSettings.setGlassFringe(i)
                ExInuIosEngine.refresh()
            }
            Item.GLARE.ordinal + 1 -> showListDialog(item, optionTexts(GLARE_OPTIONS), getString(R.string.ExinuIosGlassGlare), IosExpSettings.getGlareV4()) { i ->
                IosExpSettings.setGlareV4(i)
                ExInuIosEngine.refresh()
            }
            Item.PERF_QUALITY.ordinal + 1 -> showListDialog(item, optionTexts(PERF_OPTIONS), getString(R.string.ExinuIosPerfQuality), IosExpSettings.getPerfQuality()) { i ->
                IosExpSettings.setPerfQuality(i)
                ExInuIosEngine.refresh()
            }
            Item.LANGUAGE.ordinal + 1 -> showListDialog(item, optionTexts(LANGUAGE_OPTIONS), getString(R.string.ExinuIosLanguage), languageIndex(IosExpSettings.getLanguage())) { i ->
                val code = LANGUAGE_CODES[i]
                IosExpSettings.setLanguage(code)
                val target = if (code.isEmpty()) LocaleController.getSystemLocaleStringIso639() else code
                val info = LocaleController.getInstance().getLanguageFromDict(target)
                if (info != null) {
                    try {
                        LocaleController.getInstance().applyLanguage(info, true, false, false, true, currentAccount, null)
                    } catch (_: Throwable) {
                    }
                }
                ExInuIosEngine.pushLanguage(if (code.isEmpty()) null else code)
                listView.adapter?.update(true)
            }
            Item.VIEW_LOG.ordinal + 1 -> showLogDialog()
            Item.COPY_LOG.ordinal + 1 -> {
                AndroidUtilities.addToClipboard(ExInuIosEngine.log())
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCopied)).show()
            }
            Item.CLEAR_LOG.ordinal + 1 -> {
                ExInuIosEngine.clearLog()
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCleared)).show()
            }
            Item.CREDITS_AUTHOR.ordinal + 1 -> openLink("https://t.me/itsRin")
            Item.CREDITS_CHANNEL.ordinal + 1 -> openLink("https://t.me/rPlugin")
            Item.RESET_ALL.ordinal + 1 -> {
                IosExpSettings.resetAll()
                ExInuIosEngine.refresh()
                listView.adapter?.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosResetAllDone)).show()
            }
        }
    }

    private fun openLink(url: String) {
        try {
            parentActivity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
        }
    }

    private fun languageIndex(code: String): Int = when (code) {
        "en" -> 1
        "ru" -> 2
        "ar" -> 3
        else -> 0
    }

    companion object {
        private val LANGUAGE_CODES = arrayOf("", "en", "ru", "ar")
        private val LANGUAGE_OPTIONS = intArrayOf(
            R.string.ExinuIosLanguageSystem,
            R.string.ExinuIosLanguageEnglish,
            R.string.ExinuIosLanguageRussian,
            R.string.ExinuIosLanguageArabic
        )
        private val PRESET_OPTIONS = intArrayOf(
            R.string.ExinuIosGlassPresetCustom, R.string.ExinuIosGlassPresetIos,
            R.string.ExinuIosGlassPresetClear, R.string.ExinuIosGlassPresetFrosted,
            R.string.ExinuIosGlassPresetVivid
        )
        private val LIGHT_OPTIONS = intArrayOf(
            R.string.ExinuIosLightTopLeft, R.string.ExinuIosLightTop, R.string.ExinuIosLightTopRight,
            R.string.ExinuIosLightBottomLeft, R.string.ExinuIosLightBottomRight
        )
        private val FRINGE_OPTIONS = intArrayOf(
            R.string.ExinuIosFringeAuto, R.string.ExinuIosFringeAlways, R.string.ExinuIosFringeOff
        )
        private val GLARE_OPTIONS = intArrayOf(
            R.string.ExinuIosGlareDefault, R.string.ExinuIosGlareStroke, R.string.ExinuIosGlareOff,
            R.string.ExinuIosGlareExtra, R.string.ExinuIosGlareIos
        )
        private val PERF_OPTIONS = intArrayOf(
            R.string.ExinuIosPerfHigh, R.string.ExinuIosPerfMedium,
            R.string.ExinuIosPerfLow, R.string.ExinuIosPerfAuto
        )
        private val INDEX_OPTIONS = intArrayOf(
            R.string.ExinuIosIdx0, R.string.ExinuIosIdx1, R.string.ExinuIosIdx2, R.string.ExinuIosIdx3,
            R.string.ExinuIosIdx4, R.string.ExinuIosIdx5, R.string.ExinuIosIdx6, R.string.ExinuIosIdx7,
            R.string.ExinuIosIdx8, R.string.ExinuIosIdx9
        )
        private val LIQUID_OPTIONS = intArrayOf(
            R.string.ExinuIosLiquid0, R.string.ExinuIosLiquid1,
            R.string.ExinuIosLiquid2, R.string.ExinuIosLiquid3
        )
    }
}
