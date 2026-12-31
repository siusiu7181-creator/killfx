package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;

public final class GlowFlashEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        c.particles.single(c.level, "minecraft:flash", c.x, c.y + 1.0, c.z);
        double spread = Math.max(0.2, 0.5 * e.size);
        c.particles.burst(c.level, c.x, c.y + 1.0, c.z, "minecraft:glow", Math.max(e.count, 20), spread, 0.2);
    }
}

