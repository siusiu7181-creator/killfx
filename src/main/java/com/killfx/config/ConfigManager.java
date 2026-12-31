package com.killfx.config;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.killfx.config.KillFXConfig;
import com.killfx.util.KillFX;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private KillFXConfig config = new KillFXConfig();

    public ConfigManager() {
        this.file = FabricLoader.getInstance().getConfigDir().resolve("killfx").resolve("config.json");
    }

    public KillFXConfig get() {
        return this.config;
    }

    public void load() {
        try {
            if (Files.exists(this.file, new LinkOption[0])) {
                String json = Files.readString(this.file);
                KillFXConfig loaded = (KillFXConfig)GSON.fromJson(json, KillFXConfig.class);
                this.config = loaded != null ? loaded : new KillFXConfig();
                this.migrate(json);
            } else {
                this.save();
            }
        }
        catch (Exception e) {
            KillFX.LOGGER.warn("[KillFX] Failed to load config, using defaults", (Throwable)e);
            this.config = new KillFXConfig();
        }
    }

    private void migrate(String rawJson) {
        if (rawJson.contains("\"configVersion\"")) {
            return;
        }
        if ("PvP Pack".equals(this.config.activePreset)) {
            this.config.activePreset = "Cosmic Pack";
            KillFX.LOGGER.debug("[KillFX] Migrated config: active preset 'PvP Pack' -> 'Cosmic Pack' (fires on any kill).");
        }
        this.config.configVersion = 1;
        this.save();
    }

    public void save() {
        try {
            Files.createDirectories(this.file.getParent(), new FileAttribute[0]);
            Files.writeString(this.file, (CharSequence)GSON.toJson((Object)this.config), new OpenOption[0]);
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to save config", (Throwable)e);
        }
    }

    public void apply(KillFXConfig c) {
        if (c != null) {
            this.config = c;
            this.save();
        }
    }

    public String exportJson() {
        return GSON.toJson((Object)this.config);
    }

    public boolean importJson(String json) {
        try {
            if (json == null || json.isBlank()) {
                return false;
            }
            KillFXConfig loaded = (KillFXConfig)GSON.fromJson(json, KillFXConfig.class);
            if (loaded == null) {
                return false;
            }
            this.config = loaded;
            this.save();
            return true;
        }
        catch (Exception e) {
            KillFX.LOGGER.warn("[KillFX] Failed to import config", (Throwable)e);
            return false;
        }
    }

    public Path writeExportFile(String name, String content) {
        try {
            Path out = this.file.getParent().resolve("exports").resolve(name + ".json");
            Files.createDirectories(out.getParent(), new FileAttribute[0]);
            Files.writeString(out, (CharSequence)content, new OpenOption[0]);
            return out;
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to write export file", (Throwable)e);
            return null;
        }
    }

    public Path exportToFile(String name) {
        try {
            Path out = this.file.getParent().resolve("exports").resolve(name + ".json");
            Files.createDirectories(out.getParent(), new FileAttribute[0]);
            Files.writeString(out, (CharSequence)this.exportJson(), new OpenOption[0]);
            return out;
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to write config export", (Throwable)e);
            return null;
        }
    }
}

