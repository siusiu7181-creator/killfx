package com.killfx.compat;

import net.minecraft.util.Util;

import java.nio.file.Path;

public final class PlatformCompat {
    private PlatformCompat() {
    }

    public static void openFolder(Path dir) {
        Util.getPlatform().openUri(dir.toUri());
    }
}

