package com.mervyn.skyborne.client;

import com.mervyn.skyborne.FlightData;
import com.mervyn.skyborne.Skyborne;
import com.mervyn.skyborne.SkyborneConfig;
import com.mervyn.skyborne.WingStyle;
import com.mervyn.skyborne.WingsItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class FlightSound extends AbstractTickableSoundInstance {
    final LocalPlayer player;
    private final String kind;

    FlightSound(LocalPlayer player, WingStyle style, String kind) {
        super(Skyborne.sound(style, kind), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.kind = kind;
        this.looping = true;
        this.delay = 0;
        this.volume = kind.equals("hover") ? 0f : 0.01f;
        this.relative = true;
    }

    @Override
    public void tick() {
        if (player.isRemoved() || !player.isFallFlying() || WingsItem.worn(player).filter(WingsItem::usable).isEmpty()) {
            stop();
            return;
        }
        FlightData data = player.getData(Skyborne.FLIGHT);
        if (kind.equals("hover") && data.hoverBlend <= 0.01f) {
            stop();
            return;
        }
        float t = Mth.clamp(data.airspeed / (float) (SkyborneConfig.MAX_SPEED.get() / 20), 0f, 1f);
        switch (kind) {
            case "wind" -> {
                volume = (0.1f + 0.7f * t) * SkyborneConfig.WIND_VOLUME.get().floatValue();
                pitch = 0.7f + 0.6f * t;
            }
            case "hum" -> volume = (0.25f + 0.15f * data.hoverBlend) * SkyborneConfig.HUM_VOLUME.get().floatValue();
            default -> volume = 0.6f * data.hoverBlend * SkyborneConfig.HOVER_VOLUME.get().floatValue();
        }
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
