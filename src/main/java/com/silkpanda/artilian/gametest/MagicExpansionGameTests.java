package com.silkpanda.artilian.gametest;

import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.mana.ManaSyncPayload;
import com.silkpanda.artilian.mana.WandSpell;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.CanopyDragonlingEntity;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;
import java.util.UUID;

/** Phase 9 Stage 2: Mana Crystal upgrades, 4 new staves, and P9-02 kid-safe spell targeting tests. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class MagicExpansionGameTests {

    private static ServerPlayer spawnTestPlayer(GameTestHelper helper, String name, Vec3 relPos) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, relPos);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    private static void buildStoneFloor(GameTestHelper helper) {
        for (int x = 2; x <= 12; x++) {
            for (int z = 2; z <= 12; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    @GameTest(template = "empty")
    public static void manaCrystalUpgradesMaxManaUpToCapPersistsAndRejectsSpectator(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer alex = spawnTestPlayer(helper, "AlexCrystal", new Vec3(1.5, 1.0, 1.5));
        ManaData data = ManaData.get(alex);
        helper.assertTrue(data.getMaxMana() == 100 && data.getCrystalUpgrades() == 0,
                "Player must start at 100 max Mana and 0 upgrades");

        ItemStack crystals = new ItemStack(ArtilianItems.MANA_CRYSTAL.get(), 6);
        alex.setItemInHand(InteractionHand.MAIN_HAND, crystals);

        for (int i = 1; i <= ManaData.MAX_CRYSTAL_UPGRADES; i++) {
            if (alex.connection.getConnection().channel() instanceof EmbeddedChannel embedded) {
                embedded.outboundMessages().clear();
            }
            InteractionResultHolder<ItemStack> result = crystals.use(level, alex, InteractionHand.MAIN_HAND);
            helper.assertTrue(result.getResult().consumesAction(),
                    "Mana Crystal #" + i + " should succeed");
            int expectedMax = ManaData.DEFAULT_MAX_MANA + (i * ManaData.MANA_CRYSTAL_BONUS);
            helper.assertTrue(data.getMaxMana() == expectedMax && data.getMana() == expectedMax,
                    "Expected max/current Mana " + expectedMax + ", got " + data.getMana() + "/" + data.getMaxMana());
            helper.assertTrue(data.getCrystalUpgrades() == i,
                    "Expected crystalUpgrades=" + i + ", got " + data.getCrystalUpgrades());
            helper.assertTrue(crystals.getCount() == 6 - i,
                    "Expected stack count " + (6 - i) + ", got " + crystals.getCount());

            boolean sawSync = false;
            if (alex.connection.getConnection().channel() instanceof EmbeddedChannel embedded) {
                for (Object msg : embedded.outboundMessages()) {
                    if (msg instanceof ClientboundCustomPayloadPacket packet
                            && packet.payload() instanceof ManaSyncPayload payload
                            && payload.maxMana() == expectedMax
                            && payload.mana() == expectedMax) {
                        sawSync = true;
                        break;
                    }
                }
            }
            helper.assertTrue(sawSync, "Expected ManaSyncPayload(" + expectedMax + ", " + expectedMax + ")");
        }

        // 6th crystal must be rejected without consuming item.
        InteractionResultHolder<ItemStack> overCap = crystals.use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertFalse(overCap.getResult().consumesAction(),
                "6th Mana Crystal must fail at 200 max Mana cap");
        helper.assertTrue(crystals.getCount() == 1 && data.getMaxMana() == ManaData.HARD_MAX_MANA,
                "Rejected 6th crystal must not consume item or exceed 200 max Mana");

        // Scaled regen at 5 crystals should be 7.
        helper.assertTrue(data.getRegenAmount() == 7,
                "Expected scaled regen amount 7 at 5 crystals, got " + data.getRegenAmount());

        // NBT round-trip and death copy preservation.
        CompoundTag saved = data.serializeNBT(level.registryAccess());
        ManaData restored = new ManaData();
        restored.deserializeNBT(level.registryAccess(), saved);
        helper.assertTrue(restored.getMaxMana() == 200 && restored.getCrystalUpgrades() == 5,
                "ManaData NBT round-trip must preserve maxMana=200 and crystalUpgrades=5");

        ServerPlayer respawned = new FakePlayer(level, alex.getGameProfile());
        respawned.restoreFrom(alex, false);
        helper.assertTrue(ManaData.get(respawned).getMaxMana() == 200
                        && ManaData.get(respawned).getCrystalUpgrades() == 5,
                "Death copy must preserve upgraded maxMana and crystalUpgrades");

        // Spectator rejection.
        ServerPlayer spectator = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "SpecCrystal")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        ItemStack specCrystal = new ItemStack(ArtilianItems.MANA_CRYSTAL.get(), 1);
        spectator.setItemInHand(InteractionHand.MAIN_HAND, specCrystal);
        InteractionResultHolder<ItemStack> specResult = specCrystal.use(level, spectator, InteractionHand.MAIN_HAND);
        helper.assertFalse(specResult.getResult().consumesAction(),
                "Spectator must not be able to use Mana Crystal");
        helper.assertTrue(specCrystal.getCount() == 1 && ManaData.get(spectator).getMaxMana() == 100,
                "Spectator rejection must not consume crystal or change max Mana");

        CustomTntGameTests.removeTestPlayer(level, alex);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void newMagicRecipesAndSpellMetadataExist(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (String path : List.of(
                "mana_crystal",
                "frost_blossom_staff",
                "bubble_bounce_wand",
                "starfall_lantern_staff",
                "starlight_vortex_staff")) {
            helper.assertTrue(recipes.byKey(ArtilianMod.id(path)).isPresent(),
                    "Missing Phase 9 Stage 2 recipe: " + path);
        }

        for (WandSpell spell : List.of(
                WandSpell.FROST_BLOSSOM,
                WandSpell.BUBBLE_BOUNCE,
                WandSpell.STARFALL_LANTERN,
                WandSpell.STARLIGHT_VORTEX)) {
            helper.assertTrue(spell.manaCost() > 0 && spell.cooldownTicks() > 0,
                    "Spell must have positive mana cost and cooldown: " + spell);
        }
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void frostBlossomAndBubbleBounceSpellsWorkAndProtectAllies(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        buildStoneFloor(helper);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexFrost", new Vec3(6.5, 2.0, 7.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveAlly", new Vec3(8.5, 2.0, 7.5));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(9.5, 2.0, 7.5));
        zombie.setHealth(20.0F);

        ItemStack frostStaff = new ItemStack(ArtilianItems.FROST_BLOSSOM_STAFF.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, frostStaff);
        InteractionResultHolder<ItemStack> frostRes = frostStaff.use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(frostRes.getResult().consumesAction(), "Frost Blossom Staff cast must succeed");
        helper.assertTrue(ManaData.get(alex).getMana() == 75,
                "Expected 75 Mana after Frost Blossom (25 cost), got " + ManaData.get(alex).getMana());
        helper.assertTrue(zombie.getHealth() <= 14.0F,
                "Frost Blossom must deal 6 magic damage, hp=" + zombie.getHealth());
        helper.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && zombie.hasEffect(MobEffects.WEAKNESS)
                        && zombie.getTicksFrozen() > 0,
                "Frost Blossom must apply Slowness, Weakness, and freeze ticks");
        helper.assertTrue(steve.getHealth() == steve.getMaxHealth()
                        && !steve.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && steve.getTicksFrozen() == 0,
                "Frost Blossom must spare ally players");

        // Bubble Bounce Wand
        ManaData.get(alex).setMana(100);
        zombie.invulnerableTime = 0;
        alex.lookAt(EntityAnchorArgument.Anchor.EYES, zombie.getEyePosition());
        ItemStack bubbleWand = new ItemStack(ArtilianItems.BUBBLE_BOUNCE_WAND.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, bubbleWand);
        InteractionResultHolder<ItemStack> bubbleRes = bubbleWand.use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(bubbleRes.getResult().consumesAction(), "Bubble Bounce Wand cast must succeed");
        helper.assertTrue(zombie.getHealth() <= 10.0F,
                "Bubble Bounce must deal 4 magic damage, hp=" + zombie.getHealth());
        helper.assertTrue(zombie.hasEffect(MobEffects.LEVITATION) && zombie.hasEffect(MobEffects.GLOWING),
                "Bubble Bounce must apply Levitation and Glowing to foes");
        helper.assertTrue(zombie.getDeltaMovement().y > 0.5,
                "Bubble Bounce must launch foe upward, dy=" + zombie.getDeltaMovement().y);
        helper.assertTrue(steve.hasEffect(MobEffects.JUMP) && steve.hasEffect(MobEffects.SLOW_FALLING),
                "Bubble Bounce must grant Jump Boost and Slow Falling to nearby allies");

        zombie.discard();
        CustomTntGameTests.removeTestPlayer(level, alex);
        CustomTntGameTests.removeTestPlayer(level, steve);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void starfallLanternAndStarlightVortexSpellsWorkAndGrantNightVision(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        buildStoneFloor(helper);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexStar", new Vec3(6.5, 2.0, 7.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveNight", new Vec3(8.5, 2.0, 7.5));

        Zombie z1 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(8.5, 2.0, 5.5));
        Zombie z2 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(9.5, 2.0, 7.5));
        Zombie z3 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(8.5, 2.0, 9.5));
        Zombie z4 = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(11.5, 2.0, 11.5));
        for (Zombie z : List.of(z1, z2, z3, z4)) {
            z.setHealth(20.0F);
        }

        ItemStack lanternStaff = new ItemStack(ArtilianItems.STARFALL_LANTERN_STAFF.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, lanternStaff);
        InteractionResultHolder<ItemStack> lanternRes = lanternStaff.use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(lanternRes.getResult().consumesAction(), "Starfall Lantern Staff cast must succeed");

        int hitCount = 0;
        for (Zombie z : List.of(z1, z2, z3, z4)) {
            if (z.getHealth() <= 12.0F && z.hasEffect(MobEffects.GLOWING)) {
                hitCount++;
            }
        }
        helper.assertTrue(hitCount == 3,
                "Starfall Lantern Staff must strike up to 3 foes for 8 magic damage, hitCount=" + hitCount);
        helper.assertTrue(alex.hasEffect(MobEffects.NIGHT_VISION) && steve.hasEffect(MobEffects.NIGHT_VISION),
                "Starfall Lantern Staff must grant Night Vision to nearby players");

        // Starlight Vortex Staff: aim at z4 and check z3 (within 6.5 blocks of z4) gets pulled toward z4
        ManaData.get(alex).setMana(100);
        z3.invulnerableTime = 0;
        z4.invulnerableTime = 0;
        z3.setDeltaMovement(Vec3.ZERO);
        z3.setHealth(20.0F);
        alex.lookAt(EntityAnchorArgument.Anchor.EYES, z4.getEyePosition());
        ItemStack vortexStaff = new ItemStack(ArtilianItems.STARLIGHT_VORTEX_STAFF.get());
        alex.setItemInHand(InteractionHand.MAIN_HAND, vortexStaff);
        InteractionResultHolder<ItemStack> vortexRes = vortexStaff.use(level, alex, InteractionHand.MAIN_HAND);
        helper.assertTrue(vortexRes.getResult().consumesAction(), "Starlight Vortex Staff cast must succeed");

        helper.assertTrue(z4.getHealth() <= 13.0F && z4.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "Starlight Vortex must damage and slow foes at vortex center");
        helper.assertTrue(z3.getHealth() <= 13.0F && z3.hasEffect(MobEffects.GLOWING),
                "Starlight Vortex must damage and glow foes within 6.5 blocks");
        Vec3 toCenter = z4.position().subtract(z3.position());
        double inwardDot = z3.getDeltaMovement().x * toCenter.x + z3.getDeltaMovement().z * toCenter.z;
        helper.assertTrue(inwardDot > 0.0,
                "Starlight Vortex must pull nearby foes toward vortex center, dot=" + inwardDot);

        z1.discard();
        z2.discard();
        z3.discard();
        z4.discard();
        CustomTntGameTests.removeTestPlayer(level, alex);
        CustomTntGameTests.removeTestPlayer(level, steve);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void p9_02_allNewStavesStrictlyRespectKidSafeTargetsAndZeroBlockGriefing(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        buildStoneFloor(helper);

        BlockPos glassPos = new BlockPos(8, 2, 7);
        BlockPos chestPos = new BlockPos(7, 2, 8);
        helper.setBlock(glassPos, Blocks.GLASS);
        helper.setBlock(chestPos, Blocks.CHEST);

        ServerPlayer alex = spawnTestPlayer(helper, "AlexSafe", new Vec3(5.5, 2.0, 7.5));
        ServerPlayer steve = spawnTestPlayer(helper, "SteveSafe", new Vec3(7.5, 2.0, 6.5));

        ChesterEntity chester = new ChesterEntity(ArtilianEntities.CHESTER.get(), level);
        Vec3 chesterAbs = helper.absoluteVec(new Vec3(7.5, 2.0, 8.5));
        chester.moveTo(chesterAbs.x, chesterAbs.y, chesterAbs.z, 0.0F, 0.0F);
        chester.setOwner(alex);
        level.addFreshEntity(chester);

        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new Vec3(6.5, 2.0, 6.5));
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new Vec3(6.5, 2.0, 8.5));

        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new Vec3(8.5, 2.0, 6.5));
        wolf.tame(alex);

        CrystalFoxEntity fox = ArtilianEntities.CRYSTAL_FOX.get().create(level);
        Vec3 foxAbs = helper.absoluteVec(new Vec3(8.5, 2.0, 8.5));
        fox.moveTo(foxAbs.x, foxAbs.y, foxAbs.z, 0.0F, 0.0F);
        fox.setOwner(alex);
        fox.setPetId(UUID.randomUUID());
        level.addFreshEntity(fox);

        CanopyDragonlingEntity dragonling = ArtilianEntities.CANOPY_DRAGONLING.get().create(level);
        Vec3 dragAbs = helper.absoluteVec(new Vec3(7.5, 2.0, 5.5));
        dragonling.moveTo(dragAbs.x, dragAbs.y, dragAbs.z, 0.0F, 0.0F);
        dragonling.addAffinity(ArtilianPetEntity.MAX_AFFINITY);
        level.addFreshEntity(dragonling);

        Sheep babySheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new Vec3(6.5, 2.0, 9.5));
        babySheep.setBaby(true);

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(9.5, 2.0, 7.5));
        zombie.setHealth(40.0F);

        float steveStartHp = steve.getHealth();
        float chesterStartHp = chester.getHealth();
        float villagerStartHp = villager.getHealth();
        float golemStartHp = golem.getHealth();
        float wolfStartHp = wolf.getHealth();
        float foxStartHp = fox.getHealth();
        float dragStartHp = dragonling.getHealth();
        float sheepStartHp = babySheep.getHealth();

        alex.lookAt(EntityAnchorArgument.Anchor.EYES, zombie.getEyePosition());
        List<Item> staves = List.of(
                ArtilianItems.FROST_BLOSSOM_STAFF.get(),
                ArtilianItems.BUBBLE_BOUNCE_WAND.get(),
                ArtilianItems.STARFALL_LANTERN_STAFF.get(),
                ArtilianItems.STARLIGHT_VORTEX_STAFF.get());

        for (Item staffItem : staves) {
            ManaData.get(alex).setMana(100);
            alex.getCooldowns().removeCooldown(staffItem);
            ItemStack stack = new ItemStack(staffItem);
            alex.setItemInHand(InteractionHand.MAIN_HAND, stack);
            InteractionResultHolder<ItemStack> res = stack.use(level, alex, InteractionHand.MAIN_HAND);
            helper.assertTrue(res.getResult().consumesAction(),
                    "Staff cast should succeed in P9-02 probe: " + staffItem);
        }

        helper.assertTrue(zombie.getHealth() < 40.0F,
                "Hostile zombie must take damage from offensive staves, hp=" + zombie.getHealth());

        helper.assertTrue(steve.getHealth() == steveStartHp
                        && !steve.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !steve.hasEffect(MobEffects.WEAKNESS)
                        && !steve.hasEffect(MobEffects.LEVITATION)
                        && steve.getTicksFrozen() == 0,
                "EXPLOITED P9-02: Ally player was harmed or debuffed");
        helper.assertTrue(chester.isAlive() && chester.getHealth() == chesterStartHp
                        && !chester.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !chester.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Chester was harmed or debuffed");
        helper.assertTrue(villager.isAlive() && villager.getHealth() == villagerStartHp
                        && !villager.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !villager.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Villager was harmed or debuffed");
        helper.assertTrue(golem.isAlive() && golem.getHealth() == golemStartHp
                        && !golem.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !golem.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Iron Golem was harmed or debuffed");
        helper.assertTrue(wolf.isAlive() && wolf.getHealth() == wolfStartHp
                        && !wolf.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !wolf.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Tamed Wolf was harmed or debuffed");
        helper.assertTrue(fox.isAlive() && fox.getHealth() == foxStartHp
                        && !fox.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !fox.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Tamed Crystal Fox was harmed or debuffed");
        helper.assertTrue(dragonling.isAlive() && dragonling.getHealth() == dragStartHp
                        && !dragonling.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !dragonling.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Befriended uncaptured Dragonling was harmed or debuffed");
        helper.assertTrue(babySheep.isAlive() && babySheep.getHealth() == sheepStartHp
                        && !babySheep.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                        && !babySheep.hasEffect(MobEffects.LEVITATION),
                "EXPLOITED P9-02: Baby Sheep was harmed or debuffed");

        helper.assertBlockPresent(Blocks.GLASS, glassPos);
        helper.assertBlockPresent(Blocks.CHEST, chestPos);

        chester.discard();
        villager.discard();
        golem.discard();
        wolf.discard();
        fox.discard();
        dragonling.discard();
        babySheep.discard();
        zombie.discard();
        CustomTntGameTests.removeTestPlayer(level, alex);
        CustomTntGameTests.removeTestPlayer(level, steve);
        helper.succeed();
    }
}
