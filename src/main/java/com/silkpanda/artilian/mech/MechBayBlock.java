package com.silkpanda.artilian.mech;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Placeable Mech Assembly Bay block. Right-clicking syncs the player's own {@link MechHangarData}
 * and opens the Mech Assembly Bay customization UI.
 */
public class MechBayBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MechBayBlock> CODEC = simpleCodec(MechBayBlock::new);
    private static volatile Runnable clientOpener = () -> {};

    public MechBayBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static void setClientOpener(Runnable opener) {
        clientOpener = Objects.requireNonNull(opener, "opener");
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MechBayBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof MechBayBlockEntity bay) {
            bay.setOwnerUuid(player.getUUID());
        }
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            clientOpener.run();
        } else if (player instanceof ServerPlayer serverPlayer) {
            MechService.syncToPlayer(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
