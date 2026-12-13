package com.mervyn.skyborne;

import net.neoforged.neoforge.common.ModConfigSpec;

public class SkyborneConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue WINGSPAN = B.comment("0 keeps the wingspan each style ships with")
            .defineInRange("wingspanBlocks", 0.0, 0.0, 12.0);
    public static final ModConfigSpec.BooleanValue TRAILS = B.define("enableWingTrails", true);
    public static final ModConfigSpec.DoubleValue TRAIL_DENSITY = B.defineInRange("trailDensity", 1.0, 0.0, 4.0);
    public static final ModConfigSpec.BooleanValue GLOW = B.define("enableEmissiveGlow", true);
    public static final ModConfigSpec.DoubleValue GLOW_INTENSITY = B.defineInRange("glowIntensity", 1.0, 0.0, 2.0);
    public static final ModConfigSpec.BooleanValue IRIS_ADDITIVE = B.define("irisAdditiveEmissive", true);
    public static final ModConfigSpec.BooleanValue CAMERA_TILT = B.define("enableCameraTilt", true);

    public static final ModConfigSpec SPEC = B.build();
}
