/*
 * ExInuGram: bootstrapper for the original iOS Experience DEX engine.
 *
 * The whole engine (header capsule, liquid glass, tab lens, hooks, settings rows)
 * lives in assets/ios_experience.dex (com.itsrin.iosexp.core.Bridge, v2.0.0).
 * This class only extracts/verifies the dex, loads it, pushes settings/strings
 * through Bridge.cmd() and runs the settings poller. No native UI emulation.
 */

package com.exteragram.messenger.exinu.iosexp

import android.content.Context
import android.system.Os
import android.util.Log
import android.view.View
import dalvik.system.DexClassLoader
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.ApplicationLoader
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.TreeSet
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock

object iOSExpEngine {
    private const val TAG = "iOSExperience"
    private const val DEX_ASSET = "ios_experience.dex"
    private const val DEX_SHA1 = "3f274b68a04ac894631a518baee0a07f1588d06a"
    private const val ENGINE_CLASS = "com.itsrin.iosexp.core.Bridge"
    private const val VERSION = "2.0.0"

    private const val POLL_FAST = 0.4
    private const val POLL_IDLE = 2.0
    private const val POLL_FAST_WINDOW = 60.0
    private const val POLL_WARM_WINDOW = 300.0
    private const val POLL_SLOW = 8.0

    @Volatile
    private var bridge: Class<*>? = null

    @Volatile
    var running: Boolean = false
        private set

    private var loader: DexClassLoader? = null
    private var appContext: Context? = null
    private var dexPath: String? = null

    private val cmdLock = Any()
    private var cmdMethod: java.lang.reflect.Method? = null
    private var lastCfg: String? = null
    private var lastStrings: String? = null
    private var lastChain: List<String>? = null
    private val live = HashMap<String, Int>()

    @Volatile
    private var pollThread: Thread? = null

    @Volatile
    private var stopRequested = false

    @Volatile
    private var fastUntil = 0.0

    private val wakeLock = ReentrantLock()
    private val wakeSignal = wakeLock.newCondition()

    @Volatile
    private var previewNote: String = ""

    private var localeTables: Map<String, Map<String, Any>>? = null

