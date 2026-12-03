package com.silkpanda.artilian.progression;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Immutable snapshot of a player's Artilian advancement progress, synced from server
 * {@code PlayerAdvancements} to the Field Guide Progression Tracker.
 */
public record ProgressionSnapshot(
        int completedCount,
        int totalCount,
        Set<ResourceLocation> completedIds,
        @Nullable ResourceLocation nextSuggestedId) {

    public static final ProgressionSnapshot EMPTY = new ProgressionSnapshot(
            0,
            ArtilianAdvancements.all().size(),
            Set.of(),
            ArtilianAdvancements.ROOT);

    public static ProgressionSnapshot fromCompletedIds(Set<ResourceLocation> completedIds) {
        Set<ResourceLocation> safeIds = Set.copyOf(completedIds);
        ResourceLocation next = null;
        for (ArtilianAdvancements.Milestone milestone : ArtilianAdvancements.all()) {
            if (!safeIds.contains(milestone.id())) {
                next = milestone.id();
                break;
            }
        }
        return new ProgressionSnapshot(safeIds.size(), ArtilianAdvancements.all().size(), safeIds, next);
    }
}
