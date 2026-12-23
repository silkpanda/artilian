package com.silkpanda.artilian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;

/** Cozy cushioned bed where a player's tamed pet can rest, hold position, and gently heal. */
public class PetBedBlock extends PetRestBlock {
    public static final MapCodec<PetBedBlock> CODEC = simpleCodec(PetBedBlock::new);

    public PetBedBlock(Properties properties) {
        super(properties, Block.box(1, 0, 1, 15, 5, 15));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
