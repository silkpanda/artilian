package com.silkpanda.artilian.locator;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Server-to-client sync of co-op player locator entries.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record PlayerLocatorSyncPayload(List<PlayerLocatorEntry> entries) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerLocatorSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("player_locator_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerLocatorSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    PlayerLocatorEntry.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    PlayerLocatorSyncPayload::entries,
                    PlayerLocatorSyncPayload::new
            );

    private static volatile Consumer<List<PlayerLocatorEntry>> clientHandler = entries -> {};

    public static void setClientHandler(Consumer<List<PlayerLocatorEntry>> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(PlayerLocatorSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(payload.entries()));
    }
}
