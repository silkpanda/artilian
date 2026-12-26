package com.silkpanda.artilian.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

/**
 * Kid-safe configuration for Adventures in Artilian ({@code config/artilian-common.toml}).
 */
public final class ArtilianConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_DARK_SKY_SCARES;
    public static final ModConfigSpec.BooleanValue ALLOW_DESTRUCTIVE_CUSTOM_TNT;
    public static final ModConfigSpec.BooleanValue ENABLE_PLAYER_LOCATOR;
    public static final ModConfigSpec.BooleanValue HIDE_SNEAKING_PLAYERS_ON_LOCATOR;
    public static final ModConfigSpec.BooleanValue ALLOW_MECH_TERRAIN_MINING;

    @Nullable
    private static volatile Boolean testOverride;
    @Nullable
    private static volatile Boolean playerLocatorTestOverride;
    @Nullable
    private static volatile Boolean hideSneakingTestOverride;
    @Nullable
    private static volatile Boolean mechTerrainMiningTestOverride;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("tnt");
        ALLOW_DESTRUCTIVE_CUSTOM_TNT = builder
                .comment("When false (the kid-safe default), destructive custom TNTs like Cluster Quarry TNT never break blocks in the world.")
                .define("allowDestructiveCustomTnt", false);
        builder.pop();

        builder.push("locator");
        ENABLE_PLAYER_LOCATOR = builder
                .comment("When true (the kid-friendly co-op default), shows a slim top-center compass bar pointing toward other players.")
                .define("enablePlayerLocator", true);
        HIDE_SNEAKING_PLAYERS_ON_LOCATOR = builder
                .comment("When true, sneaking players are hidden from the co-op player locator bar (useful for hide-and-seek).")
                .define("hideSneakingPlayersOnLocator", false);
        builder.pop();

        builder.push("mech");
        ALLOW_MECH_TERRAIN_MINING = builder
                .comment("When false (the kid-safe default), the Mech Prismatic Drill Arm never breaks blocks in the world.")
                .define("allowMechTerrainMining", false);
        builder.pop();

        COMMON_SPEC = builder.build();

        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        client.push("darkSky");
        SHOW_DARK_SKY_SCARES = client
                .comment("When false, this player never sees the face in the clouds, the red rain or the blood pools.")
                .define("showDarkSkyScares", true);
        client.pop();
        CLIENT_SPEC = client.build();
    }

    private ArtilianConfig() {}

    /** Whether this player's own screen shows the scariest parts of the Dark Sky. Only read on the client. */
    public static boolean showDarkSkyScares() {
        return !CLIENT_SPEC.isLoaded() || SHOW_DARK_SKY_SCARES.getAsBoolean();
    }

    /**
     * Returns whether destructive-capable custom TNTs (e.g., Cluster Quarry TNT) may break blocks.
     * Defaults to {@code false} until explicitly enabled in config.
     */
    public static boolean isDestructiveTntAllowed() {
        Boolean override = testOverride;
        if (override != null) {
            return override;
        }
        return COMMON_SPEC.isLoaded() && ALLOW_DESTRUCTIVE_CUSTOM_TNT.getAsBoolean();
    }

    /**
     * Overrides {@link #isDestructiveTntAllowed()} deterministically inside tests. Always reset to
     * {@code null} in a {@code finally} block.
     */
    public static void setTestOverride(@Nullable Boolean override) {
        testOverride = override;
    }

    /**
     * Returns whether the co-op player locator bar is enabled. Defaults to {@code true}.
     */
    public static boolean isPlayerLocatorEnabled() {
        Boolean override = playerLocatorTestOverride;
        if (override != null) {
            return override;
        }
        return !COMMON_SPEC.isLoaded() || ENABLE_PLAYER_LOCATOR.getAsBoolean();
    }

    /**
     * Overrides {@link #isPlayerLocatorEnabled()} deterministically inside tests. Always reset to
     * {@code null} in a {@code finally} block.
     */
    public static void setPlayerLocatorTestOverride(@Nullable Boolean override) {
        playerLocatorTestOverride = override;
    }

    /**
     * Returns whether sneaking players are hidden from the co-op player locator bar. Defaults to {@code false}.
     */
    public static boolean isHideSneakingPlayersOnLocator() {
        Boolean override = hideSneakingTestOverride;
        if (override != null) {
            return override;
        }
        return COMMON_SPEC.isLoaded() && HIDE_SNEAKING_PLAYERS_ON_LOCATOR.getAsBoolean();
    }

    /**
     * Overrides {@link #isHideSneakingPlayersOnLocator()} deterministically inside tests. Always reset to
     * {@code null} in a {@code finally} block.
     */
    public static void setHideSneakingTestOverride(@Nullable Boolean override) {
        hideSneakingTestOverride = override;
    }

    /**
     * Returns whether the Mech Prismatic Drill Arm may break terrain blocks.
     * Defaults to {@code false} until explicitly enabled in config.
     */
    public static boolean isMechTerrainMiningAllowed() {
        Boolean override = mechTerrainMiningTestOverride;
        if (override != null) {
            return override;
        }
        return COMMON_SPEC.isLoaded() && ALLOW_MECH_TERRAIN_MINING.getAsBoolean();
    }

    /**
     * Overrides {@link #isMechTerrainMiningAllowed()} deterministically inside tests. Always reset to
     * {@code null} in a {@code finally} block.
     */
    public static void setMechTerrainMiningTestOverride(@Nullable Boolean override) {
        mechTerrainMiningTestOverride = override;
    }
}
