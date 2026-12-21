package com.silkpanda.artilian.mech;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Craftable upgrade kit that permanently unlocks and installs a matching Chassis Tier & Power Core
 * into the owner's {@link MechHangarData}.
 */
public class MechUpgradeItem extends Item {
    private final String chassisId;
    private final String powerCoreId;
    private final String tooltipKey;

    public MechUpgradeItem(Properties properties, String chassisId, String powerCoreId, String tooltipKey) {
        super(properties);
        this.chassisId = chassisId;
        this.powerCoreId = powerCoreId;
        this.tooltipKey = tooltipKey;
    }

    public String getChassisId() {
        return chassisId;
    }

    public String getPowerCoreId() {
        return powerCoreId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (MechService.tryUnlockTier(serverPlayer, chassisId, powerCoreId, true)
                    && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.artilian.mech_upgrade.hint").withStyle(ChatFormatting.GRAY));
    }
}
