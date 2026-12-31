package com.killfx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import com.killfx.client.KillFXClient;
import com.killfx.config.KillFXConfig;
import java.util.Locale;

final class ServerCompat {
    private ServerCompat() {
    }

    static boolean isTpKillServer() {
        KillFXConfig cfg;
        KillFXConfig killFXConfig = cfg = KillFXClient.config() != null ? KillFXClient.config().get() : null;
        if (cfg == null) {
            return false;
        }
        if (cfg.bypassTpKills) {
            return true;
        }
        try {
            ServerData sd = Minecraft.getInstance().getCurrentServer();
            if (sd != null && sd.ip != null && cfg.tpKillServers != null) {
                String ip = sd.ip.toLowerCase(Locale.ROOT);
                for (String d : cfg.tpKillServers) {
                    if (d == null || d.isBlank() || !ip.contains(d.toLowerCase(Locale.ROOT))) continue;
                    return true;
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return false;
    }
}

