package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.SkyborneWingsConfig;
import com.mervyn.skybornewings.WingCustomization;
import com.mervyn.skybornewings.WingStyle;
import com.mervyn.skybornewings.WingsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SkyborneWings.MODID, value = Dist.CLIENT)
public class WingTrails {
    static final double RANGE = 64;
    static final double MIN_SPEED = 0.3;
    static final double FAST_DIVE = 1.2;
    static final double BUDGET = 8;
    static final double TIP_GAP = 2.2;
    static final double HOVER_TRAILS = 0.6;
    static final double BURST_TRAILS = 10, BURST_SPARKS = 14;

    private static final Map<WingStyle, List<Spot>> SPOTS = new EnumMap<>(WingStyle.class);
    private static final Map<AbstractClientPlayer, Flyer> FLYERS = new WeakHashMap<>();
    private static boolean inWorld;
    private static int ticks;

    static {
        spot(WingStyle.AETHER, Kind.LEAD, "wing_left_vane1", 41.0f, 24.8f, 2.6f, 41.1f, 23.5f, 8.0f);
        spot(WingStyle.AETHER, Kind.TIP, "wing_left_vane2", 38.1f, 15.5f, 2.9f, 38.1f, 14.2f, 7.8f);
        spot(WingStyle.AETHER, Kind.SKIN, "wing_left_vane3", 30.8f, 9.4f, 3.2f, 30.7f, 8.3f, 7.0f);
        spot(WingStyle.AETHER, Kind.SKIN, "wing_left_vane4", 22.1f, 7.9f, 3.6f, 22.1f, 6.9f, 5.9f);
        spot(WingStyle.AETHER, Kind.SKIN, "wing_left_vane5", 15.9f, 8.6f, 4.2f, 15.0f, 7.9f, 5.5f);
        spot(WingStyle.AETHER, Kind.SKIN, "wing_left_vane6", 7.7f, 8.2f, 4.8f, 7.0f, 8.0f, 5.2f);
        spot(WingStyle.ANGELIC, Kind.LEAD, "wing_left_prim1", 45.8f, 23.1f, 3.7f, 46.6f, 24.8f, 9.8f);
        spot(WingStyle.ANGELIC, Kind.TIP, "wing_left_prim3", 40.3f, 15.9f, 3.9f, 42.4f, 16.4f, 8.4f);
        spot(WingStyle.ANGELIC, Kind.SKIN, "wing_left_prim5", 31.4f, 12.8f, 4.2f, 33.7f, 11.9f, 6.8f);
        spot(WingStyle.ANGELIC, Kind.SKIN, "wing_left_sec4", 20.1f, 10.2f, 5.1f, 19.4f, 8.1f, 5.2f);
        spot(WingStyle.ANGELIC, Kind.SKIN, "wing_left_sec2", 13.4f, 10.0f, 5.3f, 12.0f, 8.7f, 4.6f);
        spot(WingStyle.ANGELIC, Kind.SKIN, "wing_left_tertials", 11.6f, 11.4f, 5.1f, 10.2f, 10.3f, 5.5f);
        spot(WingStyle.CYBER, Kind.LEAD, "wing_left_blade_4", 45.5f, 13.2f, 4.8f, 47.0f, 14.9f, 11.0f);
        spot(WingStyle.CYBER, Kind.SKIN, "wing_left_blade_3", 33.3f, 14.0f, 4.5f, 34.9f, 14.2f, 8.3f);
        spot(WingStyle.CYBER, Kind.SKIN, "wing_left_blade_2", 23.9f, 11.9f, 4.0f, 23.7f, 10.6f, 5.1f);
        spot(WingStyle.CYBER, Kind.SKIN, "wing_left_blade_1", 14.6f, 10.3f, 3.4f, 13.8f, 9.4f, 4.2f);
        spot(WingStyle.DRAGON, Kind.LEAD, "wing_left_finger1", 48.6f, 27.3f, 4.6f, 48.1f, 28.3f, 10.2f);
        spot(WingStyle.DRAGON, Kind.TIP, "wing_left_finger2", 42.8f, 12.7f, 4.9f, 42.4f, 13.6f, 10.5f);
        spot(WingStyle.DRAGON, Kind.TIP, "wing_left_finger3", 28.8f, 6.7f, 5.3f, 28.6f, 7.4f, 9.5f);
        spot(WingStyle.DRAGON, Kind.SKIN, "wing_left_web1", 38.7f, 19.7f, 4.9f, 38.3f, 20.5f, 9.6f);
        spot(WingStyle.DRAGON, Kind.SKIN, "wing_left_web2", 30.6f, 13.3f, 5.2f, 30.2f, 14.0f, 9.3f);
        spot(WingStyle.DRAGON, Kind.SKIN, "wing_left_mem_wrist", 21.4f, 13.7f, 5.0f, 21.2f, 14.2f, 7.8f);
        spot(WingStyle.DRAGON, Kind.SKIN, "wing_left_mem_elbow", 15.5f, 17.5f, 4.8f, 15.3f, 17.9f, 6.5f);
        spot(WingStyle.FAE, Kind.LEAD, "wing_left_tip", 26.9f, 26.2f, 5.0f, 26.4f, 27.4f, 7.8f);
        spot(WingStyle.FAE, Kind.TIP, "wing_left_lower", 21.5f, 9.4f, 5.4f, 21.7f, 10.0f, 7.6f);
        spot(WingStyle.FAE, Kind.SKIN, "wing_left_tip", 21.4f, 25.4f, 5.0f, 21.0f, 26.2f, 7.1f);
        spot(WingStyle.FAE, Kind.SKIN, "wing_left_lower", 12.4f, 13.6f, 5.1f, 12.6f, 13.9f, 6.1f);
        spot(WingStyle.FAE, Kind.SKIN, "wing_left_root", 9.8f, 24.6f, 4.8f, 9.5f, 24.9f, 5.4f);
        spot(WingStyle.PHOENIX, Kind.LEAD, "wing_left_prim1_tip", 43.3f, 44.7f, 6.8f, 46.3f, 36.3f, 13.2f);
        spot(WingStyle.PHOENIX, Kind.TIP, "wing_left_prim2_tip", 48.9f, 34.2f, 7.1f, 49.4f, 24.5f, 13.2f);
        spot(WingStyle.PHOENIX, Kind.TIP, "tail_left_tip", 13.0f, -8.8f, 8.4f, 13.0f, -8.8f, 8.5f);
        spot(WingStyle.PHOENIX, Kind.SKIN, "wing_left_prim4_tip", 42.9f, 14.3f, 7.5f, 38.6f, 6.7f, 12.7f);
        spot(WingStyle.PHOENIX, Kind.SKIN, "wing_left_sec3", 26.4f, 11.9f, 6.3f, 23.9f, 8.7f, 8.6f);
        spot(WingStyle.PHOENIX, Kind.SKIN, "wing_left_sec2", 22.5f, 7.7f, 6.4f, 19.4f, 5.2f, 8.1f);
        spot(WingStyle.PHOENIX, Kind.SKIN, "wing_left_sec1", 16.4f, 8.5f, 6.1f, 13.5f, 7.0f, 7.1f);
        spot(WingStyle.SKELETAL, Kind.LEAD, "wing_left_finger1_claw", 49.0f, 27.6f, 6.0f, 47.8f, 31.4f, 12.1f);
        spot(WingStyle.SKELETAL, Kind.TIP, "wing_left_finger2_claw", 46.6f, 16.6f, 5.5f, 46.6f, 20.2f, 11.9f);
        spot(WingStyle.SKELETAL, Kind.TIP, "wing_left_finger3_claw", 36.1f, 11.4f, 5.1f, 36.8f, 13.9f, 10.1f);
        spot(WingStyle.SKELETAL, Kind.SKIN, "wing_left_finger4_claw", 25.9f, 13.2f, 4.6f, 26.7f, 14.6f, 8.0f);
        spot(WingStyle.SKELETAL, Kind.SKIN, "wing_left_web1", 30.2f, 24.1f, 5.0f, 29.8f, 25.9f, 8.5f);
        spot(WingStyle.SKELETAL, Kind.SKIN, "wing_left_web2", 31.8f, 19.5f, 4.6f, 31.9f, 21.5f, 8.5f);
        spot(WingStyle.SKELETAL, Kind.SKIN, "wing_left_rag", 15.4f, 21.7f, 4.4f, 15.1f, 22.4f, 5.7f);
        spot(WingStyle.VOID, Kind.LEAD, "wing_left_shard_a4", 50.0f, 19.7f, 5.4f, 49.7f, 23.0f, 11.4f);
        spot(WingStyle.VOID, Kind.TIP, "wing_left_shard_b3", 40.5f, 7.6f, 5.9f, 40.5f, 9.6f, 10.5f);
        spot(WingStyle.VOID, Kind.SKIN, "wing_left_shard_a2", 42.5f, 27.6f, 5.3f, 41.6f, 29.9f, 9.4f);
        spot(WingStyle.VOID, Kind.SKIN, "wing_left_shard_c2", 26.8f, 8.5f, 6.2f, 26.7f, 9.8f, 11.4f);
        spot(WingStyle.VOID, Kind.SKIN, "wing_left_shard_b1", 32.0f, 16.7f, 5.7f, 31.3f, 18.1f, 10.6f);
        spot(WingStyle.VOID, Kind.SKIN, "wing_left_pane_2", 12.8f, 6.5f, 5.9f, 11.8f, 7.4f, 8.1f);
        spot(WingStyle.HRMM, Kind.LEAD, "wing_left_fingertip_1", 42.2f, 20.6f, 6.0f, 42.1f, 21.6f, 7.7f);
        spot(WingStyle.HRMM, Kind.TIP, "wing_left_fingertip_1", 41.0f, 17.9f, 6.0f, 41.0f, 18.9f, 7.7f);
        spot(WingStyle.HRMM, Kind.SKIN, "wing_left_hand", 37.5f, 23.4f, 6.0f, 37.4f, 24.3f, 7.7f);
        spot(WingStyle.HRMM, Kind.SKIN, "wing_left_forearm", 32.6f, 17.7f, 6.0f, 32.6f, 18.5f, 7.6f);
        spot(WingStyle.HRMM, Kind.SKIN, "wing_left_hand", 34.5f, 20.6f, 4.0f, 34.4f, 21.4f, 5.7f);
        spot(WingStyle.HENS, Kind.LEAD, "wing_left_outer_tip", 36.1f, 18.2f, 11.4f, 35.5f, 18.2f, 15.4f);
        spot(WingStyle.HENS, Kind.TIP, "wing_left_body", 17.0f, 7.3f, 19.6f, 16.4f, 7.3f, 20.1f);
        spot(WingStyle.HENS, Kind.SKIN, "wing_left_outer", 25.5f, 11.0f, 11.5f, 25.2f, 11.0f, 12.8f);
        spot(WingStyle.HENS, Kind.SKIN, "wing_left_inner_tip", -2.1f, 18.2f, 11.4f, 1.3f, 18.2f, 21.5f);
        spot(WingStyle.HENS, Kind.SKIN, "wing_left_feet", 17.0f, 3.8f, 6.3f, 16.9f, 3.8f, 6.3f);
        spot(WingStyle.BARN, Kind.LEAD, "wing_left_door", 27.0f, 27.5f, 8.2f, 26.7f, 27.9f, 9.9f);
        spot(WingStyle.BARN, Kind.TIP, "wing_left_door", 27.0f, 3.5f, 8.2f, 27.1f, 3.9f, 9.9f);
        spot(WingStyle.BARN, Kind.SKIN, "wing_left_door", 27.0f, 15.5f, 8.2f, 26.9f, 15.9f, 9.9f);
        spot(WingStyle.BARN, Kind.SKIN, "wing_left_door", 19.5f, 11.0f, 8.2f, 19.5f, 11.3f, 9.1f);
        spot(WingStyle.BARN, Kind.SKIN, "wing_left_latch", 29.0f, 18.0f, 6.9f, 26.9f, 13.9f, 8.6f);
        spot(WingStyle.STUBS, Kind.LEAD, "wing_left_feather1", 11.2f, 21.2f, 5.2f, 9.7f, 24.9f, 5.7f);
        spot(WingStyle.STUBS, Kind.SKIN, "wing_left_feather2", 11.0f, 18.0f, 5.6f, 11.3f, 21.1f, 6.1f);
        spot(WingStyle.STUBS, Kind.SKIN, "wing_left_feather3", 8.6f, 15.9f, 5.0f, 9.4f, 17.5f, 5.3f);
        spot(WingStyle.STUBS, Kind.SKIN, "wing_left_root", 4.1f, 23.0f, 6.2f, 2.9f, 22.7f, 6.2f);
        spot(WingStyle.LAUNDRY, Kind.LEAD, "wing_left_tip", 45.0f, 20.0f, 5.0f, 44.7f, 22.7f, 9.3f);
        spot(WingStyle.LAUNDRY, Kind.TIP, "wing_left_garment2_low", 26.0f, -4.5f, 5.0f, 27.7f, -2.8f, 4.7f);
        spot(WingStyle.LAUNDRY, Kind.TIP, "wing_left_garment4_mid", 45.4f, 7.0f, 5.0f, 45.8f, 9.8f, 10.4f);
        spot(WingStyle.LAUNDRY, Kind.SKIN, "wing_left_garment1_low", 12.8f, 0.3f, 5.0f, 14.2f, 1.3f, 3.9f);
        spot(WingStyle.LAUNDRY, Kind.SKIN, "wing_left_sleeve_out", 21.5f, 5.5f, 5.0f, 23.0f, 7.1f, 5.3f);
        spot(WingStyle.LAUNDRY, Kind.SKIN, "wing_left_garment3_mid", 38.0f, 7.0f, 5.0f, 38.6f, 9.3f, 8.2f);
        spot(WingStyle.PUFFER, Kind.LEAD, "wing_left_tail", 20.7f, 5.0f, 3.0f, 19.6f, 5.1f, 3.0f);
        spot(WingStyle.PUFFER, Kind.TIP, "wing_left_fin_out", 32.9f, 16.3f, 1.5f, 32.8f, 16.3f, 0.7f);
        spot(WingStyle.PUFFER, Kind.SKIN, "wing_left_mouth", 20.7f, 28.5f, -0.5f, 20.7f, 28.5f, -0.5f);
        spot(WingStyle.PUFFER, Kind.SKIN, "wing_left_fish", 20.7f, 19.5f, 11.5f, 20.7f, 19.5f, 11.5f);
        spot(WingStyle.PUFFER, Kind.SKIN, "wing_left_body", 20.7f, 19.5f, -5.0f, 20.7f, 19.5f, -5.0f);
        spot(WingStyle.SCAFFOLD, Kind.LEAD, "wing_left_tip_lead", 46.0f, 26.2f, 5.0f, 45.7f, 26.6f, 9.6f);
        spot(WingStyle.SCAFFOLD, Kind.TIP, "wing_left_bucket", 39.2f, 2.6f, 5.0f, 40.4f, 3.4f, 6.9f);
        spot(WingStyle.SCAFFOLD, Kind.SKIN, "wing_left_tip_low", 39.2f, 13.2f, 5.0f, 38.7f, 13.7f, 8.6f);
        spot(WingStyle.SCAFFOLD, Kind.SKIN, "wing_left_tip", 30.6f, 31.8f, 5.0f, 30.5f, 32.4f, 7.5f);
        spot(WingStyle.SCAFFOLD, Kind.SKIN, "wing_left_plank", 23.8f, 17.8f, 5.0f, 23.1f, 19.8f, 0.9f);
        spot(WingStyle.SCAFFOLD, Kind.SKIN, "wing_left_mid", 18.0f, 7.4f, 5.0f, 18.1f, 7.8f, 6.5f);
    }

