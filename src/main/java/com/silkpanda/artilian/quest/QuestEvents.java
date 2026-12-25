package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Syncs Co-op Quest Board state on login/respawn/dimension change and records shared progress
 * from mining, logging, exploration, and combat.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class QuestEvents {
    private QuestEvents() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestBoardService.rememberReachedPlaces(player);
            QuestBoardService.deliverOwedRewards(player);
            QuestBoardService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestBoardService.deliverOwedRewards(player);
            QuestBoardService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestBoardService.onDimensionVisited(player, event.getTo());
            QuestBoardService.deliverOwedRewards(player);
            QuestBoardService.syncToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && !player.isSpectator()) {
            QuestBoardService.onBlockBroken(player, event.getState());
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        ServerPlayer killer = resolveKiller(event.getSource().getEntity());
        QuestBoardService.onEntityDefeated(killer, event.getEntity());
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
