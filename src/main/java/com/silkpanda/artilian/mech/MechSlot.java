package com.silkpanda.artilian.mech;

import javax.annotation.Nullable;

/**
 * Modular equipment slots on a player's Phase 10 Mech Suit.
 */
public enum MechSlot {
    CHASSIS("chassis", "gui.artilian.mech_bay.slot.chassis", "sunsteel_mk1"),
    LEFT_ARM("left_arm", "gui.artilian.mech_bay.slot.left_arm", "standard_fist"),
    RIGHT_ARM("right_arm", "gui.artilian.mech_bay.slot.right_arm", "standard_fist"),
    LEGS("legs", "gui.artilian.mech_bay.slot.legs", "standard_legs"),
    POWER_CORE("power_core", "gui.artilian.mech_bay.slot.power_core", "sunsteel_core"),
    PAINT("paint", "gui.artilian.mech_bay.slot.paint", "sunsteel_gold");

    private final String id;
    private final String translationKey;
    private final String defaultModuleId;

    MechSlot(String id, String translationKey, String defaultModuleId) {
        this.id = id;
        this.translationKey = translationKey;
        this.defaultModuleId = defaultModuleId;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public String defaultModuleId() {
        return defaultModuleId;
    }

    @Nullable
    public static MechSlot byId(String id) {
        for (MechSlot slot : values()) {
            if (slot.id.equals(id)) {
                return slot;
            }
        }
        return null;
    }

    @Nullable
    public static MechSlot byOrdinal(int ordinal) {
        MechSlot[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return null;
        }
        return values[ordinal];
    }
}
