/*
 * ExInuGram: compatibility entry point for the native iOS Experience port.
 *
 * The old dex/reflection bridge has been removed. Every method now delegates to
 * the native implementation in com.exteragram.messenger.exinu.iosexp.
 */

package com.exteragram.messenger.exinu

import android.content.Context
import android.view.View
import com.exteragram.messenger.exinu.iosexp.GlassPreviewView
import com.exteragram.messenger.exinu.iosexp.IosExpLog
import com.exteragram.messenger.exinu.iosexp.IosExpNative

object ExInuIosEngine {
    val active: Boolean
        get() = true

    @JvmStatic
    fun start(context: Context) {
        IosExpNative.start(context)
    }

    @JvmStatic
    fun refresh() {
        IosExpNative.refresh()
    }

    @JvmStatic
    fun pushLanguage(language: String?) {
        IosExpNative.pushLanguage(language)
    }

    @JvmStatic
    fun log(): String = IosExpLog.read()

    @JvmStatic
    fun compat(): String = IosExpNative.compat()

    @JvmStatic
    fun clearLog() {
        IosExpLog.clear()
    }

    @JvmStatic
    fun glassResync() {
        IosExpNative.refresh()
    }

    @JvmStatic
    fun live(key: String, value: Int) {
        IosExpLog.write("live", "$key=$value")
    }

    @JvmStatic
    fun liveEnd() {
        IosExpNative.refresh()
    }

    @JvmStatic
    fun preview(context: Context, list: Boolean = false): View? = GlassPreviewView(context)

    @JvmStatic
    fun syncLogging() {
        IosExpNative.syncLogging()
    }
}
