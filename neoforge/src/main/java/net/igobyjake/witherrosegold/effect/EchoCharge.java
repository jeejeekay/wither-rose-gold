package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.item.DeepItems;
import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.igobyjake.witherrosegold.item.ModComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Deep Rose Sword: the damage its hits do is stored in it (component witherrosegold:echo_charge) and its sheen darkens
 * from turquoise to sculk as it fills (client/EchoChargeProperty + items/deep_rose_golden_sword.json). Right-click
 * lets out whatever is stored as a sonic boom that hits everything in a line, through walls and armor: 10 damage when
 * full, much weaker before (a quarter when half full), so the dark look can always be cleared. Vanilla-only.
 */
public final class EchoCharge {
    public static final float FULL = 20.0F;
    /** When full. */
    public static final float DAMAGE = 10.0F;
    /** When almost empty, and when full. */
    public static final double SHORT = 6.0, LONG = 15.0;
    /** How far beside the line something is still hit. */
    private static final double WIDTH = 1.0;

    private EchoCharge() {}

    public static float get(ItemStack stack) {
        return stack.getOrDefault(ModComponents.ECHO_CHARGE.get(), 0.0F);
    }

    /** Called after a hit landed, with the damage it did. */
    public static void afterHit(LivingEntity victim, DamageSource source, float damage) {
        if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player || player == victim) return;
        if (damage <= 0.0F || source.is(DamageTypes.SONIC_BOOM) || !(player.level() instanceof ServerLevel level)) return;
        ItemStack sword = player.getMainHandItem();
        if (!sword.is(DeepItems.DEEP_ROSE_GOLDEN_SWORD)) return;
        float before = get(sword);
        if (before >= FULL) return;
        float now = Math.min(FULL, before + damage);
        sword.set(ModComponents.ECHO_CHARGE.get(), now);
        if (now >= FULL) {   // ready
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 0.6F, 1.7F);
        }
    }

    public static void release(ServerLevel level, Player player, ItemStack sword) {
        float full = Math.min(1.0F, get(sword) / FULL), damage = Math.max(1.0F, DAMAGE * full * full);
        sword.remove(ModComponents.ECHO_CHARGE.get());
        double length = SHORT + (LONG - SHORT) * full;
        Vec3 from = player.getEyePosition().subtract(0.0, 0.25, 0.0), way = player.getLookAngle(), to = from.add(way.scale(length));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.4F + full, 1.7F - 0.6F * full);
        double nearest = length;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(WIDTH + 1.0), e -> e.isAlive() && !EchoBowItem.spared(player, e))) {
            AABB box = e.getBoundingBox().inflate(WIDTH);
            Vec3 met = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (met == null) continue;
            nearest = Math.min(nearest, from.distanceTo(e.getBoundingBox().getCenter()));
            e.damageCooldownTime = 0;   // it was most likely only just hit by the sword
            if (e.hurtServer(level, level.damageSources().sonicBoom(player), damage)) e.push(way.x * 1.2 * full, (way.y * 0.4 + 0.25) * full, way.z * 1.2 * full);
        }
        // Seen as the bow's arrows are: the warden's ring every so often on the way, and its burst at the first one struck
        // (or where it ends). Before it is full that is a single ring. None in the face of whoever swings it.
        for (double at = 4.0; at < length; at += EchoBowItem.APART) EchoBowItem.ring(level, from.add(way.scale(at)));
        Vec3 end = from.add(way.scale(Math.max(3.0, nearest)));
        if (full >= 1.0F) EchoBowItem.rings(level, end);
        else EchoBowItem.ring(level, end);
    }
}
