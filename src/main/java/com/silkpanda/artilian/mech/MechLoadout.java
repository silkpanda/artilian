package com.silkpanda.artilian.mech;

import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

/**
 * Mutable loadout and vital stats for a player's modular Mech Suit.
 */
public final class MechLoadout {
    public static final float DEFAULT_MAX_INTEGRITY = 200.0F;
    public static final float DEFAULT_MAX_ENERGY = 100.0F;

    private final Map<MechSlot, String> slots = new EnumMap<>(MechSlot.class);
    private boolean coopShared = false;
    private float integrity = DEFAULT_MAX_INTEGRITY;
    private float maxIntegrity = DEFAULT_MAX_INTEGRITY;
    private float energy = DEFAULT_MAX_ENERGY;
    private float maxEnergy = DEFAULT_MAX_ENERGY;

    public MechLoadout() {
        for (MechSlot slot : MechSlot.values()) {
            slots.put(slot, slot.defaultModuleId());
        }
    }

    public String getModule(MechSlot slot) {
        return slots.getOrDefault(slot, slot.defaultModuleId());
    }

    public void setModule(MechSlot slot, String moduleId) {
        if (MechModuleCatalog.isValidForSlot(slot, moduleId)) {
            slots.put(slot, moduleId);
            if (slot == MechSlot.CHASSIS || slot == MechSlot.POWER_CORE) {
                recalculateStats();
            }
        }
    }

    public void recalculateStats() {
        float nextMaxHp = MechTiers.maxIntegrityFor(getModule(MechSlot.CHASSIS));
        float hpRatio = maxIntegrity > 0.0F ? integrity / maxIntegrity : 1.0F;
        maxIntegrity = nextMaxHp;
        integrity = integrity <= 0.0F ? 0.0F : Math.max(1.0F, Math.min(nextMaxHp, Math.round(hpRatio * nextMaxHp)));

        float nextMaxEn = MechTiers.maxEnergyFor(getModule(MechSlot.POWER_CORE));
        float enRatio = maxEnergy > 0.0F ? energy / maxEnergy : 1.0F;
        maxEnergy = nextMaxEn;
        energy = Math.max(0.0F, Math.min(nextMaxEn, enRatio * nextMaxEn));
    }

    public boolean isCoopShared() {
        return coopShared;
    }

    public void setCoopShared(boolean coopShared) {
        this.coopShared = coopShared;
    }

    public float getIntegrity() {
        return integrity;
    }

    public void setIntegrity(float integrity) {
        this.integrity = Math.max(0.0F, Math.min(maxIntegrity, integrity));
    }

    public float getMaxIntegrity() {
        return maxIntegrity;
    }

    public void setMaxIntegrity(float maxIntegrity) {
        this.maxIntegrity = Math.max(1.0F, maxIntegrity);
        this.integrity = Math.min(this.integrity, this.maxIntegrity);
    }

    public float getEnergy() {
        return energy;
    }

    public void setEnergy(float energy) {
        this.energy = Math.max(0.0F, Math.min(maxEnergy, energy));
    }

    public float getMaxEnergy() {
        return maxEnergy;
    }

    public void setMaxEnergy(float maxEnergy) {
        this.maxEnergy = Math.max(1.0F, maxEnergy);
        this.energy = Math.min(this.energy, this.maxEnergy);
    }

    public void copyFrom(MechLoadout other) {
        for (MechSlot slot : MechSlot.values()) {
            slots.put(slot, other.getModule(slot));
        }
        this.coopShared = other.coopShared;
        this.maxIntegrity = other.maxIntegrity;
        this.integrity = other.integrity;
        this.maxEnergy = other.maxEnergy;
        this.energy = other.energy;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (MechSlot slot : MechSlot.values()) {
            tag.putString(slot.id(), getModule(slot));
        }
        tag.putBoolean("CoopShared", coopShared);
        tag.putFloat("Integrity", integrity);
        tag.putFloat("MaxIntegrity", maxIntegrity);
        tag.putFloat("Energy", energy);
        tag.putFloat("MaxEnergy", maxEnergy);
        return tag;
    }

    public void load(CompoundTag tag) {
        for (MechSlot slot : MechSlot.values()) {
            String value = tag.getString(slot.id());
            if (MechModuleCatalog.isValidForSlot(slot, value)) {
                slots.put(slot, value);
            } else {
                slots.put(slot, slot.defaultModuleId());
            }
        }
        coopShared = tag.getBoolean("CoopShared");
        float tierMaxHp = MechTiers.maxIntegrityFor(getModule(MechSlot.CHASSIS));
        maxIntegrity = tag.contains("MaxIntegrity") ? Math.max(tierMaxHp, tag.getFloat("MaxIntegrity")) : tierMaxHp;
        integrity = tag.contains("Integrity") ? Math.max(0.0F, Math.min(maxIntegrity, tag.getFloat("Integrity"))) : maxIntegrity;
        float tierMaxEn = MechTiers.maxEnergyFor(getModule(MechSlot.POWER_CORE));
        maxEnergy = tag.contains("MaxEnergy") ? Math.max(tierMaxEn, tag.getFloat("MaxEnergy")) : tierMaxEn;
        energy = tag.contains("Energy") ? Math.max(0.0F, Math.min(maxEnergy, tag.getFloat("Energy"))) : maxEnergy;
    }
}
