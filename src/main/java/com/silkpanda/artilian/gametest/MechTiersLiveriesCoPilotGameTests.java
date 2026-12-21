package com.silkpanda.artilian.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.guide.FieldGuideContent;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechCoPilotService;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.mech.MechTiers;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.quest.QuestBoardSavedData;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Phase 10 Stage 4: Material Chassis Tiers (Mk.I–Mk.V), 6 Liveries, Shoulder Pet Co-Pilot Perch,
 * Field Guide / Advancement / Quest integration & P10-04 Security Gate GameTests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class MechTiersLiveriesCoPilotGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    @GameTest(template = "empty")
    public static void chassisTiersAndPowerCoresScaleStatsArmorEnergyAndArmDamage(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexTierScale", new Vec3(4.5, 2.0, 4.5));
        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");

        // Verify baseline Mk.I stats
        float hp1 = mech.getMaxHealth();
        double arm1 = mech.getAttributeValue(Attributes.ARMOR);
        float en1 = mech.getMaxEnergy();
        helper.assertTrue(hp1 == 200.0F, "Mk.I integrity must be 200, got " + hp1);
        helper.assertTrue(arm1 == 14.0D, "Mk.I armor must be 14, got " + arm1);
        helper.assertTrue(en1 == 100.0F, "Mk.I energy must be 100, got " + en1);
        helper.assertTrue(!mech.isInvulnerableTo(level.damageSources().inFire()),
                "Mk.I must not be fire-immune");

        // Baseline arm damage against Zombie
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount mech");
        alex.setYRot(0.0F);
        alex.setXRot(0.0F);
        Zombie z1 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 8));
        float z1Before = z1.getHealth();
        mech.setEnergy(100.0F);
        mech.setArmCooldownTicks(false, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Mk.I fist must fire");
        float dmgMk1 = z1Before - z1.getHealth();
        z1.discard();

        // Unlock Mk.II -> Mk.V and verify strictly ascending scaling
        helper.assertTrue(MechService.tryUnlockTier(alex, MechTiers.CHASSIS_STARLIGHT, MechTiers.CORE_STARLIGHT, true),
                "Unlock Starlight Mk.II");
        float hp2 = mech.getMaxHealth();
        double arm2 = mech.getAttributeValue(Attributes.ARMOR);
        float en2 = mech.getMaxEnergy();

        helper.assertTrue(MechService.tryUnlockTier(alex, MechTiers.CHASSIS_PRISMATIC, MechTiers.CORE_PRISMATIC, true),
                "Unlock Prismatic Mk.III");
        float hp3 = mech.getMaxHealth();
        double arm3 = mech.getAttributeValue(Attributes.ARMOR);
        float en3 = mech.getMaxEnergy();

        helper.assertTrue(MechService.tryUnlockTier(alex, MechTiers.CHASSIS_DRAGONSCALE, MechTiers.CORE_DRAGONSCALE, true),
                "Unlock Dragonscale Mk.IV");
        float hp4 = mech.getMaxHealth();
        double arm4 = mech.getAttributeValue(Attributes.ARMOR);
        float en4 = mech.getMaxEnergy();
        helper.assertTrue(mech.isInvulnerableTo(level.damageSources().inFire()),
                "Dragonscale Mk.IV must be fire-immune");

        helper.assertTrue(MechService.tryUnlockTier(alex, MechTiers.CHASSIS_TWIN_STAR, MechTiers.CORE_TWIN_STAR, true),
                "Unlock Twin-Star Mk.V");
        float hp5 = mech.getMaxHealth();
        double arm5 = mech.getAttributeValue(Attributes.ARMOR);
        float en5 = mech.getMaxEnergy();
        helper.assertTrue(mech.isInvulnerableTo(level.damageSources().inFire()),
                "Twin-Star Mk.V must be fire-immune");

        helper.assertTrue(hp1 < hp2 && hp2 < hp3 && hp3 < hp4 && hp4 < hp5 && hp5 == 500.0F,
                "Expected ascending HP 200<260<320<400<500, got "
                        + hp1 + "," + hp2 + "," + hp3 + "," + hp4 + "," + hp5);
        helper.assertTrue(arm1 < arm2 && arm2 < arm3 && arm3 < arm4 && arm4 < arm5 && arm5 == 24.0D,
                "Expected ascending Armor 14<16<18<20<24, got "
                        + arm1 + "," + arm2 + "," + arm3 + "," + arm4 + "," + arm5);
        helper.assertTrue(en1 < en2 && en2 < en3 && en3 < en4 && en4 < en5 && en5 == 260.0F,
                "Expected ascending Energy 100<135<170<210<260, got "
                        + en1 + "," + en2 + "," + en3 + "," + en4 + "," + en5);

        // Twin-Star Mk.V arm damage must exceed Mk.I
        Zombie z5 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 8));
        float z5Before = z5.getHealth();
        mech.setEnergy(260.0F);
        mech.setArmCooldownTicks(false, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Mk.V fist must fire");
        float dmgMk5 = z5Before - z5.getHealth();
        helper.assertTrue(dmgMk5 > dmgMk1,
                "Twin-Star Mk.V arm damage (" + dmgMk5 + ") must exceed Mk.I (" + dmgMk1 + ")");
        z5.discard();

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void lockedChassisTiersRejectForgedEquipAndUpgradeKitUnlocksPersistAcrossDeath(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexTierUnlock", new Vec3(3.5, 2.0, 3.5));

        // Higher tiers must be locked initially
        helper.assertTrue(!MechService.tryEquipModule(alex, MechSlot.CHASSIS, MechTiers.CHASSIS_TWIN_STAR),
                "Locked Twin-Star Mk.V chassis must reject direct equip");
        helper.assertTrue(!MechService.tryEquipModule(alex, MechSlot.POWER_CORE, MechTiers.CORE_TWIN_STAR),
                "Locked Twin-Star Core must reject direct equip");

        // Use Upgrade Kit item to unlock & auto-equip
        ItemStack kit = new ItemStack(ArtilianItems.TWIN_STAR_MECH_UPGRADE.get(), 1);
        alex.setItemInHand(InteractionHand.MAIN_HAND, kit);
        ArtilianItems.TWIN_STAR_MECH_UPGRADE.get().use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(kit.isEmpty(), "First use of Upgrade Kit in survival must consume 1 kit");

        MechHangarData hangar = MechService.getHangar(alex);
        helper.assertTrue(hangar.isUnlocked(MechTiers.CHASSIS_TWIN_STAR), "Mk.V chassis must be unlocked");
        helper.assertTrue(hangar.isUnlocked(MechTiers.CORE_TWIN_STAR), "Twin-Star core must be unlocked");
        helper.assertTrue(MechTiers.CHASSIS_TWIN_STAR.equals(hangar.getLoadout().getModule(MechSlot.CHASSIS)),
                "Mk.V chassis must be equipped");
        helper.assertTrue(hangar.getLoadout().getMaxIntegrity() == 500.0F,
                "Loadout max integrity must update to 500");

        // Re-using an already-unlocked kit must preserve the stack
        ItemStack secondKit = new ItemStack(ArtilianItems.TWIN_STAR_MECH_UPGRADE.get(), 1);
        alex.setItemInHand(InteractionHand.MAIN_HAND, secondKit);
        ArtilianItems.TWIN_STAR_MECH_UPGRADE.get().use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(secondKit.getCount() == 1,
                "Already-unlocked Upgrade Kit must NOT be consumed");

        // Death copy + NBT round-trip persistence
        ServerPlayer respawned = new FakePlayer(level, alex.getGameProfile());
        respawned.restoreFrom(alex, false);
        MechHangarData copy = MechService.getHangar(respawned);
        helper.assertTrue(copy.isUnlocked(MechTiers.CHASSIS_TWIN_STAR),
                "Unlocked Mk.V chassis must survive death copy");
        helper.assertTrue(MechTiers.CHASSIS_TWIN_STAR.equals(copy.getLoadout().getModule(MechSlot.CHASSIS)),
                "Equipped Mk.V chassis must survive death copy");

        CompoundTag saved = hangar.serializeNBT(level.registryAccess());
        MechHangarData reloaded = new MechHangarData();
        reloaded.deserializeNBT(level.registryAccess(), saved);
        helper.assertTrue(reloaded.isUnlocked(MechTiers.CHASSIS_TWIN_STAR),
                "Unlocked Mk.V chassis must persist across NBT save/load");
        helper.assertTrue(reloaded.getLoadout().getMaxEnergy() == 260.0F,
                "Twin-Star core max energy must persist across NBT save/load");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void petCoPilotPerchBoardsTriggersKidSafeSignatureAndSurvivesEmergencyEject(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexCoPilot", new Vec3(4.5, 2.0, 4.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveBystander", new Vec3(6.5, 2.0, 6.5));

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");

        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        helper.assertTrue(fox != null, "CrystalFoxEntity must create");
        Vec3 foxPos = helper.absoluteVec(new Vec3(6.0, 2.0, 4.5));
        fox.moveTo(foxPos.x, foxPos.y, foxPos.z, 0.0F, 0.0F);
        fox.setOwner(alex);
        level.addFreshEntity(fox);

        // Board co-pilot onto shoulder perch alongside pilot
        helper.assertTrue(MechCoPilotService.tryBoardPet(alex, mech, fox),
                "Owner's tamed Crystal Fox must board Mech shoulder perch");
        helper.assertTrue(mech.getPassengers().size() == 2,
                "Mech must carry both pilot and Pet Co-Pilot (actual: " + mech.getPassengers().size() + ")");
        helper.assertTrue(mech.getControllingPassenger() == alex,
                "Pilot must remain controlling passenger when Pet Co-Pilot is perched");
        helper.assertTrue(mech.getCoPilotPet() == fox,
                "getCoPilotPet() must return perched Crystal Fox");

        // Verify elevated shoulder perch attachment & yaw rotation
        mech.yBodyRotO = mech.yBodyRot = 0.0F;
        Vec3 posYaw0 = mech.getPassengerRidingPosition(fox).subtract(mech.position());
        helper.assertTrue(Math.abs(posYaw0.y - 7.75D) < 0.05D,
                "Co-Pilot perch must sit near y=7.75 (actual: " + posYaw0.y + ")");
        mech.yBodyRotO = mech.yBodyRot = 90.0F;
        Vec3 posYaw90 = mech.getPassengerRidingPosition(fox).subtract(mech.position());
        helper.assertTrue(posYaw0.distanceTo(posYaw90) > 1.0D,
                "Shoulder perch offset must rotate with Mech body yaw");

        // Surround with kid-safe entities + hostile zombie
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(5, 2, 7));
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(4, 2, 7));
        Sheep babySheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(3, 2, 7));
        babySheep.setBaby(true);

        CanopyDragonlingEntity befriended = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        helper.assertTrue(befriended != null, "Dragonling must create");
        Vec3 dragPos = helper.absoluteVec(new Vec3(5.5, 2.0, 6.5));
        befriended.moveTo(dragPos.x, dragPos.y, dragPos.z, 0.0F, 0.0F);
        befriended.addAffinity(ArtilianPetEntity.MAX_AFFINITY);
        level.addFreshEntity(befriended);

        ChesterEntity chester = ArtilianEntities.CHESTER.get().create(level);
        helper.assertTrue(chester != null, "Chester must create");
        Vec3 chesterPos = helper.absoluteVec(new Vec3(4.5, 2.0, 6.0));
        chester.moveTo(chesterPos.x, chesterPos.y, chesterPos.z, 0.0F, 0.0F);
        chester.setOwner(alex);
        level.addFreshEntity(chester);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 8));
        float zombieHpBefore = zombie.getHealth();
        float steveHp = steve.getHealth();
        float villagerHp = villager.getHealth();
        float golemHp = golem.getHealth();
        float sheepHp = babySheep.getHealth();
        float dragHp = befriended.getHealth();
        float chesterHp = chester.getHealth();

        // Drain energy first to verify Co-Pilot synergy recharge
        mech.setEnergy(50.0F);
        helper.assertTrue(MechCoPilotService.tryTriggerCoPilotSignature(alex, mech, false),
                "Co-Pilot signature ability must trigger against hostile Zombie");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore,
                "Co-Pilot signature must damage hostile Zombie");
        helper.assertTrue(mech.getEnergy() >= 58.0F,
                "Co-Pilot signature must grant +8 Mech energy synergy (actual: " + mech.getEnergy() + ")");
        helper.assertTrue(steve.getHealth() == steveHp, "Co-Pilot signature must spare ally player");
        helper.assertTrue(villager.getHealth() == villagerHp, "Co-Pilot signature must spare Villager");
        helper.assertTrue(golem.getHealth() == golemHp, "Co-Pilot signature must spare Iron Golem");
        helper.assertTrue(babySheep.getHealth() == sheepHp, "Co-Pilot signature must spare Baby Sheep");
        helper.assertTrue(befriended.getHealth() == dragHp, "Co-Pilot signature must spare befriended Dragonling");
        helper.assertTrue(chester.getHealth() == chesterHp, "Co-Pilot signature must spare Chester");

        // Trigger emergency shutdown: BOTH pilot and Co-Pilot pet must eject safely with zero fainting
        mech.hurt(level.damageSources().magic(), 1000.0F);
        helper.assertTrue(!mech.isAlive(), "Emergency shutdown must fold the Mech");
        helper.assertTrue(alex.isAlive() && !alex.isPassenger()
                        && alex.hasEffect(MobEffects.SLOW_FALLING)
                        && alex.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Pilot must safely eject with Slow Falling + Resistance");
        helper.assertTrue(fox.isAlive() && !fox.isPassenger()
                        && fox.hasEffect(MobEffects.SLOW_FALLING)
                        && fox.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Pet Co-Pilot must survive emergency eject with Slow Falling + Resistance and zero fainting");

        fox.discard();
        befriended.discard();
        chester.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p10_04_petCoPilotEnforcesOwnerOnlyBoardingDismountSpectatorGateAndSparProtection(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexOwnerP104", new Vec3(3.5, 2.0, 3.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveOtherP104", new Vec3(5.5, 2.0, 3.5));

        ArtilianMechEntity alexMech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(alexMech != null, "Alex's mech must deploy");
        MechService.trySetCoopShared(alex, true);

        ArtilianMechEntity steveMech = MechService.deployMech(steve, helper.absoluteVec(new Vec3(6.5, 2.0, 3.5)));
        helper.assertTrue(steveMech != null, "Steve's mech must deploy");

        CrystalFoxEntity alexFox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        helper.assertTrue(alexFox != null, "Crystal Fox must create");
        Vec3 foxPos = helper.absoluteVec(new Vec3(4.0, 2.0, 4.5));
        alexFox.moveTo(foxPos.x, foxPos.y, foxPos.z, 0.0F, 0.0F);
        alexFox.setOwner(alex);
        level.addFreshEntity(alexFox);

        // 1. Steve must NOT board Alex's pet onto his own mech or Alex's co-op-shared mech
        helper.assertTrue(!MechCoPilotService.tryBoardPet(steve, steveMech, alexFox),
                "EXPLOITED P10-04: Non-owner boarded Alex's pet onto Steve's mech");
        helper.assertTrue(!MechCoPilotService.tryBoardPet(steve, alexMech, alexFox),
                "EXPLOITED P10-04: Non-owner boarded Alex's pet onto co-op-shared mech");

        // 2. Alex boards her own pet; Steve must NOT dismount it
        helper.assertTrue(MechCoPilotService.tryBoardPet(alex, alexMech, alexFox),
                "Owner must board own pet");
        helper.assertTrue(!MechCoPilotService.tryDismountCoPilot(steve, alexMech),
                "EXPLOITED P10-04: Non-owner dismounted Alex's perched pet");
        helper.assertTrue(alexMech.getCoPilotPet() == alexFox,
                "Alex's pet must remain perched after unauthorized dismount attempt");

        // 3. Spectator gate on boarding, dismounting & tier unlocking
        ServerPlayer spec = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "SpecP104")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        helper.assertTrue(!MechCoPilotService.tryDismountCoPilot(spec, alexMech),
                "Spectator must not dismount Co-Pilot");
        helper.assertTrue(!MechService.tryUnlockTier(spec, MechTiers.CHASSIS_STARLIGHT, MechTiers.CORE_STARLIGHT, true),
                "Spectator must not unlock chassis tier");

        // 4. Non-owner cannot apply Upgrade Kit to Alex's mech
        ItemStack kit = new ItemStack(ArtilianItems.STARLIGHT_MECH_UPGRADE.get(), 1);
        steve.setItemInHand(InteractionHand.MAIN_HAND, kit);
        var result = alexMech.interact(steve, InteractionHand.MAIN_HAND);
        helper.assertTrue(!result.consumesAction() || kit.getCount() == 1,
                "EXPLOITED P10-04: Non-owner consumed Upgrade Kit on Alex's mech");
        helper.assertTrue(MechTiers.CHASSIS_SUNSTEEL.equals(alexMech.getModule(MechSlot.CHASSIS)),
                "Alex's mech chassis must stay Sunsteel Mk.I");

        // 5. Dismount cleanly and confirm sparring pets cannot board
        helper.assertTrue(MechCoPilotService.tryDismountCoPilot(alex, alexMech),
                "Owner must dismount own Co-Pilot");
        alexFox.startSpar(UUID.randomUUID(), helper.absolutePos(new BlockPos(3, 2, 3)));
        helper.assertTrue(!MechCoPilotService.tryBoardPet(alex, alexMech, alexFox),
                "EXPLOITED P10-04: Sparring pet must not board Mech perch");
        alexFox.clearSparState();

        alexFox.discard();
        MechService.foldMech(alex, alexMech);
        MechService.foldMech(steve, steveMech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allSixLiveriesHaveTexturesGlowmasksLangAndUpgradeRecipesExist(GameTestHelper helper) {
        ClassLoader cl = MechTiersLiveriesCoPilotGameTests.class.getClassLoader();
        List<String> liveryFiles = List.of(
                "artilian_mech",
                "artilian_mech_starlight_teal",
                "artilian_mech_arcane_slate",
                "artilian_mech_eye_realm",
                "artilian_mech_dragon_jungle",
                "artilian_mech_twin_star_royal");
        for (String name : liveryFiles) {
            assertResource(helper, cl, "assets/artilian/textures/entity/" + name + ".png");
            assertResource(helper, cl, "assets/artilian/textures/entity/" + name + "_glowmask.png");
        }

        List<String> upgradeIds = List.of(
                "starlight_mech_upgrade",
                "prismatic_mech_upgrade",
                "dragonscale_mech_upgrade",
                "twin_star_mech_upgrade");
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : upgradeIds) {
            assertResource(helper, cl, "assets/artilian/textures/item/" + id + ".png");
            helper.assertTrue(recipes.byKey(ArtilianMod.id(id)).isPresent(),
                    "Missing upgrade kit recipe: " + id);
        }

        try (InputStream stream = cl.getResourceAsStream("assets/artilian/lang/en_us.json")) {
            helper.assertTrue(stream != null, "Missing en_us.json");
            JsonObject lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String paintId : MechTiers.ALL_PAINTS) {
                helper.assertTrue(lang.has("mech_module.artilian." + paintId), "Missing paint lang: " + paintId);
            }
            for (String chassisId : MechTiers.ALL_CHASSIS) {
                helper.assertTrue(lang.has("mech_module.artilian." + chassisId), "Missing chassis lang: " + chassisId);
            }
            for (String coreId : MechTiers.ALL_POWER_CORES) {
                helper.assertTrue(lang.has("mech_module.artilian." + coreId), "Missing core lang: " + coreId);
            }
            helper.assertTrue(lang.has("key.artilian.mech_copilot"), "Missing key.artilian.mech_copilot");
            helper.assertTrue(lang.has("hud.artilian.mech.copilot_active"), "Missing copilot_active lang");
            helper.assertTrue(lang.has("hud.artilian.mech.copilot_empty"), "Missing copilot_empty lang");
        } catch (Exception e) {
            helper.fail("Failed reading en_us.json: " + e.getMessage());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phase10FieldGuideAdvancementsAndQuestBoardIntegrationWorks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMechProgress", new Vec3(4.5, 2.0, 4.5));

        // 1. Field Guide pages present inside gear chapter
        var gearChapter = FieldGuideContent.getChapters().stream()
                .filter(c -> "gear".equals(c.id()))
                .findFirst()
                .orElse(null);
        helper.assertTrue(gearChapter != null, "gear chapter must exist");
        Set<String> pageIds = gearChapter.pages().stream()
                .map(FieldGuideContent.GuidePage::id)
                .collect(java.util.stream.Collectors.toSet());
        helper.assertTrue(pageIds.contains("mech_assembly_piloting"), "Missing mech_assembly_piloting guide page");
        helper.assertTrue(pageIds.contains("mech_tiers_copilot"), "Missing mech_tiers_copilot guide page");

        // 2. Quest slots set to the two new Mech bounties
        QuestBoardSavedData questData = QuestBoardService.getData(level);
        questData.getSlot(0).resetFor(questData.allocateInstanceId(), ArtilianMod.id("mech_test_drive"));
        questData.getSlot(1).resetFor(questData.allocateInstanceId(), ArtilianMod.id("copilot_patrol"));
        questData.setDirty();

        // 3. Deploy Mech -> grants MECH_ENGINEER
        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        ServerAdvancementManager advs = level.getServer().getAdvancements();
        assertAdvDone(helper, alex, advs, ArtilianAdvancements.MECH_ENGINEER);

        // 4. Fire arm -> advances mech_test_drive quest
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount mech");
        mech.setEnergy(100.0F);
        mech.setArmCooldownTicks(false, 0);
        helper.assertTrue(MechArmModules.fireArm(mech, alex, false), "Arm must fire");
        helper.assertTrue(questData.getSlot(0).progress() >= 1,
                "mech_test_drive quest must advance on arm fire");

        // 5. Board Co-Pilot -> grants COPILOT_BUDDIES & advances copilot_patrol
        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        helper.assertTrue(fox != null, "Crystal Fox must create");
        Vec3 foxPos = helper.absoluteVec(new Vec3(5.5, 2.0, 4.5));
        fox.moveTo(foxPos.x, foxPos.y, foxPos.z, 0.0F, 0.0F);
        fox.setOwner(alex);
        level.addFreshEntity(fox);
        helper.assertTrue(MechCoPilotService.tryBoardPet(alex, mech, fox), "Co-Pilot must board");
        assertAdvDone(helper, alex, advs, ArtilianAdvancements.COPILOT_BUDDIES);
        helper.assertTrue(questData.getSlot(1).progress() >= 1,
                "copilot_patrol quest must advance on Co-Pilot boarding");

        // 6. Unlock Twin-Star Mk.V -> grants TWIN_STAR_TITAN
        helper.assertTrue(MechService.tryUnlockTier(alex, MechTiers.CHASSIS_TWIN_STAR, MechTiers.CORE_TWIN_STAR, true),
                "Unlock Twin-Star Mk.V");
        assertAdvDone(helper, alex, advs, ArtilianAdvancements.TWIN_STAR_TITAN);

        fox.discard();
        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    private static void assertAdvDone(
            GameTestHelper helper, ServerPlayer player, ServerAdvancementManager manager, net.minecraft.resources.ResourceLocation id) {
        AdvancementHolder holder = manager.get(id);
        helper.assertTrue(holder != null && player.getAdvancements().getOrStartProgress(holder).isDone(),
                "Expected advancement to be granted: " + id);
    }

    private static void assertResource(GameTestHelper helper, ClassLoader cl, String path) {
        helper.assertTrue(cl.getResource(path) != null, "Missing resource: " + path);
    }
}
