package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.safety.KidSafeTargets;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Core rules, constants, safe eject protection (P10-02), and mobility module behaviors
 * for Phase 10 Stage 2 Mech piloting.
 */
public final class MechMobility {
    public static final String LEGS_STANDARD = "standard_legs";
    public static final String LEGS_STOMP_STRIDERS = "stomp_striders";
    public static final String LEGS_HOVER_JETS = "hover_jets";
    public static final String LEGS_AQUA_TREADS = "aqua_treads";
    /** Leg modules with their own 3D attachment bones; standard legs show none of them. */
    public static final List<String> LEG_ATTACHMENT_MODULES =
            List.of(LEGS_STOMP_STRIDERS, LEGS_HOVER_JETS, LEGS_AQUA_TREADS);

    public static final float STANDARD_STEP_HEIGHT = 2.5F;
    public static final float STOMP_STEP_HEIGHT = 3.0F;

    public static final double GROUND_SPEED_STANDARD = 0.30D;
    public static final double GROUND_SPEED_STOMP = 0.35D;
    public static final double GROUND_SPEED_HOVER = 0.28D;
    public static final double GROUND_SPEED_AQUA = 0.29D;

    public static final double WATER_SPEED_AQUA = 0.44D;
    public static final double HOVER_HORIZONTAL_SPEED = 0.42D;
    public static final double HOVER_CLIMB_SPEED = 0.30D;
    public static final double HOVER_DESCEND_SPEED = -0.22D;
    public static final double SAFE_GLIDE_FALL_SPEED = -0.10D;

    public static final float HOVER_CLIMB_ENERGY_COST = 0.6F;
    public static final float HOVER_HOLD_ENERGY_COST = 0.35F;
    public static final float HOVER_DESCEND_ENERGY_COST = 0.15F;
    public static final float ENERGY_REGEN_PER_TICK = 0.45F;

    public static final float STOMP_ENERGY_COST = 8.0F;
    public static final float STOMP_DAMAGE = 6.0F;
    public static final double STOMP_RADIUS = 5.0D;
    public static final int STOMP_COOLDOWN_TICKS = 20;
    public static final double STOMP_MIN_FALL = 1.8D;

    public static final int NORMAL_EJECT_SLOW_FALL_TICKS = 120;
    public static final int NORMAL_EJECT_RESISTANCE_TICKS = 40;
    public static final int EMERGENCY_EJECT_SLOW_FALL_TICKS = 160;
    public static final int EMERGENCY_EJECT_RESISTANCE_TICKS = 80;
    public static final float EMERGENCY_RECOVER_INTEGRITY_RATIO = 0.25F;

    /** Hover must have been off this long before the ignition sound may play again. */
    public static final int JET_REIGNITE_TICKS = 20;
    public static final int JET_HUM_INTERVAL_TICKS = 18;

    /** What the Hover Jets are doing this tick. Resolved separately by the pilot's client (movement) and the server (energy). */
    public enum HoverMode {
        GROUNDED(0.0F, false),
        CLIMB(HOVER_CLIMB_ENERGY_COST, true),
        DESCEND(HOVER_DESCEND_ENERGY_COST, true),
        HOLD(HOVER_HOLD_ENERGY_COST, true),
        GLIDE(0.0F, false);

        private final float energyCost;
        private final boolean active;

        HoverMode(float energyCost, boolean active) {
            this.energyCost = energyCost;
            this.active = active;
        }

        public float energyCost() {
            return this.energyCost;
        }

        public boolean isActive() {
            return this.active;
        }
    }

    public static HoverMode resolveHoverMode(boolean onGround, boolean jump, boolean descend, float energy) {
        if (jump && energy >= HOVER_CLIMB_ENERGY_COST) {
            return HoverMode.CLIMB;
        }
        if (onGround) {
            return HoverMode.GROUNDED;
        }
        if (descend && energy >= HOVER_DESCEND_ENERGY_COST) {
            return HoverMode.DESCEND;
        }
        return energy >= HOVER_HOLD_ENERGY_COST ? HoverMode.HOLD : HoverMode.GLIDE;
    }

    private MechMobility() {}

    /** Control hook for P10-02 safe eject protection (toggled in red-proof #1). */
    public static boolean isSafeEjectEnabled() {
        return true;
    }

    /** Control hook for Stage 2 mobility module perks (toggled in red-proof #2). */
    public static boolean isMobilityModulesEnabled() {
        return true;
    }

    public static float stepHeightFor(String legsModuleId) {
        if (isMobilityModulesEnabled() && LEGS_STOMP_STRIDERS.equals(legsModuleId)) {
            return STOMP_STEP_HEIGHT;
        }
        return STANDARD_STEP_HEIGHT;
    }

