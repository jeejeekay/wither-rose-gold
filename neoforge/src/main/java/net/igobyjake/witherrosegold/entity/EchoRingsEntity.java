package net.igobyjake.witherrosegold.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The look of the Deep Rose Sword's blast and the Deep Rose Bow's arrows: the warden's sonic boom rings, but only the
 * hollow ones, thin, see-through and lying across the way, so they never block your view (Jake). The vanilla particle
 * starts as a solid disc as large as the screen when it is close. Does nothing itself; drawn by client/EchoRingsRenderer.
 */
public class EchoRingsEntity extends Entity {
    /** Ticks one ring is seen, blocks between two rings of a blast, and ticks until the next one starts. */
    public static final int RING_TICKS = 7;
    public static final float SPACING = 1.5F, DELAY = 0.35F;
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(EchoRingsEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(EchoRingsEntity.class, EntityDataSerializers.FLOAT);

    public EchoRingsEntity(EntityType<? extends EchoRingsEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** @param length 0 = one ring, otherwise a row of them this long; @param size how wide a ring gets, in blocks */
    public static void send(ServerLevel level, Vec3 at, Vec3 way, float length, float size) {
        EchoRingsEntity rings = new EchoRingsEntity(ModEntities.ECHO_RINGS.get(), level);
        rings.setPos(at.x, at.y, at.z);
        rings.setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
        rings.setXRot((float) Math.toDegrees(-Math.asin(Mth.clamp(way.normalize().y, -1.0, 1.0))));
        rings.entityData.set(LENGTH, length);
        rings.entityData.set(SIZE, size);
        level.addFreshEntity(rings);
    }

    public float length() {
        return entityData.get(LENGTH);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && tickCount > RING_TICKS + length() / SPACING * DELAY + 1) discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LENGTH, 0.0F);
        builder.define(SIZE, 1.0F);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 64.0 * 64.0;
    }
}
