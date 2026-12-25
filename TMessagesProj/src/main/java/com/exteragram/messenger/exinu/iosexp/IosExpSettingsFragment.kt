/*
 * ExInuGram: iOS Experience settings screen built from the DEX engine's own rows.
 *
 * Every row comes from com.itsrin.iosexp.core.Bridge: the front page (Bridge.front),
 * the links card (Bridge.links), the preferences card (Bridge.prefs), toggles
 * (Bridge.toggle), choices (Bridge.choice/choose), sliders (Bridge.slider) and
 * folding groups (Bridge.group/groupAdd/setOpen). The page only stores values in
 * ExInuConfig/IosExpPrefs and talks to the engine through iOSExpEngine.
 */

package com.exteragram.messenger.exinu.iosexp

import android.content.Context
import android.view.View
import android.widget.CompoundButton
import android.widget.SeekBar
import android.widget.Toast
import com.exteragram.messenger.exinu.iosexp.iOSExpEngine
import com.exteragram.messenger.exinu.preferences.ExInuHubActivity
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.MessagesController
import org.telegram.messenger.UserConfig
import org.telegram.messenger.browser.Browser
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

private const val SEP_FIELD = "\u001f"
private const val SEP_ROW = "\u001d"
private const val ENGINE_VERSION = "2.0.0"

private val FRONT_CARDS = listOf(
    "hub_header" to "menu_edit_appearance",
    "hub_list" to "msg2_chats_add",
    "glass_hub" to "msg_customize",
    "hub_motion" to "msg2_animations",
    "hub_prefs" to "msg2_battery"
)

private val FRONT_LINKS = listOf(
    Triple("link_author", "itsRin", "msg_fave|msg_star|msg_profile"),
    Triple("link_channel", "rPlugin", "msg_channel|msg_channelviews")
)

private val LANGUAGE_NAMES = linkedMapOf(
    "ar" to "\u0627\u0644\u0639\u0631\u0628\u064a\u0629",
    "en" to "English",
    "ru" to "\u0420\u0443\u0441\u0441\u043a\u0438\u0439"
)

private val PERF_ORDER = intArrayOf(3, 0, 1, 2)

private val HUBS = listOf(
    HubDef("hub_header", listOf(
        "bubble_enabled", "unread_badge", "ios_search_bar", "ios_selection", "ios_fade", "hide_gift"
    )),
    HubDef("hub_list", listOf(
        "ios_dialogs_buttons", "ios_dialogs_header", "ios_dialogs_selection", "ios_tab_lens"
    )),
    HubDef("hub_motion", listOf(
        "ios_press", "ios_profile_open", "ios_chat_enter"
    )),
    HubDef("hub_perf", emptyList(), "quality")
)

private data class HubDef(val key: String, val keys: List<String>, val summary: String? = null)
private data class SliderDef(val key: String, val low: Int, val high: Int, val step: Int, val default: Int)
private class SliderHandle(val view: View, val low: Int, val step: Int, val default: Int)

private val GLASS_BARS = listOf(
    SliderDef("glass_refract", 40, 180, 5, 100),
    SliderDef("glass_tint", 10, 100, 5, 30),
    SliderDef("glass_blur", 0, 100, 5, 0),
    SliderDef("glass_rim", 0, 200, 5, 100)
)

private val RANGES = mapOf(
    "glass_preset" to (0 to 4),
    "glass_light" to (0 to 4),
    "glass_fringe" to (0 to 2),
    "glare_v4" to (0 to 4),
    "perf_quality" to (0 to 3),
    "glass_refract" to (40 to 180),
    "glass_optics" to (0 to 150),
    "glass_tint" to (10 to 100),
    "glass_blur" to (0 to 100),
    "glass_vibrance" to (0 to 150),
    "glass_rim" to (0 to 200)
)

