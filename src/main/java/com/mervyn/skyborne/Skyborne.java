package com.mervyn.skyborne;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod(Skyborne.MODID)
public class Skyborne {
    public static final String MODID = "skyborne";
    public static final Logger LOGGER = LogUtils.getLogger();

    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final Map<WingStyle, DeferredItem<WingsItem>> WINGS = new EnumMap<>(WingStyle.class);

    static {
        for (WingStyle style : WingStyle.values()) {
            WINGS.put(style, ITEMS.register(style.itemId(), () -> new WingsItem(style)));
        }
    }

    public static final Supplier<AttachmentType<FlightData>> FLIGHT = ATTACHMENTS.register("flight",
            () -> AttachmentType.builder(FlightData::new).build());

    static final Supplier<CreativeModeTab> TAB = TABS.register("wings", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.skyborne"))
            .icon(() -> WINGS.get(WingStyle.AETHER).get().getDefaultInstance())
            .displayItems((params, out) -> WINGS.values().forEach(w -> out.accept(w.get())))
            .build());

    public Skyborne(IEventBus bus, ModContainer container) {
        ITEMS.register(bus);
        TABS.register(bus);
        ATTACHMENTS.register(bus);
        bus.addListener(this::payloads);
    }

    private void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(FlapPayload.TYPE, FlapPayload.CODEC, FlapPayload::handle)
                .playToClient(FlappedPayload.TYPE, FlappedPayload.CODEC, FlappedPayload::handle);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
