package com.silkpanda.artilian.gear;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Monsters cannot pick you as a target, and your next hit is stronger and gives you away. Rules in {@link Unseen}. */
public final class UnseenEffect extends MobEffect {
    public static final double AMBUSH_DAMAGE = 6.0;

    public UnseenEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7DF9FF);
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE, ArtilianMod.id("effect.unseen"), AMBUSH_DAMAGE, AttributeModifier.Operation.ADD_VALUE);
    }
}
