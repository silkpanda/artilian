package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * Coordinates two-player friendly sparring registration, countdown, ring bounds, and safe
 * cancellation for {@link PetBattleArenaBlock}. Active spar state is intentionally transient
 * across server restarts so stale UUIDs can never wedge an arena.
 */
public class PetBattleArenaBlockEntity extends BlockEntity {
    public enum ArenaState {
        IDLE,
        WAITING_CHALLENGER,
        COUNTDOWN,
        ACTIVE
    }

    private ArenaState state = ArenaState.IDLE;
    @Nullable
    private UUID playerAUuid;
    private String playerAName = "";
    @Nullable
    private UUID petAUuid;
    @Nullable
    private UUID playerBUuid;
    private String playerBName = "";
    @Nullable
    private UUID petBUuid;
    private int countdownTicks;
    private int activeTicks;

    public PetBattleArenaBlockEntity(BlockPos pos, BlockState state) {
        super(ArtilianBlockEntities.PET_BATTLE_ARENA.get(), pos, state);
    }

    public ArenaState getState() {
        return this.state;
    }

    @Nullable
    public UUID getPetAUuid() {
        return this.petAUuid;
    }

    @Nullable
    public UUID getPetBUuid() {
        return this.petBUuid;
    }

    public boolean handleInteract(ServerLevel level, Player player) {
        if (!PetSparringService.isSparringEnabled()) {
            player.displayClientMessage(Component.translatable("message.artilian.arena.disabled")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (player.isSpectator()) {
            player.displayClientMessage(Component.translatable("message.artilian.arena.spectator")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (player.isShiftKeyDown() && this.state != ArenaState.IDLE) {
            boolean isParticipant = player.getUUID().equals(this.playerAUuid)
                    || player.getUUID().equals(this.playerBUuid);
            boolean bothOffline = (this.playerAUuid == null || level.getServer().getPlayerList().getPlayer(this.playerAUuid) == null)
                    && (this.playerBUuid == null || level.getServer().getPlayerList().getPlayer(this.playerBUuid) == null);
            if (isParticipant || bothOffline) {
                this.cancelActiveSpar(level, "message.artilian.arena.cancelled");
                player.displayClientMessage(Component.translatable("message.artilian.arena.cancelled")
                        .withStyle(ChatFormatting.YELLOW), true);
                return true;
            }
            player.displayClientMessage(Component.translatable("message.artilian.arena.busy")
                    .withStyle(ChatFormatting.GOLD), true);
            return false;
        }

        if (this.state == ArenaState.COUNTDOWN || this.state == ArenaState.ACTIVE) {
            player.displayClientMessage(Component.translatable("message.artilian.arena.busy")
                    .withStyle(ChatFormatting.GOLD), true);
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BASS.value(),
                    SoundSource.BLOCKS, 0.7F, 0.75F);
            return false;
        }

        if (this.state == ArenaState.WAITING_CHALLENGER && player.getUUID().equals(this.playerAUuid)) {
            player.displayClientMessage(Component.translatable("message.artilian.arena.already_registered")
                    .withStyle(ChatFormatting.AQUA), true);
            return false;
        }

        Optional<ArtilianPetEntity> petOpt = PetSparringService.findEligiblePetForPlayer(
                level, player, this.worldPosition);
        if (petOpt.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.artilian.arena.no_pet")
                    .withStyle(ChatFormatting.YELLOW), true);
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BASS.value(),
                    SoundSource.BLOCKS, 0.7F, 0.75F);
            return false;
        }
        ArtilianPetEntity pet = petOpt.get();

        if (this.state == ArenaState.WAITING_CHALLENGER) {
            ArtilianPetEntity existingPetA = this.findPetWithinArena(level, this.petAUuid);
            if (existingPetA == null) {
                this.resetToIdle();
            } else {
                this.playerBUuid = player.getUUID();
                this.playerBName = player.getDisplayName().getString();
                this.petBUuid = pet.getUUID();
                this.state = ArenaState.COUNTDOWN;
                this.countdownTicks = 0;
                this.setChanged();

                Component countdownMsg = Component.translatable("message.artilian.arena.countdown_start",
                        existingPetA.getDisplayName(), pet.getDisplayName()).withStyle(ChatFormatting.GOLD);
                this.notifyPlayer(level, this.playerAUuid, countdownMsg, false);
                player.displayClientMessage(countdownMsg, false);
                level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BELL.value(),
                        SoundSource.BLOCKS, 0.9F, 1.15F);
                return true;
            }
        }

        this.playerAUuid = player.getUUID();
        this.playerAName = player.getDisplayName().getString();
        this.petAUuid = pet.getUUID();
        this.state = ArenaState.WAITING_CHALLENGER;
        this.setChanged();

        Vec3 center = Vec3.atCenterOf(this.worldPosition);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.8, center.z,
                8, 0.35, 0.25, 0.35, 0.02);
        level.playSound(null, this.worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.BLOCKS, 0.85F, 1.2F);
        player.displayClientMessage(Component.translatable("message.artilian.arena.corner_a_ready",
                pet.getDisplayName()).withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, PetBattleArenaBlockEntity arena) {
        if (!(level instanceof ServerLevel serverLevel) || arena.state == ArenaState.IDLE) {
            return;
        }
        switch (arena.state) {
            case WAITING_CHALLENGER -> {
                if (arena.findPetWithinArena(serverLevel, arena.petAUuid) == null) {
                    arena.resetToIdle();
                }
            }
            case COUNTDOWN -> {
                arena.countdownTicks++;
                if (arena.countdownTicks % 10 == 0) {
                    emitRingParticles(serverLevel, pos, ParticleTypes.END_ROD, 2.5, 10);
                }
                ArtilianPetEntity petA = arena.findPetWithinArena(serverLevel, arena.petAUuid);
                ArtilianPetEntity petB = arena.findPetWithinArena(serverLevel, arena.petBUuid);
                if (petA == null || petB == null) {
                    arena.cancelActiveSpar(serverLevel, "message.artilian.arena.cancelled");
                    return;
                }
                if (arena.countdownTicks >= PetSparringService.COUNTDOWN_TICKS) {
                    PetSparringService.beginSpar(serverLevel, pos, petA, petB);
                    arena.state = ArenaState.ACTIVE;
                    arena.activeTicks = 0;
                    arena.setChanged();
                }
            }
            case ACTIVE -> {
                arena.activeTicks++;
                ArtilianPetEntity petA = arena.findPetWithinArena(serverLevel, arena.petAUuid);
                ArtilianPetEntity petB = arena.findPetWithinArena(serverLevel, arena.petBUuid);
                if (petA == null || petB == null || !petA.isSparring() || !petB.isSparring()) {
                    arena.cancelActiveSpar(serverLevel, "message.artilian.arena.cancelled");
                    return;
                }
                if (arena.activeTicks >= PetSparringService.MAX_SPAR_DURATION_TICKS) {
                    arena.cancelActiveSpar(serverLevel, "message.artilian.arena.timeout");
                    return;
                }
                if (petA.getTarget() != petB) {
                    petA.setTarget(petB);
                }
                if (petB.getTarget() != petA) {
                    petB.setTarget(petA);
                }
                if (arena.activeTicks % 10 == 0) {
                    emitRingParticles(serverLevel, pos, ParticleTypes.WAX_ON, 3.5, 12);
                }
            }
            case IDLE -> {}
        }
    }

