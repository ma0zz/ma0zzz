package com.ma0z.visuals.mixin;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.FileInputStream;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    private static final Identifier WINGS_TEX = Identifier.of("ma0zvisuals", "wings");
    private static final Identifier CAPE_TEX = Identifier.of("ma0zvisuals", "cape");
    private static final Identifier HAT_TEX = Identifier.of("ma0zvisuals", "hat");

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("TAIL"))
    private void ma0z$renderCosmetics(PlayerEntityRenderState state, MatrixStack matrices,
                                     VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!state.isLocalPlayer) return; // только для себя (чисто клиентский визуал)
        if (MinecraftClient.getInstance().player == null) return;

        if (Ma0zVisualsClient.config.wings) {
            drawQuad(vertexConsumers, matrices, WINGS_TEX, Ma0zVisualsClient.config.wingsColor, light);
        }
        if (Ma0zVisualsClient.config.customCape) {
            drawCape(vertexConsumers, matrices, CAPE_TEX, light);
        }
        if (Ma0zVisualsClient.config.hats) {
            drawHat(vertexConsumers, matrices, HAT_TEX, Ma0zVisualsClient.config.hatColor, light);
        }
    }

    private void drawQuad(VertexConsumerProvider vcp, MatrixStack matrices, Identifier tex, int color, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        float s = 0.5f * Ma0zVisualsClient.config.wingsScale;

        // Два плоских крыла за спиной
        vc.vertex(mat, -s, 0.5f, 0.2f).color(r, g, b, 1f).texture(0, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0, 1.2f, 0.2f).color(r, g, b, 1f).texture(1, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0, 0.2f, 0.2f).color(r, g, b, 1f).texture(1, 1).light(light).normal(0, 0, 1);
        vc.vertex(mat, -s, -0.5f, 0.2f).color(r, g, b, 1f).texture(0, 1).light(light).normal(0, 0, 1);

        vc.vertex(mat, s, 0.5f, 0.2f).color(r, g, b, 1f).texture(0, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, s, -0.5f, 0.2f).color(r, g, b, 1f).texture(0, 1).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0, 0.2f, 0.2f).color(r, g, b, 1f).texture(1, 1).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0, 1.2f, 0.2f).color(r, g, b, 1f).texture(1, 0).light(light).normal(0, 0, 1);
    }

    private void drawCape(VertexConsumerProvider vcp, MatrixStack matrices, Identifier tex, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        vc.vertex(mat, -0.35f, 0.3f, 0.25f).color(255, 255, 255, 255).texture(0, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0.35f, 0.3f, 0.25f).color(255, 255, 255, 255).texture(1, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, 0.35f, -0.8f, 0.25f).color(255, 255, 255, 255).texture(1, 1).light(light).normal(0, 0, 1);
        vc.vertex(mat, -0.35f, -0.8f, 0.25f).color(255, 255, 255, 255).texture(0, 1).light(light).normal(0, 0, 1);
    }

    private void drawHat(VertexConsumerProvider vcp, MatrixStack matrices, Identifier tex, int color, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        // Простой куб на голове
        float s = 0.35f;
        float y = 1.7f;
        // перед
        vc.vertex(mat, -s, y + s, s).color(r, g, b, 1f).texture(0, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, s, y + s, s).color(r, g, b, 1f).texture(1, 0).light(light).normal(0, 0, 1);
        vc.vertex(mat, s, y - s, s).color(r, g, b, 1f).texture(1, 1).light(light).normal(0, 0, 1);
        vc.vertex(mat, -s, y - s, s).color(r, g, b, 1f).texture(0, 1).light(light).normal(0, 0, 1);
    }
}
