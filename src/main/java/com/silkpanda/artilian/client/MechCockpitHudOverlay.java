package com.silkpanda.artilian.client;

import com.silkpanda.artilian.mech.ArtilianMechEntity;
import com.silkpanda.artilian.mech.MechMobility;
import com.silkpanda.artilian.mech.MechModuleCatalog;
import com.silkpanda.artilian.mech.MechSlot;
import com.silkpanda.artilian.mech.MechTiers;
import com.silkpanda.artilian.pet.ArtilianPetEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Bottom-left Mech Cockpit HUD showing Integrity, Energy, and active Mobility Module
 * without overlapping Boss/Locator bars, Hotbar, or Mana/ArmorSet overlays.
 */
public final class MechCockpitHudOverlay {
    private static final int PANEL_WIDTH = 156;
    private static final int PANEL_HEIGHT = 76;

    private static final int COLOR_PANEL_BG = 0xEE2B2338;
    private static final int COLOR_TRACK_BG = 0xFF3A2F4D;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_TEXT = 0xFFFFF6D6;

    private static final int INTEGRITY_GOOD = 0xFF4CD964;
    private static final int INTEGRITY_MID = 0xFFFF9F38;
    private static final int INTEGRITY_LOW = 0xFFFF4D5A;
    private static final int ENERGY_START = 0xFF38D9C0;
    private static final int ENERGY_END = 0xFF47B8FF;

    private MechCockpitHudOverlay() {}

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.options.hideGui || player == null || player.isSpectator()) {
            return;
        }
        if (!(player.getVehicle() instanceof ArtilianMechEntity mech)) {
            return;
        }

        int screenHeight = graphics.guiHeight();
        int x = 10;
        int y = screenHeight - PANEL_HEIGHT - 10;

        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, COLOR_PANEL_BG);
        graphics.renderOutline(x, y, PANEL_WIDTH, PANEL_HEIGHT, COLOR_BORDER);
        graphics.fill(x, y, x + 2, y + 2, COLOR_RIVET);
        graphics.fill(x + PANEL_WIDTH - 2, y, x + PANEL_WIDTH, y + 2, COLOR_RIVET);
        graphics.fill(x, y + PANEL_HEIGHT - 2, x + 2, y + PANEL_HEIGHT, COLOR_RIVET);
        graphics.fill(x + PANEL_WIDTH - 2, y + PANEL_HEIGHT - 2, x + PANEL_WIDTH, y + PANEL_HEIGHT, COLOR_RIVET);

        Font font = mc.font;
        String chassisId = mech.getModule(MechSlot.CHASSIS);
        String legsId = mech.getModule(MechSlot.LEGS);
        Component chassisName = Component.translatable(MechModuleCatalog.displayKey(chassisId));
        graphics.drawString(font, chassisName, x + 6, y + 4, MechTiers.accentColorFor(chassisId), true);

        String badgeKey = switch (legsId) {
            case MechMobility.LEGS_HOVER_JETS -> "hud.artilian.mech.status_hover";
            case MechMobility.LEGS_AQUA_TREADS -> "hud.artilian.mech.status_aqua";
            case MechMobility.LEGS_STOMP_STRIDERS -> "hud.artilian.mech.status_stomp";
            default -> null;
        };
        if (badgeKey != null) {
            Component badge = Component.translatable(badgeKey);
            int badgeColor = switch (legsId) {
                case MechMobility.LEGS_HOVER_JETS -> mech.isHovering() ? 0xFF7DF9FF : 0xFF38D9C0;
                case MechMobility.LEGS_AQUA_TREADS -> 0xFF47B8FF;
                default -> COLOR_RIVET;
            };
            int bw = font.width(badge);
            graphics.drawString(font, badge, x + PANEL_WIDTH - bw - 6, y + 4, badgeColor, true);
        }

        int barX = x + 6;
        int barW = PANEL_WIDTH - 12;

        // Integrity Bar
        float maxHp = Math.max(1.0F, mech.getMaxHealth());
        float hpRatio = Mth.clamp(mech.getHealth() / maxHp, 0.0F, 1.0F);
        int hpColor = hpRatio < 0.30F ? INTEGRITY_LOW : (hpRatio < 0.65F ? INTEGRITY_MID : INTEGRITY_GOOD);
        int hpY = y + 15;
        drawBar(graphics, font, barX, hpY, barW, 11, hpRatio, hpColor, hpColor,
                Component.translatable("hud.artilian.mech.integrity",
                        Math.round(mech.getHealth()), Math.round(maxHp)));

        // Energy Bar
        float maxEn = Math.max(1.0F, mech.getMaxEnergy());
        float enRatio = Mth.clamp(mech.getEnergy() / maxEn, 0.0F, 1.0F);
        int enY = y + 29;
        drawBar(graphics, font, barX, enY, barW, 11, enRatio, ENERGY_START, ENERGY_END,
                Component.translatable("hud.artilian.mech.energy",
                        Math.round(mech.getEnergy()), Math.round(maxEn)));

        // Equipped Left & Right Arm Modules
        Component leftArmName = Component.translatable(MechModuleCatalog.displayKey(mech.getModule(MechSlot.LEFT_ARM)));
        Component rightArmName = Component.translatable(MechModuleCatalog.displayKey(mech.getModule(MechSlot.RIGHT_ARM)));
        graphics.drawString(font, Component.translatable("hud.artilian.mech.left_arm", leftArmName),
                barX, y + 43, COLOR_TEXT, true);
        graphics.drawString(font, Component.translatable("hud.artilian.mech.right_arm", rightArmName),
                barX, y + 53, 0xFFB4A9C8, true);

        // Shoulder Pet Co-Pilot status row
        ArtilianPetEntity coPilot = mech.getCoPilotPet();
        if (coPilot != null) {
            graphics.drawString(font,
                    Component.translatable("hud.artilian.mech.copilot_active", coPilot.getDisplayName()),
                    barX, y + 64, 0xFF38D9C0, true);
        } else {
            graphics.drawString(font,
                    Component.translatable("hud.artilian.mech.copilot_empty"),
                    barX, y + 64, 0xFFB4A9C8, true);
        }
    }

    private static void drawBar(
            GuiGraphics graphics,
            Font font,
            int x,
            int y,
            int w,
            int h,
            float ratio,
            int colorStart,
            int colorEnd,
            Component label) {
        graphics.fill(x, y, x + w, y + h, COLOR_TRACK_BG);
        graphics.renderOutline(x, y, w, h, COLOR_BORDER);
        int innerW = w - 2;
        int fillW = Math.round(innerW * ratio);
        if (fillW > 0) {
            if (colorStart == colorEnd) {
                graphics.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, colorStart);
            } else {
                for (int px = 0; px < fillW; px++) {
                    float t = innerW <= 1 ? 0.0F : (float) px / (float) (innerW - 1);
                    graphics.fill(x + 1 + px, y + 1, x + 2 + px, y + h - 1, lerpColor(colorStart, colorEnd, t));
                }
            }
        }
        graphics.drawCenteredString(font, label, x + w / 2, y + 2, COLOR_TEXT);
    }

    private static int lerpColor(int start, int end, float t) {
        int r1 = (start >> 16) & 0xFF;
        int g1 = (start >> 8) & 0xFF;
        int b1 = start & 0xFF;
        int r2 = (end >> 16) & 0xFF;
        int g2 = (end >> 8) & 0xFF;
        int b2 = end & 0xFF;
        int r = Math.round(Mth.lerp(t, r1, r2));
        int g = Math.round(Mth.lerp(t, g1, g2));
        int b = Math.round(Mth.lerp(t, b1, b2));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
