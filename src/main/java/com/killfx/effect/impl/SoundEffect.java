package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;

public final class SoundEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        c.particles.sound(c.level, c.x, c.y, c.z, e.sound, e.volume, e.pitch);
    }
}

