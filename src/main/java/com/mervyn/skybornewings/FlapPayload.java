package com.mervyn.skybornewings;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FlapPayload(boolean burst) implements CustomPacketPayload {
    public static final Type<FlapPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SkyborneWings.MODID, "flap"));
    public static final StreamCodec<ByteBuf, FlapPayload> CODEC = ByteBufCodecs.BOOL.map(FlapPayload::new, FlapPayload::burst);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FlapPayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        WingsItem.worn(player).filter(WingsItem::usable).ifPresent(stack -> {
            FlightData data = player.getData(SkyborneWings.FLIGHT);
            if (!player.isFallFlying() || WingsItem.wet(player) || data.cooldown > SkyborneWingsConfig.FLAP_COOLDOWN.get() / 2) return;
            data.flap();
            WingStyle style = ((WingsItem) stack.getItem()).style;
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SkyborneWings.sound(style, SoundKind.FLAP), SoundSource.PLAYERS, 0.9f, 0.9f + player.getRandom().nextFloat() * 0.2f);
            if (payload.burst) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SkyborneWings.sound(style, SoundKind.BURST), SoundSource.PLAYERS, 0.9f, 0.9f + player.getRandom().nextFloat() * 0.2f);
            }
            PacketDistributor.sendToPlayersTrackingEntity(player, new FlappedPayload(player.getId()));
        });
    }
}
