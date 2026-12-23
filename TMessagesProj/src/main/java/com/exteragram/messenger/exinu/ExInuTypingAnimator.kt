/*
 * ExInuGram: lightweight caret glow animation while typing.
 * One decaying pulse per view, driven by postOnAnimation; stops itself
 * completely when idle or when the setting is disabled.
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

    private fun step(view: View, state: State) {
        if (!ExInuConfig.typingAnimation) {
            state.pulse = 0f
            states.remove(view)
            view.invalidate()
            return
        }
        state.pulse *= 0.72f
        if (state.pulse < 0.04f) {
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
        if (!ExInuConfig.typingAnimation) return
        val state = states[view] ?: return
        val pulse = state.pulse
        if (pulse <= 0.02f) return
        val bounds = cursor.bounds
        val horizontal = AndroidUtilities.dp(1.2f) + AndroidUtilities.dpf2(2.4f) * pulse
        val vertical = AndroidUtilities.dpf2(0.8f) * pulse
        rect.set(
            bounds.left - horizontal,
            bounds.top - vertical,
            bounds.right + horizontal,
            bounds.bottom + vertical
        )
        glowPaint.color = Color.argb((72 * pulse).toInt(), 84, 161, 219)
        val radius = rect.height() / 2f
        canvas.drawRoundRect(rect, radius, radius, glowPaint)
        glowPaint.color = Color.argb((120 * pulse).toInt(), 84, 161, 219)
        val inner = AndroidUtilities.dpf2(0.8f) * pulse
        rect.set(bounds.left - inner, bounds.top - inner, bounds.right + inner, bounds.bottom + inner)
        canvas.drawRoundRect(rect, radius, radius, glowPaint)
    }
}
