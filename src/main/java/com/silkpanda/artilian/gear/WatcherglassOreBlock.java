package com.silkpanda.artilian.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Gaze Stone full of eyes. They shut while somebody looks straight at them, so the vein passes for plain stone,
 * and open again once nobody does. Anyone wearing two pieces of Watcherglass armor can stare at them all day.
 */
public final class WatcherglassOreBlock extends DropExperienceBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final double SIGHT_RANGE = 24.0;
    public static final int VEIN_REACH = 2;
    private static final int SHUT_TICKS = 40;

    public WatcherglassOreBlock(IntProvider xp, Properties properties) {
        super(xp, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    /** Shuts every open eye within two blocks of the spot {@code player} is looking at. Returns how many shut. */
    public static int shutWhatIsLookedAt(ServerLevel level, Player player) {
        if (!hidesFrom(player)) {
            return 0;
        }
        BlockPos seen = lookedAtBlock(player);
        if (seen == null) {
            return 0;
        }
        int shut = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                seen.offset(-VEIN_REACH, -VEIN_REACH, -VEIN_REACH), seen.offset(VEIN_REACH, VEIN_REACH, VEIN_REACH))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof WatcherglassOreBlock ore && state.getValue(OPEN)) {
                level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_CLIENTS);
                level.scheduleTick(pos.immutable(), ore, SHUT_TICKS + level.random.nextInt(SHUT_TICKS));
                shut++;
            }
        }
        if (shut > 0) {
            level.playSound(null, seen, SoundEvents.AMETHYST_BLOCK_STEP, SoundSource.BLOCKS, 0.35F, 0.6F);
        }
        return shut;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN)) {
            return;
        }
        for (Player player : level.players()) {
            if (hidesFrom(player) && player.distanceToSqr(Vec3.atCenterOf(pos)) <= (SIGHT_RANGE + 4) * (SIGHT_RANGE + 4)) {
                BlockPos seen = lookedAtBlock(player);
                if (seen != null && Math.max(Math.abs(seen.getX() - pos.getX()),
                        Math.max(Math.abs(seen.getY() - pos.getY()), Math.abs(seen.getZ() - pos.getZ()))) <= VEIN_REACH) {
                    level.scheduleTick(pos, this, SHUT_TICKS);
                    return;
                }
            }
        }
        level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_CLIENTS);
    }

    private static boolean hidesFrom(Player player) {
        return player.isAlive() && !player.isSpectator() && !ArtilianArmorItem.hasTwoPieceSet(player, WatcherglassAbilities.SET);
    }

    private static BlockPos lookedAtBlock(Player player) {
        HitResult hit = player.pick(SIGHT_RANGE, 1.0F, false);
        return hit.getType() == HitResult.Type.BLOCK ? ((BlockHitResult) hit).getBlockPos() : null;
    }
}
