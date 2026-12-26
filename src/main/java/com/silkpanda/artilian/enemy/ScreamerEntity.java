package com.silkpanda.artilian.enemy;

import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.Optional;

/**
 * The Screamer (placeholder name): a floating top-hatted Jekyll-and-Hyde creature.
 * Starts calm and friendly; when a player approaches within 4.5 blocks or hurts it, it shakes
 * for 32 ticks (1.6s), screams, transforms into its clawed form, and attacks. Calms back down
 * after 160 ticks without a valid target.
 */
public class ScreamerEntity extends DarkSkyEnemyEntity {
    public static final int FORM_NICE = 0;
    public static final int FORM_CHANGING = 1;
    public static final int FORM_SCREAMING = 2;

    public static final int CHANGE_DURATION_TICKS = 32;
    public static final int CALM_TIMEOUT_TICKS = 160;
    public static final double PROVOKE_RANGE = 4.5;

    private static final EntityDataAccessor<Integer> FORM =
            SynchedEntityData.defineId(ScreamerEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.screamer.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.screamer.walk");
    private static final RawAnimation CHANGE = RawAnimation.begin().thenPlay("animation.screamer.change");
    private static final RawAnimation SCREAM = RawAnimation.begin().thenPlay("animation.screamer.scream");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.screamer.attack");

    private int changeTimer = 0;
    private int calmTimer = 0;

    public ScreamerEntity(EntityType<? extends ScreamerEntity> type, Level level) {
        super(type, level, "screamer");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes(36.0, 0.32, 8.0, 2.0, 0.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FORM, FORM_NICE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, false) {
            @Override
            public boolean canUse() {
                return ScreamerEntity.this.isScreaming() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return ScreamerEntity.this.isScreaming() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(
                2,
                new NearestAttackableTargetGoal<>(
                        this, Player.class, true,
                        target -> this.isScreaming() && isValidMobTarget(this, target)));
    }

    public int getForm() {
        return this.entityData.get(FORM);
    }

    public boolean isScreaming() {
        return this.getForm() == FORM_SCREAMING;
    }

    public boolean isChanging() {
        return this.getForm() == FORM_CHANGING;
    }

    public void triggerTransform() {
        if (this.getForm() != FORM_NICE) {
            return;
        }
        this.entityData.set(FORM, FORM_CHANGING);
        this.changeTimer = CHANGE_DURATION_TICKS;
        this.calmTimer = 0;
        this.triggerAnim("action", "change");
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 0.9F, 1.35F);
    }

    public void calmDown() {
        this.entityData.set(FORM, FORM_NICE);
        this.changeTimer = 0;
        this.calmTimer = 0;
        this.setTarget(null);
    }

    @Override
    public PetElement getPrimaryElement() {
        return PetElement.SHADOW;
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
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && this.getForm() == FORM_NICE && this.isAlive()) {
            this.triggerTransform();
        }
        return result;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isScreaming()) {
            return false;
        }
        return super.doHurtTarget(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround() && motion.y < 0.0) {
            this.setDeltaMovement(motion.x, motion.y * 0.6, motion.z);
        }
        if (this.isChanging()) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0, motion.y * 0.5, 0.0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int form = this.getForm();
        if (form == FORM_NICE) {
            Player near = serverLevel.getNearestPlayer(this, PROVOKE_RANGE);
            if (near != null && isValidMobTarget(this, near)) {
                this.triggerTransform();
                this.setTarget(near);
            }
        } else if (form == FORM_CHANGING) {
            this.changeTimer--;
            if (this.changeTimer <= 0) {
                this.entityData.set(FORM, FORM_SCREAMING);
                this.calmTimer = 0;
                this.triggerAnim("action", "scream");
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GHAST_SCREAM, SoundSource.HOSTILE, 1.1F, 1.2F);
                serverLevel.sendParticles(ParticleTypes.SOUL,
                        this.getX(), this.getY(0.75), this.getZ(), 14, 0.4, 0.5, 0.4, 0.06);
            }
        } else if (form == FORM_SCREAMING) {
            LivingEntity target = this.getTarget();
            boolean validTarget = target != null
                    && isValidMobTarget(this, target)
                    && this.distanceToSqr(target) <= 24.0 * 24.0;
            if (validTarget) {
                this.calmTimer = 0;
            } else {
                this.calmTimer++;
                if (this.calmTimer >= CALM_TIMEOUT_TICKS) {
                    this.calmDown();
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ScreamerForm", this.getForm());
        tag.putInt("ChangeTimer", this.changeTimer);
        tag.putInt("CalmTimer", this.calmTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ScreamerForm")) {
            this.entityData.set(FORM, tag.getInt("ScreamerForm"));
        }
        this.changeTimer = tag.getInt("ChangeTimer");
        this.calmTimer = tag.getInt("CalmTimer");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 3, state -> {
            if (state.isMoving() && !this.isChanging()) {
                return state.setAndContinue(WALK);
            }
            return state.setAndContinue(IDLE);
        }));
        controllers.add(new AnimationController<>(this, "action", 0, state -> PlayState.STOP)
                .triggerableAnim("change", CHANGE)
                .triggerableAnim("scream", SCREAM)
                .triggerableAnim("attack", ATTACK));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isScreaming() ? SoundEvents.VEX_AMBIENT : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }
}
