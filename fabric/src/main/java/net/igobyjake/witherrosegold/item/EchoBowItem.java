package net.igobyjake.witherrosegold.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Deep Rose Bow: a copy of Quicreate's Echo Bow (boss/item/EchoBowItem), same numbers, same rings. Its arrows fly in
 * rings of echo, and where one strikes (a shield too) the scream comes out of it. That goes off only a moment after the
 * arrow itself has done its harm, a blow of its own: it goes through armor and shields, whatever was hurt a moment ago
 * is hurt by it all the same, and it neither pushes anybody nor keeps the next arrow from hurting.
 *
 * The rings are the warden's own sonic boom particle (Jake: no particles of our own). Works with any arrow: the ones
 * shot from it are kept in FLYING. strikes() is called by mixin/ProjectileHitMixin, tick() by the loaders. Same file on
 * both loaders.
 */
public class EchoBowItem extends BowItem {
    /** How far the scream reaches, and what it does at the full pull. */
    public static final double REACH = 3.0;
    public static final float HARM = 8.0F;
    /** So many ticks the rings take until they are open. It hurts then, a second time, and is heard then. */
    public static final int OPENS = 12;
    /** Blocks between two rings along the way. Quicreate has 7.2; Jake wanted two thirds as many here. */
    public static final double APART = 10.8;

    /** An arrow under way: where it was drawn last. */
    private static final class Flight {
        final AbstractArrow arrow;
        Vec3 ring;

        Flight(AbstractArrow arrow) {
            this.arrow = arrow;
            ring = arrow.position();
        }
    }

    /** What waits to go off, and whom the arrow itself has met: that one hears it wherever it has got to meanwhile. */
    private record Scream(ServerLevel level, Vec3 at, Entity by, Entity met, float harm, int[] left) {}

    private static final List<Flight> FLYING = new ArrayList<>();
    private static final List<Scream> SCREAMS = new ArrayList<>();

    public EchoBowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, crit);
        if (projectile instanceof AbstractArrow arrow) track(arrow);
        return projectile;
    }

    /** From now on this arrow echoes. */
    public static void track(AbstractArrow arrow) {
        if (arrow.level() instanceof ServerLevel) FLYING.add(new Flight(arrow));
    }

    /** The rings begin at once, the scream comes when they are open. */
    public static void strikes(Projectile projectile, HitResult hit) {
        if (FLYING.isEmpty() || hit.getType() == HitResult.Type.MISS || !(projectile.level() instanceof ServerLevel level)) return;
        if (!FLYING.removeIf(f -> f.arrow == projectile)) return;
        Entity met = hit instanceof EntityHitResult on ? on.getEntity() : null;
        float harm = HARM * (float) Math.min(1.0, projectile.getDeltaMovement().length() / 2.6);
        SCREAMS.add(new Scream(level, hit.getLocation(), projectile.getOwner(), met, harm, new int[]{OPENS}));
        rings(level, hit.getLocation());
    }

    public static void tick() {
        if (!FLYING.isEmpty()) FLYING.removeIf(EchoBowItem::flies);
        if (SCREAMS.isEmpty()) return;
        List<Scream> now = new ArrayList<>();
        SCREAMS.removeIf(s -> --s.left[0] <= 0 && now.add(s));
        now.forEach(EchoBowItem::goesOff);
    }

    /** The warden's rings, one after another along the way it has come. True when there is no more to draw. */
    private static boolean flies(Flight f) {
        AbstractArrow a = f.arrow;
        if (a.isRemoved()) return true;
        Vec3 d = a.position().subtract(f.ring);
        double far = d.length();
        if (a.tickCount < 2) return false;                         // not in the face of whoever shot it
        for (double at = APART; at <= far; at += APART) {
            f.ring = f.ring.add(d.scale(APART / far));
            ring((ServerLevel) a.level(), f.ring);
        }
        return false;
    }

    /** One of the warden's rings. The game itself shows nobody a particle that is more than 32 blocks off: this does. */
    public static void ring(ServerLevel level, Vec3 at) {
        for (ServerPlayer p : level.players()) {
            double far = p.distanceToSqr(at);
            if (far < 72 * 72) level.sendParticles(p, ParticleTypes.SONIC_BOOM, far > 30 * 30, false, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** The rings of an echo going off: one in the middle, six around it. */
    public static void rings(ServerLevel level, Vec3 at) {
        ring(level, at);
        for (int i = 0; i < 6; i++) ring(level, at.add(new Vec3(1.7, 0.0, 0.0).yRot(i * 1.0472F)).add(0.0, i % 2 == 0 ? 0.7 : -0.2, 0.0));
    }

    private static void goesOff(Scream s) {
        s.level.playSound(null, s.at.x, s.at.y, s.at.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.4F, 1.35F);
        for (LivingEntity e : s.level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(s.at, 20, 20, 20), e -> e.isAlive() && !spared(s.by, e))) {
            if (e != s.met && e.getBoundingBox().distanceToSqr(s.at) > REACH * REACH) continue;
            int spared = e.damageCooldownTime;
            Vec3 going = e.getDeltaMovement();
            boolean marked = e.syncVelocity;
            e.damageCooldownTime = 0;
            e.hurtServer(s.level, s.by == null ? s.level.damageSources().magic() : s.level.damageSources().sonicBoom(s.by), s.harm);
            e.damageCooldownTime = spared;
            e.setDeltaMovement(going);
            e.syncVelocity = marked;
        }
    }

    /** The shooter, and a player's pets and team (the Deep Rose Sword asks this too). */
    public static boolean spared(Entity by, LivingEntity e) {
        if (e == by) return true;
        return by instanceof Player && (e.isAlliedTo(by) || (e instanceof OwnableEntity pet && pet.getOwner() == by));
    }
}
