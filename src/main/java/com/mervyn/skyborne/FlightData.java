package com.mervyn.skyborne;

public class FlightData {
    public static final int FLAP_COOLDOWN = 14;
    public static final int FLAP_ANIM = 11;

    public int cooldown;
    public int flapTicks;

    public boolean canFlap() {
        return cooldown <= 0;
    }

    public void flap() {
        cooldown = FLAP_COOLDOWN;
        flapTicks = FLAP_ANIM;
    }

    public void tick() {
        if (cooldown > 0) cooldown--;
        if (flapTicks > 0) flapTicks--;
    }
}
