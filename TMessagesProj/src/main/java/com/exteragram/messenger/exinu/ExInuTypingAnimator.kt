/*
 * ExInuGram: visible but lightweight typing animation in the composer.
 * Each keystroke triggers a soft multi-layer glow wave around the caret that
 * decays over ~350 ms. One callback per view, stops completely when idle.
 */

package com.exteragram.messenger.exinu

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.view.View
import org.telegram.messenger.AndroidUtilities
import java.util.WeakHashMap

object ExInuTypingAnimator {
    private class State(var pulse: Float = 0f)

    private val states = WeakHashMap<View, State>()
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    @JvmStatic
    fun onTextChanged(view: View?) {
        if (view == null || !ExInuConfig.typingAnimation) return
        val state = states.getOrPut(view) { State() }
        val wasIdle = state.pulse <= 0.01f
        state.pulse = 1f
        view.invalidate()
        if (wasIdle) step(view, state)
    }

    @JvmStatic
    fun isActive(view: View?): Boolean {
        if (view == null || !ExInuConfig.typingAnimation) return false
        val state = states[view] ?: return false
        return state.pulse > 0.02f
    }

    private fun step(view: View, state: State) {
        if (!ExInuConfig.typingAnimation) {
            state.pulse = 0f
            states.remove(view)
            view.invalidate()
            return
        }
        state.pulse *= 0.86f
        if (state.pulse < 0.02f) {
            state.pulse = 0f
            states.remove(view)
            view.invalidate()
            return
        }
        view.invalidate()
        view.postOnAnimation { step(view, state) }
    }

    @JvmStatic
    fun drawGlow(canvas: Canvas, view: View, cursor: GradientDrawable) {
        drawGlowOnly(canvas, view, cursor)
    }

    /** Draws only the glow wave around the cursor's current bounds. */
    @JvmStatic
    fun drawGlowOnly(canvas: Canvas, view: View, cursor: GradientDrawable) {
        if (!ExInuConfig.typingAnimation) return
        val state = states[view] ?: return
        val pulse = state.pulse
        if (pulse <= 0.02f) return
        val bounds = cursor.bounds
        if (bounds.isEmpty()) return
        val cx = bounds.exactCenterX()
        val cy = bounds.exactCenterY()
        val halfH = bounds.height() * 0.5f + AndroidUtilities.dpf2(2.8f) * pulse
        val radius = halfH
        // Outer halo
        val outer = AndroidUtilities.dpf2(1.0f) + AndroidUtilities.dpf2(5.2f) * pulse
        rect.set(cx - outer, cy - halfH, cx + outer, cy + halfH)
        glowPaint.color = Color.argb((46 * pulse).toInt(), 84, 161, 219)
        canvas.drawRoundRect(rect, radius, radius, glowPaint)
        // Middle layer
        val mid = AndroidUtilities.dpf2(0.8f) + AndroidUtilities.dpf2(2.8f) * pulse
        rect.set(cx - mid, cy - halfH * 0.98f, cx + mid, cy + halfH * 0.98f)
        glowPaint.color = Color.argb((92 * pulse).toInt(), 96, 176, 236)
        canvas.drawRoundRect(rect, radius, radius, glowPaint)
        // Core around the caret
        rect.set(bounds.left - AndroidUtilities.dpf2(1.4f) * pulse, bounds.top - AndroidUtilities.dpf2(1.4f) * pulse,
                bounds.right + AndroidUtilities.dpf2(1.4f) * pulse, bounds.bottom + AndroidUtilities.dpf2(1.4f) * pulse)
        glowPaint.color = Color.argb((170 * pulse).toInt(), 120, 196, 250)
        canvas.drawRoundRect(rect, radius * 0.7f, radius * 0.7f, glowPaint)
    }
}
