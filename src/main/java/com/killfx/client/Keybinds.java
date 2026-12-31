package com.killfx.client;

import net.minecraft.client.KeyMapping;

import com.killfx.compat.KeybindCompat;
import com.killfx.util.KillFX;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public final class Keybinds {
    public static final int DEFAULT_KEY = 75;

    private Keybinds() {
    }

    public static KeyMapping registerConfigKey() {
        try {
            KeyMapping km = KeybindCompat.create("key.killfx.open", 75);
            return KeyMappingHelper.registerKeyMapping((KeyMapping)km);
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] Could not register keybind; falling back to GLFW poll.", t);
            return null;
        }
    }
}

