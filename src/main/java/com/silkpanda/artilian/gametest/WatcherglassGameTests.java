package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.dimension.EyeRealmDimension;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.ArtilianTiers;
import com.silkpanda.artilian.gear.DragonscaleAbilities;
import com.silkpanda.artilian.gear.Unseen;
import com.silkpanda.artilian.gear.WatcherglassAbilities;
import com.silkpanda.artilian.gear.WatcherglassOreBlock;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.registry.ArtilianBlocks;
import com.silkpanda.artilian.registry.ArtilianEffects;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import com.silkpanda.artilian.worldgen.ArtilianStructures;
import com.silkpanda.artilian.worldgen.ArtilianWorldGen;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.List;

/** One Road Step 4: the Eye Realm's Watcherglass, where it comes from, and what its gear does. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class WatcherglassGameTests {
    private static final List<EquipmentSlot> ARMOR_SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    static ServerPlayer player(GameTestHelper helper, String name, Vec3 at) {
        ServerPlayer player = CustomTntGameTests.spawnSurvivalPlayer(helper, name, at);
        NetworkRegistry.configureMockConnection(player.connection.getConnection());
        return player;
    }

    static void wear(ServerPlayer player, int pieces) {
        List<? extends Item> armor = List.of(ArtilianItems.WATCHERGLASS_HELMET.get(), ArtilianItems.WATCHERGLASS_CHESTPLATE.get(),
                ArtilianItems.WATCHERGLASS_LEGGINGS.get(), ArtilianItems.WATCHERGLASS_BOOTS.get());
        for (int i = 0; i < 4; i++) {
            player.setItemSlot(ARMOR_SLOTS.get(i), i < pieces ? new ItemStack(armor.get(i)) : ItemStack.EMPTY);
        }
    }

    static void look(GameTestHelper helper, ServerPlayer player, BlockPos at) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(helper.absolutePos(at)));
    }

    private static int countDrops(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(helper.absolutePos(new BlockPos(7, 5, 7))).inflate(8), drop -> drop.getItem().is(item))
                .stream().mapToInt(drop -> drop.getItem().getCount()).sum();
    }

    // ---- where it comes from ----

    @GameTest(template = "empty")
    public static void watcherglassIsFoundOnlyInTheEyeRealm(GameTestHelper helper) {
        boolean inEyeRealm = false;
        for (var entry : helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).entrySet()) {
            boolean hasVein = entry.getValue().getGenerationSettings().features().stream().flatMap(step -> step.stream())
                    .anyMatch(feature -> feature.is(ArtilianWorldGen.WATCHERGLASS_VEIN_PLACED));
            if (entry.getKey().equals(EyeRealmDimension.EYE_REALM_BIOME)) {
                inEyeRealm = hasVein;
            } else {
                helper.assertFalse(hasVein, "Watcherglass must not generate in " + entry.getKey().location());
            }
        }
        helper.assertTrue(inEyeRealm, "Watcherglass must generate in the Eye Realm");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void watcherglassOreNeedsADiamondPickaxe(GameTestHelper helper) {
        BlockState ore = ArtilianBlocks.WATCHERGLASS_ORE.get().defaultBlockState();
        helper.assertFalse(new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(ore), "Iron must not harvest Watcherglass Ore");
        ItemStack diamond = new ItemStack(Items.DIAMOND_PICKAXE);
        helper.assertTrue(diamond.isCorrectToolForDrops(ore), "Diamond must harvest Watcherglass Ore");
        for (boolean open : List.of(true, false)) {
            List<ItemStack> drops = Block.getDrops(ore.setValue(WatcherglassOreBlock.OPEN, open), helper.getLevel(),
                    helper.absolutePos(BlockPos.ZERO), null, null, diamond);
            helper.assertTrue(drops.stream().anyMatch(s -> s.is(ArtilianItems.WATCHERGLASS.get())),
                    "Watcherglass Ore must drop Watcherglass with its eyes " + (open ? "open" : "shut"));
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void eyeRealmMobsAndChestsGiveWatcherglass(GameTestHelper helper) {
        ServerPlayer player = ChesterTestSupport.playerInTestArea(helper, "AlexGlassLoot");
        for (EntityType<? extends LivingEntity> type : List.<EntityType<? extends LivingEntity>>of(
                ArtilianEntities.LENS_GUARDIAN.get(), ArtilianEntities.GREAT_ALL_SEER.get(), ArtilianEntities.PEEPER.get())) {
            LivingEntity mob = type.create(helper.getLevel());
            assertGivesGlass(helper, type.getDefaultLootTable(), new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.THIS_ENTITY, mob)
                    .withParameter(LootContextParams.ORIGIN, player.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().playerAttack(player))
                    .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                    .create(LootContextParamSets.ENTITY));
        }
        for (ResourceKey<LootTable> chest : List.of(ArtilianStructures.OCULAR_OBSERVATORY_CHEST, ArtilianStructures.GAZING_SANCTUM_CHEST)) {
            assertGivesGlass(helper, chest, new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, player.position()).create(LootContextParamSets.CHEST));
        }
        helper.succeed();
    }

    private static void assertGivesGlass(GameTestHelper helper, ResourceKey<LootTable> key, LootParams params) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(key);
        boolean gave = false;
        for (int roll = 0; roll < 60 && !gave; roll++) {
            gave = table.getRandomItems(params).stream().anyMatch(s -> s.is(ArtilianItems.WATCHERGLASS.get()));
        }
        helper.assertTrue(gave, key.location() + " must give Watcherglass");
    }

    /** The heart of it: the eyes shut while you look, stay shut while you keep looking, and open when you look away. */
    @GameTest(template = "tnt_arena", timeoutTicks = 300)
    public static void oreEyesShutWhileLookedAtAndOpenBehindYou(GameTestHelper helper) {
        BlockPos ore = new BlockPos(7, 3, 9);
        helper.setBlock(ore, ArtilianBlocks.WATCHERGLASS_ORE.get());
        helper.setBlock(ore.east(), ArtilianBlocks.WATCHERGLASS_ORE.get());
        ServerPlayer player = player(helper, "AlexStares", new Vec3(7.5, 2, 3.5));
        look(helper, player, ore);
        WatcherglassOreBlock.shutWhatIsLookedAt(helper.getLevel(), player);
        helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, false);
        helper.assertBlockProperty(ore.east(), WatcherglassOreBlock.OPEN, false);
        helper.runAfterDelay(120, () -> {
            helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, false);
            look(helper, player, new BlockPos(7, 3, 0));
        });
        helper.runAfterDelay(240, () -> {
            helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, true);
            helper.assertBlockProperty(ore.east(), WatcherglassOreBlock.OPEN, true);
            helper.succeed();
        });
    }

    /** You rarely look dead at them, so a look right beside them counts. Three blocks away does not. */
    @GameTest(template = "tnt_arena")
    public static void oreEyesShutWhenYouLookRightBesideThem(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(4, 2, 9, 10, 5, 9)) {
            helper.setBlock(pos, ArtilianBlocks.GAZE_STONE.get());
        }
        BlockPos ore = new BlockPos(9, 3, 9);
        helper.setBlock(ore, ArtilianBlocks.WATCHERGLASS_ORE.get());
        ServerPlayer player = player(helper, "AlexGlances", new Vec3(7.5, 2, 4.5));
        look(helper, player, new BlockPos(6, 3, 9));
        WatcherglassOreBlock.shutWhatIsLookedAt(helper.getLevel(), player);
        helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, true);
        look(helper, player, new BlockPos(8, 3, 9));
        WatcherglassOreBlock.shutWhatIsLookedAt(helper.getLevel(), player);
        helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, false);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void oreEyesDoNotHideFromTwoPiecesOfTheArmor(GameTestHelper helper) {
        BlockPos ore = new BlockPos(7, 3, 9);
        helper.setBlock(ore, ArtilianBlocks.WATCHERGLASS_ORE.get());
        ServerPlayer player = player(helper, "AlexWatcher", new Vec3(7.5, 2, 3.5));
        look(helper, player, ore);
        wear(player, 2);
        helper.assertTrue(WatcherglassOreBlock.shutWhatIsLookedAt(helper.getLevel(), player) == 0, "Eyes must stay open for a Watcher");
        helper.assertBlockProperty(ore, WatcherglassOreBlock.OPEN, true);
        wear(player, 1);
        helper.assertTrue(WatcherglassOreBlock.shutWhatIsLookedAt(helper.getLevel(), player) == 1, "One piece is not enough");
        helper.succeed();
    }

    // ---- the gear ----

    @GameTest(template = "empty")
    public static void watcherglassGearIsExactlyAsStrongAsDragonscale(GameTestHelper helper) {
        var glass = ArtilianTiers.WATCHERGLASS;
        var scale = ArtilianTiers.DRAGONSCALE;
        helper.assertTrue(glass.getUses() == scale.getUses() && glass.getSpeed() == scale.getSpeed()
                && glass.getAttackDamageBonus() == scale.getAttackDamageBonus()
                && glass.getEnchantmentValue() == scale.getEnchantmentValue(), "Tool numbers must match Dragonscale");
        List<List<Item>> pairs = List.of(
                List.of(ArtilianItems.WATCHERGLASS_SWORD.get(), ArtilianItems.DRAGONSCALE_SWORD.get()),
                List.of(ArtilianItems.WATCHERGLASS_PICKAXE.get(), ArtilianItems.DRAGONSCALE_PICKAXE.get()),
                List.of(ArtilianItems.WATCHERGLASS_AXE.get(), ArtilianItems.DRAGONSCALE_AXE.get()),
                List.of(ArtilianItems.WATCHERGLASS_SHOVEL.get(), ArtilianItems.DRAGONSCALE_SHOVEL.get()),
                List.of(ArtilianItems.WATCHERGLASS_HOE.get(), ArtilianItems.DRAGONSCALE_HOE.get()),
                List.of(ArtilianItems.WATCHERGLASS_HELMET.get(), ArtilianItems.DRAGONSCALE_HELMET.get()),
                List.of(ArtilianItems.WATCHERGLASS_CHESTPLATE.get(), ArtilianItems.DRAGONSCALE_CHESTPLATE.get()),
                List.of(ArtilianItems.WATCHERGLASS_LEGGINGS.get(), ArtilianItems.DRAGONSCALE_LEGGINGS.get()),
                List.of(ArtilianItems.WATCHERGLASS_BOOTS.get(), ArtilianItems.DRAGONSCALE_BOOTS.get()));
        for (List<Item> pair : pairs) {
            ItemStack a = new ItemStack(pair.get(0));
            ItemStack b = new ItemStack(pair.get(1));
            helper.assertTrue(a.has(DataComponents.FIRE_RESISTANT) && a.getMaxDamage() == b.getMaxDamage(),
                    a + " must be fire resistant and last as long as " + b);
            helper.assertTrue(a.getTags().filter(t -> t.location().getNamespace().equals("minecraft")).toList()
                            .containsAll(b.getTags().filter(t -> t.location().getNamespace().equals("minecraft")).toList()),
                    a + " must have the item tags of " + b);
            if (pair.get(0) instanceof ArmorItem armor && pair.get(1) instanceof ArmorItem other) {
                helper.assertTrue(armor.getDefense() == other.getDefense() && armor.getToughness() == other.getToughness(),
                        a + " must protect as well as " + b);
            } else {
                helper.assertTrue(a.getAttributeModifiers().compute(1, EquipmentSlot.MAINHAND)
                        == b.getAttributeModifiers().compute(1, EquipmentSlot.MAINHAND), a + " must hit like " + b);
            }
        }
        helper.assertTrue(new ItemStack(ArtilianItems.WATCHERGLASS_SWORD.get()).is(ItemTags.SWORDS), "Sword tag");
        helper.assertTrue(WatcherglassAbilities.STARE_DAMAGE == DragonscaleAbilities.DRAGONFIRE_BREATH_DAMAGE
                && WatcherglassAbilities.LOOK_AWAY_DAMAGE == DragonscaleAbilities.WINGBEAT_ROAR_DAMAGE
                && WatcherglassAbilities.PLANTED_EYE_DAMAGE == DragonscaleAbilities.PRIMAL_VINES_DAMAGE
                && ArmorSetBonuses.HUNDRED_EYES_DAMAGE == ArmorSetBonuses.DRAGON_VORTEX_DAMAGE, "Skill damage must match Dragonscale");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void watcherglassGearCraftsFromWatcherglass(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack glass = new ItemStack(ArtilianItems.WATCHERGLASS.get());
        CraftingInput sword = CraftingInput.of(1, 3, List.of(glass, glass, new ItemStack(Items.STICK)));
        CraftingInput hood = CraftingInput.of(3, 2, List.of(glass, glass, glass, glass, ItemStack.EMPTY, glass));
        var recipes = level.getRecipeManager();
        helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, sword, level)
                .filter(r -> r.value().assemble(sword, level.registryAccess()).is(ArtilianItems.WATCHERGLASS_SWORD.get())).isPresent(), "Sword recipe");
        helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, hood, level)
                .filter(r -> r.value().assemble(hood, level.registryAccess()).is(ArtilianItems.WATCHERGLASS_HELMET.get())).isPresent(), "Hood recipe");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void swordHitsHarderWhenTheTargetIsNotLooking(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexBackstab", new Vec3(7.5, 2, 4.5));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 7));
        Item sword = ArtilianItems.WATCHERGLASS_SWORD.get();
        var source = helper.getLevel().damageSources().playerAttack(player);
        zombie.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
        zombie.setYHeadRot(zombie.getYRot());
        helper.assertTrue(sword.getAttackDamageBonus(zombie, 10, source) == 0, "No bonus against a foe that sees you coming");
        zombie.setYHeadRot(zombie.getYRot() + 180);
        helper.assertTrue(sword.getAttackDamageBonus(zombie, 10, source) == WatcherglassAbilities.UNWATCHED_HIT_BONUS, "Bonus from behind");
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(8, 2, 7));
        villager.setYHeadRot(zombie.getYHeadRot());
        helper.assertTrue(sword.getAttackDamageBonus(villager, 10, source) == 0, "No bonus against villagers");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void stareHurtsAndHoldsOnlyFoesItCanSee(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexStare", new Vec3(7.5, 2, 3.5));
        Zombie seen = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 7));
        Zombie behind = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 1));
        Zombie walled = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 10));
        for (int x = 8; x <= 10; x++) {
            for (int y = 2; y <= 5; y++) {
                helper.setBlock(new BlockPos(x, y, 8), Blocks.STONE);
            }
        }
        player.lookAt(EntityAnchorArgument.Anchor.EYES, seen.getEyePosition());
        Item sword = ArtilianItems.WATCHERGLASS_SWORD.get();
        helper.assertTrue(WatcherglassAbilities.castStare(helper.getLevel(), player, sword), "Stare should cast");
        helper.assertTrue(seen.getHealth() < seen.getMaxHealth(), "Stare must hurt the foe in view");
        helper.assertTrue(seen.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                && seen.getAttributeValue(Attributes.MOVEMENT_SPEED) <= 0, "Stare must hold the foe still");
        helper.assertTrue(behind.getHealth() == behind.getMaxHealth(), "Stare must miss foes behind you");
        helper.assertTrue(walled.getHealth() == walled.getMaxHealth(), "Stare must not go through walls");
        helper.assertTrue(ManaData.get(player).getMana() == 100 - WatcherglassAbilities.STARE_MANA, "Stare must cost 30 Mana");
        helper.assertFalse(WatcherglassAbilities.castStare(helper.getLevel(), player, sword), "Stare must have a cooldown");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void pickaxeFindsTheNextOreAndPullsOresThroughAWall(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(5, 2, 6, 9, 4, 10)) {
            helper.setBlock(pos, Blocks.STONE);
        }
        BlockPos hidden = new BlockPos(7, 3, 9);
        BlockPos beside = new BlockPos(6, 3, 8);
        helper.setBlock(hidden, Blocks.DIAMOND_ORE);
        helper.setBlock(beside, Blocks.DIAMOND_ORE);
        helper.assertTrue(helper.absolutePos(hidden).equals(
                WatcherglassAbilities.nearestOre(helper.getLevel(), helper.absolutePos(new BlockPos(7, 3, 10)))), "Must point at the closest ore");
        ServerPlayer player = player(helper, "AlexSeesThrough", new Vec3(7.5, 2, 3.5));
        ItemStack pick = new ItemStack(ArtilianItems.WATCHERGLASS_PICKAXE.get());
        helper.assertTrue(WatcherglassAbilities.castLookThrough(helper.getLevel(), player, pick, pick.getItem(),
                helper.absolutePos(new BlockPos(7, 3, 6)), Direction.NORTH), "Look Through should cast");
        helper.assertBlockPresent(Blocks.AIR, hidden);
        helper.assertBlockPresent(Blocks.AIR, beside);
        for (int y = 2; y <= 4; y++) {
            helper.assertBlockPresent(Blocks.STONE, new BlockPos(7, y, 6));
        }
        helper.runAfterDelay(5, () -> {
            int diamonds = countDrops(helper, Items.DIAMOND) + player.getInventory().countItem(Items.DIAMOND);
            helper.assertTrue(diamonds >= 2, "Both ores must come out, got " + diamonds);
            helper.assertTrue(countDrops(helper, Items.COBBLESTONE) == 0, "Nothing but ore may come out");
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena")
    public static void lookThroughCostsNothingWhenNothingIsThere(GameTestHelper helper) {
        BlockPos wall = new BlockPos(7, 3, 6);
        helper.setBlock(wall, Blocks.STONE);
        ServerPlayer player = player(helper, "AlexFindsNothing", new Vec3(7.5, 2, 3.5));
        ItemStack pick = new ItemStack(ArtilianItems.WATCHERGLASS_PICKAXE.get());
        helper.assertFalse(WatcherglassAbilities.castLookThrough(helper.getLevel(), player, pick, pick.getItem(),
                helper.absolutePos(wall), Direction.NORTH), "Nothing to pull out");
        helper.assertTrue(ManaData.get(player).getMana() == 100, "An empty wall must not cost Mana");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void lookAwayMakesFoesForgetYouAndHidesFriends(GameTestHelper helper) {
        ServerPlayer alex = player(helper, "AlexLooksAway", new Vec3(7.5, 2, 7.5));
        ServerPlayer steve = player(helper, "SteveIsNear", new Vec3(9.5, 2, 7.5));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 10));
        zombie.setTarget(alex);
        boolean cast = WatcherglassAbilities.castLookAway(helper.getLevel(), alex, ArtilianItems.WATCHERGLASS_AXE.get());
        boolean friendHidden = steve.hasEffect(ArtilianEffects.UNSEEN);
        boolean friendUnhurt = steve.getHealth() == steve.getMaxHealth();
        helper.assertTrue(cast, "Look Away should cast");
        helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "Look Away must hurt foes");
        helper.assertTrue(alex.hasEffect(ArtilianEffects.UNSEEN), "The caster must be Unseen");
        helper.assertTrue(friendHidden && friendUnhurt, "A friend standing close must be Unseen and unhurt");
        helper.assertTrue(zombie.getTarget() == null, "The zombie must forget Alex");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void longLookFellsAFarTree(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexLongLook", new Vec3(7.5, 2, 2.5));
        for (int y = 2; y <= 5; y++) {
            helper.setBlock(new BlockPos(7, y, 12), Blocks.OAK_LOG);
        }
        helper.setBlock(new BlockPos(7, 6, 12), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false));
        look(helper, player, new BlockPos(7, 3, 12));
        ItemStack axe = new ItemStack(ArtilianItems.WATCHERGLASS_AXE.get());
        helper.assertTrue(WatcherglassAbilities.castLongLook(helper.getLevel(), player, axe, axe.getItem()), "Long Look should cast");
        for (int y = 2; y <= 5; y++) {
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(7, y, 12));
        }
        helper.runAfterDelay(5, () -> {
            int logs = countDrops(helper, Items.OAK_LOG) + player.getInventory().countItem(Items.OAK_LOG);
            helper.assertTrue(logs == 4, "All four logs must drop, got " + logs);
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena")
    public static void plantedEyeReachesFarFoesAndWatchedPotGrowsCrops(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexPlantsEyes", new Vec3(7.5, 2, 2.5));
        Zombie far = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 11));
        Zombie near = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 4));
        look(helper, player, new BlockPos(7, -1, 11)); // the floor of the arena
        Item hoe = ArtilianItems.WATCHERGLASS_HOE.get();
        helper.assertTrue(WatcherglassAbilities.castPlantedEye(helper.getLevel(), player, hoe), "Planted Eye should cast");
        Vec3 spot = player.pick(WatcherglassAbilities.PLANTED_EYE_REACH, 1.0F, false).getLocation();
        helper.assertTrue(far.getHealth() < far.getMaxHealth() && far.hasEffect(MobEffects.GLOWING), "Must hurt and mark foes at the spot "
                + helper.relativeVec(spot) + ", foe at " + helper.relativeVec(far.position()) + " health " + far.getHealth());
        helper.assertTrue(near.getHealth() == near.getMaxHealth(), "Must not touch foes away from the spot");
        BlockPos crop = new BlockPos(3, 2, 3);
        helper.setBlock(crop.below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
        helper.setBlock(crop, Blocks.WHEAT);
        player.getCooldowns().removeCooldown(hoe);
        helper.assertTrue(WatcherglassAbilities.castWatchedPot(helper.getLevel(), player, hoe, helper.absolutePos(crop)), "Watched Pot should cast");
        helper.assertTrue(helper.getBlockState(crop).getValue(CropBlock.AGE) > 0, "Crops must grow");
        helper.succeed();
    }

    // ---- being Unseen, and the armor ----

    @GameTest(template = "tnt_arena")
    public static void monstersCannotTargetTheUnseenButBossesCan(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexUnseen", new Vec3(7.5, 2, 7.5));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 10));
        Mob boss = ArtilianEntities.GREAT_ALL_SEER.get().create(helper.getLevel());
        zombie.setTarget(player);
        helper.assertTrue(zombie.getTarget() == player, "A zombie sees a player who is not hiding");
        Unseen.hide(helper.getLevel(), player, 100);
        helper.assertTrue(zombie.getTarget() == null, "Hiding must make the zombie give up");
        zombie.setTarget(player);
        helper.assertTrue(zombie.getTarget() == null, "The zombie must not find an Unseen player again");
        boss.setTarget(player);
        helper.assertTrue(boss.getTarget() == player, "A boss must always see you, or its fight could be reset");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void attackingFromHidingHitsHarderAndGivesYouAway(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexAmbush", new Vec3(7.5, 2, 7.5));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 9));
        double before = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Unseen.hide(helper.getLevel(), player, 100);
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == before + 6, "Unseen must add 6 attack damage");
        zombie.hurt(helper.getLevel().damageSources().playerAttack(player), 1);
        helper.assertFalse(player.hasEffect(ArtilianEffects.UNSEEN), "Attacking must give you away");
        helper.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == before, "The bonus must end with it");
        helper.succeed();
    }

    @GameTest(template = "tnt_arena")
    public static void twoPiecesShowWhateverIsHuntingYou(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexBackEyes", new Vec3(7.5, 2, 7.5));
        wear(player, 2);
        Zombie hunter = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 11));
        Zombie idle = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 7));
        idle.setNoAi(true);
        hunter.setTarget(player);
        helper.onEachTick(() -> ArmorSetBonuses.tickPlayerArmor(player));
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Two pieces must give Night Vision");
            helper.assertTrue(hunter.hasEffect(MobEffects.GLOWING), "The zombie hunting you must glow");
            helper.assertFalse(idle.hasEffect(MobEffects.GLOWING), "A zombie minding its own business must not");
            helper.succeed();
        });
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 100)
    public static void fullSetHidesWhileSneakingButNotRightAway(GameTestHelper helper) {
        ServerPlayer player = player(helper, "AlexSneaks", new Vec3(7.5, 2, 7.5));
        wear(player, 4);
        player.setShiftKeyDown(true);
        helper.onEachTick(() -> ArmorSetBonuses.tickPlayerArmor(player));
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(player.hasEffect(MobEffects.MOVEMENT_SPEED), "Full set must give Speed");
            helper.assertFalse(player.hasEffect(ArtilianEffects.UNSEEN), "Hiding must take a moment");
        });
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(player.hasEffect(ArtilianEffects.UNSEEN), "Sneaking for 1.5 seconds must hide you");
            ArmorSetBonuses.clearPlayerState(player);
            helper.succeed();
        });
    }
}
