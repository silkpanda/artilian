package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Ticks Sunsteel temporary lights/bridges, queued drop pulls, and Solar Guard counter-hits. */
@EventBusSubscriber(modid = ArtilianMod.MODID)
public final class SunsteelEvents {
    private SunsteelEvents() {}

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            SunsteelAbilities.tickServerLevel(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player defender
                && defender.level() instanceof ServerLevel serverLevel) {
            SunsteelAbilities.handleSolarGuardHit(serverLevel, defender, event.getSource().getEntity());
        }
    }
}
