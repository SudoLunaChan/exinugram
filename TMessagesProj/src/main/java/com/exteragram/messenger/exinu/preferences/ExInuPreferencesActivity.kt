/*
 * ExInuGram: main settings hub — Marin artwork, v3 branding and organized subpages.
 */

package com.exteragram.messenger.exinu.preferences

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuIosEngine
import com.exteragram.messenger.exinu.ExInuMotionBlur
import com.exteragram.messenger.exinu.iosexp.IosExpSettingsFragment
import com.exteragram.messenger.exinu.ui.ExInuConnectingBar
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuPreferencesActivity : ExInuHubActivity() {

    private enum class MainItem {
        HUB_IOS,
        HUB_GLASS,
        HUB_GLASSGRAM,
        HUB_SECURITY,
        HUB_BADGE,
        HUB_COPY,
        DIAG_COMPAT,
        DIAG_LOG,
        DIAG_COPY,
        DIAG_CLEAR,
        CHANNEL,
        HYPER_FAST,
        GLASS_TOUCH,
        ENGINE_LOG,
        HUB_ANIME
    }

    override fun getTitle(): String = getString(R.string.ExinuSettingsTitle)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuSettingsTitle, R.string.ExinuHeroSubtitle, hero = true))
        items.add(UItem.asShadow(getString(R.string.ExinuBasedOn) + "\n" + getString(R.string.ExinuBasedOnCherrygram)))

        items.add(UItem.asHeader(getString(R.string.ExinuHubSection)))
        items.add(
            uCheck(
                MainItem.HYPER_FAST,
                getString(R.string.ExinuHyperFast),
                ExInuConfig.hyperFastMode,
                getString(R.string.ExinuHyperFastInfo),
                searchable = true,
                linkAlias = "exinuHyperFast",
                icon = R.drawable.msg_speed
            )
        )
        items.add(
            uButton(
                MainItem.GLASS_TOUCH,
                getString(R.string.ExinuGlassTouch),
                R.drawable.msg_blur_linear,
                subtext = getString(R.string.ExinuGlassTouchInfo) + " · " +
                        getString(if (ExInuConfig.glassTouch) R.string.ExinuGtOn else R.string.ExinuGtOff),
                linkAlias = "exinuGlassTouch"
            )
        )
        items.add(
            uButton(
                MainItem.CHANNEL,
                getString(R.string.ExinuChannel),
                R.drawable.msg_link,
                value = "@exinugram",
                subtext = getString(R.string.ExinuChannelInfo),
                linkAlias = "exinuChannel"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_IOS,
                getString(R.string.ExinuHubIos),
                R.drawable.msg_speed,
                subtext = getString(R.string.ExinuHubIosInfo),
                linkAlias = "exinuIosHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_GLASS,
                getString(R.string.ExinuHubGlass),
                R.drawable.msg_blur_linear,
                subtext = getString(R.string.ExinuHubGlassInfo),
                linkAlias = "exinuGlassHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_GLASSGRAM,
                getString(R.string.ExinuHubGlassgram),
                R.drawable.msg_settings,
                subtext = getString(R.string.ExinuHubGlassgramInfo),
                linkAlias = "exinuGlassgramHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_SECURITY,
                getString(R.string.ExinuHubSecurity),
                R.drawable.msg_permissions,
                subtext = getString(R.string.ExinuHubSecurityInfo),
                linkAlias = "exinuSecurityHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_BADGE,
                getString(R.string.ExinuHubBadge),
                R.drawable.exinu_logo_mark,
                subtext = getString(R.string.ExinuHubBadgeInfo),
                linkAlias = "exinuBadgeHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_COPY,
                getString(R.string.ExinuHubCopy),
                R.drawable.msg_openprofile,
                subtext = getString(R.string.ExinuHubCopyInfo),
                linkAlias = "exinuCopyHub"
            )
        )
        items.add(
            uButton(
                MainItem.HUB_ANIME,
                getString(R.string.ExinuHubAnime),
                R.drawable.msg_sticker,
                subtext = getString(R.string.ExinuHubAnimeInfo),
                linkAlias = "exinuAnimeHub"
            )
        )

        items.add(UItem.asHeader(getString(R.string.ExinuHubDiagnostics)))
        items.add(
            uCheck(
                MainItem.ENGINE_LOG,
                getString(R.string.ExinuEngineLog),
                ExInuConfig.iosEngineLog,
                getString(R.string.ExinuEngineLogInfo),
                linkAlias = "exinuEngineLog"
            )
        )
        val compat = ExInuIosEngine.compat().ifEmpty { getString(R.string.ExinuIosLogEmpty) }
        items.add(
            UItem.asCustom(
                MainItem.DIAG_COMPAT.ordinal + 1,
                infoCard(context, getString(R.string.ExinuCompatLine), compat)
            )
        )
        items.add(uButton(MainItem.DIAG_LOG, getString(R.string.ExinuIosLogView), linkAlias = "exinuIosLogView"))
        items.add(uButton(MainItem.DIAG_COPY, getString(R.string.ExinuIosLogCopy), linkAlias = "exinuIosLogCopy"))
        items.add(uButton(MainItem.DIAG_CLEAR, getString(R.string.ExinuIosLogClear), linkAlias = "exinuIosLogClear", red = true))

        items.add(banner(R.drawable.exinu_banner_marin_2, R.string.ExinuBannerGlassgramTitle, R.string.ExinuBannerGlassgramSubtitle))
    }

    private fun infoCard(context: android.content.Context, title: String, value: String): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(AndroidUtilities.dp(20f), AndroidUtilities.dp(12f), AndroidUtilities.dp(20f), AndroidUtilities.dp(12f))
            addView(TextView(context).apply {
                text = title
                textSize = 14f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4))
            })
            addView(TextView(context).apply {
                text = value
                textSize = 13f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText))
                setPadding(0, AndroidUtilities.dp(3f), 0, 0)
            })
        }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            MainItem.HYPER_FAST.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { value ->
                    ExInuConfig.hyperFastMode = value
                    ExInuIosEngine.refresh()
                    ExInuMotionBlur.refresh()
                    if (value) {
                        ExInuConnectingBar.detach()
                    } else {
                        parentActivity?.let { ExInuConnectingBar.sync(it, org.telegram.tgnet.ConnectionsManager.getInstance(currentAccount).connectionState) }
                    }
                    parentLayout.rebuildFragments(0)
                }
            }
            MainItem.GLASS_TOUCH.ordinal + 1 -> presentFragment(ExInuGlassTouchActivity())
            MainItem.ENGINE_LOG.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) {
                ExInuConfig.iosEngineLog = it
                ExInuIosEngine.syncLogging()
            }
            MainItem.CHANNEL.ordinal + 1 -> {
                try {
                    parentActivity?.startActivity(android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://t.me/exinugram")
                    ))
                } catch (_: Throwable) {
                }
            }
            MainItem.HUB_IOS.ordinal + 1 -> presentFragment(IosExpSettingsFragment())
            MainItem.HUB_GLASS.ordinal + 1 -> presentFragment(IosExpSettingsFragment("glass_hub"))
            MainItem.HUB_GLASSGRAM.ordinal + 1 -> presentFragment(ExInuGlassgramHubActivity())
            MainItem.HUB_SECURITY.ordinal + 1 -> presentFragment(ExInuSecurityHubActivity())
            MainItem.HUB_BADGE.ordinal + 1 -> presentFragment(ExInuBadgeHubActivity())
            MainItem.HUB_COPY.ordinal + 1 -> presentFragment(ExInuCopyProfileActivity())
            MainItem.HUB_ANIME.ordinal + 1 -> presentFragment(ExInuAnimeCuteUiActivity())
            MainItem.DIAG_COMPAT.ordinal + 1 -> showLogDialog()
            MainItem.DIAG_LOG.ordinal + 1 -> showLogDialog()
            MainItem.DIAG_COPY.ordinal + 1 -> {
                AndroidUtilities.addToClipboard(ExInuIosEngine.log())
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCopied))
                    .show()
            }
            MainItem.DIAG_CLEAR.ordinal + 1 -> {
                ExInuIosEngine.clearLog()
                BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, getString(R.string.ExinuIosLogCleared))
                    .show()
            }
        }
    }
}
