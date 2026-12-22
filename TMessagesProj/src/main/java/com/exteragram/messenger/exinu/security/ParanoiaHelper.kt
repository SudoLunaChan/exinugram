/*
 * ExInuGram: Paranoia mode ("hidden chats").
 * Adapted from Inugram's ParanoiaHelper (MIT, Copyright 2026 alina sireneva).
 * State lives in a private prefs file so hidden chats never land in exteraGram backups.
 */

package com.exteragram.messenger.exinu.security

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.DialogObject
import org.telegram.messenger.MessagesController
import org.telegram.messenger.NotificationsController
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.TLRPC
import org.telegram.tgnet.tl.TL_stars
import org.telegram.ui.ActionBar.BaseFragment

object ParanoiaHelper {
    private val prefs by lazy {
        ApplicationLoader.applicationContext.getSharedPreferences("exinu_hidden", Context.MODE_PRIVATE)
    }

    @Volatile
    private var paranoiaCache: Boolean? = null

    // immutable snapshots, swapped wholesale on mutation -> lock-free reads from any thread.
    @Volatile
    private var hiddenCache: Map<Int, Set<Long>>? = null

    @Volatile
    private var hideMyStoriesCache: Boolean? = null

    @Volatile
    private var whitelistCache: Boolean? = null

    @JvmStatic
    fun isParanoia(): Boolean =
        paranoiaCache ?: prefs.getBoolean("paranoia", false).also { paranoiaCache = it }

    @JvmStatic
    fun isHidden(account: Int, dialogId: Long): Boolean {
        if (!isParanoia()) return false
        if (DialogObject.isFolderDialogId(dialogId)) return false
        if (DialogObject.isEncryptedDialog(dialogId)) return true
        // service notifications (login codes, etc.) — never hide, would lock the user out
        if (dialogId == 777000L) return false
        val selected = getHidden(account).contains(dialogId)
        return if (isWhitelist()) !selected else selected
    }

    @JvmStatic
    fun hidesArchiveFolder(account: Int, hasArchivedChats: Boolean): Boolean =
        isParanoia() && !hasArchivedChats && !MessagesController.getInstance(account).getStoriesController().hasHiddenStories()

    @JvmStatic
    fun getHidden(account: Int): Set<Long> {
        val cache = hiddenCache ?: loadAll().also { hiddenCache = it }
        return cache[account] ?: emptySet()
    }

