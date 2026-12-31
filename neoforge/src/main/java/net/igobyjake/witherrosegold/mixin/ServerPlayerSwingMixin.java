package net.igobyjake.witherrosegold.mixin;

import net.igobyjake.witherrosegold.item.RoseSlash;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every swing a player makes (into the air too) reaches this on the server: the sword's petal slash. */
@Mixin(ServerPlayer.class)
public class ServerPlayerSwingMixin {
    @Inject(method = "swingAndResetAttackStrength", at = @At("TAIL"))
    private void witherrosegold$roseSlash(InteractionHand hand, SwingAnimation animation, boolean flag, CallbackInfo ci) {
        if (hand == InteractionHand.MAIN_HAND) RoseSlash.swing((ServerPlayer) (Object) this);
    }
}
