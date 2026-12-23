package com.silkpanda.artilian.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;

/** Elevated crossbar perch where flying or agile tamed pets can rest, hold position, and heal. */
public class PetPerchBlock extends PetRestBlock {
    public static final MapCodec<PetPerchBlock> CODEC = simpleCodec(PetPerchBlock::new);

    public PetPerchBlock(Properties properties) {
        super(properties, Block.box(3, 0, 3, 13, 14, 13));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
}
