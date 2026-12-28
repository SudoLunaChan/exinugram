/*
 * ExInuGram, 2026-12-27. GPU refraction for the profile renderer.
 * Adapted from Cherrygram for Android (Copyright github.com/arsLan4k1390, 2022-2026),
 * GPL-3.0-or-later. See ADDITIONAL_TERMS.md for the upstream terms.
 */
package com.exteragram.messenger.exinu.profile;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.os.Build;

/** Each lens replays a cropped part of a shared display list. No readback. */
final class ExInuGiftLens {
    private static final int REST = 304, HELD = 704;
    private Object tile;
    private int size;
    private boolean simplified;
    private Optics optics;

    // Both stages evaluate the same tapered, moving contour. The GPU reads a
    // padded copy of the header. One local radius occupies 18% of that texture.
    private static final class Optics {
        static final String PROGRAM =
                "uniform float4 motion;\n" +
                "float3 contour(float2 v) {\n" +
                "    float amount = length(motion.zw);\n" +
                "    float2 drag = amount > .0001 ? motion.zw / amount : float2(1,0);\n" +
                "    float2 side = float2(-drag.y,drag.x);\n" +
                "    float a = (dot(v,drag)-.45*amount)/(1.0+.7*amount);\n" +
                "    float2 q = drag*(a-.12*amount*a*a) + side*dot(v,side)*(1.0+.3*amount);\n" +
                "    float angle = atan(q.y,q.x+.000001);\n" +
                "    float t = motion.x;\n" +
                "    float edge = 1.0 + motion.y*(.05*sin(2.0*angle+.9*t)\n" +
                "               + .032*sin(3.0*angle-1.3*t+1.0)+.008*sin(4.0*angle+1.7*t+2.0));\n" +
                "    return float3(q,edge);\n" +
                "}\n" +
                "\n" +
                "uniform shader surface;\n" +
                "uniform float widthPx;\n" +
                "half4 main(float2 p) {\n" +
                "    float2 mid = float2(.5*widthPx);\n" +
                "    float r = .18*widthPx;\n" +
                "    float2 xy = (p-mid)/r;\n" +
                "    if (dot(xy,xy)>3.8) return half4(0);\n" +
                "    float3 u = contour(xy);\n" +
                "    float rho = min(1.0,length(u.xy)/u.z);\n" +
                "    float t = motion.x/.9;\n" +
                "    float2 wave = float2(sin(u.y*2.6+.9*t),cos(u.x*2.3-.8*t));\n" +
                "    float sq = rho*rho;\n" +
                "    float2 shift = u.xy*(.70*(sq-1.0)+1.47*sq*sq) + (.006+.014*rho)*wave;\n" +
                "    return surface.eval(clamp(p+r*shift,float2(.5),float2(widthPx-.5)));\n" +
                "}\n";
        static final String HAZE =
                "uniform float4 motion;\n" +
                "float3 contour(float2 v) {\n" +
                "    float amount = length(motion.zw);\n" +
                "    float2 drag = amount > .0001 ? motion.zw / amount : float2(1,0);\n" +
                "    float2 side = float2(-drag.y,drag.x);\n" +
                "    float a = (dot(v,drag)-.45*amount)/(1.0+.7*amount);\n" +
                "    float2 q = drag*(a-.12*amount*a*a) + side*dot(v,side)*(1.0+.3*amount);\n" +
                "    float angle = atan(q.y,q.x+.000001);\n" +
                "    float t = motion.x;\n" +
                "    float edge = 1.0 + motion.y*(.05*sin(2.0*angle+.9*t)\n" +
                "               + .032*sin(3.0*angle-1.3*t+1.0)+.008*sin(4.0*angle+1.7*t+2.0));\n" +
                "    return float3(q,edge);\n" +
                "}\n" +
                "\n" +
                "uniform float4 ink;\n" +
                "uniform float4 lens;\n" +
                "float rand2(float2 cell) {\n" +
                "    float3 n = fract(cell.xyx * float3(.1031,.1030,.0973));\n" +
                "    n += dot(n,n.yzx + 33.33);\n" +
                "    return fract((n.x+n.y)*n.z);\n" +
                "}\n" +
                "float grain(float2 p) {\n" +
                "    float2 i=floor(p), f=fract(p);\n" +
                "    f *= f*(3.0-2.0*f);\n" +
                "    return mix(mix(rand2(i),rand2(i+float2(1,0)),f.x),\n" +
                "               mix(rand2(i+float2(0,1)),rand2(i+float2(1,1)),f.x),f.y);\n" +
                "}\n" +
                "float haze(float2 v) {\n" +
                "    float sum=0.0, a=.5;\n" +
                "    for (int i=0;i<3;i++) {\n" +
                "        sum += grain(v)*a;\n" +
                "        v = float2(1.6*v.x-1.2*v.y,1.2*v.x+1.6*v.y)+float2(1.7,9.2);\n" +
                "        a*=.5;\n" +
                "    }\n" +
                "    return sum;\n" +
                "}\n" +
                "float band(float t,float lo,float peak,float hi) {\n" +
                "    return smoothstep(lo,peak,t)*(1.0-smoothstep(peak,hi,t));\n" +
                "}\n" +
                "half4 main(float2 p) {\n" +
                "    float3 u=contour(p);\n" +
                "    float2 q=u.xy;\n" +
                "    float r=lens.x*u.z, rho=min(1.0,length(q)/u.z);\n" +
                "    float edge=(1.0-rho)*r;\n" +
                "    float hold=lens.y, dim=lens.z, pulse=lens.w;\n" +
                "    float time=.35*motion.x;\n" +
                "    float2 curl=float2(haze(1.7*q+float2(0,time)),haze(1.7*q+float2(5.2,-time)));\n" +
                "    float cloud=smoothstep(.35,.8,haze(2.2*q+curl*1.5-time*.6));\n" +
                "    float a=min(1.0,.75*pow(smoothstep(.3,1.0,rho),1.6) + (.3+.45*rho)*cloud);\n" +
                "    a=min(.95,.9*a*(1.0+hold))*(1.0-.46*ink.w);\n" +
                "    float3 dye=mix(ink.rgb,float3(1),(.18-.12*ink.w)*curl.y);\n" +
                "    float2 dir=normalize(q+float2(0,-.0001));\n" +
                "    float lit=clamp(.5+dot(dir,float2(-.276,-.417)),0.0,1.0);\n" +
                "    lit*=lit;\n" +
                "    float w=mix(clamp(lens.x*.06,1.3,2.2),2.0,hold);\n" +
                "    float e=edge/w;\n" +
                "    float rim=band(e,0.0,.5,1.5)*(.06+.2*lit)*(1.0-.35*hold);\n" +
                "    float glint=band(e,.7,1.3,3.0)*lit*lit*.1*(1.0-.6*hold);\n" +
                "    float2 h=q*lens.x+float2(.42,.55)*r;\n" +
                "    h=float2(dot(h,float2(.8,.6))/1.5,dot(h,float2(-.6,.8)));\n" +
                "    h/=clamp(r*.1,1.8,5.0-1.5*hold);\n" +
                "    float2 b=(q*lens.x-float2(.42,.52)*r)/clamp(.22*r,3.0,10.0);\n" +
                "    float shine=rim+glint+exp(-dot(h,h))*(.22-.08*hold)+exp(-dot(b,b))*.05\n" +
                "                + .06*exp(-edge/5.0)*(1.0-.5*hold);\n" +
                "    float shadow=.1*rho*rho*max(0.0,dot(dir,float2(.45,.89)))\n" +
                "                + .05*band(e,.5,1.0,2.7)*(1.0-.6*lit);\n" +
                "    float3 light=ink.rgb*pulse*(.11+.18*exp(-2.5*rho*rho))*(1.0-ink.w);\n" +
                "    float3 color=(dye*a*(1.0-shadow)+shine+light)*(1.0-dim);\n" +
                "    float alpha=max(max(color.r,max(color.g,color.b)),1.0-(1.0-a)*(1.0-shadow)*(1.0-dim));\n" +
                "    return half4(min(color,float3(1)),min(1.0,alpha));\n" +
                "}\n";
        private final RuntimeShader refraction = new RuntimeShader(PROGRAM);
        private final RuntimeShader haze = new RuntimeShader(HAZE);
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private void prepare(ExInuGiftBubble bubble) {
            final float px = (float)Math.cos(bubble.stretchAngle)*bubble.stretch;
            final float py = (float)Math.sin(bubble.stretchAngle)*bubble.stretch;
            refraction.setFloatUniform("motion",bubble.flow,bubble.wobble,px,py);
            haze.setFloatUniform("motion",bubble.flow,bubble.wobble,px,py);
        }
        private void paint(Canvas c, ExInuGiftBubble b, ExInuGiftGlassPalette palette, float radius, float alpha) {
            int rgb = palette.center;
            haze.setFloatUniform("ink", (rgb >> 16 & 255)/255f, (rgb >> 8 & 255)/255f,
                    (rgb & 255)/255f, palette.isBlack() ? 1f : 0f);
            haze.setFloatUniform("lens", radius, b.focus, .08f * Math.min(1f,Math.max(0,-b.orbitZ/100f)), b.glow);
            paint.setShader(haze);
            paint.setAlpha(Math.round(255*alpha));
            c.drawRect(-2f,-2f,2f,2f,paint);
        }
    }

