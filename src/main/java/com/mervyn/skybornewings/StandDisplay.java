package com.mervyn.skybornewings;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = SkyborneWings.MODID)
public class StandDisplay {
    @SubscribeEvent
    static void interact(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getTarget() instanceof ArmorStand stand) || stand.isMarker()) return;
        Player player = event.getEntity();
        if (player.isSpectator()) return;
        ItemStack held = event.getItemStack();
        ItemStack worn = WingsItem.worn(stand).orElse(ItemStack.EMPTY);
        if (locked(stand, worn)) return;
        boolean server = !event.getLevel().isClientSide;
        if (held.getItem() instanceof WingsItem wings) {
            if (server) {
                swap(player, event.getHand(), stand, held, worn);
                stand.level().playSound(null, stand.blockPosition(), SkyborneWings.sound(wings.style, SoundKind.DEPLOY), SoundSource.PLAYERS, 1, 1);
            }
        } else if (!held.isEmpty() || worn.isEmpty() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        } else if (player.isShiftKeyDown()) {
            if (server) worn.set(SkyborneWings.STAND_SPREAD, !worn.getOrDefault(SkyborneWings.STAND_SPREAD, false));
        } else if (stand.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && onChest(stand, event.getLocalPos().y)) {
            if (server) swap(player, event.getHand(), stand, held, worn);
        } else {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void swap(Player player, InteractionHand hand, ArmorStand stand, ItemStack held, ItemStack worn) {
        CuriosApi.getCuriosInventory(stand).ifPresent(inv -> inv.setEquippedCurio("back", 0, held.copy()));
        if (worn.isEmpty() && player.hasInfiniteMaterials()) return;
        ItemStack back = worn.copy();
        back.remove(SkyborneWings.STAND_SPREAD);
        player.setItemInHand(hand, back);
    }

    private static boolean locked(ArmorStand stand, ItemStack worn) {
        int chest = EquipmentSlot.CHEST.getFilterFlag();
        return stand.isDisabled(EquipmentSlot.CHEST) || (stand.disabledSlots & 1 << chest + (worn.isEmpty() ? 16 : 8)) != 0;
    }

    // same heights ArmorStand.getClickedSlot uses for the chestplate
    private static boolean onChest(ArmorStand stand, double y) {
        double h = y / (stand.getScale() * stand.getAgeScale());
        return stand.isSmall() ? h >= 1.2 && h < 1.9 : h >= 0.9 && h < 1.6;
    }
}
