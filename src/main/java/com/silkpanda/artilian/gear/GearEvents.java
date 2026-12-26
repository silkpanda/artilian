package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Ticks the gear abilities, and clears their static state so nothing leaks from one world into the next. */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class GearEvents {
    private GearEvents() {}

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            SunsteelAbilities.tickServerLevel(level);
            StarlightAbilities.tickServerLevel(level);
            PrismaticAbilities.tickServerLevel(level);
            DragonscaleAbilities.tickServerLevel(level);
            WatcherglassAbilities.tickServerLevel(level);
            TwinStarAbilities.tickServerLevel(level);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player defender && defender.level() instanceof ServerLevel level) {
            SunsteelAbilities.handleSolarGuardHit(level, defender, event.getSource().getEntity());
        }
    }

    @SubscribeEvent
    public static void onAttackWhileUnseen(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player attacker
                && attacker != event.getEntity()
                && !attacker.level().isClientSide) {
            Unseen.reveal(attacker);
            ArmorSetBonuses.startWaitingToHide(attacker);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null
                && Unseen.cannotSee(event.getEntity(), event.getNewAboutToBeSetTarget())) {
            event.setCanceled(true);
        }
    }

    /** Fires before the final world save, so temporary blocks are gone from what gets saved. */
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SunsteelAbilities.removeTemporaryBlocks(event.getServer());
        ArmorSetBonuses.removeWalkingSunLights(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SunsteelAbilities.clearState();
        StarlightAbilities.clearState();
        PrismaticAbilities.clearState();
        DragonscaleAbilities.clearState();
        WatcherglassAbilities.clearState();
        TwinStarAbilities.clearState();
        ArmorSetBonuses.clearState();
    }
}
