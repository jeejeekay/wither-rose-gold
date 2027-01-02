package net.igobyjake.witherrosegold.gametest;

import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.igobyjake.witherrosegold.entity.RoseSlashEntity;
import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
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

        LivingEntity shielded = zombie(h, new BlockPos(11, 1, 5));
        float yaw = (float) Math.toDegrees(Math.atan2(dir.x, -dir.z));   // looks at the archer
        shielded.setYRot(yaw); shielded.setYHeadRot(yaw); shielded.setYBodyRot(yaw);
        shielded.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        shielded.startUsingItem(InteractionHand.OFF_HAND);
        boolean[] raised = new boolean[1];
        h.runAfterDelay(12, () -> {
            raised[0] = shielded.isBlocking();
            Vec3 start = Vec3.atCenterOf(h.absolutePos(new BlockPos(11, 2, 1)));
            Arrow second = new Arrow(h.getLevel(), start.x, start.y, start.z, new ItemStack(Items.ARROW), null);
            second.shoot(dir.x, dir.y, dir.z, 3.0F, 0.0F);
            h.getLevel().addFreshEntity(second);
            EchoBowItem.track(second);
        });
        h.succeedWhen(() -> {
            h.assertTrue(near.getHealth() < near.getMaxHealth() - 5, "the zombie by the wall should take the boom's damage, has " + near.getHealth());
            h.assertTrue(far.getHealth() == far.getMaxHealth(), "the far zombie shouldn't be hurt");
            h.assertTrue(raised[0], "the third zombie should be holding its shield up");
            float taken = shielded.getMaxHealth() - shielded.getHealth();
            h.assertTrue(taken > 6.5F && taken < 8.5F, "behind a shield only the echo's 8 should be taken, were " + taken);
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
        h.runAfterDelay(RoseSlashEntity.BURST_TICKS + 10, () -> {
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
        LivingEntity target = zombie(h, new BlockPos(6, 1, 9)), leaves = zombie(h, new BlockPos(6, 1, 6));
        player.setYRot(yawTo(player, target));
        sword.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(EchoCharge.get(sword) == 0.0F, "should be empty after the blast");
        h.assertTrue(target.getHealth() == target.getMaxHealth(), "the blast shouldn't hurt at once");
        Vec3 aside = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1, 1, 5)));
        h.runAfterDelay(4, () -> leaves.snapTo(aside.x, aside.y, aside.z, 0.0F, 0.0F));
        h.runAfterDelay(EchoCharge.OPENS + 3, () -> {
            h.assertTrue(target.getHealth() <= target.getMaxHealth() - 9.9F, "the blast should take 10, left " + target.getHealth());
            h.assertTrue(leaves.getHealth() == leaves.getMaxHealth(), "who has left the line in time shouldn't be hurt");
            h.succeed();
        });
    }

    private static float yawTo(Player player, LivingEntity target) {
        Vec3 way = target.position().subtract(player.position());
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    /** The three shields next to a normal one: the blast, what an axe does, and the sonic boom. */
    public static void shields(GameTestHelper h) {
        String[] held = {"wither", "deep", "creaking", ""};
        LivingEntity[] blocker = new LivingEntity[4], attacker = new LivingEntity[4];
        for (int i = 0; i < 4; i++) {
            blocker[i] = zombie(h, new BlockPos(1 + i * 3, 1, 4));
            attacker[i] = zombie(h, new BlockPos(1 + i * 3, 1, 6));
            Vec3 way = attacker[i].position().subtract(blocker[i].position());
            float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
            blocker[i].setYRot(yaw); blocker[i].setYHeadRot(yaw); blocker[i].setYBodyRot(yaw);
            blocker[i].setItemInHand(InteractionHand.OFF_HAND, new ItemStack(held[i].isEmpty() ? Items.SHIELD : WitherRoseGoldChecks.item(held[i] + "_rose_golden_shield")));
            blocker[i].startUsingItem(InteractionHand.OFF_HAND);
            attacker[i].setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        }
        h.runAfterDelay(12, () -> {
            var sources = h.getLevel().damageSources();
            for (int i = 0; i < 4; i++) {
                String name = held[i].isEmpty() ? "normal" : held[i];
                h.assertTrue(blocker[i].isBlocking(), name + " shield should be up");
                blocker[i].hurtServer(h.getLevel(), sources.sonicBoom(attacker[i]), 5.0F);
                boolean stopped = blocker[i].getHealth() == blocker[i].getMaxHealth();
                h.assertTrue(stopped == (i == 1), name + " shield against a sonic boom: stopped = " + stopped);
                blocker[i].invulnerableTime = 0;
                float health = blocker[i].getHealth(), his = attacker[i].getHealth();
                attacker[i].invulnerableTime = 20;   // the blast ignores this
                blocker[i].hurtServer(h.getLevel(), sources.mobAttack(attacker[i]), 6.0F);
                h.assertTrue(blocker[i].getHealth() == health, name + " shield should stop an axe hit");
                // An axe only lowers a player's shield; this is the call the game makes for one.
                float seconds = attacker[i].getSecondsToDisableBlocking();
                h.assertTrue(seconds > 0.0F, "an axe should disable shields");
                ItemStack shield = blocker[i].getOffhandItem();
                shield.get(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS).disable(h.getLevel(), blocker[i], seconds, shield);
                h.assertTrue(blocker[i].isBlocking() == (i == 2), name + " shield after an axe hit: still up = " + blocker[i].isBlocking());
                boolean blast = attacker[i].getHealth() < his - 2.0F;
                h.assertTrue(blast == (i == 0), name + " shield: the attacker went from " + his + " to " + attacker[i].getHealth());
                if (i == 0) h.assertTrue(attacker[i].invulnerableTime == 20, "the blast shouldn't touch the hit cooldown");
            }
            ItemStack plain = new ItemStack(WitherRoseGoldChecks.item("deep_rose_golden_shield")), flag = new ItemStack(Items.LIME_BANNER);
            plain.setDamageValue(7);
            var grid = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, java.util.List.of(plain, flag));
            var found = h.getLevel().recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, h.getLevel());
            h.assertTrue(found.isPresent(), "no recipe for shield + banner");
            ItemStack made = found.get().value().assemble(grid, h.getLevel().registryAccess());
            h.assertTrue(made.is(plain.getItem()) && made.getDamageValue() == 7 && made.get(net.minecraft.core.component.DataComponents.BASE_COLOR) == net.minecraft.world.item.DyeColor.LIME, "shield + banner made " + made);
            // Thorns: they can have it, and it hits back on a block (level 10 = always).
            var enchantments = h.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            var wanted = java.util.List.of(net.minecraft.world.item.enchantment.Enchantments.THORNS, net.minecraft.world.item.enchantment.Enchantments.UNBREAKING,
                    net.minecraft.world.item.enchantment.Enchantments.MENDING);
            for (int i = 0; i < 3; i++) {
                ItemStack shield = blocker[i].getOffhandItem();
                h.assertTrue(shield.getMaxDamage() == 1561, held[i] + " shield durability is " + shield.getMaxDamage());
                for (var key : wanted) h.assertTrue(!net.minecraft.world.item.enchantment.EnchantmentHelper.getAvailableEnchantmentResults(30, shield,
                        java.util.stream.Stream.of(enchantments.getOrThrow(key))).isEmpty(), held[i] + " shield should take " + key);
            }
            blocker[2].getOffhandItem().enchant(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.THORNS), 10);
            blocker[2].invulnerableTime = 0;
            attacker[2].invulnerableTime = 0;
            float his = attacker[2].getHealth();
            blocker[2].hurtServer(h.getLevel(), sources.mobAttack(attacker[2]), 6.0F);
            h.assertTrue(attacker[2].getHealth() < his, "Thorns on a shield should hit back");
            h.succeed();
        });
    }

    /** Each ingot is a trim material the smithing table takes, on other armor and its own. */
    public static void trims(GameTestHelper h) {
        for (String metal : new String[]{"wither", "deep", "creaking"}) {
            ItemStack ingot = new ItemStack(WitherRoseGoldChecks.item(metal + "_rose_gold_ingot"));
            h.assertTrue(ingot.is(ItemTags.TRIM_MATERIALS), metal + " ingot is not in #minecraft:trim_materials");
            for (ItemStack armor : new ItemStack[]{new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.LEATHER_BOOTS), new ItemStack(WitherRoseGoldChecks.item(metal + "_rose_golden_helmet"))}) {
                SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE), armor, ingot);
                ItemStack result = h.getLevel().recipeAccess().getRecipeFor(RecipeType.SMITHING, input, h.getLevel()).map(r -> r.value().assemble(input, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
                ArmorTrim trim = result.get(DataComponents.TRIM);
                h.assertTrue(trim != null && trim.material().is(Identifier.fromNamespaceAndPath("witherrosegold", metal + "_rose_gold")), metal + " ingot should trim " + armor + ", got " + trim);
            }
        }
        h.succeed();
    }

    private static LivingEntity zombie(GameTestHelper h, BlockPos pos) {
        LivingEntity zombie = (LivingEntity) h.spawn(WitherRoseGoldChecks.entity("minecraft", "zombie"), pos);
        ((net.minecraft.world.entity.Mob) zombie).setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));   // so daylight can't hurt it
        return zombie;
    }
}
