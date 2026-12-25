package com.exteragram.messenger.exinu.iosexp;

/** Exact values for the four iOS Experience glass presets (0 = Custom). */
public final class GlassPresets {
    public static final int CUSTOM = 0;
    public static final int IOS = 1;
    public static final int CLEAR = 2;
    public static final int FROSTED = 3;
    public static final int VIVID = 4;

    private GlassPresets() {
    }

    /** Returns {refract, optics, tint, blur, vibrance, rim, light, fringe, glare}. */
    public static int[] valuesOf(int preset) {
        switch (preset) {
            case IOS:
                return new int[]{100, 100, 30, 0, 100, 100, 0, 0, 0};
            case CLEAR:
                return new int[]{120, 100, 10, 0, 100, 100, 0, 0, 0};
            case FROSTED:
                return new int[]{70, 60, 70, 40, 80, 70, 0, 2, 0};
            case VIVID:
                return new int[]{140, 140, 20, 0, 150, 140, 0, 1, 3};
            case CUSTOM:
            default:
                return new int[]{
                        IosExpSettings.getGlassRefract(),
                        IosExpSettings.getGlassOptics(),
                        IosExpSettings.getGlassTint(),
                        IosExpSettings.getGlassBlur(),
                        IosExpSettings.getGlassVibrance(),
                        IosExpSettings.getGlassRim(),
                        IosExpSettings.getGlassLight(),
                        IosExpSettings.getGlassFringe(),
                        IosExpSettings.getGlareV4()
                };
        }
    }

    public static void apply(int preset) {
        int clamped = Math.max(CUSTOM, Math.min(VIVID, preset));
        if (clamped == CUSTOM) {
            return;
        }
        int[] v = valuesOf(clamped);
        // Write the whole preset before touching glass_preset so the UI never
        // observes a half-applied state as "Custom" while the preset is loading.
        IosExpSettings.setGlassRefractRaw(v[0]);
        IosExpSettings.setGlassOpticsRaw(v[1]);
        IosExpSettings.setGlassTintRaw(v[2]);
        IosExpSettings.setGlassBlurRaw(v[3]);
        IosExpSettings.setGlassVibranceRaw(v[4]);
        IosExpSettings.setGlassRimRaw(v[5]);
        IosExpSettings.setGlassLightRaw(v[6]);
        IosExpSettings.setGlassFringeRaw(v[7]);
        IosExpSettings.setGlareRaw(v[8]);
        IosExpSettings.setGlassPresetRaw(clamped);
    }
}