    // -- dex ----------------------------------------------------------------------------------------------------
    private fun sha1(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-1")
        val digest = md.digest(bytes)
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) sb.append("%02x".format(b.toInt() and 0xFF))
        return sb.toString()
    }

    private fun sha1(file: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        val digest = md.digest()
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) sb.append("%02x".format(b.toInt() and 0xFF))
        return sb.toString()
    }

    private fun findDex(context: Context): String? {
        return try {
            val folder = File(context.filesDir, "iosexp")
            val path = File(folder, "iOSExp-${DEX_SHA1.take(10)}.dex")
            if (path.exists()) {
                try {
                    if (sha1(path) == DEX_SHA1) return path.absolutePath
                    Log.w(TAG, "cached dex failed integrity check: rewriting")
                } catch (t: Throwable) {
                    Log.w(TAG, "cached dex check failed", t)
                }
            }
            val data = context.assets.open(DEX_ASSET).use { it.readBytes() }
            if (sha1(data) != DEX_SHA1) {
                Log.e(TAG, "embedded dex is corrupted")
                return null
            }
            if (!folder.exists() && !folder.mkdirs()) {
                Log.e(TAG, "dex folder could not be created")
                return null
            }
            val tmp = File(folder, path.name + ".tmp")
            FileOutputStream(tmp).use { out ->
                out.write(data)
                out.flush()
                try {
                    out.fd.sync()
                } catch (_: Throwable) {
                }
            }
            if (path.exists()) path.delete()
            if (!tmp.renameTo(path)) {
                tmp.copyTo(path, overwrite = true)
                tmp.delete()
            }
            val files = folder.listFiles()
            if (files != null) {
                for (f in files) {
                    if (f.name.startsWith("iOSExp-") && f.name.endsWith(".dex") && f.name != path.name) {
                        try {
                            f.delete()
                        } catch (_: Throwable) {
                        }
                    }
                }
            }
            path.absolutePath
        } catch (t: Throwable) {
            Log.e(TAG, "dex extract failed", t)
            null
        }
    }

    private fun load(context: Context): Boolean {
        val ctx = context.applicationContext ?: context
        val path = findDex(ctx) ?: run {
            Log.e(TAG, "dex or context not found")
            return false
        }
        try {
            File(path).setReadOnly()
        } catch (_: Throwable) {
        }
        try {
            Os.chmod(path, 292) // 0444
        } catch (_: Throwable) {
        }
        try {
            val dexLoader = DexClassLoader(path, ctx.getDir("dex_opt", 0).absolutePath, null, ctx.classLoader)
            loader = dexLoader
            appContext = ctx
            dexPath = path
            val bridgeClass = dexLoader.loadClass(ENGINE_CLASS)
            bridgeClass.getMethod("init", Context::class.java, String::class.java).invoke(null, ctx, path)
            bridge = bridgeClass
            val version = cmd("version")
            Log.i(TAG, "version=$version")
            if (version != VERSION) {
                Log.e(TAG, "engine ${version.ifEmpty { "?" }} does not match expected $VERSION: not started")
                unload()
                return false
            }
            return true
        } catch (t: Throwable) {
            Log.e(TAG, "engine init failed", t)
            unload()
            return false
        }
    }

    // -- protocol -----------------------------------------------------------------------------------------------
    @JvmStatic
    fun cmd(text: String): String {
        if (bridge == null) return ""
        return try {
            synchronized(cmdLock) {
                val b = bridge ?: return ""
                if (cmdMethod == null) {
                    cmdMethod = b.getMethod("cmd", String::class.java)
                }
                val result = cmdMethod!!.invoke(null, text)
                if (result == null) "" else result.toString()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "cmd failed", t)
            ""
        }
    }

    // -- settings -----------------------------------------------------------------------------------------------
    private fun readSettings(): LinkedHashMap<String, Int> {
        val v = LinkedHashMap<String, Int>()
        v["scrolling"] = if (IosExpPrefs.getBool(IosExpSettings.SCROLLING_ENABLED, true)) 1 else 0
        v["margin"] = IosExpPrefs.getInt(IosExpSettings.SAFE_MARGIN, 12)
        v["x_idx"] = IosExpPrefs.getInt(IosExpSettings.X_IDX, 3)
        v["y_idx"] = IosExpPrefs.getInt(IosExpSettings.Y_IDX, 4)
        v["bubble"] = if (IosExpPrefs.getBool(IosExpSettings.BUBBLE_ENABLED, true)) 1 else 0
        v["adaptive"] = if (IosExpPrefs.getBool(IosExpSettings.BUBBLE_ADAPTIVE, true)) 1 else 0
        v["glass"] = if (IosExpPrefs.getBool(IosExpSettings.BUBBLE_GLASS, true)) 1 else 0
        v["pad_idx"] = IosExpPrefs.getInt(IosExpSettings.BUBBLE_PAD, 2)
        v["glare"] = IosExpPrefs.getInt(IosExpSettings.GLARE_V4, 0).coerceIn(0, 4)
        v["perf_quality"] = IosExpPrefs.getInt(IosExpSettings.PERF_QUALITY, 0).coerceIn(0, 3)
        v["liquid"] = IosExpPrefs.getInt(IosExpSettings.LIQUID_IDX, 0).coerceIn(0, 3)
        v["ios_glass"] = if (IosExpPrefs.getBool(IosExpSettings.LIQUID_GLASS, true)) 1 else 0
        v["glass_refract"] = IosExpPrefs.getInt(IosExpSettings.GLASS_REFRACT, 100).coerceIn(40, 180)
        v["glass_optics"] = IosExpPrefs.getInt(IosExpSettings.GLASS_OPTICS, 100).coerceIn(0, 150)
        v["glass_tint"] = IosExpPrefs.getInt(IosExpSettings.GLASS_TINT, 30).coerceIn(10, 100)
        v["glass_blur"] = IosExpPrefs.getInt(IosExpSettings.GLASS_BLUR, 0).coerceIn(0, 100)
        v["glass_vibrance"] = IosExpPrefs.getInt(IosExpSettings.GLASS_VIBRANCE, 100).coerceIn(0, 150)
        v["glass_rim"] = IosExpPrefs.getInt(IosExpSettings.GLASS_RIM, 100).coerceIn(0, 200)
        v["glass_light"] = IosExpPrefs.getInt(IosExpSettings.GLASS_LIGHT, 0).coerceIn(0, 4)
        v["glass_fringe"] = IosExpPrefs.getInt(IosExpSettings.GLASS_FRINGE, 0).coerceIn(0, 2)
        v["press_on"] = if (IosExpPrefs.getBool(IosExpSettings.PRESS, true)) 1 else 0
        val badge = IosExpPrefs.getBool(IosExpSettings.UNREAD_BADGE, true) &&
                IosExpPrefs.getBool(IosExpSettings.BUBBLE_ENABLED, true)
        v["badge"] = if (badge) 1 else 0
        v["ios_fade"] = if (IosExpPrefs.getBool(IosExpSettings.FADE, true)) 1 else 0
        v["pfade"] = if (IosExpPrefs.getBool(IosExpSettings.BUBBLE_PROFILE_FADE, true)) 1 else 0
        v["ios_chat_enter"] = if (IosExpPrefs.getBool(IosExpSettings.CHAT_ENTER, false)) 1 else 0
        v["ios_search_bar"] = if (IosExpPrefs.getBool(IosExpSettings.SEARCH_BAR, true)) 1 else 0
        v["ios_profile_open"] = if (IosExpPrefs.getBool(IosExpSettings.PROFILE_OPEN, true)) 1 else 0
        v["ios_selection"] = if (IosExpPrefs.getBool(IosExpSettings.SELECTION, true)) 1 else 0
        v["ios_dialogs_header"] = if (IosExpPrefs.getBool(IosExpSettings.DIALOGS_HEADER, true)) 1 else 0
        v["ios_bot_glass"] = if (IosExpPrefs.getBool(IosExpSettings.BOT_GLASS, true)) 1 else 0
        v["ios_dialogs_buttons"] = if (IosExpPrefs.getBool(IosExpSettings.DIALOGS_BUTTONS, true)) 1 else 0
        v["ios_dialogs_selection"] = if (IosExpPrefs.getBool(IosExpSettings.DIALOGS_SELECTION, true)) 1 else 0
        v["hide_gift"] = if (IosExpPrefs.getBool(IosExpSettings.HIDE_GIFT, true)) 1 else 0
        v["ios_tab_lens"] = if (IosExpPrefs.getBool(IosExpSettings.TAB_LENS, true)) 1 else 0
        return v
    }

    @JvmStatic
    fun pushSettings(overrides: Map<String, Int>? = null) {
        if (bridge == null) return
        synchronized(cmdLock) {
            val values = readSettings()
            synchronized(live) {
                values.putAll(live)
            }
            if (overrides != null) values.putAll(overrides)
            val line = "cfg:" + values.entries.sortedBy { it.key }.joinToString(";") { "${it.key}=${it.value}" }
            if (line != lastCfg) {
                lastCfg = line
                cmd(line)
            }
        }
    }

    @JvmStatic
    fun liveSet(key: String, amount: Int) {
        synchronized(live) {
            live[key] = amount
        }
        cmd("live:$key=$amount")
    }

    @JvmStatic
    fun liveEnd() {
        synchronized(live) {
            live.clear()
        }
        cmd("live:end")
    }

    @JvmStatic
    fun boost() {
        fastUntil = nowSeconds() + POLL_FAST_WINDOW
        wake()
    }

    private fun wake() {
        wakeLock.lock()
        try {
            wakeSignal.signalAll()
        } finally {
            wakeLock.unlock()
        }
    }

    private fun nowSeconds(): Double = System.nanoTime() / 1_000_000_000.0

    private fun pollInterval(now: Double, fastUntil: Double): Double {
        if (now < fastUntil) return POLL_FAST
        if (now < fastUntil + POLL_WARM_WINDOW) return POLL_IDLE
        return POLL_SLOW
    }

    private fun pollLoop() {
        fastUntil = maxOf(fastUntil, nowSeconds())
        while (!stopRequested) {
            val interval = pollInterval(nowSeconds(), fastUntil)
            wakeLock.lock()
            try {
                if (!stopRequested) {
                    try {
                        wakeSignal.await((interval * 1000.0).toLong().coerceAtLeast(1L), TimeUnit.MILLISECONDS)
                    } catch (_: InterruptedException) {
                    }
                }
            } finally {
                wakeLock.unlock()
            }
            if (stopRequested) break
            try {
                pushSettings()
                pushStrings()
            } catch (t: Throwable) {
                Log.w(TAG, "settings poll failed", t)
            }
        }
    }

    // -- localization -------------------------------------------------------------------------------------------
    private fun languageChain(): List<String> {
        val chain = ArrayList<String>()
        val selected = IosExpPrefs.getLanguage()
        if (selected.isNotEmpty()) chain.add(selected)
        try {
            val locale = Locale.getDefault()
            val language = locale.language ?: ""
            val country = locale.country ?: ""
            if (language.isNotEmpty() && country.isNotEmpty()) chain.add("${language}_$country")
            if (language.isNotEmpty()) chain.add(language)
        } catch (_: Throwable) {
        }
        chain.add("en")
        return chain
    }

    private fun loadTables(context: Context): Map<String, Map<String, Any>> {
        localeTables?.let { return it }
        val result = HashMap<String, Map<String, Any>>()
        try {
            val text = context.assets.open("iosexp_locales.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            val codes = root.keys()
            while (codes.hasNext()) {
                val code = codes.next()
                val obj = root.optJSONObject(code) ?: continue
                val map = HashMap<String, Any>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = obj.opt(key)
                    if (value is String) {
                        map[key] = value
                    } else if (value is JSONArray) {
                        val list = ArrayList<String>()
                        for (i in 0 until value.length()) {
                            val item = value.opt(i)
                            if (item is String) list.add(item)
                        }
                        map[key] = list
                    }
                }
                result[code] = map
            }
        } catch (t: Throwable) {
            Log.w(TAG, "locales could not be read", t)
        }
        localeTables = result
        return result
    }

    private fun tableChain(context: Context): List<Map<String, Any>> {
        val tables = loadTables(context)
        val out = ArrayList<Map<String, Any>>()
        for (code in languageChain()) {
            val table = tables[code]
            if (table != null) out.add(table)
        }
        return out
    }

    private fun lookupString(chain: List<Map<String, Any>>, key: String): String {
        for (table in chain) {
            val value = table[key]
            if (value is String) return value
        }
        return key
    }

    private fun lookupItems(chain: List<Map<String, Any>>, key: String): List<String> {
        for (table in chain) {
            val value = table[key]
            if (value is List<*>) {
                val out = ArrayList<String>()
                for (item in value) if (item is String) out.add(item)
                return out
            }
        }
        return emptyList()
    }

    private fun currentContext(): Context? = appContext ?: ApplicationLoader.applicationContext

    @JvmStatic
    fun text(key: String): String {
        val ctx = currentContext() ?: return key
        return lookupString(tableChain(ctx), key)
    }

    @JvmStatic
    fun items(key: String): List<String> {
        val ctx = currentContext() ?: return emptyList()
        return lookupItems(tableChain(ctx), key)
    }

    @JvmStatic
    fun effectiveLanguage(): String {
        val selected = IosExpPrefs.getLanguage()
        if (selected.isNotEmpty()) return selected
        for (code in languageChain()) {
            if (code == "ar" || code == "en" || code == "ru") return code
        }
        return "en"
    }

    private fun appendJsonString(sb: StringBuilder, value: String) {
        sb.append('"')
        for (c in value) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> {
                    val code = c.code
                    if (code < 0x20 || code > 0x7E) {
                        sb.append("\\u%04x".format(code))
                    } else {
                        sb.append(c)
                    }
                }
            }
        }
        sb.append('"')
    }

    private fun engineStringsJson(chain: List<Map<String, Any>>): String {
        val keys = TreeSet<String>()
        for (table in chain) {
            for ((key, value) in table) {
                if (key.startsWith("engine.") && value is String) keys.add(key)
            }
        }
        val sb = StringBuilder("{")
        var first = true
        for (key in keys) {
            if (!first) sb.append(',')
            first = false
            appendJsonString(sb, key)
            sb.append(':')
            appendJsonString(sb, lookupString(chain, key))
        }
        sb.append('}')
        return sb.toString()
    }

    @JvmStatic
    fun pushStrings() {
        if (bridge == null) return
        val chain = languageChain()
        if (lastStrings != null && chain == lastChain) return
        val ctx = currentContext() ?: return
        val line = "strings:" + engineStringsJson(tableChain(ctx))
        synchronized(cmdLock) {
            lastChain = chain
            if (line != lastStrings) {
                lastStrings = line
                cmd(line)
            }
        }
    }

    // -- preview ------------------------------------------------------------------------------------------------
    @JvmStatic
    fun preview(context: Context): View? = previewInternal(context, false)

    @JvmStatic
    fun previewList(context: Context): View? = previewInternal(context, true)

    // -- DEX settings rows --------------------------------------------------------------------------------------
    @JvmStatic
    fun front(context: Context, spec: String, listener: View.OnClickListener): View? = try {
        bridge?.getMethod("front", Context::class.java, String::class.java, View.OnClickListener::class.java)
            ?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "front failed", t)
        null
    }

    @JvmStatic
    fun links(context: Context, spec: String, listener: View.OnClickListener): View? = try {
        bridge?.getMethod("links", Context::class.java, String::class.java, View.OnClickListener::class.java)
            ?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "links failed", t)
        null
    }

    @JvmStatic
    fun prefs(context: Context, spec: String, listener: View.OnClickListener): View? = try {
        bridge?.getMethod("prefs", Context::class.java, String::class.java, View.OnClickListener::class.java)
            ?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "prefs failed", t)
        null
    }

    @JvmStatic
    fun toggle(context: Context, spec: String, listener: android.widget.CompoundButton.OnCheckedChangeListener): View? = try {
        bridge?.getMethod(
            "toggle", Context::class.java, String::class.java,
            android.widget.CompoundButton.OnCheckedChangeListener::class.java
        )?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "toggle failed", t)
        null
    }

    @JvmStatic
    fun choice(context: Context, spec: String, listener: android.widget.SeekBar.OnSeekBarChangeListener): View? = try {
        bridge?.getMethod(
            "choice", Context::class.java, String::class.java,
            android.widget.SeekBar.OnSeekBarChangeListener::class.java
        )?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "choice failed", t)
        null
    }

    @JvmStatic
    fun slider(context: Context, spec: String, listener: android.widget.SeekBar.OnSeekBarChangeListener): View? = try {
        bridge?.getMethod(
            "slider", Context::class.java, String::class.java,
            android.widget.SeekBar.OnSeekBarChangeListener::class.java
        )?.invoke(null, context, spec, listener) as? View
    } catch (t: Throwable) {
        Log.w(TAG, "slider failed", t)
        null
    }

    @JvmStatic
    fun choose(
        context: Context,
        anchor: View?,
        title: String,
        items: String,
        current: String,
        listener: android.widget.SeekBar.OnSeekBarChangeListener
    ) {
        try {
            bridge?.getMethod(
                "choose", Context::class.java, View::class.java, String::class.java,
                String::class.java, String::class.java,
                android.widget.SeekBar.OnSeekBarChangeListener::class.java
            )?.invoke(null, context, anchor, title, items, current, listener)
        } catch (t: Throwable) {
            Log.w(TAG, "choose failed", t)
        }
    }

    @JvmStatic
    fun group(context: Context, open: Boolean): View? = try {
        bridge?.getMethod("group", Context::class.java, String::class.java)
            ?.invoke(null, context, if (open) "1" else "0") as? View
    } catch (t: Throwable) {
        Log.w(TAG, "group failed", t)
        null
    }

    @JvmStatic
    fun groupAdd(group: View, child: View) {
        try {
            bridge?.getMethod("groupAdd", View::class.java, View::class.java)?.invoke(null, group, child)
        } catch (t: Throwable) {
            Log.w(TAG, "groupAdd failed", t)
        }
    }

    @JvmStatic
    fun setOpen(group: View, open: Boolean, animate: Boolean) {
        try {
            bridge?.getMethod("setOpen", View::class.java, String::class.java, String::class.java)
                ?.invoke(null, group, if (open) "1" else "0", if (animate) "1" else "0")
        } catch (t: Throwable) {
            Log.w(TAG, "setOpen failed", t)
        }
    }

    @JvmStatic
    fun sliderTo(view: View, index: Int) {
        try {
            bridge?.getMethod("sliderTo", View::class.java, String::class.java)?.invoke(null, view, index.toString())
        } catch (t: Throwable) {
            Log.w(TAG, "sliderTo failed", t)
        }
    }

    @JvmStatic
    fun choiceTo(view: View, index: Int) {
        try {
            bridge?.getMethod("choiceTo", View::class.java, String::class.java)?.invoke(null, view, index.toString())
        } catch (t: Throwable) {
            Log.w(TAG, "choiceTo failed", t)
        }
    }

    @JvmStatic
    fun frontError(): String = cmd("fronterr")

    @JvmStatic
    fun prefsError(): String = cmd("prefserr")

    @JvmStatic
    fun linksError(): String = cmd("linkserr")

    private fun previewInternal(context: Context, list: Boolean): View? {
        previewNote = ""
        val b = bridge
        if (b == null || !running || appContext == null) {
            previewNote = "engine not running"
            return null
        }
        return try {
            val method = b.getMethod(if (list) "previewList" else "preview", Context::class.java)
            val view = method.invoke(null, context) as? View
            if (view == null) {
                previewNote = bridgePreviewError().ifEmpty { "no view and no reason" }
                cmd("note:preview missing: " + previewNote.replace("\n", " ").take(200))
            }
            view
        } catch (t: Throwable) {
            previewNote = "call failed: ${t.javaClass.simpleName}: ${t.message}"
            try {
                cmd("note:preview call failed: " + previewNote.replace("\n", " ").take(400))
            } catch (_: Throwable) {
            }
            Log.w(TAG, "preview unavailable", t)
            null
        }
    }

    private fun bridgePreviewError(): String {
        val b = bridge ?: return ""
        return try {
            b.getMethod("previewError").invoke(null)?.toString() ?: ""
        } catch (t: Throwable) {
            "previewError failed: $t"
        }
    }

    @JvmStatic
    fun previewError(): String = previewNote.ifEmpty { bridgePreviewError() }

    // -- lifecycle ----------------------------------------------------------------------------------------------
    @JvmStatic
    fun start(context: Context): Boolean {
        IosExpPrefs.init(context)
        try {
            if (running || pollThread != null) unload()
            if (!load(context)) return false
            pushStrings()
            pushSettings()
            val hooks = cmd("engine:full").toIntOrNull() ?: 0
            running = hooks > 0
            if (running) {
                stopRequested = false
                val thread = Thread(Runnable { pollLoop() }, "iosexp-cfg")
                thread.isDaemon = true
                thread.start()
                pollThread = thread
            } else {
                Log.w(TAG, "engine installed no hooks: the stock header stays")
                unload()
            }
            return running
        } catch (t: Throwable) {
            Log.e(TAG, "engine start failed", t)
            unload()
            return false
        }
    }

    @JvmStatic
    fun unload() {
        running = false
        stopRequested = true
        wake()
        val thread = pollThread
        pollThread = null
        if (thread != null && thread !== Thread.currentThread()) {
            try {
                thread.join(1000)
            } catch (_: InterruptedException) {
            }
        }
        var b: Class<*>? = null
        synchronized(cmdLock) {
            cmdMethod = null
            loader = null
            appContext = null
            dexPath = null
            b = bridge
            bridge = null
            lastCfg = null
            lastStrings = null
            lastChain = null
            synchronized(live) {
                live.clear()
            }
        }
        if (b != null) {
            try {
                b!!.getMethod("unload").invoke(null)
            } catch (t: Throwable) {
                Log.w(TAG, "engine unload failed", t)
            }
        }
    }

    @JvmStatic
    fun log(): String = cmd("log")

    @JvmStatic
    fun clearLog() {
        cmd("logclear")
    }

    @JvmStatic
    fun compat(): String = cmd("compat")

    @JvmStatic
    fun glassResync() {
        cmd("glass:resync")
    }

    @JvmStatic
    fun pushLanguage(language: String?) {
        boost()
        pushStrings()
    }
}
