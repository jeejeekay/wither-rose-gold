package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

/** The three ingots as armor trims. Colours, icons and the materials themselves are files: see tools/gen_trims.py. */
public final class ModTrimMaterials {
    public static final ResourceKey<TrimMaterial> WITHER_ROSE_GOLD = key("wither_rose_gold");
    public static final ResourceKey<TrimMaterial> DEEP_ROSE_GOLD = key("deep_rose_gold");
    public static final ResourceKey<TrimMaterial> CREAKING_ROSE_GOLD = key("creaking_rose_gold");

    private ModTrimMaterials() {}

    private static ResourceKey<TrimMaterial> key(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, name));
    }
}
