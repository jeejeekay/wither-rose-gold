package net.igobyjake.witherrosegold.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** The game's explosion puff with its own pictures, half see-through and a little smaller, so you still see who you block. */
public class ShieldBlastParticle extends HugeExplosionParticle {
    private ShieldBlastParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 1.0, sprites);   // 1.0: half of the largest size
        alpha = 0.5F;
    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
        return (type, level, x, y, z, xd, yd, zd, random) -> new ShieldBlastParticle(level, x, y, z, sprites);
    }
}
