package com.killfx.mixin;

import net.minecraft.world.entity.LivingEntity;

import com.killfx.client.DeathTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LivingEntity.class})
public class LivingEntityDeathMixin {
    @Inject(method={"handleEntityEvent"}, at={@At(value="HEAD")})
    private void killfx$onDeathEvent(byte id, CallbackInfo ci) {
        LivingEntity self;
        if (id == 3 && (self = (LivingEntity)(Object)this).level().isClientSide()) {
            DeathTracker.onDeathEvent(self);
        }
    }
}

