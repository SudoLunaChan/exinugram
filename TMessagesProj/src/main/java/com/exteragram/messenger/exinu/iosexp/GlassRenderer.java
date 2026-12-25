package com.exteragram.messenger.exinu.iosexp;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;

import org.telegram.ui.ActionBar.Theme;

/**
 * Native liquid-glass renderer. Draws a continuous-corner rounded rect with
 * refraction/tint strength, edge light and a specular highlight. Uses an AGSL
 * RuntimeShader on API 33+ when available (High/Medium tiers) and a cached
 * Canvas/Paint fallback on older devices or the Low tier.
 *
 * No allocation happens per frame after the first size change.
 */
public final class GlassRenderer {
    public static final int TIER_HIGH = 0;
    public static final int TIER_MEDIUM = 1;
    public static final int TIER_LOW = 2;

    private static final String AGSL =
            "uniform float2 uSize;\n" +
            "uniform float4 uTint;\n" +
            "uniform float uRim;\n" +
            "uniform float uRefract;\n" +
            "uniform float2 uLight;\n" +
            "half4 main(float2 p) {\n" +
            "  float2 size = max(uSize, float2(1.0, 1.0));\n" +
            "  float2 uv = p / size;\n" +
            "  float rim = smoothstep(0.0, 0.06, min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y)));\n" +
            "  float4 c = uTint;\n" +
            "  c.a *= mix(1.22, 0.86, uv.y) * mix(0.82, 1.0, rim);\n" +
            "  float d = distance(uv, uLight);\n" +
            "  float spec = pow(max(0.0, 1.0 - d * 1.55), 3.0) * uRim;\n" +
            "  c.rgb += spec * 0.85;\n" +
            "  c.a += spec * 0.30;\n" +
            "  float edge = (1.0 - uRefract * 0.06) + rim * uRefract * 0.06;\n" +
            "  return half4(clamp(c.rgb * edge, 0.0, 1.0), clamp(c.a, 0.0, 1.0));\n" +
            "}\n";

    private int refract = 100;
    private int optics = 100;
    private int tint = 30;
    private int blur = 0;
    private int vibrance = 100;
    private int rim = 100;
    private int light = 0;
    private int fringe = 0;
    private int glare = 0;
    private int quality = TIER_HIGH;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint streakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private final RectF rect = new RectF();
    private final RectF specRect = new RectF();

    private int cachedTintColor = Integer.MIN_VALUE;
    private int cachedTintPct = -1;
    private int cachedOptics = -1;
    private int cachedW = -1;
    private int cachedH = -1;
    private LinearGradient gradient;
    private RadialGradient specGradient;
    private int cachedSpecColor = 0;
    private float cachedSpecR = -1f;

    private boolean shaderTried;
    private boolean shaderAvailable;
    private long lastDrawNanos;
    // Kept as Object so older Android versions never resolve RuntimeShader at class load.
    private Object runtimeShader;

    // ---- auto quality tracker (per-process) ----
    private static int autoTier = TIER_HIGH;
    private static long autoSlowSince = 0L;
    private static long autoFastSince = 0L;
    private static long autoLastFrame = 0L;
    private static float autoAvgMs = 16.6f;

    public GlassRenderer() {
        reload();
    }

    /** Reads every style value from preferences. */
    public GlassRenderer reload() {
        setStyle(
                IosExpSettings.getGlassRefract(),
                IosExpSettings.getGlassOptics(),
                IosExpSettings.getGlassTint(),
                IosExpSettings.getGlassBlur(),
                IosExpSettings.getGlassVibrance(),
                IosExpSettings.getGlassRim(),
                IosExpSettings.getGlassLight(),
                IosExpSettings.getGlassFringe(),
                IosExpSettings.getGlareV4(),
                resolveQualityTier()
        );
        return this;
    }

