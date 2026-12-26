package com.silkpanda.artilian.gametest;

import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.decor.DisplayRackBlockEntity;
import com.silkpanda.artilian.decor.PetRestBlockEntity;
import com.silkpanda.artilian.decor.TrophyPedestalBlock;
import com.silkpanda.artilian.decor.TrophyPedestalBlockEntity;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.pet.SunbeamEntity;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;
import java.util.UUID;

/**
 * Phase 9 Stage 3: Co-op Base Decor & Trophy Displays GameTests + P9-03 security gate.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class BaseDecorGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static <T extends ArtilianPetEntity> T spawnTamedPet(
            GameTestHelper helper, EntityType<T> type, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        T pet = type.create(level);
        Vec3 abs = helper.absoluteVec(relPos);
        pet.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        pet.setOwner(owner);
        pet.setPetId(UUID.randomUUID());
        level.addFreshEntity(pet);
        return pet;
    }

    @GameTest(template = "empty")
    public static void trophyPedestalDisplaysSwapsPersistsAndRejectsNonTrophies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexPedestal", new Vec3(2.5, 2.0, 2.5));
        BlockPos relPos = new BlockPos(4, 2, 4);
        BlockPos absPos = helper.absolutePos(relPos);

        helper.setBlock(relPos, ArtilianBlocks.TROPHY_PEDESTAL.get().defaultBlockState());
        TrophyPedestalBlockEntity pedestal = (TrophyPedestalBlockEntity) level.getBlockEntity(absPos);
        helper.assertTrue(pedestal != null, "TrophyPedestalBlockEntity must exist");
        helper.assertTrue(level.getBlockState(absPos).getLightEmission(level, absPos) == 4,
                "Empty pedestal must emit light level 4");

        // Reject non-trophies
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
        helper.assertTrue(!pedestal.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Pedestal must reject non-trophy items");
        helper.assertTrue(pedestal.getDisplayedTrophy().isEmpty(),
                "Pedestal must remain empty after rejecting cobblestone");

        // Place PRISM_CORE
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.PRISM_CORE.get()));
        helper.assertTrue(pedestal.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Pedestal must accept PRISM_CORE");
        BlockState occupiedState = level.getBlockState(absPos);
        helper.assertTrue(occupiedState.getValue(TrophyPedestalBlock.OCCUPIED),
                "Pedestal OCCUPIED property must be true");
        helper.assertTrue(occupiedState.getLightEmission(level, absPos) == 12,
                "Occupied pedestal must emit light level 12");
        helper.assertTrue(alex.getMainHandItem().isEmpty(),
                "Placed trophy must be consumed from survival hand");

        // Swap with TWIN_STAR_CORE -> PRISM_CORE returns to player
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.TWIN_STAR_CORE.get()));
        helper.assertTrue(pedestal.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Pedestal must swap trophy cleanly");
        helper.assertTrue(pedestal.getDisplayedTrophy().is(ArtilianItems.TWIN_STAR_CORE.get()),
                "Pedestal must now display TWIN_STAR_CORE");
        helper.assertTrue(alex.getInventory().countItem(ArtilianItems.PRISM_CORE.get()) == 1,
                "Swapped-out PRISM_CORE must return to player inventory");

        // Save/Reload NBT persistence
        CompoundTag saved = pedestal.saveWithoutMetadata(level.registryAccess());
        TrophyPedestalBlockEntity reloaded = new TrophyPedestalBlockEntity(absPos, occupiedState);
        reloaded.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(reloaded.getDisplayedTrophy().is(ArtilianItems.TWIN_STAR_CORE.get()),
                "Displayed trophy must persist across NBT save/load");

        // Remove trophy with empty hand
        alex.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(pedestal.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Empty hand must remove displayed trophy");
        helper.assertTrue(pedestal.getDisplayedTrophy().isEmpty(),
                "Pedestal must be empty after removal");
        helper.assertTrue(!level.getBlockState(absPos).getValue(TrophyPedestalBlock.OCCUPIED),
                "Pedestal OCCUPIED property must return to false");
        helper.assertTrue(level.getBlockState(absPos).getLightEmission(level, absPos) == 4,
                "Empty pedestal light level must return to 4");
        helper.assertTrue(alex.getInventory().countItem(ArtilianItems.TWIN_STAR_CORE.get()) == 1,
                "Removed TWIN_STAR_CORE must return to player inventory");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void petBedAndPetPerchAssignHoldHealAndSafelyReleasePets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexPetRest", new Vec3(2.5, 2.0, 2.5));
        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(4.5, 2.0, 4.5));
        SunbeamEntity sunbeam = spawnTamedPet(helper, ArtilianEntities.SUNBEAM.get(), alex, new Vec3(6.5, 2.0, 4.5));
        fox.setHealth(fox.getMaxHealth() - 4.0F);

        BlockPos bedRel = new BlockPos(4, 2, 5);
        BlockPos perchRel = new BlockPos(6, 2, 5);
        helper.setBlock(bedRel, ArtilianBlocks.PET_BED.get().defaultBlockState());
        helper.setBlock(perchRel, ArtilianBlocks.PET_PERCH.get().defaultBlockState());

        PetRestBlockEntity bedBe = (PetRestBlockEntity) level.getBlockEntity(helper.absolutePos(bedRel));
        PetRestBlockEntity perchBe = (PetRestBlockEntity) level.getBlockEntity(helper.absolutePos(perchRel));
        helper.assertTrue(bedBe != null && perchBe != null, "PetRestBlockEntities must exist");

        // Assign fox to Pet Bed
        helper.assertTrue(bedBe.handleInteract(level, alex), "Alex must assign Crystal Fox to Pet Bed");
        helper.assertTrue(fox.getUUID().equals(bedBe.getAssignedPetUuid()),
                "Pet Bed must track assigned Crystal Fox UUID");
        helper.assertTrue(fox.getStance() == PetStance.HOLD,
                "Resting pet must enter PetStance.HOLD");

        // Assign sunbeam to Pet Perch
        helper.assertTrue(perchBe.handleInteract(level, alex), "Alex must assign Sunbeam to Pet Perch");
        helper.assertTrue(sunbeam.getUUID().equals(perchBe.getAssignedPetUuid()),
                "Pet Perch must track assigned Sunbeam UUID");
        helper.assertTrue(sunbeam.getStance() == PetStance.HOLD,
                "Perching pet must enter PetStance.HOLD");

        // Tick 40 times -> resting fox heals +2.0F
        float healthBefore = fox.getHealth();
        BlockPos bedAbs = helper.absolutePos(bedRel);
        BlockState bedState = level.getBlockState(bedAbs);
        for (int i = 0; i < 40; i++) {
            PetRestBlockEntity.serverTick(level, bedAbs, bedState, bedBe);
        }
        helper.assertTrue(fox.getHealth() > healthBefore,
                "Resting pet must heal gently over time on Pet Bed");

        // Owner release on Pet Bed restores GUARD
        helper.assertTrue(bedBe.handleInteract(level, alex), "Owner click must release resting pet");
        helper.assertTrue(bedBe.getAssignedPetUuid() == null, "Pet Bed must clear assignment on release");
        helper.assertTrue(fox.getStance() == PetStance.GUARD,
                "Released pet must return to PetStance.GUARD");

        // Breaking Pet Perch safely releases Sunbeam to GUARD
        level.destroyBlock(helper.absolutePos(perchRel), true);
        helper.assertTrue(sunbeam.isAlive() && sunbeam.getStance() == PetStance.GUARD,
                "Breaking Pet Perch must safely release Sunbeam to GUARD");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void biomeLanternsEmitFullLightAndSupportStandingAndHanging(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var lanterns = List.of(
                ArtilianBlocks.CRYSTAL_LANTERN.get(),
                ArtilianBlocks.EMBER_LANTERN.get(),
                ArtilianBlocks.EYE_LANTERN.get(),
                ArtilianBlocks.DRAGON_LANTERN.get());

        for (int i = 0; i < lanterns.size(); i++) {
            BlockPos standingRel = new BlockPos(2 + i, 2, 3);
            BlockPos hangingRel = new BlockPos(2 + i, 4, 3);
            BlockState standing = lanterns.get(i).defaultBlockState().setValue(LanternBlock.HANGING, false);
            BlockState hanging = lanterns.get(i).defaultBlockState().setValue(LanternBlock.HANGING, true);
            helper.setBlock(standingRel, standing);
            helper.setBlock(hangingRel, hanging);

            BlockPos sAbs = helper.absolutePos(standingRel);
            BlockPos hAbs = helper.absolutePos(hangingRel);
            helper.assertTrue(level.getBlockState(sAbs).getLightEmission(level, sAbs) == 15,
                    "Standing biome lantern must emit light level 15");
            helper.assertTrue(level.getBlockState(hAbs).getValue(LanternBlock.HANGING)
                    && level.getBlockState(hAbs).getLightEmission(level, hAbs) == 15,
                    "Hanging biome lantern must support HANGING=true and emit light level 15");
        }

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void displayRackStoresWeaponAndArmorAndQuickSwaps(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexRack", new Vec3(2.5, 2.0, 2.5));
        BlockPos relPos = new BlockPos(5, 2, 5);
        BlockPos absPos = helper.absolutePos(relPos);

        helper.setBlock(relPos, ArtilianBlocks.DISPLAY_RACK.get().defaultBlockState());
        DisplayRackBlockEntity rack = (DisplayRackBlockEntity) level.getBlockEntity(absPos);
        helper.assertTrue(rack != null, "DisplayRackBlockEntity must exist");

        // Place weapon, helmet, chestplate
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.SUNSTEEL_SWORD.get()));
        helper.assertTrue(rack.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Rack must accept SUNSTEEL_SWORD");
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.SUNSTEEL_HELMET.get()));
        helper.assertTrue(rack.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Rack must accept SUNSTEEL_HELMET");
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.SUNSTEEL_CHESTPLATE.get()));
        helper.assertTrue(rack.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Rack must accept SUNSTEEL_CHESTPLATE");

        // NBT persistence check
        CompoundTag saved = rack.saveWithoutMetadata(level.registryAccess());
        DisplayRackBlockEntity reloaded = new DisplayRackBlockEntity(absPos, level.getBlockState(absPos));
        reloaded.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(reloaded.getDisplayItem(DisplayRackBlockEntity.SLOT_WEAPON).is(ArtilianItems.SUNSTEEL_SWORD.get()),
                "Weapon slot must persist across NBT save/load");
        helper.assertTrue(reloaded.getDisplayItem(1).is(ArtilianItems.SUNSTEEL_HELMET.get())
                        && reloaded.getDisplayItem(2).is(ArtilianItems.SUNSTEEL_CHESTPLATE.get()),
                "Armor slots must persist across NBT save/load");

        // Shift + Right-Click quick-swap equips armor onto player and swaps worn pieces
        alex.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        alex.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        alex.setShiftKeyDown(true);
        helper.assertTrue(rack.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Shift + Right-Click must quick-swap armor");
        alex.setShiftKeyDown(false);

        helper.assertTrue(alex.getItemBySlot(EquipmentSlot.HEAD).is(ArtilianItems.SUNSTEEL_HELMET.get()),
                "Player must equip SUNSTEEL_HELMET from rack");
        helper.assertTrue(alex.getItemBySlot(EquipmentSlot.CHEST).is(ArtilianItems.SUNSTEEL_CHESTPLATE.get()),
                "Player must equip SUNSTEEL_CHESTPLATE from rack");
        helper.assertTrue(rack.getDisplayItem(1).is(Items.IRON_HELMET),
                "Player's prior IRON_HELMET must swap onto rack");
        helper.assertTrue(rack.getDisplayItem(2).isEmpty(),
                "Empty player chest slot must leave rack chest slot empty");

        // Empty-hand retrieve pops weapon first
        helper.assertTrue(rack.handleInteract(level, alex, InteractionHand.MAIN_HAND),
                "Empty hand click must retrieve stored weapon");
        helper.assertTrue(rack.getDisplayItem(DisplayRackBlockEntity.SLOT_WEAPON).isEmpty(),
                "Weapon slot must be empty after retrieval");
        helper.assertTrue(alex.getInventory().countItem(ArtilianItems.SUNSTEEL_SWORD.get()) == 1,
                "Retrieved SUNSTEEL_SWORD must return to player inventory");

        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p9_03_baseDecorEnforcesHopperImmunitySpectatorGateBreakIntegrityAndPetOwnerProtection(
            GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexP903", new Vec3(2.5, 3.0, 2.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveP903", new Vec3(8.5, 3.0, 2.5));

        // 1. Hopper immunity & null IItemHandler capability on Trophy Pedestal & Display Rack
        BlockPos pedRel = new BlockPos(4, 3, 4);
        BlockPos pedHopperRel = new BlockPos(4, 2, 4);
        BlockPos rackRel = new BlockPos(6, 3, 4);
        BlockPos rackHopperRel = new BlockPos(6, 2, 4);

        helper.setBlock(pedHopperRel, Blocks.HOPPER.defaultBlockState());
        helper.setBlock(pedRel, ArtilianBlocks.TROPHY_PEDESTAL.get().defaultBlockState());
        helper.setBlock(rackHopperRel, Blocks.HOPPER.defaultBlockState());
        helper.setBlock(rackRel, ArtilianBlocks.DISPLAY_RACK.get().defaultBlockState());

        BlockPos pedAbs = helper.absolutePos(pedRel);
        BlockPos rackAbs = helper.absolutePos(rackRel);
        TrophyPedestalBlockEntity pedestal = (TrophyPedestalBlockEntity) level.getBlockEntity(pedAbs);
        DisplayRackBlockEntity rack = (DisplayRackBlockEntity) level.getBlockEntity(rackAbs);

        helper.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, pedAbs, Direction.DOWN) == null,
                "EXPLOITED P9-03: TrophyPedestal must expose null IItemHandler capability");
        helper.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, rackAbs, Direction.DOWN) == null,
                "EXPLOITED P9-03: DisplayRack must expose null IItemHandler capability");

        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.PRISM_CORE.get()));
        pedestal.handleInteract(level, alex, InteractionHand.MAIN_HAND);
        alex.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.SUNSTEEL_SWORD.get()));
        rack.handleInteract(level, alex, InteractionHand.MAIN_HAND);

        HopperBlockEntity pedHopper = (HopperBlockEntity) level.getBlockEntity(helper.absolutePos(pedHopperRel));
        HopperBlockEntity rackHopper = (HopperBlockEntity) level.getBlockEntity(helper.absolutePos(rackHopperRel));
        for (int i = 0; i < 40; i++) {
            HopperBlockEntity.pushItemsTick(level, helper.absolutePos(pedHopperRel),
                    level.getBlockState(helper.absolutePos(pedHopperRel)), pedHopper);
            HopperBlockEntity.pushItemsTick(level, helper.absolutePos(rackHopperRel),
                    level.getBlockState(helper.absolutePos(rackHopperRel)), rackHopper);
        }
        helper.assertTrue(pedHopper.isEmpty() && !pedestal.getDisplayedTrophy().isEmpty(),
                "EXPLOITED P9-03: Hopper extracted trophy from TrophyPedestal");
        helper.assertTrue(rackHopper.isEmpty() && !rack.getDisplayItem(0).isEmpty(),
                "EXPLOITED P9-03: Hopper extracted weapon from DisplayRack");

        // 2. Spectator gate
        ServerPlayer spectator = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "SpecP903")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        spectator.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(!pedestal.handleInteract(level, spectator, InteractionHand.MAIN_HAND),
                "EXPLOITED P9-03: Spectator interacted with TrophyPedestal");
        helper.assertTrue(!rack.handleInteract(level, spectator, InteractionHand.MAIN_HAND),
                "EXPLOITED P9-03: Spectator interacted with DisplayRack");

        // 3. Pet Bed & Perch owner-only release protection
        CrystalFoxEntity alexFox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(4.5, 3.0, 7.5));
        BlockPos bedRel = new BlockPos(4, 3, 8);
        helper.setBlock(bedRel, ArtilianBlocks.PET_BED.get().defaultBlockState());
        PetRestBlockEntity bedBe = (PetRestBlockEntity) level.getBlockEntity(helper.absolutePos(bedRel));
        helper.assertTrue(bedBe.handleInteract(level, alex), "Alex must assign pet to Pet Bed");
        helper.assertTrue(!bedBe.handleInteract(level, steve),
                "EXPLOITED P9-03: Non-owner Steve released or hijacked Alex's resting pet");
        helper.assertTrue(alexFox.getUUID().equals(bedBe.getAssignedPetUuid())
                        && alexFox.getStance() == PetStance.HOLD,
                "EXPLOITED P9-03: Alex's resting pet assignment was cleared by non-owner");

        // 4. Block break drops stored items exactly once
        level.destroyBlock(pedAbs, false);
        level.destroyBlock(rackAbs, false);
        List<ItemEntity> droppedPrisms = level.getEntitiesOfClass(
                ItemEntity.class,
                new AABB(pedAbs).inflate(2.0),
                item -> item.getItem().is(ArtilianItems.PRISM_CORE.get()));
        List<ItemEntity> droppedSwords = level.getEntitiesOfClass(
                ItemEntity.class,
                new AABB(rackAbs).inflate(2.0),
                item -> item.getItem().is(ArtilianItems.SUNSTEEL_SWORD.get()));
        int prismCount = droppedPrisms.stream().mapToInt(e -> e.getItem().getCount()).sum();
        int swordCount = droppedSwords.stream().mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(prismCount == 1,
                "EXPLOITED P9-03: Breaking TrophyPedestal must drop PRISM_CORE exactly once, got " + prismCount);
        helper.assertTrue(swordCount == 1,
                "EXPLOITED P9-03: Breaking DisplayRack must drop SUNSTEEL_SWORD exactly once, got " + swordCount);

        helper.succeed();
    }
}
