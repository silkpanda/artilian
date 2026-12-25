package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server action from {@code MechBayScreen} to equip a module, toggle co-op share,
 * or deploy/fold the player's Mech Suit. All validation is enforced server-side in {@link MechService}.
 */
public record MechActionPayload(int actionOrdinal, int slotOrdinal, String moduleId, boolean flag)
        implements CustomPacketPayload {

    public static final int ACTION_EQUIP_MODULE = 0;
    public static final int ACTION_SET_COOP_SHARE = 1;
    public static final int ACTION_TOGGLE_DEPLOY = 2;

    public static final CustomPacketPayload.Type<MechActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("mech_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MechActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MechActionPayload::actionOrdinal,
                    ByteBufCodecs.VAR_INT,
                    MechActionPayload::slotOrdinal,
                    ByteBufCodecs.STRING_UTF8,
                    MechActionPayload::moduleId,
                    ByteBufCodecs.BOOL,
                    MechActionPayload::flag,
                    MechActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MechActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            switch (payload.actionOrdinal()) {
                case ACTION_EQUIP_MODULE -> {
                    MechSlot slot = MechSlot.byOrdinal(payload.slotOrdinal());
                    if (slot != null) {
                        MechService.tryEquipModule(player, slot, payload.moduleId());
                    }
                }
                case ACTION_SET_COOP_SHARE -> MechService.trySetCoopShared(player, payload.flag());
                case ACTION_TOGGLE_DEPLOY -> MechService.toggleDeployOrFold(player);
                default -> {}
            }
        });
    }
}
