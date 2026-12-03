package com.silkpanda.artilian.bestiary;

import com.silkpanda.artilian.registry.ArtilianAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-player Bestiary & Pet-Dex discovery progress, persisted across saves and respawns.
 */
public class BestiaryData implements INBTSerializable<CompoundTag> {
    private static final String KEY_ENTRIES = "Entries";

    private final Map<ResourceLocation, DiscoveryStatus> entries = new LinkedHashMap<>();

    public static BestiaryData get(Player player) {
        return player.getData(ArtilianAttachments.BESTIARY);
    }

    public DiscoveryStatus statusOf(ResourceLocation id) {
        return this.entries.getOrDefault(id, DiscoveryStatus.UNDISCOVERED);
    }

    /**
     * Records a discovery status monotonically. Returns {@code true} only if the status upgraded.
     */
    public boolean record(ResourceLocation id, DiscoveryStatus incoming) {
        if (incoming == DiscoveryStatus.UNDISCOVERED) {
            return false;
        }
        DiscoveryStatus current = statusOf(id);
        DiscoveryStatus merged = current.merge(incoming);
        if (merged == current) {
            return false;
        }
        this.entries.put(id, merged);
        return true;
    }

    public int discoveredCount() {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.all()) {
            if (statusOf(entry.id()).isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public int masteredCount() {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.all()) {
            if (statusOf(entry.id()).isMastered()) {
                count++;
            }
        }
        return count;
    }

    public int discoveredCount(BestiaryCategory category) {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.byCategory(category)) {
            if (statusOf(entry.id()).isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public int masteredCount(BestiaryCategory category) {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.byCategory(category)) {
            if (statusOf(entry.id()).isMastered()) {
                count++;
            }
        }
        return count;
    }

    public Map<ResourceLocation, DiscoveryStatus> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(this.entries));
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag root = new CompoundTag();
        CompoundTag entriesTag = new CompoundTag();
        for (Map.Entry<ResourceLocation, DiscoveryStatus> entry : this.entries.entrySet()) {
            if (entry.getValue().isDiscovered()) {
                entriesTag.putInt(entry.getKey().toString(), entry.getValue().ordinal());
            }
        }
        root.put(KEY_ENTRIES, entriesTag);
        return root;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.entries.clear();
        if (!tag.contains(KEY_ENTRIES)) {
            return;
        }
        CompoundTag entriesTag = tag.getCompound(KEY_ENTRIES);
        for (String key : entriesTag.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id != null && BestiaryCatalog.byId(id).isPresent()) {
                DiscoveryStatus status = DiscoveryStatus.fromOrdinal(entriesTag.getInt(key));
                if (status.isDiscovered()) {
                    this.entries.put(id, status);
                }
            }
        }
    }
}