    enum Kind {LEAD, TIP, SKIN}

    record Spot(WingStyle style, Kind kind, String bone, Vector3f rest, Vector3f soar) {
    }

    private static void spot(WingStyle style, Kind kind, String bone, float x, float y, float z, float soarX, float soarY, float soarZ) {
        List<Spot> spots = SPOTS.computeIfAbsent(style, s -> new ArrayList<>());
        spots.add(new Spot(style, kind, bone, new Vector3f(-x, y, z).div(16), new Vector3f(-soarX, soarY, soarZ).div(16)));
        spots.add(new Spot(style, kind, bone.replace("left", "right"), new Vector3f(x, y, z).div(16), new Vector3f(soarX, soarY, soarZ).div(16)));
    }

    static class Flyer {
        private final Map<Spot, Vec3> offsets = new LinkedHashMap<>();
        private final Map<Spot, Double> carried = new HashMap<>();
        private Map<Spot, Vec3> now = Map.of(), before = Map.of();
        private Vec3 base = Vec3.ZERO;
        private int seen = Integer.MIN_VALUE / 2, ticked, flap, turn;

        void mark(WingStyle style, String bone, Matrix4f pose) {
            for (Spot s : SPOTS.get(style)) {
                if (s.bone.equals(bone)) offsets.put(s, base.add(new Vec3(pose.transformPosition(s.rest, new Vector3f()))));
            }
        }

