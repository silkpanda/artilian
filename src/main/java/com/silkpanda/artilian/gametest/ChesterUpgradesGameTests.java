package com.silkpanda.artilian.gametest;

import com.mojang.authlib.GameProfile;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.chester.ChesterData;
import com.silkpanda.artilian.chester.ChesterEntity;
import com.silkpanda.artilian.chester.ChesterHat;
import com.silkpanda.artilian.chester.ChesterService;
import com.silkpanda.artilian.chester.ChesterTheme;
import com.silkpanda.artilian.chester.ChesterUpgrades;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Phase 9 Stage 1 (1.3.1): Chester pouch expansion (27 -> 54), pickup magnet, hats, themes,
 * and P9-01 owner-only security gate.
 */
@GameTestHolder(ArtilianMod.MODID)
@PrefixGameTestTemplate(false)
public class ChesterUpgradesGameTests {

    @GameTest(template = "empty")
    public static void pouchUpgradeExpandsTo54SlotsPreservingItemsAcrossSaveLoadAndDeath(GameTestHelper helper) {
        ServerPlayer alex = ChesterTestSupport.playerInTestArea(helper, "AlexPouch");
        ChesterEntity chester = ChesterService.summon(alex);
        ChesterData data = ChesterData.get(alex);

        data.getInventory().setStackInSlot(0, new ItemStack(Items.DIAMOND, 4));
        data.getInventory().setStackInSlot(26, new ItemStack(Items.APPLE, 3));

        ItemStack upgrade = new ItemStack(ArtilianItems.CHESTER_POUCH_UPGRADE.get(), 2);
        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(chester, alex, upgrade),
                "Owner should be able to apply Pouch Upgrade");
        helper.assertTrue(upgrade.getCount() == 1, "Pouch Upgrade should consume 1 item");
        helper.assertTrue(data.isPouchUpgraded(), "ChesterData should mark pouch as upgraded");
        helper.assertTrue(data.getInventory().getSlots() == ChesterData.EXPANDED_SLOTS,
                "Upgraded Chester should have 54 slots");
        helper.assertTrue(data.getInventory().getStackInSlot(0).is(Items.DIAMOND)
                && data.getInventory().getStackInSlot(0).getCount() == 4,
                "Existing slot 0 items must survive pouch expansion");
        helper.assertTrue(data.getInventory().getStackInSlot(26).is(Items.APPLE)
                && data.getInventory().getStackInSlot(26).getCount() == 3,
                "Existing slot 26 items must survive pouch expansion");

        data.getInventory().setStackInSlot(53, new ItemStack(Items.EMERALD, 7));
        AbstractContainerMenu menu = chester.createMenu(1, alex.getInventory(), alex);
        helper.assertTrue(menu != null && menu.slots.size() == 54 + 36,
                "Upgraded Chester menu should expose 6 rows (54 chest + 36 player slots)");

        helper.assertFalse(ChesterUpgrades.tryApplyUpgradeOrCosmetic(chester, alex, upgrade),
                "Second Pouch Upgrade must be rejected without consuming");
        helper.assertTrue(upgrade.getCount() == 1, "Rejected second upgrade must not consume item");

        CompoundTag saved = data.serializeNBT(helper.getLevel().registryAccess());
        ChesterData loaded = new ChesterData();
        loaded.deserializeNBT(helper.getLevel().registryAccess(), saved);
        helper.assertTrue(loaded.isPouchUpgraded() && loaded.getInventory().getSlots() == ChesterData.EXPANDED_SLOTS,
                "54-slot upgrade must survive save/load");
        helper.assertTrue(loaded.getInventory().getStackInSlot(53).is(Items.EMERALD)
                && loaded.getInventory().getStackInSlot(53).getCount() == 7,
                "Slot 53 item must survive save/load");

        ServerPlayer respawned = new FakePlayer(helper.getLevel(), alex.getGameProfile());
        respawned.restoreFrom(alex, false);
        ChesterData afterDeath = ChesterData.get(respawned);
        helper.assertTrue(afterDeath.isPouchUpgraded() && afterDeath.getInventory().getSlots() == ChesterData.EXPANDED_SLOTS,
                "54-slot upgrade must survive death copy");
        helper.assertTrue(afterDeath.getInventory().getStackInSlot(53).is(Items.EMERALD),
                "Slot 53 item must survive death copy");

