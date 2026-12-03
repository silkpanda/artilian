package com.silkpanda.artilian.locator;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Periodic and lifecycle triggers for {@link PlayerLocatorService}.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class PlayerLocatorEvents {
    private PlayerLocatorEvents() {}

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % PlayerLocatorService.SYNC_INTERVAL_TICKS == 0) {
            PlayerLocatorService.syncAll(server);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && serverPlayer.getServer() != null) {
            PlayerLocatorService.syncAll(serverPlayer.getServer());
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && serverPlayer.getServer() != null) {
            PlayerLocatorService.syncAllExcluding(serverPlayer.getServer(), serverPlayer.getUUID());
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && serverPlayer.getServer() != null) {
            PlayerLocatorService.syncAll(serverPlayer.getServer());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer && serverPlayer.getServer() != null) {
            PlayerLocatorService.syncAll(serverPlayer.getServer());
        }
    }
}
