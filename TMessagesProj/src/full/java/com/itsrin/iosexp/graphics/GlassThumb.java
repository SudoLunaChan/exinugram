package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
final class GlassThumb {
    private static RuntimeShader shader;
    private boolean broken;
    private final RenderNode node = new RenderNode("glassThumb");
    private final Paint paint = new Paint(1);
    private final RectF rr = new RectF();

    GlassThumb() {
    }

    static float[] spring(float f, float f2, float f3, boolean z, float f4) {
        float f5 = z ? 1.0f : 2.0f;
        float f6 = z ? 900.0f : 460.0f;
        float f7 = z ? 45.0f : 60.7f;
        int iMax = Math.max(1, (int) Math.ceil(f4 / 0.008333334f));
        float f8 = f4 / iMax;
        for (int i = 0; i < iMax; i++) {
            f2 += ((((f3 - f) * f6) - (f7 * f2)) / f5) * f8;
            f += f2 * f8;
        }
        return new float[]{f, f2};
    }

    static boolean supported() {
        return Build.VERSION.SDK_INT >= 33;
    }

    boolean draw(Canvas canvas, RenderNode renderNode, float f, float f2, float f3, float f4, float f5, float f6) {
        if (this.broken || !supported() || renderNode == null || !canvas.isHardwareAccelerated()) {
            return false;
        }
        try {
            int iRound = Math.round(f3 - f);
            int iRound2 = Math.round(f4 - f2);
            if (iRound >= 4 && iRound2 >= 4) {
                float fDensity = Util.density();
                float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(f6, Math.min(iRound, iRound2) / 2.0f));
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setShadowLayer(12.0f * fDensity, EdgeBlur.EDGE_EXTRA_DP, fDensity * 2.0f, 637534208);
                this.paint.setColor(-16777216);
                float f7 = fDensity * 0.5f;
                this.rr.set(f + f7, f2 + f7, f3 - f7, f4 - f7);
                canvas.drawRoundRect(this.rr, fMax, fMax, this.paint);
                this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
                this.node.setPosition(Math.round(f), Math.round(f2), Math.round(f) + iRound, Math.round(f2) + iRound2);
                Outline outline = new Outline();
                outline.setRoundRect(0, 0, iRound, iRound2, fMax);
                this.node.setOutline(outline);
                this.node.setClipToOutline(true);
                RecordingCanvas recordingCanvasBeginRecording = this.node.beginRecording(iRound, iRound2);
                try {
                    recordingCanvasBeginRecording.translate(-Math.round(f), -Math.round(f2));
                    recordingCanvasBeginRecording.drawRenderNode(renderNode);
                    this.node.endRecording();
                    if (shader == null) {
                        shader = new RuntimeShader("uniform shader img;\nuniform float2 resolution;   // node size\nuniform float2 center;       // shape centre\nuniform float2 halfSize;     // half width / height\nuniform float radius;\nuniform float edgeDist;      // width of the lens band\nuniform float mag;           // displacement at the very edge\nuniform float band;\nuniform float vibrance;\nuniform float4 fg;           // tint, premultiplied\nuniform float optics;        // 0 off, 0.6 soft, 1 normal, 1.5 strong\nuniform float disp;          // 1 = colour fringe (six extra taps), 0 = none (quality tier Medium / Low)\nuniform float lite;          // 1 = cheapest glass: no adaptive-contrast side taps (quality tier Low), 0 = full\nuniform float dpx;           // 1dp in node pixels\nuniform float rimGain;       // thin specular line gain (13.2+ draws its own rim, so less here)\nuniform float2 lightDir;     // unit vector TOWARDS the key light (screen space, y down)\nuniform float tintK;         // how much of the dark glass tint is kept (1 = the client's own tint, small = clear glass)\n\nfloat sdRect(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n}\n\nfloat2 sdGrad(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  float2 n;\n  if (q.x > 0.0 && q.y > 0.0) {\n    n = q / max(length(q), 0.0001);\n  } else if (q.x > q.y) {\n    n = float2(1.0, 0.0);\n  } else {\n    n = float2(0.0, 1.0);\n  }\n  if (p.x < 0.0) n.x = -n.x;\n  if (p.y < 0.0) n.y = -n.y;\n  return n;\n}\n\nfloat bzA(float a1, float a2) { return 1.0 - 3.0 * a2 + 3.0 * a1; }\nfloat bzB(float a1, float a2) { return 3.0 * a2 - 6.0 * a1; }\nfloat bzC(float a1) { return 3.0 * a1; }\nfloat bzCalc(float t, float a1, float a2) { return ((bzA(a1, a2) * t + bzB(a1, a2)) * t + bzC(a1)) * t; }\nfloat bzSlope(float t, float a1, float a2) { return 3.0 * bzA(a1, a2) * t * t + 2.0 * bzB(a1, a2) * t + bzC(a1); }\n\nfloat bezierPoint(float x) {\n  const float x1 = 0.816137566137566;\n  const float y1 = 0.20502645502645533;\n  const float x2 = 0.5806878306878306;\n  const float y2 = 0.873015873015873;\n  float t = x;\n  for (int i = 0; i < 4; i++) {\n    float s = bzSlope(t, x1, x2);\n    if (s != 0.0) t -= (bzCalc(t, x1, x2) - x) / s;\n  }\n  float v = bzCalc(t, y1, y2);\n  return v >= 0.997 ? 1.0 : v;\n}\n\nfloat luma(float3 c) { return dot(c, float3(0.2126, 0.7152, 0.0722)); }\n\nfloat2 clampUv(float2 uv, float2 lo, float2 hi) {\n  return clamp(uv, lo, hi);\n}\n\nhalf4 main(float2 frag) {\n  float2 lo = max(center - halfSize + 0.5, float2(0.5));\n  float2 hi = max(min(center + halfSize - 0.5, resolution - 0.5), lo);\n  bool lightTint = fg.a > 0.02 && luma(fg.rgb / fg.a) > 0.5;      // light glass (worked out once; used by the fringe and the contrast step)\n  float2 p = frag - center;\n  float sd = sdRect(p);\n  float2 uv = frag;\n  float2 n = float2(0.0);\n  float w = 0.0;\n  float m = 0.0;\n  {\n    float d = max(-sd, 0.0);\n    w = clamp(1.0 - d / edgeDist, 0.0, 1.0);\n    if (w > 0.0) {\n      n = sdGrad(p);\n      m = bezierPoint(w);\n      float t = clamp((band - d) / band, 0.0, 1.0);\n      float boost = 1.0 + t * t * (3.0 - 2.0 * t) * 0.5;\n      uv -= n * (m * mag * boost);\n    }\n  }\n  uv = clampUv(uv, lo, hi);\n  float4 c = float4(img.eval(uv));\n\n  if (optics > 0.0 && disp > 0.5 && w > 0.0) {\n    float2 o = n * (m * mag * (lightTint ? 0.05 : 0.10) * optics);\n    float3 acc = float3(0.3451438, 0.0195822, 0.0000476) * float4(img.eval(clampUv(uv - o, lo, hi))).rgb\n               + float3(0.3671203, 0.0916364, 0.0009800) * float4(img.eval(clampUv(uv - o * 0.6666667, lo, hi))).rgb\n               + float3(0.2106365, 0.2313091, 0.0108827) * float4(img.eval(clampUv(uv - o * 0.3333333, lo, hi))).rgb\n               + float3(0.0651892, 0.3149446, 0.0651892) * c.rgb\n               + float3(0.0108827, 0.2313091, 0.2106365) * float4(img.eval(clampUv(uv + o * 0.3333333, lo, hi))).rgb\n               + float3(0.0009800, 0.0916364, 0.3671203) * float4(img.eval(clampUv(uv + o * 0.6666667, lo, hi))).rgb\n               + float3(0.0000476, 0.0195822, 0.3451438) * float4(img.eval(clampUv(uv + o, lo, hi))).rgb;\n    float3 dd = acc - c.rgb;\n    float dl = dot(dd, float3(0.2126, 0.7152, 0.0722));\n    c.rgb = c.rgb + float3(dl) + (dd - float3(dl)) * (0.5 * w * w);\n  }\n\n  if (c.a > 0.0) {\n    float3 rgb = c.rgb / c.a;\n    if (vibrance > 0.0) {\n      float3 o = float3(\n         2.6705 * rgb.r - 1.1088 * rgb.g - 0.1117 * rgb.b + 0.05,\n        -0.3295 * rgb.r + 1.8914 * rgb.g - 0.1119 * rgb.b + 0.05,\n        -0.3297 * rgb.r - 1.1084 * rgb.g + 2.8881 * rgb.b + 0.05);\n      rgb = mix(rgb, clamp(o, 0.0, 1.0), vibrance * 0.15);\n    }\n    float sat = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    rgb = mix(rgb, float3(luma(rgb)), 0.45 * smoothstep(0.25, 0.8, sat));\n    float lg = luma(rgb);\n    float ch = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    if (ch > 0.30) rgb = clamp(float3(lg) + (rgb - float3(lg)) * (0.30 / ch), 0.0, 1.0);\n    c = float4(rgb * c.a, c.a);\n  }\n\n  float lumA = 0.5;\n  float tone = 0.5;\n  float toneScale = 1.0;\n  float fgS = 1.0;\n  if (optics > 0.0) {\n    float a0 = max(c.a, 0.001);\n    float l0 = luma(c.rgb / a0);\n    if (lite > 0.5) {\n      lumA = l0;                                           // quality Low: no side samples\n    } else {\n      float dx = halfSize.x * 0.45;\n      float l1 = luma(float4(img.eval(clampUv(float2(center.x - dx, uv.y), lo, hi))).rgb);\n      float l2 = luma(float4(img.eval(clampUv(float2(center.x + dx, uv.y), lo, hi))).rgb);\n      lumA = mix(l0, 0.5 * (l1 + l2), 0.5);\n    }\n    if (fg.a > 0.02) {\n      tone = lightTint ? 1.0 : 0.0;\n      toneScale = tone < 0.5 ? 0.6 : 1.0;                 // dark glass carries softer highlights\n      fgS = tone > 0.5 ? 1.0 - 0.40 * min(optics, 1.0) : tintK;\n      float kmax = tone > 0.5 ? 0.30 : 0.12 + 0.25 * (1.0 - tintK);   // clearer glass: bright content behind it is pulled down instead\n      float k = optics * kmax * smoothstep(0.25, 0.9, abs(tone - lumA)) * min(1.0, fg.a * 2.0);\n      c.rgb = mix(c.rgb, float3(tone) * c.a, k);\n    }\n  }\n\n  float4 fgE = fg * fgS;\n  float3 outRGB = fgE.rgb + c.rgb * (1.0 - fgE.a);\n  float outA = fgE.a + (1.0 - fgE.a) * c.a;\n\n  if (optics > 0.0 && w > 0.0) {\n    float d = max(-sd, 0.0);\n    float f1 = max(dot(n, lightDir), 0.0);\n    float f2 = max(dot(n, -lightDir), 0.0);\n    float sigma = max(0.9 * dpx, 1.25);\n    float ridge = exp(-(d * d) / (2.0 * sigma * sigma)) * min(1.0, 0.9 * dpx / sigma);\n    float glow = exp(-d / max(5.0 * dpx, 1.25));\n    float fres = w * w * w;\n    float spec = ridge * (pow(f1, 1.6) + 0.45 * (f2 * f2)) * rimGain;\n    float soft = glow * (0.04 + 0.07 * pow(f1, 1.2));\n    float bright = smoothstep(0.55, 0.95, lumA);\n    float hi = (0.60 * spec + soft + 0.07 * fres) * optics * toneScale * mix(1.0, 0.55, bright);\n    hi = min(hi, 0.55);\n    if (tone > 0.5) hi *= 0.35;                              // light glass: much calmer reflections\n    float sh = glow * f2 * 0.16 * bright * optics;\n    float tw = max(0.7 * dpx, 1.25);\n    float edgeLine = exp(-(d * d) / (2.0 * tw * tw)) * min(1.0, 0.7 * dpx / tw);\n    sh += (tone > 0.5 ? 0.6 : 0.0) * edgeLine * (0.08 + 0.14 * f2) * optics;\n    outRGB = outRGB * (1.0 - min(sh, 0.5)) + float3(hi) * outA;\n\n    outRGB = min(outRGB, float3(outA));\n  }\n  return half4(half3(outRGB), half(outA));\n}\n");
                    }
                    float f8 = iRound;
                    float f9 = iRound2;
                    float f10 = f8 / 2.0f;
                    float f11 = f9 / 2.0f;
                    LiquidGlass.drive(shader, f8, f9, f10, f11, f10, f11, fMax, fDensity, 0, 1.0f);
                    RenderEffect renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(shader, "img");
                    float fBlurPx = LiquidGlass.blurPx(EdgeBlur.EDGE_EXTRA_DP, fDensity);
                    if (fBlurPx >= 0.5f) {
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fBlurPx, fBlurPx, Shader.TileMode.CLAMP));
                    }
                    this.node.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                    canvas.drawRenderNode(this.node);
                    float fMax2 = 1.0f - Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, f5));
                    this.paint.setStyle(Paint.Style.FILL);
                    this.paint.setColor((((int) (28.0f * fMax2)) << 24) | 16777215);
                    this.rr.set(f, f2, f3, f4);
                    canvas.drawRoundRect(this.rr, fMax, fMax, this.paint);
                    float f12 = 0.7f * fDensity;
                    float f13 = f12 / 2.0f;
                    this.rr.set(f + f13, f2 + f13, f3 - f13, f4 - f13);
                    this.paint.setStyle(Paint.Style.STROKE);
                    this.paint.setStrokeWidth(f12);
                    this.paint.setColor((((int) (58.0f * fMax2)) << 24) | 16777215);
                    float f14 = fMax - f13;
                    canvas.drawRoundRect(this.rr, f14, f14, this.paint);
                    this.paint.setStrokeWidth(fDensity * 1.0f);
                    this.paint.setColor(((int) (fMax2 * 36.0f)) << 24);
                    this.rr.set(f + f12 + f7, f2 + f12 + f7, (f3 - f12) - f7, (f4 - f12) - f7);
                    float f15 = fMax - f12;
                    canvas.drawRoundRect(this.rr, f15, f15, this.paint);
                    this.paint.setStyle(Paint.Style.FILL);
                    if (f5 <= 0.01f) {
                        return true;
                    }
                    this.paint.setColor((((int) (Math.min(1.0f, f5) * 255.0f)) << 24) | 16777215);
                    this.rr.set(f, f2, f3, f4);
                    canvas.drawRoundRect(this.rr, fMax, fMax, this.paint);
                    return true;
                } catch (Throwable thp1) {
                    this.node.endRecording();
                    throw thp1;
                }
            }
            return false;
        } catch (Throwable th2) {
            this.broken = true;
            Log.w("glass thumb", th2);
            return false;
        }
    }
}
