package com.silkpanda.artilian.chester;

import com.silkpanda.artilian.registry.ArtilianAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Everything a player's Chester owns, stored on the player. The Chester entity is only a door to
 * this: it never holds an item, so losing, killing, or duplicating the entity cannot lose or
 * duplicate what is inside.
 */
public class ChesterData implements INBTSerializable<CompoundTag> {
    public static final int SLOTS = 27;
    public static final int EXPANDED_SLOTS = 54;

    private static final String KEY_INVENTORY = "Inventory";
    private static final String KEY_FIRST_SPAWN_DONE = "FirstSpawnDone";
    private static final String KEY_CHESTER_ENTITY = "ChesterEntity";
    private static final String KEY_POUCH_UPGRADED = "PouchUpgraded";
    private static final String KEY_MAGNET_INSTALLED = "MagnetInstalled";
    private static final String KEY_MAGNET_ENABLED = "MagnetEnabled";
    private static final String KEY_HAT = "Hat";
    private static final String KEY_THEME = "Theme";

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS);
    private boolean firstSpawnDone;
    @Nullable
    private UUID chesterEntityId;
    private boolean pouchUpgraded;
    private boolean magnetInstalled;
    private boolean magnetEnabled;
    private ChesterHat hat = ChesterHat.NONE;
    private ChesterTheme theme = ChesterTheme.OAK;

    public static ChesterData get(Player player) {
        return player.getData(ArtilianAttachments.CHESTER);
    }

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    public int getSlotCount() {
        return this.pouchUpgraded ? EXPANDED_SLOTS : SLOTS;
    }

    public boolean isPouchUpgraded() {
        return this.pouchUpgraded;
    }

    public void upgradePouch() {
        if (!this.pouchUpgraded) {
            this.pouchUpgraded = true;
            this.resizePreservingItems(EXPANDED_SLOTS);
        }
    }

    public boolean isMagnetInstalled() {
        return this.magnetInstalled;
    }

    public boolean isMagnetEnabled() {
        return this.magnetEnabled;
    }

    public void installMagnet() {
        this.magnetInstalled = true;
        this.magnetEnabled = true;
    }

    public void setMagnetEnabled(boolean magnetEnabled) {
        this.magnetEnabled = this.magnetInstalled && magnetEnabled;
    }

    public boolean toggleMagnet() {
        if (!this.magnetInstalled) {
            return false;
        }
        this.magnetEnabled = !this.magnetEnabled;
        return this.magnetEnabled;
    }

    public ChesterHat getHat() {
        return this.hat;
    }

    public void setHat(ChesterHat hat) {
        this.hat = hat == null ? ChesterHat.NONE : hat;
    }

    public ChesterTheme getTheme() {
        return this.theme;
    }

    public void setTheme(ChesterTheme theme) {
        this.theme = theme == null ? ChesterTheme.OAK : theme;
    }

    private void resizePreservingItems(int targetSize) {
        int oldSize = this.inventory.getSlots();
        if (oldSize == targetSize) {
            return;
        }
        int copyCount = Math.min(oldSize, targetSize);
        List<ItemStack> saved = new ArrayList<>(copyCount);
        for (int i = 0; i < copyCount; i++) {
            saved.add(this.inventory.getStackInSlot(i).copy());
        }
        this.inventory.setSize(targetSize);
        for (int i = 0; i < copyCount; i++) {
            this.inventory.setStackInSlot(i, saved.get(i));
        }
    }

    /** True once this player has been given their first Chester. */
    public boolean isFirstSpawnDone() {
        return this.firstSpawnDone;
    }

    public void setFirstSpawnDone(boolean firstSpawnDone) {
        this.firstSpawnDone = firstSpawnDone;
    }

    /** The one Chester entity that currently belongs to this player, if any. */
    public Optional<UUID> getChesterEntityId() {
        return Optional.ofNullable(this.chesterEntityId);
    }

    public void setChesterEntityId(@Nullable UUID chesterEntityId) {
        this.chesterEntityId = chesterEntityId;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put(KEY_INVENTORY, this.inventory.serializeNBT(provider));
        tag.putBoolean(KEY_FIRST_SPAWN_DONE, this.firstSpawnDone);
        if (this.chesterEntityId != null) {
            tag.putUUID(KEY_CHESTER_ENTITY, this.chesterEntityId);
        }
        tag.putBoolean(KEY_POUCH_UPGRADED, this.pouchUpgraded);
        tag.putBoolean(KEY_MAGNET_INSTALLED, this.magnetInstalled);
        tag.putBoolean(KEY_MAGNET_ENABLED, this.magnetEnabled);
        tag.putString(KEY_HAT, this.hat.getId());
        tag.putString(KEY_THEME, this.theme.getId());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.pouchUpgraded = tag.getBoolean(KEY_POUCH_UPGRADED);
        this.magnetInstalled = tag.getBoolean(KEY_MAGNET_INSTALLED);
        this.magnetEnabled = this.magnetInstalled && tag.getBoolean(KEY_MAGNET_ENABLED);
        this.hat = tag.contains(KEY_HAT) ? ChesterHat.byId(tag.getString(KEY_HAT)) : ChesterHat.NONE;
        this.theme = tag.contains(KEY_THEME) ? ChesterTheme.byId(tag.getString(KEY_THEME)) : ChesterTheme.OAK;

        if (tag.contains(KEY_INVENTORY)) {
            this.inventory.deserializeNBT(provider, tag.getCompound(KEY_INVENTORY));
        }
        this.resizePreservingItems(this.getSlotCount());
        this.firstSpawnDone = tag.getBoolean(KEY_FIRST_SPAWN_DONE);
        this.chesterEntityId = tag.hasUUID(KEY_CHESTER_ENTITY) ? tag.getUUID(KEY_CHESTER_ENTITY) : null;
    }
}
