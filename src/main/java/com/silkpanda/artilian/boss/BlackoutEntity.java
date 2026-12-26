package com.silkpanda.artilian.boss;

import com.silkpanda.artilian.pet.PetElement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Phase 11 Stage 4 Dark Sky final boss: The Blackout (placeholder name).
 *
 * <p>Towering five-armed storm entity whose fifth arm hides its face during Phase 1. At half HP it
 * peels the arm back, entering Phase 2 Uncovered overdrive with faster cooldowns and four
 * telegraphed attacks (&gt;= 40 ticks windup). Zero block griefing.
 */
public class BlackoutEntity extends ArtilianBossEntity {
    public static final TelegraphedAttack FIST_CATACLYSM =
            new TelegraphedAttack("fist_cataclysm", 40, 5.5, 9.5F, PetElement.SHADOW);
    public static final TelegraphedAttack STORM_SURGE =
            new TelegraphedAttack("storm_surge", 45, 7.0, 8.5F, PetElement.ELECTRIC);
    public static final TelegraphedAttack FIFTH_ARM_SCORPION_STRIKE =
            new TelegraphedAttack("fifth_arm_scorpion_strike", 50, 4.5, 11.5F, PetElement.SHADOW);
    public static final TelegraphedAttack BLACKOUT_TEMPEST =
            new TelegraphedAttack("blackout_tempest", 55, 9.0, 10.5F, PetElement.ELECTRIC);

    private static final EntityDataAccessor<Boolean> UNCOVERED =
            SynchedEntityData.defineId(BlackoutEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int UNCOVERED_COOLDOWN = 40;

    private int attackCycle = 0;

    public BlackoutEntity(EntityType<? extends BlackoutEntity> type, Level level) {
        super(type, level, "blackout");
        this.xpReward = 260;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes(400.0, 0.25, 12.0, 14.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(UNCOVERED, false);
    }

    public boolean isUncovered() {
        return this.entityData.get(UNCOVERED);
    }

    /** Enters Phase 2 Uncovered mode once health drops to or below half. */
    public void checkUncovered() {
        if (this.isUncovered() || !this.isAlive() || this.getHealth() > this.getMaxHealth() * 0.5F) {
            return;
        }
        this.entityData.set(UNCOVERED, true);
        this.getBossEvent().setColor(BossEvent.BossBarColor.RED);
        this.triggerAnim("action", "telegraph");
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.6F, 0.65F);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.8F, 0.7F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.6), this.getZ(),
                    40, 1.8, 2.4, 1.8, 0.14);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(0.5), this.getZ(),
                    32, 1.6, 2.0, 1.6, 0.08);
        }
        Component alert = Component.translatable("message.artilian.blackout.uncovered");
        for (ServerPlayer player : this.getBossEvent().getPlayers()) {
            player.displayClientMessage(alert, true);
        }
    }

    @Override
    protected void customServerAiStep() {
        this.checkUncovered();
        super.customServerAiStep();
    }

    @Override
    protected List<TelegraphedAttack> telegraphedAttacks() {
        return this.isUncovered()
                ? List.of(FIST_CATACLYSM, STORM_SURGE, FIFTH_ARM_SCORPION_STRIKE, BLACKOUT_TEMPEST)
                : List.of(FIST_CATACLYSM, STORM_SURGE);
    }

    @Override
    public int attackCooldownTicks() {
        return this.isUncovered() ? UNCOVERED_COOLDOWN : DEFAULT_ATTACK_COOLDOWN;
    }

    @Override
    @Nullable
    public TelegraphedAttack chooseTelegraphedAttack(LivingEntity target) {
        if (!com.silkpanda.artilian.enemy.DarkSkyEnemyEntity.isValidMobTarget(this, target)) {
            return null;
        }
        double distSqr = this.distanceToSqr(target);
        if (distSqr > 16.0 * 16.0) {
            return null;
        }
        TelegraphedAttack pick;
        if (this.isUncovered()) {
            pick = switch (this.attackCycle % 4) {
                case 0 -> FIST_CATACLYSM;
                case 1 -> STORM_SURGE;
                case 2 -> FIFTH_ARM_SCORPION_STRIKE;
                default -> BLACKOUT_TEMPEST;
            };
        } else {
            pick = (this.attackCycle % 2 == 0) ? FIST_CATACLYSM : STORM_SURGE;
        }
        this.attackCycle++;
        return pick;
    }

    @Override
    public Vec3 telegraphCenterFor(TelegraphedAttack attack, LivingEntity target) {
        return attack == FIFTH_ARM_SCORPION_STRIKE ? target.position() : this.position();
    }

    @Override
    protected void onTelegraphImpact(TelegraphedAttack attack, Vec3 center, List<LivingEntity> hitTargets) {
        if (attack == FIST_CATACLYSM) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.5F, 0.7F);
            for (LivingEntity hit : hitTargets) {
                pushOutward(hit, center, 0.7, 0.35);
            }
        } else if (attack == STORM_SURGE) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.4F, 0.9F);
            if (this.level() instanceof ServerLevel serverLevel) {
                for (int i = 0; i < 28; i++) {
                    double angle = i * (Math.PI * 2.0 / 28);
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            center.x + Math.cos(angle) * 6.0, center.y + 0.5, center.z + Math.sin(angle) * 6.0,
                            2, 0.15, 0.25, 0.15, 0.04);
                }
            }
            for (LivingEntity hit : hitTargets) {
                hit.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                pushOutward(hit, center, 0.5, 0.25);
            }
        } else if (attack == FIFTH_ARM_SCORPION_STRIKE) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.6F, 0.85F);
            for (LivingEntity hit : hitTargets) {
                hit.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                pushOutward(hit, center, 0.6, 0.4);
            }
        } else if (attack == BLACKOUT_TEMPEST) {
            this.level().playSound(null, center.x, center.y, center.z,
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.0F, 0.6F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 1.2, center.z,
                        48, 3.5, 1.8, 3.5, 0.12);
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, center.x, center.y + 0.8, center.z,
                        32, 3.2, 1.2, 3.2, 0.08);
            }
            for (LivingEntity hit : hitTargets) {
                hit.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                pushOutward(hit, center, 0.8, 0.35);
            }
        }
    }

    @Override
    protected void onElementalHit(LivingEntity target, ServerLevel level) {
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0));
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.SHADOW;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.ELECTRIC);
    }

    @Override
    protected BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.PURPLE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Uncovered", this.isUncovered());
        tag.putInt("AttackCycle", this.attackCycle);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean uncovered = tag.getBoolean("Uncovered");
        this.entityData.set(UNCOVERED, uncovered);
        this.attackCycle = tag.getInt("AttackCycle");
        this.getBossEvent().setColor(uncovered ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
}
