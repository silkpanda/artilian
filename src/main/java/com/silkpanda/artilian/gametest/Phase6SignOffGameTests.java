package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.DragonscaleAbilities;
import com.silkpanda.artilian.gear.PrismaticAbilities;
import com.silkpanda.artilian.gear.StarlightAbilities;
import com.silkpanda.artilian.gear.SunsteelAbilities;
import com.silkpanda.artilian.gear.TwinStarAbilities;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetElementalSynergies;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Phase 6 Stage 4: Co-op balance progression, asset integrity, and 1.1.0 checkpoint sign-off. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class Phase6SignOffGameTests {

    @GameTest(template = "empty")
    public static void phase6CoopBalanceProgressionAndCapsHold(GameTestHelper helper) {
        helper.assertTrue(
                SunsteelAbilities.SPRINGBOARD_SLAM_DAMAGE < StarlightAbilities.STARSTEP_DASH_DAMAGE
                        && StarlightAbilities.STARSTEP_DASH_DAMAGE < PrismaticAbilities.BRIMSTONE_LEAP_DAMAGE
                        && PrismaticAbilities.BRIMSTONE_LEAP_DAMAGE < DragonscaleAbilities.DRAGONFIRE_BREATH_DAMAGE
                        && DragonscaleAbilities.DRAGONFIRE_BREATH_DAMAGE < TwinStarAbilities.ECLIPSE_BLINK_DAMAGE,
                "Phase 6 weapon/tool active damage must scale monotonically across all 5 tiers");

        helper.assertTrue(
                ArmorSetBonuses.SOLAR_NOVA_DAMAGE < ArmorSetBonuses.METEOR_SLAM_DAMAGE
                        && ArmorSetBonuses.METEOR_SLAM_DAMAGE < ArmorSetBonuses.DRAGON_VORTEX_DAMAGE
                        && ArmorSetBonuses.DRAGON_VORTEX_DAMAGE < ArmorSetBonuses.TWIN_STAR_SUPERNOVA_DAMAGE,
                "Phase 6 armor reactive damage must scale cleanly from Sunsteel to Twin-Star");

        helper.assertTrue(TwinStarAbilities.TWIN_REALM_ORBIT_ZAP_INTERVAL_TICKS >= 20,
                "Twin-Realm Orbit zap interval must be >= 20 ticks (1 zap/sec balance cap)");
        helper.assertTrue(PetElementalSynergies.MAX_SYNERGY_MULTIPLIER <= 1.25F,
                "Pet elemental synergy damage cap must stay <= 1.25x");

        helper.assertFalse(ArtilianConfig.isDestructiveTntAllowed(),
                "Kid-safe default allowDestructiveCustomTnt must remain false");
        helper.assertTrue(PetService.isNonLethalFaintingEnabled(),
                "Kid-safe non-lethal pet fainting must remain enabled");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phase6ItemsRecipesTexturesAndSignatureKeysReady(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (String recipeId : List.of(
                "twin_star_pickaxe", "twin_star_axe", "twin_star_shovel", "twin_star_hoe", "pet_whistle")) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ArtilianMod.MODID, recipeId);
            helper.assertTrue(recipes.byKey(id).isPresent(), "Missing Phase 6 crafting recipe: " + id);
        }

        for (String texture : List.of(
                "assets/artilian/textures/item/pet_whistle.png",
                "assets/artilian/textures/item/twin_star_pickaxe.png",
                "assets/artilian/textures/item/twin_star_axe.png",
                "assets/artilian/textures/item/twin_star_shovel.png",
                "assets/artilian/textures/item/twin_star_hoe.png")) {
            helper.assertTrue(Phase6SignOffGameTests.class.getClassLoader().getResource(texture) != null,
                    "Missing Phase 6 texture resource: " + texture);
        }

        JsonObject lang = loadJsonObject(helper, "assets/artilian/lang/en_us.json");
        helper.assertTrue(lang.has("item.artilian.pet_whistle"),
                "Missing pet_whistle translation key in en_us.json");

        ServerLevel level = helper.getLevel();
        List<EntityType<? extends ArtilianPetEntity>> allPets = List.of(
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
                ArtilianEntities.VINER.get(),
                ArtilianEntities.SOLARWING.get(),
                ArtilianEntities.STARLIGHT_STAR_BRIGHT.get()
        );
        Set<String> keys = new HashSet<>();
        for (EntityType<? extends ArtilianPetEntity> petType : allPets) {
            ArtilianPetEntity pet = petType.create(level);
            helper.assertTrue(pet != null, "Failed to instantiate pet " + petType.getDescriptionId());
            String key = PetSignatureAbilities.getSignatureKey(pet);
            helper.assertFalse("signature.artilian.default".equals(key),
                    "Pet " + petType.getDescriptionId() + " fell back to default signature key");
            helper.assertTrue(keys.add(key), "Duplicate pet signature key: " + key);
        }
        helper.assertTrue(keys.size() == 20, "Expected 20 distinct pet signature keys, got " + keys.size());
        helper.succeed();
    }

    private static JsonObject loadJsonObject(GameTestHelper helper, String path) {
        try (InputStream stream = Phase6SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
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
