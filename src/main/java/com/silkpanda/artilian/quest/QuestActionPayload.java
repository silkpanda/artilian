package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server action for claiming a completed quest reward or swapping a quest slot.
 * All validation is enforced server-side in {@link QuestBoardService}.
 */
public record QuestActionPayload(int actionOrdinal, int slotIndex, long instanceId) implements CustomPacketPayload {
    public static final int ACTION_CLAIM = 0;
    public static final int ACTION_REFRESH = 1;

    public static final CustomPacketPayload.Type<QuestActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("quest_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    QuestActionPayload::actionOrdinal,
                    ByteBufCodecs.VAR_INT,
                    QuestActionPayload::slotIndex,
                    ByteBufCodecs.VAR_LONG,
                    QuestActionPayload::instanceId,
                    QuestActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(QuestActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (payload.actionOrdinal() == ACTION_CLAIM) {
                QuestBoardService.tryClaimReward(player, payload.slotIndex(), payload.instanceId());
            } else if (payload.actionOrdinal() == ACTION_REFRESH) {
                QuestBoardService.tryRefreshSlot(player, payload.slotIndex(), payload.instanceId());
            }
        });
    }
}
