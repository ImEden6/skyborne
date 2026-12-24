package com.mervyn.skybornewings;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

public enum WingStyle {
    AETHER("aether", 4.8f, () -> Items.COPPER_INGOT, 0xE0A040, 0xA04E36),
    ANGELIC("angelic", 5.5f, () -> Items.GOLD_INGOT, 0xF5D66B, 0xE6EEFF),
    FAE("fae", 3.1f, () -> Items.AMETHYST_SHARD, 0xB38CFF, 0xC48CFF, Trait.TRANSLUCENT),
    DRAGON("dragon", 5.6f, () -> Items.PHANTOM_MEMBRANE, 0xC0402F, 0xB8342A, Trait.FIREPROOF),
    PHOENIX("phoenix", 5.8f, () -> Items.BLAZE_POWDER, 0xFF8A2A, 0xF0561A, Trait.TRANSLUCENT, Trait.FIREPROOF, Trait.EMBERS),
    VOID("void", 5.9f, () -> Items.POPPED_CHORUS_FRUIT, 0x9A4AE0, 0x7C38C0, Trait.TRANSLUCENT),
    SKELETAL("skeletal", 5.6f, () -> Items.BONE, 0x9FD8E8, 0x6CA6AC, Trait.TRANSLUCENT),
    CYBER("cyber", 5.6f, () -> Items.QUARTZ, 0x30E0F0, 0x4FB4DC, Trait.TRANSLUCENT),
    HRMM("hrmm", 5.3f, () -> Items.EMERALD, 0x3CD070, 0x8A685F),
    HENS("hens", 4.5f, () -> Items.EGG, 0xF2E2C0, 0x5C8ECC),
    BARN("barn", 3.4f, () -> Items.OAK_DOOR, 0xC8884C, 0xC24636),
    STUBS("stubs", 1.4f, () -> Items.FEATHER, 0xF29C86, 0xFFEFAC),
    LAUNDRY("laundry", 5.7f, () -> Items.STRING, 0x78B4F0, 0x96C0E2),
    PUFFER("puffer", 4.1f, () -> Items.PUFFERFISH, 0xFFCE46, 0xFFF4CE),
    SCAFFOLD("scaffold", 5.7f, () -> Items.SCAFFOLDING, 0xD8B45A, 0x4684D0);

    public final String key;
    public final float wingspan;
    public final boolean translucent, fireproof, embers;
    public final Supplier<Item> repair;
    public final int stamina, tint;

    WingStyle(String key, float wingspan, Supplier<Item> repair, int stamina, int tint, Trait... traits) {
        this.key = key;
        this.wingspan = wingspan;
        this.repair = repair;
        this.stamina = stamina;
        this.tint = tint;
        List<Trait> list = List.of(traits);
        translucent = list.contains(Trait.TRANSLUCENT);
        fireproof = list.contains(Trait.FIREPROOF);
        embers = list.contains(Trait.EMBERS);
    }

    public String itemId() {
        return key + "_wings";
    }

    public static WingStyle byKey(String key) {
        for (WingStyle s : values()) if (s.key.equals(key)) return s;
        return AETHER;
    }

    private enum Trait {
        TRANSLUCENT, FIREPROOF, EMBERS
    }
}
