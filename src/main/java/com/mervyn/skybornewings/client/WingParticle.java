package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.WingStyle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import java.util.EnumMap;
import java.util.Map;

public class WingParticle extends TextureSheetParticle {
    static final Map<WingStyle, Look> TRAIL = new EnumMap<>(WingStyle.class);
    static final Map<WingStyle, Look> SPARK = new EnumMap<>(WingStyle.class);
    static final Map<WingStyle, Gap> GAP = new EnumMap<>(WingStyle.class);

    static {
        TRAIL.put(WingStyle.AETHER, new Look(0.09f, 2.6f, 24, -0.04f, 0.92f, 0f, 0f, 0.015f, 0f, 0.65f, 0.7f, 0, 4, 0));
        GAP.put(WingStyle.AETHER, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.AETHER, new Look(0.10f, 0.7f, 14, 0.6f, 0.96f, 0f, 0f, 0.12f, 0f, 1f, 0.05f, 15, 3, 0));
        TRAIL.put(WingStyle.ANGELIC, new Look(0.08f, 0.8f, 26, 0f, 0.8f, 0f, 0f, 0.01f, 0f, 0.9f, 0.5f, 12, 3, 0));
        GAP.put(WingStyle.ANGELIC, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.ANGELIC, new Look(0.16f, 1f, 60, 0.06f, 0.9f, 0.004f, 0.05f, 0.07f, 0f, 1f, 0.2f, 0, 0, 0));
        TRAIL.put(WingStyle.FAE, new Look(0.16f, 1f, 30, 0.04f, 0.9f, 0f, 0f, 0.02f, 0f, 1f, 0.4f, 15, 4, 0));
        GAP.put(WingStyle.FAE, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.FAE, new Look(0.11f, 0.8f, 26, 0.02f, 0.88f, 0f, 0.07f, 0.08f, 0f, 1f, 0.3f, 15, 3, 0));
        TRAIL.put(WingStyle.DRAGON, new Look(0.10f, 0.8f, 24, -0.05f, 0.93f, 0f, 0f, 0.015f, 0f, 1f, 0.3f, 15, 3, 0));
        GAP.put(WingStyle.DRAGON, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.DRAGON, new Look(0.15f, 2.0f, 28, -0.06f, 0.92f, 0f, 0f, 0.06f, 0f, 0.9f, 0.5f, 0, 4, 0));
        TRAIL.put(WingStyle.PHOENIX, new Look(0.11f, 0.5f, 20, -0.09f, 0.92f, 0f, 0f, 0.015f, 0f, 1f, 0.3f, 15, 4, 1));
        GAP.put(WingStyle.PHOENIX, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.PHOENIX, new Look(0.14f, 0.8f, 36, 0.05f, 0.9f, 0.004f, 0.05f, 0.07f, 0f, 1f, 0.2f, 15, 3, 0));
        TRAIL.put(WingStyle.VOID, new Look(0.12f, 0.2f, 30, 0f, 0.8f, 0f, 0.01f, 0.01f, 0f, 1f, 0.2f, 8, 0, 0));
        GAP.put(WingStyle.VOID, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.VOID, new Look(0.15f, 0.8f, 30, 0f, 0.85f, 0f, 0.1f, 0.2f, 0.02f, 1f, 0.2f, 15, 0, 0));
        TRAIL.put(WingStyle.SKELETAL, new Look(0.15f, 1.4f, 30, -0.04f, 0.92f, 0.004f, 0f, 0.01f, 0f, 0.55f, 0.6f, 9, 4, 0));
        GAP.put(WingStyle.SKELETAL, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.SKELETAL, new Look(0.10f, 1f, 24, 0.5f, 0.97f, 0f, 0.2f, 0.08f, 0f, 1f, 0.1f, 0, 0, 0));
        TRAIL.put(WingStyle.CYBER, new Look(0.11f, 1f, 18, 0f, 0.7f, 0f, 0f, 0f, 0f, 1f, 0.3f, 15, 3, 0));
        GAP.put(WingStyle.CYBER, new Gap(0.55, 0));
        SPARK.put(WingStyle.CYBER, new Look(0.08f, 1f, 12, 0f, 0.72f, 0f, 0f, 0.35f, 0f, 1f, 0.05f, 15, 0, 0));
        TRAIL.put(WingStyle.HRMM, new Look(0.11f, 0.8f, 24, -0.03f, 0.9f, 0f, 0f, 0.015f, 0f, 1f, 0.3f, 12, 3, 0));
        GAP.put(WingStyle.HRMM, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.HRMM, new Look(0.15f, 1.3f, 26, -0.04f, 0.9f, 0f, 0f, 0.06f, 0f, 1f, 0.3f, 0, 4, 0));
        TRAIL.put(WingStyle.HENS, new Look(0.13f, 1f, 80, 0.05f, 0.84f, 0.018f, -0.15f, 0.06f, 0f, 1f, 0.12f, 0, 0, 0));
        GAP.put(WingStyle.HENS, new Gap(1.8, 0.45));
        SPARK.put(WingStyle.HENS, new Look(0.22f, 1f, 120, 0.07f, 0.82f, 0.02f, -0.15f, 0.24f, 0f, 1f, 0.12f, 0, 0, 0));
        TRAIL.put(WingStyle.BARN, new Look(0.09f, 0.9f, 28, 0.15f, 0.92f, 0f, 0f, 0.015f, 0f, 1f, 0.3f, 0, 0, 0));
        GAP.put(WingStyle.BARN, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.BARN, new Look(0.12f, 1f, 26, 0.5f, 0.96f, 0f, 0.2f, 0.10f, 0f, 1f, 0.1f, 0, 0, 0));
        TRAIL.put(WingStyle.STUBS, new Look(0.07f, 0.8f, 18, 0.5f, 0.97f, 0f, 0f, 0.03f, 0f, 1f, 0.2f, 0, 2, 0));
        GAP.put(WingStyle.STUBS, new Gap(0.9, 0.15));
        SPARK.put(WingStyle.STUBS, new Look(0.14f, 1f, 80, 0.03f, 0.88f, 0.005f, 0.04f, 0.03f, 0f, 1f, 0.2f, 0, 0, 0));
        TRAIL.put(WingStyle.LAUNDRY, new Look(0.09f, 1f, 22, 0.6f, 0.98f, 0f, 0f, 0.01f, 0f, 0.9f, 0.1f, 0, 3, 0));
        GAP.put(WingStyle.LAUNDRY, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.LAUNDRY, new Look(0.13f, 1.2f, 40, -0.03f, 0.9f, 0.004f, 0f, 0.06f, 0f, 1f, 0.05f, 0, 4, 0));
        TRAIL.put(WingStyle.PUFFER, new Look(0.09f, 1f, 26, -0.05f, 0.9f, 0.003f, 0f, 0.015f, 0f, 0.9f, 0.2f, 0, 3, 0));
        GAP.put(WingStyle.PUFFER, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.PUFFER, new Look(0.18f, 1.4f, 20, -0.02f, 0.88f, 0f, 0f, 0.05f, 0f, 1f, 0.05f, 0, 4, 0));
        TRAIL.put(WingStyle.SCAFFOLD, new Look(0.10f, 1f, 28, 0.12f, 0.92f, 0f, 0.03f, 0.015f, 0f, 1f, 0.3f, 0, 0, 0));
        GAP.put(WingStyle.SCAFFOLD, new Gap(0.4, 0.15));
        SPARK.put(WingStyle.SCAFFOLD, new Look(0.12f, 1f, 26, 0.45f, 0.96f, 0f, 0.15f, 0.09f, 0f, 1f, 0.1f, 0, 0, 0));
    }

