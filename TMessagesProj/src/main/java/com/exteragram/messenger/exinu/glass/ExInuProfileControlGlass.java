/*
 * ExInuGram, 2026-12-27. In-profile optics, GPL-3.0-or-later.
 */
package com.exteragram.messenger.exinu.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import androidx.annotation.RequiresApi;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LiteMode;

/**
 * Two acyclic display lists supply all compact profile controls. Neither
 * includes the controls, the foreground gifts, the avatar or any text.
 * A cropped tile refracts the real header and its moving colored light.
 */
public final class ExInuProfileControlGlass {
    public interface Drawing { void paint(Canvas canvas); }

    public static final class Scene {
        // Kept as Object so this class can be loaded safely on Android 7-9.
        private Object base;
        private Object lights;
        private View owner;
        private final int[] origin = new int[2], location = new int[2];
        private float photo, simple;
        private boolean darkInk;

        public void setPhoto(float progress) { photo = progress; }
        public void setSimple(float progress) { simple = progress; }
        public void setDarkInk(boolean value) { darkInk = value; }
        public boolean whiteInk() { return !darkInk || photo > 0.5f; }
        public float headerStrength() { return Math.min(1f, Math.max(0f, 1f - simple)); }

        public void paintBase(Canvas out, View header, Drawing content) {
            owner = header;
            base = record(out, base, header.getWidth(), header.getHeight(), content);
        }

        public void paintLights(Canvas out, View gifts, Drawing content) {
            lights = record(out, lights, gifts.getWidth(), gifts.getHeight(), content);
        }

        private static Object record(Canvas out, Object existing, int w, int h, Drawing content) {
            if (!out.isHardwareAccelerated() || w < 1 || h < 1 || Build.VERSION.SDK_INT < 29) {
                content.paint(out);
                return existing;
            }
            final RenderNode layer = existing instanceof RenderNode ? (RenderNode) existing : new RenderNode("Profile layer");
            layer.setPosition(0, 0, w, h);
            final RecordingCanvas recording = layer.beginRecording();
            try {
                content.paint(recording);
            } finally {
                layer.endRecording();
            }
            out.drawRenderNode(layer);
            return layer;
        }

        public void clearLights() {
            if (Build.VERSION.SDK_INT >= 29 && lights instanceof RenderNode) {
                final RenderNode node = (RenderNode) lights;
                if (node.hasDisplayList()) node.discardDisplayList();
            }
        }

        public void clear() {
            owner = null;
            clearLights();
            if (Build.VERSION.SDK_INT >= 29 && base instanceof RenderNode) {
                ((RenderNode) base).discardDisplayList();
            }
            base = null;
        }

        public boolean drawBase(Canvas canvas) {
            if (owner == null || canvas == null || !canvas.isHardwareAccelerated()
                    || Build.VERSION.SDK_INT < 29 || !(base instanceof RenderNode)) return false;
            final RenderNode node = (RenderNode) base;
            if (!node.hasDisplayList()) return false;
            canvas.drawRenderNode(node);
            return true;
        }

        private void sample(Canvas canvas, View view, float x, float y) {
            if (owner == null || Build.VERSION.SDK_INT < 29) return;
            owner.getLocationInWindow(origin);
            view.getLocationInWindow(location);
            canvas.translate(origin[0] - location[0] - x, origin[1] - location[1] - y);
            if (base instanceof RenderNode) canvas.drawRenderNode((RenderNode) base);
            // This node stays in the list even on profiles whose gifts arrive later.
            if (lights instanceof RenderNode) canvas.drawRenderNode((RenderNode) lights);
        }
    }

