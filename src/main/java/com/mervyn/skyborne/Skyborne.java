package com.mervyn.skyborne;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Skyborne.MODID)
public class Skyborne {
    public static final String MODID = "skyborne";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Skyborne(IEventBus bus, ModContainer container) {
    }
}
