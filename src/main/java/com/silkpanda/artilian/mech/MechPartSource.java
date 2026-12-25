package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.progression.ArtilianAdvancements;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Phase 11 One Road Step 5: where each Mech part comes from. Upgrade Kits bring the parts of their own tier,
 * and the first trip to a realm brings the parts of that realm.
 */
public enum MechPartSource {
    STARTER(null, null, List.of(
            MechTiers.CHASSIS_SUNSTEEL, MechTiers.CORE_SUNSTEEL,
            MechArmModules.ARM_STANDARD_FIST, MechArmModules.ARM_SUNSTEEL_SHIELD,
            "standard_legs", "sunsteel_gold")),
    STARLIGHT_KIT(MechTiers.CHASSIS_STARLIGHT, null, List.of(
            MechTiers.CHASSIS_STARLIGHT, MechTiers.CORE_STARLIGHT,
            MechArmModules.ARM_STARLIGHT_PLASMA, MechMobility.LEGS_STOMP_STRIDERS,
            "starlight_teal", "arcane_slate")),
    PRISMATIC_KIT(MechTiers.CHASSIS_PRISMATIC, null, List.of(
            MechTiers.CHASSIS_PRISMATIC, MechTiers.CORE_PRISMATIC,
            MechArmModules.ARM_PRISMATIC_DRILL, MechMobility.LEGS_HOVER_JETS)),
    EYE_REALM(null, ArtilianAdvancements.EYE_REALM_TRAVELER, List.of(
            MechArmModules.ARM_GRAPPLE_CLAW, "eye_realm")),
    DRAGON_JUNGLE(null, ArtilianAdvancements.DRAGON_JUNGLE_TRAVELER, List.of(
            MechMobility.LEGS_AQUA_TREADS, "dragon_jungle")),
    DRAGONSCALE_KIT(MechTiers.CHASSIS_DRAGONSCALE, null, List.of(
            MechTiers.CHASSIS_DRAGONSCALE, MechTiers.CORE_DRAGONSCALE,
            MechArmModules.ARM_DRAGONFIRE_FROST)),
    TWIN_STAR_KIT(MechTiers.CHASSIS_TWIN_STAR, null, List.of(
            MechTiers.CHASSIS_TWIN_STAR, MechTiers.CORE_TWIN_STAR,
            "twin_star_royal"));

    @Nullable
    private final String kitChassisId;
    @Nullable
    private final ResourceLocation advancementId;
    private final List<String> parts;

    MechPartSource(@Nullable String kitChassisId, @Nullable ResourceLocation advancementId, List<String> parts) {
        this.kitChassisId = kitChassisId;
        this.advancementId = advancementId;
        this.parts = parts;
    }

    /** The chassis an Upgrade Kit installs, or null when these parts do not come from a kit. */
    @Nullable
    public String kitChassisId() {
        return kitChassisId;
    }

    /** The advancement that brings these parts, or null when they do not come from one. */
    @Nullable
    public ResourceLocation advancementId() {
        return advancementId;
    }

    public List<String> parts() {
        return parts;
    }

    /** Tells the player how to earn these parts. */
    public String hintKey() {
        return "gui.artilian.mech_bay.earn." + name().toLowerCase(Locale.ROOT);
    }

    /** True when earning this advancement brings Mech parts. */
    public static boolean isEarnedBy(ResourceLocation advancementId) {
        for (MechPartSource source : values()) {
            if (advancementId.equals(source.advancementId)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static MechPartSource of(String moduleId) {
        for (MechPartSource source : values()) {
            if (source.parts.contains(moduleId)) {
                return source;
            }
        }
        return null;
    }
}
