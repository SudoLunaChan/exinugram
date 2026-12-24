/*
 * ExInuGram: native port of Glass Touch 1.0 by @vibecodersnotes & Claude.
 *
 * Faithful Kotlin rebuild of glass_touch.plugin:
 *  - spring / jelly / lift tap animation with AGSL glass lens and shine
 *  - typed haptics
 *  - glass frame + ripple around selected messages, flash on chat select
 *  - screen transition glass (frosted / liquid / tinted / zoom blur / ribbed)
 *  - back gesture glass tracking and fading
 *  - bottom tab glass fade, folder switch glass, menu blur & dialog zoom
 *
 * All per-frame effects share one Choreographer loop that idles at zero cost.
 * Every setting key/default matches the original plugin (ExInuConfig.gt*).
 */

package com.exteragram.messenger.exinu.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Rect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.Interpolator
import android.view.animation.OvershootInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.exteragram.messenger.removeMessageTail
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.MessageObject
import org.telegram.messenger.SharedConfig
import org.telegram.ui.ActionBar.ActionBarLayout
import org.telegram.ui.ActionBar.ActionBarPopupWindow
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.ChatMessageCell
import org.telegram.ui.Cells.DialogCell
import org.telegram.ui.DialogsActivity
import org.telegram.ui.MainTabsActivity
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

object ExInuGlassTouch {

    // ------------------------------------------------------------ constants

    private const val ACTION_DOWN = MotionEvent.ACTION_DOWN
    private const val ACTION_UP = MotionEvent.ACTION_UP
    private const val ACTION_MOVE = MotionEvent.ACTION_MOVE
    private const val ACTION_CANCEL = MotionEvent.ACTION_CANCEL

    private val DEPTH_VALUES = floatArrayOf(0.05f, 0.09f, 0.14f)
    private val LENS_VALUES = floatArrayOf(0.65f, 1.0f, 1.45f)
    private val SHINE_VALUES = floatArrayOf(0.6f, 1.0f, 1.6f)
    private val TRANS_VALUES = floatArrayOf(0.6f, 1.0f, 1.7f)
    private val GLASS_BLUR_DP = floatArrayOf(10.0f, 20.0f, 34.0f)
    private val GLASS_POWER = floatArrayOf(0.6f, 1.0f, 1.5f)
    private val SPEED_VALUES = floatArrayOf(0.7f, 1.0f, 1.5f)
    // View.HAPTIC_FEEDBACK_CONSTANT: CLOCK_TICK = 4, KEYBOARD_TAP = 3
    private val HAPTIC_VALUES = intArrayOf(0, 4, 3)

    private const val PRESS_DELAY_MS = 70L
    private const val TAP_PULSE_MS = 140L
    private const val SELECT_POP_MS = 420.0f
    private const val SELECT_RING_MS = 560.0f
    private const val SELECT_DIE_MS = 220.0f
    private const val FRAME_BUDGET_S = 0.004f
    private const val BACK_FADE_MS = 380.0f

    // ------------------------------------------------------------ AGSL shaders

    private const val SHADER_LIQUID = """
uniform shader img;
uniform float2 size;
uniform float p;
half4 main(float2 xy) {
    if (xy.x < 0.0 || xy.y < 0.0 || xy.x > size.x || xy.y > size.y) {
        return img.eval(xy);
    }
    float2 c = size * 0.5;
    float2 d = (xy - c) / c;
    float r2 = dot(d, d);
    float2 lo = float2(0.5, 0.5);
    float2 hi = size - float2(0.5, 0.5);
    float2 uv = xy - d * c * r2 * 0.07 * p;
    float2 ca = d * (2.0 + 10.0 * r2) * p;
    half4 g = img.eval(clamp(uv, lo, hi));
    half4 r = img.eval(clamp(uv + ca, lo, hi));
    half4 b = img.eval(clamp(uv - ca, lo, hi));
    half4 col = half4(r.r, g.g, b.b, g.a);
    float t = (xy.x + xy.y) / (size.x + size.y);
    float s = (t - (1.15 - p * 1.3)) * 7.0;
    float h = exp(-s * s) * 0.10 * p;
    col.rgb += half3(h, h, h) * col.a;
    return col;
}
"""

    private const val SHADER_ZOOM = """
uniform shader img;
uniform float2 size;
uniform float p;
half4 main(float2 xy) {
    if (xy.x < 0.0 || xy.y < 0.0 || xy.x > size.x || xy.y > size.y) {
        return img.eval(xy);
    }
    float2 c = size * 0.5;
    float2 d = xy - c;
    float2 lo = float2(0.5, 0.5);
    float2 hi = size - float2(0.5, 0.5);
    half4 acc = half4(0.0, 0.0, 0.0, 0.0);
    for (int i = 0; i < 12; i++) {
        float s = 1.0 - p * 0.14 * float(i) / 11.0;
        acc += img.eval(clamp(c + d * s, lo, hi));
    }
    return acc / 12.0;
}
"""

    private const val SHADER_RIBBED = """
uniform shader img;
uniform float2 size;
uniform float cell;
uniform float p;
half4 main(float2 xy) {
    if (xy.x < 0.0 || xy.y < 0.0 || xy.x > size.x || xy.y > size.y) {
        return img.eval(xy);
    }
    float2 lo = float2(0.5, 0.5);
    float2 hi = size - float2(0.5, 0.5);
    float ph = fract(xy.x / cell);
    float w = sin(ph * 6.2831853);
    float2 uv = float2(xy.x + w * cell * 0.9 * p, xy.y);
    half4 col = img.eval(clamp(uv, lo, hi));
    float h = (0.5 + 0.5 * cos(ph * 6.2831853)) * 0.07 * p;
    col.rgb += half3(h, h, h) * col.a;
    return col;
}
"""

    private const val SHADER_LENS = """
uniform shader img;
uniform float2 size;
uniform float2 center;
uniform float radius;
uniform float rim;
uniform float p;
half4 main(float2 xy) {
    if (xy.x < 0.0 || xy.y < 0.0 || xy.x > size.x || xy.y > size.y) {
        return img.eval(xy);
    }
    float2 lo = float2(0.5, 0.5);
    float2 hi = size - float2(0.5, 0.5);
    float2 d = xy - center;
    float dist = length(d);
    float t = clamp(1.0 - dist / radius, 0.0, 1.0);
    float f = t * t * (3.0 - 2.0 * t);
    float2 n = d / (dist + 0.001);
    float m = clamp(0.38 * p, -0.25, 0.5);
    float2 uv = xy - d * f * m;
    float2 ca = n * f * 3.0 * p;
    half4 g = img.eval(clamp(uv, lo, hi));
    half4 r = img.eval(clamp(uv + ca, lo, hi));
    half4 b = img.eval(clamp(uv - ca, lo, hi));
    half4 col = half4(r.r, g.g, b.b, g.a);
    float ring = smoothstep(0.0, 0.3, t) * (1.0 - smoothstep(0.3, 0.75, t));
    float h = (ring * 0.10 * rim + f * 0.04) * min(abs(p), 1.2);
    col.rgb += half3(h, h, h) * col.a;
    return col;
}
"""

    // ------------------------------------------------------------ state

    private var density = 0f
    private var screenHeight = 0
    private var lastHaptic = 0L
    private var lastTransition = 0L
    private var lastPopup = 0L

    private val tracked = WeakHashMap<View, Boolean>()
    private val shines = WeakHashMap<View, GradientDrawable>()
    private val shineAnims = WeakHashMap<View, ObjectAnimator>()
    private val settle = HashMap<Int, Int>()
    private var settleSeq = 0

    // current touch gesture
    private var gDown = -1L
    private var gSwipe = -1L
    private var gToken = 0
    private var gCandidate: View? = null
    private var gX = 0f
    private var gY = 0f
    private var gKind = 1
    private var gApplied: View? = null
    private var gDone = true

    private var lensOwner: WeakReference<View>? = null
    private var lensHost: WeakReference<View>? = null
    private var follow = false
    private var mvTime = -1L
    private var lensBaseX = 0f
    private var lensBaseY = 0f
    private var lensBaseW = 1f
    private var lensBaseH = 1f
    private var lensMargin = 0f
    private var cancelBounds = Rect()

    private var tabPos = -1
    private var tabsWasScrolling = true

    // message selection
    private val checkedCells = WeakHashMap<View, Boolean>()
    private val msgCells = WeakHashMap<View, Boolean>()
    private val selFresh = HashSet<String>()
    private var layer: SelectionLayer? = null

    // per-frame engine
    private val fx = LinkedHashMap<String, Effect>()
    private var ticking = false
    private var slowFrame = false
    private var backPred = 0.0f
    private val frameCallback = Choreographer.FrameCallback { doFrame() }

    // hooks / stats diagnostics
    private val errors = ArrayList<String>()
    private val reported = HashSet<String>()
    private val stats = LinkedHashMap<String, Int>().apply {
        put("s_touches", 0); put("s_presses", 0); put("s_transitions", 0); put("s_backs", 0)
        put("s_popups", 0); put("s_selections", 0); put("s_tabs", 0); put("s_skipped", 0)
    }
    private var shaderOk = LinkedHashMap<String, Boolean>()
    private var hooksOk = LinkedHashMap<String, Boolean>()

    private val decel = DecelerateInterpolator(1.6f)
    private val trInterp = DecelerateInterpolator(1.0f)
    private val overshoots = HashMap<Float, OvershootInterpolator>()

    private val fieldCache = HashMap<String, java.lang.reflect.Field?>()
    private val RE: Class<*>? = if (Build.VERSION.SDK_INT >= 31) Class.forName("android.graphics.RenderEffect") else null
    private val shaders = HashMap<String, Any>()

