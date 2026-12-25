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

import javax.annotation.Nullable;

/**
 * Bidirectional twilight portal linking the Overworld and {@code artilian:eye_realm}.
 */
public class GazingPortalBlock extends RealmPortalBlock {
    public GazingPortalBlock(Properties properties) {
        super(properties, EyeRealmDimension.EYE_REALM_LEVEL, ArtilianTags.Blocks.GAZING_PORTAL_FRAME);
    }

    public static boolean trySpawnPortal(LevelAccessor level, BlockPos pos) {
        return ArtilianBlocks.GAZING_PORTAL.get().fillFrame(level, pos);
    }

    @Nullable
    public static BlockPos findClosestPortal(ServerLevel level, BlockPos around, int radius) {
        return ReturnPortals.findClosest(level, around, radius, ArtilianBlocks.GAZING_PORTAL.get());
    }

    /** Builds a Starlight Slate landing pad and Gazing Portal at a safe surface Y near {@code targetHint}. */
    public static BlockPos createReturnPortalWithPlatform(ServerLevel level, BlockPos targetHint, Direction.Axis axis) {
        return ReturnPortals.build(
                level,
                targetHint,
                axis,
                ArtilianBlocks.STARLIGHT_SLATE.get().defaultBlockState(),
                ArtilianBlocks.STARLIGHT_SLATE.get().defaultBlockState(),
                ArtilianBlocks.GAZING_PORTAL.get().defaultBlockState().setValue(AXIS, axis));
    }

    @Override
    protected BlockPos buildReturnPortal(ServerLevel level, BlockPos hint, Direction.Axis axis) {
        return createReturnPortalWithPlatform(level, hint, axis);
    }

    @Override
    protected void addPortalParticle(Level level, RandomSource random, int index, double x, double y, double z) {
        addParticle(level, random, ParticleTypes.PORTAL, x, y, z, 0.3);
    }
}
