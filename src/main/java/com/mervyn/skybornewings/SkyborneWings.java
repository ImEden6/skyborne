package com.mervyn.skybornewings;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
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
    private static final Table<WingStyle, SoundKind, DeferredHolder<SoundEvent, SoundEvent>> SOUND_TABLE = HashBasedTable.create();
    private static final Map<ResourceLocation, SoundKind> SOUND_KINDS = new HashMap<>();
    private static final Table<WingStyle, ParticleKind, DeferredHolder<ParticleType<?>, SimpleParticleType>> PARTICLE_TABLE = HashBasedTable.create();

    static {
        for (WingStyle style : WingStyle.values()) {
            WINGS.put(style, ITEMS.register(style.itemId(), () -> new WingsItem(style)));
            for (SoundKind kind : SoundKind.values()) {
                String name = style.key + "_" + kind.key;
                SOUND_TABLE.put(style, kind, SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name))));
                SOUND_KINDS.put(id(name), kind);
            }
            for (ParticleKind kind : ParticleKind.values()) {
                String name = style.key + "_" + kind.key;
                PARTICLE_TABLE.put(style, kind, PARTICLES.register(name, () -> new SimpleParticleType(false)));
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

    public static SoundEvent sound(WingStyle style, SoundKind kind) {
        return SOUND_TABLE.get(style, kind).get();
    }

    public static SoundKind kindOf(SoundEvent sound) {
        return SOUND_KINDS.get(sound.getLocation());
    }

    public static SimpleParticleType particle(WingStyle style, ParticleKind kind) {
        return PARTICLE_TABLE.get(style, kind).get();
    }
}
