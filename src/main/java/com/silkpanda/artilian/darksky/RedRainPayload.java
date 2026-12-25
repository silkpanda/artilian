package com.silkpanda.artilian.darksky;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Tells every player that someone used {@code /artilian redrain}. The random red rain needs no packet.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record RedRainPayload(long start, int length) implements CustomPacketPayload {
    public static final Type<RedRainPayload> TYPE = new Type<>(ArtilianMod.id("red_rain"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RedRainPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, RedRainPayload::start,
            ByteBufCodecs.VAR_INT, RedRainPayload::length,
            RedRainPayload::new);

    private static volatile Consumer<RedRainPayload> clientHandler = payload -> {};

    public static void setClientHandler(Consumer<RedRainPayload> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(RedRainPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(payload));
    }
}
