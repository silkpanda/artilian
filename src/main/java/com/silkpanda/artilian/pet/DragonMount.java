package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * Core rules, species specs, stat scaling, flight speeds, and kid-safe dismount protection
 * for Phase 8 Stage 3 rideable adult dragon mounts.
 */
public final class DragonMount {
    public static final int MIN_MOUNT_LEVEL = 8;
    public static final int MIN_MOUNT_FRIENDSHIP = 40;

    public static final int SAFE_DISMOUNT_SLOW_FALL_TICKS = 160;
    public static final int SAFE_DISMOUNT_RESISTANCE_TICKS = 60;

    public static final double ADULT_HEALTH_BONUS_STANDARD = 14.0;
    public static final double ADULT_HEALTH_BONUS_AMBER = 18.0;
    public static final double ADULT_ATTACK_BONUS = 3.5;
    public static final double ADULT_SPEED_BONUS = 0.12;
    public static final double ADULT_STEP_HEIGHT_BONUS = 1.0;

    public static final double FLIGHT_SPEED_CANOPY = 0.58;
    public static final double FLIGHT_SPEED_AMBER = 0.54;
    public static final double FLIGHT_SPEED_STORM = 0.68;
    public static final double GROUND_RIDE_SPEED = 0.36;

    public static final double CLIMB_SPEED_STANDARD = 0.36;
    public static final double CLIMB_SPEED_STORM = 0.40;
    public static final double DESCEND_SPEED = -0.32;

    public static final ResourceLocation ADULT_HEALTH_MODIFIER_ID = ArtilianMod.id("dragon_adult_health");
    public static final ResourceLocation ADULT_ATTACK_MODIFIER_ID = ArtilianMod.id("dragon_adult_attack");
    public static final ResourceLocation ADULT_SPEED_MODIFIER_ID = ArtilianMod.id("dragon_adult_speed");
    public static final ResourceLocation ADULT_STEP_MODIFIER_ID = ArtilianMod.id("dragon_adult_step_height");

    public record Spec(
            ResourceLocation entityTypeId,
            String adultId,
            String adultNameKey,
            ResourceLocation adultGeo,
            ResourceLocation adultTexture,
            ResourceLocation adultAnimation
    ) {}

    private static final Map<ResourceLocation, Spec> MOUNT_SPECS = Map.of(
            ArtilianMod.id("canopy_dragonling"), new Spec(
                    ArtilianMod.id("canopy_dragonling"),
                    "canopy_dragon_adult",
                    "entity.artilian.canopy_dragonling.adult",
                    ArtilianMod.id("geo/entity/canopy_dragon_adult.geo.json"),
                    ArtilianMod.id("textures/entity/canopy_dragon_adult.png"),
                    ArtilianMod.id("animations/entity/canopy_dragon_adult.animation.json")),
            ArtilianMod.id("amber_dragonling"), new Spec(
                    ArtilianMod.id("amber_dragonling"),
                    "amber_dragon_adult",
                    "entity.artilian.amber_dragonling.adult",
                    ArtilianMod.id("geo/entity/amber_dragon_adult.geo.json"),
                    ArtilianMod.id("textures/entity/amber_dragon_adult.png"),
                    ArtilianMod.id("animations/entity/amber_dragon_adult.animation.json")),
            ArtilianMod.id("storm_dragonling"), new Spec(
                    ArtilianMod.id("storm_dragonling"),
                    "storm_dragon_adult",
                    "entity.artilian.storm_dragonling.adult",
                    ArtilianMod.id("geo/entity/storm_dragon_adult.geo.json"),
                    ArtilianMod.id("textures/entity/storm_dragon_adult.png"),
                    ArtilianMod.id("animations/entity/storm_dragon_adult.animation.json"))
    );

    private DragonMount() {}

    /** Control hook for adult dragon saddling & mounting (toggled in red-proof #1). */
    public static boolean isDragonMountingEnabled() {
        return true;
    }

    /** Control hook for airborne zero-fall-death dismount Slow Falling (toggled in red-proof #2). */
    public static boolean isSafeDismountEnabled() {
        return true;
    }

