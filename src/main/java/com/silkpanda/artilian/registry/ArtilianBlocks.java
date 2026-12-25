package com.silkpanda.artilian.registry;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.boss.BossAltarBlock;
import com.silkpanda.artilian.darksky.BlackPoolBlock;
import com.silkpanda.artilian.darksky.BoltwoodPlanksBlock;
import com.silkpanda.artilian.darksky.ChargedThunderstoneBlock;
import com.silkpanda.artilian.darksky.DarkSkyPlantBlock;
import com.silkpanda.artilian.darksky.GravestoneBlock;
import com.silkpanda.artilian.darksky.ScreamingLogBlock;
import com.silkpanda.artilian.darksky.ThundercloudBlock;
import com.silkpanda.artilian.decor.BiomeLanternBlock;
import com.silkpanda.artilian.decor.DisplayRackBlock;
import com.silkpanda.artilian.decor.PetBedBlock;
import com.silkpanda.artilian.decor.PetPerchBlock;
import com.silkpanda.artilian.decor.TrophyPedestalBlock;
import com.silkpanda.artilian.mech.MechBayBlock;
import com.silkpanda.artilian.dimension.GazingPortalBlock;
import com.silkpanda.artilian.dimension.PrimalPortalBlock;
import com.silkpanda.artilian.dimension.ThirdRealmPortalBlock;
import com.silkpanda.artilian.dragon.DragonEggBlock;
import com.silkpanda.artilian.gear.WatcherglassOreBlock;
import com.silkpanda.artilian.pet.PetBattleArenaBlock;
import com.silkpanda.artilian.quest.QuestBoardBlock;
import com.silkpanda.artilian.tnt.ArtilianTntBlock;
import com.silkpanda.artilian.tnt.TntVariant;
import com.silkpanda.artilian.worldgen.ArtilianTreeGrowers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ArtilianBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArtilianMod.MODID);

    public static final DeferredBlock<Block> SUNSTEEL_ORE = BLOCKS.register("sunsteel_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)));

    public static final DeferredBlock<Block> DEEPSLATE_SUNSTEEL_ORE = BLOCKS.register("deepslate_sunsteel_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(SUNSTEEL_ORE.get())
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE)));

    public static final DeferredBlock<Block> SUNSTEEL_BLOCK = BLOCKS.register("sunsteel_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<Block> STARLIGHT_CRYSTAL_ORE = BLOCKS.register("starlight_crystal_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .lightLevel(state -> 10)));

    public static final DeferredBlock<Block> DEEPSLATE_STARLIGHT_CRYSTAL_ORE = BLOCKS.register("deepslate_starlight_crystal_ore",
            () -> new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.ofFullCopy(STARLIGHT_CRYSTAL_ORE.get())
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE)
                    .lightLevel(state -> 10)));

    public static final DeferredBlock<Block> STARLIGHT_CRYSTAL_BLOCK = BLOCKS.register("starlight_crystal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIAMOND)
                    .instrument(NoteBlockInstrument.CHIME)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14)));

    // Custom TNTs (Phase 1 Stage 4)
    public static final DeferredBlock<ArtilianTntBlock> PARTY_TNT = BLOCKS.register("party_tnt",
            () -> new ArtilianTntBlock(TntVariant.PARTY,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<ArtilianTntBlock> BOUNCE_TNT = BLOCKS.register("bounce_tnt",
            () -> new ArtilianTntBlock(TntVariant.BOUNCE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final DeferredBlock<ArtilianTntBlock> FROST_NOVA_TNT = BLOCKS.register("frost_nova_tnt",
            () -> new ArtilianTntBlock(TntVariant.FROST_NOVA,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.ICE)));
    public static final DeferredBlock<ArtilianTntBlock> CLUSTER_QUARRY_TNT = BLOCKS.register("cluster_quarry_tnt",
            () -> new ArtilianTntBlock(TntVariant.CLUSTER_QUARRY,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<ArtilianTntBlock> STARLIGHT_GRAVITY_TNT = BLOCKS.register("starlight_gravity_tnt",
            () -> new ArtilianTntBlock(TntVariant.STARLIGHT_GRAVITY,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<ArtilianTntBlock> BRIMSTONE_METEOR_TNT = BLOCKS.register("brimstone_meteor_tnt",
            () -> new ArtilianTntBlock(TntVariant.BRIMSTONE_METEOR,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<ArtilianTntBlock> DRAGONFIRE_MEGA_TNT = BLOCKS.register("dragonfire_mega_tnt",
            () -> new ArtilianTntBlock(TntVariant.DRAGONFIRE_MEGA,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.EMERALD)));

    // Crystal Canopy Woods (Phase 2 Stage 1)
    public static final DeferredBlock<Block> CRYSTAL_TURF = BLOCKS.register("crystal_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final DeferredBlock<RotatedPillarBlock> CRYSTAL_CANOPY_LOG = BLOCKS.register("crystal_canopy_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_BLUE)));

    public static final DeferredBlock<Block> CRYSTAL_CANOPY_PLANKS = BLOCKS.register("crystal_canopy_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.COLOR_PURPLE)));

    // Building-block variants (Structure Rebuild Stage 1)
    public static final DeferredBlock<StairBlock> CRYSTAL_CANOPY_STAIRS = BLOCKS.register("crystal_canopy_stairs",
            () -> new StairBlock(CRYSTAL_CANOPY_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<SlabBlock> CRYSTAL_CANOPY_SLAB = BLOCKS.register("crystal_canopy_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<FenceBlock> CRYSTAL_CANOPY_FENCE = BLOCKS.register("crystal_canopy_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                    .mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<FenceGateBlock> CRYSTAL_CANOPY_FENCE_GATE = BLOCKS.register("crystal_canopy_fence_gate",
            () -> new FenceGateBlock(WoodType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
                            .mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<DoorBlock> CRYSTAL_CANOPY_DOOR = BLOCKS.register("crystal_canopy_door",
            () -> new DoorBlock(BlockSetType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
                            .mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<TrapDoorBlock> CRYSTAL_CANOPY_TRAPDOOR = BLOCKS.register("crystal_canopy_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)
                            .mapColor(MapColor.COLOR_PURPLE)));

    public static final DeferredBlock<LeavesBlock> CRYSTAL_CANOPY_LEAVES = BLOCKS.register("crystal_canopy_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.COLOR_CYAN)
                    .lightLevel(state -> 6)));

    public static final DeferredBlock<SaplingBlock> CRYSTAL_CANOPY_SAPLING = BLOCKS.register("crystal_canopy_sapling",
            () -> new SaplingBlock(ArtilianTreeGrowers.CRYSTAL_CANOPY,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.COLOR_CYAN)
                            .lightLevel(state -> 4)));

    public static final DeferredBlock<FlowerBlock> CRYSTAL_BLOOM = BLOCKS.register("crystal_bloom",
            () -> new FlowerBlock(MobEffects.GLOWING, 5.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION)
                            .mapColor(MapColor.COLOR_MAGENTA)
                            .lightLevel(state -> 9)));

    // Emberbloom Meadows (Phase 2 Stage 2)
    public static final DeferredBlock<Block> EMBER_TURF = BLOCKS.register("ember_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final DeferredBlock<RotatedPillarBlock> EMBERWOOD_LOG = BLOCKS.register("emberwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_ORANGE)));

    public static final DeferredBlock<Block> EMBERWOOD_PLANKS = BLOCKS.register("emberwood_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.COLOR_ORANGE)));

    // Building-block variants (Structure Rebuild Stage 1)
    public static final DeferredBlock<StairBlock> EMBERWOOD_STAIRS = BLOCKS.register("emberwood_stairs",
            () -> new StairBlock(EMBERWOOD_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<SlabBlock> EMBERWOOD_SLAB = BLOCKS.register("emberwood_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<FenceBlock> EMBERWOOD_FENCE = BLOCKS.register("emberwood_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                    .mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<FenceGateBlock> EMBERWOOD_FENCE_GATE = BLOCKS.register("emberwood_fence_gate",
            () -> new FenceGateBlock(WoodType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
                            .mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<DoorBlock> EMBERWOOD_DOOR = BLOCKS.register("emberwood_door",
            () -> new DoorBlock(BlockSetType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
                            .mapColor(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<TrapDoorBlock> EMBERWOOD_TRAPDOOR = BLOCKS.register("emberwood_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.OAK,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)
                            .mapColor(MapColor.COLOR_ORANGE)));

    public static final DeferredBlock<LeavesBlock> EMBERWOOD_LEAVES = BLOCKS.register("emberwood_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.COLOR_YELLOW)
                    .lightLevel(state -> 4)));

    public static final DeferredBlock<SaplingBlock> EMBERWOOD_SAPLING = BLOCKS.register("emberwood_sapling",
            () -> new SaplingBlock(ArtilianTreeGrowers.EMBERWOOD,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.COLOR_ORANGE)
                            .lightLevel(state -> 4)));

    public static final DeferredBlock<FlowerBlock> EMBER_BLOOM = BLOCKS.register("ember_bloom",
            () -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 5.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION)
                            .mapColor(MapColor.COLOR_ORANGE)
                            .lightLevel(state -> 9)));

    // Starlight Highlands (Phase 2 Stage 2)
    public static final DeferredBlock<Block> STARLIGHT_TURF = BLOCKS.register("starlight_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)));

    public static final DeferredBlock<Block> STARLIGHT_SLATE = BLOCKS.register("starlight_slate",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0F, 6.0F)));

    // Building-block variants (Structure Rebuild Stage 1)
    public static final DeferredBlock<StairBlock> STARLIGHT_SLATE_STAIRS = BLOCKS.register("starlight_slate_stairs",
            () -> new StairBlock(STARLIGHT_SLATE.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(STARLIGHT_SLATE.get())));
    public static final DeferredBlock<SlabBlock> STARLIGHT_SLATE_SLAB = BLOCKS.register("starlight_slate_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(STARLIGHT_SLATE.get())));
    public static final DeferredBlock<WallBlock> STARLIGHT_SLATE_WALL = BLOCKS.register("starlight_slate_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(STARLIGHT_SLATE.get())));

    public static final DeferredBlock<FlowerBlock> STARLIGHT_BLOSSOM = BLOCKS.register("starlight_blossom",
            () -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION)
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .lightLevel(state -> 10)));

    // Boss Framework Stage 3
    public static final DeferredBlock<BossAltarBlock> BOSS_ALTAR = BLOCKS.register("boss_altar",
            () -> new BossAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)
                    .lightLevel(state -> 5)));

    // Phase 4 Stage 1: Eye Realm
    public static final DeferredBlock<GazingPortalBlock> GAZING_PORTAL = BLOCKS.register("gazing_portal",
            () -> new GazingPortalBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 11)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .noLootTable()));

    // Phase 4 Stage 2: Eye Realm Terrain & Trees
    public static final DeferredBlock<Block> EYE_TURF = BLOCKS.register("eye_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(0.65F)
                    .sound(SoundType.GRASS)));

    public static final DeferredBlock<Block> GAZE_STONE = BLOCKS.register("gaze_stone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(1.8F, 6.0F)));

    public static final DeferredBlock<WatcherglassOreBlock> WATCHERGLASS_ORE = BLOCKS.register("watcherglass_ore",
            () -> new WatcherglassOreBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(WatcherglassOreBlock.OPEN) ? 6 : 0)));

    public static final DeferredBlock<StairBlock> GAZE_STONE_STAIRS = BLOCKS.register("gaze_stone_stairs",
            () -> new StairBlock(GAZE_STONE.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(GAZE_STONE.get())));

    public static final DeferredBlock<SlabBlock> GAZE_STONE_SLAB = BLOCKS.register("gaze_stone_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(GAZE_STONE.get())));

    public static final DeferredBlock<WallBlock> GAZE_STONE_WALL = BLOCKS.register("gaze_stone_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(GAZE_STONE.get())));

    public static final DeferredBlock<Block> BLINKING_EYE_BLOCK = BLOCKS.register("blinking_eye_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.4F, 4.0F)
                    .lightLevel(state -> 7)));

    public static final DeferredBlock<RotatedPillarBlock> OCULAR_LOG = BLOCKS.register("ocular_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_PURPLE)));

    public static final DeferredBlock<Block> OCULAR_PLANKS = BLOCKS.register("ocular_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.COLOR_MAGENTA)));

    public static final DeferredBlock<StairBlock> OCULAR_STAIRS = BLOCKS.register("ocular_stairs",
            () -> new StairBlock(OCULAR_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_MAGENTA)));

    public static final DeferredBlock<SlabBlock> OCULAR_SLAB = BLOCKS.register("ocular_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.COLOR_MAGENTA)));

    public static final DeferredBlock<LeavesBlock> OCULAR_LEAVES = BLOCKS.register("ocular_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .lightLevel(state -> 4)));

    public static final DeferredBlock<SaplingBlock> OCULAR_SAPLING = BLOCKS.register("ocular_sapling",
            () -> new SaplingBlock(ArtilianTreeGrowers.OCULAR,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.COLOR_MAGENTA)
                            .lightLevel(state -> 5)));

    // Phase 5 Stage 1: Giant Dragon Jungle
    public static final DeferredBlock<PrimalPortalBlock> PRIMAL_PORTAL = BLOCKS.register("primal_portal",
            () -> new PrimalPortalBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 11)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .noLootTable()));

    // Phase 11 Stage 1: Third Realm
    public static final DeferredBlock<ThirdRealmPortalBlock> THIRD_REALM_PORTAL = BLOCKS.register("third_realm_portal",
            () -> new ThirdRealmPortalBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 11)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .noLootTable()));

    // Phase 5 Stage 2: Mega-Jungle Worldgen
    public static final DeferredBlock<Block> JUNGLE_TURF = BLOCKS.register("jungle_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.EMERALD)
                    .strength(0.65F)
                    .sound(SoundType.GRASS)));

    public static final DeferredBlock<Block> PRIMAL_BASALT = BLOCKS.register("primal_basalt",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.8F, 6.0F)));

    public static final DeferredBlock<StairBlock> PRIMAL_BASALT_STAIRS = BLOCKS.register("primal_basalt_stairs",
            () -> new StairBlock(PRIMAL_BASALT.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(PRIMAL_BASALT.get())));

    public static final DeferredBlock<SlabBlock> PRIMAL_BASALT_SLAB = BLOCKS.register("primal_basalt_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(PRIMAL_BASALT.get())));

    public static final DeferredBlock<WallBlock> PRIMAL_BASALT_WALL = BLOCKS.register("primal_basalt_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(PRIMAL_BASALT.get())));

    public static final DeferredBlock<Block> AMBER_MOSS = BLOCKS.register("amber_moss",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK)
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0F, 3.0F)
                    .lightLevel(state -> 8)));

    public static final DeferredBlock<RotatedPillarBlock> DRAGONWOOD_LOG = BLOCKS.register("dragonwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_BROWN)));

    public static final DeferredBlock<Block> DRAGONWOOD_PLANKS = BLOCKS.register("dragonwood_planks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.COLOR_BROWN)));

    public static final DeferredBlock<StairBlock> DRAGONWOOD_STAIRS = BLOCKS.register("dragonwood_stairs",
            () -> new StairBlock(DRAGONWOOD_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_BROWN)));

    public static final DeferredBlock<SlabBlock> DRAGONWOOD_SLAB = BLOCKS.register("dragonwood_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.COLOR_BROWN)));

    public static final DeferredBlock<LeavesBlock> DRAGONWOOD_LEAVES = BLOCKS.register("dragonwood_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.EMERALD)
                    .lightLevel(state -> 3)));

    public static final DeferredBlock<SaplingBlock> DRAGONWOOD_SAPLING = BLOCKS.register("dragonwood_sapling",
            () -> new SaplingBlock(ArtilianTreeGrowers.DRAGONWOOD,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.EMERALD)
                            .lightLevel(state -> 5)));

    // Phase 5 Stage 6: Hatchable Dragon Eggs
    public static final DeferredBlock<DragonEggBlock> CANOPY_WYVERN_EGG = BLOCKS.register("canopy_wyvern_egg",
            () -> new DragonEggBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TURTLE_EGG)
                            .mapColor(MapColor.EMERALD)
                            .strength(0.8F)
                            .lightLevel(state -> state.getValue(DragonEggBlock.HATCH) * 2 + 2),
                    ArtilianEntities.CANOPY_DRAGONLING,
                    ParticleTypes.SPORE_BLOSSOM_AIR));

    public static final DeferredBlock<DragonEggBlock> AMBER_WYVERN_EGG = BLOCKS.register("amber_wyvern_egg",
            () -> new DragonEggBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TURTLE_EGG)
                            .mapColor(MapColor.COLOR_ORANGE)
                            .strength(0.8F)
                            .lightLevel(state -> state.getValue(DragonEggBlock.HATCH) * 2 + 3),
                    ArtilianEntities.AMBER_DRAGONLING,
                    ParticleTypes.FLAME));

    public static final DeferredBlock<DragonEggBlock> STORM_GLIDEWING_EGG = BLOCKS.register("storm_glidewing_egg",
            () -> new DragonEggBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.TURTLE_EGG)
                            .mapColor(MapColor.COLOR_CYAN)
                            .strength(0.8F)
                            .lightLevel(state -> state.getValue(DragonEggBlock.HATCH) * 2 + 3),
                    ArtilianEntities.STORM_DRAGONLING,
                    ParticleTypes.ELECTRIC_SPARK));

    public static final DeferredBlock<QuestBoardBlock> QUEST_BOARD = BLOCKS.register("quest_board",
            () -> new QuestBoardBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)));

    public static final DeferredBlock<PetBattleArenaBlock> PET_BATTLE_ARENA = BLOCKS.register("pet_battle_arena",
            () -> new PetBattleArenaBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 10)));

    // Phase 9 Stage 3: Co-op Base Decor & Trophy Displays
    public static final DeferredBlock<TrophyPedestalBlock> TROPHY_PEDESTAL = BLOCKS.register("trophy_pedestal",
            () -> new TrophyPedestalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(TrophyPedestalBlock.OCCUPIED) ? 12 : 4)));

    public static final DeferredBlock<PetBedBlock> PET_BED = BLOCKS.register("pet_bed",
            () -> new PetBedBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<PetPerchBlock> PET_PERCH = BLOCKS.register("pet_perch",
            () -> new PetPerchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.8F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<DisplayRackBlock> DISPLAY_RACK = BLOCKS.register("display_rack",
            () -> new DisplayRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<BiomeLanternBlock> CRYSTAL_LANTERN = BLOCKS.register("crystal_lantern",
            () -> new BiomeLanternBlock(
                    BiomeLanternBlock.BiomeLanternVariant.CRYSTAL,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)
                            .mapColor(MapColor.COLOR_CYAN)
                            .lightLevel(state -> 15)));

    public static final DeferredBlock<BiomeLanternBlock> EMBER_LANTERN = BLOCKS.register("ember_lantern",
            () -> new BiomeLanternBlock(
                    BiomeLanternBlock.BiomeLanternVariant.EMBER,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)
                            .mapColor(MapColor.COLOR_ORANGE)
                            .lightLevel(state -> 15)));

    public static final DeferredBlock<BiomeLanternBlock> EYE_LANTERN = BLOCKS.register("eye_lantern",
            () -> new BiomeLanternBlock(
                    BiomeLanternBlock.BiomeLanternVariant.EYE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)
                            .mapColor(MapColor.COLOR_MAGENTA)
                            .lightLevel(state -> 15)));

    public static final DeferredBlock<BiomeLanternBlock> DRAGON_LANTERN = BLOCKS.register("dragon_lantern",
            () -> new BiomeLanternBlock(
                    BiomeLanternBlock.BiomeLanternVariant.DRAGON,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN)
                            .mapColor(MapColor.EMERALD)
                            .lightLevel(state -> 15)));

    // Phase 10 Stage 1: Mech Assembly Bay
    public static final DeferredBlock<MechBayBlock> MECH_BAY = BLOCKS.register("mech_bay",
            () -> new MechBayBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(state -> 6)));

    // Phase 11 Stage 2: Dark Sky
    public static final DeferredBlock<Block> STORM_TURF = BLOCKS.register("storm_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.65F)
                    .sound(SoundType.GRASS)));
    public static final DeferredBlock<SlabBlock> STORM_TURF_SLAB = BLOCKS.register("storm_turf_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(STORM_TURF.get())));

    public static final DeferredBlock<Block> THUNDERSTONE = BLOCKS.register("thunderstone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(1.8F, 6.0F)));
    public static final DeferredBlock<StairBlock> THUNDERSTONE_STAIRS = BLOCKS.register("thunderstone_stairs",
            () -> new StairBlock(THUNDERSTONE.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())));
    public static final DeferredBlock<SlabBlock> THUNDERSTONE_SLAB = BLOCKS.register("thunderstone_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())));
    public static final DeferredBlock<WallBlock> THUNDERSTONE_WALL = BLOCKS.register("thunderstone_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())));

    public static final DeferredBlock<Block> CHARGED_THUNDERSTONE = BLOCKS.register("charged_thunderstone",
            () -> new ChargedThunderstoneBlock(BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())
                    .lightLevel(state -> 9)));
    public static final DeferredBlock<WallBlock> CHARGED_THUNDERSTONE_WALL = BLOCKS.register("charged_thunderstone_wall",
            () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())
                    .lightLevel(state -> 9)));

    public static final DeferredBlock<Block> THUNDERCLOUD = BLOCKS.register("thundercloud",
            () -> new ThundercloudBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.4F)
                    .sound(SoundType.WOOL)));

    public static final DeferredBlock<Block> STORMGLASS = BLOCKS.register("stormglass",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<IronBarsBlock> STORMGLASS_PANE = BLOCKS.register("stormglass_pane",
            () -> new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE)));

    public static final DeferredBlock<RotatedPillarBlock> BOLTWOOD_LOG = BLOCKS.register("boltwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<RotatedPillarBlock> BOLTWOOD_LOG_FACE = BLOCKS.register("boltwood_log_face",
            () -> new ScreamingLogBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<Block> BOLTWOOD_PLANKS = BLOCKS.register("boltwood_planks",
            () -> new BoltwoodPlanksBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<StairBlock> BOLTWOOD_STAIRS = BLOCKS.register("boltwood_stairs",
            () -> new StairBlock(BOLTWOOD_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<SlabBlock> BOLTWOOD_SLAB = BLOCKS.register("boltwood_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                    .mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<FenceBlock> BOLTWOOD_FENCE = BLOCKS.register("boltwood_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                    .mapColor(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<LeavesBlock> BOLTWOOD_LEAVES = BLOCKS.register("boltwood_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                    .mapColor(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> BOLTWOOD_RAGS = BLOCKS.register("boltwood_rags",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .sound(SoundType.GRASS)
                    .noCollission()
                    .noOcclusion()
                    .instabreak()));
    public static final DeferredBlock<SaplingBlock> BOLTWOOD_SAPLING = BLOCKS.register("boltwood_sapling",
            () -> new SaplingBlock(ArtilianTreeGrowers.BOLTWOOD,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
                            .mapColor(MapColor.COLOR_GRAY)));

    public static final DeferredBlock<Block> STORM_LANTERN = BLOCKS.register("storm_lantern",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0F)
                    .sound(SoundType.LANTERN)
                    .lightLevel(state -> 12)));
    public static final DeferredBlock<GravestoneBlock> GRAVESTONE = BLOCKS.register("gravestone",
            () -> new GravestoneBlock(BlockBehaviour.Properties.ofFullCopy(THUNDERSTONE.get())
                    .noOcclusion()));
    public static final DeferredBlock<FlowerBlock> BONE_BLOOM = BLOCKS.register("bone_bloom",
            () -> new DarkSkyPlantBlock(MobEffects.NIGHT_VISION, 5.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION)
                            .mapColor(MapColor.SAND)
                            .lightLevel(state -> 5)));
    public static final DeferredBlock<FlowerBlock> RAIN_REED = BLOCKS.register("rain_reed",
            () -> new DarkSkyPlantBlock(MobEffects.WATER_BREATHING, 5.0F,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION)
                            .mapColor(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> BLACK_POOL = BLOCKS.register("black_pool",
            () -> new BlackPoolBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.4F)
                    .sound(SoundType.SLIME_BLOCK)
                    .noCollission()
                    .noOcclusion()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
