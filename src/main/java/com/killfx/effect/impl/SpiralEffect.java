package com.killfx.effect.impl;


import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;

public final class SpiralEffect
implements Effect {
    @Override
    public void emit(EffectContext c, EffectConfig e) {
        int spirals = Math.max(1, Math.min(e.spiralCount, 16));
        double maxRadius = Math.max(0.3, e.size);
        double maxTheta = Math.max(0.5, e.spiralTurns) * 2.0 * Math.PI;
        double lod = c.particles.lodFactor(c.x, c.y, c.z);
        int pts = Math.max(8, (int)Math.round((double)Math.max(1, e.count) * lod));
        double rise = e.speed;
        double baseY = c.y + 0.15;
        for (int j = 0; j < pts; ++j) {
            double t = pts <= 1 ? 1.0 : (double)j / (double)(pts - 1);
            double theta = t * maxTheta;
            double r = t * maxRadius;
            double dx = r * Math.cos(theta);
            double dz = r * Math.sin(theta);
            for (int i = 0; i < spirals; ++i) {
                double layerY = baseY + (double)i * e.spiralSpacing;
                int color = SpiralEffect.colorFor(e, i, spirals);
                if (c.particles.dustAt(c.level, c.x + dx, layerY, c.z + dz, color, 1.0f, 0.0, rise, 0.0)) continue;
                return;
            }
        }
    }

    private static int colorFor(EffectConfig e, int i, int spirals) {
        if (e.rainbow) {
            return SpiralEffect.hsv((float)i / (float)Math.max(1, spirals), 0.85f, 1.0f);
        }
        if (e.spiralColors != null && e.spiralColors.length > 0) {
            return e.spiralColors[i % e.spiralColors.length];
        }
        return e.color;
    }

    private static int hsv(float h, float s, float v) {
        return java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }
}

