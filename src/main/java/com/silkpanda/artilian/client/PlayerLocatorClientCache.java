package com.silkpanda.artilian.client;

import com.silkpanda.artilian.locator.PlayerLocatorEntry;

import java.util.List;

/**
 * Client-side cache of the latest co-op player locator snapshot received from the server.
 */
public final class PlayerLocatorClientCache {
    private static volatile List<PlayerLocatorEntry> entries = List.of();

    private PlayerLocatorClientCache() {}

    public static void update(List<PlayerLocatorEntry> next) {
        entries = next == null || next.isEmpty() ? List.of() : List.copyOf(next);
    }

    public static List<PlayerLocatorEntry> getEntries() {
        return entries;
    }

    public static void clear() {
        entries = List.of();
    }
}
