package com.silkpanda.artilian.locator;

import com.silkpanda.artilian.config.ArtilianConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Server-authoritative snapshot builder and broadcaster for the co-op player locator bar.
 */
public final class PlayerLocatorService {
    public static final int SYNC_INTERVAL_TICKS = 10;

    private PlayerLocatorService() {}

    /**
     * Builds the deterministic list of locator entries visible to {@code viewer}.
     */
    public static List<PlayerLocatorEntry> buildSnapshotFor(
            @Nullable ServerPlayer viewer, Collection<? extends ServerPlayer> allPlayers) {
        if (viewer == null || !ArtilianConfig.isPlayerLocatorEnabled()) {
            return List.of();
        }
        boolean viewerIsSpectator = viewer.isSpectator();
        boolean hideSneaking = ArtilianConfig.isHideSneakingPlayersOnLocator();
        UUID viewerId = viewer.getUUID();

        List<PlayerLocatorEntry> entries = new ArrayList<>();
        for (ServerPlayer other : allPlayers) {
            if (other == null || other.getUUID().equals(viewerId) || !other.isAlive()) {
                continue;
            }
            if (other.isSpectator() && !viewerIsSpectator) {
                continue;
            }
            if (hideSneaking && other.isShiftKeyDown()) {
                continue;
            }
            entries.add(new PlayerLocatorEntry(
                    other.getUUID(),
                    other.getScoreboardName(),
                    other.level().dimension().location(),
                    other.getX(),
                    other.getY(),
                    other.getZ()));
        }

        entries.sort(Comparator.comparing(PlayerLocatorEntry::displayName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(PlayerLocatorEntry::playerId));
        return List.copyOf(entries);
    }

    /** Sends the current locator snapshot to {@code viewer} if their connection supports the payload. */
    public static void syncPlayer(ServerPlayer viewer, Collection<? extends ServerPlayer> allPlayers) {
        if (viewer.connection == null
                || viewer.connection.getConnection().channel() == null
                || !viewer.connection.hasChannel(PlayerLocatorSyncPayload.TYPE)) {
            return;
        }
        List<PlayerLocatorEntry> entries = buildSnapshotFor(viewer, allPlayers);
        PacketDistributor.sendToPlayer(viewer, new PlayerLocatorSyncPayload(entries));
    }

    /** Broadcasts updated locator snapshots to all connected players on {@code server}. */
    public static void syncAll(@Nullable MinecraftServer server) {
        if (server == null) {
            return;
        }
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        for (ServerPlayer viewer : players) {
            syncPlayer(viewer, players);
        }
    }

    /** Broadcasts updated locator snapshots excluding a player who is logging out. */
    public static void syncAllExcluding(@Nullable MinecraftServer server, UUID excludedPlayerId) {
        if (server == null) {
            return;
        }
        List<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.getUUID().equals(excludedPlayerId)) {
                players.add(player);
            }
        }
        for (ServerPlayer viewer : players) {
            syncPlayer(viewer, players);
        }
    }
}
