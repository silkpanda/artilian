package com.silkpanda.artilian.decor;

import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.registry.ArtilianBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Shared BlockEntity for {@link PetBedBlock} and {@link PetPerchBlock}. Assigns a nearby tamed
 * pet owned by the interacting player, holds it gently on the spot, heals it over time, and
 * enforces owner-only release (`P9-03`).
 */
public class PetRestBlockEntity extends BlockEntity {
    private static final double SEARCH_RADIUS = 8.0;
    private static final double REST_RADIUS_SQR = 9.0;
    private static final String KEY_PET_UUID = "AssignedPetUuid";
    private static final String KEY_OWNER_UUID = "AssignedOwnerUuid";
    private static final String KEY_PET_NAME = "AssignedPetName";

    @Nullable
    private UUID assignedPetUuid;
    @Nullable
    private UUID assignedOwnerUuid;
    private String assignedPetName = "";
    private int restTicks;

    public PetRestBlockEntity(BlockPos pos, BlockState state) {
        super(ArtilianBlockEntities.PET_REST.get(), pos, state);
    }

    @Nullable
    public UUID getAssignedPetUuid() {
        return this.assignedPetUuid;
    }

    @Nullable
    public UUID getAssignedOwnerUuid() {
        return this.assignedOwnerUuid;
    }

    public boolean isPerch() {
        return this.getBlockState().getBlock() instanceof PetPerchBlock;
    }

    public boolean handleInteract(ServerLevel level, Player player) {
        if (!BaseDecorService.isDecorInteractionsEnabled()) {
            player.displayClientMessage(Component.translatable("message.artilian.decor.disabled")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (player.isSpectator()) {
            player.displayClientMessage(Component.translatable("message.artilian.decor.spectator")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }

        if (this.assignedPetUuid != null) {
            Entity existing = level.getEntity(this.assignedPetUuid);
            if (existing instanceof ArtilianPetEntity pet && pet.isAlive()) {
                if (this.assignedOwnerUuid != null && !this.assignedOwnerUuid.equals(player.getUUID())) {
                    player.displayClientMessage(Component.translatable("message.artilian.pet_rest.not_yours")
                            .withStyle(ChatFormatting.RED), true);
                    return false;
                }
                pet.setStance(PetStance.GUARD);
                String name = pet.getDisplayName().getString();
                this.clearAssignment();
                player.displayClientMessage(Component.translatable("message.artilian.pet_rest.released", name)
                        .withStyle(ChatFormatting.AQUA), true);
                return true;
            }
            this.clearAssignment();
        }

        AABB searchBox = new AABB(this.worldPosition).inflate(SEARCH_RADIUS);
        List<ArtilianPetEntity> candidates = level.getEntitiesOfClass(
                ArtilianPetEntity.class,
                searchBox,
                pet -> pet.isAlive() && pet.isTamed() && pet.isOwner(player) && !pet.isSparring());
        ArtilianPetEntity nearest = candidates.stream()
                .min(Comparator.comparingDouble(pet -> pet.distanceToSqr(Vec3.atCenterOf(this.worldPosition))))
                .orElse(null);

        if (nearest == null) {
            player.displayClientMessage(Component.translatable("message.artilian.pet_rest.no_pet")
                    .withStyle(ChatFormatting.YELLOW), true);
            return false;
        }

        this.assignedPetUuid = nearest.getUUID();
        this.assignedOwnerUuid = player.getUUID();
        this.assignedPetName = nearest.getDisplayName().getString();
        this.restTicks = 0;
        this.setChanged();

        double yOffset = this.isPerch() ? 0.90 : 0.35;
        nearest.setPos(
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + yOffset,
                this.worldPosition.getZ() + 0.5);
        nearest.setDeltaMovement(Vec3.ZERO);
        nearest.setTarget(null);
        nearest.getNavigation().stop();
        nearest.setStance(PetStance.HOLD);

        level.playSound(null, this.worldPosition, nearest.getHappySound(), SoundSource.BLOCKS, 0.85F, 1.1F);
        level.sendParticles(ParticleTypes.HEART,
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + yOffset + 0.5,
                this.worldPosition.getZ() + 0.5,
                6, 0.25, 0.2, 0.25, 0.02);
        player.displayClientMessage(Component.translatable("message.artilian.pet_rest.assigned",
                this.assignedPetName).withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    public void releaseAssignedPet(ServerLevel level) {
        if (this.assignedPetUuid != null) {
            Entity existing = level.getEntity(this.assignedPetUuid);
            if (existing instanceof ArtilianPetEntity pet && pet.isAlive()) {
                pet.setStance(PetStance.GUARD);
            }
        }
        this.clearAssignment();
    }

    private void clearAssignment() {
        this.assignedPetUuid = null;
        this.assignedOwnerUuid = null;
        this.assignedPetName = "";
        this.restTicks = 0;
        this.setChanged();
    }

    public static void serverTick(
            Level level, BlockPos pos, BlockState state, PetRestBlockEntity rest) {
        if (!(level instanceof ServerLevel serverLevel) || rest.assignedPetUuid == null) {
            return;
        }
        rest.restTicks++;
        if (rest.restTicks % 40 != 0) {
            return;
        }
        Entity entity = serverLevel.getEntity(rest.assignedPetUuid);
        if (!(entity instanceof ArtilianPetEntity pet) || !pet.isAlive()) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        if (pet.distanceToSqr(center) > REST_RADIUS_SQR) {
            return;
        }
        if (pet.getHealth() < pet.getMaxHealth()) {
            pet.heal(2.0F);
            serverLevel.sendParticles(ParticleTypes.HEART,
                    pet.getX(), pet.getY() + 0.6, pet.getZ(),
                    3, 0.2, 0.15, 0.2, 0.01);
        }
        if (rest.restTicks % 200 == 0 && pet.getAffinity() < ArtilianPetEntity.MAX_AFFINITY) {
            pet.addAffinity(1);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.assignedPetUuid != null) {
            tag.putUUID(KEY_PET_UUID, this.assignedPetUuid);
        }
        if (this.assignedOwnerUuid != null) {
            tag.putUUID(KEY_OWNER_UUID, this.assignedOwnerUuid);
        }
        if (!this.assignedPetName.isEmpty()) {
            tag.putString(KEY_PET_NAME, this.assignedPetName);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.assignedPetUuid = tag.hasUUID(KEY_PET_UUID) ? tag.getUUID(KEY_PET_UUID) : null;
        this.assignedOwnerUuid = tag.hasUUID(KEY_OWNER_UUID) ? tag.getUUID(KEY_OWNER_UUID) : null;
        this.assignedPetName = tag.getString(KEY_PET_NAME);
    }
}
