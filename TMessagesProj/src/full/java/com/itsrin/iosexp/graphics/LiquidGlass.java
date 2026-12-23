package com.itsrin.iosexp.graphics;

import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.QualityTier;
import com.itsrin.iosexp.utils.Reflect;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class LiquidGlass {
    public static final String CLASS = "org.telegram.ui.Components.blur3.LiquidGlassEffect";
    private static final String SHADER = "uniform shader img;\nuniform float2 resolution;   // node size\nuniform float2 center;       // shape centre\nuniform float2 halfSize;     // half width / height\nuniform float radius;\nuniform float edgeDist;      // width of the lens band\nuniform float mag;           // displacement at the very edge\nuniform float band;\nuniform float vibrance;\nuniform float4 fg;           // tint, premultiplied\nuniform float optics;        // 0 off, 0.6 soft, 1 normal, 1.5 strong\nuniform float disp;          // 1 = colour fringe (six extra taps), 0 = none (quality tier Medium / Low)\nuniform float lite;          // 1 = cheapest glass: no adaptive-contrast side taps (quality tier Low), 0 = full\nuniform float dpx;           // 1dp in node pixels\nuniform float rimGain;       // thin specular line gain (13.2+ draws its own rim, so less here)\nuniform float2 lightDir;     // unit vector TOWARDS the key light (screen space, y down)\nuniform float tintK;         // how much of the dark glass tint is kept (1 = the client's own tint, small = clear glass)\n\nfloat sdRect(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n}\n\nfloat2 sdGrad(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  float2 n;\n  if (q.x > 0.0 && q.y > 0.0) {\n    n = q / max(length(q), 0.0001);\n  } else if (q.x > q.y) {\n    n = float2(1.0, 0.0);\n  } else {\n    n = float2(0.0, 1.0);\n  }\n  if (p.x < 0.0) n.x = -n.x;\n  if (p.y < 0.0) n.y = -n.y;\n  return n;\n}\n\nfloat bzA(float a1, float a2) { return 1.0 - 3.0 * a2 + 3.0 * a1; }\nfloat bzB(float a1, float a2) { return 3.0 * a2 - 6.0 * a1; }\nfloat bzC(float a1) { return 3.0 * a1; }\nfloat bzCalc(float t, float a1, float a2) { return ((bzA(a1, a2) * t + bzB(a1, a2)) * t + bzC(a1)) * t; }\nfloat bzSlope(float t, float a1, float a2) { return 3.0 * bzA(a1, a2) * t * t + 2.0 * bzB(a1, a2) * t + bzC(a1); }\n\nfloat bezierPoint(float x) {\n  const float x1 = 0.816137566137566;\n  const float y1 = 0.20502645502645533;\n  const float x2 = 0.5806878306878306;\n  const float y2 = 0.873015873015873;\n  float t = x;\n  for (int i = 0; i < 4; i++) {\n    float s = bzSlope(t, x1, x2);\n    if (s != 0.0) t -= (bzCalc(t, x1, x2) - x) / s;\n  }\n  float v = bzCalc(t, y1, y2);\n  return v >= 0.997 ? 1.0 : v;\n}\n\nfloat luma(float3 c) { return dot(c, float3(0.2126, 0.7152, 0.0722)); }\n\nfloat2 clampUv(float2 uv, float2 lo, float2 hi) {\n  return clamp(uv, lo, hi);\n}\n\nhalf4 main(float2 frag) {\n  float2 lo = max(center - halfSize + 0.5, float2(0.5));\n  float2 hi = max(min(center + halfSize - 0.5, resolution - 0.5), lo);\n  bool lightTint = fg.a > 0.02 && luma(fg.rgb / fg.a) > 0.5;      // light glass (worked out once; used by the fringe and the contrast step)\n  float2 p = frag - center;\n  float sd = sdRect(p);\n  float2 uv = frag;\n  float2 n = float2(0.0);\n  float w = 0.0;\n  float m = 0.0;\n  {\n    float d = max(-sd, 0.0);\n    w = clamp(1.0 - d / edgeDist, 0.0, 1.0);\n    if (w > 0.0) {\n      n = sdGrad(p);\n      m = bezierPoint(w);\n      float t = clamp((band - d) / band, 0.0, 1.0);\n      float boost = 1.0 + t * t * (3.0 - 2.0 * t) * 0.5;\n      uv -= n * (m * mag * boost);\n    }\n  }\n  uv = clampUv(uv, lo, hi);\n  float4 c = float4(img.eval(uv));\n\n  if (optics > 0.0 && disp > 0.5 && w > 0.0) {\n    float2 o = n * (m * mag * (lightTint ? 0.05 : 0.10) * optics);\n    float3 acc = float3(0.3451438, 0.0195822, 0.0000476) * float4(img.eval(clampUv(uv - o, lo, hi))).rgb\n               + float3(0.3671203, 0.0916364, 0.0009800) * float4(img.eval(clampUv(uv - o * 0.6666667, lo, hi))).rgb\n               + float3(0.2106365, 0.2313091, 0.0108827) * float4(img.eval(clampUv(uv - o * 0.3333333, lo, hi))).rgb\n               + float3(0.0651892, 0.3149446, 0.0651892) * c.rgb\n               + float3(0.0108827, 0.2313091, 0.2106365) * float4(img.eval(clampUv(uv + o * 0.3333333, lo, hi))).rgb\n               + float3(0.0009800, 0.0916364, 0.3671203) * float4(img.eval(clampUv(uv + o * 0.6666667, lo, hi))).rgb\n               + float3(0.0000476, 0.0195822, 0.3451438) * float4(img.eval(clampUv(uv + o, lo, hi))).rgb;\n    float3 dd = acc - c.rgb;\n    float dl = dot(dd, float3(0.2126, 0.7152, 0.0722));\n    c.rgb = c.rgb + float3(dl) + (dd - float3(dl)) * (0.5 * w * w);\n  }\n\n  if (c.a > 0.0) {\n    float3 rgb = c.rgb / c.a;\n    if (vibrance > 0.0) {\n      float3 o = float3(\n         2.6705 * rgb.r - 1.1088 * rgb.g - 0.1117 * rgb.b + 0.05,\n        -0.3295 * rgb.r + 1.8914 * rgb.g - 0.1119 * rgb.b + 0.05,\n        -0.3297 * rgb.r - 1.1084 * rgb.g + 2.8881 * rgb.b + 0.05);\n      rgb = mix(rgb, clamp(o, 0.0, 1.0), vibrance * 0.15);\n    }\n    float sat = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    rgb = mix(rgb, float3(luma(rgb)), 0.45 * smoothstep(0.25, 0.8, sat));\n    float lg = luma(rgb);\n    float ch = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    if (ch > 0.30) rgb = clamp(float3(lg) + (rgb - float3(lg)) * (0.30 / ch), 0.0, 1.0);\n    c = float4(rgb * c.a, c.a);\n  }\n\n  float lumA = 0.5;\n  float tone = 0.5;\n  float toneScale = 1.0;\n  float fgS = 1.0;\n  if (optics > 0.0) {\n    float a0 = max(c.a, 0.001);\n    float l0 = luma(c.rgb / a0);\n    if (lite > 0.5) {\n      lumA = l0;                                           // quality Low: no side samples\n    } else {\n      float dx = halfSize.x * 0.45;\n      float l1 = luma(float4(img.eval(clampUv(float2(center.x - dx, uv.y), lo, hi))).rgb);\n      float l2 = luma(float4(img.eval(clampUv(float2(center.x + dx, uv.y), lo, hi))).rgb);\n      lumA = mix(l0, 0.5 * (l1 + l2), 0.5);\n    }\n    if (fg.a > 0.02) {\n      tone = lightTint ? 1.0 : 0.0;\n      toneScale = tone < 0.5 ? 0.6 : 1.0;                 // dark glass carries softer highlights\n      fgS = tone > 0.5 ? 1.0 - 0.40 * min(optics, 1.0) : tintK;\n      float kmax = tone > 0.5 ? 0.30 : 0.12 + 0.25 * (1.0 - tintK);   // clearer glass: bright content behind it is pulled down instead\n      float k = optics * kmax * smoothstep(0.25, 0.9, abs(tone - lumA)) * min(1.0, fg.a * 2.0);\n      c.rgb = mix(c.rgb, float3(tone) * c.a, k);\n    }\n  }\n\n  float4 fgE = fg * fgS;\n  float3 outRGB = fgE.rgb + c.rgb * (1.0 - fgE.a);\n  float outA = fgE.a + (1.0 - fgE.a) * c.a;\n\n  if (optics > 0.0 && w > 0.0) {\n    float d = max(-sd, 0.0);\n    float f1 = max(dot(n, lightDir), 0.0);\n    float f2 = max(dot(n, -lightDir), 0.0);\n    float sigma = max(0.9 * dpx, 1.25);\n    float ridge = exp(-(d * d) / (2.0 * sigma * sigma)) * min(1.0, 0.9 * dpx / sigma);\n    float glow = exp(-d / max(5.0 * dpx, 1.25));\n    float fres = w * w * w;\n    float spec = ridge * (pow(f1, 1.6) + 0.45 * (f2 * f2)) * rimGain;\n    float soft = glow * (0.04 + 0.07 * pow(f1, 1.2));\n    float bright = smoothstep(0.55, 0.95, lumA);\n    float hi = (0.60 * spec + soft + 0.07 * fres) * optics * toneScale * mix(1.0, 0.55, bright);\n    hi = min(hi, 0.55);\n    if (tone > 0.5) hi *= 0.35;                              // light glass: much calmer reflections\n    float sh = glow * f2 * 0.16 * bright * optics;\n    float tw = max(0.7 * dpx, 1.25);\n    float edgeLine = exp(-(d * d) / (2.0 * tw * tw)) * min(1.0, 0.7 * dpx / tw);\n    sh += (tone > 0.5 ? 0.6 : 0.0) * edgeLine * (0.08 + 0.14 * f2) * optics;\n    outRGB = outRGB * (1.0 - min(sh, 0.5)) + float3(hi) * outA;\n\n    outRGB = min(outRGB, float3(outA));\n  }\n  return half4(half3(outRGB), half(outA));\n}\n";
    private static float density = 0.0f;
    private static long densityAt = 0;
    private static Field densityField = null;
    public static volatile boolean enabled = true;
    public static volatile float optics = 1.0f;
    private static RuntimeShader shader = null;
    private static volatile boolean shaderBroken = false;
    public static volatile float strength = 1.0f;
    public static volatile float tint = 0.3f;
    private static final float LIGHT_X = -0.5f;
    private static final float LIGHT_Y = -0.866f;
    private static final float[][] LIGHTS = {new float[]{LIGHT_X, LIGHT_Y}, new float[]{EdgeBlur.EDGE_EXTRA_DP, -1.0f}, new float[]{0.5f, LIGHT_Y}, new float[]{LIGHT_X, 0.866f}, new float[]{0.5f, 0.866f}};
    public static volatile float rimK = 1.0f;
    public static volatile float vibK = 1.0f;
    public static volatile float blurK = EdgeBlur.EDGE_EXTRA_DP;
    public static volatile int lightIdx = 0;
    public static volatile int fringe = 0;
    public static volatile int style = 0;
    private static final WeakHashMap<Object, State> CACHE = new WeakHashMap<>();

    private static final class State {
        public RenderEffect applied;
        public float band;
        public float dpx;
        public float edge;
        public float fa;
        public float fb;
        public float fg_;
        public float fr;
        public int gen;
        public float hx;
        public float hy;
        public float iDisp;
        public int iDs;
        public int iFg;
        public float iInt;
        public float iLite;
        public float iNodeH;
        public float iNodeW;
        public float iOffX;
        public float iOffY;
        public float iOptics;
        public float iStrength;
        public int iStyle;
        public float iTint;
        public float ih;
        public float ir0;
        public float ir1;
        public float ir2;
        public float ir3;
        public float iw;
        public float ix;
        public float iy;
        public float lx;
        public float ly;
        public float mag;
        public RenderNode node;
        public final Field nodeField;
        public float nodeH;
        public float nodeW;
        public boolean owned;
        public RenderEffect[] pool;
        public float[] poolX;
        public float[] poolY;
        public float rad;
        public float rim;
        public boolean valid;
        public float vib;

        public State(RenderNode renderNode, Field field) {
            this.node = renderNode;
            this.nodeField = field;
        }
    }

    private LiquidGlass() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:140:0x025a  */
    /* JADX WARN: Code duplicated, block: B:143:0x02a9  */
    /* JADX WARN: Code duplicated, block: B:150:0x02bb  */
    /* JADX WARN: Code duplicated, block: B:153:0x02e6  */
    /* JADX WARN: Code duplicated, block: B:156:0x02f1  */
    /* JADX WARN: Code duplicated, block: B:157:0x02f6  */
    /* JADX WARN: Code duplicated, block: B:160:0x0326  */
    /* JADX WARN: Code duplicated, block: B:163:0x0360  */
    /* JADX WARN: Code duplicated, block: B:164:0x0363  */
    /* JADX WARN: Code duplicated, block: B:167:0x0378  */
    /* JADX WARN: Code duplicated, block: B:168:0x037a  */
    /* JADX WARN: Code duplicated, block: B:175:0x03c6  */
    /* JADX WARN: Code duplicated, block: B:179:0x03ee  */
    /* JADX WARN: Code duplicated, block: B:181:0x03f6  */
    /* JADX WARN: Code duplicated, block: B:182:0x03f8  */
    /* JADX WARN: Code duplicated, block: B:185:0x03fd  */
    /* JADX WARN: Code duplicated, block: B:186:0x040c  */
    /* JADX WARN: Code duplicated, block: B:189:0x0416  */
    /* JADX WARN: Code duplicated, block: B:193:0x0426  */
    /* JADX WARN: Code duplicated, block: B:195:0x042a  */
    /* JADX WARN: Code duplicated, block: B:197:0x042e A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:206:0x04df  */
    /* JADX WARN: Code duplicated, block: B:210:0x04fa  */
    /* JADX WARN: Code duplicated, block: B:221:0x0430 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static boolean apply(Object obj, Object[] objArr) throws Exception {
        int i;
        float fNum;
        float fNum2;
        int iMax;
        float f;
        float fNum3;
        float fNum4;
        float f2;
        State state;
        float f3;
        int i2;
        int i3;
        boolean z;
        boolean z2;
        int i4;
        float f4;
        float fMin;
        float f5;
        float fMax;
        float f6;
        float fMin2;
        float f7;
        float f8;
        RenderEffect renderEffect;
        int i5;
        float f9;
        float f10;
        float f11;
        float f12;
        float f13;
        boolean z3 = false;
        int iFloorMod;
        RenderEffect renderEffectCreateRuntimeShaderEffect;
        float fDensity;
        if (objArr.length == 12) {
            i = 1;
        } else {
            i = objArr.length == 15 ? 2 : 0;
        }
        if (i == 0) {
            return false;
        }
        if (i == 1) {
            fNum3 = num(objArr[0]);
            float fNum5 = num(objArr[1]);
            iMax = 1;
            fNum2 = 0.0f;
            fNum4 = num(objArr[2]) - fNum3;
            f2 = fNum5;
            fNum = num(objArr[3]) - fNum5;
            f = 0.0f;
        } else {
            Object obj2 = Reflect.get(obj, "arrowHeight");
            if ((obj2 instanceof Number) && ((Number) obj2).floatValue() > EdgeBlur.EDGE_EXTRA_DP) {
                releaseOne(obj);
                return false;
            }
            float fNum6 = num(objArr[0]);
            fNum = num(objArr[1]);
            float fNum7 = num(objArr[2]);
            float fNum8 = num(objArr[3]);
            float fNum9 = num(objArr[12]);
            fNum2 = num(objArr[13]);
            iMax = Math.max(1, ((Number) objArr[14]).intValue()) * QualityTier.recordDivisor();
            f = fNum9;
            fNum3 = fNum7;
            fNum4 = fNum6;
            f2 = fNum8;
        }
        if (fNum4 < 2.0f || fNum < 2.0f) {
            return false;
        }
        WeakHashMap<Object, State> weakHashMap = CACHE;
        synchronized (weakHashMap) {
            try {
                State state2 = weakHashMap.get(obj);
                if (state2 == null) {
                    Field field = Reflect.field(obj.getClass(), "node");
                    if (field == null) {
                        return false;
                    }
                    RenderNode renderNode = (RenderNode) field.get(obj);
                    if (renderNode == null) {
                        return false;
                    }
                    state = new State(renderNode, field);
                    weakHashMap.put(obj, state);
                } else {
                    state = state2;
                }
                RenderNode renderNode2 = (RenderNode) state.nodeField.get(obj);
                if (renderNode2 != null && renderNode2 != state.node) {
                    state.node = renderNode2;
                    state.valid = false;
                    state.pool = null;
                    state.applied = null;
                }
                RenderNode renderNode3 = state.node;
                float width = renderNode3.getWidth();
                float height = renderNode3.getHeight();
                if (width < 2.0f || height < 2.0f) {
                    state.valid = false;
                    return false;
                }
                float fNum10 = num(objArr[4]);
                float fNum11 = num(objArr[5]);
                float fNum12 = num(objArr[6]);
                float fNum13 = num(objArr[7]);
                int i6 = iMax;
                float fNum14 = num(objArr[9]);
                int iIntValue = ((Number) objArr[11]).intValue();
                float f14 = fNum2;
                float f15 = optics;
                float f16 = strength;
                float f17 = tint;
                float fFringeNow = fringeNow();
                float fLite = QualityTier.lite();
                float fRefraction = QualityTier.refraction();
                float fRim = QualityTier.rim();
                float f18 = f16 * fRefraction;
                int i7 = style;
                i3 = i7;
                if (state.valid && state.gen == i && state.iw == fNum4 && state.ih == fNum && state.ix == fNum3 && state.iy == f2 && state.ir0 == fNum10 && state.ir1 == fNum11 && state.ir2 == fNum12 && state.ir3 == fNum13 && state.iInt == fNum14 && state.iFg == iIntValue && state.iNodeW == width && state.iNodeH == height && state.iOffX == f && state.iOffY == f14) {
                    f3 = f;
                    i2 = i6;
                    if (state.iDs == i2 && state.iOptics == f15 && state.iStrength == f18 && state.iTint == f17 && state.iDisp == fFringeNow && state.iLite == fLite) {
                        i3 = i7;
                        if (state.iStyle == i3) {
                            return true;
                        }
                    }
                    if (!state.valid && state.gen == i && state.iw == fNum4 && state.ih == fNum && state.ir0 == fNum10 && state.ir1 == fNum11 && state.ir2 == fNum12 && state.ir3 == fNum13 && state.iInt == fNum14 && state.iFg == iIntValue && state.iNodeW == width && state.iNodeH == height && state.iDs == i2 && state.iOptics == f15 && state.iStrength == f18 && state.iTint == f17 && state.iDisp == fFringeNow && state.iLite == fLite && state.iStyle == i3) {
                        z = true;
                        z2 = true;
                    } else {
                        z = true;
                        z2 = false;
                    }
                    state.valid = z;
                    state.gen = i;
                    state.iw = fNum4;
                    state.ih = fNum;
                    state.ix = fNum3;
                    state.iy = f2;
                    state.ir0 = fNum10;
                    state.ir1 = fNum11;
                    state.ir2 = fNum12;
                    state.ir3 = fNum13;
                    state.iInt = fNum14;
                    state.iFg = iIntValue;
                    state.iNodeW = width;
                    state.iNodeH = height;
                    state.iOffX = f3;
                    state.iOffY = f14;
                    state.iDs = i2;
                    state.iOptics = f15;
                    float f19 = fNum3;
                    state.iStrength = f18;
                    state.iTint = f17;
                    state.iDisp = fFringeNow;
                    state.iLite = fLite;
                    state.iStyle = i3;
                    i4 = (i2 * i2) + 1;
                    if (z2) {
                        f4 = fLite;
                        if (state.pool != null || state.pool.length != i4) {
                        }
                        i5 = i2;
                        f9 = i5;
                        f10 = ((f19 + (fNum4 / 2.0f)) - f3) / f9;
                        f11 = ((f2 + (fNum / 2.0f)) - f14) / f9;
                        f12 = f3;
                        if (f12 == ((int) f12)) {
                            f13 = f14;
                            z3 = f13 == ((float) ((int) f13));
                            z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                            if (z3) {
                                iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                            } else {
                                iFloorMod = i4 - 1;
                            }
                            renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                            if (renderEffectCreateRuntimeShaderEffect != null || state.poolX[iFloorMod] != f10 || state.poolY[iFloorMod] != f11) {
                                if (shader == null) {
                                    if (shaderBroken) {
                                        return false;
                                    }
                                    try {
                                        shader = new RuntimeShader(SHADER);
                                    } catch (Throwable thp1) {
                                        shaderBroken = true;
                                        Log.w("glass shader does not compile: stock glass is used", thp1);
                                        return false;
                                    }
                                }
                                RuntimeShader runtimeShader = shader;
                                runtimeShader.setFloatUniform("resolution", state.nodeW, state.nodeH);
                                runtimeShader.setFloatUniform("center", f10, f11);
                                runtimeShader.setFloatUniform("halfSize", state.hx, state.hy);
                                runtimeShader.setFloatUniform("radius", state.rad);
                                runtimeShader.setFloatUniform("edgeDist", state.edge);
                                runtimeShader.setFloatUniform("mag", state.mag);
                                runtimeShader.setFloatUniform("band", state.band);
                                runtimeShader.setFloatUniform("vibrance", state.vib);
                                runtimeShader.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                                runtimeShader.setFloatUniform("optics", f15);
                                runtimeShader.setFloatUniform("disp", fFringeNow);
                                runtimeShader.setFloatUniform("lite", f4);
                                runtimeShader.setFloatUniform("tintK", f17);
                                runtimeShader.setFloatUniform("dpx", state.dpx);
                                runtimeShader.setFloatUniform("rimGain", state.rim);
                                runtimeShader.setFloatUniform("lightDir", state.lx, state.ly);
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "img");
                                fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                                if (fDensity >= 0.5f) {
                                    renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                                }
                                state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                                state.poolX[iFloorMod] = f10;
                                state.poolY[iFloorMod] = f11;
                            }
                            if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                                renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                                state.applied = renderEffectCreateRuntimeShaderEffect;
                            }
                            state.owned = true;
                            return true;
                        }
                        f13 = f14;
                        z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                        if (z3) {
                            iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                        } else {
                            iFloorMod = i4 - 1;
                        }
                        renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                        if (renderEffectCreateRuntimeShaderEffect != null) {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader2 = shader;
                            runtimeShader2.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader2.setFloatUniform("center", f10, f11);
                            runtimeShader2.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader2.setFloatUniform("radius", state.rad);
                            runtimeShader2.setFloatUniform("edgeDist", state.edge);
                            runtimeShader2.setFloatUniform("mag", state.mag);
                            runtimeShader2.setFloatUniform("band", state.band);
                            runtimeShader2.setFloatUniform("vibrance", state.vib);
                            runtimeShader2.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader2.setFloatUniform("optics", f15);
                            runtimeShader2.setFloatUniform("disp", fFringeNow);
                            runtimeShader2.setFloatUniform("lite", f4);
                            runtimeShader2.setFloatUniform("tintK", f17);
                            runtimeShader2.setFloatUniform("dpx", state.dpx);
                            runtimeShader2.setFloatUniform("rimGain", state.rim);
                            runtimeShader2.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader2, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        } else {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader3 = shader;
                            runtimeShader3.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader3.setFloatUniform("center", f10, f11);
                            runtimeShader3.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader3.setFloatUniform("radius", state.rad);
                            runtimeShader3.setFloatUniform("edgeDist", state.edge);
                            runtimeShader3.setFloatUniform("mag", state.mag);
                            runtimeShader3.setFloatUniform("band", state.band);
                            runtimeShader3.setFloatUniform("vibrance", state.vib);
                            runtimeShader3.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader3.setFloatUniform("optics", f15);
                            runtimeShader3.setFloatUniform("disp", fFringeNow);
                            runtimeShader3.setFloatUniform("lite", f4);
                            runtimeShader3.setFloatUniform("tintK", f17);
                            runtimeShader3.setFloatUniform("dpx", state.dpx);
                            runtimeShader3.setFloatUniform("rimGain", state.rim);
                            runtimeShader3.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader3, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        }
                        if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                            renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                            state.applied = renderEffectCreateRuntimeShaderEffect;
                        }
                        state.owned = true;
                        return true;
                    }
                    f4 = fLite;
                    float f20 = 1.0f / i2;
                    float fDensity2 = density();
                    fMin = Math.min(Math.min(fNum4, fNum) / 2.0f, Math.max(Math.max(fNum10, fNum11), Math.max(fNum12, fNum13)));
                    if (fMin < 1.0f) {
                        fMin = Math.min(fNum4, fNum) / 2.0f;
                    }
                    if (fNum14 > EdgeBlur.EDGE_EXTRA_DP) {
                        f5 = fNum14 / 0.75f;
                    } else {
                        f5 = 1.0f;
                    }
                    fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(2.5f, f5)) * f16;
                    f6 = ((iIntValue >>> 24) & 255) / 255.0f;
                    state.hx = (fNum4 / 2.0f) * f20;
                    state.hy = (fNum / 2.0f) * f20;
                    state.rad = fMin * f20;
                    fMin2 = Math.min(f15, 1.5f);
                    if (fMin2 > EdgeBlur.EDGE_EXTRA_DP) {
                        fMax *= (0.55f * fMin2) + 1.0f;
                    }
                    state.edge = Math.max(1.0f, Math.min(((fMin2 * 6.0f) + 14.0f) * fDensity2 * f20, state.rad));
                    state.mag = fDensity2 * 20.0f * fMax * f20 * fRefraction;
                    state.band = Math.max(1.0f, fDensity2 * 2.0f * f20);
                    state.dpx = fDensity2 * f20;
                    if (i == 2) {
                        f7 = 0.5f;
                    } else {
                        f7 = 0.8f;
                    }
                    state.rim = f7 * rimK * fRim;
                    state.nodeW = width;
                    state.nodeH = height;
                    if (f6 >= 0.3f) {
                        f8 = 1.0f;
                    } else {
                        f8 = 0.0f;
                    }
                    state.vib = f8 * vibK;
                    state.fr = (((iIntValue >> 16) & 255) / 255.0f) * f6;
                    state.fg_ = (((iIntValue >> 8) & 255) / 255.0f) * f6;
                    state.fb = ((iIntValue & 255) / 255.0f) * f6;
                    state.fa = f6;
                    float[][] fArr = LIGHTS;
                    float[] fArr2 = fArr[Math.max(0, Math.min(fArr.length - 1, lightIdx))];
                    state.lx = fArr2[0];
                    state.ly = fArr2[1];
                    if (state.pool == null && state.pool.length == i4) {
                        renderEffect = null;
                        Arrays.fill(state.pool, (Object) null);
                    } else {
                        renderEffect = null;
                        state.pool = new RenderEffect[i4];
                        state.poolX = new float[i4];
                        state.poolY = new float[i4];
                    }
                    state.applied = renderEffect;
                    i5 = i2;
                    f9 = i5;
                    f10 = ((f19 + (fNum4 / 2.0f)) - f3) / f9;
                    f11 = ((f2 + (fNum / 2.0f)) - f14) / f9;
                    f12 = f3;
                    if (f12 == ((int) f12)) {
                        f13 = f14;
                        if (f13 == ((float) ((int) f13))) {
                        }
                        z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                        if (z3) {
                            iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                        } else {
                            iFloorMod = i4 - 1;
                        }
                        renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                        if (renderEffectCreateRuntimeShaderEffect != null) {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader4 = shader;
                            runtimeShader4.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader4.setFloatUniform("center", f10, f11);
                            runtimeShader4.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader4.setFloatUniform("radius", state.rad);
                            runtimeShader4.setFloatUniform("edgeDist", state.edge);
                            runtimeShader4.setFloatUniform("mag", state.mag);
                            runtimeShader4.setFloatUniform("band", state.band);
                            runtimeShader4.setFloatUniform("vibrance", state.vib);
                            runtimeShader4.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader4.setFloatUniform("optics", f15);
                            runtimeShader4.setFloatUniform("disp", fFringeNow);
                            runtimeShader4.setFloatUniform("lite", f4);
                            runtimeShader4.setFloatUniform("tintK", f17);
                            runtimeShader4.setFloatUniform("dpx", state.dpx);
                            runtimeShader4.setFloatUniform("rimGain", state.rim);
                            runtimeShader4.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader4, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        } else {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader5 = shader;
                            runtimeShader5.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader5.setFloatUniform("center", f10, f11);
                            runtimeShader5.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader5.setFloatUniform("radius", state.rad);
                            runtimeShader5.setFloatUniform("edgeDist", state.edge);
                            runtimeShader5.setFloatUniform("mag", state.mag);
                            runtimeShader5.setFloatUniform("band", state.band);
                            runtimeShader5.setFloatUniform("vibrance", state.vib);
                            runtimeShader5.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader5.setFloatUniform("optics", f15);
                            runtimeShader5.setFloatUniform("disp", fFringeNow);
                            runtimeShader5.setFloatUniform("lite", f4);
                            runtimeShader5.setFloatUniform("tintK", f17);
                            runtimeShader5.setFloatUniform("dpx", state.dpx);
                            runtimeShader5.setFloatUniform("rimGain", state.rim);
                            runtimeShader5.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader5, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        }
                        if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                            renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                            state.applied = renderEffectCreateRuntimeShaderEffect;
                        }
                        state.owned = true;
                        return true;
                    }
                    f13 = f14;
                    z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                    if (z3) {
                        iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                    } else {
                        iFloorMod = i4 - 1;
                    }
                    renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                    if (renderEffectCreateRuntimeShaderEffect != null) {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader6 = shader;
                        runtimeShader6.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader6.setFloatUniform("center", f10, f11);
                        runtimeShader6.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader6.setFloatUniform("radius", state.rad);
                        runtimeShader6.setFloatUniform("edgeDist", state.edge);
                        runtimeShader6.setFloatUniform("mag", state.mag);
                        runtimeShader6.setFloatUniform("band", state.band);
                        runtimeShader6.setFloatUniform("vibrance", state.vib);
                        runtimeShader6.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader6.setFloatUniform("optics", f15);
                        runtimeShader6.setFloatUniform("disp", fFringeNow);
                        runtimeShader6.setFloatUniform("lite", f4);
                        runtimeShader6.setFloatUniform("tintK", f17);
                        runtimeShader6.setFloatUniform("dpx", state.dpx);
                        runtimeShader6.setFloatUniform("rimGain", state.rim);
                        runtimeShader6.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader6, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    } else {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader7 = shader;
                        runtimeShader7.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader7.setFloatUniform("center", f10, f11);
                        runtimeShader7.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader7.setFloatUniform("radius", state.rad);
                        runtimeShader7.setFloatUniform("edgeDist", state.edge);
                        runtimeShader7.setFloatUniform("mag", state.mag);
                        runtimeShader7.setFloatUniform("band", state.band);
                        runtimeShader7.setFloatUniform("vibrance", state.vib);
                        runtimeShader7.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader7.setFloatUniform("optics", f15);
                        runtimeShader7.setFloatUniform("disp", fFringeNow);
                        runtimeShader7.setFloatUniform("lite", f4);
                        runtimeShader7.setFloatUniform("tintK", f17);
                        runtimeShader7.setFloatUniform("dpx", state.dpx);
                        runtimeShader7.setFloatUniform("rimGain", state.rim);
                        runtimeShader7.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader7, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    }
                    if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                        renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                        state.applied = renderEffectCreateRuntimeShaderEffect;
                    }
                    state.owned = true;
                    return true;
                }
                f3 = f;
                i2 = i6;
                i3 = i7;
                if (!state.valid) {
                    z = true;
                    z2 = false;
                } else {
                    z = true;
                    z2 = false;
                }
                state.valid = z;
                state.gen = i;
                state.iw = fNum4;
                state.ih = fNum;
                state.ix = fNum3;
                state.iy = f2;
                state.ir0 = fNum10;
                state.ir1 = fNum11;
                state.ir2 = fNum12;
                state.ir3 = fNum13;
                state.iInt = fNum14;
                state.iFg = iIntValue;
                state.iNodeW = width;
                state.iNodeH = height;
                state.iOffX = f3;
                state.iOffY = f14;
                state.iDs = i2;
                state.iOptics = f15;
                float f110 = fNum3;
                state.iStrength = f18;
                state.iTint = f17;
                state.iDisp = fFringeNow;
                state.iLite = fLite;
                state.iStyle = i3;
                i4 = (i2 * i2) + 1;
                if (z2) {
                    f4 = fLite;
                    if (state.pool != null) {
                    }
                    i5 = i2;
                    f9 = i5;
                    f10 = ((f110 + (fNum4 / 2.0f)) - f3) / f9;
                    f11 = ((f2 + (fNum / 2.0f)) - f14) / f9;
                    f12 = f3;
                    if (f12 == ((int) f12)) {
                        f13 = f14;
                        if (f13 == ((float) ((int) f13))) {
                        }
                        z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                        if (z3) {
                            iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                        } else {
                            iFloorMod = i4 - 1;
                        }
                        renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                        if (renderEffectCreateRuntimeShaderEffect != null) {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader8 = shader;
                            runtimeShader8.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader8.setFloatUniform("center", f10, f11);
                            runtimeShader8.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader8.setFloatUniform("radius", state.rad);
                            runtimeShader8.setFloatUniform("edgeDist", state.edge);
                            runtimeShader8.setFloatUniform("mag", state.mag);
                            runtimeShader8.setFloatUniform("band", state.band);
                            runtimeShader8.setFloatUniform("vibrance", state.vib);
                            runtimeShader8.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader8.setFloatUniform("optics", f15);
                            runtimeShader8.setFloatUniform("disp", fFringeNow);
                            runtimeShader8.setFloatUniform("lite", f4);
                            runtimeShader8.setFloatUniform("tintK", f17);
                            runtimeShader8.setFloatUniform("dpx", state.dpx);
                            runtimeShader8.setFloatUniform("rimGain", state.rim);
                            runtimeShader8.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader8, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        } else {
                            if (shader == null) {
                                if (shaderBroken) {
                                    return false;
                                }
                                shader = new RuntimeShader(SHADER);
                            }
                            RuntimeShader runtimeShader9 = shader;
                            runtimeShader9.setFloatUniform("resolution", state.nodeW, state.nodeH);
                            runtimeShader9.setFloatUniform("center", f10, f11);
                            runtimeShader9.setFloatUniform("halfSize", state.hx, state.hy);
                            runtimeShader9.setFloatUniform("radius", state.rad);
                            runtimeShader9.setFloatUniform("edgeDist", state.edge);
                            runtimeShader9.setFloatUniform("mag", state.mag);
                            runtimeShader9.setFloatUniform("band", state.band);
                            runtimeShader9.setFloatUniform("vibrance", state.vib);
                            runtimeShader9.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                            runtimeShader9.setFloatUniform("optics", f15);
                            runtimeShader9.setFloatUniform("disp", fFringeNow);
                            runtimeShader9.setFloatUniform("lite", f4);
                            runtimeShader9.setFloatUniform("tintK", f17);
                            runtimeShader9.setFloatUniform("dpx", state.dpx);
                            runtimeShader9.setFloatUniform("rimGain", state.rim);
                            runtimeShader9.setFloatUniform("lightDir", state.lx, state.ly);
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader9, "img");
                            fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                            if (fDensity >= 0.5f) {
                                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                            }
                            state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                            state.poolX[iFloorMod] = f10;
                            state.poolY[iFloorMod] = f11;
                        }
                        if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                            renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                            state.applied = renderEffectCreateRuntimeShaderEffect;
                        }
                        state.owned = true;
                        return true;
                    }
                    f13 = f14;
                    z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                    if (z3) {
                        iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                    } else {
                        iFloorMod = i4 - 1;
                    }
                    renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                    if (renderEffectCreateRuntimeShaderEffect != null) {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader10 = shader;
                        runtimeShader10.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader10.setFloatUniform("center", f10, f11);
                        runtimeShader10.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader10.setFloatUniform("radius", state.rad);
                        runtimeShader10.setFloatUniform("edgeDist", state.edge);
                        runtimeShader10.setFloatUniform("mag", state.mag);
                        runtimeShader10.setFloatUniform("band", state.band);
                        runtimeShader10.setFloatUniform("vibrance", state.vib);
                        runtimeShader10.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader10.setFloatUniform("optics", f15);
                        runtimeShader10.setFloatUniform("disp", fFringeNow);
                        runtimeShader10.setFloatUniform("lite", f4);
                        runtimeShader10.setFloatUniform("tintK", f17);
                        runtimeShader10.setFloatUniform("dpx", state.dpx);
                        runtimeShader10.setFloatUniform("rimGain", state.rim);
                        runtimeShader10.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader10, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    } else {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader11 = shader;
                        runtimeShader11.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader11.setFloatUniform("center", f10, f11);
                        runtimeShader11.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader11.setFloatUniform("radius", state.rad);
                        runtimeShader11.setFloatUniform("edgeDist", state.edge);
                        runtimeShader11.setFloatUniform("mag", state.mag);
                        runtimeShader11.setFloatUniform("band", state.band);
                        runtimeShader11.setFloatUniform("vibrance", state.vib);
                        runtimeShader11.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader11.setFloatUniform("optics", f15);
                        runtimeShader11.setFloatUniform("disp", fFringeNow);
                        runtimeShader11.setFloatUniform("lite", f4);
                        runtimeShader11.setFloatUniform("tintK", f17);
                        runtimeShader11.setFloatUniform("dpx", state.dpx);
                        runtimeShader11.setFloatUniform("rimGain", state.rim);
                        runtimeShader11.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader11, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    }
                    if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                        renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                        state.applied = renderEffectCreateRuntimeShaderEffect;
                    }
                    state.owned = true;
                    return true;
                }
                f4 = fLite;
                float f21 = 1.0f / i2;
                float fDensity3 = density();
                fMin = Math.min(Math.min(fNum4, fNum) / 2.0f, Math.max(Math.max(fNum10, fNum11), Math.max(fNum12, fNum13)));
                if (fMin < 1.0f) {
                    fMin = Math.min(fNum4, fNum) / 2.0f;
                }
                if (fNum14 > EdgeBlur.EDGE_EXTRA_DP) {
                    f5 = fNum14 / 0.75f;
                } else {
                    f5 = 1.0f;
                }
                fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(2.5f, f5)) * f16;
                f6 = ((iIntValue >>> 24) & 255) / 255.0f;
                state.hx = (fNum4 / 2.0f) * f21;
                state.hy = (fNum / 2.0f) * f21;
                state.rad = fMin * f21;
                fMin2 = Math.min(f15, 1.5f);
                if (fMin2 > EdgeBlur.EDGE_EXTRA_DP) {
                    fMax *= (0.55f * fMin2) + 1.0f;
                }
                state.edge = Math.max(1.0f, Math.min(((fMin2 * 6.0f) + 14.0f) * fDensity3 * f21, state.rad));
                state.mag = fDensity3 * 20.0f * fMax * f21 * fRefraction;
                state.band = Math.max(1.0f, fDensity3 * 2.0f * f21);
                state.dpx = fDensity3 * f21;
                if (i == 2) {
                    f7 = 0.5f;
                } else {
                    f7 = 0.8f;
                }
                state.rim = f7 * rimK * fRim;
                state.nodeW = width;
                state.nodeH = height;
                if (f6 >= 0.3f) {
                    f8 = 1.0f;
                } else {
                    f8 = 0.0f;
                }
                state.vib = f8 * vibK;
                state.fr = (((iIntValue >> 16) & 255) / 255.0f) * f6;
                state.fg_ = (((iIntValue >> 8) & 255) / 255.0f) * f6;
                state.fb = ((iIntValue & 255) / 255.0f) * f6;
                state.fa = f6;
                float[][] fArr3 = LIGHTS;
                float[] fArr4 = fArr3[Math.max(0, Math.min(fArr3.length - 1, lightIdx))];
                state.lx = fArr4[0];
                state.ly = fArr4[1];
                if (state.pool == null) {
                    renderEffect = null;
                    state.pool = new RenderEffect[i4];
                    state.poolX = new float[i4];
                    state.poolY = new float[i4];
                } else {
                    renderEffect = null;
                    state.pool = new RenderEffect[i4];
                    state.poolX = new float[i4];
                    state.poolY = new float[i4];
                }
                state.applied = renderEffect;
                i5 = i2;
                f9 = i5;
                f10 = ((f110 + (fNum4 / 2.0f)) - f3) / f9;
                f11 = ((f2 + (fNum / 2.0f)) - f14) / f9;
                f12 = f3;
                if (f12 == ((int) f12)) {
                    f13 = f14;
                    if (f13 == ((float) ((int) f13))) {
                    }
                    z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                    if (z3) {
                        iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                    } else {
                        iFloorMod = i4 - 1;
                    }
                    renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                    if (renderEffectCreateRuntimeShaderEffect != null) {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader12 = shader;
                        runtimeShader12.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader12.setFloatUniform("center", f10, f11);
                        runtimeShader12.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader12.setFloatUniform("radius", state.rad);
                        runtimeShader12.setFloatUniform("edgeDist", state.edge);
                        runtimeShader12.setFloatUniform("mag", state.mag);
                        runtimeShader12.setFloatUniform("band", state.band);
                        runtimeShader12.setFloatUniform("vibrance", state.vib);
                        runtimeShader12.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader12.setFloatUniform("optics", f15);
                        runtimeShader12.setFloatUniform("disp", fFringeNow);
                        runtimeShader12.setFloatUniform("lite", f4);
                        runtimeShader12.setFloatUniform("tintK", f17);
                        runtimeShader12.setFloatUniform("dpx", state.dpx);
                        runtimeShader12.setFloatUniform("rimGain", state.rim);
                        runtimeShader12.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader12, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    } else {
                        if (shader == null) {
                            if (shaderBroken) {
                                return false;
                            }
                            shader = new RuntimeShader(SHADER);
                        }
                        RuntimeShader runtimeShader13 = shader;
                        runtimeShader13.setFloatUniform("resolution", state.nodeW, state.nodeH);
                        runtimeShader13.setFloatUniform("center", f10, f11);
                        runtimeShader13.setFloatUniform("halfSize", state.hx, state.hy);
                        runtimeShader13.setFloatUniform("radius", state.rad);
                        runtimeShader13.setFloatUniform("edgeDist", state.edge);
                        runtimeShader13.setFloatUniform("mag", state.mag);
                        runtimeShader13.setFloatUniform("band", state.band);
                        runtimeShader13.setFloatUniform("vibrance", state.vib);
                        runtimeShader13.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                        runtimeShader13.setFloatUniform("optics", f15);
                        runtimeShader13.setFloatUniform("disp", fFringeNow);
                        runtimeShader13.setFloatUniform("lite", f4);
                        runtimeShader13.setFloatUniform("tintK", f17);
                        runtimeShader13.setFloatUniform("dpx", state.dpx);
                        runtimeShader13.setFloatUniform("rimGain", state.rim);
                        runtimeShader13.setFloatUniform("lightDir", state.lx, state.ly);
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader13, "img");
                        fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                        if (fDensity >= 0.5f) {
                            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                        }
                        state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                        state.poolX[iFloorMod] = f10;
                        state.poolY[iFloorMod] = f11;
                    }
                    if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                        renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                        state.applied = renderEffectCreateRuntimeShaderEffect;
                    }
                    state.owned = true;
                    return true;
                }
                f13 = f14;
                z3 = f12 == ((float) ((int) f12)) && f13 == ((float) ((int) f13));
                if (z3) {
                    iFloorMod = (Math.floorMod((int) (-f13), i5) * i5) + Math.floorMod((int) (-f12), i5);
                } else {
                    iFloorMod = i4 - 1;
                }
                renderEffectCreateRuntimeShaderEffect = state.pool[iFloorMod];
                if (renderEffectCreateRuntimeShaderEffect != null) {
                    if (shader == null) {
                        if (shaderBroken) {
                            return false;
                        }
                        shader = new RuntimeShader(SHADER);
                    }
                    RuntimeShader runtimeShader14 = shader;
                    runtimeShader14.setFloatUniform("resolution", state.nodeW, state.nodeH);
                    runtimeShader14.setFloatUniform("center", f10, f11);
                    runtimeShader14.setFloatUniform("halfSize", state.hx, state.hy);
                    runtimeShader14.setFloatUniform("radius", state.rad);
                    runtimeShader14.setFloatUniform("edgeDist", state.edge);
                    runtimeShader14.setFloatUniform("mag", state.mag);
                    runtimeShader14.setFloatUniform("band", state.band);
                    runtimeShader14.setFloatUniform("vibrance", state.vib);
                    runtimeShader14.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                    runtimeShader14.setFloatUniform("optics", f15);
                    runtimeShader14.setFloatUniform("disp", fFringeNow);
                    runtimeShader14.setFloatUniform("lite", f4);
                    runtimeShader14.setFloatUniform("tintK", f17);
                    runtimeShader14.setFloatUniform("dpx", state.dpx);
                    runtimeShader14.setFloatUniform("rimGain", state.rim);
                    runtimeShader14.setFloatUniform("lightDir", state.lx, state.ly);
                    renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader14, "img");
                    fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                    if (fDensity >= 0.5f) {
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                    }
                    state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                    state.poolX[iFloorMod] = f10;
                    state.poolY[iFloorMod] = f11;
                } else {
                    if (shader == null) {
                        if (shaderBroken) {
                            return false;
                        }
                        shader = new RuntimeShader(SHADER);
                    }
                    RuntimeShader runtimeShader15 = shader;
                    runtimeShader15.setFloatUniform("resolution", state.nodeW, state.nodeH);
                    runtimeShader15.setFloatUniform("center", f10, f11);
                    runtimeShader15.setFloatUniform("halfSize", state.hx, state.hy);
                    runtimeShader15.setFloatUniform("radius", state.rad);
                    runtimeShader15.setFloatUniform("edgeDist", state.edge);
                    runtimeShader15.setFloatUniform("mag", state.mag);
                    runtimeShader15.setFloatUniform("band", state.band);
                    runtimeShader15.setFloatUniform("vibrance", state.vib);
                    runtimeShader15.setFloatUniform("fg", state.fr, state.fg_, state.fb, state.fa);
                    runtimeShader15.setFloatUniform("optics", f15);
                    runtimeShader15.setFloatUniform("disp", fFringeNow);
                    runtimeShader15.setFloatUniform("lite", f4);
                    runtimeShader15.setFloatUniform("tintK", f17);
                    runtimeShader15.setFloatUniform("dpx", state.dpx);
                    runtimeShader15.setFloatUniform("rimGain", state.rim);
                    runtimeShader15.setFloatUniform("lightDir", state.lx, state.ly);
                    renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader15, "img");
                    fDensity = (((blurK * 20.0f) * density()) / f9) * QualityTier.blur();
                    if (fDensity >= 0.5f) {
                        renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fDensity, fDensity, Shader.TileMode.CLAMP));
                    }
                    state.pool[iFloorMod] = renderEffectCreateRuntimeShaderEffect;
                    state.poolX[iFloorMod] = f10;
                    state.poolY[iFloorMod] = f11;
                }
                if (state.applied != renderEffectCreateRuntimeShaderEffect) {
                    renderNode3.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
                    state.applied = renderEffectCreateRuntimeShaderEffect;
                }
                state.owned = true;
                return true;
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    static float blurPx(float f, float f2) {
        return (f + (blurK * 20.0f)) * f2;
    }

    private static float density() {
        long jNanoTime = System.nanoTime();
        if (density <= EdgeBlur.EDGE_EXTRA_DP || jNanoTime - densityAt > 5000000000L) {
            try {
                if (densityField == null) {
                    densityField = Reflect.field(Reflect.cls(HeaderLayout.AU_NAME), "density");
                }
                Field field = densityField;
                if (field != null) {
                    density = field.getFloat(null);
                }
            } catch (Throwable thp2) {
                Log.w("density", thp2);
            }
            if (density <= EdgeBlur.EDGE_EXTRA_DP) {
                density = 3.0f;
            }
            densityAt = jNanoTime;
        }
        return density;
    }

    static void drive(RuntimeShader runtimeShader, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int i, float f9) {
        drive(runtimeShader, f, f2, f3, f4, f5, f6, f7, f8, i, f9, 1.0f);
    }

    static void drive(RuntimeShader runtimeShader, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int i, float f9, float f10) {
        float f11 = optics;
        float fMin = Math.min(f11, 1.5f);
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(2.5f, strength));
        if (fMin > EdgeBlur.EDGE_EXTRA_DP) {
            fMax *= (0.55f * fMin) + 1.0f;
        }
        float f12 = ((i >>> 24) & 255) / 255.0f;
        float fMin2 = Math.min(f5 * 2.0f, f6 * 2.0f);
        float fMax2 = Math.max(1.0f, Math.min(Math.min(((fMin * 6.0f) + 14.0f) * f8, f7), 0.34f * fMin2));
        float fMin3 = Math.min(20.0f * f8 * fMax, fMin2 * 0.18f) * QualityTier.refraction() * Math.max(EdgeBlur.EDGE_EXTRA_DP, f10);
        float[] fArrLightNow = lightNow();
        runtimeShader.setFloatUniform("resolution", f, f2);
        runtimeShader.setFloatUniform("center", f3, f4);
        runtimeShader.setFloatUniform("halfSize", f5, f6);
        runtimeShader.setFloatUniform("radius", f7);
        runtimeShader.setFloatUniform("edgeDist", fMax2);
        runtimeShader.setFloatUniform("mag", fMin3);
        runtimeShader.setFloatUniform("band", Math.max(1.0f, f8 * 2.0f));
        runtimeShader.setFloatUniform("vibrance", (f12 >= 0.3f ? 1.0f : EdgeBlur.EDGE_EXTRA_DP) * vibK);
        runtimeShader.setFloatUniform("fg", (((i >> 16) & 255) / 255.0f) * f12, (((i >> 8) & 255) / 255.0f) * f12, ((i & 255) / 255.0f) * f12, f12);
        runtimeShader.setFloatUniform("optics", f11);
        runtimeShader.setFloatUniform("disp", fringeNow());
        runtimeShader.setFloatUniform("lite", QualityTier.lite());
        runtimeShader.setFloatUniform("tintK", tint);
        runtimeShader.setFloatUniform("dpx", f8);
        runtimeShader.setFloatUniform("rimGain", rimK * f9 * QualityTier.rim());
        runtimeShader.setFloatUniform("lightDir", fArrLightNow[0], fArrLightNow[1]);
    }

    static float fringeNow() {
        if (fringe == 1) {
            return 1.0f;
        }
        return fringe == 2 ? EdgeBlur.EDGE_EXTRA_DP : QualityTier.dispersion();
    }

    public static int install() {
        return Hooks.all(CLASS, "update", new XC_MethodHook() { // from class: com.itsrin.iosexp.graphics.LiquidGlass.1
            public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    if (!LiquidGlass.enabled) {
                        LiquidGlass.releaseOne(methodHookParam.thisObject);
                    } else if (LiquidGlass.apply(methodHookParam.thisObject, methodHookParam.args)) {
                        methodHookParam.setResult((Object) null);
                    }
                } catch (Throwable thp3) {
                    Log.w("liquid apply", thp3);
                }
            }
        });
    }

    static float[] lightNow() {
        float[][] fArr = LIGHTS;
        return fArr[Math.max(0, Math.min(fArr.length - 1, lightIdx))];
    }

    private static float num(Object obj) {
        return ((Number) obj).floatValue();
    }

    public static void release() {
        WeakHashMap<Object, State> weakHashMap = CACHE;
        synchronized (weakHashMap) {
            try {
                for (Map.Entry<Object, State> entry : weakHashMap.entrySet()) {
                    if (entry.getKey() != null) {
                        restoreStock(entry.getKey(), entry.getValue());
                    }
                }
                CACHE.clear();
            } catch (Throwable thp4) {
                throw thp4;
            }
        }
        shader = null;
        shaderBroken = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void releaseOne(Object obj) {
        State state;
        WeakHashMap<Object, State> weakHashMap = CACHE;
        synchronized (weakHashMap) {
            try {
                state = weakHashMap.get(obj);
            } catch (Throwable thp5) {
                throw thp5;
            }
        }
        if (state == null || !state.owned) {
            return;
        }
        restoreStock(obj, state);
    }

    private static void restoreStock(Object obj, State state) {
        try {
            Reflect.set(obj, "width", Float.valueOf(-1.0f));
            Reflect.set(obj, "resolutionX", Float.valueOf(-1.0f));
            Reflect.set(obj, "effect", null);
        } catch (Throwable thp6) {
            Log.w("glass restore", thp6);
        }
        state.owned = false;
        state.valid = false;
        state.pool = null;
        state.applied = null;
    }

    public static void resync() {
        WeakHashMap<Object, State> weakHashMap = CACHE;
        synchronized (weakHashMap) {
            try {
                for (State state : weakHashMap.values()) {
                    state.valid = false;
                    state.pool = null;
                    state.applied = null;
                }
            } catch (Throwable thp7) {
                throw thp7;
            }
        }
    }
}
