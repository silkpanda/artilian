package com.silkpanda.artilian.client;

import com.silkpanda.artilian.mech.MechHangarSyncPayload;
import com.silkpanda.artilian.mech.MechLoadout;
import com.silkpanda.artilian.mech.MechModuleCatalog;
import com.silkpanda.artilian.mech.MechSlot;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side cache of the local player's synced {@link MechHangarSyncPayload}.
 */
public final class MechHangarClientCache {
    private static boolean assembled = false;
    private static boolean deployed = false;
    private static boolean coopShared = false;
    private static float integrity = MechLoadout.DEFAULT_MAX_INTEGRITY;
    private static float maxIntegrity = MechLoadout.DEFAULT_MAX_INTEGRITY;
    private static float energy = MechLoadout.DEFAULT_MAX_ENERGY;
    private static float maxEnergy = MechLoadout.DEFAULT_MAX_ENERGY;
    private static final Map<MechSlot, String> SLOTS = new EnumMap<>(MechSlot.class);
    private static List<String> unlockedModules = List.copyOf(MechModuleCatalog.defaultUnlockedModules());

    static {
        for (MechSlot slot : MechSlot.values()) {
            SLOTS.put(slot, slot.defaultModuleId());
        }
    }

    private MechHangarClientCache() {}

    public static void update(MechHangarSyncPayload payload) {
        assembled = payload.assembled();
        deployed = payload.deployed();
        coopShared = payload.coopShared();
        integrity = payload.integrity();
        maxIntegrity = payload.maxIntegrity();
        energy = payload.energy();
        maxEnergy = payload.maxEnergy();
        for (MechSlot slot : MechSlot.values()) {
            SLOTS.put(slot, payload.slots().getOrDefault(slot, slot.defaultModuleId()));
        }
        unlockedModules = payload.unlockedModules();
    }

    public static boolean isAssembled() {
        return assembled;
    }

    public static boolean isDeployed() {
        return deployed;
    }

    public static boolean isCoopShared() {
        return coopShared;
    }

    public static float getIntegrity() {
        return integrity;
    }

    public static float getMaxIntegrity() {
        return maxIntegrity;
    }

    public static float getEnergy() {
        return energy;
    }

    public static float getMaxEnergy() {
        return maxEnergy;
    }

    public static String getModule(MechSlot slot) {
        return SLOTS.getOrDefault(slot, slot.defaultModuleId());
    }

    public static List<String> getUnlockedModules() {
        return unlockedModules;
    }
}
