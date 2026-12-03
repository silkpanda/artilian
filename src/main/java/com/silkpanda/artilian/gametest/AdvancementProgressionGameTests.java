package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.BlinkyEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.progression.ArtilianAdvancements.Milestone;
import com.silkpanda.artilian.progression.ProgressionService;
import com.silkpanda.artilian.progression.ProgressionSnapshot;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 7 Stage 3: 20-milestone Artilian advancement tree, custom progression hooks,
 * and Field Guide Progression Tracker snapshot tests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class AdvancementProgressionGameTests {

    @GameTest(template = "empty")
    public static void allTwentyAdvancementsLoadWithValidLangKeysAndParentChain(GameTestHelper helper) {
        List<Milestone> milestones = ArtilianAdvancements.all();
        helper.assertTrue(milestones.size() == 20, "Expected 20 Artilian milestones, found " + milestones.size());

        ServerAdvancementManager manager = helper.getLevel().getServer().getAdvancements();
        JsonObject lang;
        try (InputStream stream = AdvancementProgressionGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }

        for (String uiKey : List.of(
                "gui.artilian.field_guide.progress_tab",
                "gui.artilian.field_guide.guide_tab",
                "gui.artilian.progression.title",
                "gui.artilian.progression.next_adventure",
                "gui.artilian.progression.all_complete",
                "gui.artilian.progression.counter")) {
            helper.assertTrue(lang.has(uiKey), "Missing tracker UI lang key: " + uiKey);
        }

        for (ArtilianAdvancements.Category category : ArtilianAdvancements.Category.values()) {
            helper.assertTrue(lang.has(category.langKey()), "Missing category lang key: " + category.langKey());
        }

        for (Milestone milestone : milestones) {
            AdvancementHolder holder = manager.get(milestone.id());
            helper.assertTrue(holder != null, "Advancement not loaded: " + milestone.id());
            helper.assertTrue(holder.value().display().isPresent(),
                    "Advancement missing DisplayInfo: " + milestone.id());
            if (!milestone.id().equals(ArtilianAdvancements.ROOT)) {
                ResourceLocation parentId = holder.value().parent().orElse(null);
                helper.assertTrue(parentId != null && manager.get(parentId) != null,
                        "Advancement missing valid parent: " + milestone.id());
            }
            helper.assertTrue(lang.has(milestone.titleKey()), "Missing lang key: " + milestone.titleKey());
            helper.assertTrue(lang.has(milestone.descKey()), "Missing lang key: " + milestone.descKey());
            helper.assertTrue(lang.has(milestone.hintKey()), "Missing lang key: " + milestone.hintKey());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void inventoryTriggersGrantRootSunsteelAndTwinStarAdvancements(GameTestHelper helper) {
        ServerPlayer player = newPlayer(helper, "adv-inventory");
        ServerAdvancementManager manager = helper.getLevel().getServer().getAdvancements();

        grantInventoryItem(player, new ItemStack(ArtilianItems.FIELD_GUIDE.get()));
        grantInventoryItem(player, new ItemStack(ArtilianItems.SUNSTEEL_INGOT.get()));
        grantInventoryItem(player, new ItemStack(ArtilianItems.TWIN_STAR_CORE.get()));

        assertDone(helper, player, manager, ArtilianAdvancements.ROOT);
        assertDone(helper, player, manager, ArtilianAdvancements.SUNSTEEL_FORGER);
        assertDone(helper, player, manager, ArtilianAdvancements.TWIN_STAR_LEGEND);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void customMilestonesGrantOnPetCaptureBlinkyLevelingDragonHatchAndFullArmor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = newPlayer(helper, "adv-custom");
        ServerAdvancementManager manager = level.getServer().getAdvancements();

        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        helper.assertTrue(fox != null, "Failed to create CrystalFoxEntity");
        ProgressionService.onPetCaptured(player, fox);
        assertDone(helper, player, manager, ArtilianAdvancements.FIRST_PET);
        helper.assertFalse(isDone(player, manager, ArtilianAdvancements.BLINKY_FRIEND),
                "Capturing Crystal Fox should not grant blinky_friend");

        BlinkyEntity blinky = ArtilianEntities.BLINKY.get().create(level);
        helper.assertTrue(blinky != null, "Failed to create BlinkyEntity");
        ProgressionService.onPetCaptured(player, blinky);
        assertDone(helper, player, manager, ArtilianAdvancements.BLINKY_FRIEND);

        ProgressionService.onPetProgressed(player, 5, 10);
        assertDone(helper, player, manager, ArtilianAdvancements.SOULBOUND_BUDDY);

        BlockPos hatchPos = helper.absolutePos(new BlockPos(2, 2, 2));
        ProgressionService.onDragonHatched(level, hatchPos, player);
        assertDone(helper, player, manager, ArtilianAdvancements.DRAGON_HATCHER);

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.SUNSTEEL_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.SUNSTEEL_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.SUNSTEEL_LEGGINGS.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.SUNSTEEL_BOOTS.get()));
        ProgressionService.checkFullArmorSet(player);
        assertDone(helper, player, manager, ArtilianAdvancements.ARMOR_SET_HERO);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void progressionSnapshotTracksCountsAndSuggestsNextMilestone(GameTestHelper helper) {
        ServerPlayer player = newPlayer(helper, "adv-snapshot");

        ProgressionSnapshot initial = ProgressionService.collectSnapshot(player);
        helper.assertTrue(initial.completedCount() == 0, "Expected 0 completed initially, got " + initial.completedCount());
        helper.assertTrue(initial.totalCount() == 20, "Expected totalCount 20, got " + initial.totalCount());
        helper.assertTrue(ArtilianAdvancements.ROOT.equals(initial.nextSuggestedId()),
                "Expected ROOT as initial nextSuggestedId, got " + initial.nextSuggestedId());

        ProgressionService.grantMilestone(player, ArtilianAdvancements.ROOT);
        ProgressionService.grantMilestone(player, ArtilianAdvancements.SUNSTEEL_FORGER);
        ProgressionSnapshot mid = ProgressionService.collectSnapshot(player);
        helper.assertTrue(mid.completedCount() == 2, "Expected 2 completed, got " + mid.completedCount());
        helper.assertTrue(mid.completedIds().contains(ArtilianAdvancements.ROOT), "Snapshot should contain ROOT");
        helper.assertTrue(mid.completedIds().contains(ArtilianAdvancements.SUNSTEEL_FORGER),
                "Snapshot should contain SUNSTEEL_FORGER");
        helper.assertTrue(ArtilianAdvancements.STARLIGHT_SEEKER.equals(mid.nextSuggestedId()),
                "Expected STARLIGHT_SEEKER as nextSuggestedId, got " + mid.nextSuggestedId());

        for (Milestone milestone : ArtilianAdvancements.all()) {
            ProgressionService.grantMilestone(player, milestone.id());
        }
        ProgressionSnapshot done = ProgressionService.collectSnapshot(player);
        helper.assertTrue(done.completedCount() == 20, "Expected 20 completed, got " + done.completedCount());
        helper.assertTrue(done.nextSuggestedId() == null, "Expected null nextSuggestedId when all complete");
        helper.succeed();
    }

    private static void grantInventoryItem(ServerPlayer player, ItemStack stack) {
        ItemStack copy = stack.copy();
        player.getInventory().add(stack);
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), copy);
    }

    private static boolean isDone(ServerPlayer player, ServerAdvancementManager manager, ResourceLocation id) {
        AdvancementHolder holder = manager.get(id);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static void assertDone(
            GameTestHelper helper, ServerPlayer player, ServerAdvancementManager manager, ResourceLocation id) {
        helper.assertTrue(isDone(player, manager, id), "Expected advancement to be done: " + id);
    }

    private static ServerPlayer newPlayer(GameTestHelper helper, String name) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.getInventory().clearContent();
        ServerAdvancementManager manager = helper.getLevel().getServer().getAdvancements();
        for (Milestone milestone : ArtilianAdvancements.all()) {
            AdvancementHolder holder = manager.get(milestone.id());
            if (holder != null) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
                List<String> completed = new ArrayList<>();
                progress.getCompletedCriteria().forEach(completed::add);
                for (String criterion : completed) {
                    player.getAdvancements().revoke(holder, criterion);
                }
            }
        }
        return player;
    }
}
