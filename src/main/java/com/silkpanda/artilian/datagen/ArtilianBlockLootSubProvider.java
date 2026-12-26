package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public class ArtilianBlockLootSubProvider extends BlockLootSubProvider {
    protected ArtilianBlockLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        add(ArtilianBlocks.SUNSTEEL_ORE.get(),
                block -> createOreDrop(block, ArtilianItems.RAW_SUNSTEEL.get()));
        add(ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE.get(),
                block -> createOreDrop(block, ArtilianItems.RAW_SUNSTEEL.get()));
        dropSelf(ArtilianBlocks.SUNSTEEL_BLOCK.get());

        add(ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get(),
                block -> createOreDrop(block, ArtilianItems.STARLIGHT_CRYSTAL.get()));
        add(ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE.get(),
                block -> createOreDrop(block, ArtilianItems.STARLIGHT_CRYSTAL.get()));
        dropSelf(ArtilianBlocks.STARLIGHT_CRYSTAL_BLOCK.get());

        dropSelf(ArtilianBlocks.PARTY_TNT.get());
        dropSelf(ArtilianBlocks.BOUNCE_TNT.get());
        dropSelf(ArtilianBlocks.FROST_NOVA_TNT.get());
        dropSelf(ArtilianBlocks.CLUSTER_QUARRY_TNT.get());
        dropSelf(ArtilianBlocks.STARLIGHT_GRAVITY_TNT.get());
        dropSelf(ArtilianBlocks.BRIMSTONE_METEOR_TNT.get());
        dropSelf(ArtilianBlocks.DRAGONFIRE_MEGA_TNT.get());

        add(ArtilianBlocks.CRYSTAL_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, Blocks.DIRT));
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_LOG.get());
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_PLANKS.get());
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_STAIRS.get());
        add(ArtilianBlocks.CRYSTAL_CANOPY_SLAB.get(), block -> createSlabItemTable(block));
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_FENCE.get());
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_FENCE_GATE.get());
        add(ArtilianBlocks.CRYSTAL_CANOPY_DOOR.get(), block -> createDoorTable(block));
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_TRAPDOOR.get());
        add(ArtilianBlocks.CRYSTAL_CANOPY_LEAVES.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.CRYSTAL_CANOPY_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(ArtilianBlocks.CRYSTAL_CANOPY_SAPLING.get());
        dropSelf(ArtilianBlocks.CRYSTAL_BLOOM.get());

        add(ArtilianBlocks.EMBER_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, Blocks.DIRT));
        dropSelf(ArtilianBlocks.EMBERWOOD_LOG.get());
        dropSelf(ArtilianBlocks.EMBERWOOD_PLANKS.get());
        dropSelf(ArtilianBlocks.EMBERWOOD_STAIRS.get());
        add(ArtilianBlocks.EMBERWOOD_SLAB.get(), block -> createSlabItemTable(block));
        dropSelf(ArtilianBlocks.EMBERWOOD_FENCE.get());
        dropSelf(ArtilianBlocks.EMBERWOOD_FENCE_GATE.get());
        add(ArtilianBlocks.EMBERWOOD_DOOR.get(), block -> createDoorTable(block));
        dropSelf(ArtilianBlocks.EMBERWOOD_TRAPDOOR.get());
        add(ArtilianBlocks.EMBERWOOD_LEAVES.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.EMBERWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(ArtilianBlocks.EMBERWOOD_SAPLING.get());
        dropSelf(ArtilianBlocks.EMBER_BLOOM.get());

        add(ArtilianBlocks.STARLIGHT_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, Blocks.DIRT));
        dropSelf(ArtilianBlocks.STARLIGHT_SLATE.get());
        dropSelf(ArtilianBlocks.BOSS_ALTAR.get());
        dropSelf(ArtilianBlocks.STARLIGHT_SLATE_STAIRS.get());
        add(ArtilianBlocks.STARLIGHT_SLATE_SLAB.get(), block -> createSlabItemTable(block));
        dropSelf(ArtilianBlocks.STARLIGHT_SLATE_WALL.get());
        dropSelf(ArtilianBlocks.STARLIGHT_BLOSSOM.get());

        // Phase 4 Stage 2: Eye Realm Terrain & Trees
        add(ArtilianBlocks.EYE_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, ArtilianBlocks.GAZE_STONE.get()));
        add(ArtilianBlocks.WATCHERGLASS_ORE.get(),
                block -> createOreDrop(block, ArtilianItems.WATCHERGLASS.get()));
        dropSelf(ArtilianBlocks.GAZE_STONE.get());
        dropSelf(ArtilianBlocks.GAZE_STONE_STAIRS.get());
        add(ArtilianBlocks.GAZE_STONE_SLAB.get(), block -> createSlabItemTable(block));
        dropSelf(ArtilianBlocks.GAZE_STONE_WALL.get());
        dropSelf(ArtilianBlocks.BLINKING_EYE_BLOCK.get());
        dropSelf(ArtilianBlocks.OCULAR_LOG.get());
        dropSelf(ArtilianBlocks.OCULAR_PLANKS.get());
        dropSelf(ArtilianBlocks.OCULAR_STAIRS.get());
        add(ArtilianBlocks.OCULAR_SLAB.get(), block -> createSlabItemTable(block));
        add(ArtilianBlocks.OCULAR_LEAVES.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.OCULAR_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(ArtilianBlocks.OCULAR_SAPLING.get());

        // Phase 5 Stage 2: Mega-Jungle Worldgen
        add(ArtilianBlocks.JUNGLE_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, net.minecraft.world.level.block.Blocks.DIRT));
        dropSelf(ArtilianBlocks.PRIMAL_BASALT.get());
        dropSelf(ArtilianBlocks.PRIMAL_BASALT_STAIRS.get());
        add(ArtilianBlocks.PRIMAL_BASALT_SLAB.get(), block -> createSlabItemTable(block));
        dropSelf(ArtilianBlocks.PRIMAL_BASALT_WALL.get());
        dropSelf(ArtilianBlocks.AMBER_MOSS.get());
        dropSelf(ArtilianBlocks.DRAGONWOOD_LOG.get());
        dropSelf(ArtilianBlocks.DRAGONWOOD_PLANKS.get());
        dropSelf(ArtilianBlocks.DRAGONWOOD_STAIRS.get());
        add(ArtilianBlocks.DRAGONWOOD_SLAB.get(), block -> createSlabItemTable(block));
        add(ArtilianBlocks.DRAGONWOOD_LEAVES.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.DRAGONWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(ArtilianBlocks.DRAGONWOOD_SAPLING.get());

        // Phase 11 Stage 2: Dark Sky
        add(ArtilianBlocks.STORM_TURF.get(),
                block -> createSingleItemTableWithSilkTouch(block, net.minecraft.world.level.block.Blocks.DIRT));
        dropSelf(ArtilianBlocks.THUNDERSTONE.get());
        dropSelf(ArtilianBlocks.THUNDERSTONE_STAIRS.get());
        dropSelf(ArtilianBlocks.THUNDERSTONE_WALL.get());
        dropSelf(ArtilianBlocks.CHARGED_THUNDERSTONE.get());
        dropSelf(ArtilianBlocks.CHARGED_THUNDERSTONE_WALL.get());
        dropSelf(ArtilianBlocks.THUNDERCLOUD.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_LOG.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_LOG_FACE.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_PLANKS.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_STAIRS.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_FENCE.get());
        dropSelf(ArtilianBlocks.BOLTWOOD_SAPLING.get());
        dropSelf(ArtilianBlocks.STORM_LANTERN.get());
        dropSelf(ArtilianBlocks.GRAVESTONE.get());
        dropSelf(ArtilianBlocks.BONE_BLOOM.get());
        dropSelf(ArtilianBlocks.RAIN_REED.get());
        dropSelf(ArtilianBlocks.BLACK_POOL.get());
        add(ArtilianBlocks.STORM_TURF_SLAB.get(), block -> createSlabItemTable(block));
        add(ArtilianBlocks.THUNDERSTONE_SLAB.get(), block -> createSlabItemTable(block));
        add(ArtilianBlocks.BOLTWOOD_SLAB.get(), block -> createSlabItemTable(block));
        dropWhenSilkTouch(ArtilianBlocks.STORMGLASS.get());
        dropWhenSilkTouch(ArtilianBlocks.STORMGLASS_PANE.get());
        add(ArtilianBlocks.BOLTWOOD_LEAVES.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.BOLTWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        // The trees grow rags instead of leaves, so rags are where saplings come from
        add(ArtilianBlocks.BOLTWOOD_RAGS.get(),
                block -> createLeavesDrops(block, ArtilianBlocks.BOLTWOOD_SAPLING.get(), 0.25F, 0.3F, 0.35F, 0.4F));

        // Phase 5 Stage 6: Hatchable Dragon Eggs
        dropSelf(ArtilianBlocks.CANOPY_WYVERN_EGG.get());
        dropSelf(ArtilianBlocks.AMBER_WYVERN_EGG.get());
        dropSelf(ArtilianBlocks.STORM_GLIDEWING_EGG.get());

        // Phase 7 Stage 5: Co-op Quest Board
        dropSelf(ArtilianBlocks.QUEST_BOARD.get());

        // Phase 8 Stage 4: Pet Battle Arena
        dropSelf(ArtilianBlocks.PET_BATTLE_ARENA.get());

        // Phase 9 Stage 3: Co-op Base Decor & Trophy Displays
        dropSelf(ArtilianBlocks.TROPHY_PEDESTAL.get());
        dropSelf(ArtilianBlocks.PET_BED.get());
        dropSelf(ArtilianBlocks.PET_PERCH.get());
        dropSelf(ArtilianBlocks.DISPLAY_RACK.get());
        dropSelf(ArtilianBlocks.CRYSTAL_LANTERN.get());
        dropSelf(ArtilianBlocks.EMBER_LANTERN.get());
        dropSelf(ArtilianBlocks.EYE_LANTERN.get());
        dropSelf(ArtilianBlocks.DRAGON_LANTERN.get());

        // Phase 10 Stage 1: Mech Assembly Bay
        dropSelf(ArtilianBlocks.MECH_BAY.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ArtilianBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
