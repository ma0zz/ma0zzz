package com.ma0z.visuals.mixin;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.config.Ma0zConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class PlayerEntityRendererMixin {

    @Inject(
            method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("TAIL"),
            require = 0
    )
    private void ma0z$renderCosmetics(LivingEntityRenderState state, MatrixStack matrices,
                                     VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!(state instanceof PlayerEntityRenderState)) return;
        if (MinecraftClient.getInstance().player == null) return;

        Ma0zConfig cfg = Ma0zVisualsClient.config;

        if (cfg.wings) drawWings(vertexConsumers, matrices, light, cfg);
        if (cfg.customCape) drawCape(vertexConsumers, matrices, light);
        if (cfg.hats) drawHat(vertexConsumers, matrices, light, cfg);
        if (cfg.skinPhoto) drawSkinPhoto(vertexConsumers, matrices, light);
    }

    private void quad(VertexConsumer vc, Matrix4f m,
                      float x0, float y0, float z0, float x1, float y1, float z1,
                      float x2, float y2, float z2, float x3, float y3, float z3,
                      float u0, float v0, float u1, float v1,
                      float r, float g, float b, int light) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, 1f).texture(u0, v0).light(light).normal(0, 0, 1);
        vc.vertex(m, x1, y1, z1).color(r, g, b, 1f).texture(u1, v0).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 1f).texture(u1, v1).light(light).normal(0, 0, 1);
        vc.vertex(m, x3, y3, z3).color(r, g, b, 1f).texture(u0, v1).light(light).normal(0, 0, 1);

        vc.vertex(m, x3, y3, z3).color(r, g, b, 1f).texture(u0, v1).light(light).normal(0, 0, -1);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 1f).texture(u1, v1).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y1, z1).color(r, g, b, 1f).texture(u1, v0).light(light).normal(0, 0, -1);
        vc.vertex(m, x0, y0, z0).color(r, g, b, 1f).texture(u0, v0).light(light).normal(0, 0, -1);
    }

    private void drawWings(VertexConsumerProvider vcp, MatrixStack matrices, int light, Ma0zConfig cfg) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(Ma0zVisualsClient.TEX_WINGS));
        Matrix4f m = matrices.peek().getPositionMatrix();
        int c = cfg.wingsColor;
        float r = ((c >> 16) & 0xFF) / 255f;
        float g = ((c >> 8) & 0xFF) / 255f;
        float b = (c & 0xFF) / 255f;
        float s = cfg.wingsScale;

        float yTop = 1.5f;
        float yBot = 0.5f;
        float zBase = -0.12f;

        quad(vc, m,
                -0.1f, yTop, zBase, -0.85f * s, yTop + 0.25f, zBase - 0.4f * s,
                -0.75f * s, yBot, zBase - 0.3f * s, -0.1f, yBot, zBase,
                0, 0, 1, 1, r, g, b, light);
        quad(vc, m,
                0.1f, yTop, zBase, 0.85f * s, yTop + 0.25f, zBase - 0.4f * s,
                0.75f * s, yBot, zBase - 0.3f * s, 0.1f, yBot, zBase,
                0, 0, 1, 1, r, g, b, light);
    }

    private void drawCape(VertexConsumerProvider vcp, MatrixStack matrices, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(Ma0zVisualsClient.TEX_CAPE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        quad(vc, m,
                -0.25f, 1.35f, -0.13f, 0.25f, 1.35f, -0.13f,
                0.25f, 0.35f, -0.13f, -0.25f, 0.35f, -0.13f,
                0, 0, 1, 1, 1f, 1f, 1f, light);
    }

    private void drawHat(VertexConsumerProvider vcp, MatrixStack matrices, int light, Ma0zConfig cfg) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(Ma0zVisualsClient.TEX_HAT));
        Matrix4f m = matrices.peek().getPositionMatrix();
        int c = cfg.hatColor;
        float r = ((c >> 16) & 0xFF) / 255f;
        float g = ((c >> 8) & 0xFF) / 255f;
        float b = (c & 0xFF) / 255f;
        float s = cfg.hatScale;
        float baseY = 1.45f;
        float baseHalf = 0.34f * s;
        float apexY = 2.05f * s + (1.0f - s) * 1.5f;

        quad(vc, m, -baseHalf, baseY, baseHalf, baseHalf, baseY, baseHalf, 0, apexY, 0, 0, apexY, 0, 0, 1, 1, 0, r, g, b, light);
        quad(vc, m, baseHalf, baseY, -baseHalf, -baseHalf, baseY, -baseHalf, 0, apexY, 0, 0, apexY, 0, 0, 1, 1, 0, r, g, b, light);
        quad(vc, m, -baseHalf, baseY, -baseHalf, -baseHalf, baseY, baseHalf, 0, apexY, 0, 0, apexY, 0, 0, 1, 1, 0, r, g, b, light);
        quad(vc, m, baseHalf, baseY, baseHalf, baseHalf, baseY, -baseHalf, 0, apexY, 0, 0, apexY, 0, 0, 1, 1, 0, r, g, b, light);
    }

    private void drawSkinPhoto(VertexConsumerProvider vcp, MatrixStack matrices, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(Ma0zVisualsClient.TEX_SKINPHOTO));
        Matrix4f m = matrices.peek().getPositionMatrix();
        float s = 0.27f;
        float y0 = 1.22f;
        float y1 = 1.76f;

        quad(vc, m, -s, y1, s, s, y1, s, s, y0, s, -s, y0, s, 0, 0, 1, 1, 1, 1, 1, light);
        quad(vc, m, s, y1, -s, -s, y1, -s, -s, y0, -s, s, y0, -s, 0, 0, 1, 1, 1, 1, 1, light);
        quad(vc, m, -s, y1, -s, -s, y1, s, -s, y0, s, -s, y0, -s, 0, 0, 1, 1, 1, 1, 1, light);
        quad(vc, m, s, y1, s, s, y1, -s, s, y0, -s, s, y0, s, 0, 0, 1, 1, 1, 1, 1, light);
        quad(vc, m, -s, y1, -s, s, y1, -s, s, y1, s, -s, y1, s, 0, 0, 1, 1, 1, 1, 1, light);
        quad(vc, m, -s, y0, s, s, y0, s, s, y0, -s, -s, y0, -s, 0, 0, 1, 1, 1, 1, 1, light);
    }
}
