package com.silkpanda.artilian.gear;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Work a mining perk has to finish at the end of the tick. The perk runs before the block's drops exist,
 * so it queues a second pass here to catch them.
 */
final class MinedDropQueue {
    private record Entry(ResourceKey<Level> dimension, UUID minerId, Consumer<LivingEntity> action) {}

    private final List<Entry> entries = new ArrayList<>();

    synchronized void add(ServerLevel level, LivingEntity miner, Consumer<LivingEntity> action) {
        this.entries.add(new Entry(level.dimension(), miner.getUUID(), action));
    }

    /** Runs everything queued for {@code level}, skipping miners that died or left. */
    void run(ServerLevel level) {
        for (Entry entry : takeDue(level.dimension())) {
            if (level.getEntity(entry.minerId()) instanceof LivingEntity miner && miner.isAlive()) {
                entry.action().accept(miner);
            }
        }
    }

    private synchronized List<Entry> takeDue(ResourceKey<Level> dimension) {
        List<Entry> due = new ArrayList<>();
        for (Iterator<Entry> it = this.entries.iterator(); it.hasNext(); ) {
            Entry entry = it.next();
            if (entry.dimension().equals(dimension)) {
                due.add(entry);
                it.remove();
            }
        }
        return due;
    }

    synchronized void clear() {
        this.entries.clear();
    }
}
