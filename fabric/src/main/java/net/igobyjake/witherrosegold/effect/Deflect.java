package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.config.WrgConfig;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

/**
 * Deflect: a hit from a mob or player (melee or projectile) sometimes does no damage at all, with the
 * sound a creaking makes when you hit it while its heart protects it. The chance goes up while
 * sneaking. Bits of resin fly off. Vanilla-only (same file on Fabric and NeoForge).
 */
public final class Deflect {
    private Deflect() {}

    /** @return true if this hit should be cancelled. Called before any damage is applied. */
    public static boolean tryDeflect(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level)) return false;
        if (source.getEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!SetBonus.CREAKY.hasBonus(victim) && !victim.hasEffect(ModEffects.CREAKING)) return false;   // full set, armored mount or its rider, or the Potion of Creaking
        double chance = WrgConfig.deflectChance * (victim.isCrouching() ? WrgConfig.sneakDeflectMultiplier : 1.0);
        if (victim.getRandom().nextFloat() >= chance) return false;
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.CREAKING_SWAY, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RESIN_BLOCK.defaultBlockState()),
                victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
        return true;
    }
}
