package com.mervyn.skyborne;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.illusivesoulworks.caelus.api.CaelusApi;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Optional;

public class WingsItem extends Item implements ICurioItem {
    public static final float HOVER_THRESHOLD = 0.42f;

    public final WingStyle style;

    public WingsItem(WingStyle style) {
        super(properties(style));
        this.style = style;
    }

    private static Properties properties(WingStyle style) {
        return new Properties().stacksTo(1).durability(432).rarity(Rarity.UNCOMMON);
    }

    public static Optional<ItemStack> worn(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(s -> s.getItem() instanceof WingsItem))
                .map(SlotResult::stack);
    }

    public static boolean usable(ItemStack stack) {
        return stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(style.repair.get());
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext ctx, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> map = LinkedHashMultimap.create();
        if (usable(stack)) {
            map.put(CaelusApi.getInstance().getFallFlyingAttribute(), new AttributeModifier(id, 1.0, AttributeModifier.Operation.ADD_VALUE));
        }
        return map;
    }

    @Override
    public boolean canEquipFromUse(SlotContext ctx, ItemStack stack) {
        return true;
    }

    @Override
    public void curioTick(SlotContext ctx, ItemStack stack) {
        if (!(ctx.entity() instanceof Player player)) return;
        FlightData data = player.getData(Skyborne.FLIGHT);
        data.tick(player.isFallFlying(), 0);
        if (!(player.level() instanceof ServerLevel level) || !player.isFallFlying()) return;
        int flown = player.getFallFlyingTicks();
        if (flown % 20 == 0 && stack.getDamageValue() < stack.getMaxDamage() - 2) {
            stack.hurtAndBreak(1, level, player, item -> CuriosApi.broadcastCurioBreakEvent(ctx));
        }
    }
}
