package com.silkpanda.artilian.quest;

import java.util.Locale;

/** Categories for Co-op Quest Board bounties. */
public enum QuestCategory {
    GATHERING(0xFFFF9F38),
    PET_CARE(0xFF4CD964),
    COMBAT(0xFFFF6B6B),
    EXPLORATION(0xFF38D9C0);

    private final int color;

    QuestCategory(int color) {
        this.color = color;
    }

    public int color() {
        return this.color;
    }

    public String translationKey() {
        return "gui.artilian.quest_board.category." + name().toLowerCase(Locale.ROOT);
    }
}
