package com.killfx.compat;

import net.minecraft.world.entity.Entity;


public final class EntityCompat {
    private EntityCompat() {
    }

    public static void snapTo(Entity e, double x, double y, double z) {
        e.snapTo(x, y, z, 0.0f, 0.0f);
    }
}

