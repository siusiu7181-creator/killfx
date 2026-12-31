package com.killfx.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;

import com.killfx.client.CritReplacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ParticleEngine.class})
public class ParticleEngineMixin {
    @Inject(method={"createParticle"}, at={@At(value="HEAD")}, cancellable=true)
    private void killfx$replaceCrit(ParticleOptions options, double x, double y, double z, double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        try {
            if (options != null && CritReplacer.shouldReplace(options.getType(), x, y, z)) {
                CritReplacer.spawn(x, y, z, dx, dy, dz);
                cir.setReturnValue(null);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

