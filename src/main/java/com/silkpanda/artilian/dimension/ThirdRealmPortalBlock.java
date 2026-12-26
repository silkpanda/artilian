package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/**
 * Bidirectional portal linking the Overworld and {@code artilian:third_realm}.
 *
 * <p>Framed with Gaze Stone and Primal Basalt in any mix, and lit by a {@link TwinStarCoreItem}.
 */
public class ThirdRealmPortalBlock extends RealmPortalBlock {
    public ThirdRealmPortalBlock(Properties properties) {
        super(properties, ThirdRealmDimension.THIRD_REALM_LEVEL, ArtilianTags.Blocks.THIRD_REALM_PORTAL_FRAME);
    }

    public static boolean trySpawnPortal(LevelAccessor level, BlockPos pos) {
        return ArtilianBlocks.THIRD_REALM_PORTAL.get().fillFrame(level, pos);
    }

    /** Builds a Primal Basalt landing pad and Gaze Stone portal at a safe surface Y near {@code targetHint}. */
    public static BlockPos createReturnPortalWithPlatform(ServerLevel level, BlockPos targetHint, Direction.Axis axis) {
        return ReturnPortals.build(
                level,
                targetHint,
                axis,
                ArtilianBlocks.PRIMAL_BASALT.get().defaultBlockState(),
                ArtilianBlocks.GAZE_STONE.get().defaultBlockState(),
                ArtilianBlocks.THIRD_REALM_PORTAL.get().defaultBlockState().setValue(AXIS, axis));
    }

    @Override
    protected BlockPos buildReturnPortal(ServerLevel level, BlockPos hint, Direction.Axis axis) {
        return createReturnPortalWithPlatform(level, hint, axis);
    }

    @Override
    protected void addPortalParticle(Level level, RandomSource random, int index, double x, double y, double z) {
        addParticle(level, random, index == 0 ? ParticleTypes.END_ROD : ParticleTypes.ENCHANT, x, y, z, 0.1);
    }
}
