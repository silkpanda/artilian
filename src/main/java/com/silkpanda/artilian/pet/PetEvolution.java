package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Core pet evolution rules, flagship species specs, and idempotent evolved stat modifiers
 * for Phase 8 Stage 2.
 */
public final class PetEvolution {
    public static final int MIN_EVOLUTION_LEVEL = 10;
    public static final int MIN_EVOLUTION_FRIENDSHIP = 50;

    public static final double EVOLVED_HEALTH_BONUS = 8.0;
    public static final double EVOLVED_ATTACK_BONUS = 2.5;
    public static final double EVOLVED_SPEED_BONUS = 0.08;
    public static final float EVOLVED_DAMAGE_MULTIPLIER = 1.20F;
    public static final int EVOLVED_SIGNATURE_COOLDOWN_REDUCTION = 10;
    public static final int MIN_EVOLVED_SIGNATURE_COOLDOWN = 30;

    public static final ResourceLocation EVOLVED_HEALTH_MODIFIER_ID = ArtilianMod.id("pet_evolved_health");
    public static final ResourceLocation EVOLVED_ATTACK_MODIFIER_ID = ArtilianMod.id("pet_evolved_attack");
    public static final ResourceLocation EVOLVED_SPEED_MODIFIER_ID = ArtilianMod.id("pet_evolved_speed");

    public record Spec(
            ResourceLocation entityTypeId,
            String evolvedNameKey,
            ResourceLocation evolvedGeo,
            ResourceLocation evolvedTexture,
            ResourceLocation evolvedAnimation
    ) {}

