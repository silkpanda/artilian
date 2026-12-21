package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.bestiary.BestiaryData;
import com.silkpanda.artilian.chester.ChesterData;
import com.silkpanda.artilian.guide.FieldGuideData;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.mech.MechHangarData;
import com.silkpanda.artilian.pet.PetRosterData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ArtilianAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArtilianMod.MODID);

    /**
     * Per-player Chester storage. copyOnDeath is the kid-safe control: it is what carries the
     * items onto the respawned player. Do not remove it (see AGENTS.md).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ChesterData>> CHESTER =
            ATTACHMENT_TYPES.register("chester", () -> AttachmentType.serializable(ChesterData::new)
                    .copyOnDeath()
                    .build());

    /** Per-player auto-regenerating Mana pool, preserved across death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ManaData>> MANA =
            ATTACHMENT_TYPES.register("mana", () -> AttachmentType.serializable(ManaData::new)
                    .copyOnDeath()
                    .build());

    /** Per-player captured pet state, preserved across death to prevent pet loss or duplication. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PetRosterData>> PETS =
            ATTACHMENT_TYPES.register("pets", () -> AttachmentType.serializable(PetRosterData::new)
                    .copyOnDeath()
                    .build());

    /** Per-player Field Guide starter-grant flag, preserved across death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FieldGuideData>> FIELD_GUIDE =
            ATTACHMENT_TYPES.register("field_guide", () -> AttachmentType.serializable(FieldGuideData::new)
                    .copyOnDeath()
                    .build());

    /** Per-player Bestiary & Pet-Dex discovery progress, preserved across death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BestiaryData>> BESTIARY =
            ATTACHMENT_TYPES.register("bestiary", () -> AttachmentType.serializable(BestiaryData::new)
                    .copyOnDeath()
                    .build());

    /** Per-player Mech Hangar loadout & active entity reference, preserved across death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<MechHangarData>> MECH_HANGAR =
            ATTACHMENT_TYPES.register("mech_hangar", () -> AttachmentType.serializable(MechHangarData::new)
                    .copyOnDeath()
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }
}
