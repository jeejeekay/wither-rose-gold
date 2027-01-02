package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Wither Rose Shield's blast: the game's own explosion, half see-through (client/ShieldBlastParticle). */
public final class ModParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, witherrosegold.MOD_ID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHIELD_BLAST = PARTICLES.register("shield_blast", () -> new SimpleParticleType(false));

    private ModParticles() {}

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
    }
}
