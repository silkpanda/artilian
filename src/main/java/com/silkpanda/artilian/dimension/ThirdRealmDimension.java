package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.worldgen.ArtilianWorldGen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

import java.util.List;
import java.util.OptionalLong;

/**
 * Resource keys and datagen bootstraps for the Dark Sky: dead turf and black peaks under a storm that never ends.
 *
 * <p>The id must stay {@code third_realm}, because worlds already use it. No mobs live here until Phase 11 Stage 3.
 */
public final class ThirdRealmDimension {
    private ThirdRealmDimension() {}

    public static final ResourceLocation THIRD_REALM_EFFECTS = ArtilianMod.id("third_realm");
    public static final ResourceKey<NoiseGeneratorSettings> THIRD_REALM_NOISE =
            ResourceKey.create(Registries.NOISE_SETTINGS, ArtilianMod.id("third_realm"));
    public static final ResourceKey<Level> THIRD_REALM_LEVEL =
            ResourceKey.create(Registries.DIMENSION, ArtilianMod.id("third_realm"));
    public static final ResourceKey<DimensionType> THIRD_REALM_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, ArtilianMod.id("third_realm"));
    public static final ResourceKey<LevelStem> THIRD_REALM_STEM =
            ResourceKey.create(Registries.LEVEL_STEM, ArtilianMod.id("third_realm"));
    public static final ResourceKey<Biome> THIRD_REALM_BIOME =
            ResourceKey.create(Registries.BIOME, ArtilianMod.id("third_realm"));

    public static void bootstrapDimensionType(BootstrapContext<DimensionType> context) {
        context.register(
                THIRD_REALM_TYPE,
                new DimensionType(
                        OptionalLong.of(18000L), // Always a storm-dark night
                        true,  // hasSkyLight
                        false, // hasCeiling
                        false, // ultrawarm
                        true,  // natural
                        1.0,   // coordinateScale (1:1 with Overworld for kid-friendly travel)
                        false, // bedWorks
                        false, // respawnAnchorWorks
                        -64,   // minY
                        384,   // height
                        384,   // logicalHeight
                        BlockTags.INFINIBURN_OVERWORLD,
                        THIRD_REALM_EFFECTS,
                        0.25F, // ambientLight so kids can always see clearly
                        new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)));
    }

    public static void bootstrapBiome(BootstrapContext<Biome> context) {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));

        generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, ArtilianWorldGen.THUNDERCLOUD_CLUMP_PLACED);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ArtilianWorldGen.CHARGED_VEIN_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ArtilianWorldGen.BLACK_POOL_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ArtilianWorldGen.BOLTWOOD_TREE_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ArtilianWorldGen.LONE_GRAVESTONE_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ArtilianWorldGen.STORM_PLANT_PATCH_PLACED);

        BiomeSpecialEffects effects = new BiomeSpecialEffects.Builder()
                .skyColor(0x090A0C)
                .fogColor(0x363A3C)
                .waterColor(0x15181A)
                .waterFogColor(0x08090A)
                .grassColorOverride(0x55595A)
                .foliageColorOverride(0x55595A)
                .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_END))
                .build();

        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder()
                .creatureGenerationProbability(0.18F)
                .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ArtilianEntities.NIGHT_LION.get(), 10, 1, 2))
                .addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(ArtilianEntities.NIGHT_WEAVER.get(), 10, 1, 2))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ArtilianEntities.THUNDERBOLT.get(), 30, 1, 2))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ArtilianEntities.SCREAMER.get(), 28, 1, 2))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ArtilianEntities.SERAPH.get(), 18, 1, 2));

        context.register(
                THIRD_REALM_BIOME,
                new Biome.BiomeBuilder()
                        .hasPrecipitation(false)
                        .temperature(0.7F)
                        .downfall(0.2F)
                        .specialEffects(effects)
                        .mobSpawnSettings(spawns.build())
                        .generationSettings(generation.build())
                        .build());
    }

    public static void bootstrapNoiseSettings(BootstrapContext<NoiseGeneratorSettings> context) {
        SurfaceRules.RuleSource thunderstone = SurfaceRules.state(ArtilianBlocks.THUNDERSTONE.get().defaultBlockState());
        SurfaceRules.RuleSource rules = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                        SurfaceRules.state(Blocks.BEDROCK.defaultBlockState())),
                SurfaceRules.ifTrue(
                        SurfaceRules.abovePreliminarySurface(),
                        SurfaceRules.sequence(
                                // Bare black rock on every slope and on the peaks, dead turf on the low ground
                                SurfaceRules.ifTrue(SurfaceRules.steep(), thunderstone),
                                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(118), 0), thunderstone),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.ON_FLOOR,
                                        SurfaceRules.state(ArtilianBlocks.STORM_TURF.get().defaultBlockState())))));

        // No sea and no springs: the only liquid here is the black pools
        context.register(THIRD_REALM_NOISE, new NoiseGeneratorSettings(
                NoiseSettings.create(-64, 384, 1, 2),
                ArtilianBlocks.THUNDERSTONE.get().defaultBlockState(),
                Blocks.AIR.defaultBlockState(),
                NoiseGeneratorSettings.overworld(context, false, false).noiseRouter(),
                rules,
                List.of(),
                -64,
                false,
                false,
                false,
                false));
    }

    public static void bootstrapLevelStem(BootstrapContext<LevelStem> context) {
        Holder<DimensionType> type = context.lookup(Registries.DIMENSION_TYPE).getOrThrow(THIRD_REALM_TYPE);
        Holder<Biome> biome = context.lookup(Registries.BIOME).getOrThrow(THIRD_REALM_BIOME);

        Holder<NoiseGeneratorSettings> noise = context.lookup(Registries.NOISE_SETTINGS).getOrThrow(THIRD_REALM_NOISE);
        context.register(THIRD_REALM_STEM,
                new LevelStem(type, new NoiseBasedChunkGenerator(new FixedBiomeSource(biome), noise)));
    }
}
