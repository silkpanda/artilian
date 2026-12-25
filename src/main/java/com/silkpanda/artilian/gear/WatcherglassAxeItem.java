package com.silkpanda.artilian.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Makes foes look away, and fells a tree from a distance with Shift + Right-Click. */
public final class WatcherglassAxeItem extends AxeItem {
    public WatcherglassAxeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (level instanceof ServerLevel serverLevel && cast(serverLevel, player, stack)) {
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    /** With Shift held, a log within reach is left for {@link #use} instead of being stripped. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && player.isShiftKeyDown() ? InteractionResult.PASS : super.useOn(context);
    }

    private boolean cast(ServerLevel level, Player player, ItemStack stack) {
        return player.isShiftKeyDown()
                ? WatcherglassAbilities.castLongLook(level, player, stack, this)
                : WatcherglassAbilities.castLookAway(level, player, this);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.artilian.watcherglass_axe.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
