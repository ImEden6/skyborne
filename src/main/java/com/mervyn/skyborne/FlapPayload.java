package com.mervyn.skyborne;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FlapPayload() implements CustomPacketPayload {
    public static final Type<FlapPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Skyborne.MODID, "flap"));
    public static final StreamCodec<ByteBuf, FlapPayload> CODEC = StreamCodec.unit(new FlapPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FlapPayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        WingsItem.worn(player).ifPresent(stack -> {
            FlightData data = player.getData(Skyborne.FLIGHT);
            if (!player.isFallFlying() || !data.canFlap()) return;
            data.flap();
            PacketDistributor.sendToPlayersTrackingEntity(player, new FlappedPayload(player.getId()));
        });
    }
}
