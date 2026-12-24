/*
 * ExInuGram: native facade for the iOS Experience engine (com.itsrin.iosexp).
 *
 * The engine lives in the full flavor only, so this facade talks to it through
 * reflection. That keeps lite builds free of the engine classes while letting
 * the full build enable every iOSExp feature by default.
 */

package com.exteragram.messenger.exinu

import android.content.Context
import android.view.View
import org.json.JSONObject
import java.util.Locale

object ExInuIosEngine {
    private const val BRIDGE = "com.itsrin.iosexp.core.Bridge"

    @Volatile
    private var bridgeClass: Class<*>? = null
    @Volatile
    private var cmdMethod: java.lang.reflect.Method? = null
    @Volatile
    private var started = false
    @Volatile
    private var lastCfg: String? = null
    @Volatile
    private var lastLang: String? = null
    @Volatile
    private var installedHooks = 0

    val active: Boolean
        get() = started && installedHooks > 0

    @JvmStatic
    fun start(context: Context) {
        if (started) {
            refresh()
            return
        }
        synchronized(this) {
            if (started) return
            try {
                val cls = Class.forName(BRIDGE)
                bridgeClass = cls
                val init = cls.getMethod("init", Context::class.java, String::class.java)
                // The engine reads its classloader from Bridge.class in-process; the
                // path argument is only a label for its log/dex bookkeeping.
                init.invoke(null, context.applicationContext, context.filesDir.absolutePath + "/iosexp")
                cmdMethod = cls.getMethod("cmd", String::class.java)
                started = true
                lastLang = null
                lastCfg = null
                pushStrings(
                    context.resources.configuration.locales.takeIf { it.size() > 0 }?.get(0)?.language
                        ?: Locale.getDefault().language
                )
                syncLogging()
                refresh()
                val hooks = cmd("engine:full")?.toIntOrNull() ?: 0
                installedHooks = hooks
            } catch (_: ClassNotFoundException) {
                // Lite flavor: the native engine is only bundled in full builds.
                started = false
            } catch (t: Throwable) {
                started = false
                android.util.Log.w("ExInuIosEngine", "iOS Experience engine start failed", t)
            }
        }
    }

    @JvmStatic
    fun refresh() {
        if (!started) return
        syncLogging()
        val line = "cfg:" + buildCfg()
        if (line == lastCfg) return
        synchronized(this) {
            if (line == lastCfg) return
            if (cmd(line) != null) lastCfg = line
        }
    }

    @JvmStatic
    fun pushLanguage(language: String?) {
        if (!started) return
        val lang = language ?: Locale.getDefault().language
        if (lang != lastLang) pushStrings(lang)
    }

    @JvmStatic
    fun log(): String = if (started) cmd("log") ?: "" else ""

    @JvmStatic
    fun compat(): String = if (started) cmd("compat") ?: "" else ""

    @JvmStatic
    fun clearLog() {
        if (started) cmd("logclear")
    }

    @JvmStatic
    fun glassResync() {
        if (started) cmd("glass:resync")
    }

    /** Live update while a glass slider is being dragged. */
    @JvmStatic
    fun live(key: String, value: Int) {
        if (started) cmd("live:$key=$value")
    }

    @JvmStatic
    fun liveEnd() {
        if (started) cmd("live:end")
        lastCfg = null
        refresh()
    }

    /** Native preview card from the engine, or null when unavailable/lite. */
    @JvmStatic
    fun preview(context: Context, list: Boolean = false): View? {
        if (!started) return null
        return try {
            val cls = bridgeClass ?: return null
            val method = cls.getMethod(if (list) "previewList" else "preview", Context::class.java)
            method.invoke(null, context) as? View
        } catch (t: Throwable) {
            null
        }
    }

    private fun cmd(text: String): String? {
        return try {
            val m = cmdMethod ?: return null
            m.invoke(null, text)?.toString()
        } catch (t: Throwable) {
            android.util.Log.w("ExInuIosEngine", "cmd failed: ${text.take(40)}", t)
            null
        }
    }

    /** Applies the current diagnostic logging preference (off by default). */
    @JvmStatic
    fun syncLogging() {
        cmd(if (ExInuConfig.iosEngineLog) "log:on" else "log:off")
    }

    private fun bool(v: Boolean) = if (v) 1 else 0

