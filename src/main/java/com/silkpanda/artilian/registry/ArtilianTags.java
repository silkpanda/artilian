package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Custom Artilian item, block, entity, and biome tags. */
public final class ArtilianTags {
    private ArtilianTags() {}

    public static final class Blocks {
        public static final TagKey<Block> GAZING_PORTAL_FRAME =
                BlockTags.create(ArtilianMod.id("gazing_portal_frame"));
        public static final TagKey<Block> PRIMAL_PORTAL_FRAME =
                BlockTags.create(ArtilianMod.id("primal_portal_frame"));
        public static final TagKey<Block> THIRD_REALM_PORTAL_FRAME =
                BlockTags.create(ArtilianMod.id("third_realm_portal_frame"));

        private Blocks() {}
    }

    public static final class Items {
        public static final TagKey<Item> BIOME_BLOOMS = ItemTags.create(ArtilianMod.id("biome_blooms"));
        public static final TagKey<Item> BOSS_DROPS = ItemTags.create(ArtilianMod.id("boss_drops"));

        private Items() {}
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> STRUCTURE_ENEMIES =
                TagKey.create(Registries.ENTITY_TYPE, ArtilianMod.id("structure_enemies"));
        public static final TagKey<EntityType<?>> EYE_REALM_ENEMIES =
                TagKey.create(Registries.ENTITY_TYPE, ArtilianMod.id("eye_realm_enemies"));
        public static final TagKey<EntityType<?>> DARK_SKY_ENEMIES =
                TagKey.create(Registries.ENTITY_TYPE, ArtilianMod.id("dark_sky_enemies"));
        public static final TagKey<EntityType<?>> WILD_DRAGONS =
                TagKey.create(Registries.ENTITY_TYPE, ArtilianMod.id("wild_dragons"));
        public static final TagKey<EntityType<?>> BOSSES =
                TagKey.create(Registries.ENTITY_TYPE, ArtilianMod.id("bosses"));

        private EntityTypes() {}
    }

    public static final class Biomes {
        public static final TagKey<Biome> HAS_CRYSTAL_GROVE_SHRINE =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/crystal_grove_shrine"));
        public static final TagKey<Biome> HAS_EMBERBLOOM_OUTPOST =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/emberbloom_outpost"));
        public static final TagKey<Biome> HAS_STARLIGHT_WATCHTOWER =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/starlight_watchtower"));
        public static final TagKey<Biome> HAS_CRYSTAL_COLOSSUS_ARENA =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/crystal_colossus_arena"));
        public static final TagKey<Biome> HAS_BRIMSTONE_BASTION =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/brimstone_bastion"));
        public static final TagKey<Biome> HAS_OCULAR_OBSERVATORY =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/ocular_observatory"));
        public static final TagKey<Biome> HAS_GAZING_SANCTUM =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/gazing_sanctum"));
        public static final TagKey<Biome> HAS_DRAGON_ROOST =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/dragon_roost"));
        public static final TagKey<Biome> HAS_AMBER_TEMPLE =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/amber_temple"));
        public static final TagKey<Biome> HAS_DRAGON_SANCTUM =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/dragon_sanctum"));
        public static final TagKey<Biome> HAS_HOLLOW_HOUSE =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/hollow_house"));
        public static final TagKey<Biome> HAS_GRAVEYARD =
                TagKey.create(Registries.BIOME, ArtilianMod.id("has_structure/graveyard"));

        private Biomes() {}
    }
}
