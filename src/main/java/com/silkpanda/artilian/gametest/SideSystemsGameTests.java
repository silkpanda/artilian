package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.DragonJungleDimension;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechModuleCatalog;
import com.silkpanda.artilian.mech.MechPartSource;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.progression.ProgressionService;
import com.silkpanda.artilian.quest.QuestBoardSavedData;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.quest.QuestCatalog;
import com.silkpanda.artilian.quest.QuestDefinition;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Phase 11 One Road Step 5: Mech parts, late staves, some evolutions and Quest Board bounties follow the road.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class SideSystemsGameTests {
    private static final ResourceLocation EYE_REALM = EyeRealmDimension.EYE_REALM_LEVEL.location();
    private static final ResourceLocation DRAGON_JUNGLE = DragonJungleDimension.DRAGON_JUNGLE_LEVEL.location();
    private static final ResourceLocation DARK_SKY = ThirdRealmDimension.THIRD_REALM_LEVEL.location();

    /** For tests about what a part does, not about how it is earned. Kits stay locked. */
    public static void unlockAllMechParts(ServerPlayer player) {
        MechHangarData hangar = MechService.getHangar(player);
        MechModuleCatalog.modulesUnlockedBeforePartsWereEarned().forEach(hangar::unlockModule);
    }

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, new Vec3(3.5, 2.0, 3.5));
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    // ---- Mech parts

    @GameTest(template = "empty")
    public static void newPlayersStartWithSunsteelPartsAndCannotFitTheRest(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexNewHangar");
        Set<String> unlocked = MechService.getHangar(alex).getUnlockedModules();
        helper.assertTrue(unlocked.equals(new HashSet<>(MechPartSource.STARTER.parts())),
                "A new player must have only the starter parts, has " + unlocked);
        for (MechSlot slot : MechSlot.values()) {
            helper.assertTrue(unlocked.contains(slot.defaultModuleId()), "The default part must be unlocked: " + slot);
            for (String part : MechModuleCatalog.modulesForSlot(slot)) {
                helper.assertTrue(MechService.tryEquipModule(alex, slot, part) == unlocked.contains(part),
                        "Only unlocked parts may be fitted: " + part);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyMechPartIsEarnedInOnePlaceAndSaysWhere(GameTestHelper helper) {
        JsonObject lang = readLang(helper);
        for (MechSlot slot : MechSlot.values()) {
            for (String part : MechModuleCatalog.modulesForSlot(slot)) {
                int sources = 0;
                for (MechPartSource source : MechPartSource.values()) {
                    if (source.parts().contains(part)) {
                        sources++;
                    }
                }
                helper.assertTrue(sources == 1, part + " must come from exactly 1 place, found " + sources);
            }
        }
        for (MechPartSource source : MechPartSource.values()) {
            helper.assertTrue(lang.has(source.hintKey()), "Missing lang key: " + source.hintKey());
            for (String part : source.parts()) {
                helper.assertTrue(lang.has(MechModuleCatalog.displayKey(part)), "Unknown part: " + part);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void upgradeKitsBringThePartsOfTheirTier(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexKitParts");
        useKit(helper, alex, ArtilianItems.STARLIGHT_MECH_UPGRADE.get(), MechPartSource.STARLIGHT_KIT);
        helper.assertTrue(!MechService.getHangar(alex).isUnlocked(MechArmModules.ARM_PRISMATIC_DRILL),
                "A Starlight kit must not bring Prismatic parts");
        useKit(helper, alex, ArtilianItems.PRISMATIC_MECH_UPGRADE.get(), MechPartSource.PRISMATIC_KIT);
        useKit(helper, alex, ArtilianItems.DRAGONSCALE_MECH_UPGRADE.get(), MechPartSource.DRAGONSCALE_KIT);
        useKit(helper, alex, ArtilianItems.TWIN_STAR_MECH_UPGRADE.get(), MechPartSource.TWIN_STAR_KIT);
        helper.assertTrue(!MechService.getHangar(alex).isUnlocked("eye_realm"),
                "Kits must not bring a realm's parts");
        helper.succeed();
    }

    private static void useKit(GameTestHelper helper, ServerPlayer player, Item kit, MechPartSource source) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(kit));
        kit.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        assertHas(helper, player, source);
    }

    private static void assertHas(GameTestHelper helper, ServerPlayer player, MechPartSource source) {
        for (String part : source.parts()) {
            helper.assertTrue(MechService.getHangar(player).isUnlocked(part), source + " must bring " + part);
        }
    }

    @GameTest(template = "empty")
    public static void reachingARealmBringsItsMechParts(GameTestHelper helper) {
        ServerPlayer steve = spawnTestPlayer(helper, "SteveRealmParts");
        ProgressionService.grantMilestone(steve, ArtilianAdvancements.EYE_REALM_TRAVELER);
        assertHas(helper, steve, MechPartSource.EYE_REALM);
        helper.assertTrue(!MechService.getHangar(steve).isUnlocked("dragon_jungle"),
                "The Eye Realm must not bring Dragon Jungle parts");
        ProgressionService.grantMilestone(steve, ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER);
        assertHas(helper, steve, MechPartSource.DRAGON_JUNGLE);
        helper.succeed();
    }

    /** The owner's promise: nobody loses a part they already had. */
    @GameTest(template = "empty")
    public static void hangarsFromOlderWorldsKeepEveryPart(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CompoundTag old = new MechHangarData().serializeNBT(registries);
        old.remove("PartsAreEarned");
        ListTag shortList = new ListTag();
        shortList.add(StringTag.valueOf("sunsteel_mk1"));
        shortList.add(StringTag.valueOf("prismatic_mk3"));
        old.put("UnlockedModules", shortList);

        MechHangarData loaded = new MechHangarData();
        loaded.deserializeNBT(registries, old);
        for (MechSlot slot : List.of(MechSlot.LEFT_ARM, MechSlot.RIGHT_ARM, MechSlot.LEGS, MechSlot.PAINT)) {
            for (String part : MechModuleCatalog.modulesForSlot(slot)) {
                helper.assertTrue(loaded.isUnlocked(part), "An older world must keep " + part);
            }
        }
        helper.assertTrue(loaded.isUnlocked("prismatic_mk3"), "A saved chassis must stay unlocked");
        helper.assertTrue(!loaded.isUnlocked("twin_star_mk5"), "A chassis nobody earned must stay locked");

        MechHangarData again = new MechHangarData();
        again.deserializeNBT(registries, loaded.serializeNBT(registries));
        helper.assertTrue(again.getUnlockedModules().equals(loaded.getUnlockedModules()),
                "Kept parts must survive the next save");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void savingANewHangarDoesNotUnlockParts(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        MechHangarData fresh = new MechHangarData();
        MechHangarData loaded = new MechHangarData();
        loaded.deserializeNBT(registries, fresh.serializeNBT(registries));
        helper.assertTrue(loaded.getUnlockedModules().equals(fresh.getUnlockedModules()),
                "Saving and loading must not unlock parts, has " + loaded.getUnlockedModules());

        fresh.getLoadout().setModule(MechSlot.LEGS, MechMobility.LEGS_HOVER_JETS);
        loaded.deserializeNBT(registries, fresh.serializeNBT(registries));
        helper.assertTrue(loaded.isUnlocked(MechMobility.LEGS_HOVER_JETS), "A fitted part must stay unlocked");
        helper.succeed();
    }

    // ---- Pets and magic

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void realmPetsNeedTheirRealmMaterialToEvolve(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexRealmEvo");
        Item glass = ArtilianItems.WATCHERGLASS.get();
        Item scale = ArtilianItems.DRAGON_SCALE.get();
        for (EntityType<? extends ArtilianPetEntity> type : List.of(ArtilianEntities.BLINKY.get(),
                ArtilianEntities.SHADOW_WISP.get(), ArtilianEntities.FANGWING.get())) {
            assertNeeds(helper, alex, type, glass, scale);
        }
        for (EntityType<? extends ArtilianPetEntity> type : List.of(ArtilianEntities.EMBER_DRAKE.get(),
                ArtilianEntities.CINDER_CRAG.get())) {
            assertNeeds(helper, alex, type, scale, glass);
        }

        alex.getInventory().clearContent();
        ItemStack stone = new ItemStack(ArtilianItems.EVOLUTION_STONE.get());
        ArtilianPetEntity fox = readyPet(helper, alex, ArtilianEntities.CRYSTAL_FOX.get());
        PetService.tryEvolvePet(alex, fox, stone);
        helper.assertTrue(fox.isEvolved() && stone.isEmpty(), "A Crystal Fox must need only an Evolution Stone");
        helper.succeed();
    }

    private static void assertNeeds(GameTestHelper helper, ServerPlayer owner,
            EntityType<? extends ArtilianPetEntity> type, Item needed, Item other) {
        owner.getInventory().clearContent();
        owner.getInventory().add(new ItemStack(needed, 1));
        owner.getInventory().add(new ItemStack(other, 5));
        ItemStack stone = new ItemStack(ArtilianItems.EVOLUTION_STONE.get());
        ArtilianPetEntity pet = readyPet(helper, owner, type);
        PetService.tryEvolvePet(owner, pet, stone);
        helper.assertTrue(!pet.isEvolved(), type + " must not evolve with 1 " + needed);
        helper.assertTrue(stone.getCount() == 1 && owner.getInventory().countItem(needed) == 1,
                "A refused evolution must not use anything up");

        owner.getInventory().add(new ItemStack(needed, 2));
        PetService.tryEvolvePet(owner, pet, stone);
        helper.assertTrue(pet.isEvolved(), type + " must evolve with 2 " + needed);
        helper.assertTrue(stone.isEmpty() && owner.getInventory().countItem(needed) == 1
                && owner.getInventory().countItem(other) == 5, "Evolving must use 1 stone and 2 " + needed);
        pet.discard();
    }

    private static ArtilianPetEntity readyPet(GameTestHelper helper, ServerPlayer owner,
            EntityType<? extends ArtilianPetEntity> type) {
        ArtilianPetEntity pet = type.create(helper.getLevel());
        Vec3 pos = helper.absoluteVec(new Vec3(5.5, 2.0, 5.5));
        pet.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        pet.setOwner(owner);
        pet.setPetId(UUID.randomUUID());
        helper.getLevel().addFreshEntity(pet);
        pet.setProgression(10, 0, 50);
        return pet;
    }

    @GameTest(template = "empty")
    public static void theLastTwoStavesNeedRealmMaterials(GameTestHelper helper) {
        ItemStack none = ItemStack.EMPTY;
        ItemStack stick = new ItemStack(Items.STICK);
        ItemStack crystal = new ItemStack(ArtilianItems.STARLIGHT_CRYSTAL.get());
        ItemStack lantern = new ItemStack(Items.LANTERN);
        ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
        ItemStack glass = new ItemStack(ArtilianItems.WATCHERGLASS.get());
        ItemStack scale = new ItemStack(ArtilianItems.DRAGON_SCALE.get());
        ItemStack sunsteel = new ItemStack(ArtilianItems.SUNSTEEL_INGOT.get());
        ItemStack amethyst = new ItemStack(Items.AMETHYST_SHARD);

        helper.assertTrue(craft(helper, none, lantern, crystal, none, glass, lantern, stick, none, none)
                .is(ArtilianItems.STARFALL_LANTERN_STAFF.get()), "Watcherglass must make a Starfall Lantern Staff");
        helper.assertTrue(craft(helper, none, lantern, crystal, none, sunsteel, lantern, stick, none, none)
                .isEmpty(), "Sunsteel must no longer make a Starfall Lantern Staff");
        helper.assertTrue(craft(helper, none, pearl, crystal, none, scale, pearl, stick, none, none)
                .is(ArtilianItems.STARLIGHT_VORTEX_STAFF.get()), "A Dragon Scale must make a Starlight Vortex Staff");
        helper.assertTrue(craft(helper, none, pearl, crystal, none, amethyst, pearl, stick, none, none)
                .isEmpty(), "Amethyst must no longer make a Starlight Vortex Staff");
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, ItemStack... grid) {
        ServerLevel level = helper.getLevel();
        CraftingInput input = CraftingInput.of(3, 3, List.of(grid));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    // ---- Quests

    @GameTest(template = "empty")
    public static void boardOffersOnlyQuestsForReachedPlaces(GameTestHelper helper) {
        Set<String> eyeQuests = Set.of("eye_realm_scouts");
        Set<String> jungleQuests = Set.of("jungle_explorers", "dragon_caretaker");
        Set<String> darkSkyQuests = Set.of("lightning_collectors");
        assertOffered(helper, Set.of(), Set.of());
        assertOffered(helper, Set.of(EYE_REALM), eyeQuests);
        assertOffered(helper, Set.of(DRAGON_JUNGLE), jungleQuests);
        assertOffered(helper, Set.of(DARK_SKY), darkSkyQuests);

        for (QuestBoardSavedData.ActiveQuestSlot slot : new QuestBoardSavedData().getSlots()) {
            QuestDefinition def = QuestCatalog.byId(slot.questId());
            helper.assertTrue(def != null && def.place() == null, "A new world must not start with " + slot.questId());
        }
        helper.succeed();
    }

    /** Draws often enough to see every quest, and checks which place-bound ones came up. */
    private static void assertOffered(GameTestHelper helper, Set<ResourceLocation> reached, Set<String> expected) {
        Set<String> placeBound = new HashSet<>();
        Set<ResourceLocation> all = new LinkedHashSet<>();
        for (long seed = 0; seed < 2000; seed++) {
            QuestDefinition def = QuestCatalog.pickNextQuest(seed, Set.of(), reached);
            all.add(def.id());
            if (def.place() != null) {
                placeBound.add(def.id().getPath());
            }
        }
        helper.assertTrue(placeBound.equals(expected),
                "With " + reached + " reached, expected " + expected + " but the board offered " + placeBound);
        helper.assertTrue(all.size() == 11 + expected.size(), "Every other quest must still come up, saw " + all.size());
    }

    @GameTest(template = "empty")
    public static void boardRemembersReachedPlacesIncludingOldTrips(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        QuestBoardSavedData data = new QuestBoardSavedData();
        data.markPlaceReached(DARK_SKY);
        QuestBoardSavedData loaded = QuestBoardSavedData.load(data.save(new CompoundTag(), registries), registries);
        helper.assertTrue(loaded.getReachedPlaces().equals(Set.of(DARK_SKY)),
                "Reached places must survive saving, has " + loaded.getReachedPlaces());

        ServerPlayer alex = spawnTestPlayer(helper, "AlexOldTrips");
        QuestBoardService.onDimensionVisited(alex, ThirdRealmDimension.THIRD_REALM_LEVEL);
        helper.assertTrue(QuestBoardService.getData(helper.getLevel()).getReachedPlaces().contains(DARK_SKY),
                "Walking into the Dark Sky must count as reaching it");
        ProgressionService.grantMilestone(alex, ArtilianAdvancements.EYE_REALM_TRAVELER);
        ProgressionService.grantMilestone(alex, ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER);
        QuestBoardService.rememberReachedPlaces(alex);
        helper.assertTrue(QuestBoardService.getData(helper.getLevel()).getReachedPlaces()
                        .containsAll(Set.of(EYE_REALM, DRAGON_JUNGLE)),
                "Trips from before the board kept track must count when the player joins");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void miningChargedThunderstoneFillsTheDarkSkyQuest(GameTestHelper helper) {
        ServerPlayer steve = spawnTestPlayer(helper, "SteveLightning");
        QuestBoardSavedData data = QuestBoardService.getData(helper.getLevel());
        data.getSlot(0).resetFor(data.allocateInstanceId(), ArtilianMod.id("lightning_collectors"));
        QuestBoardService.onBlockBroken(steve, ArtilianBlocks.THUNDERSTONE.get().defaultBlockState());
        helper.assertTrue(data.getSlot(0).progress() == 0, "Plain Thunderstone must not count");
        QuestBoardService.onBlockBroken(steve, ArtilianBlocks.CHARGED_THUNDERSTONE.get().defaultBlockState());
        helper.assertTrue(data.getSlot(0).progress() == 1, "Charged Thunderstone must count");
        helper.succeed();
    }

    private static JsonObject readLang(GameTestHelper helper) {
        try (InputStream stream = SideSystemsGameTests.class.getClassLoader()
                .getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing generated en_us.json");
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read en_us.json", e);
        }
    }
}
