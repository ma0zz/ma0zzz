package com.ma0z.visuals.mixin;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.config.Ma0zConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void ma0z$overrideCape(CallbackInfoReturnable<SkinTextures> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (client.player != self) return;

        SkinTextures original = cir.getReturnValue();
        if (original == null) return;

        Ma0zConfig cfg = Ma0zVisualsClient.config;

        Identifier capeTexture = original.capeTexture();

        if (cfg.customCape && cfg.capeFile != null && !cfg.capeFile.isEmpty()) {
            capeTexture = Ma0zVisualsClient.TEX_CAPE;
        }

        cir.setReturnValue(new SkinTextures(
                original.texture(),
                original.textureUrl(),
                capeTexture,
                capeTexture,
                original.model(),
                original.secure()
        ));
    }
}
