package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.FlapPayload;
import com.mervyn.skybornewings.FlightData;
import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.SkyborneWingsConfig;
import com.mervyn.skybornewings.WingStyle;
import com.mervyn.skybornewings.WingsItem;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = SkyborneWings.MODID, value = Dist.CLIENT)
public class FlightClient {
    static final double MIN_GLIDE = 0.28;
    static final double GRAVITY = 0.055;
    static final double DIVE_EFF = 0.088;
    static final double SWOOP_LIFT = 0.14;
    static final double STEER = 0.12;

    private static final ResourceLocation STAMINA_EMPTY = SkyborneWings.id("hud/stamina_empty");
    private static final ResourceLocation STAMINA_HALF = SkyborneWings.id("hud/stamina_half");
    private static final ResourceLocation STAMINA_FULL = SkyborneWings.id("hud/stamina_full");
    private static final ResourceLocation HEAT_EMPTY = SkyborneWings.id("hud/heat_empty");
    private static final ResourceLocation HEAT_HALF = SkyborneWings.id("hud/heat_half");
    private static final ResourceLocation HEAT_FULL = SkyborneWings.id("hud/heat_full");

    private static boolean jumpWasDown, wasFlying, spent;
    private static float roll, prevRoll;
    private static float lastYaw;
    private static FlightSound wind, hum, hover;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        LocalPlayer player = mc.player;
        ItemStack stack = WingsItem.worn(player).orElse(ItemStack.EMPTY);
        boolean jump = mc.options.keyJump.isDown();
        prevRoll = roll;
        if (!jump && player.getData(SkyborneWings.FLIGHT).stamina >= 15) spent = false;
        boolean flying = stack.getItem() instanceof WingsItem && player.isFallFlying() && !WingsItem.wet(player) && WingsItem.usable(stack);
        if (flying) {
            WingStyle style = ((WingsItem) stack.getItem()).style;
            fly(player, style, jump && !jumpWasDown && wasFlying, jump);
            float yawDelta = Mth.wrapDegrees(player.getYRot() - lastYaw);
            roll = Mth.lerp(0.15f, roll, Mth.clamp(yawDelta * 2.2f, -25f, 25f));
            loopSounds(mc, player, style);
        } else {
            player.getData(SkyborneWings.FLIGHT).hoverBlend = 0;
            roll = Mth.lerp(0.2f, roll, 0f);
        }
        lastYaw = player.getYRot();
        jumpWasDown = jump;
        wasFlying = flying;
        WingTrails.tick(mc);
    }

    private static void fly(LocalPlayer player, WingStyle style, boolean pressed, boolean held) {
        FlightData data = player.getData(SkyborneWings.FLIGHT);
        Vec3 v = player.getDeltaMovement();
        Vec3 look = player.getLookAngle();
        double speed = v.length();
        double maxSpeed = SkyborneWingsConfig.MAX_SPEED.get() / 20;

        double dive = -look.y;
        if (dive > 0) {
            v = v.add(look.scale(DIVE_EFF * dive));
        } else if (speed > MIN_GLIDE) {
            v = v.add(0, SWOOP_LIFT * -dive * Math.min(1, speed / maxSpeed), 0);
        }

        Vec3 flat = new Vec3(v.x, 0, v.z);
        double flatSpeed = flat.length();
        if (flatSpeed > 1e-3) {
            Vec3 want = new Vec3(look.x, 0, look.z).normalize().scale(flatSpeed);
            flat = flat.lerp(want, STEER);
            v = new Vec3(flat.x, v.y, flat.z);
        }

        boolean slow = speed < WingsItem.hoverSpeed();
        if (data.stamina <= 1) spent = true;
        boolean hovering = SkyborneWingsConfig.HOVER.get() && slow && held && !spent;
        data.hoverBlend = Mth.lerp(0.2f, data.hoverBlend, hovering ? 1f : 0f);
        if (data.hoverBlend > 0.01f) {
            v = new Vec3(v.x * 0.9, Mth.lerp(data.hoverBlend, v.y, GRAVITY * 0.4), v.z * 0.9);
            if (hovering) data.stamina -= (float) (SkyborneWingsConfig.HOVER_COST.get() / 20);
        }

        if (pressed && data.canFlap() && !slow) {
            double strength = SkyborneWingsConfig.FLAP_STRENGTH.get();
            v = v.add(look.scale(0.6 * strength)).add(0, 0.35 * strength, 0);
            data.flap();
            PacketDistributor.sendToServer(new FlapPayload(speed >= maxSpeed * 0.6));
        }

        if (v.length() > maxSpeed) v = v.normalize().scale(maxSpeed);
        data.airspeed = (float) v.length();
        player.setDeltaMovement(v);
    }

    private static void loopSounds(Minecraft mc, LocalPlayer player, WingStyle style) {
        wind = loop(mc, wind, player, style, "wind");
        hum = loop(mc, hum, player, style, "hum");
        if (player.getData(SkyborneWings.FLIGHT).hoverBlend > 0.01f) hover = loop(mc, hover, player, style, "hover");
    }

    private static FlightSound loop(Minecraft mc, FlightSound sound, LocalPlayer player, WingStyle style, String kind) {
        if (mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0 || mc.options.getSoundSourceVolume(SoundSource.PLAYERS) <= 0) {
            if (sound != null) mc.getSoundManager().stop(sound);
            return null;
        }
        if (sound != null && sound.player == player && !sound.isStopped() && mc.getSoundManager().isActive(sound)) return sound;
        FlightSound fresh = new FlightSound(player, style, kind);
        mc.getSoundManager().play(fresh);
        return fresh;
    }

    @SubscribeEvent
    static void clone(ClientPlayerNetworkEvent.Clone event) {
        if (event.getOldPlayer().isDeadOrDying()) return;
        event.getNewPlayer().getData(SkyborneWings.FLIGHT).carry(event.getOldPlayer().getData(SkyborneWings.FLIGHT));
    }

    @SubscribeEvent
    static void camera(ViewportEvent.ComputeCameraAngles event) {
        float r = Mth.lerp((float) event.getPartialTick(), prevRoll, roll);
        if (SkyborneWingsConfig.CAMERA_TILT.get() && Math.abs(r) > 0.01f) event.setRoll(event.getRoll() + r);
    }

    @SubscribeEvent
    static void fov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (!player.isFallFlying() || WingsItem.wet(player) || WingsItem.worn(player).filter(WingsItem::usable).isEmpty()) return;
        float speed = player.getData(SkyborneWings.FLIGHT).airspeed;
        float scale = Minecraft.getInstance().options.fovEffectScale().get().floatValue();
        event.setNewFovModifier(event.getNewFovModifier() * (1f + scale * Math.min(0.25f, (float) (speed / (SkyborneWingsConfig.MAX_SPEED.get() / 20)) * 0.25f)));
    }

    @SubscribeEvent
    static void soundAt(PlayLevelSoundEvent.AtPosition event) {
        volume(event);
    }

    @SubscribeEvent
    static void soundOn(PlayLevelSoundEvent.AtEntity event) {
        volume(event);
    }

    private static void volume(PlayLevelSoundEvent event) {
        if (!event.getLevel().isClientSide() || event.getSound() == null) return;
        ResourceLocation sound = event.getSound().value().getLocation();
        if (!sound.getNamespace().equals(SkyborneWings.MODID)) return;
        String path = sound.getPath();
        if (path.endsWith("_flap") || path.endsWith("_burst")) {
            event.setNewVolume(event.getNewVolume() * SkyborneWingsConfig.FLAP_VOLUME.get().floatValue());
        } else if (path.endsWith("_deploy")) {
            event.setNewVolume(event.getNewVolume() * SkyborneWingsConfig.EQUIP_VOLUME.get().floatValue());
        }
    }

    static void hud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) return;
        ItemStack stack = WingsItem.worn(player).orElse(ItemStack.EMPTY);
        if (!(stack.getItem() instanceof WingsItem wings)) return;
        FlightData data = player.getData(SkyborneWings.FLIGHT);
        if (!player.isFallFlying() && data.stamina >= FlightData.MAX_STAMINA && data.icarusHeat <= 0) return;
        RenderSystem.enableBlend();
        iconRow(g, mc, STAMINA_EMPTY, STAMINA_HALF, STAMINA_FULL, data.stamina / FlightData.MAX_STAMINA, wings.style.stamina);
        if (data.icarusHeat > 0) iconRow(g, mc, HEAT_EMPTY, HEAT_HALF, HEAT_FULL, data.icarusHeat / 100f, 0xFFFFFF);
        RenderSystem.disableBlend();
    }

    private static void iconRow(GuiGraphics g, Minecraft mc, ResourceLocation empty, ResourceLocation half, ResourceLocation full, float amount, int colour) {
        int right = g.guiWidth() / 2 + 82, y = g.guiHeight() - mc.gui.rightHeight;
        mc.gui.rightHeight += 10;
        int halves = amount > 0 ? Math.max(1, (int) (amount * 20)) : 0;
        for (int i = 0; i < 10; i++) g.blitSprite(empty, right - i * 8, y, 9, 9);
        g.setColor((colour >> 16 & 0xFF) / 255f, (colour >> 8 & 0xFF) / 255f, (colour & 0xFF) / 255f, 1f);
        for (int i = 0; i * 2 < halves; i++) g.blitSprite(i * 2 + 1 < halves ? full : half, right - i * 8, y, 9, 9);
        g.setColor(1f, 1f, 1f, 1f);
    }
}
