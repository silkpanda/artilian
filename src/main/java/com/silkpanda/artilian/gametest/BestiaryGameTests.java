package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.bestiary.BestiaryCatalog;
import com.silkpanda.artilian.bestiary.BestiaryCategory;
import com.silkpanda.artilian.bestiary.BestiaryData;
import com.silkpanda.artilian.bestiary.BestiaryService;
import com.silkpanda.artilian.bestiary.DiscoveryStatus;
import com.silkpanda.artilian.boss.CrystalColossusEntity;
import com.silkpanda.artilian.dragon.DragonEggBlock;
import com.silkpanda.artilian.enemy.PeeperEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.ElementalMob;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Phase 7 Stage 4: Bestiary & Pet-Dex Discovery Log GameTests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class BestiaryGameTests {

    @GameTest(template = "empty")
    public static void allThirtyOneEntriesHaveValidEntitiesIconsElementsAndLangKeys(GameTestHelper helper) {
        List<BestiaryCatalog.Entry> entries = BestiaryCatalog.all();
        helper.assertTrue(entries.size() == 31, "Expected 31 Bestiary entries, found " + entries.size());
        helper.assertTrue(BestiaryCatalog.byCategory(BestiaryCategory.PETS).size() == 18, "Expected 18 pets");
        helper.assertTrue(BestiaryCatalog.byCategory(BestiaryCategory.MOBS).size() == 6, "Expected 6 mobs");
        helper.assertTrue(BestiaryCatalog.byCategory(BestiaryCategory.DRAGONS).size() == 3, "Expected 3 dragons");
        helper.assertTrue(BestiaryCatalog.byCategory(BestiaryCategory.BOSSES).size() == 4, "Expected 4 bosses");

        JsonObject lang;
        try (InputStream stream = BestiaryGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }

        for (String uiKey : List.of(
                "gui.artilian.field_guide.bestiary_tab",
                "gui.artilian.bestiary.title",
                "gui.artilian.bestiary.all",
                "gui.artilian.bestiary.counter",
                "gui.artilian.bestiary.unknown",
                "gui.artilian.bestiary.undiscovered_hint",
                "gui.artilian.bestiary.elements",
                "gui.artilian.bestiary.all_types",
                "gui.artilian.bestiary.strong_vs",
                "gui.artilian.bestiary.weak_vs",
                "gui.artilian.bestiary.none",
                "gui.artilian.bestiary.habitat",
                "gui.artilian.bestiary.taming",
                "gui.artilian.bestiary.taming_pet",
                "gui.artilian.bestiary.taming_dragonling",
                "gui.artilian.bestiary.status.undiscovered",
                "gui.artilian.bestiary.status.seen",
                "gui.artilian.bestiary.status.mastered_pet",
                "gui.artilian.bestiary.status.mastered_enemy",
                "gui.artilian.bestiary.back",
                "message.artilian.bestiary.discovered",
                "message.artilian.bestiary.mastered")) {
            helper.assertTrue(lang.has(uiKey), "Missing Bestiary UI/message lang key: " + uiKey);
        }

        for (BestiaryCategory category : BestiaryCategory.values()) {
            helper.assertTrue(lang.has(category.langKey()), "Missing category lang key: " + category.langKey());
        }

        ServerLevel level = helper.getLevel();
        for (BestiaryCatalog.Entry entry : entries) {
            helper.assertTrue(entry.iconItem().get() != Items.AIR, "Missing icon item for " + entry.id());
            helper.assertTrue(lang.has(entry.nameKey()), "Missing name lang key: " + entry.nameKey());
            helper.assertTrue(lang.has(entry.habitatKey()), "Missing habitat lang key: " + entry.habitatKey());
            helper.assertTrue(lang.has(entry.tipKey()), "Missing tip lang key: " + entry.tipKey());

            Entity entity = entry.entityType().get().create(level);
            helper.assertTrue(entity instanceof ElementalMob, "Expected ElementalMob for " + entry.id());
            ElementalMob elemental = (ElementalMob) entity;
            helper.assertTrue(elemental.getPrimaryElement() == entry.primaryElement(),
                    "Primary element mismatch for " + entry.id());
            helper.assertTrue(elemental.getSecondaryElement().equals(entry.secondaryElement()),
                    "Secondary element mismatch for " + entry.id());
            helper.assertTrue(elemental.isAllTypes() == entry.allTypes(),
                    "All-types mismatch for " + entry.id());
            entity.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void nearbyScanDiscoversCreaturesAndCaptureOrDefeatUpgradesToMastered(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(2, 2, 2));
        player.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);

        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        PeeperEntity peeper = ArtilianEntities.PEEPER.get().create(level);
        helper.assertTrue(fox != null && peeper != null, "Failed to create test entities");
        fox.moveTo(origin.getX() + 3.0, origin.getY(), origin.getZ() + 0.5);
        peeper.moveTo(origin.getX() - 3.0, origin.getY(), origin.getZ() + 0.5);
        level.addFreshEntity(fox);
        level.addFreshEntity(peeper);

        BestiaryService.scanNearbyCreatures(player);

        BestiaryData data = BestiaryData.get(player);
        helper.assertTrue(data.statusOf(ArtilianMod.id("crystal_fox")) == DiscoveryStatus.SEEN,
                "Nearby Crystal Fox should be SEEN after scan");
        helper.assertTrue(data.statusOf(ArtilianMod.id("peeper")) == DiscoveryStatus.SEEN,
                "Nearby Peeper should be SEEN after scan");

        // Capture Crystal Fox -> MASTERED (monotonic)
        fox.addAffinity(100);
        PetService.tryCapturePet(player, fox, new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get()));
        helper.assertTrue(data.statusOf(ArtilianMod.id("crystal_fox")) == DiscoveryStatus.MASTERED,
                "Captured Crystal Fox should be MASTERED");

        // Defeat Peeper -> MASTERED
        BestiaryService.onEntityDefeated(player, peeper);
        helper.assertTrue(data.statusOf(ArtilianMod.id("peeper")) == DiscoveryStatus.MASTERED,
                "Defeated Peeper should be MASTERED");

        // Monotonic guard: SEEN cannot downgrade MASTERED
        helper.assertFalse(data.record(ArtilianMod.id("crystal_fox"), DiscoveryStatus.SEEN),
                "SEEN must not downgrade MASTERED");
        helper.assertTrue(data.statusOf(ArtilianMod.id("crystal_fox")) == DiscoveryStatus.MASTERED,
                "Crystal Fox must remain MASTERED");

        peeper.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bossDefeatCreditsNearbyCoopPlayersAndDragonHatchRecordsSeen(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer killer = helper.makeMockServerPlayerInLevel();
        ServerPlayer coopAlly = helper.makeMockServerPlayerInLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(4, 2, 4));
        killer.moveTo(origin.getX(), origin.getY(), origin.getZ());
        coopAlly.moveTo(origin.getX() + 10.0, origin.getY(), origin.getZ());

        CrystalColossusEntity boss = ArtilianEntities.CRYSTAL_COLOSSUS.get().create(level);
        helper.assertTrue(boss != null, "Failed to create CrystalColossusEntity");
        boss.moveTo(origin.getX() + 2.0, origin.getY(), origin.getZ());
        level.addFreshEntity(boss);

        BestiaryService.onEntityDefeated(killer, boss);
        helper.assertTrue(BestiaryData.get(killer).statusOf(ArtilianMod.id("crystal_colossus")) == DiscoveryStatus.MASTERED,
                "Killer should master boss");
        helper.assertTrue(BestiaryData.get(coopAlly).statusOf(ArtilianMod.id("crystal_colossus")) == DiscoveryStatus.MASTERED,
                "Nearby co-op ally should also master boss");

        BlockPos eggPos = origin.above();
        level.setBlock(eggPos, ArtilianBlocks.CANOPY_WYVERN_EGG.get().defaultBlockState(), 3);
        DragonEggBlock egg = (DragonEggBlock) ArtilianBlocks.CANOPY_WYVERN_EGG.get();
        var dragonling = egg.hatchEgg(level, eggPos, killer);
        helper.assertTrue(dragonling != null, "Expected dragonling to hatch");
        helper.assertTrue(BestiaryData.get(killer).statusOf(ArtilianMod.id("canopy_dragonling")) == DiscoveryStatus.SEEN,
                "Hatcher should discover Canopy Dragonling");
        helper.assertTrue(BestiaryData.get(coopAlly).statusOf(ArtilianMod.id("canopy_dragonling")) == DiscoveryStatus.SEEN,
                "Nearby co-op ally should discover hatched Canopy Dragonling");

        dragonling.discard();
        boss.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bestiaryDataSurvivesSaveLoadAndDeathCopy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BestiaryData data = BestiaryData.get(player);
        data.record(ArtilianMod.id("crystal_fox"), DiscoveryStatus.MASTERED);
        data.record(ArtilianMod.id("peeper"), DiscoveryStatus.SEEN);

        CompoundTag saved = data.serializeNBT(level.registryAccess());
        BestiaryData reloaded = new BestiaryData();
        reloaded.deserializeNBT(level.registryAccess(), saved);

        helper.assertTrue(reloaded.statusOf(ArtilianMod.id("crystal_fox")) == DiscoveryStatus.MASTERED,
                "MASTERED status should survive NBT save/load");
        helper.assertTrue(reloaded.statusOf(ArtilianMod.id("peeper")) == DiscoveryStatus.SEEN,
                "SEEN status should survive NBT save/load");

        ServerPlayer respawned = new FakePlayer(level, player.getGameProfile());
        respawned.restoreFrom(player, false);
        helper.assertTrue(BestiaryData.get(respawned).statusOf(ArtilianMod.id("crystal_fox")) == DiscoveryStatus.MASTERED,
                "MASTERED status must survive player death via copyOnDeath");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void elementalMatchupsReflectPetElementTable(GameTestHelper helper) {
        BestiaryCatalog.Entry cinderRaider = BestiaryCatalog.byId(ArtilianMod.id("cinder_raider")).orElseThrow();
        List<PetElement> weaknesses = BestiaryCatalog.weakAgainst(cinderRaider);
        helper.assertTrue(weaknesses.contains(PetElement.WATER),
                "Fire/Earth Cinder Raider should be weak to Water");
        helper.assertFalse(weaknesses.contains(PetElement.ELECTRIC),
                "Fire/Earth Cinder Raider should not be weak to Electric");

        BestiaryCatalog.Entry prismling = BestiaryCatalog.byId(ArtilianMod.id("prismling")).orElseThrow();
        helper.assertTrue(BestiaryCatalog.strongAgainst(prismling).isEmpty(),
                "All-types Prismling should return empty strongAgainst list");
        helper.assertTrue(BestiaryCatalog.weakAgainst(prismling).isEmpty(),
                "All-types Prismling should return empty weakAgainst list");
        helper.succeed();
    }
}
