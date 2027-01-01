package net.igobyjake.witherrosegold.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Client only: a few of the game's cherry petals thrown off the petal slash and where it strikes, as many and as
 * short-lived as the master sword's sparks (Quicreate's BeamParticles), so they don't litter the view.
 */
public final class RoseParticles {
    private RoseParticles() {}

    /** Two petals a tick, dropped behind the blade's edge. */
    public static void trail(Vec3 at, Vec3 motion, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            double back = random.nextDouble();
            spawn(at.x - motion.x * back + (random.nextDouble() - 0.5) * 1.6, at.y - motion.y * back + (random.nextDouble() - 0.5) * 0.8,
                    at.z - motion.z * back + (random.nextDouble() - 0.5) * 1.6, 4 + random.nextInt(3));
        }
    }

    public static void burst(Vec3 at, RandomSource random) {
        for (int i = 0; i < 12; i++) {
            spawn(at.x + (random.nextDouble() - 0.5) * 2.0, at.y + (random.nextDouble() - 0.5) * 1.6, at.z + (random.nextDouble() - 0.5) * 2.0, 6 + random.nextInt(5));
        }
    }

    private static void spawn(double x, double y, double z, int life) {
        Particle p = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.CHERRY_LEAVES, x, y, z, 0.0, 0.0, 0.0);
        if (p != null) p.setLifetime(life);
    }
}
