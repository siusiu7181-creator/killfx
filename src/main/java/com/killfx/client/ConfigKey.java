package com.killfx.client;

import com.killfx.compat.KeybindCompat;
import com.mojang.blaze3d.platform.InputConstants;

public final class ConfigKey {
    private static boolean wasDown = false;

    private ConfigKey() {
    }

    public static boolean pressed(int glfwKey) {
        boolean down = InputConstants.isKeyDown(KeybindCompat.scancode(glfwKey));
        boolean edge = down && !wasDown;
        wasDown = down;
        return edge;
    }
}
