package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A Dark Sky plant. It also grows on bare Thunderstone and out of a black pool. */
public class DarkSkyPlantBlock extends FlowerBlock {
    public DarkSkyPlantBlock(Holder<MobEffect> effect, float seconds, Properties properties) {
        super(effect, seconds, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || state.is(ArtilianBlocks.THUNDERSTONE.get())
                || state.is(ArtilianBlocks.BLACK_POOL.get());
    }
}
