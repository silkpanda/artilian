package com.silkpanda.artilian.chester;

/**
 * Cosmetic hats Chester can wear while awake. Sleeping Chesters always hide hats so the
 * vanilla-chest disguise stays intact.
 */
public enum ChesterHat {
    NONE("none", "chester_hat.artilian.none"),
    EXPLORER("explorer", "item.artilian.chester_explorer_hat"),
    CROWN("crown", "item.artilian.chester_crown"),
    WIZARD("wizard", "item.artilian.chester_wizard_hat");

    private final String id;
    private final String translationKey;

    ChesterHat(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String getId() {
        return this.id;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public static ChesterHat byId(String id) {
        for (ChesterHat hat : values()) {
            if (hat.id.equals(id)) {
                return hat;
            }
        }
        return NONE;
    }
}
