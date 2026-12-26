package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Authoritative server-side rules for friendly co-op Pet Battle Arena sparring.
 * Enforces {@code P8-01}: non-lethal knockout interception, zero faint/crystal cooldowns,
 * and automatic full-HP + status restoration for both pets.
 */
public final class PetSparringService {
    public static final double ARENA_RADIUS = 14.0;
    public static final double ARENA_LEASH_RADIUS = 18.0;
    public static final int COUNTDOWN_TICKS = 40;
    public static final int MAX_SPAR_DURATION_TICKS = 2400;
    public static final int WINNER_XP = 20;
    public static final int WINNER_FRIENDSHIP = 8;
    public static final int RUNNER_UP_XP = 12;
    public static final int RUNNER_UP_FRIENDSHIP = 6;

    private PetSparringService() {}

    /** Master control for Pet Battle Arena friendly sparring. */
    public static boolean isSparringEnabled() {
        return true;
    }

    /** Kid-safe P8-01 control: intercepts knockouts during sparring, prevents fainting, and auto-heals both pets. */
    public static boolean isSparringProtectionEnabled() {
        return true;
    }

    /** Finds the nearest eligible tamed pet owned by {@code player} within {@link #ARENA_RADIUS} of the arena. */
    public static Optional<ArtilianPetEntity> findEligiblePetForPlayer(
            ServerLevel level, Player player, BlockPos arenaPos) {
        Vec3 center = Vec3.atCenterOf(arenaPos);
        AABB searchBox = new AABB(center, center).inflate(ARENA_RADIUS);
        return level.getEntitiesOfClass(ArtilianPetEntity.class, searchBox,
                        pet -> pet.isAlive()
                                && pet.isTamed()
                                && pet.isOwner(player)
                                && !pet.isVehicle()
                                && !pet.isSparring()
                                && pet.position().distanceToSqr(center) <= ARENA_RADIUS * ARENA_RADIUS)
                .stream()
                .min(Comparator.comparingDouble(pet -> pet.position().distanceToSqr(center)));
    }

    /** Begins a friendly spar between two tamed pets registered at {@code arenaPos}. */
    public static void beginSpar(
            ServerLevel level, BlockPos arenaPos, ArtilianPetEntity petA, ArtilianPetEntity petB) {
        if (!isSparringEnabled()) {
            return;
        }
        prepareForSpar(petA);
        prepareForSpar(petB);

        petA.startSpar(petB.getUUID(), arenaPos);
        petB.startSpar(petA.getUUID(), arenaPos);
        petA.setTarget(petB);
        petB.setTarget(petA);

        Vec3 center = Vec3.atCenterOf(arenaPos);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.8, center.z,
                16, 1.2, 0.3, 1.2, 0.04);
        ArtilianVfx.spawnRing(level, ArtilianParticles.TROPHY_GLINT.get(), center, 2.0, 16, 0.6);
        ArtilianVfx.playSound(level, center.x, center.y, center.z,
                ArtilianSounds.PET_SPAR_BELL.get(), SoundEvents.NOTE_BLOCK_CHIME.value(),
                SoundSource.BLOCKS, 1.0F, 1.35F);

