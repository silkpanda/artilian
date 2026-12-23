package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Resource keys and datagen bootstraps for the Phase 11 dimension.
 *
 * <p>The kids have not picked a theme yet, so the id is neutral, and it must stay {@code third_realm} once worlds
 * use it: a theme changes the display names, terrain and colors. Phase 11 Stage 2 replaces the flat, empty,
 * mob-free terrain.
 */
public final class ThirdRealmDimension {
    private ThirdRealmDimension() {}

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
                        OptionalLong.empty(), // Normal day/night cycle until a theme says otherwise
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
                        BuiltinDimensionTypes.OVERWORLD_EFFECTS,
                        0.25F, // ambientLight so kids can always see clearly
                        new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)));
    }

    public static void bootstrapBiome(BootstrapContext<Biome> context) {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));

        BiomeSpecialEffects effects = new BiomeSpecialEffects.Builder()
                .skyColor(0xB4A9C8)
                .fogColor(0xFFF6D6)
                .waterColor(0x38D9C0)
                .waterFogColor(0x2B2338)
                .grassColorOverride(0xB4A9C8)
                .foliageColorOverride(0xB4A9C8)
                .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_END))
                .build();

        context.register(
                THIRD_REALM_BIOME,
                new Biome.BiomeBuilder()
                        .hasPrecipitation(false)
                        .temperature(0.7F)
                        .downfall(0.2F)
                        .specialEffects(effects)
                        .mobSpawnSettings(MobSpawnSettings.EMPTY)
                        .generationSettings(generation.build())
                        .build());
    }

    public static void bootstrapLevelStem(BootstrapContext<LevelStem> context) {
        Holder<DimensionType> type = context.lookup(Registries.DIMENSION_TYPE).getOrThrow(THIRD_REALM_TYPE);
        Holder<Biome> biome = context.lookup(Registries.BIOME).getOrThrow(THIRD_REALM_BIOME);

        FlatLevelGeneratorSettings flat = new FlatLevelGeneratorSettings(Optional.empty(), biome, List.of());
        flat.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flat.getLayersInfo().add(new FlatLayerInfo(123, Blocks.STONE));
        flat.getLayersInfo().add(new FlatLayerInfo(3, Blocks.DIRT));
        flat.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flat.updateLayers();

        context.register(THIRD_REALM_STEM, new LevelStem(type, new FlatLevelSource(flat)));
    }
}
