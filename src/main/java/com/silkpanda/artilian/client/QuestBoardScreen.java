package com.silkpanda.artilian.client;

import com.silkpanda.artilian.quest.QuestActionPayload;
import com.silkpanda.artilian.quest.QuestBoardSavedData;
import com.silkpanda.artilian.quest.QuestBoardSyncPayload.SlotSnapshot;
import com.silkpanda.artilian.quest.QuestCatalog;
import com.silkpanda.artilian.quest.QuestDefinition;
import com.silkpanda.artilian.quest.QuestReward;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Kid-friendly Co-op Quest Board screen showing 3 shared world bounties, progress bars,
 * reward icons with tooltips, and Claim / Swap actions.
 */
public class QuestBoardScreen extends Screen {
    private static final int PANEL_WIDTH = 312;
    private static final int PANEL_HEIGHT = 206;
    private static final int CARD_HEIGHT = 48;
    private static final int CARD_GAP = 5;

    private static final int COLOR_CANVAS = 0xF22B2338;
    private static final int COLOR_CARD = 0xFF3A2F4D;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_TEAL = 0xFF38D9C0;
    private static final int COLOR_TEXT = 0xFFFFF6D6;
    private static final int COLOR_MUTED = 0xFFB4A9C8;
    private static final int COLOR_DONE = 0xFF4CD964;

    private final Button[] slotButtons = new Button[QuestBoardSavedData.SLOT_COUNT];

    public QuestBoardScreen() {
        super(Component.translatable("gui.artilian.quest_board.title"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new QuestBoardScreen());
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        for (int i = 0; i < QuestBoardSavedData.SLOT_COUNT; i++) {
            final int slotIndex = i;
            int cardY = top + 26 + i * (CARD_HEIGHT + CARD_GAP);
            this.slotButtons[i] = this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.artilian.quest_board.swap"),
                    btn -> onSlotAction(slotIndex))
                    .bounds(left + PANEL_WIDTH - 70, cardY + 14, 58, 20)
                    .build());
        }

