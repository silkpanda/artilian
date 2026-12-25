package com.silkpanda.artilian.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.annotation.Nullable;

/** Finds or builds the far side of a {@link RealmPortalBlock}. */
final class ReturnPortals {
    private ReturnPortals() {}

    /**
     * Returns the bottom block of the closest {@code portal} column within a square {@code radius}, at any height.
     * Chunk sections without the block in their palette are skipped, so only sections holding a portal are scanned.
     */
    @Nullable
    static BlockPos findClosest(ServerLevel level, BlockPos around, int radius, Block portal) {
        int minX = around.getX() - radius;
        int maxX = around.getX() + radius;
        int minZ = around.getZ() - radius;
        int maxZ = around.getZ() + radius;
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int chunkX = SectionPos.blockToSectionCoord(minX); chunkX <= SectionPos.blockToSectionCoord(maxX); chunkX++) {
            for (int chunkZ = SectionPos.blockToSectionCoord(minZ); chunkZ <= SectionPos.blockToSectionCoord(maxZ); chunkZ++) {
                LevelChunk chunk = level.getChunk(chunkX, chunkZ);
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(portal))) {
                        continue;
                    }
                    int baseX = SectionPos.sectionToBlockCoord(chunkX);
                    int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                    int baseZ = SectionPos.sectionToBlockCoord(chunkZ);
                    for (int index = 0; index < LevelChunkSection.SECTION_SIZE; index++) {
                        int dx = index & 15;
                        int dz = (index >> 4) & 15;
                        int dy = index >> 8;
                        cursor.set(baseX + dx, baseY + dy, baseZ + dz);
                        if (cursor.getX() < minX || cursor.getX() > maxX || cursor.getZ() < minZ || cursor.getZ() > maxZ
                                || !section.getBlockState(dx, dy, dz).is(portal)) {
                            continue;
                        }
                        double distSq = cursor.distSqr(around);
                        if (distSq < bestDistSq) {
                            bestDistSq = distSq;
                            best = cursor.immutable();
                        }
                    }
                }
            }
        }
        // Arriving at the top block of a portal would put the player's head inside the frame.
        while (best != null && level.getBlockState(best.below()).is(portal)) {
            best = best.below();
        }
        return best;
    }

    /**
     * Builds a {@code 5x5} landing pad and a {@code 4x5} portal at a safe open surface Y, so players never
     * arrive in void or solid rock. It is raised above any chest or other container in the way. Returns the portal's bottom interior block.
     */
    static BlockPos build(
            ServerLevel level,
            BlockPos targetHint,
            Direction.Axis axis,
            BlockState padState,
            BlockState frameState,
            BlockState portalState) {
        int safeY = findSafeSurfaceY(level, targetHint.getX(), targetHint.getZ());
        BlockPos origin = aboveBlockEntities(level, new BlockPos(targetHint.getX(), safeY, targetHint.getZ()));

        // 5x5 solid landing pad one block below the origin
        for (int px = -2; px <= 2; px++) {
            for (int pz = -2; pz <= 2; pz++) {
                level.setBlock(origin.offset(px, -1, pz), padState, 3);
            }
        }

        // Clear 5x5x5 air pocket above the landing pad so players never suffocate
        for (int px = -2; px <= 2; px++) {
            for (int py = 0; py <= 4; py++) {
                for (int pz = -2; pz <= 2; pz++) {
                    level.setBlock(origin.offset(px, py, pz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockPos frameStart = origin.relative(right.getOpposite(), 1);

        // Build 4-wide x 5-tall frame edges first so portal interior never collapses mid-build
        for (int w = 0; w < 4; w++) {
            for (int h = 0; h < 5; h++) {
                boolean isEdge = w == 0 || w == 3 || h == 0 || h == 4;
                if (isEdge) {
                    level.setBlock(frameStart.relative(right, w).above(h), frameState, 3);
                }
            }
        }
        // Fill 2x3 interior with flag 18 (UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE)
        for (int w = 1; w <= 2; w++) {
            for (int h = 1; h <= 3; h++) {
                level.setBlock(frameStart.relative(right, w).above(h), portalState, 18);
            }
        }

        return origin.above(1);
    }

    /** Raises {@code origin} until the pad and its air pocket replace no block entity, so no stored items are lost. */
    private static BlockPos aboveBlockEntities(ServerLevel level, BlockPos origin) {
        int maxY = level.getMaxBuildHeight() - 6;
        BlockPos candidate = origin;
        while (candidate.getY() < maxY && BlockPos.betweenClosedStream(candidate.offset(-2, -1, -2), candidate.offset(2, 4, 2))
                .anyMatch(pos -> level.getBlockState(pos).hasBlockEntity())) {
            candidate = candidate.above();
        }
        return candidate;
    }

    private static int findSafeSurfaceY(ServerLevel level, int x, int z) {
        int minSafe = level.getMinBuildHeight() + 8;
        int maxSafe = level.getMaxBuildHeight() - 16;
        // Ensure chunk is loaded before sampling heightmap
        level.getChunk(x >> 4, z >> 4);
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (surface < minSafe) {
            return Math.max(minSafe, 64);
        }
        return Math.clamp(surface, minSafe, maxSafe);
    }
}
