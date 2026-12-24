package com.mervyn.skybornewings;

import java.util.Locale;

public enum SoundKind {
    FLAP, BURST, DEPLOY, HUM, WIND, HOVER;

    public final String key = name().toLowerCase(Locale.ROOT);
}
