package net.igobyjake.witherrosegold.entity;

import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(witherrosegold.MOD_ID);

    // Same size/tracking as a snowball.
    public static final DeferredHolder<EntityType<?>, EntityType<PiezoshardEntity>> PIEZOSHARD = ENTITY_TYPES.registerEntityType(
            "piezoshard", PiezoshardEntity::new, MobCategory.MISC,
            builder -> builder.noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

    // The sword's petal slash. Client and server both fly it, so position updates would only make it stutter.
    public static final DeferredHolder<EntityType<?>, EntityType<RoseSlashEntity>> ROSE_SLASH = ENTITY_TYPES.registerEntityType(
            "rose_slash", RoseSlashEntity::new, MobCategory.MISC,
            builder -> builder.noLootTable().noSave().noSummon().fireImmune().sized(0.6F, 0.4F).clientTrackingRange(4).updateInterval(40));

    // Carries the Deep Rose Pickaxe's ping, only in the game of whoever sent it (client/EchoPing).
    public static final DeferredHolder<EntityType<?>, EntityType<EchoPingEntity>> ECHO_PING = ENTITY_TYPES.registerEntityType(
            "echo_ping", EchoPingEntity::new, MobCategory.MISC, builder -> builder.noLootTable().noSave().noSummon().sized(0.5F, 0.5F));

    // The rings of the Deep Rose Sword and Bow. Only something to look at.
    public static final DeferredHolder<EntityType<?>, EntityType<EchoRingsEntity>> ECHO_RINGS = ENTITY_TYPES.registerEntityType(
            "echo_rings", EchoRingsEntity::new, MobCategory.MISC,
            builder -> builder.noLootTable().noSave().noSummon().fireImmune().sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(40));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
