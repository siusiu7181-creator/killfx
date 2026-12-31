package com.killfx.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.killfx.compat.ParticleCompat;
import com.killfx.config.KillFXConfig;
import com.killfx.effect.EffectConfig;
import com.killfx.render.SpriteParticleRenderer;
import com.killfx.texture.TextureImportManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class ParticleManager {
    private final KillFXConfig config;
    private final SpriteParticleRenderer sprites;
    private final TextureImportManager textures;
    private final Random rng = new Random();
    private int spentThisDeath = 0;
    private static final Map<String, ParticleOptions> PARTICLES = new HashMap<String, ParticleOptions>();
    private static final Map<String, SoundEvent> SOUNDS = new HashMap<String, SoundEvent>();
    private static final String[] SOUND_ORDER;
    private static final Map<String, String> SOUND_NAMES;

    private static void s(String id, Object soundEventOrHolder) {
        Holder h;
        Object object;
        if (soundEventOrHolder instanceof SoundEvent) {
            SoundEvent se = (SoundEvent)soundEventOrHolder;
            SOUNDS.put(id, se);
        } else if (soundEventOrHolder instanceof Holder && (object = (h = (Holder)soundEventOrHolder).value()) instanceof SoundEvent) {
            SoundEvent se = (SoundEvent)object;
            SOUNDS.put(id, se);
        }
    }

    public ParticleManager(KillFXConfig config, SpriteParticleRenderer sprites, TextureImportManager textures) {
        this.config = config;
        this.sprites = sprites;
        this.textures = textures;
    }

    public void beginDeath() {
        this.spentThisDeath = 0;
    }

    public boolean inRange(double x, double y, double z) {
        Entity cam = Minecraft.getInstance().getCameraEntity();
        if (cam == null) {
            return true;
        }
        double max = this.config.maxEffectDistance;
        return cam.distanceToSqr(x, y, z) <= max * max;
    }

    private double lodScale(double x, double y, double z) {
        double half;
        if (!this.config.lod) {
            return 1.0;
        }
        Entity cam = Minecraft.getInstance().getCameraEntity();
        if (cam == null) {
            return 1.0;
        }
        double d = Math.sqrt(cam.distanceToSqr(x, y, z));
        if (d <= (half = this.config.maxEffectDistance * 0.5)) {
            return 1.0;
        }
        return Math.max(0.2, 1.0 - (d - half) / Math.max(1.0, half));
    }

    private ParticleOptions resolve(String id) {
        ParticleOptions po = PARTICLES.get(id);
        return po != null ? po : ParticleTypes.CRIT;
    }

    public static boolean isColorable(String id) {
        return "killfx:dust".equals(id) || "minecraft:dust".equals(id);
    }

    private static boolean wantsColor(EffectConfig e) {
        return e.rainbow || (e.color & 0xFFFFFF) != 0xFFFFFF || ParticleManager.isColorable(e.particle);
    }

    public void burst(Level level, double x, double y, double z, EffectConfig e) {
        boolean colored = ParticleManager.wantsColor(e);
        ParticleOptions plain = colored ? null : this.resolve(e.particle);
        float dustSize = (float)Math.max(0.1, e.size);
        int n = (int)Math.round((double)e.count * this.lodScale(x, y, z));
        for (int i = 0; i < n; ++i) {
            if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                return;
            }
            ParticleOptions po = colored ? ParticleCompat.dust(e.rainbow ? ParticleManager.hsv((float)i / (float)Math.max(1, n), 0.85f, 1.0f) : e.color, dustSize) : plain;
            double ox = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread;
            double oy = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread;
            double oz = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread;
            double vx = (this.rng.nextDouble() - 0.5) * 2.0 * e.speed;
            double vy = this.rng.nextDouble() * e.speed;
            double vz = (this.rng.nextDouble() - 0.5) * 2.0 * e.speed;
            level.addParticle(po, x + ox, y + oy, z + oz, vx, vy, vz);
        }
    }

    private static int hsv(float h, float s, float v) {
        float g;
        float r;
        int i = (int)(h * 6.0f) % 6;
        float f = h * 6.0f - (float)Math.floor(h * 6.0f);
        float p = v * (1.0f - s);
        float q = v * (1.0f - f * s);
        float t = v * (1.0f - (1.0f - f) * s);
        return (int)(r * 255.0f) << 16 | (int)(g * 255.0f) << 8 | (int)((switch (i) {
            case 0 -> {
                r = v;
                g = t;
                yield p;
            }
            case 1 -> {
                r = q;
                g = v;
                yield p;
            }
            case 2 -> {
                r = p;
                g = v;
                yield t;
            }
            case 3 -> {
                r = p;
                g = q;
                yield v;
            }
            case 4 -> {
                r = t;
                g = p;
                yield v;
            }
            default -> {
                r = v;
                g = p;
                yield q;
            }
        }) * 255.0f);
    }

    public void burst(Level level, double x, double y, double z, String particleId, int count, double spread, double speed) {
        ParticleOptions po = this.resolve(particleId);
        int n = (int)Math.round((double)count * this.lodScale(x, y, z));
        for (int i = 0; i < n; ++i) {
            if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                return;
            }
            double ox = (this.rng.nextDouble() - 0.5) * 2.0 * spread;
            double oy = (this.rng.nextDouble() - 0.5) * 2.0 * spread;
            double oz = (this.rng.nextDouble() - 0.5) * 2.0 * spread;
            double vx = (this.rng.nextDouble() - 0.5) * 2.0 * speed;
            double vy = this.rng.nextDouble() * speed;
            double vz = (this.rng.nextDouble() - 0.5) * 2.0 * speed;
            level.addParticle(po, x + ox, y + oy, z + oz, vx, vy, vz);
        }
    }

    public double lodFactor(double x, double y, double z) {
        return this.lodScale(x, y, z);
    }

    public boolean dustAt(Level level, double x, double y, double z, int color, float dotSize, double vx, double vy, double vz) {
        if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
            return false;
        }
        level.addParticle(ParticleCompat.dust(color & 0xFFFFFF, Math.max(0.1f, dotSize)), x, y, z, vx, vy, vz);
        return true;
    }

    public void ring(Level level, double x, double y, double z, String particleId, int count, double radius, double outwardSpeed) {
        ParticleOptions po = this.resolve(particleId);
        int n = (int)Math.round((double)count * this.lodScale(x, y, z));
        for (int i = 0; i < n; ++i) {
            if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                return;
            }
            double a = Math.PI * 2 * (double)i / (double)Math.max(1, n);
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            level.addParticle(po, x + dx * radius, y + 0.15, z + dz * radius, dx * outwardSpeed, 0.03, dz * outwardSpeed);
        }
    }

    public void column(Level level, double x, double y, double z, String particleId, int height, int perLayer) {
        ParticleOptions po = this.resolve(particleId);
        for (int h = 0; h < height; ++h) {
            for (int j = 0; j < perLayer; ++j) {
                if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                    return;
                }
                level.addParticle(po, x + (this.rng.nextDouble() - 0.5) * 0.4, y + (double)h, z + (this.rng.nextDouble() - 0.5) * 0.4, 0.0, 0.02, 0.0);
            }
        }
    }

    public void single(Level level, String particleId, double x, double y, double z) {
        if (++this.spentThisDeath <= this.config.maxParticlesPerDeath) {
            level.addParticle(this.resolve(particleId), x, y, z, 0.0, 0.0, 0.0);
        }
    }

    public void puff(Level level, double x, double y, double z, String particleId, int count) {
        ParticleOptions po = this.resolve(particleId);
        int n = (int)Math.round((double)count * this.lodScale(x, y, z));
        for (int i = 0; i < n; ++i) {
            if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                return;
            }
            double a = this.rng.nextDouble() * 2.0 * Math.PI;
            double r = this.rng.nextDouble() * 0.4;
            level.addParticle(po, x + Math.cos(a) * r, y + this.rng.nextDouble() * 1.2, z + Math.sin(a) * r, Math.cos(a) * 0.08, 0.12 + this.rng.nextDouble() * 0.08, Math.sin(a) * 0.08);
        }
    }

    public static boolean isCustom(String particleId) {
        return particleId != null && particleId.startsWith("png:");
    }

    public void spriteBurst(Level level, double x, double y, double z, EffectConfig e) {
        if (this.sprites == null || this.textures == null || e.particle == null) {
            return;
        }
        Object texId = this.textures.textureId(e.particle.substring("png:".length()));
        if (texId == null) {
            return;
        }
        int n = (int)Math.round((double)e.count * this.lodScale(x, y, z));
        int argb = (int)(ParticleManager.clamp01(e.opacity) * 255.0) << 24 | e.color & 0xFFFFFF;
        int life = Math.max(4, (int)Math.round(e.lifetimeSeconds * 20.0));
        float size = (float)Math.max(0.05, 0.4 * e.size);
        float gravity = (float)(0.004 + e.gravity * 0.02);
        for (int i = 0; i < n; ++i) {
            if (++this.spentThisDeath > this.config.maxParticlesPerDeath) {
                return;
            }
            double ox = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread;
            double oy = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread + 0.5;
            double oz = (this.rng.nextDouble() - 0.5) * 2.0 * e.spread;
            double vx = (this.rng.nextDouble() - 0.5) * 2.0 * e.speed;
            double vy = this.rng.nextDouble() * e.speed + 0.02;
            double vz = (this.rng.nextDouble() - 0.5) * 2.0 * e.speed;
            this.sprites.spawn(texId, x + ox, y + oy, z + oz, vx, vy, vz, size, argb, life, gravity, e.rainbow);
        }
    }

    private static double clamp01(double v) {
        return v < 0.0 ? 0.0 : (v > 1.0 ? 1.0 : v);
    }

    public void sound(Level level, double x, double y, double z, String soundId, double volume, double pitch) {
        if (!this.config.playSounds) {
            return;
        }
        SoundEvent se = SOUNDS.getOrDefault(soundId, SoundEvents.FIREWORK_ROCKET_BLAST);
        level.playLocalSound(x, y, z, se, SoundSource.PLAYERS, (float)(volume * this.config.soundVolume), (float)pitch, false);
    }

    public static void previewSound(String soundId, double volume, double pitch) {
        SoundEvent se = SOUNDS.get(soundId);
        if (se == null) {
            return;
        }
        Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI(Holder.direct(se), (float)((float)pitch), (float)((float)Math.max(0.05, volume))));
    }

    public static String[] soundIds() {
        return SOUND_ORDER;
    }

    public static String soundName(String id) {
        int c;
        String n = SOUND_NAMES.get(id);
        if (n != null) {
            return n;
        }
        int n2 = c = id == null ? -1 : id.lastIndexOf(46);
        return c >= 0 ? id.substring(c + 1) : (id == null ? "?" : id);
    }

    static {
        PARTICLES.put("minecraft:crit", (ParticleOptions)ParticleTypes.CRIT);
        PARTICLES.put("minecraft:enchanted_hit", (ParticleOptions)ParticleTypes.ENCHANTED_HIT);
        PARTICLES.put("minecraft:flame", (ParticleOptions)ParticleTypes.FLAME);
        PARTICLES.put("minecraft:soul_fire_flame", (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME);
        PARTICLES.put("minecraft:lava", (ParticleOptions)ParticleTypes.LAVA);
        PARTICLES.put("minecraft:smoke", (ParticleOptions)ParticleTypes.SMOKE);
        PARTICLES.put("minecraft:large_smoke", (ParticleOptions)ParticleTypes.LARGE_SMOKE);
        PARTICLES.put("minecraft:cloud", (ParticleOptions)ParticleTypes.CLOUD);
        PARTICLES.put("minecraft:electric_spark", (ParticleOptions)ParticleTypes.ELECTRIC_SPARK);
        PARTICLES.put("minecraft:end_rod", (ParticleOptions)ParticleTypes.END_ROD);
        PARTICLES.put("minecraft:portal", (ParticleOptions)ParticleTypes.PORTAL);
        PARTICLES.put("minecraft:firework", (ParticleOptions)ParticleTypes.FIREWORK);
        PARTICLES.put("minecraft:flash", (ParticleOptions)ParticleTypes.FIREWORK);
        PARTICLES.put("minecraft:explosion", (ParticleOptions)ParticleTypes.EXPLOSION);
        PARTICLES.put("minecraft:explosion_emitter", (ParticleOptions)ParticleTypes.EXPLOSION_EMITTER);
        PARTICLES.put("minecraft:glow", (ParticleOptions)ParticleTypes.GLOW);
        PARTICLES.put("minecraft:heart", (ParticleOptions)ParticleTypes.HEART);
        PARTICLES.put("minecraft:damage_indicator", (ParticleOptions)ParticleTypes.DAMAGE_INDICATOR);
        PARTICLES.put("minecraft:sweep_attack", (ParticleOptions)ParticleTypes.SWEEP_ATTACK);
        PARTICLES.put("minecraft:totem_of_undying", (ParticleOptions)ParticleTypes.TOTEM_OF_UNDYING);
        PARTICLES.put("minecraft:sonic_boom", (ParticleOptions)ParticleTypes.SONIC_BOOM);
        ParticleManager.s("minecraft:entity.lightning_bolt.thunder", SoundEvents.LIGHTNING_BOLT_THUNDER);
        ParticleManager.s("minecraft:entity.lightning_bolt.impact", SoundEvents.LIGHTNING_BOLT_IMPACT);
        ParticleManager.s("minecraft:entity.generic.explode", SoundEvents.GENERIC_EXPLODE);
        ParticleManager.s("minecraft:entity.firework_rocket.blast", SoundEvents.FIREWORK_ROCKET_BLAST);
        ParticleManager.s("minecraft:entity.firework_rocket.large_blast", SoundEvents.FIREWORK_ROCKET_LARGE_BLAST);
        ParticleManager.s("minecraft:entity.firework_rocket.launch", SoundEvents.FIREWORK_ROCKET_LAUNCH);
        ParticleManager.s("minecraft:entity.ender_dragon.growl", SoundEvents.ENDER_DRAGON_GROWL);
        ParticleManager.s("minecraft:entity.ender_dragon.death", SoundEvents.ENDER_DRAGON_DEATH);
        ParticleManager.s("minecraft:entity.wither.spawn", SoundEvents.WITHER_SPAWN);
        ParticleManager.s("minecraft:entity.wither.death", SoundEvents.WITHER_DEATH);
        ParticleManager.s("minecraft:block.anvil.land", SoundEvents.ANVIL_LAND);
        ParticleManager.s("minecraft:entity.player.levelup", SoundEvents.PLAYER_LEVELUP);
        ParticleManager.s("minecraft:item.totem.use", SoundEvents.TOTEM_USE);
        ParticleManager.s("minecraft:block.beacon.activate", SoundEvents.BEACON_ACTIVATE);
        ParticleManager.s("minecraft:entity.experience_orb.pickup", SoundEvents.EXPERIENCE_ORB_PICKUP);
        ParticleManager.s("minecraft:ui.toast.challenge_complete", SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        ParticleManager.s("minecraft:block.amethyst_block.chime", SoundEvents.AMETHYST_BLOCK_CHIME);
        ParticleManager.s("minecraft:block.bell.use", SoundEvents.BELL_BLOCK);
        ParticleManager.s("minecraft:event.raid.horn", SoundEvents.RAID_HORN);
        ParticleManager.s("minecraft:item.trident.thunder", SoundEvents.TRIDENT_THUNDER);
        ParticleManager.s("minecraft:entity.arrow.hit_player", SoundEvents.ARROW_HIT_PLAYER);
        ParticleManager.s("minecraft:entity.player.attack.crit", SoundEvents.PLAYER_ATTACK_CRIT);
        ParticleManager.s("minecraft:entity.player.attack.knockback", SoundEvents.PLAYER_ATTACK_KNOCKBACK);
        ParticleManager.s("minecraft:entity.player.attack.strong", SoundEvents.PLAYER_ATTACK_STRONG);
        ParticleManager.s("minecraft:entity.player.attack.sweep", SoundEvents.PLAYER_ATTACK_SWEEP);
        ParticleManager.s("minecraft:block.note_block.pling", SoundEvents.NOTE_BLOCK_PLING);
        ParticleManager.s("minecraft:block.note_block.bell", SoundEvents.NOTE_BLOCK_BELL);
        SOUND_ORDER = new String[]{"minecraft:entity.lightning_bolt.thunder", "minecraft:entity.generic.explode", "minecraft:entity.firework_rocket.blast", "minecraft:entity.firework_rocket.large_blast", "minecraft:entity.firework_rocket.launch", "minecraft:entity.ender_dragon.growl", "minecraft:entity.ender_dragon.death", "minecraft:entity.wither.spawn", "minecraft:entity.wither.death", "minecraft:block.anvil.land", "minecraft:entity.player.levelup", "minecraft:item.totem.use", "minecraft:block.beacon.activate", "minecraft:entity.experience_orb.pickup", "minecraft:ui.toast.challenge_complete", "minecraft:block.amethyst_block.chime", "minecraft:block.bell.use", "minecraft:event.raid.horn", "minecraft:item.trident.thunder"};
        SOUND_NAMES = new HashMap<String, String>();
        SOUND_NAMES.put("minecraft:entity.lightning_bolt.thunder", "Thunder");
        SOUND_NAMES.put("minecraft:entity.generic.explode", "Explosion");
        SOUND_NAMES.put("minecraft:entity.firework_rocket.blast", "Firework Blast");
        SOUND_NAMES.put("minecraft:entity.firework_rocket.large_blast", "Big Firework");
        SOUND_NAMES.put("minecraft:entity.firework_rocket.launch", "Firework Launch");
        SOUND_NAMES.put("minecraft:entity.ender_dragon.growl", "Dragon Growl");
        SOUND_NAMES.put("minecraft:entity.ender_dragon.death", "Dragon Death");
        SOUND_NAMES.put("minecraft:entity.wither.spawn", "Wither Spawn");
        SOUND_NAMES.put("minecraft:entity.wither.death", "Wither Death");
        SOUND_NAMES.put("minecraft:block.anvil.land", "Anvil Land");
        SOUND_NAMES.put("minecraft:entity.player.levelup", "Level Up");
        SOUND_NAMES.put("minecraft:item.totem.use", "Totem");
        SOUND_NAMES.put("minecraft:block.beacon.activate", "Beacon");
        SOUND_NAMES.put("minecraft:entity.experience_orb.pickup", "XP Pickup");
        SOUND_NAMES.put("minecraft:ui.toast.challenge_complete", "Challenge Done");
        SOUND_NAMES.put("minecraft:block.amethyst_block.chime", "Amethyst Chime");
        SOUND_NAMES.put("minecraft:block.bell.use", "Bell");
        SOUND_NAMES.put("minecraft:event.raid.horn", "Raid Horn");
        SOUND_NAMES.put("minecraft:item.trident.thunder", "Trident Thunder");
    }
}

