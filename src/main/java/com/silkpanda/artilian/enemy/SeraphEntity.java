package com.silkpanda.artilian.enemy;

import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * The Seraph (placeholder name): an eight-armed, ten-eyed stone angel with turning gold wheels.
 * Releases a kid-safe radiant shockwave every 80 ticks (5.5b radius, zero block damage).
 */
public class SeraphEntity extends DarkSkyEnemyEntity {
    public static final int SHOCKWAVE_COOLDOWN_TICKS = 80;
    public static final double SHOCKWAVE_RADIUS = 5.5;
    public static final float SHOCKWAVE_DAMAGE = 6.5F;

    private int shockwaveCooldown = SHOCKWAVE_COOLDOWN_TICKS;

    public SeraphEntity(EntityType<? extends SeraphEntity> type, Level level) {
        super(type, level, "seraph");
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes(60.0, 0.27, 9.0, 8.0, 0.5);
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.STARLIGHT;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.SHADOW);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround() && motion.y < 0.0) {
            this.setDeltaMovement(motion.x, motion.y * 0.65, motion.z);
        }
        if (this.level().isClientSide && this.random.nextInt(10) == 0) {
            this.level().addParticle(
                    ParticleTypes.END_ROD,
                    this.getRandomX(0.6),
                    this.getY(0.55 + this.random.nextDouble() * 0.4),
                    this.getRandomZ(0.6),
                    0.0,
                    0.015,
                    0.0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.shockwaveCooldown > 0) {
            this.shockwaveCooldown--;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null
                || !isValidMobTarget(this, target)
                || this.distanceToSqr(target) > SHOCKWAVE_RADIUS * SHOCKWAVE_RADIUS) {
            return;
        }
        triggerRadiantShockwave(serverLevel);
        this.shockwaveCooldown = SHOCKWAVE_COOLDOWN_TICKS;
    }

    public int triggerRadiantShockwave(ServerLevel level) {
        this.triggerAnim("action", "attack");
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.9F, 1.15F);
        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            level.sendParticles(
                    ParticleTypes.END_ROD,
                    this.getX() + Math.cos(angle) * SHOCKWAVE_RADIUS * 0.55,
                    this.getY(0.5),
                    this.getZ() + Math.sin(angle) * SHOCKWAVE_RADIUS * 0.55,
                    1, 0.08, 0.12, 0.08, 0.04);
        }
        AABB box = this.getBoundingBox().inflate(SHOCKWAVE_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class, box, e -> isValidMobTarget(this, e));
        int hit = 0;
        for (LivingEntity e : targets) {
            e.hurt(this.damageSources().indirectMagic(this, this), SHOCKWAVE_DAMAGE);
            e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0));
            hit++;
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDERMAN_STARE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BEACON_DEACTIVATE;
    }
}
