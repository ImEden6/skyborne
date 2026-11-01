package com.mervyn.skyborne.client;

import com.mervyn.skyborne.Skyborne;
import com.mervyn.skyborne.WingsItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class FlightSound extends AbstractTickableSoundInstance {
    private final LocalPlayer player;
    private final boolean hum;

    FlightSound(LocalPlayer player, SoundEvent sound, boolean hum) {
        super(sound, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.hum = hum;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01f;
        this.relative = true;
    }

    @Override
    public void tick() {
        if (player.isRemoved() || !player.isFallFlying() || WingsItem.worn(player).isEmpty()) {
            stop();
            return;
        }
        float speed = player.getData(Skyborne.FLIGHT).airspeed;
        float t = Mth.clamp(speed / 2.65f, 0f, 1f);
        volume = hum ? 0.25f + 0.15f * player.getData(Skyborne.FLIGHT).hoverBlend : 0.1f + 0.7f * t;
        pitch = hum ? 1f : 0.7f + 0.6f * t;
    }
}
