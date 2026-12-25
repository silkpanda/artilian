package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetProgression;
import com.silkpanda.artilian.pet.PetService;
import com.silkpanda.artilian.pet.PetSignatureAbilities;
import com.silkpanda.artilian.pet.PetStance;
import com.silkpanda.artilian.progression.ProgressionService;
import com.silkpanda.artilian.quest.QuestBoardService;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Phase 10 Stage 4: Shoulder Pet Co-Pilot Perch boarding, owner-only security (P10-04),
 * energy/bond synergy, and kid-safe signature ability triggering.
 */
public final class MechCoPilotService {
    public static final double BOARD_SEARCH_RADIUS = 24.0D;
    public static final double MANUAL_TARGET_RANGE = 18.0D;
    public static final double AUTO_TARGET_RANGE = 16.0D;
    public static final float COPILOT_ENERGY_SYNERGY = 8.0F;

    private MechCoPilotService() {}

    /** Control hook for red-proof #2: toggles shoulder Pet Co-Pilot perch & signature synergy. */
    public static boolean isCoPilotEnabled() {
        return true;
    }

    public static boolean canBoardPet(@Nullable Player player, ArtilianMechEntity mech, ArtilianPetEntity pet) {
        if (!isCoPilotEnabled() || player == null || player.isSpectator()) {
            return false;
        }
        if (!mech.isAlive() || !mech.canPilot(player) || mech.getCoPilotPet() != null) {
            return false;
        }
        // P10-04: strictly enforce pet owner matching so non-owners cannot board another player's pet.
        return pet.isAlive()
                && pet.isTamed()
                && pet.isOwner(player)
                && !pet.isSparring()
                && !pet.isVehicle()
                && !pet.isPassenger();
    }

    public static boolean tryBoardPet(ServerPlayer player, ArtilianMechEntity mech, ArtilianPetEntity pet) {
        if (!canBoardPet(player, mech, pet)) {
            if (pet.isTamed() && !pet.isOwner(player)) {
                player.displayClientMessage(Component.translatable("message.artilian.mech.copilot_not_yours"), true);
            }
            return false;
        }
        pet.setSitting(false);
        pet.setTarget(null);
        pet.getNavigation().stop();
        if (!pet.startRiding(mech, true)) {
            return false;
        }

        ServerLevel level = player.serverLevel();
        ArtilianVfx.spawnRing(level, ArtilianParticles.STARLIGHT_SPARK.get(),
                pet.position().add(0.0, 0.4, 0.0), 1.2, 12, 0.02);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                pet.getHappySound(), SoundSource.PLAYERS, 0.85F, 1.25F);
        ArtilianVfx.playSound(level, pet.getX(), pet.getY(), pet.getZ(),
                ArtilianSounds.MECH_LATCH.get(), SoundEvents.PISTON_EXTEND,
                SoundSource.PLAYERS, 0.6F, 1.15F);

