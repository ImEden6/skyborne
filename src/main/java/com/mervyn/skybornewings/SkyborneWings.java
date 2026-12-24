package com.mervyn.skybornewings;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod(SkyborneWings.MODID)
public class SkyborneWings {
    public static final String MODID = "skyborne_wings";
    public static final Logger LOGGER = LogUtils.getLogger();

    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);

    public static final Map<WingStyle, DeferredItem<WingsItem>> WINGS = new EnumMap<>(WingStyle.class);
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> SOUND_MAP = new HashMap<>();
    private static final Map<String, DeferredHolder<ParticleType<?>, SimpleParticleType>> PARTICLE_MAP = new HashMap<>();

    static {
        for (WingStyle style : WingStyle.values()) {
            WINGS.put(style, ITEMS.register(style.itemId(), () -> new WingsItem(style)));
            for (String kind : new String[]{"flap", "burst", "deploy", "hum", "wind", "hover"}) {
                String name = style.key + "_" + kind;
                SOUND_MAP.put(name, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name))));
            }
            for (String kind : new String[]{"trail", "spark"}) {
                String name = style.key + "_" + kind;
                PARTICLE_MAP.put(name, PARTICLES.register(name, () -> new SimpleParticleType(false)));
            }
        }
    }

    public static final Supplier<DataComponentType<WingCustomization>> CUSTOMIZATION = COMPONENTS.register("customization",
            () -> DataComponentType.<WingCustomization>builder().persistent(WingCustomization.CODEC)
                    .networkSynchronized(WingCustomization.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<Boolean>> STAND_SPREAD = COMPONENTS.register("stand_spread",
            () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    public static final Supplier<DataComponentType<Integer>> BOND = COMPONENTS.register("bond",
            () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final Supplier<AttachmentType<FlightData>> FLIGHT = ATTACHMENTS.register("flight",
            () -> AttachmentType.builder(FlightData::new).build());

    public static final Supplier<RecipeSerializer<WingFusionRecipe>> FUSION = RECIPES.register("wing_fusion",
            () -> new SimpleCraftingRecipeSerializer<>(WingFusionRecipe::new));

    static final Supplier<CreativeModeTab> TAB = TABS.register("wings", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.skyborne_wings"))
            .icon(() -> WINGS.get(WingStyle.AETHER).get().getDefaultInstance())
            .displayItems((params, out) -> WINGS.values().forEach(w -> out.accept(w.get())))
            .build());

    public SkyborneWings(IEventBus bus, ModContainer container) {
        ITEMS.register(bus);
        TABS.register(bus);
        COMPONENTS.register(bus);
        ATTACHMENTS.register(bus);
        SOUNDS.register(bus);
        PARTICLES.register(bus);
        RECIPES.register(bus);
        bus.addListener(this::setup);
        bus.addListener(this::payloads);
        NeoForge.EVENT_BUS.addListener(this::cloned);
        container.registerConfig(ModConfig.Type.CLIENT, SkyborneWingsConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, SkyborneWingsConfig.SERVER_SPEC);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> WINGS.values().forEach(w ->
                CauldronInteraction.WATER.map().put(w.get(), CauldronInteraction.DYED_ITEM)));
    }

    private void cloned(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) event.getEntity().getData(FLIGHT).carry(event.getOriginal().getData(FLIGHT));
    }

    private void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToServer(FlapPayload.TYPE, FlapPayload.CODEC, FlapPayload::handle)
                .playToClient(FlappedPayload.TYPE, FlappedPayload.CODEC, FlappedPayload::handle)
                .playToClient(HeatPayload.TYPE, HeatPayload.CODEC, HeatPayload::handle);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static SoundEvent sound(WingStyle style, String kind) {
        return SOUND_MAP.get(style.key + "_" + kind).get();
    }

    public static SimpleParticleType particle(WingStyle style, String kind) {
        return PARTICLE_MAP.get(style.key + "_" + kind).get();
    }
}
