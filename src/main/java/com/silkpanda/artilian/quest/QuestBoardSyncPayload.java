package com.silkpanda.artilian.quest;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Server-to-client sync of the shared Co-op Quest Board slots and per-viewer claim state.
 * Must stay free of {@code net.minecraft.client.*} imports so dedicated servers load safely.
 */
public record QuestBoardSyncPayload(List<SlotSnapshot> slots, int totalCompletedCount) implements CustomPacketPayload {
    public static final QuestBoardSyncPayload EMPTY = new QuestBoardSyncPayload(List.of(), 0);

    public record SlotSnapshot(
            int slotIndex,
            long instanceId,
            ResourceLocation questId,
            int progress,
            int targetCount,
            boolean claimedByViewer
    ) {
        public static final StreamCodec<RegistryFriendlyByteBuf, SlotSnapshot> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT,
                        SlotSnapshot::slotIndex,
                        ByteBufCodecs.VAR_LONG,
                        SlotSnapshot::instanceId,
                        ResourceLocation.STREAM_CODEC,
                        SlotSnapshot::questId,
                        ByteBufCodecs.VAR_INT,
                        SlotSnapshot::progress,
                        ByteBufCodecs.VAR_INT,
                        SlotSnapshot::targetCount,
                        ByteBufCodecs.BOOL,
                        SlotSnapshot::claimedByViewer,
                        SlotSnapshot::new);

        public boolean isCompleted() {
            return this.progress >= this.targetCount;
        }

        public boolean canClaim() {
            return isCompleted() && !this.claimedByViewer;
        }
    }

    public static final CustomPacketPayload.Type<QuestBoardSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("quest_board_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuestBoardSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    SlotSnapshot.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    QuestBoardSyncPayload::slots,
                    ByteBufCodecs.VAR_INT,
                    QuestBoardSyncPayload::totalCompletedCount,
                    QuestBoardSyncPayload::new);

    private static volatile Consumer<QuestBoardSyncPayload> clientHandler = payload -> {};

    public static void setClientHandler(Consumer<QuestBoardSyncPayload> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(QuestBoardSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(payload));
    }
}
