package com.silkpanda.artilian.gametest.security;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gametest.CustomTntGameTests;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.ArtilianArmorItem;
import com.silkpanda.artilian.gear.DragonscaleAbilities;
import com.silkpanda.artilian.gear.PrismaticAbilities;
import com.silkpanda.artilian.gear.StarlightAbilities;
import com.silkpanda.artilian.gear.SunsteelAbilities;
import com.silkpanda.artilian.gear.TwinStarAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.pet.AmberDragonlingEntity;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CinderCragEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.pet.EmberDrakeEntity;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.pet.ShadowWispEntity;
import com.silkpanda.artilian.pet.StormDragonlingEntity;
import com.silkpanda.artilian.pet.ZaphoxEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;
import java.util.UUID;

/**
 * Security &amp; kid-safety probes for Phase 6 Abilities Overhaul ({@code P6-01}), indexed in
 * {@code security/abilities/README.md} and logged in {@code security/FINDINGS.md}.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class Phase6SecurityProbes {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        ArmorSetBonuses.clearPlayerState(player);
        return player;
    }

    private static ChesterEntity spawnOwnedChester(GameTestHelper helper, ServerPlayer owner, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 abs = helper.absoluteVec(relPos);
        chester.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        chester.setOwner(owner);
        level.addFreshEntity(chester);
        return chester;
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

    private static CanopyDragonlingEntity spawnBefriendedUncapturedDragonling(
            GameTestHelper helper, Vec3 relPos) {
        ServerLevel level = helper.getLevel();
        CanopyDragonlingEntity dragonling = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        Vec3 abs = helper.absoluteVec(relPos);
        dragonling.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        dragonling.addAffinity(ArtilianPetEntity.MAX_AFFINITY);
        level.addFreshEntity(dragonling);
        return dragonling;
    }

    private static Husk spawnTargetHusk(GameTestHelper helper, BlockPos relPos) {
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, relPos);
        husk.setHealth(husk.getMaxHealth());
        return husk;
    }

    private static void resetCasterState(ServerPlayer player, Item item) {
        ManaData.get(player).restore(100);
        player.getCooldowns().removeCooldown(item);
    }

    private static void assertKidSafeUnscathed(
            GameTestHelper helper, String context, List<LivingEntity> safeEntities, List<Float> beforeHp) {
        for (int i = 0; i < safeEntities.size(); i++) {
            LivingEntity entity = safeEntities.get(i);
            float expectedHp = beforeHp.get(i);
            helper.assertTrue(entity.isAlive() && entity.getHealth() >= expectedHp,
                    "EXPLOITED P6-01: " + context + " harmed kid-safe entity "
                            + entity.getType().getDescriptionId()
                            + " (hp " + entity.getHealth() + " < " + expectedHp + ")");
            helper.assertTrue(entity.getRemainingFireTicks() <= 0,
                    "EXPLOITED P6-01: " + context + " ignited kid-safe entity "
                            + entity.getType().getDescriptionId());
            helper.assertFalse(entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                            || entity.hasEffect(MobEffects.WEAKNESS)
                            || entity.hasEffect(MobEffects.LEVITATION),
                    "EXPLOITED P6-01: " + context + " applied harmful debuff to kid-safe entity "
                            + entity.getType().getDescriptionId());
        }
    }

    private static void assertNoFireBlocksInArena(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int x = 1; x <= 13; x++) {
            for (int y = 1; y <= 6; y++) {
                for (int z = 1; z <= 13; z++) {
                    BlockPos pos = helper.absolutePos(new BlockPos(x, y, z));
                    helper.assertFalse(level.getBlockState(pos).is(Blocks.FIRE),
                            "EXPLOITED P6-01: Phase 6 ability placed terrain fire at " + pos);
                }
            }
        }
    }

    /**
     * P6-01 (Weapons & Tools): All offensive weapon/tool abilities across Sunsteel, Starlight,
     * Prismatic, Dragonscale, and Twin-Star spare players, Chester, villagers, golems, tamed wolves,
     * tamed pets, befriended uncaptured pets, and baby animals while damaging hostiles.
     */
    @GameTest(template = "tnt_arena", timeoutTicks = 80)
    public static void p6_01_weaponAndToolAbilitiesSpareAllKidSafeTargetsAndBefriendedPets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexAudit", new Vec3(7.5, 2.0, 4.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveAudit", new Vec3(6.5, 2.0, 6.5));
        ChesterEntity chester = spawnOwnedChester(helper, alex, new Vec3(8.5, 2.0, 6.5));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 7));
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(8, 2, 7));
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(6, 2, 8));
        wolf.tame(steve);
        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(8.5, 2.0, 8.5));
        CanopyDragonlingEntity dragonling = spawnBefriendedUncapturedDragonling(helper, new Vec3(7.5, 2.0, 6.0));
        Sheep babySheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(7, 2, 8));
        babySheep.setBaby(true);

        Husk husk = spawnTargetHusk(helper, new BlockPos(7, 2, 9));
        husk.setHealth(200.0F);
        float huskBefore = husk.getHealth();

        List<LivingEntity> safeEntities = List.of(
                steve, chester, villager, golem, wolf, fox, dragonling, babySheep);
        List<Float> beforeHp = safeEntities.stream().map(LivingEntity::getHealth).toList();

        alex.lookAt(EntityAnchorArgument.Anchor.EYES, husk.getEyePosition());

        resetCasterState(alex, ArtilianItems.SUNSTEEL_AXE.get());
        SunsteelAbilities.castSpringboardSlam(level, alex, ArtilianItems.SUNSTEEL_AXE.get());
        alex.teleportTo(helper.absoluteVec(new Vec3(7.5, 2.0, 6.5)).x,
                helper.absoluteVec(new Vec3(7.5, 2.0, 6.5)).y,
                helper.absoluteVec(new Vec3(7.5, 2.0, 6.5)).z);
        alex.lookAt(EntityAnchorArgument.Anchor.EYES, husk.getEyePosition());

        resetCasterState(alex, ArtilianItems.STARLIGHT_AXE.get());
        StarlightAbilities.castGravityVortex(level, alex, ArtilianItems.STARLIGHT_AXE.get());

        resetCasterState(alex, ArtilianItems.STARLIGHT_HOE.get());
        StarlightAbilities.castStarSeedBolt(level, alex, ArtilianItems.STARLIGHT_HOE.get());

        resetCasterState(alex, ArtilianItems.PRISMATIC_AXE.get());
        PrismaticAbilities.castBrimstoneLeap(level, alex, ArtilianItems.PRISMATIC_AXE.get());

        resetCasterState(alex, ArtilianItems.PRISMATIC_HOE.get());
        PrismaticAbilities.castFireScythe(
                level, alex, new ItemStack(ArtilianItems.PRISMATIC_HOE.get()), ArtilianItems.PRISMATIC_HOE.get());

        alex.lookAt(EntityAnchorArgument.Anchor.EYES, husk.getEyePosition());
        resetCasterState(alex, ArtilianItems.DRAGONSCALE_SWORD.get());
        DragonscaleAbilities.castDragonfireBreath(level, alex, ArtilianItems.DRAGONSCALE_SWORD.get());

        resetCasterState(alex, ArtilianItems.DRAGONSCALE_AXE.get());
        DragonscaleAbilities.castWingbeatRoar(level, alex, ArtilianItems.DRAGONSCALE_AXE.get());

        resetCasterState(alex, ArtilianItems.DRAGONSCALE_HOE.get());
        DragonscaleAbilities.castPrimalVines(level, alex, ArtilianItems.DRAGONSCALE_HOE.get());

        alex.lookAt(EntityAnchorArgument.Anchor.EYES, husk.getEyePosition());
        resetCasterState(alex, ArtilianItems.TWIN_STAR_BLADE.get());
        TwinStarAbilities.castEclipseBlinkStrike(level, alex, ArtilianItems.TWIN_STAR_BLADE.get());

        resetCasterState(alex, ArtilianItems.TWIN_STAR_AXE.get());
        TwinStarAbilities.castTwinRealmOrbit(level, alex, ArtilianItems.TWIN_STAR_AXE.get());

        helper.assertTrue(husk.getHealth() < huskBefore,
                "Phase 6 weapon/tool abilities should damage hostile Husk");
        assertKidSafeUnscathed(helper, "Phase 6 weapon/tool abilities", safeEntities, beforeHp);
        assertNoFireBlocksInArena(helper);
        helper.succeed();
    }

    /**
     * P6-01 (Armor Sets): All 5 armor set bonuses spare kid-safe targets (including befriended
     * uncaptured pets) and Walking Sun never overwrites BlockEntities.
     */
    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void p6_01_armorSetBonusesSpareAllKidSafeTargetsAndPlaceAirOnlyLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chestRel = new BlockPos(7, 3, 6);
        BlockPos floorRel = new BlockPos(7, 1, 6);
        helper.setBlock(floorRel, Blocks.STONE);
        helper.setBlock(chestRel, Blocks.CHEST);

        ServerPlayer wearer = spawnTestPlayer(helper, "AlexArmorAudit", new Vec3(7.5, 2.0, 6.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveArmorAudit", new Vec3(6.5, 2.0, 6.5));
        ChesterEntity chester = spawnOwnedChester(helper, wearer, new Vec3(8.5, 2.0, 6.5));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 7));
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(8, 2, 7));
        CanopyDragonlingEntity dragonling = spawnBefriendedUncapturedDragonling(helper, new Vec3(7.5, 2.0, 7.5));
        Husk husk = spawnTargetHusk(helper, new BlockPos(7, 2, 8));
        husk.setHealth(150.0F);
        float huskBefore = husk.getHealth();

        List<LivingEntity> safeEntities = List.of(steve, chester, villager, golem, dragonling);
        List<Float> beforeHp = safeEntities.stream().map(LivingEntity::getHealth).toList();

        // Sunsteel: Walking Sun + Solar Nova
        equipFullSet(wearer, ArtilianItems.SUNSTEEL_HELMET.get(), ArtilianItems.SUNSTEEL_CHESTPLATE.get(),
                ArtilianItems.SUNSTEEL_LEGGINGS.get(), ArtilianItems.SUNSTEEL_BOOTS.get());
        ArtilianArmorItem.applySetBonus(wearer);
        helper.assertTrue(level.getBlockState(helper.absolutePos(chestRel)).is(Blocks.CHEST),
                "EXPLOITED P6-01: Walking Sun overwrote Chest BlockEntity");
        helper.assertTrue(ArmorSetBonuses.triggerSolarNova(level, wearer), "Solar Nova should trigger");
        ArmorSetBonuses.clearPlayerState(wearer);

        // Starlight: Meteor Slam
        equipFullSet(wearer, ArtilianItems.STARLIGHT_HELMET.get(), ArtilianItems.STARLIGHT_CHESTPLATE.get(),
                ArtilianItems.STARLIGHT_LEGGINGS.get(), ArtilianItems.STARLIGHT_BOOTS.get());
        helper.assertTrue(ArmorSetBonuses.triggerMeteorSlam(level, wearer), "Meteor Slam should trigger");
        ArmorSetBonuses.clearPlayerState(wearer);

        // Prismatic: Orbiting Zap + Firework Dome
        equipFullSet(wearer, ArtilianItems.PRISMATIC_HELMET.get(), ArtilianItems.PRISMATIC_CHESTPLATE.get(),
                ArtilianItems.PRISMATIC_LEGGINGS.get(), ArtilianItems.PRISMATIC_BOOTS.get());
        helper.assertTrue(ArmorSetBonuses.tickPrismaticCrystalZap(level, wearer), "Prismatic Zap should trigger");
        helper.assertTrue(ArmorSetBonuses.triggerPrismFireworkDome(level, wearer), "Prism Dome should trigger");
        ArmorSetBonuses.clearPlayerState(wearer);

        // Dragonscale: Dragon Vortex
        equipFullSet(wearer, ArtilianItems.DRAGONSCALE_HELMET.get(), ArtilianItems.DRAGONSCALE_CHESTPLATE.get(),
                ArtilianItems.DRAGONSCALE_LEGGINGS.get(), ArtilianItems.DRAGONSCALE_BOOTS.get());
        helper.assertTrue(ArmorSetBonuses.triggerDragonVortex(level, wearer), "Dragon Vortex should trigger");
        ArmorSetBonuses.clearPlayerState(wearer);

        // Twin-Star: Supernova Sanctuary
        equipFullSet(wearer, ArtilianItems.TWIN_STAR_HELMET.get(), ArtilianItems.TWIN_STAR_CHESTPLATE.get(),
                ArtilianItems.TWIN_STAR_LEGGINGS.get(), ArtilianItems.TWIN_STAR_BOOTS.get());
        helper.assertTrue(ArmorSetBonuses.triggerTwinStarSupernova(level, wearer), "Twin-Star Supernova should trigger");
        ArmorSetBonuses.clearPlayerState(wearer);

        helper.assertTrue(husk.getHealth() < huskBefore, "Armor reactive bonuses should damage Husk");
        helper.assertTrue(level.getBlockState(helper.absolutePos(chestRel)).is(Blocks.CHEST),
                "EXPLOITED P6-01: Armor bonuses altered Chest");
        helper.assertTrue(level.getBlockState(helper.absolutePos(floorRel)).is(Blocks.STONE),
                "EXPLOITED P6-01: Armor bonuses altered Stone floor");
        assertKidSafeUnscathed(helper, "Phase 6 armor set bonuses", safeEntities, beforeHp);
        assertNoFireBlocksInArena(helper);
        helper.succeed();
    }

    private static void equipFullSet(ServerPlayer player, Item head, Item chest, Item legs, Item feet) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    /**
     * P6-01 (Pet Signatures & Whistle): Pet signature abilities reject direct kid-safe primary
     * targets and spare kid-safe bystanders in AoE/chain blasts; Pet Command Whistle enforces owner-only control.
     */
    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void p6_01_petSignaturesAndWhistleEnforceKidSafeAndOwnerOnlyControls(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexPetAudit", new Vec3(7.5, 2.0, 5.5));
        ServerPlayer steve = spawnTestPlayer(helper, "StevePetAudit", new Vec3(6.5, 2.0, 7.5));
        ChesterEntity chester = spawnOwnedChester(helper, alex, new Vec3(8.5, 2.0, 7.5));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));
        CanopyDragonlingEntity befriended = spawnBefriendedUncapturedDragonling(helper, new Vec3(8.5, 2.0, 8.5));

        CrystalFoxEntity fox = spawnTamedPet(helper, ArtilianEntities.CRYSTAL_FOX.get(), alex, new Vec3(7.5, 2.0, 6.5));
        EmberDrakeEntity drake = spawnTamedPet(helper, ArtilianEntities.EMBER_DRAKE.get(), alex, new Vec3(7.0, 2.0, 6.5));
        ZaphoxEntity zaphox = spawnTamedPet(helper, ArtilianEntities.ZAPHOX.get(), alex, new Vec3(8.0, 2.0, 6.5));
        CinderCragEntity crag = spawnTamedPet(helper, ArtilianEntities.CINDER_CRAG.get(), alex, new Vec3(7.5, 2.0, 6.0));
        AmberDragonlingEntity amber = spawnTamedPet(helper, ArtilianEntities.AMBER_DRAGONLING.get(), alex, new Vec3(7.0, 2.0, 6.0));
        StormDragonlingEntity storm = spawnTamedPet(helper, ArtilianEntities.STORM_DRAGONLING.get(), alex, new Vec3(8.0, 2.0, 6.0));
        ShadowWispEntity wisp = spawnTamedPet(helper, ArtilianEntities.SHADOW_WISP.get(), alex, new Vec3(6.5, 2.0, 6.0));

        Husk husk = spawnTargetHusk(helper, new BlockPos(7, 2, 8));
        husk.setHealth(120.0F);
        float huskBefore = husk.getHealth();

        List<LivingEntity> safeEntities = List.of(steve, chester, villager, befriended);
        List<Float> beforeHp = safeEntities.stream().map(LivingEntity::getHealth).toList();

        // Part A: Direct signature calls against kid-safe targets must be blocked by PetSignatureAbilities
        PetSignatureAbilities.triggerSignature(wisp, steve, level);
        PetSignatureAbilities.triggerSignature(fox, steve, level);
        PetSignatureAbilities.triggerSignature(drake, villager, level);
        PetSignatureAbilities.triggerSignature(amber, befriended, level);
        assertKidSafeUnscathed(helper, "Direct PetSignatureAbilities call", safeEntities, beforeHp);

        // Part B: AoE/chain signatures on hostile Husk must spare all kid-safe bystanders
        for (ArtilianPetEntity pet : List.of(fox, drake, zaphox, crag, amber, storm)) {
            PetSignatureAbilities.triggerSignature(pet, husk, level);
        }
        helper.assertTrue(husk.getHealth() < huskBefore,
                "Pet signature abilities should damage hostile Husk");
        assertKidSafeUnscathed(helper, "AoE/chain PetSignatureAbilities", safeEntities, beforeHp);

        // Part C: Non-owner Steve cannot use Pet Whistle to change Alex's pet stance or rally it
        ItemStack whistle = new ItemStack(ArtilianItems.PET_WHISTLE.get());
        steve.setItemInHand(InteractionHand.MAIN_HAND, whistle);
        fox.setStance(PetStance.GUARD);
        Vec3 foxPosBefore = fox.position();
        whistle.getItem().interactLivingEntity(whistle, steve, fox, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.getStance() == PetStance.GUARD,
                "EXPLOITED P6-01: Non-owner PetWhistle changed Alex's pet stance");
        whistle.getItem().use(level, steve, InteractionHand.MAIN_HAND);
        helper.assertTrue(fox.position().distanceToSqr(foxPosBefore) < 0.01,
                "EXPLOITED P6-01: Non-owner PetWhistle rallied Alex's pet");
        assertNoFireBlocksInArena(helper);
        helper.succeed();
    }

    /**
     * P6-01 (Block &amp; Terrain Safety): Phase 6 block-interacting abilities never overwrite
     * BlockEntities (Chests), never break Obsidian/unbreakables, and never place fire blocks.
     */
    @GameTest(template = "tnt_arena", timeoutTicks = 60)
    public static void p6_01_phase6BlockAbilitiesNeverBreakBlockEntitiesObsidianOrPlaceFire(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexBlockAudit", new Vec3(7.5, 2.0, 4.5));

        BlockPos chestRel = new BlockPos(7, 2, 7);
        BlockPos obsidianRel = new BlockPos(8, 2, 7);
        BlockPos stoneRel = new BlockPos(6, 2, 7);
        BlockPos sandRel = new BlockPos(7, 2, 8);
        BlockPos logRel = new BlockPos(7, 3, 7);

        helper.setBlock(chestRel, Blocks.CHEST);
        helper.setBlock(obsidianRel, Blocks.OBSIDIAN);
        helper.setBlock(stoneRel, Blocks.STONE);
        helper.setBlock(sandRel, Blocks.SAND);
        helper.setBlock(logRel, Blocks.OAK_LOG);

        BlockPos chestAbs = helper.absolutePos(chestRel);
        BlockPos obsidianAbs = helper.absolutePos(obsidianRel);
        BlockPos stoneAbs = helper.absolutePos(stoneRel);
        BlockPos sandAbs = helper.absolutePos(sandRel);
        BlockPos logAbs = helper.absolutePos(logRel);

        // Solar Flare must refuse to overwrite Chest or Stone
        helper.assertFalse(SunsteelAbilities.castSolarFlare(
                        level, player, ArtilianItems.SUNSTEEL_PICKAXE.get(), chestAbs),
                "EXPLOITED P6-01: Solar Flare accepted Chest BlockEntity");
        helper.assertFalse(SunsteelAbilities.castSolarFlare(
                        level, player, ArtilianItems.SUNSTEEL_PICKAXE.get(), stoneAbs),
                "EXPLOITED P6-01: Solar Flare accepted solid Stone");

        // Sun-Bridge facing Chest must never overwrite Chest
        player.setYRot(0.0F);
        resetCasterState(player, ArtilianItems.SUNSTEEL_SHOVEL.get());
        SunsteelAbilities.castSunBridge(level, player, ArtilianItems.SUNSTEEL_SHOVEL.get());
        helper.assertTrue(level.getBlockState(chestAbs).is(Blocks.CHEST),
                "EXPLOITED P6-01: Sun-Bridge overwrote Chest BlockEntity");

        // Vein Pulse must refuse Chest and non-ore Stone
        helper.assertFalse(PrismaticAbilities.castVeinPulse(
                        level, player, new ItemStack(ArtilianItems.PRISMATIC_PICKAXE.get()),
                        ArtilianItems.PRISMATIC_PICKAXE.get(), chestAbs),
                "EXPLOITED P6-01: Vein Pulse accepted Chest BlockEntity");
        helper.assertFalse(PrismaticAbilities.castVeinPulse(
                        level, player, new ItemStack(ArtilianItems.PRISMATIC_PICKAXE.get()),
                        ArtilianItems.PRISMATIC_PICKAXE.get(), stoneAbs),
                "EXPLOITED P6-01: Vein Pulse accepted non-ore Stone");

        // Magma-Sieve Smelt on Sand adjacent to Chest must spare Chest
        resetCasterState(player, ArtilianItems.PRISMATIC_SHOVEL.get());
        PrismaticAbilities.castMagmaSieveSmelt(
                level, player, new ItemStack(ArtilianItems.PRISMATIC_SHOVEL.get()),
                ArtilianItems.PRISMATIC_SHOVEL.get(), sandAbs, Direction.NORTH);
        helper.assertTrue(level.getBlockState(chestAbs).is(Blocks.CHEST),
                "EXPLOITED P6-01: Magma-Sieve Smelt broke adjacent Chest");

        // Dragon Bore on Stone adjacent to Chest & Obsidian must spare both
        resetCasterState(player, ArtilianItems.DRAGONSCALE_PICKAXE.get());
        DragonscaleAbilities.castDragonBore(
                level, player, new ItemStack(ArtilianItems.DRAGONSCALE_PICKAXE.get()),
                ArtilianItems.DRAGONSCALE_PICKAXE.get(), stoneAbs, Direction.NORTH);
        helper.assertTrue(level.getBlockState(chestAbs).is(Blocks.CHEST),
                "EXPLOITED P6-01: Dragon Bore broke adjacent Chest");
        helper.assertTrue(level.getBlockState(obsidianAbs).is(Blocks.OBSIDIAN),
                "EXPLOITED P6-01: Dragon Bore broke Obsidian");

        // Canopy Fell on Oak Log above Chest must spare Chest
        resetCasterState(player, ArtilianItems.DRAGONSCALE_AXE.get());
        DragonscaleAbilities.castCanopyFell(
                level, player, new ItemStack(ArtilianItems.DRAGONSCALE_AXE.get()),
                ArtilianItems.DRAGONSCALE_AXE.get(), logAbs);
        helper.assertTrue(level.getBlockState(chestAbs).is(Blocks.CHEST),
                "EXPLOITED P6-01: Canopy Fell broke adjacent Chest");

        // Terra Rake on re-placed Sand adjacent to Chest must spare Chest
        helper.setBlock(sandRel, Blocks.SAND);
        resetCasterState(player, ArtilianItems.DRAGONSCALE_SHOVEL.get());
        DragonscaleAbilities.castTerraRake(
                level, player, new ItemStack(ArtilianItems.DRAGONSCALE_SHOVEL.get()),
                ArtilianItems.DRAGONSCALE_SHOVEL.get(), sandAbs, Direction.NORTH);
        helper.assertTrue(level.getBlockState(chestAbs).is(Blocks.CHEST),
                "EXPLOITED P6-01: Terra Rake broke adjacent Chest");

        assertNoFireBlocksInArena(helper);
        helper.succeed();
    }
}