        ProgressionService.onMechCoPilotBoarded(player);
        QuestBoardService.onMechCoPilotAction(player);
        player.displayClientMessage(
                Component.translatable("message.artilian.mech.copilot_boarded", pet.getDisplayName()), true);
        return true;
    }

    public static boolean tryBoardNearestPet(ServerPlayer player, ArtilianMechEntity mech) {
        if (!isCoPilotEnabled() || player.isSpectator() || !mech.canPilot(player) || mech.getCoPilotPet() != null) {
            return false;
        }
        AABB searchBox = mech.getBoundingBox().inflate(BOARD_SEARCH_RADIUS);
        List<ArtilianPetEntity> candidates = player.serverLevel().getEntitiesOfClass(
                ArtilianPetEntity.class,
                searchBox,
                pet -> canBoardPet(player, mech, pet));
        ArtilianPetEntity nearest = candidates.stream()
                .min(Comparator.comparingDouble(pet -> pet.distanceToSqr(mech)))
                .orElse(null);
        if (nearest == null) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.copilot_none_nearby"), true);
            return false;
        }
        return tryBoardPet(player, mech, nearest);
    }

    public static boolean tryDismountCoPilot(ServerPlayer player, ArtilianMechEntity mech) {
        if (player.isSpectator()) {
            return false;
        }
        ArtilianPetEntity pet = mech.getCoPilotPet();
        if (pet == null) {
            return false;
        }
        // P10-04: only the pet's owner or the mech's owner may dismount the perched co-pilot.
        if (!pet.isOwner(player) && !mech.isOwner(player)) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.copilot_not_yours"), true);
            return false;
        }
        Component name = pet.getDisplayName();
        pet.stopRiding();
        player.displayClientMessage(Component.translatable("message.artilian.mech.copilot_dismounted", name), true);
        return true;
    }

    @Nullable
    public static LivingEntity findCoPilotTarget(
            ArtilianMechEntity mech,
            ArtilianPetEntity pet,
            @Nullable Player pilot,
            boolean autonomous
    ) {
        double range = autonomous ? AUTO_TARGET_RANGE : MANUAL_TARGET_RANGE;
        Player owner = pet.getOwnerInLevel();
        List<LivingEntity> valid = mech.level().getEntitiesOfClass(
                LivingEntity.class,
                mech.getBoundingBox().inflate(range),
                candidate -> candidate != mech && (autonomous
                        ? PetService.isValidAutonomousBattleTarget(owner, candidate)
                        : PetService.isValidBattleTarget(owner, candidate)));
        if (valid.isEmpty()) {
            return null;
        }
        if (pilot != null) {
            Vec3 look = pilot.getLookAngle().normalize();
            Vec3 origin = mech.position().add(0.0, 5.6, 0.0);
            LivingEntity bestAligned = valid.stream()
                    .filter(candidate -> {
                        Vec3 to = candidate.position().add(0.0, candidate.getBbHeight() * 0.5, 0.0).subtract(origin);
                        return to.lengthSqr() > 1.0E-4 && to.normalize().dot(look) > 0.45D;
                    })
                    .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(mech)))
                    .orElse(null);
            if (bestAligned != null) {
                return bestAligned;
            }
        }
        return valid.stream()
                .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(mech)))
                .orElse(null);
    }

    public static boolean tryTriggerCoPilotSignature(
            ServerPlayer pilot,
            ArtilianMechEntity mech,
            boolean autonomous
    ) {
        if (!isCoPilotEnabled() || pilot.isSpectator() || !mech.canPilot(pilot)) {
            return false;
        }
        ArtilianPetEntity pet = mech.getCoPilotPet();
        if (pet == null || !pet.isAlive()) {
            return false;
        }
        LivingEntity target = findCoPilotTarget(mech, pet, pilot, autonomous);
        if (target == null) {
            if (!autonomous) {
                pilot.displayClientMessage(Component.translatable("message.artilian.mech.copilot_no_target"), true);
            }
            return false;
        }
        if (!pet.tryConsumeSignatureCooldown()) {
            if (!autonomous) {
                pilot.displayClientMessage(Component.translatable("message.artilian.mech.copilot_cooldown"), true);
            }
            return false;
        }

        ServerLevel level = (ServerLevel) mech.level();
        PetSignatureAbilities.triggerSignature(pet, target, level);
        pet.triggerAttackAnim();

        Vec3 from = pet.position().add(0.0, 0.5, 0.0);
        Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        for (int step = 1; step <= 10; step++) {
            Vec3 point = from.lerp(to, step / 10.0);
            level.sendParticles(pet.getPrimaryElement().particle(),
                    point.x, point.y, point.z, 1, 0.06, 0.06, 0.06, 0.01);
        }

        mech.setEnergy(mech.getEnergy() + COPILOT_ENERGY_SYNERGY);
        Player owner = pet.getOwnerInLevel();
        if (owner != null) {
            PetProgression.applySignatureBondBuffs(pet, owner);
            PetService.awardProgression(owner, pet, 3, 1);
        }
        QuestBoardService.onMechCoPilotAction(pilot);
        QuestBoardService.onMechArmOrCoPilotStrike(pilot);
        return true;
    }

    public static void tickAutonomousAssist(
            ArtilianMechEntity mech,
            ServerPlayer pilot,
            ArtilianPetEntity coPilot
    ) {
        if (isCoPilotEnabled() && coPilot.getStance() != PetStance.PASSIVE) {
            tryTriggerCoPilotSignature(pilot, mech, true);
        }
    }
}
