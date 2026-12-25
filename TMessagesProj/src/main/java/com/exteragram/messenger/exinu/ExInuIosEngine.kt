/*
 * ExInuGram: compatibility entry point for the iOS Experience DEX engine.
 *
 * Every call delegates to iOSExpEngine, which loads the original
 * com.itsrin.iosexp.core.Bridge DEX (v2.0.0) and talks to it through its
 * string protocol. No native UI emulation lives here.
 */

package com.exteragram.messenger.exinu

import android.content.Context
import android.view.View
import com.exteragram.messenger.exinu.iosexp.iOSExpEngine

object ExInuIosEngine {
    val active: Boolean
        get() = iOSExpEngine.running

    @JvmStatic
    fun start(context: Context) {
        iOSExpEngine.start(context)
    }

    @JvmStatic
    fun refresh() {
        iOSExpEngine.pushSettings()
        iOSExpEngine.pushStrings()
        iOSExpEngine.boost()
    }

    @JvmStatic
    fun pushLanguage(language: String?) {
        iOSExpEngine.pushLanguage(language)
    }

    @JvmStatic
    fun log(): String = iOSExpEngine.log()

    @JvmStatic
    fun compat(): String = iOSExpEngine.compat()

    @JvmStatic
    fun clearLog() {
        iOSExpEngine.clearLog()
    }

    @JvmStatic
    fun glassResync() {
        iOSExpEngine.glassResync()
    }

    @JvmStatic
    fun live(key: String, value: Int) {
        iOSExpEngine.liveSet(key, value)
    }

    @JvmStatic
    fun liveEnd() {
        iOSExpEngine.liveEnd()
    }

    @JvmStatic
    fun preview(context: Context, list: Boolean = false): View? =
        if (list) iOSExpEngine.previewList(context) else iOSExpEngine.preview(context)

    @JvmStatic
    fun syncLogging() {
        // The DEX engine owns its own log; nothing to sync.
    }

    @JvmStatic
    fun pushSettings() {
        iOSExpEngine.pushSettings()
    }

    @JvmStatic
    fun boost() {
        iOSExpEngine.boost()
    }

    @JvmStatic
    fun cmd(text: String): String = iOSExpEngine.cmd(text)
}
