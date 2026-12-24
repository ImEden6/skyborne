package com.mervyn.skybornewings;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.illusivesoulworks.caelus.api.CaelusApi;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.network.PacketDistributor;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.Optional;

public class WingsItem extends Item implements GeoItem, ICurioItem {
    private static final float HOVER_THRESHOLD = 0.42f;
    private static final TagKey<DimensionType> OVERHEATS = TagKey.create(Registries.DIMENSION_TYPE, SkyborneWings.id("overheats"));

    private static final RawAnimation FOLDED = RawAnimation.begin().thenLoop("idle_folded");
    private static final RawAnimation SOAR = RawAnimation.begin().thenLoop("soar_glide");
    private static final RawAnimation DIVE = RawAnimation.begin().thenLoop("dive_tuck");
    private static final RawAnimation CLIMB = RawAnimation.begin().thenLoop("climb_spread");
    private static final RawAnimation HOVER = RawAnimation.begin().thenLoop("hover_beat");
    private static final RawAnimation FLAP = RawAnimation.begin().thenPlay("flap_boost").thenLoop("soar_glide");

    public final WingStyle style;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WingsItem(WingStyle style) {
        super(properties(style));
        this.style = style;
    }

    private static Properties properties(WingStyle style) {
        Properties p = new Properties().stacksTo(1).durability(SkyborneWingsConfig.DURABILITY.getDefault()).rarity(Rarity.UNCOMMON);
        return style.fireproof ? p.fireResistant() : p;
    }

