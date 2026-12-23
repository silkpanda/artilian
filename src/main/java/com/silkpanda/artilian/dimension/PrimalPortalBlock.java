package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

/**
 * Bidirectional jungle portal linking the Overworld (or Nether) and {@code artilian:dragon_jungle}.
 *
 * <p>Created when a player throws any {@code artilian:boss_drops} item into a lit Nether Portal.
 */
public class PrimalPortalBlock extends Block implements Portal {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    private static final int PORTAL_SEARCH_RADIUS = 64;
    private static final int MAX_TRANSFORM_BLOCKS = 512;

    public PrimalPortalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
    }

    public static boolean trySpawnPortal(LevelAccessor level, BlockPos pos) {
        Optional<FramedPortalShape> shape = FramedPortalShape.findEmptyPortalShape(
                level, pos, Direction.Axis.X, ArtilianTags.Blocks.PRIMAL_PORTAL_FRAME, ArtilianBlocks.PRIMAL_PORTAL.get());
        if (shape.isPresent()) {
            shape.get().createPortalBlocks();
            return true;
        }
        return false;
    }

    /**
     * Converts a connected lit {@link Blocks#NETHER_PORTAL} interior into {@link ArtilianBlocks#PRIMAL_PORTAL},
     * preserving each block's horizontal axis and emitting primal emerald/ember feedback.
     */
    public static int transformNetherPortal(ServerLevel level, BlockPos startPos) {
        if (!level.getBlockState(startPos).is(Blocks.NETHER_PORTAL)) {
            return 0;
        }

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(startPos.immutable());
        visited.add(startPos.immutable());

        int transformed = 0;
        while (!queue.isEmpty() && transformed < MAX_TRANSFORM_BLOCKS) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            if (!currentState.is(Blocks.NETHER_PORTAL)) {
                continue;
            }

            Direction.Axis axis = currentState.getOptionalValue(NetherPortalBlock.AXIS).orElse(Direction.Axis.X);
            level.setBlock(current, ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState().setValue(AXIS, axis), 18);
            transformed++;

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (visited.add(neighbor) && level.getBlockState(neighbor).is(Blocks.NETHER_PORTAL)) {
                    queue.add(neighbor);
                }
            }
        }

        if (transformed > 0) {
            level.playSound(null, startPos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.BLOCKS, 0.55F, 1.15F);
            level.playSound(null, startPos, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.7F, 1.25F);
            level.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    startPos.getX() + 0.5, startPos.getY() + 0.5, startPos.getZ() + 0.5,
                    18, 0.6, 0.8, 0.6, 0.05);
            level.sendParticles(
                    ParticleTypes.FLAME,
                    startPos.getX() + 0.5, startPos.getY() + 0.5, startPos.getZ() + 0.5,
                    14, 0.5, 0.7, 0.5, 0.04);
        }
        return transformed;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction facing,
            BlockState facingState,
            LevelAccessor level,
            BlockPos currentPos,
            BlockPos facingPos) {
        Direction.Axis facingAxis = facing.getAxis();
        Direction.Axis portalAxis = state.getValue(AXIS);
        boolean horizontalPerpendicular = portalAxis != facingAxis && facingAxis.isHorizontal();
        if (!horizontalPerpendicular
                && !facingState.is(this)
                && !new FramedPortalShape(level, currentPos, portalAxis, ArtilianTags.Blocks.PRIMAL_PORTAL_FRAME, this).isComplete()) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        if (entity instanceof Player player) {
            return player.getAbilities().instabuild ? 1 : 40;
        }
        return 0;
    }

    @Override
    public Portal.Transition getLocalTransition() {
        return Portal.Transition.CONFUSION;
    }

    @Override
    @Nullable
    public DimensionTransition getPortalDestination(ServerLevel sourceLevel, Entity entity, BlockPos pos) {
        ResourceKey<Level> targetKey = sourceLevel.dimension() == DragonJungleDimension.DRAGON_JUNGLE_LEVEL
                ? Level.OVERWORLD
                : DragonJungleDimension.DRAGON_JUNGLE_LEVEL;
        ServerLevel targetLevel = sourceLevel.getServer().getLevel(targetKey);
        if (targetLevel == null) {
            return null;
        }

        Direction.Axis sourceAxis = sourceLevel.getBlockState(pos).getOptionalValue(AXIS).orElse(Direction.Axis.X);
        BlockPos existing = findClosestPortal(targetLevel, pos, PORTAL_SEARCH_RADIUS);
        BlockPos arrivalInterior = existing != null
                ? existing
                : createReturnPortalWithPlatform(targetLevel, pos, sourceAxis);

        Vec3 arrivalPos = new Vec3(
                arrivalInterior.getX() + 0.5,
                arrivalInterior.getY(),
                arrivalInterior.getZ() + 0.5);

        return new DimensionTransition(
                targetLevel,
                arrivalPos,
                entity.getDeltaMovement(),
                entity.getYRot(),
                entity.getXRot(),
                DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
    }

    @Nullable
    public static BlockPos findClosestPortal(ServerLevel level, BlockPos around, int radius) {
        return ReturnPortals.findClosest(level, around, radius, ArtilianBlocks.PRIMAL_PORTAL.get());
    }

    /** Builds a mossy landing pad and Obsidian Primal Portal at a safe surface Y near {@code targetHint}. */
    public static BlockPos createReturnPortalWithPlatform(ServerLevel level, BlockPos targetHint, Direction.Axis axis) {
        return ReturnPortals.build(
                level,
                targetHint,
                axis,
                Blocks.MOSS_BLOCK.defaultBlockState(),
                Blocks.OBSIDIAN.defaultBlockState(),
                ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState().setValue(AXIS, axis));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(100) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    SoundEvents.PORTAL_AMBIENT,
                    SoundSource.BLOCKS,
                    0.4F,
                    random.nextFloat() * 0.4F + 0.85F,
                    false);
        }
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double vx = (random.nextDouble() - 0.5) * 0.15;
            double vy = random.nextDouble() * 0.12;
            double vz = (random.nextDouble() - 0.5) * 0.15;
            level.addParticle(i == 0 ? ParticleTypes.FLAME : ParticleTypes.HAPPY_VILLAGER, x, y, z, vx, vy, vz);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> state.getValue(AXIS) == Direction.Axis.X
                    ? state.setValue(AXIS, Direction.Axis.Z)
                    : state.setValue(AXIS, Direction.Axis.X);
            default -> state;
        };
    }
}
