package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.registry.ArtilianSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A dead log with a face in the bark. Stand near one long enough and something whispers. */
public class ScreamingLogBlock extends RotatedPillarBlock {
    public ScreamingLogBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(50) == 0) {
            level.playLocalSound(pos, ArtilianSounds.STORM_WHISPER.get(), SoundSource.AMBIENT,
                    0.35F, 0.85F + random.nextFloat() * 0.3F, false);
        }
    }
}
