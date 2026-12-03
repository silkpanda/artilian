package com.silkpanda.artilian.progression;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.gear.ArtilianArmorItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Syncs Artilian advancement progress to the client on login/respawn/earn and checks
 * periodic armor-set milestone completion.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class ProgressionEvents {
    private static final int ARMOR_CHECK_INTERVAL_TICKS = 40;

    private ProgressionEvents() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ProgressionService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ProgressionService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && ArtilianMod.MODID.equals(event.getAdvancement().id().getNamespace())) {
            ProgressionService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.tickCount % ARMOR_CHECK_INTERVAL_TICKS == 0
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArtilianArmorItem) {
            ProgressionService.checkFullArmorSet(player);
        }
    }
}
