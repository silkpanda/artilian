package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.EmberDrakeEntity;
import com.silkpanda.artilian.pet.FlurrywingEntity;
import com.silkpanda.artilian.pet.FrogduckEntity;
import com.silkpanda.artilian.pet.PetElementalSynergies;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.pet.PrismlingEntity;
import com.silkpanda.artilian.pet.StormDragonlingEntity;
import com.silkpanda.artilian.pet.SunbeamEntity;
import com.silkpanda.artilian.pet.VinerEntity;
import com.silkpanda.artilian.pet.ZapkinEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.Set;
import java.util.UUID;

/** Phase 6 Stage 3: Pet Signature Abilities, Stances, Command Whistle & Elemental Synergies GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PetAbilitiesAndStancesGameTests {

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

    private static ChesterEntity spawnOwnedChester(GameTestHelper helper, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 abs = helper.absoluteVec(relPos);
        chester.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        chester.setOwner(owner);
        level.addFreshEntity(chester);
        return chester;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void whistleCyclesStanceAndPassiveHoldBlockAttacks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStance", new Vec3(7.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(8.5, 2.0, 6.5));

        Husk husk = EntityType.HUSK.create(level);
        Vec3 huskPos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        husk.moveTo(huskPos.x, huskPos.y, huskPos.z, 0.0F, 0.0F);
        husk.setNoAi(true);
        level.addFreshEntity(husk);

        ItemStack whistle = new ItemStack(ArtilianItems.PET_WHISTLE.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, whistle);

        helper.assertTrue(fox.getStance() == PetStance.GUARD, "Default pet stance must be GUARD");
        helper.assertTrue(fox.canAttack(husk), "GUARD stance must allow attacking valid hostiles");

        // Cycle GUARD -> AGGRESSIVE
        whistle.interactLivingEntity(alex, fox, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.getStance() == PetStance.AGGRESSIVE, "First whistle click should set AGGRESSIVE");
        helper.assertTrue(fox.canAttack(husk), "AGGRESSIVE stance must allow attacking valid hostiles");

        // Cycle AGGRESSIVE -> PASSIVE
        whistle.interactLivingEntity(alex, fox, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.getStance() == PetStance.PASSIVE, "Second whistle click should set PASSIVE");
        helper.assertFalse(fox.canAttack(husk), "PASSIVE stance must block attacking");
        helper.assertTrue(fox.canFollow(), "PASSIVE stance must still allow following owner");

        // Cycle PASSIVE -> HOLD
        whistle.interactLivingEntity(alex, fox, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.getStance() == PetStance.HOLD, "Third whistle click should set HOLD");
        helper.assertFalse(fox.canAttack(husk), "HOLD stance must block attacking");
        helper.assertFalse(fox.canFollow(), "HOLD stance must prevent following owner");

        // Cycle HOLD -> GUARD
        whistle.interactLivingEntity(alex, fox, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.getStance() == PetStance.GUARD, "Fourth whistle click should cycle back to GUARD");

        husk.discard();
        fox.discard();
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void whistleSparesOtherPlayersPets(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexOwner", new Vec3(6.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveOther", new Vec3(8.5, 2.0, 6.5));
        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(7.5, 2.0, 6.5));

        ItemStack steveWhistle = new ItemStack(ArtilianItems.PET_WHISTLE.get());
        steve.setItemInHand(InteractionHand.MAIN_HAND, steveWhistle);

        // Steve tries to cycle Alex's pet -> must be rejected and remain GUARD.
        steveWhistle.interactLivingEntity(steve, alexFox, InteractionHand.MAIN_HAND);
        helper.assertTrue(alexFox.getStance() == PetStance.GUARD,
                "Another player's Pet Command Whistle must not change Alex's pet stance");

        alexFox.discard();
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void whistleRalliesAndHealsOwnPetsOnly(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexRally", new Vec3(7.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveRally", new Vec3(9.5, 2.0, 6.5));

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(7.5, 2.0, 8.5));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(9.5, 2.0, 8.5));

        alexFox.setHealth(alexFox.getMaxHealth() - 4.0F);
        steveDrake.setHealth(steveDrake.getMaxHealth() - 4.0F);
        float steveBefore = steveDrake.getHealth();

        ItemStack alexWhistle = new ItemStack(ArtilianItems.PET_WHISTLE.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, alexWhistle);
        alexWhistle.use(level, alex, InteractionHand.MAIN_HAND);

        helper.assertTrue(alexFox.getHealth() > alexFox.getMaxHealth() - 4.0F,
                "Rally must heal Alex's own pet");
        helper.assertTrue(alexFox.hasEffect(MobEffects.MOVEMENT_SPEED),
                "Rally must grant Speed I to Alex's own pet");
        helper.assertTrue(steveDrake.getHealth() == steveBefore,
                "Alex's rally must not heal Steve's pet");
        helper.assertFalse(steveDrake.hasEffect(MobEffects.MOVEMENT_SPEED),
                "Alex's rally must not buff Steve's pet");

        alexFox.discard();
        steveDrake.discard();
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void speciesSignatureAbilitiesHitHostilesAndSpareKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSig", new Vec3(7.5, 2.0, 6.5));

        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(7.5, 2.0, 7.5));
        EmberDrakeEntity drake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), alex, new Vec3(8.0, 2.0, 7.5));
        StormDragonlingEntity storm = spawnTamedPet(helper, ArtilianEntities.STORM_DRAGONLING.get(), alex, new Vec3(7.0, 2.0, 7.5));
        SunbeamEntity sunbeam = spawnTamedPet(helper, ArtilianEntities.SUNBEAM.get(), alex, new Vec3(7.5, 2.0, 7.0));
        VinerEntity viner = spawnTamedPet(helper, ArtilianEntities.VINER.get(), alex, new Vec3(7.5, 2.0, 8.0));

        Husk husk = EntityType.HUSK.create(level);
        Vec3 huskPos = helper.absoluteVec(new Vec3(8.5, 2.0, 8.0));
        husk.moveTo(huskPos.x, huskPos.y, huskPos.z, 0.0F, 0.0F);
        husk.setNoAi(true);
        level.addFreshEntity(husk);

        Villager villager = EntityType.VILLAGER.create(level);
        Vec3 vilPos = helper.absoluteVec(new Vec3(8.5, 2.0, 7.5));
        villager.moveTo(vilPos.x, vilPos.y, vilPos.z, 0.0F, 0.0F);
        villager.setNoAi(true);
        level.addFreshEntity(villager);

        ChesterEntity chester = spawnOwnedChester(helper, alex, new Vec3(8.0, 2.0, 8.0));

        float vilHpBefore = villager.getHealth();
        float chesterHpBefore = chester.getHealth();

        PetSignatureAbilities.triggerSignature(fox, husk, level);
        PetSignatureAbilities.triggerSignature(drake, husk, level);
        PetSignatureAbilities.triggerSignature(storm, husk, level);
        PetSignatureAbilities.triggerSignature(sunbeam, husk, level);
        PetSignatureAbilities.triggerSignature(viner, husk, level);

        helper.assertTrue(husk.getHealth() < husk.getMaxHealth(),
                "Species signature abilities must damage hostile Husk");
        helper.assertTrue(husk.hasEffect(MobEffects.GLOWING) && husk.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Species signature abilities must apply Glowing and Slowness to hostile Husk");
        helper.assertTrue(alex.hasEffect(MobEffects.FIRE_RESISTANCE) && alex.hasEffect(MobEffects.ABSORPTION),
                "Ember Drake and Sunbeam signatures must buff owner");

        helper.assertTrue(villager.getHealth() == vilHpBefore && !villager.isOnFire(),
                "Signature abilities must never harm or ignite Villager");
        helper.assertTrue(chester.getHealth() == chesterHpBefore && !chester.isOnFire(),
                "Signature abilities must never harm or ignite Chester");

        // Zero fire blocks placed in arena
        BlockPos absHusk = helper.absolutePos(new BlockPos(8, 2, 8));
        helper.assertFalse(level.getBlockState(absHusk).is(Blocks.FIRE),
                "Signature abilities must never place terrain fire blocks");

        husk.discard();
        villager.discard();
        chester.discard();
        fox.discard();
        drake.discard();
        storm.discard();
        sunbeam.discard();
        viner.discard();
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void elementalSynergiesActivateBoostDamageAndBuffOwner(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSynergy", new Vec3(7.5, 2.0, 6.5));

        EmberDrakeEntity drake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), alex, new Vec3(7.5, 2.0, 7.5));
        FrogduckEntity frogduck = spawnTamedPet(helper, ArtilianEntities.FROGDUCK.get(), alex, new Vec3(8.5, 2.0, 7.5));

        Set<PetElementalSynergies.Synergy> active = PetElementalSynergies.activeSynergiesFor(alex, level);
        helper.assertTrue(active.contains(PetElementalSynergies.Synergy.STEAM_SURGE),
                "Ember Drake (FIRE) + Frogduck (WATER) must activate STEAM_SURGE");
        helper.assertTrue(PetElementalSynergies.damageMultiplierFor(drake, level) >= 1.15F,
                "STEAM_SURGE must provide >= 1.15x synergy damage multiplier");

        PetElementalSynergies.tickPlayerSynergies(alex);
        helper.assertTrue(alex.hasEffect(MobEffects.FIRE_RESISTANCE),
                "STEAM_SURGE synergy tick must grant Fire Resistance to owner");

        // Switch to Electric + Ice -> SUPERCONDUCTOR
        drake.discard();
        frogduck.discard();
        ZapkinEntity zapkin = spawnTamedPet(helper, ArtilianEntities.ZAPKIN.get(), alex, new Vec3(7.5, 2.0, 7.5));
        FlurrywingEntity flurry = spawnTamedPet(helper, ArtilianEntities.FLURRYWING.get(), alex, new Vec3(8.5, 2.0, 7.5));

        Set<PetElementalSynergies.Synergy> superActive = PetElementalSynergies.activeSynergiesFor(alex, level);
        helper.assertTrue(superActive.contains(PetElementalSynergies.Synergy.SUPERCONDUCTOR),
                "Zapkin (ELECTRIC) + Flurrywing (ICE) must activate SUPERCONDUCTOR");
        helper.assertTrue(PetElementalSynergies.damageMultiplierFor(zapkin, level) >= 1.20F,
                "SUPERCONDUCTOR must provide >= 1.20x synergy damage multiplier");

        // Prismling wildcard pairing with Flurrywing (ICE) -> activates SUPERCONDUCTOR
        zapkin.discard();
        PrismlingEntity prismling = spawnTamedPet(helper, ArtilianEntities.PRISMLING.get(), alex, new Vec3(7.5, 2.0, 7.5));
        Set<PetElementalSynergies.Synergy> wildcardActive = PetElementalSynergies.activeSynergiesFor(alex, level);
        helper.assertTrue(wildcardActive.contains(PetElementalSynergies.Synergy.SUPERCONDUCTOR),
                "Prismling wildcard + Flurrywing (ICE) must activate SUPERCONDUCTOR");

        flurry.discard();
        prismling.discard();
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void stancePersistsThroughSaveAndLoad(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSaveStance", new Vec3(7.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(7.5, 2.0, 7.5));
        fox.setStance(PetStance.HOLD);

        CompoundTag saved = new CompoundTag();
        fox.addAdditionalSaveData(saved);
        fox.discard();

        CrystalFoxEntity reloaded = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        reloaded.readAdditionalSaveData(saved);
        helper.assertTrue(reloaded.getStance() == PetStance.HOLD,
                "Pet stance HOLD must survive NBT save and load");
        reloaded.discard();
        helper.succeed();
    }
}
