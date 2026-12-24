package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.WingsItem;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.client.render.CuriosLayer;

@Mod(value = SkyborneWings.MODID, dist = Dist.CLIENT)
public class SkyborneWingsClient {
    public SkyborneWingsClient(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener(this::setup);
        bus.addListener(this::colors);
        bus.addListener(this::gui);
        bus.addListener(this::layers);
        bus.addListener(WingParticle::register);
        bus.addListener(WingTrails::register);
    }

    private void setup(FMLClientSetupEvent event) {
        SkyborneWings.WINGS.values().forEach(w -> CuriosRendererRegistry.register(w.get(), WingCurioRenderer::new));
    }

    private void colors(RegisterColorHandlersEvent.Item event) {
        SkyborneWings.WINGS.values().forEach(w -> event.register((stack, layer) -> layer == 0
                ? FastColor.ARGB32.opaque(WingRenderer.dyeColor(stack, ((WingsItem) stack.getItem()).style.tint))
                : -1, w.get()));
    }

    private void gui(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL, SkyborneWings.id("stamina"), FlightClient::hud);
    }

    private void layers(EntityRenderersEvent.AddLayers event) {
        ArmorStandRenderer stand = event.getRenderer(EntityType.ARMOR_STAND);
        if (stand != null) stand.addLayer(new CuriosLayer<>(stand));
    }
}
