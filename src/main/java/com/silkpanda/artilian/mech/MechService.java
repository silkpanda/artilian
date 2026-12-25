package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.progression.ProgressionService;
import com.silkpanda.artilian.registry.ArtilianAttachments;
import com.silkpanda.artilian.registry.ArtilianEntities;
import com.silkpanda.artilian.registry.ArtilianParticles;
import com.silkpanda.artilian.registry.ArtilianSounds;
import com.silkpanda.artilian.vfx.ArtilianVfx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server-authoritative service for Mech Assembly Bay customization, one-click deploy/fold,
 * and P10-01 owner-only & anti-duplication invariants.
 */
public final class MechService {
    private MechService() {}

    public static MechHangarData getHangar(Player player) {
        return player.getData(ArtilianAttachments.MECH_HANGAR);
    }

    public static boolean canPilot(@Nullable Player player, ArtilianMechEntity mech) {
        if (player == null || player.isSpectator()) {
            return false;
        }
        if (mech.isOwner(player)) {
            return true;
        }
        return mech.isCoopShared();
    }

    public static boolean canCustomizeOrDock(@Nullable Player player, ArtilianMechEntity mech) {
        if (player == null || player.isSpectator()) {
            return false;
        }
        return mech.isOwner(player);
    }

    @Nullable
    public static ArtilianMechEntity findActiveMech(MinecraftServer server, @Nullable UUID activeEntityUuid, UUID mechId, UUID ownerUuid) {
        for (ServerLevel level : server.getAllLevels()) {
            if (activeEntityUuid != null) {
                Entity byUuid = level.getEntity(activeEntityUuid);
                if (byUuid instanceof ArtilianMechEntity mech && mech.isAlive()) {
                    return mech;
                }
            }
            for (Entity entity : level.getEntities().getAll()) {
                if (entity instanceof ArtilianMechEntity mech && mech.isAlive()) {
                    if (mechId.equals(mech.getMechId()) && ownerUuid.equals(mech.getOwnerUuid())) {
                        return mech;
                    }
                }
            }
        }
        return null;
    }

    public static boolean toggleDeployOrFold(ServerPlayer player) {
        if (player.isSpectator()) {
            return false;
        }
        MechHangarData hangar = getHangar(player);
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ArtilianMechEntity existing = findActiveMech(
                server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
        if (existing != null) {
            return foldMech(player, existing);
        }
        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot()).scale(4.5);
        Vec3 spawnPos = player.position().add(forward);
        return deployMech(player, spawnPos) != null;
    }

    @Nullable
    public static ArtilianMechEntity deployMech(ServerPlayer player, Vec3 pos) {
        if (player.isSpectator()) {
            return null;
        }
        MechHangarData hangar = getHangar(player);
        MinecraftServer server = player.getServer();
        if (server == null) {
            return null;
        }
        // P10-01 anti-duplication: strictly refuse to spawn a second entity if one is already active.
        ArtilianMechEntity existing = findActiveMech(
                server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
        if (existing != null) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.already_deployed"), true);
            syncToPlayer(player);
            return null;
        }

        ServerLevel level = player.serverLevel();
        ArtilianMechEntity mech = ArtilianEntities.ARTILIAN_MECH.get().create(level);
        if (mech == null) {
            return null;
        }
        mech.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
        mech.setOwnerUuid(player.getUUID());
        mech.setMechId(hangar.getMechId());
        mech.applyLoadout(hangar.getLoadout());
        mech.setDocked(false);
        level.addFreshEntity(mech);

        hangar.setAssembled(true);
        hangar.setDeployed(true);
        hangar.setActiveEntityUuid(mech.getUUID());
        hangar.setActiveDimensionId(level.dimension().location());
        hangar.setLastDeployedPos(BlockPos.containing(pos));
        playLatch(level, mech.position());
        ArtilianVfx.spawnSpiral(level, ArtilianParticles.TROPHY_GLINT.get(), mech.position(), 2.2, 7.0, 28);
        ProgressionService.onMechDeployed(player);
        syncToPlayer(player);
        player.displayClientMessage(Component.translatable("message.artilian.mech.deployed"), true);
        return mech;
    }

    public static boolean foldMech(ServerPlayer player, ArtilianMechEntity mech) {
        if (!canCustomizeOrDock(player, mech)) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.owner_only"), true);
            return false;
        }
        MechHangarData hangar = getHangar(player);
        mech.writeToLoadout(hangar.getLoadout());
        playPowerDown(mech);
        mech.ejectPassengers();
        mech.discard();

