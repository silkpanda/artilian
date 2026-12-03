package com.silkpanda.artilian.quest;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Celebratory cosmetic keepsake earned from Co-op Quest Board bounties.
 * Right-click emits festive sparkles and grants a brief celebratory burst without consuming the badge.
 */
public class AdventureBadgeItem extends Item {
    private static final int COOLDOWN_TICKS = 40;

    public AdventureBadgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY(1.2), player.getZ(),
                    14, 0.45, 0.45, 0.45, 0.06);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY(0.9), player.getZ(),
                    10, 0.4, 0.4, 0.4, 0.04);
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(1.0), player.getZ(),
                    8, 0.35, 0.35, 0.35, 0.03);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.35F);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, true));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(Component.translatable("item.artilian.adventure_badge.tooltip")
                .withStyle(ChatFormatting.GOLD));
    }
}
