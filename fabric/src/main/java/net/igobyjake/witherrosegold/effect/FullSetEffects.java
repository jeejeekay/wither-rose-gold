package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.config.WrgConfig;
import net.igobyjake.witherrosegold.util.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * What a full set of wither rose gold armor does (a horse or nautilus in the mount armor, and its rider, get it too). Built in, so it works on top of (and
 * independently from) any enchantments:
 *  - Blast protection: explosions do half damage.
 *  - Zap: whoever hits you in melee has a 50% chance to take 3 damage (ignores armor, and doesn't
 *    give them the usual half-second of hit immunity, so your own attacks still land).
 *  - While a player wears it, they have the "Wither Rosey" effect so the bonus shows in the inventory.
 *
 * Vanilla-only (same file on Fabric and NeoForge); the loaders just call these methods.
 */
public final class FullSetEffects {
    // Amounts (zap chance/damage, blast protection) are settings: see config/WrgConfig.
    /** How often (in ticks) players are checked for the set-bonus effect. */
    public static final int SET_BONUS_CHECK_TICKS = 10;
    public static final Identifier WITHER_ROSEY = Identifier.fromNamespaceAndPath("witherrosegold", "wither_rosey");

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private FullSetEffects() {}

    public static boolean hasFullSet(LivingEntity entity) {
        for (EquipmentSlot slot : SLOTS) {
            if (!entity.getItemBySlot(slot).is(ModTags.Items.WITHER_ROSE_GOLD_ARMOR)) return false;
        }
        return true;
    }

    /** A horse or nautilus wearing wither rose gold armor (that one piece is its whole set). */
    public static boolean wearsMountArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.BODY).is(ModTags.Items.WITHER_ROSE_GOLD_MOUNT_ARMOR);
    }

    /** The bonus is on: the full set, an armored mount, or someone riding an armored mount. */
    public static boolean hasBonus(LivingEntity entity) {
        return hasFullSet(entity) || wearsMountArmor(entity)
                || (entity.getVehicle() instanceof LivingEntity mount && wearsMountArmor(mount));
    }

    /** Called before damage is applied; returns the (possibly reduced) amount. */
    public static float modifyIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount > 0 && source.is(DamageTypeTags.IS_EXPLOSION) && hasBonus(victim)) {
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
        if (!hasBonus(victim) || victim.getRandom().nextFloat() >= WrgConfig.zapChance) return;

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

    /** Gives the "Wither Rosey" effect while the full set is worn, and takes it away when it isn't. */
    public static void updateSetBonus(LivingEntity entity) {
        Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.get(WITHER_ROSEY).orElse(null);
        if (effect == null) return;
        boolean wearing = WrgConfig.setBonusEffect && hasBonus(entity);
        MobEffectInstance current = entity.getEffect(effect);
        if (wearing && current == null) {
            // Infinite, no particles, icon shown in the inventory and HUD.
            entity.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, true, false, true));
        } else if (!wearing && current != null) {
            entity.removeEffect(effect);
        }
    }
}
