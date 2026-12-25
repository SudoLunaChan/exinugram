/*
 * ExInuGram: iOS Experience hub — native port of all iOSExp.plugin features.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Intent
import android.net.Uri
import android.view.View
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuIosEngine
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuIosHubActivity : ExInuHubActivity() {

    private enum class IosItem {
        CONNECTING_BAR,
        IOS_CHATS_HEADER,
        IOS_COMPOSE,
        GLASS_TOUCH_STYLE,
        GLASS_TOUCH_LENS,
        GLASS_TOUCH_HAPTIC,
        CAPSULE,
        PROFILE_FADE,
        UNREAD_BADGE,
        SEARCH_BAR,
        SELECTION,
        FADE,
        HIDE_GIFT,
        DIALOGS_BUTTONS,
        DIALOGS_HEADER,
        DIALOGS_SELECTION,
        TAB_LENS,
        PRESS,
        PROFILE_OPEN,
        CHAT_ENTER,
        BOT_GLASS,
        BOT_LIQUID,
        EDGE_EFFECT,
        PANEL_DOTS,
        RESET_ALL,
        CREDITS_AUTHOR,
        CREDITS_CHANNEL,
        CREDITS_VERSION
    }

    override fun getTitle(): String = getString(R.string.ExinuIosSection)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuBannerIosTitle, R.string.ExinuBannerIosSubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuIosSection)))
        items.add(check(IosItem.CONNECTING_BAR, R.string.ExinuIosConnectingBar, R.string.ExinuIosConnectingBarInfo, ExInuConfig.iosConnectingBar, "exinuIosConnectingBar"))
        items.add(check(IosItem.IOS_CHATS_HEADER, R.string.ExinuIosChatsHeader, null, ExInuConfig.iosChatsHeader, "exinuIosChatsHeader"))
        items.add(check(IosItem.IOS_COMPOSE, R.string.ExinuIosCompose, null, ExInuConfig.iosCompose, "exinuIosCompose"))
        items.add(check(IosItem.CAPSULE, R.string.ExinuIosCapsule, R.string.ExinuIosCapsuleInfo, ExInuConfig.iosHeaderCapsule, "exinuIosCapsule"))
        if (ExInuConfig.iosHeaderCapsule) {
            items.add(check(IosItem.PROFILE_FADE, R.string.ExinuIosProfileFade, null, ExInuConfig.iosBubbleProfileFade, "exinuIosProfileFade"))
            items.add(check(IosItem.UNREAD_BADGE, R.string.ExinuIosUnreadBadge, null, ExInuConfig.iosUnreadBadge, "exinuIosUnreadBadge"))
        }
        items.add(check(IosItem.SEARCH_BAR, R.string.ExinuIosSearchBar, null, ExInuConfig.iosSearchBar, "exinuIosSearchBar"))
        items.add(check(IosItem.SELECTION, R.string.ExinuIosSelection, null, ExInuConfig.iosSelection, "exinuIosSelection"))
        items.add(check(IosItem.FADE, R.string.ExinuIosFade, null, ExInuConfig.iosFade, "exinuIosFade"))
        items.add(check(IosItem.HIDE_GIFT, R.string.ExinuIosHideGift, null, ExInuConfig.iosHideGift, "exinuIosHideGift"))
        items.add(check(IosItem.DIALOGS_BUTTONS, R.string.ExinuIosDialogsButtons, null, ExInuConfig.iosDialogsButtons, "exinuIosDialogsButtons"))
        items.add(check(IosItem.DIALOGS_HEADER, R.string.ExinuIosDialogsHeader, null, ExInuConfig.iosDialogsHeader, "exinuIosDialogsHeader"))
        items.add(check(IosItem.DIALOGS_SELECTION, R.string.ExinuIosDialogsSelection, null, ExInuConfig.iosDialogsSelection, "exinuIosDialogsSelection"))
        items.add(check(IosItem.TAB_LENS, R.string.ExinuIosTabLens, null, ExInuConfig.iosTabLens, "exinuIosTabLens"))
        items.add(check(IosItem.PRESS, R.string.ExinuIosPress, null, ExInuConfig.iosPress, "exinuIosPress"))
        items.add(check(IosItem.PROFILE_OPEN, R.string.ExinuIosProfileOpen, null, ExInuConfig.iosProfileOpen, "exinuIosProfileOpen"))
        items.add(check(IosItem.CHAT_ENTER, R.string.ExinuIosChatEnter, null, ExInuConfig.iosChatEnter, "exinuIosChatEnter"))
        items.add(check(IosItem.BOT_GLASS, R.string.ExinuIosBotGlass, null, ExInuConfig.iosBotGlass, "exinuIosBotGlass"))
        items.add(check(IosItem.BOT_LIQUID, R.string.ExinuIosBotLiquid, null, ExInuConfig.iosBotLiquid, "exinuIosBotLiquid"))
        items.add(check(IosItem.EDGE_EFFECT, R.string.ExinuIosEdgeEffect, null, ExInuConfig.iosEdgeEffect, "exinuIosEdgeEffect"))
        items.add(check(IosItem.PANEL_DOTS, R.string.ExinuIosPanelDots, null, ExInuConfig.iosPanelDots, "exinuIosPanelDots"))

        if (ExInuIosEngine.active) {
            ExInuIosEngine.preview(context, true)?.let { items.add(UItem.asCustom(1100, it)) }
        }

        items.add(UItem.asHeader(getString(R.string.ExinuIosCreditsTitle)))
        items.add(
            uButton(
                IosItem.CREDITS_AUTHOR,
                getString(R.string.ExinuIosCreditsAuthor),
                subtext = getString(R.string.ExinuIosCreditsDesign),
                linkAlias = "exinuIosCreditsAuthor",
                accent = true
            )
        )
        items.add(
            uButton(
                IosItem.CREDITS_CHANNEL,
                getString(R.string.ExinuIosCreditsChannel),
                linkAlias = "exinuIosCreditsChannel",
                accent = true
            )
        )
        items.add(
            uButton(
                IosItem.CREDITS_VERSION,
                getString(R.string.ExinuIosCreditsVersion),
                linkAlias = "exinuIosCreditsVersion"
            )
        )

        items.add(uButton(IosItem.RESET_ALL, getString(R.string.ExinuIosResetAll), linkAlias = "exinuIosResetAll", red = true))
    }

    private fun check(item: IosItem, titleRes: Int, infoRes: Int?, checked: Boolean, alias: String): UItem =
        uCheck(item, getString(titleRes), checked, infoRes?.let { getString(it) }, linkAlias = alias)

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            IosItem.CONNECTING_BAR.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosConnectingBar = it }
            IosItem.IOS_CHATS_HEADER.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosChatsHeader = it }
                ExInuIosEngine.refresh()
                parentLayout.rebuildFragments(0)
            }
            IosItem.IOS_COMPOSE.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.iosCompose = it }
                parentLayout.rebuildFragments(0)
            }
            IosItem.CAPSULE.ordinal + 1 -> toggleIos(item, rebuild = true) { ExInuConfig.iosHeaderCapsule = it }
            IosItem.PROFILE_FADE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBubbleProfileFade = it }
            IosItem.UNREAD_BADGE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosUnreadBadge = it }
            IosItem.SEARCH_BAR.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosSearchBar = it }
            IosItem.SELECTION.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosSelection = it }
            IosItem.FADE.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosFade = it }
            IosItem.HIDE_GIFT.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosHideGift = it }
            IosItem.DIALOGS_BUTTONS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsButtons = it }
            IosItem.DIALOGS_HEADER.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsHeader = it }
            IosItem.DIALOGS_SELECTION.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosDialogsSelection = it }
            IosItem.TAB_LENS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosTabLens = it }
            IosItem.PRESS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosPress = it }
            IosItem.PROFILE_OPEN.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosProfileOpen = it }
            IosItem.CHAT_ENTER.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosChatEnter = it }
            IosItem.BOT_GLASS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBotGlass = it }
            IosItem.BOT_LIQUID.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosBotLiquid = it }
            IosItem.EDGE_EFFECT.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosEdgeEffect = it }
            IosItem.PANEL_DOTS.ordinal + 1 -> toggleIos(item) { ExInuConfig.iosPanelDots = it }
            IosItem.CREDITS_AUTHOR.ordinal + 1 -> openTelegramLink("https://t.me/itsRin")
            IosItem.CREDITS_CHANNEL.ordinal + 1 -> openTelegramLink("https://t.me/rPlugin")
            IosItem.RESET_ALL.ordinal + 1 -> {
                ExInuConfig.resetIosSettings()
                ExInuIosEngine.liveEnd()
                listView.adapter?.update(true)
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosResetAllDone))
                    .show()
            }
        }
    }

    private fun openTelegramLink(url: String) {
        try {
            parentActivity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
        }
    }

}
