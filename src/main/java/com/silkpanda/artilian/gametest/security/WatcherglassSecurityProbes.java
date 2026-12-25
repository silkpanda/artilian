package com.silkpanda.artilian.gametest.security;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gametest.CustomTntGameTests;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.WatcherglassAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.registry.ArtilianEffects;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;

/** P11-03: Watcherglass skills work from far away, so they must not reach somebody's house, chest or friends. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class WatcherglassSecurityProbes {
    private static ServerPlayer player(GameTestHelper helper, String name, Vec3 at) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, at);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static void look(GameTestHelper helper, ServerPlayer player, BlockPos at) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(helper.absolutePos(at)));
    }

    @GameTest(template = "tnt_arena")
    public static void p11_03_longLookNeverFellsALogHouse(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexLooksAtHouse", new Vec3(7.5, 2, 2.5));
        for (BlockPos pos : BlockPos.betweenClosed(5, 2, 12, 9, 4, 12)) {
            helper.setBlock(pos, Blocks.OAK_LOG);
        }
        // A hedge somebody planted is part of the house, not a sign that it is a tree.
        helper.setBlock(new BlockPos(7, 5, 12), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        look(helper, player, new BlockPos(7, 3, 12));
        ItemStack axe = new ItemStack(ArtilianItems.WATCHERGLASS_AXE.get());
        WatcherglassAbilities.castLongLook(helper.getLevel(), player, axe, axe.getItem());
        for (BlockPos pos : BlockPos.betweenClosed(5, 2, 12, 9, 4, 12)) {
            helper.assertTrue(helper.getBlockState(pos).is(Blocks.OAK_LOG),
                    "EXPLOITED P11-03: Long Look took down a log house from 10 blocks away");
        }
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void p11_03_hideOutDigsOnlyItsOwnKindOfBlock(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexHidesOut", new Vec3(7.5, 2, 3.5));
        for (BlockPos pos : BlockPos.betweenClosed(6, 2, 6, 8, 4, 8)) {
            helper.setBlock(pos, Blocks.DIRT);
        }
        helper.setBlock(new BlockPos(6, 3, 6), Blocks.CHEST);
        helper.setBlock(new BlockPos(8, 3, 7), Blocks.OAK_PLANKS);
        ItemStack shovel = new ItemStack(ArtilianItems.WATCHERGLASS_SHOVEL.get());
        helper.assertTrue(WatcherglassAbilities.castHideOut(helper.getLevel(), player, shovel, shovel.getItem(),
                helper.absolutePos(new BlockPos(7, 3, 6)), Direction.NORTH), "Hide-Out should cast");
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(7, 3, 6));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(6, 2, 7));
        helper.assertBlockPresent(Blocks.DIRT, new BlockPos(7, 3, 8));
        helper.assertTrue(helper.getBlockState(new BlockPos(6, 3, 6)).is(Blocks.CHEST), "EXPLOITED P11-03: Hide-Out dug up a chest");
        helper.assertTrue(helper.getBlockState(new BlockPos(8, 3, 7)).is(Blocks.OAK_PLANKS), "EXPLOITED P11-03: Hide-Out dug into a build");
        helper.assertTrue(player.hasEffect(ArtilianEffects.UNSEEN), "Hide-Out must leave you Unseen");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void p11_03_everySkillSparesFriends(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper, "AlexHundred", new Vec3(7.5, 2, 4.5));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.WATCHERGLASS_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.WATCHERGLASS_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.WATCHERGLASS_LEGGINGS.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.WATCHERGLASS_BOOTS.get()));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 7));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(7, 2, 7));
        ServerPlayer steve = player(helper, "SteveIsSafe", new Vec3(6.5, 2, 7.5));
        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        chester.setPos(helper.absoluteVec(new Vec3(8.5, 2, 7.5)));
        chester.setOwner(player);
        level.addFreshEntity(chester);

        boolean opened = ArmorSetBonuses.triggerHundredEyes(level, player);
        boolean openedTwice = ArmorSetBonuses.triggerHundredEyes(level, player);
        boolean covered = player.hasEffect(ArtilianEffects.UNSEEN) && player.hasEffect(MobEffects.DAMAGE_RESISTANCE);
        look(helper, player, new BlockPos(7, 2, 7));
        ManaData.get(player).setMana(100);
        boolean stare = WatcherglassAbilities.castStare(level, player, ArtilianItems.WATCHERGLASS_SWORD.get());
        ManaData.get(player).setMana(100);
        boolean lookAway = WatcherglassAbilities.castLookAway(level, player, ArtilianItems.WATCHERGLASS_AXE.get());
        ManaData.get(player).setMana(100);
        boolean eye = WatcherglassAbilities.castPlantedEye(level, player, ArtilianItems.WATCHERGLASS_HOE.get());
        String harmed = "";
        for (LivingEntity friend : List.of(villager, steve, chester)) {
            if (friend.getHealth() < friend.getMaxHealth()
                    || friend.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) || friend.hasEffect(MobEffects.WEAKNESS)) {
                harmed += " " + friend.getName().getString();
            }
        }
        // Take the second player out again before anything can fail, so no other test finds them.
        level.removePlayerImmediately(steve, Entity.RemovalReason.DISCARDED);
        ArmorSetBonuses.clearPlayerState(player);
        helper.assertTrue(harmed.isEmpty(), "EXPLOITED P11-03: a Watcherglass skill hurt or slowed" + harmed);
        helper.assertTrue(opened && stare && lookAway && eye, "Every skill should cast");
        helper.assertFalse(openedTwice, "A Hundred Eyes must have a cooldown");
        helper.assertTrue(covered, "A Hundred Eyes must cover the wearer");
        helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "The skills must hurt foes");
        helper.succeed();
    }
}
