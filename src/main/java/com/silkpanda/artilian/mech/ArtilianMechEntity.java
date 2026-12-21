package com.silkpanda.artilian.mech;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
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

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.artilian_mech.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.artilian_mech.walk");
    private static final RawAnimation DOCKED_ANIM = RawAnimation.begin().thenLoop("animation.artilian_mech.docked");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private float energy = MechLoadout.DEFAULT_MAX_ENERGY;
    private float maxEnergy = MechLoadout.DEFAULT_MAX_ENERGY;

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
        var maxHpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(loadout.getMaxIntegrity());
        }
        this.setHealth(Math.max(1.0F, Math.min(loadout.getMaxIntegrity(), loadout.getIntegrity())));
        this.maxEnergy = loadout.getMaxEnergy();
        this.energy = Math.max(0.0F, Math.min(this.maxEnergy, loadout.getEnergy()));
    }

    public void writeToLoadout(MechLoadout loadout) {
        loadout.setCoopShared(isCoopShared());
        for (MechSlot slot : MechSlot.values()) {
            loadout.setModule(slot, getModule(slot));
        }
        loadout.setMaxIntegrity(this.getMaxHealth());
        loadout.setIntegrity(this.getHealth());
        loadout.setMaxEnergy(this.maxEnergy);
        loadout.setEnergy(this.energy);
    }

    public boolean canPilot(@Nullable Player player) {
        return MechService.canPilot(player, this);
    }

    public boolean canCustomizeOrDock(@Nullable Player player) {
        return MechService.canCustomizeOrDock(player, this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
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
        if (this.getPassengers().isEmpty()) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player && canPilot(player) ? player : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        // Seat the pilot inside the giant chest cockpit (~5.6 blocks up on a 9.0-block mech).
        return new Vec3(0.0, 5.6, 0.0);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.CACTUS)) {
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
        tag.putFloat("Energy", this.energy);
        tag.putFloat("MaxEnergy", this.maxEnergy);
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
        this.maxEnergy = tag.contains("MaxEnergy") ? Math.max(1.0F, tag.getFloat("MaxEnergy")) : MechLoadout.DEFAULT_MAX_ENERGY;
        this.energy = tag.contains("Energy") ? Math.max(0.0F, Math.min(this.maxEnergy, tag.getFloat("Energy"))) : this.maxEnergy;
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
