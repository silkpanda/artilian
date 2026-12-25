package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
    private static final String KEY_INSTANCE_ID = "InstanceId";
    private static final String KEY_QUEST_ID = "QuestId";
    private static final String KEY_PROGRESS = "Progress";
    private static final String KEY_CLAIMED_BY = "ClaimedBy";
    private static final String KEY_HELPERS = "Helpers";
    private static final String KEY_OWED_REWARDS = "OwedRewards";
    private static final String KEY_PLAYER = "Player";
    private static final String KEY_QUESTS = "Quests";
    private static final String KEY_REACHED_PLACES = "ReachedPlaces";

    public static final class ActiveQuestSlot {
        private final int slotIndex;
        private long instanceId;
        private ResourceLocation questId;
        private int progress;
        private final Set<UUID> claimedBy = new LinkedHashSet<>();
        private final Set<UUID> helpers = new LinkedHashSet<>();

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

        /** Players who worked on this quest or were online when it was finished. */
        public Set<UUID> helpers() {
            return this.helpers;
        }

        public void resetFor(long newInstanceId, ResourceLocation newQuestId) {
            this.instanceId = newInstanceId;
            this.questId = newQuestId;
            this.progress = 0;
            this.claimedBy.clear();
            this.helpers.clear();
        }
    }

    private final List<ActiveQuestSlot> slots = new ArrayList<>(SLOT_COUNT);
    private final Map<UUID, List<ResourceLocation>> owedRewards = new LinkedHashMap<>();
    private final Set<ResourceLocation> reachedPlaces = new LinkedHashSet<>();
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

    /** Remembers a finished quest's reward for a player who is not here to receive it. */
    public void oweReward(UUID player, ResourceLocation questId) {
        this.owedRewards.computeIfAbsent(player, id -> new ArrayList<>()).add(questId);
        setDirty();
    }

    /** Returns the quests whose rewards {@code player} is still owed, and forgets them. */
    public List<ResourceLocation> takeOwedRewards(UUID player) {
        List<ResourceLocation> owed = this.owedRewards.remove(player);
        if (owed == null) {
            return List.of();
        }
        setDirty();
        return owed;
    }

    /** Dimensions somebody in this world has been to. */
    public Set<ResourceLocation> getReachedPlaces() {
        return Collections.unmodifiableSet(this.reachedPlaces);
    }

    public void markPlaceReached(ResourceLocation dimensionId) {
        if (this.reachedPlaces.add(dimensionId)) {
            setDirty();
        }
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
            QuestDefinition def = QuestCatalog.pickNextQuest(this.nextInstanceId + idx * 31L, used, this.reachedPlaces);
            used.add(def.id());
            this.slots.add(new ActiveQuestSlot(idx, this.nextInstanceId++, def.id(), 0));
            setDirty();
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            ActiveQuestSlot slot = this.slots.get(i);
            if (QuestCatalog.byId(slot.questId()) == null) {
                QuestDefinition def = QuestCatalog.pickNextQuest(this.nextInstanceId + i * 17L, used, this.reachedPlaces);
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
            entry.putLong(KEY_INSTANCE_ID, slot.instanceId());
            entry.putString(KEY_QUEST_ID, slot.questId().toString());
            entry.putInt(KEY_PROGRESS, slot.progress());

            entry.put(KEY_CLAIMED_BY, saveUuids(slot.claimedBy()));
            entry.put(KEY_HELPERS, saveUuids(slot.helpers()));
            slotList.add(entry);
        }
        tag.put(KEY_SLOTS, slotList);

        ListTag owedList = new ListTag();
        this.owedRewards.forEach((player, quests) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString(KEY_PLAYER, player.toString());
            ListTag questList = new ListTag();
            for (ResourceLocation quest : quests) {
                questList.add(StringTag.valueOf(quest.toString()));
            }
            entry.put(KEY_QUESTS, questList);
            owedList.add(entry);
        });
        tag.put(KEY_OWED_REWARDS, owedList);

        ListTag placeList = new ListTag();
        for (ResourceLocation place : this.reachedPlaces) {
            placeList.add(StringTag.valueOf(place.toString()));
        }
        tag.put(KEY_REACHED_PLACES, placeList);
        return tag;
    }

    private static ListTag saveUuids(Set<UUID> uuids) {
        ListTag list = new ListTag();
        for (UUID uuid : uuids) {
            list.add(StringTag.valueOf(uuid.toString()));
        }
        return list;
    }

    private static void loadUuids(ListTag list, Set<UUID> into) {
        for (int i = 0; i < list.size(); i++) {
            UUID uuid = parseUuid(list.getString(i));
            if (uuid != null) {
                into.add(uuid);
            }
        }
    }

    @Nullable
    private static UUID parseUuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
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
            long instanceId = Math.max(1L, entry.getLong(KEY_INSTANCE_ID));
            ResourceLocation questId = ResourceLocation.tryParse(entry.getString(KEY_QUEST_ID));
            int progress = Math.max(0, entry.getInt(KEY_PROGRESS));
            // A quest removed in an update keeps its place here; ensureInitialized() swaps it for a new one.
            ActiveQuestSlot slot = new ActiveQuestSlot(
                    i, instanceId, questId != null ? questId : ArtilianMod.id("unknown"), progress);
            loadUuids(entry.getList(KEY_CLAIMED_BY, Tag.TAG_STRING), slot.claimedBy());
            loadUuids(entry.getList(KEY_HELPERS, Tag.TAG_STRING), slot.helpers());
            data.slots.add(slot);
            if (instanceId >= data.nextInstanceId) {
                data.nextInstanceId = instanceId + 1L;
            }
        }
        ListTag owedList = tag.getList(KEY_OWED_REWARDS, Tag.TAG_COMPOUND);
        for (int i = 0; i < owedList.size(); i++) {
            CompoundTag entry = owedList.getCompound(i);
            UUID player = parseUuid(entry.getString(KEY_PLAYER));
            ListTag questList = entry.getList(KEY_QUESTS, Tag.TAG_STRING);
            for (int q = 0; player != null && q < questList.size(); q++) {
                ResourceLocation questId = ResourceLocation.tryParse(questList.getString(q));
                if (questId != null) {
                    data.oweReward(player, questId);
                }
            }
        }
        ListTag placeList = tag.getList(KEY_REACHED_PLACES, Tag.TAG_STRING);
        for (int i = 0; i < placeList.size(); i++) {
            ResourceLocation place = ResourceLocation.tryParse(placeList.getString(i));
            if (place != null) {
                data.reachedPlaces.add(place);
            }
        }
        data.ensureInitialized();
        return data;
    }
}
