package com.silkpanda.artilian.client;

import com.silkpanda.artilian.bestiary.BestiaryCatalog;
import com.silkpanda.artilian.bestiary.BestiaryCategory;
import com.silkpanda.artilian.bestiary.DiscoveryStatus;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Client-side cache of the local player's Bestiary & Pet-Dex discovery statuses.
 */
public final class BestiaryClientCache {
    private static volatile Map<ResourceLocation, DiscoveryStatus> entries = Map.of();

    private BestiaryClientCache() {}

    public static void update(Map<ResourceLocation, DiscoveryStatus> updated) {
        entries = updated != null ? Map.copyOf(updated) : Map.of();
    }

    public static DiscoveryStatus statusOf(ResourceLocation id) {
        return entries.getOrDefault(id, DiscoveryStatus.UNDISCOVERED);
    }

    public static int discoveredCount() {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.all()) {
            if (statusOf(entry.id()).isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public static int masteredCount() {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.all()) {
            if (statusOf(entry.id()).isMastered()) {
                count++;
            }
        }
        return count;
    }

    public static int discoveredCount(BestiaryCategory category) {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.byCategory(category)) {
            if (statusOf(entry.id()).isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public static int masteredCount(BestiaryCategory category) {
        int count = 0;
        for (BestiaryCatalog.Entry entry : BestiaryCatalog.byCategory(category)) {
            if (statusOf(entry.id()).isMastered()) {
                count++;
            }
        }
        return count;
    }
}