    public GlassRenderer setStyle(int refract, int optics, int tint, int blur, int vibrance,
                                  int rim, int light, int fringe, int glare, int quality) {
        this.refract = IosExpSettings.clamp(refract, IosExpSettings.REFRACT_MIN, IosExpSettings.REFRACT_MAX);
        this.optics = IosExpSettings.clamp(optics, IosExpSettings.OPTICS_MIN, IosExpSettings.OPTICS_MAX);
        this.tint = IosExpSettings.clamp(tint, IosExpSettings.TINT_MIN, IosExpSettings.TINT_MAX);
        this.blur = IosExpSettings.clamp(blur, IosExpSettings.BLUR_MIN, IosExpSettings.BLUR_MAX);
        this.vibrance = IosExpSettings.clamp(vibrance, IosExpSettings.VIBRANCE_MIN, IosExpSettings.VIBRANCE_MAX);
        this.rim = IosExpSettings.clamp(rim, IosExpSettings.RIM_MIN, IosExpSettings.RIM_MAX);
        this.light = IosExpSettings.clamp(light, IosExpSettings.LIGHT_MIN, IosExpSettings.LIGHT_MAX);
        this.fringe = IosExpSettings.clamp(fringe, IosExpSettings.FRINGE_MIN, IosExpSettings.FRINGE_MAX);
        this.glare = IosExpSettings.clamp(glare, IosExpSettings.GLARE_MIN, IosExpSettings.GLARE_MAX);
        this.quality = IosExpSettings.clamp(quality, TIER_HIGH, TIER_LOW);
        gradient = null;
        specGradient = null;
        return this;
    }

    public static int resolveQualityTier() {
        int pref = IosExpSettings.getPerfQuality();
        if (pref == 0) return TIER_HIGH;
        if (pref == 1) return TIER_MEDIUM;
        if (pref == 2) return TIER_LOW;
        return autoTier;
    }

    /** Feed measured frame durations so Auto quality can drop/raise one tier at a time. */
    public static void noteFrame(long frameNanos) {
        if (IosExpSettings.getPerfQuality() != 3) {
            autoSlowSince = 0L;
            autoFastSince = 0L;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        float ms = Math.max(0.1f, frameNanos / 1_000_000f);
        autoAvgMs = autoAvgMs * 0.92f + ms * 0.08f;
        if (autoAvgMs > 20f) {
            if (autoSlowSince == 0L) autoSlowSince = now;
            autoFastSince = 0L;
            if (now - autoSlowSince >= 1000L && autoTier < TIER_LOW) {
                autoTier++;
                autoSlowSince = now;
            }
        } else if (autoAvgMs < 12f) {
            if (autoFastSince == 0L) autoFastSince = now;
            autoSlowSince = 0L;
            if (now - autoFastSince >= 5000L && autoTier > TIER_HIGH) {
                autoTier--;
                autoFastSince = now;
            }
        } else {
            autoSlowSince = 0L;
            autoFastSince = 0L;
        }
        autoLastFrame = now;
    }

    public static boolean fpsHeadroom() {
        return autoAvgMs < 16.6f;
    }

    public boolean isUsingShader() {
        return shaderAvailable && quality != TIER_LOW && Build.VERSION.SDK_INT >= 33;
    }

    private int themeTint() {
        int base;
        try {
            base = Theme.getColor(Theme.key_windowBackgroundWhite);
        } catch (Throwable t) {
            base = 0xFF1F1F1F;
        }
        // Same tint used in dark and light themes: blend theme background toward white
        // a little when the theme is very dark, so glass reads as frosted, not black.
        float lum = 0.299f * Color.red(base) + 0.587f * Color.green(base) + 0.114f * Color.blue(base);
        int target = lum < 110f ? 0xFFEDEDF2 : 0xFFFFFFFF;
        float mix = 0.18f + 0.42f * (vibrance / 150f);
        int r = (int) (Color.red(base) + (Color.red(target) - Color.red(base)) * mix);
        int g = (int) (Color.green(base) + (Color.green(target) - Color.green(base)) * mix);
        int b = (int) (Color.blue(base) + (Color.blue(target) - Color.blue(base)) * mix);
        return Color.rgb(r, g, b);
    }

    private static final class ShaderApi33 {
        static Object create(String agsl) {
            return new RuntimeShader(agsl);
        }

        static void configure(Object shaderObject, int w, int h, int fillColor, float alpha,
                              float rimValue, float refractValue, float lx, float ly) {
            RuntimeShader shader = (RuntimeShader) shaderObject;
            shader.setFloatUniform("uSize", (float) w, (float) h);
            shader.setFloatUniform("uTint", Color.red(fillColor) / 255f,
                    Color.green(fillColor) / 255f, Color.blue(fillColor) / 255f, alpha);
            shader.setFloatUniform("uRim", rimValue);
            shader.setFloatUniform("uRefract", refractValue);
            shader.setFloatUniform("uLight", lx, ly);
        }

        static void draw(Canvas canvas, Object shaderObject, Path shape, float left, float top, Paint paint) {
            paint.setShader((Shader) shaderObject);
            paint.setAlpha(255);
            canvas.save();
            canvas.translate(left, top);
            canvas.drawPath(shape, paint);
            canvas.restore();
        }
    }

    private void ensureShader() {
        if (shaderTried) return;
        shaderTried = true;
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            runtimeShader = ShaderApi33.create(AGSL);
            shaderAvailable = true;
        } catch (Throwable t) {
            shaderAvailable = false;
            runtimeShader = null;
        }
    }

