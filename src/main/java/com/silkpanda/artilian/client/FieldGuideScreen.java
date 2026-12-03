package com.silkpanda.artilian.client;

import com.silkpanda.artilian.guide.FieldGuideContent;
import com.silkpanda.artilian.guide.FieldGuideContent.GuideChapter;
import com.silkpanda.artilian.guide.FieldGuideContent.GuidePage;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.progression.ArtilianAdvancements.Milestone;
import com.silkpanda.artilian.progression.ProgressionSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.Supplier;

/**
 * Illustrated, kid-friendly in-game guidebook screen styled with the {@code DESIGN.md} arcane
 * palette (#2B2338 canvas, #3A2F4D cards, #6A5A8C border, #FF9F38 rivets, #38D9C0 tip accent).
 */
public class FieldGuideScreen extends Screen {
    private static final int PANEL_WIDTH = 320;
    private static final int PANEL_HEIGHT = 212;
    private static final int SIDEBAR_X_OFFSET = 6;
    private static final int SIDEBAR_WIDTH = 104;
    private static final int TAB_HEIGHT = 20;
    private static final int TAB_GAP = 2;

    private static final int PANE_X_OFFSET = 116;
    private static final int PANE_WIDTH = 198;

    private static final int COLOR_CANVAS = 0xF22B2338;
    private static final int COLOR_CARD = 0xFF3A2F4D;
    private static final int COLOR_TAB_HOVER = 0xFF493B61;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_TIP_ACCENT = 0xFF38D9C0;
    private static final int COLOR_TEXT = 0xFFFFF6D6;
    private static final int COLOR_MUTED = 0xFFB4A9C8;
    private static final int COLOR_DONE = 0xFF4CD964;
    private static final int MILESTONES_PER_PAGE = 5;

    private static int lastChapterIndex = 0;
    private static int lastPageIndex = 0;
    private static boolean lastProgressionMode = false;
    private static int lastProgressPageIndex = 0;

    private int chapterIndex;
    private int pageIndex;
    private boolean progressionMode;
    private int progressPageIndex;
    private Button prevButton;
    private Button nextButton;
    private Button modeToggleButton;

    public FieldGuideScreen() {
        super(Component.translatable("gui.artilian.field_guide.title"));
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        this.chapterIndex = Math.max(0, Math.min(lastChapterIndex, chapters.size() - 1));
        List<GuidePage> pages = chapters.get(this.chapterIndex).pages();
        this.pageIndex = Math.max(0, Math.min(lastPageIndex, pages.size() - 1));
        this.progressionMode = lastProgressionMode;
        int maxProgressPages = Math.max(1, (ArtilianAdvancements.all().size() + MILESTONES_PER_PAGE - 1) / MILESTONES_PER_PAGE);
        this.progressPageIndex = Math.max(0, Math.min(lastProgressPageIndex, maxProgressPages - 1));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new FieldGuideScreen());
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int paneX = left + PANE_X_OFFSET;
        int buttonY = top + 186;

