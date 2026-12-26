package com.silkpanda.artilian.gametest;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.GazingPortalBlock;
import com.silkpanda.artilian.dimension.PrimalPortalBlock;
import com.silkpanda.artilian.dimension.ThirdRealmDimension;
import com.silkpanda.artilian.dimension.ThirdRealmPortalBlock;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Phase 11 Stage 1: Third Realm dimension, Twin-Star Core portal ritual, and P11-01 arrival safety. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class ThirdRealmPortalGameTests {

    @GameTest(template = "empty")
    public static void darkSkyLoadsWithSolidJaggedTerrainAndNoMobs(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        DimensionType type = registries.registryOrThrow(Registries.DIMENSION_TYPE).get(ThirdRealmDimension.THIRD_REALM_TYPE);
        helper.assertTrue(type != null, "artilian:third_realm DimensionType should be registered");
        helper.assertTrue(type.ambientLight() >= 0.2F, "Third Realm should be bright enough for kids to see");
        helper.assertTrue(type.coordinateScale() == 1.0, "Third Realm should be 1:1 with the Overworld");

        var biome = registries.registryOrThrow(Registries.BIOME).get(ThirdRealmDimension.THIRD_REALM_BIOME);
        helper.assertTrue(biome != null, "artilian:third_realm biome should be registered");
        helper.assertFalse(biome.getMobSettings().getMobs(MobCategory.CREATURE).isEmpty(),
                "Stage 3 Dark Sky pets should spawn in third_realm");
        helper.assertFalse(biome.getMobSettings().getMobs(MobCategory.MONSTER).isEmpty(),
                "Stage 3 Dark Sky enemies should spawn in third_realm");
        helper.assertTrue(type.fixedTime().isPresent(), "The Dark Sky should never see daylight");

        // The GameTest server only creates the Overworld, so decode the shipped dimension the way a real server does.
        String path = "/data/artilian/dimension/third_realm.json";
        try (var stream = ThirdRealmPortalGameTests.class.getResourceAsStream(path)) {
            helper.assertTrue(stream != null, "Missing " + path);
            var json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            LevelStem stem = LevelStem.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), json).getOrThrow();
            helper.assertTrue(stem.type().is(ThirdRealmDimension.THIRD_REALM_TYPE), "Dimension should use its own type");
            helper.assertTrue(stem.generator() instanceof NoiseBasedChunkGenerator, "The Dark Sky should have real terrain");
            NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) stem.generator();
            NoiseGeneratorSettings settings = generator.generatorSettings().value();
            helper.assertTrue(settings.defaultBlock().is(ArtilianBlocks.THUNDERSTONE.get()), "The rock should be Thunderstone");
            helper.assertTrue(settings.defaultFluid().isAir() && !settings.isAquifersEnabled(),
                    "There should be no sea to drown in");
            checkRelief(helper, generator, settings, registries);
        } catch (IOException e) {
            helper.fail("Could not read " + path + ": " + e.getMessage());
            return;
        }
        helper.succeed();
    }

    /** Samples the shape of the land over a few seeds: always ground to stand on, with real peaks. */
    private static void checkRelief(
            GameTestHelper helper,
            NoiseBasedChunkGenerator generator,
            NoiseGeneratorSettings settings,
            RegistryAccess registries) {
        LevelHeightAccessor heights = LevelHeightAccessor.create(-64, 384);
        for (long seed = 1; seed <= 3; seed++) {
            RandomState random = RandomState.create(settings, registries.lookupOrThrow(Registries.NOISE), seed);
            int low = Integer.MAX_VALUE;
            int high = Integer.MIN_VALUE;
            for (int x = -1600; x <= 1600; x += 160) {
                for (int z = -1600; z <= 1600; z += 160) {
                    int y = generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, heights, random);
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                }
            }
            LogUtils.getLogger().info("Dark Sky relief, seed {}: {} to {}", seed, low, high);
            helper.assertTrue(low > -60, "There should be ground everywhere, lowest was " + low);
            helper.assertTrue(high - low >= 50, "The Dark Sky should have peaks, got " + low + " to " + high);
        }
    }

    @GameTest(template = "empty")
    public static void twinStarCoreLightsMixedStoneFrameAndIsKept(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(2, 2, 4));
        buildFrame(level, base, ArtilianBlocks.GAZE_STONE.get(), ArtilianBlocks.PRIMAL_BASALT.get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack cores = new ItemStack(ArtilianItems.TWIN_STAR_CORE.get(), 2);
        InteractionResult result = useOnFrame(level, player, cores, base);

        helper.assertTrue(result.consumesAction(), "Twin-Star Core should light the frame");
        for (int dx = 1; dx <= 2; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                helper.assertTrue(level.getBlockState(base.offset(dx, dy, 0)).is(ArtilianBlocks.THIRD_REALM_PORTAL.get()),
                        "Portal interior at (" + dx + "," + dy + ") should be THIRD_REALM_PORTAL");
            }
        }
        helper.assertTrue(cores.getCount() == 2, "Lighting a portal must not use up a Twin-Star Core");

        level.destroyBlock(base.offset(1, 4, 0), false);
        helper.assertTrue(level.getBlockState(base.offset(1, 3, 0)).isAir(), "Breaking the frame should close the portal");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void thirdRealmPortalNeedsTheRightFrameAndKey(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(2, 2, 4));
        BlockPos inside = base.offset(1, 1, 0);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack core = new ItemStack(ArtilianItems.TWIN_STAR_CORE.get());

        buildFrame(level, base, Blocks.OBSIDIAN, Blocks.OBSIDIAN);
        useOnFrame(level, player, core, base);
        helper.assertTrue(level.getBlockState(inside).isAir(), "An Obsidian frame must not open the Third Realm");

        buildFrame(level, base, ArtilianBlocks.GAZE_STONE.get(), ArtilianBlocks.PRIMAL_BASALT.get());
        useOnFrame(level, player, new ItemStack(ArtilianItems.GAZING_EYE.get()), base);
        helper.assertTrue(level.getBlockState(inside).isAir(), "A Gazing Eye must not open the Third Realm");

        level.setBlock(base.offset(3, 2, 0), Blocks.AIR.defaultBlockState(), 3);
        useOnFrame(level, player, core, base);
        helper.assertTrue(level.getBlockState(inside).isAir(), "A broken frame must not light");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void enteringThirdRealmGrantsPathfinder(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(ArtilianAdvancements.THIRD_REALM_TRAVELER);
        helper.assertTrue(holder != null, "third_realm_traveler should be loaded");
        CriteriaTriggers.CHANGED_DIMENSION.trigger(player, Level.OVERWORLD, Level.NETHER);
        helper.assertFalse(player.getAdvancements().getOrStartProgress(holder).isDone(), "The Nether must not count");
        CriteriaTriggers.CHANGED_DIMENSION.trigger(player, Level.OVERWORLD, ThirdRealmDimension.THIRD_REALM_LEVEL);
        helper.assertTrue(player.getAdvancements().getOrStartProgress(holder).isDone(), "Entering should grant it");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p11_01_arrivalIsNeverInVoidOrRockAndHasAWayBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos hint = helper.absolutePos(new BlockPos(6, -100, 6));
        BlockPos arrival = ThirdRealmPortalBlock.createReturnPortalWithPlatform(level, hint, Direction.Axis.Z);

        helper.assertTrue(arrival.getY() >= level.getMinBuildHeight() + 8, "P11-01: arrival must never be in the void");
        for (int dy = 0; dy < 3; dy++) {
            helper.assertTrue(level.getBlockState(arrival.above(dy)).is(ArtilianBlocks.THIRD_REALM_PORTAL.get()),
                    "P11-01: arrival needs a working return portal and headroom");
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                helper.assertTrue(level.getBlockState(arrival.offset(dx, -2, dz)).is(ArtilianBlocks.PRIMAL_BASALT.get()),
                        "P11-01: the whole 5x5 landing pad must be solid");
            }
        }
        helper.succeed();
    }

    /** P11-01: coming back through a portal that lands on someone's base must not delete a chest. All three portals. */
    @GameTest(template = "tnt_arena", batch = "artilian_third_realm_arrival")
    public static void p11_01_landingPadNeverReplacesAChest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos center = helper.absolutePos(new BlockPos(7, 1, 7));
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center);
        BlockPos chestPos = ground.offset(2, 0, 2);
        BlockPos sunkenPos = ground.offset(-2, -1, -2);

        for (int portal = 0; portal < 3; portal++) {
            for (BlockPos pos : new BlockPos[] {chestPos, sunkenPos}) {
                level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
                ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.DIAMOND, 7));
            }
            BlockPos arrival = switch (portal) {
                case 0 -> ThirdRealmPortalBlock.createReturnPortalWithPlatform(level, ground, Direction.Axis.X);
                case 1 -> GazingPortalBlock.createReturnPortalWithPlatform(level, ground, Direction.Axis.X);
                default -> PrimalPortalBlock.createReturnPortalWithPlatform(level, ground, Direction.Axis.X);
            };
            for (BlockPos pos : new BlockPos[] {chestPos, sunkenPos}) {
                helper.assertTrue(level.getBlockEntity(pos) instanceof Container chest && chest.getItem(0).getCount() == 7,
                        "EXPLOITED P11-01: landing pad of portal " + portal + " deleted a chest and its items");
            }
            BlockPos.betweenClosed(arrival.offset(-2, -2, -2), arrival.offset(2, 3, 2))
                    .forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18));
        }
        level.setBlock(chestPos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(sunkenPos, Blocks.AIR.defaultBlockState(), 3);
        helper.succeed();
    }

    private static InteractionResult useOnFrame(ServerLevel level, Player player, ItemStack stack, BlockPos base) {
        BlockPos floor = base.offset(1, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return stack.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
    }

    /** A 4x5 frame on the X axis: {@code left} for the left half, {@code right} for the right half. */
    private static void buildFrame(ServerLevel level, BlockPos base, Block left, Block right) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int w = 0; w < 4; w++) {
            for (int h = 0; h < 5; h++) {
                boolean edge = w == 0 || w == 3 || h == 0 || h == 4;
                level.setBlock(base.offset(w, h, 0), edge ? (w < 2 ? left : right).defaultBlockState() : air, 3);
            }
        }
    }
}
