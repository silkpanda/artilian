package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.darksky.DarkSkyWeather;
import com.silkpanda.artilian.dimension.DragonJungleDimension;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.worldgen.ArtilianStructures;
import com.silkpanda.artilian.worldgen.ArtilianWorldGen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Phase 11 Stage 2: the Dark Sky's weather, blocks, trees, pools and landmarks. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class DarkSkyGameTests {
    private static final Set<Block> BANNED_TEMPLATE_BLOCKS = Set.of(
            Blocks.LAVA, Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.TNT, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK,
            Blocks.REPEATING_COMMAND_BLOCK, Blocks.SPAWNER, Blocks.STRUCTURE_BLOCK);

    // ---- Weather

    @GameTest(template = "empty")
    public static void exactlyOneStormInTenIsRedAndItFadesInAndOut(GameTestHelper helper) {
        long cycleTicks = (long) DarkSkyWeather.STORM_TICKS * DarkSkyWeather.STORMS_PER_RED;
        for (long cycle = -2; cycle < 60; cycle++) {
            long start = DarkSkyWeather.redStart(cycle);
            int length = DarkSkyWeather.redLength(cycle);
            helper.assertTrue(length >= DarkSkyWeather.RED_MIN_TICKS && length <= DarkSkyWeather.RED_MAX_TICKS,
                    "Red rain should last 2 to 3 minutes, was " + length + " ticks");
            helper.assertTrue(
                    Math.floorDiv(start, DarkSkyWeather.STORM_TICKS)
                            == Math.floorDiv(start + length - 1, DarkSkyWeather.STORM_TICKS),
                    "Red rain should stay inside one storm in cycle " + cycle);

            int redTicks = 0;
            float before = 0.0F;
            for (long tick = cycle * cycleTicks; tick < (cycle + 1) * cycleTicks; tick += 10) {
                float red = DarkSkyWeather.redStrength(tick, 0.0F);
                helper.assertTrue(red >= 0.0F && red <= 1.0F, "Red strength must stay between 0 and 1");
                helper.assertTrue(Math.abs(red - before) <= 0.11F, "The red must fade, not jump, at tick " + tick);
                before = red;
                redTicks += red > 0.0F ? 10 : 0;
            }
            helper.assertTrue(Math.abs(redTicks - length) <= 20,
                    "Cycle " + cycle + " should have one red rain of " + length + " ticks, saw " + redTicks);
        }
        helper.succeed();
    }

    /** Photosensitive players: few flashes, far apart, and each one only goes up once and down once. */
    @GameTest(template = "empty")
    public static void lightningNeverStrobes(GameTestHelper helper) {
        long lastStart = Long.MIN_VALUE / 2;
        int flashes = 0;
        for (long tick = 0; tick < 400_000; tick++) {
            DarkSkyWeather.Flash flash = DarkSkyWeather.flashAt(tick);
            if (flash == null || flash.start() == lastStart) {
                continue;
            }
            helper.assertTrue(flash.start() - lastStart >= 80,
                    "Flashes must start at least 4 seconds apart, got " + (flash.start() - lastStart) + " ticks");
            helper.assertTrue(flash.bolt() >= 0 && flash.bolt() < 4, "There are only four bolts");
            lastStart = flash.start();
            flashes++;

            int turns = 0;
            boolean rising = true;
            float before = 0.0F;
            for (int age = 0; age <= DarkSkyWeather.FLASH_TICKS; age++) {
                float now = flash.brightness(flash.start() + age, 0.0F);
                if (now != before && now > before != rising) {
                    turns++;
                    rising = now > before;
                }
                before = now;
            }
            helper.assertTrue(turns == 1 && before == 0.0F, "A flash must rise once and fall once, never flicker");
        }
        helper.assertTrue(flashes > 400, "Expected steady lightning, saw only " + flashes + " flashes");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void onlyCheatersCanCallTheRedRain(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var command = server.getCommands().getDispatcher().getRoot().getChild("artilian").getChild("redrain");
        helper.assertTrue(command != null, "/artilian redrain should exist");
        helper.assertFalse(command.canUse(server.createCommandSourceStack().withPermission(0)),
                "A normal player must not be able to call the red rain");
        helper.assertTrue(command.canUse(server.createCommandSourceStack().withPermission(2)),
                "A player with cheats should be able to call the red rain");
        helper.succeed();
    }

    // ---- Blocks

    @GameTest(template = "empty")
    public static void darkSkyBlocksHaveTheirTagsAndLight(GameTestHelper helper) {
        BlockState turf = ArtilianBlocks.STORM_TURF.get().defaultBlockState();
        helper.assertTrue(turf.is(BlockTags.DIRT) && turf.is(BlockTags.MINEABLE_WITH_SHOVEL), "Dead Turf is a kind of dirt");
        for (Block stone : List.of(ArtilianBlocks.THUNDERSTONE.get(), ArtilianBlocks.THUNDERSTONE_STAIRS.get(),
                ArtilianBlocks.THUNDERSTONE_SLAB.get(), ArtilianBlocks.THUNDERSTONE_WALL.get(),
                ArtilianBlocks.CHARGED_THUNDERSTONE.get(), ArtilianBlocks.GRAVESTONE.get())) {
            helper.assertTrue(stone.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE),
                    stone + " should be mined with a pickaxe");
        }
        for (Block wood : List.of(ArtilianBlocks.BOLTWOOD_LOG.get(), ArtilianBlocks.BOLTWOOD_LOG_FACE.get(),
                ArtilianBlocks.BOLTWOOD_PLANKS.get(), ArtilianBlocks.BOLTWOOD_FENCE.get())) {
            helper.assertTrue(wood.defaultBlockState().is(BlockTags.MINEABLE_WITH_AXE), wood + " should be cut with an axe");
        }
        helper.assertTrue(ArtilianBlocks.CHARGED_THUNDERSTONE.get().defaultBlockState().getLightEmission() == 9,
                "Charged Thunderstone should glow");
        helper.assertTrue(ArtilianBlocks.STORM_LANTERN.get().defaultBlockState().getLightEmission() == 12,
                "The Watcher Lantern should light a room");
        helper.assertTrue(ArtilianBlocks.BONE_BLOOM.get().defaultBlockState().getLightEmission() == 5,
                "Bone Bloom should glow faintly");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void thundercloudStopsFallDamageAndPoolsNeverHurt(GameTestHelper helper) {
        BlockPos ground = new BlockPos(1, 1, 1);
        helper.setBlock(ground, ArtilianBlocks.THUNDERCLOUD.get());
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, ground.above());
        float health = pig.getHealth();
        BlockState cloud = helper.getBlockState(ground);
        cloud.getBlock().fallOn(helper.getLevel(), cloud, helper.absolutePos(ground), pig, 60.0F);
        helper.assertTrue(pig.getHealth() == health, "A 60 block fall onto a Thundercloud must not hurt");

        helper.setBlock(ground.above(), ArtilianBlocks.BLACK_POOL.get());
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(pig.isAlive() && pig.getHealth() == health, "Standing in a Black Pool must not hurt");
            helper.assertTrue(helper.getBlockState(ground.above()).is(ArtilianBlocks.BLACK_POOL.get())
                            && helper.getBlockState(ground.above().east()).isAir(),
                    "A Black Pool must stay put and never spread, found " + helper.getBlockState(ground.above())
                            + " with " + helper.getBlockState(ground.above().east()) + " beside it");
            helper.succeed();
        });
    }

    // ---- Trees and pools

    @GameTest(template = "structure_arena")
    public static void deadSaplingGrowsADeadTree(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos sapling = helper.absolutePos(new BlockPos(8, 2, 8));
        level.setBlock(sapling.below(), ArtilianBlocks.STORM_TURF.get().defaultBlockState(), 3);
        level.setBlock(sapling, ArtilianBlocks.BOLTWOOD_SAPLING.get().defaultBlockState(), 3);
        SaplingBlock block = ArtilianBlocks.BOLTWOOD_SAPLING.get();
        for (int i = 0; i < 2; i++) {
            block.advanceTree(level, sapling, level.getBlockState(sapling), level.random);
        }
        helper.assertTrue(level.getBlockState(sapling).is(ArtilianBlocks.BOLTWOOD_LOG.get()),
                "The sapling should become a trunk, found " + level.getBlockState(sapling));
        int branches = 0;
        for (BlockPos pos : BlockPos.betweenClosed(sapling.offset(-7, 0, -7), sapling.offset(7, 14, 7))) {
            branches += level.getBlockState(pos).is(ArtilianBlocks.BOLTWOOD_FENCE.get()) ? 1 : 0;
        }
        helper.assertTrue(branches >= 12, "A dead tree should have grasping branches, found " + branches);
        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void p11_02_deadTreesNeverReplaceAChestOrABuild(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(8, 2, 8));
        ConfiguredFeature<?, ?> tree = feature(level, ArtilianWorldGen.BOLTWOOD_TREE);
        List<BlockPos> chests = new ArrayList<>();
        List<BlockPos> planks = new ArrayList<>();
        for (int y = 3; y <= 9; y += 2) {
            for (int[] side : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                chests.add(base.offset(side[0] * 2, y, side[1] * 2));
                planks.add(base.offset(side[0] * 3, y + 1, side[1] * 3));
            }
        }
        for (int seed = 0; seed < 40; seed++) {
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-7, 0, -7), base.offset(7, 15, 7))) {
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
                }
            }
            level.setBlock(base.below(), ArtilianBlocks.STORM_TURF.get().defaultBlockState(), 3);
            for (BlockPos pos : chests) {
                level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
                ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.DIAMOND));
            }
            planks.forEach(pos -> level.setBlock(pos, Blocks.OAK_PLANKS.defaultBlockState(), 3));

            tree.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), base);

            for (BlockPos pos : chests) {
                helper.assertTrue(level.getBlockEntity(pos) instanceof ChestBlockEntity chest
                                && chest.getItem(0).is(Items.DIAMOND),
                        "EXPLOITED P11-02: a dead tree (seed " + seed + ") deleted a chest and its items");
            }
            for (BlockPos pos : planks) {
                helper.assertTrue(level.getBlockState(pos).is(Blocks.OAK_PLANKS),
                        "EXPLOITED P11-02: a dead tree (seed " + seed + ") grew through a build");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void p11_02_poolsOnlyReplaceDeadTurf(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(8, 3, 8));
        ConfiguredFeature<?, ?> pool = feature(level, ArtilianWorldGen.BLACK_POOL);
        int pools = 0;
        for (int seed = 0; seed < 40; seed++) {
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, 1, 6))) {
                int up = pos.getY() - base.getY();
                boolean built = Math.floorMod(pos.getX() - base.getX() + pos.getZ() - base.getZ(), 5) == 2 && up == 0;
                Block block = up > 0 ? Blocks.AIR : up < 0 ? ArtilianBlocks.THUNDERSTONE.get()
                        : built ? Blocks.OAK_PLANKS : ArtilianBlocks.STORM_TURF.get();
                level.setBlock(pos, block.defaultBlockState(), 2);
            }
            pool.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), base.above());
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-6, -1, -6), base.offset(6, 0, 6))) {
                BlockState state = level.getBlockState(pos);
                boolean built = Math.floorMod(pos.getX() - base.getX() + pos.getZ() - base.getZ(), 5) == 2 && pos.getY() == base.getY();
                helper.assertFalse(built && !state.is(Blocks.OAK_PLANKS),
                        "EXPLOITED P11-02: a black pool (seed " + seed + ") replaced a build");
                helper.assertFalse(pos.getY() < base.getY() && !state.is(ArtilianBlocks.THUNDERSTONE.get()),
                        "A black pool must be one block deep");
                pools += state.is(ArtilianBlocks.BLACK_POOL.get()) ? 1 : 0;
            }
        }
        helper.assertTrue(pools >= 60, "Pools should form in open Dead Turf, found only " + pools + " pool blocks");
        helper.succeed();
    }

    // ---- Landmarks

    @GameTest(template = "structure_arena")
    public static void landmarksOnlyGenerateInTheDarkSky(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        Registry<Structure> structures = registries.registryOrThrow(Registries.STRUCTURE);
        Registry<StructureSet> sets = registries.registryOrThrow(Registries.STRUCTURE_SET);
        Registry<StructureTemplatePool> pools = registries.registryOrThrow(Registries.TEMPLATE_POOL);
        Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
        Holder<Biome> darkSky = biomes.getHolderOrThrow(ThirdRealmDimension.THIRD_REALM_BIOME);
        List<Holder<Biome>> others = List.of(
                biomes.getHolderOrThrow(EyeRealmDimension.EYE_REALM_BIOME),
                biomes.getHolderOrThrow(DragonJungleDimension.DRAGON_JUNGLE_BIOME));

        helper.assertTrue(pools.containsKey(ArtilianStructures.HOLLOW_HOUSE_POOL)
                && pools.containsKey(ArtilianStructures.GRAVEYARD_POOL), "Both landmarks need a template pool");
        for (ResourceKey<Structure> landmark : List.of(ArtilianStructures.HOLLOW_HOUSE, ArtilianStructures.GRAVEYARD)) {
            Structure structure = structures.getOrThrow(landmark);
            helper.assertTrue(structure.biomes().contains(darkSky), landmark + " belongs in the Dark Sky");
            others.forEach(biome -> helper.assertFalse(structure.biomes().contains(biome),
                    landmark + " must not generate in " + biome.getKey()));
            helper.assertTrue(structure.spawnOverrides().isEmpty(), "No mobs live in the Dark Sky until Stage 3");
            // Two sets roll their own dice, and a house once landed on top of a graveyard
            List<ResourceKey<StructureSet>> homes = sets.entrySet().stream()
                    .filter(set -> set.getValue().structures().stream().anyMatch(entry -> entry.structure().is(landmark)))
                    .map(Map.Entry::getKey).toList();
            helper.assertTrue(homes.equals(List.of(ArtilianStructures.DARK_SKY_LANDMARKS)),
                    landmark + " must be placed by the shared landmark set only, not " + homes);
        }
        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void hollowHousePlacesWithAChestYouCanClimbTo(GameTestHelper helper) {
        BlockPos origin = placeLandmark(helper, "hollow_house", ArtilianStructures.HOLLOW_HOUSE_CHEST,
                ArtilianBlocks.BOLTWOOD_PLANKS.get(), ArtilianBlocks.BOLTWOOD_LOG.get(), ArtilianBlocks.STORM_LANTERN.get());
        ServerLevel level = helper.getLevel();
        for (int y = 2; y <= 6; y++) {
            BlockPos rung = origin.offset(3, y, 6);
            BlockState ladder = level.getBlockState(rung);
            helper.assertTrue(ladder.is(Blocks.LADDER) && ladder.canSurvive(level, rung),
                    "Ladder rung " + y + " should hang on the wall, found " + ladder);
            helper.assertTrue(level.getBlockState(rung.relative(ladder.getValue(LadderBlock.FACING))).isAir() || y == 6,
                    "The ladder should be reachable at height " + y);
        }
        helper.assertTrue(level.isEmptyBlock(origin.offset(3, 7, 6)) && level.isEmptyBlock(origin.offset(3, 8, 6)),
                "There should be headroom at the top of the ladder");
        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void graveyardPlacesWithAChestInTheCrypt(GameTestHelper helper) {
        placeLandmark(helper, "graveyard", ArtilianStructures.GRAVEYARD_CHEST,
                ArtilianBlocks.GRAVESTONE.get(), ArtilianBlocks.THUNDERSTONE.get(), ArtilianBlocks.BLACK_POOL.get());
        helper.succeed();
    }

    private static BlockPos placeLandmark(
            GameTestHelper helper, String name, ResourceKey<LootTable> loot, Block... mustHave) {
        ServerLevel level = helper.getLevel();
        ServerPlayer steve = ChesterTestSupport.playerInTestArea(helper, "Steve_" + name.substring(0, 5));
        StructureTemplate template = level.getStructureManager().get(ArtilianMod.id(name)).orElse(null);
        helper.assertTrue(template != null, "Missing structure template: " + name);
        Vec3i size = template.getSize();
        helper.assertTrue(size.getX() <= 16 && size.getY() <= 24 && size.getZ() <= 16, name + " is too big: " + size);

        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.assertTrue(template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, 2),
                "Failed to place " + name);
        List<ChestBlockEntity> chests = new ArrayList<>();
        List<Block> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
            Block block = level.getBlockState(pos).getBlock();
            helper.assertFalse(BANNED_TEMPLATE_BLOCKS.contains(block), name + " contains banned block " + block);
            found.add(block);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chests.add(chest);
            }
        }
        for (Block block : mustHave) {
            helper.assertTrue(found.contains(block), name + " should contain " + block);
        }
        helper.assertTrue(chests.size() == 1, name + " should hold exactly 1 chest, found " + chests.size());
        ChestBlockEntity chest = chests.getFirst();
        helper.assertTrue(loot.equals(chest.getLootTable()), name + " has the wrong loot table: " + chest.getLootTable());
        helper.assertTrue(level.isEmptyBlock(chest.getBlockPos().above()), "The chest in " + name + " must be able to open");
        chest.unpackLootTable(steve);
        helper.assertTrue(chest.countItem(ArtilianItems.BIOME_TREAT.get()) > 0
                        && chest.countItem(ArtilianItems.CAPTURE_CRYSTAL.get()) > 0,
                "The chest in " + name + " should hold Biome Treats and Capture Crystals");
        return origin;
    }

    private static ConfiguredFeature<?, ?> feature(ServerLevel level, ResourceKey<ConfiguredFeature<?, ?>> key) {
        return level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(key);
    }
}
