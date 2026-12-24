package com.mervyn.skybornewings;

import net.neoforged.neoforge.common.ModConfigSpec;

public class SkyborneWingsConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue WINGSPAN = B.comment("0 keeps the wingspan each style ships with")
            .defineInRange("wingspanBlocks", 0.0, 0.0, 12.0);
    public static final ModConfigSpec.BooleanValue TRAILS = B.define("enableWingTrails", true);
    public static final ModConfigSpec.DoubleValue TRAIL_DENSITY = B.defineInRange("trailDensity", 1.0, 0.0, 4.0);
    public static final ModConfigSpec.BooleanValue GLOW = B.define("enableEmissiveGlow", true);
    public static final ModConfigSpec.DoubleValue GLOW_INTENSITY = B.defineInRange("glowIntensity", 1.0, 0.0, 2.0);
    public static final ModConfigSpec.BooleanValue IRIS_ADDITIVE = B.define("irisAdditiveEmissive", true);
    public static final ModConfigSpec.BooleanValue CAMERA_TILT = B.define("enableCameraTilt", true);

    public static final ModConfigSpec.DoubleValue FLAP_VOLUME = B.defineInRange("flapVolume", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue HOVER_VOLUME = B.defineInRange("hoverVolume", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue WIND_VOLUME = B.defineInRange("windVolume", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue HUM_VOLUME = B.defineInRange("humVolume", 1.0, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue EQUIP_VOLUME = B.defineInRange("equipVolume", 1.0, 0.0, 1.0);

    public static final ModConfigSpec SPEC = B.build();

    private static final ModConfigSpec.Builder S = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue MAX_SPEED = S.comment("Blocks per second")
            .defineInRange("maxSpeed", 53.0, 10.0, 100.0);
    public static final ModConfigSpec.DoubleValue FLAP_STRENGTH = S.comment("Multiplies the push of a flap")
            .defineInRange("flapStrength", 1.0, 0.0, 3.0);
    public static final ModConfigSpec.DoubleValue FLAP_COST = S.comment("Stamina per flap, out of 100")
            .defineInRange("flapCost", 22.0, 0.0, 100.0);
    public static final ModConfigSpec.IntValue FLAP_COOLDOWN = S.comment("Ticks between flaps")
            .defineInRange("flapCooldown", 14, 0, 100);
    public static final ModConfigSpec.BooleanValue HOVER = S.define("enableHover", true);
    public static final ModConfigSpec.DoubleValue HOVER_COST = S.comment("Stamina per second")
            .defineInRange("hoverCost", 12.0, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue AIR_REGEN = S.comment("Stamina per second")
            .defineInRange("airRegen", 2.4, 0.0, 100.0);
    public static final ModConfigSpec.DoubleValue GROUND_REGEN = S.comment("Stamina per second")
            .defineInRange("groundRegen", 18.0, 0.0, 100.0);
    public static final ModConfigSpec.BooleanValue OVERHEATING = S.define("enableOverheating", true);
    public static final ModConfigSpec.IntValue OVERHEAT_HEIGHT = S.comment("Y level")
            .defineInRange("overheatHeight", 200, -64, 2048);
    public static final ModConfigSpec.BooleanValue DURABILITY_LOSS = S.define("enableDurabilityLoss", true);
    public static final ModConfigSpec.IntValue DURABILITY = S.defineInRange("durability", 432, 10, 100000);
    public static final ModConfigSpec.IntValue WEAR_INTERVAL = S.comment("Seconds of flight per durability point")
            .defineInRange("wearInterval", 1, 1, 3600);
    public static final ModConfigSpec.IntValue OVERHEAT_DAMAGE = S.comment("Durability lost on overheating")
            .defineInRange("overheatDamage", 10, 0, 1000);

    public static final ModConfigSpec SERVER_SPEC = S.build();
}