    @Suppress("UNCHECKED_CAST")
    private fun initGraphics() {
        hooksOk["touch"] = true
        hooksOk["touch_end"] = true
        hooksOk["present"] = true
        hooksOk["close"] = true
        hooksOk["back_end"] = true
        hooksOk["back_start"] = true
        hooksOk["back_progress"] = true
        hooksOk["slide_end"] = true
        hooksOk["menu"] = true
        hooksOk["menu2"] = true
        hooksOk["dialog"] = true
        hooksOk["msg_select"] = true
        hooksOk["chat_select"] = true
        hooksOk["tabbar"] = true
        hooksOk["tabs_back"] = true
        hooksOk["folders"] = true
        if (Build.VERSION.SDK_INT < 33) return
        try {
            val items = linkedMapOf(
                "liquid" to SHADER_LIQUID, "zoom" to SHADER_ZOOM,
                "ribbed" to SHADER_RIBBED, "lens" to SHADER_LENS
            )
            for ((name, code) in items) {
                try {
                    shaders[name] = RuntimeShader(code)
                    shaderOk[name] = true
                } catch (t: Throwable) {
                    shaderOk[name] = false
                    report("shader $name", t)
                }
            }
        } catch (t: Throwable) {
            report("RuntimeShader", t)
        }
    }

    init {
        initGraphics()
    }

    // ------------------------------------------------------------ config access

    private fun enabled(): Boolean = ExInuConfig.glassTouch && !ExInuConfig.hyperFastMode

    private fun speed(): Float = SPEED_VALUES[ExInuConfig.gtSpeed.coerceIn(0, 2)]

    private fun level(key: Int, values: FloatArray): Float = values[key.coerceIn(0, values.size - 1)]

    private fun levelInt(key: Int, values: IntArray): Int = values[key.coerceIn(0, values.size - 1)]

    private fun overshoot(tension: Float): OvershootInterpolator =
        overshoots.getOrPut(tension) { OvershootInterpolator(tension) }

    private fun metrics(view: View): Float {
        if (density <= 0f) {
            val dm = view.resources.displayMetrics
            density = dm.density
            screenHeight = dm.heightPixels
        }
        return density
    }

    private fun clamp01(x: Float): Float = if (x < 0f) 0f else if (x > 1f) 1f else x

    private fun isDark(): Boolean = try {
        Theme.isCurrentThemeDark()
    } catch (t: Throwable) {
        true
    }

    private fun bubbleRadius(): Float = try {
        SharedConfig.bubbleRadius.toFloat()
    } catch (t: Throwable) {
        17f
    }

    // ------------------------------------------------------------ logging

    private fun report(where: String, error: Throwable) {
        val key = where + ":" + error.javaClass.simpleName
        if (!reported.add(key)) return
        val message = "[$where] $error"
        if (errors.size < 12) errors.add(message)
        Log.w("GlassTouch", message)
    }

    private fun diag(message: String) {
        if (ExInuConfig.gtTrace) Log.i("GlassTouch", "GT $message")
    }

    private fun trace(message: String) {
        if (ExInuConfig.gtTrace) Log.i("GlassTouch", "GT $message")
    }

    /** Diagnostics text shown/copied from the Glass Touch settings page. */
    @JvmStatic
    fun diagnosticsText(): String {
        val sb = StringBuilder()
        sb.append("Glass Touch 1.0 (native), Android SDK ").append(Build.VERSION.SDK_INT)
        for ((name, ok) in hooksOk) sb.append("\n").append(name).append(": ").append(if (ok) "ok" else "NOT INSTALLED")
        for ((name, ok) in shaderOk) sb.append("\nshader ").append(name).append(": ").append(if (ok) "ok" else "ERROR")
        for ((name, count) in stats) sb.append("\n").append(name).append(": ").append(count)
        if (errors.isNotEmpty()) {
            sb.append("\nerrors:")
            for (e in errors) sb.append("\n").append(e)
        } else {
            sb.append("\nno errors")
        }
        return sb.toString()
    }

    // ------------------------------------------------------------ reflection

    private fun findField(obj: Any, name: String): java.lang.reflect.Field? {
        val tag = obj.javaClass.name + "." + name
        if (fieldCache.containsKey(tag)) {
            val cached = fieldCache[tag]
            if (cached == null || cached.declaringClass.isInstance(obj)) return cached
        }
        var cls: Class<*>? = obj.javaClass
        var found: java.lang.reflect.Field? = null
        while (cls != null) {
            try {
                val f = cls.getDeclaredField(name)
                f.isAccessible = true
                found = f
                break
            } catch (_: Throwable) {
                cls = cls.superclass
            }
        }
        fieldCache[tag] = found
        return found
    }

    private fun privateField(obj: Any, name: String): Any? {
        val f = findField(obj, name) ?: return null
        return try {
            f.get(obj)
        } catch (t: Throwable) {
            null
        }
    }

    private fun boolField(obj: Any, name: String): Boolean {
        val f = findField(obj, name) ?: return false
        return try {
            f.getBoolean(obj)
        } catch (t: Throwable) {
            false
        }
    }

    private fun floatField(obj: Any, name: String): Float? {
        val f = findField(obj, name) ?: return null
        return try {
            f.getFloat(obj)
        } catch (t: Throwable) {
            null
        }
    }

    private fun tailRemoved(): Boolean = try {
        removeMessageTail
    } catch (t: Throwable) {
        false
    }

    // Effect contract used by the single Choreographer loop.
    private interface Effect {
        fun step(now: Long, heavy: Boolean): Boolean
        fun stop()
    }

    // ------------------------------------------------------------ frame effects

    private class GlassFade(
        private val view: View,
        durationMs: Int,
        private val start: Float = 1.0f
    ) : Effect {
        private val duration = max(durationMs.toFloat(), 1f)
        private val t0 = SystemClock.uptimeMillis()

        override fun step(now: Long, heavy: Boolean): Boolean {
            val t = (now - t0) / duration
            if (t < 0f) return true
            if (t >= 1f) {
                stop()
                return false
            }
            if (heavy) applyGlass(view, start * (1f - t) * (1f - t))
            return true
        }

        override fun stop() = clearEffect(view)
    }

    private class MenuBlur(
        private val view: View,
        private val radius: Float,
        durationMs: Int
    ) : Effect {
        private val duration = max(durationMs.toFloat(), 1f)
        private val t0 = SystemClock.uptimeMillis()

        override fun step(now: Long, heavy: Boolean): Boolean {
            val t = (now - t0) / duration
            if (t >= 1f) {
                stop()
                return false
            }
            if (heavy) {
                val effect = blurEffect(radius * (1f - t) * (1f - t))
                if (Build.VERSION.SDK_INT >= 31) view.setRenderEffect(effect)
            }
            return true
        }

        override fun stop() = clearEffect(view)
    }

    private class LensEffect(
        private val view: View,
        var cx: Float,
        var cy: Float,
        private val radius: Float,
        private val power: Float,
        private val bouncy: Boolean,
        private val rim: Float
    ) : Effect {
        var target = 1.0f
        var p = 0.0f
        var v = 0.0f
        private var shownP = Float.NaN
        private var shownX = Float.NaN
        private var shownY = Float.NaN
        private val t0 = SystemClock.uptimeMillis()
        private var last = t0

        override fun step(now: Long, heavy: Boolean): Boolean {
            val dt = min((now - last) / 1000.0f, 0.032f)
            last = now
            if (target > 0f && now - t0 > 10000) target = 0f
            val stiffness = if (target > 0f) 520f else 260f
            val damping = 2f * sqrt(stiffness) * (if (bouncy) 0.5f else 1.0f)
            val sp = 1f / speed()
            v += ((target - p) * stiffness - v * damping) * dt * sp
            p += v * dt * sp
            if (target <= 0f && abs(p) < 0.012f && abs(v) < 0.12f) {
                stop()
                return false
            }
            if (heavy) {
                val cur = p * power
                if (showedP.isNaN() || abs(cur - shownP) > 0.004f || abs(cx - shownX) > 0.5f || abs(cy - shownY) > 0.5f) {
                    shownP = cur
                    shownX = cx
                    shownY = cy
                    applyLens(view, cx, cy, radius, cur, rim)
                }
            }
            return true
        }

        override fun stop() = clearEffect(view)
    }

    private class BackTrack(
        private val view: View,
        private val container: View,
        width: Int,
        private val scaleDelta: Float,
        private val predictive: Boolean
    ) : Effect {
        private val w = max(width.toFloat(), 1f)
        private var fading = false
        private var fadeT0 = 0L
        private var fadeK0 = 1f
        private var fadeMs = BACK_FADE_MS
        private var q = 0f
        private var k = 1f
        private var lastK = -1f
        private var lastS = -1f
        private var t0 = SystemClock.uptimeMillis()
        private var last = t0

        fun startFade() {
            if (fading) return
            fading = true
            fadeT0 = SystemClock.uptimeMillis()
            fadeK0 = k
            fadeMs = BACK_FADE_MS * speed()
            t0 = fadeT0
        }

        override fun step(now: Long, heavy: Boolean): Boolean {
            if (now - t0 > 8000) {
                stop()
                return false
            }
            last = now
            if (!fading) {
                val target = if (predictive) clamp01(backPred) else clamp01(container.translationX / w)
                q += (target - q) * 0.5f
                k = 1f - 0.4f * q
                if (!predictive && q >= 0.55f) startFade()
            }
            if (fading) {
                val t = (now - fadeT0) / fadeMs
                if (t >= 1f) {
                    stop()
                    return false
                }
                val rest = 1f - t
                k = fadeK0 * rest * rest
            }
            if (scaleDelta != 0f) {
                val s = 1f - scaleDelta * k
                if (abs(s - lastS) > 0.0003f) {
                    lastS = s
                    view.scaleX = s
                    view.scaleY = s
                }
            }
            if (heavy && abs(k - lastK) > 0.012f) {
                lastK = k
                applyGlass(view, k)
            }
            return true
        }

        override fun stop() {
            clearEffect(view)
            try {
                view.scaleX = 1f
                view.scaleY = 1f
            } catch (_: Throwable) {
            }
        }
    }

