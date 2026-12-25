package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Custom soundscape events for Adventures in Artilian (Phase 9 Stage 4, mechs Phase 10 Stage 5). */
public final class ArtilianSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, ArtilianMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_MANA_CRYSTAL_CHIME =
            register("spell.mana_crystal_chime");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_FROST_BLOSSOM =
            register("spell.frost_blossom");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_BUBBLE_BOUNCE =
            register("spell.bubble_bounce");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_STARFALL_LANTERN =
            register("spell.starfall_lantern");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPELL_STARLIGHT_VORTEX =
            register("spell.starlight_vortex");

    public static final DeferredHolder<SoundEvent, SoundEvent> PET_CAPTURE =
            register("pet.capture");
    public static final DeferredHolder<SoundEvent, SoundEvent> PET_EVOLVE =
            register("pet.evolve");
    public static final DeferredHolder<SoundEvent, SoundEvent> PET_SPAR_BELL =
            register("pet.spar_bell");

    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_TELEGRAPH_BELL =
            register("boss.telegraph_bell");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_IMPACT_BOOM =
            register("boss.impact_boom");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHESTER_UPGRADE =
            register("chester.upgrade");
    public static final DeferredHolder<SoundEvent, SoundEvent> DECOR_TROPHY_CHIME =
            register("decor.trophy_chime");

    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_STEP =
            register("mech.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_STOMP =
            register("mech.stomp");
    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_JET_IGNITE =
            register("mech.jet_ignite");
    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_JET_HOVER =
            register("mech.jet_hover");
    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_LATCH =
            register("mech.latch");
    public static final DeferredHolder<SoundEvent, SoundEvent> MECH_POWER_DOWN =
            register("mech.power_down");

    public static final DeferredHolder<SoundEvent, SoundEvent> STORM_RAIN =
            register("storm.rain");
    public static final DeferredHolder<SoundEvent, SoundEvent> STORM_RED_RAIN =
            register("storm.red_rain");
    public static final DeferredHolder<SoundEvent, SoundEvent> STORM_THUNDER =
            register("storm.thunder");
    public static final DeferredHolder<SoundEvent, SoundEvent> STORM_CREAK =
            register("storm.creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> STORM_WHISPER =
            register("storm.whisper");

    private ArtilianSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ArtilianMod.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
