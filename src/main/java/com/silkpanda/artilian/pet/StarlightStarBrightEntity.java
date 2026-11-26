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
 * Starlight Star Bright: a kid-drawn Starlight / Shadow pet with 3 face eyes,
 * 4 outstretched arms ending in radiating eyeball hands, and 3 splayed tripod legs.
 * Spawns in Starlight Highlands and The Eye Realm, and unleashes a Sevenfold Starlight Gaze
 * on melee hits (Glowing + Weakness + 2.0F bonus magic damage on a 60-tick cooldown).
 * Elements: {@link PetElement#STARLIGHT} / {@link PetElement#SHADOW}.
 */
public class StarlightStarBrightEntity extends ArtilianPetEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.starlight_star_bright.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.starlight_star_bright.walk");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.starlight_star_bright.sit");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.starlight_star_bright.attack");

    private static final int STARLIGHT_GAZE_COOLDOWN_TICKS = 60;
    private int starlightGazeCooldown;

    public StarlightStarBrightEntity(EntityType<? extends StarlightStarBrightEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0);
    }

    /**
     * Spawns naturally in Starlight Highlands and The Eye Realm on Starlight Turf, Starlight Slate,
     * Eye Turf, Gaze Stone, or standard animal-spawnable ground.
     */
    public static boolean checkStarlightStarBrightSpawnRules(
            EntityType<? extends StarlightStarBrightEntity> type,
            LevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(ArtilianBlocks.STARLIGHT_TURF.get())
                || below.is(ArtilianBlocks.STARLIGHT_SLATE.get())
                || below.is(ArtilianBlocks.EYE_TURF.get())
                || below.is(ArtilianBlocks.GAZE_STONE.get())
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON);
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
    public SoundEvent getHappySound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.starlightGazeCooldown > 0) {
            this.starlightGazeCooldown--;
        }
        if (this.level().isClientSide) {
            if (this.random.nextInt(8) == 0) {
                this.level().addParticle(
                        ParticleTypes.END_ROD,
                        this.getRandomX(0.9),
                        this.getY(0.4 + this.random.nextDouble() * 0.6),
                        this.getRandomZ(0.9),
                        (this.random.nextDouble() - 0.5) * 0.03,
                        0.03,
                        (this.random.nextDouble() - 0.5) * 0.03);
            } else if (this.random.nextInt(14) == 0) {
                this.level().addParticle(
                        this.random.nextBoolean() ? ParticleTypes.GLOW : ParticleTypes.PORTAL,
                        this.getRandomX(0.7),
                        this.getY(0.5 + this.random.nextDouble() * 0.5),
                        this.getRandomZ(0.7),
                        (this.random.nextDouble() - 0.5) * 0.04,
                        0.04,
                        (this.random.nextDouble() - 0.5) * 0.04);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living && this.starlightGazeCooldown <= 0) {
            applyStarlightGaze(living);
            this.starlightGazeCooldown = STARLIGHT_GAZE_COOLDOWN_TICKS;
        }
        return hurt;
    }

    /**
     * Signature perk: all seven eyes focus a Starlight Gaze, marking the target with Glowing,
     * weakening them, and dealing 2.0F bonus magic damage.
     */
    public void applyStarlightGaze(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        target.invulnerableTime = 0;
        target.hurt(this.damageSources().magic(), 2.0F);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.2F);
            serverLevel.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.ENDERMAN_STARE,
                    SoundSource.NEUTRAL,
                    0.35F,
                    1.5F);
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    target.getX(),
                    target.getY(0.6),
                    target.getZ(),
                    14,
                    0.35,
                    0.35,
                    0.35,
                    0.06);
            serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    target.getX(),
                    target.getY(0.7),
                    target.getZ(),
                    10,
                    0.3,
                    0.3,
                    0.3,
                    0.08);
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