    private class PageTrack(
        private val page: View,
        private val start: Float
    ) : Effect {
        private var k = start
        private var lastK = -1f
        private val t0 = SystemClock.uptimeMillis()

        override fun step(now: Long, heavy: Boolean): Boolean {
            if (now - t0 > 15000) {
                stop()
                return false
            }
            if (page.visibility != View.VISIBLE) {
                stop()
                return false
            }
            val width = page.width.toFloat()
            if (width <= 0f) return true
            val shift = abs(page.translationX)
            if (shift < 1f) {
                stop()
                return false
            }
            k = start * min(shift / width, 1f)
            if (heavy && abs(k - lastK) > 0.03f) {
                lastK = k
                applyGlass(page, k)
            }
            return true
        }

        override fun stop() = clearEffect(page)
    }

    private class TabGlide(
        private val tab: View,
        private val layout: View
    ) : Effect {
        private var started = false
        private var drawable: GradientDrawable? = null
        private val slots = ArrayList<FloatArray>() // [center, width]
        private var alpha = 0f
        private var fadeT0 = 0L
        private var fadeA0 = 0f
        private val t0 = SystemClock.uptimeMillis()
        private var last = t0
        private var cacheBounds: IntArray? = null
        private var cacheAlpha = -1

        override fun step(now: Long, heavy: Boolean): Boolean {
            val dt = (now - last).toFloat()
            last = now
            if (now - t0 > 15000) {
                stop()
                return false
            }
            val dragging = boolField(layout, "isInLongPress")
            if (!started) {
                if (!dragging) return !gDone
                started = true
                glideTakeover()
                if (ExInuConfig.gtShine) create()
            }
            val sp = speed()
            if (dragging) {
                fadeT0 = 0L
                alpha = min(1f, alpha + dt / (120f * sp))
            } else {
                if (fadeT0 == 0L) {
                    fadeT0 = now
                    fadeA0 = alpha
                }
                var t = (now - fadeT0) / (280f * sp)
                if (t >= 1f) {
                    stop()
                    return false
                }
                alpha = fadeA0 * (1f - t) * (1f - t)
            }
            if (drawable != null) place()
            return true
        }

        private fun create() {
            slots.clear()
            for (i in 0 until (layout as? ViewGroup)?.childCount.orZero()) {
                val child = (layout as? ViewGroup)?.getChildAt(i) ?: continue
                if (child.visibility != View.VISIBLE) continue
                val w = child.width.toFloat()
                slots.add(floatArrayOf(child.x + w / 2f, w))
            }
            slots.sortBy { it[0] }
            val d = outlineDrawable(metrics(layout))
            drawable = d
            layout.overlay.add(d)
        }

        private fun widthAt(x: Float): Float {
            if (slots.isEmpty()) return 0f
            if (x <= slots[0][0]) return slots[0][1]
            for (i in 0 until slots.size - 1) {
                val c0 = slots[i][0]
                val w0 = slots[i][1]
                val c1 = slots[i + 1][0]
                val w1 = slots[i + 1][1]
                if (x <= c1) {
                    if (c1 <= c0) return w0
                    return w0 + (w1 - w0) * (x - c0) / (c1 - c0)
                }
            }
            return slots[slots.size - 1][1]
        }

        private fun place() {
            val center = floatField(layout, "animatedLongSelectedViewCenterX") ?: return
            val offset = floatField(layout, "animatedLongSelectedViewOffsetX") ?: return
            val x = center + offset
            val width = widthAt(x)
            val fullH = layout.height.toFloat()
            val height = fullH - layout.paddingTop - layout.paddingBottom
            if (width <= 0f || height <= 0f) return
            val top = (fullH - height) / 2f
            val bounds = intArrayOf((x - width / 2f).roundToInt(), top.roundToInt(),
                (x + width / 2f).roundToInt(), (top + height).roundToInt())
            val d = drawable ?: return
            var changed = false
            if (cacheBounds == null || !cacheBounds!!.contentEquals(bounds)) {
                cacheBounds = bounds
                d.cornerRadius = height / 2f
                d.setBounds(bounds[0], bounds[1], bounds[2], bounds[3])
                changed = true
            }
            val a = (255 * alpha).toInt()
            if (cacheAlpha != a) {
                cacheAlpha = a
                d.alpha = a
                changed = true
            }
            if (changed) d.invalidateSelf()
        }

        override fun stop() {
            val d = drawable ?: return
            try {
                layout.overlay.remove(d)
            } catch (_: Throwable) {
            }
            drawable = null
        }
    }

    private class SelectionLayer(val list: RecyclerView) {
        private val frames = HashMap<String, FrameEntry>()
        private val dying = ArrayList<DyingFrame>()
        private var alive = true
        var keepUntil = 0L
        private val observer = list.viewTreeObserver
        private val listener = ViewTreeObserver.OnPreDrawListener {
            try {
                sync()
            } catch (t: Throwable) {
                report("selection sync", t)
            }
            true
        }

        init {
            observer.addOnPreDrawListener(listener)
        }

        private class FrameEntry(val d: GradientDrawable, var t0: Long?, val style: Int, val density: Float) {
            var ring: GradientDrawable? = null
            var ringT0: Long = 0L
            var rect: FloatArray? = null
            var radii: FloatArray? = null
            val cache = DrawCache(density)
            val ringCache = DrawCache(density)
        }

        private class DyingFrame(
            val d: GradientDrawable, val rect: FloatArray, val radii: FloatArray,
            val t0: Long, val a0: Float, val shrink: Boolean, val density: Float,
            val cache: DrawCache
        )

        fun isFor(other: RecyclerView): Boolean = alive && list === other

        fun sync() {
            if (!alive) return
            if (layer !== this) {
                destroy()
                return
            }
            if (!ExInuConfig.gtSelect || !list.isAttachedToWindow) {
                dropLayer()
                return
            }
            val grace = SystemClock.uptimeMillis() < keepUntil
            var mode = false
            val found = ArrayList<Pair<View, String>>()
            val selected = HashSet<String>()
            for (i in 0 until list.childCount) {
                val cell = list.getChildAt(i) ?: continue
                if (!msgCells.containsKey(cell)) continue
                if (cell is ChatMessageCell && cell.isCheckBoxVisible) {
                    mode = true
                } else if (!grace) {
                    continue
                }
                if (cell.visibility != View.VISIBLE || cell.alpha < 0.05f) continue
                val key = cellKey(cell) ?: continue
                found.add(Pair(cell, key))
                if (checkedCells.containsKey(cell)) selected.add(key)
            }
            val now = SystemClock.uptimeMillis()
            if (!mode && !grace) {
                selFresh.clear()
                for (key in ArrayList(frames.keys)) retire(key, now, true)
                tickDying(now)
                if (dying.isNotEmpty()) list.postInvalidateOnAnimation() else dropLayer()
                return
            }
            val d = metrics(list)
            val radCfg = bubbleRadius()
            val shapes = LinkedHashMap<String, ArrayList<Pair<FloatArray, FloatArray>>>()
            for ((cell, key) in found) {
                if (!selected.contains(key)) continue
                val geo = bubbleGeometry(cell, d, radCfg) ?: continue
                shapes.getOrPut(key) { ArrayList() }.add(geo)
            }
            val visible = HashSet<String>()
            for ((_, key) in found) visible.add(key)
            for (key in ArrayList(frames.keys)) {
                if (!shapes.containsKey(key)) retire(key, now, visible.contains(key))
            }
            for ((key, parts) in shapes) place(key, parts, d, now)
            tickDying(now)
            if (animating()) list.postInvalidateOnAnimation()
        }

        private fun place(key: String, parts: List<Pair<FloatArray, FloatArray>>, density: Float, now: Long) {
            var l = Float.MAX_VALUE
            var t = Float.MAX_VALUE
            var r = -Float.MAX_VALUE
            var b = -Float.MAX_VALUE
            for ((rect, _) in parts) {
                l = min(l, rect[0]); t = min(t, rect[1]); r = max(r, rect[2]); b = max(b, rect[3])
            }
            val radii: FloatArray
            if (parts.size == 1) {
                radii = parts[0].second
            } else {
                val corners = arrayOf(floatArrayOf(l, t), floatArrayOf(r, t), floatArrayOf(r, b), floatArrayOf(l, b))
                radii = FloatArray(4)
                for (idx in 0..3) {
                    val cx = corners[idx][0]
                    val cy = corners[idx][1]
                    var best = 0f
                    var bestD = Float.MAX_VALUE
                    for ((rr, rad) in parts) {
                        val px = if (idx == 0 || idx == 3) rr[0] else rr[2]
                        val py = if (idx == 0 || idx == 1) rr[1] else rr[3]
                        val dist = abs(px - cx) + abs(py - cy)
                        if (dist < bestD) {
                            bestD = dist
                            best = rad[idx]
                        }
                    }
                    radii[idx] = best
                }
            }
            val rect = floatArrayOf(l, t, r, b)
            val sp = speed()
            var entry = frames[key]
            if (entry == null) {
                val style = ExInuConfig.gtSelectAnim
                val fresh = selFresh.remove(key) && style > 0
                val drawable = frameDrawable(density)
                drawable.alpha = if (fresh) 0 else 255
                list.overlay.add(drawable)
                entry = FrameEntry(drawable, if (fresh) now else null, style, density)
                if (fresh && style == 3) {
                    val ring = ringDrawable(density)
                    ring.alpha = 0
                    list.overlay.add(ring)
                    entry.ring = ring
                    entry.ringT0 = now
                }
                frames[key] = entry
            }
            entry.rect = rect
            entry.radii = radii

            var scale = 1f
            var alpha = 255f
            entry.t0?.let { t0 ->
                var t = (now - t0) / (SELECT_POP_MS * sp)
                if (t >= 1f) {
                    entry.t0 = null
                } else {
                    t = max(t, 0f)
                    alpha = 255f * min(1f, t / 0.4f)
                    if (entry.style >= 2) {
                        scale = 0.9f + 0.1f * overshoot(2.4f).getInterpolation(t)
                    }
                }
            }
            applyShape(entry.d, rect, radii, scale, alpha, entry.cache)

            entry.ring?.let { ring ->
                var t = (now - entry.ringT0) / (SELECT_RING_MS * sp)
                if (t >= 1f) {
                    overlayRemove(ring)
                    entry.ring = null
                } else {
                    t = max(t, 0f)
                    val e = 1f - (1f - t) * (1f - t)
                    applyShape(ring, rect, radii, 1f, 190f * (1f - t) * (1f - t), entry.ringCache, e * 14f * density)
                }
            }
        }

