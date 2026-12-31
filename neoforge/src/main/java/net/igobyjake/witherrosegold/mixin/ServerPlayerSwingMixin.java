package net.igobyjake.witherrosegold.mixin;

import net.igobyjake.witherrosegold.item.RoseSlash;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every left-click a player makes reaches this on the server: the sword's petal slash. 26.3 sends a punch for a swing
 * into the air and an attack for a hit; older versions have one swing packet (their copy of this file hooks that).
 */
@Mixin(ServerGamePacketListenerImpl.class)
public class ServerPlayerSwingMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = {"handlePunch", "handleAttack"}, at = @At("RETURN"))
    private void witherrosegold$roseSlash(CallbackInfo ci) {
        RoseSlash.swing(player);
    }
}
