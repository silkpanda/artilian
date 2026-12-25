package com.silkpanda.artilian.worldgen;

import com.mojang.datafixers.util.Pair;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.Map;

/** Phase 2 Stage 6 biome-specific Overworld structures, template pools, and chest loot keys. */
public final class ArtilianStructures {
    private ArtilianStructures() {}

    public static final ResourceKey<LootTable> CRYSTAL_GROVE_SHRINE_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/crystal_grove_shrine"));
    public static final ResourceKey<LootTable> EMBERBLOOM_OUTPOST_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/emberbloom_outpost"));
    public static final ResourceKey<LootTable> STARLIGHT_WATCHTOWER_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/starlight_watchtower"));
    public static final ResourceKey<LootTable> CRYSTAL_COLOSSUS_ARENA_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/crystal_colossus_arena"));
    public static final ResourceKey<LootTable> BRIMSTONE_BASTION_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/brimstone_bastion"));
    public static final ResourceKey<LootTable> OCULAR_OBSERVATORY_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/ocular_observatory"));
    public static final ResourceKey<LootTable> GAZING_SANCTUM_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/gazing_sanctum"));
    public static final ResourceKey<LootTable> DRAGON_ROOST_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/dragon_roost"));
    public static final ResourceKey<LootTable> AMBER_TEMPLE_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/amber_temple"));
    public static final ResourceKey<LootTable> DRAGON_SANCTUM_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/dragon_sanctum"));

