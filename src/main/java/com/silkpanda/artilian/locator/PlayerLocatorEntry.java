package com.silkpanda.artilian.locator;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/**
 * Immutable snapshot of another online player's location for the co-op locator bar.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record PlayerLocatorEntry(
        UUID playerId,
        String displayName,
        ResourceLocation dimensionId,
        double x,
        double y,
        double z) {

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerLocatorEntry> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, PlayerLocatorEntry::playerId,
            ByteBufCodecs.STRING_UTF8, PlayerLocatorEntry::displayName,
            ResourceLocation.STREAM_CODEC, PlayerLocatorEntry::dimensionId,
            ByteBufCodecs.DOUBLE, PlayerLocatorEntry::x,
            ByteBufCodecs.DOUBLE, PlayerLocatorEntry::y,
            ByteBufCodecs.DOUBLE, PlayerLocatorEntry::z,
            PlayerLocatorEntry::new
    );
}