        ChesterTestSupport.removeChestersOf(helper, alex);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void magnetUpgradeVacuumsNearbyItemsWhenAwakeAndPausesWhenAsleepOrToggledOff(GameTestHelper helper) {
        ServerPlayer alex = ChesterTestSupport.playerInTestArea(helper, "AlexMagnet");
        ChesterEntity chester = ChesterService.summon(alex);
        ChesterData data = ChesterData.get(alex);

        ItemStack charm = new ItemStack(ArtilianItems.CHESTER_MAGNET_CHARM.get(), 1);
        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(chester, alex, charm),
                "Owner should install Magnet Charm");
        helper.assertTrue(charm.isEmpty(), "Installing Magnet Charm should consume 1 item");
        helper.assertTrue(data.isMagnetInstalled() && data.isMagnetEnabled() && chester.isMagnetActive(),
                "Magnet should be installed and active");

        ItemEntity nearbyDrop = new ItemEntity(helper.getLevel(),
                chester.getX() + 1.0, chester.getY(), chester.getZ(), new ItemStack(Items.GOLD_INGOT, 3));
        nearbyDrop.setNoPickUpDelay();
        helper.getLevel().addFreshEntity(nearbyDrop);

        int picked = ChesterUpgrades.tickPickupMagnet(chester, alex, data);
        helper.assertTrue(picked == 1 && !nearbyDrop.isAlive(),
                "Awake Chester with active magnet should vacuum nearby free item");
        helper.assertTrue(data.getInventory().getStackInSlot(0).is(Items.GOLD_INGOT)
                && data.getInventory().getStackInSlot(0).getCount() == 3,
                "Vacuumed item should enter owner's Chester storage");

        // Asleep Chester must pause magnet
        chester.toggleSitAndSleep(alex);
        ItemEntity sleepDrop = new ItemEntity(helper.getLevel(),
                chester.getX() + 1.0, chester.getY(), chester.getZ(), new ItemStack(Items.IRON_INGOT, 2));
        sleepDrop.setNoPickUpDelay();
        helper.getLevel().addFreshEntity(sleepDrop);
        helper.assertTrue(ChesterUpgrades.tickPickupMagnet(chester, alex, data) == 0 && sleepDrop.isAlive(),
                "Sleeping Chester must not vacuum items");
        sleepDrop.discard();

        // Wake up and toggle magnet OFF via whistle
        chester.toggleSitAndSleep(alex);
        helper.assertTrue(ChesterUpgrades.tryToggleMagnet(chester, alex) && !data.isMagnetEnabled(),
                "Owner should toggle magnet OFF");
        ItemEntity offDrop = new ItemEntity(helper.getLevel(),
                chester.getX() + 1.0, chester.getY(), chester.getZ(), new ItemStack(Items.COAL, 2));
        offDrop.setNoPickUpDelay();
        helper.getLevel().addFreshEntity(offDrop);
        helper.assertTrue(ChesterUpgrades.tickPickupMagnet(chester, alex, data) == 0 && offDrop.isAlive(),
                "Chester with magnet toggled OFF must not vacuum items");
        offDrop.discard();

