package com.silkpanda.artilian.datagen;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ArtilianRecipeProvider extends RecipeProvider {
    public ArtilianRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // A stick over a gold nugget. Cheap on purpose: nobody should be stuck without a whistle.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.CHESTER_WHISTLE.get())
                .pattern("S")
                .pattern("N")
                .define('S', Items.STICK)
                .define('N', Items.GOLD_NUGGET)
                .unlockedBy("has_gold_nugget", has(Items.GOLD_NUGGET))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.CHESTER_POUCH_UPGRADE.get())
                .pattern("LCL")
                .pattern("LSL")
                .pattern("LLL")
                .define('L', Items.LEATHER)
                .define('C', Items.CHEST)
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.CHESTER_MAGNET_CHARM.get())
                .pattern("I I")
                .pattern("S S")
                .pattern(" C ")
                .define('I', Items.IRON_INGOT)
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.CHESTER_EXPLORER_HAT.get())
                .pattern(" L ")
                .pattern("LGL")
                .define('L', Items.LEATHER)
                .define('G', Items.GOLD_NUGGET)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.CHESTER_CROWN.get())
                .pattern("S S")
                .pattern("SCS")
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.CHESTER_WIZARD_HAT.get())
                .pattern(" A ")
                .pattern("W W")
                .pattern("WCW")
                .define('A', Items.AMETHYST_SHARD)
                .define('W', Items.PURPLE_WOOL)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ArtilianItems.CHESTER_STARLIGHT_PAINT.get())
                .requires(Items.BUCKET)
                .requires(ArtilianItems.STARLIGHT_CRYSTAL.get())
                .requires(Items.BLUE_DYE)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ArtilianItems.CHESTER_DRAGONSCALE_PAINT.get())
                .requires(Items.BUCKET)
                .requires(ArtilianItems.DRAGON_SCALE.get())
                .requires(Items.GREEN_DYE)
                .unlockedBy("has_dragon_scale", has(ArtilianItems.DRAGON_SCALE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ArtilianItems.FIELD_GUIDE.get())
                .requires(Items.BOOK)
                .requires(Items.GOLD_NUGGET)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.QUEST_BOARD_ITEM.get())
                .pattern("PPP")
                .pattern("PWP")
                .pattern("PGP")
                .define('P', ItemTags.PLANKS)
                .define('W', Items.PAPER)
                .define('G', Items.GOLD_NUGGET)
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.PET_WHISTLE.get())
                .pattern(" C ")
                .pattern("SAS")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ArtilianItems.EVOLUTION_SHARD.get(), 2)
                .requires(ArtilianItems.STARLIGHT_CRYSTAL.get())
                .requires(ArtilianItems.SUNSTEEL_INGOT.get())
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.EVOLUTION_STONE.get())
                .pattern(" S ")
                .pattern("SCS")
                .pattern(" S ")
                .define('S', ArtilianItems.EVOLUTION_SHARD.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_evolution_shard", has(ArtilianItems.EVOLUTION_SHARD.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.DRAGON_SADDLE.get())
                .pattern("LDL")
                .pattern("ISI")
                .pattern(" C ")
                .define('L', Items.LEATHER)
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('I', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('S', Items.SADDLE)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_dragon_scale", has(ArtilianItems.DRAGON_SCALE.get()))
                .save(output);

        List<ItemLike> sunsteelSmeltables = List.of(
                ArtilianBlocks.SUNSTEEL_ORE.get(),
                ArtilianBlocks.DEEPSLATE_SUNSTEEL_ORE.get(),
                ArtilianItems.RAW_SUNSTEEL.get()
        );
        oreSmeltingAndBlasting(output, sunsteelSmeltables, ArtilianItems.SUNSTEEL_INGOT.get(), 0.7F, "sunsteel_ingot");

        List<ItemLike> starlightSmeltables = List.of(
                ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get(),
                ArtilianBlocks.DEEPSLATE_STARLIGHT_CRYSTAL_ORE.get()
        );
        oreSmeltingAndBlasting(output, starlightSmeltables, ArtilianItems.STARLIGHT_CRYSTAL.get(), 1.0F, "starlight_crystal");

        storageBlock(output, ArtilianItems.SUNSTEEL_INGOT.get(), ArtilianBlocks.SUNSTEEL_BLOCK.get());
        storageBlock(output, ArtilianItems.STARLIGHT_CRYSTAL.get(), ArtilianBlocks.STARLIGHT_CRYSTAL_BLOCK.get());

        gearSet(output, ArtilianItems.SUNSTEEL_INGOT.get(),
                ArtilianItems.SUNSTEEL_SWORD.get(),
                ArtilianItems.SUNSTEEL_PICKAXE.get(),
                ArtilianItems.SUNSTEEL_AXE.get(),
                ArtilianItems.SUNSTEEL_SHOVEL.get(),
                ArtilianItems.SUNSTEEL_HOE.get(),
                ArtilianItems.SUNSTEEL_HELMET.get(),
                ArtilianItems.SUNSTEEL_CHESTPLATE.get(),
                ArtilianItems.SUNSTEEL_LEGGINGS.get(),
                ArtilianItems.SUNSTEEL_BOOTS.get());

        gearSet(output, ArtilianItems.STARLIGHT_CRYSTAL.get(),
                ArtilianItems.STARLIGHT_SWORD.get(),
                ArtilianItems.STARLIGHT_PICKAXE.get(),
                ArtilianItems.STARLIGHT_AXE.get(),
                ArtilianItems.STARLIGHT_SHOVEL.get(),
                ArtilianItems.STARLIGHT_HOE.get(),
                ArtilianItems.STARLIGHT_HELMET.get(),
                ArtilianItems.STARLIGHT_CHESTPLATE.get(),
                ArtilianItems.STARLIGHT_LEGGINGS.get(),
                ArtilianItems.STARLIGHT_BOOTS.get());

        prismaticGearSet(output);

        gearSet(
                output,
                ArtilianItems.DRAGON_SCALE.get(),
                ArtilianItems.DRAGONSCALE_SWORD.get(),
                ArtilianItems.DRAGONSCALE_PICKAXE.get(),
                ArtilianItems.DRAGONSCALE_AXE.get(),
                ArtilianItems.DRAGONSCALE_SHOVEL.get(),
                ArtilianItems.DRAGONSCALE_HOE.get(),
                ArtilianItems.DRAGONSCALE_HELMET.get(),
                ArtilianItems.DRAGONSCALE_CHESTPLATE.get(),
                ArtilianItems.DRAGONSCALE_LEGGINGS.get(),
                ArtilianItems.DRAGONSCALE_BOOTS.get());

        gearSet(
                output,
                ArtilianItems.WATCHERGLASS.get(),
                ArtilianItems.WATCHERGLASS_SWORD.get(),
                ArtilianItems.WATCHERGLASS_PICKAXE.get(),
                ArtilianItems.WATCHERGLASS_AXE.get(),
                ArtilianItems.WATCHERGLASS_SHOVEL.get(),
                ArtilianItems.WATCHERGLASS_HOE.get(),
                ArtilianItems.WATCHERGLASS_HELMET.get(),
                ArtilianItems.WATCHERGLASS_CHESTPLATE.get(),
                ArtilianItems.WATCHERGLASS_LEGGINGS.get(),
                ArtilianItems.WATCHERGLASS_BOOTS.get());

        customTntRecipe(output, ArtilianBlocks.PARTY_TNT.get(), Items.SUGAR, ArtilianItems.SUNSTEEL_INGOT.get());
        customTntRecipe(output, ArtilianBlocks.BOUNCE_TNT.get(), Items.SLIME_BALL, ArtilianItems.SUNSTEEL_INGOT.get());
        customTntRecipe(output, ArtilianBlocks.FROST_NOVA_TNT.get(), Items.SNOWBALL, ArtilianItems.STARLIGHT_CRYSTAL.get());
        customTntRecipe(output, ArtilianBlocks.CLUSTER_QUARRY_TNT.get(), ArtilianItems.STARLIGHT_CRYSTAL.get(), ArtilianItems.SUNSTEEL_INGOT.get());
        customTntRecipe(output, ArtilianBlocks.STARLIGHT_GRAVITY_TNT.get(), ArtilianItems.PRISM_CORE.get(), ArtilianItems.STARLIGHT_CRYSTAL.get());
        customTntRecipe(output, ArtilianBlocks.BRIMSTONE_METEOR_TNT.get(), ArtilianItems.BRIMSTONE_DOUBLOON.get(), Items.BLAZE_POWDER);
        customTntRecipe(output, ArtilianBlocks.DRAGONFIRE_MEGA_TNT.get(), ArtilianItems.DRAGON_SCALE.get(), Items.BLAZE_POWDER);

        wandRecipes(output);

        logToPlanks(output, ArtilianBlocks.CRYSTAL_CANOPY_LOG.get(), ArtilianBlocks.CRYSTAL_CANOPY_PLANKS.get());
        logToPlanks(output, ArtilianBlocks.EMBERWOOD_LOG.get(), ArtilianBlocks.EMBERWOOD_PLANKS.get());
        logToPlanks(output, ArtilianBlocks.OCULAR_LOG.get(), ArtilianBlocks.OCULAR_PLANKS.get());
        logToPlanks(output, ArtilianBlocks.DRAGONWOOD_LOG.get(), ArtilianBlocks.DRAGONWOOD_PLANKS.get());

        ItemLike dragonwoodPlanks = ArtilianBlocks.DRAGONWOOD_PLANKS.get();
        stairBuilder(ArtilianBlocks.DRAGONWOOD_STAIRS.get(), Ingredient.of(dragonwoodPlanks))
                .unlockedBy(getHasName(dragonwoodPlanks), has(dragonwoodPlanks))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.DRAGONWOOD_SLAB.get(), dragonwoodPlanks);

        ItemLike primalBasalt = ArtilianBlocks.PRIMAL_BASALT.get();
        ItemLike primalBasaltStairs = ArtilianBlocks.PRIMAL_BASALT_STAIRS.get();
        ItemLike primalBasaltSlab = ArtilianBlocks.PRIMAL_BASALT_SLAB.get();
        ItemLike primalBasaltWall = ArtilianBlocks.PRIMAL_BASALT_WALL.get();
        stairBuilder(primalBasaltStairs, Ingredient.of(primalBasalt))
                .unlockedBy(getHasName(primalBasalt), has(primalBasalt))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, primalBasaltSlab, primalBasalt);
        wall(output, RecipeCategory.BUILDING_BLOCKS, primalBasaltWall, primalBasalt);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, primalBasaltStairs, primalBasalt);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, primalBasaltSlab, primalBasalt, 2);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, primalBasaltWall, primalBasalt);

        darkSkyRecipes(output);

        ItemLike ocularPlanks = ArtilianBlocks.OCULAR_PLANKS.get();
        stairBuilder(ArtilianBlocks.OCULAR_STAIRS.get(), Ingredient.of(ocularPlanks))
                .unlockedBy(getHasName(ocularPlanks), has(ocularPlanks))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.OCULAR_SLAB.get(), ocularPlanks);

        ItemLike gazeStone = ArtilianBlocks.GAZE_STONE.get();
        ItemLike gazeStairs = ArtilianBlocks.GAZE_STONE_STAIRS.get();
        ItemLike gazeSlab = ArtilianBlocks.GAZE_STONE_SLAB.get();
        ItemLike gazeWall = ArtilianBlocks.GAZE_STONE_WALL.get();
        stairBuilder(gazeStairs, Ingredient.of(gazeStone))
                .unlockedBy(getHasName(gazeStone), has(gazeStone))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, gazeSlab, gazeStone);
        wall(output, RecipeCategory.BUILDING_BLOCKS, gazeWall, gazeStone);
        slateStonecutting(output, gazeStairs, gazeStone, 1);
        slateStonecutting(output, gazeSlab, gazeStone, 2);
        slateStonecutting(output, gazeWall, gazeStone, 1);

        // Building-block variants (Structure Rebuild Stage 1)
        woodVariantRecipes(output,
                ArtilianBlocks.CRYSTAL_CANOPY_PLANKS.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_STAIRS.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_SLAB.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_FENCE.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_FENCE_GATE.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_DOOR.get(),
                ArtilianBlocks.CRYSTAL_CANOPY_TRAPDOOR.get());
        woodVariantRecipes(output,
                ArtilianBlocks.EMBERWOOD_PLANKS.get(),
                ArtilianBlocks.EMBERWOOD_STAIRS.get(),
                ArtilianBlocks.EMBERWOOD_SLAB.get(),
                ArtilianBlocks.EMBERWOOD_FENCE.get(),
                ArtilianBlocks.EMBERWOOD_FENCE_GATE.get(),
                ArtilianBlocks.EMBERWOOD_DOOR.get(),
                ArtilianBlocks.EMBERWOOD_TRAPDOOR.get());

        ItemLike slate = ArtilianBlocks.STARLIGHT_SLATE.get();
        ItemLike slateStairs = ArtilianBlocks.STARLIGHT_SLATE_STAIRS.get();
        ItemLike slateSlab = ArtilianBlocks.STARLIGHT_SLATE_SLAB.get();
        ItemLike slateWall = ArtilianBlocks.STARLIGHT_SLATE_WALL.get();
        stairBuilder(slateStairs, Ingredient.of(slate))
                .unlockedBy(getHasName(slate), has(slate))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, slateSlab, slate);
        wall(output, RecipeCategory.BUILDING_BLOCKS, slateWall, slate);
        // Vanilla's stonecutterResultFromBase saves under minecraft:, so build these with artilian: ids.
        slateStonecutting(output, slateStairs, slate, 1);
        slateStonecutting(output, slateSlab, slate, 2);
        slateStonecutting(output, slateWall, slate, 1);

        // Pet Capture Crystals & Biome Treats (Phase 2 Stage 3)
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.CAPTURE_CRYSTAL.get(), 2)
                .pattern(" G ")
                .pattern("ICI")
                .pattern(" G ")
                .define('G', Items.GLASS)
                .define('I', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ArtilianItems.BIOME_TREAT.get(), 4)
                .requires(ArtilianTags.Items.BIOME_BLOOMS)
                .requires(Items.SWEET_BERRIES)
                .requires(Items.SUGAR)
                .unlockedBy("has_biome_bloom", has(ArtilianTags.Items.BIOME_BLOOMS))
                .save(output);

        // Phase 3 Stage 2: Boss Altar & Crystal Colossus summon item
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.COLOSSUS_HEART.get())
                .pattern(" C ")
                .pattern("ABA")
                .pattern(" C ")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('B', ArtilianBlocks.CRYSTAL_BLOOM.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianBlocks.BOSS_ALTAR.get())
                .pattern("SCS")
                .pattern("SXS")
                .pattern("SSS")
                .define('S', ArtilianBlocks.STARLIGHT_SLATE.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('X', ArtilianItems.SUNSTEEL_INGOT.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        // Phase 3 Stage 3: Captain Brimstone summon item
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.BRIMSTONE_COMPASS.get())
                .pattern(" S ")
                .pattern("SBS")
                .pattern(" E ")
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('B', Items.BLAZE_POWDER)
                .define('E', ArtilianBlocks.EMBER_BLOOM.get())
                .unlockedBy("has_sunsteel_ingot", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        // Phase 4 Stage 6: The Great All-Seer summon item
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.OCULAR_KEY.get())
                .pattern(" A ")
                .pattern("CGC")
                .pattern(" P ")
                .define('A', Items.AMETHYST_SHARD)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', ArtilianBlocks.GAZE_STONE.get())
                .define('P', Items.ENDER_PEARL)
                .unlockedBy("has_gaze_stone", has(ArtilianBlocks.GAZE_STONE.get()))
                .save(output);

        // Phase 5 Stage 8: Embercrown Sovereign summon item
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.PRIMAL_DRAGON_CREST.get())
                .pattern(" G ")
                .pattern("DMD")
                .pattern(" B ")
                .define('G', Items.GOLD_INGOT)
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('M', ArtilianItems.AMBER_MOSS_ITEM.get())
                .define('B', Items.BLAZE_POWDER)
                .unlockedBy("has_dragon_scale", has(ArtilianItems.DRAGON_SCALE.get()))
                .save(output);

        // Phase 8 Stage 4: Pet Battle Arena
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.PET_BATTLE_ARENA_ITEM.get())
                .pattern("SCS")
                .pattern("BTB")
                .pattern("BBB")
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('B', net.minecraft.world.level.block.Blocks.STONE_BRICKS)
                .define('T', ArtilianItems.BIOME_TREAT.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        // Phase 10 Stage 1: Mech Assembly Bay & Recall Beacon
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.MECH_BAY_ITEM.get())
                .pattern("GCG")
                .pattern("IRI")
                .pattern("BBB")
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .define('B', ArtilianItems.SUNSTEEL_BLOCK_ITEM.get())
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.MECH_RECALL_BEACON.get())
                .pattern(" C ")
                .pattern("GRG")
                .pattern(" I ")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        // Phase 10 Stage 4: Material Chassis Tier Upgrade Kits
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.STARLIGHT_MECH_UPGRADE.get())
                .pattern("CSC")
                .pattern("GRG")
                .pattern("CSC")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('G', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.PRISMATIC_MECH_UPGRADE.get())
                .pattern("PBP")
                .pattern("CRC")
                .pattern("SSS")
                .define('P', ArtilianItems.PRISM_CORE.get())
                .define('B', ArtilianItems.STARLIGHT_CRYSTAL_BLOCK_ITEM.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('R', Items.REDSTONE)
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .unlockedBy("has_prism_core", has(ArtilianItems.PRISM_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.DRAGONSCALE_MECH_UPGRADE.get())
                .pattern("DDD")
                .pattern("BRB")
                .pattern("SBS")
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('B', ArtilianItems.BRIMSTONE_DOUBLOON.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .unlockedBy("has_dragon_scale", has(ArtilianItems.DRAGON_SCALE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.TWIN_STAR_MECH_UPGRADE.get())
                .pattern("LTL")
                .pattern("HRH")
                .pattern("DDD")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('L', ArtilianItems.ALL_SEERS_LENS.get())
                .define('H', ArtilianItems.SOVEREIGNS_EMBER_HEART.get())
                .define('R', ArtilianItems.STARLIGHT_CRYSTAL_BLOCK_ITEM.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        // Phase 9 Stage 3: Co-op Base Decor & Trophy Displays
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.TROPHY_PEDESTAL_ITEM.get())
                .pattern(" G ")
                .pattern(" S ")
                .pattern("LLL")
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('L', ArtilianItems.STARLIGHT_SLATE_ITEM.get())
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.PET_BED_ITEM.get())
                .pattern("W W")
                .pattern("WCW")
                .pattern("PPP")
                .define('W', ItemTags.WOOL)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('P', ArtilianItems.EMBERWOOD_PLANKS_ITEM.get())
                .unlockedBy("has_emberwood_planks", has(ArtilianItems.EMBERWOOD_PLANKS_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.PET_PERCH_ITEM.get())
                .pattern("PSP")
                .pattern(" G ")
                .pattern(" P ")
                .define('P', ArtilianItems.CRYSTAL_CANOPY_PLANKS_ITEM.get())
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('G', Items.STICK)
                .unlockedBy("has_crystal_canopy_planks", has(ArtilianItems.CRYSTAL_CANOPY_PLANKS_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.DISPLAY_RACK_ITEM.get())
                .pattern("SGS")
                .pattern("P P")
                .pattern("PPP")
                .define('S', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('G', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_sunsteel", has(ArtilianItems.SUNSTEEL_INGOT.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.CRYSTAL_LANTERN_ITEM.get())
                .pattern("NNN")
                .pattern("NBN")
                .pattern("NNN")
                .define('N', Items.IRON_NUGGET)
                .define('B', ArtilianItems.CRYSTAL_BLOOM_ITEM.get())
                .unlockedBy("has_crystal_bloom", has(ArtilianItems.CRYSTAL_BLOOM_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.EMBER_LANTERN_ITEM.get())
                .pattern("NNN")
                .pattern("NBN")
                .pattern("NNN")
                .define('N', Items.IRON_NUGGET)
                .define('B', ArtilianItems.EMBER_BLOOM_ITEM.get())
                .unlockedBy("has_ember_bloom", has(ArtilianItems.EMBER_BLOOM_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.EYE_LANTERN_ITEM.get())
                .pattern("NNN")
                .pattern("NBN")
                .pattern("NNN")
                .define('N', Items.IRON_NUGGET)
                .define('B', ArtilianItems.BLINKING_EYE_BLOCK_ITEM.get())
                .unlockedBy("has_blinking_eye_block", has(ArtilianItems.BLINKING_EYE_BLOCK_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianItems.DRAGON_LANTERN_ITEM.get())
                .pattern("NNN")
                .pattern("NBN")
                .pattern("NNN")
                .define('N', Items.GOLD_NUGGET)
                .define('B', ArtilianItems.AMBER_MOSS_ITEM.get())
                .unlockedBy("has_amber_moss", has(ArtilianItems.AMBER_MOSS_ITEM.get()))
                .save(output);
    }

    private static void slateStonecutting(RecipeOutput output, ItemLike result, ItemLike base, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy(getHasName(base), has(base))
                .save(output, ArtilianMod.id(getConversionRecipeName(result, base) + "_stonecutting"));
    }

    private static void woodVariantRecipes(
            RecipeOutput output,
            ItemLike planks,
            ItemLike stairs,
            ItemLike slab,
            ItemLike fence,
            ItemLike fenceGate,
            ItemLike door,
            ItemLike trapdoor) {
        String unlock = getHasName(planks);

        stairBuilder(stairs, Ingredient.of(planks))
                .unlockedBy(unlock, has(planks))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, slab, planks);
        fenceBuilder(fence, Ingredient.of(planks))
                .unlockedBy(unlock, has(planks))
                .save(output);
        fenceGateBuilder(fenceGate, Ingredient.of(planks))
                .unlockedBy(unlock, has(planks))
                .save(output);
        doorBuilder(door, Ingredient.of(planks))
                .unlockedBy(unlock, has(planks))
                .save(output);
        trapdoorBuilder(trapdoor, Ingredient.of(planks))
                .unlockedBy(unlock, has(planks))
                .save(output);
    }

    private static void logToPlanks(RecipeOutput output, ItemLike log, ItemLike planks) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(log)
                .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(log.asItem()).getPath(), has(log))
                .save(output);
    }

    private static void prismaticGearSet(RecipeOutput output) {
        ItemLike prism = ArtilianItems.PRISM_CORE.get();
        ItemLike doubloon = ArtilianItems.BRIMSTONE_DOUBLOON.get();
        String hasPrism = "has_prism_core";

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISMATIC_SWORD.get())
                .pattern("P")
                .pattern("D")
                .pattern("S")
                .define('P', prism)
                .define('D', doubloon)
                .define('S', Items.STICK)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.PRISMATIC_PICKAXE.get())
                .pattern("PDP")
                .pattern(" S ")
                .pattern(" S ")
                .define('P', prism)
                .define('D', doubloon)
                .define('S', Items.STICK)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.PRISMATIC_AXE.get())
                .pattern("PD")
                .pattern("PS")
                .pattern(" S")
                .define('P', prism)
                .define('D', doubloon)
                .define('S', Items.STICK)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.PRISMATIC_SHOVEL.get())
                .pattern("D")
                .pattern("S")
                .pattern("S")
                .define('D', doubloon)
                .define('S', Items.STICK)
                .unlockedBy("has_brimstone_doubloon", has(doubloon))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.PRISMATIC_HOE.get())
                .pattern("PD")
                .pattern(" S")
                .pattern(" S")
                .define('P', prism)
                .define('D', doubloon)
                .define('S', Items.STICK)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISMATIC_HELMET.get())
                .pattern("PDP")
                .pattern("P P")
                .define('P', prism)
                .define('D', doubloon)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISMATIC_CHESTPLATE.get())
                .pattern("P P")
                .pattern("PDP")
                .pattern("PPP")
                .define('P', prism)
                .define('D', doubloon)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISMATIC_LEGGINGS.get())
                .pattern("PDP")
                .pattern("P P")
                .pattern("P P")
                .define('P', prism)
                .define('D', doubloon)
                .unlockedBy(hasPrism, has(prism))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISMATIC_BOOTS.get())
                .pattern("P P")
                .pattern("D D")
                .define('P', prism)
                .define('D', doubloon)
                .unlockedBy(hasPrism, has(prism))
                .save(output);
    }

    private static void darkSkyRecipes(RecipeOutput output) {
        ItemLike planks = ArtilianBlocks.BOLTWOOD_PLANKS.get();
        logToPlanks(output, ArtilianBlocks.BOLTWOOD_LOG.get(), planks);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                .requires(ArtilianBlocks.BOLTWOOD_LOG_FACE.get())
                .unlockedBy("has_screaming_log", has(ArtilianBlocks.BOLTWOOD_LOG_FACE.get()))
                .save(output, ArtilianMod.id("boltwood_planks_from_screaming_log"));
        stairBuilder(ArtilianBlocks.BOLTWOOD_STAIRS.get(), Ingredient.of(planks))
                .unlockedBy(getHasName(planks), has(planks))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.BOLTWOOD_SLAB.get(), planks);
        fenceBuilder(ArtilianBlocks.BOLTWOOD_FENCE.get(), Ingredient.of(planks))
                .unlockedBy(getHasName(planks), has(planks))
                .save(output);

        ItemLike stone = ArtilianBlocks.THUNDERSTONE.get();
        ItemLike charged = ArtilianBlocks.CHARGED_THUNDERSTONE.get();
        ItemLike stormglass = ArtilianBlocks.STORMGLASS.get();
        stairBuilder(ArtilianBlocks.THUNDERSTONE_STAIRS.get(), Ingredient.of(stone))
                .unlockedBy(getHasName(stone), has(stone))
                .save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.THUNDERSTONE_SLAB.get(), stone);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.STORM_TURF_SLAB.get(), ArtilianBlocks.STORM_TURF.get());
        wall(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.THUNDERSTONE_WALL.get(), stone);
        wall(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.CHARGED_THUNDERSTONE_WALL.get(), charged);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.THUNDERSTONE_STAIRS.get(), stone);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.THUNDERSTONE_SLAB.get(), stone, 2);
        stonecutterResultFromBase(output, RecipeCategory.BUILDING_BLOCKS, ArtilianBlocks.THUNDERSTONE_WALL.get(), stone);
        stonecutterResultFromBase(output, RecipeCategory.DECORATIONS, ArtilianBlocks.GRAVESTONE.get(), stone);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stormglass, 8)
                .pattern("GGG")
                .pattern("GCG")
                .pattern("GGG")
                .define('G', Items.GLASS)
                .define('C', charged)
                .unlockedBy(getHasName(charged), has(charged))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianBlocks.STORMGLASS_PANE.get(), 16)
                .pattern("GGG")
                .pattern("GGG")
                .define('G', stormglass)
                .unlockedBy(getHasName(stormglass), has(stormglass))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ArtilianBlocks.STORM_LANTERN.get())
                .pattern(" P ")
                .pattern("PCP")
                .pattern(" P ")
                .define('P', planks)
                .define('C', charged)
                .unlockedBy(getHasName(charged), has(charged))
                .save(output);
    }

    private static void wandRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.SPARK_WAND.get())
                .pattern("  C")
                .pattern(" G ")
                .pattern("S  ")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.HEART_BLOOM_STAFF.get())
                .pattern("GCG")
                .pattern(" S ")
                .pattern(" S ")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', Items.GOLD_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.ZEPHYR_DASH_WAND.get())
                .pattern(" FC")
                .pattern(" GF")
                .pattern("S  ")
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('F', Items.FEATHER)
                .define('S', Items.STICK)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.PRISM_NOVA_STAFF.get())
                .pattern(" PC")
                .pattern(" SP")
                .pattern("S  ")
                .define('P', ArtilianItems.PRISM_CORE.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('S', Items.STICK)
                .unlockedBy("has_prism_core", has(ArtilianItems.PRISM_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.BRIMSTONE_METEOR_STAFF.get())
                .pattern(" DB")
                .pattern(" SD")
                .pattern("S  ")
                .define('D', ArtilianItems.BRIMSTONE_DOUBLOON.get())
                .define('B', Items.BLAZE_POWDER)
                .define('S', Items.STICK)
                .unlockedBy("has_brimstone_doubloon", has(ArtilianItems.BRIMSTONE_DOUBLOON.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.MANA_CRYSTAL.get())
                .pattern(" S ")
                .pattern("CAC")
                .pattern(" S ")
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('C', Items.AMETHYST_SHARD)
                .define('A', ArtilianItems.SUNSTEEL_INGOT.get())
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.FROST_BLOSSOM_STAFF.get())
                .pattern(" BC")
                .pattern(" NB")
                .pattern("S  ")
                .define('B', Items.BLUE_ICE)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('N', Items.SNOWBALL)
                .define('S', Items.STICK)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.BUBBLE_BOUNCE_WAND.get())
                .pattern(" LC")
                .pattern(" FL")
                .pattern("S  ")
                .define('L', Items.SLIME_BALL)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('F', Items.FEATHER)
                .define('S', Items.STICK)
                .unlockedBy("has_starlight_crystal", has(ArtilianItems.STARLIGHT_CRYSTAL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.STARFALL_LANTERN_STAFF.get())
                .pattern(" LC")
                .pattern(" GL")
                .pattern("S  ")
                .define('L', Items.LANTERN)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('G', ArtilianItems.WATCHERGLASS.get())
                .define('S', Items.STICK)
                .unlockedBy("has_watcherglass", has(ArtilianItems.WATCHERGLASS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.STARLIGHT_VORTEX_STAFF.get())
                .pattern(" EC")
                .pattern(" AE")
                .pattern("S  ")
                .define('E', Items.ENDER_PEARL)
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('A', ArtilianItems.DRAGON_SCALE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_dragon_scale", has(ArtilianItems.DRAGON_SCALE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ArtilianItems.GAZING_EYE.get())
                .requires(ArtilianItems.PRISM_CORE.get())
                .requires(Items.ENDER_EYE)
                .requires(ArtilianItems.STARLIGHT_CRYSTAL.get())
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_prism_core", has(ArtilianItems.PRISM_CORE.get()))
                .save(output);

        // Phase 5 Stage 9: Twin-Star Endgame Rewards (uniting Alex's Eye Realm & Steve's Dragon Jungle)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.TWIN_STAR_CORE.get(), 2)
                .pattern("DSD")
                .pattern("LGH")
                .pattern("DSD")
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('L', ArtilianItems.ALL_SEERS_LENS.get())
                .define('G', ArtilianItems.SUNSTEEL_INGOT.get())
                .define('H', ArtilianItems.SOVEREIGNS_EMBER_HEART.get())
                .unlockedBy("has_all_seers_lens", has(ArtilianItems.ALL_SEERS_LENS.get()))
                .unlockedBy("has_sovereigns_ember_heart", has(ArtilianItems.SOVEREIGNS_EMBER_HEART.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_BLADE.get())
                .pattern("T")
                .pattern("T")
                .pattern("R")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_STAFF.get())
                .pattern(" TC")
                .pattern(" CT")
                .pattern("R  ")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('C', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.TWIN_STAR_PICKAXE.get())
                .pattern("TST")
                .pattern(" R ")
                .pattern(" R ")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.TWIN_STAR_AXE.get())
                .pattern("TD")
                .pattern("TR")
                .pattern(" R")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.TWIN_STAR_SHOVEL.get())
                .pattern("T")
                .pattern("R")
                .pattern("R")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ArtilianItems.TWIN_STAR_HOE.get())
                .pattern("TS")
                .pattern(" R")
                .pattern(" R")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .define('R', Items.BLAZE_ROD)
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_HELMET.get())
                .pattern("DTD")
                .pattern("S S")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_CHESTPLATE.get())
                .pattern("D D")
                .pattern("STS")
                .pattern("DSD")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_LEGGINGS.get())
                .pattern("DTD")
                .pattern("S S")
                .pattern("D D")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ArtilianItems.TWIN_STAR_BOOTS.get())
                .pattern("S S")
                .pattern("DTD")
                .define('T', ArtilianItems.TWIN_STAR_CORE.get())
                .define('D', ArtilianItems.DRAGON_SCALE.get())
                .define('S', ArtilianItems.STARLIGHT_CRYSTAL.get())
                .unlockedBy("has_twin_star_core", has(ArtilianItems.TWIN_STAR_CORE.get()))
                .save(output);

        // Phase 11 Stages 3 & 4: Dark Sky Boss Summons
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.SPINDLE_EFFIGY.get())
                .pattern(" B ")
                .pattern("CSC")
                .pattern(" T ")
                .define('B', Items.BONE)
                .define('C', ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get())
                .define('S', ArtilianItems.STORM_LANTERN_ITEM.get())
                .define('T', ArtilianItems.THUNDERSTONE_ITEM.get())
                .unlockedBy("has_charged_thunderstone", has(ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ArtilianItems.BLACKOUT_CORE.get())
                .pattern("CGC")
                .pattern("ESE")
                .pattern("CTC")
                .define('C', ArtilianItems.CHARGED_THUNDERSTONE_ITEM.get())
                .define('G', ArtilianItems.STORMGLASS_ITEM.get())
                .define('E', ArtilianItems.SPINDLE_TROPHY.get())
                .define('S', ArtilianItems.TWIN_STAR_CORE.get())
                .define('T', ArtilianItems.THUNDERCLOUD_ITEM.get())
                .unlockedBy("has_spindle_trophy", has(ArtilianItems.SPINDLE_TROPHY.get()))
                .save(output);
    }

    private static void customTntRecipe(
            RecipeOutput output,
            ItemLike result,
            ItemLike topBottomAccent,
            ItemLike sideMaterial) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, result, 2)
                .pattern(" A ")
                .pattern("MTM")
                .pattern(" A ")
                .define('A', topBottomAccent)
                .define('M', sideMaterial)
                .define('T', Items.TNT)
                .unlockedBy("has_tnt", has(Items.TNT))
                .save(output);
    }

    private static void gearSet(
            RecipeOutput output,
            ItemLike material,
            ItemLike sword,
            ItemLike pickaxe,
            ItemLike axe,
            ItemLike shovel,
            ItemLike hoe,
            ItemLike helmet,
            ItemLike chestplate,
            ItemLike leggings,
            ItemLike boots) {
        String unlock = getHasName(material);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, sword)
                .pattern("M").pattern("M").pattern("S")
                .define('M', material).define('S', Items.STICK)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, pickaxe)
                .pattern("MMM").pattern(" S ").pattern(" S ")
                .define('M', material).define('S', Items.STICK)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, axe)
                .pattern("MM").pattern("MS").pattern(" S")
                .define('M', material).define('S', Items.STICK)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, shovel)
                .pattern("M").pattern("S").pattern("S")
                .define('M', material).define('S', Items.STICK)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, hoe)
                .pattern("MM").pattern(" S").pattern(" S")
                .define('M', material).define('S', Items.STICK)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, helmet)
                .pattern("MMM").pattern("M M")
                .define('M', material)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, chestplate)
                .pattern("M M").pattern("MMM").pattern("MMM")
                .define('M', material)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, leggings)
                .pattern("MMM").pattern("M M").pattern("M M")
                .define('M', material)
                .unlockedBy(unlock, has(material))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, boots)
                .pattern("M M").pattern("M M")
                .define('M', material)
                .unlockedBy(unlock, has(material))
                .save(output);
    }

    private static void oreSmeltingAndBlasting(
            RecipeOutput output,
            List<ItemLike> inputs,
            ItemLike result,
            float xp,
            String group) {
        for (ItemLike input : inputs) {
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 200)
                    .group(group)
                    .unlockedBy(getHasName(input), has(input))
                    .save(output, ArtilianMod.id(getItemName(result) + "_from_smelting_" + getItemName(input)));

            SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 100)
                    .group(group)
                    .unlockedBy(getHasName(input), has(input))
                    .save(output, ArtilianMod.id(getItemName(result) + "_from_blasting_" + getItemName(input)));
        }
    }

    private static void storageBlock(RecipeOutput output, ItemLike unpacked, ItemLike packed) {
        nineBlockStorageRecipes(
                output,
                RecipeCategory.MISC, unpacked,
                RecipeCategory.BUILDING_BLOCKS, packed,
                ArtilianMod.id(getItemName(packed)).toString(), null,
                ArtilianMod.id(getItemName(unpacked) + "_from_" + getItemName(packed)).toString(),
                getItemName(unpacked));
    }
}