    private fun loadAll(): Map<Int, Set<Long>> {
        val map = HashMap<Int, Set<Long>>()
        for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
            val stored = prefs.getStringSet("hiddenChats$a", null) ?: continue
            map[a] = stored.mapNotNull { it.toLongOrNull() }.toHashSet()
        }
        return map
    }

    @JvmStatic
    fun setHidden(account: Int, ids: Collection<Long>) {
        prefs.edit { putStringSet("hiddenChats$account", ids.map(Long::toString).toHashSet()) }
        hiddenCache = null
    }

    private fun isWhitelist(): Boolean =
        whitelistCache ?: prefs.getBoolean("whitelist", false).also { whitelistCache = it }

    @get:JvmStatic
    @set:JvmStatic
    var whitelist: Boolean
        get() = isWhitelist()
        set(value) {
            prefs.edit { putBoolean("whitelist", value) }
            whitelistCache = value
        }

    @get:JvmStatic
    @set:JvmStatic
    var hideSettings: Boolean
        get() = prefs.getBoolean("hideSettings", false)
        set(value) = prefs.edit { putBoolean("hideSettings", value) }

    /** Opt-in: drop the ExInuGram entry from stock Settings while armed. */
    @JvmStatic
    fun shouldHideSettings(): Boolean = isParanoia() && hideSettings

    @get:JvmStatic
    @set:JvmStatic
    var disableNotifications: Boolean
        get() = prefs.getBoolean("disableNotifications", false)
        set(value) = prefs.edit { putBoolean("disableNotifications", value) }

    /** Opt-in: silence all notifications while armed. */
    @JvmStatic
    fun shouldSuppressNotifications(): Boolean = isParanoia() && disableNotifications

    @get:JvmStatic
    @set:JvmStatic
    var hideOtherAccounts: Boolean
        get() = prefs.getBoolean("hideOtherAccounts", false)
        set(value) = prefs.edit { putBoolean("hideOtherAccounts", value) }

    /** Opt-in: while armed, hide every account except the active one from switchers. */
    @JvmStatic
    fun hidesOtherAccounts(): Boolean = isParanoia() && hideOtherAccounts

    @get:JvmStatic
    @set:JvmStatic
    var hideFolders: Boolean
        get() = prefs.getBoolean("hideFolders", false)
        set(value) = prefs.edit { putBoolean("hideFolders", value) }

    /** Opt-in: collapse the folder tab strip and "Add to folder" submenu while armed. */
    @JvmStatic
    fun shouldHideFolders(): Boolean = isParanoia() && hideFolders

    @get:JvmStatic
    @set:JvmStatic
    var hideMyStories: Boolean
        get() = hideMyStoriesCache ?: prefs.getBoolean("hideMyStories", false).also { hideMyStoriesCache = it }
        set(value) {
            prefs.edit { putBoolean("hideMyStories", value) }
            hideMyStoriesCache = value
        }

    @JvmStatic
    fun shouldHideMyStories(): Boolean = isParanoia() && hideMyStories

    @JvmStatic
    fun hidesStoriesOf(account: Int, dialogId: Long): Boolean =
        shouldHideMyStories() && dialogId == UserConfig.getInstance(account).clientUserId

    @get:JvmStatic
    @set:JvmStatic
    var hideStars: Boolean
        get() = prefs.getBoolean("hideStars", false)
        set(value) = prefs.edit { putBoolean("hideStars", value) }

    @get:JvmStatic
    @set:JvmStatic
    var hideGram: Boolean
        get() = prefs.getBoolean("hideGram", false)
        set(value) = prefs.edit { putBoolean("hideGram", value) }

    @JvmStatic
    fun shouldHideStars(ton: Boolean): Boolean = isParanoia() && if (ton) hideGram else hideStars

    @JvmStatic
    fun shouldHideWallet(): Boolean = isParanoia() && hideGram

    @JvmStatic
    fun filterStarsBalance(ton: Boolean, balance: TL_stars.StarsAmount): TL_stars.StarsAmount = when {
        !shouldHideStars(ton) -> balance
        ton -> TL_stars.TL_starsTonAmount()
        else -> TL_stars.StarsAmount.ofStars(0)
    }

    @JvmStatic
    fun shouldHideRevenue(account: Int, dialogId: Long, ton: Boolean): Boolean =
        shouldHideStars(ton) && dialogId == UserConfig.getInstance(account).clientUserId

    @JvmStatic
    fun filterStarsStatus(ton: Boolean, status: TL_stars.StarsStatus) {
        if (!shouldHideStars(ton)) return
        status.balance = filterStarsBalance(ton, status.balance)
        status.history.clear()
        status.flags = status.flags and -2
        status.next_offset = null
    }

    @JvmStatic
    fun hasExitCode(): Boolean = prefs.contains("exitHash")

    @JvmStatic
    fun setExitCode(code: String) {
        SecretHash.store(prefs, "exitHash", "exitSalt", code.trim())
    }

    @JvmStatic
    fun removeExitCode() {
        prefs.edit {
            remove("exitHash")
            remove("exitSalt")
        }
    }

    /** An exit code and at least one picked chat on any account, since the mode itself is global. */
    @JvmStatic
    fun canEnterParanoia(): Boolean =
        hasExitCode() && (0 until UserConfig.MAX_ACCOUNT_COUNT).any {
            UserConfig.getInstance(it).isClientActivated && getHidden(it).isNotEmpty()
        }

    @JvmStatic
    fun matchesExitCode(query: String?): Boolean {
        if (!isParanoia() || query.isNullOrBlank()) return false
        return SecretHash.verify(prefs, "exitHash", "exitSalt", query.trim())
    }

    // strips hidden peers from frequent-contacts hints (search "People" row + app shortcuts).
    @JvmStatic
    fun filterTopPeers(account: Int, peers: MutableList<TLRPC.TL_topPeer>) {
        if (!isParanoia()) return
        peers.removeAll { isHidden(account, DialogObject.getPeerDialogId(it.peer)) }
    }

    // every consumer of getAllDialogs() (pickers, share sheets, mention suggestions) reads through this.
    // while armed it hands out a copy, so callers that mutate the result must use `allDialogs` directly.
    @JvmStatic
    fun filterDialogs(account: Int, dialogs: ArrayList<TLRPC.Dialog>): ArrayList<TLRPC.Dialog> {
        if (!isParanoia()) return dialogs
        return dialogs.filterTo(ArrayList()) { !isHidden(account, it.id) }
    }

    @JvmStatic
    fun filterContacts(account: Int, list: MutableList<TLRPC.TL_contact>) {
        if (!isParanoia()) return
        list.removeAll { isHidden(account, it.user_id) }
    }

    // blocked peers: hidden ones never enter the loaded list, so paging offsets and the total
    // count have to account for what was skipped.
    private val skippedBlocked = Array(UserConfig.MAX_ACCOUNT_COUNT) { HashSet<Long>() }

    @JvmStatic
    fun skipBlockedPeer(account: Int, peerId: Long): Boolean {
        if (!isHidden(account, peerId)) return false
        skippedBlocked[account].add(peerId)
        return true
    }

    @JvmStatic
    fun getSkippedBlocked(account: Int): Int = skippedBlocked[account].size

    @JvmStatic
    fun unskipBlockedPeer(account: Int, peerId: Long): Boolean {
        if (!isHidden(account, peerId)) return false
        skippedBlocked[account].remove(peerId)
        return true
    }

    @JvmStatic
    fun resetSkippedBlocked(account: Int) {
        skippedBlocked[account].clear()
    }

    @JvmStatic
    fun adjustBlockedTotal(account: Int, total: Int): Int =
        if (total <= 0) total else (total - skippedBlocked[account].size).coerceAtLeast(0)

    private class StrippedExceptions {
        val allowed = ArrayList<Long>()
        val disallowed = ArrayList<Long>()
    }

    private val strippedExceptions = HashMap<Long, StrippedExceptions>()

    private fun getExceptionsKey(account: Int, type: Int): Long = account.toLong() shl 32 or type.toLong()

    @JvmStatic
    fun filterPrivacyRules(account: Int, type: Int, rules: MutableList<TLRPC.PrivacyRule>?) {
        val key = getExceptionsKey(account, type)
        if (!isParanoia()) {
            strippedExceptions.remove(key)
            return
        }
        if (rules.isNullOrEmpty()) return
        val stripped = StrippedExceptions()
        for (rule in rules) {
            when (rule) {
                is TLRPC.TL_privacyValueAllowUsers -> stripUsers(account, rule.users, stripped.allowed)
                is TLRPC.TL_privacyValueDisallowUsers -> stripUsers(account, rule.users, stripped.disallowed)
                is TLRPC.TL_privacyValueAllowChatParticipants -> stripChats(account, rule.chats, stripped.allowed)
                is TLRPC.TL_privacyValueDisallowChatParticipants -> stripChats(account, rule.chats, stripped.disallowed)
            }
        }
        if (stripped.allowed.isEmpty() && stripped.disallowed.isEmpty()) {
            strippedExceptions.remove(key)
        } else {
            strippedExceptions[key] = stripped
        }
    }

    private fun stripUsers(account: Int, users: MutableList<Long>, into: MutableList<Long>) {
        users.removeAll { if (isHidden(account, it)) into.add(it) else false }
    }

    private fun stripChats(account: Int, chats: MutableList<Long>, into: MutableList<Long>) {
        chats.removeAll { if (isHidden(account, -it)) into.add(-it) else false }
    }

    @JvmStatic
    fun restorePrivacyExceptions(account: Int, type: Int, allowed: MutableList<Long>, disallowed: MutableList<Long>) {
        val stripped = strippedExceptions[getExceptionsKey(account, type)] ?: return
        stripped.allowed.forEach { if (!allowed.contains(it) && !disallowed.contains(it)) allowed.add(it) }
        stripped.disallowed.forEach { if (!allowed.contains(it) && !disallowed.contains(it)) disallowed.add(it) }
    }

    @JvmStatic
    fun stripPrivacyExceptions(account: Int, allowed: MutableList<Long>, disallowed: MutableList<Long>) {
        if (!isParanoia()) return
        allowed.removeAll { isHidden(account, it) }
        disallowed.removeAll { isHidden(account, it) }
    }

    @JvmStatic
    fun anyHidden(account: Int, ids: Collection<Long>): Boolean {
        if (!isParanoia()) return false
        return ids.any { isHidden(account, it) }
    }

    @JvmStatic
    fun enableParanoia(fragment: BaseFragment) {
        fragment.parentActivity?.let { enableParanoia(it) }
    }

    @JvmStatic
    fun disableParanoia(fragment: BaseFragment) {
        fragment.parentActivity?.let { disableParanoia(it) }
    }

    @JvmStatic
    fun enableParanoia(activity: Activity) = setParanoia(activity, true)

    @JvmStatic
    fun disableParanoia(activity: Activity) = setParanoia(activity, false)

    private fun setParanoia(activity: Activity, value: Boolean) {
        // need commit synchronously because the process restarts right away
        prefs.edit(commit = true) { putBoolean("paranoia", value) }
        paranoiaCache = value
        if (value) {
            // drop any notification already on screen before the hidden state takes effect
            for (a in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
                if (UserConfig.getInstance(a).isClientActivated) {
                    NotificationsController.getInstance(a).hideNotifications()
                }
            }
        }
        restartApp(activity)
    }

    private fun restartApp(activity: Activity) {
        try {
            val intent = activity.packageManager.getLaunchIntentForPackage(activity.packageName)
            val component = intent?.component ?: throw IllegalStateException("no launcher intent")
            val mainIntent = Intent.makeRestartActivityTask(component)
            mainIntent.setPackage(activity.packageName)
            activity.startActivity(mainIntent)
            Runtime.getRuntime().exit(0)
        } catch (_: Throwable) {
            activity.finishAffinity()
        }
    }
}
