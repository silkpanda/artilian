package com.silkpanda.artilian.decor;

import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stores a single displayed boss trophy or adventure badge without exposing any hopper/automation
 * capability (`P9-03`).
 */
public class TrophyPedestalBlockEntity extends BlockEntity {
    private static final String KEY_TROPHY = "DisplayedTrophy";

    private ItemStack displayedTrophy = ItemStack.EMPTY;
    private int tickCounter;

    public TrophyPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ArtilianBlockEntities.TROPHY_PEDESTAL.get(), pos, state);
    }

    public ItemStack getDisplayedTrophy() {
        return this.displayedTrophy;
    }

    public ItemStack takeTrophyForDrop() {
        ItemStack taken = this.displayedTrophy;
        this.displayedTrophy = ItemStack.EMPTY;
        return taken;
    }

    public boolean handleInteract(ServerLevel level, Player player, InteractionHand hand) {
        if (!BaseDecorService.isDecorInteractionsEnabled()) {
            player.displayClientMessage(Component.translatable("message.artilian.decor.disabled")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (player.isSpectator()) {
            player.displayClientMessage(Component.translatable("message.artilian.decor.spectator")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }

        ItemStack held = player.getItemInHand(hand);
        if (BaseDecorService.isValidBossTrophy(held)) {
            ItemStack previous = this.displayedTrophy;
            this.displayedTrophy = held.copyWithCount(1);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            if (!previous.isEmpty()) {
                if (!player.getInventory().add(previous)) {
                    player.drop(previous, false);
                }
            }
            this.syncState(level, true);
            ArtilianVfx.playSound(level,
                    this.worldPosition.getX() + 0.5,
                    this.worldPosition.getY() + 0.5,
                    this.worldPosition.getZ() + 0.5,
                    ArtilianSounds.DECOR_TROPHY_CHIME.get(),
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.9F, 1.25F);
            level.sendParticles(ParticleTypes.END_ROD,
                    this.worldPosition.getX() + 0.5,
                    this.worldPosition.getY() + 1.15,
                    this.worldPosition.getZ() + 0.5,
                    10, 0.25, 0.2, 0.25, 0.02);
            level.sendParticles(ArtilianParticles.TROPHY_GLINT.get(),
                    this.worldPosition.getX() + 0.5,
                    this.worldPosition.getY() + 1.2,
                    this.worldPosition.getZ() + 0.5,
                    8, 0.25, 0.2, 0.25, 0.02);
            return true;
        }

        if (!this.displayedTrophy.isEmpty()) {
            ItemStack taken = this.displayedTrophy;
            this.displayedTrophy = ItemStack.EMPTY;
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false);
            }
            this.syncState(level, false);
            level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                    SoundSource.BLOCKS, 0.85F, 1.0F);
            return true;
        }

        if (!held.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.artilian.trophy_pedestal.only_trophies")
                    .withStyle(ChatFormatting.GOLD), true);
        }
        return false;
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, TrophyPedestalBlockEntity pedestal) {
        if (!(level instanceof ServerLevel serverLevel) || pedestal.displayedTrophy.isEmpty()) {
            return;
        }
        pedestal.tickCounter++;
        if (pedestal.tickCounter % 40 == 0) {
            ParticleOptions particle = (pedestal.tickCounter % 80 == 0)
                    ? ArtilianParticles.TROPHY_GLINT.get()
                    : particleForTrophy(pedestal.displayedTrophy);
            serverLevel.sendParticles(particle,
                    pos.getX() + 0.5,
                    pos.getY() + 1.2,
                    pos.getZ() + 0.5,
                    2, 0.18, 0.15, 0.18, 0.01);
        }
    }

    private static ParticleOptions particleForTrophy(ItemStack stack) {
        if (stack.is(ArtilianItems.BRIMSTONE_DOUBLOON.get())
                || stack.is(ArtilianItems.SOVEREIGNS_EMBER_HEART.get())) {
            return ParticleTypes.FLAME;
        }
        if (stack.is(ArtilianItems.ALL_SEERS_LENS.get())) {
            return ParticleTypes.PORTAL;
        }
        return ParticleTypes.END_ROD;
    }

    private void syncState(ServerLevel level, boolean occupied) {
        BlockState current = this.getBlockState();
        if (current.hasProperty(TrophyPedestalBlock.OCCUPIED)
                && current.getValue(TrophyPedestalBlock.OCCUPIED) != occupied) {
            level.setBlock(this.worldPosition,
                    current.setValue(TrophyPedestalBlock.OCCUPIED, occupied),
                    Block.UPDATE_ALL);
        }
        this.setChanged();
        level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.displayedTrophy.isEmpty()) {
            tag.put(KEY_TROPHY, this.displayedTrophy.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(KEY_TROPHY)) {
            this.displayedTrophy = ItemStack.parseOptional(registries, tag.getCompound(KEY_TROPHY));
        } else {
            this.displayedTrophy = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
