package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.config.WrgConfig;
import net.igobyjake.witherrosegold.util.ModTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * What a full set of wither rose gold armor does (a horse or nautilus in the mount armor, and its rider, get it too). Built in, so it works on top of (and
 * independently from) any enchantments:
 *  - Blast protection: explosions do half damage.
 *  - Zap: whoever hits you in melee has a 50% chance to take 3 damage (ignores armor, and doesn't
 *    give them the usual half-second of hit immunity, so your own attacks still land).
 * Who has the bonus, and the effect that shows it: SetBonus.WITHER.
 *
 * Vanilla-only (same file on Fabric and NeoForge); the loaders just call these methods.
 */
public final class FullSetEffects {
    // Amounts (zap chance/damage, blast protection) are settings: see config/WrgConfig.

    private FullSetEffects() {}

    /** Called before damage is applied; returns the (possibly reduced) amount. */
    public static float modifyIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount > 0 && source.is(DamageTypeTags.IS_EXPLOSION) && SetBonus.WITHER.hasBonus(victim)) {
            return amount * (float) (1.0 - WrgConfig.blastProtection);
        }
        return amount;
    }

    /** Light magenta crystal sparkle (the same as client/CrystalArmor's). */
    private static final DustParticleOptions SHINE = new DustParticleOptions(0xF5A9F0, 0.8F);

    /** Called after the victim actually took a hit. */
    public static void afterHurt(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level)) return;
        // Only direct melee hits from a living attacker; never react to thorns/zaps (no ping-pong between two sets).
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity target) || attacker != source.getDirectEntity() || attacker == victim) return;
        if (source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)) return;
        if (!SetBonus.WITHER.hasBonus(victim) || victim.getRandom().nextFloat() >= WrgConfig.zapChance) return;

        DamageSource zap = new DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ModTags.DamageTypes.ZAP), victim);
        target.hurtServer(level, zap, (float) WrgConfig.zapDamage);
        clearHitCooldown(target);   // the zap doesn't make the attacker immune to the next real hit

        // The armor's crystal shine arcs over to the attacker: a line of sparkles, then a burst on them.
        double sx = victim.getX(), sy = victim.getY(0.6), sz = victim.getZ();
        double dx = target.getX() - sx, dy = target.getY(0.5) - sy, dz = target.getZ() - sz;
        for (int i = 1; i <= 8; i++) {
            double f = i / 9.0;
            level.sendParticles(SHINE, sx + dx * f, sy + dy * f + Math.sin(f * Math.PI) * 0.25, sz + dz * f, 1, 0.03, 0.03, 0.03, 0.0);
        }
        level.sendParticles(SHINE, target.getX(), target.getY(0.5), target.getZ(),
                10, target.getBbWidth() * 0.4, target.getBbHeight() * 0.3, target.getBbWidth() * 0.4, 0.0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.5), target.getZ(),
                14, target.getBbWidth() * 0.4, target.getBbHeight() * 0.3, target.getBbWidth() * 0.4, 0.15);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.PLAYERS, 0.3F, 1.9F);
    }

    // The field holding the "recently hurt" cooldown was renamed in 26.3.
    private static void clearHitCooldown(LivingEntity entity) {
        entity.damageCooldownTime = 0;
    }

}
