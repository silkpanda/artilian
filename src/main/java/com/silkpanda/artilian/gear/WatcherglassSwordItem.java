package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.safety.KidSafeTargets;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Hits harder when the target is not looking at you, and freezes foes with a stare on Right-Click. */
public final class WatcherglassSwordItem extends ArtilianSwordItem {
    public WatcherglassSwordItem(Tier tier, Properties properties, String tooltipKey, ChatFormatting tooltipColor) {
        super(tier, properties, tooltipKey, tooltipColor);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (level instanceof ServerLevel serverLevel && WatcherglassAbilities.castStare(serverLevel, player, this)) {
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        return target instanceof LivingEntity living
                && source.getEntity() instanceof LivingEntity attacker
                && KidSafeTargets.isValidOffensiveTarget(attacker, living)
                && !WatcherglassAbilities.isFacing(living, attacker)
                ? WatcherglassAbilities.UNWATCHED_HIT_BONUS
                : 0.0F;
    }
}
