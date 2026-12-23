/*
 * ExInuGram: native iOS / Glassgram chats-list header.
 *
 * Edit glass pill on the left, centered 17pt title in the middle, and an accent
 * compose circle on the right — laid out over the existing ActionBar without
 * duplicating the stock menu or intercepting its touches.
 */

package com.exteragram.messenger.exinu.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.ActionBar
import org.telegram.ui.ActionBar.SimpleTextView
import org.telegram.ui.ActionBar.Theme

class ExInuIosChatsHeader(
    private val actionBar: ActionBar,
    private val onEdit: Runnable,
    private val onCompose: Runnable
) {

    private val context: Context = actionBar.context
    private val container = FrameLayout(context)
    private val editButton: GlassCircleButton
    private val composeButton: GlassCircleButton
    private var attached = false

    init {
        container.clipChildren = false
        container.clipToPadding = false

        val verticalCenter = (ActionBar.getCurrentActionBarHeight() - dp(46f)) / 2
        editButton = GlassCircleButton(context, accent = false).apply {
            contentDescription = getString(R.string.Edit)
            setImageResource(R.drawable.msg_edit)
            setOnClickListener { onEdit.run() }
        }
        composeButton = GlassCircleButton(context, accent = true).apply {
            contentDescription = getString(R.string.NewMessageTitle)
            setImageResource(R.drawable.floating_pencil)
            setOnClickListener { onCompose.run() }
        }

        container.addView(editButton, FrameLayout.LayoutParams(dp(46f), dp(46f), Gravity.LEFT or Gravity.BOTTOM).apply {
            leftMargin = dp(12f)
            bottomMargin = verticalCenter
        })
        container.addView(composeButton, FrameLayout.LayoutParams(dp(46f), dp(46f), Gravity.RIGHT or Gravity.BOTTOM).apply {
            rightMargin = dp(12f)
            bottomMargin = verticalCenter
        })
    }

    fun attach() {
        if (attached) return
        attached = true
        actionBar.setCenterTitleAndGlass(true)
        actionBar.setGlassTitleTextSize(17)
        actionBar.setGlassPadding(dp(8f))
        actionBar.addView(container, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        actionBar.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> syncTitle() }
        syncTitle()
    }

    fun syncTitle() {
        if (!attached || !ExInuConfig.iosChatsHeader || ExInuConfig.hyperFastMode) return
        val titles: FrameLayout? = actionBar.getTitlesContainer()
        val title: SimpleTextView? = actionBar.getTitleTextView()
        if (titles == null || title == null || title.width <= 0) return
        val minLeft = editButton.right + dp(8f)
        val maxRight = composeButton.left - dp(8f)
        if (maxRight <= minLeft) return
        val textWidth = title.textWidth
        val left = (actionBar.width - textWidth) / 2f
        val target = left.coerceIn(minLeft.toFloat(), maxRight - textWidth.toFloat())
        val dx = target - title.left
        if (kotlin.math.abs(titles.translationX - dx) > 0.5f) {
            titles.translationX = dx
        }
    }

    fun detach() {
        if (!attached) return
        attached = false
        AndroidUtilities.removeFromParent(container)
        actionBar.setCenterTitleAndGlass(false)
        actionBar.getTitlesContainer()?.translationX = 0f
    }

    /** Lightweight glass pill with a spring press — no shaders, no per-frame loop when idle. */
    private class GlassCircleButton(
        context: Context,
        accent: Boolean
    ) : ImageView(context) {

        private val fill = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            val color = if (accent) {
                Theme.getColor(Theme.key_chats_actionBackground)
            } else {
                Theme.getColor(Theme.key_windowBackgroundWhite)
            }
            setColor(Theme.multAlpha(color, if (accent) 1f else 0.82f))
            setStroke(dp(1f), Theme.multAlpha(Theme.getColor(Theme.key_actionBarDefaultIcon), 0.16f))
        }
        private val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Theme.multAlpha(0xFFFFFFFF.toInt(), 0.12f)
        }
        private var pressAnimator: ValueAnimator? = null

        init {
            background = fill
            scaleType = ScaleType.CENTER_INSIDE
            setPadding(dp(11f), dp(11f), dp(11f), dp(11f))
            if (!accent) {
                setColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon))
            } else {
                setColorFilter(Theme.getColor(Theme.key_chats_actionIcon))
            }
            isClickable = true
            isFocusable = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawOval(dp(6f).toFloat(), dp(5f).toFloat(), (width - dp(6f)).toFloat(), dp(17f).toFloat(), highlight)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> animatePress(0.90f)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> animatePress(1.0f)
            }
            return super.onTouchEvent(event)
        }

        private fun animatePress(target: Float) {
            pressAnimator?.cancel()
            if (ExInuConfig.hyperFastMode) {
                scaleX = 1f; scaleY = 1f
                return
            }
            pressAnimator = ValueAnimator.ofFloat(scaleX, target).apply {
                duration = 160L
                interpolator = DecelerateInterpolator()
                addUpdateListener { a ->
                    val v = a.animatedValue as Float
                    scaleX = v; scaleY = v
                }
                start()
            }
        }
    }
}
