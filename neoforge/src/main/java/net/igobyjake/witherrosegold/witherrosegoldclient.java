package net.igobyjake.witherrosegold;

import net.igobyjake.witherrosegold.effect.ModParticles;
import net.igobyjake.witherrosegold.client.SupplementShieldRenderer;
import net.igobyjake.witherrosegold.client.ShieldBlastParticle;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.igobyjake.witherrosegold.client.Echolocation;
import net.igobyjake.witherrosegold.client.SneakCreak;
import net.igobyjake.witherrosegold.item.DeepItems;
import net.igobyjake.witherrosegold.item.CreakingItems;
import net.igobyjake.witherrosegold.client.CrystalArmor;
import net.igobyjake.witherrosegold.client.EchoChargeProperty;
import net.igobyjake.witherrosegold.client.EchoPing;
import net.igobyjake.witherrosegold.client.EchoPingRenderer;
import net.igobyjake.witherrosegold.client.PulloutShine;
import net.igobyjake.witherrosegold.client.PiezoshardRenderer;
import net.igobyjake.witherrosegold.client.RoseSlashRenderer;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.igobyjake.witherrosegold.item.EchoPickaxeItem;
import net.igobyjake.witherrosegold.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

// Client only: a thrown piezoshard is drawn as its item (like a snowball), and the "Config" button in
// the Mods list opens NeoForge's built-in settings screen (config/ModConfigs + lang witherrosegold.configuration.*).
@Mod(value = witherrosegold.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = witherrosegold.MOD_ID, value = Dist.CLIENT)
// The worn armor's crystal shine and shifting colour: client/CrystalArmor.
public class witherrosegoldclient {
    public witherrosegoldclient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        EchoPickaxeItem.ping = EchoPing::start;

        // Optional resource pack inside the jar: the tools with normal brown wooden handles, like Rose Gold Equipment's.
        // Off by default; players turn it on in Options -> Resource Packs. Made by tools/gen_wooden_handles.py.
        modBus.addListener(AddPackFindersEvent.class, event -> event.addPackFinders(
                Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "resourcepacks/wooden_handles"),
                PackType.CLIENT_RESOURCES, Component.translatable("resourcepack.witherrosegold.wooden_handles"),
                PackSource.BUILT_IN, false, Pack.Position.TOP));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.PIEZOSHARD.get(), PiezoshardRenderer::new);
        event.registerEntityRenderer(ModEntities.ROSE_SLASH.get(), RoseSlashRenderer::new);
        event.registerEntityRenderer(ModEntities.ECHO_PING.get(), EchoPingRenderer::new);
    }

    @SubscribeEvent
    public static void armorLook(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier _default) {
                return CrystalArmor.texture(_default);
            }

            @Override
            public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
                return CrystalArmor.tint(stack, IClientItemExtensions.super.getArmorLayerTintColor(stack, layer, layerIdx, fallbackColor));
            }
        }, ModItems.WITHER_ROSE_GOLDEN_HELMET.get(), ModItems.WITHER_ROSE_GOLDEN_CHESTPLATE.get(),
           ModItems.WITHER_ROSE_GOLDEN_LEGGINGS.get(), ModItems.WITHER_ROSE_GOLDEN_BOOTS.get(),
           DeepItems.DEEP_ROSE_GOLDEN_HELMET.get(), DeepItems.DEEP_ROSE_GOLDEN_CHESTPLATE.get(), DeepItems.DEEP_ROSE_GOLDEN_LEGGINGS.get(), DeepItems.DEEP_ROSE_GOLDEN_BOOTS.get(),
           CreakingItems.CREAKING_ROSE_GOLDEN_HELMET.get(), CreakingItems.CREAKING_ROSE_GOLDEN_CHESTPLATE.get(), CreakingItems.CREAKING_ROSE_GOLDEN_LEGGINGS.get(), CreakingItems.CREAKING_ROSE_GOLDEN_BOOTS.get());
    }

    // The tools' pull-out shine (see client/PulloutShine): the item model property and the tick that notices switches.
    @SubscribeEvent
    public static void pulloutProperty(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(PulloutShine.ID, PulloutShine.MAP_CODEC);
        event.register(EchoChargeProperty.ID, EchoChargeProperty.MAP_CODEC);   // Deep Rose Sword
    }

    // The shields: how they are drawn, and the Wither one's blast.
    @SubscribeEvent
    public static void shieldRenderer(RegisterSpecialModelRendererEvent event) {
        event.register(SupplementShieldRenderer.id("shield"), SupplementShieldRenderer.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SHIELD_BLAST.get(), ShieldBlastParticle::provider);
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        PulloutShine.tick(Minecraft.getInstance());
        Echolocation.tick(Minecraft.getInstance());   // Deepsight
        EchoPing.tick(Minecraft.getInstance());       // Deep Rose Pickaxe
        SneakCreak.tick(Minecraft.getInstance());     // Creaky
    }
}
