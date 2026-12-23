package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetWhistleItem;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

/**
 * Giant (9.0 blocks tall) pilotable modular Mech Suit entity for Phase 10.
 * Kid-safe: non-lethal shutdown (folds back to owner's {@link MechHangarData} instead of dying),
 * owner-only customization/docking, and optional co-op piloting toggle.
 */
public class ArtilianMechEntity extends PathfinderMob implements GeoEntity {
    public static final float TARGET_HEIGHT_BLOCKS = 9.0F;
    public static final float TARGET_WIDTH_BLOCKS = 3.2F;
    public static final float GIANT_STEP_HEIGHT = 2.5F;
    private static final double FOOT_OFFSET_BLOCKS = 0.94;

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<UUID>> MECH_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> COOP_SHARED =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> CHASSIS_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> LEFT_ARM_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> RIGHT_ARM_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> LEGS_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> POWER_CORE_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> PAINT_ID =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DOCKED =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ENERGY =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> MAX_ENERGY =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HOVERING =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LEFT_ARM_SWING =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RIGHT_ARM_SWING =
            SynchedEntityData.defineId(ArtilianMechEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.artilian_mech.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.artilian_mech.walk");
    private static final RawAnimation DOCKED_ANIM = RawAnimation.begin().thenLoop("animation.artilian_mech.docked");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private boolean pilotJump;
    private boolean pilotDescend;
    private boolean pilotBoost;
    private boolean emergencyEjecting;
    private int stompCooldownTicks;
    private int leftArmCooldownTicks;
    private int rightArmCooldownTicks;
    private double trackedAirborneFall;
    @Nullable
    private Vec3 lastPilotedPos;
    private int ticksSinceHover = MechMobility.JET_REIGNITE_TICKS;
    private int jetHumTicks;
    /** Client-only launch velocity still to be blended into the pilot's own movement. */
    private Vec3 pendingLaunch = Vec3.ZERO;

    public ArtilianMechEntity(EntityType<? extends ArtilianMechEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MechLoadout.DEFAULT_MAX_INTEGRITY)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.STEP_HEIGHT, GIANT_STEP_HEIGHT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(MECH_ID, Optional.empty());
        builder.define(COOP_SHARED, false);
        builder.define(CHASSIS_ID, MechSlot.CHASSIS.defaultModuleId());
        builder.define(LEFT_ARM_ID, MechSlot.LEFT_ARM.defaultModuleId());
        builder.define(RIGHT_ARM_ID, MechSlot.RIGHT_ARM.defaultModuleId());
        builder.define(LEGS_ID, MechSlot.LEGS.defaultModuleId());
        builder.define(POWER_CORE_ID, MechSlot.POWER_CORE.defaultModuleId());
        builder.define(PAINT_ID, MechSlot.PAINT.defaultModuleId());
        builder.define(DOCKED, false);
        builder.define(ENERGY, MechLoadout.DEFAULT_MAX_ENERGY);
        builder.define(MAX_ENERGY, MechLoadout.DEFAULT_MAX_ENERGY);
        builder.define(HOVERING, false);
        builder.define(LEFT_ARM_SWING, 0);
        builder.define(RIGHT_ARM_SWING, 0);
    }

