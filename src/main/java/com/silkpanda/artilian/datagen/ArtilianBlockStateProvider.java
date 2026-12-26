package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.decor.BiomeLanternBlock;
import com.silkpanda.artilian.dimension.GazingPortalBlock;
import com.silkpanda.artilian.dimension.PrimalPortalBlock;
import com.silkpanda.artilian.dimension.ThirdRealmPortalBlock;
import com.silkpanda.artilian.gear.WatcherglassOreBlock;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ArtilianBlockStateProvider extends BlockStateProvider {
    public ArtilianBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ArtilianMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleCube(ArtilianBlocks.SUNSTEEL_ORE);
        simpleCube(ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE);
        simpleCube(ArtilianBlocks.SUNSTEEL_BLOCK);
        simpleCube(ArtilianBlocks.STARLIGHT_CRYSTAL_ORE);
        simpleCube(ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE);
        simpleCube(ArtilianBlocks.STARLIGHT_CRYSTAL_BLOCK);

        tntBlock(ArtilianBlocks.PARTY_TNT);
        tntBlock(ArtilianBlocks.BOUNCE_TNT);
        tntBlock(ArtilianBlocks.FROST_NOVA_TNT);
        tntBlock(ArtilianBlocks.CLUSTER_QUARRY_TNT);
        tntBlock(ArtilianBlocks.STARLIGHT_GRAVITY_TNT);
        tntBlock(ArtilianBlocks.BRIMSTONE_METEOR_TNT);
        tntBlock(ArtilianBlocks.DRAGONFIRE_MEGA_TNT);

        turfBlock(ArtilianBlocks.CRYSTAL_TURF, "crystal_turf", mcLoc("block/dirt"));
        woodSet(
                ArtilianBlocks.CRYSTAL_CANOPY_LOG,
                ArtilianBlocks.CRYSTAL_CANOPY_PLANKS,
                ArtilianBlocks.CRYSTAL_CANOPY_LEAVES,
                ArtilianBlocks.CRYSTAL_CANOPY_SAPLING);
        woodVariants(
                ArtilianBlocks.CRYSTAL_CANOPY_PLANKS,
                ArtilianBlocks.CRYSTAL_CANOPY_STAIRS,
                ArtilianBlocks.CRYSTAL_CANOPY_SLAB,
                ArtilianBlocks.CRYSTAL_CANOPY_FENCE,
                ArtilianBlocks.CRYSTAL_CANOPY_FENCE_GATE,
                ArtilianBlocks.CRYSTAL_CANOPY_DOOR,
                ArtilianBlocks.CRYSTAL_CANOPY_TRAPDOOR);
        flowerCross(ArtilianBlocks.CRYSTAL_BLOOM);

        turfBlock(ArtilianBlocks.EMBER_TURF, "ember_turf", mcLoc("block/dirt"));
        woodSet(
                ArtilianBlocks.EMBERWOOD_LOG,
                ArtilianBlocks.EMBERWOOD_PLANKS,
                ArtilianBlocks.EMBERWOOD_LEAVES,
                ArtilianBlocks.EMBERWOOD_SAPLING);
        woodVariants(
                ArtilianBlocks.EMBERWOOD_PLANKS,
                ArtilianBlocks.EMBERWOOD_STAIRS,
                ArtilianBlocks.EMBERWOOD_SLAB,
                ArtilianBlocks.EMBERWOOD_FENCE,
                ArtilianBlocks.EMBERWOOD_FENCE_GATE,
                ArtilianBlocks.EMBERWOOD_DOOR,
                ArtilianBlocks.EMBERWOOD_TRAPDOOR);
        flowerCross(ArtilianBlocks.EMBER_BLOOM);

        turfBlock(ArtilianBlocks.STARLIGHT_TURF, "starlight_turf", modLoc("block/starlight_slate"));
        simpleCube(ArtilianBlocks.STARLIGHT_SLATE);
        simpleBlockWithItem(ArtilianBlocks.BOSS_ALTAR.get(), cubeAll(ArtilianBlocks.BOSS_ALTAR.get()));
        slateVariants(
                ArtilianBlocks.STARLIGHT_SLATE_STAIRS,
                ArtilianBlocks.STARLIGHT_SLATE_SLAB,
                ArtilianBlocks.STARLIGHT_SLATE_WALL);
        flowerCross(ArtilianBlocks.STARLIGHT_BLOSSOM);
        gazingPortalBlock();

        // Phase 4 Stage 2: Eye Realm Terrain & Trees
        turfBlock(ArtilianBlocks.EYE_TURF, "eye_turf", modLoc("block/gaze_stone"));
        simpleCube(ArtilianBlocks.GAZE_STONE);
        ModelFile eyesOpen = cubeAll(ArtilianBlocks.WATCHERGLASS_ORE.get());
        ModelFile eyesShut = models().cubeAll("watcherglass_ore_shut", modLoc("block/watcherglass_ore_shut"));
        getVariantBuilder(ArtilianBlocks.WATCHERGLASS_ORE.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(WatcherglassOreBlock.OPEN) ? eyesOpen : eyesShut).build());
        simpleBlockItem(ArtilianBlocks.WATCHERGLASS_ORE.get(), eyesOpen);
        slateVariants(
                ArtilianBlocks.GAZE_STONE_STAIRS,
                ArtilianBlocks.GAZE_STONE_SLAB,
                ArtilianBlocks.GAZE_STONE_WALL);
        simpleCube(ArtilianBlocks.BLINKING_EYE_BLOCK);
        woodSet(
                ArtilianBlocks.OCULAR_LOG,
                ArtilianBlocks.OCULAR_PLANKS,
                ArtilianBlocks.OCULAR_LEAVES,
                ArtilianBlocks.OCULAR_SAPLING);
        stairsBlock(ArtilianBlocks.OCULAR_STAIRS.get(), blockTexture(ArtilianBlocks.OCULAR_PLANKS.get()));
        simpleBlockItem(ArtilianBlocks.OCULAR_STAIRS.get(),
                models().getExistingFile(modLoc("block/ocular_stairs")));
        slabBlock(ArtilianBlocks.OCULAR_SLAB.get(),
                blockTexture(ArtilianBlocks.OCULAR_PLANKS.get()),
                blockTexture(ArtilianBlocks.OCULAR_PLANKS.get()));
        simpleBlockItem(ArtilianBlocks.OCULAR_SLAB.get(),
                models().getExistingFile(modLoc("block/ocular_slab")));

        // Phase 5 Stage 1: Giant Dragon Jungle
        portalBlock(ArtilianBlocks.PRIMAL_PORTAL.get(), "primal_portal", PrimalPortalBlock.AXIS);

        // Phase 11 Stage 1: Third Realm
        portalBlock(ArtilianBlocks.THIRD_REALM_PORTAL.get(), "third_realm_portal", ThirdRealmPortalBlock.AXIS);

        // Phase 5 Stage 2: Mega-Jungle Worldgen
        turfBlock(ArtilianBlocks.JUNGLE_TURF, "jungle_turf", mcLoc("block/dirt"));
        simpleCube(ArtilianBlocks.PRIMAL_BASALT);
        slateVariants(
                ArtilianBlocks.PRIMAL_BASALT_STAIRS,
                ArtilianBlocks.PRIMAL_BASALT_SLAB,
                ArtilianBlocks.PRIMAL_BASALT_WALL);
        simpleCube(ArtilianBlocks.AMBER_MOSS);
        woodSet(
                ArtilianBlocks.DRAGONWOOD_LOG,
                ArtilianBlocks.DRAGONWOOD_PLANKS,
                ArtilianBlocks.DRAGONWOOD_LEAVES,
                ArtilianBlocks.DRAGONWOOD_SAPLING);
        stairsBlock(ArtilianBlocks.DRAGONWOOD_STAIRS.get(), blockTexture(ArtilianBlocks.DRAGONWOOD_PLANKS.get()));
        simpleBlockItem(ArtilianBlocks.DRAGONWOOD_STAIRS.get(),
                models().getExistingFile(modLoc("block/dragonwood_stairs")));
        slabBlock(ArtilianBlocks.DRAGONWOOD_SLAB.get(),
                blockTexture(ArtilianBlocks.DRAGONWOOD_PLANKS.get()),
                blockTexture(ArtilianBlocks.DRAGONWOOD_PLANKS.get()));
        simpleBlockItem(ArtilianBlocks.DRAGONWOOD_SLAB.get(),
                models().getExistingFile(modLoc("block/dragonwood_slab")));

        darkSkyBlocks();

        // Phase 5 Stage 6: Hatchable Dragon Eggs
        dragonEggBlock(ArtilianBlocks.CANOPY_WYVERN_EGG.get(), "canopy_wyvern_egg");
        dragonEggBlock(ArtilianBlocks.AMBER_WYVERN_EGG.get(), "amber_wyvern_egg");
        dragonEggBlock(ArtilianBlocks.STORM_GLIDEWING_EGG.get(), "storm_glidewing_egg");

        var questBoardModel = models().orientable(
                "quest_board",
                modLoc("block/quest_board_side"),
                modLoc("block/quest_board_front"),
                modLoc("block/quest_board_top"))
                .texture("bottom", modLoc("block/quest_board_bottom"));
        horizontalBlock(ArtilianBlocks.QUEST_BOARD.get(), questBoardModel);
        simpleBlockItem(ArtilianBlocks.QUEST_BOARD.get(), questBoardModel);

        var mechBayModel = models().orientable(
                "mech_bay",
                modLoc("block/mech_bay_side"),
                modLoc("block/mech_bay_front"),
                modLoc("block/mech_bay_top"))
                .texture("bottom", modLoc("block/mech_bay_bottom"));
        horizontalBlock(ArtilianBlocks.MECH_BAY.get(), mechBayModel);
        simpleBlockItem(ArtilianBlocks.MECH_BAY.get(), mechBayModel);

        simpleBlockWithItem(ArtilianBlocks.PET_BATTLE_ARENA.get(), models().cubeBottomTop(
                "pet_battle_arena",
                modLoc("block/pet_battle_arena_side"),
                modLoc("block/pet_battle_arena_bottom"),
                modLoc("block/pet_battle_arena_top")));

        // Phase 9 Stage 3: Co-op Base Decor & Trophy Displays
        var trophyPedestalModel = models().getExistingFile(modLoc("block/trophy_pedestal"));
        horizontalBlock(ArtilianBlocks.TROPHY_PEDESTAL.get(), trophyPedestalModel);
        simpleBlockItem(ArtilianBlocks.TROPHY_PEDESTAL.get(), trophyPedestalModel);

        var petBedModel = models().getExistingFile(modLoc("block/pet_bed"));
        horizontalBlock(ArtilianBlocks.PET_BED.get(), petBedModel);
        simpleBlockItem(ArtilianBlocks.PET_BED.get(), petBedModel);

        var petPerchModel = models().getExistingFile(modLoc("block/pet_perch"));
        horizontalBlock(ArtilianBlocks.PET_PERCH.get(), petPerchModel);
        simpleBlockItem(ArtilianBlocks.PET_PERCH.get(), petPerchModel);

        var displayRackModel = models().getExistingFile(modLoc("block/display_rack"));
        horizontalBlock(ArtilianBlocks.DISPLAY_RACK.get(), displayRackModel);
        simpleBlockItem(ArtilianBlocks.DISPLAY_RACK.get(), displayRackModel);

        biomeLanternBlock(ArtilianBlocks.CRYSTAL_LANTERN, "crystal_lantern");
        biomeLanternBlock(ArtilianBlocks.EMBER_LANTERN, "ember_lantern");
        biomeLanternBlock(ArtilianBlocks.EYE_LANTERN, "eye_lantern");
        biomeLanternBlock(ArtilianBlocks.DRAGON_LANTERN, "dragon_lantern");
    }

    /** Phase 11 Stage 2: Dark Sky. */
    private void darkSkyBlocks() {
        ResourceLocation stone = modLoc("block/thunderstone");
        ResourceLocation charged = modLoc("block/charged_thunderstone");
        ResourceLocation planks = modLoc("block/boltwood_planks");
        ResourceLocation log = modLoc("block/boltwood_log");
        ResourceLocation glass = modLoc("block/stormglass");

        turfBlock(ArtilianBlocks.STORM_TURF, "storm_turf", stone);
        slabBlock(ArtilianBlocks.STORM_TURF_SLAB.get(), modLoc("block/storm_turf"),
                modLoc("block/storm_turf_side"), stone, modLoc("block/storm_turf_top"));
        itemLikeBlock(ArtilianBlocks.STORM_TURF_SLAB);

        simpleCube(ArtilianBlocks.THUNDERSTONE);
        stairsBlock(ArtilianBlocks.THUNDERSTONE_STAIRS.get(), stone);
        itemLikeBlock(ArtilianBlocks.THUNDERSTONE_STAIRS);
        slabBlock(ArtilianBlocks.THUNDERSTONE_SLAB.get(), stone, stone);
        itemLikeBlock(ArtilianBlocks.THUNDERSTONE_SLAB);
        wallBlock(ArtilianBlocks.THUNDERSTONE_WALL.get(), stone);
        simpleBlockItem(ArtilianBlocks.THUNDERSTONE_WALL.get(), models().wallInventory("thunderstone_wall_inventory", stone));
        simpleCube(ArtilianBlocks.CHARGED_THUNDERSTONE);
        wallBlock(ArtilianBlocks.CHARGED_THUNDERSTONE_WALL.get(), charged);
        simpleBlockItem(ArtilianBlocks.CHARGED_THUNDERSTONE_WALL.get(),
                models().wallInventory("charged_thunderstone_wall_inventory", charged));
        simpleCube(ArtilianBlocks.THUNDERCLOUD);

        simpleBlockWithItem(ArtilianBlocks.STORMGLASS.get(), models().cubeAll("stormglass", glass).renderType("translucent"));
        paneBlockWithRenderType(ArtilianBlocks.STORMGLASS_PANE.get(), glass, glass, "translucent");
        itemModels().withExistingParent("stormglass_pane", mcLoc("item/generated"))
                .texture("layer0", glass)
                .renderType("translucent");

        logBlock(ArtilianBlocks.BOLTWOOD_LOG.get());
        itemLikeBlock(ArtilianBlocks.BOLTWOOD_LOG);
        axisBlock(ArtilianBlocks.BOLTWOOD_LOG_FACE.get(), modLoc("block/boltwood_log_face"), modLoc("block/boltwood_log_top"));
        itemLikeBlock(ArtilianBlocks.BOLTWOOD_LOG_FACE);
        simpleCube(ArtilianBlocks.BOLTWOOD_PLANKS);
        stairsBlock(ArtilianBlocks.BOLTWOOD_STAIRS.get(), planks);
        itemLikeBlock(ArtilianBlocks.BOLTWOOD_STAIRS);
        slabBlock(ArtilianBlocks.BOLTWOOD_SLAB.get(), planks, planks);
        itemLikeBlock(ArtilianBlocks.BOLTWOOD_SLAB);
        fenceBlock(ArtilianBlocks.BOLTWOOD_FENCE.get(), log);
        simpleBlockItem(ArtilianBlocks.BOLTWOOD_FENCE.get(), models().fenceInventory("boltwood_fence_inventory", log));
        simpleBlockWithItem(ArtilianBlocks.BOLTWOOD_LEAVES.get(), models()
                .singleTexture("boltwood_leaves", mcLoc("block/leaves"), "all", modLoc("block/boltwood_leaves"))
                .renderType("cutout_mipped"));
        simpleBlock(ArtilianBlocks.BOLTWOOD_RAGS.get(),
                models().cross("boltwood_rags", modLoc("block/boltwood_leaves")).renderType("cutout"));
        itemModels().withExistingParent("boltwood_rags", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/boltwood_leaves"));
        flowerCross(ArtilianBlocks.BOLTWOOD_SAPLING);

        simpleCube(ArtilianBlocks.STORM_LANTERN);
        flowerCross(ArtilianBlocks.BONE_BLOOM);
        flowerCross(ArtilianBlocks.RAIN_REED);

        ResourceLocation grave = modLoc("block/gravestone");
        var gravestone = models().getBuilder("gravestone")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", grave)
                .texture("grave", grave)
                .texture("plain", modLoc("block/gravestone_side"))
                .element().from(2, 0, 6).to(14, 14, 10)
                .allFaces((dir, face) -> face.texture(dir == Direction.NORTH ? "#grave" : "#plain")).end()
                .element().from(4, 14, 6).to(12, 16, 10)
                .allFaces((dir, face) -> face.texture(dir == Direction.NORTH ? "#grave" : "#plain")).end();
        horizontalBlock(ArtilianBlocks.GRAVESTONE.get(), gravestone);
        simpleBlockItem(ArtilianBlocks.GRAVESTONE.get(), gravestone);

        // The client shows the blood model instead while the red rain falls (DarkSkyPoolModel)
        poolModel("blood_pool");
        simpleBlockWithItem(ArtilianBlocks.BLACK_POOL.get(), poolModel("black_pool"));
    }

    private BlockModelBuilder poolModel(String name) {
        return models().getBuilder(name)
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/" + name))
                .texture("pool", modLoc("block/" + name))
                .element().from(0, 0, 0).to(16, 14, 16)
                .allFaces((dir, face) -> {
                    face.texture("#pool");
                    if (dir != Direction.UP) {
                        face.cullface(dir);
                    }
                }).end();
    }

    private void itemLikeBlock(DeferredBlock<? extends Block> block) {
        simpleBlockItem(block.get(), models().getExistingFile(block.getId().withPrefix("block/")));
    }

    private void biomeLanternBlock(DeferredBlock<BiomeLanternBlock> block, String name) {
        var standing = models().withExistingParent(name, mcLoc("block/template_lantern"))
                .texture("lantern", modLoc("block/" + name))
                .renderType("cutout");
        var hanging = models().withExistingParent(name + "_hanging", mcLoc("block/template_hanging_lantern"))
                .texture("lantern", modLoc("block/" + name))
                .renderType("cutout");
        getVariantBuilder(block.get())
                .partialState().with(LanternBlock.HANGING, false).modelForState().modelFile(standing).addModel()
                .partialState().with(LanternBlock.HANGING, true).modelForState().modelFile(hanging).addModel();
    }

    private void dragonEggBlock(Block block, String name) {
        var builder = getVariantBuilder(block);
        for (int stage = 0; stage <= 2; stage++) {
            var tex = modLoc("block/" + name + "_" + stage);
            var model = models().getBuilder(name + "_" + stage)
                    .parent(models().getExistingFile(mcLoc("block/block")))
                    .texture("particle", tex)
                    .texture("egg", tex)
                    .element().from(3, 0, 3).to(13, 4, 13)
                    .allFaces((dir, face) -> face.texture("#egg")).end()
                    .element().from(2, 4, 2).to(14, 10, 14)
                    .allFaces((dir, face) -> face.texture("#egg")).end()
                    .element().from(4, 10, 4).to(12, 13, 12)
                    .allFaces((dir, face) -> face.texture("#egg")).end()
                    .element().from(6, 13, 6).to(10, 15, 10)
                    .allFaces((dir, face) -> face.texture("#egg")).end();
            builder.partialState().with(com.silkpanda.artilian.dragon.DragonEggBlock.HATCH, stage)
                    .modelForState().modelFile(model).addModel();
        }
        simpleBlockItem(block, models().getExistingFile(modLoc("block/" + name + "_0")));
    }

    private void gazingPortalBlock() {
        portalBlock(ArtilianBlocks.GAZING_PORTAL.get(), "gazing_portal", GazingPortalBlock.AXIS);
    }

    private void portalBlock(Block block, String name, EnumProperty<Direction.Axis> axisProp) {
        var nsModel = models().withExistingParent(name + "_ns", mcLoc("block/nether_portal_ns"))
                .texture("particle", modLoc("block/" + name))
                .texture("portal", modLoc("block/" + name))
                .renderType("translucent");
        var ewModel = models().withExistingParent(name + "_ew", mcLoc("block/nether_portal_ew"))
                .texture("particle", modLoc("block/" + name))
                .texture("portal", modLoc("block/" + name))
                .renderType("translucent");
        getVariantBuilder(block)
                .partialState().with(axisProp, Direction.Axis.X)
                .modelForState().modelFile(nsModel).addModel()
                .partialState().with(axisProp, Direction.Axis.Z)
                .modelForState().modelFile(ewModel).addModel();
    }

    private void turfBlock(DeferredBlock<Block> block, String name, ResourceLocation bottomTexture) {
        simpleBlockWithItem(block.get(), models().cubeBottomTop(
                name,
                modLoc("block/" + name + "_side"),
                bottomTexture,
                modLoc("block/" + name + "_top")));
    }

    private void woodSet(
            DeferredBlock<RotatedPillarBlock> log,
            DeferredBlock<Block> planks,
            DeferredBlock<LeavesBlock> leaves,
            DeferredBlock<SaplingBlock> sapling) {
        String logName = BuiltInRegistries.BLOCK.getKey(log.get()).getPath();
        logBlock(log.get());
        simpleBlockItem(log.get(), models().getExistingFile(modLoc("block/" + logName)));
        simpleCube(planks);
        String leavesName = BuiltInRegistries.BLOCK.getKey(leaves.get()).getPath();
        simpleBlockWithItem(leaves.get(),
                models().singleTexture(leavesName, mcLoc("block/leaves"), "all", modLoc("block/" + leavesName))
                        .renderType("cutout_mipped"));
        flowerCross(sapling);
    }

    private void woodVariants(
            DeferredBlock<Block> planks,
            DeferredBlock<StairBlock> stairs,
            DeferredBlock<SlabBlock> slab,
            DeferredBlock<FenceBlock> fence,
            DeferredBlock<FenceGateBlock> fenceGate,
            DeferredBlock<DoorBlock> door,
            DeferredBlock<TrapDoorBlock> trapdoor) {
        String planksName = BuiltInRegistries.BLOCK.getKey(planks.get()).getPath();
        String wood = planksName.replace("_planks", "");
        ResourceLocation planksTexture = modLoc("block/" + planksName);

        stairsBlock(stairs.get(), planksTexture);
        simpleBlockItem(stairs.get(), models().getExistingFile(modLoc("block/" + wood + "_stairs")));
        slabBlock(slab.get(), modLoc("block/" + planksName), planksTexture);
        simpleBlockItem(slab.get(), models().getExistingFile(modLoc("block/" + wood + "_slab")));
        fenceBlock(fence.get(), planksTexture);
        simpleBlockItem(fence.get(), models().fenceInventory(wood + "_fence_inventory", planksTexture));
        fenceGateBlock(fenceGate.get(), planksTexture);
        simpleBlockItem(fenceGate.get(), models().getExistingFile(modLoc("block/" + wood + "_fence_gate")));
        doorBlockWithRenderType(door.get(),
                modLoc("block/" + wood + "_door_bottom"),
                modLoc("block/" + wood + "_door_top"),
                "cutout");
        trapdoorBlockWithRenderType(trapdoor.get(), modLoc("block/" + wood + "_trapdoor"), true, "cutout");
        simpleBlockItem(trapdoor.get(), models().getExistingFile(modLoc("block/" + wood + "_trapdoor_bottom")));
    }

    private void slateVariants(
            DeferredBlock<StairBlock> stairs,
            DeferredBlock<SlabBlock> slab,
            DeferredBlock<WallBlock> wall) {
        String stone = BuiltInRegistries.BLOCK.getKey(stairs.get()).getPath().replace("_stairs", "");
        ResourceLocation texture = modLoc("block/" + stone);

        stairsBlock(stairs.get(), texture);
        simpleBlockItem(stairs.get(), models().getExistingFile(modLoc("block/" + stone + "_stairs")));
        slabBlock(slab.get(), texture, texture);
        simpleBlockItem(slab.get(), models().getExistingFile(modLoc("block/" + stone + "_slab")));
        wallBlock(wall.get(), texture);
        simpleBlockItem(wall.get(), models().wallInventory(stone + "_wall_inventory", texture));
    }

    private void flowerCross(DeferredBlock<? extends Block> block) {
        String name = BuiltInRegistries.BLOCK.getKey(block.get()).getPath();
        simpleBlock(block.get(),
                models().cross(name, modLoc("block/" + name)).renderType("cutout"));
    }

    private void simpleCube(DeferredBlock<Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void tntBlock(DeferredBlock<? extends Block> block) {
        String name = BuiltInRegistries.BLOCK.getKey(block.get()).getPath();
        simpleBlockWithItem(block.get(), models().cubeBottomTop(
                name,
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_bottom"),
                modLoc("block/" + name + "_top")));
    }
}