        private fun retire(key: String, now: Long, animate: Boolean) {
            val entry = frames.remove(key) ?: return
            entry.ring?.let { overlayRemove(it) }
            entry.ring = null
            val style = ExInuConfig.gtSelectAnim
            val rect = entry.rect
            if (!animate || style == 0 || rect == null) {
                overlayRemove(entry.d)
                return
            }
            val radii = entry.radii ?: FloatArray(4)
            val a0 = if (entry.cache.alpha < 0) 255f else entry.cache.alpha.toFloat()
            val dy = DyingFrame(entry.d, rect, radii, now, a0, style >= 2, entry.density, entry.cache)
            dying.add(dy)
        }

        private fun tickDying(now: Long) {
            if (dying.isEmpty()) return
            val duration = SELECT_DIE_MS * speed()
            val it = dying.iterator()
            while (it.hasNext()) {
                val fx = it.next()
                val t = (now - fx.t0) / duration
                if (t >= 1f) {
                    overlayRemove(fx.d)
                    it.remove()
                    continue
                }
                val e = 1f - (1f - t) * (1f - t)
                val scale = if (fx.shrink) 1f - 0.06f * e else 1f
                applyShape(fx.d, fx.rect, fx.radii, scale, fx.a0 * (1f - e), fx.cache)
            }
        }

        private fun animating(): Boolean {
            if (dying.isNotEmpty()) return true
            for (e in frames.values) if (e.t0 != null || e.ring != null) return true
            return false
        }

        private fun overlayRemove(d: Drawable) {
            try {
                list.overlay.remove(d)
            } catch (_: Throwable) {
            }
        }

        fun destroy() {
            if (!alive) return
            alive = false
            try {
                if (observer.isAlive) observer.removeOnPreDrawListener(listener)
            } catch (_: Throwable) {
            }
            try {
                val cur = list.viewTreeObserver
                if (cur.isAlive) cur.removeOnPreDrawListener(listener)
            } catch (_: Throwable) {
            }
            for (e in frames.values) {
                overlayRemove(e.d)
                e.ring?.let { overlayRemove(it) }
            }
            frames.clear()
            for (fx in dying) overlayRemove(fx.d)
            dying.clear()
            try {
                list.invalidate()
            } catch (_: Throwable) {
            }
        }
    }

    // ------------------------------------------------------------ engine

