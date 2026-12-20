package com.ma0z.visuals.mixin;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {

    @Inject(method = "calculateFov(F)F", at = @At("RETURN"), cancellable = true)
    private void ma0z$zoomFov(float tickDelta, CallbackInfoReturnable<Float> cir) {
        if (Ma0zVisualsClient.config.zoom) {
            float original = cir.getReturnValue();
            float zoomFactor = 1.0f + Ma0zVisualsClient.config.zoomDistance;
            cir.setReturnValue(original / zoomFactor);
        }
    }

    @Inject(method = "calculateHudFov(F)F", at = @At("RETURN"), cancellable = true)
    private void ma0z$zoomHudFov(float tickDelta, CallbackInfoReturnable<Float> cir) {
        if (Ma0zVisualsClient.config.zoom) {
            float original = cir.getReturnValue();
            float zoomFactor = 1.0f + Ma0zVisualsClient.config.zoomDistance;
            cir.setReturnValue(original / zoomFactor);
        }
    }
}
