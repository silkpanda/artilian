package com.silkpanda.artilian.client;

import com.silkpanda.artilian.bestiary.BestiaryCatalog;
import com.silkpanda.artilian.bestiary.BestiaryCategory;
import com.silkpanda.artilian.bestiary.DiscoveryStatus;
import com.silkpanda.artilian.guide.FieldGuideContent;
import com.silkpanda.artilian.guide.FieldGuideContent.GuideChapter;
import com.silkpanda.artilian.guide.FieldGuideContent.GuidePage;
import com.silkpanda.artilian.pet.PetElement;
import com.silkpanda.artilian.progression.ArtilianAdvancements;
import com.silkpanda.artilian.progression.ArtilianAdvancements.Milestone;
import com.silkpanda.artilian.progression.ProgressionSnapshot;
import com.silkpanda.artilian.registry.ArtilianItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Illustrated, kid-friendly in-game guidebook screen styled with the {@code DESIGN.md} arcane
 * palette (#2B2338 canvas, #3A2F4D cards, #6A5A8C border, #FF9F38 rivets, #38D9C0 tip accent).
 */
public class FieldGuideScreen extends PanelScreen {
    private static final int MIN_WIDTH = 320;
    private static final int MAX_WIDTH = 400;
    private static final int MIN_HEIGHT = 212;
    private static final int MAX_HEIGHT = 240;
    private static final int SCREEN_MARGIN = 16;
    private static final int SIDEBAR_X_OFFSET = 6;
    private static final int SIDEBAR_WIDTH = 104;
    private static final int TAB_HEIGHT = 20;
    private static final int TAB_GAP = 2;

    private static final int PANE_X_OFFSET = 116;

    private static final int COLOR_CANVAS = 0xF22B2338;
    private static final int COLOR_CARD = 0xFF3A2F4D;
    private static final int COLOR_TAB_HOVER = 0xFF493B61;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_TIP_ACCENT = 0xFF38D9C0;
    private static final int COLOR_TEXT = 0xFFFFF6D6;
    private static final int COLOR_MUTED = 0xFFB4A9C8;
    private static final int COLOR_DONE = 0xFF4CD964;
    private static final int TIP_PADDING = 6;

    private enum ViewMode {
        GUIDE,
        PROGRESS,
        BESTIARY
    }

    private static final int MILESTONES_PER_PAGE = 5;
    private static final int BESTIARY_PER_PAGE = 5;

    private static int lastChapterIndex = 0;
    private static int lastPageIndex = 0;
    private static ViewMode lastViewMode = ViewMode.GUIDE;
    private static int lastProgressPageIndex = 0;
    private static int lastBestiaryFilterIndex = 0;
    private static int lastBestiaryPageIndex = 0;
    @Nullable
    private static ResourceLocation lastSelectedBestiaryId = null;

    private int chapterIndex;
    private int pageIndex;
    private ViewMode viewMode;
    private int progressPageIndex;
    private int bestiaryFilterIndex;
    private int bestiaryPageIndex;
    @Nullable
    private ResourceLocation selectedBestiaryId;
    private int panelWidth = MIN_WIDTH;
    private int panelHeight = MIN_HEIGHT;
    private Button prevButton;
    private Button nextButton;
    private Button progressToggleButton;
    private Button bestiaryToggleButton;

    public FieldGuideScreen() {
        super(Component.translatable("gui.artilian.field_guide.title"));
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        this.chapterIndex = Math.max(0, Math.min(lastChapterIndex, chapters.size() - 1));
        List<GuidePage> pages = chapters.get(this.chapterIndex).pages();
        this.pageIndex = Math.max(0, Math.min(lastPageIndex, pages.size() - 1));
        this.viewMode = lastViewMode;
        int maxProgressPages = Math.max(1, (ArtilianAdvancements.all().size() + MILESTONES_PER_PAGE - 1) / MILESTONES_PER_PAGE);
        this.progressPageIndex = Math.max(0, Math.min(lastProgressPageIndex, maxProgressPages - 1));
        this.bestiaryFilterIndex = Math.max(0, Math.min(lastBestiaryFilterIndex, BestiaryCategory.values().length));
        int maxBestiaryPages = Math.max(1, (filteredBestiaryEntries().size() + BESTIARY_PER_PAGE - 1) / BESTIARY_PER_PAGE);
        this.bestiaryPageIndex = Math.max(0, Math.min(lastBestiaryPageIndex, maxBestiaryPages - 1));
        this.selectedBestiaryId = lastSelectedBestiaryId;
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new FieldGuideScreen());
    }

    @Override
    protected void init() {
        this.panelWidth = Mth.clamp(this.width - SCREEN_MARGIN, MIN_WIDTH, MAX_WIDTH);
        this.panelHeight = Mth.clamp(this.height - SCREEN_MARGIN, MIN_HEIGHT, MAX_HEIGHT);
        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;
        int paneX = left + PANE_X_OFFSET;
        int buttonY = top + this.panelHeight - 26;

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
                .bounds(paneX + paneWidth() - 56, buttonY, 52, 18)
                .build());

        this.progressToggleButton = this.addRenderableWidget(Button.builder(
                progressToggleLabel(),
                btn -> toggleMode(ViewMode.PROGRESS))
                .bounds(left + this.panelWidth - 162, top + 2, 80, 16)
                .build());

        this.bestiaryToggleButton = this.addRenderableWidget(Button.builder(
                bestiaryToggleLabel(),
                btn -> toggleMode(ViewMode.BESTIARY))
                .bounds(left + this.panelWidth - 80, top + 2, 76, 16)
                .build());

        this.addRenderableWidget(Button.builder(
                questsButtonLabel(),
                btn -> QuestBoardScreen.open())
                .bounds(left + this.panelWidth - 212, top + 2, 48, 16)
                .build());

        updateButtonStates();
    }

    private int paneWidth() {
        return this.panelWidth - PANE_X_OFFSET - 6;
    }

    /** Lowest y, measured from the top of the pane, that stays clear of the navigation buttons. */
    private int paneContentBottom() {
        return this.panelHeight - 52;
    }

    private Component progressToggleLabel() {
        if (this.viewMode == ViewMode.PROGRESS) {
            return Component.translatable("gui.artilian.field_guide.guide_tab");
        }
        ProgressionSnapshot snapshot = ProgressionClientCache.get();
        return Component.translatable("gui.artilian.field_guide.progress_tab")
                .append(" (" + snapshot.completedCount() + "/" + snapshot.totalCount() + ")");
    }

    private Component bestiaryToggleLabel() {
        if (this.viewMode == ViewMode.BESTIARY) {
            return Component.translatable("gui.artilian.field_guide.guide_tab");
        }
        return Component.translatable("gui.artilian.field_guide.bestiary_tab")
                .append(" (" + BestiaryClientCache.discoveredCount() + "/" + BestiaryCatalog.all().size() + ")");
    }

    private Component questsButtonLabel() {
        Component base = Component.translatable("gui.artilian.field_guide.quests_tab");
        int claimable = QuestBoardClientCache.claimableCount();
        return claimable > 0 ? base.copy().append(" (!)") : base;
    }

    private void toggleMode(ViewMode target) {
        this.viewMode = (this.viewMode == target) ? ViewMode.GUIDE : target;
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private int progressPageCount() {
        return Math.max(1, (ArtilianAdvancements.all().size() + MILESTONES_PER_PAGE - 1) / MILESTONES_PER_PAGE);
    }

    @Nullable
    private BestiaryCategory currentBestiaryCategory() {
        if (this.bestiaryFilterIndex <= 0) {
            return null;
        }
        BestiaryCategory[] cats = BestiaryCategory.values();
        return this.bestiaryFilterIndex - 1 < cats.length ? cats[this.bestiaryFilterIndex - 1] : null;
    }

    private List<BestiaryCatalog.Entry> filteredBestiaryEntries() {
        BestiaryCategory category = currentBestiaryCategory();
        return category == null ? BestiaryCatalog.all() : BestiaryCatalog.byCategory(category);
    }

    private int bestiaryPageCount() {
        return Math.max(1, (filteredBestiaryEntries().size() + BESTIARY_PER_PAGE - 1) / BESTIARY_PER_PAGE);
    }

    private void updateButtonStates() {
        if (this.progressToggleButton != null) {
            this.progressToggleButton.setMessage(progressToggleLabel());
        }
        if (this.bestiaryToggleButton != null) {
            this.bestiaryToggleButton.setMessage(bestiaryToggleLabel());
        }
        if (this.viewMode == ViewMode.PROGRESS) {
            if (this.prevButton != null) {
                this.prevButton.active = this.progressPageIndex > 0;
            }
            if (this.nextButton != null) {
                this.nextButton.active = this.progressPageIndex < progressPageCount() - 1;
            }
            return;
        }
        if (this.viewMode == ViewMode.BESTIARY) {
            if (this.selectedBestiaryId != null) {
                List<BestiaryCatalog.Entry> entries = filteredBestiaryEntries();
                int idx = indexOfBestiaryEntry(entries, this.selectedBestiaryId);
                if (this.prevButton != null) {
                    this.prevButton.active = true; // Acts as < Back or previous entry
                }
                if (this.nextButton != null) {
                    this.nextButton.active = idx >= 0 && idx + 1 < entries.size();
                }
            } else {
                if (this.prevButton != null) {
                    this.prevButton.active = this.bestiaryPageIndex > 0;
                }
                if (this.nextButton != null) {
                    this.nextButton.active = this.bestiaryPageIndex < bestiaryPageCount() - 1;
                }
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

    private static int indexOfBestiaryEntry(List<BestiaryCatalog.Entry> entries, @Nullable ResourceLocation id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void selectChapter(int index) {
        List<GuideChapter> chapters = FieldGuideContent.getChapters();
        if (index < 0 || index >= chapters.size()) {
            return;
        }
        this.viewMode = ViewMode.GUIDE;
        this.chapterIndex = index;
        this.pageIndex = 0;
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private void selectBestiaryFilter(int filterIndex) {
        int maxFilter = BestiaryCategory.values().length;
        if (filterIndex < 0 || filterIndex > maxFilter) {
            return;
        }
        this.bestiaryFilterIndex = filterIndex;
        this.bestiaryPageIndex = 0;
        this.selectedBestiaryId = null;
        savePosition();
        updateButtonStates();
        playPageTurnSound();
    }

    private void changePage(int delta) {
        if (this.viewMode == ViewMode.PROGRESS) {
            int nextProgress = this.progressPageIndex + delta;
            if (nextProgress >= 0 && nextProgress < progressPageCount()) {
                this.progressPageIndex = nextProgress;
                savePosition();
                updateButtonStates();
                playPageTurnSound();
            }
            return;
        }
        if (this.viewMode == ViewMode.BESTIARY) {
            if (this.selectedBestiaryId != null) {
                List<BestiaryCatalog.Entry> entries = filteredBestiaryEntries();
                int idx = indexOfBestiaryEntry(entries, this.selectedBestiaryId);
                if (delta < 0 && idx <= 0) {
                    this.selectedBestiaryId = null;
                } else if (idx >= 0 && idx + delta >= 0 && idx + delta < entries.size()) {
                    this.selectedBestiaryId = entries.get(idx + delta).id();
                } else {
                    return;
                }
                savePosition();
                updateButtonStates();
                playPageTurnSound();
                return;
            }
            int nextBestiary = this.bestiaryPageIndex + delta;
            if (nextBestiary >= 0 && nextBestiary < bestiaryPageCount()) {
                this.bestiaryPageIndex = nextBestiary;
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
        lastViewMode = this.viewMode;
        lastProgressPageIndex = this.progressPageIndex;
        lastBestiaryFilterIndex = this.bestiaryFilterIndex;
        lastBestiaryPageIndex = this.bestiaryPageIndex;
        lastSelectedBestiaryId = this.selectedBestiaryId;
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
            int left = (this.width - this.panelWidth) / 2;
            int top = (this.height - this.panelHeight) / 2;
            int tabX = left + SIDEBAR_X_OFFSET;
            int tabStartY = top + 24;
            if (this.viewMode == ViewMode.BESTIARY) {
                int filterCount = 1 + BestiaryCategory.values().length;
                for (int i = 0; i < filterCount; i++) {
                    int tabY = tabStartY + i * (TAB_HEIGHT + TAB_GAP);
                    if (mouseX >= tabX && mouseX < tabX + SIDEBAR_WIDTH && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT) {
                        selectBestiaryFilter(i);
                        return true;
                    }
                }
                int paneX = left + PANE_X_OFFSET;
                int paneY = top + 24;
                if (this.selectedBestiaryId != null) {
                    if (mouseX >= paneX + 6 && mouseX < paneX + 54 && mouseY >= paneY + 2 && mouseY < paneY + 18) {
                        this.selectedBestiaryId = null;
                        savePosition();
                        updateButtonStates();
                        playPageTurnSound();
                        return true;
                    }
                } else {
                    List<BestiaryCatalog.Entry> entries = filteredBestiaryEntries();
                    int start = this.bestiaryPageIndex * BESTIARY_PER_PAGE;
                    int end = Math.min(entries.size(), start + BESTIARY_PER_PAGE);
                    int cardX = paneX + 6;
                    int cardW = paneWidth() - 12;
                    int listY = paneY + 32;
                    int rowH = 24;
                    for (int i = start; i < end; i++) {
                        int rowY = listY + (i - start) * (rowH + 2);
                        if (mouseX >= cardX && mouseX < cardX + cardW && mouseY >= rowY && mouseY < rowY + rowH) {
                            this.selectedBestiaryId = entries.get(i).id();
                            savePosition();
                            updateButtonStates();
                            playPageTurnSound();
                            return true;
                        }
                    }
                }
                return super.mouseClicked(mouseX, mouseY, button);
            }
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
            if (this.viewMode == ViewMode.BESTIARY) {
                selectBestiaryFilter(this.bestiaryFilterIndex + 1);
            } else {
                selectChapter(this.chapterIndex + 1);
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            if (this.viewMode == ViewMode.BESTIARY) {
                selectBestiaryFilter(this.bestiaryFilterIndex - 1);
            } else {
                selectChapter(this.chapterIndex - 1);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;

        // Main outer panel + border + Sunsteel gold corner rivets
        guiGraphics.fill(left, top, left + this.panelWidth, top + this.panelHeight, COLOR_CANVAS);
        guiGraphics.renderOutline(left, top, this.panelWidth, this.panelHeight, COLOR_BORDER);
        drawCornerRivets(guiGraphics, left, top, this.panelWidth, this.panelHeight);

        // Top title bar
        guiGraphics.fill(left + 1, top + 1, left + this.panelWidth - 1, top + 20, COLOR_CARD);
        guiGraphics.fill(left + 1, top + 19, left + this.panelWidth - 1, top + 20, COLOR_BORDER);
        guiGraphics.drawString(this.font, this.title, left + 10, top + 6, COLOR_RIVET, true);

        int tabX = left + SIDEBAR_X_OFFSET;
        int tabStartY = top + 24;
        if (this.viewMode == ViewMode.BESTIARY) {
            renderBestiarySidebar(guiGraphics, tabX, tabStartY, mouseX, mouseY);
        } else {
            List<GuideChapter> chapters = FieldGuideContent.getChapters();
            for (int i = 0; i < chapters.size(); i++) {
                GuideChapter chapter = chapters.get(i);
                int tabY = tabStartY + i * (TAB_HEIGHT + TAB_GAP);
                boolean selected = this.viewMode == ViewMode.GUIDE && i == this.chapterIndex;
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
        }

        // Right content pane
        int paneX = left + PANE_X_OFFSET;
        int paneY = top + 24;
        int paneHeight = this.panelHeight - 30;

        guiGraphics.fill(paneX, paneY, paneX + paneWidth(), paneY + paneHeight, COLOR_CARD);
        guiGraphics.renderOutline(paneX, paneY, paneWidth(), paneHeight, COLOR_BORDER);

        if (this.progressToggleButton != null) {
            this.progressToggleButton.setMessage(progressToggleLabel());
        }
        if (this.bestiaryToggleButton != null) {
            this.bestiaryToggleButton.setMessage(bestiaryToggleLabel());
        }

        if (this.viewMode == ViewMode.PROGRESS) {
            List<Component> hoveredTooltip = renderProgressionPane(guiGraphics, paneX, paneY, mouseX, mouseY);
            renderWidgets(guiGraphics, mouseX, mouseY, partialTick);
            if (!hoveredTooltip.isEmpty()) {
                guiGraphics.renderComponentTooltip(this.font, hoveredTooltip, mouseX, mouseY);
            }
            return;
        }
        if (this.viewMode == ViewMode.BESTIARY) {
            List<Component> hoveredTooltip = renderBestiaryPane(guiGraphics, paneX, paneY, mouseX, mouseY);
            renderWidgets(guiGraphics, mouseX, mouseY, partialTick);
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
        guiGraphics.drawString(this.font, pageCounter, paneX + paneWidth() - counterW - 6, paneY + 6, COLOR_MUTED, false);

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

        // Summary, bullet points and tip box share one text size so nothing runs under the tip or the buttons
        Component summary = Component.translatable(page.summaryKey());
        List<Component> bullets = new ArrayList<>();
        for (String bulletKey : page.bulletKeys()) {
            bullets.add(Component.literal("• ").withStyle(style -> style.withColor(chapter.accentColor()))
                    .append(Component.translatable(bulletKey)));
        }
        Component tipText = Component.translatable("gui.artilian.field_guide.tip_prefix")
                .append(Component.translatable(page.tipKey()));
        int textX = paneX + 8;
        int textTop = paneY + 48;
        int textWidth = paneWidth() - 16;
        int tipWidth = paneWidth() - 20;
        int bottom = paneY + paneContentBottom();
        float scale = 1.0F;
        while (textTop + pageTextHeight(summary, bullets, tipText, textWidth, tipWidth, scale) > bottom
                && canShrink(scale)) {
            scale = shrink(scale);
        }

        float textY = drawWrapped(guiGraphics, summary, textX, textTop, textWidth, COLOR_TEXT, scale) + 3;
        for (Component bullet : bullets) {
            textY = drawWrapped(guiGraphics, bullet, textX, textY, textWidth, COLOR_MUTED, scale) + 2;
        }

        // Highlighted Tip box above navigation buttons
        int tipH = Mth.ceil(textHeight(tipText, tipWidth, scale)) + TIP_PADDING;
        int tipY = bottom - tipH;
        guiGraphics.fill(paneX + 6, tipY, paneX + paneWidth() - 6, tipY + tipH, 0xFF2B2338);
        guiGraphics.renderOutline(paneX + 6, tipY, paneWidth() - 12, tipH, COLOR_TIP_ACCENT);
        drawWrapped(guiGraphics, tipText, paneX + 10, tipY + 4, tipWidth, COLOR_TIP_ACCENT, scale);

        renderWidgets(guiGraphics, mouseX, mouseY, partialTick);

        if (!hoveredStack.isEmpty()) {
            guiGraphics.renderTooltip(this.font, hoveredStack, mouseX, mouseY);
        }
    }

    private float pageTextHeight(
            Component summary, List<Component> bullets, Component tip, int textWidth, int tipWidth, float scale) {
        float height = textHeight(summary, textWidth, scale) + 3;
        for (Component bullet : bullets) {
            height += textHeight(bullet, textWidth, scale) + 2;
        }
        return height + Mth.ceil(textHeight(tip, tipWidth, scale)) + TIP_PADDING;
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
        guiGraphics.drawString(this.font, counter, paneX + paneWidth() - counterW - 6, paneY + 5, COLOR_RIVET, false);

        // Progress bar
        int barX = paneX + 8;
        int barY = paneY + 17;
        int barW = paneWidth() - 16;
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
        int cardW = paneWidth() - 12;
        int cardH = 34;
        guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xFF2B2338);
        guiGraphics.renderOutline(cardX, cardY, cardW, cardH, COLOR_RIVET);

        Milestone nextMilestone = ArtilianAdvancements.byId(snapshot.nextSuggestedId()).orElse(null);
        if (nextMilestone != null) {
            guiGraphics.renderItem(new ItemStack(nextMilestone.iconItem().get()), cardX + 4, cardY + 9);
            Component nextTitle = Component.translatable("gui.artilian.progression.next_adventure")
                    .append(": ")
                    .append(Component.translatable(nextMilestone.titleKey()));
            drawFitted(guiGraphics, nextTitle, cardX + 24, cardY + 4, cardW - 28, 10, COLOR_RIVET);
            drawFitted(guiGraphics, Component.translatable(nextMilestone.hintKey()),
                    cardX + 24, cardY + 14, cardW - 28, 20, COLOR_MUTED);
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

    private void renderBestiarySidebar(GuiGraphics guiGraphics, int tabX, int tabStartY, int mouseX, int mouseY) {
        BestiaryCategory[] cats = BestiaryCategory.values();
        int totalFilters = 1 + cats.length;
        for (int i = 0; i < totalFilters; i++) {
            int tabY = tabStartY + i * (TAB_HEIGHT + TAB_GAP);
            boolean selected = i == this.bestiaryFilterIndex;
            boolean hovered = mouseX >= tabX && mouseX < tabX + SIDEBAR_WIDTH
                    && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT;
            int accent = i == 0 ? COLOR_RIVET : cats[i - 1].accentColor();

            int bg = selected ? COLOR_TAB_HOVER : (hovered ? COLOR_CARD : 0xCC241C30);
            guiGraphics.fill(tabX, tabY, tabX + SIDEBAR_WIDTH, tabY + TAB_HEIGHT, bg);
            guiGraphics.renderOutline(tabX, tabY, SIDEBAR_WIDTH, TAB_HEIGHT, selected ? accent : COLOR_BORDER);
            if (selected) {
                guiGraphics.fill(tabX + 1, tabY + 1, tabX + 4, tabY + TAB_HEIGHT - 1, accent);
            }

            Component label;
            int seenCount;
            int totalCount;
            ItemStack icon;
            if (i == 0) {
                label = Component.translatable("gui.artilian.bestiary.all");
                seenCount = BestiaryClientCache.discoveredCount();
                totalCount = BestiaryCatalog.all().size();
                icon = new ItemStack(ArtilianItems.CAPTURE_CRYSTAL.get());
            } else {
                BestiaryCategory cat = cats[i - 1];
                label = Component.translatable(cat.langKey());
                seenCount = BestiaryClientCache.discoveredCount(cat);
                totalCount = BestiaryCatalog.byCategory(cat).size();
                icon = new ItemStack(BestiaryCatalog.byCategory(cat).getFirst().iconItem().get());
            }
            guiGraphics.renderItem(icon, tabX + 5, tabY + 2);
            guiGraphics.drawString(this.font, label, tabX + 23, tabY + 6, selected ? COLOR_TEXT : COLOR_MUTED, false);
            String countStr = seenCount + "/" + totalCount;
            int cw = this.font.width(countStr);
            guiGraphics.drawString(this.font, countStr, tabX + SIDEBAR_WIDTH - cw - 4, tabY + 6,
                    selected ? accent : COLOR_MUTED, false);
        }
    }

    private List<Component> renderBestiaryPane(GuiGraphics guiGraphics, int paneX, int paneY, int mouseX, int mouseY) {
        if (this.selectedBestiaryId != null) {
            BestiaryCatalog.Entry selected = BestiaryCatalog.byId(this.selectedBestiaryId).orElse(null);
            if (selected != null) {
                renderBestiaryDetail(guiGraphics, paneX, paneY, selected, mouseX, mouseY);
                return List.of();
            }
            this.selectedBestiaryId = null;
        }

        List<BestiaryCatalog.Entry> entries = filteredBestiaryEntries();
        BestiaryCategory cat = currentBestiaryCategory();
        int total = Math.max(1, entries.size());
        int seen = cat == null ? BestiaryClientCache.discoveredCount() : BestiaryClientCache.discoveredCount(cat);
        int mastered = cat == null ? BestiaryClientCache.masteredCount() : BestiaryClientCache.masteredCount(cat);

        guiGraphics.fill(paneX + 1, paneY + 1, paneX + 4, paneY + 16, cat != null ? cat.accentColor() : COLOR_TIP_ACCENT);
        guiGraphics.drawString(this.font,
                Component.translatable("gui.artilian.bestiary.title"),
                paneX + 8,
                paneY + 5,
                COLOR_TEXT,
                true);

        Component counter = Component.translatable("gui.artilian.bestiary.counter", seen, total, mastered);
        int counterW = this.font.width(counter);
        guiGraphics.drawString(this.font, counter, paneX + paneWidth() - counterW - 6, paneY + 5, COLOR_RIVET, false);

        int barX = paneX + 8;
        int barY = paneY + 17;
        int barW = paneWidth() - 16;
        int barH = 6;
        guiGraphics.fill(barX, barY, barX + barW, barY + barH, 0xFF2B2338);
        int fillW = Math.round(barW * (seen / (float) total));
        if (fillW > 0) {
            guiGraphics.fill(barX, barY, barX + fillW, barY + barH, seen >= total ? COLOR_RIVET : COLOR_TIP_ACCENT);
        }
        guiGraphics.renderOutline(barX, barY, barW, barH, COLOR_BORDER);

        int start = this.bestiaryPageIndex * BESTIARY_PER_PAGE;
        int end = Math.min(entries.size(), start + BESTIARY_PER_PAGE);
        List<Component> tooltip = List.of();

        int cardX = paneX + 6;
        int cardW = paneWidth() - 12;
        int listY = paneY + 32;
        int rowH = 24;
        for (int i = start; i < end; i++) {
            BestiaryCatalog.Entry entry = entries.get(i);
            int rowY = listY + (i - start) * (rowH + 2);
            DiscoveryStatus status = BestiaryClientCache.statusOf(entry.id());
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardW && mouseY >= rowY && mouseY < rowY + rowH;

            guiGraphics.fill(cardX, rowY, cardX + cardW, rowY + rowH, hovered ? COLOR_TAB_HOVER : 0xCC241C30);
            int outline = status.isMastered() ? COLOR_RIVET : (status.isDiscovered() ? COLOR_DONE : COLOR_BORDER);
            guiGraphics.renderOutline(cardX, rowY, cardW, rowH, outline);
            guiGraphics.fill(cardX + 1, rowY + 1, cardX + 4, rowY + rowH - 1, entry.primaryElement().colorRgb());

            guiGraphics.renderItem(new ItemStack(entry.iconItem().get()), cardX + 6, rowY + 4);
            Component name = status.isDiscovered()
                    ? Component.translatable(entry.nameKey())
                    : Component.translatable("gui.artilian.bestiary.unknown");
            guiGraphics.drawString(this.font, name, cardX + 26, rowY + 4,
                    status.isDiscovered() ? COLOR_TEXT : COLOR_MUTED, false);

            Component subLine = status.isDiscovered()
                    ? formatElementSummary(entry)
                    : Component.translatable("gui.artilian.bestiary.undiscovered_hint");
            guiGraphics.drawString(this.font, subLine, cardX + 26, rowY + 14, COLOR_MUTED, false);

            String badge = status.isMastered() ? "★" : (status.isDiscovered() ? "◎" : "○");
            int badgeColor = status.isMastered() ? COLOR_RIVET : (status.isDiscovered() ? COLOR_DONE : COLOR_MUTED);
            int badgeW = this.font.width(badge);
            guiGraphics.drawString(this.font, badge, cardX + cardW - badgeW - 6, rowY + 8, badgeColor, false);

            if (hovered) {
                tooltip = List.of(
                        name.copy().withStyle(style -> style.withColor(entry.category().accentColor())),
                        Component.translatable(entry.category().langKey()).withStyle(style -> style.withColor(COLOR_MUTED)),
                        statusBadgeLabel(entry, status));
            }
        }
        return tooltip;
    }

    private void renderBestiaryDetail(
            GuiGraphics guiGraphics, int paneX, int paneY, BestiaryCatalog.Entry entry, int mouseX, int mouseY) {
        DiscoveryStatus status = BestiaryClientCache.statusOf(entry.id());
        boolean backHovered = mouseX >= paneX + 6 && mouseX < paneX + 54 && mouseY >= paneY + 2 && mouseY < paneY + 18;
        guiGraphics.fill(paneX + 6, paneY + 3, paneX + 52, paneY + 17, backHovered ? COLOR_TAB_HOVER : 0xFF2B2338);
        guiGraphics.renderOutline(paneX + 6, paneY + 3, 46, 14, backHovered ? COLOR_TIP_ACCENT : COLOR_BORDER);
        guiGraphics.drawString(this.font, Component.translatable("gui.artilian.bestiary.back"),
                paneX + 10, paneY + 6, COLOR_TEXT, false);

        Component statusComp = statusBadgeLabel(entry, status);
        int statusW = this.font.width(statusComp);
        guiGraphics.drawString(this.font, statusComp, paneX + paneWidth() - statusW - 8, paneY + 6,
                status.isMastered() ? COLOR_RIVET : (status.isDiscovered() ? COLOR_DONE : COLOR_MUTED), false);

        guiGraphics.renderItem(new ItemStack(entry.iconItem().get()), paneX + 8, paneY + 22);
        Component titleComp = status.isDiscovered()
                ? Component.translatable(entry.nameKey())
                : Component.translatable("gui.artilian.bestiary.unknown");
        guiGraphics.drawString(this.font, titleComp, paneX + 28, paneY + 23, COLOR_TEXT, true);
        guiGraphics.drawString(this.font, Component.translatable(entry.category().langKey()),
                paneX + 28, paneY + 33, entry.category().accentColor(), false);

        int y = paneY + 46;
        int maxW = paneWidth() - 16;

        if (!status.isDiscovered()) {
            drawWrapped(guiGraphics, Component.translatable("gui.artilian.bestiary.undiscovered_hint"),
                    paneX + 8, y + 6, maxW, COLOR_MUTED);
            return;
        }

        // Elements
        Component elemLine = Component.translatable("gui.artilian.bestiary.elements").append(" ")
                .append(formatElementSummary(entry));
        y = drawWrapped(guiGraphics, elemLine, paneX + 8, y, maxW, COLOR_TEXT);

        // Strong vs & Weak vs
        Component strongComp = Component.translatable("gui.artilian.bestiary.strong_vs").append(" ")
                .append(formatElementList(BestiaryCatalog.strongAgainst(entry)));
        y = drawWrapped(guiGraphics, strongComp, paneX + 8, y, maxW, COLOR_DONE);

        Component weakComp = Component.translatable("gui.artilian.bestiary.weak_vs").append(" ")
                .append(formatElementList(BestiaryCatalog.weakAgainst(entry)));
        y = drawWrapped(guiGraphics, weakComp, paneX + 8, y, maxW, 0xFFFF7A7A);

        // Habitat
        Component habitatComp = Component.translatable("gui.artilian.bestiary.habitat").append(" ")
                .append(Component.translatable(entry.habitatKey()));
        y = drawWrapped(guiGraphics, habitatComp, paneX + 8, y + 2, maxW, COLOR_MUTED);

        // Taming / Care line for pets
        if (entry.isPet()) {
            guiGraphics.renderItem(new ItemStack(ArtilianItems.BIOME_TREAT.get()), paneX + 8, y + 1);
            String tamingKey = entry.hatchedDragonling()
                    ? "gui.artilian.bestiary.taming_dragonling"
                    : "gui.artilian.bestiary.taming_pet";
            drawWrapped(guiGraphics,
                    Component.translatable("gui.artilian.bestiary.taming").append(" ")
                            .append(Component.translatable(tamingKey)),
                    paneX + 26, y + 4, maxW - 18, COLOR_TIP_ACCENT);
        }

        // Tip box at bottom
        int tipY = paneY + paneContentBottom() - 26;
        guiGraphics.fill(paneX + 6, tipY, paneX + paneWidth() - 6, tipY + 26, 0xFF2B2338);
        guiGraphics.renderOutline(paneX + 6, tipY, paneWidth() - 12, 26, COLOR_TIP_ACCENT);
        drawFitted(guiGraphics, Component.translatable(entry.tipKey()),
                paneX + 10, tipY + 4, paneWidth() - 20, 20, COLOR_TIP_ACCENT);
    }

    private Component formatElementSummary(BestiaryCatalog.Entry entry) {
        if (entry.allTypes()) {
            return Component.translatable("gui.artilian.bestiary.all_types");
        }
        MutableComponent comp = entry.primaryElement().displayName();
        if (entry.secondaryElement().isPresent()) {
            comp = comp.append(Component.literal(" / ")).append(entry.secondaryElement().get().displayName());
        }
        return comp;
    }

    private Component formatElementList(List<PetElement> elements) {
        if (elements.isEmpty()) {
            return Component.translatable("gui.artilian.bestiary.none");
        }
        MutableComponent comp = Component.empty();
        int limit = Math.min(4, elements.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                comp = comp.append(Component.literal(", "));
            }
            comp = comp.append(elements.get(i).displayName());
        }
        if (elements.size() > limit) {
            comp = comp.append(Component.literal(" +"));
        }
        return comp;
    }

    private Component statusBadgeLabel(BestiaryCatalog.Entry entry, DiscoveryStatus status) {
        return switch (status) {
            case UNDISCOVERED -> Component.translatable("gui.artilian.bestiary.status.undiscovered");
            case SEEN -> Component.translatable("gui.artilian.bestiary.status.seen");
            case MASTERED -> Component.translatable(entry.isPet()
                    ? "gui.artilian.bestiary.status.mastered_pet"
                    : "gui.artilian.bestiary.status.mastered_enemy");
        };
    }

    private int drawWrapped(GuiGraphics guiGraphics, Component text, int x, int y, int width, int color) {
        return Math.round(drawWrapped(guiGraphics, text, x, y, width, color, 1.0F));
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
