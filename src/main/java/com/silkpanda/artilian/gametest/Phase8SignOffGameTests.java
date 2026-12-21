package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.DragonMount;
import com.silkpanda.artilian.pet.PetBattleArenaBlockEntity;
import com.silkpanda.artilian.pet.PetEvolution;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSparringService;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** Phase 8 Stage 5: Art pass, full 18-pet evolution/mount coverage, and 1.3.0 checkpoint sign-off. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class Phase8SignOffGameTests {

    @GameTest(template = "empty")
    public static void phase8ArtAssetsRecipesLangAndFullRosterCoverage(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (String recipeId : List.of(
                "evolution_shard", "evolution_stone", "dragon_saddle", "pet_battle_arena")) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ArtilianMod.MODID, recipeId);
            helper.assertTrue(recipes.byKey(id).isPresent(), "Missing Phase 8 crafting recipe: " + id);
        }

        for (String texture : List.of(
                "assets/artilian/textures/item/evolution_shard.png",
                "assets/artilian/textures/item/evolution_stone.png",
                "assets/artilian/textures/item/dragon_saddle.png",
                "assets/artilian/textures/block/pet_battle_arena_top.png",
                "assets/artilian/textures/block/pet_battle_arena_side.png",
                "assets/artilian/textures/block/pet_battle_arena_bottom.png")) {
            assertResourceExists(helper, texture);
        }

        JsonObject lang = loadJsonObject(helper, "assets/artilian/lang/en_us.json");

        List<EntityType<?>> allPets = List.of(
                ArtilianEntities.CRYSTAL_FOX.get(),
                ArtilianEntities.EMBER_DRAKE.get(),
                ArtilianEntities.ZAPHOX.get(),
                ArtilianEntities.GALECORN.get(),
                ArtilianEntities.PEEPKIN.get(),
                ArtilianEntities.PRISMLING.get(),
                ArtilianEntities.FLURRYWING.get(),
                ArtilianEntities.FROGDUCK.get(),
                ArtilianEntities.ZAPKIN.get(),
                ArtilianEntities.SUNBEAM.get(),
                ArtilianEntities.SHADOW_WISP.get(),
                ArtilianEntities.CINDER_CRAG.get(),
                ArtilianEntities.BLINKY.get(),
                ArtilianEntities.CANOPY_DRAGONLING.get(),
                ArtilianEntities.AMBER_DRAGONLING.get(),
                ArtilianEntities.STORM_DRAGONLING.get(),
                ArtilianEntities.FANGWING.get(),
                ArtilianEntities.VINER.get()
        );

        int evolvedCount = 0;
        int mountCount = 0;
        for (EntityType<?> petType : allPets) {
            boolean isDragon = petType == ArtilianEntities.CANOPY_DRAGONLING.get()
                    || petType == ArtilianEntities.AMBER_DRAGONLING.get()
                    || petType == ArtilianEntities.STORM_DRAGONLING.get();
            if (isDragon) {
                helper.assertTrue(DragonMount.isDragonMountSpecies(petType),
                        "Expected dragonling to be a mount species: " + petType.getDescriptionId());
                helper.assertFalse(PetEvolution.canSpeciesEvolve(petType),
                        "Dragonlings must not evolve via Evolution Stone: " + petType.getDescriptionId());
                DragonMount.Spec spec = DragonMount.specFor(petType).orElseThrow();
                assertAssetBundle(helper, spec.adultGeo(), spec.adultTexture(), spec.adultAnimation());
                assertLangKey(helper, lang, spec.adultNameKey());
                mountCount++;
            } else {
                helper.assertTrue(PetEvolution.canSpeciesEvolve(petType),
                        "Expected non-dragon pet to have an evolved form: " + petType.getDescriptionId());
                helper.assertFalse(DragonMount.isDragonMountSpecies(petType),
                        "Non-dragon pet must not be a dragon mount species: " + petType.getDescriptionId());
                PetEvolution.Spec spec = PetEvolution.specFor(petType).orElseThrow();
                assertAssetBundle(helper, spec.evolvedGeo(), spec.evolvedTexture(), spec.evolvedAnimation());
                assertLangKey(helper, lang, spec.evolvedNameKey());
                evolvedCount++;
            }
        }
        helper.assertTrue(evolvedCount == 15, "Expected 15 evolved pet forms, got " + evolvedCount);
        helper.assertTrue(mountCount == 3, "Expected 3 adult dragon mounts, got " + mountCount);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phase8CoopSafetyInvariantsAndCrossFeatureGuardsHold(GameTestHelper helper) {
        helper.assertFalse(ArtilianConfig.isDestructiveTntAllowed(),
                "Kid-safe default allowDestructiveCustomTnt must remain false");
        helper.assertTrue(PetService.isNonLethalFaintingEnabled(),
                "Kid-safe non-lethal pet fainting must remain enabled");
        helper.assertTrue(PetEvolution.isEvolutionEnabled(),
                "Pet evolution must be enabled");
        helper.assertTrue(DragonMount.isDragonMountingEnabled(),
                "Adult dragon mounting must be enabled");
        helper.assertTrue(DragonMount.isSafeDismountEnabled(),
                "Safe airborne dragon dismount Slow Falling must be enabled");
        helper.assertTrue(PetSparringService.isSparringEnabled(),
                "Pet Battle Arena sparring must be enabled");
        helper.assertTrue(PetSparringService.isSparringProtectionEnabled(),
                "P8-01 sparring knockout protection must be enabled");

        ServerLevel level = helper.getLevel();
        ServerPlayer alex = CustomTntGameTests.spawnSurvivalPlayer(helper, "Alex-P8", new Vec3(2.5, 2.0, 4.0));
        NetworkRegistry.configureMockConnection(alex.connection.getConnection());
        ServerPlayer steve = CustomTntGameTests.spawnSurvivalPlayer(helper, "Steve-P8", new Vec3(6.5, 2.0, 4.0));
        NetworkRegistry.configureMockConnection(steve.connection.getConnection());

        BlockPos arenaRel = new BlockPos(4, 1, 4);
        helper.setBlock(arenaRel, ArtilianBlocks.PET_BATTLE_ARENA.get().defaultBlockState());
        BlockPos arenaAbs = helper.absolutePos(arenaRel);
        PetBattleArenaBlockEntity arena = helper.getBlockEntity(arenaRel);

        CanopyDragonlingEntity dragon = helper.spawn(ArtilianEntities.CANOPY_DRAGONLING.get(), 3, 2, 4);
        dragon.setOwner(alex);
        dragon.setPetId(UUID.randomUUID());
        dragon.setAdultMount(true);

        CrystalFoxEntity fox = helper.spawn(ArtilianEntities.CRYSTAL_FOX.get(), 5, 2, 4);
        fox.setOwner(steve);
        fox.setPetId(UUID.randomUUID());

        PetSparringService.beginSpar(level, arenaAbs, dragon, fox);
        helper.assertTrue(dragon.isSparring(), "Adult dragon should enter sparring state");
        helper.assertFalse(dragon.tryMount(alex),
                "Adult dragon must not be mountable while actively sparring in an Arena");
        helper.assertTrue(dragon.getPassengers().isEmpty(),
                "Sparring adult dragon must have zero passengers");

        PetSparringService.cancelSpar(level, arena, dragon.getUUID(), fox.getUUID(), null);
        helper.assertFalse(dragon.isSparring(), "Adult dragon should exit sparring state after cancel");
        helper.assertTrue(dragon.tryMount(alex),
                "Adult dragon should be mountable by its owner once sparring ends");
        helper.assertTrue(dragon.getControllingPassenger() == alex,
                "Owner should be controlling passenger after mounting");

        alex.stopRiding();
        helper.succeed();
    }

    private static void assertAssetBundle(
            GameTestHelper helper,
            ResourceLocation geo,
            ResourceLocation texture,
            ResourceLocation animation) {
        assertResourceExists(helper, "assets/" + geo.getNamespace() + "/" + geo.getPath());
        String texPath = "assets/" + texture.getNamespace() + "/" + texture.getPath();
        assertResourceExists(helper, texPath);
        assertResourceExists(helper, texPath.replace(".png", "_glowmask.png"));
        assertResourceExists(helper, "assets/" + animation.getNamespace() + "/" + animation.getPath());
    }

    private static void assertResourceExists(GameTestHelper helper, String path) {
        helper.assertTrue(Phase8SignOffGameTests.class.getClassLoader().getResource(path) != null,
                "Missing Phase 8 resource: " + path);
    }

    private static void assertLangKey(GameTestHelper helper, JsonObject lang, String key) {
        helper.assertTrue(lang.has(key) && !lang.get(key).getAsString().isBlank(),
                "Missing or blank Phase 8 lang key: " + key);
    }

    private static JsonObject loadJsonObject(GameTestHelper helper, String path) {
        try (InputStream stream = Phase8SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing resource: " + path);
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException e) {
            helper.fail("Failed to read resource " + path + ": " + e.getMessage());
            return new JsonObject();
        }
    }
}
