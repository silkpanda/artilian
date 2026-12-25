package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.boss.BossAltarBlockEntity;
import com.silkpanda.artilian.dimension.DragonJungleDimension;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.worldgen.ArtilianBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Phase 11, One Road step 3: every boss has a home in its own biome, with a Boss Altar that works there. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class BossHomeGameTests {
    private static final BlockPos ORIGIN = new BlockPos(1, 1, 1);

    private static final Map<String, ResourceKey<Biome>> HOMES = Map.of(
            "crystal_colossus_arena", ArtilianBiomes.CRYSTAL_CANOPY_WOODS,
            "brimstone_bastion", ArtilianBiomes.EMBERBLOOM_MEADOWS,
            "gazing_sanctum", EyeRealmDimension.EYE_REALM_BIOME,
            "dragon_sanctum", DragonJungleDimension.DRAGON_JUNGLE_BIOME);

    @GameTest(template = "empty")
    public static void everyBossHomeGeneratesOnlyInItsOwnBiome(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        List<String> wrong = new ArrayList<>();
        HOMES.forEach((home, biome) -> {
            Structure structure = registries.registryOrThrow(Registries.STRUCTURE).get(ArtilianMod.id(home));
            if (structure == null) {
                wrong.add(home + " does not exist");
                return;
            }
            for (Holder<Biome> other : registries.registryOrThrow(Registries.BIOME).holders().toList()) {
                if (structure.biomes().contains(other) != other.is(biome)) {
                    wrong.add(home + (other.is(biome) ? " is missing from " : " also generates in ") + other.getRegisteredName());
                }
            }
            boolean placed = registries.registryOrThrow(Registries.STRUCTURE_SET).stream().anyMatch(set ->
                    set.structures().stream().anyMatch(entry -> entry.structure().is(ArtilianMod.id(home))));
            if (!placed) {
                wrong.add(home + " is in no structure set, so it never generates");
            }
        });
        helper.assertTrue(wrong.isEmpty(), "Boss homes: " + String.join("; ", wrong));
        helper.succeed();
    }

    @GameTest(template = "structure_arena")
    public static void crystalColossusCanBeSummonedAtHome(GameTestHelper helper) {
        summonAtHome(helper, "crystal_colossus_arena", ArtilianItems.COLOSSUS_HEART, ArtilianEntities.CRYSTAL_COLOSSUS);
    }

    @GameTest(template = "structure_arena")
    public static void captainBrimstoneCanBeSummonedAtHome(GameTestHelper helper) {
        summonAtHome(helper, "brimstone_bastion", ArtilianItems.BRIMSTONE_COMPASS, ArtilianEntities.CAPTAIN_BRIMSTONE);
    }

    @GameTest(template = "structure_arena")
    public static void greatAllSeerCanBeSummonedAtHome(GameTestHelper helper) {
        summonAtHome(helper, "gazing_sanctum", ArtilianItems.OCULAR_KEY, ArtilianEntities.GREAT_ALL_SEER);
    }

    @GameTest(template = "structure_arena")
    public static void embercrownSovereignCanBeSummonedAtHome(GameTestHelper helper) {
        summonAtHome(helper, "dragon_sanctum", ArtilianItems.PRIMAL_DRAGON_CREST, ArtilianEntities.EMBERCROWN_SOVEREIGN);
    }

    @GameTest(template = "structure_arena")
    public static void dragonSanctumChestHoldsTheCrestAndNothingInItBurns(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3i size = place(helper, "dragon_sanctum");
        helper.assertTrue(size.getX() <= 16 && size.getY() <= 20 && size.getZ() <= 16,
                "Dragon Sanctum is bigger than 16x20x16: " + size);

        Set<Block> banned = Set.of(Blocks.LAVA, Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.MAGMA_BLOCK, Blocks.TNT,
                Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK,
                Blocks.SPAWNER, Blocks.STRUCTURE_BLOCK);
        List<ChestBlockEntity> chests = new ArrayList<>();
        for (BlockPos pos : inside(helper, size)) {
            Block block = level.getBlockState(pos).getBlock();
            helper.assertFalse(banned.contains(block), "Dragon Sanctum contains " + block);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chests.add(chest);
            }
        }
        helper.assertTrue(chests.size() == 1, "Expected 1 chest in the Dragon Sanctum, found " + chests.size());

        ServerPlayer steve = ChesterTestSupport.playerInTestArea(helper, "SteveSanctum");
        ChestBlockEntity chest = chests.get(0);
        chest.unpackLootTable(steve);
        helper.assertTrue(chest.countItem(ArtilianItems.PRIMAL_DRAGON_CREST.get()) == 1,
                "The Dragon Sanctum chest must hold 1 Primal Dragon Crest");
        helper.assertTrue(chest.countItem(ArtilianItems.BIOME_TREAT.get()) > 0,
                "The Dragon Sanctum chest must hold Biome Treats");
        helper.succeed();
    }

    /** Both realms' boss homes are edged with these. They used to be drawn as Starlight Slate. */
    @GameTest(template = "empty")
    public static void stairsSlabsAndWallsLookLikeTheirOwnStone(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (String stone : List.of("starlight_slate", "gaze_stone", "primal_basalt")) {
            for (String part : List.of("stairs", "stairs_inner", "stairs_outer", "slab", "slab_top", "wall_post", "wall_side", "wall_inventory")) {
                String model = "assets/artilian/models/block/" + stone + "_" + part + ".json";
                try (InputStream in = BossHomeGameTests.class.getClassLoader().getResourceAsStream(model)) {
                    if (in == null || !new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("\"artilian:block/" + stone + "\"")) {
                        wrong.add(stone + "_" + part);
                    }
                } catch (IOException e) {
                    wrong.add(stone + "_" + part + ": " + e.getMessage());
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "Drawn with another stone's texture, or no model: " + String.join(", ", wrong));
        helper.succeed();
    }

    /** Builds the home, uses its altar like a player would, and checks the boss that comes out has room to stand. */
    private static void summonAtHome(
            GameTestHelper helper, String home, Supplier<? extends Item> summonItem, Supplier<? extends EntityType<?>> boss) {
        ServerLevel level = helper.getLevel();
        Vec3i size = place(helper, home);
        List<BlockPos> altars = new ArrayList<>();
        for (BlockPos pos : inside(helper, size)) {
            if (level.getBlockState(pos).is(ArtilianBlocks.BOSS_ALTAR.get())) {
                altars.add(pos.immutable());
            }
        }
        helper.assertTrue(altars.size() == 1, "Expected 1 Boss Altar in " + home + ", found " + altars.size());
        BlockPos altar = altars.get(0);
        for (int up = 1; up <= 6; up++) {
            helper.assertTrue(level.getBlockState(altar.above(up)).isAir(),
                    home + " has a block " + up + " above its altar");
        }

        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, "home-" + home.substring(0, 6),
                helper.relativeVec(altar.getCenter().add(2.0, 0.0, 0.0)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(summonItem.get()));
        BossFrameworkGameTests.useAltar(helper, player, altar);

        helper.runAfterDelay(BossAltarBlockEntity.COUNTDOWN_TICKS + 1, () -> {
            List<? extends Entity> bosses = level.getEntities(boss.get(), new AABB(altar).inflate(6.0), Entity::isAlive);
            boolean fits = bosses.stream().allMatch(level::noCollision);
            bosses.forEach(Entity::discard);
            level.removeBlock(altar, false);
            CustomTntGameTests.removeTestPlayer(level, player);
            helper.assertTrue(bosses.size() == 1, "Expected 1 boss at " + home + ", found " + bosses.size());
            helper.assertTrue(fits, "The boss at " + home + " is stuck in a block");
            helper.succeed();
        });
    }

    private static Vec3i place(GameTestHelper helper, String home) {
        ServerLevel level = helper.getLevel();
        StructureTemplate template = level.getStructureManager().get(ArtilianMod.id(home)).orElse(null);
        helper.assertTrue(template != null, "There is no " + home + " building");
        BlockPos origin = helper.absolutePos(ORIGIN);
        helper.assertTrue(template.placeInWorld(level, origin, origin,
                        new StructurePlaceSettings().setIgnoreEntities(true), level.random, 2),
                "Could not place " + home);
        return template.getSize();
    }

    private static Iterable<BlockPos> inside(GameTestHelper helper, Vec3i size) {
        BlockPos origin = helper.absolutePos(ORIGIN);
        return BlockPos.betweenClosed(origin, origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1));
    }
}
