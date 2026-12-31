package com.killfx.config;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.killfx.config.ConfigManager;
import com.killfx.config.KillFXConfig;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import com.killfx.util.KillFX;
import java.util.ArrayList;
import java.util.List;

public final class KillFXShare {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private KillFXShare() {
    }

    public static String export(KillFXConfig config, PresetManager presets) {
        Bundle b = new Bundle();
        b.config = config;
        b.presets = new ArrayList<Preset>(presets.all());
        return GSON.toJson((Object)b);
    }

    public static boolean importFrom(String json, ConfigManager cm, PresetManager presets) {
        if (json == null || json.isBlank()) {
            return false;
        }
        try {
            Bundle b = (Bundle)GSON.fromJson(json, Bundle.class);
            if (b != null && (b.config != null || b.presets != null && !b.presets.isEmpty())) {
                if (b.config != null) {
                    cm.apply(b.config);
                }
                if (b.presets != null && !b.presets.isEmpty()) {
                    presets.replaceAll(b.presets);
                }
                return true;
            }
            KillFXConfig raw = (KillFXConfig)GSON.fromJson(json, KillFXConfig.class);
            if (raw != null && raw.activePreset != null) {
                cm.apply(raw);
                return true;
            }
        }
        catch (Exception e) {
            KillFX.LOGGER.warn("[KillFX] Failed to import setup", (Throwable)e);
        }
        return false;
    }

    static final class Bundle {
        int killfxShare = 2;
        KillFXConfig config;
        List<Preset> presets;

        Bundle() {
        }
    }
}

