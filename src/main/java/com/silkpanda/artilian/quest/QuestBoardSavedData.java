package com.silkpanda.artilian.quest;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Shared world-scoped Co-op Quest Board state stored on the Overworld {@code DimensionDataStorage}.
 * All players in the world share the same 3 active bounty slots and progress, while each player
 * claims their own reward per quest {@code instanceId}.
 */
public class QuestBoardSavedData extends SavedData {
    public static final String DATA_NAME = "artilian_quest_board";
    public static final int SLOT_COUNT = 3;

    private static final String KEY_NEXT_INSTANCE_ID = "NextInstanceId";
    private static final String KEY_TOTAL_COMPLETED = "TotalCompleted";
    private static final String KEY_LAST_REFRESH_TICK = "LastRefreshTick";
    private static final String KEY_SLOTS = "Slots";
    private static final String KEY_SLOT_INDEX = "SlotIndex";
    private static final String KEY_INSTANCE_ID = "InstanceId";
    private static final String KEY_QUEST_ID = "QuestId";
    private static final String KEY_PROGRESS = "Progress";
    private static final String KEY_CLAIMED_BY = "ClaimedBy";

    public static final class ActiveQuestSlot {
        private final int slotIndex;
        private long instanceId;
        private ResourceLocation questId;
        private int progress;
        private final Set<UUID> claimedBy = new LinkedHashSet<>();

        public ActiveQuestSlot(int slotIndex, long instanceId, ResourceLocation questId, int progress) {
            this.slotIndex = slotIndex;
            this.instanceId = instanceId;
            this.questId = questId;
            this.progress = Math.max(0, progress);
        }

        public int slotIndex() {
            return this.slotIndex;
        }

        public long instanceId() {
            return this.instanceId;
        }

        public ResourceLocation questId() {
            return this.questId;
        }

        public int progress() {
            return this.progress;
        }

        public void setProgress(int progress) {
            this.progress = Math.max(0, progress);
        }

        public Set<UUID> claimedBy() {
            return this.claimedBy;
        }

        public void resetFor(long newInstanceId, ResourceLocation newQuestId) {
            this.instanceId = newInstanceId;
            this.questId = newQuestId;
            this.progress = 0;
            this.claimedBy.clear();
        }
    }

    private final List<ActiveQuestSlot> slots = new ArrayList<>(SLOT_COUNT);
    private long nextInstanceId = 1L;
    private int totalCompletedCount = 0;
    private long lastManualRefreshTick = -1000L;

    public QuestBoardSavedData() {
        ensureInitialized();
    }

    public static SavedData.Factory<QuestBoardSavedData> factory() {
        return new SavedData.Factory<>(QuestBoardSavedData::new, QuestBoardSavedData::load, null);
    }

    public List<ActiveQuestSlot> getSlots() {
        ensureInitialized();
        return this.slots;
    }

    public ActiveQuestSlot getSlot(int index) {
        ensureInitialized();
        return this.slots.get(index);
    }

    public long allocateInstanceId() {
        long id = this.nextInstanceId++;
        setDirty();
        return id;
    }

    public int getTotalCompletedCount() {
        return this.totalCompletedCount;
    }

    public void incrementTotalCompletedCount() {
        this.totalCompletedCount++;
        setDirty();
    }

    public long getLastManualRefreshTick() {
        return this.lastManualRefreshTick;
    }

    public void setLastManualRefreshTick(long tick) {
        this.lastManualRefreshTick = tick;
        setDirty();
    }

    public Set<ResourceLocation> activeQuestIdsExcluding(int excludedSlotIndex) {
        Set<ResourceLocation> ids = new HashSet<>();
        for (int i = 0; i < this.slots.size(); i++) {
            if (i != excludedSlotIndex) {
                ids.add(this.slots.get(i).questId());
            }
        }
        return ids;
    }