    private static final Map<ResourceLocation, Spec> FLAGSHIP_SPECS = Map.ofEntries(
            Map.entry(ArtilianMod.id("crystal_fox"), new Spec(
                    ArtilianMod.id("crystal_fox"),
                    "entity.artilian.crystal_fox.evolved",
                    ArtilianMod.id("geo/entity/crystal_fox_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/crystal_fox_evolved.png"),
                    ArtilianMod.id("animations/entity/crystal_fox_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("ember_drake"), new Spec(
                    ArtilianMod.id("ember_drake"),
                    "entity.artilian.ember_drake.evolved",
                    ArtilianMod.id("geo/entity/ember_drake_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/ember_drake_evolved.png"),
                    ArtilianMod.id("animations/entity/ember_drake_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("galecorn"), new Spec(
                    ArtilianMod.id("galecorn"),
                    "entity.artilian.galecorn.evolved",
                    ArtilianMod.id("geo/entity/galecorn_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/galecorn_evolved.png"),
                    ArtilianMod.id("animations/entity/galecorn_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("cinder_crag"), new Spec(
                    ArtilianMod.id("cinder_crag"),
                    "entity.artilian.cinder_crag.evolved",
                    ArtilianMod.id("geo/entity/cinder_crag_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/cinder_crag_evolved.png"),
                    ArtilianMod.id("animations/entity/cinder_crag_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("zaphox"), new Spec(
                    ArtilianMod.id("zaphox"),
                    "entity.artilian.zaphox.evolved",
                    ArtilianMod.id("geo/entity/zaphox_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/zaphox_evolved.png"),
                    ArtilianMod.id("animations/entity/zaphox_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("peepkin"), new Spec(
                    ArtilianMod.id("peepkin"),
                    "entity.artilian.peepkin.evolved",
                    ArtilianMod.id("geo/entity/peepkin_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/peepkin_evolved.png"),
                    ArtilianMod.id("animations/entity/peepkin_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("sunbeam"), new Spec(
                    ArtilianMod.id("sunbeam"),
                    "entity.artilian.sunbeam.evolved",
                    ArtilianMod.id("geo/entity/sunbeam_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/sunbeam_evolved.png"),
                    ArtilianMod.id("animations/entity/sunbeam_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("blinky"), new Spec(
                    ArtilianMod.id("blinky"),
                    "entity.artilian.blinky.evolved",
                    ArtilianMod.id("geo/entity/blinky_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/blinky_evolved.png"),
                    ArtilianMod.id("animations/entity/blinky_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("viner"), new Spec(
                    ArtilianMod.id("viner"),
                    "entity.artilian.viner.evolved",
                    ArtilianMod.id("geo/entity/viner_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/viner_evolved.png"),
                    ArtilianMod.id("animations/entity/viner_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("prismling"), new Spec(
                    ArtilianMod.id("prismling"),
                    "entity.artilian.prismling.evolved",
                    ArtilianMod.id("geo/entity/prismling_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/prismling_evolved.png"),
                    ArtilianMod.id("animations/entity/prismling_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("flurrywing"), new Spec(
                    ArtilianMod.id("flurrywing"),
                    "entity.artilian.flurrywing.evolved",
                    ArtilianMod.id("geo/entity/flurrywing_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/flurrywing_evolved.png"),
                    ArtilianMod.id("animations/entity/flurrywing_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("frogduck"), new Spec(
                    ArtilianMod.id("frogduck"),
                    "entity.artilian.frogduck.evolved",
                    ArtilianMod.id("geo/entity/frogduck_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/frogduck_evolved.png"),
                    ArtilianMod.id("animations/entity/frogduck_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("zapkin"), new Spec(
                    ArtilianMod.id("zapkin"),
                    "entity.artilian.zapkin.evolved",
                    ArtilianMod.id("geo/entity/zapkin_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/zapkin_evolved.png"),
                    ArtilianMod.id("animations/entity/zapkin_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("shadow_wisp"), new Spec(
                    ArtilianMod.id("shadow_wisp"),
                    "entity.artilian.shadow_wisp.evolved",
                    ArtilianMod.id("geo/entity/shadow_wisp_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/shadow_wisp_evolved.png"),
                    ArtilianMod.id("animations/entity/shadow_wisp_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("fangwing"), new Spec(
                    ArtilianMod.id("fangwing"),
                    "entity.artilian.fangwing.evolved",
                    ArtilianMod.id("geo/entity/fangwing_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/fangwing_evolved.png"),
                    ArtilianMod.id("animations/entity/fangwing_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("night_lion"), new Spec(
                    ArtilianMod.id("night_lion"),
                    "entity.artilian.night_lion.evolved",
                    ArtilianMod.id("geo/entity/night_lion_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/night_lion_evolved.png"),
                    ArtilianMod.id("animations/entity/night_lion_evolved.animation.json"))),
            Map.entry(ArtilianMod.id("night_weaver"), new Spec(
                    ArtilianMod.id("night_weaver"),
                    "entity.artilian.night_weaver.evolved",
                    ArtilianMod.id("geo/entity/night_weaver_evolved.geo.json"),
                    ArtilianMod.id("textures/entity/night_weaver_evolved.png"),
                    ArtilianMod.id("animations/entity/night_weaver_evolved.animation.json")))
    );

    /** How many of its realm material a pet needs, on top of one Evolution Stone. */
    public static final int REALM_MATERIAL_COUNT = 2;

    private static final Set<ResourceLocation> WATCHERGLASS_PETS = Set.of(
            ArtilianMod.id("blinky"), ArtilianMod.id("shadow_wisp"), ArtilianMod.id("fangwing"));
    private static final Set<ResourceLocation> DRAGON_SCALE_PETS = Set.of(
            ArtilianMod.id("ember_drake"), ArtilianMod.id("cinder_crag"));

    private PetEvolution() {}

    /** The realm material this pet needs to evolve, or null when an Evolution Stone alone is enough. */
    @Nullable
    public static Item realmMaterialFor(ResourceLocation entityTypeId) {
        if (WATCHERGLASS_PETS.contains(entityTypeId)) {
            return ArtilianItems.WATCHERGLASS.get();
        }
        return DRAGON_SCALE_PETS.contains(entityTypeId) ? ArtilianItems.DRAGON_SCALE.get() : null;
    }

    /** Control hook for pet evolution (toggled in red-proof #1). */
    public static boolean isEvolutionEnabled() {
        return true;
    }

    public static Optional<Spec> specFor(EntityType<?> type) {
        return specFor(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    public static Optional<Spec> specFor(ResourceLocation entityTypeId) {
        return Optional.ofNullable(FLAGSHIP_SPECS.get(entityTypeId));
    }

    public static boolean canSpeciesEvolve(EntityType<?> type) {
        return canSpeciesEvolve(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    public static boolean canSpeciesEvolve(ResourceLocation entityTypeId) {
        return FLAGSHIP_SPECS.containsKey(entityTypeId);
    }

    public static boolean meetsRequirements(ArtilianPetEntity pet) {
        return pet.getPetLevel() >= MIN_EVOLUTION_LEVEL && pet.getFriendship() >= MIN_EVOLUTION_FRIENDSHIP;
    }

    public static Component evolvedSpeciesName(ResourceLocation entityTypeId) {
        Spec spec = FLAGSHIP_SPECS.get(entityTypeId);
        if (spec != null) {
            return Component.translatable(spec.evolvedNameKey());
        }
        return BuiltInRegistries.ENTITY_TYPE.get(entityTypeId).getDescription();
    }

    public static void applyEvolutionModifiers(ArtilianPetEntity pet) {
        if (!isEvolutionEnabled() || !pet.isEvolved() || !canSpeciesEvolve(pet.getType())) {
            removeModifier(pet, Attributes.MAX_HEALTH, EVOLVED_HEALTH_MODIFIER_ID);
            removeModifier(pet, Attributes.ATTACK_DAMAGE, EVOLVED_ATTACK_MODIFIER_ID);
            removeModifier(pet, Attributes.MOVEMENT_SPEED, EVOLVED_SPEED_MODIFIER_ID);
            if (pet.getHealth() > pet.getMaxHealth()) {
                pet.setHealth(pet.getMaxHealth());
            }
            return;
        }

        setModifier(pet, Attributes.MAX_HEALTH, EVOLVED_HEALTH_MODIFIER_ID,
                EVOLVED_HEALTH_BONUS, AttributeModifier.Operation.ADD_VALUE);
        setModifier(pet, Attributes.ATTACK_DAMAGE, EVOLVED_ATTACK_MODIFIER_ID,
                EVOLVED_ATTACK_BONUS, AttributeModifier.Operation.ADD_VALUE);
        setModifier(pet, Attributes.MOVEMENT_SPEED, EVOLVED_SPEED_MODIFIER_ID,
                EVOLVED_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void removeModifier(ArtilianPetEntity pet, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = pet.getAttribute(attribute);
        if (instance != null && instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    private static void setModifier(
            ArtilianPetEntity pet,
            Holder<Attribute> attribute,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation operation) {
        AttributeInstance instance = pet.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
        if (amount > 0.0) {
            instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
