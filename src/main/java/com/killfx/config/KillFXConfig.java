package com.killfx.config;


import java.util.ArrayList;
import java.util.List;

public class KillFXConfig {
    public boolean enabled = true;
    public String activePreset = "Cosmic Pack";
    public int maxParticlesPerDeath = 250;
    public int globalParticleBudget = 3000;
    public double maxEffectDistance = 48.0;
    public boolean lod = true;
    public boolean playSounds = true;
    public double soundVolume = 1.0;
    public boolean hitSoundEnabled = false;
    public String hitSound = "minecraft:entity.arrow.hit_player";
    public double hitSoundVolume = 1.0;
    public double hitSoundPitch = 1.0;
    public boolean hitSoundCritOnly = false;
    public boolean hitSoundOverrideHit = false;
    public boolean hitSoundOverrideCrit = false;
    public boolean critEnabled = false;
    public boolean critUseVanilla = false;
    public boolean critReplaceCrit = true;
    public boolean critReplaceSweep = false;
    public boolean critReplaceEnchanted = false;
    public String critEvent = "ANY_HIT";
    public String critTexture = "";
    public boolean critRandomTexture = false;
    public double critSize = 0.5;
    public double critOpacity = 1.0;
    public double critLifetime = 0.5;
    public int critCount = 1;
    public double critRotationSpeed = 0.0;
    public boolean critRandomRotation = true;
    public boolean critGlow = true;
    public double critVelocityMult = 1.0;
    public double critGravityMult = 0.2;
    public double critSpread = 0.15;
    public double critUpwardVelocity = 0.05;
    public double critFadeSpeed = 1.0;
    public int critColor = 0xFFFFFF;
    public boolean critRainbow = false;
    public boolean critAdditive = false;
    public boolean critTrails = false;
    public List<String> tpKillServers = new ArrayList<String>(List.of("stray.gg"));
    public boolean bypassTpKills = false;
    public boolean debug = false;
    public int openKey = 75;
    public int configVersion = 1;

    public void applyVanillaCritStyle() {
        this.critEnabled = true;
        this.critUseVanilla = false;
        this.critReplaceCrit = true;
        this.critReplaceSweep = false;
        this.critReplaceEnchanted = false;
        this.critEvent = "ANY_HIT";
        this.critRandomTexture = false;
        this.critSize = 0.2;
        this.critOpacity = 1.0;
        this.critLifetime = 0.35;
        this.critCount = 1;
        this.critRotationSpeed = 0.0;
        this.critRandomRotation = false;
        this.critGlow = false;
        this.critVelocityMult = 0.4;
        this.critGravityMult = 1.0;
        this.critSpread = 0.0;
        this.critUpwardVelocity = 0.0;
        this.critFadeSpeed = 1.0;
        this.critColor = 0xFFFFFF;
        this.critRainbow = false;
        this.critAdditive = false;
        this.critTrails = false;
    }

    public void resetToDefaults() {
        KillFXConfig d = new KillFXConfig();
        this.enabled = d.enabled;
        this.activePreset = d.activePreset;
        this.maxParticlesPerDeath = d.maxParticlesPerDeath;
        this.globalParticleBudget = d.globalParticleBudget;
        this.maxEffectDistance = d.maxEffectDistance;
        this.lod = d.lod;
        this.playSounds = d.playSounds;
        this.soundVolume = d.soundVolume;
        this.critEnabled = d.critEnabled;
        this.critUseVanilla = d.critUseVanilla;
        this.critReplaceCrit = d.critReplaceCrit;
        this.critReplaceSweep = d.critReplaceSweep;
        this.critReplaceEnchanted = d.critReplaceEnchanted;
        this.critEvent = d.critEvent;
        this.critTexture = d.critTexture;
        this.critRandomTexture = d.critRandomTexture;
        this.critSize = d.critSize;
        this.critOpacity = d.critOpacity;
        this.critLifetime = d.critLifetime;
        this.critCount = d.critCount;
        this.critRotationSpeed = d.critRotationSpeed;
        this.critRandomRotation = d.critRandomRotation;
        this.critGlow = d.critGlow;
        this.critVelocityMult = d.critVelocityMult;
        this.critGravityMult = d.critGravityMult;
        this.critSpread = d.critSpread;
        this.critUpwardVelocity = d.critUpwardVelocity;
        this.critFadeSpeed = d.critFadeSpeed;
        this.critColor = d.critColor;
        this.critRainbow = d.critRainbow;
        this.critAdditive = d.critAdditive;
        this.critTrails = d.critTrails;
        this.bypassTpKills = d.bypassTpKills;
        this.tpKillServers = new ArrayList<String>(d.tpKillServers);
        this.debug = d.debug;
        this.openKey = d.openKey;
    }
}

