package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.boss.ArtilianBossEntity;
import com.silkpanda.artilian.dimension.DragonJungleDimension;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetDragonEntity;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.progression.ProgressionService;
import com.silkpanda.artilian.quest.QuestBoardSavedData.ActiveQuestSlot;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Server-authoritative service for shared Co-op Quest Board progress, reward claiming ({@code P7-02}),
 * slot rotation, and client synchronization.
 */
public final class QuestBoardService {
    public static final int MANUAL_REFRESH_COOLDOWN_TICKS = 200;

    private QuestBoardService() {}

    public static QuestBoardSavedData getData(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(QuestBoardSavedData.factory(), QuestBoardSavedData.DATA_NAME);
    }

    public static QuestBoardSavedData getData(ServerLevel level) {
        return getData(level.getServer());
    }

    public static void recordProgress(
            MinecraftServer server,
            QuestObjectiveType type,
            int amount,
            @Nullable ServerPlayer actor
    ) {
        if (amount <= 0) {
            return;
        }
        QuestBoardSavedData data = getData(server);
        boolean changed = false;

        for (ActiveQuestSlot slot : data.getSlots()) {
            QuestDefinition def = QuestCatalog.byId(slot.questId());
            if (def == null || def.objectiveType() != type) {
                continue;
            }
            if (slot.progress() >= def.targetCount()) {
                continue;
            }
            int next = Math.min(def.targetCount(), slot.progress() + amount);
            if (next != slot.progress()) {
                slot.setProgress(next);
                if (actor != null) {
                    slot.helpers().add(actor.getUUID());
                }
                data.setDirty();
                changed = true;
                if (next >= def.targetCount()) {
                    data.incrementTotalCompletedCount();
                    for (ServerPlayer online : onlineNonSpectators(server)) {
                        slot.helpers().add(online.getUUID());
                    }
                    broadcastCompletion(server, def);
                }
            }
        }

        if (changed) {
            syncToAll(server);
        }
    }

