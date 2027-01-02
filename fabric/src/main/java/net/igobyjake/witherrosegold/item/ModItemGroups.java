package net.igobyjake.witherrosegold.item;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {
    public static final CreativeModeTab WITHER_ROSE_GOLD_GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "wither_rose_gold_group"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(ModItems.WITHER_ROSE_GOLD_INGOT))
                    .title(Component.translatable("itemgroup.witherrosegold.wither_rose_gold_group"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.WITHER_ROSE_GOLD_INGOT);
                        output.accept(ModItems.WITHER_ROSE_SMITHING_TEMPLATE);
                        output.accept(ModItems.PIEZOSHARD);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_SWORD);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_SPEAR);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_PICKAXE);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_SHOVEL);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_AXE);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_HOE);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_SHIELD);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_HELMET);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_CHESTPLATE);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_LEGGINGS);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_BOOTS);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_HORSE_ARMOR);
                        output.accept(ModItems.WITHER_ROSE_GOLDEN_NAUTILUS_ARMOR);
                        output.accept(DeepItems.DEEP_ROSE_GOLD_INGOT);
                        output.accept(DeepItems.DEEP_ROSE_SMITHING_TEMPLATE);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_SWORD);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_SPEAR);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_BOW);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_PICKAXE);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_SHOVEL);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_AXE);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_HOE);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_SHIELD);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_HELMET);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_CHESTPLATE);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_LEGGINGS);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_BOOTS);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_HORSE_ARMOR);
                        output.accept(DeepItems.DEEP_ROSE_GOLDEN_NAUTILUS_ARMOR);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLD_INGOT);
                        output.accept(CreakingItems.CREAKING_ROSE_SMITHING_TEMPLATE);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_SWORD);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_SPEAR);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_PICKAXE);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_SHOVEL);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_AXE);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_HOE);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_SHIELD);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_HELMET);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_CHESTPLATE);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_LEGGINGS);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_BOOTS);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_HORSE_ARMOR);
                        output.accept(CreakingItems.CREAKING_ROSE_GOLDEN_NAUTILUS_ARMOR);
                    }).build());

    public static void registerItemGroups() {
        witherrosegold.LOGGER.info("Registering item groups for " + witherrosegold.MOD_ID);
    }
}