        private void soar(AbstractClientPlayer p, WingsItem wings, WingCustomization custom) {
            float opened = Mth.clamp(p.getFallFlyingTicks() * p.getFallFlyingTicks() / 100f, 0f, 1f);
            Matrix4f body = new Matrix4f()
                    .rotateY((180f - p.yBodyRot) * Mth.DEG_TO_RAD)
                    .rotateX(opened * (-90f - p.getViewXRot(1)) * Mth.DEG_TO_RAD);
            Vec3 look = p.getViewVector(1), v = p.getDeltaMovementLerped(1);
            double flat = Math.sqrt(v.horizontalDistanceSqr() * look.horizontalDistanceSqr());
            if (flat > 0) {
                double slip = Math.acos(Mth.clamp((v.x * look.x + v.z * look.z) / flat, -1, 1));
                body.rotateY((float) (Math.signum(v.x * look.z - v.z * look.x) * slip));
            }
            float scale = 0.9375f * p.getScale();
            body.scale(scale * wings.span() / wings.style.wingspan, scale, scale);
            offsets.clear();
            for (Spot s : SPOTS.get(wings.style)) {
                if (s.bone.contains("left")) offsets.put(s, new Vec3(body.transformPosition(s.soar, new Vector3f())));
            }
            if (custom.oneWinged()) return;
            for (Spot s : SPOTS.get(custom.chimeraStyle().orElse(wings.style))) {
                if (s.bone.contains("right")) offsets.put(s, new Vec3(body.transformPosition(s.soar, new Vector3f())));
            }
        }
    }

