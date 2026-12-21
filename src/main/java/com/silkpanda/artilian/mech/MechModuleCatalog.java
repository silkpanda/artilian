package com.silkpanda.artilian.mech;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Authoritative catalog of Phase 10 Mech Suit modules and slot compatibility.
 */
public final class MechModuleCatalog {
    private static final Map<MechSlot, List<String>> SLOT_MODULES = new EnumMap<>(MechSlot.class);

    static {
        List<String> armModules = List.of(
                "standard_fist",
                "sunsteel_shield_arm",
                "starlight_plasma_cannon",
                "prismatic_drill_arm",
                "grapple_magnet_claw",
                "dragonfire_frost_blaster");
        SLOT_MODULES.put(MechSlot.CHASSIS, List.of("sunsteel_mk1"));
        SLOT_MODULES.put(MechSlot.LEFT_ARM, armModules);
        SLOT_MODULES.put(MechSlot.RIGHT_ARM, armModules);
        SLOT_MODULES.put(MechSlot.LEGS, List.of("standard_legs", "stomp_striders", "hover_jets", "aqua_treads"));
        SLOT_MODULES.put(MechSlot.POWER_CORE, List.of("sunsteel_core"));
        SLOT_MODULES.put(MechSlot.PAINT, List.of("sunsteel_gold", "starlight_teal", "arcane_slate"));
    }

    private MechModuleCatalog() {}

    public static List<String> modulesForSlot(MechSlot slot) {
        return SLOT_MODULES.getOrDefault(slot, List.of());
    }

    public static boolean isValidForSlot(MechSlot slot, String moduleId) {
        if (moduleId == null || moduleId.isEmpty()) {
            return false;
        }
        return modulesForSlot(slot).contains(moduleId);
    }

    public static Set<String> defaultUnlockedModules() {
        Set<String> unlocked = new LinkedHashSet<>();
        for (List<String> ids : SLOT_MODULES.values()) {
            unlocked.addAll(ids);
        }
        return unlocked;
    }

    public static String displayKey(String moduleId) {
        return "mech_module.artilian." + moduleId;
    }
}
