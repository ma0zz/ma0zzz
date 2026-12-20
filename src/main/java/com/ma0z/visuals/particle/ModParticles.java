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

    public static void init() {
        Registry.register(Registries.PARTICLE_TYPE,
                Identifier.of(Ma0zVisualsClient.MOD_ID, "custom"), CUSTOM);
        Registry.register(Registries.PARTICLE_TYPE,
                Identifier.of(Ma0zVisualsClient.MOD_ID, "custom2"), CUSTOM2);

        ParticleFactoryRegistry.getInstance().register(CUSTOM, CustomParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(CUSTOM2, CustomParticle.Factory::new);
    }
}