    @SubscribeEvent
    static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) inWorld = true;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) inWorld = false;
    }

    static Flyer capture(LivingEntity entity, PoseStack pose, float partialTick) {
        if (!inWorld || !(entity instanceof AbstractClientPlayer p) || !p.isFallFlying() || IrisCompat.shadowPass()) return null;
        // vanilla's glide slip angle takes acos of values just over 1, which turns the whole pose into NaN for a frame
        if (!pose.last().pose().isFinite()) return null;
        Flyer f = FLYERS.computeIfAbsent(p, k -> new Flyer());
        f.seen = ticks;
        f.base = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(p.getPosition(partialTick));
        f.offsets.clear();
        return f;
    }

    static void tick(Minecraft mc) {
        ticks++;
        double density = SkyborneWingsConfig.TRAIL_DENSITY.get() * switch (mc.options.particles().get()) {
            case ALL -> 1.0;
            case DECREASED -> 0.5;
            case MINIMAL -> 0.0;
        };
        if (!SkyborneWingsConfig.TRAILS.get() || density == 0) return;
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        for (AbstractClientPlayer p : mc.level.players()) {
            if (!p.isFallFlying() || camera.distanceToSqr(p.position()) > RANGE * RANGE) continue;
            ItemStack stack = drawn(p);
            if (stack.getItem() instanceof WingsItem wings) trail(mc, p, wings, stack, density);
        }
    }

    private static ItemStack drawn(AbstractClientPlayer p) {
        ICuriosItemHandler inv = CuriosApi.getCuriosInventory(p).orElse(null);
        if (inv == null) return ItemStack.EMPTY;
        for (ICurioStacksHandler slot : inv.getCurios().values()) {
            for (int i = 0; i < slot.getSlots(); i++) {
                ItemStack stack = slot.getCosmeticStacks().getStackInSlot(i);
                if (stack.isEmpty() && slot.getRenders().size() > i && slot.getRenders().get(i)) stack = slot.getStacks().getStackInSlot(i);
                if (stack.getItem() instanceof WingsItem) return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void trail(Minecraft mc, AbstractClientPlayer p, WingsItem wings, ItemStack stack, double density) {
        Flyer f = FLYERS.computeIfAbsent(p, k -> new Flyer());
        if (ticks - f.seen > 2) f.soar(p, wings, stack.getOrDefault(SkyborneWings.CUSTOMIZATION, WingCustomization.NONE));
        Vec3 body = p.position();
        f.before = f.ticked == ticks - 1 ? f.now : Map.of();
        f.ticked = ticks;
        f.now = new LinkedHashMap<>();
        f.offsets.forEach((s, o) -> f.now.put(s, o.add(body)));

        Vec3 motion = body.subtract(p.xOld, p.yOld, p.zOld);
        double speed = motion.length();
        List<Spot> all = List.copyOf(f.now.keySet());
        int flap = p.getData(SkyborneWings.FLIGHT).flapTicks;
        if (flap > f.flap) {
            Vec3 push = motion.scale(0.3).add(0, -0.05, 0);
            scatter(mc, f, body, all, true, BURST_TRAILS * density, push, 0.1);
            scatter(mc, f, body, all, false, switch (wings.style) {
                case STUBS -> 1;
                case HENS -> 28 * density;
                default -> BURST_SPARKS * density;
            }, push, 0.1);
        }
        f.flap = flap;

        boolean dive = p.getXRot() > 35, climb = p.getXRot() < -25;
        boolean hover = !dive && !climb && speed < WingsItem.HOVER_THRESHOLD;
        if (!hover && speed < MIN_SPEED) return;
        double sparks = hover ? 0.2 : dive && speed > FAST_DIVE ? 0.9 : 0.08;
        Vec3 push = hover ? new Vec3(0, -0.12, 0) : Vec3.ZERO;
        scatter(mc, f, body, all, false, sparks * density, push, 0);
        List<Spot> tips = all.stream().filter(s -> s.kind == Kind.LEAD || s.kind == Kind.TIP && !dive).toList();
        if (hover) {
            String side = f.turn % 2 == 0 ? "left" : "right";
            List<Spot> near = tips.stream().filter(s -> s.bone.contains(side)).toList();
            int n = Mth.floor(HOVER_TRAILS * density + mc.level.random.nextFloat());
            for (int i = 0; i < n; i++) {
                if (!near.isEmpty()) drop(mc, f, body, near.get((f.turn / 2 + i) % near.size()), true, 1, push, 0);
            }
            if (n > 0) f.turn++;
        } else {
            lay(mc, f, body, tips, density * (climb ? 1.25 : 1), (BUDGET - sparks) * density);
        }
    }

    private static void lay(Minecraft mc, Flyer f, Vec3 body, List<Spot> tips, double density, double budget) {
        double[] steps = new double[tips.size()];
        double total = 0;
        for (int i = 0; i < steps.length; i++) {
            Spot s = tips.get(i);
            double moved = f.now.get(s).distanceTo(f.before.getOrDefault(s, f.now.get(s)));
            steps[i] = moved * density / (WingParticle.GAP.get(s.style).blocks() * (s.kind == Kind.LEAD ? 1 : TIP_GAP));
            total += steps[i];
        }
        double squeeze = Math.min(1, budget / Math.max(1e-6, total));
        for (int i = 0; i < steps.length; i++) {
            Spot s = tips.get(i);
            double step = steps[i] * squeeze, start = f.carried.getOrDefault(s, (double) i / steps.length);
            double jitter = WingParticle.GAP.get(s.style).jitter();
            for (int k = 1; k <= start + step; k++) {
                double t = (k - start + jitter * (mc.level.random.nextDouble() * 2 - 1)) / step;
                drop(mc, f, body, s, true, Mth.clamp(t, 0, 1), Vec3.ZERO, 0);
            }
            f.carried.put(s, Mth.frac(start + step));
        }
    }

    private static void scatter(Minecraft mc, Flyer f, Vec3 body, List<Spot> spots, boolean trail, double count, Vec3 push, double out) {
        RandomSource random = mc.level.random;
        int n = Mth.floor(count + random.nextFloat());
        for (int i = 0; i < n && !spots.isEmpty(); i++) {
            Spot s = spots.get(trail ? (ticks + i) % spots.size() : random.nextInt(spots.size()));
            drop(mc, f, body, s, trail, (i + random.nextFloat()) / n, push, out);
        }
    }

    private static void drop(Minecraft mc, Flyer f, Vec3 body, Spot s, boolean trail, double t, Vec3 push, double out) {
        RandomSource random = mc.level.random;
        Vec3 end = f.now.get(s);
        Vec3 at = f.before.getOrDefault(s, end).lerp(end, t);
        if (mc.options.getCameraType().isFirstPerson() && inFace(mc.getCameraEntity(), at)) return;
        double kick = (trail ? WingParticle.TRAIL : WingParticle.SPARK).get(s.style).kick();
        Vec3 v = push.add(new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(kick));
        if (out > 0) v = v.add(end.subtract(body).normalize().scale(out + kick));
        mc.particleEngine.createParticle(SkyborneWings.particle(s.style, trail ? "trail" : "spark"), at.x, at.y, at.z, v.x, v.y, v.z);
    }

    private static boolean inFace(Entity camera, Vec3 at) {
        Vec3 rel = at.subtract(camera.getEyePosition());
        Vec3 motion = camera.position().subtract(camera.xOld, camera.yOld, camera.zOld);
        double along = Mth.clamp(rel.dot(motion) / Math.max(1e-6, motion.lengthSqr()), 0, 1);
        return rel.distanceToSqr(motion.scale(along)) < 1;
    }
}
