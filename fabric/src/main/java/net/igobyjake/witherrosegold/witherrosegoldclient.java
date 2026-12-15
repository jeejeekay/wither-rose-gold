package net.igobyjake.witherrosegold;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.igobyjake.witherrosegold.client.CrystalArmor;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

// Client only: a thrown piezoshard is drawn as its item (like a snowball); the worn armor's crystal
// shine, shifting colour and sparkles (client/CrystalArmor, mixin/EquipmentLayerRendererMixin).
public class witherrosegoldclient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.PIEZOSHARD, ThrownItemRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(CrystalArmor::tick);
    }
}
