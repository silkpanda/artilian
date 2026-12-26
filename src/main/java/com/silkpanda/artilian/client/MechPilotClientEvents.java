package com.silkpanda.artilian.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechArmFirePayload;
import com.silkpanda.artilian.mech.MechCoPilotPayload;
import com.silkpanda.artilian.mech.MechPilotInputPayload;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Client piloting keybinding, auto-zoomed 3rd-person camera, and input sync for Phase 10 Stage 2.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class MechPilotClientEvents {
    public static final KeyMapping KEY_MECH_DESCEND = new KeyMapping(
            "key.artilian.mech_descend",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "key.categories.artilian");
    public static final KeyMapping KEY_MECH_LEFT_ARM = new KeyMapping(
            "key.artilian.mech_left_arm",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.artilian");
    public static final KeyMapping KEY_MECH_RIGHT_ARM = new KeyMapping(
            "key.artilian.mech_right_arm",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F,
            "key.categories.artilian");
    public static final KeyMapping KEY_MECH_COPILOT = new KeyMapping(
            "key.artilian.mech_copilot",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.artilian");

    public static final float MECH_CAMERA_DISTANCE = 14.5F;

    private static int lastEntityId = -1;
    private static boolean lastJump = false;
    private static boolean lastDescend = false;
    private static boolean lastBoost = false;
    private static boolean wasPiloting = false;
    @Nullable
    private static CameraType previousCameraType = null;

    private MechPilotClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            resetState();
            return;
        }
        if (player.getVehicle() instanceof ArtilianMechEntity mech) {
            if (!wasPiloting) {
                previousCameraType = mc.options.getCameraType();
                if (previousCameraType == CameraType.FIRST_PERSON) {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
                wasPiloting = true;
            }
            boolean jump = mc.options.keyJump.isDown();
            boolean descend = KEY_MECH_DESCEND.isDown();
            boolean boost = mc.options.keySprint.isDown();
            int id = mech.getId();
            if (mech.getControllingPassenger() == player) {
                // This client moves the mech, so its own copy needs the keys; the packet only tells the server.
                mech.setPilotControls(jump, descend, boost);
            }
            if (id != lastEntityId || jump != lastJump || descend != lastDescend || boost != lastBoost
                    || player.tickCount % 4 == 0) {
                lastEntityId = id;
                lastJump = jump;
                lastDescend = descend;
                lastBoost = boost;
                PacketDistributor.sendToServer(new MechPilotInputPayload(id, jump, descend, boost));
            }
            while (KEY_MECH_LEFT_ARM.consumeClick()) {
                PacketDistributor.sendToServer(new MechArmFirePayload(id, false));
            }
            while (KEY_MECH_RIGHT_ARM.consumeClick()) {
                PacketDistributor.sendToServer(new MechArmFirePayload(id, true));
            }
            while (KEY_MECH_COPILOT.consumeClick()) {
                int action = KEY_MECH_DESCEND.isDown()
                        ? MechCoPilotPayload.ACTION_DISMOUNT
                        : MechCoPilotPayload.ACTION_BOARD_OR_STRIKE;
                PacketDistributor.sendToServer(new MechCoPilotPayload(id, action));
            }
        } else if (wasPiloting) {
            if (previousCameraType != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                mc.options.setCameraType(previousCameraType);
            }
            resetState();
        }
    }

    @SubscribeEvent
    public static void onCalculateCameraDistance(CalculateDetachedCameraDistanceEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null && player.getVehicle() instanceof ArtilianMechEntity) {
            event.setDistance(Math.max(event.getDistance(), MECH_CAMERA_DISTANCE));
        }
    }

    private static void resetState() {
        lastEntityId = -1;
        lastJump = false;
        lastDescend = false;
        lastBoost = false;
        wasPiloting = false;
        previousCameraType = null;
    }
}
