package net.igobyjake.witherrosegold.gametest;

import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.igobyjake.witherrosegold.entity.RoseSlashEntity;
import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Automated checks for the hoe's 3x3, the sword without a right-click, and the Deep Rose Bow. Same file on both loaders. */
public final class ToolChecks {
    private ToolChecks() {}

    private static void click(GameTestHelper h, Player player, BlockPos relative) {
        BlockPos pos = h.absolutePos(relative);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
    }

    /** Tills 3x3 (not under a block); harvests ripe wheat only, replants it, keeps every drop; the sword does nothing. */
    public static void hoe(GameTestHelper h) {
        for (int x = 5; x <= 7; x++) for (int z = 5; z <= 7; z++) h.setBlock(new BlockPos(x, 2, z), Blocks.GRASS_BLOCK);
        h.setBlock(new BlockPos(5, 3, 5), Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos center = new BlockPos(6, 2, 6);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(WitherRoseGoldChecks.item("wither_rose_golden_sword")));
        click(h, player, center);
        h.assertBlockPresent(Blocks.GRASS_BLOCK, center);

        ItemStack hoe = new ItemStack(WitherRoseGoldChecks.item("wither_rose_golden_hoe"));
        player.setItemInHand(InteractionHand.MAIN_HAND, hoe);
        click(h, player, center);
        for (int x = 5; x <= 7; x++) for (int z = 5; z <= 7; z++) {
            h.assertBlockPresent(x == 5 && z == 5 ? Blocks.GRASS_BLOCK : Blocks.FARMLAND, new BlockPos(x, 2, z));
        }
        h.assertTrue(hoe.getDamageValue() == 8, "tilling 8 blocks should cost 8 durability, cost " + hoe.getDamageValue());

        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        for (int x = 5; x <= 7; x++) for (int z = 5; z <= 7; z++) {
            if (x == 5 && z == 5) continue;
            h.setBlock(new BlockPos(x, 3, z), wheat.getStateForAge(x == 7 && z == 7 ? 3 : 7));
        }
        click(h, player, center.above());
        for (int x = 5; x <= 7; x++) for (int z = 5; z <= 7; z++) {
            if (x == 5 && z == 5) continue;
            int age = wheat.getAge(h.getBlockState(new BlockPos(x, 3, z)));
            h.assertTrue(age == (x == 7 && z == 7 ? 3 : 0), "wheat at " + x + "," + z + " has age " + age);
        }
        int grain = 0;
        for (ItemEntity drop : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(center)).inflate(4))) {
            if (drop.getItem().is(Items.WHEAT)) grain += drop.getItem().getCount();
        }
        h.assertTrue(grain == 7, "expected 7 wheat, got " + grain);
        h.assertTrue(hoe.getDamageValue() == 15, "harvesting 7 should cost 7 durability, total is " + hoe.getDamageValue());

        // Sneaking: one block, like any hoe.
        h.setBlock(new BlockPos(2, 2, 2), Blocks.GRASS_BLOCK);
        h.setBlock(new BlockPos(3, 2, 2), Blocks.GRASS_BLOCK);
        player.setShiftKeyDown(true);
        click(h, player, new BlockPos(2, 2, 2));
        h.assertBlockPresent(Blocks.FARMLAND, new BlockPos(2, 2, 2));
        h.assertBlockPresent(Blocks.GRASS_BLOCK, new BlockPos(3, 2, 2));
        h.succeed();
    }

    /** An echo arrow that strikes a wall booms a moment later: a zombie 2 blocks away is hurt, one 6 blocks away isn't. */
    public static void echoBow(GameTestHelper h) {
        WitherRoseGoldChecks.item("deep_rose_golden_bow");
        for (int y = 1; y <= 4; y++) h.setBlock(new BlockPos(6, y, 10), Blocks.STONE);
        LivingEntity near = zombie(h, new BlockPos(8, 1, 9)), far = zombie(h, new BlockPos(1, 1, 4));
        Vec3 from = Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 2, 3)));
        Vec3 dir = Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 2, 10))).subtract(from).normalize();
        Arrow arrow = new Arrow(h.getLevel(), from.x, from.y, from.z, new ItemStack(Items.ARROW), null);
        arrow.shoot(dir.x, dir.y, dir.z, 3.0F, 0.0F);
        h.getLevel().addFreshEntity(arrow);
        EchoBowItem.track(arrow);
        h.succeedWhen(() -> {
            h.assertTrue(near.getHealth() < near.getMaxHealth() - 5, "the zombie by the wall should take the boom's damage, has " + near.getHealth());
            h.assertTrue(far.getHealth() == far.getMaxHealth(), "the far zombie shouldn't be hurt");
        });
    }

    /** The petal slash takes 3 from the first zombie on its way (through its hit cooldown), stops there and goes away. */
    public static void roseSlash(GameTestHelper h) {
        LivingEntity near = zombie(h, new BlockPos(6, 1, 8)), behind = zombie(h, new BlockPos(6, 1, 11));
        Entity slash = WitherRoseGoldChecks.entity("witherrosegold", "rose_slash").create(h.getLevel(), EntitySpawnReason.TRIGGERED);
        slash.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 2, 2))));
        Vec3 way = Vec3.atCenterOf(h.absolutePos(new BlockPos(6, 2, 3))).subtract(slash.position());
        slash.setDeltaMovement(way.scale(RoseSlashEntity.SPEED));
        near.hurtServer(h.getLevel(), h.getLevel().damageSources().generic(), 1.0F);
        float before = near.getHealth();
        h.getLevel().addFreshEntity(slash);
        h.runAfterDelay(15, () -> {
            h.assertTrue(near.getHealth() < before - 2.0F, "the near zombie should be hurt, went from " + before + " to " + near.getHealth());
            h.assertTrue(behind.getHealth() == behind.getMaxHealth(), "the slash should stop at the first zombie");
            h.assertTrue(slash.isRemoved(), "the slash should be gone");
            h.succeed();
        });
    }

    /** The Deep Rose Sword fills with the damage it does (a killing hit counts too), can be let out at any charge and is empty again. */
    public static void echoSword(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(WitherRoseGoldChecks.item("deep_rose_golden_sword"));
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Vec3 at = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(6, 1, 2)));
        player.snapTo(at.x, at.y, at.z, 0.0F, 0.0F);
        LivingEntity first = zombie(h, new BlockPos(3, 1, 9)), second = zombie(h, new BlockPos(9, 1, 9));
        first.setHealth(4.0F);
        first.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(player), 9.0F);
        float charge = EchoCharge.get(sword);
        h.assertTrue(charge > 0.0F && charge < EchoCharge.FULL, "a killing hit should charge the sword");
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(EchoCharge.get(sword) == 0.0F, "any charge can be let out");
        second.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(player), 30.0F);
        h.assertTrue(EchoCharge.get(sword) == EchoCharge.FULL, "should be full now, has " + EchoCharge.get(sword));
        LivingEntity target = zombie(h, new BlockPos(6, 1, 9));
        player.setYRot(yawTo(player, target));
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(EchoCharge.get(sword) == 0.0F, "should be empty after the blast");
        h.assertTrue(target.getHealth() <= target.getMaxHealth() - 9.9F, "the blast should take 10, left " + target.getHealth());
        h.succeed();
    }

    private static float yawTo(Player player, LivingEntity target) {
        Vec3 way = target.position().subtract(player.position());
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    private static LivingEntity zombie(GameTestHelper h, BlockPos pos) {
        LivingEntity zombie = (LivingEntity) h.spawn(WitherRoseGoldChecks.entity("minecraft", "zombie"), pos);
        ((net.minecraft.world.entity.Mob) zombie).setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));   // so daylight can't hurt it
        return zombie;
    }
}
