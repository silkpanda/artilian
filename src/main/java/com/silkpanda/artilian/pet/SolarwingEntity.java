package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.Optional;

/**
 * Solarwing (working name): a Sunsteel bat pet inspired by a kid's drawing.
 * Swoops on articulated amber-bronze wings, takes zero fall damage, and unleashes a
 * Solar Screech on melee hits (Glowing + Weakness + brief ignite on a 60-tick cooldown).
 * Elements: {@link PetElement#SUNSTEEL} / {@link PetElement#AIR}.
 */
public class SolarwingEntity extends ArtilianPetEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.solarwing.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.solarwing.walk");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.solarwing.sit");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.solarwing.attack");

    private static final int SOLAR_SCREECH_COOLDOWN_TICKS = 60;
    private int solarScreechCooldown;

    public SolarwingEntity(EntityType<? extends SolarwingEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, 4.5);
    }

    /**
     * Spawns in Emberbloom Meadows on Ember Turf at any light level,
     * or in sunlit Overworld biomes (rawBrightness >= 8) on animal-spawnable ground or stone.
     */
    public static boolean checkSolarwingSpawnRules(
            EntityType<? extends SolarwingEntity> type,
            LevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(ArtilianBlocks.EMBER_TURF.get())) {
            return true;
        }
        boolean validGround = below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || below.is(BlockTags.BASE_STONE_OVERWORLD);
        return validGround && level.getMaxLocalRawBrightness(pos) >= 8;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        // Swoops on broad Sunsteel bat wings and never takes fall damage.
        return false;
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.SUNSTEEL;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.AIR);
    }

    @Override
    public SoundEvent getHappySound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.solarScreechCooldown > 0) {
            this.solarScreechCooldown--;
        }
        if (!this.onGround() && !this.isSitting() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.62, 1.0));
            this.hasImpulse = true;
        }
        if (this.level().isClientSide) {
            if (this.random.nextInt(6) == 0) {
                this.level().addParticle(
                        ParticleTypes.WAX_ON,
                        this.getRandomX(0.7),
                        this.getY(0.4 + this.random.nextDouble() * 0.5),
                        this.getRandomZ(0.7),
                        (this.random.nextDouble() - 0.5) * 0.03,
                        0.02,
                        (this.random.nextDouble() - 0.5) * 0.03);
            }
            if (this.random.nextInt(18) == 0) {
                this.level().addParticle(
                        ParticleTypes.FLAME,
                        this.getRandomX(0.5),
                        this.getY(0.45 + this.random.nextDouble() * 0.35),
                        this.getRandomZ(0.5),
                        (this.random.nextDouble() - 0.5) * 0.02,
                        0.015,
                        (this.random.nextDouble() - 0.5) * 0.02);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living && this.solarScreechCooldown <= 0) {
            applySolarScreech(living);
            this.solarScreechCooldown = SOLAR_SCREECH_COOLDOWN_TICKS;
        }
        return hurt;
    }

    /** Signature perk: Solar Screech marks, weakens, and briefly scorches the struck enemy. */
    public void applySolarScreech(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        target.igniteForSeconds(2.0F);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.BAT_AMBIENT,
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.35F);
            serverLevel.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.BLAZE_SHOOT,
                    SoundSource.NEUTRAL,
                    0.45F,
                    1.4F);
            serverLevel.sendParticles(
                    ParticleTypes.WAX_ON,
                    target.getX(),
                    target.getY(0.6),
                    target.getZ(),
                    10,
                    0.35,
                    0.3,
                    0.35,
                    0.06);
            serverLevel.sendParticles(
                    ParticleTypes.FLAME,
                    target.getX(),
                    target.getY(0.6),
                    target.getZ(),
                    6,
                    0.3,
                    0.25,
                    0.3,
                    0.04);
        }
    }

    @Override
    public void triggerAttackAnim() {
        this.triggerAnim("action", "attack");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (this.isSitting()) {
                return state.setAndContinue(SIT);
            }
            return state.setAndContinue(state.isMoving() ? WALK : IDLE);
        }));
        controllers.add(new AnimationController<>(this, "action", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK));
    }
}
