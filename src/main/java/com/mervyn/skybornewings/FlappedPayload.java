package com.mervyn.skybornewings;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FlappedPayload(int player) implements CustomPacketPayload {
    public static final Type<FlappedPayload> TYPE = new Type<>(SkyborneWings.id("flapped"));
    public static final StreamCodec<ByteBuf, FlappedPayload> CODEC = ByteBufCodecs.VAR_INT.map(FlappedPayload::new, FlappedPayload::player);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(FlappedPayload payload, IPayloadContext ctx) {
        if (ctx.player().level().getEntity(payload.player) instanceof Player player) {
            FlightData data = player.getData(SkyborneWings.FLIGHT);
            data.flapTicks = FlightData.FLAP_ANIM;
            data.flaps++;
        }
    }
}