    private float lightX() {
        switch (light) {
            case 1: return 0.5f;
            case 2: return 0.86f;
            case 3: return 0.14f;
            case 4: return 0.86f;
            default: return 0.14f;
        }
    }

    private float lightY() {
        switch (light) {
            case 3:
            case 4: return 0.90f;
            default: return 0.10f;
        }
    }

    /** Builds the continuous-corner capsule path for the given bounds/radius. */
    public static void buildShape(Path path, RectF r, float radius) {
        path.reset();
        float w = r.width();
        float h = r.height();
        float rad = Math.max(0f, Math.min(radius, Math.min(w, h) * 0.5f));
        if (rad <= 0.01f) {
            path.addRect(r, Path.Direction.CW);
            return;
        }
        float c = rad * 0.60f;
        float l = r.left, t = r.top, rt = r.right, b = r.bottom;
        path.moveTo(l + rad, t);
        path.lineTo(rt - rad, t);
        path.cubicTo(rt - rad + c, t, rt, t + rad - c, rt, t + rad);
        path.lineTo(rt, b - rad);
        path.cubicTo(rt, b - rad + c, rt - rad + c, b, rt - rad, b);
        path.lineTo(l + rad, b);
        path.cubicTo(l + rad - c, b, l, b - rad + c, l, b - rad);
        path.lineTo(l, t + rad);
        path.cubicTo(l, t + rad - c, l + rad - c, t, l + rad, t);
        path.close();
    }

    /** Draws the glass with the current style. radius is normally half the height. */
    public void draw(Canvas canvas, float left, float top, float right, float bottom, float radius) {
        draw(canvas, left, top, right, bottom, radius, 1f);
    }

