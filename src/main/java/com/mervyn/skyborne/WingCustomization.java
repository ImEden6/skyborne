package com.mervyn.skyborne;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record WingCustomization(Optional<String> chimera) {
    public static final WingCustomization NONE = new WingCustomization(Optional.empty());

    public static final Codec<WingCustomization> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("chimera").forGetter(WingCustomization::chimera)
    ).apply(i, WingCustomization::new));

    public static final StreamCodec<ByteBuf, WingCustomization> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), WingCustomization::chimera,
            WingCustomization::new);

    public Optional<WingStyle> chimeraStyle() {
        return chimera.map(WingStyle::byKey);
    }
}
