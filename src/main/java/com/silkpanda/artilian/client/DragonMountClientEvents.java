package com.silkpanda.artilian.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.pet.DragonMountInputPayload;
import com.silkpanda.artilian.pet.PetDragonEntity;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Client keybinding and flight-input sync for Phase 8 Stage 3 rideable adult dragon mounts.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class DragonMountClientEvents {
    public static final KeyMapping KEY_DRAGON_DESCEND = new KeyMapping(
            "key.artilian.dragon_descend",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.artilian");

    private static int lastEntityId = -1;
    private static boolean lastAscend = false;
    private static boolean lastDescend = false;

    private DragonMountClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            lastEntityId = -1;
            return;
        }
        if (player.getVehicle() instanceof PetDragonEntity dragon && dragon.isAdultMount()) {
            boolean ascend = mc.options.keyJump.isDown();
            boolean descend = KEY_DRAGON_DESCEND.isDown();
            int id = dragon.getId();
            if (dragon.getControllingPassenger() == player) {
                // This client moves the dragon, so its own copy needs the keys; the packet only tells the server.
                dragon.setFlightControls(ascend, descend);
            }
            if (id != lastEntityId || ascend != lastAscend || descend != lastDescend || player.tickCount % 4 == 0) {
                lastEntityId = id;
                lastAscend = ascend;
                lastDescend = descend;
                PacketDistributor.sendToServer(new DragonMountInputPayload(id, ascend, descend));
            }
        } else {
            lastEntityId = -1;
            lastAscend = false;
            lastDescend = false;
        }
    }
}
