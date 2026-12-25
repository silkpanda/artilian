package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.registry.ArtilianSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Rotten planks. In the Dark Sky an old house creaks now and then; a build anywhere else stays quiet. */
public class BoltwoodPlanksBlock extends Block {
    public BoltwoodPlanksBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3000) == 0 && level.dimension() == ThirdRealmDimension.THIRD_REALM_LEVEL) {
            level.playLocalSound(pos, ArtilianSounds.STORM_CREAK.get(), SoundSource.AMBIENT,
                    0.6F, 0.8F + random.nextFloat() * 0.3F, false);
        }
    }
}
