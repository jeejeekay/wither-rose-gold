package net.igobyjake.witherrosegold.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.function.Consumer;

/**
 * Deep Rose Pickaxe: right-click sends out a ping that shows the ores around you through the rock (client/EchoPing; only
 * you see it, the server only keeps the cooldown). With a block in the other hand (torches) and a block in front of you
 * that one is placed instead; sneak to ping anyway.
 */
public class EchoPickaxeItem extends Item {
    public static final int COOLDOWN_TICKS = 160;
    /** Set by the client. */
    public static Consumer<Player> ping = player -> {};

    public EchoPickaxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!player.isSecondaryUseActive() && player.getOffhandItem().getItem() instanceof BlockItem
                && player.pick(player.blockInteractionRange(), 1.0F, false).getType() == HitResult.Type.BLOCK) return InteractionResult.PASS;
        ItemStack pickaxe = player.getItemInHand(hand);
        if (level.isClientSide()) ping.accept(player);
        player.getCooldowns().addCooldown(pickaxe, COOLDOWN_TICKS);
        return InteractionResult.SUCCESS;
    }
}
