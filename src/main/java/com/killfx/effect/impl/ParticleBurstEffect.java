package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;
import com.killfx.particle.ParticleManager;

public final class ParticleBurstEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        if (ParticleManager.isCustom(e.particle)) {
            c.particles.spriteBurst(c.level, c.x, c.y + 0.5, c.z, e);
            return;
        }
        c.particles.burst(c.level, c.x, c.y + 1.0, c.z, e);
    }
}

