package com.silkpanda.artilian.progression;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Server-to-client sync of completed Artilian advancement IDs.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record ProgressionSyncPayload(List<ResourceLocation> completedIds) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ProgressionSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("progression_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProgressionSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    ProgressionSyncPayload::completedIds,
                    ProgressionSyncPayload::new
            );

    private static volatile Consumer<ProgressionSnapshot> clientHandler = snapshot -> {};

    public static void setClientHandler(Consumer<ProgressionSnapshot> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(ProgressionSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(
                ProgressionSnapshot.fromCompletedIds(new LinkedHashSet<>(payload.completedIds()))));
    }
}
