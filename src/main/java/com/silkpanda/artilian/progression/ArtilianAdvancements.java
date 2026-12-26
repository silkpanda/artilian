package com.silkpanda.artilian.progression;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Authoritative catalog of all 25 Artilian progression milestones (advancements) spanning Phases 1-11
 * and Pet Progression. Server- and client-safe: uses {@link Supplier} for item icons so static init
 * never touches {@code DeferredItem.get()} before registries bind.
 */
public final class ArtilianAdvancements {
    private ArtilianAdvancements() {}

    public static final ResourceLocation ROOT = ArtilianMod.id("root");
    public static final ResourceLocation SUNSTEEL_FORGER = ArtilianMod.id("sunsteel_forger");
    public static final ResourceLocation STARLIGHT_SEEKER = ArtilianMod.id("starlight_seeker");
    public static final ResourceLocation FIRST_WAND = ArtilianMod.id("first_wand");
    public static final ResourceLocation ARMOR_SET_HERO = ArtilianMod.id("armor_set_hero");
    public static final ResourceLocation ARTILIAN_EXPLORER = ArtilianMod.id("artilian_explorer");
    public static final ResourceLocation FIRST_PET = ArtilianMod.id("first_pet");
    public static final ResourceLocation PET_COMMANDER = ArtilianMod.id("pet_commander");
    public static final ResourceLocation SOULBOUND_BUDDY = ArtilianMod.id("soulbound_buddy");
    public static final ResourceLocation COLOSSUS_VANQUISHER = ArtilianMod.id("colossus_vanquisher");
    public static final ResourceLocation BRIMSTONE_BREAKER = ArtilianMod.id("brimstone_breaker");
    public static final ResourceLocation PRISMATIC_CHAMPION = ArtilianMod.id("prismatic_champion");
    public static final ResourceLocation EYE_REALM_TRAVELER = ArtilianMod.id("eye_realm_traveler");
    public static final ResourceLocation BLINKY_FRIEND = ArtilianMod.id("blinky_friend");
    public static final ResourceLocation WATCHERGLASS_SMITH = ArtilianMod.id("watcherglass_smith");
    public static final ResourceLocation ALL_SEER_DEFEATED = ArtilianMod.id("all_seer_defeated");
    public static final ResourceLocation DRAGON_JUNGLE_TRAVELER = ArtilianMod.id("dragon_jungle_traveler");
    public static final ResourceLocation DRAGON_HATCHER = ArtilianMod.id("dragon_hatcher");
    public static final ResourceLocation DRAGONSCALE_SMITH = ArtilianMod.id("dragonscale_smith");
    public static final ResourceLocation SOVEREIGN_SLAYER = ArtilianMod.id("sovereign_slayer");
    public static final ResourceLocation TWIN_STAR_LEGEND = ArtilianMod.id("twin_star_legend");
    public static final ResourceLocation MECH_ENGINEER = ArtilianMod.id("mech_engineer");
    public static final ResourceLocation COPILOT_BUDDIES = ArtilianMod.id("copilot_buddies");
    public static final ResourceLocation TWIN_STAR_TITAN = ArtilianMod.id("twin_star_titan");
    public static final ResourceLocation THIRD_REALM_TRAVELER = ArtilianMod.id("third_realm_traveler");

    public enum Category {
        STARTER("progression.artilian.category.starter", 0xFFFF9F38),
        PETS("progression.artilian.category.pets", 0xFF47B8FF),
        BOSSES("progression.artilian.category.bosses", 0xFFFF4D5A),
        EYE_REALM("progression.artilian.category.eye_realm", 0xFFD946EF),
        DRAGON_JUNGLE("progression.artilian.category.dragon_jungle", 0xFF22C55E),
        ENDGAME("progression.artilian.category.endgame", 0xFF38D9C0);

        private final String langKey;
        private final int accentColor;

        Category(String langKey, int accentColor) {
            this.langKey = langKey;
            this.accentColor = accentColor;
        }

        public String langKey() {
            return this.langKey;
        }

        public int accentColor() {
            return this.accentColor;
        }
    }

