package com.silkpanda.artilian.guide;

import com.silkpanda.artilian.registry.ArtilianAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Per-player Field Guide state, persisted across saves and respawns so the starter guidebook
 * is granted once on first login and never duplicated on later logins.
 */
public class FieldGuideData implements INBTSerializable<CompoundTag> {
    private static final String KEY_STARTER_GUIDE_GRANTED = "StarterGuideGranted";

    private boolean starterGuideGranted;

    public static FieldGuideData get(Player player) {
        return player.getData(ArtilianAttachments.FIELD_GUIDE);
    }

    public boolean isStarterGuideGranted() {
        return this.starterGuideGranted;
    }

    public void setStarterGuideGranted(boolean starterGuideGranted) {
        this.starterGuideGranted = starterGuideGranted;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(KEY_STARTER_GUIDE_GRANTED, this.starterGuideGranted);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.starterGuideGranted = tag.getBoolean(KEY_STARTER_GUIDE_GRANTED);
    }
}
