package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Bidirectional jungle portal linking the Overworld (or Nether) and {@code artilian:dragon_jungle}.
 *
 * <p>Created when a player throws any {@code artilian:boss_drops} item into a lit Nether Portal.
 */
public class PrimalPortalBlock extends RealmPortalBlock {
    private static final int MAX_TRANSFORM_BLOCKS = 512;

    public PrimalPortalBlock(Properties properties) {
        super(properties, DragonJungleDimension.DRAGON_JUNGLE_LEVEL, ArtilianTags.Blocks.PRIMAL_PORTAL_FRAME);
    }

    public static boolean trySpawnPortal(LevelAccessor level, BlockPos pos) {
        return ArtilianBlocks.PRIMAL_PORTAL.get().fillFrame(level, pos);
    }

    /**
     * Converts a connected lit {@link Blocks#NETHER_PORTAL} interior into {@link ArtilianBlocks#PRIMAL_PORTAL},
     * preserving each block's horizontal axis and emitting primal emerald/ember feedback.
     */
    public static int transformNetherPortal(ServerLevel level, BlockPos startPos) {
        if (!level.getBlockState(startPos).is(Blocks.NETHER_PORTAL)) {
            return 0;
        }

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(startPos.immutable());
        visited.add(startPos.immutable());

        int transformed = 0;
        while (!queue.isEmpty() && transformed < MAX_TRANSFORM_BLOCKS) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!currentState.is(Blocks.NETHER_PORTAL)) {
                continue;
            }

            Direction.Axis axis = currentState.getOptionalValue(NetherPortalBlock.AXIS).orElse(Direction.Axis.X);
            level.setBlock(current, ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState().setValue(AXIS, axis), 18);
            transformed++;

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (visited.add(neighbor) && level.getBlockState(neighbor).is(Blocks.NETHER_PORTAL)) {
                    queue.add(neighbor);
                }
            }
        }

        if (transformed > 0) {
            level.playSound(null, startPos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.BLOCKS, 0.55F, 1.15F);
            level.playSound(null, startPos, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.7F, 1.25F);
            level.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    startPos.getX() + 0.5, startPos.getY() + 0.5, startPos.getZ() + 0.5,
                    18, 0.6, 0.8, 0.6, 0.05);
            level.sendParticles(
                    ParticleTypes.FLAME,
                    startPos.getX() + 0.5, startPos.getY() + 0.5, startPos.getZ() + 0.5,
                    14, 0.5, 0.7, 0.5, 0.04);
        }
        return transformed;
    }

    @Nullable
    public static BlockPos findClosestPortal(ServerLevel level, BlockPos around, int radius) {
        return ReturnPortals.findClosest(level, around, radius, ArtilianBlocks.PRIMAL_PORTAL.get());
    }

    /** Builds a mossy landing pad and Obsidian Primal Portal at a safe surface Y near {@code targetHint}. */
    public static BlockPos createReturnPortalWithPlatform(ServerLevel level, BlockPos targetHint, Direction.Axis axis) {
        return ReturnPortals.build(
                level,
                targetHint,
                axis,
                Blocks.MOSS_BLOCK.defaultBlockState(),
                Blocks.OBSIDIAN.defaultBlockState(),
                ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState().setValue(AXIS, axis));
    }

    @Override
    protected BlockPos buildReturnPortal(ServerLevel level, BlockPos hint, Direction.Axis axis) {
        return createReturnPortalWithPlatform(level, hint, axis);
    }

    @Override
    protected void addPortalParticle(Level level, RandomSource random, int index, double x, double y, double z) {
        level.addParticle(
                index == 0 ? ParticleTypes.FLAME : ParticleTypes.HAPPY_VILLAGER, x, y, z,
                (random.nextDouble() - 0.5) * 0.15,
                random.nextDouble() * 0.12,
                (random.nextDouble() - 0.5) * 0.15);
    }
}
