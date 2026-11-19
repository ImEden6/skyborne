package com.mervyn.skyborne;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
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

    @Override
    public boolean matches(CraftingInput input, Level level) {
        List<ItemStack> wings = wings(input);
        return wings.size() == 2 && input.ingredientCount() == 2 && wings.get(0).getItem() != wings.get(1).getItem();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        List<ItemStack> wings = wings(input);
        ItemStack out = wings.getFirst().copyWithCount(1);
        WingStyle other = ((WingsItem) wings.get(1).getItem()).style;
        out.set(Skyborne.CUSTOMIZATION, new WingCustomization(Optional.of(other.key)));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Skyborne.FUSION.get();
    }
}
