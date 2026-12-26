package com.silkpanda.artilian.chester;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reusable cosmetic hat or paint theme applied to Chester via right-click (owner-only).
 */
public class ChesterCosmeticItem extends Item {
    @Nullable
    private final ChesterHat hat;
    @Nullable
    private final ChesterTheme theme;
    private final String tooltipKey;

    private ChesterCosmeticItem(@Nullable ChesterHat hat, @Nullable ChesterTheme theme, String tooltipKey, Properties properties) {
        super(properties);
        this.hat = hat;
        this.theme = theme;
        this.tooltipKey = tooltipKey;
    }

    public static ChesterCosmeticItem hat(ChesterHat hat, String tooltipKey, Properties properties) {
        return new ChesterCosmeticItem(hat, null, tooltipKey, properties);
    }

    public static ChesterCosmeticItem theme(ChesterTheme theme, String tooltipKey, Properties properties) {
        return new ChesterCosmeticItem(null, theme, tooltipKey, properties);
    }

    @Nullable
    public ChesterHat getHat() {
        return this.hat;
    }

    @Nullable
    public ChesterTheme getTheme() {
        return this.theme;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
