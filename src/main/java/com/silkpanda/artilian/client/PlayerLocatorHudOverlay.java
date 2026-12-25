package com.silkpanda.artilian.client;

import com.silkpanda.artilian.ArtilianMod;
import com.silkpanda.artilian.config.ArtilianConfig;
import com.silkpanda.artilian.locator.PlayerLocatorEntry;
import com.silkpanda.artilian.locator.PlayerLocatorMath;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Bedrock-style top-center co-op player locator bar styled in the {@code DESIGN.md} palette.
 * Auto-hides in singleplayer (when no other players are online) and shifts down smoothly
 * below any active vanilla boss bars.
 */
@EventBusSubscriber(modid = ArtilianMod.MODID, value = Dist.CLIENT)
public final class PlayerLocatorHudOverlay {
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 14;
    private static final int FACE_SIZE = 8;

    private static final int COLOR_PANEL_BG = 0xEE2B2338;
    private static final int COLOR_TRACK_BG = 0xFF3A2F4D;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_CENTER_TICK = 0x88B4A9C8;
    private static final int COLOR_CARDINAL = 0xFFB4A9C8;
    private static final int COLOR_TEXT = 0xFFFFF6D6;

    private static final int[] PLAYER_FRAME_PALETTE = {
            0xFF38D9C0, // Starlight Teal
            0xFFFF9F38, // Sunsteel Gold
            0xFFD946EF, // Twilight Magenta
            0xFF4CD964, // Canopy Green
            0xFF47B8FF, // Arcane Blue
            0xFFFF4D5A  // Ember Coral
    };

    private static final String[] CARDINALS = {"S", "W", "N", "E"};
    private static final float[] CARDINAL_YAWS = {0.0F, 90.0F, 180.0F, -90.0F};

    private static int visibleBossBars;

