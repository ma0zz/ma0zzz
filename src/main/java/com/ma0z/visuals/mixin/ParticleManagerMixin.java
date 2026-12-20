package com.ma0z.visuals.mixin;

import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V", at = @At("HEAD"), cancellable = true)
    private void ma0z$blockCrit(ParticleEffect parameters, double x, double y, double z,
                               double velocityX, double velocityY, double velocityZ, CallbackInfo ci) {
        if (parameters.getType() == ParticleTypes.CRIT) {
            ci.cancel();
        }
    }
}
