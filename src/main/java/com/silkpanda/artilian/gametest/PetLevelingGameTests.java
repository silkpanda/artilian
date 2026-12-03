package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.CapturedPetData;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.PetProgression;
import com.silkpanda.artilian.pet.PetRosterData;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.registry.ArtilianDataComponents;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.UUID;

/** Phase 8 Stage 1: Pet Leveling, XP & Friendship Progression GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PetLevelingGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static CrystalFoxEntity spawnTamedFox(GameTestHelper helper, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        Vec3 abs = helper.absoluteVec(relPos);
        fox.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        fox.setOwner(owner);
        fox.setPetId(UUID.randomUUID());
        level.addFreshEntity(fox);
        return fox;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void combatAndTreatAwardXpLevelUpAndScaleStats(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexLevel", new Vec3(7.5, 2.0, 6.5));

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
        helper.assertTrue(summonedData != null && summonedData.activeEntityUuid().isPresent(),
                "Expected fox to be summoned from Capture Crystal");

        CrystalFoxEntity fox = (CrystalFoxEntity) level.getEntity(summonedData.activeEntityUuid().get());
        helper.assertTrue(fox != null, "Expected summoned Crystal Fox entity");

        double baseMaxHealth = fox.getAttributeValue(Attributes.MAX_HEALTH);
        double baseAttack = fox.getAttributeValue(Attributes.ATTACK_DAMAGE);

        // Feed Biome Treats (12 XP each -> 2 treats = 24 XP -> Level 2 with 4 XP)
        ItemStack treats = new ItemStack(ArtilianItems.BIOME_TREAT.get(), 4);
        PetService.feedBiomeTreat(alex, fox, treats);
        PetService.feedBiomeTreat(alex, fox, treats);

        // Also hit a sun-immune Husk to award combat XP
        Husk husk = EntityType.HUSK.create(level);
        Vec3 huskPos = helper.absoluteVec(new Vec3(9.5, 2.0, 6.5));
        husk.moveTo(huskPos.x, huskPos.y, huskPos.z, 0.0F, 0.0F);
        level.addFreshEntity(husk);
        PetService.performElementalAttack(fox, husk, level);

        helper.assertTrue(fox.getPetLevel() >= 2, "Expected fox to reach at least Level 2");
        double leveledMaxHealth = fox.getAttributeValue(Attributes.MAX_HEALTH);
        double leveledAttack = fox.getAttributeValue(Attributes.ATTACK_DAMAGE);
        helper.assertTrue(leveledMaxHealth > baseMaxHealth,
                "Expected max health to scale with level");
        helper.assertTrue(leveledAttack > baseAttack,
                "Expected attack damage to scale with level");

        int expectedLevel = fox.getPetLevel();
        int expectedXp = fox.getPetXp();

        // Recall and re-summon: level/XP preserved and modifiers do not double-stack
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);

        CapturedPetData resummonedData = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        CrystalFoxEntity resummoned = (CrystalFoxEntity) level.getEntity(resummonedData.activeEntityUuid().get());
        helper.assertTrue(resummoned != null, "Expected fox to re-summon");
        helper.assertTrue(resummoned.getPetLevel() == expectedLevel,
                "Expected level to persist across recall/summon");
        helper.assertTrue(resummoned.getPetXp() == expectedXp,
                "Expected XP to persist across recall/summon");
        helper.assertTrue(Math.abs(resummoned.getAttributeValue(Attributes.MAX_HEALTH) - leveledMaxHealth) < 0.01,
                "Expected max health modifier not to double-stack");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void friendshipIncreasesFromTreatsAndPettingWithCooldown(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexFriend", new Vec3(7.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedFox(helper, alex, new Vec3(8.5, 2.0, 6.5));

        helper.assertTrue(PetService.petCompanion(alex, fox), "Owner petting should succeed");
        helper.assertTrue(fox.getFriendship() == PetProgression.FRIENDSHIP_PER_PET,
                "Expected petting to award friendship");

        // Immediate second pet should be blocked by cooldown
        PetService.petCompanion(alex, fox);
        helper.assertTrue(fox.getFriendship() == PetProgression.FRIENDSHIP_PER_PET,
                "Expected petting cooldown to block immediate extra gain");

        ItemStack treat = new ItemStack(ArtilianItems.BIOME_TREAT.get(), 2);
        PetService.feedBiomeTreat(alex, fox, treat);
        helper.assertTrue(
                fox.getFriendship() == PetProgression.FRIENDSHIP_PER_PET + PetProgression.FRIENDSHIP_PER_TREAT,
                "Expected Biome Treat to add friendship");

        helper.assertTrue(PetProgression.combatDamageMultiplier(1, 50) > 1.0F,
                "Expected Devoted bond (50+) to boost combat multiplier");
        helper.assertTrue(
                PetProgression.combatDamageMultiplier(1, 100) > PetProgression.combatDamageMultiplier(1, 50),
                "Expected Soulbound bond (100) to exceed Devoted multiplier");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void milestonesReduceSignatureCooldownAndFaintRecoveryWithoutLosingProgress(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMilestone", new Vec3(7.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedFox(helper, alex, new Vec3(8.5, 2.0, 6.5));
        UUID petId = fox.getPetId().orElseThrow();

        fox.setProgression(10, 10, 100);
        helper.assertTrue(PetProgression.signatureCooldownForLevel(10) == 45,
                "Expected Level 10 milestone to reduce signature cooldown to 45t");
        helper.assertTrue(PetProgression.signatureCooldownForLevel(1) == 60,
                "Expected Level 1 signature cooldown to remain 60t");
        helper.assertTrue(PetProgression.faintRecoveryTicks(10, 100) == 60,
                "Expected Lv 5+ and Friendship 100 to reduce faint recovery to 60t");

        long gameTime = level.getGameTime();
        PetService.faintPet(fox);

        PetRosterData.PetRecord record = PetRosterData.get(alex).getRecord(petId).orElseThrow();
        helper.assertTrue(record.fainted(), "Expected fainted flag set");
        helper.assertTrue(record.level() == 10 && record.xp() == 10 && record.friendship() == 100,
                "Expected progression to be preserved on faint");
        helper.assertTrue(record.readyAtTick() == gameTime + 60L,
                "Expected reduced 60-tick faint recovery timestamp");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void progressionPersistsInRosterSaveLoadAndDeathCopy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexPersist", new Vec3(7.5, 2.0, 6.5));
        UUID petId = UUID.randomUUID();

        PetRosterData original = PetRosterData.get(alex);
        original.putRecord(petId, new PetRosterData.PetRecord(null, false, 0L, 18.0F, 22.0F, "Sparky", 7, 42, 80));

        CompoundTag saved = original.serializeNBT(level.registryAccess());
        PetRosterData reloaded = new PetRosterData();
        reloaded.deserializeNBT(level.registryAccess(), saved);

        PetRosterData.PetRecord loadedRecord = reloaded.getRecord(petId).orElseThrow();
        helper.assertTrue(loadedRecord.level() == 7, "Expected level 7 after NBT round-trip");
        helper.assertTrue(loadedRecord.xp() == 42, "Expected xp 42 after NBT round-trip");
        helper.assertTrue(loadedRecord.friendship() == 80, "Expected friendship 80 after NBT round-trip");
        helper.assertTrue("Sparky".equals(loadedRecord.customName()), "Expected custom name preserved");

        // Reconcile a stale Capture Crystal against the roster
        ItemStack crystal = new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get());
        CapturedPetData stale = new CapturedPetData(
                petId,
                EntityType.getKey(ArtilianEntities.CRYSTAL_FOX.get()),
                com.silkpanda.artilian.pet.PetElement.CRYSTAL,
                java.util.Optional.empty(),
                alex.getUUID(),
                alex.getGameProfile().getName(),
                java.util.Optional.empty(),
                12.0F,
                16.0F,
                false,
                0L,
                false,
                java.util.Optional.empty(),
                1,
                0,
                0
        );
        crystal.set(ArtilianDataComponents.CAPTURED_PET.get(), stale);
        alex.setItemInHand(InteractionHand.MAIN_HAND, crystal);
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);

        CapturedPetData synced = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        helper.assertTrue(synced != null && synced.level() == 7 && synced.xp() == 42 && synced.friendship() == 80,
                "Expected Capture Crystal to reconcile progression from PetRosterData");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void nonOwnerCannotFeedOrPetToModifyProgression(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexOwner", new Vec3(7.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveOther", new Vec3(9.5, 2.0, 6.5));
        CrystalFoxEntity fox = spawnTamedFox(helper, alex, new Vec3(8.5, 2.0, 6.5));

        ItemStack treat = new ItemStack(ArtilianItems.BIOME_TREAT.get(), 1);
        PetService.feedBiomeTreat(steve, fox, treat);
        helper.assertTrue(!PetService.petCompanion(steve, fox),
                "Non-owner petting must be rejected");
        helper.assertTrue(fox.getPetLevel() == 1 && fox.getPetXp() == 0 && fox.getFriendship() == 0,
                "Non-owner interactions must not change pet progression");
        helper.succeed();
    }
}
