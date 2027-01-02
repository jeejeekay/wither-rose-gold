package net.igobyjake.witherrosegold.effect;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** The Wither Rose Shield's blast: the game's own explosion, half see-through (client/ShieldBlastParticle). */
public final class ModParticles {
    public static final SimpleParticleType SHIELD_BLAST = Registry.register(BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "shield_blast"), FabricParticleTypes.simple());

    private ModParticles() {}

    /** Loads this class. */
    public static void register() {}
}
