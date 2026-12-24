package com.mervyn.skybornewings;

public class FlightData {
    public static final float MAX_STAMINA = 100f;
    public static final int FLAP_ANIM = 11;

    public float stamina = MAX_STAMINA;
    public int cooldown;
    public int flapTicks;
    public int flaps;
    public int flown;
    public float hoverBlend;
    public float airspeed;
    public float icarusHeat;
    public float sentHeat;

    public boolean canFlap() {
        return cooldown <= 0 && stamina >= SkyborneWingsConfig.FLAP_COST.get().floatValue();
    }

    public void flap() {
        stamina = Math.max(0, stamina - SkyborneWingsConfig.FLAP_COST.get().floatValue());
        cooldown = SkyborneWingsConfig.FLAP_COOLDOWN.get();
        flapTicks = FLAP_ANIM;
        flaps++;
    }

    public void carry(FlightData from) {
        stamina = from.stamina;
        cooldown = from.cooldown;
        flown = from.flown;
    }

    public void tick(boolean flying, float regenBonus) {
        if (cooldown > 0) cooldown--;
        if (flapTicks > 0) flapTicks--;
        float regen = (float) ((flying ? SkyborneWingsConfig.AIR_REGEN : SkyborneWingsConfig.GROUND_REGEN).get() / 20);
        stamina = Math.min(MAX_STAMINA, stamina + regen + regenBonus);
    }
}
