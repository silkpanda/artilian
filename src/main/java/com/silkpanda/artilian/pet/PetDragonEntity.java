package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Shared base for Phase 5 Stage 6 hatchable pet dragons ({@code Canopy Dragonling},
 * {@code Amber Dragonling}, {@code Storm Dragonling}).
 *
 * <p>Extends {@link ArtilianPetEntity} so hatched dragons inherit Capture Crystal binding,
 * non-lethal fainting, {@link com.silkpanda.artilian.safety.KidSafeTargets}, and Biome Treat
 * bonding. Grants winged slow-fall safety and parameterized GeckoLib animation clips.
 */
public abstract class PetDragonEntity extends ArtilianPetEntity {
    private static final EntityDimensions ADULT_DIMENSIONS =
            EntityDimensions.scalable(1.6F, 1.95F).withEyeHeight(1.55F);

    private final RawAnimation idleAnim;
    private final RawAnimation walkAnim;
    private final RawAnimation sitAnim;
    private final RawAnimation attackAnim;
    private final RawAnimation adultIdleAnim;
    private final RawAnimation adultWalkAnim;
    private final RawAnimation adultSitAnim;
    private final RawAnimation adultFlyAnim;
    private final RawAnimation adultAttackAnim;
    private boolean flightAscend;
    private boolean flightDescend;