    public record Milestone(
            ResourceLocation id,
            Category category,
            Supplier<Item> iconItem,
            String titleKey,
            String descKey,
            String hintKey) {}

    private static final List<Milestone> MILESTONES = List.of(
            milestone(ROOT, Category.STARTER, ArtilianItems.FIELD_GUIDE::get),
            milestone(SUNSTEEL_FORGER, Category.STARTER, ArtilianItems.SUNSTEEL_INGOT::get),
            milestone(STARLIGHT_SEEKER, Category.STARTER, ArtilianItems.STARLIGHT_CRYSTAL::get),
            milestone(FIRST_WAND, Category.STARTER, ArtilianItems.SPARK_WAND::get),
            milestone(ARMOR_SET_HERO, Category.STARTER, ArtilianItems.STARLIGHT_CHESTPLATE::get),
            milestone(ARTILIAN_EXPLORER, Category.STARTER, ArtilianItems.CRYSTAL_BLOOM_ITEM::get),
            milestone(FIRST_PET, Category.PETS, ArtilianItems.CAPTURE_CRYSTAL::get),
            milestone(PET_COMMANDER, Category.PETS, ArtilianItems.PET_WHISTLE::get),
            milestone(SOULBOUND_BUDDY, Category.PETS, ArtilianItems.BIOME_TREAT::get),
            milestone(COLOSSUS_VANQUISHER, Category.BOSSES, ArtilianItems.PRISM_CORE::get),
            milestone(BRIMSTONE_BREAKER, Category.BOSSES, ArtilianItems.BRIMSTONE_DOUBLOON::get),
            milestone(PRISMATIC_CHAMPION, Category.BOSSES, ArtilianItems.PRISMATIC_SWORD::get),
            milestone(EYE_REALM_TRAVELER, Category.EYE_REALM, ArtilianItems.GAZING_EYE::get),
            milestone(BLINKY_FRIEND, Category.EYE_REALM, ArtilianItems.BLINKY_SPAWN_EGG::get),
            milestone(WATCHERGLASS_SMITH, Category.EYE_REALM, ArtilianItems.WATCHERGLASS_SWORD::get),
            milestone(ALL_SEER_DEFEATED, Category.EYE_REALM, ArtilianItems.ALL_SEERS_LENS::get),
            milestone(DRAGON_JUNGLE_TRAVELER, Category.DRAGON_JUNGLE, ArtilianItems.DRAGON_SCALE::get),
            milestone(DRAGON_HATCHER, Category.DRAGON_JUNGLE, ArtilianItems.CANOPY_WYVERN_EGG_ITEM::get),
            milestone(DRAGONSCALE_SMITH, Category.DRAGON_JUNGLE, ArtilianItems.DRAGONSCALE_SWORD::get),
            milestone(SOVEREIGN_SLAYER, Category.DRAGON_JUNGLE, ArtilianItems.SOVEREIGNS_EMBER_HEART::get),
            milestone(TWIN_STAR_LEGEND, Category.ENDGAME, ArtilianItems.TWIN_STAR_CORE::get),
            milestone(MECH_ENGINEER, Category.STARTER, ArtilianItems.MECH_BAY_ITEM::get),
            milestone(COPILOT_BUDDIES, Category.PETS, ArtilianItems.PET_WHISTLE::get),
            milestone(TWIN_STAR_TITAN, Category.ENDGAME, ArtilianItems.TWIN_STAR_MECH_UPGRADE::get),
            milestone(THIRD_REALM_TRAVELER, Category.ENDGAME, ArtilianItems.GAZE_STONE_ITEM::get)
    );

    public static List<Milestone> all() {
        return MILESTONES;
    }

    public static Optional<Milestone> byId(ResourceLocation id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Milestone milestone : MILESTONES) {
            if (milestone.id().equals(id)) {
                return Optional.of(milestone);
            }
        }
        return Optional.empty();
    }

    private static Milestone milestone(ResourceLocation id, Category category, Supplier<Item> iconItem) {
        String path = id.getPath();
        return new Milestone(
                id,
                category,
                iconItem,
                "advancement.artilian." + path + ".title",
                "advancement.artilian." + path + ".description",
                "progression.artilian.hint." + path);
    }
}
