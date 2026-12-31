package net.igobyjake.witherrosegold.client;

import net.igobyjake.witherrosegold.effect.SetBonus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Client only: a quiet creak when you start sneaking in the full set, so you know the deflect chance
 * just went up. Only you hear it.
 */
public final class SneakCreak {
    private static boolean wasSneaking;

    private SneakCreak() {}

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        boolean sneaking = player != null && mc.level != null && player.isShiftKeyDown() && SetBonus.CREAKY.hasFullSet(player);
        if (sneaking && !wasSneaking && !mc.isPaused()) {
            mc.level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.CREAKING_FREEZE,
                    SoundSource.PLAYERS, 0.25F, 1.1F, false);
        }
        wasSneaking = sneaking;
    }
}
