package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.view.ViewGroup;
import com.itsrin.iosexp.core.QualityTier;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TabBarLensGpu {

    public static final class Gpu {
        public static final String SRC = "uniform shader img;\nuniform float2 resolution;\nuniform float2 center;\nuniform float2 halfSize;\nuniform float radius;\nuniform float edgeDist;\nuniform float mag;\nuniform float dpx;\nuniform float4 body;\nuniform float rimGain;\nuniform float2 lightDir;\nuniform float disp;\nuniform float lift;\nfloat sdRect(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n}\nfloat2 sdGrad(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  float2 n;\n  if (q.x > 0.0 && q.y > 0.0) {\n    n = q / max(length(q), 0.0001);\n  } else if (q.x > q.y) {\n    n = float2(1.0, 0.0);\n  } else {\n    n = float2(0.0, 1.0);\n  }\n  if (p.x < 0.0) n.x = -n.x;\n  if (p.y < 0.0) n.y = -n.y;\n  return n;\n}\nfloat bzA(float a1, float a2) { return 1.0 - 3.0 * a2 + 3.0 * a1; }\nfloat bzB(float a1, float a2) { return 3.0 * a2 - 6.0 * a1; }\nfloat bzC(float a1) { return 3.0 * a1; }\nfloat bzCalc(float t, float a1, float a2) { return ((bzA(a1, a2) * t + bzB(a1, a2)) * t + bzC(a1)) * t; }\nfloat bzSlope(float t, float a1, float a2) { return 3.0 * bzA(a1, a2) * t * t + 2.0 * bzB(a1, a2) * t + bzC(a1); }\nfloat bezierPoint(float x) {\n  const float x1 = 0.816137566137566;\n  const float y1 = 0.20502645502645533;\n  const float x2 = 0.5806878306878306;\n  const float y2 = 0.873015873015873;\n  float t = x;\n  for (int i = 0; i < 4; i++) {\n    float s = bzSlope(t, x1, x2);\n    if (s != 0.0) t -= (bzCalc(t, x1, x2) - x) / s;\n  }\n  float v = bzCalc(t, y1, y2);\n  return v >= 0.997 ? 1.0 : v;\n}\nfloat specW(float t, float c) {\n  float x = (t - c) / 0.3;\n  return exp(-x * x);\n}\nfloat2 clampUv(float2 uv) {\n  float2 lo = max(center - halfSize + 0.5, float2(0.5));\n  float2 hi = max(min(center + halfSize - 0.5, resolution - 0.5), lo);\n  return clamp(uv, lo, hi);\n}\nhalf4 main(float2 frag) {\n  float2 p = frag - center;\n  float sd = sdRect(p);\n  float cov = clamp(0.5 - sd, 0.0, 1.0);\n  if (cov <= 0.0) return half4(0.0);\n  float d = max(-sd, 0.0);\n  float w = clamp(1.0 - d / edgeDist, 0.0, 1.0);\n  float2 n = float2(0.0);\n  float m = 0.0;\n  float2 uv = frag;\n  if (w > 0.0) {\n    n = sdGrad(p);\n    m = bezierPoint(w);\n    uv -= n * (m * mag);\n  }\n  uv = clampUv(uv);\n  float4 c = float4(img.eval(uv));\n  if (disp > 0.5 && w > 0.0) {\n    float2 o = n * (m * mag * 0.12);\n    float3 acc = float3(0.0);\n    float3 wsum = float3(0.0);\n    float accA = 0.0;\n    float wA = 0.0;\n    for (int i = 0; i < 7; i++) {\n      float t = float(i) / 6.0;\n      float3 sw = float3(specW(t, 0.1), specW(t, 0.5), specW(t, 0.9));\n      float4 s = float4(img.eval(clampUv(uv + o * (2.0 * t - 1.0))));\n      acc += sw * s.rgb;\n      wsum += sw;\n      float sa = sw.x + sw.y + sw.z;\n      accA += sa * s.a;\n      wA += sa;\n    }\n    float3 rgb = acc / wsum;\n    float a = accA / max(wA, 0.0001);\n    c = mix(c, float4(min(rgb, float3(a)), a), w * w);\n  }\n  float4 fill = body * (0.65 + 0.35 * w);\n  c = fill + c * (1.0 - fill.a);\n  float f1 = max(dot(n, lightDir), 0.0);\n  float f2 = max(dot(n, -lightDir), 0.0);\n  float sigma = max(0.9 * dpx, 1.25);\n  float ridge = exp(-(d * d) / (2.0 * sigma * sigma)) * min(1.0, 0.9 * dpx / sigma);\n  float glow = exp(-d / max(5.0 * dpx, 1.25));\n  float spec = ridge * (pow(f1, 1.6) + 0.45 * pow(f2, 2.0)) * rimGain;\n  float soft = glow * (0.05 + 0.10 * pow(f1, 1.2)) * (0.4 + 0.6 * lift);\n  float hi = min(0.75 * spec + soft, 0.85);\n  float ang = atan(n.y, n.x + 0.0001);\n  float3 fr = 0.5 + 0.5 * cos(ang + float3(0.0, 2.094, 4.188));\n  float3 hiRGB = mix(float3(1.0), fr, 0.35 * lift * disp * ridge);\n  c.rgb += hiRGB * hi;\n  c.a = max(c.a, hi);\n  c.rgb = min(c.rgb, float3(c.a));\n  return half4(half3(c.rgb * cov), half(c.a * cov));\n}\n";
        public RenderNode node;
        public RuntimeShader shader;

        public static boolean draw(TabBarLens.S s, ViewGroup viewGroup, Canvas canvas) {
            RuntimeShader runtimeShader;
            String str;
            float f;
            float f2;
            float f3;
            float f4;
            RuntimeShader runtimeShader2;
            Gpu gpu = s.gpu instanceof Gpu ? (Gpu) s.gpu : null;
            if (gpu == null) {
                gpu = new Gpu();
                gpu.node = new RenderNode("iosexp-tablens");
                gpu.shader = new RuntimeShader(SRC);
                s.gpu = gpu;
            }
            float fDensity = Util.density();
            float f5 = 10.0f * fDensity;
            int width = viewGroup.getWidth();
            int height = viewGroup.getHeight();
            float f6 = f5 * 2.0f;
            int iCeil = (int) Math.ceil(width + f6);
            int iCeil2 = (int) Math.ceil(height + f6);
            int i = (int) (-f5);
            gpu.node.setPosition(i, i, i + iCeil, i + iCeil2);
            RecordingCanvas recordingCanvasBeginRecording = gpu.node.beginRecording(iCeil, iCeil2);
            try {
                recordingCanvasBeginRecording.translate(f5, f5);
                TabBarLens.liftedItems(s, viewGroup, recordingCanvasBeginRecording, s.liftScale);
                gpu.node.endRecording();
                RectF rectF = s.lens;
                float fMin = Math.min(rectF.width(), rectF.height()) / 2.0f;
                float f7 = s.glassK;
                boolean zDark = Util.dark();
                RuntimeShader runtimeShader3 = gpu.shader;
                runtimeShader3.setFloatUniform("resolution", iCeil, iCeil2);
                runtimeShader3.setFloatUniform("center", rectF.centerX() + f5, rectF.centerY() + f5);
                runtimeShader3.setFloatUniform("halfSize", rectF.width() / 2.0f, rectF.height() / 2.0f);
                runtimeShader3.setFloatUniform("radius", fMin);
                runtimeShader3.setFloatUniform("edgeDist", Math.max(1.0f, Math.min(9.0f * fDensity, fMin)));
                runtimeShader3.setFloatUniform("mag", 3.5f * fDensity * f7 * LiquidGlass.strength * QualityTier.refraction());
                runtimeShader3.setFloatUniform("dpx", fDensity);
                if (zDark) {
                    float f8 = 0.05f * f7;
                    str = "body";
                    runtimeShader2 = runtimeShader3;
                    f = f8;
                    f2 = f8;
                    f3 = f8;
                    runtimeShader = runtimeShader3;
                    f4 = f8;
                } else {
                    runtimeShader = runtimeShader3;
                    str = "body";
                    f = EdgeBlur.EDGE_EXTRA_DP;
                    f2 = EdgeBlur.EDGE_EXTRA_DP;
                    f3 = EdgeBlur.EDGE_EXTRA_DP;
                    f4 = f7 * 0.04f;
                    runtimeShader2 = runtimeShader;
                }
                runtimeShader2.setFloatUniform(str, f, f2, f3, f4);
                runtimeShader.setFloatUniform("rimGain", 0.9f * f7 * Math.max(0.3f, Math.min(1.5f, LiquidGlass.optics)) * QualityTier.rim());
                runtimeShader.setFloatUniform("lightDir", -0.5f, -0.866f);
                runtimeShader.setFloatUniform("disp", QualityTier.dispersion());
                runtimeShader.setFloatUniform("lift", f7);
                gpu.node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(runtimeShader, "img"));
                canvas.drawRenderNode(gpu.node);
                return true;
            } catch (Throwable thp1) {
                gpu.node.endRecording();
                throw thp1;
            }
        }
    }

    private TabBarLensGpu() {
    }
}
