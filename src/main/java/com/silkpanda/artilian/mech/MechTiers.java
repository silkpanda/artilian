package com.silkpanda.artilian.mech;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Phase 10 Stage 4: Material Chassis Tiers (Mk.I–Mk.V), Power Cores, and Livery constants/stats.
 */
public final class MechTiers {
    public static final String CHASSIS_SUNSTEEL = "sunsteel_mk1";
    public static final String CHASSIS_STARLIGHT = "starlight_mk2";
    public static final String CHASSIS_PRISMATIC = "prismatic_mk3";
    public static final String CHASSIS_DRAGONSCALE = "dragonscale_mk4";
    public static final String CHASSIS_TWIN_STAR = "twin_star_mk5";

    public static final List<String> ALL_CHASSIS = List.of(
            CHASSIS_SUNSTEEL,
            CHASSIS_STARLIGHT,
            CHASSIS_PRISMATIC,
            CHASSIS_DRAGONSCALE,
            CHASSIS_TWIN_STAR);

    public static final String CORE_SUNSTEEL = "sunsteel_core";
    public static final String CORE_STARLIGHT = "starlight_core";
    public static final String CORE_PRISMATIC = "prismatic_core";
    public static final String CORE_DRAGONSCALE = "dragonscale_core";
    public static final String CORE_TWIN_STAR = "twin_star_core";

    public static final List<String> ALL_POWER_CORES = List.of(
            CORE_SUNSTEEL,
            CORE_STARLIGHT,
            CORE_PRISMATIC,
            CORE_DRAGONSCALE,
            CORE_TWIN_STAR);

    public static final String PAINT_SUNSTEEL_GOLD = "sunsteel_gold";
    public static final String PAINT_STARLIGHT_TEAL = "starlight_teal";
    public static final String PAINT_ARCANE_SLATE = "arcane_slate";
    public static final String PAINT_EYE_REALM = "eye_realm";
    public static final String PAINT_DRAGON_JUNGLE = "dragon_jungle";
    public static final String PAINT_TWIN_STAR_ROYAL = "twin_star_royal";

    public static final List<String> ALL_PAINTS = List.of(
            PAINT_SUNSTEEL_GOLD,
            PAINT_STARLIGHT_TEAL,
            PAINT_ARCANE_SLATE,
            PAINT_EYE_REALM,
            PAINT_DRAGON_JUNGLE,
            PAINT_TWIN_STAR_ROYAL);

    private MechTiers() {}

    /** Control hook for red-proof #1: toggles Mk.II–Mk.V chassis & core scaling. */
    public static boolean isTierScalingEnabled() {
        return true;
    }

    public static float maxIntegrityFor(String chassisId) {
        if (!isTierScalingEnabled()) {
            return 200.0F;
        }
        return switch (chassisId) {
            case CHASSIS_STARLIGHT -> 260.0F;
            case CHASSIS_PRISMATIC -> 320.0F;
            case CHASSIS_DRAGONSCALE -> 400.0F;
            case CHASSIS_TWIN_STAR -> 500.0F;
            default -> 200.0F;
        };
    }

    public static double armorFor(String chassisId) {
        if (!isTierScalingEnabled()) {
            return 14.0D;
        }
        return switch (chassisId) {
            case CHASSIS_STARLIGHT -> 16.0D;
            case CHASSIS_PRISMATIC -> 18.0D;
            case CHASSIS_DRAGONSCALE -> 20.0D;
            case CHASSIS_TWIN_STAR -> 24.0D;
            default -> 14.0D;
        };
    }

    public static double speedMultiplierFor(String chassisId) {
        if (!isTierScalingEnabled()) {
            return 1.00D;
        }
        return switch (chassisId) {
            case CHASSIS_STARLIGHT -> 1.05D;
            case CHASSIS_PRISMATIC -> 1.10D;
            case CHASSIS_DRAGONSCALE -> 1.14D;
            case CHASSIS_TWIN_STAR -> 1.20D;
            default -> 1.00D;
        };
    }

    public static float armDamageMultiplierFor(String chassisId) {
        if (!isTierScalingEnabled()) {
            return 1.00F;
        }
        return switch (chassisId) {
            case CHASSIS_STARLIGHT -> 1.15F;
            case CHASSIS_PRISMATIC -> 1.30F;
            case CHASSIS_DRAGONSCALE -> 1.45F;
            case CHASSIS_TWIN_STAR -> 1.65F;
            default -> 1.00F;
        };
    }

    public static boolean isFireImmuneChassis(String chassisId) {
        return isTierScalingEnabled()
                && (CHASSIS_DRAGONSCALE.equals(chassisId) || CHASSIS_TWIN_STAR.equals(chassisId));
    }

    public static float maxEnergyFor(String coreId) {
        if (!isTierScalingEnabled()) {
            return 100.0F;
        }
        return switch (coreId) {
            case CORE_STARLIGHT -> 135.0F;
            case CORE_PRISMATIC -> 170.0F;
            case CORE_DRAGONSCALE -> 210.0F;
            case CORE_TWIN_STAR -> 260.0F;
            default -> 100.0F;
        };
    }

    public static float energyRegenFor(String coreId) {
        if (!isTierScalingEnabled()) {
            return 0.45F;
        }
        return switch (coreId) {
            case CORE_STARLIGHT -> 0.58F;
            case CORE_PRISMATIC -> 0.72F;
            case CORE_DRAGONSCALE -> 0.88F;
            case CORE_TWIN_STAR -> 1.10F;
            default -> 0.45F;
        };
    }

    public static int accentColorFor(String chassisId) {
        return switch (chassisId) {
            case CHASSIS_STARLIGHT -> 0xFF38D9C0;
            case CHASSIS_PRISMATIC -> 0xFFD946EF;
            case CHASSIS_DRAGONSCALE -> 0xFFF97316;
            case CHASSIS_TWIN_STAR -> 0xFFFFE066;
            default -> 0xFFFF9F38;
        };
    }

    public static void tickTierPassives(ArtilianMechEntity mech, @Nullable Player pilot) {
        if (!isTierScalingEnabled()) {
            return;
        }
        String chassisId = mech.getModule(MechSlot.CHASSIS);
        if (pilot != null && (CHASSIS_STARLIGHT.equals(chassisId) || CHASSIS_TWIN_STAR.equals(chassisId))) {
            pilot.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
        if (pilot != null && (CHASSIS_DRAGONSCALE.equals(chassisId) || CHASSIS_TWIN_STAR.equals(chassisId))) {
            pilot.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false, true));
        }
        if (CHASSIS_PRISMATIC.equals(chassisId) && mech.tickCount % 80 == 0
                && mech.getHealth() < mech.getMaxHealth()) {
            mech.heal(1.0F);
        }
        if (CHASSIS_TWIN_STAR.equals(chassisId)) {
            if (mech.tickCount % 60 == 0 && mech.getHealth() < mech.getMaxHealth()) {
                mech.heal(2.0F);
            }
            if (pilot != null) {
                pilot.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, true));
            }
        }
    }
}
