package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * A bare dead tree: a trunk that splits into thin, grasping branches with rags hanging off them, and sometimes a face
 * in the bark. The same shape as {@code dead_tree} in {@code tools/art/dark_sky_scenes.py}.
 *
 * <p>It only ever fills air, so a sapling next to a build or a chest cannot damage it.
 */
public class BoltwoodTreeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int[][] BRANCHES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}};

    public BoltwoodTreeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        int tall = 6 + random.nextInt(3);
        if (!level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        for (int i = 0; i < tall; i++) {
            if (!level.isEmptyBlock(base.above(i))) {
                return false;
            }
        }

        BlockState log = ArtilianBlocks.BOLTWOOD_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        int faceAt = random.nextInt(3) == 0 ? 2 : -1;
        for (int i = 0; i < tall; i++) {
            BlockState wood = i == faceAt ? ArtilianBlocks.BOLTWOOD_LOG_FACE.get().defaultBlockState() : log;
            level.setBlock(base.above(i), wood, Block.UPDATE_ALL);
        }

        List<BlockPos> twigs = new ArrayList<>();
        for (int n = 0; n < BRANCHES.length; n++) {
            int dx = BRANCHES[n][0];
            int dz = BRANCHES[n][1];
            boolean diagonal = dx != 0 && dz != 0;
            BlockPos tip = base.above(tall - 1 - n % 3);
            int length = 3 + random.nextInt(3);
            for (int i = 0; i < length; i++) {
                tip = tip.offset(!diagonal || i % 2 == 0 ? dx : 0, 0, !diagonal || i % 2 == 1 ? dz : 0);
                if (!twig(level, tip, twigs)) {
                    break;
                }
                if (i > 0 && random.nextFloat() < 0.75F) {
                    if (!twig(level, tip.above(), twigs)) {
                        break;
                    }
                    tip = tip.above();
                }
                if (i > 1 && random.nextFloat() < 0.3F && level.isEmptyBlock(tip.below())) {
                    level.setBlock(tip.below(), ArtilianBlocks.BOLTWOOD_RAGS.get().defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        for (int i = 0; i < 2 && twig(level, base.above(tall + i), twigs); i++) {
            continue;
        }
        for (BlockPos pos : twigs) {
            BlockState joined = Block.updateFromNeighbourShapes(level.getBlockState(pos), level, pos);
            level.setBlock(pos, joined, Block.UPDATE_ALL);
        }
        return true;
    }

    /** Puts one branch piece in an empty spot. False when something is in the way. */
    private static boolean twig(WorldGenLevel level, BlockPos pos, List<BlockPos> twigs) {
        if (twigs.contains(pos)) {
            return true;
        }
        if (level.isOutsideBuildHeight(pos) || !level.isEmptyBlock(pos)) {
            return false;
        }
        level.setBlock(pos, ArtilianBlocks.BOLTWOOD_FENCE.get().defaultBlockState(), Block.UPDATE_ALL);
        twigs.add(pos.immutable());
        return true;
    }
}
