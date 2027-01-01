package net.igobyjake.witherrosegold.entity;

import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    private static final ResourceKey<EntityType<?>> PIEZOSHARD_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "piezoshard"));

    // Same size/tracking as a snowball.
    public static final EntityType<PiezoshardEntity> PIEZOSHARD = Registry.register(BuiltInRegistries.ENTITY_TYPE, PIEZOSHARD_KEY,
            EntityType.Builder.<PiezoshardEntity>of(PiezoshardEntity::new, MobCategory.MISC)
                    .noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(PIEZOSHARD_KEY));

    private static final ResourceKey<EntityType<?>> ROSE_SLASH_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "rose_slash"));

    // The sword's petal slash. Client and server both fly it, so position updates would only make it stutter.
    public static final EntityType<RoseSlashEntity> ROSE_SLASH = Registry.register(BuiltInRegistries.ENTITY_TYPE, ROSE_SLASH_KEY,
            EntityType.Builder.<RoseSlashEntity>of(RoseSlashEntity::new, MobCategory.MISC)
                    .noLootTable().noSave().noSummon().fireImmune().sized(0.6F, 0.4F).clientTrackingRange(4).updateInterval(40).build(ROSE_SLASH_KEY));

    private static final ResourceKey<EntityType<?>> ECHO_PING_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "echo_ping"));

    // Carries the Deep Rose Pickaxe's ping, only in the game of whoever sent it (client/EchoPing).
    public static final EntityType<EchoPingEntity> ECHO_PING = Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_PING_KEY,
            EntityType.Builder.<EchoPingEntity>of(EchoPingEntity::new, MobCategory.MISC).noLootTable().noSave().noSummon().sized(0.5F, 0.5F).build(ECHO_PING_KEY));

    private static final ResourceKey<EntityType<?>> ECHO_RINGS_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "echo_rings"));

    // The rings of the Deep Rose Sword and Bow. Only something to look at.
    public static final EntityType<EchoRingsEntity> ECHO_RINGS = Registry.register(BuiltInRegistries.ENTITY_TYPE, ECHO_RINGS_KEY,
            EntityType.Builder.<EchoRingsEntity>of(EchoRingsEntity::new, MobCategory.MISC)
                    .noLootTable().noSave().noSummon().fireImmune().sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(40).build(ECHO_RINGS_KEY));

    public static void registerModEntities() {
        witherrosegold.LOGGER.info("Registering entities for " + witherrosegold.MOD_ID);
    }
}
