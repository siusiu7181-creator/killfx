package com.killfx.effect;


import com.killfx.effect.EffectType;

public class EffectConfig {
    public EffectType type = EffectType.PARTICLE_BURST;
    public boolean enabled = true;
    public String particle = "minecraft:crit";
    public int count = 40;
    public double size = 1.0;
    public double spread = 0.6;
    public double speed = 0.25;
    public double gravity = 0.0;
    public double lifetimeSeconds = 1.0;
    public boolean rainbow = false;
    public int color = 0xFFFFFF;
    public double opacity = 1.0;
    public double glow = 0.0;
    public int spiralCount = 3;
    public double spiralSpacing = 0.45;
    public double spiralTurns = 3.0;
    public int[] spiralColors = new int[]{0xFF4040, 4235519, 5308256, 16764976, 12603647, 16744496, 4259808, 16732320};
    public boolean lightningFlash = true;
    public int lightningBolts = 1;
    public boolean ghostUseVictimSkin = true;
    public boolean ghostParticles = true;
    public double ghostRiseSpeed = 0.55;
    public double ghostDurationSeconds = 2.2;
    public double ghostScale = 1.0;
    public double ghostSpin = 45.0;
    public double ghostAlpha = 0.65;
    public double ghostSway = 0.12;
    public double ghostFlyDistance = 0.0;
    public double ghostFlySpeed = 0.0;
    public boolean ghostFaceVictim = true;
    public boolean ghostOpaque = false;
    public String sound = "minecraft:entity.firework_rocket.blast";
    public double volume = 1.0;
    public double pitch = 1.0;

    public EffectConfig copy() {
        EffectConfig c = new EffectConfig();
        c.type = this.type;
        c.enabled = this.enabled;
        c.particle = this.particle;
        c.count = this.count;
        c.size = this.size;
        c.spread = this.spread;
        c.speed = this.speed;
        c.gravity = this.gravity;
        c.lifetimeSeconds = this.lifetimeSeconds;
        c.rainbow = this.rainbow;
        c.color = this.color;
        c.opacity = this.opacity;
        c.glow = this.glow;
        c.spiralCount = this.spiralCount;
        c.spiralSpacing = this.spiralSpacing;
        c.spiralTurns = this.spiralTurns;
        c.spiralColors = this.spiralColors == null ? null : (int[])this.spiralColors.clone();
        c.lightningFlash = this.lightningFlash;
        c.lightningBolts = this.lightningBolts;
        c.ghostUseVictimSkin = this.ghostUseVictimSkin;
        c.ghostParticles = this.ghostParticles;
        c.ghostRiseSpeed = this.ghostRiseSpeed;
        c.ghostDurationSeconds = this.ghostDurationSeconds;
        c.ghostScale = this.ghostScale;
        c.ghostSpin = this.ghostSpin;
        c.ghostAlpha = this.ghostAlpha;
        c.ghostSway = this.ghostSway;
        c.ghostFlyDistance = this.ghostFlyDistance;
        c.ghostFlySpeed = this.ghostFlySpeed;
        c.ghostFaceVictim = this.ghostFaceVictim;
        c.ghostOpaque = this.ghostOpaque;
        c.sound = this.sound;
        c.volume = this.volume;
        c.pitch = this.pitch;
        return c;
    }

    public void copyFrom(EffectConfig o) {
        this.type = o.type;
        this.enabled = o.enabled;
        this.particle = o.particle;
        this.count = o.count;
        this.size = o.size;
        this.spread = o.spread;
        this.speed = o.speed;
        this.gravity = o.gravity;
        this.lifetimeSeconds = o.lifetimeSeconds;
        this.rainbow = o.rainbow;
        this.color = o.color;
        this.opacity = o.opacity;
        this.glow = o.glow;
        this.spiralCount = o.spiralCount;
        this.spiralSpacing = o.spiralSpacing;
        this.spiralTurns = o.spiralTurns;
        this.spiralColors = o.spiralColors == null ? null : (int[])o.spiralColors.clone();
        this.lightningFlash = o.lightningFlash;
        this.lightningBolts = o.lightningBolts;
        this.ghostUseVictimSkin = o.ghostUseVictimSkin;
        this.ghostParticles = o.ghostParticles;
        this.ghostRiseSpeed = o.ghostRiseSpeed;
        this.ghostDurationSeconds = o.ghostDurationSeconds;
        this.ghostScale = o.ghostScale;
        this.ghostSpin = o.ghostSpin;
        this.ghostAlpha = o.ghostAlpha;
        this.ghostSway = o.ghostSway;
        this.ghostFlyDistance = o.ghostFlyDistance;
        this.ghostFlySpeed = o.ghostFlySpeed;
        this.ghostFaceVictim = o.ghostFaceVictim;
        this.ghostOpaque = o.ghostOpaque;
        this.sound = o.sound;
        this.volume = o.volume;
        this.pitch = o.pitch;
    }
}

