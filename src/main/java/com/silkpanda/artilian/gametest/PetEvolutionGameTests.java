package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.BlinkyEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CapturedPetData;
import com.silkpanda.artilian.pet.CinderCragEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.EmberDrakeEntity;
import com.silkpanda.artilian.pet.FangwingEntity;
import com.silkpanda.artilian.pet.FlurrywingEntity;
import com.silkpanda.artilian.pet.FrogduckEntity;
import com.silkpanda.artilian.pet.GalecornEntity;
import com.silkpanda.artilian.pet.PeepkinEntity;
import com.silkpanda.artilian.pet.PetEvolution;
import com.silkpanda.artilian.pet.PetRosterData;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PrismlingEntity;
import com.silkpanda.artilian.pet.ShadowWispEntity;
import com.silkpanda.artilian.pet.SunbeamEntity;
import com.silkpanda.artilian.pet.VinerEntity;
import com.silkpanda.artilian.pet.ZaphoxEntity;
import com.silkpanda.artilian.pet.ZapkinEntity;
import com.silkpanda.artilian.registry.ArtilianDataComponents;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.UUID;

/** Phase 8 Stage 2: Pet Evolution System & Evolved Forms (Flagship Batch) GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PetEvolutionGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static <T extends ArtilianPetEntity> T spawnTamedPet(
            GameTestHelper helper, EntityType<T> type, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        T pet = type.create(level);
        Vec3 abs = helper.absoluteVec(relPos);
        pet.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        pet.setOwner(owner);
        pet.setPetId(UUID.randomUUID());
        level.addFreshEntity(pet);
        return pet;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void evolutionRequiresLevelTenAndDevotedFriendship(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexEvoReq", new Vec3(7.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(8.5, 2.0, 6.5));

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 3);

        // Lv 9, Friendship 50 -> blocked
        fox.setProgression(9, 0, 50);
        PetService.tryEvolvePet(alex, fox, stones);
        helper.assertTrue(!fox.isEvolved(), "Expected Level 9 pet not to evolve");
        helper.assertTrue(stones.getCount() == 3, "Expected stone not to be consumed on failed evolution");

        // Lv 10, Friendship 49 -> blocked
        fox.setProgression(10, 0, 49);
        PetService.tryEvolvePet(alex, fox, stones);
        helper.assertTrue(!fox.isEvolved(), "Expected Friendship 49 pet not to evolve");
        helper.assertTrue(stones.getCount() == 3, "Expected stone not to be consumed on failed evolution");

        // Lv 10, Friendship 50 -> succeeds
        double preEvoHealth = fox.getAttributeValue(Attributes.MAX_HEALTH);
        double preEvoAttack = fox.getAttributeValue(Attributes.ATTACK_DAMAGE);
        fox.setProgression(10, 0, 50);
        PetService.tryEvolvePet(alex, fox, stones);

        helper.assertTrue(fox.isEvolved(), "Expected Level 10 Devoted pet to evolve");
        helper.assertTrue(stones.getCount() == 2, "Expected 1 Evolution Stone to be consumed");
        helper.assertTrue(fox.getAttributeValue(Attributes.MAX_HEALTH) > preEvoHealth,
                "Expected evolved max health bonus");
        helper.assertTrue(fox.getAttributeValue(Attributes.ATTACK_DAMAGE) > preEvoAttack,
                "Expected evolved attack damage bonus");
        helper.assertTrue(fox.getDisplayName().getString().contains("Prismtail Fox"),
                "Expected evolved display name to be Prismtail Fox, got: " + fox.getDisplayName().getString());
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void evolvedStatePersistsAcrossRecallFaintSaveLoadAndDeathCopy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexEvoPersist", new Vec3(7.5, 2.0, 6.5));

        // Capture a wild Crystal Fox so we have a real crystal + roster entry
        CrystalFoxEntity wildFox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        Vec3 foxPos = helper.absoluteVec(new Vec3(8.5, 2.0, 6.5));
        wildFox.moveTo(foxPos.x, foxPos.y, foxPos.z, 0.0F, 0.0F);
        wildFox.addAffinity(100);
        level.addFreshEntity(wildFox);

        ItemStack crystal = new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get());
        PetService.tryCapturePet(alex, wildFox, crystal);
        alex.setItemInHand(InteractionHand.MAIN_HAND, crystal);
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);

        CapturedPetData summonedData = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        CrystalFoxEntity fox = (CrystalFoxEntity) level.getEntity(summonedData.activeEntityUuid().get());
        UUID petId = fox.getPetId().orElseThrow();

        fox.setProgression(10, 0, 50);
        ItemStack stone = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 1);
        PetService.tryEvolvePet(alex, fox, stone);
        helper.assertTrue(fox.isEvolved(), "Expected fox to evolve");

        double evolvedHealth = fox.getAttributeValue(Attributes.MAX_HEALTH);

        // Recall & re-summon -> evolved persists and modifiers do not double-stack
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);
        CapturedPetData recalledData = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        helper.assertTrue(recalledData.evolved(), "Expected recalled crystal snapshot to retain evolved=true");

        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);
        CapturedPetData resummonedData = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        CrystalFoxEntity resummoned = (CrystalFoxEntity) level.getEntity(resummonedData.activeEntityUuid().get());
        helper.assertTrue(resummoned != null && resummoned.isEvolved(), "Expected re-summoned pet to be evolved");
        helper.assertTrue(Math.abs(resummoned.getAttributeValue(Attributes.MAX_HEALTH) - evolvedHealth) < 0.01,
                "Expected evolved health modifier not to double-stack");

        // Faint -> evolved persists
        PetService.faintPet(resummoned);
        PetRosterData rosterAfterFaint = PetRosterData.get(alex);
        helper.assertTrue(rosterAfterFaint.getRecord(petId).map(PetRosterData.PetRecord::evolved).orElse(false),
                "Expected roster to preserve evolved=true after faint");

        // Roster NBT serialize/deserialize & death copy
        CompoundTag savedTag = rosterAfterFaint.serializeNBT(level.registryAccess());
        PetRosterData reloaded = new PetRosterData();
        reloaded.deserializeNBT(level.registryAccess(), savedTag);
        helper.assertTrue(reloaded.getRecord(petId).map(PetRosterData.PetRecord::evolved).orElse(false),
                "Expected evolved=true to persist through PetRosterData NBT save/load");

        ServerPlayer respawned = spawnTestPlayer(helper, "AlexEvoRespawn", new Vec3(6.5, 2.0, 6.5));
        PetRosterData.get(respawned).deserializeNBT(level.registryAccess(), savedTag);
        helper.assertTrue(PetRosterData.get(respawned).getRecord(petId).map(PetRosterData.PetRecord::evolved).orElse(false),
                "Expected evolved=true to persist on respawned roster copy");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void nonOwnerWildAndAlreadyEvolvedPetsAreBlocked(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexEvoOwner", new Vec3(7.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveEvoOther", new Vec3(6.5, 2.0, 6.5));

        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(8.5, 2.0, 6.5));
        fox.setProgression(12, 0, 75);

        ItemStack steveStone = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 1);
        PetService.tryEvolvePet(steve, fox, steveStone);
        helper.assertTrue(!fox.isEvolved(), "Expected non-owner not to evolve Alex's pet");
        helper.assertTrue(steveStone.getCount() == 1, "Expected non-owner stone not to be consumed");

        // Wild untamed fox
        CrystalFoxEntity wildFox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        Vec3 wildPos = helper.absoluteVec(new Vec3(9.5, 2.0, 6.5));
        wildFox.moveTo(wildPos.x, wildPos.y, wildPos.z, 0.0F, 0.0F);
        level.addFreshEntity(wildFox);

        ItemStack alexStones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 3);
        PetService.tryEvolvePet(alex, wildFox, alexStones);
        helper.assertTrue(!wildFox.isEvolved(), "Expected wild pet not to evolve");
        helper.assertTrue(alexStones.getCount() == 3, "Expected stone not to be consumed on wild pet");

        // Unsupported species (Canopy Dragonling — grows into adult mount in Stage 3, not via Evolution Stone)
        CanopyDragonlingEntity dragonling = spawnTamedPet(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex, new Vec3(10.5, 2.0, 6.5));
        dragonling.setProgression(12, 0, 75);
        PetService.tryEvolvePet(alex, dragonling, alexStones);
        helper.assertTrue(!dragonling.isEvolved(), "Expected non-evolved species not to evolve yet");
        helper.assertTrue(alexStones.getCount() == 3, "Expected stone not to be consumed on unsupported species");

        // Evolve Alex's fox once, then try evolving again -> blocked
        PetService.tryEvolvePet(alex, fox, alexStones);
        helper.assertTrue(fox.isEvolved() && alexStones.getCount() == 2, "Expected first evolution to succeed");
        PetService.tryEvolvePet(alex, fox, alexStones);
        helper.assertTrue(alexStones.getCount() == 2, "Expected already-evolved pet not to consume another stone");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void flagshipBatchSupportsAllFourSpeciesAndBoostsCombat(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexFlagship", new Vec3(7.5, 2.0, 6.5));

        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(8.0, 2.0, 6.5));
        EmberDrakeEntity drake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), alex, new Vec3(8.5, 2.0, 6.5));
        GalecornEntity galecorn = spawnTamedPet(helper, ArtilianEntities.GALECORN.get(), alex, new Vec3(9.0, 2.0, 6.5));
        CinderCragEntity crag = spawnTamedPet(helper, ArtilianEntities.CINDER_CRAG.get(), alex, new Vec3(9.5, 2.0, 6.5));
        ZaphoxEntity zaphox = spawnTamedPet(helper, ArtilianEntities.ZAPHOX.get(), alex, new Vec3(10.0, 2.0, 6.5));

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 5);
        alex.getInventory().add(new ItemStack(ArtilianItems.DRAGON_SCALE.get(), 4));
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{fox, drake, galecorn, crag, zaphox}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected flagship species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected all 5 stones to be consumed");
        helper.assertTrue(drake.getDisplayName().getString().contains("Solarwing Drake"), "Expected Solarwing Drake name");
        helper.assertTrue(galecorn.getDisplayName().getString().contains("Tempestcorn"), "Expected Tempestcorn name");
        helper.assertTrue(crag.getDisplayName().getString().contains("Magma Titan"), "Expected Magma Titan name");
        helper.assertTrue(zaphox.getDisplayName().getString().contains("Voltphox"), "Expected Voltphox name");

        // Verify evolved combat strike damages a sun-immune Husk
        Husk husk = EntityType.HUSK.create(level);
        Vec3 huskPos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk.moveTo(huskPos.x, huskPos.y, huskPos.z, 0.0F, 0.0F);
        level.addFreshEntity(husk);
        float beforeHp = husk.getHealth();
        PetService.performElementalAttack(fox, husk, level);
        helper.assertTrue(husk.getHealth() < beforeHp, "Expected evolved pet attack to damage hostile Husk");
        float beforeZaphoxHp = husk.getHealth();
        PetService.performElementalAttack(zaphox, husk, level);
        helper.assertTrue(husk.getHealth() < beforeZaphoxHp, "Expected evolved Zaphox attack to damage hostile Husk");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void standardBatchSupportsPeepkinAndSunbeamEvolutions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStdBatch", new Vec3(7.5, 2.0, 6.5));

        PeepkinEntity peepkin = spawnTamedPet(helper, ArtilianEntities.PEEPKIN.get(), alex, new Vec3(8.5, 2.0, 6.5));
        SunbeamEntity sunbeam = spawnTamedPet(helper, ArtilianEntities.SUNBEAM.get(), alex, new Vec3(9.5, 2.0, 6.5));

        double prePeepkinHp = peepkin.getAttributeValue(Attributes.MAX_HEALTH);
        double preSunbeamHp = sunbeam.getAttributeValue(Attributes.MAX_HEALTH);

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 2);
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{peepkin, sunbeam}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected both Evolution Stones to be consumed");
        helper.assertTrue(peepkin.getDisplayName().getString().contains("Starweaver"),
                "Expected Starweaver display name, got: " + peepkin.getDisplayName().getString());
        helper.assertTrue(sunbeam.getDisplayName().getString().contains("Solarchon"),
                "Expected Solarchon display name, got: " + sunbeam.getDisplayName().getString());
        helper.assertTrue(peepkin.getAttributeValue(Attributes.MAX_HEALTH) > prePeepkinHp,
                "Expected Starweaver max health bonus");
        helper.assertTrue(sunbeam.getAttributeValue(Attributes.MAX_HEALTH) > preSunbeamHp,
                "Expected Solarchon max health bonus");

        Husk husk = EntityType.HUSK.create(level);
        Vec3 huskPos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk.moveTo(huskPos.x, huskPos.y, huskPos.z, 0.0F, 0.0F);
        husk.setHealth(husk.getMaxHealth());
        level.addFreshEntity(husk);

        float beforeStarweaver = husk.getHealth();
        PetService.performElementalAttack(peepkin, husk, level);
        PetSignatureAbilities.triggerSignature(peepkin, husk, level);
        helper.assertTrue(husk.getHealth() < beforeStarweaver,
                "Expected Starweaver attack + Starlit Blink-Hex to damage hostile Husk");

        Husk husk2 = EntityType.HUSK.create(level);
        Vec3 husk2Pos = helper.absoluteVec(new Vec3(11.5, 2.0, 6.5));
        husk2.moveTo(husk2Pos.x, husk2Pos.y, husk2Pos.z, 0.0F, 0.0F);
        husk2.setHealth(husk2.getMaxHealth());
        level.addFreshEntity(husk2);

        alex.setHealth(10.0F);
        float beforeSolarchon = husk2.getHealth();
        PetService.performElementalAttack(sunbeam, husk2, level);
        PetSignatureAbilities.triggerSignature(sunbeam, husk2, level);
        helper.assertTrue(husk2.getHealth() < beforeSolarchon,
                "Expected Solarchon attack + Solar Halo Pulse to damage hostile Husk");
        helper.assertTrue(alex.getHealth() > 10.0F,
                "Expected Solarchon Solar Halo Pulse to heal damaged owner");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void standardBatchSupportsBlinkyAndVinerEvolutions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStdBatch2", new Vec3(7.5, 2.0, 6.5));

        BlinkyEntity blinky = spawnTamedPet(helper, ArtilianEntities.BLINKY.get(), alex, new Vec3(8.5, 2.0, 6.5));
        VinerEntity viner = spawnTamedPet(helper, ArtilianEntities.VINER.get(), alex, new Vec3(9.5, 2.0, 6.5));

        double preBlinkyHp = blinky.getAttributeValue(Attributes.MAX_HEALTH);
        double preVinerHp = viner.getAttributeValue(Attributes.MAX_HEALTH);

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 2);
        alex.getInventory().add(new ItemStack(ArtilianItems.WATCHERGLASS.get(), 4));
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{blinky, viner}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected both Evolution Stones to be consumed");
        helper.assertTrue(blinky.getDisplayName().getString().contains("Stargazer"),
                "Expected Stargazer display name, got: " + blinky.getDisplayName().getString());
        helper.assertTrue(viner.getDisplayName().getString().contains("Tidebloom"),
                "Expected Tidebloom display name, got: " + viner.getDisplayName().getString());
        helper.assertTrue(blinky.getAttributeValue(Attributes.MAX_HEALTH) > preBlinkyHp,
                "Expected Stargazer max health bonus");
        helper.assertTrue(viner.getAttributeValue(Attributes.MAX_HEALTH) > preVinerHp,
                "Expected Tidebloom max health bonus");

        Husk husk1 = EntityType.HUSK.create(level);
        Vec3 husk1Pos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk1.moveTo(husk1Pos.x, husk1Pos.y, husk1Pos.z, 0.0F, 0.0F);
        husk1.setHealth(husk1.getMaxHealth());
        level.addFreshEntity(husk1);

        float beforeStargazer = husk1.getHealth();
        PetSignatureAbilities.triggerSignature(blinky, husk1, level);
        PetService.performElementalAttack(blinky, husk1, level);
        helper.assertTrue(husk1.getHealth() < beforeStargazer,
                "Expected Stargazer attack + Ocular Gaze Beam to damage hostile Husk");
        helper.assertTrue(alex.hasEffect(MobEffects.NIGHT_VISION),
                "Expected Stargazer Ocular Gaze Beam to grant owner Night Vision");

        Husk husk2 = EntityType.HUSK.create(level);
        Vec3 husk2Pos = helper.absoluteVec(new Vec3(11.5, 2.0, 6.5));
        husk2.moveTo(husk2Pos.x, husk2Pos.y, husk2Pos.z, 0.0F, 0.0F);
        husk2.setHealth(husk2.getMaxHealth());
        level.addFreshEntity(husk2);

        alex.setHealth(10.0F);
        float beforeTidebloom = husk2.getHealth();
        PetSignatureAbilities.triggerSignature(viner, husk2, level);
        PetService.performElementalAttack(viner, husk2, level);
        helper.assertTrue(husk2.getHealth() < beforeTidebloom,
                "Expected Tidebloom attack + Tidal Vine Snare to damage hostile Husk");
        helper.assertTrue(alex.getHealth() > 10.0F,
                "Expected Tidebloom Tidal Vine Snare to heal damaged owner");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void standardBatchSupportsPrismlingAndFlurrywingEvolutions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStdBatch3", new Vec3(7.5, 2.0, 6.5));

        PrismlingEntity prismling = spawnTamedPet(helper, ArtilianEntities.PRISMLING.get(), alex, new Vec3(8.5, 2.0, 6.5));
        FlurrywingEntity flurrywing = spawnTamedPet(helper, ArtilianEntities.FLURRYWING.get(), alex, new Vec3(9.5, 2.0, 6.5));

        double prePrismlingHp = prismling.getAttributeValue(Attributes.MAX_HEALTH);
        double preFlurrywingHp = flurrywing.getAttributeValue(Attributes.MAX_HEALTH);

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 2);
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{prismling, flurrywing}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected both Evolution Stones to be consumed");
        helper.assertTrue(prismling.getDisplayName().getString().contains("Prismarch"),
                "Expected Prismarch display name, got: " + prismling.getDisplayName().getString());
        helper.assertTrue(flurrywing.getDisplayName().getString().contains("Glaciara"),
                "Expected Glaciara display name, got: " + flurrywing.getDisplayName().getString());
        helper.assertTrue(prismling.getAttributeValue(Attributes.MAX_HEALTH) > prePrismlingHp,
                "Expected Prismarch max health bonus");
        helper.assertTrue(flurrywing.getAttributeValue(Attributes.MAX_HEALTH) > preFlurrywingHp,
                "Expected Glaciara max health bonus");

        Husk husk1 = EntityType.HUSK.create(level);
        Vec3 husk1Pos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk1.moveTo(husk1Pos.x, husk1Pos.y, husk1Pos.z, 0.0F, 0.0F);
        husk1.setHealth(husk1.getMaxHealth());
        level.addFreshEntity(husk1);

        alex.setHealth(10.0F);
        float beforePrismarch = husk1.getHealth();
        PetSignatureAbilities.triggerSignature(prismling, husk1, level);
        PetService.performElementalAttack(prismling, husk1, level);
        helper.assertTrue(husk1.getHealth() < beforePrismarch,
                "Expected Prismarch attack + Prismatic Adaptation to damage hostile Husk");
        helper.assertTrue(alex.getHealth() > 10.0F,
                "Expected Prismarch Prismatic Adaptation to heal damaged owner");
        helper.assertTrue(alex.hasEffect(MobEffects.REGENERATION),
                "Expected Prismarch Prismatic Adaptation to grant owner Regeneration");

        Husk husk2 = EntityType.HUSK.create(level);
        Vec3 husk2Pos = helper.absoluteVec(new Vec3(11.5, 2.0, 6.5));
        husk2.moveTo(husk2Pos.x, husk2Pos.y, husk2Pos.z, 0.0F, 0.0F);
        husk2.setHealth(husk2.getMaxHealth());
        level.addFreshEntity(husk2);

        float beforeGlaciara = husk2.getHealth();
        PetSignatureAbilities.triggerSignature(flurrywing, husk2, level);
        PetService.performElementalAttack(flurrywing, husk2, level);
        helper.assertTrue(husk2.getHealth() < beforeGlaciara,
                "Expected Glaciara attack + Frost Gale Ring to damage hostile Husk");
        helper.assertTrue(husk2.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Expected Glaciara Frost Gale Ring to slow hostile Husk");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void standardBatchSupportsFrogduckAndZapkinEvolutions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStdBatch4", new Vec3(7.5, 2.0, 6.5));

        FrogduckEntity frogduck = spawnTamedPet(helper, ArtilianEntities.FROGDUCK.get(), alex, new Vec3(8.5, 2.0, 6.5));
        ZapkinEntity zapkin = spawnTamedPet(helper, ArtilianEntities.ZAPKIN.get(), alex, new Vec3(9.5, 2.0, 6.5));

        double preFrogduckHp = frogduck.getAttributeValue(Attributes.MAX_HEALTH);
        double preZapkinHp = zapkin.getAttributeValue(Attributes.MAX_HEALTH);

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 2);
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{frogduck, zapkin}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected both Evolution Stones to be consumed");
        helper.assertTrue(frogduck.getDisplayName().getString().contains("Tidequack"),
                "Expected Tidequack display name, got: " + frogduck.getDisplayName().getString());
        helper.assertTrue(zapkin.getDisplayName().getString().contains("Voltkin"),
                "Expected Voltkin display name, got: " + zapkin.getDisplayName().getString());
        helper.assertTrue(frogduck.getAttributeValue(Attributes.MAX_HEALTH) > preFrogduckHp,
                "Expected Tidequack max health bonus");
        helper.assertTrue(zapkin.getAttributeValue(Attributes.MAX_HEALTH) > preZapkinHp,
                "Expected Voltkin max health bonus");

        Husk husk1 = EntityType.HUSK.create(level);
        Vec3 husk1Pos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk1.moveTo(husk1Pos.x, husk1Pos.y, husk1Pos.z, 0.0F, 0.0F);
        husk1.setHealth(husk1.getMaxHealth());
        level.addFreshEntity(husk1);

        alex.setHealth(10.0F);
        float beforeTidequack = husk1.getHealth();
        PetSignatureAbilities.triggerSignature(frogduck, husk1, level);
        PetService.performElementalAttack(frogduck, husk1, level);
        helper.assertTrue(husk1.getHealth() < beforeTidequack,
                "Expected Tidequack attack + Tidal Splash Hop to damage hostile Husk");
        helper.assertTrue(husk1.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Expected Tidequack Tidal Splash Hop to slow hostile Husk");
        helper.assertTrue(alex.getHealth() > 10.0F,
                "Expected Tidequack Tidal Splash Hop to heal damaged owner");

        Husk husk2 = EntityType.HUSK.create(level);
        Vec3 husk2Pos = helper.absoluteVec(new Vec3(11.5, 2.0, 6.5));
        husk2.moveTo(husk2Pos.x, husk2Pos.y, husk2Pos.z, 0.0F, 0.0F);
        husk2.setHealth(husk2.getMaxHealth());
        level.addFreshEntity(husk2);

        ManaData mana = ManaData.get(alex);
        mana.trySpend(20);
        int manaBefore = mana.getMana();
        float beforeVoltkin = husk2.getHealth();
        PetSignatureAbilities.triggerSignature(zapkin, husk2, level);
        PetService.performElementalAttack(zapkin, husk2, level);
        helper.assertTrue(husk2.getHealth() < beforeVoltkin,
                "Expected Voltkin attack + Static Overcharge to damage hostile Husk");
        helper.assertTrue(mana.getMana() >= manaBefore + 14,
                "Expected Voltkin Static Overcharge to restore at least 14 Mana");
        helper.assertTrue(alex.hasEffect(MobEffects.MOVEMENT_SPEED),
                "Expected Voltkin Static Overcharge to grant owner Speed");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void standardBatchSupportsShadowWispAndFangwingEvolutions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStdBatch5", new Vec3(7.5, 2.0, 6.5));

        ShadowWispEntity shadowWisp = spawnTamedPet(helper, ArtilianEntities.SHADOW_WISP.get(), alex, new Vec3(8.5, 2.0, 6.5));
        FangwingEntity fangwing = spawnTamedPet(helper, ArtilianEntities.FANGWING.get(), alex, new Vec3(9.5, 2.0, 6.5));

        double preShadowHp = shadowWisp.getAttributeValue(Attributes.MAX_HEALTH);
        double preFangwingHp = fangwing.getAttributeValue(Attributes.MAX_HEALTH);

        ItemStack stones = new ItemStack(ArtilianItems.EVOLUTION_STONE.get(), 2);
        alex.getInventory().add(new ItemStack(ArtilianItems.WATCHERGLASS.get(), 4));
        for (ArtilianPetEntity pet : new ArtilianPetEntity[]{shadowWisp, fangwing}) {
            pet.setProgression(10, 0, 50);
            PetService.tryEvolvePet(alex, pet, stones);
            helper.assertTrue(pet.isEvolved(), "Expected species to evolve: " + pet.getType());
        }
        helper.assertTrue(stones.isEmpty(), "Expected both Evolution Stones to be consumed");
        helper.assertTrue(shadowWisp.getDisplayName().getString().contains("Umbrax"),
                "Expected Umbrax display name, got: " + shadowWisp.getDisplayName().getString());
        helper.assertTrue(fangwing.getDisplayName().getString().contains("Dreadwing"),
                "Expected Dreadwing display name, got: " + fangwing.getDisplayName().getString());
        helper.assertTrue(shadowWisp.getAttributeValue(Attributes.MAX_HEALTH) > preShadowHp,
                "Expected Umbrax max health bonus");
        helper.assertTrue(fangwing.getAttributeValue(Attributes.MAX_HEALTH) > preFangwingHp,
                "Expected Dreadwing max health bonus");

        Husk husk1 = EntityType.HUSK.create(level);
        Vec3 husk1Pos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk1.moveTo(husk1Pos.x, husk1Pos.y, husk1Pos.z, 0.0F, 0.0F);
        husk1.setHealth(husk1.getMaxHealth());
        level.addFreshEntity(husk1);

        float beforeUmbrax = husk1.getHealth();
        PetSignatureAbilities.triggerSignature(shadowWisp, husk1, level);
        PetService.performElementalAttack(shadowWisp, husk1, level);
        helper.assertTrue(husk1.getHealth() < beforeUmbrax,
                "Expected Umbrax attack + Umbral Siphon to damage hostile Husk");
        helper.assertTrue(husk1.hasEffect(MobEffects.BLINDNESS) && husk1.hasEffect(MobEffects.WEAKNESS),
                "Expected Umbrax Umbral Siphon to blind and weaken hostile Husk");
        helper.assertTrue(shadowWisp.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Expected Umbrax Umbral Siphon to grant Resistance");

        Husk husk2 = EntityType.HUSK.create(level);
        Vec3 husk2Pos = helper.absoluteVec(new Vec3(11.5, 2.0, 6.5));
        husk2.moveTo(husk2Pos.x, husk2Pos.y, husk2Pos.z, 0.0F, 0.0F);
        husk2.setHealth(husk2.getMaxHealth());
        level.addFreshEntity(husk2);

        float beforeDreadwing = husk2.getHealth();
        PetSignatureAbilities.triggerSignature(fangwing, husk2, level);
        PetService.performElementalAttack(fangwing, husk2, level);
        helper.assertTrue(husk2.getHealth() < beforeDreadwing,
                "Expected Dreadwing attack + Nightfang Lunge to damage hostile Husk");
        helper.assertTrue(husk2.hasEffect(MobEffects.WEAKNESS),
                "Expected Dreadwing Nightfang Lunge to weaken hostile Husk");
        helper.assertTrue(fangwing.hasEffect(MobEffects.MOVEMENT_SPEED) && fangwing.hasEffect(MobEffects.DAMAGE_BOOST),
                "Expected Dreadwing Nightfang Lunge to grant Speed and Strength");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 20)
    public static void evolutionShardAndStoneRecipesRegistered(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var recipes = level.getRecipeManager();
        helper.assertTrue(recipes.byKey(ArtilianMod.id("evolution_shard")).isPresent(),
                "Expected evolution_shard recipe to be registered");
        helper.assertTrue(recipes.byKey(ArtilianMod.id("evolution_stone")).isPresent(),
                "Expected evolution_stone recipe to be registered");
        helper.succeed();
    }
}
