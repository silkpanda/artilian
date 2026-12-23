package com.silkpanda.artilian.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** How hard a gear set pulls mined drops toward the miner. Each set keeps its own numbers. */
record DropPull(double minSpeed, double maxSpeed, double speedPerBlock, double maxNudge, double nudgePerBlock) {

    static List<ItemEntity> dropsNear(ServerLevel level, BlockPos pos, double radius) {
        Vec3 center = Vec3.atCenterOf(pos);
        double maxDistSqr = radius * radius;
        return level.getEntitiesOfClass(
                ItemEntity.class,
                new AABB(pos).inflate(radius),
                item -> item.isAlive() && item.position().distanceToSqr(center) <= maxDistSqr);
    }

    void pull(ItemEntity drop, LivingEntity miner) {
        Vec3 toMiner = miner.position().add(0.0, 0.5, 0.0).subtract(drop.position());
        double dist = toMiner.length();
        if (dist > 0.05) {
            Vec3 dir = toMiner.scale(1.0 / dist);
            drop.setDeltaMovement(dir.scale(Math.min(this.maxSpeed, Math.max(this.minSpeed, dist * this.speedPerBlock))));
            drop.setPos(drop.position().add(dir.scale(Math.min(this.maxNudge, dist * this.nudgePerBlock))));
            drop.hasImpulse = true;
        }
    }

    void pullNear(ServerLevel level, LivingEntity miner, BlockPos pos, double radius) {
        for (ItemEntity drop : dropsNear(level, pos, radius)) {
            pull(drop, miner);
        }
    }

    void spawnAndPull(ServerLevel level, LivingEntity miner, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
        pull(entity, miner);
    }
}