    public static Optional<ItemStack> worn(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(s -> s.getItem() instanceof WingsItem))
                .map(SlotResult::stack);
    }

    public static boolean usable(ItemStack stack) {
        return !durabilityLoss() || stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    public static double hoverSpeed() {
        double maxSpeed = SkyborneWingsConfig.SERVER_SPEC.isLoaded() ? SkyborneWingsConfig.MAX_SPEED.get() : SkyborneWingsConfig.MAX_SPEED.getDefault();
        return Math.min(HOVER_THRESHOLD, maxSpeed / 20 / 2);
    }

    public static boolean wet(Entity entity) {
        return entity.isInWater() || entity.isInLava();
    }

    private static boolean durabilityLoss() {
        return !SkyborneWingsConfig.SERVER_SPEC.isLoaded() || SkyborneWingsConfig.DURABILITY_LOSS.get();
    }

    public float span() {
        double override = SkyborneWingsConfig.WINGSPAN.get();
        return override > 0 ? (float) override : style.wingspan;
    }

    public static float stretch(WingStyle style) {
        double override = SkyborneWingsConfig.WINGSPAN.get();
        return override > 0 ? (float) override / style.wingspan : 1f;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return SkyborneWingsConfig.SERVER_SPEC.isLoaded() ? SkyborneWingsConfig.DURABILITY.get() : SkyborneWingsConfig.DURABILITY.getDefault();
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
    public ICurio.SoundInfo getEquipSound(SlotContext ctx, ItemStack stack) {
        return new ICurio.SoundInfo(SkyborneWings.sound(style, SoundKind.DEPLOY), 1f, 1f);
    }

    @Override
    public void onEquipFromUse(SlotContext ctx, ItemStack stack) {
        LivingEntity entity = ctx.entity();
        entity.level().playSound(null, entity.blockPosition(), SkyborneWings.sound(style, SoundKind.DEPLOY), entity.getSoundSource(), 1f, 1f);
    }

    @Override
    public void curioTick(SlotContext ctx, ItemStack stack) {
        if (!(ctx.entity() instanceof Player player) || worn(player).orElse(null) != stack) return;
        FlightData data = player.getData(SkyborneWings.FLIGHT);
        int bond = stack.getOrDefault(SkyborneWings.BOND, 0);
        data.tick(player.isFallFlying(), bond / 40000f);
        if (!(player instanceof ServerPlayer server)) return;
        if (server.tickCount % 5 == 0 && data.icarusHeat != data.sentHeat) {
            data.sentHeat = data.icarusHeat;
            PacketDistributor.sendToPlayer(server, new HeatPayload(data.sentHeat));
        }
        ServerLevel level = server.serverLevel();
        if (!player.isFallFlying() || wet(player) || !usable(stack)) {
            data.icarusHeat = Math.max(0, data.icarusHeat - 1);
            return;
        }
        data.flown++;
        if (durabilityLoss() && data.flown % (SkyborneWingsConfig.WEAR_INTERVAL.get() * 20) == 0) {
            stack.hurtAndBreak(1, level, player, item -> CuriosApi.broadcastCurioBreakEvent(ctx));
        }
        if (data.flown % 200 == 0 && bond < 1000) {
            stack.set(SkyborneWings.BOND, bond + 1);
        }
        boolean sunlit = SkyborneWingsConfig.OVERHEATING.get() && level.dimensionTypeRegistration().is(OVERHEATS) && level.isDay()
                && player.getY() > SkyborneWingsConfig.OVERHEAT_HEIGHT.get()
                && level.canSeeSky(player.blockPosition());
        data.icarusHeat = sunlit ? data.icarusHeat + 0.5f : Math.max(0, data.icarusHeat - 1);
        if (data.icarusHeat >= 100) {
            data.icarusHeat = 60;
            player.displayClientMessage(Component.translatable("skyborne_wings.message.icarus").withStyle(ChatFormatting.GOLD), true);
            if (!style.fireproof) player.igniteForSeconds(2);
            int damage = Math.min(SkyborneWingsConfig.OVERHEAT_DAMAGE.get(), stack.getMaxDamage() - 1 - stack.getDamageValue());
            if (durabilityLoss() && damage > 0) {
                stack.hurtAndBreak(damage, level, player, item -> CuriosApi.broadcastCurioBreakEvent(ctx));
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("skyborne_wings.tooltip.wingspan", String.format("%.1f", span())).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("skyborne_wings.tooltip.repair", style.repair.get().getDescription()).withStyle(ChatFormatting.DARK_GRAY));
        if (style.fireproof) lines.add(Component.translatable("skyborne_wings.tooltip.fireproof").withStyle(ChatFormatting.DARK_GRAY));
        WingCustomization custom = stack.getOrDefault(SkyborneWings.CUSTOMIZATION, WingCustomization.NONE);
        if (custom.oneWinged()) {
            lines.add(Component.translatable("skyborne_wings.tooltip.custom.one_winged").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        custom.chimeraStyle().ifPresent(other -> lines.add(Component.translatable("skyborne_wings.tooltip.custom.chimera",
                Component.translatable("item.skyborne_wings." + style.itemId()),
                Component.translatable("item.skyborne_wings." + other.itemId())).withStyle(ChatFormatting.LIGHT_PURPLE)));
        int bond = stack.getOrDefault(SkyborneWings.BOND, 0);
        String mood = bond > 600 ? "content" : bond > 150 ? "restless" : "weary";
        lines.add(Component.translatable("skyborne_wings.personality.mood", Component.translatable("skyborne_wings.personality." + mood))
                .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        if (!usable(stack)) lines.add(Component.translatable("skyborne_wings.tooltip.broken").withStyle(ChatFormatting.RED));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        int[] flaps = new int[1];
        controllers.add(new AnimationController<>(this, "wings", 4, state -> pose(state, flaps)));
    }

    private PlayState pose(AnimationState<WingsItem> state, int[] flaps) {
        Entity entity = state.getData(DataTickets.ENTITY);
        ItemStack stack = state.getData(DataTickets.ITEMSTACK);
        if (entity instanceof ArmorStand) {
            boolean spread = stack != null && stack.getOrDefault(SkyborneWings.STAND_SPREAD, false);
            return state.setAndContinue(spread ? SOAR : FOLDED);
        }
        if (!(entity instanceof LivingEntity living) || !living.isFallFlying() || wet(living)) {
            return state.setAndContinue(FOLDED);
        }
        if (living instanceof Player player && player.getData(SkyborneWings.FLIGHT).flapTicks > 0) {
            int count = player.getData(SkyborneWings.FLIGHT).flaps;
            if (count != flaps[0]) state.getController().forceAnimationReset();
            flaps[0] = count;
            return state.setAndContinue(FLAP);
        }
        double dx = living.getX() - living.xo, dy = living.getY() - living.yo, dz = living.getZ() - living.zo;
        double speed = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float pitch = living.getXRot();
        if (pitch > 35) return state.setAndContinue(DIVE);
        if (pitch < -25) return state.setAndContinue(CLIMB);
        if (speed < hoverSpeed()) return state.setAndContinue(HOVER);
        return state.setAndContinue(SOAR);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
