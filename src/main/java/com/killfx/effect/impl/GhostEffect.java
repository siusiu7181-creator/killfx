package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;
import com.killfx.render.GhostGraphics;

public final class GhostEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        if (c.ghosts != null) {
            Object skin;
            Object object = skin = e.ghostUseVictimSkin ? GhostGraphics.resolveSkinId(c.victim) : GhostGraphics.defaultSkinId();
            if (skin == null) {
                skin = GhostGraphics.defaultSkinId();
            }
            int duration = (int)Math.round(e.ghostDurationSeconds * 20.0);
            float baseYaw = e.ghostFaceVictim ? (c.victim != null ? c.victim.getVisualRotationYInDegrees() : c.rng.nextFloat() * 360.0f) : c.rng.nextFloat() * 360.0f;
            c.ghosts.spawn(c.x, c.y, c.z, skin, e.color, e.rainbow, (float)e.ghostRiseSpeed, duration, (float)(e.ghostScale * Math.max(0.1, e.size)), (float)e.ghostSpin, (float)(e.ghostAlpha * e.opacity), (float)e.ghostSway, baseYaw, (float)e.ghostFlyDistance, (float)e.ghostFlySpeed, e.ghostOpaque);
        }
        if (e.ghostParticles) {
            int wisp = Math.max(6, Math.min(18, e.count / 3));
            c.particles.puff(c.level, c.x, c.y, c.z, "minecraft:cloud", wisp);
        }
    }
}

