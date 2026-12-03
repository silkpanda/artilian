package com.silkpanda.artilian.bestiary;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Syncs Bestiary progress on login/respawn and triggers automatic nearby/defeat discovery.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class BestiaryEvents {
    private static final int SCAN_INTERVAL_TICKS = 40;

    private BestiaryEvents() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BestiaryService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BestiaryService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.isSpectator()
                && player.tickCount % SCAN_INTERVAL_TICKS == 0) {
            BestiaryService.scanNearbyCreatures(player);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        ServerPlayer killer = resolveKiller(event.getSource().getEntity());
        BestiaryService.onEntityDefeated(killer, event.getEntity());
    }

    @Nullable
    private static ServerPlayer resolveKiller(@Nullable Entity attacker) {
        if (attacker instanceof ServerPlayer sp) {
            return sp;
        }
        if (attacker instanceof ArtilianPetEntity pet && pet.getOwnerInLevel() instanceof ServerPlayer owner) {
            return owner;
        }
        return null;
    }
}
