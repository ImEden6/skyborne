package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.ParticleKind;
import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.SkyborneWingsConfig;
import com.mervyn.skybornewings.WingCustomization;
import com.mervyn.skybornewings.WingStyle;
import com.mervyn.skybornewings.WingsItem;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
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
import java.util.Locale;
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

    static final Map<WingStyle, Trail> TRAILS = new EnumMap<>(WingStyle.class);
    private static final Map<WingStyle, List<Spot>> SPOTS = new EnumMap<>(WingStyle.class);
    private static final Map<AbstractClientPlayer, Flyer> FLYERS = new WeakHashMap<>();
    private static boolean inWorld;
    private static int ticks;

    enum Kind implements StringRepresentable {
        LEAD, TIP, SKIN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    enum Side {
        LEFT, RIGHT
    }

    record Spot(WingStyle style, Side side, Kind kind, String bone, Vector3f rest, Vector3f soar) {
    }

    record Point(Kind kind, String bone, Vector3f rest, Vector3f soar) {
        static final Codec<Point> CODEC = RecordCodecBuilder.create(i -> i.group(
                StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(Point::kind),
                Codec.STRING.fieldOf("bone").forGetter(Point::bone),
                ExtraCodecs.VECTOR3F.fieldOf("rest").forGetter(Point::rest),
                ExtraCodecs.VECTOR3F.fieldOf("soar").forGetter(Point::soar)
        ).apply(i, Point::new));
    }

    record Trail(WingParticle.Look trail, WingParticle.Look spark, double burstSparks, boolean burstIgnoresDensity, List<Point> spots) {
        static final Codec<Trail> CODEC = RecordCodecBuilder.create(i -> i.group(
                WingParticle.Look.CODEC.fieldOf("trail").forGetter(Trail::trail),
                WingParticle.Look.CODEC.fieldOf("spark").forGetter(Trail::spark),
                Codec.DOUBLE.optionalFieldOf("burst_sparks", BURST_SPARKS).forGetter(Trail::burstSparks),
                Codec.BOOL.optionalFieldOf("burst_ignores_density", false).forGetter(Trail::burstIgnoresDensity),
                Point.CODEC.listOf().fieldOf("spots").forGetter(Trail::spots)
        ).apply(i, Trail::new));

        WingParticle.Look look(ParticleKind kind) {
            return kind == ParticleKind.TRAIL ? trail : spark;
        }
    }

    static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimpleJsonResourceReloadListener(new Gson(), "wing_trails") {
            @Override
            protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
                load(files);
            }
        });
    }

    private static void load(Map<ResourceLocation, JsonElement> files) {
        TRAILS.clear();
        SPOTS.clear();
        FLYERS.clear();
        for (WingStyle style : WingStyle.values()) {
            String file = "assets/skyborne_wings/wing_trails/" + style.key + ".json";
            JsonElement json = files.get(SkyborneWings.id(style.key));
            if (json == null) {
                SkyborneWings.LOGGER.error("No trail for the {} wings, {} is missing or unreadable", style.key, file);
                continue;
            }
            Trail.CODEC.parse(JsonOps.INSTANCE, json)
                    .ifError(e -> SkyborneWings.LOGGER.error("No trail for the {} wings, {} is broken: {}", style.key, file, e.message()))
                    .ifSuccess(trail -> {
                        TRAILS.put(style, trail);
                        SPOTS.put(style, spots(style, trail.spots));
                    });
        }
    }

    private static List<Spot> spots(WingStyle style, List<Point> points) {
        List<Spot> spots = new ArrayList<>();
        for (Point p : points) {
            Vector3f rest = p.rest, soar = p.soar;
            spots.add(new Spot(style, Side.LEFT, p.kind, p.bone, new Vector3f(-rest.x, rest.y, rest.z).div(16), new Vector3f(-soar.x, soar.y, soar.z).div(16)));
            spots.add(new Spot(style, Side.RIGHT, p.kind, p.bone.replace("left", "right"), new Vector3f(rest).div(16), new Vector3f(soar).div(16)));
        }
        return spots;
    }

    private static List<Spot> of(WingStyle style) {
        return SPOTS.getOrDefault(style, List.of());
    }

    static class Flyer {
        private final Map<Spot, Vec3> offsets = new LinkedHashMap<>();
        private final Map<Spot, Double> carried = new HashMap<>();
        private Map<Spot, Vec3> now = Map.of(), before = Map.of();
        private Vec3 base = Vec3.ZERO;
        private int seen = Integer.MIN_VALUE / 2, ticked, flap, turn;

        void mark(WingStyle style, String bone, Matrix4f pose) {
            for (Spot s : of(style)) {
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
            body.scale(scale);
            offsets.clear();
            for (Spot s : of(wings.style)) {
                if (s.side == Side.LEFT) offsets.put(s, place(body, s));
            }
            if (custom.oneWinged()) return;
            for (Spot s : of(custom.chimeraStyle().orElse(wings.style))) {
                if (s.side == Side.RIGHT) offsets.put(s, place(body, s));
            }
        }
    }

    private static Vec3 place(Matrix4f body, Spot s) {
        return new Vec3(body.transformPosition(s.soar.mul(WingsItem.stretch(s.style), 1, 1, new Vector3f())));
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
            if (!p.isFallFlying() || WingsItem.wet(p) || camera.distanceToSqr(p.position()) > RANGE * RANGE) continue;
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
            scatter(mc, f, body, all, ParticleKind.TRAIL, BURST_TRAILS * density, push, 0.1);
            Trail own = TRAILS.get(wings.style);
            double burst = own == null ? BURST_SPARKS : own.burstSparks;
            scatter(mc, f, body, all, ParticleKind.SPARK, own != null && own.burstIgnoresDensity ? burst : burst * density, push, 0.1);
        }
        f.flap = flap;

        boolean dive = p.getXRot() > 35, climb = p.getXRot() < -25;
        boolean hover = !dive && !climb && speed < WingsItem.hoverSpeed();
        if (!hover && speed < MIN_SPEED) return;
        double sparks = hover ? 0.2 : dive && speed > FAST_DIVE ? 0.9 : 0.08;
        Vec3 push = hover ? new Vec3(0, -0.12, 0) : Vec3.ZERO;
        scatter(mc, f, body, all, ParticleKind.SPARK, sparks * density, push, 0);
        List<Spot> tips = all.stream().filter(s -> s.kind == Kind.LEAD || s.kind == Kind.TIP && !dive).toList();
        if (hover) {
            Side side = f.turn % 2 == 0 ? Side.LEFT : Side.RIGHT;
            List<Spot> near = tips.stream().filter(s -> s.side == side).toList();
            int n = Mth.floor(HOVER_TRAILS * density + mc.level.random.nextFloat());
            for (int i = 0; i < n; i++) {
                if (!near.isEmpty()) drop(mc, f, body, near.get((f.turn / 2 + i) % near.size()), ParticleKind.TRAIL, 1, push, 0);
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
            steps[i] = moved * density / (TRAILS.get(s.style).trail.gap() * (s.kind == Kind.LEAD ? 1 : TIP_GAP));
            total += steps[i];
        }
        double squeeze = Math.min(1, budget / Math.max(1e-6, total));
        for (int i = 0; i < steps.length; i++) {
            Spot s = tips.get(i);
            double step = steps[i] * squeeze, start = f.carried.getOrDefault(s, (double) i / steps.length);
            double jitter = TRAILS.get(s.style).trail.gapJitter();
            for (int k = 1; k <= start + step; k++) {
                double t = (k - start + jitter * (mc.level.random.nextDouble() * 2 - 1)) / step;
                drop(mc, f, body, s, ParticleKind.TRAIL, Mth.clamp(t, 0, 1), Vec3.ZERO, 0);
            }
            f.carried.put(s, Mth.frac(start + step));
        }
    }

    private static void scatter(Minecraft mc, Flyer f, Vec3 body, List<Spot> spots, ParticleKind kind, double count, Vec3 push, double out) {
        RandomSource random = mc.level.random;
        int n = Mth.floor(count + random.nextFloat());
        for (int i = 0; i < n && !spots.isEmpty(); i++) {
            Spot s = spots.get(kind == ParticleKind.TRAIL ? (ticks + i) % spots.size() : random.nextInt(spots.size()));
            drop(mc, f, body, s, kind, (i + random.nextFloat()) / n, push, out);
        }
    }

    private static void drop(Minecraft mc, Flyer f, Vec3 body, Spot s, ParticleKind kind, double t, Vec3 push, double out) {
        RandomSource random = mc.level.random;
        Vec3 end = f.now.get(s);
        Vec3 at = f.before.getOrDefault(s, end).lerp(end, t);
        if (mc.options.getCameraType().isFirstPerson() && inFace(mc.getCameraEntity(), at)) return;
        double kick = TRAILS.get(s.style).look(kind).speed();
        Vec3 v = push.add(new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(kick));
        if (out > 0) v = v.add(end.subtract(body).normalize().scale(out + kick));
        mc.particleEngine.createParticle(SkyborneWings.particle(s.style, kind), at.x, at.y, at.z, v.x, v.y, v.z);
    }

    private static boolean inFace(Entity camera, Vec3 at) {
        Vec3 rel = at.subtract(camera.getEyePosition());
        Vec3 motion = camera.position().subtract(camera.xOld, camera.yOld, camera.zOld);
        double along = Mth.clamp(rel.dot(motion) / Math.max(1e-6, motion.lengthSqr()), 0, 1);
        return rel.distanceToSqr(motion.scale(along)) < 1;
    }
}
