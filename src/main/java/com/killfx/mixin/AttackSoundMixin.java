package com.killfx.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;

import com.killfx.compat.SoundCompat;
import com.killfx.sound.HitSoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SoundManager.class})
public class AttackSoundMixin {
    @Inject(method={"play"}, at={@At(value="HEAD")}, cancellable=true)
    private void killfx$muteVanillaAttack(SoundInstance instance, CallbackInfo ci) {
        if (HitSoundManager.shouldMuteVanilla(SoundCompat.path(instance))) {
            ci.cancel();
        }
    }
}

