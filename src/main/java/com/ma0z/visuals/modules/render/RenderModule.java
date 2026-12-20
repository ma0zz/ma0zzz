package com.ma0z.visuals.modules.render;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.particle.ModParticles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.SimpleParticleType;

public class RenderModule {
    private static float zoomCurrent = 1.0f;

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        if (Ma0zVisualsClient.config.antiAfk && client.player.age % 200 == 0) {
            client.player.setYaw(client.player.getYaw() + 0.1f);
        }

        if (Ma0zVisualsClient.config.zoom) {
            float target = 1.0f + Ma0zVisualsClient.config.zoomDistance;
            zoomCurrent += (target - zoomCurrent) * (0.05f + Ma0zVisualsClient.config.zoomSmoothness * 0.2f);
        } else {
            zoomCurrent += (1.0f - zoomCurrent) * 0.1f;
        }
    }

    public static void onAttack(MinecraftClient client, Entity target) {
        if (client.player == null || client.world == null || target == null) return;
        if (!Ma0zVisualsClient.config.trailParticles) return;

        double x = target.getX();
        double y = target.getY() + target.getHeight() / 2.0;
        double z = target.getZ();
        float size = Ma0zVisualsClient.config.particleSize;
        int count = Math.max(1, (int) (size * 4));

        SimpleParticleType particle = switch (Ma0zVisualsClient.config.particleFile) {
            case "custom2.png" -> ModParticles.CUSTOM2;
            case "custom3.png" -> ModParticles.CUSTOM3;
            case "custom4.png" -> ModParticles.CUSTOM4;
            case "custom5.png" -> ModParticles.CUSTOM5;
            default -> ModParticles.CUSTOM;
        };

        for (int i = 0; i < count; i++) {
            client.world.addParticle(particle,
                    x + (Math.random() - 0.5) * 0.8,
                    y + (Math.random() - 0.5) * 0.8,
                    z + (Math.random() - 0.5) * 0.8,
                    0, 0.05, 0);
        }
    }

    public static float getZoomCurrent() {
        return zoomCurrent;
    }
}
