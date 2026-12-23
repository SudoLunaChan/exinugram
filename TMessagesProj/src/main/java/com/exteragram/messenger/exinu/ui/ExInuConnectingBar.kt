/*
 * ExInuGram: iOS-style indeterminate connection progress hairline at the top of the app.
 */

package com.exteragram.messenger.exinu.ui

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.tgnet.ConnectionsManager
import org.telegram.ui.ActionBar.Theme
import java.lang.ref.WeakReference
import kotlin.math.max

class ExInuConnectingBar(context: Context) : View(context) {

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val segmentPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var running = false
    private val tick = object : Runnable {
        override fun run() {
            if (!isAttachedToWindow) {
                running = false
                return
            }
            invalidate()
            postOnAnimation(this)
        }
    }

    init {
        isClickable = false
        isFocusable = false
        setWillNotDraw(false)
        alpha = 0f
        animate().alpha(1f).setDuration(180L).start()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!running) {
            running = true
            postOnAnimation(tick)
        }
    }

    override fun onDetachedFromWindow() {
        running = false
        removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width
        val h = height
        if (w <= 0 || h <= 0) return
        val accent = Theme.getColor(Theme.key_actionBarDefaultIcon)
        trackPaint.color = (accent and 0x00ffffff) or 0x14000000
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), trackPaint)

        val period = 1450L
        val phase = (SystemClock.uptimeMillis() % period).toFloat() / period
        val segWidth = max(w * 0.32f, dp(72f).toFloat())
        val travel = w + segWidth
        val left = -segWidth + phase * travel
        val right = left + segWidth
        val start = max(0f, left)
        val end = minOf(w.toFloat(), right)
        if (end > start) {
            val color = (accent and 0x00ffffff) or 0xd0000000.toInt()
            segmentPaint.shader = LinearGradient(
                start, 0f, end, 0f,
                intArrayOf(0x00000000, color, color, 0x00000000),
                floatArrayOf(0f, 0.22f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
            val radius = h / 2f
            canvas.drawRoundRect(start, 0f, end, h.toFloat(), radius, radius, segmentPaint)
        }
    }

    companion object {
        private var barRef: WeakReference<ExInuConnectingBar>? = null

        @JvmStatic
        fun sync(activity: Activity?, connectionState: Int) {
            val act = activity ?: return
            val visible = ExInuConfig.iosConnectingBar && !ExInuConfig.hyperFastMode && isConnecting(connectionState)
            val decor = try {
                act.window?.decorView as? FrameLayout
            } catch (_: Throwable) {
                null
            } ?: return
            var bar = barRef?.get()
            if (!visible) {
                if (bar != null) {
                    AndroidUtilities.removeFromParent(bar)
                    barRef = null
                }
                return
            }
            if (bar == null || bar.parent !== decor) {
                bar = ExInuConnectingBar(act)
                val lp = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    dp(3f),
                    Gravity.TOP
                )
                lp.topMargin = AndroidUtilities.statusBarHeight
                decor.addView(bar, lp)
                barRef = WeakReference(bar)
            }
            bar.bringToFront()
        }

        @JvmStatic
        fun detach() {
            barRef?.get()?.let { AndroidUtilities.removeFromParent(it) }
            barRef = null
        }

        private fun isConnecting(state: Int): Boolean =
            state == ConnectionsManager.ConnectionStateConnecting ||
                state == ConnectionsManager.ConnectionStateConnectingToProxy ||
                state == ConnectionsManager.ConnectionStateWaitingForNetwork
    }
}
