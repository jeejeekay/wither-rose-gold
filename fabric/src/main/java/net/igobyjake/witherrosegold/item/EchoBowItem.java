package net.igobyjake.witherrosegold.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Deep Rose Bow, after Quicreate's Echo Bow. Its arrows leave the warden's sonic boom rings behind them, and a
 * moment after one strikes, a small sonic boom goes off there: 8 damage (at full draw) to everything within 3
 * blocks, through armor. The boom is a hit of its own: it ignores the arrow's hit cooldown, doesn't start a new
 * one, and doesn't push. The shooter, their pets and their team aren't hurt. Any arrow works.
 *
 * Arrows are followed here (tick(), once per server tick) instead of being a new kind of arrow, so spectral and
 * tipped arrows keep what they do. Vanilla-only (same file on Fabric and NeoForge).
 */
public class EchoBowItem extends BowItem {
    /** How far the boom reaches, and its damage at full draw. */
    public static final double REACH = 3.0;
    public static final float DAMAGE = 8.0F;
    /** Ticks from the strike to the boom (the rings are open by then). */
    public static final int DELAY = 12;
    /** Blocks between two rings along the arrow's way. */
    private static final double RING_EVERY = 7.2;
    /** Arrow speed (blocks per tick) from which the boom does full damage; a full draw shoots at 3. */
    private static final double FULL_SPEED = 2.6;

    private static final class Flight {
        final AbstractArrow arrow;
        Vec3 last, ring, step = Vec3.ZERO;
        double speed;   // the longer of the last two steps: the very last one is cut short by what it struck
        int age = -1;

        Flight(AbstractArrow arrow) {
            this.arrow = arrow;
            last = ring = arrow.position();
        }
    }

    private static final class Boom {
        final ServerLevel level;
        final Vec3 at;
        final Entity owner;
        final LivingEntity struck;   // hears it wherever it has got to meanwhile
        final float damage;
        int wait = DELAY;

        Boom(ServerLevel level, Vec3 at, Entity owner, LivingEntity struck, float damage) {
            this.level = level;
            this.at = at;
            this.owner = owner;
            this.struck = struck;
            this.damage = damage;
        }
    }

    private static final List<Flight> FLYING = new ArrayList<>();
    private static final List<Boom> BOOMS = new ArrayList<>();

    public EchoBowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, crit);
        if (projectile instanceof AbstractArrow arrow) track(arrow);
        return projectile;
    }

    /** From now on this arrow leaves rings and booms where it strikes. */
    public static void track(AbstractArrow arrow) {
        if (arrow.level() instanceof ServerLevel) FLYING.add(new Flight(arrow));
    }

    /** Once per server tick (called by the loaders). */
    public static void tick() {
        if (!FLYING.isEmpty()) FLYING.removeIf(EchoBowItem::follow);
        if (BOOMS.isEmpty()) return;
        List<Boom> now = new ArrayList<>();
        BOOMS.removeIf(boom -> --boom.wait <= 0 && now.add(boom));
        now.forEach(EchoBowItem::goOff);
    }

    /** @return true when there is nothing more to follow. */
    private static boolean follow(Flight f) {
        AbstractArrow arrow = f.arrow;
        ServerLevel level = (ServerLevel) arrow.level();
        if (arrow.isRemoved()) {
            // Gone because it struck something (and not because its chunk was unloaded or it changed dimension).
            Entity.RemovalReason why = arrow.getRemovalReason();
            if (f.age > 0 && why != null && why.shouldDestroy() && why != Entity.RemovalReason.CHANGED_DIMENSION) strike(level, f);
            return true;
        }
        if (arrow.tickCount == f.age) return false;            // not ticking right now
        Vec3 at = arrow.position();
        if (f.age > 0 && at.distanceToSqr(f.last) < 1.0E-6) {   // stuck in a block
            strike(level, f);
            return true;
        }
        if (f.age > 0) {
            Vec3 step = at.subtract(f.last);
            f.speed = Math.max(step.length(), f.step.length());
            f.step = step;
        }
        f.age = arrow.tickCount;
        f.last = at;
        if (f.age >= 2) {                                      // not in the face of whoever shot it
            Vec3 way = at.subtract(f.ring);
            double length = way.length();
            for (double d = RING_EVERY; d <= length; d += RING_EVERY) {
                f.ring = f.ring.add(way.scale(RING_EVERY / length));
                ring(level, f.ring);
            }
        }
        return false;
    }

    private static void strike(ServerLevel level, Flight f) {
        Entity owner = f.arrow.getOwner();
        Vec3 at = f.arrow.position();
        // Whom the arrow met: the nearest one on its last stretch (null = it struck a block).
        LivingEntity struck = null;
        if (f.arrow.isRemoved()) {
            double nearest = Double.MAX_VALUE;
            Vec3 from = f.last, to = f.last.add(f.step);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0), e -> e != owner)) {
                AABB box = e.getBoundingBox().inflate(0.5);
                double d = box.contains(from) || box.contains(at) ? 0 : box.clip(from, to).map(from::distanceToSqr).orElse(Double.MAX_VALUE);
                if (d < nearest) {
                    nearest = d;
                    struck = e;
                }
            }
            if (struck != null) at = struck.getBoundingBox().getCenter();
        }
        float damage = DAMAGE * (float) Math.min(1.0, f.speed / FULL_SPEED);
        BOOMS.add(new Boom(level, at, owner, struck, damage));
        ring(level, at);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            ring(level, at.add(Math.cos(a) * 1.7, i % 2 == 0 ? 0.7 : -0.2, Math.sin(a) * 1.7));
        }
    }

    private static void ring(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    private static void goOff(Boom boom) {
        ServerLevel level = boom.level;
        level.playSound(null, boom.at.x, boom.at.y, boom.at.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.35F);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(boom.at, 20, 20, 20), e -> e.isAlive() && !spared(boom.owner, e))) {
            if (e != boom.struck && e.getBoundingBox().distanceToSqr(boom.at) > REACH * REACH) continue;
            int cooldown = e.damageCooldownTime;
            Vec3 going = e.getDeltaMovement();
            e.damageCooldownTime = 0;
            e.hurtServer(level, boom.owner == null ? level.damageSources().magic() : level.damageSources().sonicBoom(boom.owner), boom.damage);
            e.damageCooldownTime = cooldown;
            e.setDeltaMovement(going);
        }
    }

    private static boolean spared(Entity owner, LivingEntity e) {
        if (e == owner || e instanceof ArmorStand) return true;
        if (!(owner instanceof Player)) return false;
        return e.isAlliedTo(owner) || (e instanceof OwnableEntity pet && pet.getOwner() == owner);
    }
}