    public static Optional<Spec> specFor(EntityType<?> type) {
        return specFor(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    public static Optional<Spec> specFor(ResourceLocation entityTypeId) {
        return Optional.ofNullable(MOUNT_SPECS.get(entityTypeId));
    }

    public static boolean isDragonMountSpecies(EntityType<?> type) {
        return isDragonMountSpecies(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    public static boolean isDragonMountSpecies(ResourceLocation entityTypeId) {
        return MOUNT_SPECS.containsKey(entityTypeId);
    }

    public static boolean meetsGrowthRequirements(PetDragonEntity dragon) {
        return dragon.getPetLevel() >= MIN_MOUNT_LEVEL && dragon.getFriendship() >= MIN_MOUNT_FRIENDSHIP;
    }

    public static Component adultSpeciesName(ResourceLocation entityTypeId) {
        Spec spec = MOUNT_SPECS.get(entityTypeId);
        if (spec != null) {
            return Component.translatable(spec.adultNameKey());
        }
        return BuiltInRegistries.ENTITY_TYPE.get(entityTypeId).getDescription();
    }

    public static double flightSpeedFor(PetDragonEntity dragon) {
        if (dragon.getType() == ArtilianEntities.STORM_DRAGONLING.get()) {
            return FLIGHT_SPEED_STORM;
        }
        if (dragon.getType() == ArtilianEntities.AMBER_DRAGONLING.get()) {
            return FLIGHT_SPEED_AMBER;
        }
        return FLIGHT_SPEED_CANOPY;
    }

    public static double climbSpeedFor(PetDragonEntity dragon) {
        return dragon.getType() == ArtilianEntities.STORM_DRAGONLING.get()
                ? CLIMB_SPEED_STORM
                : CLIMB_SPEED_STANDARD;
    }

    public static void applyAdultModifiers(PetDragonEntity dragon) {
        if (!isDragonMountingEnabled() || !dragon.isAdultMount() || !isDragonMountSpecies(dragon.getType())) {
            removeModifier(dragon, Attributes.MAX_HEALTH, ADULT_HEALTH_MODIFIER_ID);
            removeModifier(dragon, Attributes.ATTACK_DAMAGE, ADULT_ATTACK_MODIFIER_ID);
            removeModifier(dragon, Attributes.MOVEMENT_SPEED, ADULT_SPEED_MODIFIER_ID);
            removeModifier(dragon, Attributes.STEP_HEIGHT, ADULT_STEP_MODIFIER_ID);
            if (dragon.getHealth() > dragon.getMaxHealth()) {
                dragon.setHealth(dragon.getMaxHealth());
            }
            return;
        }

        double healthBonus = dragon.getType() == ArtilianEntities.AMBER_DRAGONLING.get()
                ? ADULT_HEALTH_BONUS_AMBER
                : ADULT_HEALTH_BONUS_STANDARD;
        setModifier(dragon, Attributes.MAX_HEALTH, ADULT_HEALTH_MODIFIER_ID,
                healthBonus, AttributeModifier.Operation.ADD_VALUE);
        setModifier(dragon, Attributes.ATTACK_DAMAGE, ADULT_ATTACK_MODIFIER_ID,
                ADULT_ATTACK_BONUS, AttributeModifier.Operation.ADD_VALUE);
        setModifier(dragon, Attributes.MOVEMENT_SPEED, ADULT_SPEED_MODIFIER_ID,
                ADULT_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(dragon, Attributes.STEP_HEIGHT, ADULT_STEP_MODIFIER_ID,
                ADULT_STEP_HEIGHT_BONUS, AttributeModifier.Operation.ADD_VALUE);
    }

    /** Kid-safe dismount guard: clears fall distance and grants Slow Falling + brief Resistance if airborne. */
    public static void applySafeDismountProtection(PetDragonEntity dragon, Entity passenger) {
        passenger.fallDistance = 0.0F;
        if (!isSafeDismountEnabled()) {
            return;
        }
        boolean airborne = !dragon.onGround()
                || !dragon.level().getBlockState(dragon.blockPosition().below()).blocksMotion();
        if (airborne && passenger instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(
                    MobEffects.SLOW_FALLING, SAFE_DISMOUNT_SLOW_FALL_TICKS, 0, false, true, true));
            living.addEffect(new MobEffectInstance(
                    MobEffects.DAMAGE_RESISTANCE, SAFE_DISMOUNT_RESISTANCE_TICKS, 0, false, true, true));
            if (dragon.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        living.getX(), living.getY() + 0.2, living.getZ(),
                        10, 0.35, 0.15, 0.35, 0.03);
                serverLevel.playSound(null, living.getX(), living.getY(), living.getZ(),
                        SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.45F, 1.35F);
            }
        }
    }

    /** Grows an eligible Level 8+ Friendship 40+ dragonling into a saddled rideable adult dragon mount. */
    public static InteractionResult trySaddleAndGrow(Player player, PetDragonEntity dragon, ItemStack saddleStack) {
        if (!(dragon.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!isDragonMountingEnabled()) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.disabled")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }
        if (!dragon.isTamed()) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.must_be_tamed",
                    dragon.getDisplayName()).withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }
        if (!dragon.isOwner(player)) {
            PetService.notifyNotOwner(player, dragon);
            return InteractionResult.CONSUME;
        }
        if (dragon.isAdultMount()) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.already_grown",
                    dragon.getDisplayName()).withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.CONSUME;
        }
        if (!meetsGrowthRequirements(dragon)) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.requirements",
                    dragon.getDisplayName(), MIN_MOUNT_LEVEL, MIN_MOUNT_FRIENDSHIP)
                    .withStyle(ChatFormatting.YELLOW), true);
            serverLevel.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(),
                    SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.7F, 0.75F);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            saddleStack.shrink(1);
        }
        Component oldName = dragon.getDisplayName();
        dragon.setAdultMount(true);
        dragon.setHealth(dragon.getMaxHealth());
        PetService.syncPetSnapshotToOwner(player, dragon);

        serverLevel.sendParticles(ParticleTypes.END_ROD, dragon.getX(), dragon.getY(0.75), dragon.getZ(),
                26, 0.6, 0.6, 0.6, 0.08);
        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, dragon.getX(), dragon.getY(0.85), dragon.getZ(),
                20, 0.5, 0.5, 0.5, 0.12);
        serverLevel.sendParticles(dragon.getPrimaryElement().particle(), dragon.getX(), dragon.getY(0.7), dragon.getZ(),
                22, 0.55, 0.5, 0.55, 0.06);
        serverLevel.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.45F, 1.35F);
        serverLevel.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.85F, 1.15F);
        player.displayClientMessage(Component.translatable("message.artilian.dragon_mount.grown",
                oldName, dragon.getDisplayName()).withStyle(ChatFormatting.GOLD), false);
        return InteractionResult.CONSUME;
    }

    private static void removeModifier(PetDragonEntity dragon, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = dragon.getAttribute(attribute);
        if (instance != null && instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    private static void setModifier(
            PetDragonEntity dragon,
            Holder<Attribute> attribute,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation operation) {
        AttributeInstance instance = dragon.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
        if (amount > 0.0) {
            instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
