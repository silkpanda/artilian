package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.darksky.BlackPoolFeature;
import com.silkpanda.artilian.darksky.BoltwoodTreeFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** World generation shapes the game does not already have (Phase 11 Stage 2). */
public final class ArtilianFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, ArtilianMod.MODID);

    public static final DeferredHolder<Feature<?>, BoltwoodTreeFeature> BOLTWOOD_TREE =
            FEATURES.register("boltwood_tree", BoltwoodTreeFeature::new);
    public static final DeferredHolder<Feature<?>, BlackPoolFeature> BLACK_POOL =
            FEATURES.register("black_pool", BlackPoolFeature::new);

    private ArtilianFeatures() {}

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
