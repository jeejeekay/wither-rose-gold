package net.igobyjake.witherrosegold;

import net.igobyjake.witherrosegold.effect.ModParticles;
import net.igobyjake.witherrosegold.client.SupplementShieldRenderer;
import net.igobyjake.witherrosegold.client.ShieldBlastParticle;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.igobyjake.witherrosegold.client.Echolocation;
import net.igobyjake.witherrosegold.client.SneakCreak;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.igobyjake.witherrosegold.client.EchoChargeProperty;
import net.igobyjake.witherrosegold.client.EchoPing;
import net.igobyjake.witherrosegold.client.EchoPingRenderer;
import net.igobyjake.witherrosegold.client.PulloutShine;
import net.igobyjake.witherrosegold.client.PiezoshardRenderer;
import net.igobyjake.witherrosegold.client.RoseSlashRenderer;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.igobyjake.witherrosegold.item.EchoPickaxeItem;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;

// Client only: a thrown piezoshard is drawn as its item (like a snowball). The worn armor's crystal shine and
// shifting colour are client/CrystalArmor, applied by mixin/EquipmentLayerRendererMixin.
public class witherrosegoldclient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.PIEZOSHARD, PiezoshardRenderer::new);
        EntityRendererRegistry.register(ModEntities.ROSE_SLASH, RoseSlashRenderer::new);
        EntityRendererRegistry.register(ModEntities.ECHO_PING, EchoPingRenderer::new);
        ParticleProviderRegistry.getInstance().register(ModParticles.SHIELD_BLAST, ShieldBlastParticle::provider);
        SpecialModelRenderers.ID_MAPPER.put(SupplementShieldRenderer.id("shield"), SupplementShieldRenderer.Unbaked.MAP_CODEC);
        // The tools' pull-out shine (see client/PulloutShine).
        RangeSelectItemModelProperties.ID_MAPPER.put(PulloutShine.ID, PulloutShine.MAP_CODEC);
        RangeSelectItemModelProperties.ID_MAPPER.put(EchoChargeProperty.ID, EchoChargeProperty.MAP_CODEC);   // Deep Rose Sword
        ClientTickEvents.END_CLIENT_TICK.register(PulloutShine::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Echolocation::tick);   // Deepsight
        EchoPickaxeItem.ping = EchoPing::start;
        ClientTickEvents.END_CLIENT_TICK.register(EchoPing::tick);       // Deep Rose Pickaxe
        ClientTickEvents.END_CLIENT_TICK.register(SneakCreak::tick);     // Creaky
    }
}
