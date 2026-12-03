package com.silkpanda.artilian.client;

import com.silkpanda.artilian.quest.QuestBoardSyncPayload;
import com.silkpanda.artilian.quest.QuestBoardSyncPayload.SlotSnapshot;

import java.util.List;

/** Client-side cache of the shared Co-op Quest Board state. */
public final class QuestBoardClientCache {
    private static volatile QuestBoardSyncPayload latest = QuestBoardSyncPayload.EMPTY;

    private QuestBoardClientCache() {}

    public static void update(QuestBoardSyncPayload payload) {
        latest = payload == null ? QuestBoardSyncPayload.EMPTY : payload;
    }

    public static List<SlotSnapshot> slots() {
        return latest.slots();
    }

    public static int totalCompletedCount() {
        return latest.totalCompletedCount();
    }

    public static int claimableCount() {
        int count = 0;
        for (SlotSnapshot slot : latest.slots()) {
            if (slot.canClaim()) {
                count++;
            }
        }
        return count;
    }

    public static void clear() {
        latest = QuestBoardSyncPayload.EMPTY;
    }
}