    private static void broadcastCompletion(MinecraftServer server, QuestDefinition def) {
        Component msg = Component.translatable(
                "message.artilian.quest_board.completed",
                Component.translatable(def.titleKey())).withStyle(ChatFormatting.GOLD);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.displayClientMessage(msg, false);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.85F, 1.2F);
        }
    }

    /**
     * Claims rewards for a completed quest slot on behalf of {@code player}.
     * Enforces {@code P7-02}: non-spectator, valid slot, matching {@code instanceId}, completed progress,
     * and one claim per player per quest instance.
     */
    public static boolean tryClaimReward(ServerPlayer player, int slotIndex, long expectedInstanceId) {
        if (player.isSpectator()) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        QuestBoardSavedData data = getData(server);
        if (slotIndex < 0 || slotIndex >= QuestBoardSavedData.SLOT_COUNT) {
            return false;
        }
        ActiveQuestSlot slot = data.getSlot(slotIndex);
        if (slot.instanceId() != expectedInstanceId) {
            return false;
        }
        QuestDefinition def = QuestCatalog.byId(slot.questId());
        if (def == null || slot.progress() < def.targetCount()) {
            return false;
        }
        if (slot.claimedBy().contains(player.getUUID())) {
            return false;
        }

        slot.claimedBy().add(player.getUUID());
        data.setDirty();

        giveRewards(player, def, true);

        // Rotate automatically once every online non-spectator player has claimed this bounty.
        List<ServerPlayer> online = onlineNonSpectators(server);
        if (!online.isEmpty() && allClaimed(slot.claimedBy(), online)) {
            rotateSlot(server, data, slotIndex);
        }

        syncToAll(server);
        return true;
    }

    private static List<ServerPlayer> onlineNonSpectators(MinecraftServer server) {
        return server.getPlayerList().getPlayers().stream().filter(player -> !player.isSpectator()).toList();
    }

    private static void giveRewards(ServerPlayer player, QuestDefinition def, boolean overlayMessage) {
        for (QuestReward reward : def.rewards()) {
            ItemStack stack = reward.createStack();
            if (!stack.isEmpty() && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(1.0), player.getZ(),
                14, 0.45, 0.45, 0.45, 0.04);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.25F);
        player.displayClientMessage(
                Component.translatable("message.artilian.quest_board.claimed",
                        Component.translatable(def.titleKey())).withStyle(ChatFormatting.GREEN),
                overlayMessage);
    }

    /** Hands over rewards from quests that left the board while {@code player} was away. */
    public static void deliverOwedRewards(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isSpectator()) {
            return;
        }
        for (ResourceLocation questId : getData(server).takeOwedRewards(player.getUUID())) {
            QuestDefinition def = QuestCatalog.byId(questId);
            if (def != null) {
                giveRewards(player, def, false);
            }
        }
    }

    /**
     * Before a finished quest leaves the board, pays everyone who had not claimed it yet: players who are online
     * right away, and absent helpers the next time they join.
     */
    private static void payUnclaimedRewards(MinecraftServer server, QuestBoardSavedData data, ActiveQuestSlot slot) {
        QuestDefinition def = QuestCatalog.byId(slot.questId());
        if (def == null || slot.progress() < def.targetCount()) {
            return;
        }
        for (ServerPlayer player : onlineNonSpectators(server)) {
            if (slot.claimedBy().add(player.getUUID())) {
                giveRewards(player, def, false);
            }
        }
        for (UUID helper : slot.helpers()) {
            if (slot.claimedBy().add(helper)) {
                data.oweReward(helper, def.id());
            }
        }
    }

    private static boolean allClaimed(Set<UUID> claimedBy, List<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            if (!claimedBy.contains(p.getUUID())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Rotates a quest slot to a fresh, non-duplicate quest.
     * Completed & already-claimed slots rotate immediately; incomplete slots respect {@link #MANUAL_REFRESH_COOLDOWN_TICKS}.
     * Rewards other players have not claimed yet are paid out first.
     */
    public static boolean tryRefreshSlot(ServerPlayer player, int slotIndex, long expectedInstanceId) {
        if (player.isSpectator()) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        QuestBoardSavedData data = getData(server);
        if (slotIndex < 0 || slotIndex >= QuestBoardSavedData.SLOT_COUNT) {
            return false;
        }
        ActiveQuestSlot slot = data.getSlot(slotIndex);
        if (slot.instanceId() != expectedInstanceId) {
            return false;
        }

        QuestDefinition def = QuestCatalog.byId(slot.questId());
        boolean completedAndClaimed = def != null
                && slot.progress() >= def.targetCount()
                && slot.claimedBy().contains(player.getUUID());
        long gameTime = server.overworld().getGameTime();

        if (!completedAndClaimed) {
            long elapsed = gameTime - data.getLastManualRefreshTick();
            if (elapsed < MANUAL_REFRESH_COOLDOWN_TICKS) {
                int secondsLeft = Math.max(1, (int) Math.ceil((MANUAL_REFRESH_COOLDOWN_TICKS - elapsed) / 20.0));
                player.displayClientMessage(
                        Component.translatable("message.artilian.quest_board.refresh_cooldown", secondsLeft)
                                .withStyle(ChatFormatting.YELLOW),
                        true);
                return false;
            }
            data.setLastManualRefreshTick(gameTime);
        }

        rotateSlot(server, data, slotIndex);
        syncToAll(server);
        return true;
    }

    private static void rotateSlot(MinecraftServer server, QuestBoardSavedData data, int slotIndex) {
        ActiveQuestSlot slot = data.getSlot(slotIndex);
        payUnclaimedRewards(server, data, slot);
        long seed = server.overworld().getGameTime();
        Set<ResourceLocation> excluded = data.activeQuestIdsExcluding(slotIndex);
        excluded.add(slot.questId());
        long newInstanceId = data.allocateInstanceId();
        QuestDefinition next = QuestCatalog.pickNextQuest(seed + newInstanceId * 37L + slotIndex * 13L, excluded, data.getReachedPlaces());
        slot.resetFor(newInstanceId, next.id());
        data.setDirty();
    }

    public static QuestBoardSyncPayload buildSyncPayload(ServerPlayer viewer, QuestBoardSavedData data) {
        List<QuestBoardSyncPayload.SlotSnapshot> snapshots = new ArrayList<>(QuestBoardSavedData.SLOT_COUNT);
        UUID viewerId = viewer.getUUID();
        for (ActiveQuestSlot slot : data.getSlots()) {
            QuestDefinition def = QuestCatalog.byId(slot.questId());
            int target = def != null ? def.targetCount() : 1;
            snapshots.add(new QuestBoardSyncPayload.SlotSnapshot(
                    slot.slotIndex(),
                    slot.instanceId(),
                    slot.questId(),
                    slot.progress(),
                    target,
                    slot.claimedBy().contains(viewerId)));
        }
        return new QuestBoardSyncPayload(List.copyOf(snapshots), data.getTotalCompletedCount());
    }

    public static void syncToPlayer(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.connection == null || !player.connection.hasChannel(QuestBoardSyncPayload.TYPE)) {
            return;
        }
        QuestBoardSavedData data = getData(server);
        PacketDistributor.sendToPlayer(player, buildSyncPayload(player, data));
    }

    public static void syncToAll(MinecraftServer server) {
        QuestBoardSavedData data = getData(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.connection != null && player.connection.hasChannel(QuestBoardSyncPayload.TYPE)) {
                PacketDistributor.sendToPlayer(player, buildSyncPayload(player, data));
            }
        }
    }

    public static void onBlockBroken(ServerPlayer player, BlockState state) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Block block = state.getBlock();
        if (block == ArtilianBlocks.CHARGED_THUNDERSTONE.get()) {
            recordProgress(server, QuestObjectiveType.MINE_CHARGED_THUNDERSTONE, 1, player);
        } else if (block == ArtilianBlocks.SUNSTEEL_ORE.get() || block == ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE.get()) {
            recordProgress(server, QuestObjectiveType.MINE_SUNSTEEL, 1, player);
        } else if (block == ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get()
                || block == ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE.get()) {
            recordProgress(server, QuestObjectiveType.MINE_STARLIGHT, 1, player);
        } else if (state.is(BlockTags.LOGS)
                && ArtilianMod.MODID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
            recordProgress(server, QuestObjectiveType.CHOP_ARTILIAN_LOGS, 1, player);
        }
    }

    public static void onEntityDefeated(@Nullable ServerPlayer killer, LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (victim instanceof ArtilianBossEntity) {
            recordProgress(server, QuestObjectiveType.DEFEAT_ARTILIAN_BOSS, 1, killer);
            recordProgress(server, QuestObjectiveType.DEFEAT_ARTILIAN_ENEMIES, 1, killer);
            recordProgress(server, QuestObjectiveType.DEFEAT_HOSTILES, 1, killer);
            return;
        }
        if (killer == null) {
            return;
        }
        boolean isArtilian = ArtilianMod.MODID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).getNamespace());
        if (isArtilian && victim instanceof Enemy) {
            recordProgress(server, QuestObjectiveType.DEFEAT_ARTILIAN_ENEMIES, 1, killer);
        }
        if (victim instanceof Enemy) {
            recordProgress(server, QuestObjectiveType.DEFEAT_HOSTILES, 1, killer);
        }
    }

    public static void onPetFedTreat(ServerPlayer player, ArtilianPetEntity pet) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        recordProgress(server, QuestObjectiveType.FEED_PET_TREATS, 1, player);
        if (pet instanceof PetDragonEntity) {
            recordProgress(server, QuestObjectiveType.HATCH_OR_FEED_DRAGON, 1, player);
        }
    }

    public static void onPetBonded(ServerPlayer player, ArtilianPetEntity pet) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            recordProgress(server, QuestObjectiveType.BOND_WITH_PET, 1, player);
        }
    }

    public static void onPetCaptured(ServerPlayer player, ArtilianPetEntity pet) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            recordProgress(server, QuestObjectiveType.CAPTURE_PET, 1, player);
        }
    }

    public static void onDragonHatched(ServerLevel level, @Nullable ServerPlayer hatcher) {
        recordProgress(level.getServer(), QuestObjectiveType.HATCH_OR_FEED_DRAGON, 1, hatcher);
    }

    /**
     * Notes the realms a joining player has already been to, so worlds from before the board kept track
     * still offer their quests.
     */
    public static void rememberReachedPlaces(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        QuestBoardSavedData data = getData(server);
        data.markPlaceReached(player.level().dimension().location());
        if (ProgressionService.hasMilestone(player, ArtilianAdvancements.EYE_REALM_TRAVELER)) {
            data.markPlaceReached(EyeRealmDimension.EYE_REALM_LEVEL.location());
        }
        if (ProgressionService.hasMilestone(player, ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER)) {
            data.markPlaceReached(DragonJungleDimension.DRAGON_JUNGLE_LEVEL.location());
        }
        if (ProgressionService.hasMilestone(player, ArtilianAdvancements.THIRD_REALM_TRAVELER)) {
            data.markPlaceReached(ThirdRealmDimension.THIRD_REALM_LEVEL.location());
        }
    }

    public static void onDimensionVisited(ServerPlayer player, ResourceKey<Level> dimension) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        getData(server).markPlaceReached(dimension.location());
        if (EyeRealmDimension.EYE_REALM_LEVEL.equals(dimension)) {
            recordProgress(server, QuestObjectiveType.VISIT_EYE_REALM, 1, player);
        } else if (DragonJungleDimension.DRAGON_JUNGLE_LEVEL.equals(dimension)) {
            recordProgress(server, QuestObjectiveType.VISIT_DRAGON_JUNGLE, 1, player);
        }
    }

    public static void onMechArmOrCoPilotStrike(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            recordProgress(server, QuestObjectiveType.MECH_ARM_STRIKES, 1, player);
        }
    }

    public static void onMechCoPilotAction(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            recordProgress(server, QuestObjectiveType.MECH_COPILOT_TEAMUP, 1, player);
        }
    }
}
