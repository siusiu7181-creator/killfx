package com.killfx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.killfx.config.CritEvent;
import com.killfx.config.KillFXConfig;
import com.killfx.render.SpriteParticleRenderer;
import com.killfx.texture.CritTextureManager;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class CritReplacer {
    private static KillFXConfig config;
    private static CritTextureManager textures;
    private static SpriteParticleRenderer sprites;
    private static String cachedName;
    private static Object cachedId;
    private static float cachedAspect;
    public static int replacedCount;

    private CritReplacer() {
    }

    public static void init(KillFXConfig cfg, CritTextureManager critTextures, SpriteParticleRenderer spriteRenderer) {
        config = cfg;
        textures = critTextures;
        sprites = spriteRenderer;
    }

    public static boolean shouldReplace(ParticleType<?> type, double x, double y, double z) {
        boolean wanted;
        if (config == null || !CritReplacer.config.critEnabled || CritReplacer.config.critUseVanilla || type == null) {
            return false;
        }
        boolean bl = wanted = type == ParticleTypes.CRIT && CritReplacer.config.critReplaceCrit || type == ParticleTypes.ENCHANTED_HIT && CritReplacer.config.critReplaceEnchanted || type == ParticleTypes.SWEEP_ATTACK && CritReplacer.config.critReplaceSweep;
        if (!wanted || CritReplacer.resolveTexture() == null) {
            return false;
        }
        return CritReplacer.passesEvent(x, y, z);
    }

    public static void spawn(double x, double y, double z, double dx, double dy, double dz) {
        Object id = CritReplacer.resolveTexture();
        if (id == null || sprites == null || config == null) {
            return;
        }
        CritReplacer.emit(id, cachedAspect, x, y, z, dx, dy, dz);
        ++replacedCount;
    }

    public static void preview() {
        Object id = CritReplacer.resolveTexture();
        if (id == null || sprites == null || config == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) {
            return;
        }
        Vec3 eye = p.getEyePosition();
        float yaw = (float)Math.toRadians(p.getYRot());
        double cx = eye.x - Math.sin(yaw) * 1.8;
        double cy = p.getY() + 1.0;
        double cz = eye.z + Math.cos(yaw) * 1.8;
        for (int i = 0; i < 4; ++i) {
            CritReplacer.emit(id, cachedAspect, cx, cy, cz, 0.0, 0.1, 0.0);
        }
    }

    private static void emit(Object id, float aspect, double x, double y, double z, double baseVx, double baseVy, double baseVz) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int alpha = CritReplacer.clampByte((int)Math.round(CritReplacer.clamp01(CritReplacer.config.critOpacity) * 255.0));
        int argb = alpha << 24 | CritReplacer.config.critColor & 0xFFFFFF;
        int life = Math.max(2, (int)Math.round(CritReplacer.config.critLifetime * 20.0));
        float gravity = (float)(CritReplacer.config.critGravityMult * 0.01);
        float spin = (float)CritReplacer.config.critRotationSpeed;
        boolean glow = CritReplacer.config.critGlow || CritReplacer.config.critAdditive;
        float fadeExp = (float)Math.max(0.1, CritReplacer.config.critFadeSpeed);
        int count = Math.max(1, Math.min(20, CritReplacer.config.critCount));
        for (int i = 0; i < count; ++i) {
            double vx = baseVx * CritReplacer.config.critVelocityMult + (rnd.nextDouble() - 0.5) * CritReplacer.config.critSpread;
            double vy = baseVy * CritReplacer.config.critVelocityMult + CritReplacer.config.critUpwardVelocity + (rnd.nextDouble() - 0.5) * CritReplacer.config.critSpread;
            double vz = baseVz * CritReplacer.config.critVelocityMult + (rnd.nextDouble() - 0.5) * CritReplacer.config.critSpread;
            float roll = CritReplacer.config.critRandomRotation ? rnd.nextFloat() * 360.0f : 0.0f;
            sprites.spawnCrit(id, x, y, z, vx, vy, vz, (float)CritReplacer.config.critSize, argb, life, gravity, CritReplacer.config.critRainbow, aspect, roll, spin, glow, fadeExp, CritReplacer.config.critTrails);
        }
    }

    private static Object resolveTexture() {
        List<String> all;
        if (config == null || textures == null) {
            return null;
        }
        String name = CritReplacer.config.critTexture;
        if (CritReplacer.config.critRandomTexture && !(all = textures.list()).isEmpty()) {
            name = all.get(ThreadLocalRandom.current().nextInt(all.size()));
        }
        if (name == null || name.isEmpty()) {
            return null;
        }
        if (!name.equals(cachedName)) {
            cachedName = name;
            cachedId = textures.textureId(name);
            cachedAspect = textures.aspect(name);
        }
        return cachedId;
    }

    private static boolean passesEvent(double x, double y, double z) {
        CritEvent ev = CritEvent.from(CritReplacer.config.critEvent);
        if (ev == CritEvent.ANY_HIT) {
            return true;
        }
        LivingEntity victim = CritReplacer.nearestLiving(x, y, z, 2.5);
        if (victim == null) {
            return false;
        }
        boolean isPlayer = victim instanceof Player;
        boolean dying = victim.isDeadOrDying() || victim.getHealth() <= 0.0f;
        return switch (ev) {
            case CritEvent.PLAYER_HIT -> isPlayer;
            case CritEvent.MOB_HIT -> {
                if (!isPlayer) {
                    yield true;
                }
                yield false;
            }
            case CritEvent.PLAYER_KILL -> {
                if (isPlayer && dying) {
                    yield true;
                }
                yield false;
            }
            case CritEvent.MOB_KILL -> {
                if (!isPlayer && dying) {
                    yield true;
                }
                yield false;
            }
            default -> true;
        };
    }

    private static LivingEntity nearestLiving(double x, double y, double z, double radius) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        double best = radius * radius;
        LivingEntity found = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            LivingEntity living;
            double d;
            if (!(e instanceof LivingEntity) || !((d = (living = (LivingEntity)e).distanceToSqr(x, y, z)) < best)) continue;
            best = d;
            found = living;
        }
        return found;
    }

    public static void invalidate() {
        cachedName = null;
        cachedId = null;
        cachedAspect = 1.0f;
    }

    private static double clamp01(double v) {
        return v < 0.0 ? 0.0 : (v > 1.0 ? 1.0 : v);
    }

    private static int clampByte(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    static {
        cachedAspect = 1.0f;
        replacedCount = 0;
    }
}

