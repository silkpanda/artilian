package com.silkpanda.artilian.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechCoPilotService;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Phase 10 Stage 5: mech soundscape, leg module art, two-mech co-op, and 1.5.0 checkpoint sign-off. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class Phase10SignOffGameTests {
    private static final String ASSETS = "assets/artilian/";

    @GameTest(template = "empty")
    public static void phase10MechSoundsLegArtAndRecipesComplete(GameTestHelper helper) {
        JsonObject sounds = loadJson(helper, ASSETS + "sounds.json");
        JsonObject lang = loadJson(helper, ASSETS + "lang/en_us.json");
        for (DeferredHolder<SoundEvent, SoundEvent> holder : List.of(
                ArtilianSounds.MECH_STEP, ArtilianSounds.MECH_STOMP, ArtilianSounds.MECH_JET_IGNITE,
                ArtilianSounds.MECH_JET_HOVER, ArtilianSounds.MECH_LATCH, ArtilianSounds.MECH_POWER_DOWN)) {
            String key = holder.getId().getPath();
            helper.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(holder.getId()), "Sound not registered: " + key);
            helper.assertTrue(sounds.has(key), "Missing entry in sounds.json: " + key);
            JsonObject entry = sounds.getAsJsonObject(key);
            String subtitle = entry.get("subtitle").getAsString();
            helper.assertTrue(lang.has(subtitle) && !lang.get(subtitle).getAsString().isBlank(),
                    "Missing subtitle text: " + subtitle);
            for (JsonElement sound : entry.getAsJsonArray("sounds")) {
                ResourceLocation file = ResourceLocation.parse(sound.isJsonObject()
                        ? sound.getAsJsonObject().get("name").getAsString() : sound.getAsString());
                assertOgg(helper, "assets/" + file.getNamespace() + "/sounds/" + file.getPath() + ".ogg");
            }
        }

        Map<String, Integer> cubesByBone = new HashMap<>();
        for (JsonElement bone : loadJson(helper, ASSETS + "geo/entity/artilian_mech.geo.json")
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
            JsonObject b = bone.getAsJsonObject();
            cubesByBone.put(b.get("name").getAsString(), b.has("cubes") ? b.getAsJsonArray("cubes").size() : 0);
        }
        for (String module : MechMobility.LEG_ATTACHMENT_MODULES) {
            for (String prefix : List.of("left_leg_", "right_leg_", "left_foot_", "right_foot_")) {
                helper.assertTrue(cubesByBone.getOrDefault(prefix + module, 0) > 0,
                        "Leg module has no 3D art: " + prefix + module);
            }
        }

        for (String livery : List.of("", "_starlight_teal", "_arcane_slate", "_eye_realm", "_dragon_jungle",
                "_twin_star_royal")) {
            for (String suffix : List.of("", "_glowmask")) {
                String path = ASSETS + "textures/entity/artilian_mech" + livery + suffix + ".png";
                helper.assertTrue(Phase10SignOffGameTests.class.getClassLoader().getResource(path) != null,
                        "Missing mech livery texture: " + path);
            }
        }

        for (String recipe : List.of("mech_bay", "mech_recall_beacon", "starlight_mech_upgrade",
                "prismatic_mech_upgrade", "dragonscale_mech_upgrade", "twin_star_mech_upgrade")) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(ArtilianMod.id(recipe)).isPresent(),
                    "Missing Phase 10 recipe: " + recipe);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void twoMechsSideBySideStayIndependent(GameTestHelper helper) {
        ServerPlayer alex = spawnPilot(helper, "AlexTwoMech", new Vec3(2.5, 2.0, 3.5));
        ServerPlayer steve = spawnPilot(helper, "SteveTwoMech", new Vec3(6.5, 2.0, 3.5));
        MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_STOMP_STRIDERS);
        MechService.tryEquipModule(alex, MechSlot.PAINT, "eye_realm");
        MechService.tryEquipModule(steve, MechSlot.LEGS, MechMobility.LEGS_HOVER_JETS);
        MechService.tryEquipModule(steve, MechSlot.PAINT, "dragon_jungle");

        ArtilianMechEntity alexMech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(2.5, 2.0, 3.5)));
        ArtilianMechEntity steveMech = MechService.deployMech(steve, helper.absoluteVec(new Vec3(6.5, 2.0, 3.5)));
        helper.assertTrue(alexMech != null && steveMech != null, "Both players must deploy at the same time");
        helper.assertTrue(alex.startRiding(alexMech, true) && steve.startRiding(steveMech, true),
                "Both players must pilot at the same time");
        helper.assertFalse(alexMech.getMechId().equals(steveMech.getMechId()), "Mech ids must be distinct");

        helper.assertFalse(MechService.foldMech(alex, steveMech), "Alex must not fold Steve's Mech");
        helper.assertFalse(alexMech.canPilot(steve) || steveMech.canPilot(alex),
                "Neither player may pilot the other's Mech unless it is shared");

        // Face Alex at Steve, then use everything at point-blank range.
        alex.setYRot(-90.0F);
        float steveHp = steve.getHealth();
        float steveMechHp = steveMech.getHealth();
        helper.assertTrue(MechArmModules.fireArm(alexMech, alex, true), "Alex's arm must fire");
        helper.assertTrue(MechMobility.triggerStompShockwave(alexMech, alex), "Alex's stomp must fire");
        helper.assertTrue(steve.getHealth() == steveHp && steveMech.getHealth() == steveMechHp,
                "Alex's attacks must not hurt Steve or Steve's Mech");

        // Alex's controls and energy stay his own.
        float steveEnergy = steveMech.getEnergy();
        alexMech.setPilotControls(true, false, false);
        alexMech.tickRidden(alex, Vec3.ZERO);
        helper.assertTrue(!steveMech.isHovering() && steveMech.getEnergy() == steveEnergy,
                "Alex's controls must not move Steve's jets or energy");

        helper.assertTrue(MechService.foldMech(alex, alexMech), "Alex must fold his own Mech");
        helper.assertTrue(steveMech.isAlive() && steve.getVehicle() == steveMech,
                "Steve must still be piloting after Alex folds");
        helper.assertTrue(MechMobility.LEGS_HOVER_JETS.equals(steveMech.getModule(MechSlot.LEGS))
                        && "dragon_jungle".equals(steveMech.getModule(MechSlot.PAINT)),
                "Steve's loadout must be unchanged");
        helper.assertTrue(MechMobility.LEGS_STOMP_STRIDERS.equals(
                        MechService.getHangar(alex).getLoadout().getModule(MechSlot.LEGS))
                        && "eye_realm".equals(MechService.getHangar(alex).getLoadout().getModule(MechSlot.PAINT)),
                "Alex's saved loadout must be his own");

        MechService.foldMech(steve, steveMech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phase10KidSafeInvariantsHold(GameTestHelper helper) {
        helper.assertFalse(ArtilianConfig.isMechTerrainMiningAllowed(),
                "allowMechTerrainMining must default to false");
        helper.assertTrue(MechMobility.isSafeEjectEnabled(), "Safe eject must stay enabled");
        helper.assertTrue(MechMobility.isMobilityModulesEnabled(), "Mobility modules must stay enabled");
        helper.assertTrue(MechArmModules.isArmModulesEnabled(), "Arm modules must stay enabled");
        helper.assertTrue(MechCoPilotService.isCoPilotEnabled(), "Pet Co-Pilot must stay enabled");
        helper.assertTrue(ArtilianVfx.isCustomSoundscapeEnabled(), "Custom soundscape must stay enabled");
        helper.succeed();
    }

    private static ServerPlayer spawnPilot(GameTestHelper helper, String name, Vec3 pos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, pos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        SideSystemsGameTests.unlockAllMechParts(player);
        return player;
    }

    private static void assertOgg(GameTestHelper helper, String path) {
        try (InputStream stream = Phase10SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing sound file: " + path);
            helper.assertTrue("OggS".equals(new String(stream.readNBytes(4), StandardCharsets.US_ASCII)),
                    "Not an OGG file: " + path);
        } catch (IOException e) {
            helper.fail("Failed to read " + path + ": " + e.getMessage());
        }
    }

    private static JsonObject loadJson(GameTestHelper helper, String path) {
        try (InputStream stream = Phase10SignOffGameTests.class.getClassLoader().getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing resource: " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("Failed to read " + path + ": " + e.getMessage());
            return new JsonObject();
        }
    }
}
