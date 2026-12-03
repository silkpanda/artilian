package com.silkpanda.artilian.client;

import com.silkpanda.artilian.progression.ProgressionSnapshot;

/** Client-side cache of the player's latest synced Artilian advancement snapshot. */
public final class ProgressionClientCache {
    private static volatile ProgressionSnapshot latest = ProgressionSnapshot.EMPTY;

    private ProgressionClientCache() {}

    public static void update(ProgressionSnapshot snapshot) {
        latest = snapshot != null ? snapshot : ProgressionSnapshot.EMPTY;
    }

    public static ProgressionSnapshot get() {
        return latest;
    }

    public static void clear() {
        latest = ProgressionSnapshot.EMPTY;
    }
}
