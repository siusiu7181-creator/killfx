package com.killfx.compat;

import java.io.IOException;
import java.nio.file.Path;
import com.killfx.util.KillFX;

public final class PlatformCompat {
    private PlatformCompat() {
    }

    public static void openFolder(Path dir) {
        String os = System.getProperty("os.name", "").toLowerCase();
        String command = os.contains("win") ? "explorer" : os.contains("mac") ? "open" : "xdg-open";
        try {
            new ProcessBuilder(command, dir.toAbsolutePath().toString()).start();
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] could not open folder {}", dir, e);
        }
    }
}