        Component startMsg = Component.translatable("message.artilian.arena.start",
                petA.getDisplayName(), petB.getDisplayName()).withStyle(ChatFormatting.AQUA);
        notifyOwner(level, petA, startMsg, false);
        notifyOwner(level, petB, startMsg, false);
    }

    /**
     * Handles a friendly knockout during a spar: restores both pets to full HP with zero fainting
     * or crystal cooldowns, awards friendly spar XP/friendship, and resets the arena.
     */
    public static void onSparPetKnockedOut(ServerLevel level, ArtilianPetEntity defeated) {
        UUID opponentUuid = defeated.getSparOpponentUuid();
        BlockPos arenaPos = defeated.getSparArenaPos();
        ArtilianPetEntity opponent = opponentUuid != null && level.getEntity(opponentUuid) instanceof ArtilianPetEntity p
                ? p
                : null;

        restoreAfterSpar(level, defeated);
        if (opponent != null) {
            restoreAfterSpar(level, opponent);
        }

        Player defeatedOwner = PetService.findOwnerPlayer(level, defeated);
        if (defeatedOwner != null) {
            PetService.awardProgression(defeatedOwner, defeated, RUNNER_UP_XP, RUNNER_UP_FRIENDSHIP);
        }
        Player winnerOwner = opponent != null ? PetService.findOwnerPlayer(level, opponent) : null;
        if (winnerOwner != null && opponent != null) {
            PetService.awardProgression(winnerOwner, opponent, WINNER_XP, WINNER_FRIENDSHIP);
        }

        Vec3 fxPos = arenaPos != null ? Vec3.atCenterOf(arenaPos) : defeated.position();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, fxPos.x, fxPos.y + 1.0, fxPos.z,
                20, 0.6, 0.5, 0.6, 0.12);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, defeated.getX(), defeated.getY(0.8), defeated.getZ(),
                12, 0.35, 0.35, 0.35, 0.04);
        if (opponent != null) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, opponent.getX(), opponent.getY(0.8), opponent.getZ(),
                    12, 0.35, 0.35, 0.35, 0.04);
        }
        ArtilianVfx.spawnRing(level, ArtilianParticles.TROPHY_GLINT.get(), fxPos, 2.0, 16, 0.6);
        ArtilianVfx.playSound(level, fxPos.x, fxPos.y, fxPos.z,
                ArtilianSounds.PET_SPAR_BELL.get(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.BLOCKS, 0.85F, 1.2F);

        if (opponent != null) {
            String winnerOwnerName = winnerOwner != null
                    ? winnerOwner.getDisplayName().getString()
                    : (opponent.getOwnerName().isEmpty() ? "Trainer" : opponent.getOwnerName());
            Component winnerMsg = Component.translatable("message.artilian.arena.winner",
                    opponent.getDisplayName(), winnerOwnerName).withStyle(ChatFormatting.GOLD);
            if (defeatedOwner != null) {
                defeatedOwner.displayClientMessage(winnerMsg, false);
            }
            if (winnerOwner != null && winnerOwner != defeatedOwner) {
                winnerOwner.displayClientMessage(winnerMsg, false);
            }
        }

        if (arenaPos != null && level.getBlockEntity(arenaPos) instanceof PetBattleArenaBlockEntity arena) {
            arena.resetToIdle();
        }
    }

    /** Restores a sparring pet to full health, clears negative effects and fire, and syncs roster/crystal. */
    public static void restoreAfterSpar(ServerLevel level, ArtilianPetEntity pet) {
        pet.clearSparState();
        pet.setHealth(pet.getMaxHealth());
        pet.clearFire();
        clearNegativeEffects(pet);
        Player owner = PetService.findOwnerPlayer(level, pet);
        if (owner != null) {
            PetService.syncPetSnapshotToOwner(owner, pet);
        }
    }

    /** Safely cancels an in-progress or pending spar and auto-heals any loaded participants. */
    public static void cancelSpar(
            ServerLevel level,
            @Nullable PetBattleArenaBlockEntity arena,
            @Nullable UUID petAUuid,
            @Nullable UUID petBUuid,
            @Nullable String reasonKey) {
        Component reason = reasonKey != null
                ? Component.translatable(reasonKey).withStyle(ChatFormatting.YELLOW)
                : null;
        restoreIfLoaded(level, petAUuid, reason);
        restoreIfLoaded(level, petBUuid, reason);
        if (arena != null) {
            arena.resetToIdle();
        }
    }

    private static void restoreIfLoaded(ServerLevel level, @Nullable UUID petUuid, @Nullable Component reason) {
        if (petUuid == null) {
            return;
        }
        Entity entity = level.getEntity(petUuid);
        if (entity instanceof ArtilianPetEntity pet) {
            restoreAfterSpar(level, pet);
            if (reason != null) {
                notifyOwner(level, pet, reason, true);
            }
        }
    }

    private static void prepareForSpar(ArtilianPetEntity pet) {
        pet.setSitting(false);
        pet.clearFire();
        clearNegativeEffects(pet);
        pet.setHealth(pet.getMaxHealth());
    }

    private static void clearNegativeEffects(ArtilianPetEntity pet) {
        List<Holder<MobEffect>> negative = pet.getActiveEffects().stream()
                .map(MobEffectInstance::getEffect)
                .filter(effect -> !effect.value().isBeneficial())
                .toList();
        for (Holder<MobEffect> effect : negative) {
            pet.removeEffect(effect);
        }
    }

    private static void notifyOwner(ServerLevel level, ArtilianPetEntity pet, Component message, boolean actionBar) {
        Player owner = PetService.findOwnerPlayer(level, pet);
        if (owner != null) {
            owner.displayClientMessage(message, actionBar);
        }
    }
}