    private static final class Optics {
        // Use unpremultiplied header color for the neutral lift and chromatic
        // transmission. Only the thin perimeter has an occlusion term.
        static final String CODE =
                "uniform shader surface;\n" +
                "uniform float4 geometry;\n" +
                "half4 main(float2 p) {\n" +
                "  float2 halfSize = geometry.xy;\n" +
                "  float dp = geometry.w;\n" +
                "  float r = min(halfSize.x, halfSize.y);\n" +
                "  float2 v = p - halfSize - float2(geometry.z);\n" +
                "  float2 d = v - clamp(v, -halfSize+r, halfSize-r);\n" +
                "  float dist = length(d);\n" +
                "  float2 n = d / max(dist, .001);\n" +
                "  float depth = max(0., r-dist);\n" +
                "  float rim = clamp(dist/r, 0., 1.);\n" +
                "  float roll = smoothstep(.49, 1., rim);\n" +
                "  float2 axis = n * min(.32*r, 7.5*dp);\n" +
                "  float2 s = p - axis * (.1*rim + .90*roll);\n" +
                "  float2 t = float2(n.y, -n.x)*dp*1.6;\n" +
                "  half4 c = surface.eval(s)*.5 + (surface.eval(s+t)+surface.eval(s-t))*.25;\n" +
                "  half4 outLight = surface.eval(p+axis);\n" +
                "  float3 base = c.rgb / max(.001, float(c.a));\n" +
                "  float peak = max(base.r, max(base.g, base.b));\n" +
                "  float chroma = peak - min(base.r, min(base.g, base.b));\n" +
                "  float color = smoothstep(.04, .235, chroma);\n" +
                "  float day = smoothstep(.49, .87, dot(base, float3(.213,.715,.072)));\n" +
                "  float black = 1. - smoothstep(.0, .117, peak);\n" +
                "  float lift = .089 + .052*black;\n" +
                "  float3 mist = mix(base, float3(1.), lift);\n" +
                "  float3 tinted = base + min(.122*base+.003, (1.-base)*.58);\n" +
                "  float3 darkGlass = mix(mist, tinted, color);\n" +
                "  float bowl = 1. - smoothstep(.43, .84, length(float2(d.x, v.y-.29*r))/r);\n" +
                "  float lower = smoothstep(.06, .94, v.y/r);\n" +
                "  float wash = .064 + max(.307*bowl, .275*lower);\n" +
                "  float3 lightGlass = mix(base, float3(1.), wash);\n" +
                "  float3 glass = mix(darkGlass, lightGlass, day);\n" +
                "  float pole = pow(min(1., abs(n.y)), 3.6);\n" +
                "  float unit = max(1.4, dp);\n" +
                "  float z = depth / unit;\n" +
                "  float band = 1.-smoothstep(.04, 1.04, abs(z-.92));\n" +
                "  float halo = 1.-smoothstep(.56, 5.1, z);\n" +
                "  float spec = pole * (.77*band + .23*halo) * smoothstep(.15,.62,rim);\n" +
                "  float3 sheen = mix(float3(.124), .089+base*.216, color);\n" +
                "  float3 shine = mix(sheen, (1.-glass)*.80, day);\n" +
                "  float3 reflected = max(float3(0.), float3(outLight.rgb)-float3(c.rgb));\n" +
                "  glass += spec*shine + reflected*roll*(.42+.68*band);\n" +
                "  float line = 1.-smoothstep(.20, .90, z);\n" +
                "  float shade = mix(mix(.48,.31,color), .215, day);\n" +
                "  glass *= 1.-line*shade*(1.-.76*pole);\n" +
                "  return half4(half3(clamp(glass,0.,1.)*c.a),c.a);\n" +
                "}\n";

        @RequiresApi(33)
        static RenderEffect effect(int w, int h, int padding, float dp) {
            RuntimeShader shader = new RuntimeShader(CODE);
            shader.setFloatUniform("geometry", w * .5f, h * .5f, (float) padding, dp);
            return RenderEffect.createRuntimeShaderEffect(shader, "surface");
        }
    }

    private final Paint film = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF bounds = new RectF(), stroke = new RectF();
    private Object lens;
    private int lastW, lastH;
    private boolean unavailable, lastWhiteInk;
    private float lastDp, lineHeight;

    public ExInuProfileControlGlass() {
        line.setStyle(Paint.Style.STROKE);
        shine.setStyle(Paint.Style.STROKE);
        shadow.setStyle(Paint.Style.STROKE);
        shadow.setColor(Color.BLACK);
    }

