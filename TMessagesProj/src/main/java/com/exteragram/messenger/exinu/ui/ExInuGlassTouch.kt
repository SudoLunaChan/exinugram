/*
 * ExInuGram: native rebuild of Glass Touch — spring press, a light glass lens and
 * optional haptics, driven by one Choreographer loop that idles at zero cost.
 */

package com.exteragram.messenger.exinu.ui

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Choreographer
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.ui.ActionBar.Theme
import java.lang.ref.WeakReference
import kotlin.math.abs

object ExInuGlassTouch {

    private var overlay: LensOverlay? = null
    private var pressed: View? = null
    private var baseScaleX = 1f
    private var baseScaleY = 1f
    private var downX = 0f
    private var downY = 0f
    private var startTime = 0L
    private var active = false
    private var activityRef: WeakReference<Activity>? = null

    @JvmStatic
    fun onTouch(activity: Activity, ev: MotionEvent) {
        if (!ExInuConfig.glassTouch || ExInuConfig.hyperFastMode) {
            release()
            return
        }
        activityRef = WeakReference(activity)
        val decor = activity.window?.decorView as? FrameLayout ?: return
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val x = ev.rawX
                val y = ev.rawY
                downX = x
                downY = y
                startTime = System.nanoTime()
                pressed = findTarget(decor, x, y)
                pressed?.let { v ->
                    baseScaleX = v.scaleX
                    baseScaleY = v.scaleY
                }
                if (ExInuConfig.glassTouchHaptic) haptic(activity)
                ensureOverlay(decor)
                overlay?.show(x, y)
                active = true
                startFrame()
            }
            MotionEvent.ACTION_MOVE -> {
                if (active) {
                    overlay?.show(ev.rawX, ev.rawY)
                    startFrame()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> release()
        }
    }

    private fun ensureOverlay(decor: FrameLayout) {
        var o = overlay
        if (o == null || o.parent !== decor) {
            o?.detach()
            o = LensOverlay(decor.context)
            decor.addView(o, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.TOP
            ).apply { }
            )
            overlay = o
        }
    }

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!active) return
            val elapsed = (System.nanoTime() - startTime) / 1_000_000f
            val t = (elapsed / 220f).coerceIn(0f, 1f)
            val depth = when (ExInuConfig.glassTouchStyle) {
                0 -> 0.04f
                1 -> 0.08f
                else -> 0.10f
            }
            val scale = 1f - depth * (1f - t)
            pressed?.let { v ->
                if (v.isAttachedToWindow) {
                    v.scaleX = baseScaleX * scale
                    v.scaleY = baseScaleY * (if (ExInuConfig.glassTouchStyle == 2) 1f - depth * 0.4f * (1f - t) else scale)
                }
            }
            overlay?.step(t)
            if (t < 1f || (overlay?.visible == true)) {
                Choreographer.getInstance().postFrameCallback(this)
            } else {
                active = false
            }
        }
    }

    private fun startFrame() {
        if (!active) active = true
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    private fun release() {
        if (!active && overlay?.visible != true) return
        active = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        pressed?.let { v ->
            if (v.isAttachedToWindow) {
                v.scaleX = baseScaleX
                v.scaleY = baseScaleY
            }
        }
        pressed = null
        overlay?.hide()
    }

    private fun haptic(activity: Activity) {
        if (Build.VERSION.SDK_INT < 26) return
        try {
            val vibrator = activity.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            vibrator.vibrate(VibrationEffect.createOneShot(8, 24))
        } catch (_: Throwable) {
        }
    }

    private fun findTarget(root: View, rawX: Float, rawY: Float): View? {
        val loc = IntArray(2)
        var current: View = root
        var depth = 0
        while (depth < 12) {
            if (current.visibility != View.VISIBLE || current.alpha < 0.1f) return null
            current.getLocationOnScreen(loc)
            val x = rawX - loc[0]
            val y = rawY - loc[1]
            if (x < 0 || y < 0 || x >= current.width || y >= current.height) return null
            if (current is ViewGroup) {
                var childHit: View? = null
                for (i in current.childCount - 1 downTo 0) {
                    val child = current.getChildAt(i)
                    child.getLocationOnScreen(loc)
                    val cx = rawX - loc[0]
                    val cy = rawY - loc[1]
                    if (cx >= 0 && cy >= 0 && cx < child.width && cy < child.height && child.visibility == View.VISIBLE) {
                        childHit = child
                        break
                    }
                }
                if (childHit == null || childHit === current) return current
                current = childHit
                depth++
            } else {
                return current
            }
        }
        return current
    }

    private class LensOverlay(context: Context) : View(context) {
        private val lensPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1.5f).toFloat()
        }
        private val radius = dp(58f).toFloat()
        private var cx = 0f
        private var cy = 0f
        private var alpha = 0f
        private var isShowing = false
        var visible: Boolean = false
            private set

        init {
            isClickable = false
            isFocusable = false
            setWillNotDraw(false)
            val accent = Theme.getColor(Theme.key_actionBarDefaultIcon)
            lensPaint.shader = RadialGradient(
                0f, 0f, radius,
                intArrayOf(0x38FFFFFF.toInt(), 0x14FFFFFF.toInt(), 0x00000000),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            rimPaint.color = Theme.multAlpha(accent, 0.18f)
        }

        fun show(x: Float, y: Float) {
            cx = x
            cy = y
            isShowing = true
            visible = true
        }

        fun step(t: Float) {
            alpha = if (isShowing) (t * 0.9f).coerceIn(0f, 1f) else (1f - t).coerceIn(0f, 1f)
            invalidate()
        }

        fun hide() {
            if (!visible) return
            isShowing = false
            alpha = 0f
            visible = false
            invalidate()
        }

        fun detach() {
            (parent as? ViewGroup)?.removeView(this)
        }

        override fun onDraw(canvas: Canvas) {
            if (alpha <= 0.01f || !ExInuConfig.glassTouchLens) return
            val a = (alpha * 255).toInt()
            lensPaint.alpha = a
            rimPaint.alpha = a
            canvas.save()
            canvas.translate(cx, cy)
            canvas.drawCircle(0f, 0f, radius, lensPaint)
            canvas.drawCircle(0f, 0f, radius * 0.96f, rimPaint)
            canvas.restore()
        }
    }
}
