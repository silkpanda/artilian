package com.silkpanda.artilian.pet;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Saddles and grows an eligible Level 8+ Bonded (Friendship 40+) hatched dragonling into
 * a rideable adult dragon mount.
 */
public class DragonSaddleItem extends Item {
    public DragonSaddleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof PetDragonEntity dragon) {
            return DragonMount.trySaddleAndGrow(player, dragon, stack);
        }
        if (target instanceof ArtilianPetEntity && !player.level().isClientSide) {
            player.displayClientMessage(Component.translatable("message.artilian.dragon_saddle.dragons_only")
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.artilian.dragon_saddle.tooltip")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.artilian.dragon_saddle.controls")
                .withStyle(ChatFormatting.GRAY));
    }
}
