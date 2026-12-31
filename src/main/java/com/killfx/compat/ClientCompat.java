package com.killfx.compat;
import net.minecraft.world.entity.EntityTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;


public final class ClientCompat {
    private ClientCompat() {
    }

    public static float partialTick() {
        try {
            return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        }
        catch (Throwable t) {
            return 0.0f;
        }
    }

    public static LightningBolt createLightningBolt(ClientLevel cl) {
        return (LightningBolt)EntityTypes.LIGHTNING_BOLT.create((Level)cl);
    }
}

