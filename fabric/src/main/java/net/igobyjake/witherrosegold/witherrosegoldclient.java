package net.igobyjake.witherrosegold;

import net.igobyjake.witherrosegold.client.Echolocation;
import net.igobyjake.witherrosegold.client.SneakCreak;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.igobyjake.witherrosegold.client.PulloutShine;
import net.igobyjake.witherrosegold.client.RoseSlashRenderer;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

// Client only: a thrown piezoshard is drawn as its item (like a snowball). The worn armor's crystal shine and
// shifting colour are client/CrystalArmor, applied by mixin/EquipmentLayerRendererMixin.
public class witherrosegoldclient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.PIEZOSHARD, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.ROSE_SLASH, RoseSlashRenderer::new);
        // The tools' pull-out shine (see client/PulloutShine).
        RangeSelectItemModelProperties.ID_MAPPER.put(PulloutShine.ID, PulloutShine.MAP_CODEC);
        ClientTickEvents.END_CLIENT_TICK.register(PulloutShine::tick);
        ClientTickEvents.END_CLIENT_TICK.register(Echolocation::tick);   // Deepsight
        ClientTickEvents.END_CLIENT_TICK.register(SneakCreak::tick);     // Creaky
    }
}