    @Nullable
    public UUID getOwnerUuid() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
    }

    @Nullable
    public UUID getMechId() {
        return this.entityData.get(MECH_ID).orElse(null);
    }

    public void setMechId(@Nullable UUID uuid) {
        this.entityData.set(MECH_ID, Optional.ofNullable(uuid));
    }

    public boolean isOwner(@Nullable Player player) {
        if (player == null) {
            return false;
        }
        UUID owner = getOwnerUuid();
        return owner != null && owner.equals(player.getUUID());
    }

    public boolean isCoopShared() {
        return this.entityData.get(COOP_SHARED);
    }

    public void setCoopShared(boolean shared) {
        this.entityData.set(COOP_SHARED, shared);
    }

    public boolean isDocked() {
        return this.entityData.get(DOCKED);
    }

    public void setDocked(boolean docked) {
        this.entityData.set(DOCKED, docked);
    }

    public float getEnergy() {
        return this.entityData.get(ENERGY);
    }

    public void setEnergy(float energy) {
        this.entityData.set(ENERGY, Math.max(0.0F, Math.min(getMaxEnergy(), energy)));
    }

    public float getMaxEnergy() {
        return this.entityData.get(MAX_ENERGY);
    }

    public void setMaxEnergy(float maxEnergy) {
        float clamped = Math.max(1.0F, maxEnergy);
        this.entityData.set(MAX_ENERGY, clamped);
        if (getEnergy() > clamped) {
            this.entityData.set(ENERGY, clamped);
        }
    }

    public boolean consumeEnergy(float amount) {
        if (amount <= 0.0F) {
            return true;
        }
        float current = getEnergy();
        if (current < amount) {
            return false;
        }
        setEnergy(current - amount);
        return true;
    }

    public boolean isHovering() {
        return this.entityData.get(HOVERING);
    }

    public void setHovering(boolean hovering) {
        this.entityData.set(HOVERING, hovering);
    }

    public int getLeftArmSwingTicks() {
        return this.entityData.get(LEFT_ARM_SWING);
    }

    public int getRightArmSwingTicks() {
        return this.entityData.get(RIGHT_ARM_SWING);
    }

    public void triggerArmSwing(boolean rightArm) {
        this.entityData.set(rightArm ? RIGHT_ARM_SWING : LEFT_ARM_SWING, 10);
    }

    public int getArmCooldownTicks(boolean rightArm) {
        return rightArm ? this.rightArmCooldownTicks : this.leftArmCooldownTicks;
    }

    public void setArmCooldownTicks(boolean rightArm, int ticks) {
        if (rightArm) {
            this.rightArmCooldownTicks = Math.max(0, ticks);
        } else {
            this.leftArmCooldownTicks = Math.max(0, ticks);
        }
    }

    public void setPilotControls(boolean jump, boolean descend, boolean boost) {
        this.pilotJump = jump;
        this.pilotDescend = descend;
        this.pilotBoost = boost;
    }

    public void setEmergencyEjecting(boolean emergencyEjecting) {
        this.emergencyEjecting = emergencyEjecting;
    }

    public String getModule(MechSlot slot) {
        return switch (slot) {
            case CHASSIS -> this.entityData.get(CHASSIS_ID);
            case LEFT_ARM -> this.entityData.get(LEFT_ARM_ID);
            case RIGHT_ARM -> this.entityData.get(RIGHT_ARM_ID);
            case LEGS -> this.entityData.get(LEGS_ID);
            case POWER_CORE -> this.entityData.get(POWER_CORE_ID);
            case PAINT -> this.entityData.get(PAINT_ID);
        };
    }

    public void applyLoadout(MechLoadout loadout) {
        this.entityData.set(COOP_SHARED, loadout.isCoopShared());
        this.entityData.set(CHASSIS_ID, loadout.getModule(MechSlot.CHASSIS));
        this.entityData.set(LEFT_ARM_ID, loadout.getModule(MechSlot.LEFT_ARM));
        this.entityData.set(RIGHT_ARM_ID, loadout.getModule(MechSlot.RIGHT_ARM));
        this.entityData.set(LEGS_ID, loadout.getModule(MechSlot.LEGS));
        this.entityData.set(POWER_CORE_ID, loadout.getModule(MechSlot.POWER_CORE));
        this.entityData.set(PAINT_ID, loadout.getModule(MechSlot.PAINT));
        String chassisId = loadout.getModule(MechSlot.CHASSIS);
        String legsId = loadout.getModule(MechSlot.LEGS);
        String coreId = loadout.getModule(MechSlot.POWER_CORE);
        float maxHp = MechTiers.maxIntegrityFor(chassisId);
        var maxHpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(maxHp);
        }
        var armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(MechTiers.armorFor(chassisId));
        }
        var stepAttr = this.getAttribute(Attributes.STEP_HEIGHT);
        if (stepAttr != null) {
            stepAttr.setBaseValue(MechMobility.stepHeightFor(legsId));
        }
        var speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(MechMobility.groundSpeedFor(legsId) * MechTiers.speedMultiplierFor(chassisId));
        }
        this.setHealth(Math.max(1.0F, Math.min(maxHp, loadout.getIntegrity())));
        float maxEn = MechTiers.maxEnergyFor(coreId);
        setMaxEnergy(maxEn);
        setEnergy(Math.min(maxEn, loadout.getEnergy()));
    }

    public void writeToLoadout(MechLoadout loadout) {
        loadout.setCoopShared(isCoopShared());
        for (MechSlot slot : MechSlot.values()) {
            loadout.setModule(slot, getModule(slot));
        }
        loadout.setMaxIntegrity(this.getMaxHealth());
        loadout.setIntegrity(this.getHealth());
        loadout.setMaxEnergy(getMaxEnergy());
        loadout.setEnergy(getEnergy());
    }

    public boolean canPilot(@Nullable Player player) {
        return MechService.canPilot(player, this);
    }

    public boolean canCustomizeOrDock(@Nullable Player player) {
        return MechService.canCustomizeOrDock(player, this);
    }

    @Nullable
    public Player getPilot() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof Player player && canPilot(player)) {
                return player;
            }
        }
        return null;
    }

    @Nullable
    public ArtilianPetEntity getCoPilotPet() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof ArtilianPetEntity pet) {
                return pet;
            }
        }
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (passenger instanceof Player player) {
            return getPilot() == null && canPilot(player);
        }
        if (passenger instanceof ArtilianPetEntity pet) {
            return MechCoPilotService.isCoPilotEnabled()
                    && getCoPilotPet() == null
                    && pet.isTamed()
                    && !pet.isSparring()
                    && !pet.isVehicle();
        }
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof MechUpgradeItem upgrade) {
            if (this.level().isClientSide) {
                return canCustomizeOrDock(player) ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            if (!canCustomizeOrDock(player)) {
                player.displayClientMessage(Component.translatable("message.artilian.mech.owner_only"), true);
                return InteractionResult.FAIL;
            }
            if (MechService.tryUnlockTier(serverPlayer, upgrade.getChassisId(), upgrade.getPowerCoreId(), true)
                    && !player.getAbilities().instabuild) {
                held.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.getItem() instanceof PetWhistleItem) {
            if (this.level().isClientSide) {
                return canPilot(player) ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            boolean ok = getCoPilotPet() != null
                    ? MechCoPilotService.tryDismountCoPilot(serverPlayer, this)
                    : MechCoPilotService.tryBoardNearestPet(serverPlayer, this);
            return ok ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        if (this.level().isClientSide) {
            return canPilot(player) ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!canCustomizeOrDock(player)) {
                player.displayClientMessage(Component.translatable("message.artilian.mech.owner_only"), true);
                return InteractionResult.FAIL;
            }
            return MechService.foldMech(serverPlayer, this) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        if (!canPilot(player)) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.locked"), true);
            return InteractionResult.FAIL;
        }
        if (this.getPilot() == null) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getPilot();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        if (entity instanceof ArtilianPetEntity) {
            // Right-shoulder Pet Co-Pilot perch in local model coords, manually rotated by body yaw.
            float yaw = Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot);
            return new Vec3(-2.06, 7.75, 0.0).yRot(-yaw * Mth.DEG_TO_RAD);
        }
        // Seat the pilot inside the giant chest cockpit (~5.6 blocks up on a 9.0-block mech).
        return new Vec3(0.0, 5.6, 0.0);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        this.fallDistance = 0.0F;
        return false;
    }

    @Override
    public void tickRidden(Player rider, Vec3 travelVector) {
        super.tickRidden(rider, travelVector);
        this.setRot(rider.getYRot(), rider.getXRot() * 0.35F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        rider.fallDistance = 0.0F;

        if (!this.level().isClientSide
                && MechMobility.isMobilityModulesEnabled()
                && MechMobility.LEGS_AQUA_TREADS.equals(getModule(MechSlot.LEGS))
                && isSubmergedOrInWater()) {
            rider.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
        }
        if (!this.level().isClientSide) {
            tickPilotSystems(rider);
        }
    }

    /**
     * Server half of piloting: energy, hover state, stomp, sounds and particles.
     * Vanilla only calls {@link #travel} on the pilot's own client, so nothing that must happen
     * in the world may live there. Movement is read from the positions that client reports.
     */
    private void tickPilotSystems(Player rider) {
        String legs = getModule(MechSlot.LEGS);
        boolean mobilityOn = MechMobility.isMobilityModulesEnabled();
        Vec3 previous = this.lastPilotedPos != null ? this.lastPilotedPos : this.position();
        this.lastPilotedPos = this.position();

        boolean hovering = false;
        if (mobilityOn && MechMobility.LEGS_HOVER_JETS.equals(legs)) {
            MechMobility.HoverMode mode = MechMobility.resolveHoverMode(
                    this.onGround(), this.pilotJump, this.pilotDescend, getEnergy());
            consumeEnergy(mode.energyCost());
            hovering = mode.isActive();
        }
        setHovering(hovering);
        // Also needed on the server: vanilla kicks a player whose vehicle floats while gravity applies.
        this.setNoGravity(hovering);
        tickJetEffects(hovering);

        if (mobilityOn && MechMobility.LEGS_AQUA_TREADS.equals(legs) && isSubmergedOrInWater()
                && this.tickCount % 3 == 0 && this.position().distanceToSqr(previous) > 1.0E-3
                && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 0.5, this.getZ(),
                    5, 0.8, 0.2, 0.8, 0.05);
        }

        this.trackedAirborneFall += Math.max(0.0, previous.y - this.getY());
        if (this.onGround()) {
            if (this.trackedAirborneFall >= MechMobility.STOMP_MIN_FALL
                    && this.stompCooldownTicks <= 0
                    && MechMobility.triggerStompShockwave(this, rider)) {
                this.stompCooldownTicks = MechMobility.STOMP_COOLDOWN_TICKS;
            }
            this.trackedAirborneFall = 0.0;
        } else if (hovering || this.isInWater()) {
            // Powered descent and sinking are not falls.
            this.trackedAirborneFall = 0.0;
        }
    }

    private void tickJetEffects(boolean hovering) {
        if (!hovering) {
            this.ticksSinceHover = Math.min(this.ticksSinceHover + 1, MechMobility.JET_REIGNITE_TICKS);
            return;
        }
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        // An almost empty battery flickers hover on and off; only a real pause earns a new ignition.
        if (this.ticksSinceHover >= MechMobility.JET_REIGNITE_TICKS) {
            ArtilianVfx.playSound(sl, this.getX(), this.getY() + 1.0, this.getZ(),
                    ArtilianSounds.MECH_JET_IGNITE.get(), SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, 0.8F, 1.0F);
            this.jetHumTicks = 0;
        } else if (this.jetHumTicks % MechMobility.JET_HUM_INTERVAL_TICKS == 0) {
            ArtilianVfx.playSound(sl, this.getX(), this.getY() + 1.0, this.getZ(),
                    ArtilianSounds.MECH_JET_HOVER.get(), SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.PLAYERS, 0.45F, 1.0F);
        }
        this.jetHumTicks++;
        this.ticksSinceHover = 0;

        if (this.tickCount % 2 == 0) {
            for (double side : new double[] {-FOOT_OFFSET_BLOCKS, FOOT_OFFSET_BLOCKS}) {
                Vec3 foot = this.position().add(
                        new Vec3(side, 0.4, 0.0).yRot(-this.getYRot() * Mth.DEG_TO_RAD));
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, foot.x, foot.y, foot.z, 2, 0.18, 0.08, 0.18, 0.02);
                sl.sendParticles(ParticleTypes.CLOUD, foot.x, foot.y - 0.3, foot.z, 1, 0.22, 0.05, 0.22, 0.02);
            }
        }
    }

    private void resetPilotTracking() {
        this.pilotJump = false;
        this.pilotDescend = false;
        this.pilotBoost = false;
        this.pendingLaunch = Vec3.ZERO;
        this.lastPilotedPos = null;
        this.trackedAirborneFall = 0.0;
        this.ticksSinceHover = MechMobility.JET_REIGNITE_TICKS;
        this.jetHumTicks = 0;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof Player) {
            resetPilotTracking();
        }
    }

    /** Server-side launches (grapple) reach the pilot's client here; travel() blends them into its own velocity. */
    @Override
    public void lerpMotion(double x, double y, double z) {
        Vec3 launch = new Vec3(x, y, z);
        if (this.level().isClientSide && this.isControlledByLocalInstance()) {
            if (launch.lengthSqr() > 0.04) {
                this.pendingLaunch = launch;
            }
            return;
        }
        super.lerpMotion(x, y, z);
    }

    /** Giant strides: one footfall per half walk cycle instead of vanilla's every 1.67 blocks. */
    @Override
    protected float nextStep() {
        return this.moveDist + 2.16F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        ArtilianVfx.playSound(this.level(), this.getX(), this.getY(), this.getZ(),
                ArtilianSounds.MECH_STEP.get(), SoundEvents.IRON_GOLEM_STEP,
                SoundSource.PLAYERS, 0.5F, 0.92F + this.random.nextFloat() * 0.16F);
    }

    private boolean isSubmergedOrInWater() {
        return this.isInWater()
                || this.isUnderWater()
                || this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER);
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 travelVector) {
        float strafe = rider.xxa * 0.55F;
        float forward = rider.zza;
        if (forward <= 0.0F) {
            forward *= 0.5F;
        }
        return new Vec3(strafe, 0.0, forward);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isAlive() && this.isVehicle() && this.getControllingPassenger() instanceof Player rider) {
            String legs = getModule(MechSlot.LEGS);
            boolean mobilityOn = MechMobility.isMobilityModulesEnabled();
            float yawRad = rider.getYRot() * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yawRad);
            double cos = Mth.cos(yawRad);
            double forward = travelVector.z;
            double strafe = travelVector.x;

            double speed;
            double vy;

            if (mobilityOn && MechMobility.LEGS_HOVER_JETS.equals(legs)) {
                MechMobility.HoverMode mode = MechMobility.resolveHoverMode(
                        this.onGround(), this.pilotJump, this.pilotDescend, getEnergy());
                this.setNoGravity(mode.isActive());
                speed = mode.isActive() ? MechMobility.HOVER_HORIZONTAL_SPEED : MechMobility.GROUND_SPEED_HOVER;
                vy = switch (mode) {
                    case CLIMB -> MechMobility.HOVER_CLIMB_SPEED;
                    case DESCEND -> MechMobility.HOVER_DESCEND_SPEED;
                    case HOLD -> 0.0;
                    case GLIDE -> Math.max(this.getDeltaMovement().y - 0.04, MechMobility.SAFE_GLIDE_FALL_SPEED);
                    case GROUNDED -> -0.04;
                };
            } else if (mobilityOn && MechMobility.LEGS_AQUA_TREADS.equals(legs)
                    && isSubmergedOrInWater()) {
                this.setNoGravity(false);
                speed = MechMobility.WATER_SPEED_AQUA;
                vy = this.pilotJump ? 0.28 : (this.pilotDescend ? -0.18 : 0.04);
            } else {
                this.setNoGravity(false);
                speed = MechMobility.groundSpeedFor(legs);
                if (this.pilotJump && this.onGround()) {
                    vy = (mobilityOn && MechMobility.LEGS_STOMP_STRIDERS.equals(legs)) ? 0.64 : 0.58;
                } else if (!this.onGround()) {
                    vy = Math.max(this.getDeltaMovement().y - 0.08, -0.78);
                } else {
                    vy = -0.04;
                }
            }

            speed *= MechTiers.speedMultiplierFor(getModule(MechSlot.CHASSIS));
            double vx = (strafe * cos - forward * sin) * speed;
            double vz = (forward * cos + strafe * sin) * speed;
            if (this.pendingLaunch != Vec3.ZERO) {
                vx += this.pendingLaunch.x;
                vy = Math.max(vy, this.pendingLaunch.y);
                vz += this.pendingLaunch.z;
                Vec3 faded = this.pendingLaunch.scale(0.8);
                this.pendingLaunch = faded.lengthSqr() < 0.0025 ? Vec3.ZERO : faded;
            }
            this.setDeltaMovement(vx, vy, vz);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.calculateEntityAnimation(false);
            return;
        }

        if (this.isNoGravity()) {
            this.setNoGravity(false);
        }
        if (isHovering()) {
            setHovering(false);
        }
        super.travel(travelVector);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.stompCooldownTicks > 0) {
            this.stompCooldownTicks--;
        }
        if (this.leftArmCooldownTicks > 0) {
            this.leftArmCooldownTicks--;
        }
        if (this.rightArmCooldownTicks > 0) {
            this.rightArmCooldownTicks--;
        }
        if (!this.level().isClientSide) {
            if (getLeftArmSwingTicks() > 0) {
                this.entityData.set(LEFT_ARM_SWING, getLeftArmSwingTicks() - 1);
            }
            if (getRightArmSwingTicks() > 0) {
                this.entityData.set(RIGHT_ARM_SWING, getRightArmSwingTicks() - 1);
            }
        }
        if (!this.level().isClientSide && !isHovering() && getEnergy() < getMaxEnergy()) {
            setEnergy(getEnergy() + MechTiers.energyRegenFor(getModule(MechSlot.POWER_CORE)));
        }
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            Player pilot = getPilot();
            MechTiers.tickTierPassives(this, pilot);
            ArtilianPetEntity coPilot = getCoPilotPet();
            if (coPilot != null && coPilot.isAlive()) {
                coPilot.fallDistance = 0.0F;
                coPilot.setYRot(this.getYRot());
                coPilot.yBodyRot = this.yBodyRot;
                if (pilot instanceof ServerPlayer serverPilot) {
                    MechCoPilotService.tickAutonomousAssist(this, serverPilot, coPilot);
                }
            }
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof Player) {
            resetPilotTracking();
        }
        if (!this.emergencyEjecting) {
            MechMobility.applySafeEjectProtection(this, passenger, false);
        }
    }

    @Override
    public boolean fireImmune() {
        return MechTiers.isFireImmuneChassis(getModule(MechSlot.CHASSIS));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.CACTUS)) {
            return true;
        }
        if (source.is(DamageTypeTags.IS_FIRE) && MechTiers.isFireImmuneChassis(getModule(MechSlot.CHASSIS))) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        float next = this.getHealth() - amount;
        if (next <= 0.0F && !this.level().isClientSide) {
            // Kid-safe non-lethal shutdown: never permanently destroy the mech.
            this.setHealth(1.0F);
            MechService.emergencyFold(this);
            return;
        }
        super.actuallyHurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            this.setHealth(1.0F);
            MechService.emergencyFold(this);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID owner = getOwnerUuid();
        if (owner != null) {
            tag.putUUID("OwnerUuid", owner);
        }
        UUID mechId = getMechId();
        if (mechId != null) {
            tag.putUUID("MechId", mechId);
        }
        tag.putBoolean("CoopShared", isCoopShared());
        tag.putBoolean("Docked", isDocked());
        for (MechSlot slot : MechSlot.values()) {
            tag.putString("Slot_" + slot.id(), getModule(slot));
        }
        tag.putFloat("Energy", getEnergy());
        tag.putFloat("MaxEnergy", getMaxEnergy());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUuid")) {
            setOwnerUuid(tag.getUUID("OwnerUuid"));
        }
        if (tag.hasUUID("MechId")) {
            setMechId(tag.getUUID("MechId"));
        }
        setCoopShared(tag.getBoolean("CoopShared"));
        setDocked(tag.getBoolean("Docked"));
        MechLoadout temp = new MechLoadout();
        for (MechSlot slot : MechSlot.values()) {
            String val = tag.getString("Slot_" + slot.id());
            if (MechModuleCatalog.isValidForSlot(slot, val)) {
                temp.setModule(slot, val);
            }
        }
        this.entityData.set(CHASSIS_ID, temp.getModule(MechSlot.CHASSIS));
        this.entityData.set(LEFT_ARM_ID, temp.getModule(MechSlot.LEFT_ARM));
        this.entityData.set(RIGHT_ARM_ID, temp.getModule(MechSlot.RIGHT_ARM));
        this.entityData.set(LEGS_ID, temp.getModule(MechSlot.LEGS));
        this.entityData.set(POWER_CORE_ID, temp.getModule(MechSlot.POWER_CORE));
        this.entityData.set(PAINT_ID, temp.getModule(MechSlot.PAINT));
        String chassisId = temp.getModule(MechSlot.CHASSIS);
        String legsId = temp.getModule(MechSlot.LEGS);
        String coreId = temp.getModule(MechSlot.POWER_CORE);
        float tierMaxHp = MechTiers.maxIntegrityFor(chassisId);
        var maxHpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(tierMaxHp);
        }
        var armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(MechTiers.armorFor(chassisId));
        }
        float tierMaxEn = MechTiers.maxEnergyFor(coreId);
        float loadedMaxEnergy = tag.contains("MaxEnergy") ? Math.max(tierMaxEn, tag.getFloat("MaxEnergy")) : tierMaxEn;
        float loadedEnergy = tag.contains("Energy") ? Math.max(0.0F, Math.min(loadedMaxEnergy, tag.getFloat("Energy"))) : loadedMaxEnergy;
        setMaxEnergy(loadedMaxEnergy);
        setEnergy(loadedEnergy);
        var stepAttr = this.getAttribute(Attributes.STEP_HEIGHT);
        if (stepAttr != null) {
            stepAttr.setBaseValue(MechMobility.stepHeightFor(legsId));
        }
        var speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(MechMobility.groundSpeedFor(legsId) * MechTiers.speedMultiplierFor(chassisId));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state -> {
            if (this.isDocked()) {
                return state.setAndContinue(DOCKED_ANIM);
            }
            if (state.isMoving()) {
                return state.setAndContinue(WALK);
            }
            return state.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }
}
