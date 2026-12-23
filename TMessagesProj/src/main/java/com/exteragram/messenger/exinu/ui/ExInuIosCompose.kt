/*
 * ExInuGram: iOS / Glassgram split compose field and lag-free send animation.
 */

package com.exteragram.messenger.exinu.ui

import android.animation.ValueAnimator
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.Theme

object ExInuIosCompose {

    @JvmStatic
    fun apply(fieldContainer: ViewGroup?, attachButton: ImageView?) {
        if (fieldContainer == null || !ExInuConfig.iosCompose || ExInuConfig.hyperFastMode) return
        val fill = Theme.multAlpha(Theme.getColor(Theme.key_windowBackgroundWhite), 0.94f)
        val stroke = Theme.multAlpha(Theme.getColor(Theme.key_divider), 0.65f)
        fieldContainer.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(24f).toFloat()
            setColor(fill)
            setStroke(dp(1f), stroke)
        }
        fieldContainer.clipToPadding = false
        attachButton?.let { btn ->
            btn.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Theme.multAlpha(Theme.getColor(Theme.key_windowBackgroundWhite), 0.9f))
                setStroke(dp(1f), stroke)
            }
            btn.setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            btn.setImageResource(R.drawable.msg_add)
        }
    }

    /** Quick spring pulse when a message is sent — one 230 ms animator, no frame loop. */
    @JvmStatic
    fun animateSend(view: View?) {
        if (view == null || !ExInuConfig.iosCompose || ExInuConfig.hyperFastMode) return
        view.animate().cancel()
        val animator = ValueAnimator.ofFloat(0.86f, 1.08f, 1.0f).apply {
            duration = 230L
            interpolator = OvershootInterpolator(1.4f)
            addUpdateListener { a ->
                val s = a.animatedValue as Float
                view.scaleX = s
                view.scaleY = s
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    view.scaleX = 1f
                    view.scaleY = 1f
                }
                override fun onAnimationCancel(animation: android.animation.Animator) {
                    view.scaleX = 1f
                    view.scaleY = 1f
                }
            })
            start()
        }
        @Suppress("UNUSED_VARIABLE") val keep = animator
    }
}
