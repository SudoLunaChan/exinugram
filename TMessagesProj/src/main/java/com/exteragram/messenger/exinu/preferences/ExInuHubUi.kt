/*
 * ExInuGram: shared hub UI — Marin banners, v3 branding and sliders.
 */

package com.exteragram.messenger.exinu.preferences

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.exteragram.messenger.exinu.ExInuConfig
import com.exteragram.messenger.exinu.ExInuIosEngine
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem

/** Rounded Marin artwork banner with v3 logo and themed gradient scrim. */
class ExInuBannerView(
    context: Context,
    imageRes: Int,
    title: String,
    subtitle: String?,
    private val hero: Boolean = false
) : FrameLayout(context) {

    private val scrim = GradientDrawable(
        GradientDrawable.Orientation.BOTTOM_TOP,
        intArrayOf(0xF01B1650.toInt(), 0x991B1650.toInt(), 0x001B1650)
    )
    private val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x2EFFF6EA.toInt()
    }
    private var sheenProgress = -1f
    private var sheenAnim: android.animation.ValueAnimator? = null

    init {
        setWillNotDraw(false)
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, dp(20f).toFloat())
            }
        }

        val content = FrameLayout(context)
        addView(content, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        val image = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(imageRes)
        }
        content.addView(image, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        content.addView(View(context).apply { background = scrim }, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        // Soft v3 colour accent bar along the bottom edge
        content.addView(View(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0xFFFF8A3D.toInt(), 0xFFFFD166.toInt(), 0xFFFFC2CC.toInt())
            )
        }, LayoutParams(LayoutParams.MATCH_PARENT, dp(3f), Gravity.BOTTOM))

        val logo = ImageView(context).apply {
            setImageResource(if (hero) R.drawable.exinu_logo_mark else R.drawable.exinu_badge_mono)
            alpha = if (hero) 0.98f else 0.55f
        }
        content.addView(logo, LayoutParams(if (hero) dp(62f) else dp(44f), if (hero) dp(62f) else dp(44f)).apply {
            gravity = Gravity.TOP or Gravity.END
            setMargins(0, dp(14f), dp(16f), 0)
        })

        val textBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START or Gravity.BOTTOM
            setPadding(dp(18f), dp(12f), dp(18f), dp(16f))
        }
        textBox.addView(TextView(context).apply {
            this.text = title
            textSize = if (hero) 22f else 18f
            setTextColor(Color.WHITE)
            typeface = AndroidUtilities.bold()
            setShadowLayer(dp(2f).toFloat(), 0f, dp(1f).toFloat(), 0x99000000.toInt())
        })
        if (!subtitle.isNullOrBlank()) {
            textBox.addView(TextView(context).apply {
                this.text = subtitle
                textSize = 13f
                setTextColor(0xE6FFFFFF.toInt())
                setPadding(0, dp(3f), 0, 0)
            })
        }
        if (hero) {
            val basedOn = getString(R.string.ExinuBasedOn)
            textBox.addView(TextView(context).apply {
                text = SpannableString(basedOn).apply {
                    setSpan(URLSpan("https://github.com/exteraSquad/exteraGram"), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                textSize = 11f
                setTextColor(0xB3FFFFFF.toInt())
                setPadding(0, dp(6f), 0, 0)
                linksClickable = true
                movementMethod = LinkMovementMethod.getInstance()
            })
            val basedOnCherrygram = getString(R.string.ExinuBasedOnCherrygram)
            textBox.addView(TextView(context).apply {
                text = SpannableString(basedOnCherrygram).apply {
                    setSpan(URLSpan("https://github.com/arsLan4k1390/Cherrygram"), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                textSize = 11f
                setTextColor(0xB3FFFFFF.toInt())
                setPadding(0, dp(2f), 0, 0)
                linksClickable = true
                movementMethod = LinkMovementMethod.getInstance()
            })
        }
        content.addView(textBox, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!com.exteragram.messenger.exinu.ExInuConfig.hyperFastMode) {
            sheenAnim = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 900L
                addUpdateListener { a ->
                    sheenProgress = a.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        sheenAnim?.cancel()
        sheenAnim = null
        super.onDetachedFromWindow()
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (sheenProgress in 0f..1f) {
            val band = width * 0.32f
            val x = -band + sheenProgress * (width + band * 2)
            canvas.save()
            canvas.clipRect(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawRect(x, 0f, x + band, height.toFloat(), sheen)
            canvas.restore()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, dp(if (hero) 176f else 132f))
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(dp(if (hero) 176f else 132f), MeasureSpec.EXACTLY)
        )
    }
}

abstract class ExInuHubActivity : BasePreferencesActivity() {

    private var nextBannerId = 900

    protected fun banner(
        imageRes: Int,
        titleRes: Int,
        subtitleRes: Int? = null,
        hero: Boolean = false
    ): UItem {
        val ctx = parentActivity ?: context
        val card = FrameLayout(ctx).apply {
            setPadding(dp(12f), dp(8f), dp(12f), dp(8f))
            addView(ExInuBannerView(
                ctx,
                imageRes,
                getString(titleRes),
                subtitleRes?.let { getString(it) },
                hero
            ), FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT)
        }
        return UItem.asCustom(bannerId(), card)
    }

    private fun bannerId(): Int = nextBannerId++

    protected fun toggleIos(item: UItem, rebuild: Boolean = false, setter: (Boolean) -> Unit) {
        toggleBooleanSettingAndRefresh(item) { value ->
            setter(value)
            ExInuIosEngine.refresh()
        }
        if (rebuild) listView.adapter?.update(true)
    }

    protected fun optionTexts(options: IntArray): Array<CharSequence> =
        Array(options.size) { getString(options[it]) }

    protected fun label(options: IntArray, index: Int): String =
        getString(options[index.coerceIn(0, options.lastIndex)])

    protected fun showLogDialog() {
        val text = ExInuIosEngine.log().ifEmpty { getString(R.string.ExinuIosLogEmpty) }
        AlertDialog.Builder(parentActivity)
            .setTitle(getString(R.string.ExinuIosLogView))
            .setMessage(text)
            .setPositiveButton(getString(R.string.ExinuIosLogClose), null)
            .show()
    }

    protected fun iosSlider(
        id: Int,
        titleRes: Int,
        min: Int,
        max: Int,
        step: Int,
        value: Int,
        suffix: String = "",
        onChange: (Int) -> Unit
    ): UItem = UItem.asCustom(id, IosSliderView(context, getString(titleRes), min, max, step, value, suffix, onChange))

    class IosSliderView(
        context: Context,
        title: String,
        min: Int,
        max: Int,
        step: Int,
        value: Int,
        suffix: String,
        onChange: (Int) -> Unit
    ) : LinearLayout(context) {

        init {
            orientation = VERTICAL
            setPadding(dp(20f), dp(10f), dp(20f), dp(6f))

            val header = LinearLayout(context).apply { orientation = HORIZONTAL }
            val titleView = TextView(context).apply {
                text = title
                textSize = 16f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            }
            val valueView = TextView(context).apply {
                text = "$value$suffix"
                textSize = 14f
                setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteValueText))
            }
            header.addView(titleView)
            header.addView(valueView)
            addView(header)

            val safeStep = if (step <= 0) 1 else step
            val seek = SeekBar(context).apply {
                this.max = ((max - min) / safeStep).coerceAtLeast(1)
                this.progress = ((value - min) / safeStep).coerceIn(0, this.max)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                        val newValue = (min + progress * safeStep).coerceIn(min, max)
                        valueView.text = "$newValue$suffix"
                        if (fromUser) onChange(newValue)
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            }
            addView(seek, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
    }
}
