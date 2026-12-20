package com.ma0z.visuals.modules.render;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

public class RenderModule {
    private static float zoomCurrent = 1.0f;

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        // Trail Particles
        if (Ma0zVisualsClient.config.trailParticles) {
            double x = client.player.getX();
            double y = client.player.getY() + 1.0;
            double z = client.player.getZ();
            float size = Ma0zVisualsClient.config.particleSize;
            int count = Math.max(1, (int) (size * 2));
            for (int i = 0; i < count; i++) {
                client.world.addParticle(ParticleTypes.FLAME,
                        x + (Math.random() - 0.5) * 0.6,
                        y + Math.random() * 0.8,
                        z + (Math.random() - 0.5) * 0.6,
                        0, 0.01, 0);
            }
        }

        // Anti AFK (микро-поворот)
        if (Ma0zVisualsClient.config.antiAfk && client.player.age % 200 == 0) {
            client.player.setYaw(client.player.getYaw() + 0.1f);
        }

        // Zoom (плавный)
        if (Ma0zVisualsClient.config.zoom) {
            float target = 1.0f + Ma0zVisualsClient.config.zoomDistance;
            zoomCurrent += (target - zoomCurrent) * (0.05f + Ma0zVisualsClient.config.zoomSmoothness * 0.2f);
        } else {
            zoomCurrent += (1.0f - zoomCurrent) * 0.1f;
        }
    }

    public static float getZoomCurrent() {
        return zoomCurrent;
    }
}
