package com.silkpanda.artilian.worldgen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianFeatures;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.AcaciaFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.MegaJungleFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.MegaJungleTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

/** Overworld ore and biome vegetation worldgen definitions. */
public final class ArtilianWorldGen {
    private ArtilianWorldGen() {}

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_SUNSTEEL =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("ore_sunsteel"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_STARLIGHT_CRYSTAL =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("ore_starlight_crystal"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_CANOPY_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("crystal_canopy_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_BLOOM_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("crystal_bloom_patch"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMBERWOOD_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("emberwood_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMBER_BLOOM_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("ember_bloom_patch"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARLIGHT_SLATE_BOULDER =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("starlight_slate_boulder"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARLIGHT_BLOSSOM_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("starlight_blossom_patch"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> OCULAR_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("ocular_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLINKING_EYE_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("blinking_eye_patch"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> DRAGONWOOD_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("dragonwood_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_DRAGONWOOD_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("mega_dragonwood_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> AMBER_MOSS_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("amber_moss_patch"));

    public static final ResourceKey<ConfiguredFeature<?, ?>> BOLTWOOD_TREE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("boltwood_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACK_POOL =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("black_pool"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> STORM_PLANT_PATCH =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("storm_plant_patch"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> LONE_GRAVESTONE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("lone_gravestone"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> THUNDERCLOUD_CLUMP =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("thundercloud_clump"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> WATCHERGLASS_VEIN =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("watcherglass_vein"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHARGED_VEIN =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ArtilianMod.id("charged_vein"));

    public static final ResourceKey<PlacedFeature> BOLTWOOD_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("boltwood_tree_placed"));
    public static final ResourceKey<PlacedFeature> BLACK_POOL_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("black_pool_placed"));
    public static final ResourceKey<PlacedFeature> STORM_PLANT_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("storm_plant_patch_placed"));
    public static final ResourceKey<PlacedFeature> LONE_GRAVESTONE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("lone_gravestone_placed"));
    public static final ResourceKey<PlacedFeature> THUNDERCLOUD_CLUMP_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("thundercloud_clump_placed"));
    public static final ResourceKey<PlacedFeature> WATCHERGLASS_VEIN_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("watcherglass_vein_placed"));
    public static final ResourceKey<PlacedFeature> WATCHERGLASS_WATCHERS_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("watcherglass_watchers_placed"));
    public static final ResourceKey<PlacedFeature> CHARGED_VEIN_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("charged_vein_placed"));
    public static final ResourceKey<PlacedFeature> ORE_SUNSTEEL_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("ore_sunsteel_placed"));
    public static final ResourceKey<PlacedFeature> ORE_STARLIGHT_CRYSTAL_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("ore_starlight_crystal_placed"));
    public static final ResourceKey<PlacedFeature> CRYSTAL_CANOPY_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("crystal_canopy_tree_placed"));
    public static final ResourceKey<PlacedFeature> CRYSTAL_BLOOM_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("crystal_bloom_patch_placed"));
    public static final ResourceKey<PlacedFeature> EMBERWOOD_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("emberwood_tree_placed"));
    public static final ResourceKey<PlacedFeature> EMBER_BLOOM_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("ember_bloom_patch_placed"));
    public static final ResourceKey<PlacedFeature> STARLIGHT_SLATE_BOULDER_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("starlight_slate_boulder_placed"));
    public static final ResourceKey<PlacedFeature> STARLIGHT_BLOSSOM_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("starlight_blossom_patch_placed"));
    public static final ResourceKey<PlacedFeature> OCULAR_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("ocular_tree_placed"));
    public static final ResourceKey<PlacedFeature> BLINKING_EYE_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("blinking_eye_patch_placed"));
    public static final ResourceKey<PlacedFeature> DRAGONWOOD_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("dragonwood_tree_placed"));
    public static final ResourceKey<PlacedFeature> MEGA_DRAGONWOOD_TREE_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("mega_dragonwood_tree_placed"));
    public static final ResourceKey<PlacedFeature> AMBER_MOSS_PATCH_PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ArtilianMod.id("amber_moss_patch_placed"));

    public static final ResourceKey<BiomeModifier> ADD_SUNSTEEL_ORE =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_sunsteel_ore"));
    public static final ResourceKey<BiomeModifier> ADD_STARLIGHT_CRYSTAL_ORE =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_starlight_crystal_ore"));
    public static final ResourceKey<BiomeModifier> ADD_CINDER_CRAG_OVERWORLD =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_cinder_crag_overworld"));
    public static final ResourceKey<BiomeModifier> ADD_CINDER_CRAG_NETHER =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_cinder_crag_nether"));
    public static final ResourceKey<BiomeModifier> ADD_FANGWING_OVERWORLD =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_fangwing_overworld"));
    public static final ResourceKey<BiomeModifier> ADD_VINER_OVERWORLD =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_viner_overworld"));
    public static final ResourceKey<BiomeModifier> ADD_SOLARWING_OVERWORLD =
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ArtilianMod.id("add_solarwing_overworld"));

    public static void bootstrapConfiguredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> sunsteelTargets = List.of(
                OreConfiguration.target(stoneReplaceables, ArtilianBlocks.SUNSTEEL_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE.get().defaultBlockState())
        );
        context.register(ORE_SUNSTEEL, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(sunsteelTargets, 9)));

        List<OreConfiguration.TargetBlockState> starlightTargets = List.of(
                OreConfiguration.target(stoneReplaceables, ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE.get().defaultBlockState())
        );
        context.register(ORE_STARLIGHT_CRYSTAL, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(starlightTargets, 6)));

        context.register(CRYSTAL_CANOPY_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ArtilianBlocks.CRYSTAL_CANOPY_LOG.get()),
                        new StraightTrunkPlacer(5, 2, 1),
                        BlockStateProvider.simple(ArtilianBlocks.CRYSTAL_CANOPY_LEAVES.get()),
                        new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(2), 3),
                        new TwoLayersFeatureSize(1, 0, 1))
                        .dirt(BlockStateProvider.simple(Blocks.DIRT))
                        .build()));

        bootstrapDarkSkyFeatures(context);

        context.register(CRYSTAL_BLOOM_PATCH, flowerPatch(ArtilianBlocks.CRYSTAL_BLOOM.get(), 28, 6, 2));

        context.register(EMBERWOOD_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ArtilianBlocks.EMBERWOOD_LOG.get()),
                        new ForkingTrunkPlacer(5, 2, 2),
                        BlockStateProvider.simple(ArtilianBlocks.EMBERWOOD_LEAVES.get()),
                        new AcaciaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                        new TwoLayersFeatureSize(1, 0, 2))
                        .dirt(BlockStateProvider.simple(Blocks.DIRT))
                        .build()));

        context.register(EMBER_BLOOM_PATCH, flowerPatch(ArtilianBlocks.EMBER_BLOOM.get(), 32, 7, 2));

        context.register(STARLIGHT_SLATE_BOULDER, new ConfiguredFeature<>(
                Feature.FOREST_ROCK,
                new BlockStateConfiguration(ArtilianBlocks.STARLIGHT_SLATE.get().defaultBlockState())));

        context.register(STARLIGHT_BLOSSOM_PATCH, flowerPatch(ArtilianBlocks.STARLIGHT_BLOSSOM.get(), 24, 6, 2));

        context.register(OCULAR_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ArtilianBlocks.OCULAR_LOG.get()),
                        new StraightTrunkPlacer(4, 2, 1),
                        BlockStateProvider.simple(ArtilianBlocks.OCULAR_LEAVES.get()),
                        new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(2), 3),
                        new TwoLayersFeatureSize(1, 0, 1))
                        .dirt(BlockStateProvider.simple(ArtilianBlocks.GAZE_STONE.get()))
                        .build()));

        context.register(BLINKING_EYE_PATCH, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        3,
                        4,
                        2,
                        PlacementUtils.filtered(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(ArtilianBlocks.BLINKING_EYE_BLOCK.get())),
                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.allOf(
                                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.matchesBlocks(
                                                net.minecraft.core.Direction.DOWN.getNormal(),
                                                ArtilianBlocks.EYE_TURF.get()))))));

        context.register(DRAGONWOOD_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ArtilianBlocks.DRAGONWOOD_LOG.get()),
                        new StraightTrunkPlacer(6, 3, 2),
                        BlockStateProvider.simple(ArtilianBlocks.DRAGONWOOD_LEAVES.get()),
                        new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                        new TwoLayersFeatureSize(1, 0, 1))
                        .dirt(BlockStateProvider.simple(ArtilianBlocks.PRIMAL_BASALT.get()))
                        .build()));

        context.register(MEGA_DRAGONWOOD_TREE, new ConfiguredFeature<>(
                Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ArtilianBlocks.DRAGONWOOD_LOG.get()),
                        new MegaJungleTrunkPlacer(14, 4, 14),
                        BlockStateProvider.simple(ArtilianBlocks.DRAGONWOOD_LEAVES.get()),
                        new MegaJungleFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                        new TwoLayersFeatureSize(1, 1, 2))
                        .dirt(BlockStateProvider.simple(ArtilianBlocks.PRIMAL_BASALT.get()))
                        .build()));

        context.register(AMBER_MOSS_PATCH, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        4,
                        5,
                        2,
                        PlacementUtils.filtered(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(ArtilianBlocks.AMBER_MOSS.get())),
                                net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.allOf(
                                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.matchesBlocks(
                                                net.minecraft.core.Direction.DOWN.getNormal(),
                                                ArtilianBlocks.JUNGLE_TURF.get(),
                                                Blocks.MOSS_BLOCK))))));
    }

    /** Phase 11 Stage 2: Dark Sky. */
    private static void bootstrapDarkSkyFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(BOLTWOOD_TREE, new ConfiguredFeature<>(
                ArtilianFeatures.BOLTWOOD_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(BLACK_POOL, new ConfiguredFeature<>(
                ArtilianFeatures.BLACK_POOL.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(STORM_PLANT_PATCH, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(14, 6, 2, PlacementUtils.onlyWhenEmpty(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(new WeightedStateProvider(
                                SimpleWeightedRandomList.<BlockState>builder()
                                        .add(ArtilianBlocks.RAIN_REED.get().defaultBlockState(), 7)
                                        .add(ArtilianBlocks.BONE_BLOOM.get().defaultBlockState(), 3)))))));
        context.register(LONE_GRAVESTONE, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(3, 4, 2, PlacementUtils.filtered(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(ArtilianBlocks.GRAVESTONE.get())),
                        BlockPredicate.allOf(
                                BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                BlockPredicate.matchesBlocks(
                                        Direction.DOWN.getNormal(), ArtilianBlocks.STORM_TURF.get()))))));
        context.register(THUNDERCLOUD_CLUMP, new ConfiguredFeature<>(
                Feature.FOREST_ROCK,
                new BlockStateConfiguration(ArtilianBlocks.THUNDERCLOUD.get().defaultBlockState())));
        context.register(WATCHERGLASS_VEIN, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(ArtilianBlocks.GAZE_STONE.get()),
                        ArtilianBlocks.WATCHERGLASS_ORE.get().defaultBlockState(),
                        5)));
        context.register(CHARGED_VEIN, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(ArtilianBlocks.THUNDERSTONE.get()),
                        ArtilianBlocks.CHARGED_THUNDERSTONE.get().defaultBlockState(),
                        18)));
    }

    private static ConfiguredFeature<RandomPatchConfiguration, Feature<RandomPatchConfiguration>> flowerPatch(
            Block flower, int tries, int xzSpread, int ySpread) {
        return new ConfiguredFeature<>(
                Feature.FLOWER,
                new RandomPatchConfiguration(
                        tries,
                        xzSpread,
                        ySpread,
                        PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(flower)))));
    }

    public static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(ORE_SUNSTEEL_PLACED, new PlacedFeature(
                configured.getOrThrow(ORE_SUNSTEEL),
                orePlacement(12, HeightRangePlacement.triangle(VerticalAnchor.absolute(-24), VerticalAnchor.absolute(72)))));

        context.register(ORE_STARLIGHT_CRYSTAL_PLACED, new PlacedFeature(
                configured.getOrThrow(ORE_STARLIGHT_CRYSTAL),
                orePlacement(7, HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(24)))));

        context.register(CRYSTAL_CANOPY_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(CRYSTAL_CANOPY_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(8, 0.1F, 1),
                        ArtilianBlocks.CRYSTAL_CANOPY_SAPLING.get())));

        context.register(CRYSTAL_BLOOM_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(CRYSTAL_BLOOM_PATCH),
                surfacePatch(3)));

        context.register(EMBERWOOD_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(EMBERWOOD_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(1, 0.2F, 1),
                        ArtilianBlocks.EMBERWOOD_SAPLING.get())));

        context.register(EMBER_BLOOM_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(EMBER_BLOOM_PATCH),
                surfacePatch(5)));

        context.register(STARLIGHT_SLATE_BOULDER_PLACED, new PlacedFeature(
                configured.getOrThrow(STARLIGHT_SLATE_BOULDER),
                surfacePatch(2)));

        context.register(STARLIGHT_BLOSSOM_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(STARLIGHT_BLOSSOM_PATCH),
                surfacePatch(4)));

        context.register(OCULAR_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(OCULAR_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(5, 0.1F, 1),
                        ArtilianBlocks.OCULAR_SAPLING.get())));

        context.register(BLINKING_EYE_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(BLINKING_EYE_PATCH),
                surfacePatch(1)));

        context.register(DRAGONWOOD_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(DRAGONWOOD_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(6, 0.2F, 1),
                        ArtilianBlocks.DRAGONWOOD_SAPLING.get())));

        context.register(MEGA_DRAGONWOOD_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(MEGA_DRAGONWOOD_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(2, 0.5F, 1),
                        ArtilianBlocks.DRAGONWOOD_SAPLING.get())));

        context.register(AMBER_MOSS_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(AMBER_MOSS_PATCH),
                surfacePatch(2)));

        // Phase 11 Stage 2: Dark Sky
        context.register(BOLTWOOD_TREE_PLACED, new PlacedFeature(
                configured.getOrThrow(BOLTWOOD_TREE),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(1, 0.5F, 1),
                        ArtilianBlocks.BOLTWOOD_SAPLING.get())));
        context.register(BLACK_POOL_PLACED, new PlacedFeature(
                configured.getOrThrow(BLACK_POOL), surfacePatch(2)));
        context.register(STORM_PLANT_PATCH_PLACED, new PlacedFeature(
                configured.getOrThrow(STORM_PLANT_PATCH), surfacePatch(3)));
        context.register(LONE_GRAVESTONE_PLACED, new PlacedFeature(
                configured.getOrThrow(LONE_GRAVESTONE), rareSurfacePatch(9)));
        context.register(THUNDERCLOUD_CLUMP_PLACED, new PlacedFeature(
                configured.getOrThrow(THUNDERCLOUD_CLUMP), rareSurfacePatch(12)));
        context.register(WATCHERGLASS_VEIN_PLACED, new PlacedFeature(
                configured.getOrThrow(WATCHERGLASS_VEIN),
                orePlacement(4, HeightRangePlacement.uniform(
                        VerticalAnchor.absolute(0), VerticalAnchor.absolute(90)))));
        // The ones that watch you: the same veins, but only where a cave has a ceiling to look down from.
        context.register(WATCHERGLASS_WATCHERS_PLACED, new PlacedFeature(
                configured.getOrThrow(WATCHERGLASS_VEIN),
                List.of(CountPlacement.of(40),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(90)),
                        EnvironmentScanPlacement.scanningFor(
                                Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                        BiomeFilter.biome())));
        context.register(CHARGED_VEIN_PLACED, new PlacedFeature(
                configured.getOrThrow(CHARGED_VEIN),
                orePlacement(14, HeightRangePlacement.uniform(
                        VerticalAnchor.absolute(-56), VerticalAnchor.absolute(200)))));
    }

    /** One try in about every {@code chunks} chunks. */
    private static List<PlacementModifier> rareSurfacePatch(int chunks) {
        return List.of(
                RarityFilter.onAverageOnceEvery(chunks),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> surfacePatch(int countPerChunk) {
        return List.of(
                CountPlacement.of(countPerChunk),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                BiomeFilter.biome());
    }

    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);

        context.register(ADD_SUNSTEEL_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placed.getOrThrow(ORE_SUNSTEEL_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_STARLIGHT_CRYSTAL_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placed.getOrThrow(ORE_STARLIGHT_CRYSTAL_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        MobSpawnSettings.SpawnerData cinderCragSpawn =
                new MobSpawnSettings.SpawnerData(ArtilianEntities.CINDER_CRAG.get(), 16, 1, 3);
        context.register(ADD_CINDER_CRAG_OVERWORLD, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                cinderCragSpawn));
        context.register(ADD_CINDER_CRAG_NETHER, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                cinderCragSpawn));

        MobSpawnSettings.SpawnerData fangwingSpawn =
                new MobSpawnSettings.SpawnerData(ArtilianEntities.FANGWING.get(), 4, 1, 2);
        context.register(ADD_FANGWING_OVERWORLD, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                fangwingSpawn));

        MobSpawnSettings.SpawnerData vinerSpawn =
                new MobSpawnSettings.SpawnerData(ArtilianEntities.VINER.get(), 4, 1, 2);
        context.register(ADD_VINER_OVERWORLD, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                vinerSpawn));

        MobSpawnSettings.SpawnerData solarwingSpawn =
                new MobSpawnSettings.SpawnerData(ArtilianEntities.SOLARWING.get(), 4, 1, 2);
        context.register(ADD_SOLARWING_OVERWORLD, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                solarwingSpawn));
    }

    private static List<PlacementModifier> orePlacement(int veinsPerChunk, PlacementModifier heightRange) {
        return List.of(
                CountPlacement.of(veinsPerChunk),
                InSquarePlacement.spread(),
                heightRange,
                BiomeFilter.biome());
    }
}
