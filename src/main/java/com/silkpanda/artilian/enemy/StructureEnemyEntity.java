package com.silkpanda.artilian.enemy;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Shared base for Phase 2 Stage 6 biome structure guardians ({@code artilian:structure_enemies}).
 * All structure enemies carry elemental typings, kid-readable GeckoLib animations, and never break blocks.
 */
public abstract class StructureEnemyEntity extends ElementalEnemyEntity {
    protected StructureEnemyEntity(EntityType<? extends StructureEnemyEntity> type, Level level, String animationKey) {
        super(type, level, animationKey, 8);
    }

    protected static AttributeSupplier.Builder baseAttributes(
            double maxHealth, double movementSpeed, double attackDamage, double armor) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armor);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
}
