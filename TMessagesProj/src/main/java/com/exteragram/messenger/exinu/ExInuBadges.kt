/*
 * ExInuGram: custom developer badge rendered with the v3 mono logo.
 *
 * Badge holders come from three sources, merged at runtime:
 *  - the built-in owner ID (8856471047);
 *  - local assignments made in ExInuGram settings (stored in ExInuConfig);
 *  - a remote JSON manifest (exinu-badges.json), so new holders can be added
 *    without shipping a new APK.
 */

package com.exteragram.messenger.exinu

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import com.exteragram.messenger.api.dto.BadgeDTO
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.MessagesController
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.TLRPC
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.AnimatedEmojiDrawable
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

object ExInuBadges {
    const val OWNER_ID = 8856471047L

    /** Sentinel document ID: never collides with a real Telegram custom emoji document. */
    const val BADGE_ID = -7307132L

    val BADGE = BadgeDTO(BADGE_ID, null)

    private val localIds = ConcurrentHashMap.newKeySet<Long>()
    private val remoteIds = ConcurrentHashMap.newKeySet<Long>()
    private var logoBitmap: Bitmap? = null
    private var started = false

    @JvmStatic
    fun start() {
        if (started) return
        started = true
        reloadLocal()
        Thread({ refreshRemote() }, "exinu-badges").start()
    }

