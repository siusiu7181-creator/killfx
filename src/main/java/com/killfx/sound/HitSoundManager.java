package com.killfx.sound;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import com.killfx.client.KillFXClient;
import com.killfx.compat.PlatformCompat;
import com.killfx.config.ConfigManager;
import com.killfx.config.KillFXConfig;
import com.killfx.particle.ParticleManager;
import com.killfx.sound.CustomAudio;
import com.killfx.util.KillFX;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class HitSoundManager {
    public static final String CUSTOM_PREFIX = "custom:";
    private static final String[] BUILTIN = new String[]{"minecraft:entity.arrow.hit_player", "minecraft:entity.player.attack.crit", "minecraft:entity.player.attack.strong", "minecraft:entity.player.attack.knockback", "minecraft:entity.player.attack.sweep", "minecraft:block.anvil.land", "minecraft:block.note_block.pling", "minecraft:block.note_block.bell", "minecraft:block.amethyst_block.chime", "minecraft:block.bell.use", "minecraft:entity.experience_orb.pickup", "minecraft:entity.player.levelup"};
    private static final Map<String, String> NAMES = new LinkedHashMap<String, String>();
    private final Path dir;
    private final List<String> customs = new ArrayList<String>();
    private static final String CRIT_PATH = "entity.player.attack.crit";
    private static final Set<String> HIT_PATHS;

    public HitSoundManager() {
        this.dir = FabricLoader.getInstance().getConfigDir().resolve("killfx").resolve("hitsounds");
    }

    public Path directory() {
        return this.dir;
    }

    public void load() {
        this.customs.clear();
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            try (Stream<Path> s = Files.list(this.dir);){
                s.filter(p -> p.toString().toLowerCase().endsWith(".ogg")).sorted().forEach(p -> this.customs.add(p.getFileName().toString()));
            }
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to scan hit sounds", (Throwable)e);
        }
        CustomAudio.clearCache();
    }

    public List<String> options() {
        ArrayList<String> o = new ArrayList<String>(Arrays.asList(BUILTIN));
        for (String c : this.customs) {
            o.add(CUSTOM_PREFIX + c);
        }
        return o;
    }

    public String label(String id) {
        if (id == null || id.isEmpty()) {
            return "None";
        }
        if (id.startsWith(CUSTOM_PREFIX)) {
            return "\u2605 " + id.substring(CUSTOM_PREFIX.length());
        }
        String n = NAMES.get(id);
        return n != null ? n : id;
    }

    public void play(KillFXConfig cfg, boolean crit) {
        if (!cfg.hitSoundEnabled) {
            return;
        }
        if (cfg.hitSoundCritOnly && !crit) {
            return;
        }
        this.preview(cfg);
    }

    public void preview(KillFXConfig cfg) {
        String id = cfg.hitSound;
        if (id == null || id.isEmpty()) {
            return;
        }
        double v = cfg.hitSoundVolume;
        double p = cfg.hitSoundPitch;
        if (id.startsWith(CUSTOM_PREFIX)) {
            CustomAudio.play(this.dir.resolve(id.substring(CUSTOM_PREFIX.length())), v, p);
        } else {
            ParticleManager.previewSound(id, v, p);
        }
    }

    public void openFolder() {
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            PlatformCompat.openFolder(this.dir);
        }
        catch (Exception e) {
            KillFX.LOGGER.warn("[KillFX] Failed to open hit sounds folder", (Throwable)e);
        }
    }

    public static boolean isCrit(LocalPlayer p, Entity target) {
        if (p == null) {
            return false;
        }
        return p.fallDistance > 0.0f && !p.onGround() && !p.onClimbable() && !p.isInWater() && !p.hasEffect(MobEffects.BLINDNESS) && !p.isPassenger() && target instanceof LivingEntity && !p.isSprinting() && p.getAttackStrengthScale(0.5f) > 0.9f;
    }

    public static boolean shouldMuteVanilla(String path) {
        if (path == null) {
            return false;
        }
        ConfigManager cm = KillFXClient.config();
        if (cm == null) {
            return false;
        }
        KillFXConfig c = cm.get();
        if (!c.hitSoundEnabled) {
            return false;
        }
        if (path.equals(CRIT_PATH)) {
            return c.hitSoundOverrideCrit;
        }
        return c.hitSoundOverrideHit && !c.hitSoundCritOnly && HIT_PATHS.contains(path);
    }

    static {
        NAMES.put("minecraft:entity.arrow.hit_player", "Bow Ding (classic)");
        NAMES.put("minecraft:entity.player.attack.crit", "Crit");
        NAMES.put("minecraft:entity.player.attack.strong", "Strong Hit");
        NAMES.put("minecraft:entity.player.attack.knockback", "Knockback");
        NAMES.put("minecraft:entity.player.attack.sweep", "Sweep");
        NAMES.put("minecraft:block.anvil.land", "Anvil");
        NAMES.put("minecraft:block.note_block.pling", "Note: Pling");
        NAMES.put("minecraft:block.note_block.bell", "Note: Bell");
        NAMES.put("minecraft:block.amethyst_block.chime", "Amethyst");
        NAMES.put("minecraft:block.bell.use", "Bell");
        NAMES.put("minecraft:entity.experience_orb.pickup", "XP Pickup");
        NAMES.put("minecraft:entity.player.levelup", "Level Up");
        HIT_PATHS = Set.of("entity.player.attack.strong", "entity.player.attack.weak", "entity.player.attack.knockback", "entity.player.attack.sweep", "entity.player.attack.nodamage");
    }
}

