package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.WingStyle;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public class WingParticle extends TextureSheetParticle {
    static final int SHADER_GLOW = 13;

    record Look(float size, float endScale, int lifetime, float gravity, float drag, float sway, float spin, float speed, float pull,
                float opacity, float fadeOut, int glow, int frames, int randomFirstFrame, double gap, double gapJitter) {
        static final Codec<Look> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.FLOAT.fieldOf("size").forGetter(Look::size),
                Codec.FLOAT.optionalFieldOf("end_scale", 1f).forGetter(Look::endScale),
                ExtraCodecs.POSITIVE_INT.fieldOf("lifetime").forGetter(Look::lifetime),
                Codec.FLOAT.optionalFieldOf("gravity", 0f).forGetter(Look::gravity),
                Codec.FLOAT.optionalFieldOf("drag", 0.9f).forGetter(Look::drag),
                Codec.FLOAT.optionalFieldOf("sway", 0f).forGetter(Look::sway),
                Codec.FLOAT.optionalFieldOf("spin", 0f).forGetter(Look::spin),
                Codec.FLOAT.optionalFieldOf("speed", 0f).forGetter(Look::speed),
                Codec.FLOAT.optionalFieldOf("pull", 0f).forGetter(Look::pull),
                Codec.FLOAT.optionalFieldOf("opacity", 1f).forGetter(Look::opacity),
                Codec.FLOAT.optionalFieldOf("fade_out", 0.3f).forGetter(Look::fadeOut),
                Codec.intRange(0, 15).optionalFieldOf("glow", 0).forGetter(Look::glow),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("frames", 0).forGetter(Look::frames),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("random_first_frame", 0).forGetter(Look::randomFirstFrame),
                Codec.DOUBLE.optionalFieldOf("gap", 0.4).forGetter(Look::gap),
                Codec.DOUBLE.optionalFieldOf("gap_jitter", 0.15).forGetter(Look::gapJitter)
        ).apply(i, Look::new));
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
        lifetime = Math.round(look.lifetime * Mth.randomBetween(random, 0.75f, 1.25f));
        quadSize = look.size * Mth.randomBetween(random, 0.85f, 1.15f);
        gravity = look.gravity;
        friction = look.drag;
        hasPhysics = look.gravity > 0;
        alpha = look.opacity;
        glow = shaders ? Math.min(look.glow, SHADER_GLOW) : look.glow;
        phase = random.nextFloat() * Mth.TWO_PI;
        spin = random.nextBoolean() ? look.spin : -look.spin;
        if (look.spin != 0) roll = oRoll = phase;
        firstFrame = random.nextInt(look.randomFirstFrame + 1);
        if (look.frames > 1) animate();
        else pickSprite(sprites);
    }

    static void register(RegisterParticleProvidersEvent event) {
        for (WingStyle style : WingStyle.values()) {
            event.registerSpriteSet(SkyborneWings.particle(style, "trail"), sprites -> (type, level, x, y, z, xd, yd, zd) -> {
                WingTrails.Trail file = WingTrails.TRAILS.get(style);
                return file == null ? null : new WingParticle(file.trail(), sprites, level, x, y, z, xd, yd, zd);
            });
            event.registerSpriteSet(SkyborneWings.particle(style, "spark"), sprites -> (type, level, x, y, z, xd, yd, zd) -> {
                WingTrails.Trail file = WingTrails.TRAILS.get(style);
                return file == null ? null : new WingParticle(file.spark(), sprites, level, x, y, z, xd, yd, zd);
            });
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
        alpha = look.opacity * Mth.clamp((1f - (float) age / lifetime) / look.fadeOut, 0f, 1f);
        if (look.frames > 1) animate();
    }

    @Override
    public float getQuadSize(float partialTick) {
        return quadSize * Mth.lerp(Math.min(1f, (age + partialTick) / lifetime), 1f, look.endScale);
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
