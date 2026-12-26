package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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
 * Night Weaver (placeholder name): an eight-legged, eight-eyed spider-humanoid pet native to the Dark Sky.
 * Elements: {@link PetElement#SHADOW} / {@link PetElement#NATURE}.
 */
public class NightWeaverEntity extends ArtilianPetEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.night_weaver.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.night_weaver.walk");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.night_weaver.sit");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.night_weaver.attack");

    public NightWeaverEntity(EntityType<? extends NightWeaverEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, 5.5);
    }

    /** Spawns naturally in the Dark Sky on Dead Turf, Thunderstone, or animal ground. */
    public static boolean checkDarkSkyPetSpawnRules(
            EntityType<? extends NightWeaverEntity> type,
            LevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(ArtilianBlocks.STORM_TURF.get())
                || below.is(ArtilianBlocks.THUNDERSTONE.get())
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.SHADOW;
    }

    @Override
    public Optional<PetElement> getSecondaryElement() {
        return Optional.of(PetElement.NATURE);
    }

    @Override
    public SoundEvent getHappySound() {
        return SoundEvents.COBWEB_PLACE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(14) == 0) {
            this.level().addParticle(
                    ParticleTypes.WHITE_ASH,
                    this.getRandomX(0.45),
                    this.getY(0.4 + this.random.nextDouble() * 0.55),
                    this.getRandomZ(0.45),
                    0.0,
                    0.015,
                    0.0);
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
            if (state.isMoving()) {
                return state.setAndContinue(WALK);
            }
            return state.setAndContinue(IDLE);
        }));
        controllers.add(new AnimationController<>(this, "action", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK));
    }
}
