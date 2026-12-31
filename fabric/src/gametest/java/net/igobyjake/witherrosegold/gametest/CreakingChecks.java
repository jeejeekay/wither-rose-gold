package net.igobyjake.witherrosegold.gametest;

import net.igobyjake.witherrosegold.config.WrgConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.alchemy.Potion;
import net.igobyjake.witherrosegold.effect.SetBonus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Automated in-game checks for the set bonus (recipes, trims etc. are left to manual testing).
 * Vanilla-only, so this exact file works on both Fabric and NeoForge (and needs Rose Gold Equipment
 * loaded). Each public method is one GameTest; CrgGameTests hooks them up per loader.
 */
public final class CreakingChecks {
    private static final String MOD = "witherrosegold";
    private static final String[] ARMOR = {"helmet", "chestplate", "leggings", "boots"};
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private CreakingChecks() {}

    static Item item(String namespace, String name) {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, name));
        if (item == null || item == Items.AIR) throw new IllegalStateException("missing item " + namespace + ":" + name);
        return item;
    }

    static EntityType<?> entity(String namespace, String name) {
        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(namespace, name));
    }

    static LivingEntity armoredZombie(GameTestHelper h, BlockPos pos) {
        LivingEntity zombie = (LivingEntity) h.spawn(entity("minecraft", "zombie"), pos);
        for (int i = 0; i < ARMOR.length; i++) {
            zombie.setItemSlot(SLOTS[i], new ItemStack(item(MOD, "creaking_rose_golden_" + ARMOR[i])));
        }
        return zombie;
    }

    /** The full set gives the set-bonus effect; taking a piece off removes it. */
    public static void setBonus(GameTestHelper h) {
        LivingEntity zombie = armoredZombie(h, new BlockPos(6, 1, 6));
        Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.get(SetBonus.CREAKY.effectId).orElseThrow();
        SetBonus.CREAKY.update(zombie);
        h.assertTrue(zombie.hasEffect(effect), "full set should give the set-bonus effect");
        zombie.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        SetBonus.CREAKY.update(zombie);
        h.assertFalse(zombie.hasEffect(effect), "the effect should go away without the full set");
        // Mount armor: one piece gives the mount, and whoever rides it, the bonus.
        LivingEntity horse = (LivingEntity) h.spawn(entity("minecraft", "horse"), new BlockPos(6, 1, 6));
        h.assertFalse(SetBonus.CREAKY.hasBonus(horse), "a bare horse shouldn't have the bonus");
        horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(item(MOD, "creaking_rose_golden_horse_armor")));
        h.assertTrue(SetBonus.CREAKY.hasBonus(horse), "horse armor should give the horse the bonus");
        h.assertFalse(SetBonus.CREAKY.hasBonus(zombie), "no full set and not riding: no bonus");
        zombie.startRiding(horse);
        h.assertTrue(SetBonus.CREAKY.hasBonus(zombie), "riding an armored horse should give the rider the bonus");
        horse.discard();
        zombie.discard();
        h.succeed();
    }

    /** At 100% a hit does nothing at all; at 0% it hurts normally. */
    public static void deflect(GameTestHelper h) {
        LivingEntity victim = armoredZombie(h, new BlockPos(3, 1, 3));
        LivingEntity attacker = (LivingEntity) h.spawn(entity("minecraft", "zombie"), new BlockPos(6, 1, 3));
        double chance = WrgConfig.deflectChance;
        try {
            WrgConfig.deflectChance = 1.0;
            victim.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(attacker), 6.0F);
            h.assertTrue(victim.getHealth() == victim.getMaxHealth(), "a deflected hit still did damage");
            WrgConfig.deflectChance = 0.0;
            victim.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(attacker), 6.0F);
            h.assertTrue(victim.getHealth() < victim.getMaxHealth(), "with 0% deflect the hit should hurt");
        } finally {
            WrgConfig.deflectChance = chance;
        }
        victim.discard();
        attacker.discard();
        h.succeed();
    }

    /** Awkward potion + resin brick brews Creaking (26.3: the brewing recipe file loaded). */
    public static void potionBrews(GameTestHelper h) {
        h.assertTrue(BuiltInRegistries.POTION.get(Identifier.fromNamespaceAndPath(MOD, "long_creaking")).isPresent(), "long creaking potion missing");
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(MOD, "brewing/potion_awkward_resin_brick"));
        h.assertTrue(h.getLevel().recipeAccess().byKey(key).isPresent(), "the creaking brewing recipe didn't load");
        h.succeed();
    }

    /** /function witherrosegold:showcase_creaking exists (it parsed, so every command in it is valid). */
    public static void showcaseLoads(GameTestHelper h) {
        h.assertTrue(h.getLevel().getServer().getFunctions().get(Identifier.fromNamespaceAndPath(MOD, "showcase_creaking")).isPresent(),
                "function witherrosegold:showcase_creaking didn't load (a command in it is invalid)");
        h.succeed();
    }
}
