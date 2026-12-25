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
        SLOT_MODULES.put(MechSlot.CHASSIS, MechTiers.ALL_CHASSIS);
        SLOT_MODULES.put(MechSlot.LEFT_ARM, MechArmModules.ALL_ARM_MODULES);
        SLOT_MODULES.put(MechSlot.RIGHT_ARM, MechArmModules.ALL_ARM_MODULES);
        SLOT_MODULES.put(MechSlot.LEGS, List.of("standard_legs", "stomp_striders", "hover_jets", "aqua_treads"));
        SLOT_MODULES.put(MechSlot.POWER_CORE, MechTiers.ALL_POWER_CORES);
        SLOT_MODULES.put(MechSlot.PAINT, MechTiers.ALL_PAINTS);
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

    /** What a new player starts with. {@link MechPartSource} says how the rest is earned. */
    public static Set<String> defaultUnlockedModules() {
        return new LinkedHashSet<>(MechPartSource.STARTER.parts());
    }

    /** Every arm, leg and paint. Hangars saved before parts were earned had all of these, and keep them. */
    public static Set<String> modulesUnlockedBeforePartsWereEarned() {
        Set<String> unlocked = new LinkedHashSet<>(defaultUnlockedModules());
        unlocked.addAll(modulesForSlot(MechSlot.LEFT_ARM));
        unlocked.addAll(modulesForSlot(MechSlot.RIGHT_ARM));
        unlocked.addAll(modulesForSlot(MechSlot.LEGS));
        unlocked.addAll(modulesForSlot(MechSlot.PAINT));
        return unlocked;
    }

    public static String displayKey(String moduleId) {
        return "mech_module.artilian." + moduleId;
    }
}
