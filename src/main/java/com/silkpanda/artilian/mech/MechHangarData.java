package com.silkpanda.artilian.mech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player Mech Hangar persistence attachment. Preserved across death via {@code copyOnDeath()}.
 */
public class MechHangarData implements INBTSerializable<CompoundTag> {
    /** Present in every hangar saved since parts are earned. Without it, the hangar is from an older version. */
    private static final String KEY_PARTS_ARE_EARNED = "PartsAreEarned";

    private UUID mechId = UUID.randomUUID();
    private boolean assembled = false;
    private boolean deployed = false;
    @Nullable
    private UUID activeEntityUuid;
    @Nullable
    private ResourceLocation activeDimensionId;
    @Nullable
    private BlockPos lastDeployedPos;
    private final MechLoadout loadout = new MechLoadout();
    private final Set<String> unlockedModules = new LinkedHashSet<>(MechModuleCatalog.defaultUnlockedModules());

    public UUID getMechId() {
        if (mechId == null) {
            mechId = UUID.randomUUID();
        }
        return mechId;
    }

    public boolean isAssembled() {
        return assembled;
    }

    public void setAssembled(boolean assembled) {
        this.assembled = assembled;
    }

    public boolean isDeployed() {
        return deployed;
    }

    public void setDeployed(boolean deployed) {
        this.deployed = deployed;
    }

    @Nullable
    public UUID getActiveEntityUuid() {
        return activeEntityUuid;
    }

    public void setActiveEntityUuid(@Nullable UUID activeEntityUuid) {
        this.activeEntityUuid = activeEntityUuid;
    }

    @Nullable
    public ResourceLocation getActiveDimensionId() {
        return activeDimensionId;
    }

    public void setActiveDimensionId(@Nullable ResourceLocation activeDimensionId) {
        this.activeDimensionId = activeDimensionId;
    }

    @Nullable
    public BlockPos getLastDeployedPos() {
        return lastDeployedPos;
    }

    public void setLastDeployedPos(@Nullable BlockPos lastDeployedPos) {
        this.lastDeployedPos = lastDeployedPos;
    }

    public MechLoadout getLoadout() {
        return loadout;
    }

    public Set<String> getUnlockedModules() {
        return Collections.unmodifiableSet(unlockedModules);
    }

    public boolean isUnlocked(String moduleId) {
        return unlockedModules.contains(moduleId);
    }

    /** Returns true when the module was still locked. */
    public boolean unlockModule(String moduleId) {
        return moduleId != null && !moduleId.isEmpty() && unlockedModules.add(moduleId);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("MechId", getMechId());
        tag.putBoolean("Assembled", assembled);
        tag.putBoolean("Deployed", deployed);
        if (activeEntityUuid != null) {
            tag.putUUID("ActiveEntityUuid", activeEntityUuid);
        }
        if (activeDimensionId != null) {
            tag.putString("ActiveDimension", activeDimensionId.toString());
        }
        if (lastDeployedPos != null) {
            tag.putInt("LastX", lastDeployedPos.getX());
            tag.putInt("LastY", lastDeployedPos.getY());
            tag.putInt("LastZ", lastDeployedPos.getZ());
        }
        tag.put("Loadout", loadout.save());
        ListTag unlockedList = new ListTag();
        for (String id : unlockedModules) {
            unlockedList.add(StringTag.valueOf(id));
        }
        tag.put("UnlockedModules", unlockedList);
        tag.putBoolean(KEY_PARTS_ARE_EARNED, true);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        mechId = tag.hasUUID("MechId") ? tag.getUUID("MechId") : UUID.randomUUID();
        assembled = tag.getBoolean("Assembled");
        deployed = tag.getBoolean("Deployed");
        activeEntityUuid = tag.hasUUID("ActiveEntityUuid") ? tag.getUUID("ActiveEntityUuid") : null;
        if (tag.contains("ActiveDimension", Tag.TAG_STRING)) {
            activeDimensionId = ResourceLocation.tryParse(tag.getString("ActiveDimension"));
        } else {
            activeDimensionId = null;
        }
        if (tag.contains("LastX")) {
            lastDeployedPos = new BlockPos(tag.getInt("LastX"), tag.getInt("LastY"), tag.getInt("LastZ"));
        } else {
            lastDeployedPos = null;
        }
        if (tag.contains("Loadout", Tag.TAG_COMPOUND)) {
            loadout.load(tag.getCompound("Loadout"));
        }
        unlockedModules.clear();
        unlockedModules.addAll(tag.getBoolean(KEY_PARTS_ARE_EARNED)
                ? MechModuleCatalog.defaultUnlockedModules()
                : MechModuleCatalog.modulesUnlockedBeforePartsWereEarned());
        for (MechSlot slot : MechSlot.values()) {
            unlockModule(loadout.getModule(slot));
        }
        if (tag.contains("UnlockedModules", Tag.TAG_LIST)) {
            ListTag list = tag.getList("UnlockedModules", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                String id = list.getString(i);
                if (!id.isEmpty()) {
                    unlockedModules.add(id);
                }
            }
        }
    }
}
