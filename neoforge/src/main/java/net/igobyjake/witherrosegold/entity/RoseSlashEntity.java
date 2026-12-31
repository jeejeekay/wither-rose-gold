package net.igobyjake.witherrosegold.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The wither rose golden sword's petal slash: a crescent of petals that spins away like Quicreate's master sword
 * beam, then bursts into a rose where it hits. 3 damage that ignores and grants no hit cooldown. Fired by
 * item/RoseSlash, drawn by client/RoseSlashRenderer.
 *
 * Client and server both fly it and both look for the hit, so the rose opens at once on your screen; the server's
 * say arrives as an entity event for everyone who missed it.
 */
public class RoseSlashEntity extends Projectile {
    /** Blocks per tick, and ticks of flight: about 25 blocks. */
    public static final float SPEED = 2.5F;
    public static final int LIFETIME = 10;
    /** Ticks the rose at the end is shown. */
    public static final int BURST_TICKS = 5;
    public static final float DAMAGE = 3.0F;
    /** How far the blade reaches past its centre line, sideways and up/down. */
    private static final double REACH_SIDE = 0.8;
    private static final double REACH_UP = 0.4;
    private static final byte BURST_EVENT = 3;

    private int burstAge = -1;   // -1 = still flying
    private Vec3 heading = new Vec3(0.0, 0.0, 1.0);

    public RoseSlashEntity(EntityType<? extends RoseSlashEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public RoseSlashEntity(Level level, LivingEntity owner) {
        this(ModEntities.ROSE_SLASH.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    /** Ticks since it burst, -1 while it flies. */
    public int burstAge() {
        return burstAge;
    }

    /** The way it flies (kept after it has stopped). */
    public Vec3 heading() {
        return heading;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (burstAge >= 0) {
            if (++burstAge > BURST_TICKS && !level().isClientSide()) discard();
            return;
        }
        Vec3 motion = getDeltaMovement();
        if (motion.lengthSqr() < 1.0E-4) {
            if (!level().isClientSide()) discard();
            return;
        }
        heading = motion.normalize();
        if (tickCount > LIFETIME) {
            if (!level().isClientSide()) discard();
            return;
        }

        // Walls stop the centre line; mobs are hit anywhere the blade sweeps.
        Vec3 from = position(), to = from.add(motion);
        HitResult wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 at = wall.getType() == HitResult.Type.MISS ? null : wall.getLocation().subtract(heading.scale(0.15));
        double nearest = at == null ? Double.MAX_VALUE : from.distanceToSqr(at);
        Entity struck = null;
        for (Entity target : level().getEntities(this, new AABB(from, to).inflate(REACH_SIDE, REACH_UP, REACH_SIDE), this::canHitEntity)) {
            AABB box = target.getBoundingBox().inflate(REACH_SIDE, REACH_UP, REACH_SIDE);
            Vec3 hit = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (hit != null && from.distanceToSqr(hit) < nearest) {
                nearest = from.distanceToSqr(hit);
                at = hit;
                struck = target;
            }
        }
        if (at == null) {
            setPos(to.x, to.y, to.z);
            if (level().isClientSide() && tickCount > 1) petals(from.add(motion.scale(random.nextDouble())), 1, 0.7);
            return;
        }
        if (struck != null && level() instanceof ServerLevel server) hurt(server, struck);
        burst(at);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        Entity owner = getOwner();
        if (target == owner || !super.canHitEntity(target)) return false;
        return owner == null || !(target.isAlliedTo(owner) || target.isPassengerOfSameVehicle(owner)
                || (target instanceof OwnableEntity pet && pet.getOwner() == owner));
    }

    private void hurt(ServerLevel server, Entity target) {
        LivingEntity owner = getOwner() instanceof LivingEntity living ? living : null;
        LivingEntity living = target instanceof LivingEntity l ? l : null;
        int cooldown = living == null ? 0 : living.damageCooldownTime;
        if (living != null) living.damageCooldownTime = 0;
        target.hurtServer(server, damageSources().mobProjectile(this, owner), DAMAGE);
        if (living != null) living.damageCooldownTime = cooldown;
    }

    private void burst(Vec3 at) {
        burstAge = 0;
        setPos(at.x, at.y, at.z);
        setDeltaMovement(Vec3.ZERO);
        if (level().isClientSide()) {
            petals(at, 14, 1.0);
        } else {
            level().broadcastEntityEvent(this, BURST_EVENT);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.CHERRY_LEAVES_BREAK, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event != BURST_EVENT) super.handleEntityEvent(event);
        else if (burstAge < 0) burst(position());
    }

    private void petals(Vec3 at, int count, double spread) {
        for (int i = 0; i < count; i++) {
            level().addParticle(ParticleTypes.CHERRY_LEAVES, at.x + (random.nextDouble() - 0.5) * 2 * spread,
                    at.y + (random.nextDouble() - 0.5) * 1.6 * spread, at.z + (random.nextDouble() - 0.5) * 2 * spread, 0.0, 0.0, 0.0);
        }
    }
}
