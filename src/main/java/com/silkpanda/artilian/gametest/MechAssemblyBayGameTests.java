package com.silkpanda.artilian.gametest;

import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechBayBlockEntity;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.mech.MechService;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;
import java.util.UUID;

/**
 * Phase 10 Stage 1: Mech Assembly Bay, Modular Frame Core & P10-01 Security Gate GameTests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class MechAssemblyBayGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        SideSystemsGameTests.unlockAllMechParts(player);
        return player;
    }

    @GameTest(template = "empty")
    public static void mechBayCustomizationAndPersistenceAcrossDeathCopy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexMechBay", new Vec3(2.5, 2.0, 2.5));

        // Valid unlocked paint swap
        helper.assertTrue(MechService.tryEquipModule(alex, MechSlot.PAINT, "starlight_teal"),
                "Equipping valid unlocked paint module must succeed");
        MechHangarData hangar = MechService.getHangar(alex);
        helper.assertTrue("starlight_teal".equals(hangar.getLoadout().getModule(MechSlot.PAINT)),
                "Loadout paint must update to starlight_teal");

        // Death copy check via restoreFrom(alex, false)
        ServerPlayer respawned = new FakePlayer(level, alex.getGameProfile());
        respawned.restoreFrom(alex, false);
        helper.assertTrue("starlight_teal".equals(MechService.getHangar(respawned).getLoadout().getModule(MechSlot.PAINT)),
                "MECH_HANGAR loadout must survive player death via copyOnDeath");

        // Invalid / cross-slot / unknown module rejection
        helper.assertTrue(!MechService.tryEquipModule(alex, MechSlot.CHASSIS, "starlight_teal"),
                "Cross-slot module must be rejected");
        helper.assertTrue(!MechService.tryEquipModule(alex, MechSlot.PAINT, "nonexistent_paint"),
                "Unknown module must be rejected");
        helper.assertTrue("starlight_teal".equals(hangar.getLoadout().getModule(MechSlot.PAINT)),
                "Rejected edits must leave valid loadout untouched");

        // NBT round-trip
        CompoundTag saved = hangar.serializeNBT(level.registryAccess());
        MechHangarData reloaded = new MechHangarData();
        reloaded.deserializeNBT(level.registryAccess(), saved);
        helper.assertTrue("starlight_teal".equals(reloaded.getLoadout().getModule(MechSlot.PAINT)),
                "Paint module must persist across NBT save/load");
        helper.assertTrue(reloaded.getMechId().equals(hangar.getMechId()),
                "Mech UUID must persist across NBT save/load");

        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void mechRecallBeaconOneClickDeployFoldAndGiantScale(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexBeacon", new Vec3(3.5, 2.0, 3.5));
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.MECH_RECALL_BEACON.get()));

        // First click: deploy
        ArtilianItems.MECH_RECALL_BEACON.get().use(level, alex, InteractionHand.MAIN_HAND);
        MechHangarData hangar = MechService.getHangar(alex);
        helper.assertTrue(hangar.isDeployed() && hangar.getActiveEntityUuid() != null,
                "Recall Beacon must deploy the Mech Suit");

        ArtilianMechEntity mech = MechService.findActiveMech(
                level.getServer(), hangar.getActiveEntityUuid(), hangar.getMechId(), alex.getUUID());
        helper.assertTrue(mech != null && mech.isAlive(), "Deployed ArtilianMechEntity must exist");
        helper.assertTrue(mech.getBbHeight() >= 8.0F && mech.getBbHeight() <= 10.0F,
                "Giant Mech must be 8-10 blocks tall (actual: " + mech.getBbHeight() + ")");
        helper.assertTrue(mech.getAttributeValue(Attributes.STEP_HEIGHT) >= 2.5D,
                "Giant Mech step height must be >= 2.5 blocks");

        // Second click: fold cleanly
        alex.getCooldowns().removeCooldown(ArtilianItems.MECH_RECALL_BEACON.get());
        ArtilianItems.MECH_RECALL_BEACON.get().use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(!hangar.isDeployed() && hangar.getActiveEntityUuid() == null,
                "Second Recall Beacon click must fold the Mech Suit");
        helper.assertTrue(!mech.isAlive(), "Folded mech entity must be discarded from the world");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p10_01_ownerOnlyPilotingCustomizationAndCoopShareToggle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexOwnerP10", new Vec3(2.5, 2.0, 2.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveOtherP10", new Vec3(4.5, 2.0, 2.5));

        ArtilianMechEntity mech = MechService.deployMech(alex, helper.absoluteVec(new Vec3(3.5, 2.0, 3.5)));
        helper.assertTrue(mech != null, "Alex's mech must deploy");

        // Default coopShared = false: Steve cannot pilot or fold
        helper.assertTrue(mech.canPilot(alex), "Owner must be able to pilot own mech");
        helper.assertTrue(!mech.canPilot(steve), "Non-owner must NOT pilot when Co-op Share is OFF");
        helper.assertTrue(!mech.canCustomizeOrDock(steve), "Non-owner must NOT customize/dock");
        helper.assertTrue(!MechService.foldMech(steve, mech),
                "EXPLOITED P10-01: Non-owner folded Alex's mech");

        // Enable Co-op Share: Steve can pilot, still cannot dock/customize
        helper.assertTrue(MechService.trySetCoopShared(alex, true), "Owner can enable Co-op Share");
        helper.assertTrue(mech.canPilot(steve), "Co-op friend can pilot when Co-op Share is ON");
        helper.assertTrue(!mech.canCustomizeOrDock(steve),
                "Co-op friend must STILL be blocked from docking/customizing");
        helper.assertTrue(!MechService.foldMech(steve, mech),
                "Non-owner must still be blocked from folding when Co-op Share is ON");

        // Spectator gate on MechBayBlock and piloting
        BlockPos bayRel = new BlockPos(2, 2, 4);
        helper.setBlock(bayRel, ArtilianBlocks.MECH_BAY.get().defaultBlockState());
        ServerPlayer spec = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "SpecP10")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        helper.assertTrue(!mech.canPilot(spec), "Spectator must never pilot mech");
        var hit = new BlockHitResult(helper.absoluteVec(new Vec3(2.5, 2.5, 4.5)),
                net.minecraft.core.Direction.UP, helper.absolutePos(bayRel), false);
        helper.assertTrue(!level.getBlockState(helper.absolutePos(bayRel)).useWithoutItem(level, spec, hit).consumesAction(),
                "Spectator must not interact with Mech Assembly Bay");

        MechService.foldMech(alex, mech);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p10_01_antiDuplicationOnRecallDeployAndHopperImmunity(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexDupeP10", new Vec3(3.5, 2.0, 3.5));

        ArtilianMechEntity first = MechService.deployMech(alex, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        helper.assertTrue(first != null, "Initial deploy must succeed");

        // Attempting a second deploy while active must fail and leave strictly 1 mech
        ArtilianMechEntity second = MechService.deployMech(alex, helper.absoluteVec(new Vec3(5.5, 2.0, 5.5)));
        helper.assertTrue(second == null, "EXPLOITED P10-01: Duplicate mech spawned while already deployed");

        List<ArtilianMechEntity> found = level.getEntities(
                ArtilianEntities.ARTILIAN_MECH.get(),
                first.getBoundingBox().inflate(32.0),
                m -> alex.getUUID().equals(m.getOwnerUuid()));
        helper.assertTrue(found.size() == 1, "Strictly 1 active mech entity may exist per owner");

        // Hopper / IItemHandler capability immunity on MechBayBlock
        BlockPos bayRel = new BlockPos(2, 3, 2);
        BlockPos hopperRel = new BlockPos(2, 2, 2);
        helper.setBlock(bayRel, ArtilianBlocks.MECH_BAY.get().defaultBlockState());
        helper.setBlock(hopperRel, Blocks.HOPPER.defaultBlockState());
        BlockPos bayAbs = helper.absolutePos(bayRel);
        helper.assertTrue(level.getBlockEntity(bayAbs) instanceof MechBayBlockEntity,
                "MechBayBlockEntity must exist");
        helper.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, bayAbs, null) == null,
                "MechBayBlock must expose NO IItemHandler capability to hoppers/pipes");

        MechService.foldMech(alex, first);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mechStage1RecipesAndArtAssetsExist(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var recipes = level.getRecipeManager();
        helper.assertTrue(recipes.byKey(ArtilianMod.id("mech_bay")).isPresent(),
                "mech_bay recipe must exist");
        helper.assertTrue(recipes.byKey(ArtilianMod.id("mech_recall_beacon")).isPresent(),
                "mech_recall_beacon recipe must exist");
        helper.assertTrue(ArtilianItems.MECH_BAY_ITEM.get() != null, "MECH_BAY_ITEM must be registered");
        helper.assertTrue(ArtilianItems.MECH_RECALL_BEACON.get() != null, "MECH_RECALL_BEACON must be registered");
        helper.assertTrue(ArtilianEntities.ARTILIAN_MECH.get() != null, "ARTILIAN_MECH must be registered");
        helper.succeed();
    }
}
