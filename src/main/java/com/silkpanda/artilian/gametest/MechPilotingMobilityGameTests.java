package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmModules;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.registry.ArtilianEntities;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * Phase 10 Stage 2: Kid-Friendly Piloting, Safe Eject (P10-02) & Mobility Modules GameTests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class MechPilotingMobilityGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        SideSystemsGameTests.unlockAllMechParts(player);
        return player;
    }

    @GameTest(template = "empty")
    public static void p10_02_nonLethalShutdownSafeEjectAndZeroLostParts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexSafeEjectP10", new Vec3(3.5, 2.0, 3.5));

        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.PAINT, "starlight_teal"),
                "Equipping starlight_teal must succeed");
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_HOVER_JETS),
                "Equipping hover_jets must succeed");

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        alex.fallDistance = 24.0F;

        // Deal lethal damage to trigger non-lethal emergency shutdown
        mech.hurt(level.damageSources().magic(), 500.0F);

        helper.assertTrue(!mech.isAlive(), "Shutdown mech entity must be folded/discarded");
        helper.assertTrue(alex.isAlive() && !alex.isPassenger(),
                "EXPLOITED P10-02: Pilot must be alive and safely ejected");
        helper.assertTrue(alex.fallDistance == 0.0F,
                "EXPLOITED P10-02: Pilot fallDistance must be cleared on emergency eject");
        helper.assertTrue(alex.hasEffect(MobEffects.SLOW_FALLING),
                "EXPLOITED P10-02: Pilot must receive Slow Falling on emergency shutdown");
        helper.assertTrue(alex.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "EXPLOITED P10-02: Pilot must receive Damage Resistance on emergency shutdown");

        MechHangarData hangar = MechService.getHangar(alex);
        helper.assertTrue(!hangar.isDeployed() && hangar.getActiveEntityUuid() == null,
                "EXPLOITED P10-02: Mech must fold cleanly back into Recall Beacon hangar");
        helper.assertTrue("starlight_teal".equals(hangar.getLoadout().getModule(MechSlot.PAINT)),
                "EXPLOITED P10-02: Paint module must be preserved after shutdown");
        helper.assertTrue(MechMobility.LEGS_HOVER_JETS.equals(hangar.getLoadout().getModule(MechSlot.LEGS)),
                "EXPLOITED P10-02: Legs module must be preserved after shutdown");

        ArtilianMechEntity redeployed = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(redeployed != null, "Mech must redeploy cleanly after emergency shutdown");
        helper.assertTrue(MechMobility.LEGS_HOVER_JETS.equals(redeployed.getModule(MechSlot.LEGS)),
                "Redeployed mech must retain hover_jets");
        MechService.foldMech(alex, redeployed);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void normalDismountGrantsSafeEjectProtectionFromGiantCockpit(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexNormalEject", new Vec3(3.5, 2.0, 3.5));
        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        alex.fallDistance = 12.0F;

        alex.stopRiding();

        helper.assertTrue(!alex.isPassenger(), "Pilot must dismount cleanly");
        helper.assertTrue(alex.fallDistance == 0.0F, "Normal dismount must clear fallDistance");
        helper.assertTrue(alex.hasEffect(MobEffects.SLOW_FALLING),
                "Normal dismount from 9-block cockpit must grant Slow Falling");
        helper.assertTrue(alex.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Normal dismount must grant brief Damage Resistance");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void stompStridersBoostStepHeightAndTriggerKidSafeShockwave(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexStomp", new Vec3(3.5, 2.0, 3.5));

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(mech.getAttributeValue(Attributes.STEP_HEIGHT) >= 2.5D,
                "Standard legs step height must be >= 2.5");

        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_STOMP_STRIDERS),
                "Equipping stomp_striders must succeed");
        helper.assertTrue(mech.getAttributeValue(Attributes.STEP_HEIGHT) >= 3.0D,
                "Stomp Striders must raise step height to >= 3.0 blocks");

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 2, 3));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(2, 2, 3));
        ChesterEntity chester = ArtilianEntities.CHESTER.get().create(level);
        helper.assertTrue(chester != null, "Chester must create");
        Vec3 chesterPos = helper.absoluteVec(new Vec3(3.5, 2.0, 5.0));
        chester.moveTo(chesterPos.x, chesterPos.y, chesterPos.z, 0.0F, 0.0F);
        chester.setOwner(alex);
        level.addFreshEntity(chester);

        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();
        float chesterHpBefore = chester.getHealth();
        float energyBefore = mech.getEnergy();

        helper.assertTrue(MechMobility.triggerStompShockwave(mech, alex),
                "Stomp shockwave must trigger with Stomp Striders equipped");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore,
                "Stomp shockwave must damage hostile Zombie");
        helper.assertTrue(villager.getHealth() == villagerHpBefore,
                "Stomp shockwave must NOT harm Villager");
        helper.assertTrue(chester.getHealth() == chesterHpBefore,
                "Stomp shockwave must NOT harm Chester");
        helper.assertTrue(mech.getEnergy() < energyBefore,
                "Stomp shockwave must consume Mech energy");

        chester.discard();
        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hoverJetsClimbConsumeEnergyAndSafeGlideWhenDepleted(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexHover", new Vec3(3.5, 2.0, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_HOVER_JETS),
                "Equipping hover_jets must succeed");

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null, "Mech must deploy");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");

        float energyBefore = mech.getEnergy();
        mech.setPilotControls(true, false, false);
        mech.tickRidden(alex, Vec3.ZERO);
        mech.travel(Vec3.ZERO);

        helper.assertTrue(mech.isHovering(), "Hover Jets must enter hovering state on climb");
        helper.assertTrue(mech.isNoGravity(), "Hover Jets must disable gravity while hovering");
        helper.assertTrue(mech.getDeltaMovement().y > 0.1D, "Hover Jets must climb upward");
        helper.assertTrue(mech.getEnergy() < energyBefore, "Hover Jets climb must consume energy");

        // Drain energy and move mech slightly airborne to verify safe glide fallback
        mech.setEnergy(0.0F);
        mech.setPos(mech.getX(), mech.getY() + 2.0D, mech.getZ());
        mech.setOnGround(false);
        mech.setPilotControls(false, false, false);
        mech.tickRidden(alex, Vec3.ZERO);
        mech.travel(Vec3.ZERO);

        helper.assertTrue(!mech.isHovering(), "Depleted Hover Jets must exit active hover");
        helper.assertTrue(mech.getDeltaMovement().y >= -0.15D,
                "Depleted Hover Jets must safely glide down (vy=" + mech.getDeltaMovement().y + ")");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void aquaTreadsWaterStrideAndPilotWaterBreathing(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexAqua", new Vec3(4.5, 4.0, 4.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_AQUA_TREADS),
                "Equipping aqua_treads must succeed");

        for (int dx = 2; dx <= 6; dx++) {
            for (int dz = 2; dz <= 6; dz++) {
                helper.setBlock(new BlockPos(dx, 2, dz), Blocks.WATER.defaultBlockState());
                helper.setBlock(new BlockPos(dx, 3, dz), Blocks.WATER.defaultBlockState());
            }
        }

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(mech != null, "Mech must deploy in water");
        helper.assertTrue(alex.startRiding(mech, true), "Owner must mount Mech");
        mech.updateFluidHeightAndDoFluidPushing();

        mech.tickRidden(alex, Vec3.ZERO);
        helper.assertTrue(alex.hasEffect(MobEffects.WATER_BREATHING),
                "Aqua Treads must grant pilot Water Breathing while submerged");

        mech.travel(new Vec3(0.0, 0.0, 1.0));
        double horizSpeed = Math.hypot(mech.getDeltaMovement().x, mech.getDeltaMovement().z);
        helper.assertTrue(horizSpeed >= 0.30D,
                "Aqua Treads must stride briskly in water (actual speed: " + horizSpeed + ")");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    /**
     * QA-16 regression: with a real pilot the server never calls travel(), so hover energy and state
     * must work from tickRidden alone.
     */
    @GameTest(template = "empty")
    public static void serverAuthoritativeHoverRunsWithoutTravel(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexServerHover", new Vec3(3.5, 2.0, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_HOVER_JETS),
                "Equipping hover_jets must succeed");
        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null && alex.startRiding(mech, true), "Owner must deploy and mount Mech");
        helper.assertFalse(mech.isControlledByLocalInstance(),
                "The server must not be the side that moves a piloted Mech");

        float before = mech.getEnergy();
        mech.setPilotControls(true, false, false);
        mech.tickRidden(alex, Vec3.ZERO);
        helper.assertTrue(mech.isHovering() && mech.isNoGravity(),
                "Server must mark the Mech hovering without travel()");
        helper.assertTrue(Math.abs(before - mech.getEnergy() - MechMobility.HOVER_CLIMB_ENERGY_COST) < 1.0E-3F,
                "One climbing tick must cost exactly one climb charge, used " + (before - mech.getEnergy()));

        mech.setPilotControls(false, false, false);
        mech.setOnGround(true);
        mech.tickRidden(alex, Vec3.ZERO);
        helper.assertTrue(!mech.isHovering() && !mech.isNoGravity(), "Landing must switch the jets off");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    /** QA-16 regression: the stomp must fire from positions the pilot's client reports. */
    @GameTest(template = "structure_arena")
    public static void stompFiresFromServerTrackedFallWithoutTravel(GameTestHelper helper) {
        ServerPlayer alex = spawnTestPlayer(helper, "AlexServerStomp", new Vec3(3.5, 2.0, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_STOMP_STRIDERS),
                "Equipping stomp_striders must succeed");
        Vec3 ground = helper.absoluteVec(new Vec3(3.5, 2.0, 3.5));
        ArtilianMechEntity mech = MechService.deployMech(alex, ground);
        helper.assertTrue(mech != null && alex.startRiding(mech, true), "Owner must deploy and mount Mech");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 2, 3));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(1, 2, 3));
        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();

        // A short hop stays under STOMP_MIN_FALL and must not stomp.
        fallTo(mech, alex, ground, 1.0);
        helper.assertTrue(zombie.getHealth() == zombieHp, "A one-block hop must not trigger the stomp");

        float energy = mech.getEnergy();
        fallTo(mech, alex, ground, 2.5);
        helper.assertTrue(zombie.getHealth() < zombieHp, "Landing a 2.5-block fall must stomp the Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp, "The stomp must NOT harm the Villager");
        helper.assertTrue(energy - mech.getEnergy() >= MechMobility.STOMP_ENERGY_COST - 1.0E-3F,
                "The stomp must use its energy");

        float afterStomp = mech.getEnergy();
        mech.tickRidden(alex, Vec3.ZERO);
        helper.assertTrue(mech.getEnergy() == afterStomp, "Standing on the ground must not stomp again");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    private static void fallTo(ArtilianMechEntity mech, ServerPlayer pilot, Vec3 ground, double height) {
        for (double y = height; y > 0.01; y -= 0.5) {
            mech.setPos(ground.x, ground.y + y, ground.z);
            mech.setOnGround(false);
            mech.tickRidden(pilot, Vec3.ZERO);
        }
        mech.setPos(ground.x, ground.y, ground.z);
        mech.setOnGround(true);
        mech.tickRidden(pilot, Vec3.ZERO);
    }

    @GameTest(template = "empty")
    public static void hoverModePrecedenceAndEnergyThresholds(GameTestHelper helper) {
        float full = 100.0F;
        assertMode(helper, MechMobility.HoverMode.CLIMB, true, true, false, full);
        assertMode(helper, MechMobility.HoverMode.CLIMB, false, true, true, full);
        assertMode(helper, MechMobility.HoverMode.DESCEND, false, false, true, full);
        assertMode(helper, MechMobility.HoverMode.HOLD, false, false, false, full);
        assertMode(helper, MechMobility.HoverMode.GROUNDED, true, false, true, full);
        assertMode(helper, MechMobility.HoverMode.HOLD, false, true, false,
                MechMobility.HOVER_CLIMB_ENERGY_COST - 0.01F);
        assertMode(helper, MechMobility.HoverMode.GLIDE, false, true, false,
                MechMobility.HOVER_HOLD_ENERGY_COST - 0.01F);
        assertMode(helper, MechMobility.HoverMode.GLIDE, false, false, true,
                MechMobility.HOVER_DESCEND_ENERGY_COST - 0.01F);
        assertMode(helper, MechMobility.HoverMode.GROUNDED, true, true, false, 0.0F);
        helper.succeed();
    }

    private static void assertMode(GameTestHelper helper, MechMobility.HoverMode expected,
                                   boolean onGround, boolean jump, boolean descend, float energy) {
        MechMobility.HoverMode actual = MechMobility.resolveHoverMode(onGround, jump, descend, energy);
        helper.assertTrue(actual == expected, "Expected " + expected + " but got " + actual
                + " (ground=" + onGround + ", jump=" + jump + ", descend=" + descend + ", energy=" + energy + ")");
    }

    /**
     * QA-16 regression, both halves together: one Mech is moved by a "local" pilot as that player's own
     * client would move it, and its positions reach the server's Mech through the real vehicle packet handler.
     */
    @GameTest(template = "empty")
    public static void jumpAndStompRoundTripThroughVehiclePackets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 ground = buildArena(helper);
        ServerPlayer alex = spawnTestPlayer(helper, "AlexRoundTrip", new Vec3(3.5, 2.0, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.LEGS, MechMobility.LEGS_STOMP_STRIDERS),
                "Equipping stomp_striders must succeed");
        ArtilianMechEntity serverMech = MechService.deployMech(alex, ground);
        helper.assertTrue(serverMech != null && alex.startRiding(serverMech, true), "Owner must deploy and mount Mech");

        ServerPlayer localPilot = createLocalRider(level, alex);
        ArtilianMechEntity clientMech = ArtilianEntities.ARTILIAN_MECH.get().create(level);
        helper.assertTrue(clientMech != null, "Client-side copy must create");
        clientMech.setOwnerUuid(alex.getUUID());
        clientMech.applyLoadout(MechService.getHangar(alex).getLoadout());
        clientMech.moveTo(ground.x, ground.y, ground.z, 0.0F, 0.0F);
        helper.assertTrue(localPilot.startRiding(clientMech, true) && clientMech.isControlledByLocalInstance(),
                "The local pilot must control the client-side copy");

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, ARENA_Y, 3));
        float zombieHp = zombie.getHealth();
        acknowledgeMount(alex);
        clientMech.travel(Vec3.ZERO);

        double peak = 0.0;
        for (int tick = 0; tick < 60; tick++) {
            clientMech.setPilotControls(tick < 3, false, false);
            clientMech.travel(Vec3.ZERO);
            alex.connection.handleMoveVehicle(new ServerboundMoveVehiclePacket(clientMech));
            serverMech.tickRidden(alex, Vec3.ZERO);
            peak = Math.max(peak, serverMech.getY() - ground.y);
        }

        helper.assertTrue(peak >= MechMobility.STOMP_MIN_FALL,
                "Pressing jump must lift the server's Mech high enough to stomp, peaked at " + peak);
        helper.assertTrue(serverMech.onGround() && Math.abs(serverMech.getY() - ground.y) < 0.05,
                "The server's Mech must land again, at +" + (serverMech.getY() - ground.y));
        helper.assertTrue(zombie.getHealth() < zombieHp, "Landing a real Stomp Striders jump must stomp the Zombie");

        localPilot.stopRiding();
        clientMech.discard();
        MechService.foldMech(alex, serverMech);
        clearArena(helper);
        helper.succeed();
    }

    /** QA-16 regression: the server cannot move a piloted Mech, so the grapple launch must be sent to the pilot. */
    @GameTest(template = "empty")
    public static void grappleLaunchIsSentToThePilotsClient(GameTestHelper helper) {
        Vec3 ground = buildArena(helper);
        ServerPlayer alex = spawnTestPlayer(helper, "AlexGrapplePkt", new Vec3(3.5, ARENA_Y, 3.5));
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.RIGHT_ARM, "grapple_magnet_claw"),
                "Equipping grapple_magnet_claw must succeed");
        ArtilianMechEntity mech = MechService.deployMech(alex, ground);
        helper.assertTrue(mech != null && alex.startRiding(mech, true), "Owner must deploy and mount Mech");
        EmbeddedChannel channel = (EmbeddedChannel) alex.connection.getConnection().channel();

        helper.runAfterDelay(5, () -> {
            // Entity packets only go to players who have been sent the chunk; the mock login skips that step.
            alex.connection.chunkSender.sendNextChunks(alex);
            helper.getLevel().getChunkSource().move(alex);
            channel.outboundMessages().clear();
            alex.setYRot(0.0F);
            alex.setXRot(60.0F);
            helper.assertTrue(MechArmModules.fireArm(mech, alex, true), "The grapple must fire");
        });
        helper.runAfterDelay(8, () -> {
            channel.runPendingTasks();
            double launch = channel.outboundMessages().stream()
                    .filter(ClientboundSetEntityMotionPacket.class::isInstance)
                    .map(ClientboundSetEntityMotionPacket.class::cast)
                    .filter(packet -> packet.getId() == mech.getId())
                    .mapToDouble(packet -> new Vec3(packet.getXa(), packet.getYa(), packet.getZa()).length())
                    .max().orElse(0.0);
            helper.assertTrue(launch > 0.2, "The pilot must be sent the grapple launch, strongest was " + launch);
            MechService.foldMech(alex, mech);
            clearArena(helper);
            helper.succeed();
        });
    }

    /** A stand-in for the rider's own client: vanilla lets it, and not the server, move what it rides. */
    static ServerPlayer createLocalRider(ServerLevel level, ServerPlayer rider) {
        ServerPlayer local = new ServerPlayer(
                level.getServer(), level, rider.getGameProfile(), rider.clientInformation()) {
            @Override
            public boolean isLocalPlayer() {
                return true;
            }

            @Override
            public boolean isSpectator() {
                return false;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        local.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, local,
                CommonListenerCookie.createInitial(rider.getGameProfile(), false));
        return local;
    }

    /** Mounting teleports the player; the server ignores vehicle packets until the client acknowledges it. */
    static void acknowledgeMount(ServerPlayer rider) {
        for (int id = 1; id <= 16; id++) {
            rider.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id));
        }
        rider.connection.tick();
    }

    static final int ARENA_Y = 21;

    /** The empty template is a small barrier box; a 9-block Mech needs open air over a real floor. */
    static Vec3 buildArena(GameTestHelper helper) {
        fillArena(helper, Blocks.STONE.defaultBlockState());
        return helper.absoluteVec(new Vec3(3.5, ARENA_Y, 3.5));
    }

    static void clearArena(GameTestHelper helper) {
        fillArena(helper, Blocks.AIR.defaultBlockState());
    }

    private static void fillArena(GameTestHelper helper, BlockState state) {
        for (BlockPos pos : BlockPos.betweenClosed(-1, ARENA_Y - 1, -1, 8, ARENA_Y - 1, 8)) {
            helper.setBlock(pos, state);
        }
    }
}
