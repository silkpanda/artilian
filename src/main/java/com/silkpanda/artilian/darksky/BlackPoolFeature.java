package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A black pool in flat Dead Turf, one block deep, with ground all the way around it. It only replaces Dead Turf that
 * has air above and rock below, and it is only used while the world is being made.
 */
public class BlackPoolFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SMALLEST = 4;

    public BlackPoolFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int size = 6 + random.nextInt(12);
        List<BlockPos> open = new ArrayList<>(List.of(context.origin().below()));
        Set<BlockPos> wet = new HashSet<>();
        while (!open.isEmpty() && wet.size() < size) {
            BlockPos pos = open.remove(random.nextInt(open.size()));
            if (wet.contains(pos) || pos.distManhattan(context.origin()) > 8 || !holdsWater(level, pos)) {
                continue;
            }
            wet.add(pos);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                open.add(pos.relative(side));
            }
        }
        if (wet.size() < SMALLEST) {
            return false;
        }
        BlockState pool = ArtilianBlocks.BLACK_POOL.get().defaultBlockState();
        for (BlockPos pos : wet) {
            level.setBlock(pos, pool, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static boolean holdsWater(WorldGenLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).is(ArtilianBlocks.STORM_TURF.get())
                || !level.isEmptyBlock(pos.above())
                || !level.getBlockState(pos.below()).isSolid()) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState bank = level.getBlockState(pos.relative(side));
            if (!bank.isSolid() && !bank.is(ArtilianBlocks.BLACK_POOL.get())) {
                return false;
            }
        }
        return true;
    }
}