private val DEFAULTS_BOOL = linkedMapOf(
    IosExpSettings.BUBBLE_ENABLED to true,
    IosExpSettings.BUBBLE_PROFILE_FADE to true,
    IosExpSettings.LIQUID_GLASS to true,
    IosExpSettings.FADE to true,
    IosExpSettings.DIALOGS_BUTTONS to true,
    IosExpSettings.DIALOGS_HEADER to true,
    IosExpSettings.DIALOGS_SELECTION to true,
    IosExpSettings.HIDE_GIFT to true,
    IosExpSettings.SEARCH_BAR to true,
    IosExpSettings.SELECTION to true,
    IosExpSettings.BOT_GLASS to true,
    IosExpSettings.UNREAD_BADGE to true,
    IosExpSettings.CHAT_ENTER to false,
    IosExpSettings.PROFILE_OPEN to true,
    IosExpSettings.PRESS to true,
    IosExpSettings.TAB_LENS to true
)

private val DEFAULTS_INT = linkedMapOf(
    "glass_refract" to 100,
    "glass_optics" to 100,
    "glass_tint" to 30,
    "glass_blur" to 0,
    "glass_vibrance" to 100,
    "glass_rim" to 100,
    "glass_light" to 0,
    "glass_fringe" to 0,
    "glare_v4" to 0,
    "glass_preset" to 1,
    "perf_quality" to 0
)

private val PRESETS: Map<Int, Map<String, Int>> = mapOf(
    1 to linkedMapOf(
        "glass_refract" to 100, "glass_optics" to 100, "glass_tint" to 30, "glass_blur" to 0,
        "glass_vibrance" to 100, "glass_rim" to 100, "glass_light" to 0, "glass_fringe" to 0, "glare_v4" to 0
    ),
    2 to linkedMapOf(
        "glass_refract" to 120, "glass_optics" to 100, "glass_tint" to 10, "glass_blur" to 0,
        "glass_vibrance" to 100, "glass_rim" to 100, "glass_light" to 0, "glass_fringe" to 0, "glare_v4" to 0
    ),
    3 to linkedMapOf(
        "glass_refract" to 70, "glass_optics" to 60, "glass_tint" to 70, "glass_blur" to 40,
        "glass_vibrance" to 80, "glass_rim" to 70, "glass_light" to 0, "glass_fringe" to 2, "glare_v4" to 0
    ),
    4 to linkedMapOf(
        "glass_refract" to 140, "glass_optics" to 140, "glass_tint" to 20, "glass_blur" to 0,
        "glass_vibrance" to 150, "glass_rim" to 140, "glass_light" to 0, "glass_fringe" to 1, "glare_v4" to 3
    )
)

class IosExpSettingsFragment(private val page: String? = null) : ExInuHubActivity() {

    private var nextIdValue = 7200
    private val clickHandlers = HashMap<Int, (View) -> Unit>()
    private val keepRefs = ArrayList<Any>()

    private var glassChoice: View? = null
    private val glassSliders = LinkedHashMap<String, SliderHandle>()

    private val appCtx: Context
        get() = ApplicationLoader.applicationContext ?: context

    override fun getTitle(): String = when {
        page.isNullOrEmpty() -> getString(R.string.ExinuIosSection)
        else -> iOSExpEngine.text("$page.title")
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        clickHandlers.clear()
        keepRefs.clear()
        glassChoice = null
        glassSliders.clear()
        nextIdValue = 7200
        iOSExpEngine.boost()
        sendHubTitles()

        when (page) {
            null, "" -> fillFront(items)
            "hub_header" -> fillHeader(items)
            "hub_list" -> fillList(items)
            "glass_hub" -> fillGlass(items)
            "hub_motion" -> fillMotion(items)
            "hub_prefs" -> fillPrefs(items)
            "hub_perf" -> fillPerf(items)
            else -> fillFront(items)
        }
    }

    // -- front page ---------------------------------------------------------------------------------------------

