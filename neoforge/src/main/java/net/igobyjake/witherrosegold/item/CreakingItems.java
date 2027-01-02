package net.igobyjake.witherrosegold.item;

import net.minecraft.tags.DamageTypeTags;
import net.igobyjake.witherrosegold.util.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** Creaking Rose Gold's items (Wither Rose Gold's are in ModItems). */
public class CreakingItems {

    // ---- Materials ----
    public static final DeferredItem<Item> CREAKING_ROSE_GOLD_INGOT = ModItems.ITEMS.registerItem("creaking_rose_gold_ingot",
            properties -> new Item(properties.trimMaterial(ModTrimMaterials.CREAKING_ROSE_GOLD)));
    public static final DeferredItem<Item> CREAKING_ROSE_SMITHING_TEMPLATE = ModItems.ITEMS.registerItem("creaking_rose_smithing_template",
            properties -> new Item(properties.rarity(Rarity.RARE)));

    // ---- Tools ---- (diamond mining level, durability and damage; rose gold speed and enchantability)
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_SWORD = ModItems.ITEMS.registerItem("creaking_rose_golden_sword",
            properties -> new Item(properties.sword(ModToolTiers.CREAKING_ROSE_GOLD, 3.0F, -2.4F)));
    // Spear: the rose golden spear's timings for now (placeholder until the final numbers are picked).
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_SPEAR = ModItems.ITEMS.registerItem("creaking_rose_golden_spear",
            properties -> new Item(properties.spear(ModToolTiers.CREAKING_ROSE_GOLD, 1.0F, 1.0F, 0.55F, 2.75F, 7.75F, 6.75F, 5.1F, 11.0F, 4.6F)));
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_PICKAXE = ModItems.ITEMS.registerItem("creaking_rose_golden_pickaxe",
            properties -> new Item(properties.pickaxe(ModToolTiers.CREAKING_ROSE_GOLD, 1.0F, -2.8F)));
    public static final DeferredItem<ShovelItem> CREAKING_ROSE_GOLDEN_SHOVEL = ModItems.ITEMS.registerItem("creaking_rose_golden_shovel",
            properties -> new ShovelItem(ModToolTiers.CREAKING_ROSE_GOLD, 1.5F, -3.0F, properties));
    public static final DeferredItem<AxeItem> CREAKING_ROSE_GOLDEN_AXE = ModItems.ITEMS.registerItem("creaking_rose_golden_axe",
            properties -> new AxeItem(ModToolTiers.CREAKING_ROSE_GOLD, 5.0F, -3.0F, properties));
    public static final DeferredItem<HoeItem> CREAKING_ROSE_GOLDEN_HOE = ModItems.ITEMS.registerItem("creaking_rose_golden_hoe",
            properties -> new HoeItem(ModToolTiers.CREAKING_ROSE_GOLD, -3.0F, 0.0F, properties));
    // Shield: an axe can't disable it.
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_SHIELD = ModItems.ITEMS.registerItem("creaking_rose_golden_shield",
            properties -> new SetShieldItem(properties, ModTags.Items.CREAKING_ROSE_GOLD_REPAIRABLE, 0.0F, DamageTypeTags.BYPASSES_SHIELD));

    // Armor tooltip naming the full-set bonus.
    private static final ItemLore SET_BONUS = new ItemLore(List.of(
            Component.translatable("item.witherrosegold.creaking_rose_gold_armor.set_bonus").withStyle(style -> style.withColor(ChatFormatting.LIGHT_PURPLE).withItalic(false))));

    // ---- Armor ---- (diamond armor + toughness, rose gold enchantability; full set = the set bonus)
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_HELMET = ModItems.ITEMS.registerItem("creaking_rose_golden_helmet",
            properties -> new Item(properties.humanoidArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL, ArmorType.HELMET)
                    .component(DataComponents.LORE, SET_BONUS)));
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_CHESTPLATE = ModItems.ITEMS.registerItem("creaking_rose_golden_chestplate",
            properties -> new Item(properties.humanoidArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL, ArmorType.CHESTPLATE)
                    .component(DataComponents.LORE, SET_BONUS)));
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_LEGGINGS = ModItems.ITEMS.registerItem("creaking_rose_golden_leggings",
            properties -> new Item(properties.humanoidArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL, ArmorType.LEGGINGS)
                    .component(DataComponents.LORE, SET_BONUS)));
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_BOOTS = ModItems.ITEMS.registerItem("creaking_rose_golden_boots",
            properties -> new Item(properties.humanoidArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL, ArmorType.BOOTS)
                    .component(DataComponents.LORE, SET_BONUS)));

    // ---- Horse and nautilus armor ---- (diamond-level; worn by a mount it gives the mount and its rider the set bonus)
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_HORSE_ARMOR = ModItems.ITEMS.registerItem("creaking_rose_golden_horse_armor",
            properties -> new Item(properties.horseArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL)
                    .component(DataComponents.LORE, SET_BONUS)));
    public static final DeferredItem<Item> CREAKING_ROSE_GOLDEN_NAUTILUS_ARMOR = ModItems.ITEMS.registerItem("creaking_rose_golden_nautilus_armor",
            properties -> new Item(properties.nautilusArmor(ModArmorMaterials.CREAKING_ROSE_GOLD_ARMOR_MATERIAL)
                    .component(DataComponents.LORE, SET_BONUS)));

    /** Loads this class, so its items are added to ModItems.ITEMS before that is registered. */
    public static void init() {}
}
