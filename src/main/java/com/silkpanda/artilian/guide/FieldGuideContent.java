package com.silkpanda.artilian.guide;

import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

/**
 * Server- and client-safe data model for the Artilian Field Guide (8 chapters, 29 illustrated pages
 * covering Phases 1-10). Uses {@link Supplier} for item references so static initialization never
 * touches {@code DeferredItem.get()} before registries bind.
 */
public final class FieldGuideContent {
    private FieldGuideContent() {}

    public record GuidePage(
            String id,
            String titleKey,
            String summaryKey,
            List<String> bulletKeys,
            String tipKey,
            List<Supplier<Item>> showcaseItems) {}

    public record GuideChapter(
            String id,
            String titleKey,
            int accentColor,
            Supplier<Item> iconItem,
            List<GuidePage> pages) {}

    private static final List<GuideChapter> CHAPTERS = List.of(
            new GuideChapter(
                    "welcome",
                    "guide.artilian.chapter.welcome",
                    0xFFFF9F38,
                    ArtilianItems.CHESTER_WHISTLE::get,
                    List.of(
                            page("meet_chester", List.of(
                                    ArtilianItems.CHESTER_WHISTLE::get,
                                    ArtilianItems.CHESTER_SPAWN_EGG::get)),
                            page("kid_safe_rules", List.of(
                                    ArtilianItems.PARTY_TNT_ITEM::get,
                                    ArtilianItems.CAPTURE_CRYSTAL::get,
                                    ArtilianItems.PET_WHISTLE::get)),
                            page("chester_upgrades", List.of(
                                    ArtilianItems.CHESTER_POUCH_UPGRADE::get,
                                    ArtilianItems.CHESTER_MAGNET_CHARM::get,
                                    ArtilianItems.CHESTER_CROWN::get,
                                    ArtilianItems.CHESTER_STARLIGHT_PAINT::get)),
                            page("coop_base_decor", List.of(
                                    ArtilianItems.TROPHY_PEDESTAL_ITEM::get,
                                    ArtilianItems.PET_BED_ITEM::get,
                                    ArtilianItems.DISPLAY_RACK_ITEM::get,
                                    ArtilianItems.CRYSTAL_LANTERN_ITEM::get))
                    )),
            new GuideChapter(
                    "gear",
                    "guide.artilian.chapter.gear",
                    0xFF38D9C0,
                    ArtilianItems.SUNSTEEL_SWORD::get,
                    List.of(
                            page("ores_and_tiers", List.of(
                                    ArtilianItems.SUNSTEEL_ORE_ITEM::get,
                                    ArtilianItems.SUNSTEEL_INGOT::get,
                                    ArtilianItems.STARLIGHT_CRYSTAL_ORE_ITEM::get,
                                    ArtilianItems.STARLIGHT_CRYSTAL::get)),
                            page("weapon_tool_skills", List.of(
                                    ArtilianItems.SUNSTEEL_SWORD::get,
                                    ArtilianItems.STARLIGHT_PICKAXE::get,
                                    ArtilianItems.PRISMATIC_AXE::get,
                                    ArtilianItems.DRAGONSCALE_SHOVEL::get)),
                            page("armor_set_bonuses", List.of(
                                    ArtilianItems.SUNSTEEL_CHESTPLATE::get,
                                    ArtilianItems.STARLIGHT_CHESTPLATE::get,
                                    ArtilianItems.PRISMATIC_CHESTPLATE::get,
                                    ArtilianItems.TWIN_STAR_CHESTPLATE::get)),
                            page("mech_assembly_piloting", List.of(
                                    ArtilianItems.MECH_BAY_ITEM::get,
                                    ArtilianItems.MECH_RECALL_BEACON::get,
                                    ArtilianItems.SUNSTEEL_BLOCK_ITEM::get,
                                    ArtilianItems.STARLIGHT_CRYSTAL::get)),
                            page("mech_tiers_copilot", List.of(
                                    ArtilianItems.STARLIGHT_MECH_UPGRADE::get,
                                    ArtilianItems.PRISMATIC_MECH_UPGRADE::get,
                                    ArtilianItems.DRAGONSCALE_MECH_UPGRADE::get,
                                    ArtilianItems.TWIN_STAR_MECH_UPGRADE::get))
                    )),
            new GuideChapter(
                    "magic",
                    "guide.artilian.chapter.magic",
                    0xFF9C5CFF,
                    ArtilianItems.SPARK_WAND::get,
                    List.of(
                            page("mana_and_wands", List.of(
                                    ArtilianItems.SPARK_WAND::get,
                                    ArtilianItems.HEART_BLOOM_STAFF::get,
                                    ArtilianItems.ZEPHYR_DASH_WAND::get,
                                    ArtilianItems.PRISM_NOVA_STAFF::get)),
                            page("magic_expansion", List.of(
                                    ArtilianItems.MANA_CRYSTAL::get,
                                    ArtilianItems.FROST_BLOSSOM_STAFF::get,
                                    ArtilianItems.BUBBLE_BOUNCE_WAND::get,
                                    ArtilianItems.STARLIGHT_VORTEX_STAFF::get)),
                            page("safe_tnts", List.of(
                                    ArtilianItems.PARTY_TNT_ITEM::get,
                                    ArtilianItems.BOUNCE_TNT_ITEM::get,
                                    ArtilianItems.FROST_NOVA_TNT_ITEM::get,
                                    ArtilianItems.CLUSTER_QUARRY_TNT_ITEM::get))
                    )),
            new GuideChapter(
                    "biomes",
                    "guide.artilian.chapter.biomes",
                    0xFF4CD964,
                    ArtilianItems.CRYSTAL_BLOOM_ITEM::get,
                    List.of(
                            page("overworld_biomes", List.of(
                                    ArtilianItems.CRYSTAL_BLOOM_ITEM::get,
                                    ArtilianItems.STARLIGHT_BLOSSOM_ITEM::get,
                                    ArtilianItems.STARLIGHT_TURF_ITEM::get)),
                            page("shrines_and_ruins", List.of(
                                    ArtilianItems.STARLIGHT_SLATE_ITEM::get,
                                    ArtilianItems.PRISM_CORE::get,
                                    ArtilianItems.BRIMSTONE_COMPASS::get))
                    )),
            new GuideChapter(
                    "pets",
                    "guide.artilian.chapter.pets",
                    0xFF47B8FF,
                    ArtilianItems.CAPTURE_CRYSTAL::get,
                    List.of(
                            page("capture_and_treats", List.of(
                                    ArtilianItems.BIOME_TREAT::get,
                                    ArtilianItems.CAPTURE_CRYSTAL::get,
                                    ArtilianItems.SUNBEAM_SPAWN_EGG::get)),
                            page("pet_whistle_stances", List.of(
                                    ArtilianItems.PET_WHISTLE::get,
                                    ArtilianItems.CAPTURE_CRYSTAL::get)),
                            page("pet_synergies", List.of(
                                    ArtilianItems.PRISMLING_SPAWN_EGG::get,
                                    ArtilianItems.EMBER_DRAKE_SPAWN_EGG::get,
                                    ArtilianItems.FLURRYWING_SPAWN_EGG::get,
                                    ArtilianItems.ZAPKIN_SPAWN_EGG::get)),
                            page("pet_leveling_evolution", List.of(
                                    ArtilianItems.BIOME_TREAT::get,
                                    ArtilianItems.EVOLUTION_SHARD::get,
                                    ArtilianItems.EVOLUTION_STONE::get)),
                            page("pet_battle_arena", List.of(
                                    ArtilianItems.PET_BATTLE_ARENA_ITEM::get,
                                    ArtilianItems.CAPTURE_CRYSTAL::get,
                                    ArtilianItems.PET_WHISTLE::get))
                    )),
            new GuideChapter(
                    "bosses",
                    "guide.artilian.chapter.bosses",
                    0xFFFF4D5A,
                    ArtilianItems.COLOSSUS_HEART::get,
                    List.of(
                            page("crystal_colossus", List.of(
                                    ArtilianItems.COLOSSUS_HEART::get,
                                    ArtilianItems.PRISM_CORE::get,
                                    ArtilianItems.PRISMATIC_SWORD::get)),
                            page("captain_brimstone", List.of(
                                    ArtilianItems.BRIMSTONE_COMPASS::get,
                                    ArtilianItems.BRIMSTONE_DOUBLOON::get,
                                    ArtilianItems.BRIMSTONE_METEOR_STAFF::get))
                    )),
            new GuideChapter(
                    "eye_realm",
                    "guide.artilian.chapter.eye_realm",
                    0xFFD946EF,
                    ArtilianItems.GAZING_EYE::get,
                    List.of(
                            page("eye_portal_blinky", List.of(
                                    ArtilianItems.GAZING_EYE::get,
                                    ArtilianItems.OCULAR_LOG_ITEM::get,
                                    ArtilianItems.BLINKY_SPAWN_EGG::get)),
                            page("watcherglass", List.of(
                                    ArtilianItems.WATCHERGLASS_ORE_ITEM::get,
                                    ArtilianItems.WATCHERGLASS::get,
                                    ArtilianItems.WATCHERGLASS_SWORD::get,
                                    ArtilianItems.WATCHERGLASS_HELMET::get)),
                            page("great_all_seer", List.of(
                                    ArtilianItems.OCULAR_KEY::get,
                                    ArtilianItems.ALL_SEERS_LENS::get,
                                    ArtilianItems.TWIN_STAR_STAFF::get))
                    )),
            new GuideChapter(
                    "dragon_jungle",
                    "guide.artilian.chapter.dragon_jungle",
                    0xFF22C55E,
                    ArtilianItems.DRAGON_SCALE::get,
                    List.of(
                            page("dragon_portal_hatchlings", List.of(
                                    ArtilianItems.DRAGON_SCALE::get,
                                    ArtilianItems.CANOPY_DRAGONLING_SPAWN_EGG::get,
                                    ArtilianItems.AMBER_DRAGONLING_SPAWN_EGG::get,
                                    ArtilianItems.STORM_DRAGONLING_SPAWN_EGG::get)),
                            page("embercrown_twin_star", List.of(
                                    ArtilianItems.PRIMAL_DRAGON_CREST::get,
                                    ArtilianItems.SOVEREIGNS_EMBER_HEART::get,
                                    ArtilianItems.TWIN_STAR_CORE::get,
                                    ArtilianItems.TWIN_STAR_BLADE::get)),
                            page("third_realm_portal", List.of(
                                    ArtilianItems.GAZE_STONE_ITEM::get,
                                    ArtilianItems.PRIMAL_BASALT_ITEM::get,
                                    ArtilianItems.TWIN_STAR_CORE::get)),
                            page("dark_sky", List.of(
                                    ArtilianItems.STORM_LANTERN_ITEM::get,
                                    ArtilianItems.CHARGED_THUNDERSTONE_ITEM::get,
                                    ArtilianItems.GRAVESTONE_ITEM::get,
                                    ArtilianItems.BONE_BLOOM_ITEM::get)),
                            page("rideable_dragon_mounts", List.of(
                                    ArtilianItems.DRAGON_SADDLE::get,
                                    ArtilianItems.CANOPY_DRAGONLING_SPAWN_EGG::get,
                                    ArtilianItems.AMBER_DRAGONLING_SPAWN_EGG::get,
                                    ArtilianItems.STORM_DRAGONLING_SPAWN_EGG::get))
                    ))
    );

    public static List<GuideChapter> getChapters() {
        return CHAPTERS;
    }

    private static GuidePage page(String id, List<Supplier<Item>> showcaseItems) {
        String prefix = "guide.artilian.page." + id;
        return new GuidePage(
                id,
                prefix + ".title",
                prefix + ".summary",
                List.of(prefix + ".b1", prefix + ".b2", prefix + ".b3"),
                prefix + ".tip",
                showcaseItems);
    }
}
