package com.silkpanda.artilian.bestiary;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Server-to-client sync of the player's Bestiary & Pet-Dex discovery statuses.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record BestiarySyncPayload(List<EntryState> entries) implements CustomPacketPayload {
    public record EntryState(ResourceLocation id, int statusOrdinal) {
        public static final StreamCodec<RegistryFriendlyByteBuf, EntryState> STREAM_CODEC =
                StreamCodec.composite(
                        ResourceLocation.STREAM_CODEC,
                        EntryState::id,
                        ByteBufCodecs.VAR_INT,
                        EntryState::statusOrdinal,
                        EntryState::new);
    }

    public static final CustomPacketPayload.Type<BestiarySyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("bestiary_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BestiarySyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    EntryState.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    BestiarySyncPayload::entries,
                    BestiarySyncPayload::new);

    private static volatile Consumer<Map<ResourceLocation, DiscoveryStatus>> clientHandler = map -> {};

    public static void setClientHandler(Consumer<Map<ResourceLocation, DiscoveryStatus>> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(BestiarySyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Map<ResourceLocation, DiscoveryStatus> map = new LinkedHashMap<>();
            for (EntryState state : payload.entries()) {
                DiscoveryStatus status = DiscoveryStatus.fromOrdinal(state.statusOrdinal());
                if (status.isDiscovered()) {
                    map.put(state.id(), status);
                }
            }
            clientHandler.accept(Map.copyOf(map));
        });
    }
}
