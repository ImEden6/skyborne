package com.mervyn.skybornewings;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HeatPayload(float heat) implements CustomPacketPayload {
    public static final Type<HeatPayload> TYPE = new Type<>(SkyborneWings.id("heat"));
    public static final StreamCodec<ByteBuf, HeatPayload> CODEC = ByteBufCodecs.FLOAT.map(HeatPayload::new, HeatPayload::heat);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HeatPayload payload, IPayloadContext ctx) {
        ctx.player().getData(SkyborneWings.FLIGHT).icarusHeat = payload.heat;
    }
}
