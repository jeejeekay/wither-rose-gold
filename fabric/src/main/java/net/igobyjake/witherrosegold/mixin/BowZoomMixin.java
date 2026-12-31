package net.igobyjake.witherrosegold.mixin;

import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client only: drawing the Deep Rose Bow zooms in like drawing a bow does (vanilla only does it for minecraft:bow). */
@Mixin(AbstractClientPlayer.class)
public class BowZoomMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void witherrosegold$bowZoom(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof EchoBowItem)) return;
        float draw = Math.min(player.getTicksUsingItem() / 20.0F, 1.0F);
        cir.setReturnValue(cir.getReturnValueF() * (1.0F - draw * draw * 0.15F * effectScale));
    }
}
