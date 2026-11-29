package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterData;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gear.TwinStarAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Phase 6 Stage 1E/1F: Twin-Star weapons &amp; tools active/passive ability GameTests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class TwinStarAbilitiesGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void eclipseBlinkStrikeTeleportsBehindTargetSparesKidSafeAndHealsAllies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexTwinBlade", new Vec3(7.5, 2.0, 2.5));
        player.setHealth(player.getMaxHealth() - 4.0F);
        float playerHpBefore = player.getHealth();

        Zombie targetZombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 7));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(7, 2, 6));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterPos = helper.absoluteVec(new Vec3(6.5, 2.0, 6.5));
        chester.setPos(chesterPos.x, chesterPos.y, chesterPos.z);
        chester.setOwner(player);
        level.addFreshEntity(chester);

        CrystalFoxEntity allyPet = helper.spawnWithNoFreeWill(ArtilianEntities.CRYSTAL_FOX.get(), new BlockPos(8, 2, 7));
        allyPet.setOwner(player);
        allyPet.setHealth(allyPet.getMaxHealth() - 3.0F);
        float petHpBefore = allyPet.getHealth();

        player.lookAt(EntityAnchorArgument.Anchor.EYES, targetZombie.getEyePosition());
        double zBefore = player.getZ();
        float targetHpBefore = targetZombie.getHealth();
        float villagerHpBefore = villager.getHealth();
        float chesterHpBefore = chester.getHealth();

        boolean cast = TwinStarAbilities.castEclipseBlinkStrike(level, player, ArtilianItems.TWIN_STAR_BLADE.get());
        helper.assertTrue(cast, "Eclipse Blink-Strike should succeed");
        helper.assertTrue(player.getZ() > zBefore + 3.0,
                "Eclipse Blink-Strike should teleport player behind target");
        helper.assertTrue(targetZombie.getHealth() < targetHpBefore, "Eclipse Blink-Strike should damage target");
        helper.assertTrue(targetZombie.getRemainingFireTicks() > 0, "Eclipse Blink-Strike should ignite target");
        helper.assertTrue(targetZombie.hasEffect(MobEffects.GLOWING), "Eclipse Blink-Strike should apply Glowing");
        helper.assertTrue(villager.getHealth() == villagerHpBefore, "Eclipse Blink-Strike must spare Villager");
        helper.assertTrue(chester.getHealth() == chesterHpBefore, "Eclipse Blink-Strike must spare Chester");
        helper.assertTrue(player.getHealth() > playerHpBefore, "Eclipse Blink-Strike should heal caster");
        helper.assertTrue(allyPet.getHealth() > petHpBefore, "Eclipse Blink-Strike should heal nearby owned pet");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - TwinStarAbilities.ECLIPSE_BLINK_MANA,
                "Eclipse Blink-Strike should consume 35 Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void twinStarSanctuaryCleansesBuffsAlliesAndSlowsHostilesSafely(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveTwinStaff", new Vec3(7.5, 2.0, 7.5));
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        player.igniteForSeconds(5);

        CrystalFoxEntity allyPet = helper.spawnWithNoFreeWill(ArtilianEntities.CRYSTAL_FOX.get(), new BlockPos(9, 2, 7));
        allyPet.setOwner(player);
        allyPet.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 7));
        float zombieHpBefore = zombie.getHealth();

        boolean cast = TwinStarAbilities.castTwinStarSanctuary(level, player, ArtilianItems.TWIN_STAR_STAFF.get());
        helper.assertTrue(cast, "Twin-Star Sanctuary should succeed");
        helper.assertFalse(player.hasEffect(MobEffects.POISON), "Sanctuary should cleanse Poison");
        helper.assertTrue(player.getRemainingFireTicks() <= 0, "Sanctuary should extinguish fire");
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION), "Sanctuary should grant Absorption II");
        helper.assertFalse(allyPet.hasEffect(MobEffects.WEAKNESS), "Sanctuary should cleanse pet Weakness");
        helper.assertTrue(zombie.getHealth() == zombieHpBefore, "Sanctuary should push/slow without damage");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void astralPhaseWarpsMinedDropsIntoChesterAndRespectsSilkTouch(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexTwinPick", new Vec3(7.5, 2.0, 4.5));
        ItemStack pick = new ItemStack(ArtilianItems.TWIN_STAR_PICKAXE.get());

        boolean cast = TwinStarAbilities.castAstralPhase(level, player, ArtilianItems.TWIN_STAR_PICKAXE.get());
        helper.assertTrue(cast, "Astral Phase should activate");
        helper.assertTrue(TwinStarAbilities.isAstralPhaseActive(level, player), "Astral Phase should be active");
        helper.assertTrue(player.hasEffect(MobEffects.DIG_SPEED), "Astral Phase should grant Haste III");
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Astral Phase should grant Night Vision");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - TwinStarAbilities.ASTRAL_PHASE_MANA,
                "Astral Phase should consume 30 Mana");

        BlockPos orePos = helper.absolutePos(new BlockPos(7, 2, 7));
        Vec3 dropStart = helper.absoluteVec(new Vec3(7.5, 2.2, 7.0));
        ItemEntity rawDrop = new ItemEntity(level, dropStart.x, dropStart.y, dropStart.z, new ItemStack(Items.RAW_IRON, 2));
        level.addFreshEntity(rawDrop);

        pick.getItem().mineBlock(pick, level, Blocks.IRON_ORE.defaultBlockState(), orePos, player);
        ItemStack slot0 = ChesterData.get(player).getInventory().getStackInSlot(0);
        helper.assertTrue(slot0.is(Items.IRON_INGOT) && slot0.getCount() == 2,
                "Astral Phase should auto-smelt and warp mined ore drops directly into Chester");

        // Silk Touch must bypass auto-smelt
        ItemStack silkPick = new ItemStack(ArtilianItems.TWIN_STAR_PICKAXE.get());
        Holder<Enchantment> silkTouch = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.SILK_TOUCH);
        silkPick.enchant(silkTouch, 1);

        ItemEntity silkDrop = new ItemEntity(level, dropStart.x, dropStart.y, dropStart.z, new ItemStack(Items.RAW_IRON));
        level.addFreshEntity(silkDrop);
        silkPick.getItem().mineBlock(silkPick, level, Blocks.IRON_ORE.defaultBlockState(), orePos, player);
        ItemStack slot1 = ChesterData.get(player).getInventory().getStackInSlot(1);
        helper.assertTrue(slot1.is(Items.RAW_IRON), "Astral Phase must respect Silk Touch before warping to Chester");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void twinRealmOrbitAutoZapsHostilesAndSparesKidSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveTwinAxe", new Vec3(7.5, 2.0, 5.5));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(8, 2, 8));

        float zombieHpBefore = zombie.getHealth();
        float villagerHpBefore = villager.getHealth();

        boolean cast = TwinStarAbilities.castTwinRealmOrbit(level, player, ArtilianItems.TWIN_STAR_AXE.get());
        helper.assertTrue(cast, "Twin-Realm Orbit should succeed");
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION), "Twin-Realm Orbit should grant Absorption I");
        helper.assertTrue(zombie.getHealth() < zombieHpBefore, "Twin-Realm Orbit should zap nearby Zombie");
        helper.assertTrue(zombie.hasEffect(MobEffects.GLOWING), "Twin-Realm Orbit should apply Glowing to zapped Zombie");
        helper.assertTrue(villager.getHealth() == villagerHpBefore && !villager.hasEffect(MobEffects.GLOWING),
                "Twin-Realm Orbit must spare Villager");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - TwinStarAbilities.TWIN_REALM_ORBIT_MANA,
                "Twin-Realm Orbit should consume 35 Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void starGlideLaunchesHoverGlideWithZeroFallDistance(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexTwinShovel", new Vec3(7.5, 4.0, 4.5));
        player.fallDistance = 12.0F;

        boolean cast = TwinStarAbilities.castStarGlide(level, player, ArtilianItems.TWIN_STAR_SHOVEL.get());
        helper.assertTrue(cast, "Star-Glide should succeed");
        helper.assertTrue(TwinStarAbilities.isStarGlideActive(level, player), "Star-Glide should be active");
        helper.assertTrue(player.getDeltaMovement().y > 0.3, "Star-Glide should launch player upward");
        helper.assertTrue(player.fallDistance == 0.0F, "Star-Glide should reset fallDistance to zero");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "Star-Glide should grant Slow Falling");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - TwinStarAbilities.STAR_GLIDE_MANA,
                "Star-Glide should consume 25 Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void petRallyTeleportsHealsOwnedPetAndGenesisGrowsElevenByEleven(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveTwinHoe", new Vec3(7.5, 2.0, 3.5));

        CrystalFoxEntity pet = helper.spawnWithNoFreeWill(ArtilianEntities.CRYSTAL_FOX.get(), new BlockPos(12, 2, 12));
        pet.setOwner(player);
        pet.setHealth(Math.max(1.0F, pet.getMaxHealth() - 6.0F));
        float petHpBefore = pet.getHealth();
        double petDistBefore = pet.distanceTo(player);

        boolean castRally = TwinStarAbilities.castPetRally(level, player, ArtilianItems.TWIN_STAR_HOE.get());
        helper.assertTrue(castRally, "Pet Rally should succeed");
        helper.assertTrue(pet.distanceTo(player) < petDistBefore && pet.distanceTo(player) <= 3.5,
                "Pet Rally should teleport owned pet beside the player");
        helper.assertTrue(pet.getHealth() > petHpBefore, "Pet Rally should heal owned pet");
        helper.assertTrue(pet.hasEffect(MobEffects.REGENERATION), "Pet Rally should grant Regeneration II");
        helper.assertTrue(pet.hasEffect(MobEffects.ABSORPTION), "Pet Rally should grant Absorption II");

        // Test Twin-Realm Genesis 11x11 utility still works
        player.getCooldowns().removeCooldown(ArtilianItems.TWIN_STAR_HOE.get());
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                helper.setBlock(new BlockPos(7 + dx, 1, 7 + dz),
                        Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 0));
                boolean isOuter = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                helper.setBlock(new BlockPos(7 + dx, 2, 7 + dz),
                        Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, isOuter ? 0 : CropBlock.MAX_AGE));
            }
        }
        ItemStack hoe = new ItemStack(ArtilianItems.TWIN_STAR_HOE.get());
        boolean castGenesis = TwinStarAbilities.castTwinRealmGenesis(
                level, player, hoe, ArtilianItems.TWIN_STAR_HOE.get(), helper.absolutePos(new BlockPos(7, 2, 7)));
        helper.assertTrue(castGenesis, "Twin-Realm Genesis should succeed on wheat crop");
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 2)).getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE,
                "Twin-Realm Genesis should hydrate 11x11 farmland");
        helper.assertTrue(helper.getBlockState(new BlockPos(7, 2, 7)).getValue(CropBlock.AGE) == 0,
                "Twin-Realm Genesis should replant mature wheat in 9x9");
        helper.succeed();
    }
}
