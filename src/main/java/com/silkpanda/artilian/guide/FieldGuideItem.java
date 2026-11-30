package com.silkpanda.artilian.guide;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Illustrated in-game guidebook for Adventures in Artilian. Uses a client-registered opener
 * callback so server and GameTest environments never load client screen classes.
 */
public class FieldGuideItem extends Item {
    private static Runnable clientOpener = () -> {};

    public FieldGuideItem(Properties properties) {
        super(properties);
    }

    public static void setClientOpener(Runnable opener) {
        clientOpener = opener != null ? opener : () -> {};
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.85F, 1.0F);
        if (level.isClientSide()) {
            clientOpener.run();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.artilian.field_guide.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