    /** Draws the glass with an extra opacity scale (used for subtle header overlays). */
    public void draw(Canvas canvas, float left, float top, float right, float bottom, float radius, float alphaScale) {
        if (canvas == null || right <= left || bottom <= top) return;
        if (optics <= 0) return;
        if (IosExpSettings.getPerfQuality() == 3) {
            long now = System.nanoTime();
            if (lastDrawNanos != 0L) {
                noteFrame(Math.max(1L, now - lastDrawNanos));
            }
            lastDrawNanos = now;
        }
        rect.set(left, top, right, bottom);
        buildShape(shape, rect, radius);
        int w = Math.max(1, Math.round(right - left));
        int h = Math.max(1, Math.round(bottom - top));

        float strength = optics / 100f;
        int base = themeTint();
        float alpha = (0.10f + 0.55f * (tint / 100f)) * Math.min(1f, strength);
        alpha = Math.max(0.02f, Math.min(0.86f, alpha)) * Math.max(0f, Math.min(1.5f, alphaScale));
        int fillColor = Color.argb((int) (alpha * 255f), Color.red(base), Color.green(base), Color.blue(base));

        boolean useShader = quality != TIER_LOW && Build.VERSION.SDK_INT >= 33;
        if (useShader) {
            ensureShader();
            useShader = shaderAvailable && runtimeShader != null;
        }
        if (useShader) {
            try {
                ShaderApi33.configure(runtimeShader, w, h, fillColor, alpha,
                        (rim / 100f) * Math.min(1f, strength), (refract / 100f) * strength,
                        lightX(), lightY());
                ShaderApi33.draw(canvas, runtimeShader, shape, left, top, fillPaint);
            } catch (Throwable t) {
                shaderAvailable = false;
                useShader = false;
            }
        }
        if (!useShader) {
            if (gradient == null || cachedW != w || cachedH != h || cachedTintColor != base
                    || cachedTintPct != tint || cachedOptics != optics) {
                cachedW = w;
                cachedH = h;
                cachedTintColor = base;
                cachedTintPct = tint;
                cachedOptics = optics;
                int topColor = withAlpha(base, Math.min(255, (int) (alpha * 255f * 1.12f)));
                int midColor = withAlpha(base, (int) (alpha * 255f * 0.90f));
                int bottomColor = withAlpha(base, (int) (alpha * 255f * 0.72f));
                if (quality == TIER_LOW) {
                    gradient = new LinearGradient(0f, 0f, 0f, h, new int[]{withAlpha(base, (int) (alpha * 255f)), withAlpha(base, (int) (alpha * 255f))}, null, Shader.TileMode.CLAMP);
                } else {
                    gradient = new LinearGradient(0f, 0f, 0f, h, new int[]{topColor, midColor, bottomColor}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP);
                }
            }
            fillPaint.setShader(gradient);
            fillPaint.setAlpha(255);
            canvas.drawPath(shape, fillPaint);
        }

        // Optional soft streak approximating frosted diffusion (tier Medium/High).
        if (blur > 0 && quality != TIER_LOW) {
            streakPaint.setShader(null);
            streakPaint.setStyle(Paint.Style.FILL);
            streakPaint.setColor(Color.argb((int) Math.min(110, blur * 1.1f), 255, 255, 255));
            canvas.save();
            canvas.clipPath(shape);
            canvas.drawRect(left, top, right, top + Math.min(rect.height() * 0.45f, 4f + blur * 0.18f), streakPaint);
            canvas.restore();
        }

        // Edge styles.
        boolean drawEdge = glare != 2;
        if (drawEdge) {
            float rimStrength = Math.min(1.8f, (rim / 100f) * strength);
            int edgeAlpha = (int) (Math.min(1f, 0.16f + 0.34f * rimStrength) * 255f);
            edgePaint.setShader(null);
            edgePaint.setStyle(Paint.Style.STROKE);
            edgePaint.setStrokeWidth(Math.max(1f, 1f));
            edgePaint.setColor(Color.argb(edgeAlpha, 255, 255, 255));
            canvas.drawPath(shape, edgePaint);
            if (glare == 1) {
                edgePaint.setColor(Color.argb(edgeAlpha / 2, 0, 0, 0));
                canvas.drawPath(shape, edgePaint);
            }
        }

        // Colour fringe (chromatic R/B split on the edge).
        boolean fringeOn = fringe == 1 || (fringe == 0 && quality == TIER_HIGH);
        if (fringeOn && glare != 2) {
            canvas.save();
            canvas.clipPath(shape);
            edgePaint.setStrokeWidth(2.5f);
            edgePaint.setStyle(Paint.Style.STROKE);
            edgePaint.setColor(Color.argb(70, 255, 70, 70));
            canvas.translate(1.2f, 0f);
            canvas.drawPath(shape, edgePaint);
            edgePaint.setColor(Color.argb(70, 70, 140, 255));
            canvas.translate(-2.4f, 0f);
            canvas.drawPath(shape, edgePaint);
            canvas.restore();
        }

        // Specular highlight at the lit corner.
        if (glare != 1 && glare != 2 && rim > 0 && strength > 0f) {
            float lx = left + rect.width() * lightX();
            float ly = top + rect.height() * lightY();
            float sr = Math.max(rect.width() * 0.42f, rect.height() * 0.9f);
            int specColor = Color.argb((int) Math.min(150, 26 + rim * 0.55f * Math.min(1.3f, strength)), 255, 255, 255);
            if (specGradient == null || cachedSpecColor != specColor || Math.abs(cachedSpecR - sr) > 0.5f) {
                cachedSpecColor = specColor;
                cachedSpecR = sr;
                specGradient = new RadialGradient(0f, 0f, sr, new int[]{specColor, Color.argb(specColor >>> 24 >>> 1, 255, 255, 255), Color.TRANSPARENT}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
            }
            specPaint.setShader(specGradient);
            specPaint.setStyle(Paint.Style.FILL);
            specPaint.setAlpha(glare == 3 ? 255 : 210);
            canvas.save();
            canvas.clipPath(shape);
            canvas.translate(lx, ly);
            canvas.drawCircle(0f, 0f, sr, specPaint);
            canvas.restore();
            if (glare == 3) {
                specRect.set(left, top, right, top + rect.height() * 0.22f);
                canvas.save();
                canvas.clipPath(shape);
                specPaint.setShader(null);
                specPaint.setColor(Color.argb((int) Math.min(90, 25 + rim * 0.25f), 255, 255, 255));
                canvas.drawRect(specRect, specPaint);
                canvas.restore();
            }
        }

        // Glass optics glows the edge when the effect is strong.
        if (glare == 4 && rim > 0 && strength > 0.3f) {
            edgePaint.setShader(null);
            edgePaint.setStyle(Paint.Style.STROKE);
            edgePaint.setStrokeWidth(2.4f);
            edgePaint.setColor(Color.argb((int) Math.min(110, rim * 0.45f * Math.min(1.2f, strength)), 255, 255, 255));
            canvas.drawPath(shape, edgePaint);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int dp(float v, android.content.Context context) {
        return Math.round(v * context.getResources().getDisplayMetrics().density);
    }
}
