package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.chester.ChesterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

/** Target and movement checks shared by the gear abilities. */
final class AbilityTargets {
    private AbilityTargets() {}

    /** Players, Chesters and anything owned or tamed: the ones support abilities help. */
    static boolean isFriendlyAlly(LivingEntity entity) {
        if (entity instanceof Player || entity instanceof ChesterEntity) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            return true;
        }
        return entity instanceof TamableAnimal tamable && tamable.isTame();
    }

    static boolean isPassable(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
