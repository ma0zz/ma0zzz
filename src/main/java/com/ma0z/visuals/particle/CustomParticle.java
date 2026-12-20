package com.ma0z.visuals.particle;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

public class CustomParticle extends SpriteBillboardParticle {
    protected CustomParticle(ClientWorld world, double x, double y, double z,
                             double vx, double vy, double vz,
                             SpriteProvider spriteProvider, float size) {
        super(world, x, y, z, vx, vy, vz);
        this.setSprite(spriteProvider);
        this.scale = size;
        this.maxAge = 20;
        this.velocityX = vx;
        this.velocityY = vy;
        this.velocityZ = vz;
        this.setColor(
                ((Ma0zVisualsClient.config.particleColor >> 16) & 0xFF) / 255f,
                ((Ma0zVisualsClient.config.particleColor >> 8) & 0xFF) / 255f,
                (Ma0zVisualsClient.config.particleColor & 0xFF) / 255f
        );
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
