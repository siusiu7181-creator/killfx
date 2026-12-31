package com.killfx.compat;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;

import org.joml.Vector3f;

public final class ParticleCompat {
    private ParticleCompat() {
    }

    public static ParticleOptions dust(int rgb, float scale) {
        Vector3f color = new Vector3f((float)(rgb >> 16 & 0xFF) / 255.0f, (float)(rgb >> 8 & 0xFF) / 255.0f, (float)(rgb & 0xFF) / 255.0f);
        return new DustParticleOptions(color, Math.max(0.01f, scale));
    }
}

