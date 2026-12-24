package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.WingCustomization;
import com.mervyn.skybornewings.WingsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class WingCurioRenderer implements ICurioRenderer {
    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext ctx, PoseStack pose,
            RenderLayerParent<T, M> parent, MultiBufferSource buffers, int light,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(stack.getItem() instanceof WingsItem wings) || !(parent.getModel() instanceof HumanoidModel<?> humanoid)) return;
        LivingEntity entity = ctx.entity();
        WingCustomization custom = stack.getOrDefault(SkyborneWings.CUSTOMIZATION, WingCustomization.NONE);

        pose.pushPose();
        pose.scale(wings.span() / wings.style.wingspan, 1f, 1f);
        WingTrails.Flyer flyer = WingTrails.capture(entity, pose, partialTicks);
        WingRenderer main = WingRenderer.of(wings.style);
        main.hideLeft = false;
        main.hideRight = custom.oneWinged() || custom.chimera().isPresent();
        draw(main, entity, stack, humanoid, pose, light, flyer);
        main.hideRight = false;
        if (!custom.oneWinged()) {
            custom.chimeraStyle().ifPresent(other -> {
                WingRenderer second = WingRenderer.of(other);
                second.hideLeft = true;
                second.hideRight = false;
                draw(second, entity, stack, humanoid, pose, light, flyer);
                second.hideLeft = false;
            });
        }
        pose.popPose();
    }

    private static void draw(WingRenderer r, LivingEntity entity, ItemStack stack, HumanoidModel<?> humanoid, PoseStack pose,
                             int light, WingTrails.Flyer flyer) {
        r.prepForRender(entity, stack, EquipmentSlot.CHEST, humanoid);
        r.flyer = flyer;
        r.renderToBuffer(pose, null, light, OverlayTexture.NO_OVERLAY, -1);
        r.flyer = null;
    }
}