    public void draw(Canvas canvas, Scene scene, View host, RectF rect, float alpha,
                     boolean whiteInk, float pressure) {
        if (rect.isEmpty() || alpha <= 0f) return;
        alpha = Math.min(1f, alpha);
        final float density = AndroidUtilities.density;
        final float radius = Math.min(rect.width(), rect.height()) * .5f;
        int save = canvas.save();
        canvas.translate(rect.left, rect.top);
        bounds.set(0f, 0f, rect.width(), rect.height());
        clip.rewind();
        clip.addRoundRect(bounds, radius, radius, Path.Direction.CW);

        // Very faint contact shadow below the glass. Keep it out of the face.
        if (radius > 4f * density) {
            int floor = canvas.save();
            canvas.clipOutPath(clip);
            canvas.translate(0, 1.1f * density);
            stroke(canvas, shadow, radius, 0, 5f * density, .008f * alpha);
            stroke(canvas, shadow, radius, 0, 1.1f * density, .023f * alpha);
            canvas.restoreToCount(floor);
        }
        canvas.clipPath(clip);

        // Underpaint lets an incomplete or transparent header show through
        // correctly during transitions. The opaque GPU tile replaces it in full.
        drawFilm(canvas, radius, density, alpha, whiteInk, scene.photo);
        final float strength = ExInuProfileGlassTone.lensStrength(scene.photo);
        if (strength > 0.01f && !unavailable && Build.VERSION.SDK_INT >= 33
                && canvas.isHardwareAccelerated() && scene.owner != null
                && scene.base instanceof RenderNode && ((RenderNode) scene.base).hasDisplayList()
                && LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS)) {
            drawLens(canvas, scene, host, rect, alpha * strength, density);
        }
        if (pressure > .001f) {
            // The action's existing spring maps the outline to the fingertip.
            // Illuminate the same curved edges as the button deforms.
            final float press = Math.min(1f, pressure) * alpha;
            film.setColor(Color.WHITE);
            film.setAlpha(Math.round((whiteInk ? 13f : 47f) * press));
            canvas.drawRoundRect(bounds, radius, radius, film);
            stroke(canvas, shine, radius, density, density, .96f * press);
        }
        canvas.restoreToCount(save);
    }

    private void stroke(Canvas canvas, Paint paint, float radius, float offset,
                        float width, float alpha) {
        if (radius <= offset || width <= 0f || alpha <= 0f) return;
        stroke.set(bounds);
        stroke.inset(offset, offset);
        paint.setStrokeWidth(width);
        paint.setAlpha(Math.round(255f * alpha));
        canvas.drawRoundRect(stroke, radius - offset, radius - offset, paint);
    }

    // Lightweight renderer for Android 12, reduced effects and the photo cover.
    // Keep the two highlights inside the hairline contour at every display density.
    private void drawFilm(Canvas canvas, float radius, float density, float alpha,
                          boolean whiteInk, float photoProgress) {
        if (lineHeight != bounds.height() || lastWhiteInk != whiteInk) {
            lineHeight = bounds.height();
            lastWhiteInk = whiteInk;
            final int side = whiteInk ? 0x57000000 : 0x35000000;
            final int pole = whiteInk ? 0x18000000 : 0x0e000000;
            line.setShader(new LinearGradient(0, 0, 0, lineHeight,
                    new int[]{pole, side, side, pole}, new float[]{0,.34f,.66f,1},
                    Shader.TileMode.CLAMP));
            final int bright = whiteInk ? 0x31ffffff : 0xd0ffffff;
            final int slope = whiteInk ? 0x10ffffff : 0x45ffffff;
            shine.setShader(new LinearGradient(0, 0, 0, lineHeight,
                    new int[]{bright, slope, 0x00ffffff, 0x00ffffff, slope, bright},
                    new float[]{0,.14f,.38f,.62f,.86f,1}, Shader.TileMode.CLAMP));
        }
        final int tint = ExInuProfileGlassTone.tint(whiteInk, photoProgress);
        film.setColor(tint);
        film.setAlpha(Math.round(Color.alpha(tint)*alpha));
        canvas.drawRoundRect(bounds, radius, radius, film);
        final float u = Math.min(radius * .28f, Math.max(1.4f, density));
        stroke(canvas, shine, radius, 1.95f*u, 3.35f*u, .20f * alpha);
        stroke(canvas, shine, radius, 1.03f*u, 1.12f*u, .78f * alpha);
        stroke(canvas, line, radius, .25f*u, .53f*u, alpha);
    }

    @RequiresApi(33)
    private void drawLens(Canvas canvas,Scene scene,View host,RectF rect,float alpha,float density) {
        final int w=Math.round(rect.width()), h=Math.round(rect.height());
        if (w<2 || h<2) return;
        final int pad=Math.max(2,(int)Math.ceil(10f*density));
        final RenderNode tileNode = lens instanceof RenderNode ? (RenderNode) lens : new RenderNode("Profile control lens");
        lens = tileNode;
        if (w!=lastW || h!=lastH || lastDp!=density) {
            try {
                tileNode.setPosition(-pad,-pad,w+pad,h+pad);
                tileNode.setRenderEffect(Optics.effect(w,h,pad,density));
            } catch (RuntimeException unsupported) {
                unavailable=true;
                return;
            }
            lastW=w; lastH=h; lastDp=density;
        }
        final RecordingCanvas tile=tileNode.beginRecording();
        try {
            scene.sample(tile,host,rect.left-pad,rect.top-pad);
        } finally {
            tileNode.endRecording();
        }
        tileNode.setAlpha(alpha);
        canvas.drawRenderNode(tileNode);
    }
}
