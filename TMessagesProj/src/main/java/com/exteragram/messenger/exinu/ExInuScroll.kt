/*
 * ExInuGram: smooth iOS-like fling deceleration for stock RecyclerListView.
 * Reflection is best-effort and fully guarded: any mismatch falls back to stock scrolling.
 */

package com.exteragram.messenger.exinu

import android.view.ViewConfiguration
import androidx.recyclerview.widget.RecyclerView
import java.lang.reflect.Field

object ExInuScroll {
    private const val IOS_FRICTION = 0.0085f

    private val viewFlingerField: Field? by lazy { findField(RecyclerView::class.java, "mViewFlinger") }
    private val scrollerField: Field? by lazy {
        runCatching {
            val cls = Class.forName("androidx.recyclerview.widget.RecyclerView\$ViewFlinger")
            findField(cls, "mScroller")
        }.getOrNull()
    }
    private val scrollerXField: Field? by lazy {
        runCatching { findField(Class.forName("android.widget.OverScroller"), "mScrollerX") }.getOrNull()
    }
    private val scrollerYField: Field? by lazy {
        runCatching { findField(Class.forName("android.widget.OverScroller"), "mScrollerY") }.getOrNull()
    }
    private val frictionField: Field? by lazy {
        runCatching {
            val cls = Class.forName("android.widget.OverScroller\$SplineOverScroller")
            findField(cls, "mFlingFriction", "mFriction")
        }.getOrNull()
    }

    private var lastAppliedFor: RecyclerView? = null
    private var lastAppliedEnabled = false

    @JvmStatic
    fun applyFriction(recyclerView: RecyclerView) {
        val enabled = ExInuConfig.smoothScroll
        if (lastAppliedFor === recyclerView && lastAppliedEnabled == enabled) return
        try {
            val flinger = viewFlingerField?.get(recyclerView) ?: return
            val scroller = scrollerField?.get(flinger) ?: return
            val friction = frictionField ?: return
            val value = if (enabled) IOS_FRICTION else ViewConfiguration.getScrollFriction()
            scrollerXField?.get(scroller)?.let { friction.setFloat(it, value) }
            scrollerYField?.get(scroller)?.let { friction.setFloat(it, value) }
            lastAppliedFor = recyclerView
            lastAppliedEnabled = enabled
        } catch (_: Throwable) {
            // Reflection target differs on this RecyclerView/Android build: stock scrolling still works.
        }
    }

    private fun findField(cls: Class<*>, vararg names: String): Field? {
        var current: Class<*>? = cls
        while (current != null) {
            for (name in names) {
                try {
                    return current.getDeclaredField(name).apply { isAccessible = true }
                } catch (_: NoSuchFieldException) {
                }
            }
            current = current.superclass
        }
        return null
    }
}