    // Used only on older releases where the two programmable stages are unavailable.
    static void warp(Canvas canvas, float angle, float ratio) {
        canvas.rotate(angle);
        canvas.scale(ratio, 1f / ratio);
        canvas.rotate(-angle);
    }

    boolean draw(Canvas canvas, Path silhouette, Object source, float cx, float cy,
                 float radius, float alpha, ExInuGiftBubble bubble, ExInuGiftGlassPalette palette, float density) {
        if (!canvas.isHardwareAccelerated() || radius <= .01f || alpha <= 0f) return false;
        if (Build.VERSION.SDK_INT >= 33 && !simplified) {
            final int save = canvas.save();
            try {
                if (optics == null) optics = new Optics();
                optics.prepare(bubble);
                canvas.clipPath(silhouette);
                if (source != null) {
                    final int requested = bubble.focus > .12f ? HELD : REST;
                    final RenderNode tileNode = tile instanceof RenderNode ? (RenderNode) tile : new RenderNode("Profile gift");
                    tile = tileNode;
                    if (size != requested) {
                        size = requested;
                        tileNode.setPosition(0,0,size,size);
                        optics.refraction.setFloatUniform("widthPx",(float)size);
                    }
                    tileNode.setRenderEffect(RenderEffect.createRuntimeShaderEffect(optics.refraction,"surface"));
                    final float unit = size * .18f;
                    final RecordingCanvas sample = tileNode.beginRecording();
                    try {
                        sample.translate(.5f*size,.5f*size);
                        sample.scale(unit/radius,unit/radius);
                        sample.translate(-cx,-cy);
                        if (source instanceof RenderNode) sample.drawRenderNode((RenderNode) source);
                    } finally {
                        tileNode.endRecording();
                    }
                    tileNode.setAlpha(Math.min(1f,alpha));
                    canvas.save();
                    canvas.scale(1f/unit,1f/unit);
                    canvas.translate(-.5f*size,-.5f*size);
                    canvas.drawRenderNode(tileNode);
                    canvas.restore();
                }
                optics.paint(canvas,bubble,palette,radius/density,alpha);
                return true;
            } catch (RuntimeException unsupported) {
                simplified = true;
                clear();
            } finally {
                canvas.restoreToCount(save);
            }
        }
        if (Build.VERSION.SDK_INT >= 29 && source != null) {
            int save = canvas.save();
            canvas.clipPath(silhouette);
            if (alpha < .995f) canvas.saveLayerAlpha(-2,-2,2,2,Math.round(255*alpha));
            float k=(1.35f+.15f*bubble.focus)/radius;
            canvas.scale(k,k);
            canvas.translate(-cx,-cy);
            if (source instanceof RenderNode) canvas.drawRenderNode((RenderNode) source);
            canvas.restoreToCount(save);
        }
        return false;
    }

    void clear() {
        if (Build.VERSION.SDK_INT >= 29 && tile instanceof RenderNode) {
            ((RenderNode) tile).discardDisplayList();
        }
        optics = null;
        size = 0;
        tile = null;
    }
}
