package com.silkpanda.artilian.mana;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Consumable crystal that permanently increases a player's maximum Mana pool by
 * {@link ManaData#MANA_CRYSTAL_BONUS} up to {@link ManaData#MAX_CRYSTAL_UPGRADES} times.
 */
public class ManaCrystalItem extends Item {
    public ManaCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide) {
            if (ManaData.get(player).canApplyCrystalUpgrade() && !player.isSpectator()) {
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer && ManaService.tryUseManaCrystal(serverPlayer, stack)) {
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
                        "item.artilian.mana_crystal.tooltip",
                        ManaData.MANA_CRYSTAL_BONUS,
                        ManaData.MAX_CRYSTAL_UPGRADES,
                        ManaData.HARD_MAX_MANA)
                .withStyle(ChatFormatting.AQUA));
    }
}
