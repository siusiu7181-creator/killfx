package com.killfx.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

import org.lwjgl.glfw.GLFW;

public final class ConfigKey {
    private static long handle = -1L;
    private static boolean wasDown = false;

    private ConfigKey() {
    }

    private static long handle() {
        if (handle != -1L) {
            return handle;
        }
        handle = 0L;
        try {
            Window window = Minecraft.getInstance().getWindow();
            for (String method : new String[]{"handle", "getWindow"}) {
                try {
                    Object r = window.getClass().getMethod(method, new Class[0]).invoke((Object)window, new Object[0]);
                    if (!(r instanceof Long)) continue;
                    Long l = (Long)r;
                    handle = l;
                    break;
                }
                catch (NoSuchMethodException noSuchMethodException) {
                    // empty catch block
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return handle;
    }

    public static boolean pressed(int glfwKey) {
        boolean down;
        long h = ConfigKey.handle();
        if (h == 0L) {
            return false;
        }
        try {
            down = GLFW.glfwGetKey((long)h, (int)glfwKey) == 1;
        }
        catch (Throwable t) {
            return false;
        }
        boolean edge = down && !wasDown;
        wasDown = down;
        return edge;
    }
}

