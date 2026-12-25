package com.silkpanda.artilian.client;

import com.silkpanda.artilian.gear.ArtilianArmorItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/**
 * Compact HUD badge rendered immediately above {@link ManaHudOverlay} whenever the player wears
 * at least 2 pieces of an Artilian armor set, showing the active set tier ({@code 2/4}–{@code 4/4}).
 */
public final class ArmorSetHudOverlay {
    private static final int BADGE_WIDTH = 81;
    private static final int BADGE_HEIGHT = 11;
    private static final int COLOR_PANEL_BG = 0xEE2B2338;
    private static final int COLOR_TEXT = 0xFFFFF6D6;

    private record SetBadgeSpec(String id, String langKey, int accentColor) {}

    // Ordered highest tier first so ties prefer the higher tier.
    private static final SetBadgeSpec[] SETS = new SetBadgeSpec[] {
            new SetBadgeSpec("twin_star", "hud.artilian.armor_set.twin_star", 0xFFFACC15),
            new SetBadgeSpec("dragonscale", "hud.artilian.armor_set.dragonscale", 0xFF22C55E),
            new SetBadgeSpec("watcherglass", "hud.artilian.armor_set.watcherglass", 0xFF7DF9FF),
            new SetBadgeSpec("prismatic", "hud.artilian.armor_set.prismatic", 0xFFD946EF),
            new SetBadgeSpec("starlight", "hud.artilian.armor_set.starlight", 0xFF38D9C0),
            new SetBadgeSpec("sunsteel", "hud.artilian.armor_set.sunsteel", 0xFFFF9F38)
    };

    private ArmorSetHudOverlay() {}

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.options.hideGui || player == null || player.isSpectator()) {
            return;
        }

        SetBadgeSpec activeSpec = null;
        int bestCount = 1;
        for (SetBadgeSpec spec : SETS) {
            int count = ArtilianArmorItem.countSetPieces(player, spec.id());
            if (count > bestCount) {
                bestCount = count;
                activeSpec = spec;
            }
        }
        if (activeSpec == null) {
            return;
        }

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int x = screenWidth / 2 + 10;
        int manaY;
        if (player.isCreative()) {
            manaY = screenHeight - 36;
        } else {
            manaY = screenHeight - 52;
            boolean hasAirBar = player.getAirSupply() < player.getMaxAirSupply();
            boolean hasMountHealth = player.getVehicle() instanceof LivingEntity;
            if (hasAirBar || hasMountHealth) {
                manaY -= 10;
            }
        }
        int y = manaY - 13;

        guiGraphics.fill(x, y, x + BADGE_WIDTH, y + BADGE_HEIGHT, COLOR_PANEL_BG);
        guiGraphics.renderOutline(x, y, BADGE_WIDTH, BADGE_HEIGHT, activeSpec.accentColor());
        guiGraphics.fill(x + 1, y + 1, x + 3, y + BADGE_HEIGHT - 1, activeSpec.accentColor());

        Font font = minecraft.font;
        Component label = Component.translatable(activeSpec.langKey(), bestCount);
        guiGraphics.drawCenteredString(font, label, x + BADGE_WIDTH / 2 + 1, y + 2, COLOR_TEXT);
    }
}