        hangar.setAssembled(true);
        hangar.setDeployed(false);
        hangar.setActiveEntityUuid(null);
        hangar.setActiveDimensionId(null);
        syncToPlayer(player);
        player.displayClientMessage(Component.translatable("message.artilian.mech.folded"), true);
        return true;
    }

    public static void emergencyFold(ArtilianMechEntity mech) {
        mech.setEmergencyEjecting(true);
        playPowerDown(mech);
        for (Entity passenger : List.copyOf(mech.getPassengers())) {
            MechMobility.applySafeEjectProtection(mech, passenger, true);
        }

        MinecraftServer server = mech.getServer();
        UUID ownerUuid = mech.getOwnerUuid();
        if (server != null && ownerUuid != null) {
            Player owner = server.getPlayerList().getPlayer(ownerUuid);
            if (owner == null) {
                for (ServerLevel level : server.getAllLevels()) {
                    owner = level.getPlayerByUUID(ownerUuid);
                    if (owner != null) {
                        break;
                    }
                }
            }
            if (owner != null) {
                MechHangarData hangar = getHangar(owner);
                mech.writeToLoadout(hangar.getLoadout());
                float recovered = Math.max(1.0F, Math.round(
                        hangar.getLoadout().getMaxIntegrity() * MechMobility.EMERGENCY_RECOVER_INTEGRITY_RATIO));
                hangar.getLoadout().setIntegrity(recovered);
                hangar.setAssembled(true);
                hangar.setDeployed(false);
                hangar.setActiveEntityUuid(null);
                hangar.setActiveDimensionId(null);
                if (owner instanceof ServerPlayer serverOwner) {
                    syncToPlayer(serverOwner);
                    serverOwner.displayClientMessage(Component.translatable("message.artilian.mech.emergency_eject"), false);
                }
            }
        }
        mech.ejectPassengers();
        mech.discard();
    }

    public static boolean tryEquipModule(ServerPlayer player, MechSlot slot, String moduleId) {
        if (player.isSpectator()) {
            return false;
        }
        if (!MechModuleCatalog.isValidForSlot(slot, moduleId)) {
            return false;
        }
        MechHangarData hangar = getHangar(player);
        if (!hangar.isUnlocked(moduleId)) {
            return false;
        }
        boolean changed = !moduleId.equals(hangar.getLoadout().getModule(slot));
        hangar.getLoadout().setModule(slot, moduleId);
        hangar.getLoadout().recalculateStats();
        hangar.setAssembled(true);

        MinecraftServer server = player.getServer();
        ArtilianMechEntity active = server == null ? null : findActiveMech(
                server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
        if (active != null && canCustomizeOrDock(player, active)) {
            active.applyLoadout(hangar.getLoadout());
        }
        if (changed) {
            playLatch(player.serverLevel(), player.position());
            if (active != null && active.level() instanceof ServerLevel mechLevel) {
                ArtilianVfx.spawnRing(mechLevel, ArtilianParticles.TROPHY_GLINT.get(), active.position(), 2.4, 16, 1.0);
            }
        }
        syncToPlayer(player);
        return true;
    }

    public static boolean tryUnlockTier(ServerPlayer player, String chassisId, String powerCoreId, boolean autoEquip) {
        if (player.isSpectator()) {
            return false;
        }
        if (!MechModuleCatalog.isValidForSlot(MechSlot.CHASSIS, chassisId)
                || !MechModuleCatalog.isValidForSlot(MechSlot.POWER_CORE, powerCoreId)) {
            return false;
        }
        MechHangarData hangar = getHangar(player);
        if (hangar.isUnlocked(chassisId) && hangar.isUnlocked(powerCoreId)) {
            player.displayClientMessage(Component.translatable("message.artilian.mech.tier_already_unlocked"), true);
            return false;
        }

        hangar.unlockModule(chassisId);
        hangar.unlockModule(powerCoreId);
        hangar.setAssembled(true);

        if (autoEquip) {
            hangar.getLoadout().setModule(MechSlot.CHASSIS, chassisId);
            hangar.getLoadout().setModule(MechSlot.POWER_CORE, powerCoreId);
            hangar.getLoadout().recalculateStats();
            hangar.getLoadout().setIntegrity(hangar.getLoadout().getMaxIntegrity());
            hangar.getLoadout().setEnergy(hangar.getLoadout().getMaxEnergy());

            MinecraftServer server = player.getServer();
            if (server != null) {
                ArtilianMechEntity active = findActiveMech(
                        server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
                if (active != null && canCustomizeOrDock(player, active)) {
                    active.applyLoadout(hangar.getLoadout());
                }
            }
        }

        ServerLevel level = player.serverLevel();
        ArtilianVfx.playSound(level, player.getX(), player.getY() + 1.0, player.getZ(),
                ArtilianSounds.CHESTER_UPGRADE.get(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.9F, 1.15F);
        ArtilianVfx.spawnSpiral(level, ArtilianParticles.TROPHY_GLINT.get(), player.position(), 1.5, 2.2, 20);

        ProgressionService.onMechTierUnlocked(player, chassisId);
        grantEarnedParts(player);
        syncToPlayer(player);
        player.displayClientMessage(Component.translatable(
                "message.artilian.mech.tier_unlocked",
                Component.translatable(MechModuleCatalog.displayKey(chassisId))), true);
        return true;
    }

    /** Switch for the red-proof of earned parts. */
    public static boolean isEarningPartsEnabled() {
        return true;
    }

    /**
     * Unlocks every part whose Upgrade Kit the player has used or whose realm they have reached, and tells them
     * which ones are new. Safe to call at any time: it never locks anything.
     */
    public static boolean grantEarnedParts(ServerPlayer player) {
        if (!isEarningPartsEnabled()) {
            return false;
        }
        MechHangarData hangar = getHangar(player);
        List<Component> newParts = new ArrayList<>();
        for (MechPartSource source : MechPartSource.values()) {
            if (!hasEarned(player, hangar, source)) {
                continue;
            }
            for (String part : source.parts()) {
                if (hangar.unlockModule(part)) {
                    Component name = Component.translatable(MechModuleCatalog.displayKey(part));
                    // "Eye Realm" alone does not sound like a part.
                    newParts.add(MechModuleCatalog.isValidForSlot(MechSlot.PAINT, part)
                            ? Component.translatable("message.artilian.mech.paint_name", name)
                            : name);
                }
            }
        }
        if (newParts.isEmpty()) {
            return false;
        }
        player.displayClientMessage(Component.translatable("message.artilian.mech.parts_earned",
                ComponentUtils.formatList(newParts, Component.literal(", "))).withStyle(ChatFormatting.GOLD), false);
        return true;
    }

    private static boolean hasEarned(ServerPlayer player, MechHangarData hangar, MechPartSource source) {
        if (source.kitChassisId() != null) {
            return hangar.isUnlocked(source.kitChassisId());
        }
        return source.advancementId() == null || ProgressionService.hasMilestone(player, source.advancementId());
    }

    public static boolean trySetCoopShared(ServerPlayer player, boolean shared) {
        if (player.isSpectator()) {
            return false;
        }
        MechHangarData hangar = getHangar(player);
        hangar.getLoadout().setCoopShared(shared);

        MinecraftServer server = player.getServer();
        if (server != null) {
            ArtilianMechEntity active = findActiveMech(
                    server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
            if (active != null && canCustomizeOrDock(player, active)) {
                active.setCoopShared(shared);
            }
        }
        syncToPlayer(player);
        return true;
    }

    private static void playLatch(ServerLevel level, Vec3 pos) {
        ArtilianVfx.playSound(level, pos.x, pos.y + 1.0, pos.z,
                ArtilianSounds.MECH_LATCH.get(), SoundEvents.PISTON_EXTEND,
                SoundSource.PLAYERS, 0.9F, 1.0F);
    }

    private static void playPowerDown(ArtilianMechEntity mech) {
        if (mech.level() instanceof ServerLevel level) {
            ArtilianVfx.playSound(level, mech.getX(), mech.getY() + 1.0, mech.getZ(),
                    ArtilianSounds.MECH_POWER_DOWN.get(), SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.PLAYERS, 0.9F, 1.0F);
            ArtilianVfx.spawnRing(level, ArtilianParticles.STARLIGHT_SPARK.get(), mech.position(), 2.6, 20, 0.5);
        }
    }

    public static void syncToPlayer(ServerPlayer player) {
        MechHangarData hangar = getHangar(player);
        MinecraftServer server = player.getServer();
        if (server != null && hangar.isDeployed()) {
            ArtilianMechEntity active = findActiveMech(
                    server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
            if (active == null) {
                hangar.setDeployed(false);
                hangar.setActiveEntityUuid(null);
            }
        }
        if (player.connection == null || !player.connection.hasChannel(MechHangarSyncPayload.TYPE)) {
            return;
        }
        PacketDistributor.sendToPlayer(player, MechHangarSyncPayload.fromData(hangar));
    }
}