    private fun fillFront(items: ArrayList<UItem>) {
        val front = buildFrontView()
        if (front != null) {
            items.add(custom(front, true))
            val links = buildLinksView()
            if (links != null) items.add(custom(links, true)) else addFallbackLinks(items)
            return
        }
        addFallbackHubs(items)
    }

    private fun buildFrontView(): View? {
        val fields = ArrayList<String>()
        fields.add(iOSExpEngine.text("front_title"))
        fields.add("v$ENGINE_VERSION")
        fields.add("stikerpack_54_by_Stickerss2bot")
        fields.add("3")
        fields.add(iOSExpEngine.text("log_copied"))
        fields.add(iOSExpEngine.text("log_copy_failed"))
        for ((alias, icon) in FRONT_CARDS) {
            fields.add(alias)
            fields.add(iOSExpEngine.text("$alias.title"))
            fields.add(icon)
        }
        val listener = View.OnClickListener { view ->
            val alias = view.tag?.toString() ?: return@OnClickListener
            if (alias.isNotEmpty()) openPage(alias)
        }
        keepRefs.add(listener)
        val view = iOSExpEngine.front(appCtx, fields.joinToString(SEP_FIELD), listener)
        if (view == null) {
            iOSExpEngine.cmd("note:front page view not built: " + iOSExpEngine.frontError())
        }
        return view
    }

    private fun buildLinksView(): View? {
        val fields = ArrayList<String>()
        fields.add(iOSExpEngine.text("sec_links"))
        for ((key, username, icon) in FRONT_LINKS) {
            val title = iOSExpEngine.text("$key.title")
            val subtitle = iOSExpEngine.text("$key.subtitle").ifEmpty { "@$username" }
            fields.add(listOf(username, title, subtitle, icon).joinToString(SEP_ROW))
        }
        fields.add(listOf("language", iOSExpEngine.text("language.title"), languageLabel(), "msg_language").joinToString(SEP_ROW))
        val listener = View.OnClickListener { view ->
            val tag = view.tag?.toString() ?: return@OnClickListener
            when {
                tag == "language" -> pickLanguage(view)
                tag.isNotEmpty() -> openUsername(tag, profile = tag == "itsRin")
            }
        }
        keepRefs.add(listener)
        val view = iOSExpEngine.links(appCtx, fields.joinToString(SEP_FIELD), listener)
        if (view == null) {
            iOSExpEngine.cmd("note:links section not built: " + iOSExpEngine.linksError())
        }
        return view
    }

