package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gear.SunsteelAbilities;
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
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Phase 6 Stage 1A/1F: Sunsteel weapons &amp; tools active/passive ability GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class SunsteelAbilitiesGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void solarGuardShieldsPlayerBouncesHostilesAndSparesKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexSunSword", new Vec3(7.5, 2.0, 4.5));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 7));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 7));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterPos = helper.absoluteVec(new Vec3(8.5, 2.0, 7.5));
        chester.setPos(chesterPos.x, chesterPos.y, chesterPos.z);
        chester.setOwner(player);
        level.addFreshEntity(chester);

        boolean cast = SunsteelAbilities.castSolarGuard(level, player, ArtilianItems.SUNSTEEL_SWORD.get());
        helper.assertTrue(cast, "Solar Guard should succeed with full Mana");
        helper.assertTrue(SunsteelAbilities.hasSolarGuard(level, player), "Solar Guard should be active");
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION), "Solar Guard should grant Absorption II");
        helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "Solar Guard should grant Resistance I");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - SunsteelAbilities.SOLAR_GUARD_MANA,
                "Solar Guard should consume 15 Mana");

        float villagerHpBefore = villager.getHealth();
        helper.assertFalse(SunsteelAbilities.handleSolarGuardHit(level, player, villager),
                "Solar Guard must not counter-hit KidSafe Villager");
        helper.assertTrue(villager.getHealth() == villagerHpBefore, "Villager must remain unharmed");

        float chesterHpBefore = chester.getHealth();
        helper.assertFalse(SunsteelAbilities.handleSolarGuardHit(level, player, chester),
                "Solar Guard must not counter-hit Chester");
        helper.assertTrue(chester.getHealth() == chesterHpBefore, "Chester must remain unharmed");

        player.getCooldowns().removeCooldown(ArtilianItems.SUNSTEEL_SWORD.get());
        helper.assertTrue(SunsteelAbilities.castSolarGuard(level, player, ArtilianItems.SUNSTEEL_SWORD.get()),
                "Solar Guard should re-arm once cooldown is cleared");
        float zombieHpBefore = zombie.getHealth();
        boolean countered = SunsteelAbilities.handleSolarGuardHit(level, player, zombie);
        helper.assertTrue(countered, "Solar Guard should counter-hit hostile Zombie");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Solar Guard should damage Zombie");
        helper.assertTrue(zombie.hasEffect(MobEffects.GLOWING), "Solar Guard should apply Glowing to Zombie");
        helper.assertTrue(zombie.getDeltaMovement().lengthSqr() > 0.05, "Solar Guard should bounce Zombie back");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 640)
    public static void sunLanternShootsAirOnlyLightAndExpires(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveSunPick", new Vec3(7.5, 2.0, 4.5));

        BlockPos stonePos = new BlockPos(7, 2, 7);
        BlockPos chestPos = new BlockPos(8, 2, 7);
        BlockPos airPos = new BlockPos(7, 3, 7);
        helper.setBlock(stonePos, Blocks.STONE);
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(airPos, Blocks.AIR);

        BlockPos absStone = helper.absolutePos(stonePos);
        BlockPos absChest = helper.absolutePos(chestPos);
        BlockPos absAir = helper.absolutePos(airPos);

        helper.assertFalse(SunsteelAbilities.castSolarFlare(level, player, ArtilianItems.SUNSTEEL_PICKAXE.get(), absStone),
                "Sun-Lantern must refuse non-air Stone block");
        helper.assertTrue(level.getBlockState(absStone).is(Blocks.STONE), "Stone must remain intact");

        helper.assertFalse(SunsteelAbilities.castSolarFlare(level, player, ArtilianItems.SUNSTEEL_PICKAXE.get(), absChest),
                "Sun-Lantern must refuse Chest BlockEntity");
        helper.assertTrue(level.getBlockState(absChest).is(Blocks.CHEST), "Chest must remain intact");
        helper.assertTrue(ManaData.get(player).getMana() == ManaData.DEFAULT_MAX_MANA,
                "Refused Sun-Lantern must not consume Mana");

        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(7.5, 3.5, 11.5)));
        helper.assertTrue(SunsteelAbilities.castSunLantern(level, player, ArtilianItems.SUNSTEEL_PICKAXE.get()),
                "Sun-Lantern should raycast and place a temporary light orb in air");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - SunsteelAbilities.SUN_LANTERN_MANA,
                "Sun-Lantern should consume 10 Mana");

        // Also test direct placement expiry
        player.getCooldowns().removeCooldown(ArtilianItems.SUNSTEEL_PICKAXE.get());
        helper.assertTrue(SunsteelAbilities.castSolarFlare(level, player, ArtilianItems.SUNSTEEL_PICKAXE.get(), absAir),
                "Solar Flare helper should place light in air");
        BlockState placed = level.getBlockState(absAir);
        helper.assertTrue(placed.is(Blocks.LIGHT)
                        && placed.getValue(LightBlock.LEVEL) == SunsteelAbilities.SOLAR_FLARE_LIGHT_LEVEL,
                "Sun-Lantern must place level-15 minecraft:light");

        helper.runAtTickTime(605, () -> {
            helper.assertTrue(level.getBlockState(absAir).isAir(),
                    "Sun-Lantern temporary light must expire back to AIR after 600 ticks");
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void sunlitMiningGrantsHasteOnOreBreak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexSunMine", new Vec3(7.5, 2.0, 4.5));
        ItemStack pick = new ItemStack(ArtilianItems.SUNSTEEL_PICKAXE.get());

        BlockPos orePos = helper.absolutePos(new BlockPos(7, 2, 7));
        pick.getItem().mineBlock(pick, level, ArtilianBlocks.SUNSTEEL_ORE.get().defaultBlockState(), orePos, player);
        helper.assertTrue(player.hasEffect(MobEffects.DIG_SPEED),
                "Mining Sunsteel Ore should grant Sunlit Mining Haste I");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void springboardSlamLaunchesPlayerAndStunsHostiles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveSunAxe", new Vec3(7.5, 2.0, 4.5));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 6));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 5));

        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();

        boolean cast = SunsteelAbilities.castSpringboardSlam(level, player, ArtilianItems.SUNSTEEL_AXE.get());
        helper.assertTrue(cast, "Springboard Slam should succeed with full Mana");
        helper.assertTrue(player.getDeltaMovement().y > 0.5, "Springboard Slam should launch player upward");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "Springboard Slam should grant Slow Falling");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Springboard Slam should damage hostile Zombie");
        helper.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Springboard Slam should stun Zombie with Slowness II");
        helper.assertTrue(villager.getHealth() == villagerHpBefore && !villager.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Springboard Slam must spare Villager");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - SunsteelAbilities.SPRINGBOARD_SLAM_MANA,
                "Springboard Slam should consume 15 Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 160)
    public static void sunBridgePlacesAirOnlyGlassAndExpires(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexSunShovel", new Vec3(7.5, 3.0, 3.5));
        player.setYRot(0.0F); // Facing South (+Z)

        // Place a Chest in one of the bridge slots to verify BlockEntities are never overwritten
        BlockPos chestRel = new BlockPos(7, 2, 6);
        helper.setBlock(chestRel, Blocks.CHEST);
        BlockPos airRel = new BlockPos(7, 2, 5);
        helper.setBlock(airRel, Blocks.AIR);

        boolean cast = SunsteelAbilities.castSunBridge(level, player, ArtilianItems.SUNSTEEL_SHOVEL.get());
        helper.assertTrue(cast, "Sun-Bridge should place temporary glass blocks in air");
        helper.assertTrue(helper.getBlockState(airRel).is(Blocks.YELLOW_STAINED_GLASS),
                "Sun-Bridge should place yellow stained glass in air");
        helper.assertTrue(helper.getBlockState(chestRel).is(Blocks.CHEST),
                "Sun-Bridge must NEVER overwrite a Chest BlockEntity");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - SunsteelAbilities.SUN_BRIDGE_MANA,
                "Sun-Bridge should consume 15 Mana");

        // Verify Warm Scoop passive still works
        ItemStack shovel = new ItemStack(ArtilianItems.SUNSTEEL_SHOVEL.get());
        ItemEntity drop = new ItemEntity(level,
                helper.absoluteVec(new Vec3(7.5, 2.2, 6.0)).x,
                helper.absoluteVec(new Vec3(7.5, 2.2, 6.0)).y,
                helper.absoluteVec(new Vec3(7.5, 2.2, 6.0)).z,
                new ItemStack(Items.DIRT));
        level.addFreshEntity(drop);
        shovel.getItem().mineBlock(shovel, level, Blocks.DIRT.defaultBlockState(), helper.absolutePos(new BlockPos(7, 1, 6)), player);
        helper.assertTrue(player.hasEffect(MobEffects.MOVEMENT_SPEED), "Warm Scoop should grant Speed I");

        helper.runAtTickTime(125, () -> {
            helper.assertTrue(helper.getBlockState(airRel).isAir(),
                    "Sun-Bridge glass must expire back to AIR after 120 ticks");
            helper.assertTrue(helper.getBlockState(chestRel).is(Blocks.CHEST),
                    "Chest must remain intact after Sun-Bridge expires");
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void sunSproutBonemealsCropsAndFlowersGrassWithHeal(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveSunHoe", new Vec3(7.5, 2.0, 5.5));
        player.setHealth(player.getMaxHealth() - 4.0F);
        float hpBefore = player.getHealth();

        // Crop test
        BlockPos cropCenterRel = new BlockPos(5, 2, 7);
        helper.setBlock(new BlockPos(5, 1, 7), Blocks.FARMLAND);
        helper.setBlock(cropCenterRel, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 0));
        helper.assertTrue(SunsteelAbilities.castSunSprout(
                        level, player, ArtilianItems.SUNSTEEL_HOE.get(), helper.absolutePos(cropCenterRel)),
                "Sun-Sprout should bonemeal wheat crop");
        helper.assertTrue(helper.getBlockState(cropCenterRel).getValue(CropBlock.AGE) > 0,
                "Wheat age should increase");

        // Grass test: sprouts dandelions and heals caster
        player.getCooldowns().removeCooldown(ArtilianItems.SUNSTEEL_HOE.get());
        BlockPos grassRel = new BlockPos(9, 1, 7);
        helper.setBlock(grassRel, Blocks.GRASS_BLOCK);
        helper.setBlock(new BlockPos(9, 2, 7), Blocks.AIR);
        helper.assertTrue(SunsteelAbilities.castSunSprout(
                        level, player, ArtilianItems.SUNSTEEL_HOE.get(), helper.absolutePos(grassRel)),
                "Sun-Sprout should sprout flowers on grass");
        helper.assertTrue(helper.getBlockState(new BlockPos(9, 2, 7)).is(Blocks.DANDELION),
                "Sun-Sprout should place golden dandelion above grass");
        helper.assertTrue(player.getHealth() > hpBefore, "Sun-Sprout on grass should heal caster");
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION),
                "Sun-Sprout on grass should grant Regeneration I");
        helper.succeed();
    }
}
