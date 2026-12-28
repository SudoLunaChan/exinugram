/*
 * ExInuGram, 2026-12-27. Profile material calibration, GPL-3.0-or-later.
 */
package com.exteragram.messenger.exinu.glass;

/** Small, platform-independent functions also used by the color regression tests. */
public final class ExInuProfileGlassTone {
    private ExInuProfileGlassTone() {}

    private static float unit(float n) {
        return Math.max(0f, Math.min(1f, n));
    }

    // Measurements are relative to the phone viewport. Limit the range
    // on small screens and in wide split-window or tablet configurations.
    public static int avatarDp(float widthDp) {
        return Math.round(Math.max(104f, Math.min(136f, .31f * widthDp)));
    }

    public static int actionDp(float widthDp) {
        return Math.round(Math.max(48f, Math.min(60f, .136f * widthDp)));
    }

    public static int musicDp(float widthDp) {
        return Math.round(Math.max(24f, Math.min(28f, .063f * widthDp)));
    }

    public static float circle(float widthPx, float heightPx, float density, float cellWidth) {
        float target = actionDp(widthPx / density) * density;
        return Math.min(Math.min(cellWidth, target), heightPx * target / (target + 18f * density));
    }

    // Music changes the lighting behind the gifts, never the peer palette.
    // A neutral background keeps its luminance. On a bright chromatic cover,
    // allow a gentle vignette localized to the part behind the orbit.
    public static float ambientShade(int color1, int color2, float presence) {
        final float chroma = Math.max(chroma(color1), chroma(color2));
        final float t = unit((chroma - 18f) / 102f);
        return unit(presence) * 0.32f * t * t * (3f - 2f * t);
    }

    private static int chroma(int color) {
        int r = (color >>> 16) & 255, g = (color >>> 8) & 255, b = color & 255;
        return Math.max(Math.max(r, g), b) - Math.min(Math.min(r, g), b);
    }

    // Approximate the neutral transmission without a backdrop sampler. Fade
    // to a translucent dark photo scrim while retaining the live avatar below.
    public static int tint(boolean whiteContent, float expansion) {
        final float header = lensStrength(expansion);
        final float mist = whiteContent ? 26f : 64f;
        final float white = header * mist;
        final float opacity = white + (1f - header) * 53f;
        final int rgb = Math.round(255f * white / opacity);
        return (Math.round(opacity) << 24) | (rgb * 0x010101);
    }

    public static float lensStrength(float expansion) {
        float t = unit(1f - expansion);
        return t*t*(3f - 2f*t);
    }
}
