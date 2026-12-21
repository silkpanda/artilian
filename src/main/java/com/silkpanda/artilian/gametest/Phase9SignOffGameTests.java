package com.silkpanda.artilian.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.boss.BossTelegraphs;
import com.silkpanda.artilian.chester.ChesterUpgrades;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.decor.BaseDecorService;
import com.silkpanda.artilian.mana.ManaService;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Phase 9 Stage 4: Custom soundscape, particle VFX, Phase 9 recipes/lang, and 1.4.0 checkpoint sign-off. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class Phase9SignOffGameTests {

    @GameTest(template = "empty")
    public static void phase9SoundscapeParticlesRecipesAndArtAssetsComplete(GameTestHelper helper) {
        List<DeferredHolder<SoundEvent, SoundEvent>> expectedSounds = List.of(
                ArtilianSounds.SPELL_MANA_CRYSTAL_CHIME,
                ArtilianSounds.SPELL_FROST_BLOSSOM,
                ArtilianSounds.SPELL_BUBBLE_BOUNCE,
                ArtilianSounds.SPELL_STARFALL_LANTERN,
                ArtilianSounds.SPELL_STARLIGHT_VORTEX,
                ArtilianSounds.PET_CAPTURE,
                ArtilianSounds.PET_EVOLVE,
                ArtilianSounds.PET_SPAR_BELL,
                ArtilianSounds.BOSS_TELEGRAPH_BELL,
                ArtilianSounds.BOSS_IMPACT_BOOM,
                ArtilianSounds.CHESTER_UPGRADE,
                ArtilianSounds.DECOR_TROPHY_CHIME
        );

        JsonObject soundsJson = loadJsonObject(helper, "assets/artilian/sounds.json");
        JsonObject lang = loadJsonObject(helper, "assets/artilian/lang/en_us.json");

        for (DeferredHolder<SoundEvent, SoundEvent> holder : expectedSounds) {
            ResourceLocation id = holder.getId();
            helper.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(id),
                    "SoundEvent not registered: " + id);
            String key = id.getPath();
            helper.assertTrue(soundsJson.has(key), "Missing entry in sounds.json: " + key);
            JsonObject entry = soundsJson.getAsJsonObject(key);
            helper.assertTrue(entry.has("subtitle"), "Missing subtitle in sounds.json for " + key);
            String subtitleKey = entry.get("subtitle").getAsString();
            helper.assertTrue(lang.has(subtitleKey) && !lang.get(subtitleKey).getAsString().isBlank(),
                    "Missing or blank subtitle lang key: " + subtitleKey);
            JsonArray soundArray = entry.getAsJsonArray("sounds");
            helper.assertTrue(soundArray != null && !soundArray.isEmpty(),
                    "Missing sound files array in sounds.json for " + key);
            for (JsonElement elem : soundArray) {
                String soundLoc = elem.isJsonObject()
                        ? elem.getAsJsonObject().get("name").getAsString()
                        : elem.getAsString();
                ResourceLocation rl = ResourceLocation.parse(soundLoc);
                assertOggResourceValid(helper, "assets/" + rl.getNamespace() + "/sounds/" + rl.getPath() + ".ogg");
            }
        }

        List<DeferredHolder<net.minecraft.core.particles.ParticleType<?>, SimpleParticleType>> expectedParticles = List.of(
                ArtilianParticles.STARLIGHT_SPARK,
                ArtilianParticles.FROST_PETAL,
                ArtilianParticles.TROPHY_GLINT
        );
        for (DeferredHolder<net.minecraft.core.particles.ParticleType<?>, SimpleParticleType> holder : expectedParticles) {
            ResourceLocation id = holder.getId();
            helper.assertTrue(BuiltInRegistries.PARTICLE_TYPE.containsKey(id),
                    "ParticleType not registered: " + id);
            JsonObject manifest = loadJsonObject(helper,
                    "assets/" + id.getNamespace() + "/particles/" + id.getPath() + ".json");
            JsonArray textures = manifest.getAsJsonArray("textures");
            helper.assertTrue(textures != null && textures.size() == 3,
                    "Expected 3 particle frames in manifest for " + id);
            for (JsonElement texElem : textures) {
                ResourceLocation texRl = ResourceLocation.parse(texElem.getAsString());
                assertResourceExists(helper,
                        "assets/" + texRl.getNamespace() + "/textures/particle/" + texRl.getPath() + ".png");
            }
        }

        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (String recipeId : List.of(
                "chester_pouch_upgrade", "chester_magnet_charm",
                "chester_explorer_hat", "chester_crown", "chester_wizard_hat",
                "chester_starlight_paint", "chester_dragonscale_paint",
                "mana_crystal", "frost_blossom_staff", "bubble_bounce_wand",
                "starfall_lantern_staff", "starlight_vortex_staff",
                "trophy_pedestal", "pet_bed", "pet_perch", "display_rack",
                "crystal_lantern", "ember_lantern", "eye_lantern", "dragon_lantern")) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ArtilianMod.MODID, recipeId);
            helper.assertTrue(recipes.byKey(id).isPresent(), "Missing Phase 9 crafting recipe: " + id);
        }

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phase9SoundscapeWiringVfxAndCoopSafetyInvariantsHold(GameTestHelper helper) {
        helper.assertTrue(ArtilianVfx.isCustomSoundscapeEnabled(),
                "Custom soundscape master control must be enabled");
        helper.assertTrue(
                ArtilianVfx.resolveSound(ArtilianSounds.BOSS_TELEGRAPH_BELL.get(), SoundEvents.NOTE_BLOCK_BELL.value())
                        == ArtilianSounds.BOSS_TELEGRAPH_BELL.get(),
                "ArtilianVfx.resolveSound must return custom sound when enabled");

        ServerLevel level = helper.getLevel();
        Vec3 center = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        ArtilianVfx.spawnRing(level, ArtilianParticles.STARLIGHT_SPARK.get(), center, 2.0, 12, 0.5);
        ArtilianVfx.spawnRing(level, ArtilianParticles.FROST_PETAL.get(), center, 2.0, 12, 0.5);
        ArtilianVfx.spawnSpiral(level, ArtilianParticles.TROPHY_GLINT.get(), center, 1.2, 1.6, 12);
        BossTelegraphs.bell(level, center.x, center.y, center.z, BossTelegraphs.PITCH_START);

        helper.assertFalse(ArtilianConfig.isDestructiveTntAllowed(),
                "Kid-safe default allowDestructiveCustomTnt must remain false");
        helper.assertTrue(PetService.isNonLethalFaintingEnabled(),
                "Kid-safe non-lethal pet fainting must remain enabled");
        helper.assertTrue(ChesterUpgrades.isUpgradesEnabled(),
                "Chester upgrades must remain enabled");
        helper.assertTrue(ManaService.isManaCrystalUpgradeEnabled(),
                "Mana Crystal upgrades must remain enabled");
        helper.assertTrue(BaseDecorService.isDecorInteractionsEnabled(),
                "Base decor interactions must remain enabled");

        helper.succeed();
    }

    private static void assertOggResourceValid(GameTestHelper helper, String path) {
        try (InputStream stream = Phase9SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing sound resource: " + path);
            byte[] header = stream.readNBytes(4);
            helper.assertTrue(header.length == 4
                            && header[0] == 'O' && header[1] == 'g' && header[2] == 'g' && header[3] == 'S',
                    "Invalid OggS header for sound resource: " + path);
        } catch (IOException e) {
            helper.fail("Failed to read sound resource " + path + ": " + e.getMessage());
        }
    }

    private static void assertResourceExists(GameTestHelper helper, String path) {
        helper.assertTrue(Phase9SignOffGameTests.class.getClassLoader().getResource(path) != null,
                "Missing Phase 9 resource: " + path);
    }

    private static JsonObject loadJsonObject(GameTestHelper helper, String path) {
        try (InputStream stream = Phase9SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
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
