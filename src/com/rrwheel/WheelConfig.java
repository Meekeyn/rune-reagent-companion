package com.rrwheel;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Two numbers: the size of the whole wheel, and how wide the powder band is. */
public final class WheelConfig {
    public static final int SCALE_MIN = 50, SCALE_MAX = 200, RING_MIN = 0, RING_MAX = 60;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue SCALE;
    public static final ModConfigSpec.IntValue RING;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SCALE = builder.comment("Size of the whole radial menu, in percent")
                .defineInRange("scalePercent", 100, SCALE_MIN, SCALE_MAX);
        RING = builder.comment("Extra width of the powder band, in GUI pixels")
                .defineInRange("ringOffset", 0, RING_MIN, RING_MAX);
        SPEC = builder.build();
    }

    public static float scale() {
        return SCALE.get() / 100f;
    }

    public static int ring() {
        return RING.get();
    }

    /** The scale actually used: never so large that the wheel leaves the screen. */
    public static float fittedScale(int width, int height) {
        float base = Math.max(0.5f, Math.min(1f, (height - 43) / 190f));
        float fit = (Math.min(width, height) / 2f - 2) / ((82 + ring()) * base);
        return Math.min(scale(), fit);
    }

    /** Vertical centre of the wheel, moved only as far as needed to keep it on screen. */
    public static float centreY(float original, int width, int height) {
        float base = Math.max(0.5f, Math.min(1f, (height - 43) / 190f));
        float radius = (82 + ring()) * base * fittedScale(width, height);
        return Math.max(radius + 2, Math.min(original, height - radius - 2));
    }
}