    public static final ResourceKey<LootTable> HOLLOW_HOUSE_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/hollow_house"));
    public static final ResourceKey<StructureTemplatePool> HOLLOW_HOUSE_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("hollow_house"));
    public static final ResourceKey<Structure> HOLLOW_HOUSE =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("hollow_house"));
    /** Both Dark Sky landmarks share one set, so a house and a graveyard can never land on the same spot. */
    public static final ResourceKey<StructureSet> DARK_SKY_LANDMARKS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("dark_sky_landmarks"));

    public static final ResourceKey<LootTable> GRAVEYARD_CHEST =
            ResourceKey.create(Registries.LOOT_TABLE, ArtilianMod.id("chests/graveyard"));
    public static final ResourceKey<StructureTemplatePool> GRAVEYARD_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("graveyard"));
    public static final ResourceKey<Structure> GRAVEYARD =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("graveyard"));

    public static final ResourceKey<StructureTemplatePool> CRYSTAL_GROVE_SHRINE_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("crystal_grove_shrine"));
    public static final ResourceKey<StructureTemplatePool> EMBERBLOOM_OUTPOST_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("emberbloom_outpost"));
    public static final ResourceKey<StructureTemplatePool> STARLIGHT_WATCHTOWER_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("starlight_watchtower"));
    public static final ResourceKey<StructureTemplatePool> CRYSTAL_COLOSSUS_ARENA_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("crystal_colossus_arena"));
    public static final ResourceKey<StructureTemplatePool> BRIMSTONE_BASTION_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("brimstone_bastion"));
    public static final ResourceKey<StructureTemplatePool> OCULAR_OBSERVATORY_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("ocular_observatory"));
    public static final ResourceKey<StructureTemplatePool> GAZING_SANCTUM_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("gazing_sanctum"));
    public static final ResourceKey<StructureTemplatePool> DRAGON_ROOST_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("dragon_roost"));
    public static final ResourceKey<StructureTemplatePool> AMBER_TEMPLE_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("amber_temple"));
    public static final ResourceKey<StructureTemplatePool> DRAGON_SANCTUM_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, ArtilianMod.id("dragon_sanctum"));

    public static final ResourceKey<Structure> CRYSTAL_GROVE_SHRINE =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("crystal_grove_shrine"));
    public static final ResourceKey<Structure> EMBERBLOOM_OUTPOST =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("emberbloom_outpost"));
    public static final ResourceKey<Structure> STARLIGHT_WATCHTOWER =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("starlight_watchtower"));
    public static final ResourceKey<Structure> CRYSTAL_COLOSSUS_ARENA =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("crystal_colossus_arena"));
    public static final ResourceKey<Structure> BRIMSTONE_BASTION =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("brimstone_bastion"));
    public static final ResourceKey<Structure> OCULAR_OBSERVATORY =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("ocular_observatory"));
    public static final ResourceKey<Structure> GAZING_SANCTUM =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("gazing_sanctum"));
    public static final ResourceKey<Structure> DRAGON_ROOST =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("dragon_roost"));
    public static final ResourceKey<Structure> AMBER_TEMPLE =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("amber_temple"));
    public static final ResourceKey<Structure> DRAGON_SANCTUM =
            ResourceKey.create(Registries.STRUCTURE, ArtilianMod.id("dragon_sanctum"));

    public static final ResourceKey<StructureSet> CRYSTAL_GROVE_SHRINES =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("crystal_grove_shrines"));
    public static final ResourceKey<StructureSet> EMBERBLOOM_OUTPOSTS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("emberbloom_outposts"));
    public static final ResourceKey<StructureSet> STARLIGHT_WATCHTOWERS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("starlight_watchtowers"));
    public static final ResourceKey<StructureSet> CRYSTAL_COLOSSUS_ARENAS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("crystal_colossus_arenas"));
    public static final ResourceKey<StructureSet> BRIMSTONE_BASTIONS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("brimstone_bastions"));
    public static final ResourceKey<StructureSet> OCULAR_OBSERVATORIES =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("ocular_observatories"));
    public static final ResourceKey<StructureSet> GAZING_SANCTUMS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("gazing_sanctums"));
    public static final ResourceKey<StructureSet> DRAGON_ROOSTS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("dragon_roosts"));
    public static final ResourceKey<StructureSet> AMBER_TEMPLES =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("amber_temples"));
    public static final ResourceKey<StructureSet> DRAGON_SANCTUMS =
            ResourceKey.create(Registries.STRUCTURE_SET, ArtilianMod.id("dragon_sanctums"));

    public static void bootstrapTemplatePools(BootstrapContext<StructureTemplatePool> context) {
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);
        var emptyFallback = pools.getOrThrow(Pools.EMPTY);

        registerSinglePool(context, CRYSTAL_GROVE_SHRINE_POOL, emptyFallback, "artilian:crystal_grove_shrine");
        registerSinglePool(context, EMBERBLOOM_OUTPOST_POOL, emptyFallback, "artilian:emberbloom_outpost");
        registerSinglePool(context, STARLIGHT_WATCHTOWER_POOL, emptyFallback, "artilian:starlight_watchtower");
        registerSinglePool(context, CRYSTAL_COLOSSUS_ARENA_POOL, emptyFallback, "artilian:crystal_colossus_arena");
        registerSinglePool(context, BRIMSTONE_BASTION_POOL, emptyFallback, "artilian:brimstone_bastion");
        registerSinglePool(context, OCULAR_OBSERVATORY_POOL, emptyFallback, "artilian:ocular_observatory");
        registerSinglePool(context, GAZING_SANCTUM_POOL, emptyFallback, "artilian:gazing_sanctum");
        registerSinglePool(context, DRAGON_ROOST_POOL, emptyFallback, "artilian:dragon_roost");
        registerSinglePool(context, AMBER_TEMPLE_POOL, emptyFallback, "artilian:amber_temple");
        registerSinglePool(context, DRAGON_SANCTUM_POOL, emptyFallback, "artilian:dragon_sanctum");
        registerSinglePool(context, HOLLOW_HOUSE_POOL, emptyFallback, "artilian:hollow_house");
        registerSinglePool(context, GRAVEYARD_POOL, emptyFallback, "artilian:graveyard");
    }

    public static void bootstrapStructures(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);

        context.register(CRYSTAL_GROVE_SHRINE, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_CRYSTAL_GROVE_SHRINE,
                CRYSTAL_GROVE_SHRINE_POOL, ArtilianEntities.PRISM_SENTINEL.get()));
        context.register(EMBERBLOOM_OUTPOST, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_EMBERBLOOM_OUTPOST,
                EMBERBLOOM_OUTPOST_POOL, ArtilianEntities.CINDER_RAIDER.get()));
        context.register(STARLIGHT_WATCHTOWER, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_STARLIGHT_WATCHTOWER,
                STARLIGHT_WATCHTOWER_POOL, ArtilianEntities.ASTRAL_STALKER.get()));
        context.register(CRYSTAL_COLOSSUS_ARENA, bossArenaStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_CRYSTAL_COLOSSUS_ARENA,
                CRYSTAL_COLOSSUS_ARENA_POOL));
        context.register(BRIMSTONE_BASTION, bossArenaStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_BRIMSTONE_BASTION,
                BRIMSTONE_BASTION_POOL));
        context.register(OCULAR_OBSERVATORY, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_OCULAR_OBSERVATORY,
                OCULAR_OBSERVATORY_POOL, ArtilianEntities.PEEPER.get()));
        context.register(GAZING_SANCTUM, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_GAZING_SANCTUM,
                GAZING_SANCTUM_POOL, ArtilianEntities.LENS_GUARDIAN.get()));
        context.register(DRAGON_ROOST, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_DRAGON_ROOST,
                DRAGON_ROOST_POOL, Map.of()));
        context.register(AMBER_TEMPLE, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_AMBER_TEMPLE,
                AMBER_TEMPLE_POOL, Map.of()));
        context.register(DRAGON_SANCTUM, bossArenaStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_DRAGON_SANCTUM,
                DRAGON_SANCTUM_POOL));
        context.register(HOLLOW_HOUSE, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_HOLLOW_HOUSE,
                HOLLOW_HOUSE_POOL, Map.of()));
        // The graves are dug into its bottom two layers, so it sits two blocks deeper than the others
        context.register(GRAVEYARD, surfaceStructure(
                biomes, pools, ArtilianTags.Biomes.HAS_GRAVEYARD,
                GRAVEYARD_POOL, Map.of(), -2));
    }

    public static void bootstrapStructureSets(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);

        context.register(CRYSTAL_GROVE_SHRINES, spreadSet(structures, CRYSTAL_GROVE_SHRINE, 61482011));
        context.register(EMBERBLOOM_OUTPOSTS, spreadSet(structures, EMBERBLOOM_OUTPOST, 72593122));
        context.register(STARLIGHT_WATCHTOWERS, spreadSet(structures, STARLIGHT_WATCHTOWER, 83604233));
        context.register(CRYSTAL_COLOSSUS_ARENAS, spreadSet(structures, CRYSTAL_COLOSSUS_ARENA, 26, 12, 94715344));
        context.register(BRIMSTONE_BASTIONS, spreadSet(structures, BRIMSTONE_BASTION, 26, 12, 95826455));
        context.register(OCULAR_OBSERVATORIES, spreadSet(structures, OCULAR_OBSERVATORY, 16, 7, 41526374));
        context.register(GAZING_SANCTUMS, spreadSet(structures, GAZING_SANCTUM, 20, 9, 52637485));
        context.register(DRAGON_ROOSTS, spreadSet(structures, DRAGON_ROOST, 16, 7, 63748596));
        context.register(AMBER_TEMPLES, spreadSet(structures, AMBER_TEMPLE, 18, 8, 74859607));
        context.register(DRAGON_SANCTUMS, spreadSet(structures, DRAGON_SANCTUM, 26, 12, 96937566));
        context.register(DARK_SKY_LANDMARKS, new StructureSet(
                List.of(StructureSet.entry(structures.getOrThrow(HOLLOW_HOUSE), 2),
                        StructureSet.entry(structures.getOrThrow(GRAVEYARD), 3)),
                new RandomSpreadStructurePlacement(10, 4, RandomSpreadType.LINEAR, 85970718)));
    }

    private static void registerSinglePool(
            BootstrapContext<StructureTemplatePool> context,
            ResourceKey<StructureTemplatePool> key,
            net.minecraft.core.Holder<StructureTemplatePool> fallback,
            String templateId) {
        context.register(key, new StructureTemplatePool(
                fallback,
                List.of(Pair.of(StructurePoolElement.single(templateId), 1)),
                StructureTemplatePool.Projection.RIGID));
    }

    private static Structure surfaceStructure(
            HolderGetter<Biome> biomes,
            HolderGetter<StructureTemplatePool> pools,
            TagKey<Biome> biomeTag,
            ResourceKey<StructureTemplatePool> startPool,
            EntityType<?> guardian) {
        Map<MobCategory, StructureSpawnOverride> overrides = Map.of(
                MobCategory.MONSTER,
                new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.STRUCTURE,
                        WeightedRandomList.create(new MobSpawnSettings.SpawnerData(guardian, 10, 1, 2)))
        );
        return surfaceStructure(biomes, pools, biomeTag, startPool, overrides);
    }

    private static Structure bossArenaStructure(
            HolderGetter<Biome> biomes,
            HolderGetter<StructureTemplatePool> pools,
            TagKey<Biome> biomeTag,
            ResourceKey<StructureTemplatePool> startPool) {
        return surfaceStructure(biomes, pools, biomeTag, startPool, Map.of());
    }

    private static Structure surfaceStructure(
            HolderGetter<Biome> biomes,
            HolderGetter<StructureTemplatePool> pools,
            TagKey<Biome> biomeTag,
            ResourceKey<StructureTemplatePool> startPool,
            Map<MobCategory, StructureSpawnOverride> overrides) {
        return surfaceStructure(biomes, pools, biomeTag, startPool, overrides, 0);
    }

    private static Structure surfaceStructure(
            HolderGetter<Biome> biomes,
            HolderGetter<StructureTemplatePool> pools,
            TagKey<Biome> biomeTag,
            ResourceKey<StructureTemplatePool> startPool,
            Map<MobCategory, StructureSpawnOverride> overrides,
            int height) {
        Structure.StructureSettings settings = new Structure.StructureSettings.Builder(biomes.getOrThrow(biomeTag))
                .spawnOverrides(overrides)
                .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                .terrainAdapation(TerrainAdjustment.BEARD_THIN)
                .build();
        return new JigsawStructure(
                settings,
                pools.getOrThrow(startPool),
                1,
                ConstantHeight.of(VerticalAnchor.absolute(height)),
                false,
                Heightmap.Types.WORLD_SURFACE_WG);
    }

    private static StructureSet spreadSet(
            HolderGetter<Structure> structures,
            ResourceKey<Structure> structureKey,
            int salt) {
        return spreadSet(structures, structureKey, 18, 8, salt);
    }

    private static StructureSet spreadSet(
            HolderGetter<Structure> structures,
            ResourceKey<Structure> structureKey,
            int spacing,
            int separation,
            int salt) {
        return new StructureSet(
                structures.getOrThrow(structureKey),
                new RandomSpreadStructurePlacement(spacing, separation, RandomSpreadType.LINEAR, salt));
    }
}