    protected PetDragonEntity(EntityType<? extends PetDragonEntity> type, Level level, String speciesId) {
        super(type, level);
        this.idleAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".idle");
        this.walkAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".walk");
        this.sitAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".sit");
        this.attackAnim = RawAnimation.begin().thenPlay("animation." + speciesId + ".attack");
        String adultId = speciesId.replace("_dragonling", "_dragon_adult");
        this.adultIdleAnim = RawAnimation.begin().thenLoop("animation." + adultId + ".idle");
        this.adultWalkAnim = RawAnimation.begin().thenLoop("animation." + adultId + ".walk");
        this.adultSitAnim = RawAnimation.begin().thenLoop("animation." + adultId + ".sit");
        this.adultFlyAnim = RawAnimation.begin().thenLoop("animation." + adultId + ".fly");
        this.adultAttackAnim = RawAnimation.begin().thenPlay("animation." + adultId + ".attack");
    }

    public boolean isAdultMount() {
        return this.isEvolved();
    }

    public void setAdultMount(boolean adult) {
        this.setEvolved(adult);
    }

    public void setFlightControls(boolean ascend, boolean descend) {
        this.flightAscend = ascend;
        this.flightDescend = descend;
    }

    @Override
    protected void onEvolutionStateChanged() {
        DragonMount.applyAdultModifiers(this);
        this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isAdultMount() ? ADULT_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    protected Component getTypeName() {
        if (this.isAdultMount()) {
            return DragonMount.adultSpeciesName(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()));
        }
        return super.getTypeName();
    }

    protected static AttributeSupplier.Builder baseDragonlingAttributes(
            double maxHealth, double movementSpeed, double attackDamage) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, attackDamage);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        // Winged dragonlings flutter safely instead of taking fall damage
        return false;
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
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof CaptureCrystalItem
                || held.getItem() instanceof BiomeTreatItem
                || held.getItem() instanceof EvolutionStoneItem
                || held.getItem() instanceof DragonSaddleItem
                || held.getItem() instanceof PetWhistleItem) {
            return InteractionResult.PASS;
        }
        if (this.isAdultMount() && this.isTamed()) {
            if (this.level().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (!this.isOwner(player)) {
                PetService.notifyNotOwner(player, this);
                return InteractionResult.CONSUME;
            }
            if (player.isShiftKeyDown()) {
                this.toggleSitting(player);
                return InteractionResult.CONSUME;
            }
            this.tryMount(player);
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    public boolean tryMount(Player player) {
        if (!DragonMount.isDragonMountingEnabled()
                || !this.isAdultMount()
                || !this.isTamed()
                || !this.isOwner(player)
                || this.isSparring()) {
            return false;
        }
        this.setSitting(false);
        this.setTarget(null);
        this.getNavigation().stop();
        if (player.startRiding(this)) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.controls"), true);
            return true;
        }
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return DragonMount.isDragonMountingEnabled()
                && this.isAdultMount()
                && !this.isSparring()
                && this.getPassengers().isEmpty()
                && passenger instanceof Player player
                && this.isTamed()
                && this.isOwner(player);
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player && this.isOwner(player) ? player : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        if (this.isAdultMount()) {
            return new Vec3(0.0, 1.52, 0.08);
        }
        return super.getPassengerAttachmentPoint(entity, dimensions, partialTick);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        this.flightAscend = false;
        this.flightDescend = false;
        DragonMount.applySafeDismountProtection(this, passenger);
    }

    @Override
    public void tickRidden(Player rider, Vec3 travelVector) {
        super.tickRidden(rider, travelVector);
        this.setRot(rider.getYRot(), rider.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        rider.fallDistance = 0.0F;
        this.fallDistance = 0.0F;

        if (!this.level().isClientSide) {
            // Vanilla only calls travel() on the rider's client, and kicks a player whose vehicle floats
            // while gravity applies, so the server has to switch gravity off itself.
            this.setNoGravity(!this.onGround());
        }
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            if (this.getType() == ArtilianEntities.AMBER_DRAGONLING.get()) {
                rider.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false, true));
            }
            if (this.level() instanceof ServerLevel serverLevel && !this.onGround()) {
                if (this.getType() == ArtilianEntities.CANOPY_DRAGONLING.get()) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            this.getX(), this.getY() + 0.5, this.getZ(), 2, 0.4, 0.2, 0.4, 0.02);
                } else if (this.getType() == ArtilianEntities.STORM_DRAGONLING.get()) {
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            this.getX(), this.getY() + 0.5, this.getZ(), 3, 0.4, 0.2, 0.4, 0.04);
                }
            }
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 travelVector) {
        float strafe = rider.xxa * 0.5F;
        float forward = rider.zza;
        if (forward <= 0.0F) {
            forward *= 0.45F;
        }
        return new Vec3(strafe, 0.0, forward);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isAlive() && this.isVehicle() && this.getControllingPassenger() instanceof Player rider && this.isAdultMount()) {
            boolean airborne = !this.onGround() || this.flightAscend;
            this.setNoGravity(airborne);

            double speed = airborne ? DragonMount.flightSpeedFor(this) : DragonMount.GROUND_RIDE_SPEED;
            float yawRad = rider.getYRot() * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yawRad);
            double cos = Mth.cos(yawRad);
            double forward = travelVector.z;
            double strafe = travelVector.x;
            double vx = (strafe * cos - forward * sin) * speed;
            double vz = (forward * cos + strafe * sin) * speed;

            double vy;
            if (this.flightAscend) {
                vy = DragonMount.climbSpeedFor(this);
            } else if (this.flightDescend) {
                vy = DragonMount.DESCEND_SPEED;
            } else if (forward > 0.1 && rider.getXRot() > 28.0F) {
                vy = -0.22;
            } else if (forward > 0.1 && rider.getXRot() < -28.0F) {
                vy = 0.20;
            } else {
                vy = this.onGround() ? -0.04 : 0.0;
            }

            this.setDeltaMovement(vx, vy, vz);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.calculateEntityAnimation(false);
            return;
        }

        if (this.isNoGravity()) {
            this.setNoGravity(false);
        }
        super.travel(travelVector);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.onGround() && !this.isSitting() && !this.isVehicle() && this.getDeltaMovement().y < -0.06) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.65, 1.0));
            this.hasImpulse = true;
        }
    }

    @Override
    public void triggerAttackAnim() {
        this.triggerAnim("action", this.isAdultMount() ? "adult_attack" : "attack");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (this.isAdultMount()) {
                if (this.isSitting()) {
                    return state.setAndContinue(this.adultSitAnim);
                }
                if (!this.onGround()) {
                    return state.setAndContinue(this.adultFlyAnim);
                }
                if (state.isMoving()) {
                    return state.setAndContinue(this.adultWalkAnim);
                }
                return state.setAndContinue(this.adultIdleAnim);
            }
            if (this.isSitting()) {
                return state.setAndContinue(this.sitAnim);
            }
            if (state.isMoving()) {
                return state.setAndContinue(this.walkAnim);
            }
            return state.setAndContinue(this.idleAnim);
        }));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", this.attackAnim)
                .triggerableAnim("adult_attack", this.adultAttackAnim));
    }
}
