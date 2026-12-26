package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Event hooks for Phase 10 Mech Suit attributes and hangar sync.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class MechEvents {
    private MechEvents() {}

    @EventBusSubscriber(modid = ArtilianMod.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {}

        @SubscribeEvent
        public static void onEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ArtilianEntities.ARTILIAN_MECH.get(), ArtilianMechEntity.createAttributes().build());
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            MechService.grantEarnedParts(serverPlayer);
            MechService.syncToPlayer(serverPlayer);
        }
    }

    /** Reaching a realm brings its Mech parts. */
    @SubscribeEvent
    public static void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer
                && MechPartSource.isEarnedBy(event.getAdvancement().id())
                && MechService.grantEarnedParts(serverPlayer)) {
            MechService.syncToPlayer(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            MechService.syncToPlayer(serverPlayer);
        }
    }
}
