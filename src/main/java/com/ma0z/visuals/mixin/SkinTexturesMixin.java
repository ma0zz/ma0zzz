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
public class SkinTexturesMixin {

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void ma0z$overrideSkin(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity)(Object) this;
        Ma0zConfig cfg = Ma0zVisualsClient.config;

        if (self != MinecraftClient.getInstance().player) return;

        SkinTextures original = cir.getReturnValue();
        if (original == null) return;

        Identifier texture = original.texture();
        Identifier cape = original.capeTexture();
        Identifier elytra = original.elytraTexture();

        if (cfg.skinPhoto) {
            texture = Ma0zVisualsClient.TEX_SKINPHOTO;
        }
        if (cfg.customCape) {
            cape = Ma0zVisualsClient.TEX_CAPE;
        }

        cir.setReturnValue(new SkinTextures(
                texture,
                original.textureUrl(),
                cape,
                elytra,
                original.model(),
                original.secure()
        ));
    }
}