    public void cancelActiveSpar(ServerLevel level, @Nullable String reasonKey) {
        if (this.state == ArenaState.IDLE && this.petAUuid == null && this.petBUuid == null) {
            return;
        }
        PetSparringService.cancelSpar(level, this, this.petAUuid, this.petBUuid, reasonKey);
    }

    public void resetToIdle() {
        this.state = ArenaState.IDLE;
        this.playerAUuid = null;
        this.playerAName = "";
        this.petAUuid = null;
        this.playerBUuid = null;
        this.playerBName = "";
        this.petBUuid = null;
        this.countdownTicks = 0;
        this.activeTicks = 0;
        this.setChanged();
    }

    @Nullable
    private ArtilianPetEntity findPetWithinArena(ServerLevel level, @Nullable UUID petUuid) {
        if (petUuid == null) {
            return null;
        }
        Entity entity = level.getEntity(petUuid);
        if (!(entity instanceof ArtilianPetEntity pet) || !pet.isAlive() || pet.isVehicle()) {
            return null;
        }
        double maxDistSqr = PetSparringService.ARENA_LEASH_RADIUS * PetSparringService.ARENA_LEASH_RADIUS;
        if (pet.position().distanceToSqr(Vec3.atCenterOf(this.worldPosition)) > maxDistSqr) {
            return null;
        }
        return pet;
    }

    private void notifyPlayer(ServerLevel level, @Nullable UUID playerUuid, Component msg, boolean actionBar) {
        if (playerUuid == null || level.getServer() == null) {
            return;
        }
        Player player = level.getServer().getPlayerList().getPlayer(playerUuid);
        if (player != null) {
            player.displayClientMessage(msg, actionBar);
        }
    }

    private static void emitRingParticles(
            ServerLevel level, BlockPos pos, net.minecraft.core.particles.ParticleOptions particle, double radius, int count) {
        Vec3 center = Vec3.atCenterOf(pos).add(0.0, 0.65, 0.0);
        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, x, center.y, z, 1, 0.02, 0.02, 0.02, 0.01);
        }
    }
}
