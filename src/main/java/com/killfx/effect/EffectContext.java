package com.killfx.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import com.killfx.config.KillFXConfig;
import com.killfx.particle.ParticleManager;
import com.killfx.render.GhostRenderer;
import java.util.Random;

public class EffectContext {
    public final Level level;
    public final double x;
    public final double y;
    public final double z;
    public final boolean victimIsPlayer;
    public final boolean localKill;
    public final LivingEntity victim;
    public final ParticleManager particles;
    public final GhostRenderer ghosts;
    public final KillFXConfig config;
    public final Random rng = new Random();

    public EffectContext(Level level, double x, double y, double z, boolean victimIsPlayer, boolean localKill, LivingEntity victim, ParticleManager particles, GhostRenderer ghosts, KillFXConfig config) {
        this.level = level;
        this.x = x;
        this.y = y;
        this.z = z;
        this.victimIsPlayer = victimIsPlayer;
        this.localKill = localKill;
        this.victim = victim;
        this.particles = particles;
        this.ghosts = ghosts;
        this.config = config;
    }
}

