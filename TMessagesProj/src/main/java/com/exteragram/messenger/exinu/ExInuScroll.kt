/*
 * ExInuGram: iOS-like fling deceleration for RecyclerView.
 *
 * Instead of reflection into OverScroller private fields (which fails silently
 * on newer Android builds), RecyclerView.ViewFlinger.fling() asks this helper
 * for an exponential-decay fling: longer travel, soft deceleration and a
 * matching initial speed, much closer to UIScrollView's 0.998 rate.
 */

package com.exteragram.messenger.exinu

import android.view.animation.Interpolator
import kotlin.math.exp
import kotlin.math.sqrt

object ExInuScroll {
    private const val DISTANCE_FACTOR = 0.46f
    private const val DECAY = 4.2f
    private val NORMALIZER = (1.0 - exp(-DECAY.toDouble())).toFloat()

    /** Exponential ease-out that matches the starting fling velocity. */
    private val flingInterpolator = Interpolator { t ->
        val value = (1.0 - exp((-DECAY * t).toDouble())).toFloat() / NORMALIZER
        value.coerceIn(0f, 1f)
    }

    @JvmStatic
    fun isEnabled(): Boolean = ExInuConfig.smoothScroll

    @JvmStatic
    fun getFlingInterpolator(): Interpolator = flingInterpolator

    @JvmStatic
    fun scaleFlingDistance(velocity: Int): Int = Math.round(velocity * DISTANCE_FACTOR)

    @JvmStatic
    fun flingDuration(velocityX: Int, velocityY: Int): Int {
        val speed = sqrt(velocityX.toFloat() * velocityX.toFloat() + velocityY.toFloat() * velocityY.toFloat())
        return (900f + speed * 0.20f).toInt().coerceIn(1100, 2200)
    }

    /** Kept as a no-op so existing Java hooks stay source compatible. */
    @JvmStatic
    fun applyFriction(recyclerView: androidx.recyclerview.widget.RecyclerView) {
    }
}