        this.prevButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.field_guide.prev"),
                btn -> changePage(-1))
                .bounds(paneX + 4, buttonY, 54, 18)
                .build());

        this.nextButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.field_guide.next"),
                btn -> changePage(1))
                .bounds(paneX + 62, buttonY, 54, 18)
                .build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.field_guide.done"),
                btn -> this.onClose())
                .bounds(paneX + PANE_WIDTH - 56, buttonY, 52, 18)
                .build());

        this.modeToggleButton = this.addRenderableWidget(Button.builder(
                modeToggleLabel(),
                btn -> toggleProgressionMode())
                .bounds(left + PANEL_WIDTH - 96, top + 2, 90, 16)
                .build());

        updateButtonStates();
    }

    private Component modeToggleLabel() {
        if (this.progressionMode) {
            return Component.translatable("gui.artilian.field_guide.guide_tab");
        }
        ProgressionSnapshot snapshot = ProgressionClientCache.get();
        return Component.translatable("gui.artilian.field_guide.progress_tab")
                .append(" (" + snapshot.completedCount() + "/" + snapshot.totalCount() + ")");
    }

    private void toggleProgressionMode() {
        this.progressionMode = !this.progressionMode;
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private int progressPageCount() {
        return Math.max(1, (ArtilianAdvancements.all().size() + MILESTONES_PER_PAGE - 1) / MILESTONES_PER_PAGE);
    }

    private void updateButtonStates() {
        if (this.modeToggleButton != null) {
            this.modeToggleButton.setMessage(modeToggleLabel());
        }
        if (this.progressionMode) {
            if (this.prevButton != null) {
                this.prevButton.active = this.progressPageIndex > 0;
            }
            if (this.nextButton != null) {
                this.nextButton.active = this.progressPageIndex < progressPageCount() - 1;
            }
            return;
        }
        GuideChapter chapter = currentChapter();
        if (this.prevButton != null) {
            this.prevButton.active = this.pageIndex > 0 || this.chapterIndex > 0;
        }
        if (this.nextButton != null) {
            int lastChapter = FieldGuideContent.getChapters().size() - 1;
            this.nextButton.active = this.pageIndex < chapter.pages().size() - 1 || this.chapterIndex < lastChapter;
        }
    }

    private void selectChapter(int index) {
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        if (index < 0 || index >= chapters.size()) {
            return;
        }
        this.progressionMode = false;
        this.chapterIndex = index;
        this.pageIndex = 0;
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private void changePage(int delta) {
        if (this.progressionMode) {
            int nextProgress = this.progressPageIndex + delta;
            if (nextProgress >= 0 && nextProgress < progressPageCount()) {
                this.progressPageIndex = nextProgress;
                savePosition();
                updateButtonStates();
                playPageTurnSound();
            }
            return;
        }
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        GuideChapter chapter = chapters.get(this.chapterIndex);
        int next = this.pageIndex + delta;
        if (next >= 0 && next < chapter.pages().size()) {
            this.pageIndex = next;
        } else if (delta > 0 && this.chapterIndex + 1 < chapters.size()) {
            this.chapterIndex++;
            this.pageIndex = 0;
        } else if (delta < 0 && this.chapterIndex > 0) {
            this.chapterIndex--;
            this.pageIndex = chapters.get(this.chapterIndex).pages().size() - 1;
        } else {
            return;
        }
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private void savePosition() {
        lastChapterIndex = this.chapterIndex;
        lastPageIndex = this.pageIndex;
        lastProgressionMode = this.progressionMode;
        lastProgressPageIndex = this.progressPageIndex;
    }

    private void playPageTurnSound() {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
    }

    private GuideChapter currentChapter() {
        return FieldGuideContent.getChapters().get(this.chapterIndex);
    }

    private GuidePage currentPage() {
        return currentChapter().pages().get(this.pageIndex);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            int tabX = left + SIDEBAR_X_OFFSET;
            int tabStartY = top + 24;
            List<GuideChapter> chapters = FieldGuideContent.getChapters();
            for (int i = 0; i < chapters.size(); i++) {
                int tabY = tabStartY + i * (TAB_HEIGHT + TAB_GAP);
                if (mouseX >= tabX && mouseX < tabX + SIDEBAR_WIDTH && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT) {
                    selectChapter(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            changePage(1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            changePage(-1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            selectChapter(this.chapterIndex + 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            selectChapter(this.chapterIndex - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        // Main outer panel + border + Sunsteel gold corner rivets
        guiGraphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, COLOR_CANVAS);
        guiGraphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, COLOR_BORDER);
        drawCornerRivets(guiGraphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);

        // Top title bar
        guiGraphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 20, COLOR_CARD);
        guiGraphics.fill(left + 1, top + 19, left + PANEL_WIDTH - 1, top + 20, COLOR_BORDER);
        guiGraphics.drawString(this.font, this.title, left + 10, top + 6, COLOR_RIVET, true);

        // Sidebar chapter tabs
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        int tabX = left + SIDEBAR_X_OFFSET;
        int tabStartY = top + 24;
        for (int i = 0; i < chapters.size(); i++) {
            GuideChapter chapter = chapters.get(i);
            int tabY = tabStartY + i * (TAB_HEIGHT + TAB_GAP);
            boolean selected = !this.progressionMode && i == this.chapterIndex;
            boolean hovered = mouseX >= tabX && mouseX < tabX + SIDEBAR_WIDTH
                    && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT;

            int bg = selected ? COLOR_TAB_HOVER : (hovered ? COLOR_CARD : 0xCC241C30);
            int outline = selected ? chapter.accentColor() : COLOR_BORDER;
            guiGraphics.fill(tabX, tabY, tabX + SIDEBAR_WIDTH, tabY + TAB_HEIGHT, bg);
            guiGraphics.renderOutline(tabX, tabY, SIDEBAR_WIDTH, TAB_HEIGHT, outline);
            if (selected) {
                guiGraphics.fill(tabX + 1, tabY + 1, tabX + 4, tabY + TAB_HEIGHT - 1, chapter.accentColor());
            }

            ItemStack icon = new ItemStack(chapter.iconItem().get());
            guiGraphics.renderItem(icon, tabX + 6, tabY + 2);
            guiGraphics.drawString(this.font,
                    Component.translatable(chapter.titleKey()),
                    tabX + 25,
                    tabY + 6,
                    selected ? COLOR_TEXT : COLOR_MUTED,
                    false);
        }

        // Right content pane
        int paneX = left + PANE_X_OFFSET;
        int paneY = top + 24;
        int paneHeight = 182;

        guiGraphics.fill(paneX, paneY, paneX + PANE_WIDTH, paneY + paneHeight, COLOR_CARD);
        guiGraphics.renderOutline(paneX, paneY, PANE_WIDTH, paneHeight, COLOR_BORDER);

        if (this.progressionMode) {
            if (this.modeToggleButton != null) {
                this.modeToggleButton.setMessage(modeToggleLabel());
            }
            List<Component> hoveredTooltip = renderProgressionPane(guiGraphics, paneX, paneY, mouseX, mouseY);
            super.render(guiGraphics, mouseX, mouseY, partialTick);
            if (!hoveredTooltip.isEmpty()) {
                guiGraphics.renderComponentTooltip(this.font, hoveredTooltip, mouseX, mouseY);
            }
            return;
        }

        GuideChapter chapter = currentChapter();
        GuidePage page = currentPage();

        // Page header
        guiGraphics.fill(paneX + 1, paneY + 1, paneX + 4, paneY + 21, chapter.accentColor());
        guiGraphics.drawString(this.font,
                Component.translatable(page.titleKey()),
                paneX + 8,
                paneY + 6,
                COLOR_TEXT,
                true);

        Component pageCounter = Component.translatable(
                "gui.artilian.field_guide.page_counter",
                this.pageIndex + 1,
                chapter.pages().size());
        int counterW = this.font.width(pageCounter);
        guiGraphics.drawString(this.font, pageCounter, paneX + PANE_WIDTH - counterW - 6, paneY + 6, COLOR_MUTED, false);

        // Illustrated item showcase slots
        ItemStack hoveredStack = ItemStack.EMPTY;
        int slotY = paneY + 23;
        int slotX = paneX + 8;
        List<Supplier<Item>> showcase = page.showcaseItems();
        for (int i = 0; i < showcase.size(); i++) {
            int sx = slotX + i * 24;
            boolean slotHovered = mouseX >= sx && mouseX < sx + 20 && mouseY >= slotY && mouseY < slotY + 20;
            guiGraphics.fill(sx, slotY, sx + 20, slotY + 20, 0xFF2B2338);
            guiGraphics.renderOutline(sx, slotY, 20, 20, slotHovered ? COLOR_TIP_ACCENT : COLOR_BORDER);
            ItemStack stack = new ItemStack(showcase.get(i).get());
            guiGraphics.renderItem(stack, sx + 2, slotY + 2);
            if (slotHovered) {
                hoveredStack = stack;
            }
        }

        // Wrapped summary & bullet points
        int textX = paneX + 8;
        int textY = paneY + 48;
        int maxTextWidth = PANE_WIDTH - 16;

        textY = drawWrapped(guiGraphics, Component.translatable(page.summaryKey()), textX, textY, maxTextWidth, COLOR_TEXT);
        textY += 3;

        for (String bulletKey : page.bulletKeys()) {
            Component bullet = Component.literal("• ").withStyle(style -> style.withColor(chapter.accentColor()))
                    .append(Component.translatable(bulletKey));
            textY = drawWrapped(guiGraphics, bullet, textX, textY, maxTextWidth, COLOR_MUTED);
            textY += 2;
        }

        // Highlighted Tip box above navigation buttons
        int tipY = paneY + 128;
        int tipH = 30;
        guiGraphics.fill(paneX + 6, tipY, paneX + PANE_WIDTH - 6, tipY + tipH, 0xFF2B2338);
        guiGraphics.renderOutline(paneX + 6, tipY, PANE_WIDTH - 12, tipH, COLOR_TIP_ACCENT);
        Component tipText = Component.translatable("gui.artilian.field_guide.tip_prefix")
                .append(Component.translatable(page.tipKey()));
        drawWrapped(guiGraphics, tipText, paneX + 10, tipY + 4, PANE_WIDTH - 20, COLOR_TIP_ACCENT);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!hoveredStack.isEmpty()) {
            guiGraphics.renderTooltip(this.font, hoveredStack, mouseX, mouseY);
        }
    }

    private List<Component> renderProgressionPane(GuiGraphics guiGraphics, int paneX, int paneY, int mouseX, int mouseY) {
        ProgressionSnapshot snapshot = ProgressionClientCache.get();
        int total = Math.max(1, snapshot.totalCount());
        int completed = snapshot.completedCount();

        guiGraphics.fill(paneX + 1, paneY + 1, paneX + 4, paneY + 16, COLOR_TIP_ACCENT);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.artilian.progression.title"),
                paneX + 8,
                paneY + 5,
                COLOR_TEXT,
                true);

        Component counter = Component.translatable("gui.artilian.progression.counter", completed, total);
        int counterW = this.font.width(counter);
        guiGraphics.drawString(this.font, counter, paneX + PANE_WIDTH - counterW - 6, paneY + 5, COLOR_RIVET, false);

        // Progress bar
        int barX = paneX + 8;
        int barY = paneY + 17;
        int barW = PANE_WIDTH - 16;
        int barH = 6;
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, 0xFF2B2338);
        int fillW = Math.round(barW * (completed / (float) total));
        if (fillW > 0) {
            guiGraphics.fill(barX, barY, barX + fillW, barY + barH, completed >= total ? COLOR_RIVET : COLOR_TIP_ACCENT);
        }
        guiGraphics.renderOutline(barX, barY, barW, barH, COLOR_BORDER);

        // Next Adventure highlight card
        int cardX = paneX + 6;
        int cardY = paneY + 26;
        int cardW = PANE_WIDTH - 12;
        int cardH = 34;
        guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xFF2B2338);
        guiGraphics.renderOutline(cardX, cardY, cardW, cardH, COLOR_RIVET);

        Milestone nextMilestone = ArtilianAdvancements.byId(snapshot.nextSuggestedId()).orElse(null);
        if (nextMilestone != null) {
            guiGraphics.renderItem(new ItemStack(nextMilestone.iconItem().get()), cardX + 4, cardY + 9);
            Component nextTitle = Component.translatable("gui.artilian.progression.next_adventure")
                    .append(": ")
                    .append(Component.translatable(nextMilestone.titleKey()));
            guiGraphics.drawString(this.font, nextTitle, cardX + 24, cardY + 4, COLOR_RIVET, false);
            drawWrapped(guiGraphics, Component.translatable(nextMilestone.hintKey()), cardX + 24, cardY + 14, cardW - 28, COLOR_MUTED);
        } else {
            drawWrapped(guiGraphics, Component.translatable("gui.artilian.progression.all_complete"),
                    cardX + 6, cardY + 8, cardW - 12, COLOR_DONE);
        }

        // Paginated checklist (5 milestones per page)
        List<Milestone> all = ArtilianAdvancements.all();
        int start = this.progressPageIndex * MILESTONES_PER_PAGE;
        int end = Math.min(all.size(), start + MILESTONES_PER_PAGE);
        List<Component> tooltip = List.of();

        int listY = paneY + 64;
        int rowH = 18;
        for (int i = start; i < end; i++) {
            Milestone milestone = all.get(i);
            int rowY = listY + (i - start) * (rowH + 1);
            boolean done = snapshot.completedIds().contains(milestone.id());
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardW && mouseY >= rowY && mouseY < rowY + rowH;

            guiGraphics.fill(cardX, rowY, cardX + cardW, rowY + rowH, hovered ? COLOR_TAB_HOVER : 0xCC241C30);
            guiGraphics.renderOutline(cardX, rowY, cardW, rowH, done ? COLOR_DONE : COLOR_BORDER);
            guiGraphics.fill(cardX + 1, rowY + 1, cardX + 4, rowY + rowH - 1, milestone.category().accentColor());

            guiGraphics.renderItem(new ItemStack(milestone.iconItem().get()), cardX + 6, rowY + 1);
            guiGraphics.drawString(this.font,
                    Component.translatable(milestone.titleKey()),
                    cardX + 25,
                    rowY + 5,
                    done ? COLOR_TEXT : COLOR_MUTED,
                    false);

            Component badge = Component.literal(done ? "✓" : "○");
            int badgeW = this.font.width(badge);
            guiGraphics.drawString(this.font, badge, cardX + cardW - badgeW - 6, rowY + 5,
                    done ? COLOR_DONE : COLOR_MUTED, false);

            if (hovered) {
                tooltip = List.of(
                        Component.translatable(milestone.titleKey()).withStyle(style -> style.withColor(milestone.category().accentColor())),
                        Component.translatable(milestone.category().langKey()).withStyle(style -> style.withColor(COLOR_MUTED)),
                        Component.translatable(milestone.descKey()),
                        Component.translatable(milestone.hintKey()).withStyle(style -> style.withColor(COLOR_TIP_ACCENT)));
            }
        }
        return tooltip;
    }

    private int drawWrapped(GuiGraphics guiGraphics, Component text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = this.font.split(text, width);
        int cursorY = y;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawString(this.font, line, x, cursorY, color, false);
            cursorY += 10;
        }
        return cursorY;
    }

    private static void drawCornerRivets(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + 2, y + 2, COLOR_RIVET);
        guiGraphics.fill(x + width - 2, y, x + width, y + 2, COLOR_RIVET);
        guiGraphics.fill(x, y + height - 2, x + 2, y + height, COLOR_RIVET);
        guiGraphics.fill(x + width - 2, y + height - 2, x + width, y + height, COLOR_RIVET);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