    static final int SHADER_GLOW = 13;

    record Look(float size, float end, int life, float gravity, float drag, float sway, float spin, float kick, float pull,
                float alpha, float fade, int glow, int frames, int lateStart) {
    }

    record Gap(double blocks, double jitter) {
    }

    private final Look look;
    private final SpriteSet sprites;
    private final double homeX, homeY, homeZ;
    private final float phase, spin;
    private final int firstFrame, glow;
    private final boolean shaders = IrisCompat.shadersOn();

    WingParticle(Look look, SpriteSet sprites, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z);
        this.look = look;
        this.sprites = sprites;
        homeX = x;
        homeY = y;
        homeZ = z;
        setParticleSpeed(xd, yd, zd);
        lifetime = Math.round(look.life * Mth.randomBetween(random, 0.75f, 1.25f));
        quadSize = look.size * Mth.randomBetween(random, 0.85f, 1.15f);
        gravity = look.gravity;
        friction = look.drag;
        hasPhysics = look.gravity > 0;
        alpha = look.alpha;
        glow = shaders ? Math.min(look.glow, SHADER_GLOW) : look.glow;
        phase = random.nextFloat() * Mth.TWO_PI;
        spin = random.nextBoolean() ? look.spin : -look.spin;
        if (look.spin != 0) roll = oRoll = phase;
        firstFrame = random.nextInt(look.lateStart + 1);
        if (look.frames > 0) animate();
        else pickSprite(sprites);
    }

    static void register(RegisterParticleProvidersEvent event) {
        for (WingStyle style : WingStyle.values()) {
            event.registerSpriteSet(SkyborneWings.particle(style, "trail"), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                    new WingParticle(TRAIL.get(style), sprites, level, x, y, z, xd, yd, zd));
            event.registerSpriteSet(SkyborneWings.particle(style, "spark"), sprites -> (type, level, x, y, z, xd, yd, zd) ->
                    new WingParticle(SPARK.get(style), sprites, level, x, y, z, xd, yd, zd));
        }
    }

    private void animate() {
        setSprite(sprites.get(Math.min(firstFrame + age * (look.frames - firstFrame) / lifetime, look.frames - 1), look.frames - 1));
    }

    @Override
    public void tick() {
        xd += (homeX - x) * look.pull + Mth.cos(age * 0.25f + phase) * look.sway;
        yd += (homeY - y) * look.pull;
        zd += (homeZ - z) * look.pull + Mth.sin(age * 0.25f + phase) * look.sway;
        super.tick();
        oRoll = roll;
        if (!onGround) roll += look.spin < 0 ? spin * Mth.cos(age * 0.25f + phase) : spin;
        alpha = look.alpha * Mth.clamp((1f - (float) age / lifetime) / look.fade, 0f, 1f);
        if (look.frames > 0) animate();
    }

    @Override
    public float getQuadSize(float partialTick) {
        return quadSize * Mth.lerp(Math.min(1f, (age + partialTick) / lifetime), 1f, look.end);
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = super.getLightColor(partialTick);
        return LightTexture.pack(Math.max(LightTexture.block(light), glow), shaders ? LightTexture.sky(light) : Math.max(LightTexture.sky(light), glow));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
