package com.killfx.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class KeybindCompat {
    private static KeyMapping.Category category;

    private KeybindCompat() {
    }

    /** The config file stores GLFW key codes; 26.3+ uses SDL scancodes. */
    public static int scancode(int glfw) {
        if (glfw >= 65 && glfw <= 90) {
            return glfw - 65 + 4;
        }
        if (glfw >= 49 && glfw <= 57) {
            return glfw - 49 + 30;
        }
        if (glfw == 48) {
            return 39;
        }
        if (glfw >= 290 && glfw <= 301) {
            return glfw - 290 + 58;
        }
        return glfw;
    }

    public static KeyMapping create(String translationKey, int glfwKey) {
        if (category == null) {
            category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("killfx", "main"));
        }
        return new KeyMapping(translationKey, InputConstants.Type.KEYBOARD, scancode(glfwKey), category);
    }
}
