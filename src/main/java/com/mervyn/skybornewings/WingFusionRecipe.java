package com.mervyn.skybornewings;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WingFusionRecipe extends CustomRecipe {
    public WingFusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static List<ItemStack> wings(CraftingInput input) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : input.items()) if (s.getItem() instanceof WingsItem) out.add(s);
        return out;
    }

    private static int shears(CraftingInput input) {
        int n = 0;
        for (ItemStack s : input.items()) if (s.is(Items.SHEARS)) n++;
        return n;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        List<ItemStack> wings = wings(input);
        int shears = shears(input);
        if (wings.size() + shears != input.ingredientCount()) return false;
        if (wings.size() == 1 && shears == 1) return true;
        return wings.size() == 2 && shears == 0 && wings.get(0).getItem() != wings.get(1).getItem();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        List<ItemStack> wings = wings(input);
        ItemStack out = wings.getFirst().copyWithCount(1);
        WingCustomization old = out.getOrDefault(SkyborneWings.CUSTOMIZATION, WingCustomization.NONE);
        if (wings.size() == 1) {
            out.set(SkyborneWings.CUSTOMIZATION, new WingCustomization(old.chimera(), !old.oneWinged()));
        } else {
            WingStyle other = ((WingsItem) wings.get(1).getItem()).style;
            out.set(SkyborneWings.CUSTOMIZATION, new WingCustomization(Optional.of(other.key), old.oneWinged()));
        }
        return out;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (s.is(Items.SHEARS) && s.getDamageValue() + 1 < s.getMaxDamage()) {
                ItemStack worn = s.copy();
                worn.setDamageValue(s.getDamageValue() + 1);
                left.set(i, worn);
            }
        }
        return left;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SkyborneWings.FUSION.get();
    }
}
