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
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class PlayerEntityRendererMixin {

    private static final Identifier WINGS = Identifier.of("ma0zvisuals", "textures/entity/wings.png");
    private static final Identifier CAPE = Identifier.of("ma0zvisuals", "textures/entity/cape.png");
    private static final Identifier HAT = Identifier.of("ma0zvisuals", "textures/entity/hat.png");
    private static final Identifier SKINPHOTO = Identifier.of("ma0zvisuals", "textures/entity/skinphoto.png");

    @Inject(method = "render", at = @At("TAIL"), require = 0)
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

    // Рисует квад в обе стороны (видно с любой стороны)
    private void quad(VertexConsumer vc, Matrix4f m,
                      float x0, float y0, float z0, float x1, float y1, float z1,
                      float x2, float y2, float z2, float x3, float y3, float z3,
                      float r, float g, float b, int light) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, 1f).texture(0, 0).light(light).normal(0, 0, 1);
        vc.vertex(m, x1, y1, z1).color(r, g, b, 1f).texture(1, 0).light(light).normal(0, 0, 1);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 1f).texture(1, 1).light(light).normal(0, 0, 1);
        vc.vertex(m, x3, y3, z3).color(r, g, b, 1f).texture(0, 1).light(light).normal(0, 0, 1);

        vc.vertex(m, x3, y3, z3).color(r, g, b, 1f).texture(0, 1).light(light).normal(0, 0, -1);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 1f).texture(1, 1).light(light).normal(0, 0, -1);
        vc.vertex(m, x1, y1, z1).color(r, g, b, 1f).texture(1, 0).light(light).normal(0, 0, -1);
        vc.vertex(m, x0, y0, z0).color(r, g, b, 1f).texture(0, 0).light(light).normal(0, 0, -1);
    }

    private void drawWings(VertexConsumerProvider vcp, MatrixStack matrices, int light, Ma0zConfig cfg) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(WINGS));
        Matrix4f m = matrices.peek().getPositionMatrix();
        int c = cfg.wingsColor;
        float r = ((c >> 16) & 0xFF) / 255f;
        float g = ((c >> 8) & 0xFF) / 255f;
        float b = (c & 0xFF) / 255f;
        float s = cfg.wingsScale;
        float z = -0.15f; // сзади

        quad(vc, m, -0.65f * s, 1.4f, z, -0.05f, 1.4f, z, -0.05f, 0.4f, z, -0.65f * s, 0.4f, z, r, g, b, light);
        quad(vc, m, 0.05f, 1.4f, z, 0.65f * s, 1.4f, z, 0.65f * s, 0.4f, z, 0.05f, 0.4f, z, r, g, b, light);
    }

    private void drawCape(VertexConsumerProvider vcp, MatrixStack matrices, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(CAPE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        float z = -0.14f;
        quad(vc, m, -0.25f, 1.3f, z, 0.25f, 1.3f, z, 0.25f, 0.3f, z, -0.25f, 0.3f, z, 1f, 1f, 1f, light);
    }

    private void drawHat(VertexConsumerProvider vcp, MatrixStack matrices, int light, Ma0zConfig cfg) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(HAT));
        Matrix4f m = matrices.peek().getPositionMatrix();
        int c = cfg.hatColor;
        float r = ((c >> 16) & 0xFF) / 255f;
        float g = ((c >> 8) & 0xFF) / 255f;
        float b = (c & 0xFF) / 255f;

        float s = 0.27f;
        float y0 = 1.55f;
        float y1 = 1.55f + s;

        quad(vc, m, -s, y1, s, s, y1, s, s, y0, s, -s, y0, s, r, g, b, light);
        quad(vc, m, s, y1, -s, -s, y1, -s, -s, y0, -s, s, y0, -s, r, g, b, light);
        quad(vc, m, -s, y1, -s, -s, y1, s, -s, y0, s, -s, y0, -s, r, g, b, light);
        quad(vc, m, s, y1, s, s, y1, -s, s, y0, -s, s, y0, s, r, g, b, light);
        quad(vc, m, -s, y1, -s, s, y1, -s, s, y1, s, -s, y1, s, r, g, b, light);
    }

    private void drawSkinPhoto(VertexConsumerProvider vcp, MatrixStack matrices, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityTranslucent(SKINPHOTO));
        Matrix4f m = matrices.peek().getPositionMatrix();

        float s = 0.26f;
        float y0 = 1.25f;
        float y1 = 1.75f;

        // 6 граней куба вокруг головы
        quad(vc, m, -s, y1, s, s, y1, s, s, y0, s, -s, y0, s, 1f, 1f, 1f, light);
        quad(vc, m, s, y1, -s, -s, y1, -s, -s, y0, -s, s, y0, -s, 1f, 1f, 1f, light);
        quad(vc, m, -s, y1, -s, -s, y1, s, -s, y0, s, -s, y0, -s, 1f, 1f, 1f, light);
        quad(vc, m, s, y1, s, s, y1, -s, s, y0, -s, s, y0, s, 1f, 1f, 1f, light);
        quad(vc, m, -s, y1, -s, s, y1, -s, s, y1, s, -s, y1, s, 1f, 1f, 1f, light);
        quad(vc, m, -s, y0, s, s, y0, s, s, y0, -s, -s, y0, -s, 1f, 1f, 1f, light);
    }
}
