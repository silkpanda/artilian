package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server piloting input packet while riding an {@link ArtilianMechEntity}.
 */
public record MechPilotInputPayload(int entityId, boolean jump, boolean descend, boolean boost)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MechPilotInputPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("mech_pilot_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MechPilotInputPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MechPilotInputPayload::entityId,
                    ByteBufCodecs.BOOL,
                    MechPilotInputPayload::jump,
                    ByteBufCodecs.BOOL,
                    MechPilotInputPayload::descend,
                    ByteBufCodecs.BOOL,
                    MechPilotInputPayload::boost,
                    MechPilotInputPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MechPilotInputPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.getVehicle() instanceof ArtilianMechEntity mech
                    && mech.getId() == payload.entityId()
                    && mech.getControllingPassenger() == player) {
                mech.setPilotControls(payload.jump(), payload.descend(), payload.boost());
            }
        });
    }
}
