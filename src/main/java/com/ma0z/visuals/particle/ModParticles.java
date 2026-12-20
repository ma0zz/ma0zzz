package com.ma0z.visuals.particle;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModParticles {
    public static final SimpleParticleType CUSTOM = FabricParticleTypes.simple(true);

    public static void init() {
        Registry.register(Registries.PARTICLE_TYPE,
                Identifier.of(Ma0zVisualsClient.MOD_ID, "custom"), CUSTOM);

        // Правильная регистрация для 1.21.4: PendingParticleFactory + фабрика
        ParticleFactoryRegistry.getInstance().register(CUSTOM,
                new ParticleFactoryRegistry.PendingParticleFactory<SimpleParticleType>() {
                    @Override
                    public ParticleFactory<SimpleParticleType> create(SpriteProvider sprites) {
                        return (type, world, x, y, z, vx, vy, vz) ->
                                new CustomParticle(world, x, y, z, vx, vy, vz, sprites,
                                        Ma0zVisualsClient.config.particleSize);
                    }
                });
    }
}
