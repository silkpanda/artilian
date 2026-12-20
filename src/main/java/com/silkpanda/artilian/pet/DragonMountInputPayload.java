package com.silkpanda.artilian.pet;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server flight input packet (Space = ascend, Descend key = descend) while riding
 * an adult {@link PetDragonEntity}.
 */
public record DragonMountInputPayload(int entityId, boolean ascend, boolean descend) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DragonMountInputPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("dragon_mount_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DragonMountInputPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    DragonMountInputPayload::entityId,
                    ByteBufCodecs.BOOL,
                    DragonMountInputPayload::ascend,
                    ByteBufCodecs.BOOL,
                    DragonMountInputPayload::descend,
                    DragonMountInputPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(DragonMountInputPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.getVehicle() instanceof PetDragonEntity dragon
                    && dragon.getId() == payload.entityId()
                    && dragon.getControllingPassenger() == player
                    && dragon.isAdultMount()) {
                dragon.setFlightControls(payload.ascend(), payload.descend());
            }
        });
    }
}
