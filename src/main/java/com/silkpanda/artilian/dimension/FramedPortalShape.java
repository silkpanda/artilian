package com.silkpanda.artilian.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.stream.Stream;

/** Validates rectangular portal frames built from a frame block tag and filled with one portal block. */
public class FramedPortalShape {
    private static final int MIN_WIDTH = 2;
    private static final int MAX_WIDTH = 21;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_HEIGHT = 21;

    private final LevelAccessor level;
    private final Direction.Axis axis;
    private final TagKey<Block> frameTag;
    private final Block portalBlock;
    private final Direction rightDir;
    private int numPortalBlocks;
    @Nullable
    private BlockPos bottomLeft;
    private int height;
    private final int width;

    public static Optional<FramedPortalShape> findEmptyPortalShape(
            LevelAccessor level, BlockPos pos, Direction.Axis axis, TagKey<Block> frameTag, Block portalBlock) {
        Direction.Axis otherAxis = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        return Stream.of(axis, otherAxis)
                .map(candidate -> new FramedPortalShape(level, pos, candidate, frameTag, portalBlock))
                .filter(shape -> shape.isValid() && shape.numPortalBlocks == 0)
                .findFirst();
    }

    public FramedPortalShape(
            LevelAccessor level, BlockPos pos, Direction.Axis axis, TagKey<Block> frameTag, Block portalBlock) {
        this.level = level;
        this.axis = axis;
        this.frameTag = frameTag;
        this.portalBlock = portalBlock;
        this.rightDir = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
        this.bottomLeft = this.calculateBottomLeft(pos);
        if (this.bottomLeft == null) {
            this.bottomLeft = pos;
            this.width = 1;
            this.height = 1;
        } else {
            this.width = this.calculateWidth();
            if (this.width > 0) {
                this.height = this.calculateHeight();
            }
        }
    }

    @Nullable
    private BlockPos calculateBottomLeft(BlockPos pos) {
        int minY = Math.max(this.level.getMinBuildHeight(), pos.getY() - MAX_HEIGHT);
        BlockPos cursor = pos;
        while (cursor.getY() > minY && isEmpty(this.level.getBlockState(cursor.below()))) {
            cursor = cursor.below();
        }
        Direction leftDir = this.rightDir.getOpposite();
        int distToLeftEdge = this.getDistanceUntilEdgeAboveFrame(cursor, leftDir) - 1;
        return distToLeftEdge < 0 ? null : cursor.relative(leftDir, distToLeftEdge);
    }

    private int calculateWidth() {
        int dist = this.getDistanceUntilEdgeAboveFrame(this.bottomLeft, this.rightDir);
        return dist >= MIN_WIDTH && dist <= MAX_WIDTH ? dist : 0;
    }

    private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction dir) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= MAX_WIDTH; i++) {
            cursor.set(pos).move(dir, i);
            BlockState state = this.level.getBlockState(cursor);
            if (!isEmpty(state)) {
                if (state.is(this.frameTag)) {
                    return i;
                }
                break;
            }
            BlockState below = this.level.getBlockState(cursor.move(Direction.DOWN));
            if (!below.is(this.frameTag)) {
                break;
            }
        }
        return 0;
    }

    private int calculateHeight() {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int h = this.getDistanceUntilTop(cursor);
        return h >= MIN_HEIGHT && h <= MAX_HEIGHT && this.hasTopFrame(cursor, h) ? h : 0;
    }

    private boolean hasTopFrame(BlockPos.MutableBlockPos cursor, int height) {
        for (int i = 0; i < this.width; i++) {
            cursor.set(this.bottomLeft).move(Direction.UP, height).move(this.rightDir, i);
            if (!this.level.getBlockState(cursor).is(this.frameTag)) {
                return false;
            }
        }
        return true;
    }

    private int getDistanceUntilTop(BlockPos.MutableBlockPos cursor) {
        for (int y = 0; y < MAX_HEIGHT; y++) {
            cursor.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, -1);
            if (!this.level.getBlockState(cursor).is(this.frameTag)) {
                return y;
            }
            cursor.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, this.width);
            if (!this.level.getBlockState(cursor).is(this.frameTag)) {
                return y;
            }
            for (int x = 0; x < this.width; x++) {
                cursor.set(this.bottomLeft).move(Direction.UP, y).move(this.rightDir, x);
                BlockState state = this.level.getBlockState(cursor);
                if (!isEmpty(state)) {
                    return y;
                }
                if (state.is(this.portalBlock)) {
                    this.numPortalBlocks++;
                }
            }
        }
        return MAX_HEIGHT;
    }

    private boolean isEmpty(BlockState state) {
        return state.isAir() || state.is(this.portalBlock);
    }

    public boolean isValid() {
        return this.bottomLeft != null
                && this.width >= MIN_WIDTH && this.width <= MAX_WIDTH
                && this.height >= MIN_HEIGHT && this.height <= MAX_HEIGHT;
    }

    public boolean isComplete() {
        return this.isValid() && this.numPortalBlocks == this.width * this.height;
    }

    public void createPortalBlocks() {
        BlockState portalState = this.portalBlock
                .defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_AXIS, this.axis);
        BlockPos.betweenClosed(
                this.bottomLeft,
                this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1)
        ).forEach(pos -> this.level.setBlock(pos, portalState, 18));
    }
}
