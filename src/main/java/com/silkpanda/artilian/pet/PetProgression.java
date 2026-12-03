package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * Pure progression math, milestone perks, and attribute modifier scaling for Phase 8 Stage 1
 * pet leveling, XP, and friendship bonds.
 */
public final class PetProgression {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 20;
    public static final int MAX_FRIENDSHIP = 100;

    public static final int XP_PER_HIT = 5;
    public static final int XP_PER_KILL = 15;
    public static final int XP_PER_TREAT = 12;

    public static final int FRIENDSHIP_PER_TREAT = 15;
    public static final int FRIENDSHIP_PER_PET = 5;
    public static final int FRIENDSHIP_PER_KILL = 2;
    public static final int PET_INTERACT_FRIENDSHIP_COOLDOWN_TICKS = 600;

    public static final int MILESTONE_QUICK_RECOVERY = 5;
    public static final int MILESTONE_SIGNATURE_MASTERY = 10;
    public static final int MILESTONE_GUARDIAN_BOND = 15;
    public static final int MILESTONE_APEX_COMPANION = 20;

    public static final ResourceLocation HEALTH_MODIFIER_ID = ArtilianMod.id("pet_level_health");
    public static final ResourceLocation ATTACK_MODIFIER_ID = ArtilianMod.id("pet_level_attack");
    public static final ResourceLocation SPEED_MODIFIER_ID = ArtilianMod.id("pet_level_speed");

    public record ProgressionResult(int level, int xp, int levelsGained) {}

    private PetProgression() {}

    /** Control hook for progression stat scaling (toggled in red-proof #1). */
    public static boolean isProgressionScalingEnabled() {
        return true;
    }

    public static int xpRequiredForNextLevel(int level) {
        if (level >= MAX_LEVEL) {
            return 0;
        }
        return 20 + (Math.max(MIN_LEVEL, level) - 1) * 15;
    }

    public static ProgressionResult addXp(int currentLevel, int currentXp, int deltaXp) {
        int level = Math.clamp(currentLevel, MIN_LEVEL, MAX_LEVEL);
        int xp = Math.max(0, currentXp) + Math.max(0, deltaXp);
        int levelsGained = 0;

        while (level < MAX_LEVEL) {
            int required = xpRequiredForNextLevel(level);
            if (xp < required) {
                break;
            }
            xp -= required;
            level++;
            levelsGained++;
        }

        if (level >= MAX_LEVEL) {
            xp = 0;
        }
        return new ProgressionResult(level, xp, levelsGained);
    }

    public static int addFriendship(int currentFriendship, int delta) {
        return Math.clamp(currentFriendship + delta, 0, MAX_FRIENDSHIP);
    }

    public static String friendshipTierKey(int friendship) {
        if (friendship >= 100) {
            return "tooltip.artilian.pet.bond.soulbound";
        }
        if (friendship >= 75) {
            return "tooltip.artilian.pet.bond.best_friend";
        }
        if (friendship >= 50) {
            return "tooltip.artilian.pet.bond.devoted";
        }
        if (friendship >= 25) {
            return "tooltip.artilian.pet.bond.trusted";
        }
        return "tooltip.artilian.pet.bond.buddy";
    }

    public static float combatDamageMultiplier(int level, int friendship) {
        float multiplier = 1.0F;
        if (friendship >= 100) {
            multiplier = 1.15F;
        } else if (friendship >= 75) {
            multiplier = 1.10F;
        } else if (friendship >= 50) {
            multiplier = 1.05F;
        }
        if (level >= MILESTONE_APEX_COMPANION) {
            multiplier *= 1.10F;
        }
        return multiplier;
    }

    public static int signatureCooldownForLevel(int level) {
        return level >= MILESTONE_SIGNATURE_MASTERY ? 45 : ArtilianPetEntity.SIGNATURE_COOLDOWN_TICKS;
    }

    public static int faintRecoveryTicks(int level, int friendship) {
        int ticks = PetService.FAINT_RECOVERY_TICKS;
        if (level >= MILESTONE_QUICK_RECOVERY) {
            ticks -= 20;
        }
        if (friendship >= MAX_FRIENDSHIP) {
            ticks -= 20;
        }
        return Math.max(40, ticks);
    }

    public static float treatHealBonus(int friendship) {
        return friendship >= 25 ? 1.0F : 0.0F;
    }

    public static void applyLevelModifiers(ArtilianPetEntity pet) {
        if (!isProgressionScalingEnabled()) {
            removeModifier(pet, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID);
            removeModifier(pet, Attributes.ATTACK_DAMAGE, ATTACK_MODIFIER_ID);
            removeModifier(pet, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID);
            return;
        }

        int bonusLevels = Math.max(0, pet.getPetLevel() - MIN_LEVEL);
        setModifier(pet, Attributes.MAX_HEALTH, HEALTH_MODIFIER_ID,
                bonusLevels * 1.0, AttributeModifier.Operation.ADD_VALUE);
        setModifier(pet, Attributes.ATTACK_DAMAGE, ATTACK_MODIFIER_ID,
                bonusLevels * 0.35, AttributeModifier.Operation.ADD_VALUE);
        setModifier(pet, Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID,
                bonusLevels * 0.01, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        if (pet.getHealth() > pet.getMaxHealth()) {
            pet.setHealth(pet.getMaxHealth());
        }
    }

    public static void applySignatureBondBuffs(ArtilianPetEntity pet, Player owner) {
        int friendship = pet.getFriendship();
        if (friendship >= 75) {
            int duration = friendship >= MAX_FRIENDSHIP ? 60 : 40;
            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 0, true, false));
        }
        if (pet.getPetLevel() >= MILESTONE_GUARDIAN_BOND) {
            owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
        }
    }

    private static void removeModifier(ArtilianPetEntity pet, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = pet.getAttribute(attribute);
        if (instance != null && instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
    }

    private static void setModifier(
            ArtilianPetEntity pet,
            Holder<Attribute> attribute,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation operation) {
        AttributeInstance instance = pet.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (instance.hasModifier(id)) {
            instance.removeModifier(id);
        }
        if (amount > 0.0) {
            instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
