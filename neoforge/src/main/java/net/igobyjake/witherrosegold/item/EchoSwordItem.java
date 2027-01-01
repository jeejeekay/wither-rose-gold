package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Deep Rose Sword: right-click lets out the echo it has stored, however little (effect/EchoCharge). With a shield in the
 * other hand only a full one, so you can still block; sneak to let out less.
 */
public class EchoSwordItem extends Item {
    public EchoSwordItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack sword = player.getItemInHand(hand);
        float charge = EchoCharge.get(sword);
        if (hand != InteractionHand.MAIN_HAND || charge <= 0.0F) return InteractionResult.PASS;
        if (charge < EchoCharge.FULL && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            EchoCharge.release(server, player, sword);
            sword.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
