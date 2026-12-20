package com.ma0z.visuals.particle;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;

public class CustomParticle extends SpriteBillboardParticle {

    protected CustomParticle(ClientWorld world, double x, double y, double z,
                             double vx, double vy, double vz,
                             FabricSpriteProvider sprites, float size) {
        super(world, x, y, z, vx, vy, vz);
        this.setSprite(sprites.getSprite(world.random));
        this.scale = size;
        this.maxAge = 20;
        this.velocityX = vx;
        this.velocityY = vy;
        this.velocityZ = vz;
        // Белая текстура -> окрашиваем цветом из конфига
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

    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final FabricSpriteProvider sprites;
        public Factory(FabricSpriteProvider sprites) { this.sprites = sprites; }

        @Override
        public CustomParticle createParticle(SimpleParticleType type, ClientWorld world,
                                             double x, double y, double z,
                                             double vx, double vy, double vz) {
            return new CustomParticle(world, x, y, z, vx, vy, vz, sprites,
                    Ma0zVisualsClient.config.particleSize);
        }
    }
}
