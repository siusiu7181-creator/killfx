package com.killfx.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.killfx.client.DeathContext;
import com.killfx.config.KillFXConfig;
import com.killfx.effect.Effect;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectContext;
import com.killfx.effect.EffectType;
import com.killfx.effect.impl.CritEffect;
import com.killfx.effect.impl.FireworkEffect;
import com.killfx.effect.impl.GhostEffect;
import com.killfx.effect.impl.GlowFlashEffect;
import com.killfx.effect.impl.LightningEffect;
import com.killfx.effect.impl.ParticleBurstEffect;
import com.killfx.effect.impl.ShockwaveEffect;
import com.killfx.effect.impl.SoundEffect;
import com.killfx.effect.impl.SpiralEffect;
import com.killfx.particle.ParticleManager;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import com.killfx.render.GhostRenderer;
import com.killfx.trigger.TriggerManager;
import com.killfx.util.KillFX;
import java.util.EnumMap;
import java.util.Map;

public final class EffectManager {
    private final KillFXConfig config;
    private final PresetManager presets;
    private final TriggerManager triggers;
    private final ParticleManager particles;
    private final GhostRenderer ghosts;
    private final Map<EffectType, Effect> registry = new EnumMap<EffectType, Effect>(EffectType.class);

    public EffectManager(KillFXConfig config, PresetManager presets, TriggerManager triggers, ParticleManager particles, GhostRenderer ghosts) {
        this.config = config;
        this.presets = presets;
        this.triggers = triggers;
        this.particles = particles;
        this.ghosts = ghosts;
        this.registry.put(EffectType.PARTICLE_BURST, new ParticleBurstEffect());
        this.registry.put(EffectType.CRIT, new CritEffect());
        this.registry.put(EffectType.FIREWORK, new FireworkEffect());
        this.registry.put(EffectType.LIGHTNING, new LightningEffect());
        this.registry.put(EffectType.SHOCKWAVE, new ShockwaveEffect());
        this.registry.put(EffectType.SPIRAL, new SpiralEffect());
        this.registry.put(EffectType.GLOW_FLASH, new GlowFlashEffect());
        this.registry.put(EffectType.GHOST, new GhostEffect());
        this.registry.put(EffectType.SOUND, new SoundEffect());
    }

    public void preview(double x, double y, double z) {
        Preset preset = this.presets.get(this.config.activePreset);
        if (preset == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer victim = mc.player;
        this.particles.beginDeath();
        EffectContext ctx = new EffectContext((Level)mc.level, x, y, z, true, true, (LivingEntity)victim, this.particles, this.ghosts, this.config);
        for (EffectConfig ec : preset.effects) {
            Effect effect;
            if (!ec.enabled || (effect = this.registry.get((Object)ec.type)) == null) continue;
            try {
                effect.emit(ctx, ec);
            }
            catch (Exception exception) {}
        }
    }

    public void onDeathAt(double x, double y, double z, LivingEntity victim, boolean localKill, boolean victimIsPlayer) {
        boolean isLocalPlayer;
        if (!this.config.enabled) {
            return;
        }
        if (!this.particles.inRange(x, y, z)) {
            return;
        }
        Preset preset = this.presets.get(this.config.activePreset);
        if (preset == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean bl = isLocalPlayer = victim != null && victim == mc.player;
        if (!this.triggers.shouldTrigger(preset.trigger, victim, isLocalPlayer, localKill, localKill, victimIsPlayer)) {
            if (this.config.debug) {
                KillFX.LOGGER.info("[KillFX] death message detected, trigger didn't match '{}'.", (Object)this.config.activePreset);
            }
            return;
        }
        this.particles.beginDeath();
        LivingEntity skinVictim = victim != null ? victim : mc.player;
        EffectContext ctx = new EffectContext((Level)mc.level, x, y, z, victimIsPlayer, localKill, skinVictim, this.particles, this.ghosts, this.config);
        int played = 0;
        for (EffectConfig ec : preset.effects) {
            Effect effect;
            if (!ec.enabled || (effect = this.registry.get((Object)ec.type)) == null) continue;
            try {
                effect.emit(ctx, ec);
                ++played;
            }
            catch (Exception exception) {}
        }
        if (this.config.debug) {
            KillFX.LOGGER.info("[KillFX] played {} effect(s) from a death message for '{}'.", (Object)played, (Object)this.config.activePreset);
        }
    }

    public void onDeath(DeathContext death, boolean localKill, boolean damagedByLocal) {
        boolean isLocalPlayer;
        if (!this.config.enabled) {
            return;
        }
        if (!this.particles.inRange(death.x, death.y, death.z)) {
            return;
        }
        Preset preset = this.presets.get(this.config.activePreset);
        if (preset == null) {
            return;
        }
        LivingEntity victim = death.victim;
        boolean victimIsPlayer = victim instanceof Player;
        boolean bl = isLocalPlayer = victim == Minecraft.getInstance().player;
        if (!this.triggers.shouldTrigger(preset.trigger, victim, isLocalPlayer, localKill, damagedByLocal, victimIsPlayer)) {
            if (this.config.debug) {
                KillFX.LOGGER.info("[KillFX] death detected, but preset '{}' trigger didn't match -> no effects.", (Object)this.config.activePreset);
            }
            return;
        }
        this.particles.beginDeath();
        EffectContext ctx = new EffectContext(death.level, death.x, death.y, death.z, victimIsPlayer, localKill, victim, this.particles, this.ghosts, this.config);
        int played = 0;
        for (EffectConfig ec : preset.effects) {
            Effect effect;
            if (!ec.enabled || (effect = this.registry.get((Object)ec.type)) == null) continue;
            try {
                effect.emit(ctx, ec);
                ++played;
            }
            catch (Exception exception) {}
        }
        if (this.config.debug) {
            KillFX.LOGGER.info("[KillFX] played {} death effect(s) for preset '{}'.", (Object)played, (Object)this.config.activePreset);
        }
    }
}

