package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.quest.QuestBoardSavedData;
import com.silkpanda.artilian.quest.QuestBoardSavedData.ActiveQuestSlot;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.quest.QuestCatalog;
import com.silkpanda.artilian.quest.QuestDefinition;
import com.silkpanda.artilian.quest.QuestObjectiveType;
import com.silkpanda.artilian.quest.QuestReward;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Phase 7 Stage 5: Co-op Quest Board GameTests and {@code P7-02} Security Gate probes.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class QuestBoardGameTests {

    @GameTest(template = "empty")
    public static void allTwelveQuestsHaveValidIconsRewardsAndLangKeys(GameTestHelper helper) {
        List<QuestDefinition> quests = QuestCatalog.all();
        helper.assertTrue(quests.size() == 12, "Expected 12 quests, found " + quests.size());

        JsonObject lang;
        try (InputStream stream = QuestBoardGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed to read en_us.json: " + e.getMessage());
            return;
        }

        Set<ResourceLocation> ids = new HashSet<>();
        for (QuestDefinition def : quests) {
            helper.assertTrue(ids.add(def.id()), "Duplicate quest ID: " + def.id());
            helper.assertTrue(def.targetCount() > 0, "Quest target must be positive: " + def.id());
            helper.assertTrue(!new ItemStack(def.iconItem().get()).isEmpty(), "Empty icon for " + def.id());
            helper.assertTrue(!def.rewards().isEmpty(), "No rewards for " + def.id());
            for (QuestReward reward : def.rewards()) {
                helper.assertTrue(!reward.createStack().isEmpty(), "Empty reward stack for " + def.id());
            }
            helper.assertTrue(lang.has(def.titleKey()), "Missing lang key: " + def.titleKey());
            helper.assertTrue(lang.has(def.descriptionKey()), "Missing lang key: " + def.descriptionKey());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void coopProgressSharedAcrossPlayersAndCompletesQuest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = helper.makeMockServerPlayerInLevel();
        ServerPlayer steve = helper.makeMockServerPlayerInLevel();

        QuestBoardSavedData data = QuestBoardService.getData(level);
        ActiveQuestSlot slot0 = data.getSlot(0);
        ResourceLocation sunsteelMiner = ArtilianMod.id("sunsteel_miner");
        long instanceId = data.allocateInstanceId();
        slot0.resetFor(instanceId, sunsteelMiner);
        data.setDirty();

        // Alex mines 3 Sunsteel Ore, Steve mines 3 Sunsteel Ore -> shared 6/6 completion
        for (int i = 0; i < 3; i++) {
            QuestBoardService.onBlockBroken(alex, ArtilianBlocks.SUNSTEEL_ORE.get().defaultBlockState());
            QuestBoardService.onBlockBroken(steve, ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE.get().defaultBlockState());
        }

        helper.assertTrue(slot0.progress() == 6, "Expected shared progress 6, got " + slot0.progress());

        int alexTreatsBefore = countItem(alex, ArtilianItems.BIOME_TREAT.get());
        int steveTreatsBefore = countItem(steve, ArtilianItems.BIOME_TREAT.get());

        boolean alexClaimed = QuestBoardService.tryClaimReward(alex, 0, instanceId);
        boolean steveClaimed = QuestBoardService.tryClaimReward(steve, 0, instanceId);

        helper.assertTrue(alexClaimed, "Alex should claim completed co-op quest");
        helper.assertTrue(steveClaimed, "Steve should claim his own reward for the same co-op quest");
        helper.assertTrue(countItem(alex, ArtilianItems.BIOME_TREAT.get()) == alexTreatsBefore + 3,
                "Alex should receive 3 Biome Treats");
        helper.assertTrue(countItem(steve, ArtilianItems.BIOME_TREAT.get()) == steveTreatsBefore + 3,
                "Steve should receive 3 Biome Treats");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p7_02_claimValidationPreventsUncompletedDuplicateStaleAndSpectatorClaims(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();

        QuestBoardSavedData data = QuestBoardService.getData(level);
        ActiveQuestSlot slot1 = data.getSlot(1);
        long instanceId = data.allocateInstanceId();
        slot1.resetFor(instanceId, ArtilianMod.id("starlight_seeker"));
        data.setDirty();

        int treatsBefore = countItem(player, ArtilianItems.BIOME_TREAT.get());

        // 1. Uncompleted claim rejected
        boolean uncompletedClaim = QuestBoardService.tryClaimReward(player, 1, instanceId);
        helper.assertTrue(!uncompletedClaim, "EXPLOITED P7-02: uncompleted quest claim succeeded");
        helper.assertTrue(countItem(player, ArtilianItems.BIOME_TREAT.get()) == treatsBefore,
                "EXPLOITED P7-02: uncompleted claim granted items");

        // Complete the quest
        QuestBoardService.recordProgress(level.getServer(), QuestObjectiveType.MINE_STARLIGHT, 4, player);
        helper.assertTrue(slot1.progress() == 4, "Expected starlight_seeker progress 4");

        // 2. Stale/forged instanceId rejected
        boolean staleClaim = QuestBoardService.tryClaimReward(player, 1, instanceId + 999L);
        helper.assertTrue(!staleClaim, "EXPLOITED P7-02: stale instanceId claim succeeded");

        // 3. Spectator claim rejected
        ServerPlayer spectator = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "QuestSpectator")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        boolean spectatorClaim = QuestBoardService.tryClaimReward(spectator, 1, instanceId);
        helper.assertTrue(!spectatorClaim, "EXPLOITED P7-02: spectator claim succeeded");

        // 4. First valid claim succeeds
        boolean firstClaim = QuestBoardService.tryClaimReward(player, 1, instanceId);
        helper.assertTrue(firstClaim, "Expected first valid claim to succeed");
        helper.assertTrue(countItem(player, ArtilianItems.BIOME_TREAT.get()) == treatsBefore + 4,
                "Expected 4 Biome Treats from starlight_seeker");

        // 5. Duplicate claim for the same instanceId rejected
        boolean duplicateClaim = QuestBoardService.tryClaimReward(player, 1, instanceId);
        helper.assertTrue(!duplicateClaim, "EXPLOITED P7-02: duplicate claim for same instanceId succeeded");
        helper.assertTrue(countItem(player, ArtilianItems.BIOME_TREAT.get()) == treatsBefore + 4,
                "EXPLOITED P7-02: duplicate claim granted extra items");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void questBoardSavedDataSurvivesSaveAndReload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        QuestBoardSavedData original = new QuestBoardSavedData();
        UUID samplePlayer = UUID.randomUUID();
        ActiveQuestSlot slot0 = original.getSlot(0);
        long id0 = original.allocateInstanceId();
        slot0.resetFor(id0, ArtilianMod.id("treat_time"));
        slot0.setProgress(3);
        slot0.claimedBy().add(samplePlayer);
        original.incrementTotalCompletedCount();
        original.setLastManualRefreshTick(1234L);

        CompoundTag saved = original.save(new CompoundTag(), level.registryAccess());
        QuestBoardSavedData loaded = QuestBoardSavedData.load(saved, level.registryAccess());

        helper.assertTrue(loaded.getTotalCompletedCount() == 1, "Expected TotalCompleted = 1");
        helper.assertTrue(loaded.getLastManualRefreshTick() == 1234L, "Expected LastRefreshTick = 1234");
        ActiveQuestSlot loadedSlot0 = loaded.getSlot(0);
        helper.assertTrue(loadedSlot0.instanceId() == id0, "Expected preserved instanceId");
        helper.assertTrue(ArtilianMod.id("treat_time").equals(loadedSlot0.questId()), "Expected preserved questId");
        helper.assertTrue(loadedSlot0.progress() == 3, "Expected preserved progress 3");
        helper.assertTrue(loadedSlot0.claimedBy().contains(samplePlayer), "Expected preserved claimedBy UUID");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void refreshRotatesToFreshNonDuplicateQuestAndRespectsCooldown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();

        QuestBoardSavedData data = QuestBoardService.getData(level);
        data.getSlot(0).resetFor(data.allocateInstanceId(), ArtilianMod.id("sunsteel_miner"));
        data.getSlot(1).resetFor(data.allocateInstanceId(), ArtilianMod.id("starlight_seeker"));
        data.getSlot(2).resetFor(data.allocateInstanceId(), ArtilianMod.id("treat_time"));
        data.setLastManualRefreshTick(level.getServer().overworld().getGameTime() - QuestBoardService.MANUAL_REFRESH_COOLDOWN_TICKS - 5);

        long oldId = data.getSlot(2).instanceId();
        ResourceLocation oldQuest = data.getSlot(2).questId();

        // First manual refresh succeeds
        boolean firstRefresh = QuestBoardService.tryRefreshSlot(player, 2, oldId);
        helper.assertTrue(firstRefresh, "First manual refresh should succeed");
        long newId = data.getSlot(2).instanceId();
        ResourceLocation newQuest = data.getSlot(2).questId();
        helper.assertTrue(newId != oldId, "Instance ID must increment on refresh");
        helper.assertTrue(!newQuest.equals(oldQuest), "Refreshed quest must differ from old quest");
        helper.assertTrue(!newQuest.equals(data.getSlot(0).questId()) && !newQuest.equals(data.getSlot(1).questId()),
                "Refreshed quest must not duplicate other active slots");

        // Immediate second manual refresh on incomplete slot is blocked by cooldown
        boolean cooldownBlocked = QuestBoardService.tryRefreshSlot(player, 2, newId);
        helper.assertTrue(!cooldownBlocked, "Immediate second manual refresh should be blocked by cooldown");

        // Completed + claimed slot bypasses cooldown
        QuestDefinition def = QuestCatalog.byId(newQuest);
        helper.assertTrue(def != null, "Missing QuestDefinition");
        data.getSlot(2).setProgress(def.targetCount());
        data.getSlot(2).claimedBy().add(player.getUUID());
        boolean postClaimRefresh = QuestBoardService.tryRefreshSlot(player, 2, newId);
        helper.assertTrue(postClaimRefresh, "Completed & claimed slot should rotate immediately without cooldown");
        helper.succeed();
    }

    private static int countItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
