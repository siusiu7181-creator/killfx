package com.killfx.effect.impl;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

import com.killfx.compat.ClientCompat;
import com.killfx.compat.EntityCompat;
import com.killfx.duck.KillFXBolt;
import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;
import com.killfx.util.KillFX;

public final class LightningEffect
implements Effect {
    private static int nextId = -3000000;

    @Override
    public void emit(EffectContext c, EffectConfig e) {
        ClientLevel cl;
        int bolts = Math.max(1, Math.min(5, e.lightningBolts));
        boolean spawned = false;
        Level class_19372 = c.level;
        if (class_19372 instanceof ClientLevel) {
            cl = (ClientLevel)class_19372;
            for (int b = 0; b < bolts; ++b) {
                double oz;
                double ox = bolts == 1 ? 0.0 : (c.rng.nextDouble() - 0.5) * 2.4;
                double d = oz = bolts == 1 ? 0.0 : (c.rng.nextDouble() - 0.5) * 2.4;
                if (!LightningEffect.spawnBolt(cl, c.x + ox, c.y, c.z + oz)) continue;
                spawned = true;
            }
        }
        if (spawned) {
            c.particles.sound(c.level, c.x, c.y, c.z, "minecraft:entity.lightning_bolt.thunder", e.volume, 1.0);
            c.particles.sound(c.level, c.x, c.y, c.z, "minecraft:entity.lightning_bolt.impact", e.volume, 1.0);
        } else {
            if (e.lightningFlash && (class_19372 = c.level) instanceof ClientLevel) {
                cl = (ClientLevel)class_19372;
                cl.setSkyFlashTime(2);
            }
            c.particles.column(c.level, c.x, c.y, c.z, "minecraft:electric_spark", 12, 4);
            c.particles.single(c.level, "minecraft:flash", c.x, c.y + 0.5, c.z);
            c.particles.sound(c.level, c.x, c.y, c.z, "minecraft:entity.lightning_bolt.thunder", e.volume, 1.0);
            c.particles.sound(c.level, c.x, c.y, c.z, "minecraft:entity.lightning_bolt.impact", e.volume, 1.0);
        }
    }

    private static boolean spawnBolt(ClientLevel cl, double x, double y, double z) {
        try {
            LightningBolt bolt = ClientCompat.createLightningBolt(cl);
            if (bolt == null) {
                return false;
            }
            bolt.setVisualOnly(true);
            EntityCompat.snapTo((Entity)bolt, x, y, z);
            bolt.setId(nextId--);
            ((KillFXBolt)bolt).killfx$setSilent(true);
            cl.addEntity((Entity)bolt);
            return true;
        }
        catch (Throwable t) {
            KillFX.LOGGER.debug("[KillFX] real lightning bolt unavailable, using fallback", t);
            return false;
        }
    }
}

