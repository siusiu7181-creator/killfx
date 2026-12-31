package com.killfx.client;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class DeathContext {
    public final LivingEntity victim;
    public final Level level;
    public final double x;
    public final double y;
    public final double z;

    public DeathContext(LivingEntity victim) {
        this.victim = victim;
        this.level = victim.level();
        this.x = victim.getX();
        this.y = victim.getY();
        this.z = victim.getZ();
    }
}