        ChesterTestSupport.removeChestersOf(helper, alex);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cosmeticHatsAndThemesEquipTogglePersistAcrossResummonAndRespectSleepDisguise(GameTestHelper helper) {
        ServerPlayer alex = ChesterTestSupport.playerInTestArea(helper, "AlexStyle");
        ChesterEntity chester = ChesterService.summon(alex);

        ItemStack crown = new ItemStack(ArtilianItems.CHESTER_CROWN.get());
        ItemStack starlightPaint = new ItemStack(ArtilianItems.CHESTER_STARLIGHT_PAINT.get());

        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(chester, alex, crown),
                "Owner should equip Royal Crown");
        helper.assertTrue(crown.getCount() == 1, "Cosmetic hat is reusable and not consumed");
        helper.assertTrue(chester.getHat() == ChesterHat.CROWN, "Chester should wear CROWN");

        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(chester, alex, starlightPaint),
                "Owner should apply Starlight Paint");
        helper.assertTrue(starlightPaint.getCount() == 1, "Cosmetic paint is reusable and not consumed");
        helper.assertTrue(chester.getTheme() == ChesterTheme.STARLIGHT, "Chester should use STARLIGHT theme");

        // Re-summoning Chester via whistle must carry over hat & theme
        ChesterEntity resummoned = ChesterService.summon(alex);
        helper.assertTrue(resummoned.getHat() == ChesterHat.CROWN, "Hat must persist across resummon");
        helper.assertTrue(resummoned.getTheme() == ChesterTheme.STARLIGHT, "Theme must persist across resummon");

        // Toggling same hat again removes it
        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(resummoned, alex, crown),
                "Re-using same hat should remove it");
        helper.assertTrue(resummoned.getHat() == ChesterHat.NONE, "Hat should reset to NONE");

        // Sleeping disguise flag stays intact
        resummoned.toggleSitAndSleep(alex);
        helper.assertTrue(resummoned.isAsleep(), "Styled Chester must still enter sleeping disguise");

        ChesterTestSupport.removeChestersOf(helper, alex);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void p9_01_nonOwnerCannotApplyUpgradesToggleMagnetChangeCosmeticsOrHijackMagnet(GameTestHelper helper) {
        ServerPlayer alex = ChesterTestSupport.playerInTestArea(helper, "AlexOwnerP9");
        ServerPlayer steve = ChesterTestSupport.playerInTestArea(helper, "SteveOtherP9");
        ChesterEntity alexChester = ChesterService.summon(alex);
        ChesterData alexData = ChesterData.get(alex);

        ItemStack pouch = new ItemStack(ArtilianItems.CHESTER_POUCH_UPGRADE.get());
        ItemStack charm = new ItemStack(ArtilianItems.CHESTER_MAGNET_CHARM.get());
        ItemStack wizardHat = new ItemStack(ArtilianItems.CHESTER_WIZARD_HAT.get());
        ItemStack dragonPaint = new ItemStack(ArtilianItems.CHESTER_DRAGONSCALE_PAINT.get());

        helper.assertFalse(ChesterUpgrades.tryApplyUpgradeOrCosmetic(alexChester, steve, pouch),
                "EXPLOITED P9-01: non-owner applied Pouch Upgrade");
        helper.assertFalse(alexData.isPouchUpgraded(),
                "EXPLOITED P9-01: non-owner upgraded owner's pouch");

        helper.assertFalse(ChesterUpgrades.tryApplyUpgradeOrCosmetic(alexChester, steve, wizardHat),
                "EXPLOITED P9-01: non-owner changed Chester hat");
        helper.assertFalse(ChesterUpgrades.tryApplyUpgradeOrCosmetic(alexChester, steve, dragonPaint),
                "EXPLOITED P9-01: non-owner changed Chester theme");
        helper.assertTrue(alexChester.getHat() == ChesterHat.NONE && alexChester.getTheme() == ChesterTheme.OAK,
                "EXPLOITED P9-01: non-owner mutated Chester cosmetics");

        // Owner installs magnet; non-owner cannot toggle it off via whistle or charm
        helper.assertTrue(ChesterUpgrades.tryApplyUpgradeOrCosmetic(alexChester, alex, charm),
                "Owner should install Magnet Charm");
        steve.setShiftKeyDown(true);
        alexChester.interact(steve, InteractionHand.MAIN_HAND);
        helper.assertFalse(ChesterUpgrades.tryToggleMagnet(alexChester, steve),
                "EXPLOITED P9-01: non-owner toggled owner's magnet");
        helper.assertTrue(alexData.isMagnetEnabled(),
                "EXPLOITED P9-01: non-owner disabled owner's magnet");

        // Magnet must not steal an item explicitly targeted to Steve
        ItemEntity steveDrop = new ItemEntity(helper.getLevel(),
                alexChester.getX() + 1.0, alexChester.getY(), alexChester.getZ(), new ItemStack(Items.EMERALD, 1));
        steveDrop.setNoPickUpDelay();
        steveDrop.setTarget(steve.getUUID());
        helper.getLevel().addFreshEntity(steveDrop);

        helper.assertTrue(ChesterUpgrades.tickPickupMagnet(alexChester, alex, alexData) == 0 && steveDrop.isAlive(),
                "EXPLOITED P9-01: Chester magnet stole an item targeted to another player");
        steveDrop.discard();

        ChesterTestSupport.removeChestersOf(helper, alex);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chesterUpgradeRecipesAndAssetsAreRegistered(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String name : List.of(
                "chester_pouch_upgrade",
                "chester_magnet_charm",
                "chester_explorer_hat",
                "chester_crown",
                "chester_wizard_hat",
                "chester_starlight_paint",
                "chester_dragonscale_paint"
        )) {
            ResourceLocation id = ArtilianMod.id(name);
            helper.assertTrue(recipes.byKey(id).isPresent(), "Missing recipe: " + id);
        }
        helper.succeed();
    }
}