    private fun addFallbackHubs(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("sec_sections")))
        addFallbackHub(items, "hub_header", R.drawable.menu_edit_appearance)
        addFallbackHub(items, "hub_list", R.drawable.msg2_chats_add)
        addFallbackHub(items, "glass_hub", R.drawable.msg_customize)
        addFallbackHub(items, "hub_motion", R.drawable.msg2_animations)
        addFallbackHub(items, "hub_perf", R.drawable.msg2_battery)
        items.add(UItem.asShadow())
        items.add(UItem.asShadow(iOSExpEngine.text("about").format(ENGINE_VERSION)))
    }

    private fun addFallbackHub(items: ArrayList<UItem>, key: String, icon: Int) {
        val id = nextId()
        clickHandlers[id] = { _ -> openPage(key) }
        val def = HUBS.firstOrNull { it.key == key }
        val subtitle = if (def != null) hubSubtitle(def) else iOSExpEngine.text("$key.subtitle")
        items.add(
            uButton(
                id,
                iOSExpEngine.text("$key.title"),
                icon,
                subtext = subtitle.ifEmpty { null },
                searchable = false,
                linkAlias = "iosexp$key"
            )
        )
    }

    private fun addFallbackLinks(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("sec_links")))
        for ((key, username, _) in FRONT_LINKS) {
            val id = nextId()
            clickHandlers[id] = { _ -> openUsername(username, profile = username == "itsRin") }
            val subtitle = iOSExpEngine.text("$key.subtitle").ifEmpty { "@$username" }
            items.add(
                uButton(
                    id,
                    iOSExpEngine.text("$key.title"),
                    subtext = subtitle,
                    searchable = false,
                    linkAlias = "iosexp$username"
                )
            )
        }
    }

    private fun openPage(alias: String) {
        if (alias.isEmpty()) return
        presentFragment(IosExpSettingsFragment(alias))
    }

    private fun languageLabel(): String {
        val language = iOSExpEngine.effectiveLanguage()
        val name = LANGUAGE_NAMES[language] ?: language.uppercase()
        return if (IosExpPrefs.getLanguage().isEmpty()) {
            "$name (${iOSExpEngine.text("language_system")})"
        } else {
            name
        }
    }

    private fun pickLanguage(anchor: View?) {
        val codes = ArrayList<String>()
        codes.add("")
        codes.addAll(LANGUAGE_NAMES.keys.sorted())
        val labels = ArrayList<String>()
        labels.add(iOSExpEngine.text("language_system"))
        for (i in 1 until codes.size) labels.add(LANGUAGE_NAMES[codes[i]] ?: codes[i])
        val selected = IosExpPrefs.getLanguage()
        val current = codes.indexOf(selected).let { if (it < 0) 0 else it }
        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (progress in codes.indices) setLanguage(codes[progress])
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
        keepRefs.add(listener)
        iOSExpEngine.choose(
            appCtx,
            anchor,
            iOSExpEngine.text("language.title"),
            labels.joinToString(SEP_FIELD),
            current.toString(),
            listener
        )
    }

    private fun setLanguage(code: String) {
        IosExpPrefs.setLanguage(code)
        iOSExpEngine.pushStrings()
        refreshPage()
    }

    private fun openUsername(username: String, profile: Boolean) {
        try {
            val controller = MessagesController.getInstance(UserConfig.selectedAccount)
            controller.openByUserName(username, this, if (profile) 0 else 1)
            return
        } catch (_: Throwable) {
        }
        try {
            Browser.openUrl(appCtx, "https://t.me/$username")
        } catch (_: Throwable) {
        }
    }

    // -- hub counts ---------------------------------------------------------------------------------------------

    private fun sendHubTitles() {
        val titles = HUBS.map { iOSExpEngine.text("${it.key}.title") }
        iOSExpEngine.cmd("hubtitles:" + titles.joinToString(SEP_FIELD))
    }

    private fun hubSubtitle(hub: HubDef): String {
        val base = iOSExpEngine.text("${hub.key}.subtitle")
        val extra: String? = when {
            hub.keys.isNotEmpty() -> "%d/%d".format(hub.keys.count { isOn(it) }, hub.keys.size)
            hub.summary == "quality" -> qualityName()
            else -> null
        }
        return if (!extra.isNullOrEmpty()) {
            if (base.isNotEmpty()) "$extra  \u00b7  $base" else extra
        } else {
            base
        }
    }

    private fun qualityName(): String {
        val items = iOSExpEngine.items("perf_quality.items")
        val index = IosExpSettings.getPerfQuality()
        return if (index in items.indices) items[index] else ""
    }

    private fun updateHubCounts(): Boolean {
        var ok = true
        for (hub in HUBS) {
            val title = iOSExpEngine.text("${hub.key}.title")
            val subtitle = hubSubtitle(hub)
            if (iOSExpEngine.cmd("hubcount:$title$SEP_FIELD$subtitle") != "1") ok = false
        }
        return ok
    }

    // -- rows ---------------------------------------------------------------------------------------------------

    private fun custom(view: View, transparent: Boolean): UItem {
        val item = UItem.asCustom(view)
        if (transparent) item.setTransparent(true)
        return item
    }

    private fun nextId(): Int = nextIdValue++

    private fun defaultBool(key: String): Boolean = DEFAULTS_BOOL[key] ?: false

    private fun isOn(key: String): Boolean = IosExpPrefs.getBool(key, defaultBool(key))

    private fun setBool(key: String, value: Boolean) {
        IosExpPrefs.setBool(key, value)
    }

    private fun clampInt(key: String, value: Int): Int {
        val range = RANGES[key] ?: return value
        return value.coerceIn(range.first, range.second)
    }

    private fun setIntRaw(key: String, value: Int) {
        val v = clampInt(key, value)
        when (key) {
            IosExpSettings.GLASS_PRESET -> IosExpSettings.setGlassPresetRaw(v)
            IosExpSettings.GLASS_REFRACT -> IosExpSettings.setGlassRefractRaw(v)
            IosExpSettings.GLASS_OPTICS -> IosExpSettings.setGlassOpticsRaw(v)
            IosExpSettings.GLASS_TINT -> IosExpSettings.setGlassTintRaw(v)
            IosExpSettings.GLASS_BLUR -> IosExpSettings.setGlassBlurRaw(v)
            IosExpSettings.GLASS_VIBRANCE -> IosExpSettings.setGlassVibranceRaw(v)
            IosExpSettings.GLASS_RIM -> IosExpSettings.setGlassRimRaw(v)
            IosExpSettings.GLASS_LIGHT -> IosExpSettings.setGlassLightRaw(v)
            IosExpSettings.GLASS_FRINGE -> IosExpSettings.setGlassFringeRaw(v)
            IosExpSettings.GLARE_V4 -> IosExpSettings.setGlareRaw(v)
            IosExpSettings.PERF_QUALITY -> IosExpSettings.setPerfQuality(v)
            IosExpSettings.SAFE_MARGIN -> IosExpSettings.setSafeMargin(v)
            IosExpSettings.X_IDX -> IosExpSettings.setXIdx(v)
            IosExpSettings.Y_IDX -> IosExpSettings.setYIdx(v)
            IosExpSettings.BUBBLE_PAD -> IosExpSettings.setBubblePad(v)
            IosExpSettings.LIQUID_IDX -> IosExpSettings.setLiquidIdx(v)
            else -> IosExpPrefs.setInt(key, v)
        }
    }

    private fun handleSwitch(key: String, value: Boolean, rebuild: Boolean) {
        val same = isOn(key) == value
        setBool(key, value)
        iOSExpEngine.pushSettings()
        iOSExpEngine.boost()
        if (same) return
        if (rebuild) {
            refreshPage()
        } else if (!updateHubCounts()) {
            refreshPage()
        }
    }

    private fun makeToggleView(
        key: String,
        rebuild: Boolean,
        onChanged: ((Boolean) -> Unit)? = null
    ): View? {
        val title = iOSExpEngine.text("$key.title")
        val subtitle = iOSExpEngine.text("$key.subtitle")
        val initial = isOn(key)
        val listener = CompoundButton.OnCheckedChangeListener { _, checked ->
            if (onChanged != null) onChanged(checked) else handleSwitch(key, checked, rebuild)
        }
        val spec = listOf(title, subtitle, if (initial) "1" else "0").joinToString(SEP_FIELD)
        val view = iOSExpEngine.toggle(appCtx, spec, listener)
        if (view != null) keepRefs.add(listener)
        return view
    }

    private fun addSwitch(
        items: ArrayList<UItem>,
        key: String,
        rebuild: Boolean = false,
        onChanged: ((Boolean) -> Unit)? = null
    ) {
        val view = makeToggleView(key, rebuild, onChanged)
        if (view != null) {
            items.add(custom(view, true))
            return
        }
        val title = iOSExpEngine.text("$key.title")
        val subtitle = iOSExpEngine.text("$key.subtitle")
        val id = nextId()
        clickHandlers[id] = {
            val value = !isOn(key)
            if (onChanged != null) onChanged(value) else handleSwitch(key, value, rebuild)
        }
        items.add(uCheck(id, title, isOn(key), subtitle.ifEmpty { null }, searchable = false))
    }

    private fun addHint(items: ArrayList<UItem>, pageKey: String) {
        val hint = iOSExpEngine.text("$pageKey.hint")
        if (hint.isNotEmpty()) items.add(UItem.asShadow(hint))
    }

    private fun refreshPage() {
        val view = fragmentView ?: return
        view.post {
            if (fragmentView != null) {
                actionBar?.setTitle(getTitle())
                listView.adapter?.update(true)
            }
        }
    }

    private fun toast(message: String) {
        try {
            Toast.makeText(appCtx, message, Toast.LENGTH_SHORT).show()
        } catch (_: Throwable) {
        }
    }

    // -- pages --------------------------------------------------------------------------------------------------

    private fun fillHeader(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("hub_header.title")))
        val preview = iOSExpEngine.preview(appCtx)
        if (preview != null) {
            items.add(custom(preview, true))
            items.add(UItem.asShadow())
        }
        val group = buildBadgeGroup()
        if (group != null) {
            addSwitch(items, IosExpSettings.BUBBLE_ENABLED) { value ->
                if (isOn(IosExpSettings.BUBBLE_ENABLED) == value) return@addSwitch
                setBool(IosExpSettings.BUBBLE_ENABLED, value)
                iOSExpEngine.pushSettings()
                iOSExpEngine.boost()
                updateHubCounts()
                iOSExpEngine.setOpen(group, value, true)
            }
            items.add(custom(group, true))
        } else {
            addSwitch(items, IosExpSettings.BUBBLE_ENABLED, rebuild = true)
            if (isOn(IosExpSettings.BUBBLE_ENABLED)) addSwitch(items, IosExpSettings.UNREAD_BADGE)
        }
        addSwitch(items, IosExpSettings.SEARCH_BAR)
        addSwitch(items, IosExpSettings.SELECTION)
        addSwitch(items, IosExpSettings.FADE)
        addSwitch(items, IosExpSettings.HIDE_GIFT)
        addHint(items, "hub_header")
    }

    private fun buildBadgeGroup(): View? {
        val group = iOSExpEngine.group(appCtx, isOn(IosExpSettings.BUBBLE_ENABLED)) ?: return null
        val row = makeToggleView(IosExpSettings.UNREAD_BADGE, rebuild = false) ?: return null
        iOSExpEngine.groupAdd(group, row)
        return group
    }

    private fun fillList(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("hub_list.title")))
        val preview = iOSExpEngine.previewList(appCtx)
        if (preview != null) {
            items.add(custom(preview, true))
            items.add(UItem.asShadow())
        }
        addSwitch(items, IosExpSettings.DIALOGS_BUTTONS)
        addSwitch(items, IosExpSettings.DIALOGS_HEADER)
        addSwitch(items, IosExpSettings.DIALOGS_SELECTION)
        addSwitch(items, IosExpSettings.TAB_LENS)
        addHint(items, "hub_list")
    }

    private fun fillMotion(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("hub_motion.title")))
        addSwitch(items, IosExpSettings.PRESS)
        addSwitch(items, IosExpSettings.PROFILE_OPEN)
        addSwitch(items, IosExpSettings.CHAT_ENTER)
        addHint(items, "hub_motion")
    }

    private fun fillGlass(items: ArrayList<UItem>) {
        val preview = iOSExpEngine.preview(appCtx)
        if (preview != null) {
            items.add(UItem.asHeader(iOSExpEngine.text("sec_preview")))
            items.add(custom(preview, true))
            items.add(UItem.asShadow())
        } else {
            val reason = iOSExpEngine.previewError()
            if (reason.isNotEmpty()) {
                items.add(UItem.asHeader(iOSExpEngine.text("sec_preview")))
                items.add(UItem.asShadow("Preview unavailable"))
                val limit = minOf(reason.length, 480)
                var start = 0
                while (start < limit) {
                    val end = minOf(limit, start + 60)
                    items.add(UItem.asShadow(reason.substring(start, end)))
                    start += 60
                }
            }
        }
        items.add(UItem.asHeader(iOSExpEngine.text("sec_glass")))
        val group = buildGlassGroup()
        if (group != null) {
            addSwitch(items, IosExpSettings.LIQUID_GLASS) { value ->
                if (isOn(IosExpSettings.LIQUID_GLASS) == value) return@addSwitch
                setBool(IosExpSettings.LIQUID_GLASS, value)
                iOSExpEngine.pushSettings()
                iOSExpEngine.boost()
                updateHubCounts()
                iOSExpEngine.setOpen(group, value, true)
            }
            items.add(custom(group, true))
        } else {
            addSwitch(items, IosExpSettings.LIQUID_GLASS, rebuild = true)
            if (isOn(IosExpSettings.LIQUID_GLASS)) addGlassRows(items)
        }
    }

    private fun buildGlassGroup(): View? {
        val group = iOSExpEngine.group(appCtx, isOn(IosExpSettings.LIQUID_GLASS)) ?: return null
        val choice = makePresetChoice() ?: return null
        glassChoice = choice
        iOSExpEngine.groupAdd(group, choice)
        for (def in GLASS_BARS) {
            val view = makeGlassSlider(def) ?: return null
            iOSExpEngine.groupAdd(group, view)
            glassSliders[def.key] = SliderHandle(view, def.low, def.step, def.default)
        }
        return group
    }

    private fun addGlassRows(items: ArrayList<UItem>) {
        val choice = makePresetChoice()
        if (choice != null) {
            glassChoice = choice
            items.add(custom(choice, true))
        }
        for (def in GLASS_BARS) {
            val view = makeGlassSlider(def) ?: continue
            glassSliders[def.key] = SliderHandle(view, def.low, def.step, def.default)
            items.add(custom(view, true))
        }
    }

    private fun makePresetChoice(): View? {
        val items = iOSExpEngine.items("glass_preset.items")
        if (items.isEmpty()) return null
        val current = IosExpSettings.getGlassPreset()
        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) presetChanged(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
        keepRefs.add(listener)
        val spec = (listOf(iOSExpEngine.text("glass_preset"), current.coerceIn(0, items.lastIndex).toString()) + items)
            .joinToString(SEP_FIELD)
        return iOSExpEngine.choice(appCtx, spec, listener)
    }

    private fun makeGlassSlider(def: SliderDef): View? {
        val current = IosExpSettings.clamp(IosExpSettings.getInt(def.key, def.default), def.low, def.high)
        val latest = intArrayOf((current - def.low) / def.step)
        val sent = intArrayOf(Int.MIN_VALUE)
        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                latest[0] = progress
                if (!fromUser) return
                val amount = def.low + progress * def.step
                if (amount != sent[0]) {
                    sent[0] = amount
                    iOSExpEngine.liveSet(def.key, amount)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val finalValue = def.low + latest[0] * def.step
                setIntRaw(def.key, finalValue)
                IosExpSettings.setGlassPresetRaw(0)
                glassChoice?.let { iOSExpEngine.choiceTo(it, 0) }
                iOSExpEngine.liveEnd()
                iOSExpEngine.pushSettings()
            }
        }
        keepRefs.add(listener)
        val spec = listOf(
            iOSExpEngine.text(def.key),
            def.low.toString(),
            def.high.toString(),
            def.step.toString(),
            current.toString(),
            "%",
            def.default.toString()
        ).joinToString(SEP_FIELD)
        return iOSExpEngine.slider(appCtx, spec, listener)
    }

    private fun presetChanged(index: Int) {
        val preset = index.coerceIn(0, 4)
        IosExpSettings.setGlassPresetRaw(preset)
        val values = PRESETS[preset]
        if (values != null) {
            for ((key, value) in values) setIntRaw(key, value)
            IosExpSettings.setGlassPresetRaw(preset)
            iOSExpEngine.pushSettings()
            iOSExpEngine.boost()
            if (glassSliders.isNotEmpty()) syncGlassSliders() else refreshPage()
        }
    }

    private fun syncGlassSliders() {
        for ((key, handle) in glassSliders) {
            val range = RANGES[key]
            val high = range?.second ?: (handle.low + 1000000)
            val low = range?.first ?: handle.low
            val value = IosExpSettings.clamp(IosExpSettings.getInt(key, handle.default), low, high)
            iOSExpEngine.sliderTo(handle.view, (value - handle.low) / handle.step)
        }
    }

    private fun resetGlass() {
        val values = PRESETS[1] ?: return
        for ((key, value) in values) setIntRaw(key, value)
        IosExpSettings.setGlassPresetRaw(1)
        iOSExpEngine.pushSettings()
        iOSExpEngine.boost()
        if (glassSliders.isNotEmpty()) {
            syncGlassSliders()
            glassChoice?.let { iOSExpEngine.choiceTo(it, 1) }
        } else {
            refreshPage()
        }
        toast(iOSExpEngine.text("glass_reset_done"))
    }

    private fun resetAll() {
        for ((key, value) in DEFAULTS_BOOL) setBool(key, value)
        for ((key, value) in DEFAULTS_INT) setIntRaw(key, value)
        iOSExpEngine.pushSettings()
        iOSExpEngine.boost()
        refreshPage()
        toast(iOSExpEngine.text("reset_all_done"))
    }

    private fun fillPrefs(items: ArrayList<UItem>) {
        val itemsList = iOSExpEngine.items("perf_quality.items")
        val current = IosExpSettings.getPerfQuality()
        val rows = ArrayList<String>()
        for (index in PERF_ORDER) {
            if (index in itemsList.indices) {
                rows.add(
                    listOf(
                        "perf:$index",
                        itemsList[index],
                        if (index == current) "1" else "0",
                        "0"
                    ).joinToString(SEP_ROW)
                )
            }
        }
        val spec = (listOf(iOSExpEngine.text("perf_quality")) + rows).joinToString(SEP_FIELD)
        val listener = View.OnClickListener { view ->
            val rowId = view.tag?.toString() ?: return@OnClickListener
            when {
                rowId == "reset" -> resetAll()
                rowId.startsWith("perf:") -> pickQuality(rowId.substring(5).toIntOrNull() ?: -1)
            }
        }
        keepRefs.add(listener)
        val view = if (rows.isNotEmpty()) iOSExpEngine.prefs(appCtx, spec, listener) else null
        if (view != null) {
            items.add(custom(view, true))
            return
        }
        iOSExpEngine.cmd("note:preferences view not built: " + iOSExpEngine.prefsError())
        items.add(UItem.asHeader(iOSExpEngine.text("hub_prefs.title")))
        items.add(UItem.asHeader(iOSExpEngine.text("perf_quality")))
        addQualityRows(items)
        addHint(items, "hub_prefs")
    }

    private fun fillPerf(items: ArrayList<UItem>) {
        items.add(UItem.asHeader(iOSExpEngine.text("hub_perf.title")))
        addQualityRows(items)
        addHint(items, "hub_perf")
    }

    private fun addQualityRows(items: ArrayList<UItem>) {
        val itemsList = iOSExpEngine.items("perf_quality.items")
        val current = IosExpSettings.getPerfQuality()
        for (index in PERF_ORDER) {
            if (index in itemsList.indices) {
                val id = nextId()
                clickHandlers[id] = { _ -> pickQuality(index) }
                items.add(uButton(id, itemsList[index], accent = index == current, searchable = false))
            }
        }
    }

    private fun pickQuality(index: Int) {
        if (index < 0) return
        if (IosExpSettings.getPerfQuality() == index) return
        IosExpSettings.setPerfQuality(index)
        iOSExpEngine.pushSettings()
        iOSExpEngine.boost()
        refreshPage()
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        clickHandlers[item.id]?.invoke(view)
    }
}
