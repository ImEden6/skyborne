package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.SkyborneWingsConfig;
import com.mervyn.skybornewings.WingStyle;
import com.mervyn.skybornewings.WingsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

import java.util.EnumMap;
import java.util.Map;

public class WingRenderer extends GeoArmorRenderer<WingsItem> {
    private static final Map<WingStyle, WingRenderer> BY_STYLE = new EnumMap<>(WingStyle.class);
    private static final float EMBER = 0.45f;
    private static final String[] LEFT = {"wing_left_root"};
    private static final String[] RIGHT = {"wing_right_root"};

    final WingStyle style;
    final ResourceLocation full, frame, dyeable, glow;
    boolean hideLeft, hideRight;
    WingTrails.Flyer flyer;

    public static WingRenderer of(WingStyle style) {
        return BY_STYLE.computeIfAbsent(style, WingRenderer::new);
    }

    private WingRenderer(WingStyle style) {
        super(new Model(style));
        this.style = style;
        String base = "textures/armor/" + style.itemId();
        full = SkyborneWings.id(base + ".png");
        frame = SkyborneWings.id(base + "_frame.png");
        dyeable = SkyborneWings.id(base + "_dyeable.png");
        glow = SkyborneWings.id(base + "_glowmask.png");
        addRenderLayer(new DyeLayer(this));
        if (style == WingStyle.PHOENIX) addRenderLayer(new EmberLayer(this, SkyborneWings.id(base + "_ember.png")));
        addRenderLayer(new GlowLayer(this, glow, 1f));
    }

    public static int dyeColor(ItemStack stack, int fallback) {
        if (stack.getHoverName().getString().equals("jeb_")) {
            long t = System.currentTimeMillis() / 50;
            int n = DyeColor.values().length;
            int a = (int) (t / 25 % n), b = (a + 1) % n;
            float f = (t % 25) / 25f;
            int ca = DyeColor.byId(a).getTextureDiffuseColor(), cb = DyeColor.byId(b).getTextureDiffuseColor();
            return FastColor.ARGB32.lerp(f, ca, cb);
        }
        return DyedItemColor.getOrDefault(stack, fallback);
    }

    static boolean dyed(ItemStack stack) {
        return stack != null && (stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR)
                || stack.getHoverName().getString().equals("jeb_"));
    }

    // GeckoLib's own id overflows from entity id 512 up, so everyone in the same wings would share one animation
    @Override
    public long getInstanceId(WingsItem item) {
        return -1L - ((long) getCurrentEntity().getId() * WingStyle.values().length + style.ordinal());
    }

    @Override
    public ResourceLocation getTextureLocation(WingsItem item) {
        return dyed(getCurrentStack()) ? frame : full;
    }

    @Override
    public RenderType getRenderType(WingsItem item, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        return style.translucent ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public Color getRenderColor(WingsItem item, float partialTick, int light) {
        return Color.WHITE;
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
        super.applyBoneVisibilityBySlot(slot);
        for (String b : LEFT) model.getBone(b).ifPresent(bone -> bone.setHidden(hideLeft));
        for (String b : RIGHT) model.getBone(b).ifPresent(bone -> bone.setHidden(hideRight));
    }

    @Override
    public void applyRenderLayersForBone(PoseStack pose, WingsItem item, GeoBone bone, RenderType type, MultiBufferSource buffers,
                                         VertexConsumer buffer, float partialTick, int light, int overlay) {
        if (flyer != null && !bone.isHidden()) flyer.mark(style, bone.getName(), pose.last().pose());
        super.applyRenderLayersForBone(pose, item, bone, type, buffers, buffer, partialTick, light, overlay);
    }

    private static class Model extends GeoModel<WingsItem> {
        private final ResourceLocation geo, anim, tex;

        Model(WingStyle style) {
            geo = SkyborneWings.id("geo/" + style.itemId() + ".geo.json");
            anim = SkyborneWings.id("animations/" + style.itemId() + ".animation.json");
            tex = SkyborneWings.id("textures/armor/" + style.itemId() + ".png");
        }

        @Override
        public ResourceLocation getModelResource(WingsItem item) {
            return geo;
        }

        @Override
        public ResourceLocation getTextureResource(WingsItem item) {
            return tex;
        }

        @Override
        public ResourceLocation getAnimationResource(WingsItem item) {
            return anim;
        }
    }

    private static class DyeLayer extends GeoRenderLayer<WingsItem> {
        private final WingRenderer owner;

        DyeLayer(WingRenderer owner) {
            super(owner);
            this.owner = owner;
        }

        @Override
        public void render(PoseStack pose, WingsItem item, BakedGeoModel model, RenderType type, MultiBufferSource buffers,
                           VertexConsumer buffer, float partialTick, int light, int overlay) {
            ItemStack stack = owner.getCurrentStack();
            if (!dyed(stack)) return;
            RenderType dyeType = owner.getRenderType(item, owner.dyeable, buffers, partialTick);
            int color = FastColor.ARGB32.opaque(dyeColor(stack, owner.style.tint));
            owner.reRender(model, pose, buffers, item, dyeType, buffers.getBuffer(dyeType), partialTick, light, overlay, color);
        }
    }

    private static class GlowLayer extends GeoRenderLayer<WingsItem> {
        final WingRenderer owner;
        private final ResourceLocation texture;
        private final float strength;

        GlowLayer(WingRenderer owner, ResourceLocation texture, float strength) {
            super(owner);
            this.owner = owner;
            this.texture = texture;
            this.strength = strength;
        }

        int color(boolean additive, double glow) {
            int c = (int) (Math.min(glow, 1) * 255);
            return additive ? FastColor.ARGB32.color(200, c, c, c)
                    : FastColor.ARGB32.color((int) (glow < 1 ? glow * 200 : 200 + (glow - 1) * 55), 0xFFFFFF);
        }

        @Override
        public void render(PoseStack pose, WingsItem item, BakedGeoModel model, RenderType type, MultiBufferSource buffers,
                           VertexConsumer buffer, float partialTick, int light, int overlay) {
            if (!SkyborneWingsConfig.GLOW.get()) return;
            boolean additive = SkyborneWingsConfig.IRIS_ADDITIVE.get() && IrisCompat.shadersOn();
            RenderType glowType = additive ? RenderType.eyes(texture) : RenderType.entityTranslucentEmissive(texture);
            for (double glow = SkyborneWingsConfig.GLOW_INTENSITY.get() * strength; glow > 0; glow = additive ? glow - 1 : 0) {
                owner.reRender(model, pose, buffers, item, glowType, buffers.getBuffer(glowType), partialTick,
                        0xF000F0, OverlayTexture.NO_OVERLAY, color(additive, glow));
            }
        }
    }

    private static class EmberLayer extends GlowLayer {
        EmberLayer(WingRenderer owner, ResourceLocation texture) {
            super(owner, texture, EMBER);
        }

        @Override
        int color(boolean additive, double glow) {
            int color = dyeColor(owner.getCurrentStack(), 0xE85C18);
            int strength = (int) (glow * 255);
            return additive ? FastColor.ARGB32.multiply(FastColor.ARGB32.opaque(color), FastColor.ARGB32.color(255, strength, strength, strength))
                    : FastColor.ARGB32.color(strength, color);
        }
    }
}
