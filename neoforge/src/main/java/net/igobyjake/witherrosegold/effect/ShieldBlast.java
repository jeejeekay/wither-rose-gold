package net.igobyjake.witherrosegold.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Wither Rose Shield: a blocked hit sets off a small blast at the shield that hurts whoever did it and throws them back.
 * It ignores hit cooldown and gives none. No blocks are broken and nobody else is hurt.
 */
public final class ShieldBlast {
    public static final float DAMAGE = 4.0F;
    /** Farther off (an archer) the shield still goes off, but doesn't reach them. */
    public static final double REACH = 5.0;
    /** Ticks before the same attacker sets it off again: slimes and the like hit every tick. */
    private static final int AGAIN = 10;
    private static final Map<Entity, Long> LAST = new WeakHashMap<>();

    private ShieldBlast() {}

    public static void set(ServerLevel level, LivingEntity blocker, DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return;   // two of these shields would answer each other forever
        Entity by = source.getEntity();
        if (by == null || by == blocker) return;
        long now = level.getGameTime();
        Long last = LAST.get(by);
        if (last != null && now >= last && now - last < AGAIN) return;
        LAST.put(by, now);

        Vec3 eye = blocker.getEyePosition(), to = by.getBoundingBox().getCenter().subtract(eye), way = to.normalize();
        Vec3 at = eye.add(way.scale(Math.min(1.1, to.length() * 0.6))).subtract(0.0, 0.3, 0.0);
        level.sendParticles(ModParticles.SHIELD_BLAST.get(), at.x, at.y, at.z, 3, 0.25, 0.25, 0.25, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5F, 1.5F);
        if (!(by instanceof LivingEntity attacker) || !attacker.isAlive() || attacker.distanceToSqr(blocker) > REACH * REACH) return;

        int cooldown = attacker.damageCooldownTime;
        attacker.damageCooldownTime = 0;
        attacker.hurtServer(level, level.damageSources().explosion(null, blocker), DAMAGE);
        attacker.damageCooldownTime = cooldown;
        double throwBack = 1.0 - attacker.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 flat = new Vec3(way.x, 0.0, way.z).normalize();
        attacker.push(flat.x * 0.9 * throwBack, 0.35 * throwBack, flat.z * 0.9 * throwBack);
        attacker.syncVelocity = true;
    }
}
