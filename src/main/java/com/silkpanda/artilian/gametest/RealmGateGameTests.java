package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.registry.ArtilianTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Phase 11 One Road Step 2: the Crystal Colossus opens the Eye Realm and Captain Brimstone opens the
 * Dragon Jungle, in either order, and nothing else does.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class RealmGateGameTests {

    @GameTest(template = "empty")
    public static void onlyABrimstoneDoubloonOpensTheDragonJungle(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(2, 2, 4));
        BlockPos inside = base.offset(1, 1, 0);

        int wrongTrophies = 0;
        for (Holder<Item> trophy : BuiltInRegistries.ITEM.getTagOrEmpty(ArtilianTags.Items.BOSS_DROPS)) {
            if (trophy.value() == ArtilianItems.BRIMSTONE_DOUBLOON.get()) {
                continue;
            }
            wrongTrophies++;
            DragonJunglePortalGameTests.buildLitNetherPortal(level, base, Direction.Axis.X);
            ItemEntity thrown = throwInto(level, inside, new ItemStack(trophy, 2));

            boolean travels = CommonHooks.onTravelToDimension(thrown, Level.NETHER);
            helper.assertTrue(level.getBlockState(inside).is(Blocks.NETHER_PORTAL),
                    trophy.value() + " must not open the Dragon Jungle");
            helper.assertTrue(thrown.isAlive() && thrown.getItem().getCount() == 2,
                    trophy.value() + " must not be used up");
            helper.assertTrue(!travels, trophy.value() + " must stay with the player, not fall through to the Nether");
            thrown.discard();
        }
        helper.assertTrue(wrongTrophies == 3, "Expected 3 other boss trophies, found " + wrongTrophies);

        ItemEntity doubloon = throwInto(level, inside, new ItemStack(ArtilianItems.BRIMSTONE_DOUBLOON.get(), 2));
        CommonHooks.onTravelToDimension(doubloon, Level.NETHER);
        BlockState opened = level.getBlockState(inside);
        helper.assertTrue(opened.is(ArtilianBlocks.PRIMAL_PORTAL.get()), "A Brimstone Doubloon must open the Dragon Jungle");
        helper.assertTrue(doubloon.getItem().getCount() == 1, "Opening the Dragon Jungle must use exactly 1 Doubloon");
        doubloon.discard();
        helper.succeed();
    }

    /** Only boss trophies are held back, so ordinary items still travel through Nether Portals. */
    @GameTest(template = "empty")
    public static void ordinaryItemsStillTravelThroughNetherPortals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(2, 2, 4));
        DragonJunglePortalGameTests.buildLitNetherPortal(level, base, Direction.Axis.X);
        ItemEntity thrown = throwInto(level, base.offset(1, 1, 0), new ItemStack(Items.COBBLESTONE));
        helper.assertTrue(CommonHooks.onTravelToDimension(thrown, Level.NETHER), "Cobblestone must still travel to the Nether");
        thrown.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void gazingEyeNeedsAPrismCore(GameTestHelper helper) {
        ItemStack enderEye = new ItemStack(Items.ENDER_EYE);
        ItemStack crystal = new ItemStack(ArtilianItems.STARLIGHT_CRYSTAL.get());
        ItemStack amethyst = new ItemStack(Items.AMETHYST_SHARD);
        ItemStack core = new ItemStack(ArtilianItems.PRISM_CORE.get());

        helper.assertTrue(craft(helper, 2, 2, enderEye, crystal, amethyst, ItemStack.EMPTY).isEmpty(),
                "A Gazing Eye must not be craftable without a Prism Core");
        helper.assertTrue(craft(helper, 2, 2, enderEye, crystal, amethyst, core).is(ArtilianItems.GAZING_EYE.get()),
                "A Prism Core must complete the Gazing Eye");
        helper.succeed();
    }

    /** A rematch must not cost another Gazing Eye, because each Eye now costs a Prism Core. */
    @GameTest(template = "empty")
    public static void ocularKeyIsMadeFromGazeStoneNotAnotherGazingEye(GameTestHelper helper) {
        helper.assertTrue(ocularKeyWith(helper, new ItemStack(ArtilianItems.GAZE_STONE_ITEM.get())).is(ArtilianItems.OCULAR_KEY.get()),
                "Gaze Stone must make an Ocular Key");
        helper.assertTrue(ocularKeyWith(helper, new ItemStack(ArtilianItems.GAZING_EYE.get())).isEmpty(),
                "An Ocular Key must not cost a Gazing Eye");
        helper.succeed();
    }

    /** Chests must not hand out a key to a realm the player has not opened yet. */
    @GameTest(template = "empty")
    public static void chestsNeverGiveAwayARealmKeyEarly(GameTestHelper helper) {
        Map<ResourceLocation, Resource> chests = helper.getLevel().getServer().getResourceManager()
                .listResources("loot_table/chests", id -> id.getNamespace().equals(ArtilianMod.MODID));
        helper.assertTrue(!chests.isEmpty(), "No Artilian chest loot tables found");
        Set<String> eyeRealmChests = Set.of(
                "loot_table/chests/ocular_observatory.json", "loot_table/chests/gazing_sanctum.json");
        for (Map.Entry<ResourceLocation, Resource> chest : chests.entrySet()) {
            String loot;
            try (BufferedReader reader = chest.getValue().openAsReader()) {
                loot = reader.lines().collect(Collectors.joining());
            } catch (IOException e) {
                helper.fail("Failed reading " + chest.getKey() + ": " + e.getMessage());
                return;
            }
            helper.assertTrue(!loot.contains("artilian:prism_core") && !loot.contains("artilian:brimstone_doubloon"),
                    chest.getKey() + " gives away a boss trophy that opens a realm");
            helper.assertTrue(!loot.contains("artilian:gazing_eye") || eyeRealmChests.contains(chest.getKey().getPath()),
                    chest.getKey() + " gives away a Gazing Eye outside the Eye Realm");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void theTwoRealmsCanBeOpenedInEitherOrder(GameTestHelper helper) {
        var advancements = helper.getLevel().getServer().getAdvancements();
        for (ResourceLocation boss : List.of(ArtilianAdvancements.COLOSSUS_VANQUISHER, ArtilianAdvancements.BRIMSTONE_BREAKER)) {
            ResourceLocation parent = advancements.get(boss).value().parent().orElse(null);
            helper.assertTrue(ArtilianAdvancements.STARLIGHT_SEEKER.equals(parent),
                    boss + " must branch from starlight_seeker, so neither boss waits for the other, but follows " + parent);
        }
        helper.succeed();
    }

    private static ItemEntity throwInto(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity thrown = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        level.addFreshEntity(thrown);
        return thrown;
    }

    private static ItemStack ocularKeyWith(GameTestHelper helper, ItemStack center) {
        ItemStack none = ItemStack.EMPTY;
        ItemStack crystal = new ItemStack(ArtilianItems.STARLIGHT_CRYSTAL.get());
        return craft(helper, 3, 3,
                none, new ItemStack(Items.AMETHYST_SHARD), none,
                crystal, center, crystal.copy(),
                none, new ItemStack(Items.ENDER_PEARL), none);
    }

    private static ItemStack craft(GameTestHelper helper, int width, int height, ItemStack... grid) {
        ServerLevel level = helper.getLevel();
        CraftingInput input = CraftingInput.of(width, height, List.of(grid));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }
}
