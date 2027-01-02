package net.igobyjake.witherrosegold.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;

// Vanilla-only (same file on Fabric and NeoForge).
public class ModTags {
    private static final String MOD_ID = "witherrosegold";

    public static class Items {
        /** What repairs Deep Rose Gold gear in an anvil. */
        public static final TagKey<Item> DEEP_ROSE_GOLD_REPAIRABLE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "deep_rose_gold_repairable"));
        /** Deep Rose Gold armor: all four pieces turn on the set bonus. */
        public static final TagKey<Item> DEEP_ROSE_GOLD_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "deep_rose_gold_armor"));
        /** Deep Rose Gold horse and nautilus armor. */
        public static final TagKey<Item> DEEP_ROSE_GOLD_MOUNT_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "deep_rose_gold_mount_armor"));
        /** What repairs Creaking Rose Gold gear in an anvil. */
        public static final TagKey<Item> CREAKING_ROSE_GOLD_REPAIRABLE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "creaking_rose_gold_repairable"));
        /** Creaking Rose Gold armor: all four pieces turn on the set bonus. */
        public static final TagKey<Item> CREAKING_ROSE_GOLD_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "creaking_rose_gold_armor"));
        /** Creaking Rose Gold horse and nautilus armor. */
        public static final TagKey<Item> CREAKING_ROSE_GOLD_MOUNT_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("witherrosegold", "creaking_rose_gold_mount_armor"));
        /** What repairs wither rose gold gear in an anvil (piezoshards). */
        public static final TagKey<Item> WITHER_ROSE_GOLD_REPAIRABLE = TagKey.create(Registries.ITEM, id("wither_rose_gold_repairable"));
        /** The four armor pieces; wearing all of them turns on the full-set effects. */
        public static final TagKey<Item> WITHER_ROSE_GOLD_ARMOR = TagKey.create(Registries.ITEM, id("wither_rose_gold_armor"));
        /** Horse and nautilus armor: one piece gives the mount, and whoever rides it, the set bonus. */
        public static final TagKey<Item> WITHER_ROSE_GOLD_MOUNT_ARMOR = TagKey.create(Registries.ITEM, id("wither_rose_gold_mount_armor"));
    }

    public static class DamageTypes {
        /** Fire + explosions: what the smithing template can't be destroyed by. */
        public static final TagKey<DamageType> WITHER_ROSE_PROOF = TagKey.create(Registries.DAMAGE_TYPE, id("wither_rose_proof"));
        /** What gets past the Deep Rose Shield: all that gets past a normal one (#minecraft:bypasses_shield, spelled out), except the sonic boom. */
        public static final TagKey<DamageType> BYPASSES_DEEP_SHIELD = TagKey.create(Registries.DAMAGE_TYPE, id("bypasses_deep_shield"));
        /** data/witherrosegold/damage_type/zap.json - the full set's thorns-style shock. */
        public static final ResourceKey<DamageType> ZAP = ResourceKey.create(Registries.DAMAGE_TYPE, id("zap"));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
