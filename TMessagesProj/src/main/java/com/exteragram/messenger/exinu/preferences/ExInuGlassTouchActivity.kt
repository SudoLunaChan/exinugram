/*
 * ExInuGram: Glass Touch settings — native port of glass_touch.plugin by @vibecodersnotes & Claude.
 *
 * Mirrors the plugin's own settings page one-to-one: the same sections, rows, option lists,
 * subtexts and defaults. Every row is bound to its ExInuConfig.gt* key, which uses the same
 * preference key and default as the plugin.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.View
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ui.ExInuGlassTouch
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuGlassTouchActivity : ExInuHubActivity() {

    private enum class GtItem {
        // General
        MASTER,
        SPEED,
        // Taps
        PRESS_ENABLED,
        PRESS_STYLE,
        PRESS_DEPTH,
        HAPTIC,
        // Where taps are animated
        PRESS_BUTTONS,
        LISTS,
        PRESS_TILES,
        TABBAR,
        MENU_ITEMS,
        INPUTS,
        VOICE_CANCEL,
        // Tap effects
        LENS,
        LENS_FOLLOW,
        SHINE,
        SHINE_LEVEL,
        // Selection
        SELECT,
        SELECT_ANIM,
        SELECT_HAPTIC,
        SELECT_CHATS,
        // Screen transitions
        TRANS_ENABLED,
        TRANS_OPEN,
        TRANS_CLOSE,
        TRANS_STYLE,
        TRANS_LEVEL,
        GLASS,
        GLASS_LEVEL,
        // Back gesture
        BACK_FOLLOW,
        BACK_SCALE,
        FAST_BACK,
        // Tabs and folders
        TAB_SWITCH,
        FOLDER_SWITCH,
        // Menus and dialogs
        MENUS,
        MENU_BLUR,
        DIALOGS,
        DIALOG_ZOOM,
        // Advanced
        TRACE,
        DIAG,
        RESET
    }

    override fun getTitle(): String = getString(R.string.ExinuGlassTouch)

    private val PRESS_STYLES = intArrayOf(
        R.string.ExinuGtPressSoft, R.string.ExinuGtPressSpring, R.string.ExinuGtPressJelly,
        R.string.ExinuGtPressLift, R.string.ExinuGtPressNone
    )
    private val TRANS_STYLES = intArrayOf(
        R.string.ExinuGtTransZoom, R.string.ExinuGtTransZoomIn, R.string.ExinuGtTransRise,
        R.string.ExinuGtTransLiquid, R.string.ExinuGtTransGlassOnly
    )
    private val GLASS_TYPES = intArrayOf(
        R.string.ExinuGtGlassNone, R.string.ExinuGtGlassFrosted, R.string.ExinuGtGlassLiquid,
        R.string.ExinuGtGlassTinted, R.string.ExinuGtGlassZoom, R.string.ExinuGtGlassRibbed
    )
    private val LEVELS = intArrayOf(R.string.ExinuGtLevelLight, R.string.ExinuGtLevelMedium, R.string.ExinuGtLevelStrong)
    private val SPEEDS = intArrayOf(R.string.ExinuGtSpeedFast, R.string.ExinuGtSpeedNormal, R.string.ExinuGtSpeedSmooth)
    private val HAPTICS = intArrayOf(R.string.ExinuGtHapticOff, R.string.ExinuGtHapticLight, R.string.ExinuGtHapticNoticeable)
    private val SELECT_ANIMS = intArrayOf(
        R.string.ExinuGtSelectNone, R.string.ExinuGtSelectFade, R.string.ExinuGtSelectPop, R.string.ExinuGtSelectPopRipple
    )

    private fun sdk(): Int = Build.VERSION.SDK_INT

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuBannerGlassTouchTitle, R.string.ExinuBannerGlassTouchSubtitle))

        // ---- General
        items.add(UItem.asHeader(getString(R.string.ExinuGtHGeneral)))
        items.add(
            uCheck(
                GtItem.MASTER,
                getString(R.string.ExinuGlassTouch),
                ExInuConfig.glassTouch,
                getString(R.string.ExinuGlassTouchInfo),
                linkAlias = "exinuGlassTouch"
            )
        )
        items.add(selector(GtItem.SPEED, R.string.ExinuGtSpeed, SPEEDS, ExInuConfig.gtSpeed, "exinuGtSpeed"))

        if (!ExInuConfig.glassTouch) {
            items.add(UItem.asShadow(getString(R.string.ExinuGtMasterOff)))
            return
        }

        // ---- Taps
        items.add(UItem.asHeader(getString(R.string.ExinuGtHPress)))
        items.add(
            uCheck(
                GtItem.PRESS_ENABLED,
                getString(R.string.ExinuGtPressEnabled),
                ExInuConfig.gtPressEnabled,
                getString(R.string.ExinuGtPressEnabledSub),
                linkAlias = "exinuGtPressEnabled"
            )
        )
        if (ExInuConfig.gtPressEnabled) {
            items.add(selector(GtItem.PRESS_STYLE, R.string.ExinuGtPressStyle, PRESS_STYLES, ExInuConfig.gtPressStyle, "exinuGtPressStyle"))
            items.add(selector(GtItem.PRESS_DEPTH, R.string.ExinuGtPressDepth, LEVELS, ExInuConfig.gtPressDepth, "exinuGtPressDepth"))
            items.add(selector(GtItem.HAPTIC, R.string.ExinuGtHaptic, HAPTICS, ExInuConfig.gtHaptic, "exinuGtHaptic"))

            items.add(UItem.asHeader(getString(R.string.ExinuGtHPressWhere)))
            items.add(uCheck(GtItem.PRESS_BUTTONS, getString(R.string.ExinuGtPressButtons), ExInuConfig.gtPressButtons, getString(R.string.ExinuGtPressButtonsSub), linkAlias = "exinuGtPressButtons"))
            items.add(uCheck(GtItem.LISTS, getString(R.string.ExinuGtLists), ExInuConfig.gtLists, getString(R.string.ExinuGtListsSub), linkAlias = "exinuGtLists"))
            items.add(uCheck(GtItem.PRESS_TILES, getString(R.string.ExinuGtPressTiles), ExInuConfig.gtPressTiles, getString(R.string.ExinuGtPressTilesSub), linkAlias = "exinuGtPressTiles"))
            items.add(uCheck(GtItem.TABBAR, getString(R.string.ExinuGtTabbar), ExInuConfig.gtTabbar, getString(R.string.ExinuGtTabbarSub), linkAlias = "exinuGtTabbar"))
            items.add(uCheck(GtItem.MENU_ITEMS, getString(R.string.ExinuGtMenuItems), ExInuConfig.gtMenuItems, getString(R.string.ExinuGtMenuItemsSub), linkAlias = "exinuGtMenuItems"))
            items.add(uCheck(GtItem.INPUTS, getString(R.string.ExinuGtInputs), ExInuConfig.gtInputs, getString(R.string.ExinuGtInputsSub), linkAlias = "exinuGtInputs"))
            items.add(uCheck(GtItem.VOICE_CANCEL, getString(R.string.ExinuGtVoiceCancel), ExInuConfig.gtVoiceCancel, getString(R.string.ExinuGtVoiceCancelSub), linkAlias = "exinuGtVoiceCancel"))

            val lensSub = if (sdk() >= 33) R.string.ExinuGtLensSub else R.string.ExinuGtLensSubOld
            items.add(UItem.asHeader(getString(R.string.ExinuGtHPressFx)))
            items.add(uCheck(GtItem.LENS, getString(R.string.ExinuGtLens), ExInuConfig.gtLens, getString(lensSub), linkAlias = "exinuGtLens"))
            items.add(uCheck(GtItem.LENS_FOLLOW, getString(R.string.ExinuGtLensFollow), ExInuConfig.gtLensFollow, getString(R.string.ExinuGtLensFollowSub), linkAlias = "exinuGtLensFollow"))
            items.add(uCheck(GtItem.SHINE, getString(R.string.ExinuGtShine), ExInuConfig.gtShine, getString(R.string.ExinuGtShineSub), linkAlias = "exinuGtShine"))
            items.add(selector(GtItem.SHINE_LEVEL, R.string.ExinuGtShineLevel, LEVELS, ExInuConfig.gtShineLevel, "exinuGtShineLevel"))
        }

        // ---- Selection
        items.add(UItem.asHeader(getString(R.string.ExinuGtHSelect)))
        items.add(uCheck(GtItem.SELECT, getString(R.string.ExinuGtSelect), ExInuConfig.gtSelect, getString(R.string.ExinuGtSelectSub), linkAlias = "exinuGtSelect"))
        if (ExInuConfig.gtSelect) {
            items.add(selector(GtItem.SELECT_ANIM, R.string.ExinuGtSelectAnim, SELECT_ANIMS, ExInuConfig.gtSelectAnim, "exinuGtSelectAnim"))
        }
        items.add(uCheck(GtItem.SELECT_HAPTIC, getString(R.string.ExinuGtSelectHaptic), ExInuConfig.gtSelectHaptic, getString(R.string.ExinuGtSelectHapticSub), linkAlias = "exinuGtSelectHaptic"))
        items.add(uCheck(GtItem.SELECT_CHATS, getString(R.string.ExinuGtSelectChats), ExInuConfig.gtSelectChats, getString(R.string.ExinuGtSelectChatsSub), linkAlias = "exinuGtSelectChats"))

        // ---- Screen transitions
        items.add(UItem.asHeader(getString(R.string.ExinuGtHTrans)))
        items.add(uCheck(GtItem.TRANS_ENABLED, getString(R.string.ExinuGtTransEnabled), ExInuConfig.gtTransEnabled, getString(R.string.ExinuGtTransEnabledSub), linkAlias = "exinuGtTransEnabled"))
        if (ExInuConfig.gtTransEnabled) {
            items.add(uCheck(GtItem.TRANS_OPEN, getString(R.string.ExinuGtTransOpen), ExInuConfig.gtTransOpen, linkAlias = "exinuGtTransOpen"))
            items.add(uCheck(GtItem.TRANS_CLOSE, getString(R.string.ExinuGtTransClose), ExInuConfig.gtTransClose, linkAlias = "exinuGtTransClose"))
            items.add(selector(GtItem.TRANS_STYLE, R.string.ExinuGtTransStyle, TRANS_STYLES, ExInuConfig.gtTransStyle, "exinuGtTransStyle"))
            items.add(selector(GtItem.TRANS_LEVEL, R.string.ExinuGtTransLevel, LEVELS, ExInuConfig.gtTransLevel, "exinuGtTransLevel"))
            items.add(selector(GtItem.GLASS, R.string.ExinuGtGlass, GLASS_TYPES, ExInuConfig.gtGlass, "exinuGtGlass"))
            items.add(selector(GtItem.GLASS_LEVEL, R.string.ExinuGtGlassLevel, LEVELS, ExInuConfig.gtGlassLevel, "exinuGtGlassLevel"))
            val glassNote = when {
                sdk() < 31 -> R.string.ExinuGtGlassNote30
                sdk() < 33 -> R.string.ExinuGtGlassNote31
                else -> R.string.ExinuGtGlassNote
            }
            items.add(UItem.asShadow(getString(glassNote)))

            // ---- Back gesture
            items.add(UItem.asHeader(getString(R.string.ExinuGtHBack)))
            items.add(uCheck(GtItem.BACK_FOLLOW, getString(R.string.ExinuGtBackFollow), ExInuConfig.gtBackFollow, getString(R.string.ExinuGtBackFollowSub), linkAlias = "exinuGtBackFollow"))
            items.add(uCheck(GtItem.BACK_SCALE, getString(R.string.ExinuGtBackScale), ExInuConfig.gtBackScale, getString(R.string.ExinuGtBackScaleSub), linkAlias = "exinuGtBackScale"))
            items.add(uCheck(GtItem.FAST_BACK, getString(R.string.ExinuGtFastBack), ExInuConfig.gtFastBack, getString(R.string.ExinuGtFastBackSub), linkAlias = "exinuGtFastBack"))

            // ---- Tabs and folders
            items.add(UItem.asHeader(getString(R.string.ExinuGtHTabs)))
            items.add(uCheck(GtItem.TAB_SWITCH, getString(R.string.ExinuGtTabSwitch), ExInuConfig.gtTabSwitch, getString(R.string.ExinuGtTabSwitchSub), linkAlias = "exinuGtTabSwitch"))
            items.add(uCheck(GtItem.FOLDER_SWITCH, getString(R.string.ExinuGtFolderSwitch), ExInuConfig.gtFolderSwitch, getString(R.string.ExinuGtFolderSwitchSub), linkAlias = "exinuGtFolderSwitch"))
        }

        // ---- Menus and dialogs
        items.add(UItem.asHeader(getString(R.string.ExinuGtHMenus)))
        items.add(uCheck(GtItem.MENUS, getString(R.string.ExinuGtMenus), ExInuConfig.gtMenus, getString(R.string.ExinuGtMenusSub), linkAlias = "exinuGtMenus"))
        items.add(uCheck(GtItem.MENU_BLUR, getString(R.string.ExinuGtMenuBlur), ExInuConfig.gtMenuBlur, linkAlias = "exinuGtMenuBlur"))
        items.add(uCheck(GtItem.DIALOGS, getString(R.string.ExinuGtDialogs), ExInuConfig.gtDialogs, getString(R.string.ExinuGtDialogsSub), linkAlias = "exinuGtDialogs"))
        items.add(uCheck(GtItem.DIALOG_ZOOM, getString(R.string.ExinuGtDialogZoom), ExInuConfig.gtDialogZoom, getString(R.string.ExinuGtDialogZoomSub), linkAlias = "exinuGtDialogZoom"))

        // ---- Advanced
        items.add(UItem.asHeader(getString(R.string.ExinuGtHMisc)))
        items.add(uCheck(GtItem.TRACE, getString(R.string.ExinuGtTrace), ExInuConfig.gtTrace, getString(R.string.ExinuGtTraceSub), linkAlias = "exinuGtTrace"))
        items.add(uButton(GtItem.DIAG, getString(R.string.ExinuGtDiag), subtext = getString(R.string.ExinuGtDiagSub), linkAlias = "exinuGtDiag"))
        items.add(uButton(GtItem.RESET, getString(R.string.ExinuGtReset), linkAlias = "exinuGtReset", red = true))
        items.add(UItem.asShadow(getString(R.string.ExinuGtCredits)))
    }

    private fun selector(item: GtItem, titleRes: Int, options: IntArray, index: Int, alias: String): UItem =
        uButton(item, getString(titleRes), value = label(options, index), linkAlias = alias)

    private fun ctx(): Context = parentActivity ?: context

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        fun toggle(i: UItem, rebuild: Boolean = false, setter: (Boolean) -> Unit) {
            toggleBooleanSettingAndRefresh(i) { v ->
                setter(v)
                if (rebuild) listView.adapter?.update(true)
            }
        }
        when (item.id) {
            GtItem.MASTER.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.glassTouch = it }
                listView.adapter?.update(true)
            }
            GtItem.SPEED.ordinal + 1 -> pick(item, SPEEDS, R.string.ExinuGtSpeed, ExInuConfig.gtSpeed) { ExInuConfig.gtSpeed = it }
            GtItem.PRESS_ENABLED.ordinal + 1 -> toggle(item, rebuild = true) { ExInuConfig.gtPressEnabled = it }
            GtItem.PRESS_STYLE.ordinal + 1 -> pick(item, PRESS_STYLES, R.string.ExinuGtPressStyle, ExInuConfig.gtPressStyle) { ExInuConfig.gtPressStyle = it }
            GtItem.PRESS_DEPTH.ordinal + 1 -> pick(item, LEVELS, R.string.ExinuGtPressDepth, ExInuConfig.gtPressDepth) { ExInuConfig.gtPressDepth = it }
            GtItem.HAPTIC.ordinal + 1 -> pick(item, HAPTICS, R.string.ExinuGtHaptic, ExInuConfig.gtHaptic) { ExInuConfig.gtHaptic = it }
            GtItem.PRESS_BUTTONS.ordinal + 1 -> toggle(item) { ExInuConfig.gtPressButtons = it }
            GtItem.LISTS.ordinal + 1 -> toggle(item) { ExInuConfig.gtLists = it }
            GtItem.PRESS_TILES.ordinal + 1 -> toggle(item) { ExInuConfig.gtPressTiles = it }
            GtItem.TABBAR.ordinal + 1 -> toggle(item) { ExInuConfig.gtTabbar = it }
            GtItem.MENU_ITEMS.ordinal + 1 -> toggle(item) { ExInuConfig.gtMenuItems = it }
            GtItem.INPUTS.ordinal + 1 -> toggle(item) { ExInuConfig.gtInputs = it }
            GtItem.VOICE_CANCEL.ordinal + 1 -> toggle(item) { ExInuConfig.gtVoiceCancel = it }
            GtItem.LENS.ordinal + 1 -> toggle(item) { ExInuConfig.gtLens = it }
            GtItem.LENS_FOLLOW.ordinal + 1 -> toggle(item) { ExInuConfig.gtLensFollow = it }
            GtItem.SHINE.ordinal + 1 -> toggle(item) { ExInuConfig.gtShine = it }
            GtItem.SHINE_LEVEL.ordinal + 1 -> pick(item, LEVELS, R.string.ExinuGtShineLevel, ExInuConfig.gtShineLevel) { ExInuConfig.gtShineLevel = it }
            GtItem.SELECT.ordinal + 1 -> toggle(item, rebuild = true) { ExInuConfig.gtSelect = it }
            GtItem.SELECT_ANIM.ordinal + 1 -> pick(item, SELECT_ANIMS, R.string.ExinuGtSelectAnim, ExInuConfig.gtSelectAnim) { ExInuConfig.gtSelectAnim = it }
            GtItem.SELECT_HAPTIC.ordinal + 1 -> toggle(item) { ExInuConfig.gtSelectHaptic = it }
            GtItem.SELECT_CHATS.ordinal + 1 -> toggle(item) { ExInuConfig.gtSelectChats = it }
            GtItem.TRANS_ENABLED.ordinal + 1 -> toggle(item, rebuild = true) { ExInuConfig.gtTransEnabled = it }
            GtItem.TRANS_OPEN.ordinal + 1 -> toggle(item) { ExInuConfig.gtTransOpen = it }
            GtItem.TRANS_CLOSE.ordinal + 1 -> toggle(item) { ExInuConfig.gtTransClose = it }
            GtItem.TRANS_STYLE.ordinal + 1 -> pick(item, TRANS_STYLES, R.string.ExinuGtTransStyle, ExInuConfig.gtTransStyle) { ExInuConfig.gtTransStyle = it }
            GtItem.TRANS_LEVEL.ordinal + 1 -> pick(item, LEVELS, R.string.ExinuGtTransLevel, ExInuConfig.gtTransLevel) { ExInuConfig.gtTransLevel = it }
            GtItem.GLASS.ordinal + 1 -> pick(item, GLASS_TYPES, R.string.ExinuGtGlass, ExInuConfig.gtGlass) { ExInuConfig.gtGlass = it }
            GtItem.GLASS_LEVEL.ordinal + 1 -> pick(item, LEVELS, R.string.ExinuGtGlassLevel, ExInuConfig.gtGlassLevel) { ExInuConfig.gtGlassLevel = it }
            GtItem.BACK_FOLLOW.ordinal + 1 -> toggle(item) { ExInuConfig.gtBackFollow = it }
            GtItem.BACK_SCALE.ordinal + 1 -> toggle(item) { ExInuConfig.gtBackScale = it }
            GtItem.FAST_BACK.ordinal + 1 -> toggle(item) { ExInuConfig.gtFastBack = it }
            GtItem.TAB_SWITCH.ordinal + 1 -> toggle(item) { ExInuConfig.gtTabSwitch = it }
            GtItem.FOLDER_SWITCH.ordinal + 1 -> toggle(item) { ExInuConfig.gtFolderSwitch = it }
            GtItem.MENUS.ordinal + 1 -> toggle(item) { ExInuConfig.gtMenus = it }
            GtItem.MENU_BLUR.ordinal + 1 -> toggle(item) { ExInuConfig.gtMenuBlur = it }
            GtItem.DIALOGS.ordinal + 1 -> toggle(item) { ExInuConfig.gtDialogs = it }
            GtItem.DIALOG_ZOOM.ordinal + 1 -> toggle(item) { ExInuConfig.gtDialogZoom = it }
            GtItem.TRACE.ordinal + 1 -> toggle(item) { ExInuConfig.gtTrace = it }
            GtItem.DIAG.ordinal + 1 -> showDiagnostics()
            GtItem.RESET.ordinal + 1 -> {
                ExInuConfig.resetGlassTouchSettings()
                listView.adapter?.update(true)
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosResetAllDone))
                    .show()
            }
        }
    }

    private fun pick(item: UItem, options: IntArray, titleRes: Int, current: Int, setter: (Int) -> Unit) {
        showListDialog(item, optionTexts(options), getString(titleRes), current) { i ->
            setter(i)
            listView.adapter?.update(true)
        }
    }

    /** Port of the plugin's `_diagnostics`: shows and copies hook / shader / counter state. */
    private fun showDiagnostics() {
        val text = ExInuGlassTouch.diagnosticsText()
        try {
            val cm = ctx().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Glass Touch", text))
        } catch (_: Throwable) {
        }
        AlertDialog.Builder(ctx())
            .setTitle(getString(R.string.ExinuGtDiag))
            .setMessage(text)
            .setPositiveButton(getString(R.string.ExinuIosLogClose), null)
            .show()
    }
}
