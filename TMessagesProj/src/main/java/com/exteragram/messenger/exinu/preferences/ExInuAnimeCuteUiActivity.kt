/*
 * ExInuGram: Anime & Cute UI settings (pastel screen for the ported profile/chat features).
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuAnimeCuteUiActivity : ExInuHubActivity() {

    private enum class AnimeItem {
        PROFILE_REDESIGN,
        LIQUID_GLASS_PROFILE,
        NFT_GIFT_BUBBLES,
        MUSIC_REACTIVE_BUBBLES,
        MUSIC_REACTIVE_BACKGROUND,
        REDUCED_MOTION,
        GIFT_REFRACTION,
        IOS_CHAT_HEADER,
        IOS_CHAT_COMPOSER
    }

    override fun getTitle(): String = getString(R.string.ExinuAnimeTitle)

    override fun createView(context: Context): View {
        val view = super.createView(context)
        applyPastelTheme()
        return view
    }

    override fun onResume() {
        super.onResume()
        applyPastelTheme()
    }

    /** Pastel pink/lavender/light-blue treatment scoped to this settings screen only. */
    private fun applyPastelTheme() {
        val dark = Theme.isCurrentThemeDark()
        val colors = if (dark) {
            intArrayOf(0xFF2B2136.toInt(), 0xFF262140.toInt(), 0xFF1E2C3E.toInt())
        } else {
            intArrayOf(0xFFFFF0F6.toInt(), 0xFFF4EEFF.toInt(), 0xFFEAF4FF.toInt())
        }
        fragmentView?.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
        val ink = if (dark) 0xFFEDE4FF.toInt() else 0xFF4A3568.toInt()
        actionBar?.setTitleColor(ink)
        actionBar?.setItemsColor(ink, false)
        listView.setBackgroundColor(Color.TRANSPARENT)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.ExinuAnimeProfileSection)))
        items.add(chk(AnimeItem.PROFILE_REDESIGN, R.string.ExinuAnimeProfileRedesign, ExInuConfig.animeProfileRedesign, "exinuAnimeProfileRedesign", R.string.ExinuAnimeProfileRedesignInfo))
        items.add(chk(AnimeItem.LIQUID_GLASS_PROFILE, R.string.ExinuAnimeLiquidGlassProfile, ExInuConfig.animeLiquidGlassProfile, "exinuAnimeLiquidGlassProfile", R.string.ExinuAnimeLiquidGlassProfileInfo))
        items.add(chk(AnimeItem.NFT_GIFT_BUBBLES, R.string.ExinuAnimeNftGiftBubbles, ExInuConfig.animeNftGiftBubbles, "exinuAnimeNftGiftBubbles", R.string.ExinuAnimeNftGiftBubblesInfo))
        items.add(chk(AnimeItem.MUSIC_REACTIVE_BUBBLES, R.string.ExinuAnimeMusicReactiveBubbles, ExInuConfig.animeMusicReactiveBubbles, "exinuAnimeMusicReactiveBubbles", R.string.ExinuAnimeMusicReactiveBubblesInfo))
        items.add(chk(AnimeItem.MUSIC_REACTIVE_BACKGROUND, R.string.ExinuAnimeMusicReactiveBackground, ExInuConfig.animeMusicReactiveBackground, "exinuAnimeMusicReactiveBackground", R.string.ExinuAnimeMusicReactiveBackgroundInfo))
        items.add(chk(AnimeItem.REDUCED_MOTION, R.string.ExinuAnimeReducedMotion, ExInuConfig.animeReducedMotion, "exinuAnimeReducedMotion", R.string.ExinuAnimeReducedMotionInfo))
        items.add(chk(AnimeItem.GIFT_REFRACTION, R.string.ExinuAnimeGiftRefraction, ExInuConfig.animeGiftRefraction, "exinuAnimeGiftRefraction", R.string.ExinuAnimeGiftRefractionInfo))

        items.add(UItem.asHeader(getString(R.string.ExinuAnimeChatSection)))
        items.add(chk(AnimeItem.IOS_CHAT_HEADER, R.string.ExinuAnimeIosChatHeader, ExInuConfig.animeIosChatHeader, "exinuAnimeIosChatHeader", R.string.ExinuAnimeIosChatHeaderInfo))
        items.add(chk(AnimeItem.IOS_CHAT_COMPOSER, R.string.ExinuAnimeIosChatComposer, ExInuConfig.animeIosChatComposer, "exinuAnimeIosChatComposer", R.string.ExinuAnimeIosChatComposerInfo))
    }

    private fun chk(item: AnimeItem, titleRes: Int, checked: Boolean, alias: String, infoRes: Int): UItem =
        uCheck(item, getString(titleRes), checked, getString(infoRes), linkAlias = alias)

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        toggleBooleanSettingAndRefresh(item) { value ->
            when (item.id) {
                AnimeItem.PROFILE_REDESIGN.ordinal + 1 -> ExInuConfig.animeProfileRedesign = value
                AnimeItem.LIQUID_GLASS_PROFILE.ordinal + 1 -> ExInuConfig.animeLiquidGlassProfile = value
                AnimeItem.NFT_GIFT_BUBBLES.ordinal + 1 -> ExInuConfig.animeNftGiftBubbles = value
                AnimeItem.MUSIC_REACTIVE_BUBBLES.ordinal + 1 -> ExInuConfig.animeMusicReactiveBubbles = value
                AnimeItem.MUSIC_REACTIVE_BACKGROUND.ordinal + 1 -> ExInuConfig.animeMusicReactiveBackground = value
                AnimeItem.REDUCED_MOTION.ordinal + 1 -> ExInuConfig.animeReducedMotion = value
                AnimeItem.GIFT_REFRACTION.ordinal + 1 -> ExInuConfig.animeGiftRefraction = value
                AnimeItem.IOS_CHAT_HEADER.ordinal + 1 -> ExInuConfig.animeIosChatHeader = value
                AnimeItem.IOS_CHAT_COMPOSER.ordinal + 1 -> ExInuConfig.animeIosChatComposer = value
            }
        }
    }
}
