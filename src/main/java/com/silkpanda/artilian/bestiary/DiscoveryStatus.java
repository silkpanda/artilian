package com.silkpanda.artilian.bestiary;

/**
 * Monotonic discovery progression for each Bestiary / Pet-Dex entry.
 */
public enum DiscoveryStatus {
    UNDISCOVERED(0),
    SEEN(1),
    MASTERED(2);

    private final int rank;

    DiscoveryStatus(int rank) {
        this.rank = rank;
    }

    public static DiscoveryStatus fromOrdinal(int ordinal) {
        DiscoveryStatus[] values = values();
        if (ordinal < 0) {
            return UNDISCOVERED;
        }
        if (ordinal >= values.length) {
            return MASTERED;
        }
        return values[ordinal];
    }

    public DiscoveryStatus merge(DiscoveryStatus other) {
        return other.rank > this.rank ? other : this;
    }

    public boolean isDiscovered() {
        return this != UNDISCOVERED;
    }

    public boolean isMastered() {
        return this == MASTERED;
    }
}
