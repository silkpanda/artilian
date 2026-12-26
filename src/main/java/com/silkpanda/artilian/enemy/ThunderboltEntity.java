package com.silkpanda.artilian.enemy;

import com.silkpanda.artilian.darksky.DarkSkyWeather;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * The Thunderbolt: a floating storm-cloud moth-like enemy with lightning-bolt hands.
 * Hurls kid-safe lightning arcs every 60 ticks and hits 25% harder during the Red Rain.
 * Zero fire or block griefing.
 */
public class ThunderboltEntity extends DarkSkyEnemyEntity {
    public static final int BOLT_COOLDOWN_TICKS = 60;
    public static final double BOLT_RANGE = 14.0;
    public static final float BASE_BOLT_DAMAGE = 6.0F;

    private int boltCooldown = BOLT_COOLDOWN_TICKS;

    public ThunderboltEntity(EntityType<? extends ThunderboltEntity> type, Level level) {
        super(type, level, "thunderbolt");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes(44.0, 0.28, 7.0, 4.0, 0.25);
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.ELECTRIC;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.AIR);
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
            this.setDeltaMovement(motion.x, motion.y * 0.6, motion.z);
        }
        if (this.level().isClientSide && this.random.nextInt(8) == 0) {
            this.level().addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    this.getRandomX(0.6),
                    this.getY(0.4 + this.random.nextDouble() * 0.5),
                    this.getRandomZ(0.6),
                    (this.random.nextDouble() - 0.5) * 0.06,
                    0.02,
                    (this.random.nextDouble() - 0.5) * 0.06);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.boltCooldown > 0) {
            this.boltCooldown--;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null
                || !isValidMobTarget(this, target)
                || this.distanceToSqr(target) > BOLT_RANGE * BOLT_RANGE
                || !this.hasLineOfSight(target)) {
            return;
        }
        fireLightningBolt(serverLevel, target);
        this.boltCooldown = BOLT_COOLDOWN_TICKS;
    }

    public boolean fireLightningBolt(ServerLevel level, LivingEntity target) {
        if (!isValidMobTarget(this, target)) {
            return false;
        }
        boolean redRain = DarkSkyWeather.redStrength(level.getGameTime(), 0.0F) > 0.1F;
        float damage = redRain ? BASE_BOLT_DAMAGE * 1.25F : BASE_BOLT_DAMAGE;
        this.triggerAnim("action", "attack");
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.7F, 1.35F);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.85F, 1.2F);

        Vec3 from = this.position().add(0.0, this.getEyeHeight() * 0.85, 0.0);
        Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        for (int i = 0; i <= 10; i++) {
            Vec3 p = from.lerp(to, i / 10.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.02);
        }
        level.sendParticles(ParticleTypes.END_ROD, to.x, to.y, to.z, 6, 0.25, 0.35, 0.25, 0.04);
        target.hurt(this.damageSources().indirectMagic(this, this), damage);
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BREEZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_DEATH;
    }
}
