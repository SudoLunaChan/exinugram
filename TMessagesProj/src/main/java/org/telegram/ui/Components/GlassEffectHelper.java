package org.telegram.ui.Components;

import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import org.telegram.messenger.FileLog;

public final class GlassEffectHelper {
    private static final String AGSL =
            "uniform shader background;\n" +
            "uniform float iLens;\n" +
            "uniform float iSat;\n" +
            "uniform float iLift;\n" +
            "uniform float iSpecular;\n" +
            "uniform float iSheen;\n" +
            "uniform float iRim;\n" +
            "uniform float iDim;\n" +
            "uniform float bevelWidth;\n" +
            "uniform float extrusion;\n" +
            "uniform float aberration;\n" +
            "uniform float2 size;\n" +
            "uniform float cornerRadius;\n" +
            "\n" +
            "float sdRoundedRect(float2 p, float2 halfSize, float r) {\n" +
            "    float2 q = abs(p) - halfSize + r;\n" +
            "    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n" +
            "}\n" +
            "\n" +
            "float2 gradient(float2 p, float2 halfSize, float r) {\n" +
            "    float2 q = abs(p) - halfSize + r;\n" +
            "    float2 s = sign(p);\n" +
            "    float2 g = max(q, 0.0);\n" +
            "    if (g.x == 0.0 && g.y == 0.0) {\n" +
            "        return s * 0.5;\n" +
            "    }\n" +
            "    return normalize(g) * s;\n" +
            "}\n" +
            "\n" +
            "float heightAt(float d, float bevel) {\n" +
            "    float t = clamp(d / bevel, 0.0, 1.0);\n" +
            "    return extrusion * sqrt(1.0 - (1.0 - t) * (1.0 - t));\n" +
            "}\n" +
            "\n" +
            "half4 main(float2 point) {\n" +
            "    float2 halfSize = size * 0.5;\n" +
            "    float2 p = point - halfSize;\n" +
            "    float d = sdRoundedRect(p, halfSize, cornerRadius);\n" +
            "    half4 bg = background.eval(point);\n" +
            "    // Apply saturation + lift + dim\n" +
            "    float lum = dot(bg.rgb, half3(0.299, 0.587, 0.114));\n" +
            "    half3 tinted = mix(half3(lum), bg.rgb, iSat) + iLift;\n" +
            "    tinted *= (1.0 - iDim);\n" +
            "    // Simple refraction: shift sample by gradient\n" +
            "    float2 g = gradient(p, halfSize, cornerRadius);\n" +
            "    float2 refractOffset = g * iLens * 0.002;\n" +
            "    half4 refracted = background.eval(point + refractOffset);\n" +
            "    // Combine\n" +
            "    half4 col = half4(refracted.rgb, 0.75);\n" +
            "    return col;\n" +
            "}";

    private GlassEffectHelper() {}

    public static void applyTo(View view) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                RuntimeShader shader = new RuntimeShader(AGSL);
                // set uniforms with defaults
                shader.setFloatUniform("iLens", 100f);
                shader.setFloatUniform("iSat", 1.2f);
                shader.setFloatUniform("iLift", 0.05f);
                shader.setFloatUniform("iSpecular", 0.4f);
                shader.setFloatUniform("iSheen", 0.3f);
                shader.setFloatUniform("iRim", 0.5f);
                shader.setFloatUniform("iDim", 0.1f);
                shader.setFloatUniform("bevelWidth", 12f);
                shader.setFloatUniform("extrusion", 4f);
                shader.setFloatUniform("aberration", 32f);
                shader.setFloatUniform("size",
                        Math.max(1, view.getWidth()),
                        Math.max(1, view.getHeight()));
                float density = view.getResources().getDisplayMetrics().density;
                shader.setFloatUniform("cornerRadius", 28f * density);
                RenderEffect effect = RenderEffect.createRuntimeShaderEffect(shader, "background");
                view.setRenderEffect(effect);
                return;
            } catch (Throwable t) {
                FileLog.e(t);
            }
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                RenderEffect effect = RenderEffect.createBlurEffect(2f, 2f, Shader.TileMode.CLAMP);
                view.setRenderEffect(effect);
                return;
            } catch (Throwable t) {
                FileLog.e(t);
            }
        }
        // API < 31: no-op. View renders as stock.
    }
}
