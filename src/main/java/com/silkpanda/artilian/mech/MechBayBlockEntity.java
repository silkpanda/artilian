package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * BlockEntity for {@link MechBayBlock}. Intentionally does NOT implement {@code Container}
 * and exposes NO {@code IItemHandler} capability so hoppers/pipes cannot extract or tamper (P10-01).
 */
public class MechBayBlockEntity extends BlockEntity {
    @Nullable
    private UUID ownerUuid;

    public MechBayBlockEntity(BlockPos pos, BlockState state) {
        super(ArtilianBlockEntities.MECH_BAY.get(), pos, state);
    }

    @Nullable
    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (ownerUuid != null) {
            tag.putUUID("OwnerUuid", ownerUuid);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ownerUuid = tag.hasUUID("OwnerUuid") ? tag.getUUID("OwnerUuid") : null;
    }
}
