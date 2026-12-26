package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.GazingPortalBlock;
import com.silkpanda.artilian.dimension.PrimalPortalBlock;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.GearEvents;
import com.silkpanda.artilian.gear.SunsteelAbilities;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetElementalSynergies;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.quest.QuestBoardSavedData;
import com.silkpanda.artilian.quest.QuestBoardSavedData.ActiveQuestSlot;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.quest.QuestObjectiveType;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.tnt.ArtilianPrimedTnt;
import com.silkpanda.artilian.tnt.TntVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Bugs found by the 2026-12-23 full code review (QA-04 onward in {@code qa/FINDINGS.md}). */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class CleanupReviewGameTests {
    private static final int PORTAL_SEARCH_RADIUS = 6; // even, like the 64 used in play

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        ArmorSetBonuses.clearPlayerState(player);
        return player;
    }

    private static void equip(ServerPlayer player, Item head, Item chest, Item legs, Item feet) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    private static <T extends ArtilianPetEntity> T spawnTamedPet(
            GameTestHelper helper, EntityType<T> type, ServerPlayer owner, Vec3 relPos) {
        T pet = type.create(helper.getLevel());
        Vec3 abs = helper.absoluteVec(relPos);
        pet.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        pet.setOwner(owner);
        pet.setPetId(UUID.randomUUID());
        helper.getLevel().addFreshEntity(pet);
        return pet;
    }

    /** QA-04: a player standing still keeps one light block, instead of it hopping head to feet every tick. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void walkingSunLightStaysPutWhileStandingStill(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexStill", new Vec3(7.5, 2.0, 5.5));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.SUNSTEEL_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.SUNSTEEL_CHESTPLATE.get()));
        BlockPos head = player.blockPosition().above();
        try {
            for (int tick = 1; tick <= 4; tick++) {
                ArmorSetBonuses.tickPlayerArmor(player);
                helper.assertTrue(level.getBlockState(head).is(Blocks.LIGHT),
                        "Walking Sun light should stay at head height, moved on tick " + tick);
            }
        } finally {
            ArmorSetBonuses.clearPlayerState(player);
            CustomTntGameTests.removeTestPlayer(level, player);
        }
        helper.succeed();
    }

    /** QA-11: the armor trails check the movement the client reports, which is where a real player's walking shows up. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void armorTrailSeesClientReportedMovement(GameTestHelper helper) {
        ServerPlayer player = spawnTestPlayer(helper, "AlexTrail", new Vec3(7.5, 2.0, 5.5));
        try {
            player.setDeltaMovement(Vec3.ZERO);
            player.setKnownMovement(Vec3.ZERO);
            helper.assertFalse(ArmorSetBonuses.isMovingHorizontally(player), "Standing still should not count as moving");
            player.setKnownMovement(new Vec3(0.2, 0.0, 0.0));
            helper.assertTrue(ArmorSetBonuses.isMovingHorizontally(player), "Walking should count as moving");
        } finally {
            CustomTntGameTests.removeTestPlayer(helper.getLevel(), player);
        }
        helper.succeed();
    }

    /** QA-12: a Solar Flare light that expires while its chunk is unloaded is removed once the chunk is back. */
    @GameTest(template = "tnt_arena", timeoutTicks = 800)
    public static void solarFlareLightInUnloadedChunkIsStillRemoved(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveFlare", new Vec3(7.5, 2.0, 5.5));
        BlockPos far = helper.absolutePos(new BlockPos(7, 40, 5)).offset(0, 0, -4096);
        level.getChunk(far);
        helper.assertTrue(SunsteelAbilities.castSolarFlare(level, player, ArtilianItems.SUNSTEEL_AXE.get(), far),
                "Solar Flare should cast");
        helper.assertTrue(level.getBlockState(far).is(Blocks.LIGHT), "Solar Flare should place a light");
        CustomTntGameTests.removeTestPlayer(level, player);

        helper.runAfterDelay(SunsteelAbilities.SOLAR_FLARE_DURATION_TICKS + 10, () -> {
            helper.assertFalse(level.isLoaded(far), "Test needs the far chunk to have unloaded by now");
            level.getChunk(far);
            SunsteelAbilities.tickServerLevel(level);
            helper.assertFalse(level.getBlockState(far).is(Blocks.LIGHT),
                    "An expired Solar Flare light must not become permanent");
            helper.succeed();
        });
    }

    /** QA-12: quitting mid-Solar Flare must not save the light into the world. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40, batch = "artilian_server_stopping")
    public static void stoppingServerRemovesTemporaryBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexQuit", new Vec3(7.5, 2.0, 5.5));
        BlockPos pos = helper.absolutePos(new BlockPos(7, 5, 7));
        helper.assertTrue(SunsteelAbilities.castSolarFlare(level, player, ArtilianItems.SUNSTEEL_AXE.get(), pos),
                "Solar Flare should cast");
        helper.assertTrue(level.getBlockState(pos).is(Blocks.LIGHT), "Solar Flare should place a light");
        CustomTntGameTests.removeTestPlayer(level, player);
        GearEvents.onServerStopping(new ServerStoppingEvent(level.getServer()));
        helper.assertFalse(level.getBlockState(pos).is(Blocks.LIGHT), "Stopping the server should remove the light");
        helper.succeed();
    }

    /** QA-05: Twin-Star 4-piece Regeneration I actually heals (it was refreshed before every heal tick). */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void twinStarRegenerationActuallyHeals(GameTestHelper helper) {
        ServerPlayer player = spawnTestPlayer(helper, "SteveRegen", new Vec3(7.5, 2.0, 5.5));
        equip(player, ArtilianItems.TWIN_STAR_HELMET.get(), ArtilianItems.TWIN_STAR_CHESTPLATE.get(),
                ArtilianItems.TWIN_STAR_LEGGINGS.get(), ArtilianItems.TWIN_STAR_BOOTS.get());
        player.setHealth(10.0F);
        try {
            for (int tick = 0; tick < 200; tick++) {
                ArmorSetBonuses.tickPlayerArmor(player);
                MobEffectInstance regen = player.getEffect(MobEffects.REGENERATION);
                helper.assertTrue(regen != null, "Regeneration should never lapse while the set is worn");
                regen.tick(player, () -> {});
                MobEffectInstance sight = player.getEffect(MobEffects.NIGHT_VISION);
                sight.tick(player, () -> {});
                helper.assertFalse(sight.endsWithin(200), "Night Vision must stay above the 200-tick flicker point");
            }
            helper.assertTrue(player.getHealth() >= 12.0F,
                    "10 s of Regeneration I should heal at least 2 health, got " + player.getHealth());
        } finally {
            CustomTntGameTests.removeTestPlayer(helper.getLevel(), player);
        }
        helper.succeed();
    }

    private static void assertPortalFound(
            GameTestHelper helper, BlockState portal, BlockPos portalPos, BlockPos around, String message) {
        ServerLevel level = helper.getLevel();
        level.setBlock(portalPos, portal, 18);
        BlockPos found = portal.is(ArtilianBlocks.GAZING_PORTAL.get())
                ? GazingPortalBlock.findClosestPortal(level, around, PORTAL_SEARCH_RADIUS)
                : PrimalPortalBlock.findClosestPortal(level, around, PORTAL_SEARCH_RADIUS);
        level.setBlock(portalPos, Blocks.AIR.defaultBlockState(), 18);
        helper.assertTrue(portalPos.equals(found), message + ", found " + found);
    }

    /** QA-06: the return-portal search sees every column, not every second one. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40, batch = "artilian_portal_search")
    public static void portalSearchFindsPortalAtOddOffset(GameTestHelper helper) {
        BlockPos portalPos = helper.absolutePos(new BlockPos(7, 3, 7));
        BlockPos around = portalPos.offset(3, 0, 3);
        assertPortalFound(helper, ArtilianBlocks.GAZING_PORTAL.get().defaultBlockState(), portalPos, around,
                "Gazing Portal 3 blocks away should be found");
        assertPortalFound(helper, ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState(), portalPos, around,
                "Primal Portal 3 blocks away should be found");
        helper.succeed();
    }

    /** QA-06: a portal in a basement, well below the roof, is found too. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40, batch = "artilian_portal_search")
    public static void portalSearchFindsPortalFarBelowRoof(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos portalPos = helper.absolutePos(new BlockPos(7, 3, 7));
        BlockPos roof = portalPos.above(24);
        level.setBlock(roof, Blocks.STONE.defaultBlockState(), 3);
        try {
            BlockPos around = portalPos.above(40);
            assertPortalFound(helper, ArtilianBlocks.GAZING_PORTAL.get().defaultBlockState(), portalPos, around,
                    "Gazing Portal under a roof should be found");
            assertPortalFound(helper, ArtilianBlocks.PRIMAL_PORTAL.get().defaultBlockState(), portalPos, around,
                    "Primal Portal under a roof should be found");
        } finally {
            level.setBlock(roof, Blocks.AIR.defaultBlockState(), 3);
        }
        helper.succeed();
    }

    /** QA-07: Eclipse Harmony is refreshed every 40 ticks, so it has to outlast that by the 200-tick flicker point. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void eclipseHarmonyNightVisionNeverFlickers(GameTestHelper helper) {
        ServerPlayer player = spawnTestPlayer(helper, "AlexEclipse", new Vec3(7.5, 2.0, 5.5));
        ArtilianPetEntity wisp = spawnTamedPet(helper, ArtilianEntities.SHADOW_WISP.get(), player, new Vec3(8.5, 2.0, 5.5));
        ArtilianPetEntity star = spawnTamedPet(
                helper, ArtilianEntities.STARLIGHT_STAR_BRIGHT.get(), player, new Vec3(6.5, 2.0, 5.5));
        try {
            helper.assertTrue(PetElementalSynergies.activeSynergiesFor(player, helper.getLevel())
                    .contains(PetElementalSynergies.Synergy.ECLIPSE_HARMONY), "Eclipse Harmony should be active");
            PetElementalSynergies.tickPlayerSynergies(player);
            MobEffectInstance sight = player.getEffect(MobEffects.NIGHT_VISION);
            helper.assertTrue(sight != null && sight.getDuration() - 40 > 200,
                    "Night Vision should still have over 200 ticks left at the next refresh, got " + sight);
        } finally {
            wisp.discard();
            star.discard();
            CustomTntGameTests.removeTestPlayer(helper.getLevel(), player);
        }
        helper.succeed();
    }

    /** QA-08: right-clicking a pet with the whistle goes through the real interaction path, not just the item method. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void whistleClickOnPetChangesStance(GameTestHelper helper) {
        ServerPlayer player = spawnTestPlayer(helper, "SteveWhistle", new Vec3(7.5, 2.0, 5.5));
        ArtilianPetEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), player, new Vec3(8.5, 2.0, 5.5));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ArtilianItems.PET_WHISTLE.get()));
        try {
            player.interactOn(fox, InteractionHand.MAIN_HAND);
            helper.assertTrue(fox.getStance() == PetStance.AGGRESSIVE,
                    "Clicking a pet with the whistle should cycle GUARD to AGGRESSIVE, got " + fox.getStance());
        } finally {
            fox.discard();
            CustomTntGameTests.removeTestPlayer(helper.getLevel(), player);
        }
        helper.succeed();
    }

    /** QA-09: a dispenser primes every custom TNT instead of spitting some out as items. */
    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void dispenserPrimesEveryTntVariant(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<Item> tnts = List.of(
                ArtilianBlocks.PARTY_TNT.get().asItem(),
                ArtilianBlocks.BOUNCE_TNT.get().asItem(),
                ArtilianBlocks.FROST_NOVA_TNT.get().asItem(),
                ArtilianBlocks.CLUSTER_QUARRY_TNT.get().asItem(),
                ArtilianBlocks.STARLIGHT_GRAVITY_TNT.get().asItem(),
                ArtilianBlocks.BRIMSTONE_METEOR_TNT.get().asItem(),
                ArtilianBlocks.DRAGONFIRE_MEGA_TNT.get().asItem());
        helper.assertTrue(tnts.size() == TntVariant.values().length, "Test should cover every TNT variant");
        for (int i = 0; i < tnts.size(); i++) {
            BlockPos pos = new BlockPos(1 + i * 2, 2, 5);
            helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH));
            DispenserBlockEntity dispenser = helper.getBlockEntity(pos);
            dispenser.setItem(0, new ItemStack(tnts.get(i)));
            helper.setBlock(pos.north(), Blocks.REDSTONE_BLOCK);
        }
        AABB arena = new AABB(helper.absolutePos(BlockPos.ZERO))
                .minmax(new AABB(helper.absolutePos(new BlockPos(14, 14, 14))));
        helper.runAfterDelay(8, () -> {
            Set<TntVariant> primed = EnumSet.noneOf(TntVariant.class);
            for (ArtilianPrimedTnt tnt : level.getEntitiesOfClass(ArtilianPrimedTnt.class, arena)) {
                primed.add(tnt.getVariant());
                tnt.discard();
            }
            helper.assertTrue(primed.size() == TntVariant.values().length,
                    "Dispensers should prime all TNT variants, saw " + primed);
            helper.succeed();
        });
    }

    /** QA-10: dropping a quest that no longer exists must not leave two slots claiming the same index. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void questBoardReloadKeepsSlotIndexesUnique(GameTestHelper helper) {
        QuestBoardSavedData original = new QuestBoardSavedData();
        CompoundTag tag = original.save(new CompoundTag(), helper.getLevel().registryAccess());
        ListTag slots = tag.getList("Slots", Tag.TAG_COMPOUND);
        slots.getCompound(0).putString("QuestId", "artilian:quest_removed_in_an_update");

        QuestBoardSavedData loaded = QuestBoardSavedData.load(tag, helper.getLevel().registryAccess());
        for (int i = 0; i < QuestBoardSavedData.SLOT_COUNT; i++) {
            helper.assertTrue(loaded.getSlot(i).slotIndex() == i,
                    "Slot " + i + " should report its own index, got " + loaded.getSlot(i).slotIndex());
        }
        helper.assertTrue(loaded.getSlot(1).questId().equals(original.getSlot(1).questId()),
                "Surviving quests should stay in their own slot");
        helper.succeed();
    }

    /** QA-13: the signature hit lands on top of the pet's normal hit, and is credited to the pet. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void petSignatureDamageLandsAfterNormalHit(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexSignature", new Vec3(7.5, 2.0, 5.5));
        ArtilianPetEntity zaphox = spawnTamedPet(helper, ArtilianEntities.ZAPHOX.get(), player, new Vec3(8.5, 2.0, 5.5));
        Husk husk = EntityType.HUSK.create(level);
        Vec3 pos = helper.absoluteVec(new Vec3(9.5, 2.0, 5.5));
        husk.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        husk.setNoAi(true);
        level.addFreshEntity(husk);
        try {
            helper.assertTrue(zaphox.tryConsumeSignatureCooldown(), "Signature should start ready");
            husk.setHealth(husk.getMaxHealth());
            PetService.performElementalAttack(zaphox, husk, level);
            float normalHit = husk.getMaxHealth() - husk.getHealth();
            PetSignatureAbilities.triggerSignature(zaphox, husk, level);
            float total = husk.getMaxHealth() - husk.getHealth();
            helper.assertTrue(normalHit > 0.0F, "Normal hit should land");
            helper.assertTrue(Math.abs(total - normalHit - 2.5F) < 0.01F,
                    "Signature should add its full 2.5 damage after a " + normalHit + " hit, total was " + total);
            helper.assertTrue(husk.getLastDamageSource() != null && husk.getLastDamageSource().getEntity() == zaphox,
                    "Signature damage should be credited to the pet");
        } finally {
            husk.discard();
            zaphox.discard();
            CustomTntGameTests.removeTestPlayer(level, player);
        }
        helper.succeed();
    }

    /** QA-14: pressing Next pays a sibling who is online now, and one who logged off when they come back. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void questSwapPaysSiblingsWhoHaveNotClaimed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = helper.makeMockServerPlayerInLevel();
        ServerPlayer steve = helper.makeMockServerPlayerInLevel();
        Item treat = ArtilianItems.BIOME_TREAT.get();
        QuestBoardSavedData data = QuestBoardService.getData(level);
        ActiveQuestSlot slot = data.getSlot(0);
        UUID awayHelper = UUID.randomUUID();
        try {
            slot.resetFor(data.allocateInstanceId(), ArtilianMod.id("sunsteel_miner"));
            slot.helpers().add(awayHelper);
            QuestBoardService.recordProgress(level.getServer(), QuestObjectiveType.MINE_SUNSTEEL, 6, alex);
            helper.assertTrue(QuestBoardService.tryClaimReward(alex, 0, slot.instanceId()), "Alex should claim");
            helper.assertTrue(QuestBoardService.tryRefreshSlot(alex, 0, slot.instanceId()), "Alex should press Next");
            helper.assertTrue(alex.getInventory().countItem(treat) == 3,
                    "Alex should be paid once, has " + alex.getInventory().countItem(treat));
            helper.assertTrue(steve.getInventory().countItem(treat) == 3,
                    "Steve should get 3 unclaimed treats, has " + steve.getInventory().countItem(treat));

            QuestBoardSavedData reloaded = QuestBoardSavedData.load(
                    data.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
            helper.assertTrue(reloaded.takeOwedRewards(awayHelper).equals(List.of(ArtilianMod.id("sunsteel_miner"))),
                    "The absent helper's reward should survive a restart");
            data.takeOwedRewards(awayHelper);

            data.oweReward(steve.getUUID(), ArtilianMod.id("sunsteel_miner"));
            QuestBoardService.deliverOwedRewards(steve);
            QuestBoardService.deliverOwedRewards(steve);
            helper.assertTrue(steve.getInventory().countItem(treat) == 6,
                    "An owed reward should be delivered exactly once, has " + steve.getInventory().countItem(treat));
        } finally {
            level.getServer().getPlayerList().remove(alex);
            level.getServer().getPlayerList().remove(steve);
        }
        helper.succeed();
    }

    /** QA-14: swapping away an unfinished quest pays nobody. */
    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void questSwapOfUnfinishedQuestPaysNobody(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = helper.makeMockServerPlayerInLevel();
        QuestBoardSavedData data = QuestBoardService.getData(level);
        ActiveQuestSlot slot = data.getSlot(0);
        try {
            slot.resetFor(data.allocateInstanceId(), ArtilianMod.id("sunsteel_miner"));
            QuestBoardService.recordProgress(level.getServer(), QuestObjectiveType.MINE_SUNSTEEL, 5, alex);
            data.setLastManualRefreshTick(level.getServer().overworld().getGameTime()
                    - QuestBoardService.MANUAL_REFRESH_COOLDOWN_TICKS);
            helper.assertTrue(QuestBoardService.tryRefreshSlot(alex, 0, slot.instanceId()), "Swap should work");
            helper.assertTrue(alex.getInventory().countItem(ArtilianItems.BIOME_TREAT.get()) == 0,
                    "An unfinished quest must not pay out");
            helper.assertTrue(data.takeOwedRewards(alex.getUUID()).isEmpty(), "An unfinished quest must not be owed");
        } finally {
            level.getServer().getPlayerList().remove(alex);
        }
        helper.succeed();
    }
}
