package com.mervyn.skyborne.client;

import com.mervyn.skyborne.FlapPayload;
import com.mervyn.skyborne.FlightData;
import com.mervyn.skyborne.Skyborne;
import com.mervyn.skyborne.SkyborneConfig;
import com.mervyn.skyborne.WingStyle;
import com.mervyn.skyborne.WingsItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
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
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Skyborne.MODID, value = Dist.CLIENT)
public class FlightClient {
    static final double MIN_GLIDE = 0.28;
    static final double MAX_SOAR = 2.65;
    static final double GRAVITY = 0.055;
    static final double DIVE_EFF = 0.088;
    static final double SWOOP_LIFT = 0.14;
    static final double STEER = 0.12;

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
        if (!jump && player.getData(Skyborne.FLIGHT).stamina >= 15) spent = false;
        boolean flying = stack.getItem() instanceof WingsItem && player.isFallFlying() && WingsItem.usable(stack);
        if (flying) {
            WingStyle style = ((WingsItem) stack.getItem()).style;
            fly(player, style, jump && !jumpWasDown && wasFlying, jump);
            float yawDelta = Mth.wrapDegrees(player.getYRot() - lastYaw);
            roll = Mth.lerp(0.15f, roll, Mth.clamp(yawDelta * 2.2f, -25f, 25f));
            loopSounds(mc, player, style);
        } else {
            player.getData(Skyborne.FLIGHT).hoverBlend = 0;
            roll = Mth.lerp(0.2f, roll, 0f);
        }
        lastYaw = player.getYRot();
        jumpWasDown = jump;
        wasFlying = flying;
        WingTrails.tick(mc);
    }

    private static void fly(LocalPlayer player, WingStyle style, boolean pressed, boolean held) {
        FlightData data = player.getData(Skyborne.FLIGHT);
        Vec3 v = player.getDeltaMovement();
        Vec3 look = player.getLookAngle();
        double speed = v.length();

        double dive = -look.y;
        if (dive > 0) {
            v = v.add(look.scale(DIVE_EFF * dive));
        } else if (speed > MIN_GLIDE) {
            v = v.add(0, SWOOP_LIFT * -dive * Math.min(1, speed / MAX_SOAR), 0);
        }

        Vec3 flat = new Vec3(v.x, 0, v.z);
        double flatSpeed = flat.length();
        if (flatSpeed > 1e-3) {
            Vec3 want = new Vec3(look.x, 0, look.z).normalize().scale(flatSpeed);
            flat = flat.lerp(want, STEER);
            v = new Vec3(flat.x, v.y, flat.z);
        }

        boolean slow = speed < WingsItem.HOVER_THRESHOLD;
        if (data.stamina <= 1) spent = true;
        boolean hovering = slow && held && !spent;
        data.hoverBlend = Mth.lerp(0.2f, data.hoverBlend, hovering ? 1f : 0f);
        if (data.hoverBlend > 0.01f) {
            v = new Vec3(v.x * 0.9, Mth.lerp(data.hoverBlend, v.y, GRAVITY * 0.4), v.z * 0.9);
            if (hovering) data.stamina -= 0.6f;
        }

        if (pressed && data.canFlap() && !slow) {
            v = v.add(look.scale(0.6)).add(0, 0.35, 0);
            data.flap();
            PacketDistributor.sendToServer(new FlapPayload(speed >= MAX_SOAR * 0.6));
        }

        if (v.length() > MAX_SOAR) v = v.normalize().scale(MAX_SOAR);
        data.airspeed = (float) v.length();
        player.setDeltaMovement(v);
    }

    private static void loopSounds(Minecraft mc, LocalPlayer player, WingStyle style) {
        wind = loop(mc, wind, player, style, "wind");
        hum = loop(mc, hum, player, style, "hum");
        if (player.getData(Skyborne.FLIGHT).hoverBlend > 0.01f) hover = loop(mc, hover, player, style, "hover");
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
        event.getNewPlayer().getData(Skyborne.FLIGHT).carry(event.getOldPlayer().getData(Skyborne.FLIGHT));
    }

    @SubscribeEvent
    static void camera(ViewportEvent.ComputeCameraAngles event) {
        float r = Mth.lerp((float) event.getPartialTick(), prevRoll, roll);
        if (SkyborneConfig.CAMERA_TILT.get() && Math.abs(r) > 0.01f) event.setRoll(event.getRoll() + r);
    }

    @SubscribeEvent
    static void fov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (!player.isFallFlying() || WingsItem.worn(player).filter(WingsItem::usable).isEmpty()) return;
        float speed = player.getData(Skyborne.FLIGHT).airspeed;
        float scale = Minecraft.getInstance().options.fovEffectScale().get().floatValue();
        event.setNewFovModifier(event.getNewFovModifier() * (1f + scale * Math.min(0.25f, (float) (speed / MAX_SOAR) * 0.25f)));
    }

    static void hud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) return;
        ItemStack stack = WingsItem.worn(player).orElse(ItemStack.EMPTY);
        if (!(stack.getItem() instanceof WingsItem wings)) return;
        FlightData data = player.getData(Skyborne.FLIGHT);
        if (!player.isFallFlying() && data.stamina >= FlightData.MAX_STAMINA) return;
        int w = 81, x = g.guiWidth() / 2 + 10, y = g.guiHeight() - 49;
        int fill = (int) (w * data.stamina / FlightData.MAX_STAMINA);
        g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xA0000000);
        g.fill(x, y, x + fill, y + 3, 0xFF000000 | wings.style.stamina);
        if (data.icarusHeat > 0) {
            int heat = (int) (w * Math.min(1f, data.icarusHeat / 100f));
            g.fill(x, y + 4, x + heat, y + 5, 0xFFFF5020);
        }
    }
}
