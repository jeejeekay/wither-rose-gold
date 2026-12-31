package net.igobyjake.witherrosegold.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * The wither rose golden hoe's right-click, on a flat 3x3:
 *  - on crops (or the farmland under them): harvests the ripe ones and replants them. The seed is free, so all the
 *    drops are yours. Unripe crops stay. Works for everything that grows like wheat (modded too) and nether wart.
 *  - on soil: tills the 3x3.
 * Sneaking does the normal one-block action. 1 durability per block. Vanilla-only (same file on Fabric and NeoForge).
 */
public final class RoseHoeing {
    private RoseHoeing() {}

    /** @param normal what a normal hoe does with a click */
    public static InteractionResult use(UseOnContext context, Function<UseOnContext, InteractionResult> normal) {
        Player player = context.getPlayer();
        if (player == null || player.isSecondaryUseActive()) return normal.apply(context);
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        if (isCrop(level.getBlockState(clicked))) return harvest(context, clicked);
        if (isCrop(level.getBlockState(clicked.above()))) return harvest(context, clicked.above());
        return till(context, normal);
    }

    // ---- Harvest ----

    private static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock;
    }

    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        return state.getBlock() instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
    }

    private static BlockState replanted(BlockState state) {
        return state.getBlock() instanceof CropBlock crop ? crop.getStateForAge(0) : state.setValue(NetherWartBlock.AGE, 0);
    }

    private static InteractionResult harvest(UseOnContext context, BlockPos center) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack hoe = context.getItemInHand();
        int harvested = 0;
        for (BlockPos pos : BlastMining.area(center, Direction.UP)) {
            BlockState state = level.getBlockState(pos);
            if (!isRipe(state) || !mayEdit(level, pos, player, hoe)) continue;
            harvested++;
            if (!(level instanceof ServerLevel server)) continue;
            Block.dropResources(state, level, pos, null, player, hoe);   // Fortune works
            level.setBlock(pos, replanted(state), Block.UPDATE_ALL);
            server.sendParticles(ParticleTypes.CHERRY_LEAVES, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 2, 0.3, 0.2, 0.3, 0.0);
        }
        if (harvested == 0) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            level.playSound(null, center, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            hoe.hurtAndBreak(harvested, player, context.getHand());
        }
        return InteractionResult.SUCCESS;
    }

    // ---- Till ----

    private static InteractionResult till(UseOnContext context, Function<UseOnContext, InteractionResult> normal) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack hoe = context.getItemInHand();
        BlockPos center = context.getClickedPos();
        boolean wasFarmland = level.getBlockState(center).is(Blocks.FARMLAND);   // clicking the edge of a field extends it
        if (context.getClickedFace() == Direction.DOWN) return InteractionResult.PASS;
        InteractionResult result = normal.apply(context);
        boolean tilledCenter = result.consumesAction();
        if (!tilledCenter && !wasFarmland) return result;

        int tilled = 0;
        for (BlockPos pos : BlastMining.area(center, Direction.UP)) {
            if (pos.equals(center) || hoe.isEmpty() || !level.getBlockState(pos.above()).isAir() || !mayEdit(level, pos, player, hoe)) continue;
            BlockState state = level.getBlockState(pos);
            BlockState soil = tilled(state);
            if (soil != null) {   // done here instead of by the normal action, so there's one sound and not nine
                tilled++;
                if (level.isClientSide()) continue;
                level.setBlock(pos, soil, Block.UPDATE_ALL_IMMEDIATE);
                if (state.is(Blocks.ROOTED_DIRT)) Block.popResource(level, pos.above(), new ItemStack(Items.HANGING_ROOTS));
            } else if (!state.isAir() && !state.is(Blocks.FARMLAND)) {   // other mods' soil: whatever a normal hoe does with it
                normal.apply(new UseOnContext(player, context.getHand(), new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false)));
            }
        }
        if (tilled == 0) return result;
        if (!tilledCenter) level.playSound(player, center, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!level.isClientSide()) hoe.hurtAndBreak(tilled, player, context.getHand());
        return tilledCenter ? result : InteractionResult.SUCCESS;
    }

    private static BlockState tilled(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.DIRT_PATH)) return Blocks.FARMLAND.defaultBlockState();
        if (state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)) return Blocks.DIRT.defaultBlockState();
        return null;
    }

    private static boolean mayEdit(Level level, BlockPos pos, Player player, ItemStack hoe) {
        return level.mayInteract(player, pos) && player.mayUseItemAt(pos, Direction.UP, hoe);
    }
}
