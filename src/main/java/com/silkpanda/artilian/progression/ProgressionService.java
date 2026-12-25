package com.silkpanda.artilian.progression;

import com.silkpanda.artilian.gear.ArtilianArmorItem;
import com.silkpanda.artilian.mech.MechTiers;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.registry.ArtilianEntities;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-authoritative progression service backed by vanilla {@code PlayerAdvancements}.
 * Handles custom milestone triggers (pet capture, bond leveling, dragon hatching, full armor sets)
 * and builds snapshots for the Field Guide Progression Tracker.
 */
public final class ProgressionService {
    private static final List<String> ARMOR_SET_NAMES = List.of(
            "sunsteel", "starlight", "prismatic", "dragonscale", "watcherglass", "twin_star");

    private ProgressionService() {}

    /** Control gate for red-proof testing of custom advancement granting. */
    public static boolean isAdvancementGrantingEnabled() {
        return true;
    }

    /** Awards all remaining criteria for {@code advancementId} if not already completed. */
    public static boolean grantMilestone(ServerPlayer player, ResourceLocation advancementId) {
        if (!isAdvancementGrantingEnabled() || player.getServer() == null) {
            return false;
        }
        AdvancementHolder holder = player.getServer().getAdvancements().get(advancementId);
        if (holder == null) {
            return false;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (progress.isDone()) {
            return false;
        }
        List<String> remaining = new ArrayList<>();
        progress.getRemainingCriteria().forEach(remaining::add);
        boolean awardedAny = false;
        for (String criterion : remaining) {
            if (player.getAdvancements().award(holder, criterion)) {
                awardedAny = true;
            }
        }
        return awardedAny;
    }

    public static boolean hasMilestone(ServerPlayer player, ResourceLocation advancementId) {
        if (player.getServer() == null) {
            return false;
        }
        AdvancementHolder holder = player.getServer().getAdvancements().get(advancementId);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** Collects the player's current completion snapshot across all 20 Artilian milestones. */
    public static ProgressionSnapshot collectSnapshot(ServerPlayer player) {
        if (player.getServer() == null) {
            return ProgressionSnapshot.EMPTY;
        }
        Set<ResourceLocation> completedIds = new LinkedHashSet<>();
        for (ArtilianAdvancements.Milestone milestone : ArtilianAdvancements.all()) {
            AdvancementHolder holder = player.getServer().getAdvancements().get(milestone.id());
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) {
                completedIds.add(milestone.id());
            }
        }
        return ProgressionSnapshot.fromCompletedIds(completedIds);
    }

    /** Sends the latest progression snapshot to the client when a real network connection is present. */
    public static void syncToPlayer(ServerPlayer player) {
        if (player.connection == null
                || player.connection.getConnection().channel() == null
                || !player.connection.hasChannel(ProgressionSyncPayload.TYPE)) {
            return;
        }
        ProgressionSnapshot snapshot = collectSnapshot(player);
        PacketDistributor.sendToPlayer(player, new ProgressionSyncPayload(List.copyOf(snapshot.completedIds())));
    }

    public static void onPetCaptured(ServerPlayer player, ArtilianPetEntity pet) {
        grantMilestone(player, ArtilianAdvancements.FIRST_PET);
        if (pet.getType() == ArtilianEntities.BLINKY.get()) {
            grantMilestone(player, ArtilianAdvancements.BLINKY_FRIEND);
        }
    }

    public static void onPetProgressed(ServerPlayer player, int level, int friendship) {
        if (level >= 5 || friendship >= 50) {
            grantMilestone(player, ArtilianAdvancements.SOULBOUND_BUDDY);
        }
    }

    public static void onDragonHatched(ServerLevel level, BlockPos pos, @Nullable Player hatcher) {
        if (hatcher instanceof ServerPlayer sp) {
            grantMilestone(sp, ArtilianAdvancements.DRAGON_HATCHER);
        }
        for (ServerPlayer nearby : level.players()) {
            if (nearby != hatcher && nearby.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 256.0) {
                grantMilestone(nearby, ArtilianAdvancements.DRAGON_HATCHER);
            }
        }
    }

    public static void checkFullArmorSet(ServerPlayer player) {
        for (String setName : ARMOR_SET_NAMES) {
            if (ArtilianArmorItem.hasFullSet(player, setName)) {
                grantMilestone(player, ArtilianAdvancements.ARMOR_SET_HERO);
                return;
            }
        }
    }

    public static void onMechDeployed(ServerPlayer player) {
        grantMilestone(player, ArtilianAdvancements.MECH_ENGINEER);
    }

    public static void onMechCoPilotBoarded(ServerPlayer player) {
        grantMilestone(player, ArtilianAdvancements.COPILOT_BUDDIES);
    }

    public static void onMechTierUnlocked(ServerPlayer player, String chassisId) {
        if (MechTiers.CHASSIS_TWIN_STAR.equals(chassisId)) {
            grantMilestone(player, ArtilianAdvancements.TWIN_STAR_TITAN);
        }
    }
}
