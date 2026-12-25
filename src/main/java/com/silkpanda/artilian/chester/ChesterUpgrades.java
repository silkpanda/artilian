package com.silkpanda.artilian.chester;

import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;
import java.util.UUID;

/**
 * Server-side rules for Chester pouch expansion, pickup magnet, and cosmetics.
 * Every mutation enforces {@link ChesterEntity#isOwner} (P9-01).
 */
public final class ChesterUpgrades {
    public static final double MAGNET_RADIUS = 5.0;
    public static final double MAGNET_OWNER_MAX_DIST_SQR = 16.0 * 16.0;

    private ChesterUpgrades() {}

    /** Master switch for Chester upgrades and magnet pickup (used in red-proofs). */
    public static boolean isUpgradesEnabled() {
        return true;
    }

    /**
     * Applies an upgrade or cosmetic item to Chester on behalf of {@code player}.
     * Returns true if the interaction was handled.
     */
    public static boolean tryApplyUpgradeOrCosmetic(ChesterEntity chester, ServerPlayer player, ItemStack stack) {
        if (!chester.isOwner(player)) {
            return false;
        }
        if (!isUpgradesEnabled()) {
            player.displayClientMessage(Component.translatable("message.artilian.chester.upgrades_disabled"), true);
            return false;
        }
        ChesterData data = ChesterData.get(player);

        if (stack.getItem() instanceof ChesterUpgradeItem upgradeItem) {
            return switch (upgradeItem.getKind()) {
                case POUCH -> applyPouchUpgrade(chester, player, data, stack);
                case MAGNET -> applyOrToggleMagnet(chester, player, data, stack);
            };
        }
        if (stack.getItem() instanceof ChesterCosmeticItem cosmeticItem) {
            if (cosmeticItem.getHat() != null) {
                return toggleHat(chester, player, data, cosmeticItem.getHat());
            }
            if (cosmeticItem.getTheme() != null) {
                return toggleTheme(chester, player, data, cosmeticItem.getTheme());
            }
        }
        return false;
    }

    private static boolean applyPouchUpgrade(ChesterEntity chester, ServerPlayer player, ChesterData data, ItemStack stack) {
        if (data.isPouchUpgraded()) {
            player.displayClientMessage(Component.translatable("message.artilian.chester.pouch_already_upgraded"), true);
            chester.playSound(SoundEvents.CHEST_LOCKED, 0.5F, 1.2F);
            return false;
        }
        data.upgradePouch();
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        chester.syncCosmeticsFrom(data);
        celebrate(chester, SoundEvents.PLAYER_LEVELUP, 0.6F, 1.3F);
        player.displayClientMessage(Component.translatable("message.artilian.chester.pouch_upgraded"), true);
        return true;
    }

    private static boolean applyOrToggleMagnet(ChesterEntity chester, ServerPlayer player, ChesterData data, ItemStack stack) {
        if (!data.isMagnetInstalled()) {
            data.installMagnet();
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            chester.syncCosmeticsFrom(data);
            celebrate(chester, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.3F);
            player.displayClientMessage(Component.translatable("message.artilian.chester.magnet_installed"), true);
            return true;
        }
        return tryToggleMagnet(chester, player);
    }

    /** Owner-only toggle for an already-installed pickup magnet. */
    public static boolean tryToggleMagnet(ChesterEntity chester, ServerPlayer player) {
        if (!chester.isOwner(player) || !isUpgradesEnabled()) {
            return false;
        }
        ChesterData data = ChesterData.get(player);
        if (!data.isMagnetInstalled()) {
            return false;
        }
        boolean active = data.toggleMagnet();
        chester.syncCosmeticsFrom(data);
        chester.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.6F, active ? 1.35F : 0.75F);
        player.displayClientMessage(Component.translatable(active
                ? "message.artilian.chester.magnet_on"
                : "message.artilian.chester.magnet_off"), true);
        return true;
    }

    private static boolean toggleHat(ChesterEntity chester, ServerPlayer player, ChesterData data, ChesterHat targetHat) {
        ChesterHat next = data.getHat() == targetHat ? ChesterHat.NONE : targetHat;
        data.setHat(next);
        chester.syncCosmeticsFrom(data);
        celebrate(chester, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.7F, 1.15F);
        if (next == ChesterHat.NONE) {
            player.displayClientMessage(Component.translatable("message.artilian.chester.hat_removed"), true);
        } else {
            player.displayClientMessage(Component.translatable("message.artilian.chester.hat_equipped",
                    Component.translatable(next.getTranslationKey())), true);
        }
        return true;
    }

    private static boolean toggleTheme(ChesterEntity chester, ServerPlayer player, ChesterData data, ChesterTheme targetTheme) {
        ChesterTheme next = data.getTheme() == targetTheme ? ChesterTheme.OAK : targetTheme;
        data.setTheme(next);
        chester.syncCosmeticsFrom(data);
        celebrate(chester, SoundEvents.DYE_USE, 0.7F, 1.1F);
        player.displayClientMessage(Component.translatable("message.artilian.chester.theme_applied",
                Component.translatable(next.getTranslationKey())), true);
        return true;
    }

    private static void celebrate(ChesterEntity chester, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        ArtilianVfx.playSound(chester.level(), chester.getX(), chester.getY(), chester.getZ(),
                ArtilianSounds.CHESTER_UPGRADE.get(), sound, SoundSource.NEUTRAL, volume, pitch);
        if (chester.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    chester.getX(), chester.getY() + 0.85, chester.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
            serverLevel.sendParticles(ArtilianParticles.TROPHY_GLINT.get(),
                    chester.getX(), chester.getY() + 0.9, chester.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
        }
    }

    /**
     * Pulls nearby free item drops into the owner's Chester storage when awake, enabled, and
     * within {@link #MAGNET_OWNER_MAX_DIST_SQR} of the owner. Returns the number of stacks touched.
     */
    public static int tickPickupMagnet(ChesterEntity chester, ServerPlayer owner, ChesterData data) {
        if (!isUpgradesEnabled() || chester.isAsleep()) {
            return 0;
        }
        if (!data.isMagnetInstalled() || !data.isMagnetEnabled()) {
            return 0;
        }
        if (owner == null || !owner.isAlive() || owner.isSpectator() || owner.level() != chester.level()) {
            return 0;
        }
        if (chester.distanceToSqr(owner) > MAGNET_OWNER_MAX_DIST_SQR) {
            return 0;
        }

        UUID ownerId = owner.getUUID();
        AABB box = chester.getBoundingBox().inflate(MAGNET_RADIUS);
        List<ItemEntity> drops = chester.level().getEntitiesOfClass(ItemEntity.class, box,
                item -> item.isAlive() && !item.getItem().isEmpty() && !item.hasPickUpDelay()
                        && (item.getTarget() == null || ownerId.equals(item.getTarget())));

        int pickedUp = 0;
        for (ItemEntity itemEntity : drops) {
            ItemStack original = itemEntity.getItem();
            int before = original.getCount();
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(data.getInventory(), original.copy(), false);
            if (remainder.getCount() < before) {
                pickedUp++;
                if (remainder.isEmpty()) {
                    itemEntity.discard();
                } else {
                    itemEntity.setItem(remainder);
                }
            }
        }

        if (pickedUp > 0) {
            chester.playSound(SoundEvents.ITEM_PICKUP, 0.35F, 1.3F);
            if (chester.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        chester.getX(), chester.getY() + 0.65, chester.getZ(), 4, 0.2, 0.2, 0.2, 0.01);
            }
        }
        return pickedUp;
    }
}
