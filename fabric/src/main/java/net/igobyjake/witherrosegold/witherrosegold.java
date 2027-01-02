package net.igobyjake.witherrosegold;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.igobyjake.witherrosegold.item.SetShieldBannerRecipe;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.igobyjake.witherrosegold.item.SetShieldItem;
import net.igobyjake.witherrosegold.effect.ModParticles;
import net.igobyjake.witherrosegold.effect.SonicCounter;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.igobyjake.witherrosegold.effect.SetBonus;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.igobyjake.witherrosegold.effect.Deflect;
import net.igobyjake.witherrosegold.item.DeepItems;
import net.igobyjake.witherrosegold.item.CreakingItems;
import net.igobyjake.witherrosegold.config.ConfigFile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.igobyjake.witherrosegold.effect.FullSetEffects;
import net.igobyjake.witherrosegold.effect.ModEffects;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.igobyjake.witherrosegold.item.ModItemGroups;
import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.igobyjake.witherrosegold.item.ModComponents;
import net.igobyjake.witherrosegold.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Wither Rose Gold Supplements (Wither, Deep and Creaking Rose Gold): a sister mod of Rose Gold Equipment (which must be installed too).
public class witherrosegold implements ModInitializer {
    public static final String MOD_ID = "witherrosegold";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final ResourceKey<LootTable> WITHER_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/wither"));
    private static final ResourceKey<LootTable> CHESTS_ANCIENT_CITY =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/ancient_city"));
    private static final ResourceKey<LootTable> ENTITIES_WARDEN =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/warden"));
    private static final ResourceKey<LootTable> CHESTS_WOODLAND_MANSION =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/woodland_mansion"));

    @Override
    public void onInitialize() {
        // Optional resource pack inside the jar: the tools with normal brown wooden handles, like Rose Gold Equipment's.
        // Off by default; players turn it on in Options -> Resource Packs. Made by tools/gen_wooden_handles.py.
        FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(mod -> ResourceLoader.registerBuiltinPack(
                Identifier.fromNamespaceAndPath(MOD_ID, "wooden_handles"), mod,
                Component.translatable("resourcepack.witherrosegold.wooden_handles"), PackActivationType.NORMAL));

        ConfigFile.load();   // settings (config/witherrosegold.json)
        ModComponents.register();
        ModItems.registerModItems();
        ModEntities.registerModEntities();
        ModEffects.registerModEffects();
        ModParticles.register();
        // Putting a banner on our shields.
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Identifier.fromNamespaceAndPath(MOD_ID, "shield_decoration"), SetShieldBannerRecipe.SERIALIZER);

        // Thorns can go on our shields (enchanting table, anvil and books).
        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, stack, context) ->
                enchantment.is(Enchantments.THORNS) && stack.getItem() instanceof SetShieldItem ? TriState.TRUE : TriState.DEFAULT);
        ModItemGroups.registerItemGroups();

        // Zap thorns (shared code in effect/FullSetEffects). Blast protection is in mixin/LivingEntityMixin,
        // because Fabric API has no event that can change the amount of damage.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!blocked) {
                FullSetEffects.afterHurt(entity, source);
                SonicCounter.afterHurt(entity, source);   // Deepsight
                EchoCharge.afterHit(entity, source, damageTaken);   // Deep Rose Sword
            }
        });
        // AFTER_DAMAGE isn't called for a hit that kills.
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            EchoCharge.afterHit(entity, source, amount);
            return true;
        });

        // Deflect: returning false cancels the hit before any damage (shared code in effect/Deflect).
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !Deflect.tryDeflect(entity, source));

        ServerTickEvents.END_SERVER_TICK.register(server -> {   // Deep Rose Bow and Sword
            EchoBowItem.tick();
            EchoCharge.tick();
        });

        // The set-bonus effects while a full set is worn (checked twice a second).
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % SetBonus.CHECK_TICKS == 0) {
                server.getPlayerList().getPlayers().forEach(SetBonus::updateAll);
            }
        });

        // Potion of Deep Vision (splash and lingering versions come from the usual gunpowder / dragon's breath).
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.addMix(Potions.AWKWARD, Items.ECHO_SHARD, ModEffects.DEEP_VISION_POTION);
            builder.addMix(ModEffects.DEEP_VISION_POTION, Items.REDSTONE, ModEffects.LONG_DEEP_VISION_POTION);
        });

        // Potion of Creaking (splash and lingering versions come from the usual gunpowder / dragon's breath).
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.addMix(Potions.AWKWARD, Items.RESIN_BRICK, ModEffects.CREAKING_POTION);
            builder.addMix(ModEffects.CREAKING_POTION, Items.REDSTONE, ModEffects.LONG_CREAKING_POTION);
        });

        // The wither also drops a smithing template. Adds a pool to its loot table as it loads instead of
        // replacing the file, so other mods' changes to the wither's drops still work.
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (key.equals(WITHER_LOOT)) {
                tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.WITHER_ROSE_SMITHING_TEMPLATE)));
            }
            if (key.equals(CHESTS_ANCIENT_CITY)) tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(DeepItems.DEEP_ROSE_SMITHING_TEMPLATE).setWeight(20)).add(EmptyLootItem.emptyItem().setWeight(80)));   // 20%
            if (key.equals(ENTITIES_WARDEN)) tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(DeepItems.DEEP_ROSE_SMITHING_TEMPLATE).setWeight(100)));   // 100%
            if (key.equals(CHESTS_WOODLAND_MANSION)) tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(CreakingItems.CREAKING_ROSE_SMITHING_TEMPLATE).setWeight(25)).add(EmptyLootItem.emptyItem().setWeight(75)));   // 25%
        });
    }
}
