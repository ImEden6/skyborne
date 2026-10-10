package com.mervyn.skyborne.client;

import com.mervyn.skyborne.Skyborne;
import com.mervyn.skyborne.WingsItem;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@Mod(value = Skyborne.MODID, dist = Dist.CLIENT)
public class SkyborneClient {
    public SkyborneClient(IEventBus bus, ModContainer container) {
        bus.addListener(this::colors);
        bus.addListener(this::gui);
    }

    private void colors(RegisterColorHandlersEvent.Item event) {
        Skyborne.WINGS.values().forEach(w -> event.register((stack, layer) -> layer == 0
                ? FastColor.ARGB32.opaque(((WingsItem) stack.getItem()).style.tint)
                : -1, w.get()));
    }

    private void gui(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Skyborne.id("stamina"), FlightClient::hud);
    }
}
