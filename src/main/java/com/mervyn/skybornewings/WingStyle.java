package com.mervyn.skybornewings;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public enum WingStyle {
    AETHER("aether", 4.8f, false, () -> Items.COPPER_INGOT, 0xE0A040, 0xA04E36),
    ANGELIC("angelic", 5.5f, false, () -> Items.GOLD_INGOT, 0xF5D66B, 0xE6EEFF),
    FAE("fae", 3.1f, true, () -> Items.AMETHYST_SHARD, 0xB38CFF, 0xC48CFF),
    DRAGON("dragon", 5.6f, false, () -> Items.PHANTOM_MEMBRANE, 0xC0402F, 0xB8342A),
    PHOENIX("phoenix", 5.8f, true, () -> Items.BLAZE_POWDER, 0xFF8A2A, 0xF0561A),
    VOID("void", 5.9f, true, () -> Items.POPPED_CHORUS_FRUIT, 0x9A4AE0, 0x7C38C0),
    SKELETAL("skeletal", 5.6f, true, () -> Items.BONE, 0x9FD8E8, 0x6CA6AC),
    CYBER("cyber", 5.6f, true, () -> Items.QUARTZ, 0x30E0F0, 0x4FB4DC),
    HRMM("hrmm", 5.3f, false, () -> Items.EMERALD, 0x3CD070, 0x8A685F),
    HENS("hens", 4.5f, false, () -> Items.EGG, 0xF2E2C0, 0x5C8ECC),
    BARN("barn", 3.4f, false, () -> Items.OAK_DOOR, 0xC8884C, 0xC24636),
    STUBS("stubs", 1.4f, false, () -> Items.FEATHER, 0xF29C86, 0xFFEFAC),
    LAUNDRY("laundry", 5.7f, false, () -> Items.STRING, 0x78B4F0, 0x96C0E2),
    PUFFER("puffer", 4.1f, false, () -> Items.PUFFERFISH, 0xFFCE46, 0xFFF4CE),
    SCAFFOLD("scaffold", 5.7f, false, () -> Items.SCAFFOLDING, 0xD8B45A, 0x4684D0);

    public final String key;
    public final float wingspan;
    public final boolean translucent;
    public final Supplier<Item> repair;
    public final int stamina, tint;

    WingStyle(String key, float wingspan, boolean translucent, Supplier<Item> repair, int stamina, int tint) {
        this.key = key;
        this.wingspan = wingspan;
        this.translucent = translucent;
        this.repair = repair;
        this.stamina = stamina;
        this.tint = tint;
    }

    public String itemId() {
        return key + "_wings";
    }

    public boolean fireproof() {
        return this == DRAGON || this == PHOENIX;
    }

    public static WingStyle byKey(String key) {
        for (WingStyle s : values()) if (s.key.equals(key)) return s;
        return AETHER;
    }
}
