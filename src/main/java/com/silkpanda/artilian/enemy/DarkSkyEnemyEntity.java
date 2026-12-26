package com.silkpanda.artilian.enemy;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared base for Phase 11 Stage 3 Dark Sky hostile mobs ({@code artilian:dark_sky_enemies}).
 * Always dark in the Dark Sky, so spawns check difficulty and valid ground rather than darkness.
 * Enforces kid-safe targeting and zero block griefing.
 */
public abstract class DarkSkyEnemyEntity extends ElementalEnemyEntity {
    protected DarkSkyEnemyEntity(EntityType<? extends DarkSkyEnemyEntity> type, Level level, String animationKey) {
        super(type, level, animationKey, 15);
    }

    protected static AttributeSupplier.Builder baseAttributes(
            double maxHealth, double movementSpeed, double attackDamage, double armor, double knockbackResistance) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.KNOCKBACK_RESISTANCE, knockbackResistance);
    }

    public static boolean checkDarkSkySpawnRules(
            EntityType<? extends Monster> type,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(ArtilianBlocks.STORM_TURF.get())
                || below.is(ArtilianBlocks.THUNDERSTONE.get())
                || below.is(ArtilianBlocks.CHARGED_THUNDERSTONE.get())
                || Monster.checkAnyLightMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    /**
     * Valid target rule for Dark Sky monsters and bosses: survival/adventure players are valid
     * targets, while Chester, villagers, tamed pets, baby animals, and friendly golems stay safe.
     */
    public static boolean isValidMobTarget(Entity attacker, LivingEntity target) {
        if (!target.isAlive() || target.isSpectator() || target == attacker) {
            return false;
        }
        if (target instanceof Player player) {
            return !player.isCreative() && !player.isSpectator();
        }
        return KidSafeTargets.isValidOffensiveTarget(attacker, target);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(
                2,
                new NearestAttackableTargetGoal<>(
                        this, Player.class, true, target -> isValidMobTarget(this, target)));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LivingEntity living && !isValidMobTarget(this, living)) {
            return false;
        }
        return super.doHurtTarget(target);
    }
}