    @JvmStatic
    fun reloadLocal() {
        localIds.clear()
        localIds.add(OWNER_ID)
        try {
            val arr = JSONArray(ExInuConfig.developerBadgeIds)
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().toLongOrNull()?.let { localIds.add(it) }
            }
        } catch (_: Throwable) {
        }
        loadCachedRemote()
        notifyChanged()
    }

    private fun loadCachedRemote() {
        remoteIds.clear()
        try {
            val raw = ExInuConfig.getRemoteBadgeIdsCache()
            if (raw.isNotBlank()) {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    arr.optLong(i).let { remoteIds.add(it) }
                }
            }
        } catch (_: Throwable) {
        }
    }

    @JvmStatic
    fun refreshRemote() {
        val url = ExInuConfig.developerBadgeUrl
        if (url.isBlank()) return
        try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/json")
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val ids = parseIds(text)
            if (ids.isNotEmpty()) {
                val arr = JSONArray()
                ids.forEach { arr.put(it) }
                ExInuConfig.setRemoteBadgeIdsCache(arr.toString())
                remoteIds.clear()
                remoteIds.addAll(ids)
                AndroidUtilities.runOnUIThread { notifyChanged() }
            }
        } catch (t: Throwable) {
            FileLog.e(t)
        }
    }

    private fun parseIds(text: String): Set<Long> {
        val out = HashSet<Long>()
        val trimmed = text.trim()
        val json = if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed)
        val arrays = if (json is JSONArray) {
            listOf(json)
        } else {
            listOfNotNull(
                json.optJSONArray("developers"),
                json.optJSONArray("ids"),
                json.optJSONArray("badges")
            )
        }
        for (arr in arrays) {
            for (i in 0 until arr.length()) {
                val item = arr.opt(i)
                val id = when (item) {
                    is Number -> item.toLong()
                    is String -> item.trim().toLongOrNull()
                    is JSONObject -> item.optLong("id", item.optLong("user_id", 0L))
                    else -> null
                }
                if (id != null && id > 0) out.add(id)
            }
        }
        return out
    }

    @JvmStatic
    fun isAssigned(id: Long): Boolean =
        ExInuConfig.developerBadgeEnabled && (id == OWNER_ID || localIds.contains(id) || remoteIds.contains(id))

    @JvmStatic
    fun assignedIds(): Set<Long> = localIds + remoteIds + OWNER_ID

    @JvmStatic
    fun assign(id: Long): Boolean {
        if (id <= 0) return false
        if (localIds.contains(id)) return false
        val set = LinkedHashSet<Long>()
        try {
            val arr = JSONArray(ExInuConfig.developerBadgeIds)
            for (i in 0 until arr.length()) arr.optString(i).trim().toLongOrNull()?.let { set.add(it) }
        } catch (_: Throwable) {
        }
        set.add(id)
        val out = JSONArray()
        set.forEach { out.put(it.toString()) }
        ExInuConfig.developerBadgeIds = out.toString()
        localIds.add(id)
        notifyChanged()
        return true
    }

    @JvmStatic
    fun unassign(id: Long): Boolean {
        if (id == OWNER_ID) return false
        val set = LinkedHashSet<Long>()
        try {
            val arr = JSONArray(ExInuConfig.developerBadgeIds)
            for (i in 0 until arr.length()) arr.optString(i).trim().toLongOrNull()?.let { set.add(it) }
        } catch (_: Throwable) {
        }
        if (!set.remove(id)) return false
        val out = JSONArray()
        set.forEach { out.put(it.toString()) }
        ExInuConfig.developerBadgeIds = out.toString()
        localIds.remove(id)
        remoteIds.remove(id)
        notifyChanged()
        return true
    }

    @JvmStatic
    fun badgeFor(peer: TLObject?): BadgeDTO? {
        if (!ExInuConfig.developerBadgeEnabled) return null
        val id = when (peer) {
            is TLRPC.User -> peer.id
            is TLRPC.Chat -> peer.id
            else -> return null
        }
        return if (isAssigned(id)) BADGE else null
    }

    @JvmStatic
    fun isExInuBadge(badge: BadgeDTO?): Boolean =
        ExInuConfig.developerBadgeEnabled && badge?.documentId == BADGE_ID

    @JvmStatic
    fun setBadge(
        swap: AnimatedEmojiDrawable.SwapAnimatedEmojiDrawable?,
        badge: BadgeDTO?,
        animated: Boolean,
        tint: Int? = null
    ): Boolean {
        if (swap == null || !isExInuBadge(badge)) return false
        swap.set(createDrawable(ApplicationLoader.applicationContext, 20f, tint), animated)
        return true
    }

    @JvmStatic
    @JvmOverloads
    fun createDrawable(context: Context, sizeDp: Float = 20f, tint: Int? = null): Drawable =
        ExInuBadgeDrawable(context, AndroidUtilities.dp(sizeDp), tint)

    @JvmStatic
    fun notifyChanged() {
        for (account in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
            if (UserConfig.getInstance(account).isClientActivated) {
                NotificationCenter.getInstance(account)
                    .postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_EMOJI_STATUS)
            }
        }
    }

    private fun getLogo(context: Context): Bitmap? {
        logoBitmap?.let { if (!it.isRecycled) return it }
        return try {
            val res = context.resources
            val bitmap = BitmapFactory.decodeResource(res, R.drawable.exinu_badge_mono)
            logoBitmap = bitmap
            bitmap
        } catch (t: Throwable) {
            FileLog.e(t)
            null
        }
    }

    /** Circular badge with the mono logo cut out, so any theme SRC_IN tint keeps the mark visible. */
    class ExInuBadgeDrawable(
        context: Context,
        private val sizePx: Int,
        tint: Int? = null
    ) : Drawable() {
        private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
        private val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
            isFilterBitmap = true
        }
        private val boundsRect = Rect(0, 0, sizePx, sizePx)
        private val circleRect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
        private val logo = getLogo(context)

        init {
            circlePaint.color = tint ?: try {
                Theme.getColor(Theme.key_chats_verifiedBackground)
            } catch (_: Throwable) {
                -0x7c3f00 // fall back to a deep blue
            }
        }

        override fun getIntrinsicWidth(): Int = sizePx
        override fun getIntrinsicHeight(): Int = sizePx
        override fun setAlpha(alpha: Int) {
            circlePaint.alpha = alpha
            invalidateSelf()
        }
        override fun setColorFilter(colorFilter: ColorFilter?) {
            circlePaint.colorFilter = colorFilter
            invalidateSelf()
        }
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

        override fun draw(canvas: Canvas) {
            val save = canvas.saveLayer(boundsRect, null)
            val r = sizePx / 2f
            canvas.drawRoundRect(circleRect, r, r, circlePaint)
            logo?.let { bitmap ->
                val inset = sizePx * 0.17f
                val dst = RectF(inset, inset, sizePx - inset, sizePx - inset)
                canvas.drawBitmap(bitmap, null, dst, cutPaint)
            }
            canvas.restoreToCount(save)
        }
    }
}
