package com.silkpanda.artilian.decor;

import com.silkpanda.artilian.boss.BossTrophyItem;
import com.silkpanda.artilian.mana.ArtilianWandItem;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import org.jetbrains.annotations.Nullable;

/**
 * Shared validation and toggle helpers for Phase 9 Stage 3 base decor and trophy displays.
 */
public final class BaseDecorService {
    private BaseDecorService() {}

    public static boolean isDecorInteractionsEnabled() {
        return true;
    }

    public static boolean isValidBossTrophy(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof BossTrophyItem
                || stack.is(ArtilianItems.ADVENTURE_BADGE.get());
    }

    public static boolean isDisplayableWeapon(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof TieredItem
                || stack.getItem() instanceof ProjectileWeaponItem
                || stack.getItem() instanceof ArtilianWandItem
                || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof MaceItem;
    }

    @Nullable
    public static EquipmentSlot getArmorSlot(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot();
        }
        return null;
    }

    public static int armorSlotToRackIndex(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 1;
            case CHEST -> 2;
            case LEGS -> 3;
            case FEET -> 4;
            default -> -1;
        };
    }
}