    private fun runEffect(slot: String, effect: Effect) {
        fx.remove(slot)?.let { old ->
            try { old.stop() } catch (_: Throwable) {}
        }
        fx[slot] = effect
        if (!ticking) {
            ticking = true
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    private fun stopSlot(slot: String) {
        fx.remove(slot)?.let { old ->
            try { old.stop() } catch (_: Throwable) {}
        }
    }

    private fun doFrame() {
        try {
            val started = System.nanoTime()
            val now = SystemClock.uptimeMillis()
            var heavy = true
            if (slowFrame) {
                slowFrame = false
                heavy = false
                stats["s_skipped"] = (stats["s_skipped"] ?: 0) + 1
            }
            val it = fx.entries.iterator()
            while (it.hasNext()) {
                val (slot, effect) = it.next()
                val alive = try {
                    effect.step(now, heavy)
                } catch (t: Throwable) {
                    report("fx $slot", t)
                    try { effect.stop() } catch (_: Throwable) {}
                    false
                }
                if (!alive) it.remove()
            }
            val spent = (System.nanoTime() - started) / 1_000_000_000.0f
            if (heavy && spent > FRAME_BUDGET_S) slowFrame = true
            if (ExInuConfig.gtTrace && spent > 0.012f) {
                trace("slow engine frame: ${(spent * 1000).toInt()}ms fx=${fx.keys}")
            }
        } finally {
            if (fx.isNotEmpty()) {
                try {
                    Choreographer.getInstance().postFrameCallback(frameCallback)
                } catch (t: Throwable) {
                    ticking = false
                    report("frame repost", t)
                }
            } else {
                ticking = false
            }
        }
    }

    // ------------------------------------------------------------ RenderEffect

    private fun clearEffect(view: View) {
        if (Build.VERSION.SDK_INT >= 31) {
            try { view.setRenderEffect(null) } catch (_: Throwable) {}
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun blurEffect(radius: Float): android.graphics.RenderEffect? {
        if (radius < 1f || Build.VERSION.SDK_INT < 31) return null
        return android.graphics.RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyGlass(view: View, k: Float) {
        if (Build.VERSION.SDK_INT < 31) return
        val variant = ExInuConfig.gtGlass
        if (variant == 0) return
        if (k < 0.015f) {
            clearEffect(view)
            return
        }
        val d = metrics(view)
        val radius = level(ExInuConfig.gtGlassLevel, GLASS_BLUR_DP) * d * k
        val power = level(ExInuConfig.gtGlassLevel, GLASS_POWER) * k
        val width = view.width.toFloat()
        val height = view.height.toFloat()
        val sized = width > 0f && height > 0f
        var effect: android.graphics.RenderEffect? = null

        if (Build.VERSION.SDK_INT >= 33) {
            val shader = shaders["liquid"] as? RuntimeShader
            if (variant == 2 && sized && shader != null) {
                shader.setFloatUniform("size", width, height)
                shader.setFloatUniform("p", power)
                effect = android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "img")
                blurEffect(radius * 0.45f)?.let { blur ->
                    effect = android.graphics.RenderEffect.createChainEffect(effect!!, blur)
                }
            } else if (variant == 4 && sized) {
                val zoomShader = shaders["zoom"] as? RuntimeShader
                if (zoomShader != null) {
                    zoomShader.setFloatUniform("size", width, height)
                    zoomShader.setFloatUniform("p", power)
                    effect = android.graphics.RenderEffect.createRuntimeShaderEffect(zoomShader, "img")
                }
            } else if (variant == 5 && sized) {
                val ribbedShader = shaders["ribbed"] as? RuntimeShader
                if (ribbedShader != null) {
                    ribbedShader.setFloatUniform("size", width, height)
                    ribbedShader.setFloatUniform("cell", 14f * d)
                    ribbedShader.setFloatUniform("p", power)
                    effect = android.graphics.RenderEffect.createRuntimeShaderEffect(ribbedShader, "img")
                    blurEffect(radius * 0.3f)?.let { blur ->
                        effect = android.graphics.RenderEffect.createChainEffect(effect!!, blur)
                    }
                }
            }
        }
        if (variant == 3) {
            // tinted
            val matrix = ColorMatrix()
            matrix.setSaturation(1f + 0.5f * power)
            val dim = ColorMatrix()
            val b = 1f - min(0.3f, 0.2f * power)
            dim.setScale(b, b, b, 1f)
            matrix.postConcat(dim)
            val colorFilter = ColorMatrixColorFilter(matrix)
            val blur = blurEffect(radius)
            effect = if (blur != null) {
                android.graphics.RenderEffect.createColorFilterEffect(colorFilter, blur)
            } else {
                android.graphics.RenderEffect.createColorFilterEffect(colorFilter)
            }
        }
        if (effect == null) effect = blurEffect(radius)
        view.setRenderEffect(effect)
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyLens(view: View, cx: Float, cy: Float, radius: Float, p: Float, rim: Float) {
        if (Build.VERSION.SDK_INT < 33) return
        val shader = shaders["lens"] as? RuntimeShader ?: return
        if (abs(p) < 0.01f) {
            clearEffect(view)
            return
        }
        shader.setFloatUniform("size", view.width.toFloat(), view.height.toFloat())
        shader.setFloatUniform("center", cx, cy)
        shader.setFloatUniform("radius", radius)
        shader.setFloatUniform("rim", rim)
        shader.setFloatUniform("p", p)
        view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "img"))
    }

    // ------------------------------------------------------------ touch handling

    @JvmStatic
    fun onTouch(activity: Activity, ev: MotionEvent) {
        if (!enabled()) {
            release()
            return
        }
        val action = ev.actionMasked
        when (action) {
            ACTION_DOWN -> {
                val down = ev.downTime
                if (down != gDown) {
                    gSwipe = -1L
                    gApplied?.let { safeRelease(it) }
                    gDown = down
                    gToken++
                    gCandidate = null
                    gApplied = null
                    gDone = false
                    stats["s_touches"] = (stats["s_touches"] ?: 0) + 1
                    val token = gToken
                    AndroidUtilities.runOnUIThread({ applyPress(token) }, PRESS_DELAY_MS)
                }
                val decor = activity.window?.decorView as? ViewGroup ?: return
                val target = findTarget(decor, ev.rawX, ev.rawY)
                val kind = target?.let { qualifies(it) } ?: 0
                if (kind < 0) {
                    gCandidate = null
                } else if (kind > 0) {
                    gCandidate = target
                    gKind = kind
                    gX = ev.x
                    gY = ev.y
                    if (kind in 5..6) {
                        val token = gToken
                        AndroidUtilities.runOnUIThread({ applyPress(token) }, 0)
                    } else if (kind == 4) {
                        watchTabs(target!!)
                    }
                }
            }
            ACTION_MOVE -> {
                if (follow) onMove(ev)
            }
            ACTION_UP, ACTION_CANCEL -> endGesture(action, false)
        }
    }

    @JvmStatic
    fun onWindowTouch(ev: MotionEvent) {
        if (!enabled()) return
        val action = ev.actionMasked
        if (action == ACTION_MOVE) {
            if (follow) onMove(ev)
        } else if (action == ACTION_UP || action == ACTION_CANCEL) {
            endGesture(action, true)
        }
    }

    private fun endGesture(action: Int, window: Boolean) {
        if (gDone || !ExInuConfig.gtPressEnabled) return
        if (action == ACTION_CANCEL && !window && gSwipe == gDown && hooksOk["touch_end"] == true) {
            val candidate = gCandidate
            gToken++
            gCandidate = null
            if (gApplied == null && candidate != null) {
                try {
                    if (press(candidate)) gApplied = candidate
                } catch (t: Throwable) {
                    report("press", t)
                }
            }
            gApplied?.let { lensToList(it) }
            trace("press held: folder swipe, applied=${gApplied != null}")
            return
        }
        if (ExInuConfig.gtTrace) {
            trace("gesture end action=$action window=$window applied=${gApplied != null}")
        }
        gDone = true
        gToken++
        val applied = gApplied
        val candidate = gCandidate
        gApplied = null
        gCandidate = null
        if (applied != null) {
            releaseView(applied)
        } else if (action == ACTION_UP && candidate != null) {
            press(candidate)
            val pulse = TAP_PULSE_MS + if (gKind in 5..6) 60 else 0
            AndroidUtilities.runOnUIThread({ safeRelease(candidate) }, pulse)
        }
    }

    private fun release() {
        if (gApplied != null) {
            gApplied?.let { safeRelease(it) }
            gApplied = null
        }
        gCandidate = null
        gDone = true
        gToken++
    }

    private fun safeRelease(view: View) {
        try { releaseView(view) } catch (t: Throwable) { report("release", t) }
    }

    private fun applyPress(token: Int) {
        if (token != gToken || gDone || gApplied != null) return
        val candidate = gCandidate ?: return
        try {
            if (press(candidate)) gApplied = candidate
        } catch (t: Throwable) {
            report("press", t)
        }
    }

    private fun findTarget(root: View, rawX: Float, rawY: Float): View? {
        val loc = IntArray(2)
        var current = root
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

    private fun qualifies(view: View): Int {
        if (!view.isEnabled || view.visibility != View.VISIBLE) return 0
        val height = view.height
        if (view.width <= 0 || height <= 0) return 0
        metrics(view)
        if (height > screenHeight * 0.5f) return 0
        try {
            if (view.onCheckIsTextEditor()) {
                return if (ExInuConfig.gtInputs) 3 else -1
            }
        } catch (_: Throwable) {}

        val name = try { view.javaClass.name } catch (_: Throwable) { "" }
        val inList = view.parent is RecyclerView
        val fullRow = inList && view.width >= (view.parent as ViewGroup).width * 0.85f
        if ("ChatMessageCell" in name) return -1
        if (inList) {
            return if (fullRow) {
                if (ExInuConfig.gtLists) 2 else -1
            } else {
                if (ExInuConfig.gtPressTiles) 4 else -1
            }
        }
        if (name.endsWith("GlassTabView")) return if (ExInuConfig.gtTabbar) 4 else -1
        if (name.endsWith("ActionBarMenuSubItem")) return if (ExInuConfig.gtMenuItems) 5 else -1
        if (name.endsWith("SlideTextView")) return if (ExInuConfig.gtVoiceCancel) 6 else -1
        if (!view.isClickable) return 0
        return if (ExInuConfig.gtPressButtons) 1 else -1
    }

    // ------------------------------------------------------------ press / release

    private fun press(view: View): Boolean {
        if (!ExInuConfig.gtPressEnabled) return false
        val wasTracked = tracked.containsKey(view)
        if (!wasTracked && (abs(view.scaleX - 1f) > 0.01f || abs(view.scaleY - 1f) > 0.01f)) {
            return false
        }
        if (gKind == 6) return pressCancel(view)

        val width = view.width
        val height = view.height
        val d = metrics(view)
        tracked[view] = true
        stats["s_presses"] = (stats["s_presses"] ?: 0) + 1
        if (ExInuConfig.gtTrace) trace("press ${view.javaClass.simpleName} kind=$gKind ${width}x$height")
        haptic(view)

        val kind = gKind
        val editor = kind == 3
        val style = ExInuConfig.gtPressStyle
        if (editor && style == 4) {
            // no squeeze for editors when style is "no squeeze"
        } else if (editor) {
            val depth = level(ExInuConfig.gtPressDepth, DEPTH_VALUES)
            val eff = min(depth * 0.4f, 5f * d / max(width, height).toFloat())
            view.animate().scaleX(1f - eff).scaleY(1f - eff)
                .setDuration((110 * speed()).toLong())
                .setInterpolator(decel).start()
        } else if (style != 4) {
            val depth = level(ExInuConfig.gtPressDepth, DEPTH_VALUES)
            val maxPx = 16f * d * (depth / 0.09f)
            val eff = min(depth, maxPx / max(width, height).toFloat())
            val (sx, sy) = when (style) {
                2 -> Pair(1f + eff * 0.5f, 1f - eff) // jelly
                3 -> Pair(1f + eff * 0.6f, 1f + eff * 0.6f) // lift
                else -> Pair(1f - eff, 1f - eff) // squeeze / spring
            }
            view.animate().scaleX(sx).scaleY(sy)
                .setDuration((110 * speed()).toLong())
                .setInterpolator(decel).start()
        }

        var cx = gX
        var cy = gY
        if (cx < 0 || cx > width || cy < 0 || cy > height) {
            cx = width / 2f
            cy = height / 2f
        }
        val lens = ExInuConfig.gtLens && !editor && shaders["lens"] != null
        val square = kind == 1 && abs(width - height) <= 6 * d
        val small = square && max(width, height) <= 64 * d
        if (lens) {
            var radius = min(max(max(width, height) * 0.5f, 48f * d), 96f * d)
            var lx = if (small) width / 2f else cx
            var ly = if (small) height / 2f else cy
            var margin = 0f
            if (kind in listOf(1, 4)) {
                radius = min(radius, min(width, height) * 0.5f)
                margin = radius
                lx = lx.coerceIn(margin, width - margin)
                ly = ly.coerceIn(margin, height - margin)
            }
            runEffect("lens", LensEffect(view, lx, ly, radius,
                level(ExInuConfig.gtPressDepth, LENS_VALUES),
                bouncy = style in listOf(1, 2),
                rim = if (kind == 2) 1f else 0f))
            lensBaseX = lx
            lensBaseY = ly
            lensBaseW = width.toFloat()
            lensBaseH = height.toFloat()
            lensMargin = margin
            lensOwner = WeakReference(view)
            lensHost = WeakReference(view)
            follow = !small && ExInuConfig.gtLensFollow
        }
        if (ExInuConfig.gtShine && (kind in listOf(2, 4, 5) || small)) {
            shine(view, true, width, height, d, if (lens) 0.6f else 1f, cx, cy, kind)
        }
        return true
    }

    private fun pressCancel(view: View): Boolean {
        try {
            val rect = privateField(view, "cancelRect") as? Rect ?: return false
            if (rect.isEmpty) return false
            val cx = gX.toInt()
            val cy = gY.toInt()
            if (!rect.contains(cx, cy)) return false
            val d = metrics(view)
            val pad = (4 * d).toInt()
            cancelBounds.set(rect.left - pad, rect.top - pad, rect.right + pad, rect.bottom + pad)
        } catch (t: Throwable) {
            report("cancel rect", t)
            return false
        }
        tracked[view] = true
        stats["s_presses"] = (stats["s_presses"] ?: 0) + 1
        trace("press cancel ${cancelBounds.left},${cancelBounds.top}-${cancelBounds.right},${cancelBounds.bottom}")
        haptic(view)
        val lens = ExInuConfig.gtLens && shaders["lens"] != null
        if (lens) {
            val d = metrics(view)
            var radius = min(max((cancelBounds.width()) * 0.35f, 18f * d), 40f * d)
            radius = min(radius, view.height / 2f)
            runEffect("lens", LensEffect(view,
                (cancelBounds.left + cancelBounds.right) / 2f,
                (cancelBounds.top + cancelBounds.bottom) / 2f,
                radius,
                level(ExInuConfig.gtPressDepth, LENS_VALUES),
                bouncy = ExInuConfig.gtPressStyle in listOf(1, 2), rim = 0f))
            lensOwner = WeakReference(view)
            lensHost = WeakReference(view)
            lensMargin = 0f
            follow = false
        }
        if (ExInuConfig.gtShine) {
            shine(view, true, view.width, view.height, metrics(view), if (lens) 0.6f else 1f, kind = 6)
        }
        return true
    }

    private fun releaseView(view: View) {
        if (!tracked.containsKey(view)) return
        val style = ExInuConfig.gtPressStyle
        val sp = speed()
        val (interp, duration) = when (style) {
            1 -> Pair(overshoot(3f), 340)
            2 -> Pair(overshoot(4.5f), 420)
            3 -> Pair(overshoot(2f), 320)
            else -> Pair(decel, 240)
        }
        if (style != 4 || abs(view.scaleX - 1f) > 0.001f) {
            view.animate().scaleX(1f).scaleY(1f)
                .setDuration((duration * sp).toLong())
                .setInterpolator(interp).start()
        }
        val lens = fx["lens"]
        if (lens is LensEffect && lensOwner?.get() === view) {
            lens.target = 0f
            follow = false
        }
        if (shines.containsKey(view)) {
            shine(view, false, view.width, view.height, metrics(view), 1f)
        }
    }

    private fun haptic(view: View) {
        val constant = levelInt(ExInuConfig.gtHaptic, HAPTIC_VALUES)
        if (constant == 0) return
        val now = SystemClock.uptimeMillis()
        if (now - lastHaptic < 60) return
        lastHaptic = now
        try { view.performHapticFeedback(constant) } catch (t: Throwable) { report("haptic", t) }
    }

    private fun onMove(ev: MotionEvent) {
        val stamp = ev.eventTime
        if (stamp == mvTime) return
        mvTime = stamp
        val lens = fx["lens"] as? LensEffect ?: run {
            follow = false
            return
        }
        val view = lensHost?.get() ?: run {
            follow = false
            return
        }
        val loc = IntArray(2)
        view.getLocationOnScreen(loc)
        val sx = view.scaleX.coerceAtLeast(0.001f)
        val sy = view.scaleY.coerceAtLeast(0.001f)
        val x = (ev.rawX - loc[0]) / sx
        val y = (ev.rawY - loc[1]) / sy
        val m = lensMargin
        lens.cx = x.coerceIn(m, lensBaseW - m)
        lens.cy = y.coerceIn(m, lensBaseH - m)
    }

    private fun lensToList(row: View) {
        val lens = fx["lens"] as? LensEffect ?: return
        if (lens.target == 0f || lensHost?.get() !== row) return
        val parent = row.parent as? RecyclerView ?: return
        val pw = parent.width.toFloat()
        val ph = parent.height.toFloat()
        if (pw <= 0f || ph <= 0f) return
        try {
            val sx = row.scaleX
            val sy = row.scaleY
            val px = row.pivotX
            val py = row.pivotY
            val x = row.left + row.translationX + px + (lens.cx - px) * sx
            val y = row.top + row.translationY + py + (lens.cy - py) * sy
            val moved = LensEffect(parent, x, y, lens.radius, lens.power, lens.bouncy, lens.rim)
            moved.p = lens.p
            moved.v = lens.v
            moved.target = lens.target
            runEffect("lens", moved)
            lensHost = WeakReference(parent)
            lensBaseX = x
            lensBaseY = y
            lensBaseW = pw
            lensBaseH = ph
            lensMargin = 0f
        } catch (t: Throwable) {
            report("lens to list", t)
        }
    }

    private fun watchTabs(tab: View) {
        try {
            if (!tab.javaClass.name.endsWith("GlassTabView")) return
            val layout = tab.parent as? View ?: return
            if (!layout.javaClass.name.endsWith("MainTabsLayout")) return
            runEffect("glide", TabGlide(tab, layout))
        } catch (t: Throwable) {
            report("tabs watch", t)
        }
    }

    private fun glideTakeover() {
        gToken++
        gCandidate = null
        val applied = gApplied
        gApplied = null
        applied?.let { releaseView(it) }
    }

    // ------------------------------------------------------------ shine / frame drawables

    private fun shineColors(gain: Float): IntArray {
        val k = level(ExInuConfig.gtShineLevel, SHINE_VALUES) * gain
        fun a(value: Int) = min(255, (value * k).toInt())
        return if (isDark()) {
            intArrayOf(Color.argb(a(70), 255, 255, 255), Color.argb(a(10), 255, 255, 255), Color.argb(a(100), 255, 255, 255))
        } else {
            intArrayOf(Color.argb(a(12), 0, 0, 0), Color.argb(a(34), 0, 0, 0), Color.argb(a(170), 255, 255, 255))
        }
    }

    private fun outlineDrawable(d: Float): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.orientation = GradientDrawable.Orientation.TL_BR
        val (cTop, cBottom, cStroke) = shineColors(1f).let { Triple(it[0], it[1], it[2]) }
        drawable.colors = intArrayOf(cTop, cBottom)
        drawable.setStroke(max(1, d.toInt()), cStroke)
        drawable.alpha = 0
        return drawable
    }

    private fun shine(view: View, show: Boolean, width: Int, height: Int, d: Float, gain: Float, cx: Float? = null, cy: Float? = null, kind: Int = 1) {
        try {
            var drawable = shines[view]
            if (drawable == null) {
                if (!show) return
                drawable = GradientDrawable()
                drawable.orientation = GradientDrawable.Orientation.TL_BR
                drawable.alpha = 0
                view.overlay.add(drawable)
                shines[view] = drawable
            }
            if (show && width > 0 && height > 0) {
                val (cTop, cBottom, cStroke) = shineColors(gain).let { Triple(it[0], it[1], it[2]) }
                drawable.colors = intArrayOf(cTop, cBottom)
                drawable.setStroke(max(1, d.toInt()), cStroke)
                val small = min(width, height)
                when (kind) {
                    6 -> {
                        drawable.cornerRadius = max(1, cancelBounds.height()) / 2f
                        drawable.setBounds(cancelBounds.left, cancelBounds.top, cancelBounds.right, cancelBounds.bottom)
                    }
                    5 -> {
                        val inset = (6 * d).toInt()
                        drawable.cornerRadius = 12 * d
                        drawable.setBounds(inset, (2 * d).toInt(), width - inset, height - (2 * d).toInt())
                    }
                    4 -> {
                        val radius = if (height <= 48 * d) height / 2f else 14 * d
                        drawable.cornerRadius = radius
                        drawable.setBounds(0, 0, width, height)
                    }
                    2 -> {
                        val inset = if (width > 200 * d) (3 * d).toInt() else 0
                        val radius = min((height - 2 * inset) / 2f, 16 * d)
                        drawable.cornerRadius = radius
                        drawable.setBounds(inset, inset, width - inset, height - inset)
                    }
                    else -> {
                        val r = min(small / 2f, 44f * d)
                        val (x, y) = if (kind == 1 && abs(width - height) <= 6 * d) {
                            Pair(width / 2f, height / 2f)
                        } else {
                            val px = cx ?: (width / 2f)
                            val py = cy ?: (height / 2f)
                            Pair(px.coerceIn(r, width - r), py.coerceIn(r, height - r))
                        }
                        drawable.cornerRadius = r
                        drawable.setBounds((x - r).toInt(), (y - r).toInt(), (x + r).toInt(), (y + r).toInt())
                    }
                }
            }
            shineAnims[view]?.cancel()
            val target = if (show) 255 else 0
            val anim = ObjectAnimator.ofInt(drawable, "alpha", drawable.alpha, target)
            anim.duration = ((if (show) 110 else 300) * speed()).toLong()
            anim.interpolator = decel
            shineAnims[view] = anim
            anim.start()
        } catch (t: Throwable) {
            report("shine", t)
        }
    }

    private fun frameDrawable(d: Float): GradientDrawable {
        val glass = GradientDrawable()
        glass.orientation = GradientDrawable.Orientation.TL_BR
        val (topC, bottomC, stroke) = if (isDark()) {
            Triple(Color.argb(44, 255, 255, 255), Color.argb(6, 255, 255, 255), Color.argb(130, 255, 255, 255))
        } else {
            Triple(Color.argb(8, 0, 0, 0), Color.argb(28, 0, 0, 0), Color.argb(190, 255, 255, 255))
        }
        glass.colors = intArrayOf(topC, bottomC)
        glass.setStroke(max(1, d.toInt()), stroke)
        return glass
    }

    private fun ringDrawable(d: Float): GradientDrawable {
        val ring = GradientDrawable()
        ring.setColor(Color.TRANSPARENT)
        val color = if (isDark()) Color.argb(255, 255, 255, 255) else Color.argb(150, 0, 0, 0)
        ring.setStroke(max(2, (2 * d).toInt()), color)
        return ring
    }

    // ------------------------------------------------------------ selection

    @JvmStatic
    fun onChecked(cell: View, checked: Boolean, animated: Boolean, kind: String = "msg", allChecked: Boolean = false) {
        if (!enabled()) return
        if (kind == "chat") {
            if (checked && animated) {
                if (ExInuConfig.gtSelectChats) flashFrame(cell as? DialogCell)
                if (ExInuConfig.gtSelectHaptic) haptic(cell)
            }
            return
        }
        msgCells[cell] = true
        val on = checked || allChecked
        val was = checkedCells.containsKey(cell)
        if (on) {
            if (!was) checkedCells[cell] = true
        } else if (was) {
            checkedCells.remove(cell)
        }
        val byFinger = on && animated && !was
        if (byFinger) {
            stats["s_selections"] = (stats["s_selections"] ?: 0) + 1
            trace("msg selected")
            if (ExInuConfig.gtSelectHaptic) haptic(cell)
        }
        if (!ExInuConfig.gtSelect) return
        if (byFinger) {
            val key = cellKey(cell)
            if (key != null) selFresh.add(key)
        }
        if (on) {
            ensureLayer(cell.parent as? RecyclerView, animated)
        } else {
            layer?.list?.invalidate()
        }
    }

    private fun ensureLayer(listview: RecyclerView?, byUser: Boolean = false) {
        if (listview == null) return
        var lay = layer
        val created = lay == null || !lay.isFor(listview)
        if (created) {
            dropLayer()
            try {
                lay = SelectionLayer(listview)
                layer = lay
            } catch (t: Throwable) {
                report("selection layer", t)
                return
            }
        }
        if (created || byUser) {
            lay!!.keepUntil = SystemClock.uptimeMillis() + 600
        }
        try { listview.invalidate() } catch (_: Throwable) {}
    }

    private fun dropLayer() {
        val lay = layer
        layer = null
        lay?.destroy()
    }

    private fun cellKey(cell: View): String? {
        try {
            if (cell !is ChatMessageCell) return null
            val group = cell.getCurrentMessagesGroup()
            if (group != null && group.messages.size > 1) {
                return "g${group.groupId}"
            }
            val msg = cell.getMessageObject() ?: return null
            return "m${msg.id}"
        } catch (t: Throwable) {
            report("cell key", t)
            return null
        }
    }

    private fun bubbleGeometry(cell: View, d: Float, radCfg: Float): Pair<FloatArray, FloatArray>? {
        if (cell !is ChatMessageCell) return null
        val local = bubbleLocal(cell, d, radCfg) ?: return null
        val (rect, radii) = local
        val sx = cell.scaleX
        val sy = cell.scaleY
        val px = cell.pivotX
        val py = cell.pivotY
        val x0 = cell.left + cell.translationX
        val y0 = cell.top + cell.translationY
        val l = x0 + px + (rect[0] - px) * sx
        val r = x0 + px + (rect[2] - px) * sx
        val t = y0 + py + (rect[1] - py) * sy
        val b = y0 + py + (rect[3] - py) * sy
        val k = min(sx, sy)
        return Pair(floatArrayOf(l, t, r, b), floatArrayOf(radii[0] * k, radii[1] * k, radii[2] * k, radii[3] * k))
    }

    private fun bubbleLocal(cell: ChatMessageCell, d: Float, radCfg: Float): Pair<FloatArray, FloatArray>? {
        val msg = cell.getMessageObject() ?: return null
        var rect: FloatArray? = null
        var radii: FloatArray? = null
        if (msg.shouldDrawWithoutBackground()) {
            val img = cell.getPhotoImage()
            if (img != null) {
                val w = img.getImageWidth()
                val h = img.getImageHeight()
                if (w > 0 && h > 0) {
                    val l = img.getImageX()
                    val t = img.getImageY()
                    rect = floatArrayOf(l, t, l + w, t + h)
                    val rr = if (msg.isRoundVideo) min(w, h) / 2f else 12f * d
                    radii = floatArrayOf(rr, rr, rr, rr)
                }
            }
        }
        if (rect == null) {
            val out = msg.isOutOwner
            val L = cell.getBackgroundDrawableLeft().toFloat()
            val R = cell.getBackgroundDrawableRight().toFloat()
            val T = cell.getBackgroundDrawableTop().toFloat()
            val B = cell.getBackgroundDrawableBottom().toFloat()
            val pinnedTop = boolField(cell, "drawPinnedTop")
            val pinnedBottom = boolField(cell, "drawPinnedBottom")
            val tail = !boolField(cell, "mediaBackground") && !pinnedBottom
            val pad = 2f * d
            val l = L + if (tail && !out) 8f * d else pad
            val r = R - if (tail && out) 8f * d else pad
            val t = T + pad
            val b = B - pad
            if (r - l < 8f * d || b - t < 8f * d) return null
            val rad = min(radCfg * d, (B - T - pad) / 2f)
            val near = min(min(6f, radCfg) * d, rad)
            val topSide = if (pinnedTop) near else rad
            val bottomSide = if (pinnedBottom || (tail && !tailRemoved())) near else rad
            radii = if (out) floatArrayOf(rad, topSide, bottomSide, rad) else floatArrayOf(topSide, rad, rad, bottomSide)
            rect = floatArrayOf(l, t, r, b)
        }
        return Pair(rect, radii!!)
    }

    private fun flashFrame(cell: DialogCell?) {
        if (cell == null) return
        val d = metrics(cell)
        val width = cell.width
        val height = cell.height
        if (width <= 0 || height <= 0) return
        val left = (4 * d).toInt()
        val right = (4 * d).toInt()
        val top = (2 * d).toInt()
        val bottom = (2 * d).toInt()
        val boxH = height - top - bottom
        if (boxH <= 0 || width - left - right <= 0) return
        val glass = frameDrawable(d)
        glass.cornerRadius = min(18f * d, boxH / 2f)
        val frame = InsetDrawable(glass, left, top, right, bottom)
        cell.foreground = frame
        stats["s_selections"] = (stats["s_selections"] ?: 0) + 1
        trace("chat selected")
        val duration = (520 * speed()).toLong()
        val flash = ObjectAnimator.ofInt(glass, "alpha", 0, 255, 0)
        flash.duration = duration
        flash.interpolator = decel
        flash.start()
        animateIn(cell, 0.975f, 0.975f, 0f, (320 * speed()).toInt(), overshoot(2f))
        AndroidUtilities.runOnUIThread({ try { cell.foreground = null } catch (_: Throwable) {} }, duration + 40)
    }

    // ------------------------------------------------------------ transitions

    @JvmStatic
    fun onTransition(fragment: BaseFragment?, backward: Boolean) {
        if (fragment == null || !ExInuConfig.gtTransEnabled) return
        if (backward && !ExInuConfig.gtTransClose) return
        if (!backward && !ExInuConfig.gtTransOpen) return
        val now = SystemClock.uptimeMillis()
        if (now - lastTransition < 80) return
        val view = fragment.fragmentView ?: return
        if (view.parent == null) return
        lastTransition = now
        stats["s_transitions"] = (stats["s_transitions"] ?: 0) + 1
        if (ExInuConfig.gtTrace) trace("transition back=$backward ${fragment.javaClass.simpleName}")

        val d = metrics(view)
        val k = level(ExInuConfig.gtTransLevel, TRANS_VALUES)
        val style = ExInuConfig.gtTransStyle
        val duration = (380 * speed()).toInt()
        var interp: Interpolator = trInterp
        var sx0 = 1f
        var sy0 = 1f
        var ty0 = 0f
        when (style) {
            0 -> { // soft zoom
                val s = if (backward) 1f + 0.06f * k else 1f - 0.07f * k
                sx0 = s; sy0 = s
            }
            1 -> { // zoom in
                val s = if (backward) 1f - 0.07f * k else 1f + 0.09f * k
                sx0 = s; sy0 = s
            }
            2 -> { // rise
                sx0 = 1f - 0.02f * k; sy0 = sx0
                ty0 = (if (backward) -28f else 44f) * d * k
            }
            3 -> { // liquid
                if (backward) {
                    sx0 = 1f + 0.05f * k; sy0 = 1f - 0.05f * k
                } else {
                    sx0 = 1f - 0.06f * k; sy0 = 1f + 0.05f * k
                }
                interp = overshoot(1.8f)
            }
        }
        if (ExInuConfig.gtGlass != 0 && Build.VERSION.SDK_INT >= 31) {
            runEffect("screen", GlassFade(view, duration))
        } else {
            stopSlot("screen")
        }
        animateIn(view, sx0, sy0, ty0, duration, interp)
    }

    private fun animateIn(view: View, sx0: Float, sy0: Float, ty0: Float, duration: Int, interp: Interpolator) {
        if (sx0 == 1f && sy0 == 1f && ty0 == 0f) return
        val baseTy = view.translationY
        val key = view.hashCode()
        settleSeq++
        val token = settleSeq
        settle[key] = token
        view.scaleX = sx0
        view.scaleY = sy0
        val anim = view.animate().scaleX(1f).scaleY(1f)
        if (ty0 != 0f) {
            view.translationY = baseTy + ty0
            anim.translationY(baseTy)
        }
        anim.setStartDelay(0).setDuration(duration.toLong()).setInterpolator(interp).start()
        AndroidUtilities.runOnUIThread({
            if (settle[key] != token) return@runOnUIThread
            settle.remove(key)
            try {
                view.scaleX = 1f
                view.scaleY = 1f
                if (ty0 != 0f) view.translationY = baseTy
            } catch (_: Throwable) {}
        }, duration + 80L)
    }

    private fun cancelSettle(view: View) {
        try { settle.remove(view.hashCode()) } catch (_: Throwable) {}
    }

    // ------------------------------------------------------------ back gesture

    fun backTracking(): Boolean = fx["screen"] is BackTrack

    @JvmStatic
    fun onBackStart(layout: ActionBarLayout) {
        if (!ExInuConfig.gtTransEnabled || !ExInuConfig.gtBackFollow) return
        val stack = layout.fragmentStack
        if (stack.size < 2) return
        val view = stack[stack.size - 2].fragmentView ?: return
        val container = privateField(layout, "containerView") as? View ?: return
        var scaleDelta = 0f
        if (ExInuConfig.gtTransStyle != 4 && ExInuConfig.gtBackScale) {
            scaleDelta = 0.06f * level(ExInuConfig.gtTransLevel, TRANS_VALUES)
        }
        if (scaleDelta == 0f && (ExInuConfig.gtGlass == 0 || Build.VERSION.SDK_INT < 31)) return
        metrics(view)
        backPred = 0f
        cancelSettle(view)
        val predictive = try { boolField(layout, "predictiveInput") } catch (_: Throwable) { false }
        stats["s_backs"] = (stats["s_backs"] ?: 0) + 1
        diag("back start predictive=$predictive")
        runEffect("screen", BackTrack(view, container, container.width, scaleDelta, predictive))
    }

    @JvmStatic
    fun onBackEnd(layout: ActionBarLayout, cancelled: Boolean) {
        try {
            diag("backEnd cancelled=$cancelled tracking=${backTracking()}")
            if (!cancelled) speedUpBack(layout)
            if (backTracking()) {
                if (!cancelled) startBackFade()
                return
            }
            if (cancelled) return
            // back_start hook is always installed natively, so the fallback path never runs
        } catch (t: Throwable) {
            report("animateBackEndAnimation", t)
        }
    }

    @JvmStatic
    fun onSlideEnd(cancelled: Boolean) {
        try {
            diag("slideEnd cancelled=$cancelled tracking=${backTracking()}")
            if (backTracking()) finishBack(cancelled)
        } catch (t: Throwable) {
            report("onSlideAnimationEnd", t)
        }
    }

    @JvmStatic
    fun onBackProgress(t: Float) {
        backPred = clamp01(t)
    }

    @JvmStatic
    fun speedUpBack(layout: ActionBarLayout) {
        if (!ExInuConfig.gtFastBack || !ExInuConfig.gtTransEnabled) return
        try {
            val animator = privateField(layout, "backAnimator") as? AnimatorSet ?: return
            val total = animator.totalDuration.toInt()
            if (total < 300) {
                diag("back animator too short to speed up: ${total}ms")
                return
            }
            val delay = (total * 0.6f).toLong()
            AndroidUtilities.runOnUIThread({
                try {
                    val current = privateField(layout, "backAnimator") as? AnimatorSet
                    if (current === animator && animator.isRunning) {
                        animator.end()
                        diag("back animator ended early at ${delay}ms of ${total}ms")
                    }
                } catch (t: Throwable) {
                    report("speed_up_back end", t)
                }
            }, delay)
        } catch (t: Throwable) {
            report("speed_up_back", t)
        }
    }

    @JvmStatic
    fun startBackFade() {
        val track = fx["screen"] as? BackTrack ?: return
        if (!track.fading) {
            diag("back fade (release)")
            cancelSettle(track.view)
            track.startFade()
        }
    }

    @JvmStatic
    fun finishBack(cancelled: Boolean) {
        val track = fx["screen"] as? BackTrack ?: return
        diag("back finish cancelled=$cancelled fading=${track.fading}")
        backPred = 0f
        if (cancelled) {
            stopSlot("screen")
            return
        }
        if (!track.fading) {
            cancelSettle(track.view)
            track.startFade()
        }
    }

    // ------------------------------------------------------------ tabs / folders

    @JvmStatic
    fun onTab(owner: MainTabsActivity, position: Int, animated: Boolean) {
        val previous = tabPos
        tabPos = position
        if (!animated || position == previous || !ExInuConfig.gtTabSwitch || !ExInuConfig.gtTransEnabled) return
        val pager = privateField(owner, "viewPager") ?: return
        try {
            val current = pager.javaClass.getMethod("getCurrentPosition").invoke(pager) as Int
            val isTouch = pager.javaClass.getMethod("isTouch").invoke(pager) as Boolean
            if (current == position || isTouch) return
        } catch (t: Throwable) {
            report("tab position", t)
        }
        tabFx(pager as View, position)
    }

    @JvmStatic
    fun onTabsBack(owner: MainTabsActivity) {
        if (!ExInuConfig.gtTabSwitch || !ExInuConfig.gtTransEnabled) return
        val pager = privateField(owner, "viewPager") as? View ?: return
        tabFx(pager, -1)
    }

    @JvmStatic
    fun onTabsBackBefore(owner: MainTabsActivity) {
        try {
            val pager = privateField(owner, "viewPager") ?: return
            tabsWasScrolling = pager.javaClass.getMethod("isManualScrolling").invoke(pager) as Boolean
        } catch (t: Throwable) {
            report("tabs back before", t)
        }
    }

    @JvmStatic
    fun onTabsBackAfter(owner: MainTabsActivity, invoked: Boolean) {
        if (!invoked || tabsWasScrolling) return
        try {
            val pager = privateField(owner, "viewPager") ?: return
            val scrolling = pager.javaClass.getMethod("isManualScrolling").invoke(pager) as Boolean
            if (scrolling) onTabsBack(owner)
        } catch (t: Throwable) {
            report("tabs back after", t)
        }
    }

    private fun tabFx(pager: View, position: Int) {
        stats["s_tabs"] = (stats["s_tabs"] ?: 0) + 1
        trace("tab -> $position")
        metrics(pager)
        val duration = (320 * speed()).toInt()
        if (ExInuConfig.gtGlass != 0 && Build.VERSION.SDK_INT >= 31) {
            runEffect("screen", GlassFade(pager, duration, start = 0.7f))
        }
        if (ExInuConfig.gtTransStyle != 4) {
            animateIn(pager, 0.975f, 0.975f, 0f, duration, trInterp)
        }
    }

    @JvmStatic
    fun onFolder(dialogs: DialogsActivity) {
        if (!gDone) gSwipe = gDown
        if (!ExInuConfig.gtFolderSwitch || !ExInuConfig.gtTransEnabled) return
        val pages = privateField(dialogs, "viewPages") as? Array<*> ?: return
        if (pages.size < 2 || pages[1] == null) return
        val page = pages[1] as View
        stats["s_tabs"] = (stats["s_tabs"] ?: 0) + 1
        trace("folder switch")
        metrics(page)
        if (ExInuConfig.gtGlass != 0 && Build.VERSION.SDK_INT >= 31) {
            runEffect("screen", PageTrack(page, 0.7f))
        }
    }

    // ------------------------------------------------------------ menus / dialogs

    @JvmStatic
    fun onPopup(kind: String, owner: Any) {
        if (kind == "menu") {
            if (!ExInuConfig.gtMenus && !ExInuConfig.gtMenuBlur) return
        } else {
            if (!ExInuConfig.gtDialogs && !ExInuConfig.gtDialogZoom) return
        }
        val now = SystemClock.uptimeMillis()
        if (now - lastPopup < 60) return
        val sp = speed()
        var scale0 = 1f
        var interp: Interpolator = trInterp
        val view: View?
        val duration: Int
        if (kind == "menu") {
            view = (owner as? ActionBarPopupWindow)?.contentView
            duration = (200 * sp).toInt()
            scale0 = 0.95f
            interp = decel
        } else {
            val window = (owner as? AlertDialog)?.window
            view = window?.decorView
            duration = (280 * sp).toInt()
            scale0 = 0.9f
            interp = overshoot(1.6f)
            try {
                if (window != null && window.attributes.height == WindowManager.LayoutParams.MATCH_PARENT) {
                    scale0 = 1f
                }
            } catch (_: Throwable) {}
        }
        if (view == null) return
        lastPopup = now
        stats["s_popups"] = (stats["s_popups"] ?: 0) + 1
        trace("popup $kind")
        metrics(view)
        if (kind == "menu") {
            menuIn(view, duration, scale0, interp)
            return
        }
        if (ExInuConfig.gtDialogs && ExInuConfig.gtGlass != 0 && Build.VERSION.SDK_INT >= 31) {
            runEffect("popup", GlassFade(view, duration))
        }
        if (scale0 != 1f && ExInuConfig.gtDialogZoom) {
            animateIn(view, scale0, scale0, 0f, duration, interp)
        }
    }

    private fun menuIn(view: View, duration: Int, scale0: Float, interp: Interpolator) {
        if (Build.VERSION.SDK_INT >= 31 && ExInuConfig.gtMenuBlur) {
            runEffect("popup", MenuBlur(view, 6f * density, duration))
        }
        if (!ExInuConfig.gtMenus) return
        try {
            if (view.height > 0) view.pivotY = 0f
        } catch (_: Throwable) {}
        animateIn(view, scale0, scale0, 0f, duration, interp)
    }

    // ------------------------------------------------------------ helpers for drawables

    /** Per-drawable cache of the last applied corner radii, bounds and alpha (plugin `_apply`). */
    private class DrawCache(val density: Float) {
        var radii: IntArray? = null
        var bounds: IntArray? = null
        var alpha: Int = -1
    }

    /** Port of `_SelectionLayer._apply`: scale, optional grow, half-stroke bounds and dirty-checked sets. */
    private fun applyShape(d: GradientDrawable, rect: FloatArray, radii: FloatArray, scale: Float, alpha: Float, cache: DrawCache, grow: Float = 0f) {
        var l = rect[0]
        var t = rect[1]
        var r = rect[2]
        var b = rect[3]
        val rd = radii.copyOf()
        if (scale != 1f) {
            val cx = (l + r) * 0.5f
            val cy = (t + b) * 0.5f
            l = cx + (l - cx) * scale
            r = cx + (r - cx) * scale
            t = cy + (t - cy) * scale
            b = cy + (b - cy) * scale
            for (i in rd.indices) rd[i] *= scale
        }
        if (grow != 0f) {
            for (i in rd.indices) rd[i] += grow
        }
        val half = max(1f, cache.density) * 0.5f + grow
        val bounds = intArrayOf((l - half).roundToInt(), (t - half).roundToInt(), (r + half).roundToInt(), (b + half).roundToInt())
        val rKey = IntArray(4) { rd[it].roundToInt() }
        val a = alpha.coerceIn(0f, 255f).toInt()
        var changed = false
        val cr = cache.radii
        if (cr == null || !cr.contentEquals(rKey)) {
            d.cornerRadii = FloatArray(8) { rd[it / 2] }
            cache.radii = rKey
            changed = true
        }
        val cb = cache.bounds
        if (cb == null || !cb.contentEquals(bounds)) {
            d.setBounds(bounds[0], bounds[1], bounds[2], bounds[3])
            cache.bounds = bounds
            changed = true
        }
        if (cache.alpha != a) {
            d.alpha = a
            cache.alpha = a
            changed = true
        }
        if (changed) d.invalidateSelf()
    }
}
