package com.mervyn.skybornewings;

import java.util.Locale;

public enum ParticleKind {
    TRAIL, SPARK;

    public final String key = name().toLowerCase(Locale.ROOT);
}