    private PlayerLocatorHudOverlay() {}

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        visibleBossBars = 0;
    }

    @SubscribeEvent
    public static void onBossBarProgress(CustomizeGuiOverlayEvent.BossEventProgress event) {
        visibleBossBars++;
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PlayerLocatorClientCache.clear();
    }

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.options.hideGui || player == null || !ArtilianConfig.isPlayerLocatorEnabled()) {
            return;
        }

        List<PlayerLocatorEntry> entries = PlayerLocatorClientCache.getEntries();
        if (entries.isEmpty()) {
            return;
        }

        ResourceLocation viewerDim = player.level().dimension().location();
        List<PlayerLocatorEntry> sameDim = new ArrayList<>();
        List<PlayerLocatorEntry> otherDim = new ArrayList<>();
        for (PlayerLocatorEntry entry : entries) {
            if (entry.dimensionId().equals(viewerDim)) {
                sameDim.add(entry);
            } else {
                otherDim.add(entry);
            }
        }

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int barY = visibleBossBars == 0 ? 6 : Math.min(12 + visibleBossBars * 19, screenHeight / 3 + 4);
        Font font = minecraft.font;
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        double viewerX = player.getX();
        double viewerY = player.getY();
        double viewerZ = player.getZ();
        float viewerYaw = player.getViewYRot(partialTick);

        if (!sameDim.isEmpty()) {
            int barX = (screenWidth - BAR_WIDTH) / 2;
            renderCompassBar(guiGraphics, font, barX, barY, viewerYaw);
            for (PlayerLocatorEntry entry : sameDim) {
                renderSameDimensionMarker(guiGraphics, minecraft, font, barX, barY, viewerX, viewerY, viewerZ, viewerYaw, entry);
            }
        }

        if (!otherDim.isEmpty()) {
            int badgeRowY = sameDim.isEmpty() ? barY : barY + BAR_HEIGHT + 13;
            renderCrossDimensionBadges(guiGraphics, minecraft, font, screenWidth, badgeRowY, otherDim);
        }
    }

    private static void renderCompassBar(GuiGraphics guiGraphics, Font font, int barX, int barY, float viewerYaw) {
        guiGraphics.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, COLOR_PANEL_BG);
        guiGraphics.renderOutline(barX, barY, BAR_WIDTH, BAR_HEIGHT, COLOR_BORDER);
        guiGraphics.fill(barX, barY, barX + 1, barY + 1, COLOR_RIVET);
        guiGraphics.fill(barX + BAR_WIDTH - 1, barY, barX + BAR_WIDTH, barY + 1, COLOR_RIVET);
        guiGraphics.fill(barX, barY + BAR_HEIGHT - 1, barX + 1, barY + BAR_HEIGHT, COLOR_RIVET);
        guiGraphics.fill(barX + BAR_WIDTH - 1, barY + BAR_HEIGHT - 1, barX + BAR_WIDTH, barY + BAR_HEIGHT, COLOR_RIVET);

        int innerX = barX + 1;
        int innerY = barY + 1;
        int innerWidth = BAR_WIDTH - 2;
        int innerHeight = BAR_HEIGHT - 2;
        guiGraphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, COLOR_TRACK_BG);

        int centerX = barX + BAR_WIDTH / 2;
        guiGraphics.fill(centerX, innerY + 1, centerX + 1, innerY + innerHeight - 1, COLOR_CENTER_TICK);

        int usableHalf = (BAR_WIDTH - 16) / 2;
        for (int i = 0; i < CARDINALS.length; i++) {
            double diff = Mth.wrapDegrees(CARDINAL_YAWS[i] - viewerYaw);
            if (Math.abs(diff) <= PlayerLocatorMath.MAX_ARC_DEGREES) {
                int tickX = centerX + (int) Math.round((diff / PlayerLocatorMath.MAX_ARC_DEGREES) * usableHalf);
                guiGraphics.drawCenteredString(font, CARDINALS[i], tickX, barY + 3, COLOR_CARDINAL);
            }
        }
    }

    private static void renderSameDimensionMarker(
            GuiGraphics guiGraphics,
            Minecraft minecraft,
            Font font,
            int barX,
            int barY,
            double viewerX,
            double viewerY,
            double viewerZ,
            float viewerYaw,
            PlayerLocatorEntry entry) {
        double relAngle = PlayerLocatorMath.relativeBearingDegrees(viewerX, viewerZ, viewerYaw, entry.x(), entry.z());
        double clampedAngle = Mth.clamp(relAngle, -PlayerLocatorMath.MAX_ARC_DEGREES, PlayerLocatorMath.MAX_ARC_DEGREES);
        int centerX = barX + BAR_WIDTH / 2;
        int usableHalf = (BAR_WIDTH - 18) / 2;
        int markerX = centerX + (int) Math.round((clampedAngle / PlayerLocatorMath.MAX_ARC_DEGREES) * usableHalf);
        int frameX = markerX - 5;
        int frameY = barY + 2;

        int frameColor = accentColorFor(entry.playerId());
        guiGraphics.fill(frameX, frameY, frameX + 10, frameY + 10, frameColor);
        PlayerSkin skin = resolveSkin(minecraft, entry.playerId());
        PlayerFaceRenderer.draw(guiGraphics, skin, frameX + 1, frameY + 1, FACE_SIZE);

        if (relAngle < -PlayerLocatorMath.MAX_ARC_DEGREES) {
            guiGraphics.drawString(font, "<", barX + 3, barY + 3, COLOR_RIVET, true);
        } else if (relAngle > PlayerLocatorMath.MAX_ARC_DEGREES) {
            guiGraphics.drawString(font, ">", barX + BAR_WIDTH - 8, barY + 3, COLOR_RIVET, true);
        }

        double distBlocks = PlayerLocatorMath.distance3DBlocks(
                entry.x() - viewerX, entry.y() - viewerY, entry.z() - viewerZ);
        int elev = PlayerLocatorMath.elevationSign(viewerY, entry.y());
        String distText = formatDistance(distBlocks).getString();
        if (elev > 0) {
            distText = distText + " \u25B2";
        } else if (elev < 0) {
            distText = distText + " \u25BC";
        }

        guiGraphics.pose().pushPose();
        float scale = 0.75F;
        guiGraphics.pose().scale(scale, scale, 1.0F);
        int scaledX = Math.round(markerX / scale);
        int scaledY = Math.round((barY + BAR_HEIGHT + 2) / scale);
        guiGraphics.drawCenteredString(font, distText, scaledX, scaledY, COLOR_TEXT);
        guiGraphics.pose().popPose();
    }

    private static void renderCrossDimensionBadges(
            GuiGraphics guiGraphics,
            Minecraft minecraft,
            Font font,
            int screenWidth,
            int rowY,
            List<PlayerLocatorEntry> otherDim) {
        int gap = 4;
        int badgeHeight = 12;
        int[] widths = new int[otherDim.size()];
        Component[] labels = new Component[otherDim.size()];
        int totalWidth = 0;

        for (int i = 0; i < otherDim.size(); i++) {
            PlayerLocatorEntry entry = otherDim.get(i);
            Component dimName = formatDimensionName(entry.dimensionId());
            Component label = Component.literal(entry.displayName() + " \u2022 ").append(dimName);
            labels[i] = label;
            widths[i] = 16 + font.width(label) + 6;
            totalWidth += widths[i];
            if (i > 0) {
                totalWidth += gap;
            }
        }

        int cursorX = (screenWidth - totalWidth) / 2;
        for (int i = 0; i < otherDim.size(); i++) {
            PlayerLocatorEntry entry = otherDim.get(i);
            int w = widths[i];
            int dimColor = dimensionColor(entry.dimensionId());
            guiGraphics.fill(cursorX, rowY, cursorX + w, rowY + badgeHeight, COLOR_PANEL_BG);
            guiGraphics.renderOutline(cursorX, rowY, w, badgeHeight, dimColor);
            guiGraphics.fill(cursorX + 1, rowY + 1, cursorX + 3, rowY + badgeHeight - 1, dimColor);

            PlayerSkin skin = resolveSkin(minecraft, entry.playerId());
            PlayerFaceRenderer.draw(guiGraphics, skin, cursorX + 5, rowY + 2, FACE_SIZE);
            guiGraphics.drawString(font, labels[i], cursorX + 15, rowY + 2, COLOR_TEXT, true);
            cursorX += w + gap;
        }
    }

    private static PlayerSkin resolveSkin(Minecraft minecraft, UUID playerId) {
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            PlayerInfo info = connection.getPlayerInfo(playerId);
            if (info != null) {
                return info.getSkin();
            }
        }
        return DefaultPlayerSkin.get(playerId);
    }

    private static int accentColorFor(UUID playerId) {
        int idx = Math.floorMod(playerId.hashCode(), PLAYER_FRAME_PALETTE.length);
        return PLAYER_FRAME_PALETTE[idx];
    }

    private static Component formatDistance(double blocks) {
        if (blocks >= 1000.0) {
            return Component.translatable("hud.artilian.locator.distance_km",
                    String.format(Locale.ROOT, "%.1f", blocks / 1000.0));
        }
        return Component.translatable("hud.artilian.locator.distance_m", Math.round(blocks));
    }

    private static Component formatDimensionName(ResourceLocation dimId) {
        if (dimId.getNamespace().equals("minecraft") || dimId.getNamespace().equals(ArtilianMod.MODID)) {
            String path = dimId.getPath();
            if (path.equals("overworld") || path.equals("the_nether") || path.equals("the_end")
                    || path.equals("eye_realm") || path.equals("dragon_jungle") || path.equals("third_realm")) {
                return Component.translatable("hud.artilian.locator.dim." + path);
            }
        }
        String[] parts = dimId.getPath().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return Component.literal(sb.toString());
    }

    private static int dimensionColor(ResourceLocation dimId) {
        return switch (dimId.getPath()) {
            case "overworld" -> 0xFF38D9C0;
            case "the_nether" -> 0xFFFF4D5A;
            case "the_end" -> 0xFF9C5CFF;
            case "eye_realm" -> 0xFFD946EF;
            case "dragon_jungle" -> 0xFF22C55E;
            case "third_realm" -> 0xFFFF9F38;
            default -> COLOR_BORDER;
        };
    }
}
