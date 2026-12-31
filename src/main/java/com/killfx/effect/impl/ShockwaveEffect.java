package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;

public final class ShockwaveEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        String p = e.particle == null || e.particle.isEmpty() ? "minecraft:end_rod" : e.particle;
        double radius = Math.max(0.3, e.size);
        int density = Math.max(8, e.count / 2);
        double outward = Math.max(0.05, e.speed);
        for (int r = 1; r <= 3; ++r) {
            c.particles.ring(c.level, c.x, c.y + 0.1, c.z, p, density * r, (double)r * 0.8 * radius, outward);
        }
    }
}

