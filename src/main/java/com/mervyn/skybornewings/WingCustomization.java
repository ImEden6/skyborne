package com.mervyn.skybornewings;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record WingCustomization(Optional<String> chimera, boolean oneWinged) {
    public static final WingCustomization NONE = new WingCustomization(Optional.empty(), false);

    public static final Codec<WingCustomization> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("chimera").forGetter(WingCustomization::chimera),
            Codec.BOOL.optionalFieldOf("one_winged", false).forGetter(WingCustomization::oneWinged)
    ).apply(i, WingCustomization::new));

    public static final StreamCodec<ByteBuf, WingCustomization> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), WingCustomization::chimera,
            ByteBufCodecs.BOOL, WingCustomization::oneWinged,
            WingCustomization::new);

    public Optional<WingStyle> chimeraStyle() {
        return chimera.map(WingStyle::byKey);
    }
}
