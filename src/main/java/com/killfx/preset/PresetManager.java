package com.killfx.preset;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectType;
import com.killfx.preset.Preset;
import com.killfx.trigger.EntityFilter;
import com.killfx.trigger.KillSource;
import com.killfx.util.KillFX;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class PresetManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir;
    private final Map<String, Preset> presets = new LinkedHashMap<String, Preset>();

    public PresetManager() {
        this.dir = FabricLoader.getInstance().getConfigDir().resolve("killfx").resolve("presets");
    }

    public Collection<Preset> all() {
        return this.presets.values();
    }

    public Set<String> names() {
        return this.presets.keySet();
    }

    public Preset get(String name) {
        return this.presets.get(name);
    }

    public Path directory() {
        return this.dir;
    }

    public void load() {
        this.presets.clear();
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            try (Stream<Path> s = Files.list(this.dir);){
                s.filter(p -> p.toString().endsWith(".json")).forEach(this::loadOne);
            }
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to read presets", (Throwable)e);
        }
        if (this.presets.isEmpty()) {
            this.createDefaults();
        }
    }

    private void loadOne(Path p) {
        try {
            Preset preset = (Preset)GSON.fromJson(Files.readString(p), Preset.class);
            if (preset != null && preset.name != null) {
                this.presets.put(preset.name, preset);
            }
        }
        catch (Exception e) {
            KillFX.LOGGER.warn("[KillFX] Bad preset file {}", (Object)p, (Object)e);
        }
    }

    public void save(Preset preset) {
        this.presets.put(preset.name, preset);
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Files.writeString(this.dir.resolve(PresetManager.sanitize(preset.name) + ".json"), (CharSequence)GSON.toJson((Object)preset), new OpenOption[0]);
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to save preset {}", (Object)preset.name, (Object)e);
        }
    }

    public void replaceAll(Collection<Preset> incoming) {
        if (incoming == null || incoming.isEmpty()) {
            return;
        }
        for (String n : new ArrayList<String>(this.presets.keySet())) {
            this.delete(n);
        }
        for (Preset p : incoming) {
            if (p == null || p.name == null || p.name.isBlank()) continue;
            this.save(p);
        }
        this.load();
    }

    public void delete(String name) {
        Preset removed = this.presets.remove(name);
        if (removed == null) {
            return;
        }
        try {
            Files.deleteIfExists(this.dir.resolve(PresetManager.sanitize(name) + ".json"));
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to delete preset file {}", (Object)name, (Object)e);
        }
    }

    public String rename(String oldName, String newName) {
        Preset p = this.presets.get(oldName);
        if (p == null || newName == null) {
            return null;
        }
        if (((String)(newName = ((String)newName).trim())).isEmpty() || ((String)newName).equals(oldName)) {
            return oldName;
        }
        while (this.presets.containsKey(newName)) {
            newName = (String)newName + "_";
        }
        this.presets.remove(oldName);
        try {
            Files.deleteIfExists(this.dir.resolve(PresetManager.sanitize(oldName) + ".json"));
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to delete old preset file {}", (Object)oldName, (Object)e);
        }
        p.name = newName;
        this.save(p);
        return newName;
    }

    public Preset duplicate(String name, String newName) {
        Preset src = this.get(name);
        if (src == null) {
            return null;
        }
        Preset copy = (Preset)GSON.fromJson(GSON.toJson((Object)src), Preset.class);
        copy.name = newName;
        this.save(copy);
        return copy;
    }

    private static String sanitize(String s) {
        return s.replaceAll("[^A-Za-z0-9-_]", "_");
    }

    public void resetDefaults() {
        for (String name : new ArrayList<String>(this.presets.keySet())) {
            this.delete(name);
        }
        this.presets.clear();
        this.createDefaults();
    }

    private void createDefaults() {
        this.save(this.pvp());
        this.save(this.fire());
        this.save(this.lightning());
        this.save(this.cosmic());
        this.save(this.spiral());
        this.save(this.minimal());
    }

    private static EffectConfig burst(String particle, int count, double spread, double speed) {
        EffectConfig e = new EffectConfig();
        e.type = EffectType.PARTICLE_BURST;
        e.particle = particle;
        e.count = count;
        e.spread = spread;
        e.speed = speed;
        return e;
    }

    private static EffectConfig of(EffectType type) {
        EffectConfig e = new EffectConfig();
        e.type = type;
        return e;
    }

    private static EffectConfig sound(String id, double vol, double pitch) {
        EffectConfig e = PresetManager.of(EffectType.SOUND);
        e.sound = id;
        e.volume = vol;
        e.pitch = pitch;
        return e;
    }

    private Preset pvp() {
        Preset p = new Preset();
        p.name = "PvP Pack";
        p.trigger.entityFilter = EntityFilter.PLAYERS;
        p.trigger.killSource = KillSource.LOCAL_PLAYER_KILL;
        p.effects.add(PresetManager.burst("minecraft:crit", 60, 0.5, 0.35));
        p.effects.add(PresetManager.burst("minecraft:enchanted_hit", 30, 0.45, 0.3));
        p.effects.add(PresetManager.of(EffectType.LIGHTNING));
        p.effects.add(PresetManager.sound("minecraft:entity.lightning_bolt.thunder", 0.6, 1.2));
        return p;
    }

    private Preset fire() {
        Preset p = new Preset();
        p.name = "Fire Pack";
        p.trigger.entityFilter = EntityFilter.ANY;
        p.trigger.killSource = KillSource.ANY_DEATH;
        p.effects.add(PresetManager.burst("minecraft:flame", 50, 0.5, 0.2));
        p.effects.add(PresetManager.burst("minecraft:lava", 12, 0.4, 0.15));
        p.effects.add(PresetManager.of(EffectType.FIREWORK));
        return p;
    }

    private Preset lightning() {
        Preset p = new Preset();
        p.name = "Lightning Pack";
        p.trigger.entityFilter = EntityFilter.ANY;
        p.trigger.killSource = KillSource.ANY_DEATH;
        p.effects.add(PresetManager.of(EffectType.LIGHTNING));
        p.effects.add(PresetManager.of(EffectType.GLOW_FLASH));
        p.effects.add(PresetManager.burst("minecraft:electric_spark", 40, 0.4, 0.4));
        return p;
    }

    private Preset cosmic() {
        Preset p = new Preset();
        p.name = "Cosmic Pack";
        p.trigger.entityFilter = EntityFilter.ANY;
        p.trigger.killSource = KillSource.ANY_DEATH;
        EffectConfig sw = PresetManager.of(EffectType.SHOCKWAVE);
        sw.particle = "minecraft:end_rod";
        p.effects.add(sw);
        p.effects.add(PresetManager.burst("minecraft:portal", 60, 0.6, 0.3));
        p.effects.add(PresetManager.of(EffectType.GHOST));
        return p;
    }

    private Preset spiral() {
        Preset p = new Preset();
        p.name = "Spiral Pack";
        p.trigger.entityFilter = EntityFilter.ANY;
        p.trigger.killSource = KillSource.ANY_DEATH;
        EffectConfig s = PresetManager.of(EffectType.SPIRAL);
        s.spiralCount = 4;
        s.size = 1.6;
        s.spiralSpacing = 0.5;
        s.spiralTurns = 3.0;
        s.count = 60;
        s.speed = 0.12;
        s.spiralColors = new int[]{0xFF4040, 4235519, 5308256, 16764976};
        p.effects.add(s);
        p.effects.add(PresetManager.sound("minecraft:block.amethyst_block.chime", 0.8, 1.4));
        return p;
    }

    private Preset minimal() {
        Preset p = new Preset();
        p.name = "Minimal Pack";
        p.trigger.entityFilter = EntityFilter.ANY;
        p.trigger.killSource = KillSource.ANY_DEATH;
        p.effects.add(PresetManager.burst("minecraft:crit", 12, 0.3, 0.2));
        return p;
    }
}

