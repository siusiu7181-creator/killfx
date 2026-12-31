package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;
import com.killfx.particle.ParticleManager;

public final class CritEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        if (ParticleManager.isCustom(e.particle)) {
            c.particles.spriteBurst(c.level, c.x, c.y + 1.0, c.z, e);
            return;
        }
        String p = e.particle == null || e.particle.isEmpty() ? "minecraft:crit" : e.particle;
        int n = Math.max(e.count, 30);
        c.particles.burst(c.level, c.x, c.y + 1.0, c.z, p, n, Math.max(0.4, e.spread), Math.max(0.3, e.speed));
        c.particles.burst(c.level, c.x, c.y + 1.0, c.z, "minecraft:enchanted_hit", Math.max(n / 2, 15), 0.4, 0.35);
        c.particles.burst(c.level, c.x, c.y + 1.2, c.z, "minecraft:damage_indicator", 6, 0.3, 0.2);
    }
}

