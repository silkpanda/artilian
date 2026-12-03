package com.silkpanda.artilian.bestiary;

import com.silkpanda.artilian.pet.ArtilianPetEntity;
import com.silkpanda.artilian.pet.PetDragonEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Server-authoritative Bestiary & Pet-Dex discovery service.
 */
public final class BestiaryService {
    public static final double SCAN_RADIUS = 24.0;
    public static final double BOSS_CREDIT_RADIUS = 48.0;
    public static final double DRAGON_HATCH_CREDIT_RADIUS = 16.0;

    private BestiaryService() {}

    /** Control gate for red-proof testing of automatic Bestiary discovery. */
    public static boolean isAutoDiscoveryEnabled() {
        return true;
    }

    /** Records a discovery or mastery upgrade for {@code player} and notifies/syncs on upgrade. */
    public static boolean recordDiscovery(ServerPlayer player, ResourceLocation entityTypeId, DiscoveryStatus status) {
        if (!isAutoDiscoveryEnabled()) {
            return false;
        }
        BestiaryCatalog.Entry entry = BestiaryCatalog.byId(entityTypeId).orElse(null);
        if (entry == null) {
            return false;
        }
        boolean upgraded = BestiaryData.get(player).record(entityTypeId, status);
        if (!upgraded) {
            return false;
        }
        syncToPlayer(player);
        if (status.isMastered()) {
            player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.65F, 1.25F);
            player.displayClientMessage(
                    Component.translatable("message.artilian.bestiary.mastered", Component.translatable(entry.nameKey()))
                            .withStyle(ChatFormatting.GOLD),
                    true);
        } else {
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.55F, 1.35F);
            player.displayClientMessage(
                    Component.translatable("message.artilian.bestiary.discovered", Component.translatable(entry.nameKey()))
                            .withStyle(ChatFormatting.AQUA),
                    true);
        }
        return true;
    }

    /** Scans living entities within 24 blocks of {@code player} and marks cataloged creatures as SEEN. */
    public static void scanNearbyCreatures(ServerPlayer player) {
        if (!isAutoDiscoveryEnabled() || player.isSpectator()) {
            return;
        }
        List<LivingEntity> nearby = player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(SCAN_RADIUS),
                entity -> entity.isAlive() && !entity.isSpectator());
        for (LivingEntity entity : nearby) {
            BestiaryCatalog.byEntityType(entity.getType()).ifPresent(entry ->
                    recordDiscovery(player, entry.id(), DiscoveryStatus.SEEN));
        }
    }

    public static void onPetBefriendedOrFed(ServerPlayer player, ArtilianPetEntity pet) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType());
        recordDiscovery(player, id, DiscoveryStatus.SEEN);
    }

    public static void onPetCaptured(ServerPlayer player, ArtilianPetEntity pet) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType());
        recordDiscovery(player, id, DiscoveryStatus.MASTERED);
    }

    public static void onDragonHatched(
            ServerLevel level, BlockPos pos, @Nullable Player hatcher, PetDragonEntity dragonling) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(dragonling.getType());
        if (hatcher instanceof ServerPlayer sp) {
            recordDiscovery(sp, id, DiscoveryStatus.SEEN);
        }
        double maxDistSqr = DRAGON_HATCH_CREDIT_RADIUS * DRAGON_HATCH_CREDIT_RADIUS;
        for (ServerPlayer nearby : level.players()) {
            if (nearby != hatcher
                    && nearby.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= maxDistSqr) {
                recordDiscovery(nearby, id, DiscoveryStatus.SEEN);
            }
        }
    }

    public static void onEntityDefeated(@Nullable ServerPlayer killer, LivingEntity victim) {
        BestiaryCatalog.Entry entry = BestiaryCatalog.byEntityType(victim.getType()).orElse(null);
        if (entry == null) {
            return;
        }
        if (entry.category() == BestiaryCategory.BOSSES && victim.level() instanceof ServerLevel sl) {
            if (killer != null) {
                recordDiscovery(killer, entry.id(), DiscoveryStatus.MASTERED);
            }
            double maxDistSqr = BOSS_CREDIT_RADIUS * BOSS_CREDIT_RADIUS;
            for (ServerPlayer nearby : sl.players()) {
                if (nearby != killer && !nearby.isSpectator() && nearby.distanceToSqr(victim) <= maxDistSqr) {
                    recordDiscovery(nearby, entry.id(), DiscoveryStatus.MASTERED);
                }
            }
            return;
        }
        if (killer != null) {
            DiscoveryStatus status = entry.isPet() ? DiscoveryStatus.SEEN : DiscoveryStatus.MASTERED;
            recordDiscovery(killer, entry.id(), status);
        }
    }

    /** Sends the player's Bestiary state to the client when a real network channel is present. */
    public static void syncToPlayer(ServerPlayer player) {
        if (player.connection == null
                || player.connection.getConnection().channel() == null
                || !player.connection.hasChannel(BestiarySyncPayload.TYPE)) {
            return;
        }
        Map<ResourceLocation, DiscoveryStatus> snapshot = BestiaryData.get(player).snapshot();
        List<BestiarySyncPayload.EntryState> list = new ArrayList<>(snapshot.size());
        for (Map.Entry<ResourceLocation, DiscoveryStatus> entry : snapshot.entrySet()) {
            list.add(new BestiarySyncPayload.EntryState(entry.getKey(), entry.getValue().ordinal()));
        }
        PacketDistributor.sendToPlayer(player, new BestiarySyncPayload(list));
    }
}
