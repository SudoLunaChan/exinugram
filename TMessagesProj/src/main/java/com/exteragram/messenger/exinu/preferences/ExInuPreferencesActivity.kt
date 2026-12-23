/*
 * ExInuGram: main settings hub — Marin artwork, v3 branding and organized subpages.
 */

package com.exteragram.messenger.exinu.preferences

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.exteragram.messenger.exinu.ExInuIosEngine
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
        DIAG_COMPAT,
        DIAG_LOG,
        DIAG_COPY,
        DIAG_CLEAR
    }

    override fun getTitle(): String = getString(R.string.ExinuSettingsTitle)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuSettingsTitle, R.string.ExinuHeroSubtitle, hero = true))
        items.add(UItem.asShadow(getString(R.string.ExinuBasedOn)))

        items.add(UItem.asHeader(getString(R.string.ExinuHubSection)))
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

        items.add(UItem.asHeader(getString(R.string.ExinuHubDiagnostics)))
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
            MainItem.HUB_IOS.ordinal + 1 -> presentFragment(ExInuIosHubActivity())
            MainItem.HUB_GLASS.ordinal + 1 -> presentFragment(ExInuGlassHubActivity())
            MainItem.HUB_GLASSGRAM.ordinal + 1 -> presentFragment(ExInuGlassgramHubActivity())
            MainItem.HUB_SECURITY.ordinal + 1 -> presentFragment(ExInuSecurityHubActivity())
            MainItem.HUB_BADGE.ordinal + 1 -> presentFragment(ExInuBadgeHubActivity())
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
