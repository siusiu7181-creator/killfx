package com.killfx.compat;

import net.minecraft.client.resources.sounds.SoundInstance;


public final class SoundCompat {
    private SoundCompat() {
    }

    public static String path(SoundInstance s) {
        return s == null || s.getIdentifier() == null ? null : s.getIdentifier().getPath();
    }
}