    private fun buildCfg(): String {
        val fast = ExInuConfig.hyperFastMode
        val on = { v: Boolean -> bool(!fast && v) }
        val values = linkedMapOf(
            "scrolling" to bool(!fast && ExInuConfig.iosLegacyScrolling),
            "margin" to ExInuConfig.iosSafeMargin,
            "x_idx" to ExInuConfig.iosBubbleXIdx,
            "y_idx" to ExInuConfig.iosBubbleYIdx,
            "bubble" to on(ExInuConfig.iosHeaderCapsule),
            "adaptive" to bool(!fast && ExInuConfig.iosBubbleAdaptive),
            "glass" to on(ExInuConfig.iosBubbleGlass),
            "pad_idx" to ExInuConfig.iosBubblePadIdx,
            "glare" to if (fast) 2 else ExInuConfig.iosGlareV4,
            "perf_quality" to if (fast) 3 else ExInuConfig.iosPerfQuality,
            "liquid" to if (fast) 0 else ExInuConfig.iosLiquidIdx,
            "ios_glass" to on(ExInuConfig.iosLiquidGlass),
            "glass_refract" to ExInuConfig.iosGlassRefract,
            "glass_optics" to ExInuConfig.iosGlassOptics,
            "glass_tint" to ExInuConfig.iosGlassTint,
            "glass_blur" to ExInuConfig.iosGlassBlur,
            "glass_vibrance" to ExInuConfig.iosGlassVibrance,
            "glass_rim" to ExInuConfig.iosGlassRim,
            "glass_light" to ExInuConfig.iosGlassLight,
            "glass_fringe" to ExInuConfig.iosGlassFringe,
            "press_on" to on(ExInuConfig.iosPress),
            "badge" to on(ExInuConfig.iosUnreadBadge && ExInuConfig.iosHeaderCapsule),
            "ios_fade" to on(ExInuConfig.iosFade),
            "pfade" to on(ExInuConfig.iosBubbleProfileFade),
            "ios_chat_enter" to on(ExInuConfig.iosChatEnter),
            "ios_search_bar" to on(ExInuConfig.iosSearchBar),
            "ios_profile_open" to on(ExInuConfig.iosProfileOpen),
            "ios_selection" to on(ExInuConfig.iosSelection),
            // Native ExInu iOS chats header replaces the engine's dialogs header hooks to
            // avoid duplicate top menus and crashes on chat open.
            "ios_dialogs_header" to bool(!fast && ExInuConfig.iosDialogsHeader && !ExInuConfig.iosChatsHeader),
            "ios_bot_glass" to on(ExInuConfig.iosBotGlass),
            "ios_bot_liquid" to on(ExInuConfig.iosBotLiquid),
            "ios_edge_effect" to on(ExInuConfig.iosEdgeEffect),
            "ios_panel_dots" to on(ExInuConfig.iosPanelDots),
            "ios_dialogs_buttons" to bool(!fast && ExInuConfig.iosDialogsButtons && !ExInuConfig.iosChatsHeader),
            "ios_dialogs_selection" to on(ExInuConfig.iosDialogsSelection),
            "hide_gift" to bool(ExInuConfig.iosHideGift),
            "ios_tab_lens" to on(ExInuConfig.iosTabLens)
        )
        return values.entries.joinToString(";") { "${it.key}=${it.value}" }
    }

    private fun pushStrings(language: String) {
        val table = engineStrings[language] ?: engineStrings["en"]!!
        val json = JSONObject()
        for ((k, v) in table) json.put("engine.$k", v)
        val line = "strings:" + json.toString()
        if (cmd(line) != null) lastLang = language
    }

    private val engineStrings: Map<String, Map<String, String>> = mapOf(
        "en" to mapOf(
            "cancel" to "Cancel", "done" to "Done", "edit" to "Edit",
            "selected" to "%d Selected", "chats_selected.one" to "%d Chat Selected",
            "chats_selected.other" to "%d Chats Selected", "chats_selected.few" to "%d Chats Selected",
            "chats_selected.many" to "%d Chats Selected", "chats_selected.two" to "%d Chats Selected",
            "clear_channel" to "Clear Channel", "clear_chat" to "Clear Chat",
            "download_first" to "Download the file first to share it",
            "tags_hint_title" to "Add tags", "tags_hint_rest" to "to your Saved Messages",
            "unpin_from_top" to "Unpin from top", "plural_rule" to "en"
        ),
        "fa" to mapOf(
            "cancel" to "لغو", "done" to "تأیید", "edit" to "ویرایش",
            "selected" to "%d انتخاب‌شده", "chats_selected.one" to "یک گفتگو انتخاب شد",
            "chats_selected.other" to "%d گفتگو انتخاب شد", "chats_selected.few" to "%d گفتگو انتخاب شد",
            "chats_selected.many" to "%d گفتگو انتخاب شد", "chats_selected.two" to "دو گفتگو انتخاب شد",
            "clear_channel" to "پاک‌کردن کانال", "clear_chat" to "پاک‌کردن گفتگو",
            "download_first" to "ابتدا فایل را دانلود کنید تا بتوانید به اشتراک بگذارید",
            "tags_hint_title" to "افزودن برچسب", "tags_hint_rest" to "به پیام‌های ذخیره‌شده شما",
            "unpin_from_top" to "برداشتن از بالا", "plural_rule" to "other"
        ),
        "ar" to mapOf(
            "cancel" to "إلغاء", "done" to "تم", "edit" to "تعديل",
            "selected" to "%d محدد", "chats_selected.one" to "محادثة محددة (%d)",
            "chats_selected.other" to "%d محادثة محددة", "chats_selected.few" to "%d محادثات محددة",
            "chats_selected.many" to "%d محادثة محددة", "chats_selected.two" to "محادثتان محددتان (%d)",
            "clear_channel" to "مسح القناة", "clear_chat" to "مسح المحادثة",
            "download_first" to "نزّل الملف أول عشان تقدر تشاركه",
            "tags_hint_title" to "أضف وسوماً", "tags_hint_rest" to "إلى رسائلك المحفوظة",
            "unpin_from_top" to "إلغاء التثبيت من الأعلى", "plural_rule" to "ar"
        ),
        "ru" to mapOf(
            "cancel" to "Отмена", "done" to "Готово", "edit" to "Изм.",
            "selected" to "Выбрано: %d", "chats_selected.one" to "Выбран %d чат",
            "chats_selected.other" to "Выбрано %d чатов", "chats_selected.few" to "Выбрано %d чата",
            "chats_selected.many" to "Выбрано %d чатов", "chats_selected.two" to "Выбрано %d чата",
            "clear_channel" to "Очистить канал", "clear_chat" to "Очистить",
            "download_first" to "Сначала скачайте файл, чтобы поделиться им",
            "tags_hint_title" to "Добавьте теги", "tags_hint_rest" to "в «Избранное»",
            "unpin_from_top" to "Открепить сверху", "plural_rule" to "ru"
        )
    )
}
