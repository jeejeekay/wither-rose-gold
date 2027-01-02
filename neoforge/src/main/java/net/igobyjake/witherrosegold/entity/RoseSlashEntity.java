package net.igobyjake.witherrosegold.entity;

import net.igobyjake.witherrosegold.client.RoseParticles;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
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
 * beam, whose petals come together into a flower where it hits and burst apart. 3 damage that ignores and grants no hit cooldown. Fired by
 * item/RoseSlash, drawn by client/RoseSlashRenderer.
 *
 * Client and server both fly it and both look for the hit, so the flower opens at once on your screen; the server's
 * say arrives as an entity event for everyone who missed it.
 */
public class RoseSlashEntity extends Projectile {
    /** Cherry leaves. Since 26.4 the game has no constants for block sounds any more, only their ids. */
    private static final SoundEvent CHERRY_BREAK = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.cherry_leaves.break"));
    /** Blocks per tick, and ticks of flight: about 26 blocks, as the master sword. */
    public static final float SPEED = 2.2F;
    public static final int LIFETIME = 12;
    /** Ticks the flower at the end is shown: the petals come together, hold, and burst (see the renderer). */
    public static final int BURST_TICKS = 12;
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

        Vec3 from = position(), to = from.add(motion);
        Strike strike = strike(from, to);
        if (strike == null) {
            setPos(to.x, to.y, to.z);
            if (level().isClientSide() && tickCount > 1) RoseParticles.trail(to, motion, random);
            return;
        }
        if (strike.struck != null && level() instanceof ServerLevel server) hurt(server, strike.struck);
        burst(strike.at);
    }

    /** The first thing in the way: where, and who (null for a wall). */
    private record Strike(Vec3 at, Entity struck) {}

    private Strike strike(Vec3 from, Vec3 to) {
        // Walls stop the centre line; mobs are hit anywhere the blade sweeps.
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
        return at == null ? null : new Strike(at, struck);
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
            RoseParticles.burst(at, random);
        } else {
            level().broadcastEntityEvent(this, BURST_EVENT);
            level().playSound(null, at.x, at.y, at.z, CHERRY_BREAK, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event != BURST_EVENT) {
            super.handleEntityEvent(event);
            return;
        }
        if (burstAge >= 0) return;
        // Up close it strikes in its first tick, so this arrives while it still is where it was thrown: in the thrower's
        // face. So look along its way for what it has struck.
        Vec3 motion = getDeltaMovement(), at = position();
        if (motion.lengthSqr() > 1.0E-4) {
            heading = motion.normalize();
            Strike strike = strike(at.subtract(motion.scale(Math.min(tickCount, 2))), at.add(motion.scale(2.0)));
            at = strike != null ? strike.at : tickCount == 0 ? at.add(motion) : at;
        } else if (tickCount == 0) {   // it had already stopped when it was sent
            double yaw = Math.toRadians(getYRot()), pitch = Math.toRadians(getXRot());
            heading = new Vec3(Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        }
        burst(at);
    }
}
