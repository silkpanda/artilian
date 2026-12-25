package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.AmberDragonlingEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CapturedPetData;
import com.silkpanda.artilian.pet.DragonMount;
import com.silkpanda.artilian.pet.PetDragonEntity;
import com.silkpanda.artilian.pet.PetRosterData;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.StormDragonlingEntity;
import com.silkpanda.artilian.registry.ArtilianDataComponents;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.UUID;

/** Phase 8 Stage 3: Rideable Adult Dragon Mounts GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class DragonMountGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static <T extends PetDragonEntity> T spawnTamedDragon(
            GameTestHelper helper, EntityType<T> type, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        T dragon = type.create(level);
        Vec3 abs = helper.absoluteVec(relPos);
        dragon.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        dragon.setOwner(owner);
        dragon.setPetId(UUID.randomUUID());
        level.addFreshEntity(dragon);
        return dragon;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void dragonSaddleGrowsEligibleDragonlingAndEnablesOwnerRiding(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMountReq", new Vec3(7.5, 2.0, 6.5));
        CanopyDragonlingEntity canopy = spawnTamedDragon(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex, new Vec3(8.5, 2.0, 6.5));
        AmberDragonlingEntity amber = spawnTamedDragon(helper, ArtilianEntities.AMBER_DRAGONLING.get(), alex, new Vec3(9.5, 2.0, 6.5));
        StormDragonlingEntity storm = spawnTamedDragon(helper, ArtilianEntities.STORM_DRAGONLING.get(), alex, new Vec3(10.5, 2.0, 6.5));

        ItemStack saddles = new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 4);

        // Lv 7, Friendship 40 -> blocked
        canopy.setProgression(7, 0, 40);
        DragonMount.trySaddleAndGrow(alex, canopy, saddles);
        helper.assertTrue(!canopy.isAdultMount() && saddles.getCount() == 4,
                "Expected Level 7 dragonling not to grow");

        // Lv 8, Friendship 39 -> blocked
        canopy.setProgression(8, 0, 39);
        DragonMount.trySaddleAndGrow(alex, canopy, saddles);
        helper.assertTrue(!canopy.isAdultMount() && saddles.getCount() == 4,
                "Expected Friendship 39 dragonling not to grow");

        // Lv 8, Friendship 40 -> grows all 3 species
        double preHp = canopy.getAttributeValue(Attributes.MAX_HEALTH);
        double preAtk = canopy.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float preWidth = canopy.getBbWidth();

        for (PetDragonEntity dragon : new PetDragonEntity[]{canopy, amber, storm}) {
            dragon.setProgression(8, 0, 40);
            DragonMount.trySaddleAndGrow(alex, dragon, saddles);
            helper.assertTrue(dragon.isAdultMount(), "Expected eligible dragonling to grow: " + dragon.getType());
        }

        helper.assertTrue(saddles.getCount() == 1, "Expected 3 saddles to be consumed");
        helper.assertTrue(canopy.getAttributeValue(Attributes.MAX_HEALTH) > preHp, "Expected adult health bonus");
        helper.assertTrue(canopy.getAttributeValue(Attributes.ATTACK_DAMAGE) > preAtk, "Expected adult attack bonus");
        helper.assertTrue(canopy.getBbWidth() > preWidth, "Expected adult hitbox width to expand");
        helper.assertTrue(canopy.getDisplayName().getString().contains("Canopy Sky-Wyvern"),
                "Expected Canopy Sky-Wyvern display name");
        helper.assertTrue(amber.getDisplayName().getString().contains("Amber Flame-Wyvern"),
                "Expected Amber Flame-Wyvern display name");
        helper.assertTrue(storm.getDisplayName().getString().contains("Storm Sky-Dragon"),
                "Expected Storm Sky-Dragon display name");

        helper.assertTrue(canopy.tryMount(alex) && alex.getVehicle() == canopy,
                "Expected owner to mount grown adult dragon");
        helper.assertTrue(canopy.getControllingPassenger() == alex,
                "Expected owner to be controlling passenger");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void nonOwnerAndWildDragonlingsCannotBeSaddledOrMounted(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMountOwner", new Vec3(7.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveMountOther", new Vec3(6.5, 2.0, 6.5));

        CanopyDragonlingEntity dragon = spawnTamedDragon(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex, new Vec3(8.5, 2.0, 6.5));
        dragon.setProgression(10, 0, 60);

        ItemStack steveSaddle = new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 1);
        DragonMount.trySaddleAndGrow(steve, dragon, steveSaddle);
        helper.assertTrue(!dragon.isAdultMount() && steveSaddle.getCount() == 1,
                "Expected non-owner not to saddle Alex's dragonling");

        // Wild dragonling cannot be saddled
        CanopyDragonlingEntity wild = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        Vec3 wildPos = helper.absoluteVec(new Vec3(10.5, 2.0, 6.5));
        wild.moveTo(wildPos.x, wildPos.y, wildPos.z, 0.0F, 0.0F);
        level.addFreshEntity(wild);

        ItemStack alexSaddles = new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 2);
        DragonMount.trySaddleAndGrow(alex, wild, alexSaddles);
        helper.assertTrue(!wild.isAdultMount() && alexSaddles.getCount() == 2,
                "Expected wild dragonling not to be saddled");

        // Grow Alex's dragon and confirm Steve cannot ride it
        DragonMount.trySaddleAndGrow(alex, dragon, alexSaddles);
        helper.assertTrue(dragon.isAdultMount(), "Expected Alex's dragon to grow");
        helper.assertTrue(!dragon.tryMount(steve) && !steve.startRiding(dragon),
                "Expected non-owner not to ride Alex's adult dragon");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void kidFriendlyFlightAscendHoverDescendAndSpeciesSpeeds(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexFlight", new Vec3(7.5, 2.0, 6.5));
        StormDragonlingEntity storm = spawnTamedDragon(helper, ArtilianEntities.STORM_DRAGONLING.get(), alex, new Vec3(8.5, 4.0, 6.5));
        CanopyDragonlingEntity canopy = spawnTamedDragon(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex, new Vec3(9.5, 2.0, 6.5));
        AmberDragonlingEntity amber = spawnTamedDragon(helper, ArtilianEntities.AMBER_DRAGONLING.get(), alex, new Vec3(10.5, 4.0, 6.5));

        storm.setProgression(8, 0, 40);
        canopy.setProgression(8, 0, 40);
        amber.setProgression(8, 0, 40);
        ItemStack saddles = new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 3);
        DragonMount.trySaddleAndGrow(alex, storm, saddles);
        DragonMount.trySaddleAndGrow(alex, canopy, saddles);
        DragonMount.trySaddleAndGrow(alex, amber, saddles);

        helper.assertTrue(DragonMount.flightSpeedFor(storm) > DragonMount.flightSpeedFor(canopy),
                "Expected Storm Sky-Dragon to fly faster than Canopy Sky-Wyvern");

        helper.assertTrue(storm.tryMount(alex), "Expected Alex to mount Storm Sky-Dragon");
        storm.setOnGround(false);

        // Ascend
        storm.setFlightControls(true, false);
        storm.travel(Vec3.ZERO);
        helper.assertTrue(storm.getDeltaMovement().y > 0.2,
                "Expected Space/ascend control to climb upward");

        // Hover (no ascend/descend) -> zero downward drop
        storm.setFlightControls(false, false);
        storm.travel(Vec3.ZERO);
        helper.assertTrue(Math.abs(storm.getDeltaMovement().y) < 0.01,
                "Expected neutral airborne hover to hold altitude");

        // Descend
        storm.setFlightControls(false, true);
        storm.travel(Vec3.ZERO);
        helper.assertTrue(storm.getDeltaMovement().y < -0.2,
                "Expected descend control to glide downward");

        // Amber Flame-Wyvern grants Fire Resistance to rider on tickRidden
        alex.stopRiding();
        amber.tryMount(alex);
        amber.tickCount = 20;
        amber.tick();
        helper.assertTrue(alex.hasEffect(MobEffects.FIRE_RESISTANCE),
                "Expected Amber Flame-Wyvern to grant Fire Resistance to rider");
        helper.succeed();
    }

    /**
     * QA-17 and QA-22 regression: one dragon is flown by a "local" rider as that player's own client would
     * fly it, and its positions reach the server's dragon through the real vehicle packet handler.
     */
    @GameTest(template = "empty")
    public static void climbHoverAndDescendRoundTripWithoutAFlyingKick(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertFalse(level.getServer().isFlightAllowed(), "This test needs a server that kicks for flying");
        Vec3 ground = MechPilotingMobilityGameTests.buildArena(helper);
        ServerPlayer alex = spawnTestPlayer(helper, "AlexDragonTrip",
                new Vec3(3.5, MechPilotingMobilityGameTests.ARENA_Y, 3.5));
        CanopyDragonlingEntity serverDragon = spawnTamedDragon(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex,
                new Vec3(3.5, MechPilotingMobilityGameTests.ARENA_Y, 3.5));
        serverDragon.setAdultMount(true);
        helper.assertTrue(serverDragon.tryMount(alex), "Owner must mount the adult dragon");
        helper.assertFalse(serverDragon.isControlledByLocalInstance(),
                "The server must not be the side that moves a ridden dragon");

        ServerPlayer localRider = MechPilotingMobilityGameTests.createLocalRider(level, alex);
        CanopyDragonlingEntity clientDragon = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        clientDragon.setOwner(alex);
        clientDragon.setPetId(UUID.randomUUID());
        clientDragon.setAdultMount(true);
        clientDragon.moveTo(ground.x, ground.y, ground.z, 0.0F, 0.0F);
        helper.assertTrue(localRider.startRiding(clientDragon, true) && clientDragon.isControlledByLocalInstance(),
                "The local rider must control the client-side copy");
        MechPilotingMobilityGameTests.acknowledgeMount(alex);

        fly(clientDragon, serverDragon, alex, 10, true, false);
        double height = serverDragon.getY() - ground.y;
        helper.assertTrue(height > 3.0, "Holding Space must lift the server's dragon, reached +" + height);

        // Vanilla kicks after 80 floating ticks.
        fly(clientDragon, serverDragon, alex, 120, false, false);
        helper.assertTrue(alex.connection.getConnection().isConnected(),
                "Hovering must not get the rider kicked for flying");
        helper.assertTrue(Math.abs(serverDragon.getY() - ground.y - height) < 0.05,
                "Letting go must hold altitude, now at +" + (serverDragon.getY() - ground.y));

        fly(clientDragon, serverDragon, alex, 20, false, true);
        helper.assertTrue(serverDragon.onGround() && Math.abs(serverDragon.getY() - ground.y) < 0.05,
                "Holding C must land the dragon, now at +" + (serverDragon.getY() - ground.y));
        helper.assertFalse(serverDragon.isNoGravity(), "Gravity must come back after landing");

        localRider.stopRiding();
        clientDragon.discard();
        alex.stopRiding();
        serverDragon.discard();
        MechPilotingMobilityGameTests.clearArena(helper);
        helper.succeed();
    }

    private static void fly(PetDragonEntity clientDragon, PetDragonEntity serverDragon, ServerPlayer rider,
            int ticks, boolean ascend, boolean descend) {
        for (int tick = 0; tick < ticks && rider.connection.getConnection().isConnected(); tick++) {
            clientDragon.setFlightControls(ascend, descend);
            clientDragon.travel(Vec3.ZERO);
            rider.connection.handleMoveVehicle(new ServerboundMoveVehiclePacket(clientDragon));
            serverDragon.tickRidden(rider, Vec3.ZERO);
            rider.connection.tick();
        }
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void airborneDismountAndFaintGrantZeroFallDeathSlowFalling(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSafeDismount", new Vec3(7.5, 2.0, 6.5));
        CanopyDragonlingEntity dragon = spawnTamedDragon(helper, ArtilianEntities.CANOPY_DRAGONLING.get(), alex, new Vec3(8.5, 8.0, 6.5));
        dragon.setProgression(8, 0, 40);
        DragonMount.trySaddleAndGrow(alex, dragon, new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 1));

        helper.assertTrue(dragon.tryMount(alex), "Expected Alex to mount dragon");
        dragon.setOnGround(false);
        alex.fallDistance = 12.0F;
        alex.stopRiding();

        helper.assertTrue(alex.fallDistance == 0.0F, "Expected airborne dismount to clear fallDistance");
        helper.assertTrue(alex.hasEffect(MobEffects.SLOW_FALLING),
                "Expected airborne dismount to grant Slow Falling");
        helper.assertTrue(alex.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Expected airborne dismount to grant brief Resistance");

        // Fainting while mounted ejects safely and keeps adult state in roster
        alex.removeEffect(MobEffects.SLOW_FALLING);
        alex.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        dragon.setOnGround(false);
        helper.assertTrue(dragon.tryMount(alex), "Expected Alex to re-mount dragon");
        UUID petId = dragon.getPetId().orElseThrow();
        PetService.faintPet(dragon);

        helper.assertTrue(alex.getVehicle() == null, "Expected fainting dragon to eject rider");
        helper.assertTrue(alex.hasEffect(MobEffects.SLOW_FALLING),
                "Expected fainting airborne dragon to grant Slow Falling on eject");
        helper.assertTrue(PetRosterData.get(alex).getRecord(petId).map(PetRosterData.PetRecord::evolved).orElse(false),
                "Expected PetRosterData to preserve adult mount state after faint");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void adultMountPersistsAcrossCrystalRecallSaveLoadAndDeathCopy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMountPersist", new Vec3(7.5, 2.0, 6.5));

        CanopyDragonlingEntity wild = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        Vec3 pos = helper.absoluteVec(new Vec3(8.5, 2.0, 6.5));
        wild.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        wild.addAffinity(100);
        level.addFreshEntity(wild);

        ItemStack crystal = new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get());
        PetService.tryCapturePet(alex, wild, crystal);
        alex.setItemInHand(InteractionHand.MAIN_HAND, crystal);
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);

        CapturedPetData summoned = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        CanopyDragonlingEntity dragon = (CanopyDragonlingEntity) level.getEntity(summoned.activeEntityUuid().get());
        UUID petId = dragon.getPetId().orElseThrow();

        dragon.setProgression(8, 0, 40);
        DragonMount.trySaddleAndGrow(alex, dragon, new ItemStack(ArtilianItems.DRAGON_SADDLE.get(), 1));
        helper.assertTrue(dragon.isAdultMount(), "Expected dragon to become adult mount");
        double adultHp = dragon.getAttributeValue(Attributes.MAX_HEALTH);

        // Recall & re-summon
        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);
        CapturedPetData recalled = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        helper.assertTrue(recalled.evolved(), "Expected recalled crystal to persist adult mount flag");

        PetService.useCaptureCrystal(level, alex, InteractionHand.MAIN_HAND, crystal);
        CapturedPetData resummonedData = crystal.get(ArtilianDataComponents.CAPTURED_PET.get());
        CanopyDragonlingEntity resummoned = (CanopyDragonlingEntity) level.getEntity(resummonedData.activeEntityUuid().get());
        helper.assertTrue(resummoned != null && resummoned.isAdultMount(),
                "Expected re-summoned dragon to remain an adult mount");
        helper.assertTrue(Math.abs(resummoned.getAttributeValue(Attributes.MAX_HEALTH) - adultHp) < 0.01,
                "Expected adult health modifier not to double-stack on re-summon");

        // NBT save/load & death copy
        CompoundTag savedTag = PetRosterData.get(alex).serializeNBT(level.registryAccess());
        ServerPlayer respawned = spawnTestPlayer(helper, "AlexMountRespawn", new Vec3(6.5, 2.0, 6.5));
        PetRosterData.get(respawned).deserializeNBT(level.registryAccess(), savedTag);
        helper.assertTrue(PetRosterData.get(respawned).getRecord(petId).map(PetRosterData.PetRecord::evolved).orElse(false),
                "Expected adult mount state to persist across NBT save/load and death copy");
        helper.succeed();
    }
}
