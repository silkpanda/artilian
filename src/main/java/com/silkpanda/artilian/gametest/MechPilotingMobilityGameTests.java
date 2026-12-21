package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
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
}
