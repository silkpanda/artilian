package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CapturedPetData;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.EmberDrakeEntity;
import com.silkpanda.artilian.pet.GalecornEntity;
import com.silkpanda.artilian.pet.PetBattleArenaBlockEntity;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.pet.PetRosterData;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PetSparringService;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianDataComponents;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.safety.KidSafeTargets;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.Optional;
import java.util.UUID;

/** Phase 8 Stage 4: Pet Battle Arena & Friendly Sparring GameTests + P8-01 security probe. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PetBattleArenaGameTests {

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
        pet.addAffinity(ArtilianPetEntity.MAX_AFFINITY);
        level.addFreshEntity(pet);
        return pet;
    }

    private static PetBattleArenaBlockEntity placeArena(GameTestHelper helper, BlockPos relPos) {
        helper.setBlock(relPos, ArtilianBlocks.PET_BATTLE_ARENA.get().defaultBlockState());
        BlockPos abs = helper.absolutePos(relPos);
        return (PetBattleArenaBlockEntity) helper.getLevel().getBlockEntity(abs);
    }

    private static ItemStack registerPetInCrystalAndRoster(
            ServerPlayer owner, ArtilianPetEntity pet) {
        UUID petId = pet.getPetId().orElseThrow();
        CapturedPetData data = new CapturedPetData(
                petId,
                EntityType.getKey(pet.getType()),
                pet.getPrimaryElement(),
                pet.getSecondaryElement(),
                owner.getUUID(),
                owner.getGameProfile().getName(),
                Optional.empty(),
                pet.getHealth(),
                pet.getMaxHealth(),
                false,
                0L,
                true,
                Optional.of(pet.getUUID()),
                pet.getPetLevel(),
                pet.getPetXp(),
                pet.getFriendship(),
                pet.isEvolved()
        );
        ItemStack crystal = new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get());
        crystal.set(ArtilianDataComponents.CAPTURED_PET.get(), data);
        owner.getInventory().setItem(0, crystal);
        PetRosterData.get(owner).putRecord(petId, new PetRosterData.PetRecord(
                pet.getUUID(), false, 0L, pet.getHealth(), pet.getMaxHealth(), null,
                pet.getPetLevel(), pet.getPetXp(), pet.getFriendship(), pet.isEvolved()));
        return crystal;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 120)
    public static void twoPlayersRegisterAndCompleteFriendlySparWithFullAutoHealAndRewards(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos arenaRel = new BlockPos(7, 2, 7);
        PetBattleArenaBlockEntity arena = placeArena(helper, arenaRel);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexArena", new Vec3(6.0, 2.0, 7.0));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveArena", new Vec3(9.0, 2.0, 7.0));

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(6.5, 2.0, 7.5));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(8.5, 2.0, 7.5));
        registerPetInCrystalAndRoster(alex, alexFox);
        registerPetInCrystalAndRoster(steve, steveDrake);

        helper.assertTrue(arena.handleInteract(level, alex), "Expected Alex to register Corner A");
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.WAITING_CHALLENGER,
                "Expected arena to wait for challenger");

        helper.assertTrue(arena.handleInteract(level, steve), "Expected Steve to register Corner B");
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.COUNTDOWN,
                "Expected arena to enter COUNTDOWN");

        // Advance countdown
        for (int i = 0; i < PetSparringService.COUNTDOWN_TICKS; i++) {
            PetBattleArenaBlockEntity.serverTick(level, arena.getBlockPos(), arena.getBlockState(), arena);
        }
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.ACTIVE,
                "Expected arena to transition to ACTIVE after countdown");
        helper.assertTrue(alexFox.isSparring() && steveDrake.isSparring(),
                "Expected both pets to enter sparring state");

        // Apply negative debuffs and fire to confirm post-spar cleanup
        alexFox.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
        steveDrake.igniteForSeconds(5.0F);

        // Fight until knockout (reset invulnerableTime between simulated same-tick hits)
        for (int hit = 0; hit < 20 && arena.getState() == PetBattleArenaBlockEntity.ArenaState.ACTIVE; hit++) {
            alexFox.invulnerableTime = 0;
            PetService.performElementalAttack(steveDrake, alexFox, level);
        }

        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.IDLE,
                "Expected arena to reset to IDLE after knockout");
        helper.assertTrue(alexFox.isAlive() && steveDrake.isAlive(),
                "Expected both sparring pets to survive knockout");
        helper.assertTrue(!alexFox.isSparring() && !steveDrake.isSparring(),
                "Expected sparring state to clear on both pets");
        helper.assertTrue(Math.abs(alexFox.getHealth() - alexFox.getMaxHealth()) < 0.01F,
                "Expected defeated pet to auto-heal to full HP");
        helper.assertTrue(Math.abs(steveDrake.getHealth() - steveDrake.getMaxHealth()) < 0.01F,
                "Expected winning pet to auto-heal to full HP");
        helper.assertTrue(!alexFox.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !steveDrake.isOnFire(),
                "Expected negative effects and fire to be cleared after spar");
        helper.assertTrue(steveDrake.getPetLevel() == 2
                        && steveDrake.getPetXp() == 0
                        && steveDrake.getFriendship() == PetSparringService.WINNER_FRIENDSHIP,
                "Expected winner XP/friendship rewards (Lv 2, 0 XP, 8 Friendship), got Lv="
                        + steveDrake.getPetLevel() + " XP=" + steveDrake.getPetXp()
                        + " Friendship=" + steveDrake.getFriendship()
                        + " alexLv=" + alexFox.getPetLevel() + " alexXp=" + alexFox.getPetXp());
        helper.assertTrue(alexFox.getPetXp() == PetSparringService.RUNNER_UP_XP
                        && alexFox.getFriendship() == PetSparringService.RUNNER_UP_FRIENDSHIP,
                "Expected runner-up XP/friendship rewards");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void p8_01_sparringKnockoutNeverCausesFaintCrystalCooldownOrItemLoss(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos arenaRel = new BlockPos(7, 2, 7);
        PetBattleArenaBlockEntity arena = placeArena(helper, arenaRel);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexP801", new Vec3(6.0, 2.0, 7.0));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveP801", new Vec3(9.0, 2.0, 7.0));

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(6.5, 2.0, 7.5));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(8.5, 2.0, 7.5));
        ItemStack alexCrystal = registerPetInCrystalAndRoster(alex, alexFox);
        registerPetInCrystalAndRoster(steve, steveDrake);

        arena.handleInteract(level, alex);
        arena.handleInteract(level, steve);
        for (int i = 0; i < PetSparringService.COUNTDOWN_TICKS; i++) {
            PetBattleArenaBlockEntity.serverTick(level, arena.getBlockPos(), arena.getBlockState(), arena);
        }
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.ACTIVE,
                "Expected ACTIVE spar before lethal hit");

        // Deal massive lethal damage during spar
        alexFox.hurt(level.damageSources().mobAttack(steveDrake), 200.0F);

        helper.assertTrue(alexFox.isAlive() && !alexFox.isRemoved(),
                "EXPLOITED P8-01: Sparring knockout removed or killed Alex's pet");
        helper.assertTrue(Math.abs(alexFox.getHealth() - alexFox.getMaxHealth()) < 0.01F,
                "EXPLOITED P8-01: Defeated sparring pet was not auto-healed to full HP");

        PetRosterData.PetRecord record = PetRosterData.get(alex).getRecord(alexFox.getPetId().orElseThrow()).orElseThrow();
        helper.assertTrue(!record.fainted() && record.readyAtTick() == 0L,
                "EXPLOITED P8-01: Sparring knockout triggered fainted state or crystal cooldown in PetRosterData");

        CapturedPetData crystalData = alexCrystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        helper.assertTrue(crystalData != null && !crystalData.fainted() && crystalData.readyAtTick() == 0L,
                "EXPLOITED P8-01: Sparring knockout marked CaptureCrystal as fainted");
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.IDLE,
                "Expected arena to return to IDLE");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void sparringSignaturesAndCombatSpareBystandersPlayersAndChester(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos arenaRel = new BlockPos(7, 2, 7);
        PetBattleArenaBlockEntity arena = placeArena(helper, arenaRel);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexSigSpar", new Vec3(6.0, 2.0, 7.0));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveSigSpar", new Vec3(9.0, 2.0, 7.0));
        ServerPlayer bystander = spawnTestPlayer(helper, "Bystander", new Vec3(7.5, 2.0, 8.5));

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(6.8, 2.0, 7.2));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(8.2, 2.0, 7.2));
        GalecornEntity nonSparringPet = spawnTamedPet(helper, ArtilianEntities.GALECORN.get(), bystander, new Vec3(7.5, 2.0, 8.0));

        ChesterEntity chester = ArtilianEntities.CHESTER.get().create(level);
        Vec3 cPos = helper.absoluteVec(new Vec3(7.5, 2.0, 6.2));
        chester.moveTo(cPos.x, cPos.y, cPos.z, 0.0F, 0.0F);
        chester.setOwner(bystander);
        level.addFreshEntity(chester);

        Villager villager = EntityType.VILLAGER.create(level);
        Vec3 vPos = helper.absoluteVec(new Vec3(7.5, 2.0, 8.8));
        villager.moveTo(vPos.x, vPos.y, vPos.z, 0.0F, 0.0F);
        level.addFreshEntity(villager);

        arena.handleInteract(level, alex);
        arena.handleInteract(level, steve);
        for (int i = 0; i < PetSparringService.COUNTDOWN_TICKS; i++) {
            PetBattleArenaBlockEntity.serverTick(level, arena.getBlockPos(), arena.getBlockState(), arena);
        }

        float bystanderHpBefore = bystander.getHealth();
        float villagerHpBefore = villager.getHealth();
        float nonSparHpBefore = nonSparringPet.getHealth();
        float chesterHpBefore = chester.getHealth();
        float drakeHpBefore = steveDrake.getHealth();

        PetService.performElementalAttack(alexFox, steveDrake, level);
        PetSignatureAbilities.triggerSignature(alexFox, steveDrake, level);
        PetSignatureAbilities.triggerSignature(steveDrake, alexFox, level);

        helper.assertTrue(steveDrake.getHealth() < drakeHpBefore || !alexFox.isSparring(),
                "Expected sparring attack/signature to damage sparring opponent");
        helper.assertTrue(bystander.getHealth() == bystanderHpBefore, "Bystander player must take zero damage");
        helper.assertTrue(villager.getHealth() == villagerHpBefore, "Villager must take zero damage");
        helper.assertTrue(nonSparringPet.getHealth() == nonSparHpBefore, "Non-sparring pet must take zero damage");
        helper.assertTrue(chester.getHealth() == chesterHpBefore, "Chester must take zero damage");
        helper.assertTrue(villager.getActiveEffects().isEmpty() && nonSparringPet.getActiveEffects().isEmpty(),
                "Bystanders must receive zero signature debuffs");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void arenaBlocksSpectatorsSamePlayerDoubleEntryBusyHijackAndSupportsSafeCancel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos arenaRel = new BlockPos(7, 2, 7);
        PetBattleArenaBlockEntity arena = placeArena(helper, arenaRel);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexCancel", new Vec3(6.0, 2.0, 7.0));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveCancel", new Vec3(9.0, 2.0, 7.0));
        ServerPlayer spectator = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "SpecArena")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        Vec3 specPos = helper.absoluteVec(new Vec3(7.5, 2.0, 9.0));
        spectator.setPos(specPos.x, specPos.y, specPos.z);

        // No pet nearby -> blocked
        helper.assertTrue(!arena.handleInteract(level, alex),
                "Expected player without nearby pet to be refused");

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(6.5, 2.0, 7.5));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(8.5, 2.0, 7.5));
        spawnTamedPet(helper, ArtilianEntities.GALECORN.get(), spectator, new Vec3(7.5, 2.0, 8.5));

        // Spectator -> blocked
        helper.assertTrue(!arena.handleInteract(level, spectator),
                "Expected spectator to be refused");

        // Corner A + same-player double-entry -> blocked
        helper.assertTrue(arena.handleInteract(level, alex), "Expected Alex to register Corner A");
        helper.assertTrue(!arena.handleInteract(level, alex),
                "Expected same player not to register twice");

        // Corner B -> countdown -> active
        helper.assertTrue(arena.handleInteract(level, steve), "Expected Steve to register Corner B");
        for (int i = 0; i < PetSparringService.COUNTDOWN_TICKS; i++) {
            PetBattleArenaBlockEntity.serverTick(level, arena.getBlockPos(), arena.getBlockState(), arena);
        }
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.ACTIVE,
                "Expected ACTIVE spar");

        // Busy hijack by 3rd player -> blocked
        ServerPlayer third = spawnTestPlayer(helper, "ThirdArena", new Vec3(7.5, 2.0, 5.0));
        spawnTamedPet(helper, ArtilianEntities.GALECORN.get(), third, new Vec3(7.5, 2.0, 5.5));
        helper.assertTrue(!arena.handleInteract(level, third),
                "Expected 3rd player to be blocked while arena is busy");

        // Damage Alex's fox, then Shift+Right-Click cancel by Alex -> auto-heals and resets
        alexFox.setHealth(4.0F);
        alex.setShiftKeyDown(true);
        helper.assertTrue(arena.handleInteract(level, alex),
                "Expected participant Shift+Interact to cancel active spar");
        helper.assertTrue(arena.getState() == PetBattleArenaBlockEntity.ArenaState.IDLE,
                "Expected arena to reset to IDLE on cancel");
        helper.assertTrue(!alexFox.isSparring() && !steveDrake.isSparring(),
                "Expected spar state cleared on cancel");
        helper.assertTrue(Math.abs(alexFox.getHealth() - alexFox.getMaxHealth()) < 0.01F,
                "Expected cancelled spar to auto-heal damaged pet to full HP");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void normalUnpairedTamedPetsRemainKidSafeOutsideArena(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSafeOut", new Vec3(6.0, 2.0, 7.0));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveSafeOut", new Vec3(9.0, 2.0, 7.0));

        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(6.5, 2.0, 7.5));
        EmberDrakeEntity steveDrake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), steve, new Vec3(8.5, 2.0, 7.5));

        helper.assertTrue(!alexFox.canAttack(steveDrake),
                "Unpaired tamed pets must never attack each other outside an active spar");
        helper.assertTrue(!PetService.performElementalAttack(alexFox, steveDrake, level),
                "performElementalAttack must refuse unpaired tamed pets");
        helper.assertTrue(!KidSafeTargets.isValidOffensiveTarget(alex, steveDrake),
                "KidSafeTargets must always spare other players' tamed pets");
        helper.succeed();
    }
}
