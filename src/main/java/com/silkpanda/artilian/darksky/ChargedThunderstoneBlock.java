package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.registry.ArtilianParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Thunderstone with lightning caught inside. It gives light and spits a spark now and then. */
public class ChargedThunderstoneBlock extends Block {
    public ChargedThunderstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction side = Direction.getRandom(random);
        if (random.nextInt(6) != 0 || level.getBlockState(pos.relative(side)).isSolidRender(level, pos.relative(side))) {
            return;
        }
        double x = pos.getX() + 0.5 + side.getStepX() * 0.55 + (side.getStepX() == 0 ? random.nextDouble() - 0.5 : 0);
        double y = pos.getY() + 0.5 + side.getStepY() * 0.55 + (side.getStepY() == 0 ? random.nextDouble() - 0.5 : 0);
        double z = pos.getZ() + 0.5 + side.getStepZ() * 0.55 + (side.getStepZ() == 0 ? random.nextDouble() - 0.5 : 0);
        level.addParticle(ArtilianParticles.CHARGE_SPARK.get(), x, y, z, 0.0, 0.0, 0.0);
    }
}
