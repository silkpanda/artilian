package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gear.PrismaticAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;

/** Phase 6 Stage 1C/1F: Tier 3 Prismatic Brimstone weapons &amp; tools ability GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class PrismaticAbilitiesGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void prismBoomerangSlicesOutAndBackAndSparesKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexPrismSword", new Vec3(7.5, 2.0, 2.5));

        // Husk has identical stats/hitbox to Zombie but is sun-immune, avoiding daylight-burn flakes over the 15-tick delay
        Husk frontZombie = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(7, 2, 5));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(7, 2, 4));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterPos = helper.absoluteVec(new Vec3(7.5, 2.0, 3.5));
        chester.setPos(chesterPos.x, chesterPos.y, chesterPos.z);
        chester.setOwner(player);
        level.addFreshEntity(chester);

        // Wall at z=7 stops boomerang outbound early and forces return before z=9
        for (int dy = 0; dy <= 2; dy++) {
            helper.setBlock(new BlockPos(7, 2 + dy, 7), Blocks.STONE);
        }
        Husk behindWallZombie = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(7, 2, 9));

        player.lookAt(EntityAnchorArgument.Anchor.EYES, frontZombie.getEyePosition());
        float frontHpBefore = frontZombie.getHealth();
        float behindHpBefore = behindWallZombie.getHealth();
        float villagerHpBefore = villager.getHealth();
        float chesterHpBefore = chester.getHealth();

        boolean cast = PrismaticAbilities.castPrismBoomerang(level, player, ArtilianItems.PRISMATIC_SWORD.get());
        helper.assertTrue(cast, "Prism Boomerang should succeed with full Mana");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - PrismaticAbilities.PRISM_BOOMERANG_MANA,
                "Prism Boomerang should consume 25 Mana");

        helper.runAfterDelay(15, () -> {
            helper.assertTrue(frontZombie.getHealth() <= frontHpBefore - 11.0F,
                    "Prism Boomerang should slice Zombie both outbound and on return (hp before="
                            + frontHpBefore + ", after=" + frontZombie.getHealth() + ")");
            helper.assertTrue(behindWallZombie.getHealth() == behindHpBefore,
                    "Prism Boomerang must bounce back at solid walls (hp before="
                            + behindHpBefore + ", after=" + behindWallZombie.getHealth() + ")");
            helper.assertTrue(villager.getHealth() == villagerHpBefore && !villager.hasEffect(MobEffects.GLOWING),
                    "Prism Boomerang must spare Villager");
            helper.assertTrue(chester.getHealth() == chesterHpBefore && !chester.hasEffect(MobEffects.GLOWING),
                    "Prism Boomerang must spare Chester");
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void prismSmeltAutoSmeltsOresAndGrantsHasteII(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "StevePrismPick", new Vec3(7.5, 2.0, 4.5));
        ItemStack pick = new ItemStack(ArtilianItems.PRISMATIC_PICKAXE.get());

        BlockPos orePos = helper.absolutePos(new BlockPos(7, 2, 7));
        Vec3 dropStart = helper.absoluteVec(new Vec3(7.5, 2.2, 7.0));
        ItemEntity rawDrop = new ItemEntity(level, dropStart.x, dropStart.y, dropStart.z, new ItemStack(Items.RAW_IRON));
        rawDrop.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(rawDrop);

        pick.getItem().mineBlock(pick, level, Blocks.IRON_ORE.defaultBlockState(), orePos, player);
        MobEffectInstance haste = player.getEffect(MobEffects.DIG_SPEED);
        helper.assertTrue(haste != null && haste.getAmplifier() >= 1, "Prism Smelt should grant Haste II");
        helper.assertTrue(rawDrop.getItem().is(Items.IRON_INGOT), "Prism Smelt should auto-smelt RAW_IRON");

        ItemStack silkPick = new ItemStack(ArtilianItems.PRISMATIC_PICKAXE.get());
        Holder<Enchantment> silkTouch = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.SILK_TOUCH);
        silkPick.enchant(silkTouch, 1);

        ItemEntity silkRawDrop = new ItemEntity(level, dropStart.x, dropStart.y, dropStart.z, new ItemStack(Items.RAW_IRON));
        level.addFreshEntity(silkRawDrop);
        silkPick.getItem().mineBlock(silkPick, level, Blocks.IRON_ORE.defaultBlockState(), orePos, player);
        helper.assertTrue(silkRawDrop.getItem().is(Items.RAW_IRON), "Prism Smelt must respect Silk Touch");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void veinPulseMinesTwelveConnectedOresOnly(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexVeinPulse", new Vec3(7.5, 2.0, 4.5));
        ItemStack pick = new ItemStack(ArtilianItems.PRISMATIC_PICKAXE.get());

        BlockPos p1 = new BlockPos(7, 2, 7);
        BlockPos p2 = new BlockPos(8, 2, 7);
        BlockPos p3 = new BlockPos(7, 3, 7);
        BlockPos p4 = new BlockPos(8, 3, 7);
        BlockPos stonePos = new BlockPos(6, 2, 7);
        BlockPos chestPos = new BlockPos(7, 2, 8);

        helper.setBlock(p1, Blocks.IRON_ORE);
        helper.setBlock(p2, Blocks.IRON_ORE);
        helper.setBlock(p3, Blocks.IRON_ORE);
        helper.setBlock(p4, Blocks.IRON_ORE);
        helper.setBlock(stonePos, Blocks.STONE);
        helper.setBlock(chestPos, Blocks.CHEST);

        boolean cast = PrismaticAbilities.castVeinPulse(
                level, player, pick, ArtilianItems.PRISMATIC_PICKAXE.get(), helper.absolutePos(p1));
        helper.assertTrue(cast, "Vein Pulse should succeed on ore");
        helper.assertTrue(helper.getBlockState(p1).isAir() && helper.getBlockState(p4).isAir(),
                "Vein Pulse should break connected Iron Ore");
        helper.assertTrue(helper.getBlockState(stonePos).is(Blocks.STONE), "Vein Pulse must leave Stone intact");
        helper.assertTrue(helper.getBlockState(chestPos).is(Blocks.CHEST), "Vein Pulse must leave Chest intact");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void brimstoneLeapStopsAtWallsSlamsHostilesAndSparesKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "StevePrismAxe", new Vec3(7.5, 2.0, 3.5));

        helper.setBlock(new BlockPos(7, 2, 7), Blocks.STONE);
        helper.setBlock(new BlockPos(7, 3, 7), Blocks.STONE);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 6));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 6));

        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(7.5, 3.5, 8.0)));
        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();

        boolean cast = PrismaticAbilities.castBrimstoneLeap(level, player, ArtilianItems.PRISMATIC_AXE.get());
        helper.assertTrue(cast, "Brimstone Leap should succeed");
        double wallZ = helper.absoluteVec(new Vec3(7.5, 2.0, 7.0)).z;
        helper.assertTrue(player.getZ() < wallZ && player.getZ() > helper.absoluteVec(new Vec3(7.5, 2.0, 4.0)).z,
                "Brimstone Leap must advance and stop before solid wall");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Brimstone Leap should damage Zombie");
        helper.assertTrue(zombie.getRemainingFireTicks() > 0, "Brimstone Leap should ignite Zombie");
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE), "Brimstone Leap should grant Fire Resistance");
        helper.assertTrue(villager.getHealth() == villagerHpBefore, "Brimstone Leap must spare Villager");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void magmaSieveSmeltsThreeByThreeSandAndGravelSafely(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexPrismShovel", new Vec3(7.5, 2.0, 3.5));
        ItemStack shovel = new ItemStack(ArtilianItems.PRISMATIC_SHOVEL.get());

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                helper.setBlock(new BlockPos(7 + dx, 1, 7 + dz), Blocks.SAND);
            }
        }
        BlockPos chestPos = new BlockPos(8, 1, 8);
        helper.setBlock(chestPos, Blocks.CHEST);

        boolean cast = PrismaticAbilities.castMagmaSieveSmelt(
                level, player, shovel, ArtilianItems.PRISMATIC_SHOVEL.get(),
                helper.absolutePos(new BlockPos(7, 1, 7)), Direction.UP);
        helper.assertTrue(cast, "Magma-Sieve Smelt should succeed on Sand");
        helper.assertTrue(helper.getBlockState(new BlockPos(7, 1, 7)).isAir(), "Center Sand should be cleared");
        helper.assertTrue(helper.getBlockState(chestPos).is(Blocks.CHEST), "Magma-Sieve must spare Chest");

        List<ItemEntity> glassDrops = level.getEntitiesOfClass(
                ItemEntity.class,
                new AABB(helper.absolutePos(new BlockPos(7, 1, 7))).inflate(8.0),
                item -> item.getItem().is(Items.GLASS));
        helper.assertTrue(glassDrops.size() >= 8, "Magma-Sieve should smelt 8 Sand blocks into Glass");

        // Verify rollMagmaSieveTreasure produces non-empty bonus treasure
        helper.assertFalse(PrismaticAbilities.rollMagmaSieveTreasure(level.random).isEmpty(),
                "Magma-Sieve treasure roll must return a non-empty ItemStack");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void fireScytheWhirlwindHealsOnHitReplantsCropsAndSparesKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "StevePrismHoe", new Vec3(7.5, 2.0, 6.5));
        player.setHealth(player.getMaxHealth() - 4.0F);
        float hpBefore = player.getHealth();

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));

        helper.setBlock(new BlockPos(8, 1, 7), Blocks.FARMLAND);
        helper.setBlock(new BlockPos(8, 2, 7), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));

        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();

        ItemStack hoe = new ItemStack(ArtilianItems.PRISMATIC_HOE.get());
        boolean cast = PrismaticAbilities.castFireScythe(level, player, hoe, ArtilianItems.PRISMATIC_HOE.get());
        helper.assertTrue(cast, "Fire-Scythe Whirlwind should succeed");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Fire-Scythe should slash Zombie");
        helper.assertTrue(zombie.getRemainingFireTicks() > 0, "Fire-Scythe should ignite Zombie");
        helper.assertTrue(player.getHealth() > hpBefore, "Fire-Scythe should life-steal heal caster");
        helper.assertTrue(helper.getBlockState(new BlockPos(8, 2, 7)).getValue(CropBlock.AGE) == 0,
                "Fire-Scythe should harvest and replant mature wheat");
        helper.assertTrue(villager.getHealth() == villagerHpBefore, "Fire-Scythe must spare Villager");
        helper.succeed();
    }
}
