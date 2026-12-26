package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.registry.ArtilianEffects;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;

/** Hiding from monsters. Bosses always see you, so nobody can sneak away from a boss fight and reset it. */
public final class Unseen {
    public static final double FORGET_RADIUS = 32.0;

    private Unseen() {}

    /** Hides {@code player} for {@code ticks}, and makes every monster nearby that was after them give up. */
    public static void hide(ServerLevel level, Player player, int ticks) {
        boolean alreadyHidden = player.hasEffect(ArtilianEffects.UNSEEN);
        player.addEffect(new MobEffectInstance(ArtilianEffects.UNSEEN, ticks, 0, false, false, true));
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(FORGET_RADIUS))) {
            if (cannotSee(mob, player)) {
                forget(mob, player);
            }
        }
        if (!alreadyHidden) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY(0.5), player.getZ(), 24, 0.35, 0.7, 0.35, 0.04);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.5F, 1.3F);
        }
    }

    /** True when {@code target} is Unseen and {@code watcher} is not a boss. */
    public static boolean cannotSee(LivingEntity watcher, LivingEntity target) {
        return target instanceof Player
                && target.hasEffect(ArtilianEffects.UNSEEN)
                && !watcher.getType().is(ArtilianTags.EntityTypes.BOSSES);
    }

    /** Attacking gives you away. */
    static void reveal(Player player) {
        player.removeEffect(ArtilianEffects.UNSEEN);
    }

    private static void forget(Mob mob, Player player) {
        if (mob.getTarget() == player) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        if (mob.getLastHurtByMob() == player) {
            mob.setLastHurtByMob(null);
        }
        if (mob.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, player)) {
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
    }
}