        int bottomY = top + PANEL_HEIGHT - 24;
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.quest_board.field_guide"),
                btn -> FieldGuideScreen.open())
                .bounds(left + 10, bottomY, 84, 18)
                .build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.field_guide.done"),
                btn -> this.onClose())
                .bounds(left + PANEL_WIDTH - 64, bottomY, 54, 18)
                .build());

        syncButtons();
    }

    private void onSlotAction(int slotIndex) {
        List<SlotSnapshot> slots = QuestBoardClientCache.slots();
        if (slotIndex < 0 || slotIndex >= slots.size()) {
            return;
        }
        SlotSnapshot snap = slots.get(slotIndex);
        int action = snap.canClaim() ? QuestActionPayload.ACTION_CLAIM : QuestActionPayload.ACTION_REFRESH;
        PacketDistributor.sendToServer(new QuestActionPayload(action, snap.slotIndex(), snap.instanceId()));
    }

    private void syncButtons() {
        List<SlotSnapshot> slots = QuestBoardClientCache.slots();
        for (int i = 0; i < QuestBoardSavedData.SLOT_COUNT; i++) {
            Button btn = this.slotButtons[i];
            if (btn == null) {
                continue;
            }
            if (i >= slots.size()) {
                btn.active = false;
                btn.setMessage(Component.literal("..."));
                continue;
            }
            SlotSnapshot snap = slots.get(i);
            btn.active = true;
            if (snap.canClaim()) {
                btn.setMessage(Component.translatable("gui.artilian.quest_board.claim"));
            } else if (snap.isCompleted()) {
                btn.setMessage(Component.translatable("gui.artilian.quest_board.next"));
            } else {
                btn.setMessage(Component.translatable("gui.artilian.quest_board.swap"));
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        syncButtons();
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        // Arcane outer frame & rivets
        graphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, COLOR_BORDER);
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, COLOR_CANVAS);
        drawRivet(graphics, left + 4, top + 4);
        drawRivet(graphics, left + PANEL_WIDTH - 7, top + 4);
        drawRivet(graphics, left + 4, top + PANEL_HEIGHT - 7);
        drawRivet(graphics, left + PANEL_WIDTH - 7, top + PANEL_HEIGHT - 7);

        // Header
        graphics.drawString(this.font, this.title, left + 14, top + 8, COLOR_TEXT, false);
        Component completedLabel = Component.translatable(
                "gui.artilian.quest_board.completed_count",
                QuestBoardClientCache.totalCompletedCount());
        int labelW = this.font.width(completedLabel);
        graphics.drawString(this.font, completedLabel, left + PANEL_WIDTH - 14 - labelW, top + 8, COLOR_TEAL, false);

        // Cards
        List<SlotSnapshot> slots = QuestBoardClientCache.slots();
        ItemStack hoveredStack = ItemStack.EMPTY;
        for (int i = 0; i < QuestBoardSavedData.SLOT_COUNT; i++) {
            int cardX = left + 10;
            int cardY = top + 26 + i * (CARD_HEIGHT + CARD_GAP);
            int cardW = PANEL_WIDTH - 20;

            graphics.fill(cardX - 1, cardY - 1, cardX + cardW + 1, cardY + CARD_HEIGHT + 1, COLOR_BORDER);
            graphics.fill(cardX, cardY, cardX + cardW, cardY + CARD_HEIGHT, COLOR_CARD);

            if (i >= slots.size()) {
                graphics.drawString(this.font, Component.translatable("gui.artilian.quest_board.loading"),
                        cardX + 10, cardY + 19, COLOR_MUTED, false);
                continue;
            }

            SlotSnapshot snap = slots.get(i);
            QuestDefinition def = QuestCatalog.byId(snap.questId());
            if (def == null) {
                continue;
            }

            // Icon
            ItemStack iconStack = new ItemStack(def.iconItem().get());
            graphics.renderItem(iconStack, cardX + 6, cardY + 7);

            // Title & category tag
            int textX = cardX + 28;
            int titleColor = snap.isCompleted() ? COLOR_DONE : COLOR_TEXT;
            graphics.drawString(this.font, Component.translatable(def.titleKey()), textX, cardY + 5, titleColor, false);

            Component catLabel = Component.translatable(def.category().translationKey());
            int catX = textX + this.font.width(Component.translatable(def.titleKey())) + 6;
            if (catX + this.font.width(catLabel) < cardX + cardW - 68) {
                graphics.drawString(this.font, catLabel, catX, cardY + 5, def.category().color(), false);
            }

            // Description
            graphics.drawString(this.font, Component.translatable(def.descriptionKey()),
                    textX, cardY + 16, COLOR_MUTED, false);

            // Progress bar
            int barX = textX;
            int barY = cardY + 29;
            int barW = 108;
            int barH = 10;
            graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF20192B);
            int filledW = snap.targetCount() > 0
                    ? Math.min(barW, (int) Math.round((double) snap.progress() / snap.targetCount() * barW))
                    : 0;
            int barColor = snap.isCompleted() ? COLOR_DONE : COLOR_TEAL;
            if (filledW > 0) {
                graphics.fill(barX + 1, barY + 1, barX + filledW - 1, barY + barH - 1, barColor);
            }
            String progText = snap.progress() + "/" + snap.targetCount();
            graphics.drawString(this.font, progText, barX + barW + 5, barY + 1, COLOR_TEXT, false);

            // Reward icons
            int rewardX = barX + barW + 34;
            int rewardY = cardY + 26;
            for (QuestReward reward : def.rewards()) {
                ItemStack stack = reward.createStack();
                graphics.renderItem(stack, rewardX, rewardY);
                graphics.renderItemDecorations(this.font, stack, rewardX, rewardY);
                if (mouseX >= rewardX && mouseX < rewardX + 16 && mouseY >= rewardY && mouseY < rewardY + 16) {
                    hoveredStack = stack;
                }
                rewardX += 18;
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        if (!hoveredStack.isEmpty()) {
            graphics.renderTooltip(this.font, hoveredStack, mouseX, mouseY);
        }
    }

    private static void drawRivet(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 3, y + 3, COLOR_RIVET);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