    public static double groundSpeedFor(String legsModuleId) {
        if (!isMobilityModulesEnabled()) {
            return GROUND_SPEED_STANDARD;
        }
        return switch (legsModuleId) {
            case LEGS_STOMP_STRIDERS -> GROUND_SPEED_STOMP;
            case LEGS_HOVER_JETS -> GROUND_SPEED_HOVER;
            case LEGS_AQUA_TREADS -> GROUND_SPEED_AQUA;
            default -> GROUND_SPEED_STANDARD;
        };
    }

    /**
     * P10-02 kid-safe dismount/shutdown guard: clears fall distance and grants Slow Falling + Resistance.
     */
    public static void applySafeEjectProtection(ArtilianMechEntity mech, Entity passenger, boolean emergencyShutdown) {
        passenger.fallDistance = 0.0F;
        if (!isSafeEjectEnabled()) {
            return;
        }
        if (passenger instanceof LivingEntity living) {
            int slowFallTicks = emergencyShutdown ? EMERGENCY_EJECT_SLOW_FALL_TICKS : NORMAL_EJECT_SLOW_FALL_TICKS;
            int resistanceTicks = emergencyShutdown ? EMERGENCY_EJECT_RESISTANCE_TICKS : NORMAL_EJECT_RESISTANCE_TICKS;
            int resistanceAmp = emergencyShutdown ? 1 : 0;
            living.addEffect(new MobEffectInstance(
                    MobEffects.SLOW_FALLING, slowFallTicks, 0, false, true, true));
            living.addEffect(new MobEffectInstance(
                    MobEffects.DAMAGE_RESISTANCE, resistanceTicks, resistanceAmp, false, true, true));

            if (mech.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        living.getX(), living.getY() + 0.3, living.getZ(),
                        14, 0.45, 0.25, 0.45, 0.04);
                if (emergencyShutdown) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD,
                            living.getX(), living.getY() + 0.5, living.getZ(),
                            18, 0.5, 0.4, 0.5, 0.08);
                } else {
                    serverLevel.playSound(null, living.getX(), living.getY(), living.getZ(),
                            SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.55F, 1.2F);
                }
            }
        }
    }

    /**
     * Stomp Striders landing shockwave: strictly filters through KidSafeTargets and never modifies blocks.
     */
    public static boolean triggerStompShockwave(ArtilianMechEntity mech, @Nullable Player pilot) {
        if (!isMobilityModulesEnabled() || !LEGS_STOMP_STRIDERS.equals(mech.getModule(MechSlot.LEGS))) {
            return false;
        }
        if (!(mech.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (!mech.consumeEnergy(STOMP_ENERGY_COST)) {
            return false;
        }

        Entity caster = pilot != null ? pilot : mech;
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                mech.getBoundingBox().inflate(STOMP_RADIUS, 2.0, STOMP_RADIUS),
                e -> e != mech && e != pilot);

        for (LivingEntity target : nearby) {
            if (!KidSafeTargets.isValidOffensiveTarget(caster, target)) {
                continue;
            }
            target.hurt(
                    pilot != null
                            ? serverLevel.damageSources().playerAttack(pilot)
                            : serverLevel.damageSources().mobAttack(mech),
                    STOMP_DAMAGE);
            Vec3 push = target.position().subtract(mech.position());
            double horizLen = Math.hypot(push.x, push.z);
            double kx = horizLen > 1.0E-4 ? (push.x / horizLen) * 0.55 : 0.0;
            double kz = horizLen > 1.0E-4 ? (push.z / horizLen) * 0.55 : 0.0;
            target.push(kx, 0.25, kz);
            target.hasImpulse = true;
        }

        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                mech.getX(), mech.getY() + 0.2, mech.getZ(),
                24, 1.6, 0.15, 1.6, 0.03);
        serverLevel.sendParticles(ParticleTypes.CRIT,
                mech.getX(), mech.getY() + 0.4, mech.getZ(),
                18, 1.8, 0.2, 1.8, 0.15);
        ArtilianVfx.spawnRing(serverLevel, ArtilianParticles.STARLIGHT_SPARK.get(), mech.position(), 2.2, 18, 0.2);
        ArtilianVfx.spawnRing(serverLevel, ArtilianParticles.STARLIGHT_SPARK.get(), mech.position(), 4.4, 30, 0.2);
        ArtilianVfx.playSound(serverLevel, mech.getX(), mech.getY(), mech.getZ(),
                ArtilianSounds.MECH_STOMP.get(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }
}
