package com.silkpanda.artilian.bestiary;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Authoritative catalog of all 31 discoverable Artilian pets, mobs, dragons, and bosses.
 */
public final class BestiaryCatalog {
    public record Entry(
            ResourceLocation id,
            BestiaryCategory category,
            Supplier<? extends EntityType<?>> entityType,
            Supplier<Item> iconItem,
            PetElement primaryElement,
            Optional<PetElement> secondaryElement,
            boolean allTypes,
            boolean isPet,
            boolean hatchedDragonling
    ) {
        public String nameKey() {
            return "entity." + this.id.getNamespace() + "." + this.id.getPath();
        }

        public String habitatKey() {
            return "bestiary.artilian.habitat." + this.id.getPath();
        }

        public String tipKey() {
            return "bestiary.artilian.tip." + this.id.getPath();
        }
    }

    private static final List<Entry> ALL_ENTRIES;
    private static final Map<ResourceLocation, Entry> BY_ID;
    private static final Map<BestiaryCategory, List<Entry>> BY_CATEGORY;

    static {
        List<Entry> list = new ArrayList<>();

        // Pets (20)
        list.add(pet("crystal_fox", ArtilianEntities.CRYSTAL_FOX, ArtilianItems.CRYSTAL_FOX_SPAWN_EGG,
                PetElement.CRYSTAL, Optional.of(PetElement.NATURE), false, false));
        list.add(pet("shadow_wisp", ArtilianEntities.SHADOW_WISP, ArtilianItems.SHADOW_WISP_SPAWN_EGG,
                PetElement.SHADOW, Optional.empty(), false, false));
        list.add(pet("cinder_crag", ArtilianEntities.CINDER_CRAG, ArtilianItems.CINDER_CRAG_SPAWN_EGG,
                PetElement.FIRE, Optional.of(PetElement.EARTH), false, false));
        list.add(pet("zaphox", ArtilianEntities.ZAPHOX, ArtilianItems.ZAPHOX_SPAWN_EGG,
                PetElement.ELECTRIC, Optional.of(PetElement.AIR), false, false));
        list.add(pet("galecorn", ArtilianEntities.GALECORN, ArtilianItems.GALECORN_SPAWN_EGG,
                PetElement.AIR, Optional.of(PetElement.NATURE), false, false));
        list.add(pet("ember_drake", ArtilianEntities.EMBER_DRAKE, ArtilianItems.EMBER_DRAKE_SPAWN_EGG,
                PetElement.DRAGON, Optional.of(PetElement.FIRE), false, false));
        list.add(pet("peepkin", ArtilianEntities.PEEPKIN, ArtilianItems.PEEPKIN_SPAWN_EGG,
                PetElement.SHADOW, Optional.of(PetElement.STARLIGHT), false, false));
        list.add(pet("prismling", ArtilianEntities.PRISMLING, ArtilianItems.PRISMLING_SPAWN_EGG,
                PetElement.STARLIGHT, Optional.empty(), true, false));
        list.add(pet("flurrywing", ArtilianEntities.FLURRYWING, ArtilianItems.FLURRYWING_SPAWN_EGG,
                PetElement.ICE, Optional.of(PetElement.AIR), false, false));
        list.add(pet("sunbeam", ArtilianEntities.SUNBEAM, ArtilianItems.SUNBEAM_SPAWN_EGG,
                PetElement.SUNSTEEL, Optional.empty(), false, false));
        list.add(pet("frogduck", ArtilianEntities.FROGDUCK, ArtilianItems.FROGDUCK_SPAWN_EGG,
                PetElement.WATER, Optional.of(PetElement.NATURE), false, false));
        list.add(pet("zapkin", ArtilianEntities.ZAPKIN, ArtilianItems.ZAPKIN_SPAWN_EGG,
                PetElement.ELECTRIC, Optional.empty(), false, false));
        list.add(pet("fangwing", ArtilianEntities.FANGWING, ArtilianItems.FANGWING_SPAWN_EGG,
                PetElement.SHADOW, Optional.of(PetElement.AIR), false, false));
        list.add(pet("viner", ArtilianEntities.VINER, ArtilianItems.VINER_SPAWN_EGG,
                PetElement.NATURE, Optional.of(PetElement.WATER), false, false));
        list.add(pet("solarwing", ArtilianEntities.SOLARWING, ArtilianItems.SOLARWING_SPAWN_EGG,
                PetElement.SUNSTEEL, Optional.of(PetElement.AIR), false, false));
        list.add(pet("starlight_star_bright", ArtilianEntities.STARLIGHT_STAR_BRIGHT, ArtilianItems.STARLIGHT_STAR_BRIGHT_SPAWN_EGG,
                PetElement.STARLIGHT, Optional.of(PetElement.SHADOW), false, false));
        list.add(pet("blinky", ArtilianEntities.BLINKY, ArtilianItems.BLINKY_SPAWN_EGG,
                PetElement.STARLIGHT, Optional.of(PetElement.SHADOW), false, false));
        list.add(pet("canopy_dragonling", ArtilianEntities.CANOPY_DRAGONLING, ArtilianItems.CANOPY_DRAGONLING_SPAWN_EGG,
                PetElement.DRAGON, Optional.of(PetElement.NATURE), false, true));
        list.add(pet("amber_dragonling", ArtilianEntities.AMBER_DRAGONLING, ArtilianItems.AMBER_DRAGONLING_SPAWN_EGG,
                PetElement.DRAGON, Optional.of(PetElement.FIRE), false, true));
        list.add(pet("storm_dragonling", ArtilianEntities.STORM_DRAGONLING, ArtilianItems.STORM_DRAGONLING_SPAWN_EGG,
                PetElement.DRAGON, Optional.of(PetElement.ELECTRIC), false, true));
        list.add(pet("night_lion", ArtilianEntities.NIGHT_LION, ArtilianItems.NIGHT_LION_SPAWN_EGG,
                PetElement.SHADOW, Optional.of(PetElement.ELECTRIC), false, false));
        list.add(pet("night_weaver", ArtilianEntities.NIGHT_WEAVER, ArtilianItems.NIGHT_WEAVER_SPAWN_EGG,
                PetElement.SHADOW, Optional.of(PetElement.NATURE), false, false));

        // Mobs (6)
        list.add(entry("prism_sentinel", BestiaryCategory.MOBS, ArtilianEntities.PRISM_SENTINEL,
                ArtilianItems.PRISM_SENTINEL_SPAWN_EGG, PetElement.CRYSTAL, Optional.of(PetElement.EARTH)));
        list.add(entry("cinder_raider", BestiaryCategory.MOBS, ArtilianEntities.CINDER_RAIDER,
                ArtilianItems.CINDER_RAIDER_SPAWN_EGG, PetElement.FIRE, Optional.of(PetElement.EARTH)));
        list.add(entry("astral_stalker", BestiaryCategory.MOBS, ArtilianEntities.ASTRAL_STALKER,
                ArtilianItems.ASTRAL_STALKER_SPAWN_EGG, PetElement.STARLIGHT, Optional.of(PetElement.SHADOW)));
        list.add(entry("peeper", BestiaryCategory.MOBS, ArtilianEntities.PEEPER,
                ArtilianItems.PEEPER_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.AIR)));
        list.add(entry("oculus_slime", BestiaryCategory.MOBS, ArtilianEntities.OCULUS_SLIME,
                ArtilianItems.OCULUS_SLIME_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.CRYSTAL)));
        list.add(entry("lens_guardian", BestiaryCategory.MOBS, ArtilianEntities.LENS_GUARDIAN,
                ArtilianItems.LENS_GUARDIAN_SPAWN_EGG, PetElement.STARLIGHT, Optional.of(PetElement.SHADOW)));
        list.add(entry("thunderbolt", BestiaryCategory.MOBS, ArtilianEntities.THUNDERBOLT,
                ArtilianItems.THUNDERBOLT_SPAWN_EGG, PetElement.ELECTRIC, Optional.of(PetElement.AIR)));
        list.add(entry("screamer", BestiaryCategory.MOBS, ArtilianEntities.SCREAMER,
                ArtilianItems.SCREAMER_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.AIR)));
        list.add(entry("seraph", BestiaryCategory.MOBS, ArtilianEntities.SERAPH,
                ArtilianItems.SERAPH_SPAWN_EGG, PetElement.STARLIGHT, Optional.of(PetElement.SHADOW)));

        // Wild Dragons (3)
        list.add(entry("canopy_wyvern", BestiaryCategory.DRAGONS, ArtilianEntities.CANOPY_WYVERN,
                ArtilianItems.CANOPY_WYVERN_SPAWN_EGG, PetElement.DRAGON, Optional.of(PetElement.NATURE)));
        list.add(entry("amber_wyvern", BestiaryCategory.DRAGONS, ArtilianEntities.AMBER_WYVERN,
                ArtilianItems.AMBER_WYVERN_SPAWN_EGG, PetElement.DRAGON, Optional.of(PetElement.FIRE)));
        list.add(entry("storm_glidewing", BestiaryCategory.DRAGONS, ArtilianEntities.STORM_GLIDEWING,
                ArtilianItems.STORM_GLIDEWING_SPAWN_EGG, PetElement.DRAGON, Optional.of(PetElement.ELECTRIC)));

        // Bosses (4)
        list.add(entry("crystal_colossus", BestiaryCategory.BOSSES, ArtilianEntities.CRYSTAL_COLOSSUS,
                ArtilianItems.CRYSTAL_COLOSSUS_SPAWN_EGG, PetElement.CRYSTAL, Optional.of(PetElement.STARLIGHT)));
        list.add(entry("captain_brimstone", BestiaryCategory.BOSSES, ArtilianEntities.CAPTAIN_BRIMSTONE,
                ArtilianItems.CAPTAIN_BRIMSTONE_SPAWN_EGG, PetElement.FIRE, Optional.of(PetElement.SHADOW)));
        list.add(entry("great_all_seer", BestiaryCategory.BOSSES, ArtilianEntities.GREAT_ALL_SEER,
                ArtilianItems.GREAT_ALL_SEER_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.STARLIGHT)));
        list.add(entry("embercrown_sovereign", BestiaryCategory.BOSSES, ArtilianEntities.EMBERCROWN_SOVEREIGN,
                ArtilianItems.EMBERCROWN_SOVEREIGN_SPAWN_EGG, PetElement.DRAGON, Optional.of(PetElement.FIRE)));
        list.add(entry("spindle", BestiaryCategory.BOSSES, ArtilianEntities.SPINDLE,
                ArtilianItems.SPINDLE_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.STARLIGHT)));
        list.add(entry("blackout", BestiaryCategory.BOSSES, ArtilianEntities.BLACKOUT,
                ArtilianItems.BLACKOUT_SPAWN_EGG, PetElement.SHADOW, Optional.of(PetElement.ELECTRIC)));

        ALL_ENTRIES = Collections.unmodifiableList(list);

        Map<ResourceLocation, Entry> byId = new LinkedHashMap<>();
        Map<BestiaryCategory, List<Entry>> byCategory = new LinkedHashMap<>();
        for (BestiaryCategory category : BestiaryCategory.values()) {
            byCategory.put(category, new ArrayList<>());
        }
        for (Entry e : ALL_ENTRIES) {
            byId.put(e.id(), e);
            byCategory.get(e.category()).add(e);
        }
        BY_ID = Collections.unmodifiableMap(byId);
        byCategory.replaceAll((k, v) -> Collections.unmodifiableList(v));
        BY_CATEGORY = Collections.unmodifiableMap(byCategory);
    }

    private BestiaryCatalog() {}

    private static Entry pet(
            String path,
            Supplier<? extends EntityType<?>> entityType,
            Supplier<? extends Item> spawnEgg,
            PetElement primary,
            Optional<PetElement> secondary,
            boolean allTypes,
            boolean hatchedDragonling
    ) {
        return new Entry(
                ArtilianMod.id(path),
                BestiaryCategory.PETS,
                entityType,
                spawnEgg::get,
                primary,
                secondary,
                allTypes,
                true,
                hatchedDragonling);
    }

    private static Entry entry(
            String path,
            BestiaryCategory category,
            Supplier<? extends EntityType<?>> entityType,
            Supplier<? extends Item> spawnEgg,
            PetElement primary,
            Optional<PetElement> secondary
    ) {
        return new Entry(
                ArtilianMod.id(path),
                category,
                entityType,
                spawnEgg::get,
                primary,
                secondary,
                false,
                false,
                false);
    }

    public static List<Entry> all() {
        return ALL_ENTRIES;
    }

    public static List<Entry> byCategory(BestiaryCategory category) {
        return BY_CATEGORY.getOrDefault(category, List.of());
    }

    public static Optional<Entry> byId(ResourceLocation id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public static Optional<Entry> byEntityType(EntityType<?> entityType) {
        for (Entry entry : ALL_ENTRIES) {
            if (entry.entityType().get() == entityType) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    /** Elements that this creature's primary/secondary element hits super-effectively. */
    public static List<PetElement> strongAgainst(Entry entry) {
        if (entry.allTypes()) {
            return List.of();
        }
        Set<PetElement> combined = EnumSet.noneOf(PetElement.class);
        combined.addAll(entry.primaryElement().strongAgainst());
        entry.secondaryElement().ifPresent(sec -> combined.addAll(sec.strongAgainst()));
        return List.copyOf(combined);
    }

    /** Attacking elements that deal {@code > 1.0x} combined damage to this creature. */
    public static List<PetElement> weakAgainst(Entry entry) {
        if (entry.allTypes()) {
            return List.of();
        }
        List<PetElement> weaknesses = new ArrayList<>();
        for (PetElement attacker : PetElement.values()) {
            if (attacker.multiplierAgainst(entry.primaryElement(), entry.secondaryElement()) > PetElement.NEUTRAL) {
                weaknesses.add(attacker);
            }
        }
        return List.copyOf(weaknesses);
    }
}
