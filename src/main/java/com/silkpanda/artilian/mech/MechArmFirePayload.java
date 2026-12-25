package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload to fire the Mech's equipped Left or Right Arm module.
 */
public record MechArmFirePayload(int entityId, boolean rightArm) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MechArmFirePayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("mech_arm_fire"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MechArmFirePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MechArmFirePayload::entityId,
                    ByteBufCodecs.BOOL,
                    MechArmFirePayload::rightArm,
                    MechArmFirePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MechArmFirePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.getVehicle() instanceof ArtilianMechEntity mech
                    && mech.getId() == payload.entityId()
                    && mech.getControllingPassenger() == player) {
                MechArmModules.fireArm(mech, player, payload.rightArm());
            }
        });
    }
}
