/*
 * ExInuGram: custom developer badge hub (v3 mono logo, owner & live assignments).
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Intent
import android.net.Uri
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.exteragram.messenger.exinu.ExInuBadges
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuBadgeHubActivity : ExInuHubActivity() {

    private enum class BadgeItem {
        ENABLED,
        OWNER_LINK,
        ASSIGN,
        MANAGE,
        REFRESH,
        REMOTE_URL
    }

    private val isOwner: Boolean
        get() = UserConfig.getInstance(UserConfig.selectedAccount).clientUserId == ExInuBadges.OWNER_ID

    override fun getTitle(): String = getString(R.string.ExinuHubBadge)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_1, R.string.ExinuBannerBadgeTitle, R.string.ExinuBannerBadgeSubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuBadgeSection)))
        items.add(
            UItem.asCustom(
                1300,
                badgePreview(context)
            )
        )
        items.add(
            uCheck(
                BadgeItem.ENABLED,
                getString(R.string.ExinuBadgeEnabled),
                ExInuConfig.developerBadgeEnabled,
                getString(R.string.ExinuBadgeEnabledInfo),
                linkAlias = "exinuDeveloperBadgeEnabled"
            )
        )
        items.add(
            uButton(
                BadgeItem.OWNER_LINK,
                getString(R.string.ExinuBadgeOwnerLink),
                R.drawable.msg_contact,
                ExInuBadges.OWNER_ID.toString(),
                linkAlias = "exinuBadgeOwner"
            )
        )

        if (isOwner) {
            items.add(UItem.asHeader(getString(R.string.ExinuBadgeAssign)))
            items.add(
                uButton(
                    BadgeItem.ASSIGN,
                    getString(R.string.ExinuBadgeAssign),
                    R.drawable.msg_contact_add,
                    subtext = getString(R.string.ExinuBadgeAssignInfo),
                    linkAlias = "exinuBadgeAssign"
                )
            )
            items.add(uButton(BadgeItem.MANAGE, getString(R.string.ExinuBadgeManage), linkAlias = "exinuBadgeManage"))
        }

        items.add(UItem.asHeader(getString(R.string.ExinuBadgeRemoteInfo)))
        items.add(uButton(BadgeItem.REFRESH, getString(R.string.ExinuBadgeRefresh), linkAlias = "exinuBadgeRefresh"))
        items.add(uButton(BadgeItem.REMOTE_URL, getString(R.string.ExinuBadgeRemoteUrl), value = ExInuConfig.developerBadgeUrl, linkAlias = "exinuBadgeUrl"))
    }

    private fun badgePreview(context: android.content.Context): View =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(AndroidUtilities.dp(20f), AndroidUtilities.dp(14f), AndroidUtilities.dp(20f), AndroidUtilities.dp(14f))
            addView(ImageView(context).apply {
                setImageDrawable(ExInuBadges.createDrawable(context, 32f))
            }, LinearLayout.LayoutParams(AndroidUtilities.dp(44f), AndroidUtilities.dp(44f)))
            val text = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(AndroidUtilities.dp(14f), 0, 0, 0)
                addView(TextView(context).apply {
                    text = getString(R.string.ExinuBadgeOwner)
                    textSize = 17f
                    typeface = AndroidUtilities.bold()
                    setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                })
                addView(TextView(context).apply {
                    text = ExInuBadges.OWNER_ID.toString()
                    textSize = 13f
                    setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText))
                })
            }
            addView(text, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            BadgeItem.ENABLED.ordinal + 1 -> {
                toggleBooleanSettingAndRefresh(item) { ExInuConfig.developerBadgeEnabled = it }
                ExInuBadges.notifyChanged()
            }
            BadgeItem.OWNER_LINK.ordinal + 1 -> openUser(ExInuBadges.OWNER_ID)
            BadgeItem.ASSIGN.ordinal + 1 -> showAssignDialog()
            BadgeItem.MANAGE.ordinal + 1 -> showManageDialog()
            BadgeItem.REFRESH.ordinal + 1 -> refreshRemote()
            BadgeItem.REMOTE_URL.ordinal + 1 -> showUrlDialog()
        }
    }

    private fun openUser(id: Long) {
        try {
            parentActivity?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("tg://user?id=$id")))
        } catch (_: Throwable) {
        }
    }

    private fun showAssignDialog() {
        val ctx = parentActivity ?: return
        val input = EditText(ctx).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = getString(R.string.ExinuBadgeAssignPrompt)
            setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
            setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText))
        }
        val pad = AndroidUtilities.dp(20f)
        val container = FrameLayout(ctx).apply {
            setPadding(pad, pad / 2, pad, pad / 2)
            addView(input, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.ExinuBadgeAssign))
            .setView(container)
            .setPositiveButton(getString(R.string.Done)) { _, _ ->
                val id = input.text.toString().trim().toLongOrNull()
                if (id == null || id <= 0) {
                    bulletin(getString(R.string.ExinuBadgeAssignInvalid))
                } else if (ExInuBadges.assign(id)) {
                    bulletin(getString(R.string.ExinuBadgeAssignDone))
                    listView.adapter?.update(true)
                } else {
                    bulletin(getString(R.string.ExinuBadgeAssignExists))
                }
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .show()
    }

    private fun showManageDialog() {
        val ctx = parentActivity ?: return
        val ids = ExInuBadges.assignedIds().sorted()
        if (ids.size <= 1) {
            bulletin(getString(R.string.ExinuBadgeManageEmpty))
            return
        }
        val labels: Array<CharSequence> = ids.map<CharSequence> { id ->
            if (id == ExInuBadges.OWNER_ID) "$id — ${getString(R.string.ExinuBadgeOwner)}" else id.toString()
        }.toTypedArray()
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.ExinuBadgeManage))
            .setItems(labels) { _, which ->
                val id = ids[which]
                if (id == ExInuBadges.OWNER_ID) return@setItems
                AlertDialog.Builder(ctx)
                    .setTitle(org.telegram.messenger.LocaleController.formatString(R.string.ExinuBadgeRemoveConfirm, id.toString()))
                    .setPositiveButton(getString(R.string.Delete)) { _, _ ->
                        if (ExInuBadges.unassign(id)) {
                            bulletin(getString(R.string.ExinuBadgeRemoved))
                            listView.adapter?.update(true)
                        }
                    }
                    .setNegativeButton(getString(R.string.Cancel), null)
                    .show()
            }
            .setNegativeButton(getString(R.string.Close), null)
            .show()
    }

    private fun showUrlDialog() {
        val ctx = parentActivity ?: return
        val input = EditText(ctx).apply {
            setText(ExInuConfig.developerBadgeUrl)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
        }
        val pad = AndroidUtilities.dp(20f)
        val container = FrameLayout(ctx).apply {
            setPadding(pad, pad / 2, pad, pad / 2)
            addView(input, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.ExinuBadgeRemoteUrl))
            .setView(container)
            .setPositiveButton(getString(R.string.Done)) { _, _ ->
                ExInuConfig.developerBadgeUrl = input.text.toString().trim()
                ExInuBadges.refreshRemote()
                listView.adapter?.update(true)
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .show()
    }

    private fun refreshRemote() {
        Thread {
            ExInuBadges.refreshRemote()
            AndroidUtilities.runOnUIThread {
                listView.adapter?.update(true)
                bulletin(getString(R.string.ExinuBadgeRefreshed))
            }
        }.start()
    }

    private fun bulletin(text: String) {
        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, text).show()
    }
}
