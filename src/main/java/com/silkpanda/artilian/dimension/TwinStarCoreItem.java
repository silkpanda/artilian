package com.silkpanda.artilian.dimension;

import com.silkpanda.artilian.boss.BossTrophyItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Twin-Star crafting core that also lights Third Realm portal frames. Lighting a portal does not use it up. */
public class TwinStarCoreItem extends BossTrophyItem {
    public TwinStarCoreItem(Properties properties, String tooltipKey, ChatFormatting tooltipColor) {
        super(properties, tooltipKey, tooltipColor);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockPos targetPos = level.getBlockState(clickedPos).canBeReplaced()
                ? clickedPos
                : clickedPos.relative(context.getClickedFace());
        if (!level.getBlockState(targetPos).isAir() || !ThirdRealmPortalBlock.trySpawnPortal(level, targetPos)) {
            return InteractionResult.PASS;
        }

        level.playSound(context.getPlayer(), targetPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9F, 1.1F);
        level.playSound(context.getPlayer(), targetPos, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.6F, 1.2F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                    24, 0.6, 0.8, 0.6, 0.05);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.artilian.twin_star_core.portal").withStyle(ChatFormatting.GOLD));
    }
}
