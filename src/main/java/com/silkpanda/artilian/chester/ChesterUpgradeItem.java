package com.silkpanda.artilian.chester;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Functional upgrades applied directly to Chester via right-click (owner-only).
 */
public class ChesterUpgradeItem extends Item {
    public enum Kind {
        POUCH("tooltip.artilian.chester_pouch_upgrade"),
        MAGNET("tooltip.artilian.chester_magnet_charm");

        private final String tooltipKey;

        Kind(String tooltipKey) {
            this.tooltipKey = tooltipKey;
        }
    }

    private final Kind kind;

    public ChesterUpgradeItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind getKind() {
        return this.kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.kind.tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
