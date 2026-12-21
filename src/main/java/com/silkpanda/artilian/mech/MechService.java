package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.registry.ArtilianAttachments;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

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
        MinecraftServer server = mech.getServer();
        UUID ownerUuid = mech.getOwnerUuid();
        if (server != null && ownerUuid != null) {
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerUuid);
            if (owner != null) {
                MechHangarData hangar = getHangar(owner);
                mech.writeToLoadout(hangar.getLoadout());
                hangar.getLoadout().setIntegrity(1.0F);
                hangar.setAssembled(true);
                hangar.setDeployed(false);
                hangar.setActiveEntityUuid(null);
                hangar.setActiveDimensionId(null);
                syncToPlayer(owner);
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
        hangar.getLoadout().setModule(slot, moduleId);
        hangar.setAssembled(true);

        MinecraftServer server = player.getServer();
        if (server != null) {
            ArtilianMechEntity active = findActiveMech(
                    server, hangar.getActiveEntityUuid(), hangar.getMechId(), player.getUUID());
            if (active != null && canCustomizeOrDock(player, active)) {
                active.applyLoadout(hangar.getLoadout());
            }
        }
        syncToPlayer(player);
        return true;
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
