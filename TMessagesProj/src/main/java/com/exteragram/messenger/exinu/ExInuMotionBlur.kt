/*
 * ExInuGram: efficient scroll-driven motion blur (Android 12+ RenderEffect).
 *
 * The old implementation blurred the whole activity decor view on every scroll
 * frame, which forced a full-screen GPU blur each frame and lagged badly.
 * Now only the scrolling list itself is blurred, strength follows scroll
 * velocity, updates are throttled to ~22 fps and the effect clears itself as
 * soon as the fling slows down. No effect is ever attached while idle.
 */

package com.exteragram.messenger.exinu

import android.annotation.TargetApi
import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.view.Choreographer
import android.view.View
import org.telegram.messenger.AndroidUtilities
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

object ExInuMotionBlur {
    private const val UPDATE_INTERVAL_NS = 44_000_000L // ~22 updates per second

    private var targetActivity: Activity? = null
    private var activeView: View? = null
    private var energy = 0f
    private var running = false
    private var lastFrameNanos = 0L
    private var lastApplyNanos = 0L
    private var lastScrollNanos = 0L
    private var appliedRadius = -1f

    private val frameCallback: Choreographer.FrameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            val view = activeView
            if (view == null || Build.VERSION.SDK_INT < 31 || !ExInuConfig.motionBlur || ExInuConfig.motionBlurIntensity <= 0) {
                finish(view)
                return
            }
            val dtMs = if (lastFrameNanos == 0L) 16f else ((frameTimeNanos - lastFrameNanos) / 1_000_000f).coerceIn(8f, 48f)
            lastFrameNanos = frameTimeNanos
            energy *= 0.88f.pow(dtMs / 16f)
            if (energy < 0.04f) {
                finish(view)
                return
            }
            // Throttle RenderEffect updates: re-setting a blur radius every frame is
            // what made the old blur expensive. A few steps per fling look identical.
            if (frameTimeNanos - lastApplyNanos >= UPDATE_INTERVAL_NS) {
                lastApplyNanos = frameTimeNanos
                val maxRadiusDp = 0.35f + ExInuConfig.motionBlurIntensity * 0.045f
                val radius = AndroidUtilities.density * maxRadiusDp * energy
                if (appliedRadius < 0f || abs(radius - appliedRadius) > AndroidUtilities.density * 0.22f) {
                    Api31.setBlur(view, radius)
                    appliedRadius = radius
                }
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    @JvmStatic
    fun attach(activity: Activity) {
        if (Build.VERSION.SDK_INT < 31) return
        targetActivity = activity
    }

    /** Kept for compatibility with older call sites. */
    @JvmStatic
    fun notifyScroll() {
    }

    /** Called from scroll containers with the scrolled view and per-frame delta. */
    @JvmStatic
    fun notifyScroll(view: View, dx: Int, dy: Int) {
        if (Build.VERSION.SDK_INT < 31 || !ExInuConfig.motionBlur || ExInuConfig.motionBlurIntensity <= 0) return
        val now = System.nanoTime()
        val dtMs = if (lastScrollNanos == 0L) 16f else ((now - lastScrollNanos) / 1_000_000f).coerceIn(4f, 60f)
        lastScrollNanos = now
        val speed = sqrt((dx * dx + dy * dy).toFloat()) / dtMs // px per ms
        if (speed < 0.5f) return
        if (activeView !== view) {
            clearEffect(activeView)
            activeView = view
            appliedRadius = -1f
        }
        val boost = (speed / 5.5f).coerceIn(0.22f, 1f)
        energy = max(energy * 0.74f, boost)
        if (!running) {
            running = true
            lastFrameNanos = 0L
            lastApplyNanos = 0L
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    @JvmStatic
    fun detach(activity: Activity?) {
        if (activity != null && targetActivity !== activity) return
        finish(activeView)
        activeView = null
        targetActivity = null
    }

    /** Re-read settings after the user toggles motion blur or changes intensity. */
    @JvmStatic
    fun refresh() {
        finish(activeView)
        activeView = null
    }

    private fun finish(view: View?) {
        if (running) {
            runCatching { Choreographer.getInstance().removeFrameCallback(frameCallback) }
        }
        energy = 0f
        running = false
        lastFrameNanos = 0L
        lastApplyNanos = 0L
        appliedRadius = -1f
        clearEffect(view)
    }

    private fun clearEffect(view: View?) {
        if (view != null && Build.VERSION.SDK_INT >= 31) {
            Api31.clear(view)
        }
    }

    @TargetApi(31)
    private object Api31 {
        fun setBlur(view: View, radius: Float) {
            if (radius <= 0.05f) {
                clear(view)
                return
            }
            // A clamped edge blur avoids sampling artifacts at the list bounds.
            view.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
        }

        fun clear(view: View) {
            view.setRenderEffect(null)
        }
    }
}
