package com.silkpanda.artilian.mech;

import com.silkpanda.artilian.ArtilianMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Server-to-client sync of the local player's {@link MechHangarData}.
 */
public record MechHangarSyncPayload(
        boolean assembled,
        boolean deployed,
        boolean coopShared,
        float integrity,
        float maxIntegrity,
        float energy,
        float maxEnergy,
        Map<MechSlot, String> slots,
        List<String> unlockedModules
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MechHangarSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ArtilianMod.id("mech_hangar_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MechHangarSyncPayload> STREAM_CODEC =
            StreamCodec.of(MechHangarSyncPayload::encode, MechHangarSyncPayload::decode);

    private static volatile Consumer<MechHangarSyncPayload> clientHandler = payload -> {};

    public static void setClientHandler(Consumer<MechHangarSyncPayload> handler) {
        clientHandler = Objects.requireNonNull(handler, "handler");
    }

    private static void encode(RegistryFriendlyByteBuf buf, MechHangarSyncPayload payload) {
        buf.writeBoolean(payload.assembled);
        buf.writeBoolean(payload.deployed);
        buf.writeBoolean(payload.coopShared);
        buf.writeFloat(payload.integrity);
        buf.writeFloat(payload.maxIntegrity);
        buf.writeFloat(payload.energy);
        buf.writeFloat(payload.maxEnergy);
        for (MechSlot slot : MechSlot.values()) {
            buf.writeUtf(payload.slots.getOrDefault(slot, slot.defaultModuleId()));
        }
        buf.writeVarInt(payload.unlockedModules.size());
        for (String id : payload.unlockedModules) {
            buf.writeUtf(id);
        }
    }

    private static MechHangarSyncPayload decode(RegistryFriendlyByteBuf buf) {
        boolean assembled = buf.readBoolean();
        boolean deployed = buf.readBoolean();
        boolean coopShared = buf.readBoolean();
        float integrity = buf.readFloat();
        float maxIntegrity = buf.readFloat();
        float energy = buf.readFloat();
        float maxEnergy = buf.readFloat();
        Map<MechSlot, String> slots = new EnumMap<>(MechSlot.class);
        for (MechSlot slot : MechSlot.values()) {
            slots.put(slot, buf.readUtf());
        }
        int unlockedCount = Math.max(0, Math.min(256, buf.readVarInt()));
        List<String> unlocked = new ArrayList<>(unlockedCount);
        for (int i = 0; i < unlockedCount; i++) {
            unlocked.add(buf.readUtf());
        }
        return new MechHangarSyncPayload(
                assembled, deployed, coopShared, integrity, maxIntegrity, energy, maxEnergy,
                Map.copyOf(slots), List.copyOf(unlocked));
    }

    public static MechHangarSyncPayload fromData(MechHangarData data) {
        MechLoadout loadout = data.getLoadout();
        Map<MechSlot, String> slotMap = new EnumMap<>(MechSlot.class);
        for (MechSlot slot : MechSlot.values()) {
            slotMap.put(slot, loadout.getModule(slot));
        }
        return new MechHangarSyncPayload(
                data.isAssembled(),
                data.isDeployed(),
                loadout.isCoopShared(),
                loadout.getIntegrity(),
                loadout.getMaxIntegrity(),
                loadout.getEnergy(),
                loadout.getMaxEnergy(),
                Map.copyOf(slotMap),
                List.copyOf(data.getUnlockedModules()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(MechHangarSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> clientHandler.accept(payload));
    }
}
