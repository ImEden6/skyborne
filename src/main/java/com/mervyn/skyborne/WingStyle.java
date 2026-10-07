package com.mervyn.skyborne;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public enum WingStyle {
    AETHER("aether", 4.8f, () -> Items.COPPER_INGOT, 0xA04E36);

    public final String key;
    public final float wingspan;
    public final Supplier<Item> repair;
    public final int tint;

    WingStyle(String key, float wingspan, Supplier<Item> repair, int tint) {
        this.key = key;
        this.wingspan = wingspan;
        this.repair = repair;
        this.tint = tint;
    }

    public String itemId() {
        return key + "_wings";
    }
}
