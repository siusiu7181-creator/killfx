package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;

public final class FireworkEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        c.particles.burst(c.level, c.x, c.y + 1.2, c.z, "minecraft:firework", Math.max(e.count, 40), 0.2, 0.4);
        c.particles.single(c.level, "minecraft:explosion", c.x, c.y + 1.2, c.z);
        c.particles.sound(c.level, c.x, c.y, c.z, "minecraft:entity.firework_rocket.blast", e.volume, 1.0 + c.rng.nextDouble() * 0.3);
    }
}

