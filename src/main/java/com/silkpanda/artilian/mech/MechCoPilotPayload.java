package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload for Phase 10 Stage 4 shoulder Pet Co-Pilot actions
 * (board nearest tamed pet, trigger perched signature ability, or dismount).
 */
public record MechCoPilotPayload(int entityId, int action) implements CustomPacketPayload {
    public static final int ACTION_BOARD_OR_STRIKE = 0;
    public static final int ACTION_DISMOUNT = 1;

    public static final CustomPacketPayload.Type<MechCoPilotPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("mech_copilot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MechCoPilotPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MechCoPilotPayload::entityId,
                    ByteBufCodecs.VAR_INT,
                    MechCoPilotPayload::action,
                    MechCoPilotPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MechCoPilotPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.getVehicle() instanceof ArtilianMechEntity mech) || mech.getId() != payload.entityId()) {
                return;
            }
            if (payload.action() == ACTION_DISMOUNT) {
                MechCoPilotService.tryDismountCoPilot(player, mech);
            } else if (payload.action() == ACTION_BOARD_OR_STRIKE) {
                if (mech.getCoPilotPet() == null) {
                    MechCoPilotService.tryBoardNearestPet(player, mech);
                } else {
                    MechCoPilotService.tryTriggerCoPilotSignature(player, mech, false);
                }
            }
        });
    }
}
