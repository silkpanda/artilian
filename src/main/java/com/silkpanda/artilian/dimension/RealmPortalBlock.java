package com.silkpanda.artilian.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import java.util.Optional;

/** A framed, two-way portal between one Artilian realm and the Overworld. */
public abstract class RealmPortalBlock extends Block implements Portal {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
    protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    private static final int PORTAL_SEARCH_RADIUS = 64;

    private final ResourceKey<Level> realm;
    private final TagKey<Block> frameTag;

    protected RealmPortalBlock(Properties properties, ResourceKey<Level> realm, TagKey<Block> frameTag) {
        super(properties);
        this.realm = realm;
        this.frameTag = frameTag;
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    /** Builds this portal's landing pad and return portal near {@code hint}; returns its bottom interior block. */
    protected abstract BlockPos buildReturnPortal(ServerLevel level, BlockPos hint, Direction.Axis axis);

    /** Adds one of the three particles shown per animation tick. */
    protected abstract void addPortalParticle(Level level, RandomSource random, int index, double x, double y, double z);

    protected static void addParticle(
            Level level, RandomSource random, ParticleOptions particle, double x, double y, double z, double spread) {
        level.addParticle(
                particle, x, y, z,
                (random.nextDouble() - 0.5) * spread,
                (random.nextDouble() - 0.5) * spread,
                (random.nextDouble() - 0.5) * spread);
    }

    /** Fills the empty frame around {@code pos} with this portal, if the frame is valid. */
    protected final boolean fillFrame(LevelAccessor level, BlockPos pos) {
        Optional<FramedPortalShape> shape =
                FramedPortalShape.findEmptyPortalShape(level, pos, Direction.Axis.X, this.frameTag, this);
        shape.ifPresent(FramedPortalShape::createPortalBlocks);
        return shape.isPresent();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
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
                && !new FramedPortalShape(level, currentPos, portalAxis, this.frameTag, this).isComplete()) {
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
        ResourceKey<Level> targetKey = sourceLevel.dimension() == this.realm ? Level.OVERWORLD : this.realm;
        ServerLevel targetLevel = sourceLevel.getServer().getLevel(targetKey);
        if (targetLevel == null) {
            return null;
        }

        Direction.Axis sourceAxis = sourceLevel.getBlockState(pos).getOptionalValue(AXIS).orElse(Direction.Axis.X);
        BlockPos existing = ReturnPortals.findClosest(targetLevel, pos, PORTAL_SEARCH_RADIUS, this);
        BlockPos arrivalInterior = existing != null
                ? existing
                : this.buildReturnPortal(targetLevel, pos, sourceAxis);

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
                    random.nextFloat() * 0.4F + 0.9F,
                    false);
        }
        for (int i = 0; i < 3; i++) {
            this.addPortalParticle(
                    level,
                    random,
                    i,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble());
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
