package com.mervyn.skybornewings.client;

import com.mervyn.skybornewings.FlightData;
import com.mervyn.skybornewings.SkyborneWings;
import com.mervyn.skybornewings.SkyborneWingsConfig;
import com.mervyn.skybornewings.SoundKind;
import com.mervyn.skybornewings.WingStyle;
import com.mervyn.skybornewings.WingsItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class FlightSound extends AbstractTickableSoundInstance {
    final LocalPlayer player;
    private final SoundKind kind;

    FlightSound(LocalPlayer player, WingStyle style, SoundKind kind) {
        super(SkyborneWings.sound(style, kind), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.kind = kind;
        this.looping = true;
        this.delay = 0;
        this.volume = kind == SoundKind.HOVER ? 0f : 0.01f;
        this.relative = true;
    }

    @Override
    public void tick() {
        if (player.isRemoved() || !player.isFallFlying() || WingsItem.wet(player) || WingsItem.worn(player).filter(WingsItem::usable).isEmpty()) {
            stop();
            return;
        }
        FlightData data = player.getData(SkyborneWings.FLIGHT);
        if (kind == SoundKind.HOVER && data.hoverBlend <= 0.01f) {
            stop();
            return;
        }
        float t = Mth.clamp(data.airspeed / (float) (SkyborneWingsConfig.MAX_SPEED.get() / 20), 0f, 1f);
        switch (kind) {
            case WIND -> {
                volume = (0.1f + 0.7f * t) * SkyborneWingsConfig.WIND_VOLUME.get().floatValue();
                pitch = 0.7f + 0.6f * t;
            }
            case HUM -> volume = (0.25f + 0.15f * data.hoverBlend) * SkyborneWingsConfig.HUM_VOLUME.get().floatValue();
            default -> volume = 0.6f * data.hoverBlend * SkyborneWingsConfig.HOVER_VOLUME.get().floatValue();
        }
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
