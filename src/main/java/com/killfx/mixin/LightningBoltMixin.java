package com.killfx.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

import com.killfx.duck.KillFXBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={LightningBolt.class})
public abstract class LightningBoltMixin
implements KillFXBolt {
    @Unique
    private boolean killfx$silent = false;

    @Override
    public void killfx$setSilent(boolean silent) {
        this.killfx$silent = silent;
    }

    @Override
    public boolean killfx$isSilent() {
        return this.killfx$silent;
    }

    @Redirect(method={"tick"}, at=@At(value="INVOKE", target="Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"), require=0)
    private void killfx$gateThunder(Level level, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean delay) {
        if (this.killfx$silent) {
            return;
        }
        level.playLocalSound(x, y, z, sound, source, volume, pitch, delay);
    }
}

