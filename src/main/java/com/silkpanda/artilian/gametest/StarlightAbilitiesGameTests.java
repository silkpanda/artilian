package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gear.StarlightAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Phase 6 Stage 1B/1F: Starlight weapons &amp; tools active/passive ability GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class StarlightAbilitiesGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void starstepDashHitsHostilesSparesKidSafeAndStopsAtWalls(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexStarSword", new Vec3(7.5, 2.0, 3.5));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 6));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 6));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterPos = helper.absoluteVec(new Vec3(8.5, 2.0, 6.5));
        chester.setPos(chesterPos.x, chesterPos.y, chesterPos.z);
        chester.setOwner(player);
        level.addFreshEntity(chester);

        helper.setBlock(new BlockPos(7, 2, 8), Blocks.STONE);
        helper.setBlock(new BlockPos(7, 3, 8), Blocks.STONE);

        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(7.5, 3.6, 8.5)));
        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();
        float chesterHpBefore = chester.getHealth();

        boolean cast = StarlightAbilities.castStarstepDash(level, player, ArtilianItems.STARLIGHT_SWORD.get());
        helper.assertTrue(cast, "Starstep Dash should succeed with full Mana");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Starstep Dash should damage hostile Zombie");
        helper.assertTrue(zombie.hasEffect(MobEffects.LEVITATION), "Starstep Dash should apply Levitation to Zombie");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "Starstep Dash should grant caster Slow Falling");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - StarlightAbilities.STARSTEP_DASH_MANA,
                "Starstep Dash should consume 20 Mana");

        double wallZ = helper.absoluteVec(new Vec3(7.5, 2.0, 8.0)).z;
        helper.assertTrue(player.getZ() < wallZ && player.getZ() > helper.absoluteVec(new Vec3(7.5, 2.0, 4.0)).z,
                "Starstep Dash must stop before solid wall at Z=8");
        helper.assertTrue(villager.getHealth() == villagerHpBefore && !villager.hasEffect(MobEffects.LEVITATION),
                "Starstep Dash must spare Villager");
        helper.assertTrue(chester.getHealth() == chesterHpBefore && !chester.hasEffect(MobEffects.LEVITATION),
                "Starstep Dash must spare Chester");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void cosmicSonarScansOresVacuumsItemsAndGrantsNightVision(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveStarPick", new Vec3(7.5, 2.0, 4.5));

        BlockPos starlightOrePos = new BlockPos(7, 2, 7);
        BlockPos sunsteelOrePos = new BlockPos(9, 2, 7);
        helper.setBlock(starlightOrePos, ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get());
        helper.setBlock(sunsteelOrePos, ArtilianBlocks.SUNSTEEL_ORE.get());

        Vec3 farDropPos = helper.absoluteVec(new Vec3(7.5, 2.2, 12.5));
        ItemEntity farDrop = new ItemEntity(level, farDropPos.x, farDropPos.y, farDropPos.z,
                new ItemStack(Items.DIAMOND, 3));
        level.addFreshEntity(farDrop);

        int found = StarlightAbilities.castConstellationPulse(level, player, ArtilianItems.STARLIGHT_PICKAXE.get());
        helper.assertTrue(found >= 2, "Cosmic Sonar should detect at least 2 ores, found " + found);
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Cosmic Sonar should grant Night Vision");
        helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 3,
                "Cosmic Sonar should vacuum nearby loose items into player inventory");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - StarlightAbilities.CONSTELLATION_PULSE_MANA,
                "Cosmic Sonar should consume 15 Mana");
        helper.assertTrue(helper.getBlockState(starlightOrePos).is(ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get()),
                "Cosmic Sonar must leave ores intact");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void starlitMagnetGrantsHasteAndPullsOreDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexStarMine", new Vec3(7.5, 2.0, 4.5));
        ItemStack pick = new ItemStack(ArtilianItems.STARLIGHT_PICKAXE.get());

        BlockPos orePos = helper.absolutePos(new BlockPos(7, 2, 8));
        Vec3 dropStart = helper.absoluteVec(new Vec3(7.5, 2.2, 8.5));
        ItemEntity drop = new ItemEntity(level, dropStart.x, dropStart.y, dropStart.z,
                new ItemStack(ArtilianItems.STARLIGHT_CRYSTAL.get()));
        drop.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(drop);

        double distBefore = drop.position().distanceTo(player.position());
        pick.getItem().mineBlock(pick, level, ArtilianBlocks.STARLIGHT_CRYSTAL_ORE.get().defaultBlockState(), orePos, player);
        helper.assertTrue(player.hasEffect(MobEffects.DIG_SPEED), "Starlit Magnet should grant Haste I");
        helper.assertTrue(drop.position().distanceTo(player.position()) < distBefore,
                "Starlit Magnet should pull ore drops toward player");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void gravityVortexPullsFloatsAndSparesKidSafeTargets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveStarAxe", new Vec3(7.5, 2.0, 3.5));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 9));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 7));

        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(7.5, 3.0, 7.0)));
        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();

        boolean cast = StarlightAbilities.castGravityVortex(level, player, ArtilianItems.STARLIGHT_AXE.get());
        helper.assertTrue(cast, "Gravity Vortex should succeed with full Mana");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Gravity Vortex should damage Zombie");
        helper.assertTrue(zombie.hasEffect(MobEffects.LEVITATION), "Gravity Vortex should float Zombie");
        helper.assertTrue(villager.getHealth() == villagerHpBefore && !villager.hasEffect(MobEffects.LEVITATION),
                "Gravity Vortex must spare Villager");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void moonBouncePadLaunchesAlliesWithSlowFalling(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexStarShovel", new Vec3(7.5, 2.0, 4.5));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterPos = helper.absoluteVec(new Vec3(7.8, 2.0, 4.8));
        chester.setPos(chesterPos.x, chesterPos.y, chesterPos.z);
        chester.setOwner(player);
        level.addFreshEntity(chester);

        boolean cast = StarlightAbilities.castMoonBouncePad(
                level, player, ArtilianItems.STARLIGHT_SHOVEL.get(), player.position());
        helper.assertTrue(cast, "Moon-Bounce Pad should succeed with full Mana");
        helper.assertTrue(player.getDeltaMovement().y > 0.7, "Moon-Bounce Pad should launch player upward");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "Moon-Bounce Pad should grant Slow Falling");
        helper.assertTrue(player.hasEffect(MobEffects.JUMP), "Moon-Bounce Pad should grant Jump Boost II");
        helper.assertTrue(chester.getDeltaMovement().y > 0.7, "Moon-Bounce Pad should also bounce nearby Chester");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - StarlightAbilities.MOON_BOUNCE_PAD_MANA,
                "Moon-Bounce Pad should consume 15 Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void starSeedBoltBouncesAndRowReplantsSafely(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveStarHoe", new Vec3(7.5, 2.0, 3.5));

        Zombie z1 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 6));
        Zombie z2 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 7));
        Zombie z3 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 10));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(7, 2, 7));

        player.lookAt(EntityAnchorArgument.Anchor.EYES, z1.getEyePosition());
        float z1Hp = z1.getHealth();
        float z2Hp = z2.getHealth();
        float z3Hp = z3.getHealth();
        float vHp = villager.getHealth();

        boolean castBolt = StarlightAbilities.castStarSeedBolt(level, player, ArtilianItems.STARLIGHT_HOE.get());
        helper.assertTrue(castBolt, "Star-Seed Bolt should hit hostiles");
        helper.assertTrue(z1.getHealth() < z1Hp && z2.getHealth() < z2Hp && z3.getHealth() < z3Hp,
                "Star-Seed Bolt should bounce across all 3 Zombies");
        helper.assertTrue(vHp == villager.getHealth() && !villager.hasEffect(MobEffects.GLOWING),
                "Star-Seed Bolt must spare Villager");

        // Test 8-block Star-Row Replant
        player.getCooldowns().removeCooldown(ArtilianItems.STARLIGHT_HOE.get());
        player.setYRot(0.0F); // South (+Z)
        for (int i = 0; i < StarlightAbilities.STAR_ROW_LENGTH; i++) {
            helper.setBlock(new BlockPos(5, 1, 5 + i), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 0));
            helper.setBlock(new BlockPos(5, 2, 5 + i), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        }
        ItemStack hoe = new ItemStack(ArtilianItems.STARLIGHT_HOE.get());
        boolean castRow = StarlightAbilities.castStarRowReplant(
                level, player, hoe, ArtilianItems.STARLIGHT_HOE.get(), helper.absolutePos(new BlockPos(5, 2, 5)));
        helper.assertTrue(castRow, "Star-Row Replant should succeed on wheat row");
        for (int i = 0; i < StarlightAbilities.STAR_ROW_LENGTH; i++) {
            helper.assertTrue(helper.getBlockState(new BlockPos(5, 1, 5 + i)).getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE,
                    "Star-Row should hydrate farmland at index " + i);
            helper.assertTrue(helper.getBlockState(new BlockPos(5, 2, 5 + i)).getValue(CropBlock.AGE) == 0,
                    "Star-Row should harvest and replant wheat at index " + i);
        }
        helper.succeed();
    }
}
