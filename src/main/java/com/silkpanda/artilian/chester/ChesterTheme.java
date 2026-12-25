package com.silkpanda.artilian.chester;

/**
 * Visual paint themes for an awake Chester. Sleeping Chesters always use the vanilla oak chest
 * texture so the sleeping disguise stays intact.
 */
public enum ChesterTheme {
    OAK("oak", "chester_theme.artilian.oak"),
    STARLIGHT("starlight", "item.artilian.chester_starlight_paint"),
    DRAGONSCALE("dragonscale", "item.artilian.chester_dragonscale_paint");

    private final String id;
    private final String translationKey;

    ChesterTheme(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String getId() {
        return this.id;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public static ChesterTheme byId(String id) {
        for (ChesterTheme theme : values()) {
            if (theme.id.equals(id)) {
                return theme;
            }
        }
        return OAK;
    }
}
