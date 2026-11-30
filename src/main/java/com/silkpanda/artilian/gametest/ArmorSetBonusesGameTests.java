package com.silkpanda.artilian.gametest;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.gear.ArmorSetBonuses;
import com.silkpanda.artilian.gear.ArtilianArmorItem;
import com.silkpanda.artilian.gear.SunsteelAbilities;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.pet.CrystalFoxEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Phase 6 Stage 2: 2-piece and 4-piece Armor Set Bonuses GameTests across all 5 sets. */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class ArmorSetBonusesGameTests {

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
        chester.setPos(abs.x, abs.y, abs.z);
        chester.setOwner(owner);
        level.addFreshEntity(chester);
        return chester;
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void sunsteelWalkingSunPlacesAirOnlyLightAndCleansUp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexSunArmor", new Vec3(7.5, 2.0, 5.5));
        BlockPos feetRel = new BlockPos(7, 2, 5);
        BlockPos headRel = feetRel.above();

        // Place a Chest at headRel so Walking Sun must NOT overwrite a BlockEntity; it falls back to feetRel.
        helper.setBlock(headRel, Blocks.CHEST);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.SUNSTEEL_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.SUNSTEEL_CHESTPLATE.get()));

        helper.assertTrue(ArtilianArmorItem.hasTwoPieceSet(player, "sunsteel"),
                "Sunsteel 2-piece must be detected");
        ArtilianArmorItem.applySetBonus(player);

        helper.assertTrue(level.getBlockState(helper.absolutePos(headRel)).is(Blocks.CHEST),
                "Walking Sun must never overwrite a Chest BlockEntity");
        helper.assertTrue(level.getBlockState(helper.absolutePos(feetRel)).is(Blocks.LIGHT),
                "Walking Sun should place air-only minecraft:light at feet when head is occupied");

        // Unequip to 1 piece and tick -> light must be cleaned up.
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        ArtilianArmorItem.applySetBonus(player);
        helper.assertFalse(level.getBlockState(helper.absolutePos(feetRel)).is(Blocks.LIGHT),
                "Walking Sun light must be removed when unequipped below 2 pieces");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void sunsteelSolarNovaBlastsHostilesSparesKidSafeAndShields(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveSunNova", new Vec3(7.5, 2.0, 6.5));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.SUNSTEEL_HELMET.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.SUNSTEEL_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.SUNSTEEL_LEGGINGS.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.SUNSTEEL_BOOTS.get()));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));
        ChesterEntity chester = spawnOwnedChester(helper, player, new Vec3(8.5, 2.0, 8.0));

        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();
        float chesterHp = chester.getHealth();

        helper.assertTrue(ArmorSetBonuses.triggerSolarNova(level, player),
                "Solar Nova should trigger when wearing 4 Sunsteel pieces");
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION),
                "Solar Nova must grant Absorption II");
        helper.assertTrue(zombie.getHealth() < zombieHp && zombie.hasEffect(MobEffects.GLOWING),
                "Solar Nova must damage and glow hostile Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp, "Solar Nova must spare Villager");
        helper.assertTrue(chester.getHealth() == chesterHp, "Solar Nova must spare Chester");
        helper.assertFalse(ArmorSetBonuses.triggerSolarNova(level, player),
                "Solar Nova must respect its cooldown");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void starlightCometJumpAndMeteorSlamFloatsHostilesSafely(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexStarArmor", new Vec3(7.5, 2.0, 6.5));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.STARLIGHT_HELMET.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.STARLIGHT_BOOTS.get()));

        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.JUMP),
                "Starlight 2-piece must grant Jump Boost II");

        LivingFallEvent fallEvent = new LivingFallEvent(player, 10.0F, 1.0F);
        ArmorSetBonuses.handleFall(fallEvent, level, player);
        helper.assertTrue(fallEvent.getDamageMultiplier() <= 0.501F,
                "Starlight 2-piece must halve fall damage multiplier");

        // Equip 4 pieces and trigger Meteor Slam
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.STARLIGHT_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.STARLIGHT_LEGGINGS.get()));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));
        ChesterEntity chester = spawnOwnedChester(helper, player, new Vec3(8.5, 2.0, 8.0));

        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();
        float chesterHp = chester.getHealth();

        helper.assertTrue(ArmorSetBonuses.triggerMeteorSlam(level, player),
                "Meteor Slam should trigger with 4 Starlight pieces");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING),
                "Meteor Slam must grant Slow Falling");
        helper.assertTrue(zombie.getHealth() < zombieHp && zombie.hasEffect(MobEffects.LEVITATION),
                "Meteor Slam must damage and levitate hostile Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp && !villager.hasEffect(MobEffects.LEVITATION),
                "Meteor Slam must spare Villager");
        helper.assertTrue(chester.getHealth() == chesterHp && !chester.hasEffect(MobEffects.LEVITATION),
                "Meteor Slam must spare Chester");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void prismaticFireproofAndOrbitingCrystalsZapAndBurstSafely(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "StevePrismArmor", new Vec3(7.5, 2.0, 6.5));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.PRISMATIC_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.PRISMATIC_BOOTS.get()));

        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE),
                "Prismatic 2-piece must grant Fire Resistance");

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.PRISMATIC_HELMET.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.PRISMATIC_LEGGINGS.get()));

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));
        ChesterEntity chester = spawnOwnedChester(helper, player, new Vec3(8.5, 2.0, 8.0));

        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();
        float chesterHp = chester.getHealth();

        helper.assertTrue(ArmorSetBonuses.tickPrismaticCrystalZap(level, player),
                "Orbiting Prism Crystals must auto-zap nearby Zombie");
        helper.assertTrue(zombie.getHealth() < zombieHp && zombie.hasEffect(MobEffects.GLOWING),
                "Prism Crystal zap must damage and glow Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp, "Prism Crystal zap must spare Villager");
        helper.assertTrue(chester.getHealth() == chesterHp, "Prism Crystal zap must spare Chester");

        float zombieHpBeforeDome = zombie.getHealth();
        helper.assertTrue(ArmorSetBonuses.triggerPrismFireworkDome(level, player),
                "Prism Firework Dome should trigger on 4-piece");
        helper.assertTrue(zombie.getHealth() < zombieHpBeforeDome,
                "Prism Firework Dome must damage Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp && chester.getHealth() == chesterHp,
                "Prism Firework Dome must spare Villager and Chester");
        helper.assertFalse(level.getBlockState(helper.absolutePos(new BlockPos(7, 2, 8))).is(Blocks.FIRE),
                "Prism Firework Dome must place zero fire blocks");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void dragonscaleWingsGlideAndVortexProtectsWearerAndPets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "SteveDragonArmor", new Vec3(7.5, 4.0, 6.5));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.DRAGONSCALE_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.DRAGONSCALE_BOOTS.get()));
        player.setOnGround(false);
        player.setShiftKeyDown(true);

        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE),
                "Dragonscale 2-piece must grant Fire Resistance");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING),
                "Dragonscale 2-piece mid-air Sneak must grant Slow Falling glide");

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.DRAGONSCALE_HELMET.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.DRAGONSCALE_LEGGINGS.get()));
        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_BOOST),
                "Dragonscale 4-piece must grant Strength");

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 4, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 4, 8));
        ChesterEntity chester = spawnOwnedChester(helper, player, new Vec3(8.5, 4.0, 8.0));

        CrystalFoxEntity pet = new CrystalFoxEntity(ArtilianEntities.CRYSTAL_FOX.get(), level);
        Vec3 petPos = helper.absoluteVec(new Vec3(6.5, 4.0, 6.5));
        pet.setPos(petPos.x, petPos.y, petPos.z);
        pet.setOwner(player);
        level.addFreshEntity(pet);

        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();
        float chesterHp = chester.getHealth();

        helper.assertTrue(ArmorSetBonuses.triggerDragonVortex(level, player),
                "Dragon's Breath Vortex should trigger with 4 Dragonscale pieces");
        helper.assertTrue(zombie.getHealth() < zombieHp && zombie.hasEffect(MobEffects.WEAKNESS),
                "Dragon Vortex must damage and weaken Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp && chester.getHealth() == chesterHp,
                "Dragon Vortex must spare Villager and Chester");
        helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_RESISTANCE)
                        && pet.hasEffect(MobEffects.DAMAGE_RESISTANCE),
                "Dragon Vortex must grant Resistance I to wearer and nearby owned pet");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }

    @GameTest(template = "tnt_arena", timeoutTicks = 40)
    public static void twinStarSupernovaHealsAlliesSparesKidSafeAndDiscountsMana(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = spawnTestPlayer(helper, "AlexTwinArmor", new Vec3(7.5, 2.0, 6.5));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ArtilianItems.TWIN_STAR_HELMET.get()));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ArtilianItems.TWIN_STAR_BOOTS.get()));

        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION) && player.hasEffect(MobEffects.FIRE_RESISTANCE),
                "Twin-Star 2-piece must grant Night Vision and Fire Resistance");

        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArtilianItems.TWIN_STAR_CHESTPLATE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArtilianItems.TWIN_STAR_LEGGINGS.get()));
        ArtilianArmorItem.applySetBonus(player);
        helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_BOOST) && player.hasEffect(MobEffects.REGENERATION),
                "Twin-Star 4-piece must grant Strength and Regeneration");

        // Verify -25% Mana discount: 20 Mana -> 15 Mana consumed (100 -> 85)
        ManaData.get(player).setMana(100);
        helper.assertTrue(SunsteelAbilities.consumeAbilityMana(player, 20),
                "Twin-Star 4-piece Mana spend should succeed");
        helper.assertTrue(ManaData.get(player).getMana() == 85,
                "Twin-Star 4-piece must discount 20 Mana to 15 Mana (-25%)");

        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(7, 2, 8));
        Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(6, 2, 8));
        ChesterEntity chester = spawnOwnedChester(helper, player, new Vec3(8.5, 2.0, 8.0));
        chester.setHealth(10.0F);
        float chesterHpBefore = chester.getHealth();
        float zombieHp = zombie.getHealth();
        float villagerHp = villager.getHealth();

        helper.assertTrue(ArmorSetBonuses.triggerTwinStarSupernova(level, player),
                "Twin-Star Supernova should trigger with 4 Twin-Star pieces");
        helper.assertTrue(zombie.getHealth() < zombieHp && zombie.hasEffect(MobEffects.GLOWING),
                "Twin-Star Supernova must damage and glow Zombie");
        helper.assertTrue(villager.getHealth() == villagerHp,
                "Twin-Star Supernova must spare Villager");
        helper.assertTrue(chester.getHealth() > chesterHpBefore && chester.hasEffect(MobEffects.ABSORPTION),
                "Twin-Star Supernova must heal and shield Chester");

        ArmorSetBonuses.clearPlayerState(player);
        helper.succeed();
    }
}
