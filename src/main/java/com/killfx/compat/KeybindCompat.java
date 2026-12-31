package com.killfx.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;


public final class KeybindCompat {
    private KeybindCompat() {
    }

    public static KeyMapping create(String translationKey, int glfwKey) {
        return new KeyMapping(translationKey, InputConstants.InputConstants.Type.KEYSYM, glfwKey, "key.categories.killfx.main");
    }
}

