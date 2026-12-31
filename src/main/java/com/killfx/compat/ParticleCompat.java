package com.killfx.compat;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;


public final class ParticleCompat {
    private ParticleCompat() {
    }

    public static ParticleOptions dust(int rgb, float scale) {
        return new DustParticleOptions(rgb & 0xFFFFFF, Math.max(0.01f, scale));
    }
}

