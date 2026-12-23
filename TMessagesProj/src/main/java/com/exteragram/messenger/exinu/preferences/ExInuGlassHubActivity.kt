/*
 * ExInuGram: Liquid Glass hub — live refraction, presets, performance and engine options.
 */

package com.exteragram.messenger.exinu.preferences

import android.os.Handler
import android.os.Looper
import android.view.View
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuIosEngine
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuGlassHubActivity : ExInuHubActivity() {

    private enum class GlassItem {
        LIQUID_GLASS,
        PRESET,
        REFRACT,
        OPTICS,
        TINT,
        BLUR,
        VIBRANCE,
        RIM,
        LIGHT,
        FRINGE,
        GLARE,
        PERF_QUALITY,
        RESET_ALL,
        ADV_SCROLLING,
        ADV_ADAPTIVE,
        ADV_BUBBLE_GLASS,
        ADV_MARGIN,
        ADV_X_IDX,
        ADV_Y_IDX,
        ADV_PAD_IDX,
        ADV_LIQUID_IDX
    }

    private val liveHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var liveGlassKey: String? = null
    private var presetDirty = false
    private val liveEndRunnable = Runnable {
        val key = liveGlassKey
        liveGlassKey = null
        if (key != null) ExInuIosEngine.liveEnd() else ExInuIosEngine.refresh()
        if (presetDirty) {
            presetDirty = false
            listView.adapter?.update(true)
        }
    }

    override fun getTitle(): String = getString(R.string.ExinuHubGlass)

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
        items.add(banner(R.drawable.exinu_banner_marin_2, R.string.ExinuBannerGlassTitle, R.string.ExinuBannerGlassSubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuIosLiquidGlass)))
        items.add(
            uCheck(
                GlassItem.LIQUID_GLASS,
                getString(R.string.ExinuIosLiquidGlass),
                ExInuConfig.iosLiquidGlass,
                getString(R.string.ExinuIosLiquidGlassInfo),
                linkAlias = "exinuIosLiquidGlass"
            )
        )
        if (ExInuConfig.iosLiquidGlass) {
            items.add(selector(GlassItem.PRESET, R.string.ExinuIosGlassPreset, PRESET_OPTIONS, ExInuConfig.iosGlassPreset, "exinuIosGlassPreset"))
            items.add(glassSlider(1101, R.string.ExinuIosGlassRefract, 40, 180, 5, ExInuConfig.iosGlassRefract, "glass_refract"))
            items.add(glassSlider(1102, R.string.ExinuIosGlassOptics, 0, 150, 5, ExInuConfig.iosGlassOptics, "glass_optics"))
            items.add(glassSlider(1103, R.string.ExinuIosGlassTint, 10, 100, 5, ExInuConfig.iosGlassTint, "glass_tint"))
            items.add(glassSlider(1104, R.string.ExinuIosGlassBlur, 0, 100, 5, ExInuConfig.iosGlassBlur, "glass_blur"))
            items.add(glassSlider(1105, R.string.ExinuIosGlassVibrance, 0, 150, 5, ExInuConfig.iosGlassVibrance, "glass_vibrance"))
            items.add(glassSlider(1106, R.string.ExinuIosGlassRim, 0, 200, 5, ExInuConfig.iosGlassRim, "glass_rim"))
            items.add(selector(GlassItem.LIGHT, R.string.ExinuIosGlassLight, LIGHT_OPTIONS, ExInuConfig.iosGlassLight, "exinuIosGlassLight"))
            items.add(selector(GlassItem.FRINGE, R.string.ExinuIosGlassFringe, FRINGE_OPTIONS, ExInuConfig.iosGlassFringe, "exinuIosGlassFringe"))
            items.add(selector(GlassItem.GLARE, R.string.ExinuIosGlassGlare, GLARE_OPTIONS, ExInuConfig.iosGlareV4, "exinuIosGlassGlare"))
            if (ExInuIosEngine.active) {
                ExInuIosEngine.preview(context, false)?.let { items.add(UItem.asCustom(1100, it)) }
            }
        }
        items.add(selector(GlassItem.PERF_QUALITY, R.string.ExinuIosPerfQuality, PERF_OPTIONS, ExInuConfig.iosPerfQuality, "exinuIosPerfQuality"))
        items.add(uButton(GlassItem.RESET_ALL, getString(R.string.ExinuIosResetAll), linkAlias = "exinuIosResetAll", red = true))

        items.add(UItem.asHeader(getString(R.string.ExinuIosAdvancedSection)))
        items.add(check(GlassItem.ADV_SCROLLING, R.string.ExinuIosAdvScrolling, ExInuConfig.iosLegacyScrolling, "exinuIosAdvScrolling"))
        items.add(check(GlassItem.ADV_ADAPTIVE, R.string.ExinuIosAdvAdaptive, ExInuConfig.iosBubbleAdaptive, "exinuIosAdvAdaptive"))
        items.add(check(GlassItem.ADV_BUBBLE_GLASS, R.string.ExinuIosAdvBubbleGlass, ExInuConfig.iosBubbleGlass, "exinuIosAdvBubbleGlass"))
        items.add(
            iosSlider(
                1107,
                R.string.ExinuIosAdvMargin,
                0, 64, 1, ExInuConfig.iosSafeMargin, "dp"
            ) { v -> ExInuConfig.iosSafeMargin = v; onPlainSlider() }
        )
        items.add(selector(GlassItem.ADV_X_IDX, R.string.ExinuIosAdvXIdx, INDEX_OPTIONS, ExInuConfig.iosBubbleXIdx, "exinuIosAdvXIdx"))
        items.add(selector(GlassItem.ADV_Y_IDX, R.string.ExinuIosAdvYIdx, INDEX_OPTIONS, ExInuConfig.iosBubbleYIdx, "exinuIosAdvYIdx"))
        items.add(selector(GlassItem.ADV_PAD_IDX, R.string.ExinuIosAdvPadIdx, INDEX_OPTIONS, ExInuConfig.iosBubblePadIdx, "exinuIosAdvPadIdx"))
        items.add(selector(GlassItem.ADV_LIQUID_IDX, R.string.ExinuIosAdvLiquidIdx, LIQUID_OPTIONS, ExInuConfig.iosLiquidIdx, "exinuIosAdvLiquidIdx"))
    }

    private fun check(item: GlassItem, titleRes: Int, checked: Boolean, alias: String): UItem =
        uCheck(item, getString(titleRes), checked, linkAlias = alias)

    private fun selector(item: GlassItem, titleRes: Int, options: IntArray, index: Int, alias: String): UItem =
        uButton(item, getString(titleRes), value = label(options, index), linkAlias = alias)

    private fun glassSlider(id: Int, titleRes: Int, min: Int, max: Int, step: Int, value: Int, key: String): UItem =
        iosSlider(id, titleRes, min, max, step, value) { v ->
            ExInuConfig.applyGlassValue(key, v)
            onGlassSlider(key, v)
        }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            GlassItem.LIQUID_GLASS.ordinal + 1 -> toggleIos(item, rebuild = true) { ExInuConfig.iosLiquidGlass = it }
            GlassItem.PRESET.ordinal + 1 -> showListDialog(item, optionTexts(PRESET_OPTIONS), getString(R.string.ExinuIosGlassPreset), ExInuConfig.iosGlassPreset) { i ->
                ExInuConfig.applyIosGlassPreset(i)
                ExInuIosEngine.liveEnd()
            }
            GlassItem.LIGHT.ordinal + 1 -> showListDialog(item, optionTexts(LIGHT_OPTIONS), getString(R.string.ExinuIosGlassLight), ExInuConfig.iosGlassLight) { i ->
                ExInuConfig.iosGlassLight = i; ExInuIosEngine.refresh()
            }
            GlassItem.FRINGE.ordinal + 1 -> showListDialog(item, optionTexts(FRINGE_OPTIONS), getString(R.string.ExinuIosGlassFringe), ExInuConfig.iosGlassFringe) { i ->
                ExInuConfig.iosGlassFringe = i; ExInuIosEngine.refresh()
            }
            GlassItem.GLARE.ordinal + 1 -> showListDialog(item, optionTexts(GLARE_OPTIONS), getString(R.string.ExinuIosGlassGlare), ExInuConfig.iosGlareV4) { i ->
                ExInuConfig.iosGlareV4 = i; ExInuIosEngine.refresh()
            }
            GlassItem.PERF_QUALITY.ordinal + 1 -> showListDialog(item, optionTexts(PERF_OPTIONS), getString(R.string.ExinuIosPerfQuality), ExInuConfig.iosPerfQuality) { i ->
                ExInuConfig.iosPerfQuality = i; ExInuIosEngine.refresh()
            }
            GlassItem.RESET_ALL.ordinal + 1 -> {
                ExInuConfig.resetIosSettings()
                ExInuIosEngine.liveEnd()
                listView.adapter?.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosResetAllDone)).show()
            }
            GlassItem.ADV_SCROLLING.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosLegacyScrolling = it }
            GlassItem.ADV_ADAPTIVE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleAdaptive = it }
            GlassItem.ADV_BUBBLE_GLASS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleGlass = it }
            GlassItem.ADV_X_IDX.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvXIdx), ExInuConfig.iosBubbleXIdx) { i ->
                ExInuConfig.iosBubbleXIdx = i; ExInuIosEngine.refresh()
            }
            GlassItem.ADV_Y_IDX.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvYIdx), ExInuConfig.iosBubbleYIdx) { i ->
                ExInuConfig.iosBubbleYIdx = i; ExInuIosEngine.refresh()
            }
            GlassItem.ADV_PAD_IDX.ordinal + 1 -> showListDialog(item, optionTexts(INDEX_OPTIONS), getString(R.string.ExinuIosAdvPadIdx), ExInuConfig.iosBubblePadIdx) { i ->
                ExInuConfig.iosBubblePadIdx = i; ExInuIosEngine.refresh()
            }
            GlassItem.ADV_LIQUID_IDX.ordinal + 1 -> showListDialog(item, optionTexts(LIQUID_OPTIONS), getString(R.string.ExinuIosAdvLiquidIdx), ExInuConfig.iosLiquidIdx) { i ->
                ExInuConfig.iosLiquidIdx = i; ExInuIosEngine.refresh()
            }
        }
    }

    companion object {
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
