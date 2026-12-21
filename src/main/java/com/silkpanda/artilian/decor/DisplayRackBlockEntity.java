package com.silkpanda.artilian.decor;

import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores 1 weapon/wand/tool (slot 0) and 4 armor pieces (slots 1..4: HEAD, CHEST, LEGS, FEET)
 * without exposing {@code Container} or {@code IItemHandler} capabilities (`P9-03`).
 */
public class DisplayRackBlockEntity extends BlockEntity {
    public static final int SLOT_WEAPON = 0;
    public static final int SLOT_COUNT = 5;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public DisplayRackBlockEntity(BlockPos pos, BlockState state) {
        super(ArtilianBlockEntities.DISPLAY_RACK.get(), pos, state);
    }

    public ItemStack getDisplayItem(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return ItemStack.EMPTY;
        }
        return this.items.get(slot);
    }

    public List<ItemStack> takeAllItemsForDrop() {
        List<ItemStack> dropped = new ArrayList<>();
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                dropped.add(stack);
                this.items.set(i, ItemStack.EMPTY);
            }
        }
        return dropped;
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
        if (held.isEmpty() && player.isShiftKeyDown()) {
            return this.quickSwapArmor(level, player);
        }

        EquipmentSlot armorSlot = BaseDecorService.getArmorSlot(held);
        if (armorSlot != null) {
            int idx = BaseDecorService.armorSlotToRackIndex(armorSlot);
            if (idx >= 1) {
                ItemStack previous = this.items.get(idx);
                this.items.set(idx, held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                if (!previous.isEmpty() && !player.getInventory().add(previous)) {
                    player.drop(previous, false);
                }
                this.syncClient(level);
                level.playSound(null, this.worldPosition, SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                        SoundSource.BLOCKS, 0.85F, 1.05F);
                return true;
            }
        }

        if (BaseDecorService.isDisplayableWeapon(held)) {
            ItemStack previous = this.items.get(SLOT_WEAPON);
            this.items.set(SLOT_WEAPON, held.copyWithCount(1));
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            if (!previous.isEmpty() && !player.getInventory().add(previous)) {
                player.drop(previous, false);
            }
            this.syncClient(level);
            level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM,
                    SoundSource.BLOCKS, 0.85F, 1.1F);
            return true;
        }

        if (held.isEmpty()) {
            for (int i = 0; i < SLOT_COUNT; i++) {
                ItemStack stored = this.items.get(i);
                if (!stored.isEmpty()) {
                    this.items.set(i, ItemStack.EMPTY);
                    if (!player.getInventory().add(stored)) {
                        player.drop(stored, false);
                    }
                    this.syncClient(level);
                    level.playSound(null, this.worldPosition, SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                            SoundSource.BLOCKS, 0.85F, 1.0F);
                    return true;
                }
            }
            return false;
        }

        player.displayClientMessage(Component.translatable("message.artilian.display_rack.invalid_item")
                .withStyle(ChatFormatting.GOLD), true);
        return false;
    }

    private boolean quickSwapArmor(ServerLevel level, Player player) {
        boolean anySwapped = false;
        EquipmentSlot[] slots = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
        };
        for (EquipmentSlot slot : slots) {
            int idx = BaseDecorService.armorSlotToRackIndex(slot);
            ItemStack rackArmor = this.items.get(idx);
            ItemStack playerArmor = player.getItemBySlot(slot);
            if (rackArmor.isEmpty() && playerArmor.isEmpty()) {
                continue;
            }
            this.items.set(idx, playerArmor.copy());
            player.setItemSlot(slot, rackArmor.copy());
            anySwapped = true;
        }
        if (anySwapped) {
            this.syncClient(level);
            level.playSound(null, this.worldPosition, SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                    SoundSource.BLOCKS, 0.9F, 1.0F);
        }
        return anySwapped;
    }

    private void syncClient(ServerLevel level) {
        this.setChanged();
        level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        Collections.fill(this.items, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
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
