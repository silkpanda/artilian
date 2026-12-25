package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianSounds;
import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Generates {@code assets/artilian/sounds.json} for all custom soundscape events. */
public class ArtilianSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public ArtilianSoundDefinitionsProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, ArtilianMod.MODID, helper);
    }

    @Override
    public void registerSounds() {
        registerSingle(ArtilianSounds.SPELL_MANA_CRYSTAL_CHIME, "spell/mana_crystal_chime",
                "subtitle.artilian.spell.mana_crystal_chime");
        registerSingle(ArtilianSounds.SPELL_FROST_BLOSSOM, "spell/frost_blossom",
                "subtitle.artilian.spell.frost_blossom");
        registerSingle(ArtilianSounds.SPELL_BUBBLE_BOUNCE, "spell/bubble_bounce",
                "subtitle.artilian.spell.bubble_bounce");
        registerSingle(ArtilianSounds.SPELL_STARFALL_LANTERN, "spell/starfall_lantern",
                "subtitle.artilian.spell.starfall_lantern");
        registerSingle(ArtilianSounds.SPELL_STARLIGHT_VORTEX, "spell/starlight_vortex",
                "subtitle.artilian.spell.starlight_vortex");

        registerSingle(ArtilianSounds.PET_CAPTURE, "pet/pet_capture",
                "subtitle.artilian.pet.capture");
        registerSingle(ArtilianSounds.PET_EVOLVE, "pet/pet_evolve",
                "subtitle.artilian.pet.evolve");
        registerSingle(ArtilianSounds.PET_SPAR_BELL, "pet/pet_spar_bell",
                "subtitle.artilian.pet.spar_bell");

        registerSingle(ArtilianSounds.BOSS_TELEGRAPH_BELL, "boss/telegraph_bell",
                "subtitle.artilian.boss.telegraph_bell");
        registerSingle(ArtilianSounds.BOSS_IMPACT_BOOM, "boss/impact_boom",
                "subtitle.artilian.boss.impact_boom");

        registerSingle(ArtilianSounds.CHESTER_UPGRADE, "chester/chester_upgrade",
                "subtitle.artilian.chester.upgrade");
        registerSingle(ArtilianSounds.DECOR_TROPHY_CHIME, "decor/trophy_chime",
                "subtitle.artilian.decor.trophy_chime");

        registerSingle(ArtilianSounds.MECH_STEP, "mech/step",
                "subtitle.artilian.mech.step");
        registerSingle(ArtilianSounds.MECH_STOMP, "mech/stomp",
                "subtitle.artilian.mech.stomp");
        registerSingle(ArtilianSounds.MECH_JET_IGNITE, "mech/jet_ignite",
                "subtitle.artilian.mech.jet_ignite");
        registerSingle(ArtilianSounds.MECH_JET_HOVER, "mech/jet_hover",
                "subtitle.artilian.mech.jet_hover");
        registerSingle(ArtilianSounds.MECH_LATCH, "mech/latch",
                "subtitle.artilian.mech.latch");
        registerSingle(ArtilianSounds.MECH_POWER_DOWN, "mech/power_down",
                "subtitle.artilian.mech.power_down");

        registerSingle(ArtilianSounds.STORM_RAIN, "storm/rain",
                "subtitle.artilian.storm.rain");
        registerSingle(ArtilianSounds.STORM_RED_RAIN, "storm/red_rain",
                "subtitle.artilian.storm.red_rain");
        registerSingle(ArtilianSounds.STORM_THUNDER, "storm/thunder",
                "subtitle.artilian.storm.thunder");
        registerSingle(ArtilianSounds.STORM_CREAK, "storm/creak",
                "subtitle.artilian.storm.creak");
        registerSingle(ArtilianSounds.STORM_WHISPER, "storm/whisper",
                "subtitle.artilian.storm.whisper");
    }

    private void registerSingle(
            DeferredHolder<SoundEvent, SoundEvent> holder,
            String soundPath,
            String subtitleKey) {
        this.add(holder, SoundDefinition.definition()
                .subtitle(subtitleKey)
                .with(sound(ArtilianMod.id(soundPath))));
    }
}
