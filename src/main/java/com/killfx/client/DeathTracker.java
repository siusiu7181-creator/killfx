package com.killfx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.killfx.client.DeathContext;
import com.killfx.client.ServerCompat;
import com.killfx.effect.EffectManager;
import com.killfx.util.AttackTracker;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public final class DeathTracker {
    private static final long KILL_WINDOW_MS = 4000L;
    private static final long DAMAGE_WINDOW_MS = 6000L;
    private static final long REFIRE_COOLDOWN_MS = 1200L;
    private static final long TP_KILL_WINDOW_MS = 1500L;
    private static final double TELEPORT_DIST_SQR = 64.0;
    public static int detectionCount = 0;
    private static DeathTracker active;
    private final EffectManager effects;
    private final Map<Integer, Float> lastHealth = new HashMap<Integer, Float>();
    private final Map<Integer, Vec3> lastPos = new HashMap<Integer, Vec3>();
    private final Map<Integer, Long> firedAt = new HashMap<Integer, Long>();

    public DeathTracker(EffectManager effects) {
        this.effects = effects;
        active = this;
    }

    public static void onDeathEvent(LivingEntity living) {
        if (active != null && living != null) {
            active.fire(living, System.currentTimeMillis());
        }
    }

    public void onDeathMessage(double x, double y, double z, LivingEntity victim, int victimId, boolean localKill, boolean victimIsPlayer) {
        long now = System.currentTimeMillis();
        if (victimId >= 0) {
            Long last = this.firedAt.get(victimId);
            if (last != null && now - last < 1200L) {
                return;
            }
            this.firedAt.put(victimId, now);
        }
        ++detectionCount;
        try {
            this.effects.onDeathAt(x, y, z, victim, localKill, victimIsPlayer);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public void tick(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null) {
            this.lastHealth.clear();
            this.lastPos.clear();
            this.firedAt.clear();
            return;
        }
        long now = System.currentTimeMillis();
        boolean tpServer = ServerCompat.isTpKillServer();
        HashSet<Integer> seen = new HashSet<Integer>();
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity)) continue;
            LivingEntity living = (LivingEntity)e;
            int id2 = living.getId();
            seen.add(id2);
            float hp = living.getHealth();
            Float prev = this.lastHealth.get(id2);
            if (prev != null && prev.floatValue() > 0.0f && (hp <= 0.0f || living.isDeadOrDying())) {
                this.fire(living, now);
            }
            this.lastHealth.put(id2, Float.valueOf(hp));
            Vec3 cur = living.position();
            Vec3 was = this.lastPos.get(id2);
            if (tpServer && living instanceof Player && was != null && was.distanceToSqr(cur) > 64.0 && AttackTracker.recentlyAttacked(id2, 1500L)) {
                this.fireAt(living, was, now);
            }
            this.lastPos.put(id2, cur);
        }
        this.lastHealth.keySet().retainAll(seen);
        this.firedAt.values().removeIf(t -> now - t > 4800L);
        this.lastPos.keySet().removeIf(id -> !seen.contains(id) && !this.firedAt.containsKey(id));
    }

    public void onUnload(Entity e) {
        if (!(e instanceof LivingEntity)) {
            return;
        }
        LivingEntity living = (LivingEntity)e;
        long now = System.currentTimeMillis();
        int id = living.getId();
        if (living.getHealth() <= 0.0f || living.isDeadOrDying()) {
            this.fire(living, now);
            return;
        }
        if (living instanceof Player && ServerCompat.isTpKillServer() && AttackTracker.recentlyAttacked(id, 1500L)) {
            Vec3 pos = this.lastPos.getOrDefault(id, living.position());
            this.fireAt(living, pos, now);
        }
    }

    private void fire(LivingEntity living, long now) {
        int id = living.getId();
        Long last = this.firedAt.get(id);
        if (last != null && now - last < 1200L) {
            return;
        }
        this.firedAt.put(id, now);
        ++detectionCount;
        boolean localKill = AttackTracker.recentlyAttacked(id, 4000L);
        boolean damagedByLocal = AttackTracker.recentlyAttacked(id, 6000L);
        try {
            this.effects.onDeath(new DeathContext(living), localKill, damagedByLocal);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void fireAt(LivingEntity living, Vec3 pos, long now) {
        int id = living.getId();
        Long last = this.firedAt.get(id);
        if (last != null && now - last < 1200L) {
            return;
        }
        this.firedAt.put(id, now);
        ++detectionCount;
        boolean localKill = AttackTracker.recentlyAttacked(id, 4000L);
        try {
            this.effects.onDeathAt(pos.x, pos.y, pos.z, living, localKill, living instanceof Player);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

