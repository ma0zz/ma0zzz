package com.ma0z.visuals.particle;

import com.ma0z.visuals.Ma0zVisualsClient;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModParticles {
    public static final SimpleParticleType CUSTOM = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CUSTOM2 = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CUSTOM3 = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CUSTOM4 = FabricParticleTypes.simple(true);
    public static final SimpleParticleType CUSTOM5 = FabricParticleTypes.simple(true);

    public static void init() {
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(Ma0zVisualsClient.MOD_ID, "custom"), CUSTOM);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(Ma0zVisualsClient.MOD_ID, "custom2"), CUSTOM2);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(Ma0zVisualsClient.MOD_ID, "custom3"), CUSTOM3);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(Ma0zVisualsClient.MOD_ID, "custom4"), CUSTOM4);
        Registry.register(Registries.PARTICLE_TYPE, Identifier.of(Ma0zVisualsClient.MOD_ID, "custom5"), CUSTOM5);

        ParticleFactoryRegistry.getInstance().register(CUSTOM, CustomParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(CUSTOM2, CustomParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(CUSTOM3, CustomParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(CUSTOM4, CustomParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(CUSTOM5, CustomParticle.Factory::new);
    }
}
