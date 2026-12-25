package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.guide.FieldGuideContent;
import com.silkpanda.artilian.guide.FieldGuideContent.GuideChapter;
import com.silkpanda.artilian.guide.FieldGuideContent.GuidePage;
import com.silkpanda.artilian.guide.FieldGuideData;
import com.silkpanda.artilian.guide.FieldGuideService;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/** Phase 7 Stage 1: Artilian Field Guide starter grant, persistence, recipe, and content completeness. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class FieldGuideGameTests {

    @GameTest(template = "empty")
    public static void firstLoginGrantsFieldGuideOnceAndSecondLoginDoesNotDuplicate(GameTestHelper helper) {
        ServerPlayer player = newPlayer(helper, "guide-first-login");

        boolean first = FieldGuideService.handleLogin(player);
        helper.assertTrue(first, "First login should grant the Artilian Field Guide");
        helper.assertTrue(FieldGuideService.hasGuide(player), "Player should have Field Guide after first login");
        helper.assertTrue(FieldGuideData.get(player).isStarterGuideGranted(), "Starter guide flag should be set");

        int countAfterFirst = countGuides(player);
        helper.assertTrue(countAfterFirst == 1, "Expected 1 Field Guide after first login, found " + countAfterFirst);

        boolean second = FieldGuideService.handleLogin(player);
        helper.assertFalse(second, "Second login must not grant a duplicate Field Guide");
        int countAfterSecond = countGuides(player);
        helper.assertTrue(countAfterSecond == 1, "Expected 1 Field Guide after second login, found " + countAfterSecond);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fieldGuideDataSurvivesSaveLoadAndDeathCopy(GameTestHelper helper) {
        FieldGuideData saved = new FieldGuideData();
        saved.setStarterGuideGranted(true);
        CompoundTag tag = saved.serializeNBT(helper.getLevel().registryAccess());

        FieldGuideData loaded = new FieldGuideData();
        loaded.deserializeNBT(helper.getLevel().registryAccess(), tag);
        helper.assertTrue(loaded.isStarterGuideGranted(), "StarterGuideGranted flag must survive NBT save/load");

        ServerPlayer beforeDeath = newPlayer(helper, "guide-respawn");
        FieldGuideData.get(beforeDeath).setStarterGuideGranted(true);
        ServerPlayer respawned = new FakePlayer(helper.getLevel(), beforeDeath.getGameProfile());
        respawned.restoreFrom(beforeDeath, false);

        helper.assertTrue(FieldGuideData.get(respawned).isStarterGuideGranted(),
                "StarterGuideGranted flag must survive player death via copyOnDeath");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fieldGuideRecipeAndItemTextureExist(GameTestHelper helper) {
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(ArtilianMod.MODID, "field_guide");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(recipeId).isPresent(),
                "Missing crafting recipe: " + recipeId);

        try (InputStream stream = FieldGuideGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/textures/item/field_guide.png")) {
            helper.assertTrue(stream != null, "Missing item texture: assets/artilian/textures/item/field_guide.png");
        } catch (IOException e) {
            helper.fail("Failed reading field_guide.png: " + e.getMessage());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fieldGuideChaptersPagesShowcaseItemsAndLangKeysComplete(GameTestHelper helper) {
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        helper.assertTrue(chapters.size() == 8, "Expected 8 Field Guide chapters, found " + chapters.size());

        JsonObject lang;
        try (InputStream stream = FieldGuideGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }

        for (String uiKey : List.of(
                "item.artilian.field_guide",
                "item.artilian.field_guide.tooltip",
                "gui.artilian.field_guide.title",
                "gui.artilian.field_guide.prev",
                "gui.artilian.field_guide.next",
                "gui.artilian.field_guide.done",
                "gui.artilian.field_guide.page_counter",
                "gui.artilian.field_guide.tip_prefix")) {
            assertLangKey(helper, lang, uiKey);
        }

        int totalPages = 0;
        for (GuideChapter chapter : chapters) {
            assertLangKey(helper, lang, chapter.titleKey());
            Item icon = chapter.iconItem().get();
            helper.assertTrue(icon != Items.AIR, "Chapter icon must not be AIR: " + chapter.id());
            helper.assertFalse(chapter.pages().isEmpty(), "Chapter must have at least 1 page: " + chapter.id());

            for (GuidePage page : chapter.pages()) {
                totalPages++;
                assertLangKey(helper, lang, page.titleKey());
                assertLangKey(helper, lang, page.summaryKey());
                helper.assertTrue(page.bulletKeys().size() == 3, "Expected 3 bullets on page: " + page.id());
                for (String bulletKey : page.bulletKeys()) {
                    assertLangKey(helper, lang, bulletKey);
                }
                assertLangKey(helper, lang, page.tipKey());
                helper.assertFalse(page.showcaseItems().isEmpty(), "Page must have showcase items: " + page.id());
                for (Supplier<Item> supplier : page.showcaseItems()) {
                    helper.assertTrue(supplier.get() != Items.AIR, "Showcase item must not be AIR on page: " + page.id());
                }
            }
        }
        helper.assertTrue(totalPages == 28, "Expected 28 Field Guide pages, found " + totalPages);
        helper.succeed();
    }

    /** The guide must use the names players see in the game, so a renamed or made-up place fails here. */
    @GameTest(template = "empty")
    public static void fieldGuideUsesTheNamesPlayersSeeInTheGame(GameTestHelper helper) {
        JsonObject lang;
        try (InputStream stream = FieldGuideGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }

        List<String> problems = new ArrayList<>();
        String altar = ArtilianBlocks.BOSS_ALTAR.get().getDescriptionId();
        expectNames(lang, problems, "guide.artilian.page.crystal_colossus", ArtilianItems.COLOSSUS_HEART.get().getDescriptionId(), altar);
        expectNames(lang, problems, "guide.artilian.page.captain_brimstone", ArtilianItems.BRIMSTONE_COMPASS.get().getDescriptionId(), altar);
        expectNames(lang, problems, "guide.artilian.page.great_all_seer", ArtilianItems.OCULAR_KEY.get().getDescriptionId(), altar,
                ArtilianBlocks.GAZE_STONE.get().getDescriptionId());
        expectNames(lang, problems, "guide.artilian.page.embercrown_twin_star", ArtilianItems.PRIMAL_DRAGON_CREST.get().getDescriptionId(), altar);
        expectNames(lang, problems, "progression.artilian.hint.colossus_vanquisher", ArtilianItems.COLOSSUS_HEART.get().getDescriptionId(), altar);
        expectNames(lang, problems, "progression.artilian.hint.brimstone_breaker", ArtilianItems.BRIMSTONE_COMPASS.get().getDescriptionId(), altar);
        expectNames(lang, problems, "progression.artilian.hint.all_seer_defeated", ArtilianItems.OCULAR_KEY.get().getDescriptionId(), altar,
                ArtilianBlocks.GAZE_STONE.get().getDescriptionId());
        expectNames(lang, problems, "progression.artilian.hint.sovereign_slayer", ArtilianItems.PRIMAL_DRAGON_CREST.get().getDescriptionId(), altar);
        for (String boss : List.of("crystal_colossus", "captain_brimstone", "great_all_seer", "embercrown_sovereign")) {
            expectNames(lang, problems, "bestiary.artilian.habitat." + boss, altar);
        }
        expectNames(lang, problems, "bestiary.artilian.habitat.great_all_seer", "biome.artilian.eye_realm");
        expectNames(lang, problems, "bestiary.artilian.habitat.embercrown_sovereign", "biome.artilian.dragon_jungle");
        expectNames(lang, problems, "progression.artilian.hint.all_seer_defeated", "biome.artilian.eye_realm");
        expectNames(lang, problems, "progression.artilian.hint.sovereign_slayer", "biome.artilian.dragon_jungle");
        expectNames(lang, problems, "guide.artilian.page.overworld_biomes",
                "biome.artilian.crystal_canopy_woods", "biome.artilian.emberbloom_meadows", "biome.artilian.starlight_highlands");
        expectNames(lang, problems, "guide.artilian.page.eye_portal_blinky",
                ArtilianBlocks.STARLIGHT_SLATE.get().getDescriptionId(), ArtilianItems.GAZING_EYE.get().getDescriptionId(),
                ArtilianItems.PRISM_CORE.get().getDescriptionId());
        expectNames(lang, problems, "guide.artilian.page.dragon_portal_hatchlings",
                "block.minecraft.nether_portal", ArtilianItems.BRIMSTONE_DOUBLOON.get().getDescriptionId());
        expectNames(lang, problems, "progression.artilian.hint.eye_realm_traveler",
                ArtilianItems.GAZING_EYE.get().getDescriptionId(), ArtilianItems.PRISM_CORE.get().getDescriptionId());
        expectNames(lang, problems, "progression.artilian.hint.dragon_jungle_traveler",
                "block.minecraft.nether_portal", ArtilianItems.BRIMSTONE_DOUBLOON.get().getDescriptionId());
        expectNames(lang, problems, "guide.artilian.page.third_realm_portal.title", "biome.artilian.third_realm");
        expectNames(lang, problems, ArtilianBlocks.THIRD_REALM_PORTAL.get().getDescriptionId(), "biome.artilian.third_realm");
        expectNames(lang, problems, "advancement.artilian.third_realm_traveler", "biome.artilian.third_realm");

        helper.assertTrue(problems.isEmpty(), problems.size() + " wrong names in the Field Guide text, starting with: "
                + String.join("; ", problems.subList(0, Math.min(5, problems.size()))));
        helper.succeed();
    }

    /** Checks that the text under {@code keyPrefix} (one key, or a page's keys together) contains each name. */
    private static void expectNames(JsonObject lang, List<String> problems, String keyPrefix, String... nameKeys) {
        StringBuilder text = new StringBuilder();
        for (String key : lang.keySet()) {
            if (key.equals(keyPrefix) || key.startsWith(keyPrefix + ".")) {
                text.append(lang.get(key).getAsString()).append('\n');
            }
        }
        for (String nameKey : nameKeys) {
            String name = lang.has(nameKey) ? lang.get(nameKey).getAsString() : Component.translatable(nameKey).getString();
            if (!text.toString().contains(name)) {
                problems.add(keyPrefix + " never says \"" + name + "\"");
            }
        }
    }

    private static void assertLangKey(GameTestHelper helper, JsonObject lang, String key) {
        helper.assertTrue(lang.has(key) && !lang.get(key).getAsString().isBlank(),
                "Missing or blank Field Guide lang key: " + key);
    }

    private static ServerPlayer newPlayer(GameTestHelper helper, String name) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
    }

    private static int countGuides(ServerPlayer player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ArtilianItems.FIELD_GUIDE.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
