package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.entity.RoseSlashEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Wither rose golden sword: a fully charged swing at full health also fires a petal slash (entity/RoseSlashEntity),
 * like Quicreate's master sword. Into the air or on a hit; not while hitting blocks. Called by
 * mixin/ServerPlayerSwingMixin for every swing. Vanilla-only (same file on Fabric and NeoForge).
 */
public final class RoseSlash {
    /** Cherry leaves. Since 26.4 the game has no constants for block sounds any more, only their ids. */
    private static final SoundEvent CHERRY_PLACE = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.cherry_leaves.place"));
    /** When each player last swung. Vanilla's own charge is already reset by the hit when the swing arrives. */
    private static final Map<ServerPlayer, Long> LAST_SWING = new WeakHashMap<>();

    private RoseSlash() {}

    public static void swing(ServerPlayer player) {
        if (!player.getMainHandItem().is(ModItems.WITHER_ROSE_GOLDEN_SWORD)) return;
        ServerLevel level = (ServerLevel) player.level();
        long now = level.getGameTime();
        Long last = LAST_SWING.put(player, now);
        boolean charged = last == null || now < last || now - last >= player.getCurrentItemAttackStrengthDelay();
        if (!charged || player.isSpectator() || player.getHealth() < player.getMaxHealth()) return;
        if (player.containerMenu != player.inventoryMenu || hitsBlock(player)) return;   // a swing that opened something, or mining

        RoseSlashEntity slash = new RoseSlashEntity(level, player);
        slash.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, RoseSlashEntity.SPEED, 0.0F);
        level.addFreshEntity(slash);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8F, 1.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), CHERRY_PLACE, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    /** A block within reach, with no mob in front of it. */
    private static boolean hitsBlock(ServerPlayer player) {
        HitResult block = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (block.getType() != HitResult.Type.BLOCK) return false;
        Vec3 from = player.getEyePosition(), to = block.getLocation();
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0), e -> e != player && e.isAlive())) {
            AABB box = e.getBoundingBox().inflate(0.3);
            if (box.contains(from) || box.clip(from, to).isPresent()) return false;
        }
        return true;
    }
}
