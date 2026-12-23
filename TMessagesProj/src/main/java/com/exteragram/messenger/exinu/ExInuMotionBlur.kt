/*
 * ExInuGram: lightweight global motion blur driven by scroll activity.
 * Uses Android 12+ RenderEffect on the root view; decays with one Choreographer
 * callback and clears itself completely when idle or disabled.
 */

package com.exteragram.messenger.exinu

import android.annotation.TargetApi
import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.view.Choreographer
import android.view.View
import android.view.ViewTreeObserver
import org.telegram.messenger.AndroidUtilities

object ExInuMotionBlur {
    private var target: View? = null
    private var targetActivity: Activity? = null
    private var scrollListener: ViewTreeObserver.OnScrollChangedListener? = null
    private var energy = 0f
    private var running = false

    private val frameCallback: Choreographer.FrameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            val view = target
            if (view == null || !ExInuConfig.motionBlur || ExInuConfig.motionBlurIntensity <= 0 || Build.VERSION.SDK_INT < 31) {
                clearEffect(view)
                running = false
                return
            }
            energy *= 0.76f
            if (energy < 0.035f) {
                energy = 0f
                clearEffect(view)
                running = false
                return
            }
            val maxRadiusDp = 0.25f + ExInuConfig.motionBlurIntensity * 0.035f
            val radius = AndroidUtilities.density * maxRadiusDp * energy
            Api31.setBlur(view, radius)
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    @JvmStatic
    fun attach(activity: Activity) {
        if (Build.VERSION.SDK_INT < 31) return
        val view = activity.window?.decorView ?: return
        if (target === view) return
        detach(null)
        target = view
        targetActivity = activity
        if (ExInuConfig.motionBlur && ExInuConfig.motionBlurIntensity > 0) {
            val listener = ViewTreeObserver.OnScrollChangedListener { notifyScroll() }
            scrollListener = listener
            view.viewTreeObserver.addOnScrollChangedListener(listener)
        }
    }

    /** Called from list/scroll containers that do not fire ViewTreeObserver scroll events. */
    @JvmStatic
    fun notifyScroll() {
        if (target == null || !ExInuConfig.motionBlur || ExInuConfig.motionBlurIntensity <= 0) return
        energy = 1f
        if (!running) {
            running = true
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    @JvmStatic
    fun detach(activity: Activity?) {
        if (activity != null && targetActivity !== activity) return
        val view = target
        val listener = scrollListener
        if (view != null && listener != null) {
            runCatching { view.viewTreeObserver.removeOnScrollChangedListener(listener) }
        }
        if (running) {
            runCatching { Choreographer.getInstance().removeFrameCallback(frameCallback) }
        }
        scrollListener = null
        energy = 0f
        running = false
        clearEffect(view)
        target = null
        targetActivity = null
    }

    /** Re-read settings after the user toggles motion blur or changes intensity. */
    @JvmStatic
    fun refresh() {
        val activity = targetActivity ?: return
        detach(null)
        attach(activity)
    }

    private fun clearEffect(view: View?) {
        if (view != null && Build.VERSION.SDK_INT >= 31) {
            Api31.clear(view)
        }
    }

    @TargetApi(31)
    private object Api31 {
        private var currentRadius = -1f

        fun setBlur(view: View, radius: Float) {
            if (radius <= 0.05f) {
                clear(view)
                return
            }
            if (kotlin.math.abs(radius - currentRadius) < 0.03f) return
            currentRadius = radius
            view.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
        }

        fun clear(view: View) {
            currentRadius = -1f
            view.setRenderEffect(null)
        }
    }
}
