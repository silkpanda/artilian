package com.silkpanda.artilian.client;

import com.silkpanda.artilian.mech.MechActionPayload;
import com.silkpanda.artilian.mech.MechModuleCatalog;
import com.silkpanda.artilian.mech.MechPartSource;
import com.silkpanda.artilian.mech.MechSlot;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.List;

/**
 * Kid-friendly Mech Assembly Bay screen showing all 6 modular slots, Co-op Share toggle,
 * Deploy/Fold action, and giant mech specs (9.0 Blocks Tall).
 */
public class MechBayScreen extends PanelScreen {
    private static final int PANEL_WIDTH = 318;
    private static final int PANEL_HEIGHT = 216;

    private static final int COLOR_CANVAS = 0xF22B2338;
    private static final int COLOR_CARD = 0xFF3A2F4D;
    private static final int COLOR_BORDER = 0xFF6A5A8C;
    private static final int COLOR_RIVET = 0xFFFF9F38;
    private static final int COLOR_TEAL = 0xFF38D9C0;
    private static final int COLOR_TEXT = 0xFFFFF6D6;
    private static final int COLOR_MUTED = 0xFFB4A9C8;

    private final Button[] slotButtons = new Button[MechSlot.values().length];
    private final Component[] slotHints = new Component[MechSlot.values().length];
    private Button coopButton;
    private Button deployButton;

    public MechBayScreen() {
        super(Component.translatable("gui.artilian.mech_bay.title"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new MechBayScreen());
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        Arrays.fill(this.slotHints, null);
        MechSlot[] slots = MechSlot.values();
        for (int i = 0; i < slots.length; i++) {
            final MechSlot slot = slots[i];
            int rowY = top + 40 + i * 22;
            this.slotButtons[i] = this.addRenderableWidget(Button.builder(
                    Component.empty(),
                    btn -> cycleSlotModule(slot))
                    .bounds(left + 122, rowY, 184, 18)
                    .build());
        }

        int bottomY = top + PANEL_HEIGHT - 26;
        this.coopButton = this.addRenderableWidget(Button.builder(
                Component.empty(),
                btn -> PacketDistributor.sendToServer(new MechActionPayload(
                        MechActionPayload.ACTION_SET_COOP_SHARE, 0, "", !MechHangarClientCache.isCoopShared())))
                .bounds(left + 12, bottomY, 108, 18)
                .build());

        this.deployButton = this.addRenderableWidget(Button.builder(
                Component.empty(),
                btn -> PacketDistributor.sendToServer(new MechActionPayload(
                        MechActionPayload.ACTION_TOGGLE_DEPLOY, 0, "", false)))
                .bounds(left + 126, bottomY, 118, 18)
                .build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.artilian.field_guide.done"),
                btn -> this.onClose())
                .bounds(left + PANEL_WIDTH - 66, bottomY, 54, 18)
                .build());

        syncButtons();
    }

    private void cycleSlotModule(MechSlot slot) {
        List<String> compatible = MechModuleCatalog.modulesForSlot(slot).stream()
                .filter(id -> MechHangarClientCache.getUnlockedModules().contains(id))
                .toList();
        if (compatible.isEmpty()) {
            return;
        }
        String current = MechHangarClientCache.getModule(slot);
        int idx = compatible.indexOf(current);
        String next = compatible.get((idx + 1) % compatible.size());
        PacketDistributor.sendToServer(new MechActionPayload(
                MechActionPayload.ACTION_EQUIP_MODULE, slot.ordinal(), next, false));
    }

    private void syncButtons() {
        MechSlot[] slots = MechSlot.values();
        for (int i = 0; i < slots.length; i++) {
            Button btn = this.slotButtons[i];
            if (btn == null) {
                continue;
            }
            String moduleId = MechHangarClientCache.getModule(slots[i]);
            Component label = Component.translatable(MechModuleCatalog.displayKey(moduleId));
            List<String> all = MechModuleCatalog.modulesForSlot(slots[i]);
            List<String> locked = all.stream()
                    .filter(id -> !MechHangarClientCache.getUnlockedModules().contains(id))
                    .toList();
            if (!locked.isEmpty()) {
                label = label.copy().append(" (" + (all.size() - locked.size()) + "/" + all.size() + ")");
            }
            btn.setMessage(label);
            Component hint = lockedPartsHint(locked);
            if (!hint.equals(this.slotHints[i])) {
                this.slotHints[i] = hint;
                btn.setTooltip(locked.isEmpty() ? null : Tooltip.create(hint));
            }
        }
        if (this.coopButton != null) {
            this.coopButton.setMessage(Component.translatable(
                    MechHangarClientCache.isCoopShared()
                            ? "gui.artilian.mech_bay.coop_on"
                            : "gui.artilian.mech_bay.coop_off"));
        }
        if (this.deployButton != null) {
            this.deployButton.setMessage(Component.translatable(
                    MechHangarClientCache.isDeployed()
                            ? "gui.artilian.mech_bay.fold"
                            : "gui.artilian.mech_bay.deploy"));
        }
    }

    /** Lists the parts still to earn for one slot, and how to earn each. */
    private static Component lockedPartsHint(List<String> locked) {
        MutableComponent hint = Component.translatable("gui.artilian.mech_bay.still_to_earn").withStyle(ChatFormatting.GOLD);
        for (String moduleId : locked) {
            MechPartSource source = MechPartSource.of(moduleId);
            if (source != null) {
                hint.append("\n").append(Component.translatable(MechModuleCatalog.displayKey(moduleId))
                        .withStyle(ChatFormatting.WHITE));
                hint.append("\n").append(Component.translatable(source.hintKey()).withStyle(ChatFormatting.GRAY));
            }
        }
        return hint;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        syncButtons();
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, COLOR_CANVAS);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, COLOR_BORDER);
        graphics.fill(left + 4, top + 4, left + 8, top + 8, COLOR_RIVET);
        graphics.fill(left + PANEL_WIDTH - 8, top + 4, left + PANEL_WIDTH - 4, top + 8, COLOR_RIVET);

        graphics.drawString(this.font, this.title, left + 14, top + 10, COLOR_TEXT);
        graphics.drawString(
                this.font,
                Component.translatable("gui.artilian.mech_bay.subtitle",
                        Math.round(MechHangarClientCache.getIntegrity()),
                        Math.round(MechHangarClientCache.getMaxIntegrity()),
                        Math.round(MechHangarClientCache.getEnergy()),
                        Math.round(MechHangarClientCache.getMaxEnergy())),
                left + 14,
                top + 23,
                COLOR_TEAL);

        MechSlot[] slots = MechSlot.values();
        for (int i = 0; i < slots.length; i++) {
            int rowY = top + 40 + i * 22;
            graphics.fill(left + 12, rowY, left + 118, rowY + 18, COLOR_CARD);
            graphics.renderOutline(left + 12, rowY, 106, 18, COLOR_BORDER);
            graphics.drawString(this.font, Component.translatable(slots[i].translationKey()), left + 17, rowY + 5, COLOR_MUTED);
        }

        renderWidgets(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
