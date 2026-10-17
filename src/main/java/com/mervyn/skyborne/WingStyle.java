package com.mervyn.skyborne;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public enum WingStyle {
    AETHER("aether", 4.8f, () -> Items.COPPER_INGOT, 0xE0A040, 0xA04E36),
    ANGELIC("angelic", 5.5f, () -> Items.GOLD_INGOT, 0xF5D66B, 0xE6EEFF);

    public final String key;
    public final float wingspan;
    public final Supplier<Item> repair;
    public final int stamina, tint;

    WingStyle(String key, float wingspan, Supplier<Item> repair, int stamina, int tint) {
        this.key = key;
        this.wingspan = wingspan;
        this.repair = repair;
        this.stamina = stamina;
        this.tint = tint;
    }

    public String itemId() {
        return key + "_wings";
    }
}
