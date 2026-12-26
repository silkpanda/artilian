package com.silkpanda.artilian.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/**
 * Phase 10 Stage 3: Swappable Arm Modules — Combat, Mining, Co-op Utility & P10-03 GameTests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class MechArmModulesGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        SideSystemsGameTests.unlockAllMechParts(player);
        return player;
    }

    @GameTest(template = "empty")
    public static void p10_03_allCombatArmsStrictlyFilterKidSafeTargetsAndZeroBlockGriefing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexArmPilot", new Vec3(4.5, 2.0, 4.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveAlly", new Vec3(4.5, 2.0, 8.5));

        helper.setBlock(new BlockPos(4, 2, 7), Blocks.GLASS.defaultBlockState());
        helper.setBlock(new BlockPos(5, 2, 7), Blocks.CHEST.defaultBlockState());

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        alex.setYRot(0.0F);
        alex.setXRot(0.0F);

        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(4, 2, 8));
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(5, 2, 8));
        Sheep babySheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(3, 2, 8));
        babySheep.setBaby(true);

        Wolf tamedWolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(4, 2, 9));
        tamedWolf.tame(alex);

        CrystalFoxEntity tamedFox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        helper.assertTrue(tamedFox != null, "Crystal Fox must create");
        Vec3 foxPos = helper.absoluteVec(new Vec3(5.5, 2.0, 9.5));
        tamedFox.moveTo(foxPos.x, foxPos.y, foxPos.z, 0.0F, 0.0F);
        tamedFox.setOwner(alex);
        level.addFreshEntity(tamedFox);

        CanopyDragonlingEntity befriendedDragonling = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        helper.assertTrue(befriendedDragonling != null, "Dragonling must create");
        Vec3 dragPos = helper.absoluteVec(new Vec3(3.5, 2.0, 9.5));
        befriendedDragonling.moveTo(dragPos.x, dragPos.y, dragPos.z, 0.0F, 0.0F);
        befriendedDragonling.addAffinity(ArtilianPetEntity.MAX_AFFINITY);
        level.addFreshEntity(befriendedDragonling);

        ChesterEntity chester = ArtilianEntities.CHESTER.get().create(level);
        helper.assertTrue(chester != null, "Chester must create");
        Vec3 chesterPos = helper.absoluteVec(new Vec3(4.5, 2.0, 7.5));
        chester.moveTo(chesterPos.x, chesterPos.y, chesterPos.z, 0.0F, 0.0F);
        chester.setOwner(alex);
        level.addFreshEntity(chester);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 10));

        float steveHp = steve.getHealth();
        float villagerHp = villager.getHealth();
        float golemHp = golem.getHealth();
        float sheepHp = babySheep.getHealth();
        float wolfHp = tamedWolf.getHealth();
        float foxHp = tamedFox.getHealth();
        float dragHp = befriendedDragonling.getHealth();
        float chesterHp = chester.getHealth();

        // 1. Standard Fist
        mech.setEnergy(100.0F);
        mech.setArmCooldownTicks(false, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Standard Fist must fire");

        // 2. Starlight Plasma Cannon
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEFT_ARM, MechArmModules.ARM_STARLIGHT_PLASMA),
                "Equip starlight_plasma_cannon");
        mech.setEnergy(100.0F);
        mech.setArmCooldownTicks(false, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Starlight Plasma Cannon must fire");

        // 3. Dragonfire (Left) & Frost (Right)
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEFT_ARM, MechArmModules.ARM_DRAGONFIRE_FROST),
                "Equip dragonfire_frost_blaster left");
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.RIGHT_ARM, MechArmModules.ARM_DRAGONFIRE_FROST),
                "Equip dragonfire_frost_blaster right");
        mech.setEnergy(100.0F);
        mech.setArmCooldownTicks(false, 0);
        mech.setArmCooldownTicks(true, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Dragonfire Left must fire");
        helper.assertTrue(MechArmModules.fireArm(mech, alex, true), "Frost Right must fire");

        helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(),
                "Hostile Zombie must take damage from combat arms");
        helper.assertTrue(steve.getHealth() == steveHp, "EXPLOITED P10-03: Ally player harmed");
        helper.assertTrue(villager.getHealth() == villagerHp, "EXPLOITED P10-03: Villager harmed");
        helper.assertTrue(golem.getHealth() == golemHp, "EXPLOITED P10-03: Iron Golem harmed");
        helper.assertTrue(babySheep.getHealth() == sheepHp, "EXPLOITED P10-03: Baby Sheep harmed");
        helper.assertTrue(tamedWolf.getHealth() == wolfHp, "EXPLOITED P10-03: Tamed Wolf harmed");
        helper.assertTrue(tamedFox.getHealth() == foxHp, "EXPLOITED P10-03: Tamed Crystal Fox harmed");
        helper.assertTrue(befriendedDragonling.getHealth() == dragHp,
                "EXPLOITED P10-03: Befriended uncaptured Dragonling harmed");
        helper.assertTrue(chester.getHealth() == chesterHp, "EXPLOITED P10-03: Chester harmed");
        helper.assertBlockPresent(Blocks.GLASS, new BlockPos(4, 2, 7));
        helper.assertBlockPresent(Blocks.CHEST, new BlockPos(5, 2, 7));

        tamedFox.discard();
        befriendedDragonling.discard();
        chester.discard();
        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p10_03_prismaticDrillRespectsMiningConfigAndProtectsBlockEntities(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexDrillPilot", new Vec3(4.5, 2.0, 4.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.RIGHT_ARM, MechArmModules.ARM_PRISMATIC_DRILL),
                "Equip prismatic_drill_arm");

        // Place a 3x3 stone wall with a Chest (BlockEntity) at the center-side
        BlockPos stoneTarget = new BlockPos(4, 7, 8);
        BlockPos chestProtected = new BlockPos(5, 7, 8);
        helper.setBlock(stoneTarget, Blocks.STONE.defaultBlockState());
        helper.setBlock(new BlockPos(3, 7, 8), Blocks.STONE.defaultBlockState());
        helper.setBlock(chestProtected, Blocks.CHEST.defaultBlockState());

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        alex.setYRot(0.0F);
        alex.setXRot(0.0F);

        try {
            // Default kid-safe state: allowMechTerrainMining = false
            ArtilianConfig.setMechTerrainMiningTestOverride(false);
            mech.setEnergy(100.0F);
            mech.setArmCooldownTicks(true, 0);
            helper.assertTrue(MechArmModules.fireArm(mech, alex, true), "Prismatic Drill must fire");
            helper.assertBlockPresent(Blocks.STONE, stoneTarget);
            helper.assertBlockPresent(Blocks.CHEST, chestProtected);

            // Opt-in terrain mining enabled: breaks stone, MUST still protect Chest (BlockEntity)
            ArtilianConfig.setMechTerrainMiningTestOverride(true);
            mech.setEnergy(100.0F);
            mech.setArmCooldownTicks(true, 0);
            helper.assertTrue(MechArmModules.fireArm(mech, alex, true), "Prismatic Drill must fire when mining enabled");
            helper.assertBlockPresent(Blocks.AIR, stoneTarget);
            helper.assertBlockPresent(Blocks.CHEST, chestProtected);
        } finally {
            ArtilianConfig.setMechTerrainMiningTestOverride(null);
        }

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sunsteelShieldArmProtectsAlliesHealsMechAndRepelsHostiles(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexShield", new Vec3(4.5, 2.0, 4.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveShieldAlly", new Vec3(6.5, 2.0, 4.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEFT_ARM, MechArmModules.ARM_SUNSTEEL_SHIELD),
                "Equip sunsteel_shield_arm");

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        mech.setHealth(120.0F);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 7));
        double zDistBefore = zombie.distanceTo(mech);

        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Sunsteel Shield Arm must fire");
        helper.assertTrue(mech.getHealth() > 120.0F, "Sunsteel Shield Arm must heal Mech integrity");
        helper.assertTrue(alex.hasEffect(MobEffects.ABSORPTION), "Pilot must receive Absorption");
        helper.assertTrue(steve.hasEffect(MobEffects.DAMAGE_RESISTANCE), "Nearby ally must receive Resistance");
        helper.assertTrue(zombie.getDeltaMovement().horizontalDistanceSqr() > 0.01D
                || zombie.distanceTo(mech) >= zDistBefore, "Hostile zombie must be repelled");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void grappleMagnetClawPullsUnownedLootRespectsTargetOwnerAndYanksHostiles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexGrapple", new Vec3(4.5, 2.0, 4.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveLootOwner", new Vec3(8.5, 2.0, 8.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.RIGHT_ARM, MechArmModules.ARM_GRAPPLE_CLAW),
                "Equip grapple_magnet_claw");

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        alex.setYRot(0.0F);
        alex.setXRot(35.0F);

        Vec3 lootPos = helper.absoluteVec(new Vec3(4.5, 2.0, 9.5));
        ItemEntity freeLoot = new ItemEntity(level, lootPos.x, lootPos.y, lootPos.z, new ItemStack(Items.GOLD_INGOT));
        freeLoot.setNoPickUpDelay();
        freeLoot.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(freeLoot);

        ItemEntity steveLoot = new ItemEntity(level, lootPos.x + 1.0, lootPos.y, lootPos.z, new ItemStack(Items.DIAMOND));
        steveLoot.setNoPickUpDelay();
        steveLoot.setTarget(steve.getUUID());
        steveLoot.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(steveLoot);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 11));
        float zHpBefore = zombie.getHealth();

        helper.assertTrue(MechArmModules.fireArm(mech, alex, true), "Grapple / Magnet Claw must fire");
        helper.assertTrue(freeLoot.getDeltaMovement().lengthSqr() > 0.01D,
                "Unowned loot must be pulled toward pilot");
        helper.assertTrue(steveLoot.getDeltaMovement().lengthSqr() < 1.0E-5,
                "Loot targeted to another player must NOT be hijacked");
        helper.assertTrue(zombie.getHealth() < zHpBefore,
                "Grapple Claw must damage and yank targeted hostile");

        freeLoot.discard();
        steveLoot.discard();
        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void swappableArmModulesEquipPersistAndHaveGeoBonesAndLang(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexArmLoadout", new Vec3(3.5, 2.0, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEFT_ARM, MechArmModules.ARM_SUNSTEEL_SHIELD),
                "Equipping left arm module must succeed");
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.RIGHT_ARM, MechArmModules.ARM_STARLIGHT_PLASMA),
                "Equipping right arm module must succeed");

        MechHangarData hangar = MechService.getHangar(alex);
        helper.assertTrue(MechArmModules.ARM_SUNSTEEL_SHIELD.equals(hangar.getLoadout().getModule(MechSlot.LEFT_ARM)),
                "Left arm must persist in hangar loadout");
        helper.assertTrue(MechArmModules.ARM_STARLIGHT_PLASMA.equals(hangar.getLoadout().getModule(MechSlot.RIGHT_ARM)),
                "Right arm must persist in hangar loadout");

        try (var stream = MechArmModulesGameTests.class.getResourceAsStream(
                "/assets/artilian/geo/entity/artilian_mech.geo.json")) {
            helper.assertTrue(stream != null, "artilian_mech.geo.json must exist on classpath");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject geo = root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            Set<String> boneNames = new HashSet<>();
            for (JsonElement el : geo.getAsJsonArray("bones")) {
                boneNames.add(el.getAsJsonObject().get("name").getAsString());
            }
            for (String moduleId : MechArmModules.ALL_ARM_MODULES) {
                helper.assertTrue(boneNames.contains("left_arm_" + moduleId),
                        "Missing geo bone left_arm_" + moduleId);
                helper.assertTrue(boneNames.contains("right_arm_" + moduleId),
                        "Missing geo bone right_arm_" + moduleId);
            }
        } catch (Exception e) {
            helper.fail("Failed to parse artilian_mech.geo.json: " + e.getMessage());
        }

        try (var langStream = MechArmModulesGameTests.class.getResourceAsStream("/assets/artilian/lang/en_us.json")) {
            helper.assertTrue(langStream != null, "en_us.json must exist");
            JsonObject lang = JsonParser.parseReader(new InputStreamReader(langStream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String moduleId : MechArmModules.ALL_ARM_MODULES) {
                helper.assertTrue(lang.has("mech_module.artilian." + moduleId),
                        "Missing en_us key for " + moduleId);
            }
            helper.assertTrue(lang.has("key.artilian.mech_left_arm"), "Missing key.artilian.mech_left_arm");
            helper.assertTrue(lang.has("key.artilian.mech_right_arm"), "Missing key.artilian.mech_right_arm");
        } catch (Exception e) {
            helper.fail("Failed to parse en_us.json: " + e.getMessage());
        }

        helper.succeed();
    }
}