    public void ensureInitialized() {
        if (this.slots.size() == SLOT_COUNT) {
            boolean allValid = true;
            for (ActiveQuestSlot slot : this.slots) {
                if (QuestCatalog.byId(slot.questId()) == null) {
                    allValid = false;
                    break;
                }
            }
            if (allValid) {
                return;
            }
        }
        Set<ResourceLocation> used = new HashSet<>();
        for (ActiveQuestSlot existing : this.slots) {
            if (QuestCatalog.byId(existing.questId()) != null) {
                used.add(existing.questId());
            }
        }
        while (this.slots.size() < SLOT_COUNT) {
            int idx = this.slots.size();
            QuestDefinition def = QuestCatalog.pickNextQuest(this.nextInstanceId + idx * 31L, used);
            used.add(def.id());
            this.slots.add(new ActiveQuestSlot(idx, this.nextInstanceId++, def.id(), 0));
            setDirty();
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            ActiveQuestSlot slot = this.slots.get(i);
            if (QuestCatalog.byId(slot.questId()) == null) {
                QuestDefinition def = QuestCatalog.pickNextQuest(this.nextInstanceId + i * 17L, used);
                used.add(def.id());
                slot.resetFor(this.nextInstanceId++, def.id());
                setDirty();
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong(KEY_NEXT_INSTANCE_ID, this.nextInstanceId);
        tag.putInt(KEY_TOTAL_COMPLETED, this.totalCompletedCount);
        tag.putLong(KEY_LAST_REFRESH_TICK, this.lastManualRefreshTick);

        ListTag slotList = new ListTag();
        for (ActiveQuestSlot slot : this.slots) {
            CompoundTag entry = new CompoundTag();
            entry.putInt(KEY_SLOT_INDEX, slot.slotIndex());
            entry.putLong(KEY_INSTANCE_ID, slot.instanceId());
            entry.putString(KEY_QUEST_ID, slot.questId().toString());
            entry.putInt(KEY_PROGRESS, slot.progress());

            ListTag claimedList = new ListTag();
            for (UUID uuid : slot.claimedBy()) {
                claimedList.add(StringTag.valueOf(uuid.toString()));
            }
            entry.put(KEY_CLAIMED_BY, claimedList);
            slotList.add(entry);
        }
        tag.put(KEY_SLOTS, slotList);
        return tag;
    }

    public static QuestBoardSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        QuestBoardSavedData data = new QuestBoardSavedData();
        data.slots.clear();
        data.nextInstanceId = Math.max(1L, tag.getLong(KEY_NEXT_INSTANCE_ID));
        data.totalCompletedCount = Math.max(0, tag.getInt(KEY_TOTAL_COMPLETED));
        if (tag.contains(KEY_LAST_REFRESH_TICK, Tag.TAG_LONG)) {
            data.lastManualRefreshTick = tag.getLong(KEY_LAST_REFRESH_TICK);
        }

        ListTag slotList = tag.getList(KEY_SLOTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < slotList.size() && i < SLOT_COUNT; i++) {
            CompoundTag entry = slotList.getCompound(i);
            int slotIndex = entry.contains(KEY_SLOT_INDEX) ? entry.getInt(KEY_SLOT_INDEX) : i;
            long instanceId = Math.max(1L, entry.getLong(KEY_INSTANCE_ID));
            ResourceLocation questId = ResourceLocation.tryParse(entry.getString(KEY_QUEST_ID));
            int progress = Math.max(0, entry.getInt(KEY_PROGRESS));
            if (questId != null && QuestCatalog.byId(questId) != null) {
                ActiveQuestSlot slot = new ActiveQuestSlot(slotIndex, instanceId, questId, progress);
                ListTag claimedList = entry.getList(KEY_CLAIMED_BY, Tag.TAG_STRING);
                for (int c = 0; c < claimedList.size(); c++) {
                    try {
                        slot.claimedBy().add(UUID.fromString(claimedList.getString(c)));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                data.slots.add(slot);
            }
            if (instanceId >= data.nextInstanceId) {
                data.nextInstanceId = instanceId + 1L;
            }
        }
        data.ensureInitialized();
        return data;
    }
}
