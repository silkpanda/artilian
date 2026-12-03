package com.silkpanda.artilian.bestiary;

/**
 * Display and filtering categories for the Artilian Bestiary & Pet-Dex.
 */
public enum BestiaryCategory {
    PETS("pets", 0xFF38D9C0),
    MOBS("mobs", 0xFFD946EF),
    DRAGONS("dragons", 0xFF22C55E),
    BOSSES("bosses", 0xFFFF4D5A);

    private final String serializedName;
    private final int accentColor;

    BestiaryCategory(String serializedName, int accentColor) {
        this.serializedName = serializedName;
        this.accentColor = accentColor;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public int accentColor() {
        return this.accentColor;
    }

    public String langKey() {
        return "bestiary.artilian.category." + this.serializedName;
    }
}
