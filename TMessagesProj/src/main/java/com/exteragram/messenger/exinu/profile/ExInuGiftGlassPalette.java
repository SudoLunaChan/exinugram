/*
 * ExInuGram, 2026-12-27. Collectible glass colors. GPL-3.0-or-later.
 * See ADDITIONAL_TERMS.md for the upstream terms.
 */
package com.exteragram.messenger.exinu.profile;

/** One palette per gift. Telegram sends 24-bit RGB. Zero is a valid black. */
final class ExInuGiftGlassPalette {
    final int center;
    private final int edge;
    private final boolean blackGlass;
    final int tint;
    final float dark;

    ExInuGiftGlassPalette(int centerRgb, int edgeRgb) {
        this(centerRgb, edgeRgb, null);
    }

    ExInuGiftGlassPalette(int centerRgb, int edgeRgb, String backdropName) {
        center = 0xff000000 | centerRgb;
        edge = 0xff000000 | edgeRgb;
        // The two black swatches from Telegram's QrShare/Backdrops.java.
        // An emoji status may only have RGB values. Never infer black from
        // low brightness alone, since many colored gifts have dark edges.
        blackGlass = "Black".equalsIgnoreCase(backdropName)
                || "Onyx Black".equalsIgnoreCase(backdropName)
                || (center == 0xff363738 && edge == 0xff0e0f0f)
                || (center == 0xff464a4d && edge == 0xff282c2e)
                || (center == 0xff000000 && edge == 0xff000000);
        int peak = peak(center);
        int minimum = Math.min(center >> 16 & 255, Math.min(center >> 8 & 255, center & 255));
        // Preserve the existing vivid treatment for saturated, bright gifts.
        float cover = .66f * peak + .34f * peak(edge);
        dark = 1f - smooth(cover, 82f, 156f);
        float vivid = smooth(peak - minimum, 16f, 48f) * (1f - dark);
        tint = vivid == 0f ? center : mix(center, vividColor(center, peak, minimum), vivid);
    }

    boolean isBlack() { return blackGlass; }

    boolean matches(ExInuGiftGlassPalette other) {
        return other != null && center == other.center && edge == other.edge
                && blackGlass == other.blackGlass;
    }

    /** Stops at 0, .38, .65, .86 and 1. */
    int[] gradient() {
        if (blackGlass) {
            // Transmit the underlying photo. A neutral graphite edge gently
            // brightens the perimeter on the dark profile background.
            return new int[]{
                alpha(center, .10f),
                alpha(mix(center, edge, .23f), .14f),
                alpha(mix(center, edge, .42f), .23f),
                alpha(0xff4b4e50, .36f),
                alpha(0xff5b5e60, .48f)
            };
        }
        int rim = mix(tint, edge, dark);
        return new int[]{
            alpha(tint, .095f + .735f * dark),
            alpha(mix(tint, rim, .27f), .176f + .684f * dark),
            alpha(mix(tint, rim, .55f), .49f + .44f * dark),
            alpha(mix(tint, rim, .82f), .785f + .195f * dark),
            alpha(rim, .925f + .075f * dark)
        };
    }

    float highlight() { return blackGlass ? .60f : 1f - .72f * dark; }
    float outline() { return 1f - .44f * dark; }

    private static int peak(int rgb) {
        return Math.max(rgb >> 16 & 255, Math.max(rgb >> 8 & 255, rgb & 255));
    }

    private static float smooth(float value, float low, float high) {
        float t = Math.max(0f, Math.min(1f, (value - low) / (high - low)));
        return t * t * (3f - 2f * t);
    }

    // Scale saturation about the maximum channel, retaining the hue.
    private static int vividColor(int color, int high, int low) {
        float chroma = high - low;
        if (chroma == 0f) return color;
        float saturation = Math.min(.92f, 1.15f * chroma / high);
        float value = Math.max(high, .91f * 255f);
        int out = 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int channel = (color >>> shift) & 255;
            out |= Math.round(value * (1f - (high - channel) * saturation / chroma)) << shift;
        }
        return out;
    }

    private static int alpha(int rgb, float opacity) {
        return (rgb & 0xffffff) | (Math.round(255f * opacity) << 24);
    }

    private static int mix(int start, int end, float t) {
        if (t <= 0f) return start;
        if (t >= 1f) return end;
        int color = 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (start >>> shift) & 255;
            int b = (end >>> shift) & 255;
            color |= Math.round(a + (b - a) * t) << shift;
        }
        return color;
    }
}
