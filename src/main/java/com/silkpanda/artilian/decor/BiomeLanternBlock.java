package com.silkpanda.artilian.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Standing or hanging biome-themed lantern emitting full light (level 15) and gentle particles.
 */
public class BiomeLanternBlock extends LanternBlock {
    public enum BiomeLanternVariant {
        CRYSTAL(ParticleTypes.END_ROD),
        EMBER(ParticleTypes.FLAME),
        EYE(ParticleTypes.PORTAL),
        DRAGON(ParticleTypes.HAPPY_VILLAGER);

        private final SimpleParticleType particle;

        BiomeLanternVariant(SimpleParticleType particle) {
            this.particle = particle;
        }

        public SimpleParticleType particle() {
            return this.particle;
        }
    }

    private final BiomeLanternVariant variant;

    public BiomeLanternBlock(BiomeLanternVariant variant, Properties properties) {
        super(properties);
        this.variant = variant;
    }

    public BiomeLanternVariant getVariant() {
        return this.variant;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < 0.2F) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
            double y = pos.getY() + (state.getValue(HANGING) ? 0.35 : 0.3) + random.nextDouble() * 0.25;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
            level.addParticle(this.variant.particle(), x, y, z, 0.0, 0.015, 0.0);
        }
    }
}
