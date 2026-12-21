package com.silkpanda.artilian.client;

import com.silkpanda.artilian.mana.ArtilianWandItem;
import com.silkpanda.artilian.mana.ManaData;
import com.silkpanda.artilian.mana.WandSpell;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Compact, kid-readable Mana bar rendered above the right side of the hotbar using the
 * {@code DESIGN.md} arcane palette (#2B2338 / #3A2F4D / #6A5A8C / #47B8FF -> #9C5CFF).
 */
public final class ManaHudOverlay {
    private static final int BAR_WIDTH = 81;
    private static final int BAR_HEIGHT = 11;

    private static final int COLOR_PANEL_BG = 0xEE2B2338;
    private static final int COLOR_TRACK_BG = 0xFF3A2F4D;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_BORDER_AFFORDABLE = 0xFF7DF9FF;
    private static final int COLOR_BORDER_LOW_MANA = 0xFFFF4D5A;
    private static final int COLOR_CORNER_RIVET = 0xFFFF9F38;
    private static final int COLOR_PIP_ACTIVE = 0xFF7DF9FF;
    private static final int COLOR_TEXT = 0xFFFFF6D6;

    private static final int GRADIENT_START = 0xFF47B8FF;
    private static final int GRADIENT_END = 0xFF9C5CFF;
    private static final int HIGHLIGHT_TOP = 0x997DF9FF;
    private static final int SHADOW_BOTTOM = 0x55181024;

    private static float displayedRatio = 1.0F;

    private ManaHudOverlay() {}

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.options.hideGui || player == null || player.isSpectator()) {
            return;
        }

        ManaData data = ManaData.get(player);
        int mana = data.getMana();
        int maxMana = Math.max(1, data.getMaxMana());
        WandSpell heldSpell = getHeldSpell(player);
        boolean affordable = heldSpell == null || mana >= heldSpell.manaCost();
        int borderColor = heldSpell == null
                ? COLOR_BORDER
                : (affordable ? COLOR_BORDER_AFFORDABLE : COLOR_BORDER_LOW_MANA);

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int x = screenWidth / 2 + 10;
        int y;
        if (player.isCreative()) {
            y = screenHeight - 36;
        } else {
            y = screenHeight - 52;
            boolean hasAirBar = player.getAirSupply() < player.getMaxAirSupply();
            boolean hasMountHealth = player.getVehicle() instanceof LivingEntity;
            if (hasAirBar || hasMountHealth) {
                y -= 10;
            }
        }

        // Outer slate backing & arcane trim border with Sunsteel gold corner rivets
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_PANEL_BG);
        guiGraphics.renderOutline(x, y, BAR_WIDTH, BAR_HEIGHT, borderColor);
        guiGraphics.fill(x, y, x + 1, y + 1, COLOR_CORNER_RIVET);
        guiGraphics.fill(x + BAR_WIDTH - 1, y, x + BAR_WIDTH, y + 1, COLOR_CORNER_RIVET);
        guiGraphics.fill(x, y + BAR_HEIGHT - 1, x + 1, y + BAR_HEIGHT, COLOR_CORNER_RIVET);
        guiGraphics.fill(x + BAR_WIDTH - 1, y + BAR_HEIGHT - 1, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_CORNER_RIVET);

        int innerX = x + 1;
        int innerY = y + 1;
        int innerWidth = BAR_WIDTH - 2;
        int innerHeight = BAR_HEIGHT - 2;
        guiGraphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, COLOR_TRACK_BG);

        float targetRatio = Mth.clamp((float) mana / (float) maxMana, 0.0F, 1.0F);
        float dt = Math.max(0.05F, deltaTracker.getGameTimeDeltaTicks() * 0.25F);
        displayedRatio = Mth.lerp(Math.min(1.0F, dt), displayedRatio, targetRatio);
        if (Math.abs(displayedRatio - targetRatio) < 0.005F) {
            displayedRatio = targetRatio;
        }
        int fillWidth = Math.round(innerWidth * displayedRatio);
        if (fillWidth > 0) {
            for (int px = 0; px < fillWidth; px++) {
                float t = innerWidth <= 1 ? 0.0F : (float) px / (float) (innerWidth - 1);
                int colColor = lerpColor(GRADIENT_START, GRADIENT_END, t);
                guiGraphics.fill(innerX + px, innerY, innerX + px + 1, innerY + innerHeight, colColor);
            }
            guiGraphics.fill(innerX, innerY, innerX + fillWidth, innerY + 1, HIGHLIGHT_TOP);
            guiGraphics.fill(innerX, innerY + innerHeight - 1, innerX + fillWidth, innerY + innerHeight, SHADOW_BOTTOM);
        }

        if (heldSpell != null && heldSpell.manaCost() > 0 && heldSpell.manaCost() <= maxMana) {
            int notchX = innerX + Mth.clamp(Math.round(innerWidth * ((float) heldSpell.manaCost() / (float) maxMana)), 1, innerWidth - 1);
            int notchColor = affordable ? 0xCCFFF6D6 : 0xCCFF4D5A;
            guiGraphics.fill(notchX, innerY, notchX + 1, innerY + innerHeight, notchColor);
        }

        int crystalUpgrades = data.getCrystalUpgrades();
        if (crystalUpgrades > 0) {
            int spacing = BAR_WIDTH / (ManaData.MAX_CRYSTAL_UPGRADES + 1);
            for (int i = 0; i < crystalUpgrades; i++) {
                int pipX = x + spacing * (i + 1) - 1;
                guiGraphics.fill(pipX, y - 1, pipX + 3, y + 1, COLOR_PIP_ACTIVE);
            }
        }

        Font font = minecraft.font;
        if (heldSpell != null) {
            String costText = "-" + heldSpell.manaCost();
            int costColor = affordable ? COLOR_BORDER_AFFORDABLE : COLOR_BORDER_LOW_MANA;
            int costX = x + BAR_WIDTH - font.width(costText);
            guiGraphics.drawString(font, costText, costX, y - 9, costColor, true);
        }
        Component label = Component.translatable("hud.artilian.mana", mana, maxMana);
        guiGraphics.drawCenteredString(font, label, x + BAR_WIDTH / 2, y + 2, COLOR_TEXT);
    }

    private static @Nullable WandSpell getHeldSpell(LocalPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof ArtilianWandItem wand) {
            return wand.getSpell();
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof ArtilianWandItem wand) {
            return wand.getSpell();
        }
        return null;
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
