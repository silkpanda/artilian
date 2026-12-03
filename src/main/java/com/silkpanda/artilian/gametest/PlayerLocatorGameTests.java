package com.silkpanda.artilian.gametest;

import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.locator.PlayerLocatorEntry;
import com.silkpanda.artilian.locator.PlayerLocatorMath;
import com.silkpanda.artilian.locator.PlayerLocatorService;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Phase 7 Stage 2: Co-op Player Locator Bar snapshot, cross-dimension, math, and P7-01 privacy/config tests.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PlayerLocatorGameTests {

    @GameTest(template = "empty")
    public static void sameDimensionPlayersIncludedWithAccurateRelativeCoordinates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = newPlayer(level, "Alex");
        alex.setPos(10.0, 64.0, 20.0);
        alex.setYRot(0.0F); // Facing +Z (South)

        ServerPlayer steve = newPlayer(level, "Steve");
        steve.setPos(10.0, 80.0, 50.0); // 30 blocks South (+Z), 16 blocks higher

        List<PlayerLocatorEntry> entries = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
        helper.assertTrue(entries.size() == 1, "Expected 1 other player in snapshot, found " + entries.size());
        PlayerLocatorEntry entry = entries.get(0);
        helper.assertTrue(entry.playerId().equals(steve.getUUID()), "Expected Steve UUID in snapshot");
        helper.assertTrue(entry.displayName().equals("Steve"), "Expected Steve displayName");
        helper.assertTrue(entry.dimensionId().equals(level.dimension().location()), "Expected same dimension ID");
        helper.assertTrue(Math.abs(entry.x() - 10.0) < 1e-4 && Math.abs(entry.y() - 80.0) < 1e-4 && Math.abs(entry.z() - 50.0) < 1e-4,
                "Expected accurate coordinates for Steve");

        double bearingAhead = PlayerLocatorMath.relativeBearingDegrees(alex.getX(), alex.getZ(), 0.0F, entry.x(), entry.z());
        helper.assertTrue(Math.abs(bearingAhead) < 0.1, "Target directly ahead should have ~0° bearing, got " + bearingAhead);
        double bearingRight = PlayerLocatorMath.relativeBearingDegrees(0.0, 0.0, 0.0F, -20.0, 0.0);
        helper.assertTrue(Math.abs(bearingRight - 90.0) < 0.1, "Target at -X when facing +Z should be +90° right, got " + bearingRight);
        helper.assertTrue(PlayerLocatorMath.elevationSign(alex.getY(), entry.y()) == 1,
                "16 blocks higher should yield +1 elevation sign");
        helper.assertTrue(PlayerLocatorMath.elevationSign(entry.y(), alex.getY()) == -1,
                "16 blocks lower should yield -1 elevation sign");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void crossDimensionPlayersReportedWithDimensionKey(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel();
        ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "Expected Nether level to be loaded on GameTestServer");

        ServerPlayer alex = newPlayer(overworld, "Alex");
        ServerPlayer steve = newPlayer(nether, "Steve");
        steve.setPos(42.0, 70.0, -15.0);

        List<PlayerLocatorEntry> entries = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
        helper.assertTrue(entries.size() == 1, "Expected cross-dimension player in snapshot");
        helper.assertTrue(entries.get(0).dimensionId().equals(Level.NETHER.location()),
                "Expected minecraft:the_nether dimension key, got " + entries.get(0).dimensionId());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void spectatorsHiddenFromSurvivalPlayers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer survivalViewer = newPlayer(level, "Alex");
        ServerPlayer spectatorTarget = new SpectatorFakePlayer(level, "Observer");

        List<PlayerLocatorEntry> forSurvival = PlayerLocatorService.buildSnapshotFor(
                survivalViewer, List.of(survivalViewer, spectatorTarget));
        helper.assertTrue(forSurvival.isEmpty(),
                "P7-01: Spectators must be hidden from non-spectator players");

        List<PlayerLocatorEntry> forSpectator = PlayerLocatorService.buildSnapshotFor(
                spectatorTarget, List.of(survivalViewer, spectatorTarget));
        helper.assertTrue(forSpectator.size() == 1 && forSpectator.get(0).playerId().equals(survivalViewer.getUUID()),
                "Spectator viewers should still see survival players");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void configKillSwitchDisablesLocatorSnapshots(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = newPlayer(level, "Alex");
        ServerPlayer steve = newPlayer(level, "Steve");

        try {
            ArtilianConfig.setPlayerLocatorTestOverride(false);
            List<PlayerLocatorEntry> disabled = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
            helper.assertTrue(disabled.isEmpty(),
                    "P7-01: enablePlayerLocator=false must return empty locator snapshots");

            ArtilianConfig.setPlayerLocatorTestOverride(true);
            List<PlayerLocatorEntry> enabled = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
            helper.assertTrue(enabled.size() == 1,
                    "Restoring enablePlayerLocator=true should include Steve again");
        } finally {
            ArtilianConfig.setPlayerLocatorTestOverride(null);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void optionalSneakHidingRespectsConfigToggle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = newPlayer(level, "Alex");
        ServerPlayer steve = newPlayer(level, "Steve");
        steve.setShiftKeyDown(true);

        try {
            ArtilianConfig.setHideSneakingTestOverride(false);
            List<PlayerLocatorEntry> defaultVisible = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
            helper.assertTrue(defaultVisible.size() == 1,
                    "Kid-safe default hideSneakingPlayersOnLocator=false should keep sneaking Steve visible");

            ArtilianConfig.setHideSneakingTestOverride(true);
            List<PlayerLocatorEntry> hidden = PlayerLocatorService.buildSnapshotFor(alex, List.of(alex, steve));
            helper.assertTrue(hidden.isEmpty(),
                    "hideSneakingPlayersOnLocator=true must hide sneaking players");
        } finally {
            ArtilianConfig.setHideSneakingTestOverride(null);
        }
        helper.succeed();
    }

    private static ServerPlayer newPlayer(ServerLevel level, String name) {
        return new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
    }

    private static final class SpectatorFakePlayer extends FakePlayer {
        private SpectatorFakePlayer(ServerLevel level, String name) {
            super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        }

        @Override
        public boolean isSpectator() {
            return true;
        }
    }
}
