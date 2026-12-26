package com.silkpanda.artilian.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Base for screens that draw their own panel: widget drawing that keeps the panel sharp, and text that fits its box. */
abstract class PanelScreen extends Screen {
    private static final int LINE_HEIGHT = 10;
    private static final float MIN_TEXT_SCALE = 0.5F;
    private static final float TEXT_SCALE_STEP = 0.05F;

    protected PanelScreen(Component title) {
        super(title);
    }

    /**
     * Draws buttons on top of the panel. Use this instead of {@code super.render}, which draws the blurred
     * background a second time and leaves everything already drawn blurry and dark.
     */
    protected void renderWidgets(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    protected float textHeight(Component text, int width, float scale) {
        return this.font.split(text, (int) (width / scale)).size() * LINE_HEIGHT * scale;
    }

    protected static float shrink(float scale) {
        return Math.max(MIN_TEXT_SCALE, scale - TEXT_SCALE_STEP);
    }

    protected static boolean canShrink(float scale) {
        return scale > MIN_TEXT_SCALE;
    }

    /** Draws wrapped text and returns the y position just below it. */
    protected float drawWrapped(
            GuiGraphics graphics, Component text, float x, float y, int width, int color, float scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        int lineY = 0;
        for (FormattedCharSequence line : this.font.split(text, (int) (width / scale))) {
            graphics.drawString(this.font, line, 0, lineY, color, false);
            lineY += LINE_HEIGHT;
        }
        graphics.pose().popPose();
        return y + lineY * scale;
    }

    /** Draws wrapped text at full size, or smaller if it would not fit in {@code maxHeight}. */
    protected void drawFitted(
            GuiGraphics graphics, Component text, int x, int y, int width, int maxHeight, int color) {
        float scale = 1.0F;
        while (textHeight(text, width, scale) > maxHeight && canShrink(scale)) {
            scale = shrink(scale);
        }
        drawWrapped(graphics, text, x, y, width, color, scale);
    }
}
