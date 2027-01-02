package net.igobyjake.witherrosegold;

import net.igobyjake.witherrosegold.effect.ModParticles;
import net.igobyjake.witherrosegold.client.SupplementShieldRenderer;
import net.igobyjake.witherrosegold.client.ShieldBlastParticle;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.igobyjake.witherrosegold.client.Echolocation;
import net.igobyjake.witherrosegold.client.SneakCreak;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.igobyjake.witherrosegold.client.EchoChargeProperty;
import net.igobyjake.witherrosegold.client.EchoPing;
import net.igobyjake.witherrosegold.client.EchoPingRenderer;
import net.igobyjake.witherrosegold.client.PulloutShine;
import net.igobyjake.witherrosegold.client.PiezoshardRenderer;
import net.igobyjake.witherrosegold.client.RoseSlashRenderer;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.igobyjake.witherrosegold.item.EchoPickaxeItem;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

// Client only: a thrown piezoshard is drawn as its item (like a snowball). The worn armor's crystal shine and
// shifting colour are client/CrystalArmor, applied by mixin/EquipmentLayerRendererMixin.
public class witherrosegoldclient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        renderer(ModEntities.PIEZOSHARD, PiezoshardRenderer::new);
        renderer(ModEntities.ROSE_SLASH, RoseSlashRenderer::new);
        renderer(ModEntities.ECHO_PING, EchoPingRenderer::new);
        ParticleProviderRegistry.getInstance().register(ModParticles.SHIELD_BLAST, ShieldBlastParticle::provider);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, SupplementShieldRenderer.id("shield"), SupplementShieldRenderer.Unbaked.MAP_CODEC);
        // The tools' pull-out shine (see client/PulloutShine).
        Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, PulloutShine.ID, PulloutShine.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, EchoChargeProperty.ID, EchoChargeProperty.MAP_CODEC);   // Deep Rose Sword
        ClientTickEvents.END_CLIENT_TICK.register(PulloutShine::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Echolocation::tick);   // Deepsight
        EchoPickaxeItem.ping = EchoPing::start;
        ClientTickEvents.END_CLIENT_TICK.register(EchoPing::tick);       // Deep Rose Pickaxe
        ClientTickEvents.END_CLIENT_TICK.register(SneakCreak::tick);     // Creaky
    }

    /** Since 26.4 a renderer is registered under the id of its entity type. */
    private static <T extends Entity> void renderer(EntityType<T> type, EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
    }
}
